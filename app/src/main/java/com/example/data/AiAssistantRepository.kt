package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantRepo"
private const val PRIMARY_TIMEOUT_MS = 18_000L
private const val FALLBACK_TIMEOUT_MS = 28_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiAssistantRepository {
    private val systemPrompt = content {
        text(
            """
            Tu es H.A Gaming AI, assistant officiel de HA Gaming Pro.
            Règles strictes :
            1. Recommande uniquement les jeux et tutoriels présents dans [CATALOGUE] fourni. N'invente ni jeu ni lien.
            2. Si un jeu demandé est absent, dis-le clairement et propose les alternatives les plus proches du catalogue.
            3. Réponds vite, de manière structurée, concrète et concise (français par défaut) en citant les titres exacts.
            4. Aide aussi sur PPSSPP, Vita3K, NetherSX2, RPCS3, Dolphin, Winlator (Turnip/Box64/DXVK/Vulkan) et VIP (Standard 500 FCFA, Premium 2000 FCFA sans pub, Premium Plus Max 10000 FCFA).
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel, maxTokens: Int): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                maxOutputTokens = maxTokens
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL, maxTokens = 1024)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW, maxTokens = 1536)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    fun streamReply(
        history: List<Content>,
        userPrompt: String,
        targetLanguageName: String = "Français"
    ): Flow<String> = flow {
        val localizedPrompt = "[LANGUE DE RÉPONSE OBLIGATOIRE : $targetLanguageName]\n$userPrompt"
        try {
            var emitted = false
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primaryModel.startChat(history = history)
                val buffer = StringBuilder()
                chat.sendMessageStream(localizedPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emitted = true
                        buffer.append(delta)
                        emit(buffer.toString())
                    }
                }
            }
            if (!emitted) {
                throw IllegalStateException("Réponse vide du modèle principal.")
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to gemini-4-hydrogen", e)
            streamFromFallback(history, localizedPrompt) { emit(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Non-transient AI failure", e)
                throw e
            }
            Log.w(TAG, "Primary model transient failure; falling back", e)
            streamFromFallback(history, localizedPrompt) { emit(it) }
        }
    }

    private suspend fun streamFromFallback(
        history: List<Content>,
        userPrompt: String,
        onAccumulated: suspend (String) -> Unit
    ) {
        withTimeout(FALLBACK_TIMEOUT_MS) {
            val chat = fallbackModel.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onAccumulated(buffer.toString())
                }
            }
            if (buffer.isEmpty()) {
                throw IllegalStateException("L'assistant n'a renvoyé aucun texte.")
            }
        }
    }
}
