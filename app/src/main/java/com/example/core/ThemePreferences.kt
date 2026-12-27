package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ha_gaming_prefs")

class ThemePreferences(private val context: Context) {
    private val darkThemeKey = booleanPreferencesKey("dark_theme_enabled")
    private val themeStyleKey = stringPreferencesKey("app_theme_style")
    private val languageKey = stringPreferencesKey("app_language_code")
    private val promoDismissedKey = booleanPreferencesKey("promo_banner_dismissed")
    private val draftTitleKey = stringPreferencesKey("forum_draft_title")
    private val draftContentKey = stringPreferencesKey("forum_draft_content")

    private val notifPermissionPromptedKey = booleanPreferencesKey("notif_permission_prompted")
    private val lastNotifiedTimestampMsKey = longPreferencesKey("last_notified_timestamp_ms")
    private val notifNewGamesKey = booleanPreferencesKey("notif_topic_new_games")
    private val notifAnnouncementsKey = booleanPreferencesKey("notif_topic_announcements")
    private val notifTutorialsKey = booleanPreferencesKey("notif_topic_tutorials")
    private val notifSoundKey = stringPreferencesKey("notif_sound_key")
    private val fcmTokenKey = stringPreferencesKey("fcm_registration_token")
    private val fcmTokenUpdatedAtMsKey = longPreferencesKey("fcm_token_updated_at_ms")

    private val lastSeenNotificationsMsKey = longPreferencesKey("last_seen_notifications_ms")
    private val lastSeenHomeMsKey = longPreferencesKey("last_seen_home_ms")
    private val lastSeenGamesMsKey = longPreferencesKey("last_seen_games_ms")
    private val lastSeenForumMsKey = longPreferencesKey("last_seen_forum_ms")
    private val lastSeenTutorialsMsKey = longPreferencesKey("last_seen_tutorials_ms")
    private val lastSeenNewsMsKey = longPreferencesKey("last_seen_news_ms")
    private val lastDailyOpenDateKey = stringPreferencesKey("last_daily_open_date")
    private val welcomePushSentKey = booleanPreferencesKey("welcome_push_sent")
    private val adminAdPreviewKey = booleanPreferencesKey("admin_ad_preview_enabled")
    private val onboardingTourSeenKey = booleanPreferencesKey("onboarding_tour_seen_v26")
    private val quizDailyDateKey = stringPreferencesKey("quiz_daily_date")
    private val quizDailyCountKey = androidx.datastore.preferences.core.intPreferencesKey("quiz_daily_count")
    private val quizHighScoreKey = androidx.datastore.preferences.core.intPreferencesKey("quiz_high_score")
    private val viewedItemKeysKey = stringSetPreferencesKey("unique_viewed_item_keys")

    private val dailyLimitsDateKey = stringPreferencesKey("daily_limits_date")
    private val dailyLikesCountKey = androidx.datastore.preferences.core.intPreferencesKey("daily_limit_likes_count")
    private val dailySharesCountKey = androidx.datastore.preferences.core.intPreferencesKey("daily_limit_shares_count")
    private val dailyAiCountKey = androidx.datastore.preferences.core.intPreferencesKey("daily_limit_ai_count")
    private val dailyFavoritesCountKey = androidx.datastore.preferences.core.intPreferencesKey("daily_limit_favorites_count")
    private val dailyDownloadsCountKey = androidx.datastore.preferences.core.intPreferencesKey("daily_limit_downloads_count")
    private val dailyVisitsCountKey = androidx.datastore.preferences.core.intPreferencesKey("daily_limit_visits_count")
    private val dailyAppMinutesCountKey = androidx.datastore.preferences.core.intPreferencesKey("daily_limit_app_minutes_count")

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[darkThemeKey] ?: false
    }

    val themeStyle: Flow<AppThemeStyle> = context.dataStore.data.map { prefs ->
        val raw = prefs[themeStyleKey]
        if (raw != null) {
            AppThemeStyle.fromRaw(raw)
        } else {
            if (prefs[darkThemeKey] == true) AppThemeStyle.DARK else AppThemeStyle.LIGHT
        }
    }

    val appLanguage: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[languageKey])
    }

    val promoBannerDismissed: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[promoDismissedKey] ?: false
    }

    val forumDraft: Flow<Pair<String, String>> = context.dataStore.data.map { prefs ->
        (prefs[draftTitleKey] ?: "") to (prefs[draftContentKey] ?: "")
    }

    val notifPermissionPrompted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[notifPermissionPromptedKey] ?: false
    }

    val lastNotifiedTimestampMs: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[lastNotifiedTimestampMsKey] ?: 0L
    }

    val notifNewGames: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[notifNewGamesKey] ?: true
    }

    val notifAnnouncements: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[notifAnnouncementsKey] ?: true
    }

    val notifTutorials: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[notifTutorialsKey] ?: true
    }

    val notifSound: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[notifSoundKey] ?: "SYSTEM"
    }

    val fcmToken: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[fcmTokenKey] ?: ""
    }

    val fcmTokenUpdatedAtMs: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[fcmTokenUpdatedAtMsKey] ?: 0L
    }

    val lastSeenNotificationsMs: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[lastSeenNotificationsMsKey] ?: 0L
    }

    val lastSeenHomeMs: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[lastSeenHomeMsKey] ?: 0L
    }

    val lastSeenGamesMs: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[lastSeenGamesMsKey] ?: 0L
    }

    val lastSeenForumMs: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[lastSeenForumMsKey] ?: 0L
    }

    val lastSeenTutorialsMs: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[lastSeenTutorialsMsKey] ?: 0L
    }

    val lastSeenNewsMs: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[lastSeenNewsMsKey] ?: 0L
    }

    val lastDailyOpenDate: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[lastDailyOpenDateKey] ?: ""
    }

    val welcomePushSent: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[welcomePushSentKey] ?: false
    }

    val adminAdPreviewEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[adminAdPreviewKey] ?: false
    }

    val onboardingTourSeen: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[onboardingTourSeenKey] ?: false
    }

    val quizDailyState: Flow<Pair<String, Int>> = context.dataStore.data.map { prefs ->
        (prefs[quizDailyDateKey] ?: "") to (prefs[quizDailyCountKey] ?: 0)
    }

    val quizHighScore: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[quizHighScoreKey] ?: 0
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[darkThemeKey] = enabled
            prefs[themeStyleKey] = if (enabled) AppThemeStyle.DARK.name else AppThemeStyle.LIGHT.name
        }
    }

    suspend fun setThemeStyle(style: AppThemeStyle) {
        context.dataStore.edit { prefs ->
            prefs[themeStyleKey] = style.name
            prefs[darkThemeKey] = style.isDarkBase
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[languageKey] = language.code
        }
    }

    suspend fun setPromoBannerDismissed(dismissed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[promoDismissedKey] = dismissed
        }
    }

    suspend fun saveForumDraft(title: String, content: String) {
        context.dataStore.edit { prefs ->
            prefs[draftTitleKey] = title
            prefs[draftContentKey] = content
        }
    }

    suspend fun setNotifPermissionPrompted(prompted: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[notifPermissionPromptedKey] = prompted
        }
    }

    suspend fun setLastNotifiedTimestampMs(timestampMs: Long) {
        context.dataStore.edit { prefs ->
            val current = prefs[lastNotifiedTimestampMsKey] ?: 0L
            if (timestampMs > current) {
                prefs[lastNotifiedTimestampMsKey] = timestampMs
            }
        }
    }

    suspend fun setNotifTopics(
        newGames: Boolean? = null,
        announcements: Boolean? = null,
        tutorials: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            newGames?.let { prefs[notifNewGamesKey] = it }
            announcements?.let { prefs[notifAnnouncementsKey] = it }
            tutorials?.let { prefs[notifTutorialsKey] = it }
        }
    }

    suspend fun setNotifSound(soundKey: String) {
        context.dataStore.edit { prefs ->
            prefs[notifSoundKey] = soundKey.uppercase()
        }
    }

    suspend fun saveFcmToken(token: String) {
        val clean = token.trim()
        if (clean.isEmpty()) return
        context.dataStore.edit { prefs ->
            prefs[fcmTokenKey] = clean
            prefs[fcmTokenUpdatedAtMsKey] = System.currentTimeMillis()
        }
    }

    suspend fun markNotificationsSeen(latestTimestampMs: Long) {
        val stamp = maxOf(latestTimestampMs, System.currentTimeMillis())
        context.dataStore.edit { prefs ->
            val current = prefs[lastSeenNotificationsMsKey] ?: 0L
            if (stamp > current) prefs[lastSeenNotificationsMsKey] = stamp
        }
    }

    suspend fun markSectionSeen(routeKey: String, latestTimestampMs: Long) {
        val targetKey = when (routeKey) {
            "home" -> lastSeenHomeMsKey
            "games" -> lastSeenGamesMsKey
            "forum" -> lastSeenForumMsKey
            "tutorials" -> lastSeenTutorialsMsKey
            "news" -> lastSeenNewsMsKey
            else -> return
        }
        val stamp = maxOf(latestTimestampMs, System.currentTimeMillis())
        context.dataStore.edit { prefs ->
            val current = prefs[targetKey] ?: 0L
            if (stamp > current) prefs[targetKey] = stamp
        }
    }

    suspend fun markDailyOpenClaimed(dayKey: String) {
        context.dataStore.edit { prefs ->
            prefs[lastDailyOpenDateKey] = dayKey
        }
    }

    suspend fun setWelcomePushSent(sent: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[welcomePushSentKey] = sent
        }
    }

    suspend fun setAdminAdPreviewEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[adminAdPreviewKey] = enabled
        }
    }

    suspend fun setOnboardingTourSeen(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[onboardingTourSeenKey] = seen
        }
    }

    suspend fun recordDailyQuizQuestion(dayKey: String, increment: Int = 1) {
        context.dataStore.edit { prefs ->
            val currentDay = prefs[quizDailyDateKey] ?: ""
            val currentCount = if (currentDay == dayKey) prefs[quizDailyCountKey] ?: 0 else 0
            prefs[quizDailyDateKey] = dayKey
            prefs[quizDailyCountKey] = (currentCount + increment).coerceAtMost(5)
        }
    }

    suspend fun updateQuizHighScore(score: Int) {
        context.dataStore.edit { prefs ->
            val prev = prefs[quizHighScoreKey] ?: 0
            if (score > prev) prefs[quizHighScoreKey] = score
        }
    }

    suspend fun markItemViewedOnce(itemKey: String): Boolean {
        var isNew = false
        context.dataStore.edit { prefs ->
            val current = prefs[viewedItemKeysKey] ?: emptySet()
            if (!current.contains(itemKey)) {
                isNew = true
                prefs[viewedItemKeysKey] = (current + itemKey)
            }
        }
        return isNew
    }

    fun observeDailyLimitsUsage(todayKey: String): Flow<DailyLimitsUsage> =
        context.dataStore.data.map { prefs ->
            if ((prefs[dailyLimitsDateKey] ?: "") != todayKey) {
                DailyLimitsUsage(dayKey = todayKey)
            } else {
                DailyLimitsUsage(
                    dayKey = todayKey,
                    likes = prefs[dailyLikesCountKey] ?: 0,
                    shares = prefs[dailySharesCountKey] ?: 0,
                    aiQuestions = prefs[dailyAiCountKey] ?: 0,
                    favorites = prefs[dailyFavoritesCountKey] ?: 0,
                    downloads = prefs[dailyDownloadsCountKey] ?: 0,
                    visits = prefs[dailyVisitsCountKey] ?: 0,
                    appMinutes = prefs[dailyAppMinutesCountKey] ?: 0
                )
            }
        }

    suspend fun incrementDailyLimitCounter(todayKey: String, action: String) {
        val targetKey = when (action) {
            "likes" -> dailyLikesCountKey
            "shares" -> dailySharesCountKey
            "ai" -> dailyAiCountKey
            "favorites" -> dailyFavoritesCountKey
            "downloads" -> dailyDownloadsCountKey
            "visits" -> dailyVisitsCountKey
            "minutes" -> dailyAppMinutesCountKey
            else -> return
        }
        context.dataStore.edit { prefs ->
            val currentDay = prefs[dailyLimitsDateKey] ?: ""
            if (currentDay != todayKey) {
                prefs[dailyLimitsDateKey] = todayKey
                prefs[dailyLikesCountKey] = 0
                prefs[dailySharesCountKey] = 0
                prefs[dailyAiCountKey] = 0
                prefs[dailyFavoritesCountKey] = 0
                prefs[dailyDownloadsCountKey] = 0
                prefs[dailyVisitsCountKey] = 0
                prefs[dailyAppMinutesCountKey] = 0
            }
            val currentVal = prefs[targetKey] ?: 0
            prefs[targetKey] = currentVal + 1
        }
    }
}

data class DailyLimitsUsage(
    val dayKey: String = "",
    val likes: Int = 0,
    val shares: Int = 0,
    val aiQuestions: Int = 0,
    val favorites: Int = 0,
    val downloads: Int = 0,
    val visits: Int = 0,
    val appMinutes: Int = 0
)
