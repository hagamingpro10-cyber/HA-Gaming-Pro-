package com.example.ui.profile

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.tr
import com.example.ui.theme.VipGold

private enum class OriginalMiniGameId(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val isVipOnly: Boolean = false
) {
    DAILY_QUIZ(
        title = "Quiz Gaming Quotidien",
        subtitle = "5 nouvelles questions par jour (VIP)",
        icon = Icons.Rounded.Quiz,
        accent = Color(0xFF1D78FF),
        isVipOnly = true
    ),
    CODE_HACKER(
        title = "Code Hacker 4-Chiffres",
        subtitle = "Déchiffre le code cyber en un minimum d'essais (VIP)",
        icon = Icons.Rounded.Password,
        accent = Color(0xFF06B6D4),
        isVipOnly = true
    ),
    SIMON_MEMORY(
        title = "Simon Mémoire Pro",
        subtitle = "Mémorise et répète la séquence lumineuse sans erreur (VIP)",
        icon = Icons.Rounded.Memory,
        accent = Color(0xFF10B981),
        isVipOnly = true
    ),
    SHIELD_BREAKER(
        title = "Neon Shield Breaker",
        subtitle = "Frappe les boucliers bleus et esquive les pièges en 25s (VIP)",
        icon = Icons.Rounded.Shield,
        accent = Color(0xFFF97316),
        isVipOnly = true
    ),
    COMBO_FIGHTER(
        title = "Combo Timing Fighter",
        subtitle = "Duel de timing critique contre un boss en arène (VIP)",
        icon = Icons.Rounded.SportsMma,
        accent = Color(0xFFEF4444),
        isVipOnly = true
    ),
    PIXEL_DECODER(
        title = "Décodeur Pixel Arena",
        subtitle = "Élimine les bons pixels le plus vite possible (VIP)",
        icon = Icons.Rounded.GridView,
        accent = Color(0xFF8B5CF6),
        isVipOnly = true
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniGamesSheet(
    isVipOrAdmin: Boolean = false,
    dailyQuizUsed: Int = 0,
    onRecordQuizQuestion: () -> Unit = {},
    onOpenVip: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeGame by remember { mutableStateOf<OriginalMiniGameId?>(null) }
    LaunchedEffect(isVipOrAdmin) {
        if (!isVipOrAdmin) {
            activeGame = null
        }
    }

    BackHandler(enabled = activeGame != null) {
        activeGame = null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activeGame != null) {
                    IconButton(onClick = { activeGame = null }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("Retour"))
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = activeGame?.title ?: tr("Mini-Jeux & Quiz"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (activeGame == null) {
                            tr("Nouveaux jeux originaux • Quiz 5 questions/jour")
                        } else {
                            activeGame!!.subtitle
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("mini_games_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Fermer"))
                }
            }

            when (val current = activeGame) {
                null -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (!isVipOrAdmin) {
                        item {
                            Surface(
                                color = VipGold.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, VipGold.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        Toast.makeText(
                                            context,
                                            "Mini-Jeux & Quiz réservés aux membres VIP (Standard, Premium, Premium Plus Max) !",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        onDismiss()
                                        onOpenVip()
                                    }
                                    .testTag("mini_games_vip_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = VipGold)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            tr("Avantage réservé aux membres VIP"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = VipGold
                                        )
                                        Text(
                                            tr("Passe à un abonnement Standard, Premium ou Premium Plus Max pour débloquer tous les mini-jeux et le Quiz Gaming !"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                    items(OriginalMiniGameId.entries) { game ->
                        val locked = !isVipOrAdmin
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(
                                1.dp,
                                if (locked) VipGold.copy(alpha = 0.45f) else game.accent.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (locked) {
                                        Toast.makeText(
                                            context,
                                            "Mini-Jeux & Quiz réservés aux membres VIP (Standard, Premium, Premium Plus Max) !",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        onDismiss()
                                        onOpenVip()
                                    } else {
                                        activeGame = game
                                    }
                                }
                                .testTag("mini_game_card_${game.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = (if (locked) VipGold else game.accent).copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (locked) Icons.Rounded.Lock else game.icon,
                                            contentDescription = null,
                                            tint = if (locked) VipGold else game.accent,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = tr(game.title),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (game.isVipOnly) {
                                            Surface(color = VipGold.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                                Text(
                                                    "VIP",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = VipGold,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = tr(game.subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (game == OriginalMiniGameId.DAILY_QUIZ) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "${dailyQuizUsed.coerceAtMost(DAILY_QUIZ_LIMIT)}/$DAILY_QUIZ_LIMIT ${tr("questions utilisées aujourd'hui")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                if (locked) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = "VIP", tint = VipGold)
                                }
                            }
                        }
                    }
                }
                OriginalMiniGameId.DAILY_QUIZ -> DailyQuizGame(
                    isVipOrAdmin = isVipOrAdmin,
                    dailyQuizUsed = dailyQuizUsed,
                    onRecordQuizQuestion = onRecordQuizQuestion,
                    onOpenVip = onOpenVip
                )
                OriginalMiniGameId.CODE_HACKER -> CodeHackerMiniGame()
                OriginalMiniGameId.SIMON_MEMORY -> SimonMemoryMiniGame()
                OriginalMiniGameId.SHIELD_BREAKER -> NeonShieldBreakerMiniGame()
                OriginalMiniGameId.COMBO_FIGHTER -> ComboTimingFighterMiniGame()
                OriginalMiniGameId.PIXEL_DECODER -> PixelDecoderMiniGame()
            }
        }
    }
}
