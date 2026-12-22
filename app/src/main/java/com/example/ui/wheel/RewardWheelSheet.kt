package com.example.ui.wheel

import android.graphics.Paint
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AdMobRewardedManager
import com.example.core.LocalNotificationHelper
import com.example.core.RewardedAdUiState
import com.example.core.findHostActivity
import com.example.data.WheelSpinOutcome
import com.example.model.AppPublicConfig
import com.example.model.NotificationType
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.model.WheelCatalog
import com.example.model.WheelRewardType
import com.example.model.WheelSliceConfig
import com.example.model.WheelSpinRecord
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private val WheelBlack = Color(0xFF050912)
private val WheelBlue = Color(0xFF1D78FF)
private val WheelBlueDeep = Color(0xFF0A2458)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardWheelSheet(
    userProfile: UserProfile?,
    wheelSpinsState: UiState<List<WheelSpinRecord>>,
    appConfig: AppPublicConfig,
    isGuest: Boolean,
    onRequireAuth: () -> Unit,
    onSpinWheelVerified: suspend (WheelSliceConfig, Long) -> Result<WheelSpinOutcome>,
    onRedeemPromoCode: suspend (String) -> Result<String>,
    onRewardedAdPointsEarned: suspend (Long) -> Result<Long> = {
        Result.failure(IllegalStateException("Récompense indisponible."))
    },
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var soundEnabled by remember { mutableStateOf(true) }
    var isSpinning by remember { mutableStateOf(false) }
    var wheelError by remember { mutableStateOf<String?>(null) }
    var latestOutcome by remember { mutableStateOf<WheelSpinOutcome?>(null) }
    var showWinDialog by remember { mutableStateOf(false) }

    var promoInput by remember { mutableStateOf("") }
    var promoBusy by remember { mutableStateOf(false) }
    var promoFeedback by remember { mutableStateOf<String?>(null) }

    val rewardedAdState by AdMobRewardedManager.adState.collectAsStateWithLifecycle()
    var rewardAdBusy by remember { mutableStateOf(false) }
    var rewardAdFeedback by remember { mutableStateOf<String?>(null) }
    var rewardAdSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(appConfig.adsEnabled) {
        if (appConfig.adsEnabled) {
            AdMobRewardedManager.initialize(context)
            AdMobRewardedManager.loadRewardedAd(context)
        }
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 60) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { toneGenerator?.release() }
        }
    }

    val rotationAnim = remember { Animatable(0f) }

    val maxFree = appConfig.wheelSpinsPer24h.coerceIn(1L, 5L)
    val freeRemaining = userProfile?.freeSpinsRemaining(maxFree, nowMillis) ?: maxFree.toInt()
    val extraRemaining = userProfile?.wheelExtraSpins?.toInt()?.coerceAtLeast(0) ?: 0
    val totalSpinsAvailable = freeRemaining + extraRemaining
    val millisUntilReset = userProfile?.millisUntilNextFreeSpin(nowMillis) ?: 0L
    val currentBonusPoints = userProfile?.bonusPoints ?: 0L
    val currentTier = userProfile?.resolvedTier() ?: VipTier.FREE

    val triggerSpin: () -> Unit = {
        if (isGuest) {
            onRequireAuth()
        } else if (!appConfig.wheelEnabled) {
            wheelError = "La Roue des Récompenses est temporairement en maintenance par l'admin."
        } else if (!isSpinning && totalSpinsAvailable > 0) {
            isSpinning = true
            wheelError = null
            val chosenSlice = WheelCatalog.pickWeightedSlice()
            val sliceCount = WheelCatalog.slices.size
            val sliceSweep = 360f / sliceCount

            val currentDeg = rotationAnim.value
            val normalizedCurrent = ((currentDeg % 360f) + 360f) % 360f
            val targetSliceCenterOffset = ((360f - (chosenSlice.index * sliceSweep)) % 360f + 360f) % 360f
            val jitter = (-6..6).random().toFloat()
            val desiredMod = (targetSliceCenterOffset + jitter + 360f) % 360f
            val deltaMod = ((desiredMod - normalizedCurrent) + 360f) % 360f
            val totalTarget = currentDeg + (6f * 360f) + deltaMod

            scope.launch {
                val tickJob = launch {
                    var lastBucket = floor((rotationAnim.value + (sliceSweep / 2f)) / sliceSweep).toInt()
                    while (true) {
                        val currentBucket = floor((rotationAnim.value + (sliceSweep / 2f)) / sliceSweep).toInt()
                        if (currentBucket != lastBucket) {
                            lastBucket = currentBucket
                            if (soundEnabled) {
                                runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 22) }
                            }
                        }
                        delay(35L)
                    }
                }

                rotationAnim.animateTo(
                    targetValue = totalTarget,
                    animationSpec = tween(durationMillis = 4200, easing = FastOutSlowInEasing)
                )
                tickJob.cancel()

                onSpinWheelVerified(chosenSlice, maxFree)
                    .onSuccess { outcome ->
                        latestOutcome = outcome
                        showWinDialog = true
                        if (soundEnabled) {
                            val tone = if (outcome.slice.rewardType == WheelRewardType.ZERO || outcome.slice.rewardType == WheelRewardType.NO_LUCK) {
                                ToneGenerator.TONE_PROP_NACK
                            } else {
                                ToneGenerator.TONE_PROP_ACK
                            }
                            runCatching { toneGenerator?.startTone(tone, 260) }
                        }
                        val notifBody = buildOutcomeDescription(outcome, currentBonusPoints + outcome.pointsAwarded)
                        if (userProfile?.notificationsEnabled != false) {
                            LocalNotificationHelper.showNotification(
                                context = context,
                                id = (System.currentTimeMillis() and 0xFFFF).toInt(),
                                title = "Roue des Récompenses : ${outcome.slice.title}",
                                body = notifBody,
                                type = NotificationType.ANNOUNCEMENT
                            )
                        }
                    }
                    .onFailure { err ->
                        wheelError = err.localizedMessage ?: "Erreur lors de l'attribution de la récompense."
                    }

                isSpinning = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isSpinning) onDismiss() },
        sheetState = sheetState,
        containerColor = WheelBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
                .imePadding()
                .testTag("reward_wheel_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Roue des Récompenses",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "$maxFree tours gratuits / 24h • Points & VIP instantanés",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
                IconButton(onClick = { soundEnabled = !soundEnabled }) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = if (soundEnabled) "Couper le son" else "Activer le son",
                        tint = if (soundEnabled) WheelBlue else Color.White.copy(alpha = 0.6f)
                    )
                }
                IconButton(
                    onClick = { if (!isSpinning) onDismiss() },
                    enabled = !isSpinning
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fermer", tint = Color.White)
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Balance & Spin Counters
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = WheelBlueDeep.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WheelBlue.copy(alpha = 0.55f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Solde points", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                                Text(
                                    text = "$currentBonusPoints pts",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Statut : ${currentTier.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentTier == VipTier.FREE) WheelBlue else VipGold
                                )
                            }
                        }
                        Surface(
                            color = Color(0xFF0C1426),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Tours disponibles", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                                Text(
                                    text = "$totalSpinsAvailable tour(s)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (totalSpinsAvailable > 0) WheelBlue else Color.White.copy(alpha = 0.65f)
                                )
                                Text(
                                    text = "$freeRemaining gratuits + $extraRemaining bonus",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                }

                if (userProfile?.wheelDoubleNext == true) {
                    item {
                        Surface(
                            color = WheelBlue.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, WheelBlue),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "BONUS 2X ACTIF sur votre prochain tirage !",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Wheel Visual + Central Button
                item {
                    Surface(
                        color = Color(0xFF0A1120),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, WheelBlue.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (!appConfig.wheelEnabled) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Lock, null, tint = Color.White)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "La roue est mise en pause par l'administrateur.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(312.dp)
                            ) {
                                FortuneWheelCanvas(
                                    slices = WheelCatalog.slices,
                                    rotationDegrees = rotationAnim.value,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Central "TOURNER LA ROUE" button
                                Surface(
                                    shape = CircleShape,
                                    color = if (totalSpinsAvailable > 0 && appConfig.wheelEnabled && !isSpinning) WheelBlue else Color(0xFF1E293B),
                                    border = BorderStroke(4.dp, WheelBlack),
                                    modifier = Modifier
                                        .size(104.dp)
                                        .shadow(10.dp, CircleShape)
                                        .clip(CircleShape)
                                        .clickable(
                                            enabled = !isSpinning && (isGuest || (totalSpinsAvailable > 0 && appConfig.wheelEnabled)),
                                            onClick = triggerSpin
                                        )
                                        .testTag("spin_wheel_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.radialGradient(
                                                    colors = if (totalSpinsAvailable > 0 && appConfig.wheelEnabled) {
                                                        listOf(Color(0xFF3894FF), WheelBlue, WheelBlueDeep)
                                                    } else {
                                                        listOf(Color(0xFF334155), Color(0xFF1E293B))
                                                    }
                                                )
                                            )
                                            .padding(8.dp)
                                    ) {
                                        if (isSpinning) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 3.dp,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        } else {
                                            Text(
                                                text = if (isGuest) "CONNEXION" else "TOURNER\nLA ROUE",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.sp,
                                                    lineHeight = 14.sp
                                                ),
                                                color = Color.White,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            // Countdown when free spins are exhausted
                            Surface(
                                color = WheelBlack,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.Schedule, null, tint = WheelBlue, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            isGuest -> "Connectez-vous pour obtenir $maxFree tours gratuits / 24h"
                                            freeRemaining > 0 -> "$freeRemaining/$maxFree tours gratuits disponibles maintenant"
                                            millisUntilReset > 0L -> "Prochain tour gratuit dans ${formatCountdown(millisUntilReset)}"
                                            else -> "Vos $maxFree tours gratuits sont prêts !"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }

                            if (wheelError != null) {
                                Text(
                                    text = wheelError ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center
                                )
                            }

                            val outcome = latestOutcome
                            if (outcome != null) {
                                Surface(
                                    color = WheelBlue.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, WheelBlue),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.EmojiEvents, null, tint = VipGold)
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = buildOutcomeDescription(outcome, currentBonusPoints),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Code Promo Redemption Card
                item {
                    Surface(
                        color = Color(0xFF0A1120),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ConfirmationNumber, null, tint = WheelBlue)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Utiliser un Code Promo",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "Entrez un code promo officiel (ex: HAGAMING100 ou ROUEBONUS) pour recevoir des points, des jours VIP ou des tours supplémentaires.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = promoInput,
                                    onValueChange = { promoInput = it.uppercase() },
                                    placeholder = { Text("Code promo...") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("promo_code_input")
                                )
                                Button(
                                    onClick = {
                                        if (isGuest) {
                                            onRequireAuth()
                                        } else if (promoInput.isNotBlank() && !promoBusy) {
                                            promoBusy = true
                                            promoFeedback = null
                                            scope.launch {
                                                val res = onRedeemPromoCode(promoInput)
                                                promoFeedback = res.fold(
                                                    onSuccess = { msg ->
                                                        promoInput = ""
                                                        msg
                                                    },
                                                    onFailure = { it.localizedMessage ?: "Code promo invalide." }
                                                )
                                                promoBusy = false
                                            }
                                        }
                                    },
                                    enabled = !promoBusy && (isGuest || promoInput.isNotBlank()),
                                    colors = ButtonDefaults.buttonColors(containerColor = WheelBlue, contentColor = Color.White),
                                    modifier = Modifier.testTag("redeem_promo_button")
                                ) {
                                    Text(if (promoBusy) "..." else "Activer")
                                }
                            }
                            promoFeedback?.let { feedback ->
                                Text(
                                    text = feedback,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WheelBlue
                                )
                            }
                        }
                    }
                }

                // Optional Rewarded Ad Bonus Points Card (user-initiated only, disabled when adsEnabled is false)
                if (appConfig.adsEnabled) {
                    item {
                        val isAdReady = rewardedAdState is RewardedAdUiState.Ready
                        val isAdLoading = rewardedAdState is RewardedAdUiState.Loading
                        val bonusPointsReward = 25L

                    Surface(
                        color = Color(0xFF0A1120),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, VipGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = "Vidéo récompensée",
                                    tint = VipGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Bonus vidéo (+$bonusPointsReward pts)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "Regardez une courte vidéo publicitaire pour gagner +$bonusPointsReward points bonus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                            Button(
                                onClick = {
                                    if (isGuest) {
                                        onRequireAuth()
                                    } else if (rewardAdBusy) {
                                        return@Button
                                    } else if (!isAdReady) {
                                        rewardAdSuccess = false
                                        rewardAdFeedback = if (isAdLoading) {
                                            "Chargement de la vidéo en cours. Patientez quelques secondes."
                                        } else {
                                            "Aucune vidéo disponible pour le moment. Nouvelle tentative lancée."
                                        }
                                        AdMobRewardedManager.loadRewardedAd(context)
                                    } else {
                                        val activity = context.findHostActivity()
                                        if (activity == null) {
                                            rewardAdSuccess = false
                                            rewardAdFeedback = "Impossible d'ouvrir la vidéo actuellement."
                                            return@Button
                                        }
                                        rewardAdFeedback = null
                                        AdMobRewardedManager.showRewardedAd(
                                            activity = activity,
                                            onRewardEarned = { _, _ ->
                                                rewardAdBusy = true
                                                scope.launch {
                                                    val res = onRewardedAdPointsEarned(bonusPointsReward)
                                                    res.fold(
                                                        onSuccess = { awarded ->
                                                            rewardAdSuccess = true
                                                            rewardAdFeedback = if (awarded > 0L) {
                                                                "Récompense confirmée : +$awarded pts bonus ajoutés !"
                                                            } else {
                                                                "Récompense déjà créditée."
                                                            }
                                                        },
                                                        onFailure = { err ->
                                                            rewardAdSuccess = false
                                                            rewardAdFeedback = err.localizedMessage
                                                                ?: "Impossible d'enregistrer les points pour le moment."
                                                        }
                                                    )
                                                    rewardAdBusy = false
                                                }
                                            },
                                            onClosedWithoutReward = {
                                                rewardAdSuccess = false
                                                rewardAdFeedback = "Vidéo fermée avant la fin : aucun point attribué."
                                            },
                                            onUnavailable = { reason ->
                                                rewardAdSuccess = false
                                                rewardAdFeedback = reason
                                            }
                                        )
                                    }
                                },
                                enabled = !rewardAdBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isGuest || isAdReady) VipGold else WheelBlueDeep,
                                    contentColor = if (isGuest || isAdReady) Color(0xFF0A1120) else Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("watch_rewarded_ad_button")
                            ) {
                                when {
                                    isGuest -> Text("Connexion requise (+$bonusPointsReward pts)")
                                    rewardAdBusy -> CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFF0A1120)
                                    )
                                    isAdLoading -> Text("Chargement de la vidéo...")
                                    isAdReady -> Text("Regarder une vidéo (+$bonusPointsReward pts)")
                                    else -> Text("Indisponible — Réessayer")
                                }
                            }
                            rewardAdFeedback?.let { msg ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (rewardAdSuccess) SuccessGreen else WheelBlue
                                )
                            }
                        }
                    }
                    }
                }

                // Rewards Legend (all 10 slices)
                item {
                    Surface(
                        color = Color(0xFF0A1120),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Casino, null, tint = WheelBlue, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Récompenses de la roue (10 cases)", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            }
                            WheelCatalog.slices.forEach { s ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(s.colorHex))
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = s.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Spin History
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.History, null, tint = WheelBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("Historique des gains", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                }

                when (wheelSpinsState) {
                    is UiState.Loading -> item { LoadingStateBox() }
                    is UiState.Error -> item { ErrorStateCard(wheelSpinsState.message) }
                    is UiState.Success -> {
                        val spins = wheelSpinsState.data
                        if (spins.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Casino,
                                    title = "Aucun tirage effectué",
                                    subtitle = "Lancez la roue pour gagner des points ou des jours VIP !"
                                )
                            }
                        } else {
                            itemsIndexed(spins, key = { _, sp -> sp.id }) { _, spin ->
                                Surface(
                                    color = Color(0xFF0C1426),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = spin.rewardLabel,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = formatSpinDate(spin.createdAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.65f)
                                            )
                                        }
                                        if (spin.multiplierApplied > 1L) {
                                            Surface(
                                                color = WheelBlue.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier.padding(end = 6.dp)
                                            ) {
                                                Text(
                                                    text = "x${spin.multiplierApplied}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        when {
                                            spin.vipDaysAwarded > 0L -> Surface(
                                                color = VipGold.copy(alpha = 0.22f),
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.WorkspacePremium, null, tint = VipGold, modifier = Modifier.size(13.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("+${spin.vipDaysAwarded}j VIP", style = MaterialTheme.typography.labelSmall, color = VipGold)
                                                }
                                            }
                                            spin.pointsAwarded > 0L -> Surface(
                                                color = SuccessGreen.copy(alpha = 0.22f),
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "+${spin.pointsAwarded} pts",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SuccessGreen,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            else -> Text(
                                                text = spin.resolvedRewardType().let {
                                                    if (it == WheelRewardType.DOUBLE_TURN) "2X / +2 tours" else "0 pt"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = WheelBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(18.dp)) }
            }
        }
    }

    val outcome = latestOutcome
    if (showWinDialog && outcome != null) {
        val isLoss = outcome.slice.rewardType == WheelRewardType.ZERO || outcome.slice.rewardType == WheelRewardType.NO_LUCK
        AlertDialog(
            onDismissRequest = { showWinDialog = false },
            containerColor = Color(0xFF0A1120),
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = {
                Text(
                    text = if (isLoss) "Dommage !" else "Félicitations !",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(buildOutcomeDescription(outcome, currentBonusPoints))
                    if (outcome.vipDaysAwarded > 0L) {
                        Text(
                            "Votre abonnement VIP (${currentTier.label}) a été mis à jour instantanément !",
                            style = MaterialTheme.typography.bodySmall,
                            color = VipGold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showWinDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = WheelBlue, contentColor = Color.White)
                ) {
                    Text("Super !")
                }
            }
        )
    }
}

@Composable
private fun FortuneWheelCanvas(
    slices: List<WheelSliceConfig>,
    rotationDegrees: Float,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        Paint().apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
    }

    Canvas(modifier = modifier) {
        val outerRadius = size.minDimension / 2f - 8f
        val wheelRadius = outerRadius - 14f
        val center = Offset(size.width / 2f, size.height / 2f)
        val topLeft = Offset(center.x - wheelRadius, center.y - wheelRadius)
        val arcSize = Size(wheelRadius * 2f, wheelRadius * 2f)
        val sweep = 360f / slices.size

        // Outer black & blue metallic ring
        drawCircle(
            color = Color(0xFF0B1324),
            radius = outerRadius,
            center = center
        )
        drawCircle(
            color = WheelBlue,
            radius = outerRadius,
            center = center,
            style = Stroke(width = 6f)
        )

        // Rotating wheel slices + radial labels
        rotate(degrees = rotationDegrees, pivot = center) {
            slices.forEachIndexed { idx, slice ->
                val startAngle = -90f + (idx * sweep) - (sweep / 2f)
                drawArc(
                    color = Color(slice.colorHex),
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = arcSize
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.85f),
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 2.6f)
                )

                // Draw text along the slice centerline
                val midAngleDeg = startAngle + sweep / 2f
                val midRad = Math.toRadians(midAngleDeg.toDouble())
                val textRadius = wheelRadius * 0.67f
                val tx = center.x + (textRadius * cos(midRad)).toFloat()
                val ty = center.y + (textRadius * sin(midRad)).toFloat()

                labelPaint.textSize = wheelRadius * 0.095f
                drawContext.canvas.nativeCanvas.apply {
                    save()
                    translate(tx, ty)
                    rotate(midAngleDeg + 90f)
                    drawText(slice.shortLabel, 0f, labelPaint.textSize * 0.35f, labelPaint)
                    restore()
                }
            }
        }

        // LED dots around outer rim
        val ledCount = 20
        val ledRadiusRing = outerRadius - 6f
        for (i in 0 until ledCount) {
            val a = Math.toRadians((i * (360.0 / ledCount)))
            val lx = center.x + (ledRadiusRing * cos(a)).toFloat()
            val ly = center.y + (ledRadiusRing * sin(a)).toFloat()
            drawCircle(
                color = if (i % 2 == 0) Color.White else WheelBlue,
                radius = 3.5f,
                center = Offset(lx, ly)
            )
        }

        // Top Pointer Triangle
        val pointerPath = Path().apply {
            moveTo(center.x, center.y - wheelRadius + 16f)
            lineTo(center.x - 16f, center.y - outerRadius - 6f)
            lineTo(center.x + 16f, center.y - outerRadius - 6f)
            close()
        }
        drawPath(path = pointerPath, color = Color.White)
        drawPath(path = pointerPath, color = WheelBlue, style = Stroke(width = 3f))
    }
}

private fun buildOutcomeDescription(outcome: WheelSpinOutcome, totalBonusPoints: Long): String {
    val multSuffix = if (outcome.multiplierApplied > 1L) " (Bonus 2X appliqué !)" else ""
    return when (outcome.slice.rewardType) {
        WheelRewardType.ZERO, WheelRewardType.NO_LUCK ->
            "Pas de chance cette fois ! Réessayez au prochain tour. Solde : $totalBonusPoints pts."
        WheelRewardType.POINTS ->
            "Vous avez gagné ${outcome.pointsAwarded} points$multSuffix ! Total points bonus : $totalBonusPoints pts."
        WheelRewardType.VIP_1_WEEK, WheelRewardType.VIP_2_WEEKS ->
            "Vous avez gagné ${outcome.vipDaysAwarded} jours VIP$multSuffix !"
        WheelRewardType.DOUBLE_TURN ->
            "Vous avez gagné 2X double tourne (+${outcome.extraSpinsAwarded} tours + bonus 2X sur le prochain gain) !"
    }
}

private fun formatCountdown(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

private fun formatSpinDate(ts: com.google.firebase.Timestamp?): String {
    if (ts == null) return "À l'instant"
    val sdf = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.FRENCH)
    return sdf.format(ts.toDate())
}
