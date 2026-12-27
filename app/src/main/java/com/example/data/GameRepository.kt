package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.GameCategory
import com.example.model.GameCategoryItem
import com.example.model.GameItem
import com.example.model.GameReview
import com.example.model.PlayMode
import com.example.model.VipTier
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToLong

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Connexion requise.")

    fun observeCategories(): Flow<List<GameCategoryItem>> =
        db.collection("game_categories")
            .limit(40)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    GameCategoryItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareBy<GameCategoryItem> { it.orderIndex }
                        .thenBy { it.name.lowercase() }
                )
            }

    suspend fun adminSaveCategory(
        existingId: String?,
        name: String,
        iconImageKey: String,
        bannerImageKey: String,
        orderIndex: Long
    ): Result<Unit> {
        val cleanName = name.trim().take(40)
        val safeId = existingId?.takeIf { it.isNotBlank() } ?: run {
            val slug = cleanName.lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "cat_${System.currentTimeMillis()}" }
                .take(48)
            "cat_$slug"
        }
        val docRef = db.collection("game_categories").document(safeId)
        return try {
            requireUid()
            require(cleanName.isNotEmpty()) { "Nom de catégorie requis." }
            val payload = mutableMapOf<String, Any>(
                "name" to cleanName,
                "iconImageKey" to iconImageKey.trim().take(180000),
                "bannerImageKey" to bannerImageKey.trim().take(200000),
                "orderIndex" to orderIndex.coerceIn(0L, 1000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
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

    suspend fun adminDeleteCategory(categoryId: String): Result<Unit> {
        val path = "game_categories/$categoryId"
        return try {
            requireUid()
            db.collection("game_categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeGames(): Flow<List<GameItem>> =
        db.collection("games")
            .limit(150)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    GameItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareByDescending<GameItem> { it.featured }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }

    fun observeReviews(gameId: String): Flow<List<GameReview>> =
        db.collection("games").document(gameId).collection("reviews")
            .limit(50)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    GameReview::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeLikedGameIds(userId: String): Flow<Set<String>> =
        db.collection("users").document(userId).collection("liked_games")
            .snapshots()
            .map { snapshot -> snapshot.documents.map { it.id }.toSet() }

    suspend fun toggleGameLike(game: GameItem, currentlyLiked: Boolean): Result<Boolean> {
        val path = "games/${game.id}"
        return try {
            val uid = requireUid()
            val gameRef = db.collection("games").document(game.id)
            val likeRef = db.collection("users").document(uid).collection("liked_games").document(game.id)
            val snap = gameRef.get().await()
            val currentLikes = (snap.getLong("likesCount") ?: 0L).coerceAtLeast(0L)
            val batch = db.batch()
            if (currentlyLiked) {
                batch.delete(likeRef)
                if (currentLikes > 0L) {
                    batch.update(
                        gameRef,
                        mapOf(
                            "likesCount" to (currentLikes - 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "gameId" to game.id,
                        "likedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    gameRef,
                    mapOf(
                        "likesCount" to (currentLikes + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(!currentlyLiked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordGameShare(game: GameItem): Result<Unit> {
        val path = "games/${game.id}"
        return try {
            requireUid()
            db.collection("games").document(game.id).update(
                mapOf(
                    "sharesCount" to FieldValue.increment(1L),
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

    suspend fun incrementGameViews(gameId: String): Result<Unit> {
        return try {
            requireUid()
            db.collection("games").document(gameId).update(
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

    suspend fun recordDownload(game: GameItem, chosenUrl: String = game.downloadUrl): Result<Unit> {
        val path = "games/${game.id}"
        return try {
            val uid = requireUid()
            val batch = db.batch()
            batch.update(
                db.collection("games").document(game.id),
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
                    "gameId" to game.id,
                    "title" to game.title.take(100),
                    "category" to game.category.take(40),
                    "version" to game.version.take(30),
                    "downloadUrl" to chosenUrl.ifBlank { game.downloadUrl }.take(500),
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

    suspend fun submitReview(
        game: GameItem,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "games/${game.id}/reviews/${uid ?: "unauthenticated"}"
        return try {
            val validUid = requireUid()
            val user = auth.currentUser!!
            val cleanComment = comment.trim().take(1000)
            require(cleanComment.isNotEmpty()) { "Veuillez saisir un commentaire." }
            val clampedRating = rating.coerceIn(1, 5).toLong()

            val reviewRef = db.collection("games").document(game.id)
                .collection("reviews").document(validUid)
            val existingReview = reviewRef.get().await()

            val authorName = (user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: user.phoneNumber
                ?: "Joueur").take(60)

            val batch = db.batch()
            if (existingReview.exists()) {
                val oldRating = existingReview.getLong("rating") ?: clampedRating
                batch.update(
                    reviewRef,
                    mapOf(
                        "rating" to clampedRating,
                        "comment" to cleanComment,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val count = game.ratingCount.coerceAtLeast(1L)
                val newAvg = (((game.ratingAvg * count) - oldRating + clampedRating) / count)
                    .coerceIn(0.0, 5.0)
                val roundedAvg = (newAvg * 10.0).roundToLong() / 10.0
                batch.update(
                    db.collection("games").document(game.id),
                    mapOf(
                        "ratingAvg" to roundedAvg,
                        "ratingCount" to count,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val payload = mapOf(
                    "gameId" to game.id,
                    "authorId" to validUid,
                    "authorName" to authorName,
                    "authorPhotoUrl" to user.photoUrl?.toString()?.take(500),
                    "rating" to clampedRating,
                    "comment" to cleanComment,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                batch.set(reviewRef, payload)

                val newCount = game.ratingCount + 1L
                val newAvg = (((game.ratingAvg * game.ratingCount) + clampedRating) / newCount)
                    .coerceIn(0.0, 5.0)
                val roundedAvg = (newAvg * 10.0).roundToLong() / 10.0
                batch.update(
                    db.collection("games").document(game.id),
                    mapOf(
                        "ratingAvg" to roundedAvg,
                        "ratingCount" to newCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveGame(
        existingId: String?,
        title: String,
        categoryName: String,
        coverImageKey: String,
        bannerImageKey: String = "",
        screenshotKeys: List<String> = emptyList(),
        shortDescription: String,
        fullDescription: String,
        features: List<String>,
        fileSize: String,
        version: String,
        minSpecs: String,
        recommendedSpecs: String,
        compatibility: String,
        minRamGb: Long? = null,
        recRamGb: Long? = null,
        minAndroidSdk: Long? = null,
        requiredStorageGb: Long? = null,
        playMode: PlayMode,
        playModeRaw: String = playMode.name,
        genre: String = "",
        platformLabel: String = "",
        downloadUrl: String,
        downloadLinks: List<com.example.model.GameDownloadLink> = emptyList(),
        archivePassword: String = "",
        installVideoUrl: String = "",
        installTutorial: String,
        requiredTier: VipTier,
        featured: Boolean,
        published: Boolean = true
    ): Result<String> {
        val docRef = if (existingId.isNullOrBlank()) {
            db.collection("games").document()
        } else {
            db.collection("games").document(existingId)
        }
        return try {
            val uid = requireUid()
            val cleanTitle = title.trim().take(100)
            val cleanCategory = categoryName.trim().ifBlank { GameCategory.ANDROID.label }.take(40)
            require(cleanTitle.isNotEmpty()) { "Titre requis." }
            val cleanLinks = downloadLinks
                .mapNotNull { link ->
                    val cleanLinkUrl = link.url.trim().take(500)
                    if (cleanLinkUrl.isBlank()) null
                    else mapOf(
                        "label" to link.label.trim().ifBlank { "Lien de téléchargement" }.take(60),
                        "url" to cleanLinkUrl
                    )
                }
                .take(8)
            val cleanUrl = downloadUrl.trim().take(500)
                .ifBlank { cleanLinks.firstOrNull()?.get("url").orEmpty() }
            require(cleanUrl.isNotEmpty()) { "Au moins un lien de téléchargement est requis." }
            val normalizedLinks = cleanLinks.ifEmpty {
                listOf(mapOf("label" to "Téléchargement principal", "url" to cleanUrl))
            }

            val cleanCover = coverImageKey.ifBlank { "img_game_action" }.take(180000)
            val cleanBanner = bannerImageKey.trim().take(200000)
            val cleanShots = screenshotKeys.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
                .ifEmpty { listOf(cleanCover) }

            val base = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "category" to cleanCategory,
                "coverImageKey" to cleanCover,
                "bannerImageKey" to cleanBanner,
                "screenshotKeys" to cleanShots,
                "shortDescription" to shortDescription.trim().ifBlank { cleanTitle }.take(240),
                "fullDescription" to fullDescription.trim().ifBlank { cleanTitle }.take(3000),
                "features" to features.map { it.trim() }.filter { it.isNotEmpty() }.take(15),
                "fileSize" to fileSize.trim().ifBlank { "1.0 Go" }.take(40),
                "version" to version.trim().ifBlank { "v1.0" }.take(30),
                "minSpecs" to minSpecs.trim().ifBlank { "4 Go RAM" }.take(400),
                "recommendedSpecs" to recommendedSpecs.trim().ifBlank { "8 Go RAM" }.take(400),
                "compatibility" to compatibility.trim().ifBlank { "Android 10+" }.take(300),
                "playMode" to playModeRaw.trim().ifBlank { playMode.name }.take(40),
                "genre" to genre.trim().take(40),
                "platformLabel" to platformLabel.trim().take(40),
                "downloadUrl" to cleanUrl,
                "downloadLinks" to normalizedLinks,
                "archivePassword" to archivePassword.trim().take(120),
                "installVideoUrl" to installVideoUrl.trim().take(500),
                "installTutorial" to installTutorial.trim().ifBlank { "Suivez les instructions du package." }.take(3000),
                "requiredTier" to requiredTier.name,
                "featured" to featured,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            minRamGb?.coerceIn(1L, 128L)?.let { base["minRamGb"] = it }
            recRamGb?.coerceIn(1L, 128L)?.let { base["recRamGb"] = it }
            minAndroidSdk?.coerceIn(21L, 40L)?.let { base["minAndroidSdk"] = it }
            requiredStorageGb?.coerceIn(0L, 500L)?.let { base["requiredStorageGb"] = it }

            if (existingId.isNullOrBlank()) {
                base["ratingAvg"] = 0.0
                base["ratingCount"] = 0L
                base["downloadCount"] = 0L
                base["likesCount"] = 0L
                base["sharesCount"] = 0L
                base["viewsCount"] = 0L
                base["createdBy"] = uid
                base["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(base).await()
                if (published) {
                    runCatching {
                        db.collection("notifications").document().set(
                            mapOf(
                                "title" to "Nouveau jeu : $cleanTitle".take(120),
                                "body" to "$cleanCategory • ${fileSize.trim().ifBlank { "1.0 Go" }} — Disponible maintenant dans le catalogue !".take(500),
                                "type" to com.example.model.NotificationType.NEW_GAME.name,
                                "targetUserId" to "ALL",
                                "targetRoute" to "game",
                                "targetId" to docRef.id,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            } else {
                docRef.update(base).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteGame(gameId: String): Result<Unit> {
        val cleanId = gameId.trim()
        if (cleanId.isEmpty()) {
            return Result.failure(IllegalArgumentException("ID du jeu invalide ou manquant."))
        }
        val path = "games/$cleanId"
        return try {
            requireUid()
            db.collection("games").document(cleanId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminRestoreMissingCategories(): Result<Int> {
        val path = "game_categories"
        return try {
            requireUid()
            val snapshot = db.collection(path).get(Source.SERVER).await()
            val existingIds = snapshot.documents.map { it.id }.toSet()
            val existingByLowerName = snapshot.documents.associateBy { doc ->
                (doc.getString("name") ?: "").trim().lowercase()
            }
            val batch = db.batch()
            var restoredCount = 0
            SeedCatalog.buildInitialGameCategories().forEach { (docId, payload) ->
                val catName = (payload["name"] as? String).orEmpty().trim()
                val lower = catName.lowercase()
                val existingDoc = existingByLowerName[lower]
                if (!existingIds.contains(docId) && existingDoc == null) {
                    batch.set(db.collection(path).document(docId), payload)
                    restoredCount++
                } else if (existingDoc != null) {
                    val currentBanner = existingDoc.getString("bannerImageKey").orEmpty().trim()
                    if (currentBanner.isEmpty()) {
                        val defaultBanner = (payload["bannerImageKey"] as? String).orEmpty()
                        if (defaultBanner.isNotBlank()) {
                            batch.update(
                                existingDoc.reference,
                                mapOf(
                                    "bannerImageKey" to defaultBanner,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                            restoredCount++
                        }
                    }
                }
            }
            if (restoredCount > 0) {
                batch.commit().await()
            }
            Result.success(restoredCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteSeedGames(knownIds: List<String> = emptyList()): Result<Int> {
        return try {
            val uid = requireUid()
            val seedIds = SeedCatalog.buildInitialGames(uid).map { it.first }.toSet()
            val targetIds = try {
                val snapshot = db.collection("games").get(Source.SERVER).await()
                snapshot.documents.map { it.id }.filter { it in seedIds }
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                knownIds.filter { it in seedIds }.distinct()
            }
            if (targetIds.isEmpty()) {
                return Result.success(0)
            }
            targetIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { docId -> batch.delete(db.collection("games").document(docId)) }
                batch.commit().await()
            }
            Result.success(targetIds.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "games")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteAllGames(knownIds: List<String> = emptyList()): Result<Int> {
        return try {
            requireUid()
            val targetIds = try {
                val snapshot = db.collection("games").get(Source.SERVER).await()
                snapshot.documents.map { it.id }
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                knownIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            }
            if (targetIds.isEmpty()) {
                return Result.success(0)
            }
            targetIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { docId -> batch.delete(db.collection("games").document(docId)) }
                batch.commit().await()
            }
            Result.success(targetIds.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "games")
            Result.failure(e)
        }
    }

    suspend fun verifyGamesOnServer(): Result<Pair<Int, Int>> {
        return try {
            val uid = requireUid()
            val seedIds = SeedCatalog.buildInitialGames(uid).map { it.first }.toSet()
            val snapshot = db.collection("games").get(Source.SERVER).await()
            val demoCount = snapshot.documents.count { it.id in seedIds }
            val realCount = snapshot.size() - demoCount
            Result.success(realCount to demoCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "games")
            Result.failure(e)
        }
    }

    suspend fun adminSeedCatalogIfEmpty(): Result<Boolean> {
        return try {
            val uid = requireUid()
            var seededSomething = false

            val restoredCats = adminRestoreMissingCategories().getOrDefault(0)
            if (restoredCats > 0) {
                seededSomething = true
            }

            // Always verify against the real Firestore server (never empty offline cache)
            val existingGames = db.collection("games").limit(1).get(Source.SERVER).await()
            if (existingGames.metadata.isFromCache) {
                return Result.failure(IllegalStateException("Serveur Firestore injoignable. Réessayez avec une meilleure connexion."))
            }
            if (!existingGames.isEmpty) {
                val existingTutorials = db.collection("tutorials").limit(1).get(Source.SERVER).await()
                if (!existingTutorials.metadata.isFromCache && existingTutorials.isEmpty) {
                    val tutBatch = db.batch()
                    SeedCatalog.buildInitialTutorials(uid).forEach { (id, payload) ->
                        tutBatch.set(db.collection("tutorials").document(id), payload)
                    }
                    tutBatch.commit().await()
                    return Result.success(true)
                }
                return Result.success(seededSomething)
            }
            val batch = db.batch()
            SeedCatalog.buildInitialGames(uid).forEach { (id, payload) ->
                batch.set(db.collection("games").document(id), payload)
            }
            SeedCatalog.buildInitialNews(uid).forEach { (id, payload) ->
                batch.set(db.collection("news").document(id), payload)
            }
            SeedCatalog.buildInitialTutorials(uid).forEach { (id, payload) ->
                batch.set(db.collection("tutorials").document(id), payload)
            }
            val (notifId, notifPayload) = SeedCatalog.buildWelcomeNotification()
            batch.set(db.collection("notifications").document(notifId), notifPayload)
            batch.commit().await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "games")
            Result.failure(e)
        }
    }
}
