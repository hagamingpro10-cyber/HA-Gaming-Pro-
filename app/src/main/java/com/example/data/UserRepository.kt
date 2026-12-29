package com.example.data

import android.os.Build
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.AccountAppeal
import com.example.model.AdminRoleEntry
import com.example.model.EngagementActionType
import com.example.model.LeaderboardEntry
import com.example.model.MonthlyWinnersRecord
import com.example.model.NotificationType
import com.example.model.UserProfile
import com.example.model.VipTier
import java.security.MessageDigest
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

class UserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    companion object {
        const val PRIMARY_ADMIN_EMAIL = "hagamingpro10@gmail.com"
    }

    private fun requireUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Connexion requise.")

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                    ?: user.phoneNumber?.takeIf { it.isNotBlank() }
                    ?: "Joueur Pro").take(60)
                val deviceLabel = "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(80)
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "email" to (user.email ?: user.phoneNumber ?: "").take(120),
                    "photoUrl" to user.photoUrl?.toString()?.take(500),
                    "deviceModel" to deviceLabel.ifBlank { "Smartphone Android" },
                    "ramGb" to 8L,
                    "vipTier" to VipTier.FREE.name,
                    "notificationsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            } else if (existing.getBoolean("banned") != true) {
                runCatching { docRef.update("updatedAt", FieldValue.serverTimestamp()).await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "userId vide" }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots().map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
        )
    }

    fun isPrimaryAdminImmediate(user: FirebaseUser): Boolean {
        if (user.email.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true)) return true
        return user.providerData.any { it.email.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true) }
    }

    fun observeIsAdmin(user: FirebaseUser): Flow<Boolean> {
        if (isPrimaryAdminImmediate(user)) {
            return kotlinx.coroutines.flow.flowOf(true)
        }
        return db.collection("admins")
            .document(user.uid)
            .snapshots()
            .map { snap -> snap.exists() || isPrimaryAdminImmediate(user) }
    }

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        if (isPrimaryAdminImmediate(user)) {
            return true
        }
        return try {
            val adminDoc = db.collection("admins").document(user.uid).get().await()
            adminDoc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    suspend fun updateProfile(
        displayName: String,
        deviceModel: String,
        ramGb: Long,
        notificationsEnabled: Boolean,
        photoUrl: String? = null,
        preferredPlatforms: List<String>? = null,
        preferredPlayMode: String? = null,
        performancePreference: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val validUid = requireUid()
            val trimmedName = displayName.trim().take(60)
            require(trimmedName.isNotEmpty()) { "Le nom ne peut pas être vide." }
            val trimmedDevice = deviceModel.trim().take(80)
            val clampedRam = ramGb.coerceIn(1L, 128L)

            val updates = mutableMapOf<String, Any>(
                "displayName" to trimmedName,
                "deviceModel" to trimmedDevice,
                "ramGb" to clampedRam,
                "notificationsEnabled" to notificationsEnabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (photoUrl != null) {
                updates["photoUrl"] = photoUrl.take(180000)
            }
            if (preferredPlatforms != null) {
                updates["preferredPlatforms"] = preferredPlatforms
                    .map { it.trim().take(40) }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .take(10)
            }
            if (preferredPlayMode != null && preferredPlayMode in com.example.model.PlayMode.entries.map { it.name }) {
                updates["preferredPlayMode"] = preferredPlayMode
            }
            if (performancePreference != null) {
                updates["performancePreference"] = performancePreference.trim().ifBlank { "Équilibré (60 FPS)" }.take(60)
            }
            db.collection("users").document(validUid).update(updates).await()

            val user = auth.currentUser
            if (user != null && !user.isAnonymous) {
                syncLeaderboardProfile(user, trimmedName, photoUrl)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFcmToken(token: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val validUid = requireUid()
            val cleanToken = token.trim().take(512)
            require(cleanToken.isNotEmpty()) { "Token FCM vide." }
            db.collection("users").document(validUid).update(
                mapOf(
                    "fcmToken" to cleanToken,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markItemViewedOnceRemote(type: String, itemId: String): Boolean {
        val user = auth.currentUser ?: return false
        if (user.isAnonymous || itemId.isBlank()) return false
        val safeKey = "${type}_${itemId}".replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)
        if (safeKey.isBlank()) return false
        val ref = db.collection("users").document(user.uid)
            .collection("viewed_items").document(safeKey)
        return try {
            val snap = ref.get().await()
            if (snap.exists()) {
                false
            } else {
                val batch = db.batch()
                batch.set(
                    ref,
                    mapOf(
                        "type" to type.take(30),
                        "itemId" to itemId.take(120),
                        "viewedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    db.collection("users").document(user.uid),
                    mapOf(
                        "totalViews" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun recordVisit() {
        val user = auth.currentUser ?: return
        if (user.isAnonymous) return
        runCatching {
            db.collection("users").document(user.uid).update(
                mapOf(
                    "totalVisits" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun recordView() {
        val user = auth.currentUser ?: return
        if (user.isAnonymous) return
        runCatching {
            db.collection("users").document(user.uid).update(
                mapOf(
                    "totalViews" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun completeMandatoryProfile(
        username: String,
        fullName: String,
        country: String,
        preferredCurrency: String,
        deviceModel: String,
        deviceSpecs: String,
        ramGb: Long,
        photoUrl: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val validUid = requireUid()
            val cleanUsername = username.trim().removePrefix("@").take(40)
            val cleanFullName = fullName.trim().take(80)
            val cleanCountry = country.trim().take(60)
            val cleanCurrency = preferredCurrency.trim().uppercase().take(10)
            val cleanDevice = deviceModel.trim().take(80)
            val cleanSpecs = deviceSpecs.trim().take(240)
            val cleanPhoto = photoUrl.trim().take(180000)

            require(cleanUsername.length >= 2) { "Le nom d'utilisateur est obligatoire (min 2 caractères)." }
            require(cleanFullName.length >= 2) { "Le nom et prénom sont obligatoires." }
            require(cleanCountry.isNotEmpty()) { "Le pays est obligatoire." }
            require(cleanCurrency.isNotEmpty()) { "La devise monétaire est obligatoire." }
            require(cleanPhoto.isNotEmpty()) { "La photo de profil est obligatoire." }

            val eligibleAtMs = System.currentTimeMillis() + 60L * 60L * 1000L // +1 heure

            val updates = mapOf<String, Any>(
                "displayName" to cleanUsername,
                "username" to cleanUsername,
                "fullName" to cleanFullName,
                "country" to cleanCountry,
                "preferredCurrency" to cleanCurrency,
                "deviceModel" to cleanDevice.ifBlank { "Smartphone Android" },
                "deviceSpecs" to cleanSpecs,
                "ramGb" to ramGb.coerceIn(1L, 128L),
                "photoUrl" to cleanPhoto,
                "profileCompleted" to true,
                "welcomeVipEligibleAtMs" to eligibleAtMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(validUid).update(updates).await()

            auth.currentUser?.let { user ->
                if (!user.isAnonymous) {
                    runCatching {
                        syncLeaderboardProfile(user, cleanUsername, cleanPhoto)
                    }
                }
            }

            runCatching {
                db.collection("notifications").document().set(
                    mapOf(
                        "title" to "Bienvenue sur H.A Gaming Pro, $cleanUsername !",
                        "body" to "Ton profil est complet ! Dans 1 heure, tu recevras automatiquement un abonnement STANDARD gratuit valable 1 semaine.",
                        "type" to NotificationType.VIP.name,
                        "targetUserId" to validUid,
                        "targetRoute" to "vip",
                        "targetId" to VipTier.STANDARD.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun grantDelayedWelcomeStandardVipIfEligible(profile: UserProfile): Result<Boolean> {
        val user = auth.currentUser ?: return Result.success(false)
        if (user.isAnonymous) return Result.success(false)
        if (!profile.profileCompleted || profile.welcomeVipGranted) return Result.success(false)
        if (profile.welcomeVipEligibleAtMs <= 0L) return Result.success(false)
        if (System.currentTimeMillis() < profile.welcomeVipEligibleAtMs) return Result.success(false)
        if (profile.resolvedTier() != VipTier.FREE) return Result.success(false)

        return try {
            val expiresMs = System.currentTimeMillis() + 7L * 24L * 60L * 60L * 1000L // 1 semaine
            db.collection("users").document(user.uid).update(
                mapOf(
                    "vipTier" to VipTier.STANDARD.name,
                    "vipExpiresAt" to Timestamp(Date(expiresMs)),
                    "welcomeVipGranted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            runCatching {
                db.collection("notifications").document().set(
                    mapOf(
                        "title" to "Cadeau activé : 1 semaine STANDARD VIP !",
                        "body" to "Ton abonnement gratuit STANDARD d'une semaine vient d'être activé automatiquement. Profite des avantages VIP !",
                        "type" to NotificationType.VIP.name,
                        "targetUserId" to user.uid,
                        "targetRoute" to "vip",
                        "targetId" to VipTier.STANDARD.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(false)
        }
    }

    suspend fun awardEngagementPoints(
        eventId: String,
        actionType: EngagementActionType,
        pointsAwarded: Long,
        targetId: String? = null
    ): Result<Long> {
        val user = auth.currentUser
        if (user == null || user.isAnonymous) return Result.success(0L)
        val pts = pointsAwarded.coerceIn(0L, 100L)
        if (pts <= 0L) return Result.success(0L)
        val uid = user.uid
        val safeEventId = eventId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)
        if (safeEventId.isBlank()) return Result.success(0L)
        val path = "users/$uid/point_events/$safeEventId"
        return try {
            val eventRef = db.collection("users").document(uid)
                .collection("point_events").document(safeEventId)
            if (eventRef.get().await().exists()) {
                return Result.success(0L)
            }
            val userRef = db.collection("users").document(uid)
            val userDoc = userRef.get().await()
            if (!userDoc.exists()) return Result.success(0L)
            val oldBonus = (userDoc.getLong("bonusPoints") ?: 0L).coerceAtLeast(0L)
            val newBonus = (oldBonus + pts).coerceAtMost(1000000L)
            val eventPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "actionType" to actionType.name,
                "pointsAwarded" to pts,
                "createdAt" to FieldValue.serverTimestamp()
            )
            targetId?.trim()?.take(128)?.takeIf { it.isNotEmpty() }?.let {
                eventPayload["targetId"] = it
            }
            val batch = db.batch()
            batch.set(eventRef, eventPayload)
            batch.update(
                userRef,
                mapOf(
                    "bonusPoints" to newBonus,
                    "lastPointEventId" to safeEventId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            syncLeaderboardProfile(user)
            Result.success(pts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> =
        db.collection("leaderboard")
            .orderBy("points", Query.Direction.DESCENDING)
            .limit(50)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    LeaderboardEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareByDescending<LeaderboardEntry> { it.points }
                        .thenByDescending { it.downloadsCount }
                )
            }

    fun observeMonthlyWinners(): Flow<List<MonthlyWinnersRecord>> =
        db.collection("monthly_winners")
            .orderBy("monthKey", Query.Direction.DESCENDING)
            .limit(12)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    MonthlyWinnersRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.monthKey }
            }

    suspend fun adminAwardMonthlyTop3Vip(
        monthKey: String,
        top3Entries: List<LeaderboardEntry>
    ): Result<Unit> {
        val path = "monthly_winners/$monthKey"
        return try {
            val adminUid = requireUid()
            val winners = top3Entries.take(3).filter { it.userId.isNotBlank() }
            require(winners.isNotEmpty()) { "Aucun joueur dans le classement pour ce mois." }

            val cleanMonth = monthKey.trim().take(20)
            val sevenDaysMs = 7L * 24L * 60L * 60L * 1000L
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()

            winners.forEachIndexed { index, entry ->
                val userRef = db.collection("users").document(entry.userId)
                val userSnap = userRef.get().await()
                if (userSnap.exists()) {
                    val existingTier = VipTier.fromRaw(userSnap.getString("vipTier").orEmpty())
                    val existingExpMs = userSnap.getTimestamp("vipExpiresAt")?.toDate()?.time ?: 0L
                    val baseMs = maxOf(nowMs, existingExpMs)
                    val newTier = if (existingTier == VipTier.PREMIUM_PLUS) VipTier.PREMIUM_PLUS else VipTier.PREMIUM
                    batch.update(
                        userRef,
                        mapOf(
                            "vipTier" to newTier.name,
                            "vipExpiresAt" to Timestamp(Date(baseMs + sevenDaysMs)),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.update(
                        db.collection("leaderboard").document(entry.userId),
                        mapOf(
                            "vipTier" to newTier.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val notifRef = db.collection("notifications").document()
                batch.set(
                    notifRef,
                    mapOf(
                        "title" to "Top #${index + 1} du mois — 1 semaine VIP offerte !",
                        "body" to "Félicitations ${entry.displayName} ! Grâce à ton classement Top 3 ($cleanMonth), tu gagnes 7 jours VIP Premium.",
                        "type" to NotificationType.VIP.name,
                        "targetUserId" to entry.userId,
                        "targetRoute" to "leaderboard",
                        "targetId" to cleanMonth,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.set(
                db.collection("monthly_winners").document(cleanMonth),
                mapOf(
                    "monthKey" to cleanMonth,
                    "winnerUids" to winners.map { it.userId },
                    "winnerNames" to winners.map { it.displayName },
                    "awardedBy" to adminUid,
                    "awardedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncLeaderboardProfile(
        user: FirebaseUser,
        overrideName: String? = null,
        overridePhotoUrl: String? = null,
        addDownload: Boolean = false,
        addReview: Boolean = false,
        addForumPost: Boolean = false
    ) {
        if (user.isAnonymous) return
        val uid = user.uid
        try {
            val lbRef = db.collection("leaderboard").document(uid)
            val existingLb = lbRef.get().await()
            val userDoc = db.collection("users").document(uid).get().await()

            val displayName = (overrideName?.takeIf { it.isNotBlank() }
                ?: userDoc.getString("displayName")?.takeIf { it.isNotBlank() }
                ?: user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                ?: user.phoneNumber?.takeIf { it.isNotBlank() }
                ?: "Joueur Pro").take(60)
            val vipTier = userDoc.getString("vipTier")
                ?.takeIf { it in listOf("FREE", "STANDARD", "PREMIUM", "PREMIUM_PLUS") }
                ?: VipTier.FREE.name
            val userBonusPoints = (userDoc.getLong("bonusPoints") ?: 0L).coerceIn(0L, 1000000L)
            val photo = (overridePhotoUrl
                ?: userDoc.getString("photoUrl")
                ?: user.photoUrl?.toString())?.take(180000)

            val prevDl = (existingLb.getLong("downloadsCount") ?: 0L).coerceAtLeast(0L)
            val prevRev = (existingLb.getLong("reviewsCount") ?: 0L).coerceAtLeast(0L)
            val prevPosts = (existingLb.getLong("forumPostsCount") ?: 0L).coerceAtLeast(0L)

            val newDl = prevDl + if (addDownload) 1L else 0L
            val newRev = prevRev + if (addReview) 1L else 0L
            val newPosts = prevPosts + if (addForumPost) 1L else 0L
            val basePoints = newDl * 10L + newRev * 15L + newPosts * 20L
            val newTotalPoints = basePoints + userBonusPoints

            if (!existingLb.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to displayName,
                    "vipTier" to VipTier.FREE.name,
                    "downloadsCount" to newDl,
                    "reviewsCount" to newRev,
                    "forumPostsCount" to newPosts,
                    "bonusPoints" to 0L,
                    "points" to basePoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!photo.isNullOrBlank()) payload["photoUrl"] = photo
                lbRef.set(payload).await()
                if (vipTier != VipTier.FREE.name || userBonusPoints > 0L) {
                    lbRef.update(
                        mapOf(
                            "vipTier" to vipTier,
                            "bonusPoints" to userBonusPoints,
                            "points" to newTotalPoints,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to displayName,
                    "vipTier" to vipTier,
                    "downloadsCount" to newDl,
                    "reviewsCount" to newRev,
                    "forumPostsCount" to newPosts,
                    "bonusPoints" to userBonusPoints,
                    "points" to newTotalPoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!photo.isNullOrBlank()) payload["photoUrl"] = photo
                lbRef.update(payload).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "leaderboard/$uid")
        }
    }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> =
        db.collection("users")
            .limit(200)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAdminsAdmin(): Flow<List<AdminRoleEntry>> =
        db.collection("admins")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    AdminRoleEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    suspend fun adminUpdateUserVip(
        targetUserId: String,
        tier: VipTier,
        durationDays: Long
    ): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUid()
            require(targetUserId.isNotBlank()) { "Identifiant utilisateur requis" }
            val updates = if (tier == VipTier.FREE || durationDays <= 0L) {
                mapOf(
                    "vipTier" to VipTier.FREE.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                val expiresMillis = System.currentTimeMillis() + durationDays * 24L * 60L * 60L * 1000L
                mapOf(
                    "vipTier" to tier.name,
                    "vipExpiresAt" to Timestamp(Date(expiresMillis)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            db.collection("users").document(targetUserId).update(updates).await()
            if (tier != VipTier.FREE && durationDays > 0L) {
                runCatching {
                    db.collection("notifications").document().set(
                        mapOf(
                            "title" to "Abonnement ${tier.label} activé !",
                            "body" to "Félicitations ! L'administrateur vient d'activer ton pass ${tier.label} pour $durationDays jours. Profite des avantages VIP sans publicité !",
                            "type" to NotificationType.VIP.name,
                            "targetUserId" to targetUserId,
                            "targetRoute" to "vip",
                            "targetId" to tier.name,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserBanned(targetUserId: String, banned: Boolean): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUid()
            require(targetUserId.isNotBlank()) { "Identifiant utilisateur requis" }
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "banned" to banned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetRole(targetUser: UserProfile, role: String): Result<Unit> {
        val path = "admins/${targetUser.userId}"
        return try {
            requireUid()
            val validRole = if (role == "ADMIN") "ADMIN" else "MODERATOR"
            val email = targetUser.email.trim().ifBlank { "${targetUser.userId}@hagaming.pro" }.take(120)
            val payload = mapOf(
                "uid" to targetUser.userId,
                "email" to email,
                "role" to validRole,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("admins").document(targetUser.userId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminRemoveRole(targetUserId: String): Result<Unit> {
        val path = "admins/$targetUserId"
        return try {
            requireUid()
            db.collection("admins").document(targetUserId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun sha256Hex(raw: String): String {
        val normalized = raw.trim().lowercase()
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    suspend fun adminContactUser(
        targetUserId: String,
        subject: String,
        message: String
    ): Result<Unit> {
        val docRef = db.collection("notifications").document()
        return try {
            requireUid()
            val cleanSubject = subject.trim().take(120)
            val cleanMessage = message.trim().take(500)
            require(cleanSubject.length >= 2) { "Sujet requis." }
            require(cleanMessage.length >= 3) { "Message trop court." }
            docRef.set(
                mapOf(
                    "title" to "Admin : $cleanSubject".take(120),
                    "body" to cleanMessage,
                    "type" to NotificationType.ADMIN_MSG.name,
                    "targetUserId" to targetUserId.trim().take(128),
                    "targetRoute" to "news",
                    "targetId" to "admin_contact",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteAndBlockUser(targetUser: UserProfile): Result<Unit> {
        val uid = targetUser.userId
        val path = "users/$uid"
        return try {
            requireUid()
            require(uid.isNotBlank()) { "Identifiant utilisateur invalide." }
            val batch = db.batch()
            val normalizedEmail = targetUser.email.trim().lowercase()
            if (normalizedEmail.isNotBlank()) {
                val hash = sha256Hex(normalizedEmail)
                batch.set(
                    db.collection("blocked_identities").document(hash),
                    mapOf(
                        "identityHash" to hash,
                        "reason" to "Compte supprimé par l'administrateur",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.delete(db.collection("users").document(uid))
            batch.delete(db.collection("leaderboard").document(uid))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun checkIdentityBlocked(rawIdentity: String?): Boolean {
        val clean = rawIdentity?.trim()?.lowercase().orEmpty()
        if (clean.isBlank()) return false
        return try {
            val hash = sha256Hex(clean)
            db.collection("blocked_identities").document(hash).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun submitAccountAppeal(
        identityDisplay: String,
        rawEmail: String,
        reason: String
    ): Result<Unit> {
        val docRef = db.collection("account_appeals").document()
        return try {
            val uid = requireUid()
            val cleanReason = reason.trim().take(800)
            require(cleanReason.length >= 10) { "Expliquez votre demande (min 10 caractères)." }
            val hash = sha256Hex(rawEmail.ifBlank { identityDisplay })
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "identityHash" to hash,
                    "identityDisplay" to identityDisplay.trim().take(120),
                    "reason" to cleanReason,
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeAccountAppealsAdmin(): Flow<List<AccountAppeal>> =
        db.collection("account_appeals")
            .limit(50)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    AccountAppeal::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun adminResolveAccountAppeal(appeal: AccountAppeal, approve: Boolean): Result<Unit> {
        val path = "account_appeals/${appeal.id}"
        return try {
            requireUid()
            val batch = db.batch()
            batch.update(
                db.collection("account_appeals").document(appeal.id),
                mapOf("status" to if (approve) "APPROVED" else "REJECTED")
            )
            if (approve && appeal.identityHash.isNotBlank()) {
                batch.delete(db.collection("blocked_identities").document(appeal.identityHash))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
