package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.AdMobRewardedManager
import com.example.core.AdNetworkBannerBar
import com.example.core.AdNetworkManager
import com.example.core.SponsoredCenterOverlayAd
import com.example.core.SponsoredSocialBarOverlay
import com.example.core.findHostActivity
import com.example.core.AppContentTranslator
import com.example.core.AppLanguage
import com.example.core.LocalAppLanguage
import com.example.core.LocalAppStrings
import com.example.core.LocalNotificationHelper
import com.example.core.DailyLimitsUsage
import com.example.core.ThemePreferences
import com.example.core.configureAppCheck
import com.example.core.rememberNetworkStatus
import com.example.core.stringsFor
import com.example.core.tr
import com.example.data.ForumRepository
import com.example.data.GameRepository
import com.example.data.NewsAndNotificationRepository
import com.example.data.SeedCatalog
import com.example.data.SubscriptionRepository
import com.example.data.TutorialAndConfigRepository
import com.example.data.UserRepository
import com.example.data.WheelAndStoreRepository
import com.example.model.AppNotification
import com.example.model.AppPublicConfig
import com.example.model.GameCategory
import com.example.model.GameCategoryItem
import com.example.model.GameItem
import com.example.model.ReportType
import com.example.model.TutorialItem
import com.example.model.UiState
import com.example.model.VipTier
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.assistant.AiAssistantSheet
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.NetworkAwarePageGate
import com.example.ui.components.OfflineNetworkScreen
import com.example.ui.components.OnboardingTourOverlay
import com.example.ui.components.TourTargets
import com.example.ui.components.StartupDiagnosticScreen
import com.example.ui.components.StartupSplashScreen
import com.example.ui.forum.ForumScreen
import com.example.ui.games.GameDetailScreen
import com.example.ui.games.GamesScreen
import com.example.ui.home.HomeScreen
import com.example.ui.news.NewsScreen
import com.example.ui.news.NotificationsSheet
import com.example.ui.profile.CompleteProfileScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.profile.VipSubscriptionSheet
import com.example.ui.store.StoreSheet
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.HAGamingProTheme
import com.example.ui.theme.VipGold
import com.example.ui.tutorials.TutorialsScreen
import com.example.ui.update.AppUpdateScreen
import com.example.ui.update.InAppUpdateDialog
import com.example.ui.update.isAppUpdateAvailable
import com.example.ui.wheel.RewardWheelSheet
import com.example.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val ROUTE_HOME = "home"
private const val ROUTE_GAMES = "games"
private const val ROUTE_FORUM = "forum"
private const val ROUTE_TUTORIALS = "tutorials"
private const val ROUTE_NEWS = "news"
private const val ROUTE_UPDATE = "update"
private const val ROUTE_PROFILE = "profile"

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    private var pendingNotificationIntent by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        runCatching { LocalNotificationHelper.ensureChannel(this) }
        runCatching { AppContentTranslator.init(applicationContext) }
        configureAppCheck(this, intent)
        pendingNotificationIntent = intent

        setContent {
            val context = LocalContext.current
            val themePrefs = remember(context) { ThemePreferences(context.applicationContext) }
            val themeStyle by themePrefs.themeStyle.collectAsStateWithLifecycle(initialValue = AppThemeStyle.LIGHT)
            val appLanguage by themePrefs.appLanguage.collectAsStateWithLifecycle(initialValue = AppLanguage.FR)
            val promoBannerDismissed by themePrefs.promoBannerDismissed.collectAsStateWithLifecycle(initialValue = false)
            val forumDraft by themePrefs.forumDraft.collectAsStateWithLifecycle(initialValue = "" to "")
            val scope = rememberCoroutineScope()

            val strings = remember(appLanguage) { stringsFor(appLanguage) }

            CompositionLocalProvider(
                LocalAppStrings provides strings,
                LocalAppLanguage provides appLanguage,
                LocalLayoutDirection provides appLanguage.layoutDirection
            ) {
                HAGamingProTheme(themeStyle = themeStyle) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppRootContent(
                            themeStyle = themeStyle,
                            appLanguage = appLanguage,
                            promoBannerDismissed = promoBannerDismissed,
                            forumDraft = forumDraft,
                            pendingNotificationIntent = pendingNotificationIntent,
                            onConsumeNotificationIntent = { pendingNotificationIntent = null },
                            onSelectThemeStyle = { style ->
                                scope.launch { themePrefs.setThemeStyle(style) }
                            },
                            onSelectLanguage = { lang ->
                                scope.launch { themePrefs.setLanguage(lang) }
                            },
                            onDismissPromoBanner = {
                                scope.launch { themePrefs.setPromoBannerDismissed(true) }
                            },
                            onSaveForumDraft = { t, c ->
                                scope.launch { themePrefs.saveForumDraft(t, c) }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNotificationIntent = intent
    }
}

@Composable
private fun AppRootContent(
    themeStyle: AppThemeStyle,
    appLanguage: AppLanguage,
    promoBannerDismissed: Boolean,
    forumDraft: Pair<String, String>,
    pendingNotificationIntent: Intent?,
    onConsumeNotificationIntent: () -> Unit,
    onSelectThemeStyle: (AppThemeStyle) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismissPromoBanner: () -> Unit,
    onSaveForumDraft: (String, String) -> Unit
) {
    val context = LocalContext.current
    val (isOnline, refreshNetwork) = rememberNetworkStatus()
    var splashFinished by rememberSaveable { mutableStateOf(false) }
    var splashRetryNonce by remember { mutableIntStateOf(0) }
    LaunchedEffect(splashRetryNonce) {
        if (!splashFinished) {
            refreshNetwork()
            delay(750L)
            refreshNetwork()
            splashFinished = true
        }
    }

    var firebaseCheckNonce by remember { mutableIntStateOf(0) }
    val firebaseReady = remember(context, firebaseCheckNonce) {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseApp.getApps(context).isNotEmpty()
        }.getOrDefault(false)
    }

    if (!firebaseReady) {
        StartupDiagnosticScreen(
            title = "Configuration Firebase manquante",
            message = "Cet APK a été compilé sans le fichier app/google-services.json. Ajoutez app/google-services.json dans le dossier app/ de votre dépôt GitHub puis relancez le build pour démarrer H.A Gaming Pro.",
            onRetry = { firebaseCheckNonce++ }
        )
        return
    }

    val firebaseAuth = remember(firebaseReady) { runCatching { Firebase.auth }.getOrNull() }
    if (firebaseAuth == null) {
        StartupDiagnosticScreen(
            title = "Erreur d'initialisation",
            message = "Impossible d'initialiser l'authentification Firebase. Vérifiez le fichier app/google-services.json et relancez le build.",
            onRetry = { firebaseCheckNonce++ }
        )
        return
    }

    var currentUser by remember(firebaseAuth) { mutableStateOf(firebaseAuth.currentUser) }
    var authEpoch by remember { mutableIntStateOf(0) }
    var isGuestMode by rememberSaveable { mutableStateOf(false) }

    val publicConfig = remember { AppPublicConfig() }

    DisposableEffect(firebaseAuth) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isGuestMode = false
            }
        }
        firebaseAuth.addAuthStateListener(listener)
        onDispose { firebaseAuth.removeAuthStateListener(listener) }
    }

    if (!splashFinished) {
        StartupSplashScreen(statusLabel = tr("Vérification de la connexion et chargement..."))
        return
    }

    if (!isOnline) {
        OfflineNetworkScreen(
            onRetry = {
                refreshNetwork()
                splashFinished = false
                splashRetryNonce++
            }
        )
        return
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                isGuestMode = false
                currentUser = firebaseAuth.currentUser
                authEpoch++
            },
            showGuestButton = false,
            onExploreAsGuest = {},
            onSelectLanguage = onSelectLanguage
        )
    } else if (false) {
        GuestAppShell(
            publicConfig = publicConfig,
            appLanguage = appLanguage,
            promoBannerDismissed = promoBannerDismissed,
            pendingNotificationIntent = pendingNotificationIntent,
            onConsumeNotificationIntent = onConsumeNotificationIntent,
            onDismissPromoBanner = onDismissPromoBanner,
            onRequireAuth = { isGuestMode = false }
        )
    } else {
        key(user.uid, user.isAnonymous, authEpoch) {
            AuthenticatedAppShell(
                currentUserId = user.uid,
                firebaseUser = user,
                themeStyle = themeStyle,
                appLanguage = appLanguage,
                promoBannerDismissed = promoBannerDismissed,
                forumDraft = forumDraft,
                pendingNotificationIntent = pendingNotificationIntent,
                onConsumeNotificationIntent = onConsumeNotificationIntent,
                onSelectThemeStyle = onSelectThemeStyle,
                onSelectLanguage = onSelectLanguage,
                onDismissPromoBanner = onDismissPromoBanner,
                onSaveForumDraft = onSaveForumDraft,
                onRefreshAuth = {
                    currentUser = firebaseAuth.currentUser
                    authEpoch++
                }
            )
        }
    }
}

@Composable
private fun buildMainTabs(): List<NavTabItem> {
    val s = LocalAppStrings.current
    return listOf(
        NavTabItem(ROUTE_HOME, s.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
        NavTabItem(ROUTE_GAMES, s.navGames, Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
        NavTabItem(ROUTE_FORUM, s.navForum, Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_forum"),
        NavTabItem(ROUTE_TUTORIALS, s.navTutorials, Icons.Rounded.Movie, Icons.Outlined.Movie, "nav_tutorials"),
        NavTabItem(ROUTE_NEWS, s.navNews, Icons.Rounded.Newspaper, Icons.Outlined.Newspaper, "nav_news"),
        NavTabItem(ROUTE_PROFILE, s.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_profile")
    )
}

@Composable
private fun HaBottomNavigationBar(
    tabs: List<NavTabItem>,
    currentRoute: String,
    badgeCounts: Map<String, Int> = emptyMap(),
    onReportTourTarget: (String, Rect) -> Unit = { _, _ -> },
    onSelectTab: (NavTabItem) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val activeColor = MaterialTheme.colorScheme.primary
                    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
                    val tintColor = if (selected) activeColor else inactiveColor
                    val badgeCount = badgeCounts[tab.route] ?: 0

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top,
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { coords ->
                                onReportTourTarget(tab.testTag, coords.boundsInRoot())
                            }
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) {
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            activeColor.copy(alpha = 0.14f),
                                            Color.Transparent
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable { onSelectTab(tab) }
                            .padding(bottom = 8.dp)
                            .testTag(tab.testTag)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(if (selected) activeColor else Color.Transparent)
                        )
                        Spacer(Modifier.height(6.dp))
                        BadgedBox(
                            badge = {
                                if (badgeCount > 0) {
                                    Badge(
                                        containerColor = Color(0xFF1D78FF),
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = tintColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            color = tintColor,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingVipPromoBanner(
    onOpenVip: () -> Unit,
    onDismiss: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(7_000L)
        onDismiss()
    }
    val strings = LocalAppStrings.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        border = BorderStroke(1.dp, VipGold.copy(alpha = 0.45f)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vip_promo_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = VipGold,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = strings.vipPromoMessage,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onOpenVip,
                colors = ButtonDefaults.textButtonColors(contentColor = VipGold)
            ) {
                Text(strings.discoverPremium, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_vip_promo_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Fermer", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun GuestAppShell(
    publicConfig: AppPublicConfig,
    appLanguage: AppLanguage,
    promoBannerDismissed: Boolean,
    pendingNotificationIntent: Intent?,
    onConsumeNotificationIntent: () -> Unit,
    onDismissPromoBanner: () -> Unit,
    onRequireAuth: () -> Unit
) {
    val context = LocalContext.current
    val tabs = buildMainTabs()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    val guestGames = remember { SeedCatalog.previewGamesForGuest() }
    val guestCategories = remember { SeedCatalog.previewCategoriesForGuest() }
    val guestNews = remember { SeedCatalog.previewNewsForGuest() }
    val guestTutorials = remember { SeedCatalog.previewTutorialsForGuest() }
    val guestStoreItems = remember { SeedCatalog.previewStoreItemsForGuest() }

    LaunchedEffect(appLanguage, guestGames, guestNews, guestTutorials) {
        if (appLanguage != AppLanguage.FR) {
            val batch = buildList {
                guestGames.take(18).forEach {
                    add(it.title)
                    add(it.shortDescription)
                }
                guestNews.take(10).forEach {
                    add(it.title)
                    add(it.summary)
                }
                guestTutorials.take(10).forEach {
                    add(it.title)
                    add(it.description)
                }
            }
            AppContentTranslator.enqueueBatch(batch, appLanguage)
        }
    }

    var selectedCategoryName by remember { mutableStateOf<String?>(null) }
    var activeGameDetail by remember { mutableStateOf<GameItem?>(null) }
    var showAiSheet by remember { mutableStateOf(false) }
    var aiInitialPrompt by remember { mutableStateOf<String?>(null) }
    val openAiOrAuth: (String?) -> Unit = { _ ->
        android.widget.Toast.makeText(
            context,
            "Assistant IA réservé aux membres VIP (Standard, Premium, Premium Plus Max) !",
            android.widget.Toast.LENGTH_SHORT
        ).show()
        onRequireAuth()
    }
    var initialTutorial by remember { mutableStateOf<TutorialItem?>(null) }
    var showStoreSheet by remember { mutableStateOf(false) }
    var showWheelSheet by remember { mutableStateOf(false) }

    var popupStage by rememberSaveable { mutableIntStateOf(0) }
    var isGuestRefreshing by remember { mutableStateOf(false) }
    val guestRefreshScope = rememberCoroutineScope()

    LaunchedEffect(popupStage) {
        when (popupStage) {
            0 -> {
                LocalNotificationHelper.playAiWelcomeSound(context)
                delay(6000L)
                popupStage = 1
            }
            1 -> {
                delay(6000L)
                popupStage = 2
            }
        }
    }

    PushPermissionPromptEffect(
        globalAlertsEnabled = true,
        readyToPrompt = popupStage >= 2
    )

    LaunchedEffect(Unit) {
        LocalNotificationHelper.fetchAndSyncFcmToken(context)
    }

    LaunchedEffect(pendingNotificationIntent, guestGames) {
        val extras = pendingNotificationIntent?.extras ?: return@LaunchedEffect
        val route = extras.getString(LocalNotificationHelper.EXTRA_ROUTE)
            ?: extras.getString("route")
        val gameId = extras.getString(LocalNotificationHelper.EXTRA_GAME_ID)
            ?: extras.getString("gameId")
        val externalUrl = extras.getString(LocalNotificationHelper.EXTRA_URL)
            ?: extras.getString("url")
            ?: extras.getString("link")
        val notifType = extras.getString(LocalNotificationHelper.EXTRA_NOTIF_TYPE)
            ?: extras.getString("type")

        val hasPayload = !route.isNullOrBlank() || !gameId.isNullOrBlank() || !externalUrl.isNullOrBlank() || !notifType.isNullOrBlank()
        if (!hasPayload) return@LaunchedEffect

        if (!gameId.isNullOrBlank()) {
            val matchedGame = guestGames.firstOrNull { it.id == gameId || it.title.equals(gameId, ignoreCase = true) }
            if (matchedGame != null) activeGameDetail = matchedGame
        }
        if (!externalUrl.isNullOrBlank() && (externalUrl.startsWith("https://") || externalUrl.startsWith("http://"))) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(externalUrl))) }
        }
        val effectiveRoute = route?.lowercase()?.trim() ?: when (notifType?.uppercase()) {
            "NEW_GAME", "UPDATE" -> "games"
            "TUTORIAL" -> "tutorials"
            "NEWS", "ANNOUNCEMENT" -> "news"
            "VIP" -> "vip"
            else -> null
        }
        when (effectiveRoute) {
            "games", "jeux" -> navController.navigate(ROUTE_GAMES) { popUpTo(ROUTE_HOME) { saveState = true }; launchSingleTop = true; restoreState = true }
            "tutorials", "tutoriels", "tutos" -> navController.navigate(ROUTE_TUTORIALS) { popUpTo(ROUTE_HOME) { saveState = true }; launchSingleTop = true; restoreState = true }
            "news", "actualites" -> navController.navigate(ROUTE_NEWS) { popUpTo(ROUTE_HOME) { saveState = true }; launchSingleTop = true; restoreState = true }
            "store", "magasin" -> showStoreSheet = true
            "wheel", "roue" -> showWheelSheet = true
            "vip", "forum", "notifications" -> onRequireAuth()
        }
        onConsumeNotificationIntent()
    }

    val guestViewDeltaMap = remember { mutableStateMapOf<String, Long>() }
    val trackedGuestGames = remember(guestGames, guestViewDeltaMap.toMap()) {
        guestGames.map { g ->
            val delta = guestViewDeltaMap["game_${g.id}"] ?: 0L
            if (delta > 0L) g.copy(viewsCount = g.viewsCount + delta) else g
        }
    }
    val trackedGuestNews = remember(guestNews, guestViewDeltaMap.toMap()) {
        guestNews.map { n ->
            val delta = guestViewDeltaMap["news_${n.id}"] ?: 0L
            if (delta > 0L) n.copy(viewsCount = n.viewsCount + delta) else n
        }
    }
    val trackedGuestTutorials = remember(guestTutorials, guestViewDeltaMap.toMap()) {
        guestTutorials.map { t ->
            val delta = guestViewDeltaMap["tut_${t.id}"] ?: 0L
            if (delta > 0L) t.copy(viewsCount = t.viewsCount + delta) else t
        }
    }
    val resolvedGuestDetail = activeGameDetail?.let { detail ->
        trackedGuestGames.firstOrNull { it.id == detail.id } ?: detail
    }

    val guestPageKey = if (resolvedGuestDetail != null) {
        "guest_game_${resolvedGuestDetail.id}"
    } else {
        "guest_tab_$currentRoute"
    }
    val guestPageTitle = resolvedGuestDetail?.title
        ?: tabs.firstOrNull { it.route == currentRoute }?.label
        ?: "H.A Gaming Pro"

    NetworkAwarePageGate(
        pageKey = guestPageKey,
        pageTitle = guestPageTitle,
        skipInitialLoading = true,
        minLoadMs = 600L
    ) {
    if (resolvedGuestDetail != null) {
        GameDetailScreen(
            game = resolvedGuestDetail,
            userProfile = null,
            reviewsFlow = kotlinx.coroutines.flow.flowOf(emptyList()),
            allGames = trackedGuestGames,
            isFavorite = false,
            isLiked = false,
            appConfig = publicConfig,
            isGuest = true,
            onRequireAuth = onRequireAuth,
            onBack = {
                activeGameDetail = null
                if (publicConfig.adsEnabled) {
                    context.findHostActivity()?.let { activity ->
                        AdMobRewardedManager.showInterstitialIfReady(activity)
                    }
                }
            },
            onIncrementViews = { g ->
                guestViewDeltaMap["game_${g.id}"] = (guestViewDeltaMap["game_${g.id}"] ?: 0L) + 1L
            },
            onOpenSuggestedGame = { suggested -> activeGameDetail = suggested },
            onRecordDownload = { _, _ -> onRequireAuth() },
            onToggleFavorite = { _, _ -> onRequireAuth() },
            onToggleLike = { _, _ -> onRequireAuth() },
            onShareGame = {},
            onReportBrokenLink = { _, _ -> onRequireAuth() },
            onSubmitReview = { _, _, _ -> onRequireAuth() },
            onOpenVip = onRequireAuth,
            onAskAi = { prompt -> openAiOrAuth(prompt) }
        )
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                floatingActionButton = {
                    AiAssistantFabWithBubble(
                        showBubble = popupStage == 0,
                        onDismissBubble = { popupStage = 1 },
                        onClick = {
                            if (popupStage == 0) popupStage = 1
                            openAiOrAuth(null)
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (!promoBannerDismissed) {
                                FloatingVipPromoBanner(
                                    onOpenVip = onRequireAuth,
                                    onDismiss = onDismissPromoBanner
                                )
                            }
                            AdNetworkBannerBar(
                                appConfig = publicConfig,
                                visible = publicConfig.adsEnabled
                            )
                            HaBottomNavigationBar(
                                tabs = tabs,
                                currentRoute = currentRoute,
                                onSelectTab = { tab ->
                                    navController.navigate(tab.route) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(ROUTE_HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    @OptIn(ExperimentalMaterial3Api::class)
                    val guestRefreshState = rememberPullToRefreshState()

                    @OptIn(ExperimentalMaterial3Api::class)
                    PullToRefreshBox(
                        isRefreshing = isGuestRefreshing,
                        onRefresh = {
                            if (!isGuestRefreshing) {
                                guestRefreshScope.launch {
                                    isGuestRefreshing = true
                                    delay(650L)
                                    isGuestRefreshing = false
                                }
                            }
                        },
                        state = guestRefreshState,
                        indicator = {
                            PullToRefreshDefaults.Indicator(
                                state = guestRefreshState,
                                isRefreshing = isGuestRefreshing,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                color = Color(0xFF1D78FF),
                                modifier = Modifier.align(Alignment.TopCenter)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier.fillMaxSize()
                        ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                userProfileState = UiState.Success(null),
                                gamesState = UiState.Success(trackedGuestGames),
                                newsState = UiState.Success(trackedGuestNews),
                                tutorialsState = UiState.Success(trackedGuestTutorials),
                                forumState = UiState.Success(emptyList()),
                                notificationsState = UiState.Success(emptyList()),
                                onOpenGameDetail = { activeGameDetail = it },
                                onSelectCategory = { catName ->
                                    selectedCategoryName = catName
                                    navController.navigate(ROUTE_GAMES) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenAiAssistant = { prompt -> openAiOrAuth(prompt) },
                                onOpenNotifications = onRequireAuth,
                                onOpenVip = onRequireAuth,
                                onOpenNewsTab = {
                                    navController.navigate(ROUTE_NEWS) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenTutorials = { tuto ->
                                    initialTutorial = tuto
                                    navController.navigate(ROUTE_TUTORIALS) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenForumTab = onRequireAuth,
                                onOpenStore = { showStoreSheet = true },
                                onOpenRewardWheel = { showWheelSheet = true }
                            )
                        }

                        composable(ROUTE_GAMES) {
                            GamesScreen(
                                gamesState = UiState.Success(trackedGuestGames),
                                categoriesState = UiState.Success(guestCategories),
                                selectedCategoryName = selectedCategoryName,
                                notificationCount = 0,
                                onSelectCategory = { selectedCategoryName = it },
                                onOpenGameDetail = { activeGameDetail = it },
                                onOpenNotifications = onRequireAuth,
                                onOpenAiRecommendations = {
                                    openAiOrAuth("Recommande-moi les meilleurs jeux selon mes goûts et mon smartphone.")
                                }
                            )
                        }

                        composable(ROUTE_FORUM) {
                            com.example.ui.components.EmptyStateCard(
                                icon = Icons.Rounded.Forum,
                                title = tr("Forum réservé aux membres"),
                                subtitle = tr("Mode invité : connecte-toi avec Google, X (Twitter), GitHub ou E-mail pour publier et commenter."),
                                actionLabel = tr("Se connecter"),
                                onAction = onRequireAuth,
                                modifier = Modifier.padding(20.dp)
                            )
                        }

                        composable(ROUTE_TUTORIALS) {
                            TutorialsScreen(
                                tutorialsState = UiState.Success(trackedGuestTutorials),
                                initialTutorial = initialTutorial,
                                onConsumeInitialTutorial = { initialTutorial = null },
                                onOpenTutorial = { tut ->
                                    val key = "tut_${tut.id}"
                                    if (!guestViewDeltaMap.containsKey(key)) guestViewDeltaMap[key] = 1L
                                }
                            )
                        }

                        composable(ROUTE_NEWS) {
                            NewsScreen(
                                newsState = UiState.Success(trackedGuestNews),
                                notificationsState = UiState.Success(emptyList()),
                                onOpenNotifications = onRequireAuth,
                                onOpenArticle = { art ->
                                    val key = "news_${art.id}"
                                    if (!guestViewDeltaMap.containsKey(key)) guestViewDeltaMap[key] = 1L
                                }
                            )
                        }

                        composable(ROUTE_UPDATE) {
                            AppUpdateScreen(appConfig = AppPublicConfig())
                        }

                        composable(ROUTE_PROFILE) {
                            com.example.ui.components.EmptyStateCard(
                                icon = Icons.Rounded.Person,
                                title = tr("Mode invité actif"),
                                subtitle = tr("Crée un compte ou connecte-toi pour accéder aux téléchargements, favoris, thèmes VIP et historique."),
                                actionLabel = tr("Ouvrir la connexion"),
                                onAction = onRequireAuth,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                    }
                }
            }
            VipPromoAutoNotification(
                visible = popupStage == 1,
                onSubscribeVip = {
                    popupStage = 2
                    onRequireAuth()
                },
                onDismiss = { popupStage = 2 },
                modifier = Modifier.align(Alignment.TopCenter)
            )
            }
        }
    }
    }

    if (showAiSheet) {
        AiAssistantSheet(
            userProfile = null,
            gamesCatalog = guestGames,
            tutorialsCatalog = guestTutorials,
            initialPrompt = aiInitialPrompt,
            onOpenGame = { activeGameDetail = it },
            onOpenVip = onRequireAuth,
            onDismiss = {
                showAiSheet = false
                aiInitialPrompt = null
            }
        )
    }

    if (showStoreSheet) {
        StoreSheet(
            storeState = UiState.Success(guestStoreItems),
            userProfile = null,
            appConfig = publicConfig,
            isGuest = true,
            onRequireAuth = onRequireAuth,
            onRecordStoreDownload = { onRequireAuth() },
            onProposeAddition = { onRequireAuth() },
            onRedeemPromoCode = { Result.failure(IllegalStateException("Connexion requise")) },
            onOpenVip = onRequireAuth,
            onDismiss = { showStoreSheet = false }
        )
    }

    if (showWheelSheet) {
        RewardWheelSheet(
            userProfile = null,
            wheelSpinsState = UiState.Success(emptyList()),
            appConfig = publicConfig,
            isGuest = true,
            onRequireAuth = onRequireAuth,
            onSpinWheelVerified = { _, _ -> Result.failure(IllegalStateException("Connexion requise")) },
            onRedeemPromoCode = { Result.failure(IllegalStateException("Connexion requise")) },
            onDismiss = { showWheelSheet = false }
        )
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    firebaseUser: FirebaseUser,
    themeStyle: AppThemeStyle,
    appLanguage: AppLanguage,
    promoBannerDismissed: Boolean,
    forumDraft: Pair<String, String>,
    pendingNotificationIntent: Intent?,
    onConsumeNotificationIntent: () -> Unit,
    onSelectThemeStyle: (AppThemeStyle) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismissPromoBanner: () -> Unit,
    onSaveForumDraft: (String, String) -> Unit,
    onRefreshAuth: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val tabs = buildMainTabs()
    val isAnonymousUser = firebaseUser.isAnonymous

    val viewModel: MainViewModel = viewModel(
        key = "${currentUserId}_${firebaseUser.isAnonymous}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                runCatching {
                    db.firestoreSettings = firestoreSettings {
                        setLocalCacheSettings(
                            persistentCacheSettings {
                                setSizeBytes(100L * 1024L * 1024L)
                            }
                        )
                    }
                }
                val auth = Firebase.auth
                MainViewModel(
                    currentUserId = currentUserId,
                    firebaseUser = firebaseUser,
                    userRepository = UserRepository(db, auth),
                    gameRepository = GameRepository(db, auth),
                    forumRepository = ForumRepository(db, auth),
                    newsRepo = NewsAndNotificationRepository(db, auth),
                    subscriptionRepository = SubscriptionRepository(db, auth),
                    tutorialConfigRepo = TutorialAndConfigRepository(db, auth),
                    wheelAndStoreRepo = WheelAndStoreRepository(db, auth)
                )
            }
        }
    )

    val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val gamesState by viewModel.games.collectAsStateWithLifecycle()
    val gameCategoriesState by viewModel.gameCategories.collectAsStateWithLifecycle()
    val forumState by viewModel.forumPosts.collectAsStateWithLifecycle()
    val newsState by viewModel.news.collectAsStateWithLifecycle()
    val tutorialsState by viewModel.tutorials.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favorites.collectAsStateWithLifecycle()
    val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()
    val isCurrentUserBlocked by viewModel.isCurrentUserBlocked.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val profile = (userProfileState as? UiState.Success)?.data
    val userTier = profile?.resolvedTier() ?: VipTier.FREE
    val showPromoBanner = !userTier.isAdFree && !promoBannerDismissed

    // If user account was deleted & blocked, show 24h appeal screen
    if (isCurrentUserBlocked && !isAdmin) {
        var appealText by remember { mutableStateOf("") }
        var appealSent by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("blocked_account_appeal_screen"),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = tr("Compte supprimé / bloqué"),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = tr("Vos identifiants ont été supprimés par l'administration. Impossible de recréer un compte avec ces informations. Vous pouvez envoyer une demande d'examen (traitement sous 24h)."),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(16.dp))
            if (appealSent) {
                Text(
                    text = tr("Votre demande d'examen 24h a bien été envoyée à l'administrateur."),
                    color = com.example.ui.theme.SuccessGreen,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                androidx.compose.material3.OutlinedTextField(
                    value = appealText,
                    onValueChange = { appealText = it },
                    label = { Text(tr("Expliquez votre demande (min 10 car.)")) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                androidx.compose.material3.Button(
                    onClick = {
                        viewModel.submitAccountAppeal(appealText)
                        appealSent = true
                    },
                    enabled = appealText.trim().length >= 10,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(tr("Envoyer un examen à l'administrateur (24h)"))
                }
            }
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { signOutUser(credentialManager, scope) }) {
                Text(tr("Se déconnecter"))
            }
        }
        return
    }

    // If user is banned, show blocked screen notice
    if (profile?.banned == true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = tr("Compte suspendu"),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.padding(6.dp))
            Text(
                text = tr("Votre compte HA Gaming Pro a été suspendu par l'administration."),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.padding(12.dp))
            TextButton(onClick = { signOutUser(credentialManager, scope) }) {
                Text(tr("Se déconnecter"))
            }
        }
        return
    }

    val contextPrefs = remember(context) { ThemePreferences(context.applicationContext) }
    val notifNewGames by contextPrefs.notifNewGames.collectAsStateWithLifecycle(initialValue = true)
    val notifAnnouncements by contextPrefs.notifAnnouncements.collectAsStateWithLifecycle(initialValue = true)
    val notifTutorials by contextPrefs.notifTutorials.collectAsStateWithLifecycle(initialValue = true)
    val notifSoundKey by contextPrefs.notifSound.collectAsStateWithLifecycle(initialValue = "SYSTEM")
    val lastNotifiedTimestampMs by contextPrefs.lastNotifiedTimestampMs.collectAsStateWithLifecycle(initialValue = -1L)

    // Mandatory post-login profile completion screen
    var adminSkippedProfileGate by rememberSaveable(currentUserId) { mutableStateOf(false) }
    var profileCompletedLocally by rememberSaveable(currentUserId) { mutableStateOf(false) }
    val showProfileCompletionGate = !isAnonymousUser &&
        profile != null &&
        !profile.profileCompleted &&
        !profileCompletedLocally &&
        !(isAdmin && adminSkippedProfileGate)

    if (showProfileCompletionGate) {
        LaunchedEffect(statusMessage) {
            val msg = statusMessage
            if (!msg.isNullOrBlank()) {
                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                viewModel.clearStatusMessage()
            }
        }
        CompleteProfileScreen(
            profile = profile,
            fallbackPhotoUrl = firebaseUser.photoUrl?.toString(),
            isAdmin = isAdmin,
            isBusy = isBusy,
            onSubmitProfile = { username, fullName, country, preferredCurrency, deviceModel, deviceSpecs, ramGb, photoUrl ->
                viewModel.completeMandatoryProfile(
                    username = username,
                    fullName = fullName,
                    country = country,
                    preferredCurrency = preferredCurrency,
                    deviceModel = deviceModel,
                    deviceSpecs = deviceSpecs,
                    ramGb = ramGb,
                    photoUrl = photoUrl,
                    onCompleted = {
                        profileCompletedLocally = true
                        LocalNotificationHelper.showNotification(
                            context = context,
                            id = 9001,
                            title = "Bienvenue sur H.A Gaming Pro, @$username !",
                            body = "Ton profil est complet. Tu recevras automatiquement 1 semaine d'abonnement STANDARD VIP offert dans 1 heure !",
                            type = com.example.model.NotificationType.VIP,
                            route = "notifications",
                            soundKey = notifSoundKey
                        )
                    }
                )
            },
            onAdminSkip = { adminSkippedProfileGate = true },
            onSignOut = { signOutUser(credentialManager, scope) }
        )
        return
    }

    // Track user visit once per authenticated session
    LaunchedEffect(currentUserId, isAnonymousUser) {
        if (!isAnonymousUser) {
            viewModel.recordUserVisit()
        }
    }

    // Automatic 1-week STANDARD VIP welcome gift 1 hour after completing profile
    LaunchedEffect(
        profile?.userId,
        profile?.profileCompleted,
        profile?.welcomeVipGranted,
        profile?.welcomeVipEligibleAtMs,
        profile?.vipTier
    ) {
        val p = profile ?: return@LaunchedEffect
        if (isAnonymousUser || !p.profileCompleted || p.welcomeVipGranted || p.welcomeVipEligibleAtMs <= 0L) return@LaunchedEffect
        if (p.resolvedTier() != VipTier.FREE) return@LaunchedEffect
        val waitMs = p.welcomeVipEligibleAtMs - System.currentTimeMillis()
        if (waitMs > 0L) delay(waitMs)
        viewModel.checkAndGrantDelayedWelcomeVip(p)
    }

    // Automatically revoke persisted VIP-only preferences whenever the account has no active VIP subscription
    LaunchedEffect(userProfileState, userTier, appLanguage, notifSoundKey, themeStyle) {
        if (userProfileState !is UiState.Success) return@LaunchedEffect
        val hasVip = userTier != VipTier.FREE
        if (!hasVip) {
            if (appLanguage != AppLanguage.FR) {
                onSelectLanguage(AppLanguage.FR)
            }
            if (!notifSoundKey.equals("SYSTEM", ignoreCase = true)) {
                contextPrefs.setNotifSound("SYSTEM")
            }
        }
        if (!userTier.isAdFree && themeStyle.isVipOnly) {
            onSelectThemeStyle(AppThemeStyle.LIGHT)
        }
    }

    val lastSeenNotifMs by contextPrefs.lastSeenNotificationsMs.collectAsStateWithLifecycle(initialValue = -1L)
    val lastSeenHomeMs by contextPrefs.lastSeenHomeMs.collectAsStateWithLifecycle(initialValue = -1L)
    val lastSeenGamesMs by contextPrefs.lastSeenGamesMs.collectAsStateWithLifecycle(initialValue = -1L)
    val lastSeenForumMs by contextPrefs.lastSeenForumMs.collectAsStateWithLifecycle(initialValue = -1L)
    val lastSeenTutorialsMs by contextPrefs.lastSeenTutorialsMs.collectAsStateWithLifecycle(initialValue = -1L)
    val lastSeenNewsMs by contextPrefs.lastSeenNewsMs.collectAsStateWithLifecycle(initialValue = -1L)
    val lastDailyOpenDate by contextPrefs.lastDailyOpenDate.collectAsStateWithLifecycle(initialValue = "__loading__")
    val adminAdPreviewEnabled by contextPrefs.adminAdPreviewEnabled.collectAsStateWithLifecycle(initialValue = false)
    val onboardingTourSeen by contextPrefs.onboardingTourSeen.collectAsStateWithLifecycle(initialValue = true)
    val quizDailyState by contextPrefs.quizDailyState.collectAsStateWithLifecycle(initialValue = "" to 0)
    var showOnboardingTour by remember { mutableStateOf(false) }
    var notifBannerTick by remember { mutableIntStateOf(0) }
    val notifShortcutLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { notifBannerTick++ }
    val hasNotifPerm = remember(notifBannerTick, context) {
        LocalNotificationHelper.hasNotificationPermission(context)
    }
    LaunchedEffect(onboardingTourSeen, isAnonymousUser) {
        if (!onboardingTourSeen && !isAnonymousUser) {
            showOnboardingTour = true
        }
    }
    val likedGameIds by viewModel.likedGameIds.collectAsStateWithLifecycle()

    val todayKey = remember {
        SimpleDateFormat("yyyy_MM_dd", Locale.US).format(Date())
    }
    val dailyQuizUsedToday = if (quizDailyState.first == todayKey) quizDailyState.second else 0
    val dailyUsage by contextPrefs.observeDailyLimitsUsage(todayKey)
        .collectAsStateWithLifecycle(initialValue = DailyLimitsUsage(dayKey = todayKey))

    LaunchedEffect(todayKey, isAdmin, appConfig.dailyLimitAppMinutes) {
        if (!isAdmin && appConfig.dailyLimitAppMinutes > 0L) {
            while (true) {
                delay(60_000L)
                contextPrefs.incrementDailyLimitCounter(todayKey, "minutes")
            }
        }
    }

    fun checkAndConsumeLimit(limit: Long, used: Int, actionKey: String, label: String): Boolean {
        if (isAdmin || limit <= 0L) return true
        if (used >= limit) {
            android.widget.Toast.makeText(
                context,
                "Limite quotidienne atteinte ($limit $label / jour). Revenez demain !",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            return false
        }
        scope.launch {
            contextPrefs.incrementDailyLimitCounter(todayKey, actionKey)
        }
        return true
    }
    LaunchedEffect(currentUserId, lastDailyOpenDate, appConfig.pointsDailyOpen, isAnonymousUser) {
        if (!isAnonymousUser && lastDailyOpenDate != "__loading__" && lastDailyOpenDate != todayKey && appConfig.pointsDailyOpen > 0L) {
            viewModel.claimDailyOpenPoints(todayKey, appConfig.pointsDailyOpen)
            contextPrefs.markDailyOpenClaimed(todayKey)
        }
    }

    var popupStage by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(popupStage, userTier.isAdFree) {
        when (popupStage) {
            0 -> {
                LocalNotificationHelper.playAiWelcomeSound(context)
                delay(6000L)
                popupStage = if (userTier.isAdFree) 2 else 1
            }
            1 -> {
                if (userTier.isAdFree) {
                    popupStage = 2
                } else {
                    delay(6000L)
                    popupStage = 2
                }
            }
        }
    }

    PushPermissionPromptEffect(
        globalAlertsEnabled = profile?.notificationsEnabled ?: true,
        soundKey = notifSoundKey,
        readyToPrompt = popupStage >= 2
    )

    val allNotifs = (notificationsState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(
        allNotifs,
        profile?.notificationsEnabled,
        lastNotifiedTimestampMs,
        notifNewGames,
        notifAnnouncements,
        notifTutorials,
        notifSoundKey
    ) {
        if (lastNotifiedTimestampMs < 0L) return@LaunchedEffect
        val latestTs = allNotifs.mapNotNull { it.createdAt?.toDate()?.time }.maxOrNull() ?: 0L
        if (lastNotifiedTimestampMs == 0L) {
            val baseline = if (latestTs > 0L) latestTs else System.currentTimeMillis()
            contextPrefs.setLastNotifiedTimestampMs(baseline)
            return@LaunchedEffect
        }
        if (profile?.notificationsEnabled == true) {
            val fresh = allNotifs
                .filter { (it.createdAt?.toDate()?.time ?: 0L) > lastNotifiedTimestampMs }
                .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            fresh.forEach { notif ->
                val nType = notif.resolvedType()
                if (LocalNotificationHelper.shouldShowNotificationType(
                        type = nType,
                        newGamesEnabled = notifNewGames,
                        announcementsEnabled = notifAnnouncements,
                        tutorialsEnabled = notifTutorials
                    )
                ) {
                    LocalNotificationHelper.showNotification(
                        context = context,
                        id = notif.id.hashCode(),
                        title = notif.title,
                        body = notif.body,
                        type = nType,
                        route = notif.targetRoute.ifBlank { null },
                        gameId = if (notif.targetRoute == "game") notif.targetId else null,
                        targetId = notif.targetId.ifBlank { null },
                        externalUrl = notif.targetUrl.ifBlank { null },
                        soundKey = notifSoundKey
                    )
                }
            }
            if (latestTs > lastNotifiedTimestampMs) {
                contextPrefs.setLastNotifiedTimestampMs(latestTs)
            }
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    var selectedCategoryName by remember { mutableStateOf<String?>(null) }
    var activeGameDetail by remember { mutableStateOf<GameItem?>(null) }
    var showAiSheet by remember { mutableStateOf(false) }
    var aiInitialPrompt by remember { mutableStateOf<String?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var initialTutorial by remember { mutableStateOf<TutorialItem?>(null) }
    var showVipSheet by remember { mutableStateOf(false) }
    var showStoreSheet by remember { mutableStateOf(false) }
    var showWheelSheet by remember { mutableStateOf(false) }
    var showAdminDashboard by remember { mutableStateOf(false) }
    var showUpgradeAccountDialog by remember { mutableStateOf(false) }
    val openAiOrVip: (String?) -> Unit = { prompt ->
        if (userTier == VipTier.FREE) {
            android.widget.Toast.makeText(
                context,
                "Assistant IA réservé aux membres VIP (Standard, Premium, Premium Plus Max) !",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
        } else {
            aiInitialPrompt = prompt
            showAiSheet = true
        }
    }
    val tourTargetBounds = remember { mutableStateMapOf<String, Rect>() }
    var tourFocusSettingsRowId by remember { mutableStateOf<String?>(null) }
    var socialBarDismissed by remember { mutableStateOf(false) }
    var showCenterOverlayAd by remember { mutableStateOf(false) }
    var centerOverlayAdShownOnce by rememberSaveable(currentUserId) { mutableStateOf(false) }
    val canShowAds = (!userTier.isAdFree || (isAdmin && adminAdPreviewEnabled)) &&
        AdNetworkManager.hasAnyConfiguredSource(appConfig)
    LaunchedEffect(popupStage, canShowAds, showOnboardingTour, appConfig) {
        if (popupStage >= 2 && canShowAds && !showOnboardingTour && !centerOverlayAdShownOnce &&
            AdNetworkManager.resolveOverlayHtmlCode(appConfig) != null
        ) {
            delay(1800L)
            showCenterOverlayAd = true
            centerOverlayAdShownOnce = true
        }
    }

    val liveGames = (gamesState as? UiState.Success)?.data.orEmpty()
    val liveTutorials = (tutorialsState as? UiState.Success)?.data.orEmpty()
    val liveForumPosts = (forumState as? UiState.Success)?.data.orEmpty()
    val liveNews = (newsState as? UiState.Success)?.data.orEmpty()
    val favoritesList = (favoritesState as? UiState.Success)?.data.orEmpty()

    LaunchedEffect(appLanguage, liveGames, liveNews, liveTutorials, liveForumPosts) {
        if (appLanguage != AppLanguage.FR) {
            val batch = buildList {
                liveGames.take(24).forEach {
                    add(it.title)
                    add(it.shortDescription)
                }
                liveNews.take(12).forEach {
                    add(it.title)
                    add(it.summary)
                }
                liveTutorials.take(12).forEach {
                    add(it.title)
                    add(it.description)
                }
                liveForumPosts.take(12).forEach {
                    add(it.title)
                }
            }
            AppContentTranslator.enqueueBatch(batch, appLanguage)
        }
    }

    val latestNotifTs = remember(allNotifs) { allNotifs.mapNotNull { it.createdAt?.toDate()?.time }.maxOrNull() ?: 0L }
    val latestGameTs = remember(liveGames) { liveGames.mapNotNull { it.createdAt?.toDate()?.time }.maxOrNull() ?: 0L }
    val latestForumTs = remember(liveForumPosts) { liveForumPosts.mapNotNull { it.createdAt?.toDate()?.time }.maxOrNull() ?: 0L }
    val latestTutTs = remember(liveTutorials) { liveTutorials.mapNotNull { it.createdAt?.toDate()?.time }.maxOrNull() ?: 0L }
    val latestNewsTs = remember(liveNews) { liveNews.mapNotNull { it.createdAt?.toDate()?.time }.maxOrNull() ?: 0L }
    val latestHomeTs = maxOf(latestGameTs, latestNewsTs, latestNotifTs)

    val unreadNotifCount = remember(allNotifs, lastSeenNotifMs) {
        if (lastSeenNotifMs < 0L) 0 else allNotifs.count { (it.createdAt?.toDate()?.time ?: 0L) > lastSeenNotifMs }
    }
    val unreadTabBadges = remember(
        currentRoute,
        liveGames, liveForumPosts, liveTutorials, liveNews, allNotifs,
        lastSeenHomeMs, lastSeenGamesMs, lastSeenForumMs, lastSeenTutorialsMs, lastSeenNewsMs
    ) {
        mapOf(
            ROUTE_HOME to if (lastSeenHomeMs < 0L || currentRoute == ROUTE_HOME) 0 else {
                liveGames.count { (it.createdAt?.toDate()?.time ?: 0L) > lastSeenHomeMs } +
                    liveNews.count { (it.createdAt?.toDate()?.time ?: 0L) > lastSeenHomeMs } +
                    allNotifs.count { (it.createdAt?.toDate()?.time ?: 0L) > lastSeenHomeMs }
            },
            ROUTE_GAMES to if (lastSeenGamesMs < 0L || currentRoute == ROUTE_GAMES) 0 else {
                liveGames.count { (it.createdAt?.toDate()?.time ?: 0L) > lastSeenGamesMs }
            },
            ROUTE_FORUM to if (lastSeenForumMs < 0L || currentRoute == ROUTE_FORUM) 0 else {
                liveForumPosts.count { (it.createdAt?.toDate()?.time ?: 0L) > lastSeenForumMs }
            },
            ROUTE_TUTORIALS to if (lastSeenTutorialsMs < 0L || currentRoute == ROUTE_TUTORIALS) 0 else {
                liveTutorials.count { (it.createdAt?.toDate()?.time ?: 0L) > lastSeenTutorialsMs }
            },
            ROUTE_NEWS to if (lastSeenNewsMs < 0L || currentRoute == ROUTE_NEWS) 0 else {
                liveNews.count { (it.createdAt?.toDate()?.time ?: 0L) > lastSeenNewsMs }
            }
        )
    }

    LaunchedEffect(showNotificationsSheet, latestNotifTs) {
        if (showNotificationsSheet) {
            contextPrefs.markNotificationsSeen(latestNotifTs)
        }
    }

    LaunchedEffect(currentRoute, latestHomeTs, latestGameTs, latestForumTs, latestTutTs, latestNewsTs) {
        when (currentRoute) {
            ROUTE_HOME -> contextPrefs.markSectionSeen(ROUTE_HOME, latestHomeTs)
            ROUTE_GAMES -> contextPrefs.markSectionSeen(ROUTE_GAMES, latestGameTs)
            ROUTE_FORUM -> contextPrefs.markSectionSeen(ROUTE_FORUM, latestForumTs)
            ROUTE_TUTORIALS -> contextPrefs.markSectionSeen(ROUTE_TUTORIALS, latestTutTs)
            ROUTE_NEWS -> contextPrefs.markSectionSeen(ROUTE_NEWS, latestNewsTs)
        }
    }

    fun navigateToNotificationSource(
        route: String,
        targetId: String,
        targetUrl: String,
        fallbackType: com.example.model.NotificationType?
    ) {
        val cleanUrl = targetUrl.trim()
        if (cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl))) }
            return
        }
        val cleanRoute = route.trim().lowercase()
        val effectiveRoute = cleanRoute.ifBlank {
            when (fallbackType) {
                com.example.model.NotificationType.NEW_GAME,
                com.example.model.NotificationType.UPDATE -> "games"
                com.example.model.NotificationType.TUTORIAL -> "tutorials"
                com.example.model.NotificationType.NEWS -> "news"
                com.example.model.NotificationType.FORUM_REPLY -> "forum"
                com.example.model.NotificationType.VIP -> "vip"
                else -> "news"
            }
        }
        when (effectiveRoute) {
            "game" -> {
                val matchedGame = liveGames.firstOrNull {
                    it.id == targetId || it.title.equals(targetId, ignoreCase = true)
                }
                if (matchedGame != null) {
                    activeGameDetail = matchedGame
                } else {
                    navController.navigate(ROUTE_GAMES) {
                        popUpTo(ROUTE_HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
            "games", "jeux" -> {
                selectedCategoryName = targetId.takeIf { it.isNotBlank() }
                navController.navigate(ROUTE_GAMES) {
                    popUpTo(ROUTE_HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            "tutorial", "tutorials", "tutoriels", "tutos" -> {
                initialTutorial = liveTutorials.firstOrNull { it.id == targetId }
                navController.navigate(ROUTE_TUTORIALS) {
                    popUpTo(ROUTE_HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            "news", "actualites" -> {
                navController.navigate(ROUTE_NEWS) {
                    popUpTo(ROUTE_HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            "forum" -> {
                navController.navigate(ROUTE_FORUM) {
                    popUpTo(ROUTE_HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            "store", "magasin" -> showStoreSheet = true
            "wheel", "roue" -> showWheelSheet = true
            "vip" -> if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
            "profile", "leaderboard" -> {
                navController.navigate(ROUTE_PROFILE) {
                    popUpTo(ROUTE_HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    LaunchedEffect(currentUserId, profile?.fcmToken) {
        LocalNotificationHelper.fetchAndSyncFcmToken(context) { token ->
            viewModel.syncFcmToken(token, profile?.fcmToken)
        }
    }

    LaunchedEffect(pendingNotificationIntent, liveGames) {
        val extras = pendingNotificationIntent?.extras ?: return@LaunchedEffect
        val route = extras.getString(LocalNotificationHelper.EXTRA_ROUTE)
            ?: extras.getString("route")
        val gameId = extras.getString(LocalNotificationHelper.EXTRA_GAME_ID)
            ?: extras.getString("gameId")
        val externalUrl = extras.getString(LocalNotificationHelper.EXTRA_URL)
            ?: extras.getString("url")
            ?: extras.getString("link")
        val notifType = extras.getString(LocalNotificationHelper.EXTRA_NOTIF_TYPE)
            ?: extras.getString("type")

        val hasPayload = !route.isNullOrBlank() || !gameId.isNullOrBlank() || !externalUrl.isNullOrBlank() || !notifType.isNullOrBlank()
        if (!hasPayload) return@LaunchedEffect

        if (!gameId.isNullOrBlank()) {
            val matchedGame = liveGames.firstOrNull { it.id == gameId || it.title.equals(gameId, ignoreCase = true) }
            if (matchedGame != null) {
                activeGameDetail = matchedGame
            } else if (gamesState is UiState.Loading) {
                return@LaunchedEffect
            }
        }
        if (!externalUrl.isNullOrBlank() && (externalUrl.startsWith("https://") || externalUrl.startsWith("http://"))) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(externalUrl))) }
        }
        val effectiveRoute = route?.lowercase()?.trim() ?: when (notifType?.uppercase()) {
            "NEW_GAME", "UPDATE" -> "games"
            "TUTORIAL" -> "tutorials"
            "NEWS" -> "news"
            "FORUM_REPLY" -> "forum"
            "VIP" -> "vip"
            "ANNOUNCEMENT", "ADMIN_MSG" -> "notifications"
            else -> null
        }
        when (effectiveRoute) {
            "games", "jeux" -> navController.navigate(ROUTE_GAMES) { popUpTo(ROUTE_HOME) { saveState = true }; launchSingleTop = true; restoreState = true }
            "tutorials", "tutoriels", "tutos" -> navController.navigate(ROUTE_TUTORIALS) { popUpTo(ROUTE_HOME) { saveState = true }; launchSingleTop = true; restoreState = true }
            "news", "actualites" -> navController.navigate(ROUTE_NEWS) { popUpTo(ROUTE_HOME) { saveState = true }; launchSingleTop = true; restoreState = true }
            "forum" -> navController.navigate(ROUTE_FORUM) { popUpTo(ROUTE_HOME) { saveState = true }; launchSingleTop = true; restoreState = true }
            "store", "magasin" -> showStoreSheet = true
            "wheel", "roue" -> showWheelSheet = true
            "vip" -> if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
            "notifications", "notifs" -> showNotificationsSheet = true
        }
        onConsumeNotificationIntent()
    }

    val resolvedDetailGame = activeGameDetail?.let { detail ->
        liveGames.firstOrNull { it.id == detail.id } ?: detail
    }

    val activePageKey = when {
        showAdminDashboard && isAdmin -> "auth_admin"
        resolvedDetailGame != null -> "auth_game_${resolvedDetailGame.id}"
        else -> "auth_tab_$currentRoute"
    }
    val activePageTitle = when {
        showAdminDashboard && isAdmin -> "Espace Administrateur"
        resolvedDetailGame != null -> resolvedDetailGame.title
        else -> tabs.firstOrNull { it.route == currentRoute }?.label ?: "H.A Gaming Pro"
    }

    NetworkAwarePageGate(
        pageKey = activePageKey,
        pageTitle = activePageTitle,
        skipInitialLoading = true,
        minLoadMs = 600L
    ) {
    if (showAdminDashboard && isAdmin) {
        val adminUsersState by viewModel.adminUsers.collectAsStateWithLifecycle()
        val adminRolesState by viewModel.adminRoles.collectAsStateWithLifecycle()
        val adminPaymentsState by viewModel.adminAllPayments.collectAsStateWithLifecycle()
        val adminNewsState by viewModel.adminAllNews.collectAsStateWithLifecycle()
        val adminTutorialsState by viewModel.adminAllTutorials.collectAsStateWithLifecycle()
        val adminReportsState by viewModel.adminAllReports.collectAsStateWithLifecycle()
        val adminStoreItemsState by viewModel.adminAllStoreItems.collectAsStateWithLifecycle()
        val adminPromoCodesState by viewModel.adminPromoCodes.collectAsStateWithLifecycle()
        val adminAccountAppealsState by viewModel.adminAccountAppeals.collectAsStateWithLifecycle()
        val leaderboardState by viewModel.leaderboard.collectAsStateWithLifecycle()
        val monthlyWinnersState by viewModel.monthlyWinners.collectAsStateWithLifecycle()
        val deletingGameIds by viewModel.deletingGameIds.collectAsStateWithLifecycle()
        AdminDashboardScreen(
            gamesState = gamesState,
            categoriesState = gameCategoriesState,
            usersState = adminUsersState,
            rolesState = adminRolesState,
            paymentsState = adminPaymentsState,
            newsState = adminNewsState,
            tutorialsState = adminTutorialsState,
            forumState = forumState,
            reportsState = adminReportsState,
            storeItemsState = adminStoreItemsState,
            promoCodesState = adminPromoCodesState,
            leaderboardState = leaderboardState,
            monthlyWinnersState = monthlyWinnersState,
            accountAppealsState = adminAccountAppealsState,
            appConfig = appConfig,
            snackbarHostState = snackbarHostState,
            isBusy = isBusy,
            deletingGameIds = deletingGameIds,
            adminAdPreviewEnabled = adminAdPreviewEnabled,
            onToggleAdminAdPreview = { enabled ->
                scope.launch { contextPrefs.setAdminAdPreviewEnabled(enabled) }
            },
            onBack = { showAdminDashboard = false },
            onSeedCatalog = { viewModel.adminSeedCatalog() },
            onSaveCategory = { existingId, name, iconKey, bannerKey, orderIdx ->
                viewModel.adminSaveCategory(existingId, name, iconKey, bannerKey, orderIdx)
            },
            onDeleteCategory = { viewModel.adminDeleteCategory(it) },
            onRestoreMissingCategories = { viewModel.adminRestoreMissingCategories() },
            onDeleteSeedGames = { viewModel.adminDeleteSeedGames() },
            onDeleteAllGames = { viewModel.adminDeleteAllGames() },
            onVerifyGamesOnServer = { viewModel.verifyGamesOnServer() },
            onSaveGame = { existingId, title, catName, cover, banner, screenshots, shortD, fullD, feats, size, ver, minS, recS, compat, minRam, recRam, minSdk, reqStorage, mode, modeRaw, genre, platformLabel, url, links, archivePass, videoUrl, tut, tier, featured, published ->
                viewModel.adminSaveGame(
                    existingId = existingId,
                    title = title,
                    categoryName = catName,
                    coverImageKey = cover,
                    bannerImageKey = banner,
                    screenshotKeys = screenshots,
                    shortDescription = shortD,
                    fullDescription = fullD,
                    features = feats,
                    fileSize = size,
                    version = ver,
                    minSpecs = minS,
                    recommendedSpecs = recS,
                    compatibility = compat,
                    minRamGb = minRam,
                    recRamGb = recRam,
                    minAndroidSdk = minSdk,
                    requiredStorageGb = reqStorage,
                    playMode = mode,
                    playModeRaw = modeRaw,
                    genre = genre,
                    platformLabel = platformLabel,
                    downloadUrl = url,
                    downloadLinks = links,
                    archivePassword = archivePass,
                    installVideoUrl = videoUrl,
                    installTutorial = tut,
                    requiredTier = tier,
                    featured = featured,
                    published = published
                )
            },
            onDeleteGame = { viewModel.adminDeleteGame(it) },
            onSetGamePublished = { gameId, pub -> viewModel.adminSetGamePublished(gameId, pub) },
            onPublishNews = { t, c, s, body, cover, extUrl, pub ->
                viewModel.adminPublishNews(t, c, s, body, cover, extUrl, pub)
            },
            onSetNewsPublished = { articleId, pub -> viewModel.adminSetNewsPublished(articleId, pub) },
            onDeleteNews = { viewModel.adminDeleteNews(it) },
            onSaveTutorial = { id, t, cat, desc, cont, cover, yt, pub ->
                viewModel.adminSaveTutorial(id, t, cat, desc, cont, cover, yt, pub)
            },
            onDeleteTutorial = { viewModel.adminDeleteTutorial(it) },
            onSendNotification = { t, b, type, target, route, targetId, url ->
                viewModel.adminSendNotification(t, b, type, target, route, targetId, url)
            },
            onConfirmPayment = { viewModel.adminConfirmPayment(it) },
            onRejectPayment = { viewModel.adminRejectPayment(it) },
            onUpdateUserVip = { uid, tier, days -> viewModel.adminUpdateUserVip(uid, tier, days) },
            onAwardMonthlyTop3Vip = { monthKey, top3 -> viewModel.adminAwardMonthlyTop3Vip(monthKey, top3) },
            onSetUserBanned = { uid, banned -> viewModel.adminSetUserBanned(uid, banned) },
            onContactUser = { uid, subject, msg -> viewModel.adminContactUser(uid, subject, msg) },
            onDeleteUser = { target -> viewModel.adminDeleteAndBlockUser(target) },
            onResolveAppeal = { appeal, approve -> viewModel.adminResolveAccountAppeal(appeal, approve) },
            onSetRole = { u, role -> viewModel.adminSetRole(u, role) },
            onRemoveRole = { uid -> viewModel.adminRemoveRole(uid) },
            onUpdateForumStatus = { id, status -> viewModel.adminUpdateForumStatus(id, status) },
            onDeleteForumPost = { viewModel.deleteForumPost(it) },
            onPublishOfficialAnnouncement = { title, content, platformTag, extUrl ->
                viewModel.createForumPost(
                    title = title,
                    content = content,
                    topicType = com.example.model.ForumTopicType.OFFICIAL_ANNOUNCEMENT,
                    platformTag = platformTag,
                    authorTier = userTier,
                    authorVerified = true,
                    externalLink = extUrl
                )
            },
            onReplyForumPost = { postId, replyText ->
                viewModel.addForumComment(postId, replyText, null)
            },
            observePostComments = { postId -> viewModel.observePostComments(postId) },
            onUpdateReportStatus = { id, st -> viewModel.adminUpdateReportStatus(id, st) },
            onSaveStoreItem = { existingId, title, type, dev, desc, ver, size, compat, icon, url, tier, featured, pub ->
                viewModel.adminSaveStoreItem(existingId, title, type, dev, desc, ver, size, compat, icon, url, tier, featured, pub)
            },
            onDeleteStoreItem = { viewModel.adminDeleteStoreItem(it) },
            onSavePromoCode = { rawCode, rewardType, rewardVal, maxUses, active, desc ->
                viewModel.adminSavePromoCode(rawCode, rewardType, rewardVal, maxUses, active, desc)
            },
            onDeletePromoCode = { viewModel.adminDeletePromoCode(it) },
            onSaveAppConfig = { cfg -> viewModel.adminSaveAppConfig(cfg) }
        )
    } else if (resolvedDetailGame != null) {
        val isFav = favoritesList.any { it.gameId == resolvedDetailGame.id }
        val isLiked = likedGameIds.contains(resolvedDetailGame.id)
        GameDetailScreen(
            game = resolvedDetailGame,
            userProfile = profile,
            reviewsFlow = viewModel.observeGameReviews(resolvedDetailGame.id),
            allGames = liveGames,
            isFavorite = isFav,
            isLiked = isLiked,
            appConfig = appConfig,
            isGuest = isAnonymousUser,
            showAds = canShowAds,
            onRequireAuth = { showUpgradeAccountDialog = true },
            onBack = {
                activeGameDetail = null
                if (canShowAds) {
                    context.findHostActivity()?.let { activity ->
                        AdMobRewardedManager.showInterstitialIfReady(activity)
                    }
                }
            },
            onIncrementViews = { game ->
                viewModel.incrementGameViews(game) {
                    contextPrefs.markItemViewedOnce("game_${game.id}")
                }
            },
            onOpenSuggestedGame = { suggested ->
                if (checkAndConsumeLimit(appConfig.dailyLimitVisits, dailyUsage.visits, "visits", "visites")) {
                    activeGameDetail = suggested
                }
            },
            onRecordDownload = { game, chosenUrl ->
                if (checkAndConsumeLimit(appConfig.dailyLimitDownloads, dailyUsage.downloads, "downloads", "téléchargements")) {
                    viewModel.recordDownload(game, chosenUrl)
                }
            },
            onToggleFavorite = { game, fav ->
                if (!fav) {
                    if (checkAndConsumeLimit(appConfig.dailyLimitFavorites, dailyUsage.favorites, "favorites", "favoris")) {
                        viewModel.toggleFavorite(game, fav)
                    }
                } else {
                    viewModel.toggleFavorite(game, fav)
                }
            },
            onToggleLike = { game, liked ->
                if (!liked) {
                    if (checkAndConsumeLimit(appConfig.dailyLimitLikes, dailyUsage.likes, "likes", "likes")) {
                        viewModel.toggleGameLike(game, liked)
                    }
                } else {
                    viewModel.toggleGameLike(game, liked)
                }
            },
            onShareGame = { game ->
                if (checkAndConsumeLimit(appConfig.dailyLimitShares, dailyUsage.shares, "shares", "partages")) {
                    viewModel.recordGameShare(game, todayKey)
                }
            },
            onReportBrokenLink = { game, reason ->
                viewModel.submitReport(ReportType.BROKEN_LINK, game.id, game.title, reason)
            },
            onSubmitReview = { g, rating, comment -> viewModel.submitGameReview(g, rating, comment) },
            onOpenVip = {
                if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
            },
            onAskAi = { prompt -> openAiOrVip(prompt) }
        )
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                floatingActionButton = {
                    Box(
                        modifier = Modifier.onGloballyPositioned { coords ->
                            tourTargetBounds[TourTargets.FAB_AI] = coords.boundsInRoot()
                        }
                    ) {
                        AiAssistantFabWithBubble(
                            showBubble = popupStage == 0,
                            onDismissBubble = { popupStage = if (userTier.isAdFree) 2 else 1 },
                            onClick = {
                                if (popupStage == 0) popupStage = if (userTier.isAdFree) 2 else 1
                                openAiOrVip(null)
                            }
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (showPromoBanner) {
                                FloatingVipPromoBanner(
                                    onOpenVip = { showVipSheet = true },
                                    onDismiss = onDismissPromoBanner
                                )
                            }
                            SponsoredSocialBarOverlay(
                                appConfig = appConfig,
                                visible = canShowAds && !socialBarDismissed,
                                onOpenVip = {
                                    if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
                                },
                                onDismiss = { socialBarDismissed = true }
                            )
                            AdNetworkBannerBar(
                                appConfig = appConfig,
                                visible = canShowAds,
                                onOpenVip = {
                                    if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
                                }
                            )
                            HaBottomNavigationBar(
                                tabs = tabs,
                                currentRoute = currentRoute,
                                badgeCounts = unreadTabBadges,
                                onReportTourTarget = { key, rect -> tourTargetBounds[key] = rect },
                                onSelectTab = { tab ->
                                    navController.navigate(tab.route) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                val badgeCount = unreadTabBadges[tab.route] ?: 0
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(ROUTE_HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (badgeCount > 0) {
                                                    Badge(containerColor = Color(0xFF1D78FF), contentColor = Color.White) {
                                                        Text(if (badgeCount > 99) "99+" else badgeCount.toString(), fontSize = 9.sp)
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    @OptIn(ExperimentalMaterial3Api::class)
                    val pullRefreshState = rememberPullToRefreshState()

                    @OptIn(ExperimentalMaterial3Api::class)
                    PullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = { viewModel.refreshAll() },
                        state = pullRefreshState,
                        indicator = {
                            PullToRefreshDefaults.Indicator(
                                state = pullRefreshState,
                                isRefreshing = isRefreshing,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                color = Color(0xFF1D78FF),
                                modifier = Modifier.align(Alignment.TopCenter)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                        if (!hasNotifPerm && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mandatory_notif_permission_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = tr("Activez les notifications pour ne manquer aucun jeu ou message VIP !"),
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    androidx.compose.material3.Button(
                                        onClick = {
                                            notifShortcutLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                        },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(tr("Activer"), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        val updateAvailableNow = appConfig.updateEnabled && isAppUpdateAvailable(appConfig)
                        var updateDialogDismissedForVersion by rememberSaveable(appConfig.recommendedVersion) {
                            mutableStateOf(false)
                        }
                        var showManualUpdateDialog by remember { mutableStateOf(false) }

                        if (updateAvailableNow && (!updateDialogDismissedForVersion || showManualUpdateDialog)) {
                            InAppUpdateDialog(
                                appConfig = appConfig,
                                onDismiss = {
                                    updateDialogDismissedForVersion = true
                                    showManualUpdateDialog = false
                                }
                            )
                        }

                        if (updateAvailableNow && currentRoute != ROUTE_UPDATE) {
                            Surface(
                                color = VipGold.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("in_app_update_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${tr("Nouvelle version disponible")} : v${appConfig.recommendedVersion}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    androidx.compose.material3.Button(
                                        onClick = { showManualUpdateDialog = true },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(tr("Mettre à jour"), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        ) {
                        val draftIdsSet = appConfig.draftGameIds.toSet()
                        val visibleGamesState = if (draftIdsSet.isEmpty()) {
                            gamesState
                        } else {
                            when (gamesState) {
                                is UiState.Success -> UiState.Success(
                                    (gamesState as UiState.Success<List<GameItem>>).data.filterNot { it.id in draftIdsSet }
                                )
                                else -> gamesState
                            }
                        }

                        composable(ROUTE_HOME) {
                            HomeScreen(
                                userProfileState = userProfileState,
                                gamesState = visibleGamesState,
                                newsState = newsState,
                                tutorialsState = tutorialsState,
                                forumState = forumState,
                                notificationsState = notificationsState,
                                categoriesState = gameCategoriesState,
                                unreadNotificationsCount = unreadNotifCount,
                                onOpenGameDetail = {
                                    if (checkAndConsumeLimit(appConfig.dailyLimitVisits, dailyUsage.visits, "visits", "visites")) {
                                        AdNetworkManager.tryOpenDirectAdRedirect(context, appConfig, canShowAds)
                                        activeGameDetail = it
                                    }
                                },
                                onSelectCategory = { catName ->
                                    selectedCategoryName = catName
                                    navController.navigate(ROUTE_GAMES) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenAiAssistant = { prompt -> openAiOrVip(prompt) },
                                onOpenNotifications = { showNotificationsSheet = true },
                                onOpenVip = { showVipSheet = true },
                                onOpenNewsTab = {
                                    navController.navigate(ROUTE_NEWS) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenTutorials = { tuto ->
                                    initialTutorial = tuto
                                    navController.navigate(ROUTE_TUTORIALS) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenForumTab = {
                                    navController.navigate(ROUTE_FORUM) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenStore = { showStoreSheet = true },
                                onOpenRewardWheel = { showWheelSheet = true },
                                onRetryLoad = { viewModel.refreshAll() }
                            )
                        }

                        composable(ROUTE_GAMES) {
                            GamesScreen(
                                gamesState = visibleGamesState,
                                categoriesState = gameCategoriesState,
                                selectedCategoryName = selectedCategoryName,
                                notificationCount = unreadNotifCount,
                                onSelectCategory = { selectedCategoryName = it },
                                onOpenGameDetail = {
                                    if (checkAndConsumeLimit(appConfig.dailyLimitVisits, dailyUsage.visits, "visits", "visites")) {
                                        AdNetworkManager.tryOpenDirectAdRedirect(context, appConfig, canShowAds)
                                        activeGameDetail = it
                                    }
                                },
                                onOpenNotifications = { showNotificationsSheet = true },
                                onOpenAiRecommendations = {
                                    openAiOrVip("Recommande-moi les meilleurs jeux du catalogue selon mon appareil.")
                                },
                                onRetryLoad = { viewModel.refreshAll() }
                            )
                        }

                        composable(ROUTE_FORUM) {
                            ForumScreen(
                                currentUserId = currentUserId,
                                isAdmin = isAdmin,
                                userTier = userTier,
                                isGuest = isAnonymousUser,
                                onRequireAuth = { showUpgradeAccountDialog = true },
                                gamesCatalog = liveGames,
                                forumState = forumState,
                                likedPostIds = likedPostIds,
                                savedDraft = forumDraft,
                                onSaveDraft = onSaveForumDraft,
                                observeComments = { postId -> viewModel.observePostComments(postId) },
                                onCreatePost = { title, content, topic, platform, relatedGame, extLink, pollQ, pollOpts ->
                                    viewModel.createForumPost(
                                        title = title,
                                        content = content,
                                        topicType = topic,
                                        platformTag = platform,
                                        authorTier = userTier,
                                        authorVerified = isAdmin || userTier == VipTier.PREMIUM_PLUS,
                                        relatedGame = relatedGame,
                                        externalLink = extLink,
                                        pollQuestion = pollQ,
                                        pollOptions = pollOpts
                                    )
                                },
                                onIncrementViews = { postId ->
                                    viewModel.incrementForumPostViews(postId) {
                                        contextPrefs.markItemViewedOnce("forum_$postId")
                                    }
                                },
                                onToggleLike = { viewModel.toggleForumLike(it) },
                                onAddComment = { postId, text, replyTo ->
                                    viewModel.addForumComment(postId, text, replyTo)
                                },
                                onDeletePost = { viewModel.deleteForumPost(it) },
                                onReportPost = { post, reason ->
                                    viewModel.submitReport(ReportType.FORUM_ABUSE, post.id, post.title, reason)
                                },
                                onOpenVip = {
                                    if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
                                },
                                liveChatState = viewModel.liveChatMessages.collectAsStateWithLifecycle().value,
                                onSendLiveChat = { content ->
                                    viewModel.sendLiveChatMessage(
                                        content = content,
                                        authorTier = userTier,
                                        authorVerified = isAdmin || userTier == VipTier.PREMIUM_PLUS
                                    )
                                },
                                onDeleteLiveChat = { messageId ->
                                    viewModel.deleteLiveChatMessage(messageId)
                                }
                            )
                        }

                        composable(ROUTE_TUTORIALS) {
                            TutorialsScreen(
                                tutorialsState = tutorialsState,
                                initialTutorial = initialTutorial,
                                onConsumeInitialTutorial = { initialTutorial = null },
                                onOpenTutorial = { tut ->
                                    if (checkAndConsumeLimit(appConfig.dailyLimitVisits, dailyUsage.visits, "visits", "visites")) {
                                        AdNetworkManager.tryOpenDirectAdRedirect(context, appConfig, canShowAds)
                                        viewModel.incrementTutorialViews(tut) {
                                            contextPrefs.markItemViewedOnce("tutorial_${tut.id}")
                                        }
                                    }
                                }
                            )
                        }

                        composable(ROUTE_NEWS) {
                            NewsScreen(
                                newsState = newsState,
                                notificationsState = notificationsState,
                                unreadNotificationsCount = unreadNotifCount,
                                onOpenNotifications = { showNotificationsSheet = true },
                                onOpenArticle = { art ->
                                    if (checkAndConsumeLimit(appConfig.dailyLimitVisits, dailyUsage.visits, "visits", "visites")) {
                                        AdNetworkManager.tryOpenDirectAdRedirect(context, appConfig, canShowAds)
                                        viewModel.incrementNewsViews(art) {
                                            contextPrefs.markItemViewedOnce("news_${art.id}")
                                        }
                                    }
                                }
                            )
                        }

                        composable(ROUTE_UPDATE) {
                            AppUpdateScreen(appConfig = appConfig)
                        }

                        composable(ROUTE_PROFILE) {
                            val downloadHistoryState by viewModel.downloadHistory.collectAsStateWithLifecycle()
                            val leaderboardState by viewModel.leaderboard.collectAsStateWithLifecycle()
                            val monthlyWinnersState by viewModel.monthlyWinners.collectAsStateWithLifecycle()
                            val storeItemsState by viewModel.storeItems.collectAsStateWithLifecycle()
                            ProfileScreen(
                                currentUserId = currentUserId,
                                firebaseUser = firebaseUser,
                                isAnonymous = isAnonymousUser,
                                userProfileState = userProfileState,
                                favoritesState = favoritesState,
                                downloadHistoryState = downloadHistoryState,
                                leaderboardState = leaderboardState,
                                monthlyWinnersState = monthlyWinnersState,
                                storeItemsState = storeItemsState,
                                gamesCatalog = liveGames,
                                appConfig = appConfig,
                                isAdmin = isAdmin,
                                currentLanguage = appLanguage,
                                onSelectLanguage = onSelectLanguage,
                                currentThemeStyle = themeStyle,
                                onSelectThemeStyle = onSelectThemeStyle,
                                onSaveProfile = { name, device, ram, notifs, photoUrl, prefPlatforms, prefPlayMode, prefPerf ->
                                    viewModel.updateUserProfile(
                                        displayName = name,
                                        deviceModel = device,
                                        ramGb = ram,
                                        notificationsEnabled = notifs,
                                        photoUrl = photoUrl,
                                        preferredPlatforms = prefPlatforms,
                                        preferredPlayMode = prefPlayMode,
                                        performancePreference = prefPerf
                                    )
                                },
                                onToggleFavorite = { game, fav ->
                                    if (isAnonymousUser) {
                                        showUpgradeAccountDialog = true
                                    } else if (!fav) {
                                        if (checkAndConsumeLimit(appConfig.dailyLimitFavorites, dailyUsage.favorites, "favorites", "favoris")) {
                                            viewModel.toggleFavorite(game, fav)
                                        }
                                    } else {
                                        viewModel.toggleFavorite(game, fav)
                                    }
                                },
                                onRemoveFavoriteById = { gameId ->
                                    if (isAnonymousUser) showUpgradeAccountDialog = true
                                    else viewModel.removeFavoriteById(gameId)
                                },
                                onOpenGame = {
                                    if (checkAndConsumeLimit(appConfig.dailyLimitVisits, dailyUsage.visits, "visits", "visites")) {
                                        activeGameDetail = it
                                    }
                                },
                                onOpenVip = {
                                    if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
                                },
                                onOpenStore = { showStoreSheet = true },
                                onOpenRewardWheel = { showWheelSheet = true },
                                onOpenNotificationsInbox = { showNotificationsSheet = true },
                                onSyncFcmToken = { token ->
                                    viewModel.syncFcmToken(token, profile?.fcmToken)
                                },
                                onOpenAdminDashboard = { showAdminDashboard = true },
                                onSubmitSupportIssue = { reason ->
                                    viewModel.submitReport(ReportType.TECHNICAL_ISSUE, "support", "Support technique", reason)
                                },
                                onSubmitAppRating = { stars, reviewText ->
                                    val detail = if (reviewText.isBlank()) "Note attribuée : $stars/5 étoiles" else "$stars/5 étoiles — $reviewText"
                                    viewModel.submitReport(ReportType.APP_RATING, "app_rating", "Note $stars/5", detail)
                                },
                                onShowStatus = { viewModel.showStatus(it) },
                                onRequireAuth = { showUpgradeAccountDialog = true },
                                onAuthLinked = onRefreshAuth,
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                },
                                onReplayOnboarding = {
                                    tourFocusSettingsRowId = null
                                    navController.navigate(ROUTE_HOME) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                    showOnboardingTour = true
                                },
                                dailyQuizUsed = dailyQuizUsedToday,
                                onRecordQuizQuestion = {
                                    scope.launch { contextPrefs.recordDailyQuizQuestion(todayKey) }
                                },
                                tourFocusRowId = tourFocusSettingsRowId,
                                onReportTourTarget = { key, rect -> tourTargetBounds[key] = rect }
                            )
                        }
                    }
                    }
                    }
                }
            }
            VipPromoAutoNotification(
                visible = popupStage == 1 && !userTier.isAdFree,
                onSubscribeVip = {
                    popupStage = 2
                    if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
                },
                onDismiss = { popupStage = 2 },
                modifier = Modifier.align(Alignment.TopCenter)
            )
            if (showOnboardingTour) {
                OnboardingTourOverlay(
                    targetBounds = tourTargetBounds,
                    onNavigateToStep = { route, settingsRowId ->
                        tourFocusSettingsRowId = settingsRowId
                        navController.navigate(route) {
                            popUpTo(ROUTE_HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onFinish = {
                        tourFocusSettingsRowId = null
                        showOnboardingTour = false
                        scope.launch { contextPrefs.setOnboardingTourSeen(true) }
                    }
                )
            }
            if (showCenterOverlayAd && canShowAds) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.58f))
                        .clickable { showCenterOverlayAd = false },
                    contentAlignment = Alignment.Center
                ) {
                    SponsoredCenterOverlayAd(
                        appConfig = appConfig,
                        visible = true,
                        onDismiss = { showCenterOverlayAd = false },
                        onOpenVip = {
                            showCenterOverlayAd = false
                            if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
                        }
                    )
                }
            }
            }
        }
    }
    }

    if (!isAdmin && appConfig.dailyLimitAppMinutes > 0L && dailyUsage.appMinutes >= appConfig.dailyLimitAppMinutes) {
        AlertDialog(
            onDismissRequest = {},
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),
            title = { Text(tr("Limite quotidienne atteinte")) },
            text = {
                Text(
                    tr("Vous avez atteint la durée maximale d'utilisation quotidienne (${appConfig.dailyLimitAppMinutes} min / jour). Revenez demain !")
                )
            },
            confirmButton = {
                Button(onClick = { context.findHostActivity()?.finish() }) {
                    Text(tr("Quitter"))
                }
            }
        )
    }

    if (showAiSheet) {
        AiAssistantSheet(
            userProfile = profile,
            isAdmin = false,
            gamesCatalog = liveGames,
            tutorialsCatalog = liveTutorials,
            initialPrompt = aiInitialPrompt,
            dailyQuestionLimit = if (isAdmin) 0L else appConfig.dailyLimitAiQuestions,
            dailyQuestionsUsed = dailyUsage.aiQuestions,
            onConsumeAiQuestion = {
                checkAndConsumeLimit(
                    appConfig.dailyLimitAiQuestions,
                    dailyUsage.aiQuestions,
                    "ai",
                    "questions à l'Assistant IA"
                )
            },
            onOpenGame = {
                if (checkAndConsumeLimit(appConfig.dailyLimitVisits, dailyUsage.visits, "visits", "visites")) {
                    activeGameDetail = it
                }
            },
            onOpenVip = {
                if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
            },
            onDismiss = {
                showAiSheet = false
                aiInitialPrompt = null
            }
        )
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            notificationsState = notificationsState,
            onOpenNotification = { notif ->
                showNotificationsSheet = false
                navigateToNotificationSource(
                    route = notif.targetRoute,
                    targetId = notif.targetId,
                    targetUrl = notif.targetUrl,
                    fallbackType = notif.resolvedType()
                )
            },
            onDismiss = { showNotificationsSheet = false }
        )
    }

    if (showVipSheet) {
        val userPaymentsState by viewModel.userPayments.collectAsStateWithLifecycle()
        val payments = (userPaymentsState as? UiState.Success)?.data.orEmpty()
        VipSubscriptionSheet(
            currentTier = userTier,
            preferredCurrency = profile?.preferredCurrency,
            appConfig = appConfig,
            paymentHistory = payments,
            onDismiss = { showVipSheet = false },
            onSubmitPaymentOrder = { tier, provider, ref, proofNote ->
                viewModel.submitSubscriptionOrder(tier, provider, ref, proofNote)
            },
            onSubmitPlanOrder = { plan, provider, ref, proofNote ->
                viewModel.submitSubscriptionOrder(
                    tier = plan.resolvedBaseTier(),
                    provider = provider,
                    accountReference = ref,
                    proofNote = proofNote,
                    customAmountFcfa = plan.priceFcfa,
                    customDurationDays = plan.durationDays,
                    customPlanLabel = plan.label
                )
            }
        )
    }

    if (showStoreSheet) {
        val storeItemsState by viewModel.storeItems.collectAsStateWithLifecycle()
        StoreSheet(
            storeState = storeItemsState,
            userProfile = profile,
            appConfig = appConfig,
            isGuest = isAnonymousUser,
            onRequireAuth = { showUpgradeAccountDialog = true },
            onRecordStoreDownload = { item -> viewModel.recordStoreDownload(item) },
            onProposeAddition = { proposal ->
                viewModel.submitReport(ReportType.TECHNICAL_ISSUE, "store", "Suggestion Store", proposal)
            },
            onRedeemPromoCode = { rawCode ->
                viewModel.redeemPromoCode(rawCode).map { outcome ->
                    "${outcome.code} : ${outcome.rewardLabel}"
                }
            },
            onOpenVip = {
                if (isAnonymousUser) showUpgradeAccountDialog = true else showVipSheet = true
            },
            onDismiss = { showStoreSheet = false }
        )
    }

    if (showWheelSheet) {
        val wheelSpinsState by viewModel.wheelSpins.collectAsStateWithLifecycle()
        RewardWheelSheet(
            userProfile = profile,
            wheelSpinsState = wheelSpinsState,
            appConfig = appConfig,
            isGuest = isAnonymousUser,
            onRequireAuth = { showUpgradeAccountDialog = true },
            onSpinWheelVerified = { slice, maxPer24h ->
                viewModel.spinWheelVerified(slice, maxPer24h)
            },
            onRedeemPromoCode = { rawCode ->
                viewModel.redeemPromoCode(rawCode).map { outcome ->
                    "${outcome.code} : ${outcome.rewardLabel}"
                }
            },
            onRewardedAdPointsEarned = { points ->
                viewModel.awardRewardedAdPoints(points)
            },
            onDismiss = { showWheelSheet = false }
        )
    }

    if (showUpgradeAccountDialog) {
        AlertDialog(
            onDismissRequest = { showUpgradeAccountDialog = false },
            title = { Text(tr("Compte membre requis")) },
            text = {
                Text(
                    tr("Vous explorez actuellement en mode invité (Anonyme). Connectez-vous ou créez un compte (Google, X/Twitter, GitHub ou E-mail) pour télécharger, aimer, commenter et accéder aux abonnements VIP.")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUpgradeAccountDialog = false
                        signOutUser(credentialManager, scope)
                    }
                ) {
                    Text(tr("Ouvrir la connexion"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpgradeAccountDialog = false }) {
                    Text(tr("Plus tard"))
                }
            }
        )
    }
}

@Composable
private fun AiAssistantFabWithBubble(
    showBubble: Boolean,
    onDismissBubble: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = showBubble,
            enter = fadeIn() + slideInHorizontally(initialOffsetX = { it / 2 }),
            exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it / 2 })
        ) {
            Box(
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .width(244.dp)
                    .clickable(onClick = onClick)
                    .testTag("ai_welcome_speech_bubble")
            ) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                ) {
                    val strokePx = 2.6.dp.toPx()
                    val tailHeight = 14.dp.toPx()
                    val bodyHeight = (size.height - tailHeight).coerceAtLeast(36f)
                    val corner = 18.dp.toPx()
                    val w = size.width

                    val bubblePath = Path().apply {
                        moveTo(corner, 0f)
                        lineTo(w - corner, 0f)
                        quadraticTo(w, 0f, w, corner)
                        lineTo(w, bodyHeight - corner)
                        quadraticTo(w, bodyHeight, w - corner, bodyHeight)
                        // Sharp comic speech tail pointing bottom-right toward the AI FAB
                        lineTo(w * 0.87f, bodyHeight)
                        lineTo(w * 0.96f, size.height)
                        lineTo(w * 0.77f, bodyHeight)
                        lineTo(corner, bodyHeight)
                        quadraticTo(0f, bodyHeight, 0f, bodyHeight - corner)
                        lineTo(0f, corner)
                        quadraticTo(0f, 0f, corner, 0f)
                        close()
                    }
                    drawPath(path = bubblePath, color = Color.White)
                    drawPath(
                        path = bubblePath,
                        color = Color(0xFF1F2430),
                        style = Stroke(
                            width = strokePx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1D78FF).copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF1D78FF),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = tr("Salut ! Je suis l'IA, comment puis-je t'aider ?"),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 14.sp
                        ),
                        color = Color(0xFF111827),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismissBubble,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fermer la bulle",
                            tint = Color(0xFF374151),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = Color(0xFF1D78FF),
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
            modifier = Modifier.testTag("floating_ai_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Assistant IA"
            )
        }
    }
}

@Composable
private fun VipPromoAutoNotification(
    visible: Boolean,
    onSubscribeVip: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Surface(
            color = Color(0xFF0A1428),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, VipGold.copy(alpha = 0.82f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vip_promo_auto_notification")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(VipGold.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = VipGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Passe VIP Premium H.A Pro"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = VipGold,
                        maxLines = 1
                    )
                    Text(
                        text = tr("Zéro publicité, liens directs & jeux exclusifs dès 500 FCFA !"),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Button(
                    onClick = onSubscribeVip,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VipGold,
                        contentColor = Color(0xFF050912)
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("vip_promo_popup_button")
                ) {
                    Text("VIP", fontWeight = FontWeight.ExtraBold)
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Fermer l'annonce VIP",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PushPermissionPromptEffect(
    globalAlertsEnabled: Boolean,
    soundKey: String = "SYSTEM",
    readyToPrompt: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val themePrefs = remember(context) { ThemePreferences(context.applicationContext) }
    val newGames by themePrefs.notifNewGames.collectAsStateWithLifecycle(initialValue = true)
    val announcements by themePrefs.notifAnnouncements.collectAsStateWithLifecycle(initialValue = true)
    val tutorials by themePrefs.notifTutorials.collectAsStateWithLifecycle(initialValue = true)
    val welcomePushSent by themePrefs.welcomePushSent.collectAsStateWithLifecycle(initialValue = null)
    val welcomeTitle = tr("Bienvenue sur H.A Gaming Pro !")
    val welcomeBody = tr("Ravi de t'accueillir ! Découvre nos jeux multi-plateformes, tutoriels 60 FPS et cadeaux VIP.")

    var hasPushPermission by remember {
        mutableStateOf(LocalNotificationHelper.hasNotificationPermission(context))
    }
    var systemDialogAttempted by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPushPermission = LocalNotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPushPermission = granted || LocalNotificationHelper.hasNotificationPermission(context)
        scope.launch { themePrefs.setNotifPermissionPrompted(true) }
        if (hasPushPermission) {
            LocalNotificationHelper.ensureChannel(context, soundKey)
            LocalNotificationHelper.syncFcmTopics(
                globalEnabled = globalAlertsEnabled,
                newGamesEnabled = newGames,
                announcementsEnabled = announcements,
                tutorialsEnabled = tutorials
            )
        }
    }

    LaunchedEffect(hasPushPermission, globalAlertsEnabled, newGames, announcements, tutorials, soundKey) {
        if (hasPushPermission) {
            LocalNotificationHelper.ensureChannel(context, soundKey)
            LocalNotificationHelper.syncFcmTopics(
                globalEnabled = globalAlertsEnabled,
                newGamesEnabled = newGames,
                announcementsEnabled = announcements,
                tutorialsEnabled = tutorials
            )
        }
    }

    LaunchedEffect(hasPushPermission, welcomePushSent, soundKey) {
        if (hasPushPermission && welcomePushSent == false) {
            LocalNotificationHelper.ensureChannel(context, soundKey)
            LocalNotificationHelper.showNotification(
                context = context,
                id = 9001,
                title = welcomeTitle,
                body = welcomeBody,
                type = com.example.model.NotificationType.ANNOUNCEMENT,
                route = "games",
                soundKey = soundKey
            )
            themePrefs.setWelcomePushSent(true)
        }
    }

    if (readyToPrompt && !hasPushPermission) {
        AlertDialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1D78FF).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = Color(0xFF1D78FF),
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = tr("Notifications Push obligatoires"),
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    tr("Active les notifications push pour recevoir instantanément les nouveaux jeux, annonces officielles, cadeaux VIP et mises à jour de H.A Gaming Pro.")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !systemDialogAttempted) {
                            systemDialogAttempted = true
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            val settingsIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                            runCatching {
                                context.startActivity(settingsIntent)
                            }.onFailure {
                                val fallback = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                                runCatching { context.startActivity(fallback) }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1D78FF),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("mandatory_enable_push_button")
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Activer la"), fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}
