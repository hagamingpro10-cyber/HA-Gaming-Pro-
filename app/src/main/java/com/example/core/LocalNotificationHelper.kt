package com.example.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.NotificationType
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

enum class NotificationSoundOption(
    val key: String,
    val label: String,
    val description: String,
    val rawResId: Int?,
    val isVipOnly: Boolean = false,
    val playbackRate: Float = 1.0f,
    val playbackPitch: Float = 1.0f,
    val systemRingtoneType: Int = RingtoneManager.TYPE_NOTIFICATION
) {
    SYSTEM(
        key = "SYSTEM",
        label = "Son du système",
        description = "Sonnerie de notification par défaut de ton téléphone",
        rawResId = null,
        isVipOnly = false
    ),
    CYBER(
        key = "CYBER",
        label = "H.A Cyber Chime",
        description = "Signal futuriste cristallin H.A Gaming Pro (VIP)",
        rawResId = R.raw.notif_cyber,
        isVipOnly = true
    ),
    ARCADE(
        key = "ARCADE",
        label = "Arcade Retro",
        description = "Mélodie 8-bit console rétro (VIP)",
        rawResId = R.raw.notif_arcade,
        isVipOnly = true
    ),
    CRYSTAL(
        key = "CRYSTAL",
        label = "Cristal Doux",
        description = "Alerte harmonique douce et moderne (VIP)",
        rawResId = R.raw.notif_crystal,
        isVipOnly = true
    ),
    BOSS_ALERT(
        key = "BOSS_ALERT",
        label = "Alerte Boss Cyber",
        description = "Signal grave dramatique pour les grosses sorties (VIP)",
        rawResId = R.raw.notif_cyber,
        isVipOnly = true,
        playbackRate = 0.85f,
        playbackPitch = 0.78f
    ),
    LEVEL_UP(
        key = "LEVEL_UP",
        label = "Level Up Arcade",
        description = "Jingle rapide façon montée de niveau (VIP)",
        rawResId = R.raw.notif_arcade,
        isVipOnly = true,
        playbackRate = 1.25f,
        playbackPitch = 1.22f
    ),
    VICTORY_CRYSTAL(
        key = "VICTORY_CRYSTAL",
        label = "Carillon Victoire",
        description = "Harmonie aiguë brillante réservée VIP",
        rawResId = R.raw.notif_crystal,
        isVipOnly = true,
        playbackRate = 1.15f,
        playbackPitch = 1.28f
    ),
    TURBO_PULSE(
        key = "TURBO_PULSE",
        label = "Impulsion Turbo",
        description = "Sonnerie nerveuse haute vitesse (VIP)",
        rawResId = R.raw.notif_cyber,
        isVipOnly = true,
        playbackRate = 1.32f,
        playbackPitch = 1.35f
    ),
    GOLDEN_RING(
        key = "GOLDEN_RING",
        label = "Éclat d'Or",
        description = "Tonalité prestige dorée pour membres VIP",
        rawResId = R.raw.notif_crystal,
        isVipOnly = true,
        playbackRate = 0.90f,
        playbackPitch = 1.12f
    );

    companion object {
        fun fromKey(raw: String?): NotificationSoundOption =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

object LocalNotificationHelper {
    private const val TAG = "HaFcm"

    const val CHANNEL_ID = "ha_gaming_pro_alerts"
    const val CHANNEL_GAMES_ID = "ha_gaming_new_games"
    const val CHANNEL_TUTORIALS_ID = "ha_gaming_tutorials"
    const val CHANNEL_VIP_ID = "ha_gaming_vip"

    const val EXTRA_ROUTE = "ha_route"
    const val EXTRA_GAME_ID = "ha_game_id"
    const val EXTRA_TARGET_ID = "ha_target_id"
    const val EXTRA_URL = "ha_url"
    const val EXTRA_NOTIF_TYPE = "ha_notif_type"

    const val TOPIC_ALL_USERS = "all_users"
    const val TOPIC_NEW_GAMES = "new_games"
    const val TOPIC_ANNOUNCEMENTS = "announcements"
    const val TOPIC_NEWS = "news"
    const val TOPIC_TUTORIALS = "tutorials"
    const val TOPIC_VIP_OFFERS = "vip_offers"

    val allTopicNames = listOf(
        TOPIC_ALL_USERS,
        TOPIC_NEW_GAMES,
        TOPIC_ANNOUNCEMENTS,
        TOPIC_NEWS,
        TOPIC_TUTORIALS,
        TOPIC_VIP_OFFERS
    )

    fun soundUriFor(context: Context, soundKey: String): Uri {
        val option = NotificationSoundOption.fromKey(soundKey)
        val rawId = option.rawResId
        return if (rawId != null) {
            Uri.parse("android.resource://${context.packageName}/$rawId")
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }
    }

    fun playNotificationSound(context: Context, soundKey: String) {
        val option = NotificationSoundOption.fromKey(soundKey)
        runCatching {
            val rawId = option.rawResId
            if (rawId != null) {
                val player = MediaPlayer.create(context, rawId)
                if (player != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                        (option.playbackRate != 1.0f || option.playbackPitch != 1.0f)
                    ) {
                        runCatching {
                            player.playbackParams = player.playbackParams
                                .setSpeed(option.playbackRate)
                                .setPitch(option.playbackPitch)
                        }
                    }
                    player.setOnCompletionListener { mp -> runCatching { mp.release() } }
                    player.setOnErrorListener { mp, _, _ -> runCatching { mp.release() }; true }
                    player.start()
                }
            } else {
                val uri = RingtoneManager.getDefaultUri(option.systemRingtoneType)
                RingtoneManager.getRingtone(context, uri)?.play()
            }
        }
    }

    fun playAiWelcomeSound(context: Context) {
        playNotificationSound(context, NotificationSoundOption.CRYSTAL.key)
    }

    fun channelForType(type: NotificationType?, soundKey: String = NotificationSoundOption.SYSTEM.key): String {
        val option = NotificationSoundOption.fromKey(soundKey)
        val base = when (type) {
            NotificationType.NEW_GAME, NotificationType.UPDATE -> CHANNEL_GAMES_ID
            NotificationType.TUTORIAL -> CHANNEL_TUTORIALS_ID
            NotificationType.VIP, NotificationType.ADMIN_MSG, NotificationType.FORUM_REPLY -> CHANNEL_VIP_ID
            NotificationType.ANNOUNCEMENT, NotificationType.NEWS, null -> CHANNEL_ID
        }
        return if (option == NotificationSoundOption.SYSTEM) base else "${base}_${option.key.lowercase()}"
    }

    fun ensureChannel(context: Context, soundKey: String = NotificationSoundOption.SYSTEM.key) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val option = NotificationSoundOption.fromKey(soundKey)
            val soundUri = soundUriFor(context, option.key)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val suffix = if (option == NotificationSoundOption.SYSTEM) "" else " (${option.label})"

            val channels = listOf(
                NotificationChannel(
                    channelForType(NotificationType.ANNOUNCEMENT, option.key),
                    "Alertes & Annonces$suffix",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Annonces officielles, actualités et alertes générales H.A Gaming Pro"
                    enableVibration(true)
                    enableLights(true)
                    setSound(soundUri, audioAttrs)
                },
                NotificationChannel(
                    channelForType(NotificationType.NEW_GAME, option.key),
                    "Nouveaux Jeux & Mises à jour$suffix",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Sorties de nouveaux jeux et mises à jour du catalogue"
                    enableVibration(true)
                    enableLights(true)
                    setSound(soundUri, audioAttrs)
                },
                NotificationChannel(
                    channelForType(NotificationType.TUTORIAL, option.key),
                    "Tutoriels & Guides$suffix",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Nouveaux guides vidéo PPSSPP, PS2, Winlator & APK"
                    enableVibration(true)
                    enableLights(true)
                    setSound(soundUri, audioAttrs)
                },
                NotificationChannel(
                    channelForType(NotificationType.VIP, option.key),
                    "VIP, Roue & Support$suffix",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Confirmation VIP, récompenses de roue et messages admin"
                    enableVibration(true)
                    enableLights(true)
                    setSound(soundUri, audioAttrs)
                }
            )
            manager.createNotificationChannels(channels)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    suspend fun downloadNotificationBitmap(imageUrl: String?): Bitmap? {
        val cleanUrl = imageUrl?.trim().orEmpty()
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) return null
        return withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 3500
                    readTimeout = 4000
                    instanceFollowRedirects = true
                    doInput = true
                }
                try {
                    conn.connect()
                    if (conn.responseCode !in 200..299) return@runCatching null
                    val bytes = conn.inputStream.use { input ->
                        val buffer = ByteArray(2 * 1024 * 1024)
                        var total = 0
                        while (total < buffer.size) {
                            val read = input.read(buffer, total, buffer.size - total)
                            if (read <= 0) break
                            total += read
                        }
                        if (total <= 0) null else buffer.copyOf(total)
                    } ?: return@runCatching null
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }
    }

    fun showNotification(
        context: Context,
        id: Int,
        title: String,
        body: String,
        type: NotificationType? = null,
        largeImage: Bitmap? = null,
        route: String? = null,
        gameId: String? = null,
        targetId: String? = null,
        externalUrl: String? = null,
        soundKey: String = NotificationSoundOption.SYSTEM.key
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context, soundKey)

        val resolvedRoute = route?.takeIf { it.isNotBlank() } ?: when (type) {
            NotificationType.NEW_GAME, NotificationType.UPDATE -> "games"
            NotificationType.TUTORIAL -> "tutorials"
            NotificationType.NEWS -> "news"
            NotificationType.FORUM_REPLY -> "forum"
            NotificationType.VIP -> "vip"
            NotificationType.ANNOUNCEMENT, NotificationType.ADMIN_MSG, null -> "notifications"
        }
        val resolvedTargetId = targetId?.takeIf { it.isNotBlank() } ?: gameId

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_ROUTE, resolvedRoute)
            if (!gameId.isNullOrBlank()) putExtra(EXTRA_GAME_ID, gameId)
            if (!resolvedTargetId.isNullOrBlank()) putExtra(EXTRA_TARGET_ID, resolvedTargetId)
            if (!externalUrl.isNullOrBlank()) putExtra(EXTRA_URL, externalUrl)
            if (type != null) putExtra(EXTRA_NOTIF_TYPE, type.name)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            id,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isNewGameNotif = type == NotificationType.NEW_GAME ||
            title.startsWith("[Nouveau jeu]", ignoreCase = true) ||
            title.startsWith("Nouveau jeu :", ignoreCase = true)

        val (displayTitle: CharSequence, displayBody: String) = if (isNewGameNotif) {
            val extractedGameName = title
                .replace(Regex("""^\[Nouveau jeu\]\s*""", RegexOption.IGNORE_CASE), "")
                .replace(Regex("""^Nouveau jeu\s*:\s*""", RegexOption.IGNORE_CASE), "")
                .trim()
                .takeIf {
                    it.isNotEmpty() && !it.equals("Nouveau Jeu est disponible", ignoreCase = true)
                }
            val cleanBodyBase = body
                .replace(Regex("""\s*—\s*Disponible maintenant dans le catalogue\s*!?$""", RegexOption.IGNORE_CASE), "")
                .trim()
            val finalBody = if (extractedGameName != null && !cleanBodyBase.contains(extractedGameName, ignoreCase = true)) {
                if (cleanBodyBase.isNotEmpty()) "$extractedGameName • $cleanBodyBase" else extractedGameName
            } else {
                cleanBodyBase.ifEmpty { body }
            }
            val boldTitle = android.text.SpannableString("Nouveau Jeu est disponible").apply {
                setSpan(
                    android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    0,
                    length,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            boldTitle to finalBody
        } else {
            val prefix = type?.let { "[${it.label}] " }.orEmpty()
            val t = if (prefix.isNotEmpty() && !title.startsWith("[")) "$prefix$title" else title
            t to body
        }

        val channelId = channelForType(type, soundKey)
        val soundUri = soundUriFor(context, soundKey)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_ha_gaming)
            .setColor(0xFF1D78FF.toInt())
            .setContentTitle(displayTitle)
            .setContentText(displayBody)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setSound(soundUri)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)

        if (largeImage != null) {
            builder.setLargeIcon(largeImage)
                .setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(largeImage)
                        .bigLargeIcon(null as Bitmap?)
                        .setSummaryText(displayBody)
                )
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(displayBody))
        }

        try {
            NotificationManagerCompat.from(context).notify(id, builder.build())
        } catch (_: SecurityException) {
            // Permission revoked at runtime
        }
    }

    fun shouldShowNotificationType(
        type: NotificationType,
        newGamesEnabled: Boolean,
        announcementsEnabled: Boolean,
        tutorialsEnabled: Boolean
    ): Boolean {
        return when (type) {
            NotificationType.NEW_GAME, NotificationType.UPDATE -> newGamesEnabled
            NotificationType.ANNOUNCEMENT, NotificationType.NEWS, NotificationType.ADMIN_MSG -> announcementsEnabled
            NotificationType.TUTORIAL -> tutorialsEnabled
            NotificationType.VIP, NotificationType.FORUM_REPLY -> true
        }
    }

    fun syncFcmTopics(
        globalEnabled: Boolean,
        newGamesEnabled: Boolean = true,
        announcementsEnabled: Boolean = true,
        tutorialsEnabled: Boolean = true
    ) {
        runCatching {
            val messaging = FirebaseMessaging.getInstance()
            messaging.isAutoInitEnabled = true
            if (globalEnabled) {
                messaging.subscribeToTopic(TOPIC_ALL_USERS)
                messaging.subscribeToTopic(TOPIC_VIP_OFFERS)
            } else {
                messaging.unsubscribeFromTopic(TOPIC_ALL_USERS)
                messaging.unsubscribeFromTopic(TOPIC_VIP_OFFERS)
            }
            if (globalEnabled && newGamesEnabled) {
                messaging.subscribeToTopic(TOPIC_NEW_GAMES)
            } else {
                messaging.unsubscribeFromTopic(TOPIC_NEW_GAMES)
            }
            if (globalEnabled && announcementsEnabled) {
                messaging.subscribeToTopic(TOPIC_ANNOUNCEMENTS)
                messaging.subscribeToTopic(TOPIC_NEWS)
            } else {
                messaging.unsubscribeFromTopic(TOPIC_ANNOUNCEMENTS)
                messaging.unsubscribeFromTopic(TOPIC_NEWS)
            }
            if (globalEnabled && tutorialsEnabled) {
                messaging.subscribeToTopic(TOPIC_TUTORIALS)
            } else {
                messaging.unsubscribeFromTopic(TOPIC_TUTORIALS)
            }
        }
    }

    suspend fun fetchAndSyncFcmToken(
        context: Context,
        onTokenFetched: (suspend (String) -> Unit)? = null
    ): String? {
        return try {
            val messaging = FirebaseMessaging.getInstance()
            messaging.isAutoInitEnabled = true
            val token = messaging.token.await().trim()
            if (token.isNotEmpty()) {
                ThemePreferences(context.applicationContext).saveFcmToken(token)
                onTokenFetched?.invoke(token)
                token
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Unable to fetch FCM token right now: ${e.message}")
            null
        }
    }
}
