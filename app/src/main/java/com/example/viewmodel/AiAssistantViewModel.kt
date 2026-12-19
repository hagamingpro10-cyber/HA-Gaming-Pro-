package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.data.AiAssistantRepository
import com.example.model.AiConversationSummary
import com.example.model.ChatMessage
import com.example.model.GameItem
import com.example.model.TutorialItem
import com.example.model.VipTier
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AiAssistantViewModel(
    private val repository: AiAssistantRepository = AiAssistantRepository()
) : ViewModel() {

    private companion object {
        const val TAG = "AiAssistantVM"
        const val WELCOME_TEXT =
            "Salutations Gamer ! Je suis H.A Gaming AI.\n\nJe m'appuie uniquement sur le catalogue réel HA Gaming Pro et les caractéristiques réelles de ton téléphone pour t'aider : jeux compatibles, réglages PPSSPP/Dolphin/PS2/Winlator, erreurs et tutoriels."
    }

    private val conversationHistoryMap = mutableMapOf<String, MutableList<Content>>()
    private val initialId = "conv_initial"

    private val _conversations = MutableStateFlow(
        listOf(
            AiConversationSummary(
                id = initialId,
                title = "Nouvelle discussion",
                updatedAtMillis = System.currentTimeMillis(),
                messages = listOf(
                    ChatMessage(
                        id = "welcome_ai",
                        isUser = false,
                        text = WELCOME_TEXT
                    )
                )
            )
        )
    )
    val conversations: StateFlow<List<AiConversationSummary>> = _conversations.asStateFlow()

    private val _activeConversationId = MutableStateFlow(initialId)
    val activeConversationId: StateFlow<String> = _activeConversationId.asStateFlow()

    private val _messages = MutableStateFlow(_conversations.value.first().messages)
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun startNewConversation() {
        if (_isStreaming.value) return
        val newId = "conv_${UUID.randomUUID().toString().take(8)}"
        val initialMessages = listOf(
            ChatMessage(
                id = "welcome_$newId",
                isUser = false,
                text = WELCOME_TEXT
            )
        )
        val summary = AiConversationSummary(
            id = newId,
            title = "Nouvelle conversation",
            updatedAtMillis = System.currentTimeMillis(),
            messages = initialMessages
        )
        _conversations.value = listOf(summary) + _conversations.value
        _activeConversationId.value = newId
        _messages.value = initialMessages
        _errorMessage.value = null
    }

    fun selectConversation(conversationId: String) {
        if (_isStreaming.value) return
        val found = _conversations.value.firstOrNull { it.id == conversationId } ?: return
        _activeConversationId.value = conversationId
        _messages.value = found.messages
        _errorMessage.value = null
    }

    fun sendMessage(
        prompt: String,
        deviceContext: String? = null,
        gamesCatalog: List<GameItem> = emptyList(),
        tutorialsCatalog: List<TutorialItem> = emptyList(),
        userTier: VipTier = VipTier.FREE,
        targetLanguage: AppLanguage = AppLanguage.FR
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty() || _isStreaming.value) return

        val convId = _activeConversationId.value
        val history = conversationHistoryMap.getOrPut(convId) { mutableListOf() }

        _errorMessage.value = null
        val userMsgId = UUID.randomUUID().toString()
        val aiMsgId = UUID.randomUUID().toString()

        val updatedWithPending = _messages.value +
            ChatMessage(id = userMsgId, isUser = true, text = cleanPrompt) +
            ChatMessage(id = aiMsgId, isUser = false, text = "", isStreaming = true)
        _messages.value = updatedWithPending
        syncActiveConversation(convId, cleanPrompt, updatedWithPending)

        val queryTokens = cleanPrompt.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 }
        val rankedGames = gamesCatalog.sortedByDescending { game ->
            val hay = "${game.title} ${game.category} ${game.shortDescription}".lowercase()
            var score = if (game.featured) 2 else 0
            queryTokens.forEach { tok -> if (tok in hay) score += 5 }
            score
        }.take(14)

        val rankedTutorials = tutorialsCatalog.sortedByDescending { tuto ->
            val hay = "${tuto.title} ${tuto.resolvedCategory().label}".lowercase()
            queryTokens.count { tok -> tok in hay }
        }.take(6)

        val catalogSection = buildString {
            appendLine("[CATALOGUE : ${gamesCatalog.size} jeux, ${tutorialsCatalog.size} tutos]")
            if (rankedGames.isNotEmpty()) {
                appendLine("JEUX :")
                rankedGames.forEach { g ->
                    appendLine("- ${g.title} [${g.category} | ${g.fileSize} | ${g.minSpecs} | ${g.resolvedRequiredTier().label}]")
                }
            }
            if (rankedTutorials.isNotEmpty()) {
                appendLine("TUTOS :")
                rankedTutorials.forEach { t ->
                    appendLine("- ${t.title} (${t.resolvedCategory().label})")
                }
            }
        }

        val enrichedPrompt = buildString {
            appendLine("[VIP: ${userTier.label}]")
            if (!deviceContext.isNullOrBlank()) {
                appendLine("[Appareil: $deviceContext]")
            }
            append(catalogSection)
            append("Demande : ")
            append(cleanPrompt)
        }

        viewModelScope.launch {
            _isStreaming.value = true
            var latestReply = ""
            try {
                repository.streamReply(
                    history = history.toList(),
                    userPrompt = enrichedPrompt,
                    targetLanguageName = targetLanguage.nativeName
                )
                    .collect { accumulated ->
                        latestReply = accumulated
                        val streamingList = _messages.value.map { msg ->
                            if (msg.id == aiMsgId) msg.copy(text = accumulated, isStreaming = true)
                            else msg
                        }
                        _messages.value = streamingList
                    }

                val matchedIds = findMatchedGameIds(latestReply, cleanPrompt, gamesCatalog)
                val finishedList = _messages.value.map { msg ->
                    if (msg.id == aiMsgId) {
                        msg.copy(
                            text = latestReply,
                            isStreaming = false,
                            matchedGameIds = matchedIds
                        )
                    } else msg
                }
                _messages.value = finishedList
                syncActiveConversation(convId, cleanPrompt, finishedList)

                if (latestReply.isNotBlank()) {
                    history.add(content("user") { text(cleanPrompt) })
                    history.add(content("model") { text(latestReply) })
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI request timed out after fallback", e)
                removePendingPlaceholder(aiMsgId)
                _errorMessage.value = "Délai dépassé pour la réponse IA. Veuillez réessayer."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Assistant failure", e)
                removePendingPlaceholder(aiMsgId)
                _errorMessage.value = e.localizedMessage
                    ?: "Erreur de connexion à l'assistant IA."
            } finally {
                _isStreaming.value = false
            }
        }
    }

    private fun findMatchedGameIds(
        reply: String,
        prompt: String,
        gamesCatalog: List<GameItem>
    ): List<String> {
        if (gamesCatalog.isEmpty()) return emptyList()
        val combinedLower = (reply + " " + prompt).lowercase()
        val exactMatches = gamesCatalog.filter { game ->
            val shortTitle = game.title.substringBefore("—").trim().lowercase()
            game.title.lowercase() in reply.lowercase() ||
                (shortTitle.length >= 4 && shortTitle in reply.lowercase())
        }.map { it.id }

        if (exactMatches.isNotEmpty()) return exactMatches.distinct().take(4)

        return gamesCatalog.filter { game ->
            game.category.lowercase() in combinedLower
        }.take(2).map { it.id }
    }

    private fun syncActiveConversation(
        convId: String,
        latestPrompt: String,
        messages: List<ChatMessage>
    ) {
        _conversations.value = _conversations.value.map { conv ->
            if (conv.id == convId) {
                val updatedTitle = if (conv.title.startsWith("Nouvelle")) {
                    latestPrompt.take(36)
                } else conv.title
                conv.copy(
                    title = updatedTitle,
                    updatedAtMillis = System.currentTimeMillis(),
                    messages = messages
                )
            } else conv
        }
    }

    private fun removePendingPlaceholder(aiMsgId: String) {
        val cleaned = _messages.value.filterNot { it.id == aiMsgId && it.text.isBlank() }
            .map { if (it.id == aiMsgId) it.copy(isStreaming = false) else it }
        _messages.value = cleaned
    }

    fun clearConversation() {
        startNewConversation()
    }
}
