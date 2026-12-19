package com.example.core

import android.util.Log
import com.example.R
import com.example.model.NotificationType
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class HaFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val cleanToken = token.trim().take(512)
        if (cleanToken.isEmpty()) return

        runBlocking(Dispatchers.IO) {
            withTimeoutOrNull(6000L) {
                runCatching {
                    val prefs = ThemePreferences(applicationContext)
                    prefs.saveFcmToken(cleanToken)
                    val newGames = prefs.notifNewGames.first()
                    val announcements = prefs.notifAnnouncements.first()
                    val tutorials = prefs.notifTutorials.first()

                    LocalNotificationHelper.syncFcmTopics(
                        globalEnabled = LocalNotificationHelper.hasNotificationPermission(applicationContext),
                        newGamesEnabled = newGames,
                        announcementsEnabled = announcements,
                        tutorialsEnabled = tutorials
                    )

                    val uid = FirebaseAuth.getInstance().currentUser?.uid
                    if (!uid.isNullOrBlank()) {
                        val dbId = applicationContext.getString(R.string.firestore_database_id)
                        FirebaseFirestore.getInstance(dbId)
                            .collection("users")
                            .document(uid)
                            .update(
                                mapOf(
                                    "fcmToken" to cleanToken,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                            .await()
                    }
                }.onFailure { err ->
                    Log.w("HaFcmService", "Token sync onNewToken skipped: ${err.message}")
                }
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val data = remoteMessage.data
        val title = remoteMessage.notification?.title?.takeIf { it.isNotBlank() }
            ?: data["title"]?.takeIf { it.isNotBlank() }
            ?: "H.A Gaming Pro"
        val body = remoteMessage.notification?.body?.takeIf { it.isNotBlank() }
            ?: data["body"]?.takeIf { it.isNotBlank() }
            ?: data["message"]?.takeIf { it.isNotBlank() }
            ?: "Nouveau contenu disponible dans H.A Gaming Pro."

        val typeRaw = data["type"] ?: data["category"] ?: NotificationType.ANNOUNCEMENT.name
        val type = NotificationType.fromRaw(typeRaw)

        val imageUrl = remoteMessage.notification?.imageUrl?.toString()
            ?: data["imageUrl"]
            ?: data["image"]
        val route = data["route"] ?: data["targetRoute"]
        val gameId = data["gameId"]
        val targetId = data["targetId"] ?: gameId
        val externalUrl = data["url"] ?: data["link"] ?: data["targetUrl"]

        val prefs = ThemePreferences(applicationContext)
        val (allowed, soundKey, largeImage) = runBlocking(Dispatchers.IO) {
            val isAllowed = runCatching {
                LocalNotificationHelper.shouldShowNotificationType(
                    type = type,
                    newGamesEnabled = prefs.notifNewGames.first(),
                    announcementsEnabled = prefs.notifAnnouncements.first(),
                    tutorialsEnabled = prefs.notifTutorials.first()
                )
            }.getOrDefault(true)
            val chosenSound = runCatching { prefs.notifSound.first() }.getOrDefault("SYSTEM")

            val bitmap = if (isAllowed && !imageUrl.isNullOrBlank()) {
                withTimeoutOrNull(4000L) {
                    LocalNotificationHelper.downloadNotificationBitmap(imageUrl)
                }
            } else {
                null
            }
            Triple(isAllowed, chosenSound, bitmap)
        }

        if (allowed) {
            val notifId = (remoteMessage.messageId ?: "$title$body${System.currentTimeMillis()}").hashCode()
            LocalNotificationHelper.showNotification(
                context = applicationContext,
                id = notifId,
                title = title,
                body = body,
                type = type,
                largeImage = largeImage,
                route = route,
                gameId = gameId,
                targetId = targetId,
                externalUrl = externalUrl,
                soundKey = soundKey
            )
        }
    }
}
