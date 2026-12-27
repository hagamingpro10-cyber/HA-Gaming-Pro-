package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.ForumComment
import com.example.model.ForumPost
import com.example.model.ForumStatus
import com.example.model.ForumTopicType
import com.example.model.LiveChatMessage
import com.example.model.VipTier
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ForumRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Connexion requise.")

    fun observePosts(): Flow<List<ForumPost>> =
        db.collection("forum_posts")
            .limit(60)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ForumPost::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareByDescending<ForumPost> { it.status == ForumStatus.PINNED.name }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }

    fun observeComments(postId: String): Flow<List<ForumComment>> =
        db.collection("forum_posts").document(postId).collection("comments")
            .limit(80)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ForumComment::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun createPost(
        title: String,
        content: String,
        topicType: ForumTopicType,
        platformTag: String,
        authorTier: VipTier = VipTier.FREE,
        authorVerified: Boolean = false,
        relatedGame: String = "",
        externalLink: String = "",
        pollQuestion: String = "",
        pollOptions: List<String> = emptyList()
    ): Result<Unit> {
        val docRef = db.collection("forum_posts").document()
        return try {
            val uid = requireUid()
            val user = auth.currentUser!!
            val cleanTitle = title.trim().take(120)
            val cleanContent = content.trim().take(3000)
            require(cleanTitle.length >= 3) { "Le titre doit contenir au moins 3 caractères." }
            require(cleanContent.length >= 5) { "Le message doit contenir au moins 5 caractères." }

            val authorName = (user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: user.phoneNumber
                ?: "Membre").take(60)

            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to authorName,
                "authorTier" to authorTier.name,
                "authorVerified" to authorVerified,
                "topicType" to topicType.name,
                "platformTag" to platformTag.trim().ifBlank { "Android" }.take(40),
                "title" to cleanTitle,
                "content" to cleanContent,
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "viewsCount" to 0L,
                "status" to ForumStatus.OPEN.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            user.photoUrl?.toString()?.take(500)?.let { payload["authorPhotoUrl"] = it }
            relatedGame.trim().take(80).takeIf { it.isNotEmpty() }?.let { payload["relatedGame"] = it }
            externalLink.trim().take(500).takeIf { it.isNotEmpty() }?.let { payload["externalLink"] = it }
            val cleanPollQ = pollQuestion.trim().take(200)
            val cleanPollOpts = pollOptions.map { it.trim().take(80) }.filter { it.isNotEmpty() }.take(4)
            if (cleanPollQ.isNotEmpty() && cleanPollOpts.size >= 2) {
                payload["pollQuestion"] = cleanPollQ
                payload["pollOptions"] = cleanPollOpts
            }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun incrementViews(postId: String): Result<Unit> {
        val path = "forum_posts/$postId"
        return try {
            requireUid()
            db.collection("forum_posts").document(postId).update(
                mapOf(
                    "viewsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Silently ignore view tracking errors
            Result.failure(e)
        }
    }

    suspend fun toggleLike(postId: String, currentlyLiked: Boolean): Result<Unit> {
        val path = "forum_posts/$postId"
        return try {
            requireUid()
            val delta = if (currentlyLiked) -1L else 1L
            db.collection("forum_posts").document(postId).update(
                mapOf(
                    "likesCount" to FieldValue.increment(delta),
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

    suspend fun addComment(
        postId: String,
        content: String,
        replyToName: String? = null
    ): Result<Unit> {
        val commentRef = db.collection("forum_posts").document(postId)
            .collection("comments").document()
        return try {
            val uid = requireUid()
            val user = auth.currentUser!!
            val cleanContent = content.trim().take(1500)
            require(cleanContent.isNotEmpty()) { "Le commentaire ne peut pas être vide." }

            val authorName = (user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: user.phoneNumber
                ?: "Membre").take(60)

            val payload = mapOf(
                "postId" to postId,
                "authorId" to uid,
                "authorName" to authorName,
                "authorPhotoUrl" to user.photoUrl?.toString()?.take(500),
                "replyToName" to replyToName?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
                "content" to cleanContent,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val batch = db.batch()
            batch.set(commentRef, payload)
            batch.update(
                db.collection("forum_posts").document(postId),
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, commentRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val path = "forum_posts/$postId"
        return try {
            requireUid()
            db.collection("forum_posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateStatus(postId: String, status: ForumStatus): Result<Unit> {
        val path = "forum_posts/$postId"
        return try {
            requireUid()
            db.collection("forum_posts").document(postId).update(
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

    fun observeLiveChatMessages(limit: Long = 150L): Flow<List<LiveChatMessage>> =
        db.collection("live_chat_messages")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LiveChatMessage::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun sendLiveChatMessage(
        content: String,
        authorTier: VipTier = VipTier.FREE,
        authorVerified: Boolean = false
    ): Result<Unit> {
        val docRef = db.collection("live_chat_messages").document()
        return try {
            val uid = requireUid()
            val user = auth.currentUser!!
            val cleanContent = content.trim().take(500)
            require(cleanContent.isNotEmpty()) { "Le message ne peut pas être vide." }

            val authorName = (user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: user.phoneNumber
                ?: "Membre").take(60)

            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to authorName,
                "authorTier" to authorTier.name,
                "authorVerified" to authorVerified,
                "content" to cleanContent,
                "createdAt" to FieldValue.serverTimestamp()
            )
            user.photoUrl?.toString()?.take(500)?.let { payload["authorPhotoUrl"] = it }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteLiveChatMessage(messageId: String): Result<Unit> {
        val path = "live_chat_messages/$messageId"
        return try {
            requireUid()
            db.collection("live_chat_messages").document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
