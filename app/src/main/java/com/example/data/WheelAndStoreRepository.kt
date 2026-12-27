package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.NotificationType
import com.example.model.PromoCode
import com.example.model.PromoRewardType
import com.example.model.StoreItem
import com.example.model.StoreItemType
import com.example.model.VipTier
import com.example.model.WheelRewardType
import com.example.model.WheelSliceConfig
import com.example.model.WheelSpinRecord
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.Locale

data class WheelSpinOutcome(
    val slice: WheelSliceConfig,
    val pointsAwarded: Long,
    val vipDaysAwarded: Long,
    val multiplierApplied: Long,
    val extraSpinsAwarded: Long
)

data class PromoRedeemOutcome(
    val code: String,
    val rewardLabel: String
)

class WheelAndStoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Connexion requise.")

    // --- Store (Applications & Emulateurs) ---
    fun observePublishedStoreItems(): Flow<List<StoreItem>> =
        db.collection("store_items")
            .whereEqualTo("published", true)
            .limit(50)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StoreItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareByDescending<StoreItem> { it.featured }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }

    fun observeAllStoreItemsAdmin(): Flow<List<StoreItem>> =
        db.collection("store_items")
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StoreItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareByDescending<StoreItem> { it.featured }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }

    suspend fun recordStoreDownload(item: StoreItem): Result<Unit> {
        val path = "store_items/${item.id}"
        return try {
            val uid = requireUid()
            val batch = db.batch()
            batch.update(
                db.collection("store_items").document(item.id),
                mapOf(
                    "downloadCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val downloadDoc = db.collection("users").document(uid)
                .collection("downloads").document()
            batch.set(
                downloadDoc,
                mapOf(
                    "gameId" to "store_${item.id}",
                    "title" to item.title.take(100),
                    "category" to item.resolvedItemType().label.take(40),
                    "version" to item.version.take(30),
                    "downloadUrl" to item.downloadUrl.take(500),
                    "downloadedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveStoreItem(
        existingId: String?,
        title: String,
        itemType: StoreItemType,
        developer: String,
        description: String,
        version: String,
        fileSize: String,
        compatibility: String,
        iconImageKey: String,
        downloadUrl: String,
        requiredTier: VipTier,
        featured: Boolean,
        published: Boolean
    ): Result<Unit> {
        val docRef = if (existingId.isNullOrBlank()) {
            db.collection("store_items").document()
        } else {
            db.collection("store_items").document(existingId)
        }
        return try {
            val uid = requireUid()
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Nom de l'application ou émulateur requis." }
            val cleanUrl = downloadUrl.trim().take(500)
            require(cleanUrl.isNotEmpty()) { "Lien de téléchargement requis." }

            val payload = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "itemType" to itemType.name,
                "developer" to developer.trim().ifBlank { "Équipe H.A Gaming Pro" }.take(80),
                "description" to description.trim().ifBlank { cleanTitle }.take(1500),
                "version" to version.trim().ifBlank { "v1.0" }.take(30),
                "fileSize" to fileSize.trim().ifBlank { "25 Mo" }.take(40),
                "compatibility" to compatibility.trim().ifBlank { "Android 8+" }.take(200),
                "iconImageKey" to iconImageKey.ifBlank { "img_game_retro" }.take(180000),
                "downloadUrl" to cleanUrl,
                "requiredTier" to requiredTier.name,
                "featured" to featured,
                "published" to published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
                payload["downloadCount"] = 0L
                payload["createdBy"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
                if (published) {
                    runCatching {
                        db.collection("notifications").document().set(
                            mapOf(
                                "title" to "Nouveau sur le Store : $cleanTitle".take(120),
                                "body" to "${itemType.label} • ${version.ifBlank { "v1.0" }} disponible maintenant.".take(500),
                                "type" to NotificationType.UPDATE.name,
                                "targetUserId" to "ALL",
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteStoreItem(itemId: String): Result<Unit> {
        val path = "store_items/$itemId"
        return try {
            requireUid()
            db.collection("store_items").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Roue des Récompenses (Anti-cheat transaction / verified batch) ---
    fun observeUserWheelSpins(userId: String): Flow<List<WheelSpinRecord>> =
        db.collection("wheel_spins")
            .whereEqualTo("userId", userId)
            .limit(30)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    WheelSpinRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun spinWheelVerified(
        slice: WheelSliceConfig,
        maxFreeSpinsPer24h: Long
    ): Result<WheelSpinOutcome> {
        val uid = auth.currentUser?.uid
        val userPath = "users/${uid ?: "unauth"}"
        return try {
            val validUid = requireUid()
            val currentUser = auth.currentUser
            if (currentUser == null || currentUser.isAnonymous) {
                throw IllegalStateException("Connectez-vous avec un compte membre pour tourner la roue.")
            }

            val cap = maxFreeSpinsPer24h.coerceIn(1L, 5L)
            val userRef = db.collection("users").document(validUid)
            val userSnap = userRef.get().await()
            require(userSnap.exists()) { "Profil introuvable. Veuillez patienter quelques secondes." }
            if (userSnap.getBoolean("banned") == true) {
                throw IllegalStateException("Compte suspendu.")
            }

            val configSnap = runCatching { db.collection("app_config").document("public").get().await() }.getOrNull()
            if (configSnap != null && configSnap.exists() && configSnap.getBoolean("wheelEnabled") == false) {
                throw IllegalStateException("La Roue des Récompenses est temporairement désactivée par l'équipe.")
            }

            val nowMs = System.currentTimeMillis()
            val windowDurationMs = 24L * 60L * 60L * 1000L
            val extraSpins = (userSnap.getLong("wheelExtraSpins") ?: 0L).coerceAtLeast(0L)
            val oldUsed = (userSnap.getLong("wheelSpinsUsedInWindow") ?: 0L).coerceAtLeast(0L)
            val windowStartTs = userSnap.getTimestamp("wheelWindowStart")
            val windowExpired = windowStartTs == null || (nowMs - windowStartTs.toDate().time >= windowDurationMs)
            val freeRemaining = if (windowExpired) cap else (cap - oldUsed).coerceAtLeast(0L)

            if (extraSpins <= 0L && freeRemaining <= 0L) {
                throw IllegalStateException("Plus de tours gratuits disponibles. Revenez après le compte à rebours ou utilisez un code promo !")
            }

            val hasDoubleNext = userSnap.getBoolean("wheelDoubleNext") == true
            val multiplier = if (hasDoubleNext && slice.rewardType in setOf(
                    WheelRewardType.POINTS,
                    WheelRewardType.VIP_1_WEEK,
                    WheelRewardType.VIP_2_WEEKS
                )
            ) 2L else 1L

            val pointsAwarded = if (slice.rewardType == WheelRewardType.POINTS) slice.baseValue * multiplier else 0L
            val vipDaysAwarded = when (slice.rewardType) {
                WheelRewardType.VIP_1_WEEK -> 7L * multiplier
                WheelRewardType.VIP_2_WEEKS -> 14L * multiplier
                else -> 0L
            }
            val extraAwarded = if (slice.rewardType == WheelRewardType.DOUBLE_TURN) 2L else 0L

            val newBonusPoints = ((userSnap.getLong("bonusPoints") ?: 0L).coerceAtLeast(0L)) + pointsAwarded

            val usedExtra = extraSpins > 0L
            val newExtraSpins = if (usedExtra) {
                (extraSpins - 1L + extraAwarded).coerceAtLeast(0L)
            } else {
                extraSpins + extraAwarded
            }
            val newUsedInWindow = when {
                usedExtra -> oldUsed
                windowExpired -> 1L
                else -> oldUsed + 1L
            }
            val nextWindowStart: Any = when {
                usedExtra && windowStartTs != null -> windowStartTs
                usedExtra -> FieldValue.serverTimestamp()
                windowExpired -> FieldValue.serverTimestamp()
                else -> windowStartTs ?: FieldValue.serverTimestamp()
            }
            val nextDoubleNext = when {
                slice.rewardType == WheelRewardType.DOUBLE_TURN -> true
                multiplier == 2L -> false
                else -> hasDoubleNext
            }

            val currentTierRaw = userSnap.getString("vipTier") ?: VipTier.FREE.name
            val currentExpires = userSnap.getTimestamp("vipExpiresAt")
            val nextTier = if (vipDaysAwarded > 0L) {
                if (currentTierRaw == VipTier.PREMIUM_PLUS.name) VipTier.PREMIUM_PLUS.name else VipTier.PREMIUM.name
            } else {
                currentTierRaw
            }
            val nextExpires: Timestamp? = if (vipDaysAwarded > 0L) {
                val baseMs = maxOf(nowMs, currentExpires?.toDate()?.time ?: nowMs)
                Timestamp(Date(baseMs + vipDaysAwarded * 24L * 60L * 60L * 1000L))
            } else {
                currentExpires
            }

            val spinDocRef = db.collection("wheel_spins").document()
            val rewardLabel = buildString {
                append(slice.title)
                if (multiplier == 2L) append(" (Bonus 2X !)")
            }.take(100)

            val spinPayload = mapOf(
                "userId" to validUid,
                "rewardType" to slice.rewardType.name,
                "rewardLabel" to rewardLabel,
                "pointsAwarded" to pointsAwarded,
                "vipDaysAwarded" to vipDaysAwarded,
                "multiplierApplied" to multiplier,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val userUpdates = mutableMapOf<String, Any>(
                "bonusPoints" to newBonusPoints,
                "vipTier" to nextTier,
                "wheelWindowStart" to nextWindowStart,
                "wheelSpinsUsedInWindow" to newUsedInWindow,
                "wheelExtraSpins" to newExtraSpins,
                "wheelDoubleNext" to nextDoubleNext,
                "lastSpinId" to spinDocRef.id,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (nextExpires != null) {
                userUpdates["vipExpiresAt"] = nextExpires
            }

            val batch = db.batch()
            batch.set(spinDocRef, spinPayload)
            batch.update(userRef, userUpdates)
            batch.commit().await()

            Result.success(
                WheelSpinOutcome(
                    slice = slice,
                    pointsAwarded = pointsAwarded,
                    vipDaysAwarded = vipDaysAwarded,
                    multiplierApplied = multiplier,
                    extraSpinsAwarded = extraAwarded
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    // --- Codes Promo ---
    fun observeAllPromoCodesAdmin(): Flow<List<PromoCode>> =
        db.collection("promo_codes")
            .limit(60)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    PromoCode::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun redeemPromoCode(rawCode: String): Result<PromoRedeemOutcome> {
        val cleanCode = rawCode.trim().uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9_-]"), "")
        val promoPath = "promo_codes/$cleanCode"
        return try {
            val uid = requireUid()
            val currentUser = auth.currentUser
            if (currentUser == null || currentUser.isAnonymous) {
                throw IllegalStateException("Connectez-vous avec un compte membre pour activer un code promo.")
            }
            require(cleanCode.length in 3..32) { "Code promo invalide (3 à 32 caractères alphanumériques)." }

            val promoRef = db.collection("promo_codes").document(cleanCode)
            val promoSnap = promoRef.get().await()
            if (!promoSnap.exists()) {
                throw IllegalStateException("Code promo introuvable.")
            }
            val promo = promoSnap.toObject(PromoCode::class.java)
                ?: throw IllegalStateException("Code promo invalide.")
            if (!promo.active || promo.usedCount >= promo.maxUses) {
                throw IllegalStateException("Ce code promo a expiré ou atteint sa limite d'utilisations.")
            }

            val redemptionRef = db.collection("users").document(uid)
                .collection("promo_redemptions").document(cleanCode)
            if (redemptionRef.get().await().exists()) {
                throw IllegalStateException("Vous avez déjà utilisé le code $cleanCode.")
            }

            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            require(userSnap.exists()) { "Profil utilisateur introuvable." }

            val nowMs = System.currentTimeMillis()
            val oldBonus = (userSnap.getLong("bonusPoints") ?: 0L).coerceAtLeast(0L)
            val oldExtra = (userSnap.getLong("wheelExtraSpins") ?: 0L).coerceAtLeast(0L)
            val oldTier = userSnap.getString("vipTier") ?: VipTier.FREE.name
            val oldExpires = userSnap.getTimestamp("vipExpiresAt")

            val rewardType = promo.resolvedRewardType()
            val rewardValue = promo.rewardValue.coerceAtLeast(1L)

            val userUpdates = mutableMapOf<String, Any>(
                "lastPromoCode" to cleanCode,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val rewardLabel: String = when (rewardType) {
                PromoRewardType.POINTS -> {
                    userUpdates["bonusPoints"] = oldBonus + rewardValue
                    "+$rewardValue points bonus"
                }
                PromoRewardType.EXTRA_SPINS -> {
                    userUpdates["wheelExtraSpins"] = oldExtra + rewardValue
                    "+$rewardValue tours de roue bonus"
                }
                PromoRewardType.VIP_DAYS -> {
                    val baseMs = maxOf(nowMs, oldExpires?.toDate()?.time ?: nowMs)
                    val newExpires = Timestamp(Date(baseMs + rewardValue * 24L * 60L * 60L * 1000L))
                    userUpdates["vipTier"] = if (oldTier == VipTier.PREMIUM_PLUS.name) VipTier.PREMIUM_PLUS.name else VipTier.PREMIUM.name
                    userUpdates["vipExpiresAt"] = newExpires
                    "+$rewardValue jours VIP Premium"
                }
            }

            val batch = db.batch()
            batch.set(
                redemptionRef,
                mapOf(
                    "code" to cleanCode,
                    "userId" to uid,
                    "rewardLabel" to rewardLabel.take(100),
                    "redeemedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                promoRef,
                mapOf(
                    "usedCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(userRef, userUpdates)
            batch.commit().await()

            Result.success(PromoRedeemOutcome(code = cleanCode, rewardLabel = rewardLabel))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, promoPath)
            Result.failure(e)
        }
    }

    suspend fun adminSavePromoCode(
        rawCode: String,
        rewardType: PromoRewardType,
        rewardValue: Long,
        maxUses: Long,
        active: Boolean,
        description: String
    ): Result<Unit> {
        val cleanCode = rawCode.trim().uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9_-]"), "")
        val docRef = db.collection("promo_codes").document(cleanCode.ifBlank { "INVALID" })
        return try {
            val uid = requireUid()
            require(cleanCode.length in 3..32) { "Le code doit contenir 3 à 32 caractères (A-Z, 0-9, -, _)." }
            val safeValue = when (rewardType) {
                PromoRewardType.POINTS -> rewardValue.coerceIn(1L, 10000L)
                PromoRewardType.VIP_DAYS -> rewardValue.coerceIn(1L, 90L)
                PromoRewardType.EXTRA_SPINS -> rewardValue.coerceIn(1L, 20L)
            }
            val safeMaxUses = maxUses.coerceIn(1L, 100000L)
            val existing = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "code" to cleanCode,
                "rewardType" to rewardType.name,
                "rewardValue" to safeValue,
                "maxUses" to safeMaxUses,
                "active" to active,
                "description" to description.trim().ifBlank { "Offre spéciale HA Gaming Pro" }.take(200),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!existing.exists()) {
                payload["usedCount"] = 0L
                payload["createdBy"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminDeletePromoCode(codeId: String): Result<Unit> {
        val path = "promo_codes/$codeId"
        return try {
            requireUid()
            db.collection("promo_codes").document(codeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSeedStoreAndPromosIfEmpty(): Result<Boolean> {
        return try {
            val uid = requireUid()
            var seededAny = false
            val existingStore = db.collection("store_items").limit(1).get(Source.SERVER).await()
            if (!existingStore.metadata.isFromCache && existingStore.isEmpty) {
                val batch = db.batch()
                SeedCatalog.buildInitialStoreItems(uid).forEach { (id, map) ->
                    batch.set(db.collection("store_items").document(id), map)
                }
                batch.commit().await()
                seededAny = true
            }
            val existingPromo = db.collection("promo_codes").limit(1).get(Source.SERVER).await()
            if (!existingPromo.metadata.isFromCache && existingPromo.isEmpty) {
                val batch = db.batch()
                SeedCatalog.buildInitialPromoCodes(uid).forEach { (id, map) ->
                    batch.set(db.collection("promo_codes").document(id), map)
                }
                batch.commit().await()
                seededAny = true
            }
            Result.success(seededAny)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "store_items")
            Result.failure(e)
        }
    }
}
