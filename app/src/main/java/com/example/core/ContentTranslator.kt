package com.example.core

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

object AppContentTranslator {
    private const val TAG = "AppContentTranslator"
    private const val PREFS_NAME = "ha_content_translations_v1"
    private const val MAX_BATCH_SIZE = 12

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val queueMutex = Mutex()
    private val pendingByLang = mutableMapOf<AppLanguage, LinkedHashSet<String>>()
    private val scheduledLangs = mutableSetOf<AppLanguage>()
    private val failedAttempts = mutableMapOf<String, Int>()

    private var prefs: SharedPreferences? = null

    private val _cache = MutableStateFlow<Map<String, String>>(emptyMap())
    val cache: StateFlow<Map<String, String>> = _cache.asStateFlow()

    private val batchSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "i" to Schema.integer(description = "Input index"),
                        "t" to Schema.string(description = "Translated text")
                    )
                ),
                description = "Translated list matching input indices"
            )
        )
    )

    private val translatorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = batchSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        val restored = HashMap<String, String>()
        p.all.forEach { (k, v) ->
            if (v is String && v.isNotBlank()) {
                restored[k] = v
            }
        }
        if (restored.isNotEmpty()) {
            _cache.value = restored
        }
    }

    fun cacheKey(lang: AppLanguage, text: String): String = "${lang.code}|$text"

    fun enqueueBatch(texts: List<String>, targetLang: AppLanguage) {
        if (targetLang == AppLanguage.FR) return
        val filtered = texts.map { it.trim() }.filter { shouldTranslate(it, targetLang) }
        if (filtered.isEmpty()) return

        scope.launch {
            var shouldSchedule = false
            queueMutex.withLock {
                val snapshot = _cache.value
                val bucket = pendingByLang.getOrPut(targetLang) { linkedSetOf() }
                filtered.forEach { item ->
                    val key = cacheKey(targetLang, item)
                    if (!snapshot.containsKey(key) && (failedAttempts[key] ?: 0) < 2) {
                        bucket.add(item)
                    }
                }
                if (bucket.isNotEmpty() && scheduledLangs.add(targetLang)) {
                    shouldSchedule = true
                }
            }
            if (shouldSchedule) {
                delay(75L)
                processQueue(targetLang)
            }
        }
    }

    private fun shouldTranslate(text: String, targetLang: AppLanguage): Boolean {
        if (targetLang == AppLanguage.FR) return false
        if (text.length < 2) return false
        if (text.all { !it.isLetter() }) return false
        if (text.startsWith("http://") || text.startsWith("https://")) return false
        // Skip pure technical size/version tokens like "1.4 Go", "v2.0", "60 FPS"
        if (Regex("^[vV]?\\d+([.,]\\d+)?\\s*(Mo|Go|MB|GB|FPS|Hz|%)?$").matches(text)) return false
        if (lookupStaticTranslation(text, targetLang) != null) return false
        return true
    }

    private suspend fun processQueue(targetLang: AppLanguage) {
        while (true) {
            val batch: List<String> = queueMutex.withLock {
                val bucket = pendingByLang[targetLang]
                if (bucket.isNullOrEmpty()) {
                    scheduledLangs.remove(targetLang)
                    return
                }
                val taken = bucket.take(MAX_BATCH_SIZE)
                bucket.removeAll(taken.toSet())
                taken
            }

            if (batch.isNotEmpty()) {
                translateBatchWithGemini(batch, targetLang)
            }
        }
    }

    private suspend fun translateBatchWithGemini(batch: List<String>, targetLang: AppLanguage) {
        val payload = JSONArray()
        batch.forEachIndexed { idx, txt ->
            payload.put(JSONObject().apply {
                put("i", idx)
                put("s", txt)
            })
        }

        val prompt = """
            Translate every item "s" into natural ${targetLang.nativeName} (ISO language code: ${targetLang.code}) for a mobile/console gaming store app ("HA Gaming Pro").
            Rules:
            - Translate titles, subtitles, genres, compatibility notes, specs, descriptions, tutorials, and UI text completely into ${targetLang.nativeName}.
            - For well-known game brand names (e.g. GTA, Naruto, God of War, FIFA, Dragon Ball, Zelda, PPSSPP, Dolphin, Winlator, Vita3K, Android, iOS, PSP, PS2, PS3, PS Vita, Nintendo Switch), keep or adapt the title naturally in ${targetLang.nativeName} (for example translating subtitles, descriptors, editions, or French words inside the title, and transliterating only when standard for ${targetLang.nativeName}).
            - Keep formatting, numbers, and emojis accurate. Never omit an item.
            Input JSON:
            $payload
        """.trimIndent()

        try {
            val response = withTimeout(20_000L) {
                translatorModel.generateContent(prompt)
            }
            val rawJson = response.text?.trim().orEmpty()
            if (rawJson.isBlank()) return

            val root = JSONObject(rawJson)
            val itemsArray = root.optJSONArray("items") ?: return
            val updates = HashMap<String, String>()

            for (idx in 0 until itemsArray.length()) {
                val entry = itemsArray.optJSONObject(idx) ?: continue
                val i = entry.optInt("i", -1)
                val translated = entry.optString("t", "").trim()
                if (i in batch.indices && translated.isNotBlank()) {
                    val original = batch[i]
                    updates[cacheKey(targetLang, original)] = translated
                }
            }

            if (updates.isNotEmpty()) {
                val merged = _cache.value.toMutableMap()
                merged.putAll(updates)
                _cache.value = merged
                prefs?.edit()?.apply {
                    updates.forEach { (k, v) -> putString(k, v) }
                }?.apply()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Translation batch error for ${targetLang.code}: ${e.message}")
            batch.forEach { item ->
                val key = cacheKey(targetLang, item)
                failedAttempts[key] = (failedAttempts[key] ?: 0) + 1
            }
        }
    }
}

@Composable
fun trDynamic(rawText: String): String {
    val lang = LocalAppLanguage.current
    if (lang == AppLanguage.FR || rawText.isBlank()) return rawText

    val trimmed = rawText.trim()
    lookupStaticTranslation(trimmed, lang)?.let { return it }

    val cache by AppContentTranslator.cache.collectAsState()
    val key = AppContentTranslator.cacheKey(lang, trimmed)
    val cached = cache[key]
    if (!cached.isNullOrBlank()) return cached

    LaunchedEffect(lang.code, trimmed) {
        AppContentTranslator.enqueueBatch(listOf(trimmed), lang)
    }
    return rawText
}

@Composable
fun trDynamicList(items: List<String>): List<String> {
    val lang = LocalAppLanguage.current
    if (lang == AppLanguage.FR || items.isEmpty()) return items

    val cache by AppContentTranslator.cache.collectAsState()
    LaunchedEffect(lang.code, items) {
        AppContentTranslator.enqueueBatch(items, lang)
    }
    return items.map { item ->
        val trimmed = item.trim()
        lookupStaticTranslation(trimmed, lang)
            ?: cache[AppContentTranslator.cacheKey(lang, trimmed)]
            ?: item
    }
}
