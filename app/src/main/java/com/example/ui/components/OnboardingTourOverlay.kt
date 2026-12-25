package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.tr
import kotlin.math.roundToInt

object TourTargets {
    const val NAV_HOME = "nav_home"
    const val NAV_GAMES = "nav_games"
    const val NAV_FORUM = "nav_forum"
    const val NAV_TUTORIALS = "nav_tutorials"
    const val NAV_NEWS = "nav_news"
    const val NAV_PROFILE = "nav_profile"
    const val FAB_AI = "fab_ai"

    const val SETTINGS_VIP = "settings_my_subscription"
    const val SETTINGS_FAVORITES = "settings_favorite_games"
    const val SETTINGS_DOWNLOADS = "settings_downloads"
    const val SETTINGS_STORE = "settings_store"
    const val SETTINGS_WHEEL = "settings_reward_wheel"
    const val SETTINGS_MINI_GAMES = "settings_mini_games"
    const val SETTINGS_APPEARANCE = "settings_appearance_language"
    const val SETTINGS_NOTIFICATIONS = "settings_notifications"
    const val SETTINGS_UPDATE = "settings_app_update"
    const val SETTINGS_CONTACT = "settings_contact_support"
}

data class TourStepDef(
    val targetKey: String,
    val route: String,
    val settingsRowId: String? = null,
    val isCircleSpotlight: Boolean = false,
    val title: String,
    val message: String,
    val badge: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun OnboardingTourOverlay(
    targetBounds: Map<String, Rect>,
    onNavigateToStep: (route: String, settingsRowId: String?) -> Unit,
    onFinish: () -> Unit
) {
    val steps = remember {
        listOf(
            TourStepDef(
                targetKey = TourTargets.NAV_HOME,
                route = "home",
                title = "Accueil",
                message = "Retrouve les jeux à la une, le Top 10, les dernières sorties, le Labo Compatibilité et les raccourcis rapides.",
                badge = "Accueil",
                icon = Icons.Rounded.Home,
                accent = Color(0xFF1D78FF)
            ),
            TourStepDef(
                targetKey = TourTargets.NAV_GAMES,
                route = "games",
                title = "Jeux & Catalogues",
                message = "Parcours toutes les plateformes (Android, iOS, PSP, PS Vita, PS2, PS3, PC, Nintendo, Dolphin, Winlator) avec fiches complètes.",
                badge = "Jeux",
                icon = Icons.Rounded.SportsEsports,
                accent = Color(0xFF06B6D4)
            ),
            TourStepDef(
                targetKey = TourTargets.NAV_FORUM,
                route = "forum",
                title = "Forum & Chat Live (VIP)",
                message = "Discute avec la communauté. Le Chat Live et le Contact direct avec l'administrateur sont réservés aux membres VIP.",
                badge = "Forum",
                icon = Icons.Rounded.Forum,
                accent = Color(0xFF10B981)
            ),
            TourStepDef(
                targetKey = TourTargets.NAV_TUTORIALS,
                route = "tutorials",
                title = "Tutoriels vidéo intégrés",
                message = "Regarde les vidéos YouTube des guides 60 FPS directement dans l'application, sans ouvrir l'application YouTube.",
                badge = "Tutoriels",
                icon = Icons.Rounded.Movie,
                accent = Color(0xFFEF4444)
            ),
            TourStepDef(
                targetKey = TourTargets.NAV_NEWS,
                route = "news",
                title = "Actualités & Messages Admin",
                message = "Suis les news gaming et consulte les notifications et messages de l'administrateur dans ta cloche.",
                badge = "Actualités",
                icon = Icons.Rounded.Newspaper,
                accent = Color(0xFF8B5CF6)
            ),
            TourStepDef(
                targetKey = TourTargets.NAV_PROFILE,
                route = "profile",
                title = "Paramètres",
                message = "C'est ici que se trouvent ton profil, le Pass VIP, le Store, la Roue, les Mini-jeux, les thèmes et les mises à jour.",
                badge = "Paramètres",
                icon = Icons.Rounded.Settings,
                accent = Color(0xFF3B82F6)
            ),
            TourStepDef(
                targetKey = TourTargets.FAB_AI,
                route = "home",
                isCircleSpotlight = true,
                title = "Assistant IA Pro (VIP)",
                message = "Ce bouton flottant ouvre l'Assistant IA qui analyse ton appareil et t'aide à configurer tes émulateurs (réservé VIP).",
                badge = "IA Pro",
                icon = Icons.Rounded.AutoAwesome,
                accent = Color(0xFFEC4899)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_VIP,
                route = "profile",
                settingsRowId = "my_subscription",
                title = "Mon abonnement VIP",
                message = "Débloque zéro publicité, les langues, l'Assistant IA, le Chat Live, le contact admin, les sonneries VIP et les jeux exclusifs.",
                badge = "Paramètres • VIP",
                icon = Icons.Rounded.WorkspacePremium,
                accent = Color(0xFFF5B700)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_FAVORITES,
                route = "profile",
                settingsRowId = "favorite_games",
                title = "Jeux favoris",
                message = "Retrouve rapidement tous les jeux que tu as mis de côté en un seul clic.",
                badge = "Paramètres • Favoris",
                icon = Icons.Rounded.FavoriteBorder,
                accent = Color(0xFFF43F5E)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_DOWNLOADS,
                route = "profile",
                settingsRowId = "downloads",
                title = "Historique téléchargements",
                message = "Accède à la liste de tes derniers téléchargements et leurs liens de récupération.",
                badge = "Paramètres • DL",
                icon = Icons.Rounded.Download,
                accent = Color(0xFF0EA5E9)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_STORE,
                route = "profile",
                settingsRowId = "store",
                title = "Store Apps & Émulateurs",
                message = "Télécharge les émulateurs officiels (PPSSPP, NetherSX2, Winlator…) et utilise tes codes promo.",
                badge = "Paramètres • Store",
                icon = Icons.Rounded.Storefront,
                accent = Color(0xFF14B8A6)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_WHEEL,
                route = "profile",
                settingsRowId = "reward_wheel",
                title = "Roue des Récompenses",
                message = "Tourne la roue chaque jour pour gagner des points fidélité ou des jours d'abonnement VIP offerts.",
                badge = "Paramètres • Roue",
                icon = Icons.Rounded.Casino,
                accent = Color(0xFFF59E0B)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_MINI_GAMES,
                route = "profile",
                settingsRowId = "mini_games",
                title = "Mini-Jeux & Quiz",
                message = "6 mini-jeux originaux dont 2 réservés VIP, plus un Quiz Gaming limité à 5 questions par jour.",
                badge = "Paramètres • Jeux",
                icon = Icons.Rounded.SportsEsports,
                accent = Color(0xFF6366F1)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_APPEARANCE,
                route = "profile",
                settingsRowId = "appearance_language",
                title = "Apparence & Langue",
                message = "Change le thème visuel de l'app. Le français est gratuit ; les autres langues sont réservées aux membres VIP.",
                badge = "Paramètres • Thème",
                icon = Icons.Rounded.Palette,
                accent = Color(0xFFA855F7)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_NOTIFICATIONS,
                route = "profile",
                settingsRowId = "notifications",
                title = "Notifications & Sonneries",
                message = "Choisis ta sonnerie (4 gratuites + 5 exclusives VIP) et active les alertes jeux, messages admin et VIP.",
                badge = "Paramètres • Alertes",
                icon = Icons.Rounded.Notifications,
                accent = Color(0xFF22C55E)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_UPDATE,
                route = "profile",
                settingsRowId = "app_update",
                title = "Mise à jour Application",
                message = "Appuie ici pour ouvrir directement l'URL de mise à jour planifiée par l'administrateur.",
                badge = "Paramètres • MàJ",
                icon = Icons.Rounded.SystemUpdate,
                accent = Color(0xFFF97316)
            ),
            TourStepDef(
                targetKey = TourTargets.SETTINGS_CONTACT,
                route = "profile",
                settingsRowId = "contact_support",
                title = "Contact & Assistance",
                message = "Retrouve nos réseaux sociaux et le support. Le contact direct avec l'administrateur est réservé aux membres VIP.",
                badge = "Paramètres • Support",
                icon = Icons.Rounded.Shield,
                accent = Color(0xFF38BDF8)
            )
        )
    }

    var stepIndex by remember { mutableIntStateOf(0) }
    val step = steps[stepIndex]
    val isLast = stepIndex == steps.lastIndex

    // Always navigate & scroll to the real target when the tour opens or steps change
    LaunchedEffect(stepIndex) {
        onNavigateToStep(step.route, step.settingsRowId)
    }

    val density = LocalDensity.current
    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var bubbleSize by remember { mutableStateOf(IntSize.Zero) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                overlayOriginInRoot = coords.positionInRoot()
            }
            .clickable(enabled = true, onClick = {})
            .testTag("onboarding_tour_overlay")
    ) {
        val containerW = constraints.maxWidth.toFloat()
        val containerH = constraints.maxHeight.toFloat()
        val sidePadPx = with(density) { 14.dp.toPx() }
        val topSafePx = with(density) { 42.dp.toPx() }
        val bottomSafePx = with(density) { 36.dp.toPx() }
        val tailHeightPx = with(density) { 13.dp.toPx() }
        val tailWidthPx = with(density) { 26.dp.toPx() }
        val gapPx = with(density) { 8.dp.toPx() }
        val spotlightPadPx = with(density) { 6.dp.toPx() }

        val rawTarget = targetBounds[step.targetKey]
        val localTarget = rawTarget?.let { r ->
            Rect(
                left = r.left - overlayOriginInRoot.x,
                top = r.top - overlayOriginInRoot.y,
                right = r.right - overlayOriginInRoot.x,
                bottom = r.bottom - overlayOriginInRoot.y
            )
        }?.takeIf { it.width > 4f && it.height > 4f && it.right > 0f && it.bottom > 0f && it.left < containerW && it.top < containerH }

        // Determine spotlight rectangle and placement (above vs below)
        val spotRect = localTarget?.let {
            Rect(
                left = (it.left - spotlightPadPx).coerceAtLeast(2f),
                top = (it.top - spotlightPadPx).coerceAtLeast(2f),
                right = (it.right + spotlightPadPx).coerceAtMost(containerW - 2f),
                bottom = (it.bottom + spotlightPadPx).coerceAtMost(containerH - 2f)
            )
        }

        // Scrim with true transparent spotlight cutout + glowing ring
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.72f))
            if (spotRect != null) {
                if (step.isCircleSpotlight) {
                    val radius = (maxOf(spotRect.width, spotRect.height) / 2f).coerceAtLeast(24f)
                    drawCircle(
                        color = Color.Transparent,
                        radius = radius,
                        center = spotRect.center,
                        blendMode = BlendMode.Clear
                    )
                    drawCircle(
                        color = step.accent.copy(alpha = 0.95f),
                        radius = radius,
                        center = spotRect.center,
                        style = Stroke(width = 3.dp.toPx())
                    )
                } else {
                    val corner = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = Offset(spotRect.left, spotRect.top),
                        size = Size(spotRect.width, spotRect.height),
                        cornerRadius = corner,
                        blendMode = BlendMode.Clear
                    )
                    drawRoundRect(
                        color = step.accent.copy(alpha = 0.95f),
                        topLeft = Offset(spotRect.left, spotRect.top),
                        size = Size(spotRect.width, spotRect.height),
                        cornerRadius = corner,
                        style = Stroke(width = 2.8.dp.toPx())
                    )
                }
            }
        }

        // Compute bubble X/Y and pointer tail X relative to bubble
        val bubbleW = if (bubbleSize.width > 0) bubbleSize.width.toFloat() else (containerW - sidePadPx * 2f).coerceAtMost(with(density) { 400.dp.toPx() })
        val bubbleH = if (bubbleSize.height > 0) bubbleSize.height.toFloat() else with(density) { 210.dp.toPx() }

        val targetCenterX = spotRect?.center?.x ?: (containerW / 2f)
        val placeAbove = if (spotRect != null) {
            val spaceAbove = spotRect.top - topSafePx
            val spaceBelow = (containerH - bottomSafePx) - spotRect.bottom
            spaceAbove >= bubbleH + tailHeightPx + gapPx || spaceAbove >= spaceBelow
        } else {
            true
        }

        val bubbleLeftPx = (targetCenterX - bubbleW / 2f)
            .coerceIn(sidePadPx, (containerW - sidePadPx - bubbleW).coerceAtLeast(sidePadPx))

        val bubbleTopPx = if (spotRect != null) {
            if (placeAbove) {
                (spotRect.top - gapPx - tailHeightPx - bubbleH)
                    .coerceIn(topSafePx, (containerH - bottomSafePx - bubbleH).coerceAtLeast(topSafePx))
            } else {
                (spotRect.bottom + gapPx + tailHeightPx)
                    .coerceIn(topSafePx, (containerH - bottomSafePx - bubbleH).coerceAtLeast(topSafePx))
            }
        } else {
            ((containerH - bubbleH) / 2f).coerceAtLeast(topSafePx)
        }

        val tailCornerMarginPx = with(density) { 24.dp.toPx() }
        val tailCenterXInBubble = (targetCenterX - bubbleLeftPx)
            .coerceIn(tailCornerMarginPx, (bubbleW - tailCornerMarginPx).coerceAtLeast(tailCornerMarginPx))
        val tailOffsetXPx = tailCenterXInBubble - tailWidthPx / 2f

        Box(
            modifier = Modifier
                .offset { IntOffset(bubbleLeftPx.roundToInt(), bubbleTopPx.roundToInt()) }
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .padding(horizontal = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { bubbleSize = it }
            ) {
                if (spotRect != null && !placeAbove) {
                    // Upward pointer tail pointing up at the target
                    Canvas(
                        modifier = Modifier
                            .offset { IntOffset(tailOffsetXPx.roundToInt(), 2) }
                            .width(26.dp)
                            .height(13.dp)
                    ) {
                        val p = Path().apply {
                            moveTo(0f, size.height)
                            lineTo(size.width / 2f, 0f)
                            lineTo(size.width, size.height)
                            close()
                        }
                        drawPath(p, color = Color(0xFF0E172A))
                        drawPath(
                            p,
                            color = step.accent.copy(alpha = 0.92f),
                            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }

                Surface(
                    color = Color(0xFF0E172A),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.8.dp, step.accent.copy(alpha = 0.92f)),
                    shadowElevation = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = step.accent.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = step.icon,
                                        contentDescription = null,
                                        tint = step.accent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "${stepIndex + 1}/${steps.size} • ${tr(step.badge)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = step.accent
                                    )
                                }
                            }
                            IconButton(
                                onClick = onFinish,
                                modifier = Modifier.testTag("onboarding_skip_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = tr("Fermer le guide"),
                                    tint = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }

                        Text(
                            text = tr(step.title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = tr(step.message),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
                            color = Color(0xFFCBD5E1)
                        )

                        // Progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((stepIndex + 1f) / steps.size.toFloat())
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(step.accent)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (stepIndex > 0) {
                                OutlinedButton(
                                    onClick = { stepIndex-- },
                                    modifier = Modifier.testTag("onboarding_prev_button")
                                ) {
                                    Text(tr("Précédent"))
                                }
                            } else {
                                TextButton(
                                    onClick = onFinish,
                                    modifier = Modifier.testTag("onboarding_skip_button")
                                ) {
                                    Text(tr("Passer"), color = Color(0xFF94A3B8))
                                }
                            }

                            Button(
                                onClick = {
                                    if (isLast) onFinish() else stepIndex++
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = step.accent,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("onboarding_next_button")
                            ) {
                                Text(
                                    text = if (isLast) tr("Terminer") else tr("Suivant"),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (spotRect != null && placeAbove) {
                    // Downward pointer tail pointing straight down at the target
                    Canvas(
                        modifier = Modifier
                            .offset { IntOffset(tailOffsetXPx.roundToInt(), -2) }
                            .width(26.dp)
                            .height(13.dp)
                    ) {
                        val p = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width / 2f, size.height)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(p, color = Color(0xFF0E172A))
                        drawPath(
                            p,
                            color = step.accent.copy(alpha = 0.92f),
                            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }
    }
}
