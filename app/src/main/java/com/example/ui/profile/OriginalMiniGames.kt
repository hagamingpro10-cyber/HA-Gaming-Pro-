package com.example.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.tr
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.abs
import kotlin.random.Random

internal const val DAILY_QUIZ_LIMIT = 5

internal data class DailyQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val isVipQuestion: Boolean = false
)

internal val dailyQuizPool = listOf(
    DailyQuizQuestion("Quel émulateur est la référence Android pour les jeux PSP ?", listOf("Dolphin", "PPSSPP", "Winlator", "Vita3K"), 1, "PPSSPP exécute les ISO PSP en HD et 60 FPS."),
    DailyQuizQuestion("Quelle app lance des jeux PC Windows (.exe) sur Snapdragon ?", listOf("Winlator", "Citra", "AetherSX2", "Drastic"), 0, "Winlator combine Wine et Box64 pour le gaming PC mobile."),
    DailyQuizQuestion("Quel format image disque est courant pour PSP et PS2 ?", listOf(".IPA", ".APK", ".ISO", ".MP3"), 2, "Les jeux PSP/PS2 sont le plus souvent en .ISO ou .CSO."),
    DailyQuizQuestion("Quel émulateur fait tourner GameCube et Wii sur Android ?", listOf("Dolphin", "PCSX2", "RPCS3", "Mupen64"), 0, "Dolphin prend en charge Vulkan et OpenGL ES."),
    DailyQuizQuestion("Dans GTA V, qui sont les trois héros jouables ?", listOf("CJ, Tommy, Niko", "Michael, Franklin, Trevor", "Arthur, John, Dutch", "Leon, Chris, Jill"), 1, "Michael, Franklin et Trevor forment le trio de Los Santos."),
    DailyQuizQuestion("Quelle API graphique optimise le mieux les FPS Android récents ?", listOf("DirectX 9", "Vulkan", "Glide", "Metal"), 1, "Vulkan réduit fortement la charge CPU sur GPU Adreno/Mali."),
    DailyQuizQuestion("Quel émulateur gère les jeux PlayStation Vita sur Android ?", listOf("Vita3K", "NetherSX2", "Citra", "PPSSPP"), 0, "Vita3K émule la PS Vita sur les appareils 64 bits."),
    DailyQuizQuestion("Dans The Legend of Zelda, qui est le héros jouable ?", listOf("Zelda", "Ganon", "Link", "Sheik"), 2, "Link est le porteur de la Triforce du Courage."),
    DailyQuizQuestion("Quelle RAM minimale est conseillée pour Winlator / Switch ?", listOf("1 Go", "2 Go", "8 Go ou plus", "512 Mo"), 2, "Les émulateurs PC/Switch demandent au moins 8 Go de RAM."),
    DailyQuizQuestion("Quel fichier est indispensable pour émuler la PlayStation 2 ?", listOf("Un BIOS légitime", "Un dongle USB", "Un compte Xbox", "Un modem 5G"), 0, "Un BIOS extrait de sa propre console PS2 est requis."),
    DailyQuizQuestion("Dans Red Dead Redemption 2, quel est le héros principal ?", listOf("John Marston", "Arthur Morgan", "Dutch", "Micah"), 1, "Arthur Morgan est le protagoniste central de RDR2.", isVipQuestion = true),
    DailyQuizQuestion("Quelle technologie réduit le flou de mouvement en émulation rapide ?", listOf("FSR / Upscaling", "Bluetooth LE", "NFC", "GPS"), 0, "FidelityFX Super Resolution améliore la netteté à moindre coût.", isVipQuestion = true),
    DailyQuizQuestion("Quel studio a développé Elden Ring et Sekiro ?", listOf("Ubisoft", "FromSoftware", "Capcom", "Valve"), 1, "FromSoftware est célèbre pour ses action-RPG exigeants.", isVipQuestion = true),
    DailyQuizQuestion("Quel GPU mobile équipe la majorité des puces Snapdragon ?", listOf("Mali", "Adreno", "GeForce", "Radeon"), 1, "Adreno est très prisé pour ses pilotes Turnip en émulation.", isVipQuestion = true),
    DailyQuizQuestion("En émulation Switch, quel pilote améliore les jeux Adreno ?", listOf("Turnip Mesa", "DirectSound", "CUDA", "NVENC"), 0, "Les pilotes Turnip corrigent de nombreux bugs graphiques.", isVipQuestion = true)
)

@Composable
internal fun DailyQuizGame(
    isVipOrAdmin: Boolean,
    dailyQuizUsed: Int,
    onRecordQuizQuestion: () -> Unit,
    onOpenVip: () -> Unit
) {
    val daySeed = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val questionsToday = remember(daySeed, isVipOrAdmin) {
        val pool = if (isVipOrAdmin) dailyQuizPool else dailyQuizPool.filterNot { it.isVipQuestion }
        val rotated = pool.indices.map { i -> pool[(i + daySeed) % pool.size] }
        rotated.take(DAILY_QUIZ_LIMIT)
    }

    var localIndex by remember { mutableIntStateOf(dailyQuizUsed.coerceIn(0, DAILY_QUIZ_LIMIT)) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var answeredCurrent by remember { mutableStateOf(false) }

    val usedCount = maxOf(dailyQuizUsed, localIndex)
    val reachedLimit = usedCount >= DAILY_QUIZ_LIMIT && !answeredCurrent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr("Quiz du jour"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "${usedCount.coerceAtMost(DAILY_QUIZ_LIMIT)}/$DAILY_QUIZ_LIMIT ${tr("aujourd'hui")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = { (usedCount.toFloat() / DAILY_QUIZ_LIMIT.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        if (!isVipOrAdmin) {
            Surface(
                color = VipGold.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VipGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenVip)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = VipGold)
                    Text(
                        text = tr("Débloquez le pack de questions Expert & Pro avec un pass VIP."),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (reachedLimit) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(48.dp))
                    Text(
                        text = tr("Quota quotidien atteint (5/5)"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (score > 0) "Score de la session : $score bonnes réponses ! Reviens demain pour 5 nouvelles questions."
                        else "Tu as déjà répondu à tes 5 questions du jour. Reviens demain pour un nouveau tirage !",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            val q = questionsToday[localIndex.coerceIn(0, questionsToday.lastIndex)]
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${tr("Question")} ${(localIndex + 1).coerceAtMost(DAILY_QUIZ_LIMIT)}/$DAILY_QUIZ_LIMIT",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (q.isVipQuestion) {
                            Text("EXPERT VIP", style = MaterialTheme.typography.labelSmall, color = VipGold, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            q.options.forEachIndexed { idx, opt ->
                val isSelected = selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val bgColor = when {
                    answeredCurrent && isCorrect -> SuccessGreen.copy(alpha = 0.2f)
                    answeredCurrent && isSelected && !isCorrect -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surfaceContainer
                }
                val borderColor = when {
                    answeredCurrent && isCorrect -> SuccessGreen
                    answeredCurrent && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                }
                Surface(
                    onClick = {
                        if (!answeredCurrent) {
                            selectedOption = idx
                            answeredCurrent = true
                            if (idx == q.correctIndex) score++
                            onRecordQuizQuestion()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    border = BorderStroke(1.2.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_quiz_option_$idx")
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected || (answeredCurrent && isCorrect)) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (answeredCurrent) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = q.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Button(
                    onClick = {
                        answeredCurrent = false
                        selectedOption = null
                        localIndex = (localIndex + 1).coerceAtMost(DAILY_QUIZ_LIMIT)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(if (localIndex + 1 >= DAILY_QUIZ_LIMIT) tr("Terminer le quiz du jour") else tr("Question suivante"))
                }
            }
        }
    }
}

@Composable
internal fun CodeHackerMiniGame() {
    var secret by remember { mutableStateOf(List(4) { Random.nextInt(0, 10) }) }
    var currentGuess by remember { mutableStateOf("") }
    val history = remember { mutableStateListOf<Triple<String, Int, Int>>() }
    var won by remember { mutableStateOf(false) }

    fun reset() {
        secret = List(4) { Random.nextInt(0, 10) }
        currentGuess = ""
        history.clear()
        won = false
    }

    fun submitGuess() {
        if (currentGuess.length != 4 || won) return
        val g = currentGuess.map { it.digitToInt() }
        val exact = g.indices.count { g[it] == secret[it] }
        val remainingSecret = secret.filterIndexed { i, _ -> g[i] != secret[i] }.toMutableList()
        var misplaced = 0
        g.forEachIndexed { i, d ->
            if (g[i] != secret[i] && remainingSecret.remove(d)) misplaced++
        }
        history.add(0, Triple(currentGuess, exact, misplaced))
        if (exact == 4) won = true
        currentGuess = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(tr("Code Hacker 4-Chiffres"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(tr("Trouve le code secret ! Vert = bien placé, Or = présent."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = ::reset) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = currentGuess.padEnd(4, '•').toCharArray().joinToString("   "),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = if (won) SuccessGreen else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(18.dp)
            )
        }

        if (won) {
            Surface(color = SuccessGreen.copy(alpha = 0.16f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Code piraté en ${history.size} essai(s) ! Code : ${secret.joinToString("")}",
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        // Numeric keypad
        val rows = listOf(listOf("1", "2", "3", "4", "5"), listOf("6", "7", "8", "9", "0"))
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { digit ->
                    OutlinedButton(
                        onClick = { if (currentGuess.length < 4 && !won) currentGuess += digit },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(digit, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { if (currentGuess.isNotEmpty()) currentGuess = currentGuess.dropLast(1) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.Backspace, contentDescription = "Effacer", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Effacer"))
            }
            Button(
                onClick = ::submitGuess,
                enabled = currentGuess.length == 4 && !won,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(tr("Tester le code"))
            }
        }

        history.take(8).forEach { (guess, exact, misplaced) ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(guess, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("✓ $exact", color = SuccessGreen, fontWeight = FontWeight.Bold)
                        Text("↔ $misplaced", color = VipGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun SimonMemoryMiniGame() {
    val scope = rememberCoroutineScope()
    val colors = listOf(Color(0xFFEF4444), Color(0xFF3B82F6), Color(0xFF10B981), Color(0xFFF59E0B))
    val sequence = remember { mutableStateListOf<Int>() }
    var userIndex by remember { mutableIntStateOf(0) }
    var litPad by remember { mutableStateOf<Int?>(null) }
    var playingDemo by remember { mutableStateOf(false) }
    var bestLevel by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("Appuie sur Démarrer pour mémoriser la séquence !") }

    fun playSequence() {
        scope.launch {
            playingDemo = true
            statusText = "Observe la séquence..."
            delay(350)
            for (pad in sequence) {
                litPad = pad
                delay(420)
                litPad = null
                delay(200)
            }
            playingDemo = false
            userIndex = 0
            statusText = "À toi de répéter (${sequence.size} couleurs) !"
        }
    }

    fun startGame() {
        sequence.clear()
        sequence.add(Random.nextInt(4))
        playSequence()
    }

    fun onPadTap(idx: Int) {
        if (playingDemo || sequence.isEmpty()) return
        scope.launch {
            litPad = idx
            delay(180)
            litPad = null
        }
        if (sequence[userIndex] == idx) {
            userIndex++
            if (userIndex >= sequence.size) {
                bestLevel = maxOf(bestLevel, sequence.size)
                sequence.add(Random.nextInt(4))
                playSequence()
            }
        } else {
            bestLevel = maxOf(bestLevel, sequence.size - 1)
            statusText = "Perdu au niveau ${sequence.size} ! Record : $bestLevel"
            sequence.clear()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(tr("Simon Mémoire Pro"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(statusText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Text("Niveau : ${sequence.size}  •  Record : $bestLevel", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth(0.88f)) {
            listOf(listOf(0, 1), listOf(2, 3)).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { idx ->
                        val isLit = litPad == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(colors[idx].copy(alpha = if (isLit) 1f else 0.35f))
                                .clickable { onPadTap(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLit) Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                        }
                    }
                }
            }
        }

        Button(
            onClick = ::startGame,
            enabled = !playingDemo,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if (sequence.isEmpty()) tr("Démarrer") else tr("Recommencer"))
        }
    }
}

@Composable
internal fun NeonShieldBreakerMiniGame() {
    var activeTile by remember { mutableIntStateOf(-1) }
    var isBomb by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var timeLeft by remember { mutableIntStateOf(25) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (running && timeLeft > 0 && lives > 0) {
            activeTile = Random.nextInt(9)
            isBomb = Random.nextInt(4) == 0
            delay(850)
            timeLeft = (timeLeft - 1).coerceAtLeast(0)
        }
        running = false
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(tr("Neon Shield Breaker"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(tr("Touche les boucliers bleus, évite les pièges rouges !"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Text("Score : $score", fontWeight = FontWeight.Bold, color = SuccessGreen)
            Text("Vies : $lives", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            Text("${timeLeft}s", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth(0.9f)) {
            (0..2).forEach { r ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (0..2).forEach { c ->
                        val idx = r * 3 + c
                        val hit = running && activeTile == idx
                        val bg = when {
                            hit && isBomb -> Color(0xFFEF4444)
                            hit -> Color(0xFF1D78FF)
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(bg)
                                .clickable {
                                    if (!running) return@clickable
                                    if (hit && !isBomb) {
                                        score += 10
                                        activeTile = -1
                                    } else if (hit && isBomb) {
                                        lives = (lives - 1).coerceAtLeast(0)
                                        activeTile = -1
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (hit) {
                                Icon(
                                    imageVector = if (isBomb) Icons.Rounded.Lock else Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                score = 0
                lives = 3
                timeLeft = 25
                running = true
            },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if (running) tr("En cours...") else tr("Lancer la partie (25s)"))
        }
    }
}

@Composable
internal fun ComboTimingFighterMiniGame() {
    var cursor by remember { mutableFloatStateOf(0.1f) }
    var direction by remember { mutableFloatStateOf(1f) }
    var playerHp by remember { mutableIntStateOf(100) }
    var bossHp by remember { mutableIntStateOf(100) }
    var combo by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Frappe quand le curseur est dans la zone dorée !") }
    val active = playerHp > 0 && bossHp > 0

    LaunchedEffect(active) {
        while (active) {
            cursor += direction * (0.025f + combo * 0.004f)
            if (cursor >= 0.96f) direction = -1f
            if (cursor <= 0.04f) direction = 1f
            delay(28)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(tr("Combo Timing Fighter (VIP)"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Toi : $playerHp PV", color = SuccessGreen, fontWeight = FontWeight.Bold)
            Text("Combo x$combo", color = VipGold, fontWeight = FontWeight.Bold)
            Text("Boss : $bossHp PV", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(progress = { (bossHp / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)), color = MaterialTheme.colorScheme.error)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.24f)
                    .height(42.dp)
                    .align(Alignment.Center)
                    .background(VipGold.copy(alpha = 0.45f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = (cursor * 280).dp)
                    .size(width = 14.dp, height = 42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White)
            )
        }

        Text(message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)

        if (active) {
            Button(
                onClick = {
                    val dist = abs(cursor - 0.5f)
                    when {
                        dist <= 0.12f -> {
                            val dmg = 22 + combo * 4
                            bossHp = (bossHp - dmg).coerceAtLeast(0)
                            combo++
                            message = "CRITIQUE ! -$dmg PV au boss !"
                        }
                        dist <= 0.24f -> {
                            bossHp = (bossHp - 10).coerceAtLeast(0)
                            combo = 0
                            message = "Coup simple (-10 PV). Boss riposte (-8 PV)."
                            playerHp = (playerHp - 8).coerceAtLeast(0)
                        }
                        else -> {
                            combo = 0
                            playerHp = (playerHp - 16).coerceAtLeast(0)
                            message = "Raté ! Le boss contre-attaque (-16 PV)."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = Color(0xFF1F1600)),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text(tr("FRAPPER !"), fontWeight = FontWeight.ExtraBold)
            }
        } else {
            Text(
                if (bossHp == 0) "VICTOIRE ! Boss vaincu !" else "Défaite… Réessaie pour battre le Boss.",
                color = if (bossHp == 0) SuccessGreen else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { playerHp = 100; bossHp = 100; combo = 0; message = "Nouveau combat !" },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(tr("Rejouer"))
            }
        }
    }
}

@Composable
internal fun PixelDecoderMiniGame() {
    val palette = listOf(Color(0xFF1D78FF), Color(0xFFEF4444), Color(0xFF10B981), Color(0xFFF59E0B))
    var targetIndex by remember { mutableIntStateOf(Random.nextInt(4)) }
    var board by remember { mutableStateOf(List(16) { Random.nextInt(4) }) }
    var score by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(1) }

    val remainingTarget = board.count { it == targetIndex }

    fun nextRound() {
        round++
        targetIndex = Random.nextInt(4)
        board = List(16) { Random.nextInt(4) }
    }

    LaunchedEffect(remainingTarget) {
        if (remainingTarget == 0) {
            score += 25
            nextRound()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(tr("Décodeur Pixel Arena (VIP)"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr("Élimine tous les pixels :"), style = MaterialTheme.typography.bodyMedium)
            Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(palette[targetIndex]))
        }
        Text("Score : $score  •  Manche : $round  •  Restants : $remainingTarget", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(0.9f)) {
            (0..3).forEach { r ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0..3).forEach { c ->
                        val i = r * 4 + c
                        val value = board[i]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (value == -1) MaterialTheme.colorScheme.surfaceContainer else palette[value])
                                .clickable(enabled = value != -1) {
                                    if (value == targetIndex) {
                                        board = board.toMutableList().also { it[i] = -1 }
                                        score += 5
                                    } else {
                                        score = (score - 5).coerceAtLeast(0)
                                    }
                                }
                        )
                    }
                }
            }
        }

        OutlinedButton(onClick = { score = 0; round = 0; nextRound() }) {
            Text(tr("Réinitialiser"))
        }
    }
}
