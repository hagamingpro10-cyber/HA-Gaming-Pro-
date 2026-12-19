package com.example.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Grid4x4
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.tr
import com.example.core.trDynamic
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class MiniGameId(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
) {
    QUIZ_GAMING(
        title = "Quiz Gaming Pro",
        subtitle = "12 questions sur les consoles, émulateurs & grands classiques",
        icon = Icons.Rounded.Quiz,
        accent = Color(0xFF1D78FF)
    ),
    CYBER_COMBAT(
        title = "Cyber Combat Arena",
        subtitle = "Affronte 3 boss en duel tactique (Attaque, Parade, Furie)",
        icon = Icons.Rounded.LocalFireDepartment,
        accent = Color(0xFFEF4444)
    ),
    ACTION_STRIKE(
        title = "Action Boss Blitz",
        subtitle = "Élimine les vagues d'ennemis en 25s tout en évitant les pièges",
        icon = Icons.Rounded.FlashOn,
        accent = Color(0xFF06B6D4)
    ),
    COMBAT_DUEL(
        title = "Duel Réflexe Samurai",
        subtitle = "Dégaine à l'instant exact du signal pour gagner 3 manches",
        icon = Icons.Rounded.Shield,
        accent = Color(0xFFF59E0B)
    ),
    MEMORY_CARD(
        title = "Memory Gaming",
        subtitle = "Retrouve les 8 paires d'icônes gaming en un minimum de coups",
        icon = Icons.Rounded.Psychology,
        accent = Color(0xFF10B981)
    ),
    AIM_TAP(
        title = "Réflexe Aim Tap",
        subtitle = "Touche les cibles le plus vite possible en 20 secondes",
        icon = Icons.Rounded.TouchApp,
        accent = Color(0xFFF97316)
    ),
    ARCADE_2048(
        title = "2048 Arcade",
        subtitle = "Fusionne les tuiles pour atteindre 2048 et battre ton record",
        icon = Icons.Rounded.Grid4x4,
        accent = Color(0xFF8B5CF6)
    ),
    TURBO_DRIFT_RACING(
        title = "Turbo Neon Racing",
        subtitle = "Course 3 voies à pleine vitesse : esquive les bolides et active le Nitro",
        icon = Icons.Rounded.DirectionsCar,
        accent = Color(0xFF3B82F6)
    ),
    SHADOW_BRAWLER_COMBAT(
        title = "Shadow Street Fighter",
        subtitle = "Combat de rue en 3 rounds : Jab, Uppercut, Esquive & Coup Spécial",
        icon = Icons.Rounded.SportsMma,
        accent = Color(0xFFE11D48)
    ),
    MOTO_NITRO_GP(
        title = "Nitro Moto Combat GP",
        subtitle = "Course moto combat : change de voie, frappe les rivaux et prends les turbos",
        icon = Icons.Rounded.TwoWheeler,
        accent = Color(0xFF10B981)
    )
}

private data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

private val gamingQuizQuestions = listOf(
    QuizQuestion(
        question = "Quel émulateur est la référence sur Android pour jouer aux jeux PSP ?",
        options = listOf("Dolphin", "PPSSPP", "Winlator", "Vita3K"),
        correctIndex = 1,
        explanation = "PPSSPP permet d'exécuter les ISO PSP en HD et 60 FPS sur Android."
    ),
    QuizQuestion(
        question = "Quelle application Android permet d'exécuter des jeux PC Windows (.exe) localement ?",
        options = listOf("Winlator", "AetherSX2", "Yuzu", "RetroArch"),
        correctIndex = 0,
        explanation = "Winlator utilise Wine + Box86/Box64 pour lancer des jeux PC sur Snapdragon."
    ),
    QuizQuestion(
        question = "Quel format de fichier image disque est le plus courant pour les jeux PSP et PS2 ?",
        options = listOf(".IPA", ".APK", ".ISO", ".DMG"),
        correctIndex = 2,
        explanation = "Les sauvegardes de jeux PSP et PS2 utilisent généralement le format .ISO ou .CSO."
    ),
    QuizQuestion(
        question = "Quel moteur d'émulation fait tourner la Nintendo GameCube et la Wii sur Android ?",
        options = listOf("Dolphin Emulator", "PCSX2", "RPCS3", "Mupen64"),
        correctIndex = 0,
        explanation = "Dolphin émule la GameCube et la Wii avec rendu Vulkan ou OpenGL ES."
    ),
    QuizQuestion(
        question = "Dans GTA V, comment s'appellent les trois protagonistes jouables ?",
        options = listOf(
            "CJ, Tommy, Niko",
            "Michael, Franklin, Trevor",
            "Arthur, John, Dutch",
            "Leon, Chris, Jill"
        ),
        correctIndex = 1,
        explanation = "Michael De Santa, Franklin Clinton et Trevor Philips forment le trio de GTA V."
    ),
    QuizQuestion(
        question = "Quelle quantité de RAM est recommandée pour lancer des jeux Nintendo Switch ou Winlator ?",
        options = listOf("1 Go RAM", "2 Go RAM", "8 Go RAM ou plus", "512 Mo RAM"),
        correctIndex = 2,
        explanation = "Les émulateurs Switch et PC demandent idéalement 8 Go de RAM et un bon GPU."
    ),
    QuizQuestion(
        question = "Quel célèbre jeu d'action met en scène Kratos dans la mythologie nordique ?",
        options = listOf("God of War", "Elden Ring", "Devil May Cry", "Sekiro"),
        correctIndex = 0,
        explanation = "Kratos explore Midgard avec son fils Atreus dans God of War."
    ),
    QuizQuestion(
        question = "Quelle API graphique offre souvent les meilleures performances sur Android récent ?",
        options = listOf("DirectX 9", "Vulkan", "Glide", "Metal"),
        correctIndex = 1,
        explanation = "Vulkan réduit la charge CPU et améliore les FPS sur PPSSPP, Dolphin et Switch."
    ),
    QuizQuestion(
        question = "Quel émulateur est dédié aux jeux PlayStation Vita sur Android ?",
        options = listOf("Vita3K", "NetherSX2", "Citra", "PPSSPP"),
        correctIndex = 0,
        explanation = "Vita3K est le premier émulateur expérimental PS Vita fonctionnel sur Android."
    ),
    QuizQuestion(
        question = "Dans The Legend of Zelda, qui est le héros jouable vêtu d'une tunique ?",
        options = listOf("Zelda", "Ganon", "Link", "Mario"),
        correctIndex = 2,
        explanation = "Link est le héros principal qui sauve Hyrule et la princesse Zelda."
    ),
    QuizQuestion(
        question = "Quel fichier supplémentaire est indispensable pour lancer la plupart des émulateurs PS2 ?",
        options = listOf("Un fichier BIOS légitime", "Un lecteur DVD USB", "Une carte Wi-Fi 6", "Un compte Xbox"),
        correctIndex = 0,
        explanation = "Les émulateurs PS2 nécessitent un BIOS extrait de sa propre console."
    ),
    QuizQuestion(
        question = "Quel jeu de football permet d'éditer les équipes, maillots et transferts sur PPSSPP ?",
        options = listOf("FIFA / FC Mod PSP", "Gran Turismo", "Tekken 6", "Ridge Racer"),
        correctIndex = 0,
        explanation = "Les mods FC / eFootball sur PPSSPP mettent à jour effectifs, kits et stades."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniGamesSheet(
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeGame by remember { mutableStateOf<MiniGameId?>(null) }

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
                .fillMaxHeight(0.9f)
                .padding(horizontal = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activeGame != null) {
                    IconButton(
                        onClick = { activeGame = null },
                        modifier = Modifier.testTag("mini_game_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("Retour aux mini-jeux"))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeGame?.let { tr(it.title) } ?: tr("Mini-Jeux & Quiz Gaming"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activeGame?.let { tr(it.subtitle) } ?: "${MiniGameId.entries.size} ${tr("mini-jeux hors ligne intégrés dans H.A Gaming Pro")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_mini_games_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Fermer"))
                }
            }

            when (activeGame) {
                null -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(MiniGameId.entries, key = { it.name }) { game ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, game.accent.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { activeGame = game }
                                    .testTag("mini_game_card_${game.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = game.accent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.size(52.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = game.icon,
                                                contentDescription = tr(game.title),
                                                tint = game.accent,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr(game.title),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = tr(game.subtitle),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = tr("Jouer"),
                                        tint = game.accent
                                    )
                                }
                            }
                        }
                    }
                }
                MiniGameId.QUIZ_GAMING -> QuizGamingMiniGame()
                MiniGameId.CYBER_COMBAT -> CyberCombatArenaMiniGame()
                MiniGameId.ACTION_STRIKE -> ActionBossBlitzMiniGame()
                MiniGameId.COMBAT_DUEL -> CombatReflexDuelMiniGame()
                MiniGameId.MEMORY_CARD -> MemoryGamingMiniGame()
                MiniGameId.AIM_TAP -> ReflexTapMiniGame()
                MiniGameId.ARCADE_2048 -> Arcade2048MiniGame()
                MiniGameId.TURBO_DRIFT_RACING -> TurboNeonRacingMiniGame()
                MiniGameId.SHADOW_BRAWLER_COMBAT -> ShadowStreetFighterMiniGame()
                MiniGameId.MOTO_NITRO_GP -> NitroMotoCombatMiniGame()
            }
        }
    }
}

@Composable
private fun QuizGamingMiniGame() {
    var questions by remember { mutableStateOf(gamingQuizQuestions.shuffled()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val total = questions.size
    val current = questions.getOrNull(currentIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (finished) trDynamic("Résultat final") else "${trDynamic("Question")} ${currentIndex + 1} / $total",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${tr("Score")} : $score • ${trDynamic("Série")} : ${streak}x • ${trDynamic("Record")} : $bestScore",
                style = MaterialTheme.typography.labelMedium,
                color = VipGold,
                fontWeight = FontWeight.Bold
            )
        }

        LinearProgressIndicator(
            progress = { if (finished) 1f else (currentIndex + 1).toFloat() / total.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        if (finished || current == null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, VipGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = VipGold,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "$score / $total ${trDynamic("bonnes réponses")}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = trDynamic(
                            when {
                                score >= 10 -> "Expert Légendaire ! Tu maîtrises l'univers gaming et émulation."
                                score >= 7 -> "Très beau score ! Tu connais bien les classiques et émulateurs."
                                else -> "Bon début ! Rejoue pour battre ton record."
                            }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            questions = gamingQuizQuestions.shuffled()
                            currentIndex = 0
                            selectedOption = null
                            score = 0
                            streak = 0
                            finished = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_replay_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, null)
                        Spacer(Modifier.width(8.dp))
                        Text(trDynamic("Rejouer une partie"))
                    }
                }
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = trDynamic(current.question),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }

            current.options.forEachIndexed { idx, option ->
                val isAnswered = selectedOption != null
                val isCorrect = idx == current.correctIndex
                val isChosen = idx == selectedOption
                val cardBg = when {
                    !isAnswered -> MaterialTheme.colorScheme.surfaceContainer
                    isCorrect -> SuccessGreen.copy(alpha = 0.2f)
                    isChosen -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                    else -> MaterialTheme.colorScheme.surfaceContainer
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    isCorrect -> SuccessGreen
                    isChosen -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                }

                Surface(
                    color = cardBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isAnswered) {
                            selectedOption = idx
                            if (idx == current.correctIndex) {
                                score++
                                streak++
                                if (score > bestScore) bestScore = score
                            } else {
                                streak = 0
                            }
                        }
                        .testTag("quiz_option_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${'A' + idx}. ${trDynamic(option)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isCorrect) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen)
                        }
                    }
                }
            }

            if (selectedOption != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = trDynamic(current.explanation),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Button(
                    onClick = {
                        if (currentIndex + 1 < total) {
                            currentIndex++
                            selectedOption = null
                        } else {
                            finished = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_next_button")
                ) {
                    Text(if (currentIndex + 1 < total) trDynamic("Question suivante") else trDynamic("Voir mon résultat"))
                }
            }
        }
    }
}

private data class MemoryTile(
    val id: Int,
    val pairId: Int,
    val icon: ImageVector,
    val accent: Color,
    val flipped: Boolean = false,
    val matched: Boolean = false
)

private fun buildMemoryDeck(): List<MemoryTile> {
    val pairs = listOf(
        Icons.Rounded.SportsEsports to Color(0xFF1D78FF),
        Icons.Rounded.Bolt to Color(0xFFF59E0B),
        Icons.Rounded.RocketLaunch to Color(0xFFEC4899),
        Icons.Rounded.Memory to Color(0xFF10B981),
        Icons.Rounded.Star to Color(0xFFFFC107),
        Icons.Rounded.Extension to Color(0xFF8B5CF6),
        Icons.Rounded.WorkspacePremium to Color(0xFF06B6D4),
        Icons.Rounded.Psychology to Color(0xFFEF4444)
    )
    return pairs.flatMapIndexed { pairIdx, (icon, color) ->
        listOf(
            MemoryTile(id = pairIdx * 2, pairId = pairIdx, icon = icon, accent = color),
            MemoryTile(id = pairIdx * 2 + 1, pairId = pairIdx, icon = icon, accent = color)
        )
    }.shuffled()
}

@Composable
private fun MemoryGamingMiniGame() {
    val tiles = remember { mutableStateListOf<MemoryTile>().apply { addAll(buildMemoryDeck()) } }
    var firstIdx by remember { mutableStateOf<Int?>(null) }
    var secondIdx by remember { mutableStateOf<Int?>(null) }
    var locked by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    val matchedPairs = tiles.count { it.matched } / 2
    val allMatched = matchedPairs == 8

    LaunchedEffect(firstIdx, secondIdx) {
        val a = firstIdx
        val b = secondIdx
        if (a != null && b != null) {
            locked = true
            delay(520L)
            if (tiles[a].pairId == tiles[b].pairId) {
                tiles[a] = tiles[a].copy(matched = true)
                tiles[b] = tiles[b].copy(matched = true)
            } else {
                tiles[a] = tiles[a].copy(flipped = false)
                tiles[b] = tiles[b].copy(flipped = false)
            }
            firstIdx = null
            secondIdx = null
            locked = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Paires : $matchedPairs / 8", style = MaterialTheme.typography.titleSmall, color = SuccessGreen)
            Text("Coups : $moves", style = MaterialTheme.typography.titleSmall)
            OutlinedButton(
                onClick = {
                    tiles.clear()
                    tiles.addAll(buildMemoryDeck())
                    firstIdx = null
                    secondIdx = null
                    locked = false
                    moves = 0
                }
            ) {
                Text("Recommencer")
            }
        }

        if (allMatched) {
            Surface(
                color = SuccessGreen.copy(alpha = 0.16f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SuccessGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Bravo ! Toutes les paires trouvées en $moves coups.",
                    style = MaterialTheme.typography.titleSmall,
                    color = SuccessGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        for (row in 0 until 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0 until 4) {
                    val idx = row * 4 + col
                    val tile = tiles[idx]
                    val showFace = tile.flipped || tile.matched
                    Surface(
                        color = if (showFace) tile.accent.copy(alpha = 0.18f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.2.dp,
                            if (tile.matched) SuccessGreen
                            else if (showFace) tile.accent
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !locked && !showFace) {
                                tiles[idx] = tile.copy(flipped = true)
                                if (firstIdx == null) {
                                    firstIdx = idx
                                } else {
                                    secondIdx = idx
                                    moves++
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (showFace) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = null,
                                    tint = tile.accent,
                                    modifier = Modifier.size(32.dp)
                                )
                            } else {
                                Text(
                                    text = "?",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReflexTapMiniGame() {
    var running by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(20) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var targetCell by remember { mutableIntStateOf(4) }

    LaunchedEffect(running) {
        if (running) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            running = false
            if (score > bestScore) bestScore = score
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Temps : ${timeLeft}s", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
            Text("Score : $score", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("Record : $bestScore", style = MaterialTheme.typography.titleMedium, color = VipGold)
        }

        if (!running) {
            Button(
                onClick = {
                    score = 0
                    timeLeft = 20
                    targetCell = Random.nextInt(9)
                    running = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("aim_start_button")
            ) {
                Text(if (timeLeft == 0) "Rejouer (Score : $score)" else "Démarrer le chrono 20s")
            }
        }

        for (row in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (col in 0 until 3) {
                    val cell = row * 3 + col
                    val isTarget = running && cell == targetCell
                    Surface(
                        color = if (isTarget) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.4.dp,
                            if (isTarget) VipGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = running) {
                                if (isTarget) {
                                    score++
                                    if (score > bestScore) bestScore = score
                                    var next = Random.nextInt(9)
                                    if (next == targetCell) next = (targetCell + 1) % 9
                                    targetCell = next
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isTarget) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = "Cible active",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Arcade2048MiniGame() {
    var board by remember { mutableStateOf(new2048Board()) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }

    fun applyMove(dir: Int) {
        val (nextBoard, gained, changed) = slide2048(board, dir)
        if (changed) {
            val spawned = spawnTile2048(nextBoard)
            board = spawned
            score += gained
            if (score > bestScore) bestScore = score
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Score : $score", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("Record : $bestScore", style = MaterialTheme.typography.titleMedium, color = VipGold)
            OutlinedButton(
                onClick = {
                    board = new2048Board()
                    score = 0
                }
            ) {
                Text("Reset")
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until 4) {
                            val value = board[r * 4 + c]
                            val bg = tileColor2048(value, MaterialTheme.colorScheme.surfaceContainer)
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (value > 0) {
                                        Text(
                                            text = value.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (value >= 8) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = { applyMove(0) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Haut")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { applyMove(2) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Gauche")
                }
                Button(onClick = { applyMove(1) }) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Bas")
                }
                Button(onClick = { applyMove(3) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Droite")
                }
            }
        }
    }
}

private fun tileColor2048(value: Int, emptyColor: Color): Color = when (value) {
    0 -> emptyColor
    2 -> Color(0xFF334155)
    4 -> Color(0xFF475569)
    8 -> Color(0xFF0EA5E9)
    16 -> Color(0xFF2563EB)
    32 -> Color(0xFF7C3AED)
    64 -> Color(0xFFDB2777)
    128 -> Color(0xFFEA580C)
    256 -> Color(0xFFD97706)
    512 -> Color(0xFF059669)
    else -> Color(0xFFEAB308)
}

private fun new2048Board(): List<Int> {
    val empty = MutableList(16) { 0 }
    return spawnTile2048(spawnTile2048(empty))
}

private fun spawnTile2048(board: List<Int>): List<Int> {
    val emptyIndices = board.indices.filter { board[it] == 0 }
    if (emptyIndices.isEmpty()) return board
    val pick = emptyIndices.random()
    val mutable = board.toMutableList()
    mutable[pick] = if (Random.nextFloat() < 0.85f) 2 else 4
    return mutable
}

private fun mergeLine2048(line: List<Int>): Pair<List<Int>, Int> {
    val nonZero = line.filter { it != 0 }.toMutableList()
    val result = mutableListOf<Int>()
    var gained = 0
    var i = 0
    while (i < nonZero.size) {
        if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
            val merged = nonZero[i] * 2
            result.add(merged)
            gained += merged
            i += 2
        } else {
            result.add(nonZero[i])
            i++
        }
    }
    while (result.size < 4) result.add(0)
    return result to gained
}

// dir: 0=UP, 1=DOWN, 2=LEFT, 3=RIGHT
private fun slide2048(board: List<Int>, dir: Int): Triple<List<Int>, Int, Boolean> {
    val out = MutableList(16) { 0 }
    var totalGain = 0
    for (i in 0 until 4) {
        val line = when (dir) {
            0 -> listOf(board[i], board[4 + i], board[8 + i], board[12 + i])
            1 -> listOf(board[12 + i], board[8 + i], board[4 + i], board[i])
            2 -> listOf(board[i * 4], board[i * 4 + 1], board[i * 4 + 2], board[i * 4 + 3])
            else -> listOf(board[i * 4 + 3], board[i * 4 + 2], board[i * 4 + 1], board[i * 4])
        }
        val (merged, gain) = mergeLine2048(line)
        totalGain += gain
        for (j in 0 until 4) {
            val targetIndex = when (dir) {
                0 -> j * 4 + i
                1 -> (3 - j) * 4 + i
                2 -> i * 4 + j
                else -> i * 4 + (3 - j)
            }
            out[targetIndex] = merged[j]
        }
    }
    return Triple(out, totalGain, out != board)
}

private data class CyberBoss(
    val name: String,
    val maxHp: Int,
    val baseAtk: Int
)

private val cyberBossRoster = listOf(
    CyberBoss("Kuro Striker", 100, 14),
    CyberBoss("Valkyrie Mecha", 140, 18),
    CyberBoss("Overlord Titan", 180, 22)
)

@Composable
private fun CyberCombatArenaMiniGame() {
    var stage by remember { mutableIntStateOf(0) }
    val boss = cyberBossRoster[stage.coerceIn(0, cyberBossRoster.lastIndex)]
    var playerHp by remember { mutableIntStateOf(120) }
    var enemyHp by remember { mutableIntStateOf(boss.maxHp) }
    var fury by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var bossCharging by remember { mutableStateOf(false) }
    var combatLog by remember { mutableStateOf("Le duel commence ! Choisis ta technique de combat.") }
    var victory by remember { mutableStateOf(false) }
    var defeated by remember { mutableStateOf(false) }

    fun resetArena() {
        stage = 0
        playerHp = 120
        enemyHp = cyberBossRoster[0].maxHp
        fury = 0
        combo = 0
        bossCharging = false
        victory = false
        defeated = false
        combatLog = "Nouveau tournoi ! Affronte Kuro Striker."
    }

    fun enemyTurn(guarding: Boolean) {
        if (enemyHp <= 0) return
        val incoming = if (bossCharging) (boss.baseAtk * 1.75f).toInt() else boss.baseAtk + Random.nextInt(0, 6)
        bossCharging = false
        if (guarding) {
            val reduced = (incoming * 0.25f).toInt().coerceAtLeast(2)
            val counterDmg = 14 + combo * 3
            playerHp = (playerHp - reduced).coerceAtLeast(0)
            enemyHp = (enemyHp - counterDmg).coerceAtLeast(0)
            fury = (fury + 30).coerceAtMost(100)
            combatLog = "Parade parfaite ! -$reduced PV subis et contre-attaque de -$counterDmg PV !"
        } else {
            playerHp = (playerHp - incoming).coerceAtLeast(0)
            combatLog = "${boss.name} riposte pour -$incoming PV !"
        }
        if (playerHp <= 0) {
            defeated = true
            combatLog = "K.O. ! ${boss.name} a remporté le combat."
        } else if (Random.nextFloat() < 0.35f) {
            bossCharging = true
            combatLog += " Attention : le boss charge une attaque critique !"
        }
    }

    fun advanceOrCheckVictory() {
        if (enemyHp <= 0) {
            if (stage < cyberBossRoster.lastIndex) {
                stage++
                val nextBoss = cyberBossRoster[stage]
                enemyHp = nextBoss.maxHp
                playerHp = (playerHp + 35).coerceAtMost(120)
                bossCharging = false
                combatLog = "Boss vaincu ! +35 PV récupérés. Prochain adversaire : ${nextBoss.name}."
            } else {
                victory = true
                combatLog = "Champion absolu ! Tous les boss de la Cyber Arena ont été battus !"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${trDynamic("Boss")} ${stage + 1} / ${cyberBossRoster.size}",
                style = MaterialTheme.typography.labelLarge,
                color = VipGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${trDynamic("Combo")} ${combo}x • ${trDynamic("Furie")} $fury%",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF60A5FA),
                fontWeight = FontWeight.Bold
            )
        }

        // Boss Card
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, if (bossCharging) Color(0xFFEF4444) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(boss.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text("$enemyHp / ${boss.maxHp} PV", style = MaterialTheme.typography.labelMedium, color = Color(0xFFEF4444))
                }
                LinearProgressIndicator(
                    progress = { enemyHp.toFloat() / boss.maxHp.toFloat() },
                    color = Color(0xFFEF4444),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(50))
                )
                if (bossCharging) {
                    Text(
                        text = trDynamic("Alerte : le boss prépare une frappe critique — utilise Parade !"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Player Card
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Favorite, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(trDynamic("Combattant H.A Pro"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text("$playerHp / 120 PV", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
                }
                LinearProgressIndicator(
                    progress = { playerHp.toFloat() / 120f },
                    color = SuccessGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(50))
                )
                LinearProgressIndicator(
                    progress = { fury.toFloat() / 100f },
                    color = VipGold,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = trDynamic(combatLog),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
            )
        }

        if (victory || defeated) {
            Button(
                onClick = { resetArena() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (victory) VipGold else Color(0xFFEF4444),
                    contentColor = if (victory) Color(0xFF050912) else Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("combat_arena_reset_button")
            ) {
                Icon(Icons.Rounded.Refresh, null)
                Spacer(Modifier.width(8.dp))
                Text(if (victory) trDynamic("Victoire ! Rejouer le tournoi") else trDynamic("Réessayer l'arène"))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val crit = Random.nextFloat() < 0.25f
                        val dmg = (18 + combo * 3) * (if (crit) 2 else 1)
                        enemyHp = (enemyHp - dmg).coerceAtLeast(0)
                        combo = (combo + 1).coerceAtMost(6)
                        fury = (fury + 20).coerceAtMost(100)
                        combatLog = if (crit) "COUP CRITIQUE ! -$dmg PV sur ${boss.name} !" else "Frappe rapide : -$dmg PV."
                        advanceOrCheckVictory()
                        if (!victory) enemyTurn(guarding = false)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("combat_attack_button")
                ) {
                    Text(trDynamic("Attaquer"), fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        combo = (combo + 1).coerceAtMost(6)
                        enemyTurn(guarding = true)
                        advanceOrCheckVictory()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("combat_guard_button")
                ) {
                    Text(trDynamic("Parade"), fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = {
                    if (fury >= 100) {
                        val ultDmg = 52 + combo * 4
                        enemyHp = (enemyHp - ultDmg).coerceAtLeast(0)
                        fury = 0
                        playerHp = (playerHp + 15).coerceAtMost(120)
                        combatLog = "FURIE ULTIME ! -$ultDmg PV et +15 PV récupérés !"
                        advanceOrCheckVictory()
                        if (!victory) enemyTurn(guarding = false)
                    }
                },
                enabled = fury >= 100,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VipGold,
                    contentColor = Color(0xFF050912)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("combat_ultimate_button")
            ) {
                Icon(Icons.Rounded.LocalFireDepartment, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("${trDynamic("Furie Ultime")} ($fury%)", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun ActionBossBlitzMiniGame() {
    var running by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(25) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var enemyCell by remember { mutableIntStateOf(4) }
    var trapCell by remember { mutableIntStateOf(0) }

    fun spawnWave() {
        val nextEnemy = Random.nextInt(9)
        var nextTrap = Random.nextInt(9)
        if (nextTrap == nextEnemy) nextTrap = (nextEnemy + 4) % 9
        enemyCell = nextEnemy
        trapCell = nextTrap
    }

    LaunchedEffect(running) {
        if (running) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
                if (timeLeft > 0 && timeLeft % 2 == 0) {
                    spawnWave()
                }
            }
            running = false
            if (score > bestScore) bestScore = score
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${trDynamic("Temps")} : ${timeLeft}s", style = MaterialTheme.typography.titleMedium, color = Color(0xFF06B6D4))
            Text("${tr("Score")} : $score (${combo}x)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("${trDynamic("Record")} : $bestScore", style = MaterialTheme.typography.titleMedium, color = VipGold)
        }

        Text(
            text = trDynamic("Frappe les ennemis cyan (+combo) et évite les mines rouges (-5 pts) !"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!running) {
            Button(
                onClick = {
                    score = 0
                    combo = 0
                    timeLeft = 25
                    spawnWave()
                    running = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4), contentColor = Color(0xFF050912)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("blitz_start_button")
            ) {
                Text(
                    text = if (timeLeft == 0) "${trDynamic("Rejouer")} (${tr("Score")} : $score)" else trDynamic("Lancer l'assaut 25s"),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        for (row in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (col in 0 until 3) {
                    val cell = row * 3 + col
                    val isEnemy = running && cell == enemyCell
                    val isTrap = running && cell == trapCell
                    val bgColor = when {
                        isEnemy -> Color(0xFF06B6D4).copy(alpha = 0.25f)
                        isTrap -> Color(0xFFEF4444).copy(alpha = 0.22f)
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    }
                    val borderColor = when {
                        isEnemy -> Color(0xFF06B6D4)
                        isTrap -> Color(0xFFEF4444)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    }
                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.4.dp, borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = running) {
                                when {
                                    isEnemy -> {
                                        combo++
                                        score += 10 + (combo.coerceAtMost(5) * 2)
                                        if (score > bestScore) bestScore = score
                                        spawnWave()
                                    }
                                    isTrap -> {
                                        combo = 0
                                        score = (score - 5).coerceAtLeast(0)
                                        spawnWave()
                                    }
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isEnemy) {
                                Icon(
                                    imageVector = Icons.Rounded.FlashOn,
                                    contentDescription = trDynamic("Ennemi"),
                                    tint = Color(0xFF06B6D4),
                                    modifier = Modifier.size(36.dp)
                                )
                            } else if (isTrap) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = trDynamic("Piège"),
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class DuelPhase {
    IDLE,
    WAITING,
    READY,
    ROUND_DONE
}

@Composable
private fun CombatReflexDuelMiniGame() {
    var phase by remember { mutableStateOf(DuelPhase.IDLE) }
    var round by remember { mutableIntStateOf(1) }
    var playerWins by remember { mutableIntStateOf(0) }
    var rivalWins by remember { mutableIntStateOf(0) }
    var signalAtMs by remember { mutableStateOf(0L) }
    var bestReactionMs by remember { mutableIntStateOf(9999) }
    var statusText by remember { mutableStateOf("Appuie sur Préparer le duel puis dégaine dès le signal FRAPPE !") }

    LaunchedEffect(phase, round) {
        if (phase == DuelPhase.WAITING) {
            delay(Random.nextLong(1100L, 2800L))
            signalAtMs = System.currentTimeMillis()
            phase = DuelPhase.READY
            statusText = "FRAPPE MAINTENANT !"
        }
    }

    val matchFinished = playerWins >= 3 || rivalWins >= 3

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${trDynamic("Manche")} $round", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("${trDynamic("Toi")} $playerWins - $rivalWins ${trDynamic("Rival")}", style = MaterialTheme.typography.titleMedium, color = VipGold, fontWeight = FontWeight.ExtraBold)
        }

        if (bestReactionMs < 9999) {
            Text(
                text = "${trDynamic("Meilleur réflexe")} : ${bestReactionMs} ms",
                style = MaterialTheme.typography.labelLarge,
                color = SuccessGreen
            )
        }

        val arenaColor = when (phase) {
            DuelPhase.READY -> SuccessGreen.copy(alpha = 0.25f)
            DuelPhase.WAITING -> Color(0xFFF59E0B).copy(alpha = 0.2f)
            else -> MaterialTheme.colorScheme.surfaceContainer
        }
        val arenaBorder = when (phase) {
            DuelPhase.READY -> SuccessGreen
            DuelPhase.WAITING -> Color(0xFFF59E0B)
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        }

        Surface(
            color = arenaColor,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, arenaBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable(enabled = !matchFinished && (phase == DuelPhase.WAITING || phase == DuelPhase.READY)) {
                    if (phase == DuelPhase.WAITING) {
                        rivalWins++
                        phase = DuelPhase.ROUND_DONE
                        statusText = "Faux départ ! Tu as dégainé trop tôt — point pour le Rival."
                    } else if (phase == DuelPhase.READY) {
                        val reaction = (System.currentTimeMillis() - signalAtMs).toInt().coerceAtLeast(1)
                        val rivalSpeed = Random.nextInt(320, 520)
                        if (reaction < bestReactionMs) bestReactionMs = reaction
                        if (reaction <= rivalSpeed) {
                            playerWins++
                            statusText = "Victoire éclair en ${reaction} ms (Rival : ${rivalSpeed} ms) !"
                        } else {
                            rivalWins++
                            statusText = "Trop lent : ${reaction} ms contre ${rivalSpeed} ms pour le Rival."
                        }
                        phase = DuelPhase.ROUND_DONE
                    }
                }
                .testTag("samurai_duel_pad")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = arenaBorder,
                    modifier = Modifier.size(46.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = trDynamic(statusText),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (matchFinished) {
            Button(
                onClick = {
                    round = 1
                    playerWins = 0
                    rivalWins = 0
                    phase = DuelPhase.WAITING
                    statusText = "Concentre-toi... attends le signal vert !"
                },
                colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = Color(0xFF050912)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("samurai_replay_button")
            ) {
                Icon(Icons.Rounded.Refresh, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (playerWins >= 3) trDynamic("Champion du duel ! Rejouer") else trDynamic("Revanche en 3 manches"),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else if (phase == DuelPhase.IDLE || phase == DuelPhase.ROUND_DONE) {
            Button(
                onClick = {
                    if (phase == DuelPhase.ROUND_DONE) round++
                    phase = DuelPhase.WAITING
                    statusText = "Concentre-toi... attends le signal vert !"
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B), contentColor = Color(0xFF050912)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("samurai_ready_button")
            ) {
                Text(
                    text = if (phase == DuelPhase.IDLE) trDynamic("Préparer le duel") else trDynamic("Manche suivante"),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

private data class RacingTrafficEntity(
    val id: Int,
    val lane: Int,
    val row: Int,
    val isNitroBonus: Boolean
)

@Composable
private fun TurboNeonRacingMiniGame() {
    var running by remember { mutableStateOf(false) }
    var crashed by remember { mutableStateOf(false) }
    var playerLane by remember { mutableIntStateOf(1) }
    var distanceMeters by remember { mutableIntStateOf(0) }
    var bestDistance by remember { mutableIntStateOf(0) }
    var nitroCharge by remember { mutableIntStateOf(40) }
    var turboTicks by remember { mutableIntStateOf(0) }
    var nextEntityId by remember { mutableIntStateOf(1) }
    var entities by remember { mutableStateOf<List<RacingTrafficEntity>>(emptyList()) }
    var tickCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(running, crashed) {
        if (!running || crashed) return@LaunchedEffect
        while (running && !crashed) {
            val stepDelay = when {
                turboTicks > 0 -> 145L
                distanceMeters > 800 -> 195L
                else -> 255L
            }
            delay(stepDelay)
            tickCount++
            distanceMeters += if (turboTicks > 0) 28 else 14
            if (turboTicks > 0) turboTicks--

            val moved = entities.map { it.copy(row = it.row + 1) }
            val hit = moved.firstOrNull { it.row == 4 && it.lane == playerLane }
            if (hit != null) {
                if (hit.isNitroBonus) {
                    nitroCharge = (nitroCharge + 35).coerceAtMost(100)
                    distanceMeters += 40
                } else if (turboTicks > 0) {
                    // Invincible during Nitro boost
                    distanceMeters += 25
                } else {
                    crashed = true
                    running = false
                    if (distanceMeters > bestDistance) bestDistance = distanceMeters
                }
            }

            val remaining = moved.filter { it.row <= 4 && !(it.row == 4 && it.lane == playerLane && it.isNitroBonus) }
            val spawned = if (tickCount % 2 == 0) {
                val lane = Random.nextInt(3)
                val isBonus = Random.nextInt(100) < 28
                remaining + RacingTrafficEntity(
                    id = nextEntityId++,
                    lane = lane,
                    row = 0,
                    isNitroBonus = isBonus
                )
            } else {
                remaining
            }
            entities = spawned
            if (distanceMeters > bestDistance) bestDistance = distanceMeters
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(color = Color(0xFF3B82F6).copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "${distanceMeters} m",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3B82F6),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Surface(color = VipGold.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "Nitro $nitroCharge% • Record ${bestDistance}m",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = VipGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // 5-row x 3-lane Neon Highway Track
        Surface(
            color = Color(0xFF0A1224),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, if (turboTicks > 0) VipGold else Color(0xFF3B82F6).copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (rowIdx in 0..4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (laneIdx in 0..2) {
                            val isPlayer = rowIdx == 4 && laneIdx == playerLane
                            val entity = entities.firstOrNull { it.row == rowIdx && it.lane == laneIdx }
                            Surface(
                                color = when {
                                    isPlayer && crashed -> Color(0xFFEF4444).copy(alpha = 0.3f)
                                    isPlayer && turboTicks > 0 -> VipGold.copy(alpha = 0.28f)
                                    isPlayer -> Color(0xFF3B82F6).copy(alpha = 0.28f)
                                    entity?.isNitroBonus == true -> SuccessGreen.copy(alpha = 0.2f)
                                    entity != null -> Color(0xFFEF4444).copy(alpha = 0.24f)
                                    else -> Color.White.copy(alpha = 0.05f)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        isPlayer -> Icon(
                                            imageVector = Icons.Rounded.DirectionsCar,
                                            contentDescription = "Votre voiture",
                                            tint = if (turboTicks > 0) VipGold else Color(0xFF60A5FA),
                                            modifier = Modifier.size(28.dp)
                                        )
                                        entity?.isNitroBonus == true -> Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = "Nitro",
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        entity != null -> Icon(
                                            imageVector = Icons.Rounded.DirectionsCar,
                                            contentDescription = "Voiture adverse",
                                            tint = Color(0xFFF87171),
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!running) {
            Button(
                onClick = {
                    playerLane = 1
                    distanceMeters = 0
                    nitroCharge = 40
                    turboTicks = 0
                    entities = emptyList()
                    crashed = false
                    running = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6), contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("turbo_racing_start_button")
            ) {
                Icon(Icons.Rounded.Speed, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (crashed) trDynamic("Collision (${distanceMeters}m) — Rejouer") else trDynamic("Démarrer la course"),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { if (playerLane > 0) playerLane-- },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("turbo_racing_left")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Gauche")
                }
                Button(
                    onClick = {
                        if (nitroCharge >= 50 && turboTicks == 0) {
                            nitroCharge -= 50
                            turboTicks = 10
                        }
                    },
                    enabled = nitroCharge >= 50 && turboTicks == 0,
                    colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = Color(0xFF050912)),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp)
                        .testTag("turbo_racing_nitro")
                ) {
                    Icon(Icons.Rounded.Bolt, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("NITRO", fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick = { if (playerLane < 2) playerLane++ },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("turbo_racing_right")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Droite")
                }
            }
        }
    }
}

@Composable
private fun ShadowStreetFighterMiniGame() {
    var round by remember { mutableIntStateOf(1) }
    var playerHp by remember { mutableIntStateOf(100) }
    var rivalHp by remember { mutableIntStateOf(100) }
    var energy by remember { mutableIntStateOf(0) }
    var playerRoundWins by remember { mutableIntStateOf(0) }
    var rivalRoundWins by remember { mutableIntStateOf(0) }
    var dodging by remember { mutableStateOf(false) }
    var rivalTelegraph by remember { mutableStateOf(false) }
    var logText by remember { mutableStateOf("Round 1 : Frappe vite ou esquive les attaques !") }
    var matchOver by remember { mutableStateOf(false) }

    val rivalMaxHp = 90 + (round - 1) * 20

    LaunchedEffect(round, matchOver) {
        if (matchOver) return@LaunchedEffect
        while (!matchOver && playerHp > 0 && rivalHp > 0) {
            delay(1300L)
            rivalTelegraph = true
            delay(650L)
            rivalTelegraph = false
            if (!matchOver && rivalHp > 0) {
                if (dodging) {
                    dodging = false
                    energy = (energy + 25).coerceAtMost(100)
                    logText = "Esquive parfaite ! Contre-attaque prête (+25% énergie)."
                } else {
                    val dmg = Random.nextInt(12, 22)
                    playerHp = (playerHp - dmg).coerceAtLeast(0)
                    logText = "Le rival te touche (-$dmg PV) !"
                    if (playerHp == 0) {
                        rivalRoundWins++
                        if (round >= 3 || rivalRoundWins >= 2) {
                            matchOver = true
                            logText = "Défaite au Round $round ($playerRoundWins - $rivalRoundWins)."
                        } else {
                            round++
                            playerHp = 100
                            rivalHp = 90 + (round - 1) * 20
                            logText = "Round $round : Reprends l'avantage !"
                        }
                    }
                }
            }
        }
    }

    fun dealHit(dmg: Int, gainEnergy: Int, moveName: String) {
        if (matchOver) return
        dodging = false
        rivalHp = (rivalHp - dmg).coerceAtLeast(0)
        energy = (energy + gainEnergy).coerceAtMost(100)
        logText = "$moveName : -$dmg PV au rival !"
        if (rivalHp == 0) {
            playerRoundWins++
            if (round >= 3 || playerRoundWins >= 2) {
                matchOver = true
                logText = "K.O. ! Champion Street Fighter ($playerRoundWins - $rivalRoundWins) !"
            } else {
                round++
                playerHp = 100
                rivalHp = 90 + (round - 1) * 20
                logText = "K.O. ! Passage au Round $round !"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Round $round / 3",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE11D48)
            )
            Text(
                text = "Score : $playerRoundWins - $rivalRoundWins",
                style = MaterialTheme.typography.labelLarge,
                color = VipGold
            )
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (rivalTelegraph) Color(0xFFEF4444) else Color(0xFFE11D48).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Rival Shadow ($rivalHp / $rivalMaxHp PV)", style = MaterialTheme.typography.labelLarge)
                LinearProgressIndicator(
                    progress = { (rivalHp.toFloat() / rivalMaxHp.toFloat()).coerceIn(0f, 1f) },
                    color = Color(0xFFE11D48),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )
                if (rivalTelegraph) {
                    Text(
                        text = "ATTENTION : ATTAQUE ENNEMIE IMMINENTE — ESQUIVE !",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFEF4444)
                    )
                }
                Text("Ton combattant ($playerHp / 100 PV • Énergie $energy%)", style = MaterialTheme.typography.labelLarge)
                LinearProgressIndicator(
                    progress = { (playerHp / 100f).coerceIn(0f, 1f) },
                    color = SuccessGreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )
                Text(
                    text = trDynamic(logText),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (matchOver) {
            Button(
                onClick = {
                    round = 1
                    playerHp = 100
                    rivalHp = 90
                    energy = 0
                    playerRoundWins = 0
                    rivalRoundWins = 0
                    matchOver = false
                    logText = "Round 1 : Frappe vite ou esquive les attaques !"
                },
                colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = Color(0xFF050912)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("street_fighter_replay")
            ) {
                Icon(Icons.Rounded.Refresh, null)
                Spacer(Modifier.width(8.dp))
                Text(trDynamic("Nouveau combat (3 rounds)"), fontWeight = FontWeight.ExtraBold)
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { dealHit(Random.nextInt(10, 16), 15, "Jab rapide") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D78FF)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Jab", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { dealHit(Random.nextInt(16, 24), 20, "Uppercut") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Uppercut", fontWeight = FontWeight.Bold)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        dodging = true
                        logText = "Posture d'esquive activée..."
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Shield, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (dodging) "Esquive !" else "Esquiver")
                }
                Button(
                    onClick = {
                        if (energy >= 100) {
                            energy = 0
                            dealHit(42, 0, "FURIE ULTIME")
                        }
                    },
                    enabled = energy >= 100,
                    colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = Color(0xFF050912)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Spécial ($energy%)", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

private data class MotoTrackItem(
    val id: Int,
    val lane: Int,
    val row: Int,
    val isRivalBiker: Boolean,
    val isTurbo: Boolean
)

@Composable
private fun NitroMotoCombatMiniGame() {
    var running by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var bikeLane by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var hp by remember { mutableIntStateOf(3) }
    var nextId by remember { mutableIntStateOf(1) }
    var items by remember { mutableStateOf<List<MotoTrackItem>>(emptyList()) }
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(running, gameOver) {
        if (!running || gameOver) return@LaunchedEffect
        while (running && !gameOver) {
            delay(235L)
            tick++
            score += 10
            val advanced = items.map { it.copy(row = it.row + 1) }
            val hit = advanced.firstOrNull { it.row == 4 && it.lane == bikeLane }
            if (hit != null) {
                if (hit.isTurbo) {
                    score += 80
                } else {
                    hp = (hp - 1).coerceAtLeast(0)
                    if (hp == 0) {
                        gameOver = true
                        running = false
                    }
                }
            }
            val kept = advanced.filter { it.row <= 4 && !(it.row == 4 && it.lane == bikeLane) }
            val withSpawn = if (tick % 2 == 1) {
                val roll = Random.nextInt(100)
                kept + MotoTrackItem(
                    id = nextId++,
                    lane = Random.nextInt(3),
                    row = 0,
                    isRivalBiker = roll in 26..64,
                    isTurbo = roll < 26
                )
            } else {
                kept
            }
            items = withSpawn
            if (score > bestScore) bestScore = score
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(color = Color(0xFF10B981).copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "$score pts • Vies : $hp/3",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF10B981),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Surface(color = VipGold.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "Record : $bestScore pts",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = VipGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Surface(
            color = Color(0xFF0A1614),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, Color(0xFF10B981).copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0..4) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (l in 0..2) {
                            val isPlayer = r == 4 && l == bikeLane
                            val item = items.firstOrNull { it.row == r && it.lane == l }
                            Surface(
                                color = when {
                                    isPlayer -> Color(0xFF10B981).copy(alpha = 0.28f)
                                    item?.isTurbo == true -> VipGold.copy(alpha = 0.22f)
                                    item?.isRivalBiker == true -> Color(0xFFF97316).copy(alpha = 0.25f)
                                    item != null -> Color(0xFFEF4444).copy(alpha = 0.25f)
                                    else -> Color.White.copy(alpha = 0.05f)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        isPlayer -> Icon(Icons.Rounded.TwoWheeler, "Votre moto", tint = Color(0xFF34D399), modifier = Modifier.size(28.dp))
                                        item?.isTurbo == true -> Icon(Icons.Rounded.FlashOn, "Turbo", tint = VipGold, modifier = Modifier.size(24.dp))
                                        item?.isRivalBiker == true -> Icon(Icons.Rounded.TwoWheeler, "Rival", tint = Color(0xFFFB923C), modifier = Modifier.size(26.dp))
                                        item != null -> Icon(Icons.Rounded.Warning, "Obstacle", tint = Color(0xFFF87171), modifier = Modifier.size(24.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!running) {
            Button(
                onClick = {
                    bikeLane = 1
                    score = 0
                    hp = 3
                    items = emptyList()
                    gameOver = false
                    running = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("moto_combat_start_button")
            ) {
                Icon(Icons.Rounded.TwoWheeler, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (gameOver) trDynamic("Course terminée ($score pts) — Rejouer") else trDynamic("Lancer Nitro Moto GP"),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { if (bikeLane > 0) bikeLane-- },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Gauche")
                }
                Button(
                    onClick = {
                        // Bash nearby rival bikers on same or adjacent lanes in front rows
                        val smashed = items.filter { it.isRivalBiker && it.row in 2..4 && kotlin.math.abs(it.lane - bikeLane) <= 1 }
                        if (smashed.isNotEmpty()) {
                            items = items.filterNot { item -> smashed.any { it.id == item.id } }
                            score += smashed.size * 65
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316), contentColor = Color.White),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(52.dp)
                        .testTag("moto_combat_kick_button")
                ) {
                    Icon(Icons.Rounded.SportsMma, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("FRAPPER", fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick = { if (bikeLane < 2) bikeLane++ },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Droite")
                }
            }
        }
    }
}
