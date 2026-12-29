package com.example.ui.admin

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.ImageImportHelper
import com.example.core.ImageImportPreset
import com.example.core.LocalNotificationHelper
import com.example.core.ThemePreferences
import com.example.core.YouTubeHelper
import com.example.data.SeedCatalog
import com.example.model.AdminRoleEntry
import com.example.model.AppPublicConfig
import com.example.model.AppReport
import com.example.model.ForumComment
import com.example.model.ForumPost
import com.example.model.ForumStatus
import com.example.model.GameCategory
import com.example.model.GameCategoryItem
import com.example.model.GameDownloadLink
import com.example.model.GameItem
import com.example.model.LeaderboardEntry
import com.example.model.MonthlyWinnersRecord
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.NotificationType
import com.example.model.PaymentProvider
import com.example.model.PaymentStatus
import com.example.model.PlayMode
import com.example.model.PromoCode
import com.example.model.PromoRewardType
import com.example.model.ReportStatus
import com.example.model.StoreItem
import com.example.model.StoreItemType
import com.example.model.SubscriptionPayment
import com.example.model.TutorialCategory
import com.example.model.TutorialItem
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.ui.components.CategoryPill
import com.example.ui.components.GameCoverImage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    gamesState: UiState<List<GameItem>>,
    categoriesState: UiState<List<GameCategoryItem>> = UiState.Success(emptyList()),
    usersState: UiState<List<UserProfile>>,
    rolesState: UiState<List<AdminRoleEntry>>,
    paymentsState: UiState<List<SubscriptionPayment>>,
    newsState: UiState<List<NewsArticle>>,
    tutorialsState: UiState<List<TutorialItem>>,
    forumState: UiState<List<ForumPost>>,
    reportsState: UiState<List<AppReport>>,
    storeItemsState: UiState<List<StoreItem>>,
    promoCodesState: UiState<List<PromoCode>>,
    leaderboardState: UiState<List<LeaderboardEntry>> = UiState.Success(emptyList()),
    monthlyWinnersState: UiState<List<MonthlyWinnersRecord>> = UiState.Success(emptyList()),
    accountAppealsState: UiState<List<com.example.model.AccountAppeal>> = UiState.Success(emptyList()),
    appConfig: AppPublicConfig,
    snackbarHostState: SnackbarHostState? = null,
    isBusy: Boolean = false,
    deletingGameIds: Set<String> = emptySet(),
    adminAdPreviewEnabled: Boolean = false,
    onToggleAdminAdPreview: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveCategory: (existingId: String?, name: String, iconImageKey: String, bannerImageKey: String, orderIndex: Long) -> Unit = { _, _, _, _, _ -> },
    onDeleteCategory: (String) -> Unit = {},
    onRestoreMissingCategories: () -> Unit = {},
    onDeleteSeedGames: () -> Unit = {},
    onDeleteAllGames: () -> Unit = {},
    onVerifyGamesOnServer: () -> Unit = {},
    onSaveGame: (
        existingId: String?,
        title: String,
        categoryName: String,
        coverImageKey: String,
        bannerImageKey: String,
        screenshotKeys: List<String>,
        shortDescription: String,
        fullDescription: String,
        features: List<String>,
        fileSize: String,
        version: String,
        minSpecs: String,
        recommendedSpecs: String,
        compatibility: String,
        minRamGb: Long?,
        recRamGb: Long?,
        minAndroidSdk: Long?,
        requiredStorageGb: Long?,
        playMode: PlayMode,
        playModeRaw: String,
        genre: String,
        platformLabel: String,
        downloadUrl: String,
        downloadLinks: List<GameDownloadLink>,
        archivePassword: String,
        installVideoUrl: String,
        installTutorial: String,
        requiredTier: VipTier,
        featured: Boolean,
        published: Boolean
    ) -> Unit,
    onDeleteGame: (String) -> Unit,
    onSetGamePublished: (gameId: String, published: Boolean) -> Unit = { _, _ -> },
    onPublishNews: (String, NewsCategory, String, String, String, String, Boolean) -> Unit,
    onSetNewsPublished: (articleId: String, published: Boolean) -> Unit = { _, _ -> },
    onDeleteNews: (String) -> Unit,
    onSaveTutorial: (String?, String, TutorialCategory, String, String, String, String, Boolean) -> Unit,
    onDeleteTutorial: (String) -> Unit,
    onSendNotification: (String, String, NotificationType, String, String, String, String) -> Unit,
    onConfirmPayment: (SubscriptionPayment) -> Unit,
    onRejectPayment: (String) -> Unit,
    onUpdateUserVip: (String, VipTier, Long) -> Unit,
    onAwardMonthlyTop3Vip: (String, List<LeaderboardEntry>) -> Unit = { _, _ -> },
    onSetUserBanned: (String, Boolean) -> Unit,
    onContactUser: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteUser: (UserProfile) -> Unit = {},
    onResolveAppeal: (com.example.model.AccountAppeal, Boolean) -> Unit = { _, _ -> },
    onSetRole: (UserProfile, String) -> Unit,
    onRemoveRole: (String) -> Unit,
    onUpdateForumStatus: (String, ForumStatus) -> Unit,
    onDeleteForumPost: (String) -> Unit,
    onPublishOfficialAnnouncement: (title: String, content: String, platformTag: String, externalLink: String) -> Unit = { _, _, _, _ -> },
    onReplyForumPost: (postId: String, replyText: String) -> Unit = { _, _ -> },
    observePostComments: (String) -> Flow<List<ForumComment>> = { flowOf(emptyList()) },
    onUpdateReportStatus: (String, ReportStatus) -> Unit,
    onSaveStoreItem: (String?, String, StoreItemType, String, String, String, String, String, String, String, VipTier, Boolean, Boolean) -> Unit,
    onDeleteStoreItem: (String) -> Unit,
    onSavePromoCode: (String, PromoRewardType, Long, Long, Boolean, String) -> Unit,
    onDeletePromoCode: (String) -> Unit,
    onSaveAppConfig: (AppPublicConfig) -> Unit
) {
    BackHandler { onBack() }

    val tabs = listOf(
        "Stats",
        "Jeux",
        "Tutos",
        "Store",
        "Roue & Promos",
        "Actus & Notifs",
        "VIP & Paie",
        "Forum & Signal.",
        "Config"
    )
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingGame by remember { mutableStateOf<GameItem?>(null) }
    var showCreateGameDialog by remember { mutableStateOf(false) }

    val games = (gamesState as? UiState.Success)?.data.orEmpty()
    val rawCategories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val categories = remember(rawCategories) {
        if (rawCategories.isNotEmpty()) rawCategories.sortedBy { it.orderIndex }
        else SeedCatalog.previewCategoriesForGuest()
    }
    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val roles = (rolesState as? UiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()
    val newsList = (newsState as? UiState.Success)?.data.orEmpty()
    val tutorials = (tutorialsState as? UiState.Success)?.data.orEmpty()
    val posts = (forumState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()
    val storeItems = (storeItemsState as? UiState.Success)?.data.orEmpty()
    val promoCodes = (promoCodesState as? UiState.Success)?.data.orEmpty()
    val leaderboard = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val monthlyWinners = (monthlyWinnersState as? UiState.Success)?.data.orEmpty()
    val accountAppeals = (accountAppealsState as? UiState.Success)?.data.orEmpty()

    Scaffold(
        snackbarHost = { snackbarHostState?.let { SnackbarHost(hostState = it) } },
        topBar = {
            TopAppBar(
                title = { Text("Administration H.A Pro", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isBusy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminStatsSection(
                    games = games,
                    users = users,
                    payments = payments,
                    newsList = newsList,
                    tutorials = tutorials,
                    reports = reports,
                    posts = posts,
                    storeItems = storeItems,
                    leaderboard = leaderboard,
                    onSeedCatalog = onSeedCatalog
                )
                1 -> AdminGamesTab(
                    games = games,
                    categories = categories,
                    draftGameIds = appConfig.draftGameIds.toSet(),
                    deletingGameIds = deletingGameIds,
                    onAddGame = { showCreateGameDialog = true },
                    onEditGame = { editingGame = it },
                    onToggleGamePublished = { gameId, pub -> onSetGamePublished(gameId, pub) },
                    onDeleteGame = onDeleteGame,
                    onSaveCategory = onSaveCategory,
                    onDeleteCategory = onDeleteCategory,
                    onRestoreMissingCategories = onRestoreMissingCategories,
                    onDeleteSeedGames = onDeleteSeedGames,
                    onDeleteAllGames = onDeleteAllGames,
                    onVerifyGamesOnServer = onVerifyGamesOnServer
                )
                2 -> AdminTutorialsTab(
                    tutorials = tutorials,
                    onSaveTutorial = onSaveTutorial,
                    onDeleteTutorial = onDeleteTutorial
                )
                3 -> AdminStoreTab(
                    storeItems = storeItems,
                    onSeedStoreAndPromos = onSeedCatalog,
                    onSaveStoreItem = onSaveStoreItem,
                    onDeleteStoreItem = onDeleteStoreItem
                )
                4 -> AdminWheelAndPromosTab(
                    appConfig = appConfig,
                    promoCodes = promoCodes,
                    onSaveAppConfig = onSaveAppConfig,
                    onSeedStoreAndPromos = onSeedCatalog,
                    onSavePromoCode = onSavePromoCode,
                    onDeletePromoCode = onDeletePromoCode
                )
                5 -> AdminNewsAndNotifsTab(
                    newsList = newsList,
                    users = users,
                    games = games,
                    categories = categories,
                    tutorials = tutorials,
                    onPublishNews = onPublishNews,
                    onSetNewsPublished = onSetNewsPublished,
                    onDeleteNews = onDeleteNews,
                    onSendNotification = onSendNotification
                )
                6 -> AdminPaymentsAndUsersTab(
                    payments = payments,
                    users = users,
                    roles = roles,
                    leaderboard = leaderboard,
                    monthlyWinners = monthlyWinners,
                    accountAppeals = accountAppeals,
                    onConfirmPayment = onConfirmPayment,
                    onRejectPayment = onRejectPayment,
                    onUpdateUserVip = onUpdateUserVip,
                    onAwardMonthlyTop3Vip = onAwardMonthlyTop3Vip,
                    onSetUserBanned = onSetUserBanned,
                    onContactUser = onContactUser,
                    onDeleteUser = onDeleteUser,
                    onResolveAppeal = onResolveAppeal,
                    onSetRole = onSetRole,
                    onRemoveRole = onRemoveRole,
                    appConfig = appConfig,
                    onSaveAppConfig = onSaveAppConfig
                )
                7 -> AdminForumAndReportsTab(
                    posts = posts,
                    reports = reports,
                    onUpdateForumStatus = onUpdateForumStatus,
                    onDeleteForumPost = onDeleteForumPost,
                    onPublishOfficialAnnouncement = onPublishOfficialAnnouncement,
                    onReplyForumPost = onReplyForumPost,
                    observePostComments = observePostComments,
                    onUpdateReportStatus = onUpdateReportStatus
                )
                8 -> AdminConfigTab(
                    initialConfig = appConfig,
                    categories = categories,
                    onSaveCategory = onSaveCategory,
                    onDeleteCategory = onDeleteCategory,
                    adminAdPreviewEnabled = adminAdPreviewEnabled,
                    onToggleAdminAdPreview = onToggleAdminAdPreview,
                    onSaveConfig = onSaveAppConfig
                )
            }
        }
    }

    if (showCreateGameDialog || editingGame != null) {
        AdminGameEditorDialog(
            initialGame = editingGame,
            categories = categories,
            appConfig = appConfig,
            draftGameIds = appConfig.draftGameIds.toSet(),
            onDismiss = {
                showCreateGameDialog = false
                editingGame = null
            },
            onSave = { title, catName, cover, banner, screenshots, shortDesc, fullDesc, feats, size, ver, minS, recS, compat, minRam, recRam, minSdk, reqStorage, mode, modeRaw, genre, platformLabel, url, links, archivePass, videoUrl, tut, tier, featured, isPublished ->
                val targetId = editingGame?.id
                onSaveGame(
                    targetId, title, catName, cover, banner, screenshots, shortDesc, fullDesc, feats,
                    size, ver, minS, recS, compat, minRam, recRam, minSdk, reqStorage,
                    mode, modeRaw, genre, platformLabel, url, links, archivePass, videoUrl, tut, tier, featured, isPublished
                )
                showCreateGameDialog = false
                editingGame = null
            }
        )
    }
}

@Composable
private fun AdminGamesTab(
    games: List<GameItem>,
    categories: List<GameCategoryItem>,
    draftGameIds: Set<String> = emptySet(),
    deletingGameIds: Set<String> = emptySet(),
    onAddGame: () -> Unit,
    onEditGame: (GameItem) -> Unit,
    onToggleGamePublished: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteGame: (String) -> Unit,
    onSaveCategory: (String?, String, String, String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onRestoreMissingCategories: () -> Unit = {},
    onDeleteSeedGames: () -> Unit = {},
    onDeleteAllGames: () -> Unit = {},
    onVerifyGamesOnServer: () -> Unit = {}
) {
    var showCategoriesSubTab by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<GameCategoryItem?>(null) }
    var showCreateCategoryDialog by remember { mutableStateOf(false) }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryPill(
                    label = "Jeux (${games.size})",
                    selected = !showCategoriesSubTab,
                    onClick = { showCategoriesSubTab = false }
                )
                CategoryPill(
                    label = "Catégories (${categories.size})",
                    selected = showCategoriesSubTab,
                    onClick = { showCategoriesSubTab = true }
                )
            }
        }

        if (!showCategoriesSubTab) {
            item {
                val demoCount = remember(games) { games.count { it.id.startsWith("seed_") } }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAddGame,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_add_game_button")
                    ) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ajouter un jeu")
                    }
                    OutlinedButton(
                        onClick = onVerifyGamesOnServer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_verify_server_games_button")
                    ) {
                        Text("Vérifier mes jeux sur le serveur Firestore")
                    }
                    if (demoCount > 0) {
                        OutlinedButton(
                            onClick = onDeleteSeedGames,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_delete_seed_games_button")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Supprimer les $demoCount jeux démo (conserve mes vrais jeux)")
                        }
                    }
                    if (games.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showDeleteAllConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_delete_all_games_button")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Vider tous les jeux (${games.size})")
                        }
                    }
                }
            }
            items(games, key = { it.id }) { game ->
                val isPublished = !draftGameIds.contains(game.id)
                val isDeleting = deletingGameIds.contains(game.id)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(game.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${game.category} • ${game.version} • ${game.downloadCount} DL",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            AdminPublishStatusToggle(
                                published = isPublished,
                                onToggle = { onToggleGamePublished(game.id, !isPublished) }
                            )
                        }
                        IconButton(onClick = { onEditGame(game) }, enabled = !isDeleting) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Modifier")
                        }
                        IconButton(
                            onClick = { onDeleteGame(game.id) },
                            enabled = !isDeleting,
                            modifier = Modifier.testTag("admin_delete_game_button_${game.id}")
                        ) {
                            if (isDeleting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Supprimer",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showCreateCategoryDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_add_category_button")
                    ) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Créer une nouvelle catégorie")
                    }
                    val existingNamesLower = remember(categories) {
                        categories.map { it.name.trim().lowercase() }.toSet()
                    }
                    val missingDefaultsCount = remember(existingNamesLower) {
                        GameCategory.entries.count { !existingNamesLower.contains(it.label.lowercase()) }
                    }
                    OutlinedButton(
                        onClick = onRestoreMissingCategories,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_restore_categories_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (missingDefaultsCount > 0) {
                                "Restaurer les $missingDefaultsCount plateformes manquantes (PS3, PS2, Winlator…)"
                            } else {
                                "Vérifier / restaurer les bannières par défaut"
                            }
                        )
                    }
                }
            }
            items(categories, key = { it.id.ifBlank { it.name } }) { cat ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (cat.iconImageKey.isNotBlank() || cat.bannerImageKey.isNotBlank()) {
                            GameCoverImage(
                                imageKey = cat.iconImageKey.ifBlank { cat.bannerImageKey },
                                contentDescription = cat.name,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                buildString {
                                    append("Ordre #${cat.orderIndex}")
                                    if (cat.bannerImageKey.isNotBlank()) append(" • Bannière active")
                                    if (cat.iconImageKey.isNotBlank()) append(" • Icône active")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { editingCategory = cat }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Modifier catégorie")
                        }
                        IconButton(onClick = { onDeleteCategory(cat.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer catégorie", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showDeleteAllConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAllConfirm = false },
            title = { Text("Supprimer tous les jeux ?") },
            text = {
                Text("Cette action supprimera définitivement les ${games.size} jeux du serveur Firestore. Voulez-vous continuer ?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAllConfirm = false
                        onDeleteAllGames()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White),
                    modifier = Modifier.testTag("admin_confirm_delete_all_games_button")
                ) {
                    Text("Tout supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllConfirm = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    if (showCreateCategoryDialog || editingCategory != null) {
        AdminCategoryEditorDialog(
            initialCategory = editingCategory,
            nextOrderIndex = categories.size.toLong(),
            onDismiss = {
                showCreateCategoryDialog = false
                editingCategory = null
            },
            onSave = { name, iconKey, bannerKey, orderIdx ->
                onSaveCategory(editingCategory?.id, name, iconKey, bannerKey, orderIdx)
                showCreateCategoryDialog = false
                editingCategory = null
            }
        )
    }
}

@Composable
internal fun AdminPublishStatusToggle(
    published: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (published) Color(0xFF10B981).copy(alpha = 0.16f) else Color(0xFFF59E0B).copy(alpha = 0.18f)
    val textColor = if (published) Color(0xFF34D399) else Color(0xFFFBBF24)
    val borderColor = if (published) Color(0xFF10B981).copy(alpha = 0.45f) else Color(0xFFF59E0B).copy(alpha = 0.45f)
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable { onToggle() }
    ) {
        Text(
            text = if (published) "● Publié (appuyer pour brouillon)" else "● Brouillon (appuyer pour publier)",
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
internal fun AdminCategoryEditorDialog(
    initialCategory: GameCategoryItem?,
    nextOrderIndex: Long,
    onDismiss: () -> Unit,
    onSave: (name: String, iconImageKey: String, bannerImageKey: String, orderIndex: Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember(initialCategory) { mutableStateOf(initialCategory?.name ?: "") }
    var iconKey by remember(initialCategory) { mutableStateOf(initialCategory?.iconImageKey ?: "") }
    var bannerKey by remember(initialCategory) { mutableStateOf(initialCategory?.bannerImageKey ?: "") }
    var orderStr by remember(initialCategory) { mutableStateOf((initialCategory?.orderIndex ?: nextOrderIndex).toString()) }
    var importing by remember { mutableStateOf(false) }

    val pickIconLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                ImageImportHelper.importUriAsDataUrl(context, uri, ImageImportPreset.COVER)
                    .onSuccess { iconKey = it }
                importing = false
            }
        }
    }

    val pickBannerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                ImageImportHelper.importUriAsDataUrl(context, uri, ImageImportPreset.BANNER)
                    .onSuccess { bannerKey = it }
                importing = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialCategory == null) "Nouvelle catégorie" else "Modifier la catégorie") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom de la catégorie (ex: Xbox, GameHub, PSP)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = orderStr,
                    onValueChange = { orderStr = it.filter(Char::isDigit) },
                    label = { Text("Ordre d'affichage (0, 1, 2...)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Icône de la catégorie (carrée)", style = MaterialTheme.typography.labelLarge)
                if (iconKey.isNotBlank()) {
                    GameCoverImage(
                        imageKey = iconKey,
                        contentDescription = "Aperçu icône",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            pickIconLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !importing,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Importer icône")
                    }
                    if (iconKey.isNotBlank()) {
                        TextButton(onClick = { iconKey = "" }) { Text("Retirer") }
                    }
                }
                if (!iconKey.startsWith("data:image/")) {
                    OutlinedTextField(
                        value = iconKey,
                        onValueChange = { iconKey = it },
                        label = { Text("Ou URL icône (optionnel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("Bannière de fond de la catégorie", style = MaterialTheme.typography.labelLarge)
                if (bannerKey.isNotBlank()) {
                    GameCoverImage(
                        imageKey = bannerKey,
                        contentDescription = "Aperçu bannière catégorie",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            pickBannerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !importing,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Wallpaper, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Importer bannière fond")
                    }
                    if (bannerKey.isNotBlank()) {
                        TextButton(onClick = { bannerKey = "" }) { Text("Retirer") }
                    }
                }
                if (!bannerKey.startsWith("data:image/")) {
                    OutlinedTextField(
                        value = bannerKey,
                        onValueChange = { bannerKey = it },
                        label = { Text("Ou URL bannière (optionnel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name.trim(), iconKey.trim(), bannerKey.trim(), orderStr.toLongOrNull() ?: nextOrderIndex)
                },
                enabled = !importing && name.trim().length >= 2
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminNewsAndNotifsTab(
    newsList: List<NewsArticle>,
    users: List<UserProfile>,
    games: List<GameItem>,
    categories: List<GameCategoryItem>,
    tutorials: List<TutorialItem>,
    onPublishNews: (String, NewsCategory, String, String, String, String, Boolean) -> Unit,
    onSetNewsPublished: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteNews: (String) -> Unit,
    onSendNotification: (String, String, NotificationType, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val themePrefs = remember(context) { ThemePreferences(context.applicationContext) }
    val adminFcmToken by themePrefs.fcmToken.collectAsStateWithLifecycle(initialValue = "")
    var refreshingFcm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (adminFcmToken.isBlank()) {
            refreshingFcm = true
            LocalNotificationHelper.fetchAndSyncFcmToken(context)
            refreshingFcm = false
        }
    }

    var newsTitle by remember { mutableStateOf("") }
    var newsSummary by remember { mutableStateOf("") }
    var newsContent by remember { mutableStateOf("") }
    var newsCategory by remember { mutableStateOf(NewsCategory.ANNONCE) }
    var newsCover by remember { mutableStateOf("img_hero_gaming") }
    var newsExternalUrl by remember { mutableStateOf("") }
    var newsPublished by remember { mutableStateOf(true) }
    var importingNewsCover by remember { mutableStateOf(false) }

    val pickNewsCoverLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importingNewsCover = true
            scope.launch {
                ImageImportHelper.importUriAsDataUrl(context, uri, ImageImportPreset.BANNER)
                    .onSuccess { newsCover = it }
                importingNewsCover = false
            }
        }
    }

    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }
    var notifType by remember { mutableStateOf(NotificationType.ANNOUNCEMENT) }
    var notifRoute by remember { mutableStateOf("") }
    var notifTargetId by remember { mutableStateOf("") }
    var notifTargetUrl by remember { mutableStateOf("") }
    val connectedUsersCount = users.count { !it.fcmToken.isNullOrBlank() }

    val routeChoices = listOf(
        "" to "Auto",
        "game" to "Jeu précis",
        "games" to "Catégorie",
        "tutorial" to "Tutoriel",
        "news" to "Actualités",
        "forum" to "Forum",
        "store" to "Store",
        "wheel" to "Roue",
        "vip" to "VIP",
        "leaderboard" to "Classement"
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Firebase Cloud Messaging Console Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Firebase Cloud Messaging (FCM)", style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "$connectedUsersCount/${users.size} tokens",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = if (adminFcmToken.isNotBlank()) {
                            "Mon token de test : ${adminFcmToken.take(20)}...${adminFcmToken.takeLast(12)}"
                        } else {
                            "Jeton FCM en attente — appuyez sur Actualiser."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (adminFcmToken.isNotBlank()) {
                                    clipboard.setText(AnnotatedString(adminFcmToken))
                                    Toast.makeText(context, "Token de test copié pour Firebase Console !", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = adminFcmToken.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_copy_fcm_token_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copier token test", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    refreshingFcm = true
                                    LocalNotificationHelper.syncFcmTopics(globalEnabled = true)
                                    val fetched = LocalNotificationHelper.fetchAndSyncFcmToken(context)
                                    refreshingFcm = false
                                    Toast.makeText(
                                        context,
                                        if (fetched != null) "Token FCM prêt !" else "Erreur récupération token.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            enabled = !refreshingFcm,
                            modifier = Modifier.testTag("admin_refresh_fcm_token_button")
                        ) {
                            if (refreshingFcm) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Text(
                        text = "Topics Console FCM (touchez pour copier) :",
                        style = MaterialTheme.typography.labelMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LocalNotificationHelper.allTopicNames.forEach { topic ->
                            CategoryPill(
                                label = topic,
                                selected = false,
                                onClick = {
                                    clipboard.setText(AnnotatedString(topic))
                                    Toast.makeText(context, "Topic '$topic' copié", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                    Text(
                        text = "Données facultatives Console : route (games, tutorials, news, store, wheel, vip), gameId, url, type.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Envoyer une notification ciblée", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NotificationType.entries.forEach { t ->
                            CategoryPill(t.label, notifType == t, { notifType = t })
                        }
                    }
                    OutlinedTextField(
                        value = notifTitle,
                        onValueChange = { notifTitle = it },
                        label = { Text("Titre de la notification") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notifBody,
                        onValueChange = { notifBody = it },
                        label = { Text("Message") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Source / Destination au clic", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        routeChoices.forEach { (routeKey, label) ->
                            CategoryPill(
                                label = label,
                                selected = notifRoute == routeKey,
                                onClick = {
                                    notifRoute = routeKey
                                    notifTargetId = ""
                                }
                            )
                        }
                    }
                    when (notifRoute) {
                        "game" -> {
                            if (games.isNotEmpty()) {
                                Text("Sélectionner le jeu :", style = MaterialTheme.typography.labelSmall)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    games.take(25).forEach { g ->
                                        CategoryPill(
                                            label = g.title.take(22),
                                            selected = notifTargetId == g.id,
                                            onClick = { notifTargetId = g.id }
                                        )
                                    }
                                }
                            }
                        }
                        "games" -> {
                            Text("Sélectionner la catégorie :", style = MaterialTheme.typography.labelSmall)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                categories.forEach { cat ->
                                    CategoryPill(
                                        label = cat.name,
                                        selected = notifTargetId == cat.name,
                                        onClick = { notifTargetId = cat.name }
                                    )
                                }
                            }
                        }
                        "tutorial" -> {
                            if (tutorials.isNotEmpty()) {
                                Text("Sélectionner le tutoriel :", style = MaterialTheme.typography.labelSmall)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    tutorials.take(20).forEach { tuto ->
                                        CategoryPill(
                                            label = tuto.title.take(22),
                                            selected = notifTargetId == tuto.id,
                                            onClick = { notifTargetId = tuto.id }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (notifRoute == "game" || notifRoute == "games" || notifRoute == "tutorial") {
                        OutlinedTextField(
                            value = notifTargetId,
                            onValueChange = { notifTargetId = it },
                            label = { Text("ID / Nom cible (facultatif)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = notifTargetUrl,
                        onValueChange = { notifTargetUrl = it },
                        label = { Text("Lien externe direct (optionnel : https://...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSendNotification(
                                notifTitle,
                                notifBody,
                                notifType,
                                "ALL",
                                notifRoute,
                                notifTargetId,
                                notifTargetUrl
                            )
                            notifTitle = ""
                            notifBody = ""
                            notifRoute = ""
                            notifTargetId = ""
                            notifTargetUrl = ""
                        },
                        enabled = notifTitle.trim().length >= 2 && notifBody.trim().length >= 2,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Diffuser à tous les membres")
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Publier un article / actualité", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NewsCategory.entries.forEach { cat ->
                            CategoryPill(cat.label, newsCategory == cat, { newsCategory = cat })
                        }
                    }
                    OutlinedTextField(
                        value = newsTitle,
                        onValueChange = { newsTitle = it },
                        label = { Text("Titre (min 3 car.)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newsSummary,
                        onValueChange = { newsSummary = it },
                        label = { Text("Résumé (min 5 car.)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newsContent,
                        onValueChange = { newsContent = it },
                        label = { Text("Contenu complet (min 10 car.)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GameCoverImage(
                        imageKey = newsCover,
                        contentDescription = "Couverture actualité",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    OutlinedButton(
                        onClick = {
                            pickNewsCoverLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !importingNewsCover,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (importingNewsCover) "Compression..." else "Importer image de couverture")
                    }
                    if (!newsCover.startsWith("data:image/")) {
                        OutlinedTextField(
                            value = newsCover,
                            onValueChange = { newsCover = it },
                            label = { Text("Ou clé image / URL") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        TextButton(onClick = { newsCover = "img_hero_gaming" }) {
                            Text("Retirer l'image importée")
                        }
                    }
                    OutlinedTextField(
                        value = newsExternalUrl,
                        onValueChange = { newsExternalUrl = it },
                        label = { Text("Lien vidéo / source externe (optionnel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryPill(
                            label = "Publié",
                            selected = newsPublished,
                            onClick = { newsPublished = true }
                        )
                        CategoryPill(
                            label = "Brouillon",
                            selected = !newsPublished,
                            onClick = { newsPublished = false }
                        )
                    }
                    Button(
                        onClick = {
                            onPublishNews(newsTitle, newsCategory, newsSummary, newsContent, newsCover, newsExternalUrl, newsPublished)
                            newsTitle = ""
                            newsSummary = ""
                            newsContent = ""
                            newsCover = "img_hero_gaming"
                            newsExternalUrl = ""
                            newsPublished = true
                        },
                        enabled = !importingNewsCover && newsTitle.trim().length >= 3 && newsSummary.trim().length >= 5 && newsContent.trim().length >= 10,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (newsPublished) "Publier l'article" else "Enregistrer en brouillon")
                    }
                }
            }
        }

        items(newsList, key = { it.id }) { article ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(article.title, style = MaterialTheme.typography.titleSmall)
                        Text(article.resolvedCategory().label, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                        AdminPublishStatusToggle(
                            published = article.published,
                            onToggle = { onSetNewsPublished(article.id, !article.published) }
                        )
                    }
                    IconButton(onClick = { onDeleteNews(article.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, "Supprimer", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminGameEditorDialog(
    initialGame: GameItem?,
    categories: List<GameCategoryItem>,
    appConfig: AppPublicConfig = AppPublicConfig(),
    draftGameIds: Set<String> = emptySet(),
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        categoryName: String,
        coverImageKey: String,
        bannerImageKey: String,
        screenshotKeys: List<String>,
        shortDescription: String,
        fullDescription: String,
        features: List<String>,
        fileSize: String,
        version: String,
        minSpecs: String,
        recommendedSpecs: String,
        compatibility: String,
        minRamGb: Long?,
        recRamGb: Long?,
        minAndroidSdk: Long?,
        requiredStorageGb: Long?,
        playMode: PlayMode,
        playModeRaw: String,
        genre: String,
        platformLabel: String,
        downloadUrl: String,
        downloadLinks: List<GameDownloadLink>,
        archivePassword: String,
        installVideoUrl: String,
        installTutorial: String,
        requiredTier: VipTier,
        featured: Boolean,
        isPublished: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val availableCategories = remember(categories, initialGame) {
        val names = categories.map { it.name }.toMutableList()
        if (names.none { it.contains("gamehub", ignoreCase = true) }) {
            names.add(GameCategory.GAMEHUB.label)
        }
        if (names.none { it.equals("pc", ignoreCase = true) || it.equals("jeux de pc", ignoreCase = true) }) {
            names.add(GameCategory.PC.label)
        }
        val initCat = initialGame?.category?.trim()
        if (!initCat.isNullOrBlank() && names.none { it.equals(initCat, ignoreCase = true) }) {
            names.add(0, initCat)
        }
        names.ifEmpty { GameCategory.entries.map { it.label } }
    }

    var title by remember(initialGame) { mutableStateOf(initialGame?.title ?: "") }
    var categoryName by remember(initialGame, availableCategories) {
        mutableStateOf(initialGame?.category?.ifBlank { null } ?: availableCategories.firstOrNull() ?: GameCategory.ANDROID.label)
    }
    var coverKey by remember(initialGame) { mutableStateOf(initialGame?.coverImageKey ?: "img_game_action") }
    var bannerKey by remember(initialGame) { mutableStateOf(initialGame?.bannerImageKey ?: "") }
    var screenshotList by remember(initialGame) {
        mutableStateOf(
            initialGame?.screenshotKeys?.ifEmpty { emptyList() }
                ?: listOf("img_game_action", "img_game_retro")
        )
    }
    var extraShotUrlInput by remember { mutableStateOf("") }
    var fullDesc by remember(initialGame) { mutableStateOf(initialGame?.fullDescription ?: "") }
    var featuresCsv by remember(initialGame) { mutableStateOf(initialGame?.features?.joinToString(", ") ?: "60 FPS, Support manette") }
    var fileSize by remember(initialGame) { mutableStateOf(initialGame?.fileSize ?: "1.5 Go") }
    var version by remember(initialGame) { mutableStateOf(initialGame?.version ?: "v1.0") }
    var minSpecs by remember(initialGame) { mutableStateOf(initialGame?.minSpecs ?: "Android 9+, 4 Go RAM") }
    var recSpecs by remember(initialGame) { mutableStateOf(initialGame?.recommendedSpecs ?: "Android 12+, 8 Go RAM") }
    var compatibility by remember(initialGame) { mutableStateOf(initialGame?.compatibility ?: "Snapdragon & Dimensity") }
    var minRamStr by remember(initialGame) { mutableStateOf(initialGame?.minRamGb?.toString() ?: "4") }
    var recRamStr by remember(initialGame) { mutableStateOf(initialGame?.recRamGb?.toString() ?: "8") }
    var minSdkStr by remember(initialGame) { mutableStateOf(initialGame?.minAndroidSdk?.toString() ?: "28") }
    var reqStorageStr by remember(initialGame) { mutableStateOf(initialGame?.requiredStorageGb?.toString() ?: "2") }
    var playMode by remember(initialGame) { mutableStateOf(initialGame?.resolvedPlayMode() ?: PlayMode.OFFLINE) }
    var playModeRaw by remember(initialGame) {
        mutableStateOf(initialGame?.resolvedPlayModeLabel() ?: PlayMode.OFFLINE.label)
    }
    var genre by remember(initialGame) { mutableStateOf(initialGame?.genre ?: "") }
    var platformLabel by remember(initialGame) {
        mutableStateOf(initialGame?.platformLabel ?: (initialGame?.category ?: ""))
    }
    var downloadLinksList by remember(initialGame) {
        mutableStateOf(
            initialGame?.resolvedDownloadLinks()?.ifEmpty { null }
                ?: listOf(
                    GameDownloadLink(
                        label = "Lien principal",
                        url = initialGame?.downloadUrl?.ifBlank { "https://" } ?: "https://"
                    )
                )
        )
    }
    var archivePassword by remember(initialGame) { mutableStateOf(initialGame?.archivePassword ?: "") }
    var installVideoUrl by remember(initialGame) { mutableStateOf(initialGame?.installVideoUrl ?: "") }
    val tutorial = initialGame?.installTutorial?.takeIf { it.isNotBlank() } ?: "Suivez les instructions du package."
    var requiredTier by remember(initialGame) { mutableStateOf(initialGame?.resolvedRequiredTier() ?: VipTier.FREE) }
    var featured by remember(initialGame) { mutableStateOf(initialGame?.featured ?: false) }
    var isPublished by remember(initialGame, draftGameIds) {
        mutableStateOf(initialGame == null || !draftGameIds.contains(initialGame.id))
    }

    var importingLabel by remember { mutableStateOf<String?>(null) }
    var mediaError by remember { mutableStateOf<String?>(null) }

    val pickCoverLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importingLabel = "Import de la couverture..."
            mediaError = null
            scope.launch {
                ImageImportHelper.importUriAsDataUrl(context, uri, ImageImportPreset.COVER)
                    .onSuccess { coverKey = it }
                    .onFailure { mediaError = it.localizedMessage }
                importingLabel = null
            }
        }
    }

    val pickBannerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importingLabel = "Import de la bannière / fond..."
            mediaError = null
            scope.launch {
                ImageImportHelper.importUriAsDataUrl(context, uri, ImageImportPreset.BANNER)
                    .onSuccess { bannerKey = it }
                    .onFailure { mediaError = it.localizedMessage }
                importingLabel = null
            }
        }
    }

    val pickScreenshotsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris ->
        if (uris.isNotEmpty()) {
            importingLabel = "Import des captures (${uris.size})..."
            mediaError = null
            scope.launch {
                val imported = mutableListOf<String>()
                uris.forEach { uri ->
                    ImageImportHelper.importUriAsDataUrl(context, uri, ImageImportPreset.SCREENSHOT)
                        .onSuccess { imported.add(it) }
                        .onFailure { mediaError = it.localizedMessage }
                }
                if (imported.isNotEmpty()) {
                    val cleanedExisting = screenshotList.filterNot {
                        it == "img_game_action" || it == "img_game_retro"
                    }
                    screenshotList = (cleanedExisting + imported).take(6)
                }
                importingLabel = null
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialGame == null) "Ajouter un jeu" else "Modifier le jeu") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Catégorie / Plateforme", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    availableCategories.forEach { catLabel ->
                        CategoryPill(catLabel, categoryName.equals(catLabel, ignoreCase = true), { categoryName = catLabel })
                    }
                }

                if (importingLabel != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text(importingLabel ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                if (mediaError != null) {
                    Text(mediaError ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }

                // 1. COVER IMAGE PICKER + PREVIEW
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GameCoverImage(
                                imageKey = coverKey,
                                contentDescription = "Aperçu couverture",
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Image de couverture", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    if (coverKey.startsWith("data:image/")) "Image importée depuis le téléphone" else coverKey,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                pickCoverLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = importingLabel == null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_import_cover_button")
                        ) {
                            Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Importer couverture")
                        }
                        if (!coverKey.startsWith("data:image/")) {
                            OutlinedTextField(
                                value = coverKey,
                                onValueChange = { coverKey = it },
                                label = { Text("Ou URL / clé couverture") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            TextButton(onClick = { coverKey = "img_game_action" }) {
                                Text("Réinitialiser la couverture")
                            }
                        }
                    }
                }

                // 2. BANNER / BACKGROUND IMAGE PICKER + PREVIEW
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Bannière / Image de fond", style = MaterialTheme.typography.labelLarge)
                        if (bannerKey.isNotBlank()) {
                            GameCoverImage(
                                imageKey = bannerKey,
                                contentDescription = "Aperçu bannière",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    pickBannerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = importingLabel == null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_import_banner_button")
                            ) {
                                Icon(Icons.Rounded.Wallpaper, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Importer bannière")
                            }
                            if (bannerKey.isNotBlank()) {
                                TextButton(onClick = { bannerKey = "" }) {
                                    Text("Retirer")
                                }
                            }
                        }
                        if (!bannerKey.startsWith("data:image/")) {
                            OutlinedTextField(
                                value = bannerKey,
                                onValueChange = { bannerKey = it },
                                label = { Text("Ou URL / clé bannière (optionnel)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 3. SCREENSHOTS PICKER (UP TO 6) + REMOVABLE THUMBNAILS
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Captures d'écran (${screenshotList.size}/6)", style = MaterialTheme.typography.labelLarge)
                        if (screenshotList.isNotEmpty()) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                screenshotList.forEachIndexed { idx, shot ->
                                    Box(modifier = Modifier.size(width = 104.dp, height = 66.dp)) {
                                        GameCoverImage(
                                            imageKey = shot,
                                            contentDescription = "Capture ${idx + 1}",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF050912).copy(alpha = 0.85f))
                                                .clickable {
                                                    screenshotList = screenshotList.filterIndexed { i, _ -> i != idx }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Retirer", tint = Color.White, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                pickScreenshotsLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = importingLabel == null && screenshotList.size < 6,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_import_screenshots_button")
                        ) {
                            Icon(Icons.Rounded.Collections, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Importer des captures (jusqu'à 6)")
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = extraShotUrlInput,
                                onValueChange = { extraShotUrlInput = it },
                                label = { Text("Ajouter URL capture") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    val clean = extraShotUrlInput.trim()
                                    if (clean.isNotBlank() && screenshotList.size < 6) {
                                        screenshotList = screenshotList + clean
                                        extraShotUrlInput = ""
                                    }
                                },
                                enabled = extraShotUrlInput.isNotBlank() && screenshotList.size < 6
                            ) {
                                Text("Ajouter")
                            }
                        }
                    }
                }

                OutlinedTextField(value = fullDesc, onValueChange = { fullDesc = it }, label = { Text("Description complète") })
                OutlinedTextField(value = featuresCsv, onValueChange = { featuresCsv = it }, label = { Text("Fonctionnalités (séparées par virgule)") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = version, onValueChange = { version = it }, label = { Text("Version") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fileSize, onValueChange = { fileSize = it }, label = { Text("Taille") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minRamStr,
                        onValueChange = { minRamStr = it.filter(Char::isDigit) },
                        label = { Text("RAM Min (Go)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = recRamStr,
                        onValueChange = { recRamStr = it.filter(Char::isDigit) },
                        label = { Text("RAM Rec (Go)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minSdkStr,
                        onValueChange = { minSdkStr = it.filter(Char::isDigit) },
                        label = { Text("SDK Min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = reqStorageStr,
                        onValueChange = { reqStorageStr = it.filter(Char::isDigit) },
                        label = { Text("Stockage (Go)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = minSpecs, onValueChange = { minSpecs = it }, label = { Text("Config minimale") })
                OutlinedTextField(value = recSpecs, onValueChange = { recSpecs = it }, label = { Text("Config recommandée") })
                OutlinedTextField(value = compatibility, onValueChange = { compatibility = it }, label = { Text("Compatibilité") })
                val availableModes = remember(appConfig.customPlayModes) {
                    (PlayMode.entries.map { it.label } + appConfig.customPlayModes)
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                }
                Text("Mode de jeu", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    availableModes.forEach { modeLabel ->
                        val selected = playModeRaw.equals(modeLabel, ignoreCase = true) ||
                            PlayMode.displayLabel(playModeRaw).equals(modeLabel, ignoreCase = true)
                        CategoryPill(
                            label = modeLabel,
                            selected = selected,
                            onClick = {
                                playModeRaw = modeLabel
                                playMode = PlayMode.entries.firstOrNull {
                                    it.label.equals(modeLabel, true) || it.name.equals(modeLabel, true)
                                } ?: PlayMode.OFFLINE
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = playModeRaw,
                    onValueChange = { playModeRaw = it },
                    label = { Text("Mode personnalisé (optionnel)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val availableGenres = remember(appConfig.customGenres) {
                    appConfig.customGenres.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                }
                Text("Genre du jeu", style = MaterialTheme.typography.labelMedium)
                if (availableGenres.isNotEmpty()) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        availableGenres.forEach { g ->
                            CategoryPill(g, genre.equals(g, ignoreCase = true), { genre = g })
                        }
                    }
                }
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Genre (ex: Action, RPG, Sport)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val availablePlatforms = remember(appConfig.customPlatforms, availableCategories) {
                    (appConfig.customPlatforms + availableCategories + listOf(GameCategory.GAMEHUB.label, GameCategory.PC.label))
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinctBy { it.lowercase() }
                }
                Text("Plateforme / Émulateur cible", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    availablePlatforms.forEach { p ->
                        CategoryPill(p, platformLabel.equals(p, ignoreCase = true), { platformLabel = p })
                    }
                }
                OutlinedTextField(
                    value = platformLabel,
                    onValueChange = { platformLabel = it },
                    label = { Text("Libellé plateforme (ex: PPSSPP, Winlator)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Pass requis", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VipTier.entries.forEach { t -> CategoryPill(t.label, requiredTier == t, { requiredTier = t }) }
                }
                // 4. MULTIPLE DOWNLOAD LINKS (UP TO 8)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Liens (${downloadLinksList.size}/8)",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            if (downloadLinksList.size < 8) {
                                TextButton(
                                    onClick = {
                                        val nextIndex = downloadLinksList.size + 1
                                        downloadLinksList = downloadLinksList + GameDownloadLink(
                                            label = "Lien miroir $nextIndex",
                                            url = "https://"
                                        )
                                    }
                                ) {
                                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ajouter", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                        downloadLinksList.forEachIndexed { idx, link ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = link.label,
                                        onValueChange = { newLabel ->
                                            downloadLinksList = downloadLinksList.mapIndexed { i, item ->
                                                if (i == idx) item.copy(label = newLabel) else item
                                            }
                                        },
                                        label = { Text("Libellé #${idx + 1} (ex: APK, OBB, MediaFire)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (downloadLinksList.size > 1) {
                                        IconButton(
                                            onClick = {
                                                downloadLinksList = downloadLinksList.filterIndexed { i, _ -> i != idx }
                                            }
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer lien", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = link.url,
                                    onValueChange = { newUrl ->
                                        downloadLinksList = downloadLinksList.mapIndexed { i, item ->
                                            if (i == idx) item.copy(url = newUrl) else item
                                        }
                                    },
                                    label = { Text("URL #${idx + 1}") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = archivePassword,
                    onValueChange = { if (it.length <= 120) archivePassword = it },
                    label = { Text("Mot de passe archive / ZIP (optionnel, ex: afrigaming.org)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_game_archive_password_input")
                )

                // 5. INSTALL VIDEO URL + LIVE PREVIEW
                OutlinedTextField(
                    value = installVideoUrl,
                    onValueChange = { installVideoUrl = it },
                    label = { Text("Lien vidéo d'installation YouTube (optionnel)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val videoThumb = YouTubeHelper.thumbnailUrl(installVideoUrl)
                if (videoThumb != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        GameCoverImage(
                            imageKey = videoThumb,
                            fallbackImageKey = coverKey,
                            contentDescription = "Miniature vidéo installation",
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                        }
                    }
                }

                Text("Statut de publication", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryPill(
                        label = "Publié",
                        selected = isPublished,
                        onClick = { isPublished = true }
                    )
                    CategoryPill(
                        label = "Brouillon",
                        selected = !isPublished,
                        onClick = { isPublished = false }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = featured, onCheckedChange = { featured = it })
                    Text("Mettre en avant sur l'Accueil")
                }
            }
        },
        confirmButton = {
            val validLinks = downloadLinksList
                .mapNotNull { link ->
                    val cleanUrl = link.url.trim()
                    if (cleanUrl.isBlank() || cleanUrl == "https://") null
                    else GameDownloadLink(
                        label = link.label.trim().ifBlank { "Lien de téléchargement" },
                        url = cleanUrl
                    )
                }
            Button(
                onClick = {
                    val feats = featuresCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val primaryUrl = validLinks.firstOrNull()?.url ?: ""
                    val matchedEnum = PlayMode.entries.firstOrNull {
                        it.label.equals(playModeRaw.trim(), true) || it.name.equals(playModeRaw.trim(), true)
                    }
                    val finalMode = matchedEnum ?: playMode
                    val finalModeRaw = if (matchedEnum != null) matchedEnum.name else playModeRaw.trim().ifBlank { finalMode.name }
                    val autoShortDesc = fullDesc.trim().ifBlank { title.trim() }.take(240)
                    onSave(
                        title, categoryName, coverKey, bannerKey, screenshotList, autoShortDesc, fullDesc, feats,
                        fileSize, version, minSpecs, recSpecs, compatibility,
                        minRamStr.toLongOrNull(), recRamStr.toLongOrNull(),
                        minSdkStr.toLongOrNull(), reqStorageStr.toLongOrNull(),
                        finalMode, finalModeRaw, genre.trim(), platformLabel.trim().ifBlank { categoryName },
                        primaryUrl, validLinks, archivePassword.trim(), installVideoUrl.trim(), tutorial, requiredTier, featured, isPublished
                    )
                },
                enabled = importingLabel == null && title.isNotBlank() && validLinks.isNotEmpty()
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
