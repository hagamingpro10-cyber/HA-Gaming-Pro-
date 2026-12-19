package com.example.ui.games

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.AdNetworkBannerBar
import com.example.core.CompatibilityReport
import com.example.core.CompatibilityVerdict
import com.example.core.DeviceCompatibilityHelper
import com.example.core.ImageImportHelper
import com.example.core.LocalAppStrings
import com.example.core.YouTubeHelper
import com.example.core.tr
import com.example.core.trDynamic
import com.example.core.trDynamicList
import com.example.model.AppPublicConfig
import com.example.model.GameItem
import com.example.model.GameReview
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.ui.components.GameCoverImage
import com.example.ui.components.SocialNetworksGrid
import com.example.ui.components.TierBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import com.example.ui.theme.WarningAmber
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import kotlin.math.abs

private val AccentRed = Color(0xFFDC2626)
private val ReviewCardDark = Color(0xFF141418)
private val StarAmber = Color(0xFFF59E0B)

@Composable
fun GameDetailScreen(
    game: GameItem,
    userProfile: UserProfile?,
    reviewsFlow: Flow<List<GameReview>>,
    allGames: List<GameItem> = emptyList(),
    isFavorite: Boolean = false,
    isLiked: Boolean = false,
    appConfig: AppPublicConfig = AppPublicConfig(),
    isGuest: Boolean = false,
    showAds: Boolean = appConfig.adsEnabled && !(userProfile?.resolvedTier()?.isAdFree ?: false),
    onRequireAuth: () -> Unit = {},
    onBack: () -> Unit,
    onIncrementViews: (GameItem) -> Unit = {},
    onOpenSuggestedGame: (GameItem) -> Unit = {},
    onRecordDownload: (GameItem, String) -> Unit,
    onToggleFavorite: (GameItem, Boolean) -> Unit = { _, _ -> },
    onToggleLike: (GameItem, Boolean) -> Unit = { _, _ -> },
    onShareGame: (GameItem) -> Unit = {},
    onReportBrokenLink: (GameItem, String) -> Unit = { _, _ -> },
    onSubmitReview: (GameItem, Int, String) -> Unit,
    onOpenVip: () -> Unit,
    onAskAi: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val reviews by reviewsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val userTier = userProfile?.resolvedTier() ?: VipTier.FREE
    val requiredTier = game.resolvedRequiredTier()
    val hasAccess = !isGuest && userTier.rank >= requiredTier.rank

    var ratingInput by remember { mutableIntStateOf(5) }
    var commentInput by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    var compatReport by remember { mutableStateOf<CompatibilityReport?>(null) }
    var checkingCompat by remember { mutableStateOf(true) }

    LaunchedEffect(game.id) {
        onIncrementViews(game)
        checkingCompat = true
        compatReport = DeviceCompatibilityHelper.runCompatibilityCheck(context, game)
        checkingCompat = false
    }

    val effectiveReviewCount = if (reviews.isNotEmpty()) reviews.size.toLong() else game.ratingCount
    val effectiveAvgRating = remember(reviews, game.ratingAvg) {
        if (reviews.isNotEmpty()) reviews.map { it.rating.toDouble() }.average()
        else game.ratingAvg
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Edge-to-Edge Hero Banner + Cover Thumbnail + Title + Overlapping Body Container
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    ) {
                        GameCoverImage(
                            imageKey = game.resolvedBannerImageKey(),
                            contentDescription = game.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFF050811).copy(alpha = 0.55f),
                                            Color(0xFF050811).copy(alpha = 0.25f),
                                            Color(0xFF050811).copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f)),
                                shadowElevation = 8.dp,
                                modifier = Modifier.size(82.dp)
                            ) {
                                GameCoverImage(
                                    imageKey = game.coverImageKey,
                                    contentDescription = "Jaquette ${game.title}",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = game.category.uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    TierBadge(tier = requiredTier)
                                }
                                Text(
                                    text = trDynamic(game.title),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 26.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Overlapping Rounded Sheet Top
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-18).dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 4-Column Metrics Row: Rating | Downloads | Views | File Size
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = String.format("%.1f", effectiveAvgRating),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Icon(Icons.Rounded.Star, null, tint = StarAmber, modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = "$effectiveReviewCount ${tr("avis")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                VerticalDivider(modifier = Modifier.height(30.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.Download,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = formatCompactDownloads(game.downloadCount),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    Text(
                                        text = tr("Téléchargements"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                VerticalDivider(modifier = Modifier.height(30.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.Visibility,
                                            contentDescription = tr("Vues"),
                                            tint = Color(0xFF60A5FA),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = formatCompactDownloads(game.viewsCount),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF60A5FA)
                                        )
                                    }
                                    Text(
                                        text = tr("Vues"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                VerticalDivider(modifier = Modifier.height(30.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (game.fileSize.isBlank()) tr("Varié") else game.fileSize,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tr("Taille"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Category, PlayMode, Genre & Platform Pills
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MetaBadge(label = game.category)
                                MetaBadge(label = game.version)
                                MetaBadge(label = tr(game.resolvedPlayModeLabel()))
                                if (game.genre.isNotBlank()) {
                                    MetaBadge(label = trDynamic(game.genre))
                                }
                            }

                            // Action Row: Favoris | Like (J'aime) | Partager
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (isGuest) onRequireAuth() else onToggleFavorite(game, isFavorite)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isFavorite) AccentRed.copy(alpha = 0.14f) else Color.Transparent,
                                        contentColor = if (isFavorite) AccentRed else MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isFavorite) AccentRed.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("game_favorite_button")
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = tr("Favoris"),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (isFavorite) tr("Favori") else tr("Favoris"),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (isGuest) onRequireAuth() else onToggleLike(game, isLiked)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isLiked) Color(0xFF1D78FF).copy(alpha = 0.16f) else Color.Transparent,
                                        contentColor = if (isLiked) Color(0xFF60A5FA) else MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isLiked) Color(0xFF1D78FF).copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("game_like_button")
                                ) {
                                    Icon(
                                        imageVector = if (isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                                        contentDescription = tr("J'aime"),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (game.likesCount > 0L) "${tr("Like")} (${game.likesCount})" else tr("Like"),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val shareLink = appConfig.playStoreUrl.ifBlank {
                                            "https://hagamingpro.app/games/${game.id}"
                                        }
                                        val shareBody = "Découvre ${game.title} (${game.category}) sur HA Gaming Pro ! $shareLink"
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "${game.title} — HA Gaming Pro")
                                            putExtra(Intent.EXTRA_TEXT, shareBody)
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(shareIntent, "Partager ${game.title}"))
                                        }
                                        if (!isGuest) {
                                            onShareGame(game)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("game_share_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = tr("Partager"),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = tr("Partager"),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Real Phone Compatibility Checker Card (Download moved right before Install Video)
            item {
                val report = compatReport
                val verdictColor = when (report?.verdict) {
                    CompatibilityVerdict.EXCELLENT -> SuccessGreen
                    CompatibilityVerdict.PLAYABLE -> WarningAmber
                    CompatibilityVerdict.INCOMPATIBLE -> MaterialTheme.colorScheme.error
                    null -> MaterialTheme.colorScheme.primary
                }
                val verdictLabel = when (report?.verdict) {
                    CompatibilityVerdict.EXCELLENT -> strings.compatibleExcellent
                    CompatibilityVerdict.PLAYABLE -> strings.playableNotSmooth
                    CompatibilityVerdict.INCOMPATIBLE -> strings.notCompatible
                    null -> tr("Analyse...")
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, verdictColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("device_compatibility_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PhoneAndroid, null, tint = verdictColor)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.compatibilityTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        checkingCompat = true
                                        compatReport = DeviceCompatibilityHelper.runCompatibilityCheck(context, game)
                                        checkingCompat = false
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("retest_compatibility_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.retestButton, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        if (checkingCompat || report == null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(tr("Lecture des spécifications matérielles..."), style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = verdictColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = verdictLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = verdictColor,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Text(
                                    text = "${report.score} / 100",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = verdictColor
                                )
                            }

                            LinearProgressIndicator(
                                progress = { report.score / 100f },
                                color = verdictColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )

                            Text(
                                text = "${tr("Appareil détecté :")} ${report.device.modelName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = trDynamic(report.summaryExplanation),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            report.checks.forEach { check ->
                                val itemColor = when (check.verdict) {
                                    CompatibilityVerdict.EXCELLENT -> SuccessGreen
                                    CompatibilityVerdict.PLAYABLE -> WarningAmber
                                    CompatibilityVerdict.INCOMPATIBLE -> MaterialTheme.colorScheme.error
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(trDynamic(check.componentName), style = MaterialTheme.typography.labelLarge)
                                            Text(
                                                text = check.detectedSpec,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = itemColor
                                            )
                                        }
                                        Text(
                                            text = "${tr("Requis :")} ${trDynamic(check.requiredSpec)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Screenshots
            if (game.screenshotKeys.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionRedHeader(tr("Captures d'écran"))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(game.screenshotKeys) { key ->
                                GameCoverImage(
                                    imageKey = key,
                                    contentDescription = "Capture ${game.title}",
                                    modifier = Modifier
                                        .width(230.dp)
                                        .height(132.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                        }
                    }
                }
            }

            // 5. Description & Features
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionRedHeader(tr("Description"))
                        Text(trDynamic(game.fullDescription.ifBlank { game.shortDescription }), style = MaterialTheme.typography.bodyMedium)

                        if (game.features.isNotEmpty()) {
                            val translatedFeatures = trDynamicList(game.features)
                            Spacer(Modifier.height(4.dp))
                            Text(tr("Points forts"), style = MaterialTheme.typography.titleSmall)
                            translatedFeatures.forEach { feat ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(feat, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            // 6. Min & Recommended Specs
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionRedHeader(tr("Configurations requises"))
                        Text(tr("Minimale :"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(trDynamic(game.minSpecs), style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(2.dp))
                        Text(tr("Recommandée :"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        Text(trDynamic(game.recommendedSpecs), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // 6A-bis. Monetag / Adsterra Banner inside Game Detail (for Free / Standard or Admin Ad Preview)
            if (appConfig.adsEnabled && showAds) {
                item {
                    AdNetworkBannerBar(
                        appConfig = appConfig,
                        visible = true,
                        onOpenVip = { if (isGuest) onRequireAuth() else onOpenVip() },
                        preferAdsterraOnBoth = true,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // 6B. Download Links Card (placed right before Install Video, with animated Download CTA)
            item {
                val links = remember(game.id, game.downloadUrl, game.downloadLinks) {
                    game.resolvedDownloadLinks()
                }
                val downloadTransition = rememberInfiniteTransition(label = "download_cta")
                val pulseScale by downloadTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.028f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(920, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "download_pulse"
                )
                val glowAlpha by downloadTransition.animateFloat(
                    initialValue = 0.35f,
                    targetValue = 0.95f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1050, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "download_glow"
                )
                val iconBounce by downloadTransition.animateFloat(
                    initialValue = -2.5f,
                    targetValue = 2.5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(680, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "download_icon_bounce"
                )

                fun triggerDownload(chosenUrl: String) {
                    if (isGuest) {
                        onRequireAuth()
                    } else if (hasAccess) {
                        onRecordDownload(game, chosenUrl)
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(chosenUrl))
                            context.startActivity(intent)
                        }.onFailure {
                            Toast.makeText(context, "Lien invalide ou aucune application disponible.", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        onOpenVip()
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        1.4.dp,
                        if (hasAccess) AccentRed.copy(alpha = glowAlpha * 0.65f) else VipGold.copy(alpha = glowAlpha * 0.65f)
                    ),
                    tonalElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        links.forEachIndexed { idx, downloadLink ->
                            val isPrimary = idx == 0
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                    }
                                    .border(
                                        width = if (isPrimary) 2.dp else 1.5.dp,
                                        color = if (hasAccess) {
                                            (if (isPrimary) AccentRed else Color(0xFF1D78FF)).copy(alpha = glowAlpha)
                                        } else {
                                            VipGold.copy(alpha = glowAlpha)
                                        },
                                        shape = RoundedCornerShape(50)
                                    )
                                    .padding(2.dp)
                            ) {
                                Button(
                                    onClick = { triggerDownload(downloadLink.url) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            !hasAccess -> VipGold
                                            isPrimary -> AccentRed
                                            else -> Color(0xFF1D78FF)
                                        },
                                        contentColor = if (!hasAccess) Color(0xFF050912) else Color.White
                                    ),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (isPrimary) 54.dp else 50.dp)
                                        .testTag(if (isPrimary) "download_game_button" else "download_game_link_${idx + 1}")
                                ) {
                                    Icon(
                                        imageVector = if (hasAccess) Icons.Rounded.Download else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.graphicsLayer {
                                            translationY = if (hasAccess) iconBounce else 0f
                                        }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            isGuest -> tr("SE CONNECTER POUR TÉLÉCHARGER")
                                            !hasAccess -> if (isPrimary) {
                                                "${tr("DÉBLOQUER AVEC")} ${tr(requiredTier.label).uppercase()}"
                                            } else {
                                                "${tr("Pass")} ${tr(requiredTier.label)} ${tr("requis")}"
                                            }
                                            isPrimary && links.size > 1 -> "${trDynamic(downloadLink.label).uppercase()} (${game.fileSize})"
                                            isPrimary -> "${tr("TÉLÉCHARGER")} (${game.fileSize})"
                                            else -> "${tr("Lien")} ${idx + 1} • ${trDynamic(downloadLink.label)}"
                                        },
                                        style = (if (isPrimary) MaterialTheme.typography.titleSmall else MaterialTheme.typography.labelLarge)
                                            .copy(fontWeight = FontWeight.ExtraBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (game.archivePassword.isNotBlank()) {
                            val clipboard = LocalClipboardManager.current
                            val dashColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f))
                                    .drawBehind {
                                        drawRoundRect(
                                            color = dashColor,
                                            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                                            style = Stroke(
                                                width = 1.5.dp.toPx(),
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)
                                            )
                                        )
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("game_archive_password_box")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = tr("Mot de passe :"),
                                        tint = AccentRed,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .graphicsLayer { rotationZ = -35f }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr("Mot de passe :"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = game.archivePassword,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val copiedMsg = tr("Mot de passe copié !")
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(game.archivePassword))
                                            Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("copy_archive_password_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = tr("Copier"),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = tr("Copier"),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                }
                            }
                        }

                        if (!userTier.isAdFree) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { if (isGuest) onRequireAuth() else onOpenVip() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Diamond, null, tint = VipGold, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tr("Avec Premium : liens directs, sans attente ni pub"),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = VipGold
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${tr("Compatibilité :")} ${trDynamic(game.compatibility)}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Text(
                                        text = "${tr("Publié le")} ${formatTimestamp(game.createdAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        if (isGuest) onRequireAuth()
                                        else showReportDialog = true
                                    },
                                    modifier = Modifier.testTag("report_broken_link_button")
                                ) {
                                    Icon(Icons.Rounded.Flag, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = tr("Signaler"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7. Install Tutorial (+ Video Banner)
            item {
                val videoUrl = game.installVideoUrl.trim()
                val videoBannerKey = remember(videoUrl, game.bannerImageKey, game.coverImageKey) {
                    YouTubeHelper.resolveVideoBannerKey(videoUrl, game.resolvedBannerImageKey())
                }

                fun openInstallVideo() {
                    if (videoUrl.isNotBlank()) {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl)))
                        }.onFailure {
                            Toast.makeText(context, "Impossible d'ouvrir la vidéo d'installation.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionRedHeader(tr("Tutoriel d'installation"))

                        if (videoUrl.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(175.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { openInstallVideo() }
                            ) {
                                GameCoverImage(
                                    imageKey = videoBannerKey,
                                    fallbackImageKey = game.resolvedBannerImageKey(),
                                    contentDescription = "Vidéo d'installation ${game.title}",
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF050912).copy(alpha = 0.28f))
                                )
                                Surface(
                                    color = AccentRed,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = tr("Vidéo d'installation"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(54.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = tr("Lire la vidéo d'installation"),
                                            tint = Color(0xFF050912),
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = { openInstallVideo() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.PlayCircleFilled, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Regarder la vidéo d'installation"))
                            }
                        }

                        Text(trDynamic(game.installTutorial), style = MaterialTheme.typography.bodyMedium)
                        OutlinedButton(
                            onClick = {
                                onAskAi("Aide-moi étape par étape à installer ${game.title} (${game.category}) sur mon appareil.")
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr("Aide d'installation avec H.A Gaming AI"))
                        }
                    }
                }
            }

            // 7b. "| Réseaux sociaux" Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionRedHeader(tr("Réseaux sociaux"))
                    SocialNetworksGrid(appConfig = appConfig)
                }
            }

            // 8. "| Notes et avis" Section + Rating Distribution + Dark "Note ce jeu !" Card
            item {
                val starCounts = remember(reviews, effectiveReviewCount, effectiveAvgRating) {
                    if (reviews.isNotEmpty()) {
                        (5 downTo 1).associateWith { star ->
                            reviews.count { it.rating.toInt() == star }.toFloat() / reviews.size.toFloat()
                        }
                    } else if (effectiveReviewCount > 0L) {
                        val avg = effectiveAvgRating.coerceIn(1.0, 5.0)
                        mapOf(
                            5 to ((avg - 3.0).coerceIn(0.15, 0.75)).toFloat(),
                            4 to 0.35f,
                            3 to 0.15f,
                            2 to 0.10f,
                            1 to ((5.0 - avg) * 0.15).coerceIn(0.05, 0.45).toFloat()
                        )
                    } else {
                        mapOf(5 to 0f, 4 to 0f, 3 to 0f, 2 to 0f, 1 to 0f)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SectionRedHeader(tr("Notes et avis"))

                    // Average Score + 5 Distribution Bars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = String.format("%.1f", effectiveAvgRating),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 38.sp
                                )
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                (1..5).forEach { idx ->
                                    Icon(
                                        imageVector = if (idx <= effectiveAvgRating.toInt()) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = null,
                                        tint = StarAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "$effectiveReviewCount ${tr("avis")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            (5 downTo 1).forEach { star ->
                                val ratio = (starCounts[star] ?: 0f).coerceIn(0f, 1f)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "$star",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(12.dp)
                                    )
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        color = StarAmber,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }

                    // Dark "Note ce jeu !" Card matching attachment
                    Surface(
                        color = ReviewCardDark,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = StarAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tr("Note ce jeu !"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Text(
                                text = tr("Ton avis aide les autres joueurs à décider"),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (1..5).forEach { star ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable { ratingInput = star }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "$star",
                                            tint = if (star <= ratingInput) StarAmber else Color(0xFF4B5563),
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = commentInput,
                                onValueChange = { commentInput = it },
                                placeholder = {
                                    Text(
                                        text = tr("Ton avis sur ce jeu (obligatoire)..."),
                                        color = Color(0xFF94A3B8)
                                    )
                                },
                                minLines = 3,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = AccentRed,
                                    unfocusedBorderColor = Color(0xFF334155),
                                    cursorColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("game_review_input")
                            )

                            Button(
                                onClick = {
                                    if (isGuest) {
                                        onRequireAuth()
                                    } else if (commentInput.isNotBlank()) {
                                        onSubmitReview(game, ratingInput, commentInput.trim())
                                        commentInput = ""
                                    }
                                },
                                enabled = isGuest || commentInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentRed,
                                    contentColor = Color.White,
                                    disabledContainerColor = AccentRed.copy(alpha = 0.45f),
                                    disabledContentColor = Color.White.copy(alpha = 0.7f)
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("game_review_submit")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isGuest) tr("SE CONNECTER POUR PUBLIER") else tr("PUBLIER MON AVIS"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                        }
                    }
                }
            }

            // 9. Reviews list
            items(reviews, key = { it.id }) { review ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ReviewInitialAvatar(
                            photoUrl = review.authorPhotoUrl,
                            displayName = review.authorName
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = review.authorName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = trDynamic(formatRelativeReviewTime(review.createdAt)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            (1..5).forEach { idx ->
                                Icon(
                                    imageVector = if (idx <= review.rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = null,
                                    tint = StarAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = trDynamic(review.comment),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 52.dp, bottom = 10.dp)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
                }
            }

            // 10. Auto-Suggested Games ("Peut-être vous l'aimerez")
            item {
                val suggestedGames = remember(allGames, game.id, game.category, game.genre, game.playMode) {
                    allGames
                        .filter { it.id != game.id }
                        .sortedByDescending { candidate ->
                            var score = 0
                            if (candidate.category.equals(game.category, ignoreCase = true)) score += 45
                            if (game.genre.isNotBlank() && candidate.genre.equals(game.genre, ignoreCase = true)) score += 35
                            if (candidate.playMode == game.playMode) score += 15
                            if (candidate.featured) score += 10
                            score + (candidate.ratingAvg * 4).toInt() + (candidate.downloadCount.coerceAtMost(500L) / 25L).toInt()
                        }
                        .take(8)
                }
                if (suggestedGames.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            SectionRedHeader(tr("Peut-être vous l'aimerez"))
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("game_suggestions_row")
                        ) {
                            items(suggestedGames, key = { "suggest_${it.id}" }) { suggested ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                    modifier = Modifier
                                        .width(185.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onOpenSuggestedGame(suggested) }
                                        .testTag("suggested_game_card_${suggested.id}")
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(108.dp)
                                        ) {
                                            GameCoverImage(
                                                imageKey = suggested.coverImageKey,
                                                contentDescription = suggested.title,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Surface(
                                                color = Color(0xFF050912).copy(alpha = 0.82f),
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(8.dp)
                                            ) {
                                                Text(
                                                    text = suggested.category,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            TierBadge(
                                                tier = suggested.resolvedRequiredTier(),
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(8.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = trDynamic(suggested.title),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Rounded.Star, null, tint = StarAmber, modifier = Modifier.size(13.dp))
                                                    Spacer(Modifier.width(3.dp))
                                                    Text(String.format("%.1f", suggested.ratingAvg), style = MaterialTheme.typography.labelSmall)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Rounded.Visibility,
                                                        contentDescription = null,
                                                        tint = Color(0xFF60A5FA),
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(Modifier.width(3.dp))
                                                    Text(
                                                        text = formatCompactDownloads(suggested.viewsCount),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF60A5FA)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Floating Action Overlay (Back Circle Left, Favorite & AI Circles Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable(onClick = onBack)
                    .testTag("game_detail_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = tr("Retour"),
                    tint = Color.White
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable {
                        onAskAi("Explique-moi comment installer et optimiser ${game.title} (${game.category}) sur mon appareil.")
                    }
                    .testTag("game_top_ai_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = tr("Demander à l'IA"),
                    tint = Color(0xFF60A5FA)
                )
            }
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text(strings.reportBrokenLink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${tr("Jeu concerné :")} ${trDynamic(game.title)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text(tr("Décrivez le problème (lien mort, fichier manquant...)")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportBrokenLink(game, reportReason)
                        reportReason = ""
                        showReportDialog = false
                    },
                    enabled = reportReason.trim().length >= 3
                ) {
                    Text(tr("Envoyer"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text(tr("Annuler")) }
            }
        )
    }
}

@Composable
private fun SectionRedHeader(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(AccentRed)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
        )
    }
}

@Composable
private fun ReviewInitialAvatar(
    photoUrl: String?,
    displayName: String
) {
    val decodedData = remember(photoUrl) {
        if (!photoUrl.isNullOrBlank() && photoUrl.startsWith("data:image/")) {
            ImageImportHelper.decodeDataUriToImageBitmap(photoUrl)
        } else null
    }
    if (decodedData != null) {
        androidx.compose.foundation.Image(
            bitmap = decodedData,
            contentDescription = displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        )
    } else if (!photoUrl.isNullOrBlank()) {
        AsyncImage(
            model = photoUrl,
            contentDescription = displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        )
    } else {
        val palette = listOf(
            Color(0xFF047857),
            Color(0xFF1D4ED8),
            Color(0xFF7C3AED),
            Color(0xFFD97706),
            Color(0xFFDB2777)
        )
        val color = palette[abs(displayName.hashCode()) % palette.size]
        val initial = displayName.trim().firstOrNull()?.uppercase() ?: "H"
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

private fun formatRelativeReviewTime(ts: Timestamp?): String {
    if (ts == null) return "à l'instant"
    val diffMs = (System.currentTimeMillis() - ts.toDate().time).coerceAtLeast(0L)
    val mins = TimeUnit.MILLISECONDS.toMinutes(diffMs)
    val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
    val days = TimeUnit.MILLISECONDS.toDays(diffMs)
    return when {
        mins < 2 -> "à l'instant"
        mins < 60 -> "il y a $mins min"
        hours < 24 -> "il y a $hours h"
        else -> "il y a $days j"
    }
}

private fun formatCompactDownloads(count: Long): String = when {
    count >= 1000L -> "${count / 1000}k+"
    else -> count.toString()
}

@Composable
private fun MetaBadge(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
