package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.AppNotification
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.NotificationType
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

class NewsAndNotificationRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Connexion requise.")

    fun observePublishedNews(): Flow<List<NewsArticle>> =
        db.collection("news")
            .whereEqualTo("published", true)
            .limit(40)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    NewsArticle::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllNewsAdmin(): Flow<List<NewsArticle>> =
        db.collection("news")
            .limit(80)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    NewsArticle::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeNotifications(userId: String): Flow<List<AppNotification>> =
        db.collection("notifications")
            .whereIn("targetUserId", listOf("ALL", userId))
            .limit(40)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AppNotification::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun adminPublishNews(
        title: String,
        category: NewsCategory,
        summary: String,
        content: String,
        coverImageKey: String,
        externalUrl: String = "",
        published: Boolean = true
    ): Result<Unit> {
        val docRef = db.collection("news").document()
        return try {
            val uid = requireUid()
            val user = auth.currentUser!!
            val cleanTitle = title.trim().take(140)
            val cleanSummary = summary.trim().take(300)
            val cleanContent = content.trim().take(5000)
            require(cleanTitle.length >= 3) { "Titre trop court (min 3 caractères)." }
            require(cleanSummary.length >= 5) { "Résumé trop court (min 5 caractères)." }
            require(cleanContent.length >= 10) { "Contenu trop court (min 10 caractères)." }

            val payload = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "category" to category.name,
                "summary" to cleanSummary,
                "content" to cleanContent,
                "coverImageKey" to coverImageKey.ifBlank { "img_hero_gaming" }.take(180000),
                "authorName" to (user.displayName ?: "Admin H.A").take(60),
                "authorId" to uid,
                "viewsCount" to 0L,
                "published" to published,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            externalUrl.trim().take(500).takeIf { it.isNotEmpty() }?.let {
                payload["externalUrl"] = it
            }
            docRef.set(payload).await()
            if (published) {
                runCatching {
                    val notifType = if (category == NewsCategory.ANNONCE || category == NewsCategory.EVENEMENT) {
                        NotificationType.ANNOUNCEMENT
                    } else {
                        NotificationType.NEWS
                    }
                    val notifPayload = mutableMapOf<String, Any>(
                        "title" to cleanTitle.take(120),
                        "body" to cleanSummary.take(500),
                        "type" to notifType.name,
                        "targetUserId" to "ALL",
                        "targetRoute" to "news",
                        "targetId" to docRef.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    externalUrl.trim().take(500).takeIf { it.isNotEmpty() }?.let {
                        notifPayload["targetUrl"] = it
                    }
                    db.collection("notifications").document().set(notifPayload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminSetNewsPublished(articleId: String, published: Boolean): Result<Unit> {
        val path = "news/$articleId"
        return try {
            requireUid()
            db.collection("news").document(articleId).update(
                mapOf(
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementNewsViews(articleId: String): Result<Unit> {
        return try {
            requireUid()
            db.collection("news").document(articleId).update(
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

    suspend fun adminDeleteNews(articleId: String): Result<Unit> {
        val path = "news/$articleId"
        return try {
            requireUid()
            db.collection("news").document(articleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSendNotification(
        title: String,
        body: String,
        type: NotificationType,
        targetUserId: String = "ALL",
        targetRoute: String = "",
        targetId: String = "",
        targetUrl: String = ""
    ): Result<Unit> {
        val docRef = db.collection("notifications").document()
        return try {
            requireUid()
            val cleanTitle = title.trim().take(120)
            val cleanBody = body.trim().take(500)
            require(cleanTitle.length >= 2) { "Titre de notification trop court." }
            require(cleanBody.length >= 2) { "Message de notification trop court." }

            val defaultRoute = when (type) {
                NotificationType.NEW_GAME, NotificationType.UPDATE -> "games"
                NotificationType.TUTORIAL -> "tutorials"
                NotificationType.NEWS -> "news"
                NotificationType.FORUM_REPLY -> "forum"
                NotificationType.VIP -> "vip"
                NotificationType.ANNOUNCEMENT, NotificationType.ADMIN_MSG -> "news"
            }

            val payload = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "body" to cleanBody,
                "type" to type.name,
                "targetUserId" to targetUserId.ifBlank { "ALL" }.take(128),
                "targetRoute" to targetRoute.trim().ifBlank { defaultRoute }.take(40),
                "createdAt" to FieldValue.serverTimestamp()
            )
            targetId.trim().take(128).takeIf { it.isNotEmpty() }?.let { payload["targetId"] = it }
            targetUrl.trim().take(500).takeIf { it.isNotEmpty() }?.let { payload["targetUrl"] = it }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }
}
