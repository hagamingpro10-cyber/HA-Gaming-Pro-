package com.example.ui.profile

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.AppLanguage
import com.example.core.LocalAppStrings
import com.example.core.tr
import com.example.core.trDynamic
import com.example.model.AppPublicConfig
import com.example.model.GameItem
import com.example.model.LeaderboardEntry
import com.example.model.MonthlyWinnersRecord
import com.example.model.StoreItem
import com.example.model.UiState
import com.example.model.UserDownloadRecord
import com.example.model.UserFavorite
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.model.resolveLoyaltyBadge
import com.example.ui.auth.parseSyntheticPhoneFromEmail
import com.example.ui.components.TierBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.VipGold
import com.google.firebase.auth.FirebaseUser

private data class SettingsMenuRowData(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val trailingBadge: String? = null,
    val onClick: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    currentUserId: String,
    firebaseUser: FirebaseUser?,
    isAnonymous: Boolean,
    userProfileState: UiState<UserProfile?>,
    favoritesState: UiState<List<UserFavorite>>,
    downloadHistoryState: UiState<List<UserDownloadRecord>>,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    monthlyWinnersState: UiState<List<MonthlyWinnersRecord>> = UiState.Success(emptyList()),
    storeItemsState: UiState<List<StoreItem>>,
    gamesCatalog: List<GameItem>,
    appConfig: AppPublicConfig,
    isAdmin: Boolean,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    currentThemeStyle: AppThemeStyle,
    onSelectThemeStyle: (AppThemeStyle) -> Unit,
    onSaveProfile: (String, String, Long, Boolean, String?, List<String>?, String?, String?) -> Unit,
    onToggleFavorite: (GameItem, Boolean) -> Unit,
    onRemoveFavoriteById: (String) -> Unit,
    onOpenGame: (GameItem) -> Unit,
    onOpenVip: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenRewardWheel: () -> Unit,
    onOpenNotificationsInbox: () -> Unit,
    onSyncFcmToken: (String) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSubmitSupportIssue: (String) -> Unit,
    onSubmitAppRating: (Int, String) -> Unit = { _, _ -> },
    onShowStatus: (String) -> Unit,
    onRequireAuth: () -> Unit,
    onAuthLinked: () -> Unit,
    onSignOut: () -> Unit,
    onReplayOnboarding: () -> Unit = {},
    dailyQuizUsed: Int = 0,
    onRecordQuizQuestion: () -> Unit = {},
    tourFocusRowId: String? = null,
    onReportTourTarget: (String, Rect) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val profile = (userProfileState as? UiState.Success)?.data
    val userTier = profile?.resolvedTier() ?: VipTier.FREE
    val isVipOrAdmin = isAdmin || userTier != VipTier.FREE
    val favoritesCount = (favoritesState as? UiState.Success)?.data?.size ?: 0
    val downloadsCount = (downloadHistoryState as? UiState.Success)?.data?.size ?: 0
    val leaderboardEntries = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val myLeaderboardEntry = remember(leaderboardEntries, currentUserId) {
        leaderboardEntries.firstOrNull { it.userId == currentUserId }
    }
    val leaderboardRank = remember(leaderboardEntries, currentUserId) {
        val idx = leaderboardEntries.indexOfFirst { it.userId == currentUserId }
        if (idx >= 0) "#${idx + 1}" else null
    }
    val totalUserPoints = maxOf(myLeaderboardEntry?.points ?: 0L, profile?.bonusPoints ?: 0L)
    val loyaltyBadge = remember(totalUserPoints, appConfig.badgeTiers) {
        resolveLoyaltyBadge(totalUserPoints, appConfig.badgeTiers)
    }

    var activeDestination by remember { mutableStateOf<SettingsDestination?>(null) }
    var showRateAppDialog by remember { mutableStateOf(false) }
    var rateStars by remember { mutableIntStateOf(5) }
    var rateComment by remember { mutableStateOf("") }

    val displayName = profile?.displayName?.takeIf { it.isNotBlank() }
        ?: firebaseUser?.displayName?.takeIf { it.isNotBlank() }
        ?: if (isAnonymous) tr("Invité Anonyme") else "Joueur HA Pro"
    val identitySubtitle = when {
        isAnonymous -> tr("Mode invité • Liez un compte pour débloquer tout")
        !profile?.email.isNullOrBlank() -> parseSyntheticPhoneFromEmail(profile?.email) ?: (profile?.email ?: "")
        !firebaseUser?.email.isNullOrBlank() -> parseSyntheticPhoneFromEmail(firebaseUser?.email) ?: (firebaseUser?.email ?: "")
        else -> tr("Membre HA Gaming Pro")
    }

    val storeCount = (storeItemsState as? UiState.Success)?.data?.size ?: 0
    val freeSpinsLeft = profile?.freeSpinsRemaining(appConfig.wheelSpinsPer24h)
        ?: appConfig.wheelSpinsPer24h.toInt().coerceIn(1, 5)
    val totalSpinsLeft = freeSpinsLeft + (profile?.wheelExtraSpins?.toInt()?.coerceAtLeast(0) ?: 0)

    val settingsRows = listOf(
        SettingsMenuRowData(
            id = "personal_info",
            title = tr("Informations personnelles"),
            icon = Icons.Outlined.ManageAccounts,
            onClick = { activeDestination = SettingsDestination.PERSONAL_INFO }
        ),
        SettingsMenuRowData(
            id = "security_password",
            title = tr("Sécurité et mot de passe"),
            icon = Icons.Outlined.VerifiedUser,
            trailingBadge = if (isAnonymous) tr("Anonyme") else null,
            onClick = { activeDestination = SettingsDestination.SECURITY }
        ),
        SettingsMenuRowData(
            id = "leaderboard",
            title = tr("Classement"),
            icon = Icons.Outlined.EmojiEvents,
            trailingBadge = leaderboardRank,
            onClick = { activeDestination = SettingsDestination.LEADERBOARD }
        ),
        SettingsMenuRowData(
            id = "my_subscription",
            title = tr("Mon abonnement"),
            icon = Icons.Outlined.WorkspacePremium,
            trailingBadge = if (userTier == VipTier.FREE) null else userTier.label,
            onClick = {
                if (isAnonymous) onRequireAuth() else onOpenVip()
            }
        ),
        SettingsMenuRowData(
            id = "favorite_games",
            title = tr("Jeux favoris"),
            icon = Icons.Outlined.FavoriteBorder,
            trailingBadge = if (favoritesCount > 0) favoritesCount.toString() else null,
            onClick = { activeDestination = SettingsDestination.FAVORITES }
        ),
        SettingsMenuRowData(
            id = "downloads",
            title = tr("Téléchargements"),
            icon = Icons.Outlined.Download,
            trailingBadge = if (downloadsCount > 0) downloadsCount.toString() else null,
            onClick = { activeDestination = SettingsDestination.DOWNLOADS }
        ),
        SettingsMenuRowData(
            id = "store",
            title = "Store",
            icon = Icons.Outlined.Storefront,
            trailingBadge = if (storeCount > 0) "$storeCount apps" else "Apps & Ému",
            onClick = onOpenStore
        ),
        SettingsMenuRowData(
            id = "reward_wheel",
            title = tr("Roue des Récompenses"),
            icon = Icons.Outlined.Casino,
            trailingBadge = if (appConfig.wheelEnabled) "$totalSpinsLeft ${tr("tours")}" else tr("Pause"),
            onClick = onOpenRewardWheel
        ),
        SettingsMenuRowData(
            id = "mini_games",
            title = tr("Mini-Jeux & Quiz"),
            icon = Icons.Outlined.SportsEsports,
            trailingBadge = if (isVipOrAdmin) "6 ${tr("jeux")} • 5/j" else "VIP",
            onClick = {
                if (!isVipOrAdmin) {
                    Toast.makeText(
                        context,
                        "Mini-Jeux & Quiz réservés aux membres VIP (Standard, Premium, Premium Plus Max) !",
                        Toast.LENGTH_SHORT
                    ).show()
                    if (isAnonymous) onRequireAuth() else onOpenVip()
                } else {
                    activeDestination = SettingsDestination.MINI_GAMES
                }
            }
        ),
        SettingsMenuRowData(
            id = "appearance_language",
            title = tr("Apparence et langue"),
            icon = Icons.Outlined.Palette,
            trailingBadge = "${currentLanguage.flag} ${currentLanguage.code.uppercase()}",
            onClick = { activeDestination = SettingsDestination.APPEARANCE_LANGUAGE }
        ),
        SettingsMenuRowData(
            id = "notifications",
            title = tr("Notifications"),
            icon = Icons.Outlined.AutoAwesome,
            onClick = { activeDestination = SettingsDestination.NOTIFICATIONS }
        ),
        SettingsMenuRowData(
            id = "app_update",
            title = tr("Mise à jour Application"),
            icon = Icons.Outlined.SystemUpdate,
            trailingBadge = if (com.example.ui.update.isAppUpdateAvailable(appConfig) && appConfig.updateEnabled) tr("Dispo") else "v${BuildConfig.VERSION_NAME}",
            onClick = {
                val targetUrl = appConfig.updateUrl.trim()
                if (targetUrl.startsWith("https://") || targetUrl.startsWith("http://")) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
                    }.onFailure {
                        onShowStatus("Impossible d'ouvrir le lien de mise à jour.")
                    }
                } else {
                    onShowStatus(
                        if (com.example.ui.update.isAppUpdateAvailable(appConfig)) {
                            "Nouvelle version v${appConfig.recommendedVersion} annoncée, mais l'URL n'est pas encore configurée dans l'espace Admin."
                        } else {
                            "Ton application est à jour (v${BuildConfig.VERSION_NAME}). Aucune URL de mise à jour configurée."
                        }
                    )
                }
            }
        ),
        SettingsMenuRowData(
            id = "share_app",
            title = tr("Partager l'application"),
            icon = Icons.Outlined.Share,
            onClick = {
                val downloadLink = appConfig.playStoreUrl.ifBlank { "https://hagamingpro.app" }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Télécharge H.A Gaming Pro v${BuildConfig.VERSION_NAME} — Jeux Android, PSP, PS2, PS3, PC & Tutoriels 60 FPS : $downloadLink"
                    )
                }
                runCatching {
                    context.startActivity(Intent.createChooser(shareIntent, "Partager H.A Gaming Pro"))
                }.onFailure {
                    Toast.makeText(context, "Partage indisponible.", Toast.LENGTH_SHORT).show()
                }
            }
        ),
        SettingsMenuRowData(
            id = "rate_app",
            title = tr("Évaluer l'application"),
            icon = Icons.Outlined.StarOutline,
            trailingBadge = "★ 5",
            onClick = { showRateAppDialog = true }
        ),
        SettingsMenuRowData(
            id = "contact_support",
            title = tr("Contact et assistance"),
            icon = Icons.Outlined.Shield,
            onClick = { activeDestination = SettingsDestination.CONTACT_SUPPORT }
        ),
        SettingsMenuRowData(
            id = "replay_tour",
            title = tr("Revoir le guide interactif"),
            icon = Icons.Outlined.Info,
            trailingBadge = tr("Tuto"),
            onClick = onReplayOnboarding
        ),
        SettingsMenuRowData(
            id = "about_us",
            title = tr("À propos de nous"),
            icon = Icons.Outlined.Info,
            onClick = { activeDestination = SettingsDestination.ABOUT_US }
        )
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.navSettings,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            if (isAdmin) {
                Button(
                    onClick = onOpenAdminDashboard,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("pinned_admin_dashboard_button")
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Admin"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }

        val listState = rememberLazyListState()
        val density = androidx.compose.ui.platform.LocalDensity.current
        val settingsCardItemIndex = remember(isAnonymous, isAdmin) {
            1 + (if (isAnonymous) 1 else 0) + (if (isAdmin) 1 else 0)
        }
        LaunchedEffect(tourFocusRowId) {
            if (!tourFocusRowId.isNullOrBlank()) {
                val rowIdx = settingsRows.indexOfFirst { it.id == tourFocusRowId }
                if (rowIdx >= 0) {
                    val rowHeightPx = with(density) { 52.dp.roundToPx() }
                    val topPaddingPx = with(density) { 120.dp.roundToPx() }
                    val exactOffset = (rowIdx * rowHeightPx - topPaddingPx).coerceAtLeast(0)
                    listState.animateScrollToItem(index = settingsCardItemIndex, scrollOffset = exactOffset)
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

        // Compact Identity Header
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activeDestination = SettingsDestination.PERSONAL_INFO }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(
                        photoUrl = profile?.photoUrl ?: firebaseUser?.photoUrl?.toString(),
                        displayName = displayName,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = identitySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TierBadge(tier = userTier)
                            val badgeColor = Color(loyaltyBadge.colorHex)
                            Surface(
                                color = badgeColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.75.dp, badgeColor.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "${trDynamic(loyaltyBadge.title)} • $totalUserPoints pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (profile?.vipExpiresAt != null && userTier != VipTier.FREE) {
                                Text(
                                    text = "Exp. ${formatTimestamp(profile.vipExpiresAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Anonymous Upgrade Banner if browsing as Guest / Anonymous
        if (isAnonymous) {
            item {
                Button(
                    onClick = { activeDestination = SettingsDestination.SECURITY },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upgrade_anonymous_button")
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Lier un compte (Google, X/Twitter, GitHub ou E-mail)"))
                }
            }
        }

        // Admin Dashboard Button (when Admin)
        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdminDashboard,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("open_admin_dashboard_button")
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Espace Administrateur"), style = MaterialTheme.typography.titleSmall)
                }
            }
        }

        // Grouped 11-Row Settings Card matching reference mockup
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    settingsRows.forEachIndexed { index, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coords ->
                                    onReportTourTarget("settings_${row.id}", coords.boundsInRoot())
                                }
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = row.onClick)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("settings_row_${row.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = row.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (!row.trailingBadge.isNullOrBlank()) {
                                val isGoldBadge = row.id == "my_subscription" || (row.id == "mini_games" && !isVipOrAdmin)
                                Surface(
                                    color = if (isGoldBadge) VipGold.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        if (row.id == "mini_games" && !isVipOrAdmin) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "VIP",
                                                tint = VipGold,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = row.trailingBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isGoldBadge) VipGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (index < settingsRows.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.6.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                            )
                        }
                    }
                }
            }
        }

        // Sign Out Button
        item {
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isAnonymous) tr("Quitter le mode invité / Se connecter") else strings.signOutLabel)
            }
        }

        // App Info Footer: App Name, Version & Selected Language
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_app_info_footer")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "H.A Gaming Pro",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${tr("Version")} ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable {
                                activeDestination = SettingsDestination.APPEARANCE_LANGUAGE
                            }
                        ) {
                            Text(
                                text = "${tr("Langue sélectionnée")} : ${currentLanguage.flag} ${currentLanguage.nativeName} (${currentLanguage.code.uppercase()})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = tr("Plateforme Multi-Plateformes • © H.A Gaming Pro"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        }
    }

    when (activeDestination) {
        SettingsDestination.PERSONAL_INFO -> PersonalInfoSheet(
            profile = profile,
            firebaseUser = firebaseUser,
            isAnonymous = isAnonymous,
            onRequireAuth = {
                activeDestination = null
                onRequireAuth()
            },
            onSaveProfile = { name, device, ram, notifs, photo, platforms, playMode, perf ->
                onSaveProfile(name, device, ram, notifs, photo, platforms, playMode, perf)
            },
            onDismiss = { activeDestination = null }
        )
        SettingsDestination.SECURITY -> SecurityAndPasswordSheet(
            firebaseUser = firebaseUser,
            onAuthLinked = {
                activeDestination = null
                onAuthLinked()
            },
            onShowStatus = onShowStatus,
            onDismiss = { activeDestination = null }
        )
        SettingsDestination.LEADERBOARD -> LeaderboardSheet(
            leaderboardState = leaderboardState,
            monthlyWinnersState = monthlyWinnersState,
            appConfig = appConfig,
            currentUserId = currentUserId,
            onDismiss = { activeDestination = null }
        )
        SettingsDestination.FAVORITES -> FavoritesSheet(
            favoritesState = favoritesState,
            gamesCatalog = gamesCatalog,
            onOpenGame = onOpenGame,
            onRemoveFavorite = { game -> onToggleFavorite(game, true) },
            onRemoveFavoriteById = onRemoveFavoriteById,
            onDismiss = { activeDestination = null }
        )
        SettingsDestination.DOWNLOADS -> DownloadsSheet(
            downloadHistoryState = downloadHistoryState,
            gamesCatalog = gamesCatalog,
            onOpenGame = onOpenGame,
            onDismiss = { activeDestination = null }
        )
        SettingsDestination.MINI_GAMES -> MiniGamesSheet(
            isVipOrAdmin = isAdmin || userTier != VipTier.FREE,
            dailyQuizUsed = dailyQuizUsed,
            onRecordQuizQuestion = onRecordQuizQuestion,
            onOpenVip = {
                activeDestination = null
                if (isAnonymous) onRequireAuth() else onOpenVip()
            },
            onDismiss = { activeDestination = null }
        )
        SettingsDestination.APPEARANCE_LANGUAGE -> AppearanceAndLanguageSheet(
            userTier = userTier,
            isAdmin = isAdmin,
            currentThemeStyle = currentThemeStyle,
            onSelectThemeStyle = onSelectThemeStyle,
            currentLanguage = currentLanguage,
            onSelectLanguage = onSelectLanguage,
            onOpenVip = {
                if (isAnonymous) onRequireAuth() else onOpenVip()
            },
            onDismiss = { activeDestination = null }
        )
        SettingsDestination.NOTIFICATIONS -> NotificationsSettingsSheet(
            profile = profile,
            isAnonymous = isAnonymous,
            isVipOrAdmin = isAdmin || userTier != VipTier.FREE,
            onOpenVip = {
                activeDestination = null
                if (isAnonymous) onRequireAuth() else onOpenVip()
            },
            onToggleNotifications = { checked ->
                val p = profile
                if (p != null) {
                    onSaveProfile(
                        p.displayName.ifBlank { "Joueur Pro" },
                        p.deviceModel ?: "",
                        p.ramGb ?: 8L,
                        checked,
                        p.photoUrl,
                        p.preferredPlatforms,
                        p.preferredPlayMode,
                        p.performancePreference
                    )
                }
            },
            onOpenNotificationsInbox = onOpenNotificationsInbox,
            onSyncFcmToken = onSyncFcmToken,
            onDismiss = { activeDestination = null }
        )
        SettingsDestination.CONTACT_SUPPORT -> ContactAndSupportSheet(
            appConfig = appConfig,
            isAnonymous = isAnonymous,
            isVipOrAdmin = isAdmin || userTier != VipTier.FREE,
            onOpenVip = {
                activeDestination = null
                if (isAnonymous) onRequireAuth() else onOpenVip()
            },
            onRequireAuth = {
                activeDestination = null
                onRequireAuth()
            },
            onSubmitSupportIssue = onSubmitSupportIssue,
            onDismiss = { activeDestination = null }
        )
        SettingsDestination.ABOUT_US -> AboutUsSheet(
            appConfig = appConfig,
            onDismiss = { activeDestination = null }
        )
        null -> Unit
    }

    if (showRateAppDialog) {
        AlertDialog(
            onDismissRequest = { showRateAppDialog = false },
            title = {
                Text(
                    text = tr("Évaluer l'application"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = tr("Votre avis sur H.A Gaming Pro"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        (1..5).forEach { star ->
                            IconButton(
                                onClick = { rateStars = star },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("rate_app_star_$star")
                            ) {
                                Icon(
                                    imageVector = if (star <= rateStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$star étoile(s)",
                                    tint = if (star <= rateStars) VipGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = rateComment,
                        onValueChange = { rateComment = it },
                        label = { Text(tr("Commentaire (optionnel)")) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (appConfig.playStoreUrl.startsWith("http")) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(appConfig.playStoreUrl)))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tr("Noter sur Google Play"))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isAnonymous) {
                            showRateAppDialog = false
                            onRequireAuth()
                        } else {
                            onSubmitAppRating(rateStars, rateComment.trim())
                            rateComment = ""
                            showRateAppDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_app_rating_button")
                ) {
                    Text(tr("Envoyer la note"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRateAppDialog = false }) {
                    Text(tr("Annuler"))
                }
            }
        )
    }
}
