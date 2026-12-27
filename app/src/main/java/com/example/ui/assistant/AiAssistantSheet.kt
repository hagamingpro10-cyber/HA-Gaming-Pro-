package com.example.ui.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.DeviceCompatibilityHelper
import com.example.core.LocalAppLanguage
import com.example.core.LocalAppStrings
import com.example.core.tr
import com.example.core.trDynamic
import com.example.model.ChatMessage
import com.example.model.GameItem
import com.example.model.TutorialItem
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.ui.components.CategoryPill
import com.example.ui.components.GameCoverImage
import com.example.ui.theme.VipGold
import com.example.viewmodel.AiAssistantViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantSheet(
    userProfile: UserProfile?,
    isAdmin: Boolean = false,
    gamesCatalog: List<GameItem> = emptyList(),
    tutorialsCatalog: List<TutorialItem> = emptyList(),
    initialPrompt: String? = null,
    dailyQuestionLimit: Long = 0L,
    dailyQuestionsUsed: Int = 0,
    onConsumeAiQuestion: () -> Boolean = { true },
    onOpenGame: (GameItem) -> Unit = {},
    onOpenVip: () -> Unit = {},
    onDismiss: () -> Unit,
    aiViewModel: AiAssistantViewModel = viewModel()
) {
    val strings = LocalAppStrings.current
    val appLanguage = LocalAppLanguage.current
    val context = LocalContext.current
    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val conversations by aiViewModel.conversations.collectAsStateWithLifecycle()
    val activeConvId by aiViewModel.activeConversationId.collectAsStateWithLifecycle()
    val isStreaming by aiViewModel.isStreaming.collectAsStateWithLifecycle()
    val errorMessage by aiViewModel.errorMessage.collectAsStateWithLifecycle()

    var input by remember { mutableStateOf(initialPrompt ?: "") }
    val listState = rememberLazyListState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val userTier = userProfile?.resolvedTier() ?: VipTier.FREE
    val canAccessAi = isAdmin || userTier != VipTier.FREE

    var realDeviceContext by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(userProfile) {
        val hw = withContext(Dispatchers.IO) {
            DeviceCompatibilityHelper.detectRealHardware(context)
        }
        realDeviceContext = "${hw.modelName}, SoC ${hw.processor}, RAM ${hw.ramLabel}, GPU ${hw.gpuRenderer}, ${hw.androidVersion}, Stockage ${hw.freeStorageLabel}, Pass ${userTier.label}"
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .imePadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.aiTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = realDeviceContext?.take(58) ?: tr("Catalogue réel & analyse appareil"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!isAdmin && dailyQuestionLimit > 0L && canAccessAi) {
                    Surface(
                        color = if (dailyQuestionsUsed >= dailyQuestionLimit) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Text(
                            text = "$dailyQuestionsUsed / $dailyQuestionLimit",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (dailyQuestionsUsed >= dailyQuestionLimit) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (canAccessAi) {
                    IconButton(
                        onClick = { aiViewModel.startNewConversation() },
                        modifier = Modifier.testTag("ai_clear_button")
                    ) {
                        Icon(Icons.Rounded.AddComment, contentDescription = tr("Nouvelle conversation"))
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("ai_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Fermer"))
                }
            }

            if (!canAccessAi) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 24.dp, vertical = 32.dp)
                        .testTag("ai_vip_lock_state"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = VipGold.copy(alpha = 0.16f),
                        shape = CircleShape,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = VipGold,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = tr("Assistant IA réservé aux VIP"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = tr("Activez un pass Standard, Premium ou Premium Plus Max pour profiter de l'assistant IA, des réglages d'émulateurs et des recommandations de jeux selon votre appareil."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenVip()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VipGold,
                            contentColor = Color(0xFF1F1600)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_vip_upgrade_button")
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Débloquer avec un pass VIP"), fontWeight = FontWeight.Bold)
                    }
                }
                return@Column
            }

            // Conversation History Chips
            if (conversations.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    conversations.forEach { conv ->
                        CategoryPill(
                            label = conv.title,
                            selected = conv.id == activeConvId,
                            onClick = { aiViewModel.selectConversation(conv.id) }
                        )
                    }
                }
            }

            // Quick Prompt Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickPrompts = listOf(
                    tr("Quels jeux du catalogue tournent sur mon téléphone ?"),
                    tr("Configurer Winlator sans lag"),
                    tr("Optimiser PPSSPP 60 FPS"),
                    tr("Différences entre les pass VIP")
                )
                quickPrompts.forEach { suggestion ->
                    AssistChip(
                        onClick = {
                            if (!onConsumeAiQuestion()) return@AssistChip
                            aiViewModel.sendMessage(
                                prompt = suggestion,
                                deviceContext = realDeviceContext,
                                gamesCatalog = gamesCatalog,
                                tutorialsCatalog = tutorialsCatalog,
                                userTier = userTier,
                                targetLanguage = appLanguage
                            )
                        },
                        label = {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }

            // Chat list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val matchedGames = remember(msg.matchedGameIds, gamesCatalog) {
                        msg.matchedGameIds.mapNotNull { id -> gamesCatalog.firstOrNull { it.id == id } }
                    }
                    ChatBubble(
                        message = msg,
                        matchedGames = matchedGames,
                        onOpenGame = { game ->
                            onDismiss()
                            onOpenGame(game)
                        }
                    )
                }
            }

            if (userTier == VipTier.FREE) {
                Surface(
                    color = VipGold.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable {
                            onDismiss()
                            onOpenVip()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, null, tint = VipGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr("Passez à Premium pour débloquer tous les réglages VIP et jouer sans publicité."),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text(tr("Posez votre question gaming...")) },
                    singleLine = false,
                    maxLines = 3,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = {
                        if (!canAccessAi) return@Surface
                        val toSend = input.trim()
                        if (toSend.isNotEmpty() && !isStreaming) {
                            if (!onConsumeAiQuestion()) return@Surface
                            input = ""
                            aiViewModel.sendMessage(
                                prompt = toSend,
                                deviceContext = realDeviceContext,
                                gamesCatalog = gamesCatalog,
                                tutorialsCatalog = tutorialsCatalog,
                                userTier = userTier,
                                targetLanguage = appLanguage
                            )
                        }
                    },
                    enabled = input.isNotBlank() && !isStreaming,
                    shape = CircleShape,
                    color = if (input.isNotBlank() && !isStreaming) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isStreaming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = tr("Envoyer"),
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    matchedGames: List<GameItem>,
    onOpenGame: (GameItem) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (message.isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            modifier = Modifier.widthIn(max = 316.dp)
        ) {
            if (message.text.isEmpty() && message.isStreaming) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("Analyse du catalogue & de ton appareil..."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = if (message.id.startsWith("welcome_")) tr(message.text) else message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        if (!message.isUser && matchedGames.isNotEmpty() && !message.isStreaming) {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                matchedGames.forEach { game ->
                    Card(
                        onClick = { onOpenGame(game) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.width(196.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GameCoverImage(
                                imageKey = game.coverImageKey,
                                contentDescription = game.title,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = trDynamic(game.title),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${game.category} • ${game.fileSize}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
