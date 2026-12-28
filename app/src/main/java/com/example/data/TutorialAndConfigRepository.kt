package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.AppPublicConfig
import com.example.model.AppReport
import com.example.model.GameItem
import com.example.model.ReportStatus
import com.example.model.ReportType
import com.example.model.TutorialCategory
import com.example.model.TutorialItem
import com.example.model.UserDownloadRecord
import com.example.model.UserFavorite
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TutorialAndConfigRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Connexion requise.")

    // --- Tutorials (Rule-to-code parity: published == true for regular users) ---
    fun observePublishedTutorials(): Flow<List<TutorialItem>> =
        db.collection("tutorials")
            .whereEqualTo("published", true)
            .limit(40)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    TutorialItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllTutorialsAdmin(): Flow<List<TutorialItem>> =
        db.collection("tutorials")
            .limit(80)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    TutorialItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun adminSaveTutorial(
        existingId: String?,
        title: String,
        category: TutorialCategory,
        description: String,
        content: String,
        coverImageKey: String,
        youtubeUrl: String,
        published: Boolean
    ): Result<Unit> {
        val docRef = if (existingId.isNullOrBlank()) {
            db.collection("tutorials").document()
        } else {
            db.collection("tutorials").document(existingId)
        }
        return try {
            val uid = requireUid()
            val cleanTitle = title.trim().take(140)
            val cleanDesc = description.trim().take(400)
            val cleanContent = content.trim().take(6000)
            require(cleanTitle.length >= 3) { "Titre trop court (min 3 caractères)." }
            require(cleanDesc.length >= 5) { "Description trop courte (min 5 caractères)." }
            require(cleanContent.length >= 10) { "Contenu trop court (min 10 caractères)." }

            val payload = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "category" to category.name,
                "description" to cleanDesc,
                "content" to cleanContent,
                "coverImageKey" to coverImageKey.ifBlank { "img_game_retro" }.take(180000),
                "published" to published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            youtubeUrl.trim().take(500).takeIf { it.isNotEmpty() }?.let {
                payload["youtubeUrl"] = it
            }
            if (existingId.isNullOrBlank()) {
                payload["authorId"] = uid
                payload["viewsCount"] = 0L
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
                if (published) {
                    runCatching {
                        val notifPayload = mutableMapOf<String, Any>(
                            "title" to "Nouveau tutoriel : $cleanTitle".take(120),
                            "body" to "${category.label} — $cleanDesc".take(500),
                            "type" to com.example.model.NotificationType.TUTORIAL.name,
                            "targetUserId" to "ALL",
                            "targetRoute" to "tutorial",
                            "targetId" to docRef.id,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                        youtubeUrl.trim().take(500).takeIf { it.isNotEmpty() }?.let {
                            notifPayload["targetUrl"] = it
                        }
                        db.collection("notifications").document().set(notifPayload).await()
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

    suspend fun incrementTutorialViews(tutorialId: String): Result<Unit> {
        return try {
            requireUid()
            db.collection("tutorials").document(tutorialId).update(
                mapOf(
                    "viewsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminDeleteTutorial(tutorialId: String): Result<Unit> {
        val path = "tutorials/$tutorialId"
        return try {
            requireUid()
            db.collection("tutorials").document(tutorialId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Reports (Rule-to-code parity: reporterId == uid for regular users) ---
    fun observeUserReports(userId: String): Flow<List<AppReport>> =
        db.collection("reports")
            .whereEqualTo("reporterId", userId)
            .limit(30)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AppReport::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllReportsAdmin(): Flow<List<AppReport>> =
        db.collection("reports")
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AppReport::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun submitReport(
        reportType: ReportType,
        targetId: String,
        targetTitle: String,
        reason: String
    ): Result<Unit> {
        val docRef = db.collection("reports").document()
        return try {
            val uid = requireUid()
            val user = auth.currentUser!!
            val cleanReason = reason.trim().take(1000)
            require(cleanReason.length >= 3) { "Veuillez préciser le motif (min 3 caractères)." }

            val reporterName = (user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: user.phoneNumber
                ?: "Membre").take(60)

            val payload = mapOf(
                "reporterId" to uid,
                "reporterName" to reporterName,
                "reportType" to reportType.name,
                "targetId" to targetId.ifBlank { "general" }.take(128),
                "targetTitle" to targetTitle.ifBlank { "HA Gaming Pro" }.take(140),
                "reason" to cleanReason,
                "status" to ReportStatus.OPEN.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateReportStatus(reportId: String, status: ReportStatus): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            requireUid()
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to status.name,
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

    // --- User Favorites & Download History ---
    fun observeFavorites(userId: String): Flow<List<UserFavorite>> =
        db.collection("users").document(userId).collection("favorites")
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    UserFavorite::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun toggleFavorite(game: GameItem, currentlyFavorite: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/favorites/${game.id}"
        return try {
            val validUid = requireUid()
            val ref = db.collection("users").document(validUid)
                .collection("favorites").document(game.id)
            if (currentlyFavorite) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "gameId" to game.id,
                        "title" to game.title.take(100),
                        "category" to game.category.take(40),
                        "coverImageKey" to game.coverImageKey.take(500),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFavoriteById(gameId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/favorites/$gameId"
        return try {
            val validUid = requireUid()
            db.collection("users").document(validUid)
                .collection("favorites").document(gameId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeDownloadHistory(userId: String): Flow<List<UserDownloadRecord>> =
        db.collection("users").document(userId).collection("downloads")
            .limit(50)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    UserDownloadRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.downloadedAt ?: Timestamp(0, 0) }
            }

    // --- Public App Config (/app_config/public) ---
    fun observePublicConfig(): Flow<AppPublicConfig> =
        db.collection("app_config").document("public")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(
                        AppPublicConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: AppPublicConfig()
                } else {
                    AppPublicConfig()
                }
            }

    suspend fun adminSavePublicConfig(config: AppPublicConfig): Result<Unit> {
        val path = "app_config/public"
        return try {
            requireUid()
            val payload = mapOf(
                "playStoreUrl" to config.playStoreUrl.trim().take(500),
                "appStoreUrl" to config.appStoreUrl.trim().take(500),
                "whatsappUrl" to config.whatsappUrl.trim().take(500),
                "facebookUrl" to config.facebookUrl.trim().take(500),
                "telegramUrl" to config.telegramUrl.trim().take(500),
                "whatsappChannelUrl" to config.whatsappChannelUrl.trim().take(500),
                "youtubeUrl" to config.youtubeUrl.trim().take(500),
                "tiktokUrl" to config.tiktokUrl.trim().take(500),
                "discordUrl" to config.discordUrl.trim().take(500),
                "instagramUrl" to config.instagramUrl.trim().take(500),
                "supportEmail" to config.supportEmail.trim().take(120),
                "bankName" to config.bankName.trim().take(100),
                "bankAccountHolder" to config.bankAccountHolder.trim().take(100),
                "bankIban" to config.bankIban.trim().take(100),
                "orangeMoneyNumber" to config.orangeMoneyNumber.trim().take(40),
                "orangeMoneyUssd" to config.orangeMoneyUssd.trim().take(30),
                "mtnMomoNumber" to config.mtnMomoNumber.trim().take(40),
                "mtnMomoUssd" to config.mtnMomoUssd.trim().take(30),
                "moovMoneyNumber" to config.moovMoneyNumber.trim().take(40),
                "moovMoneyUssd" to config.moovMoneyUssd.trim().take(30),
                "waveNumber" to config.waveNumber.trim().take(40),
                "wavePaymentUrl" to config.wavePaymentUrl.trim().take(500),
                "paypalPaymentUrl" to config.paypalPaymentUrl.trim().take(500),
                "cardCheckoutUrl" to config.cardCheckoutUrl.trim().take(500),
                "googlePayUrl" to config.googlePayUrl.trim().take(500),
                "guestModeEnabled" to config.guestModeEnabled,
                "wheelEnabled" to config.wheelEnabled,
                "wheelSpinsPer24h" to config.wheelSpinsPer24h.coerceIn(1L, 5L),
                "slackChannelLabel" to config.slackChannelLabel.trim().take(80),
                "slackPaymentsEnabled" to config.slackPaymentsEnabled,
                "slackNewUsersEnabled" to config.slackNewUsersEnabled,
                "slackReportsEnabled" to config.slackReportsEnabled,
                "slackNewGamesEnabled" to config.slackNewGamesEnabled,
                "adsEnabled" to config.adsEnabled,
                "adNetworkProvider" to "ADMOB",
                "admobBannerUnitId" to config.admobBannerUnitId.trim().ifBlank { "ca-app-pub-3940256099942544/9214589741" }.take(80),
                "pointsDailyOpen" to config.pointsDailyOpen.coerceIn(0L, 100L),
                "pointsLikeGame" to config.pointsLikeGame.coerceIn(0L, 100L),
                "pointsShareGame" to config.pointsShareGame.coerceIn(0L, 100L),
                "pointsFavoriteGame" to config.pointsFavoriteGame.coerceIn(0L, 100L),
                "pointsDownloadGame" to config.pointsDownloadGame.coerceIn(0L, 100L),
                "pointsReviewGame" to config.pointsReviewGame.coerceIn(0L, 100L),
                "pointsForumPost" to config.pointsForumPost.coerceIn(0L, 100L),
                "dailyLimitLikes" to config.dailyLimitLikes.coerceIn(0L, 10_000L),
                "dailyLimitShares" to config.dailyLimitShares.coerceIn(0L, 10_000L),
                "dailyLimitAiQuestions" to config.dailyLimitAiQuestions.coerceIn(0L, 10_000L),
                "dailyLimitFavorites" to config.dailyLimitFavorites.coerceIn(0L, 10_000L),
                "dailyLimitDownloads" to config.dailyLimitDownloads.coerceIn(0L, 10_000L),
                "dailyLimitVisits" to config.dailyLimitVisits.coerceIn(0L, 10_000L),
                "dailyLimitAppMinutes" to config.dailyLimitAppMinutes.coerceIn(0L, 1_440L),
                "badgeTiers" to config.badgeTiers
                    .sortedBy { it.minPoints }
                    .take(12)
                    .map { tier ->
                        mapOf(
                            "title" to tier.title.trim().ifBlank { "Badge" }.take(32),
                            "minPoints" to tier.minPoints.coerceIn(0L, 1000000L),
                            "colorHex" to tier.colorHex
                        )
                    },
                "subscriptionPlans" to config.subscriptionPlans
                    .take(20)
                    .map { plan ->
                        mapOf(
                            "id" to plan.id.trim().ifBlank { "custom_${System.currentTimeMillis()}" }.take(60),
                            "label" to plan.label.trim().ifBlank { "Formule VIP" }.take(40),
                            "baseTier" to plan.resolvedBaseTier().name,
                            "priceFcfa" to plan.priceFcfa.coerceIn(1L, 1_000_000L),
                            "durationDays" to plan.durationDays.coerceIn(1L, 3650L),
                            "enabledPaymentProviders" to plan.resolvedProviders().map { it.name },
                            "unlockedPerks" to plan.unlockedPerks.map { it.trim().take(160) }.filter { it.isNotEmpty() }.take(20),
                            "limitedPerks" to plan.limitedPerks.map { it.trim().take(160) }.filter { it.isNotEmpty() }.take(20),
                            "enabled" to plan.enabled,
                            "isBuiltIn" to plan.isBuiltIn
                        )
                    },
                "customPlayModes" to config.customPlayModes.map { it.trim().take(40) }.filter { it.isNotEmpty() }.distinct().take(15),
                "customGenres" to config.customGenres.map { it.trim().take(40) }.filter { it.isNotEmpty() }.distinct().take(25),
                "customPlatforms" to config.customPlatforms.map { it.trim().take(40) }.filter { it.isNotEmpty() }.distinct().take(25),
                "draftGameIds" to config.draftGameIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(500),
                "hiddenSocialPlatforms" to config.hiddenSocialPlatforms.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(20),
                "customSocialLinks" to config.customSocialLinks
                    .filter { it.name.isNotBlank() && it.url.isNotBlank() }
                    .take(20)
                    .map { link ->
                        mapOf(
                            "id" to link.id.ifBlank { "soc_${link.name.lowercase().replace(Regex("[^a-z0-9]"), "_")}" }.take(40),
                            "name" to link.name.trim().take(40),
                            "url" to link.url.trim().take(500)
                        )
                    },
                "adsterraEnabled" to config.adsterraEnabled,
                "adsterraBannerCode" to config.adsterraBannerCode.trim().take(6000),
                "adsterraNativeBannerCode" to config.adsterraNativeBannerCode.trim().take(6000),
                "adsterraSocialBarCode" to config.adsterraSocialBarCode.trim().take(6000),
                "adsterraPopunderCode" to config.adsterraPopunderCode.trim().take(6000),
                "adsterraDirectLinkUrl" to config.adsterraDirectLinkUrl.trim().take(500),
                "adsterraRedirectOnClick" to config.adsterraRedirectOnClick,
                "monetagEnabled" to config.monetagEnabled,
                "monetagBannerCode" to config.monetagBannerCode.trim().take(6000),
                "monetagNativeBannerCode" to config.monetagNativeBannerCode.trim().take(6000),
                "monetagSocialBarCode" to config.monetagSocialBarCode.trim().take(6000),
                "monetagPopunderCode" to config.monetagPopunderCode.trim().take(6000),
                "monetagDirectLinkUrl" to config.monetagDirectLinkUrl.trim().take(500),
                "monetagRedirectOnClick" to config.monetagRedirectOnClick,
                "updateEnabled" to config.updateEnabled,
                "recommendedVersion" to config.recommendedVersion.trim().ifBlank { "2.9.16" }.take(30),
                "updateUrl" to config.updateUrl.trim().take(500),
                "updateMessageMode" to if (config.updateMessageMode.equals("CUSTOM", ignoreCase = true)) "CUSTOM" else "AUTO",
                "updateCustomMessage" to config.updateCustomMessage.trim().take(600),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("public").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
