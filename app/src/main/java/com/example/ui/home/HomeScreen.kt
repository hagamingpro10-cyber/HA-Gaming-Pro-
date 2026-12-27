package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.EmulatorOptimizationEngine
import com.example.core.ExtendedDeviceCapabilities
import com.example.core.LocalAppStrings
import com.example.core.YouTubeHelper
import com.example.core.tr
import com.example.core.trDynamic
import com.example.model.AppNotification
import com.example.model.ForumPost
import com.example.model.GameCategory
import com.example.model.GameCategoryItem
import com.example.model.GameItem
import com.example.model.NewsArticle
import com.example.model.TutorialItem
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.ui.components.CategoryPill
import com.example.ui.components.DeviceOptimizerSheet
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GameCoverImage
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.TierBadge
import com.example.ui.theme.VipGold
import com.google.firebase.Timestamp
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    userProfileState: UiState<UserProfile?>,
    gamesState: UiState<List<GameItem>>,
    newsState: UiState<List<NewsArticle>>,
    tutorialsState: UiState<List<TutorialItem>>,
    forumState: UiState<List<ForumPost>>,
    notificationsState: UiState<List<AppNotification>>,
    categoriesState: UiState<List<GameCategoryItem>> = UiState.Success(emptyList()),
    unreadNotificationsCount: Int? = null,
    onOpenGameDetail: (GameItem) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenAiAssistant: (String?) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenNewsTab: () -> Unit,
    onOpenTutorials: (TutorialItem?) -> Unit,
    onOpenForumTab: () -> Unit,
    onOpenStore: () -> Unit = {},
    onOpenRewardWheel: () -> Unit = {},
    onRetryLoad: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val profile = (userProfileState as? UiState.Success)?.data
    val notifCount = unreadNotificationsCount ?: ((notificationsState as? UiState.Success)?.data?.size ?: 0)
    val allGames = (gamesState as? UiState.Success)?.data.orEmpty()
    val customCategoryNames = (categoriesState as? UiState.Success)?.data
        .orEmpty()
        .sortedBy { it.orderIndex }
        .mapNotNull { it.name.takeIf { n -> n.isNotBlank() } }
    val categoryLabels = remember(customCategoryNames) {
        if (customCategoryNames.isNotEmpty()) customCategoryNames else GameCategory.entries.map { it.label }
    }
    val allNews = (newsState as? UiState.Success)?.data.orEmpty()
    val allTutorials = (tutorialsState as? UiState.Success)?.data.orEmpty()
    val allForum = (forumState as? UiState.Success)?.data.orEmpty()

    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var showOptimizerSheet by remember { mutableStateOf(false) }
    var deviceCapabilities by remember { mutableStateOf<ExtendedDeviceCapabilities?>(null) }

    LaunchedEffect(Unit) {
        deviceCapabilities = EmulatorOptimizationEngine.analyzeDevice(context)
    }

    val featuredGames = remember(allGames) {
        allGames.filter { it.featured }.ifEmpty { allGames.take(4) }
    }
    val top10DownloadedGames = remember(allGames) {
        allGames.sortedByDescending { it.downloadCount }.take(10)
    }
    val latestGames = remember(allGames) {
        allGames.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }.take(8)
    }
    val popularGames = remember(allGames) {
        allGames.sortedByDescending { it.downloadCount }.take(8)
    }
    val updatedGames = remember(allGames) {
        allGames.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }.take(8)
    }
    val recommendedGames = remember(allGames, profile) {
        val ram = profile?.ramGb ?: 8L
        allGames.sortedWith(
            compareByDescending<GameItem> { (it.minRamGb ?: 4L) <= ram }
                .thenByDescending { it.ratingAvg }
        ).take(8)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Header: Logo + "HA Gaming Pro" ONLY + Notification Bell
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ha_gaming_icon),
                        contentDescription = "Logo HA Gaming Pro",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "HA Gaming Pro",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (profile != null) {
                        val headerTier = profile.resolvedTier()
                        val compactLabel = when (headerTier) {
                            VipTier.FREE -> "Free"
                            VipTier.STANDARD -> "Standard"
                            VipTier.PREMIUM, VipTier.PREMIUM_PLUS -> "Premium"
                        }
                        TierBadge(tier = headerTier, labelOverride = compactLabel)
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (notifCount > 0) {
                                    Badge { Text(notifCount.coerceAtMost(99).toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = strings.notificationsTitle
                            )
                        }
                    }
                }

                // 2. Wide Horizontal Smart Search Bar
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = strings.searchPlaceholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_smart_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = tr("Effacer"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Intelligent Search Results Overlay when query is active
        if (searchQuery.isNotBlank()) {
            val q = searchQuery.trim()
            val matchedCategories = categoryLabels.filter {
                it.contains(q, ignoreCase = true)
            }
            val matchedGames = allGames.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true) ||
                    it.shortDescription.contains(q, ignoreCase = true)
            }
            val matchedTutorials = allTutorials.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.description.contains(q, ignoreCase = true) ||
                    it.resolvedCategory().label.contains(q, ignoreCase = true)
            }

            if (matchedCategories.isNotEmpty()) {
                item {
                    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.categoriesTitle, style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            matchedCategories.forEach { catLabel ->
                                CategoryPill(label = catLabel, selected = false, onClick = { onSelectCategory(catLabel) })
                            }
                        }
                    }
                }
            }

            if (matchedGames.isNotEmpty()) {
                item {
                    Text(
                        text = "${matchedGames.size} ${tr("jeux trouvés")}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(matchedGames, key = { "search_${it.id}" }) { game ->
                    HomeGameRowCard(
                        game = game,
                        onClick = { onOpenGameDetail(game) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            if (matchedTutorials.isNotEmpty()) {
                item {
                    Text(
                        text = "${matchedTutorials.size} ${tr("tutoriels trouvés")}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(matchedTutorials, key = { "search_tut_${it.id}" }) { tut ->
                    HomeTutorialRowCard(
                        tutorial = tut,
                        onClick = { onOpenTutorials(tut) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            if (matchedCategories.isEmpty() && matchedGames.isEmpty() && matchedTutorials.isEmpty()) {
                item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Search,
                            title = "${tr("Aucun résultat pour")} « $q »",
                            subtitle = tr("Essayez un autre mot-clé ou demandez conseil à H.A Gaming AI."),
                            actionLabel = tr("Demander à l'IA"),
                            onAction = { onOpenAiAssistant("Je cherche : $q") }
                        )
                    }
                }
            }
        } else {
            // 3. Auto-Animated Featured Games Carousel
            item {
                AutoAnimatedFeaturedCarousel(
                    featuredGames = featuredGames,
                    featuredLabel = strings.featuredBannerLabel,
                    onOpenGameDetail = onOpenGameDetail,
                    onExploreFallback = { onSelectCategory(GameCategory.ANDROID.label) },
                    onOpenAiAssistant = onOpenAiAssistant
                )
            }

            // Quick Actions: Roue des Récompenses & Store
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color(0xFF050912),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF1D78FF).copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenRewardWheel)
                            .testTag("home_reward_wheel_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1D78FF).copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Casino, null, tint = Color(0xFF1D78FF), modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(tr("Roue Cadeaux"), style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1)
                                Text(tr("2 tours / 24h"), style = MaterialTheme.typography.labelSmall, color = Color(0xFF60A5FA))
                            }
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenStore)
                            .testTag("home_store_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Storefront, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(tr("Store Apps"), style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(tr("Émulateurs"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            // Real-Device Compatibility & Emulator Optimization Lab Card
            item {
                val caps = deviceCapabilities
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showOptimizerSheet = true }
                        .testTag("home_compatibility_lab_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = tr("Labo Compatibilité & Émulateurs"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subText = if (caps != null) {
                                "${caps.snapshot.ramLabel} • ${caps.gpuFamily} • ${caps.vulkanLevelLabel}"
                            } else {
                                tr("Diagnostic réel : PPSSPP, PS2, Dolphin, Winlator")
                            }
                            Text(
                                text = subText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (caps != null) "${caps.readinessScore}/100" else tr("Tester"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 4B. Top 10 Téléchargements
            item {
                HomeTop10DownloadedSection(
                    gamesState = gamesState,
                    topGames = top10DownloadedGames,
                    onSeeAll = { onSelectCategory(GameCategory.ANDROID.label) },
                    onOpenGameDetail = onOpenGameDetail,
                    onRetryLoad = onRetryLoad
                )
            }

            // 5. Latest Published Games
            item {
                HomeGameCarouselSection(
                    title = strings.latestGames,
                    subtitle = tr("Nouvelles sorties ajoutées au catalogue"),
                    gamesState = gamesState,
                    itemsList = latestGames,
                    onSeeAll = { onSelectCategory(GameCategory.ANDROID.label) },
                    onOpenGameDetail = onOpenGameDetail,
                    onRetryLoad = onRetryLoad
                )
            }

            // 6. Popular Games
            item {
                HomeGameCarouselSection(
                    title = strings.popularGames,
                    subtitle = tr("Sélection favorite des joueurs"),
                    gamesState = gamesState,
                    itemsList = popularGames,
                    onSeeAll = { onSelectCategory(GameCategory.PSP.label) },
                    onOpenGameDetail = onOpenGameDetail,
                    onRetryLoad = onRetryLoad
                )
            }

            // 7. Recently Updated Games
            item {
                HomeGameCarouselSection(
                    title = strings.recentlyUpdated,
                    subtitle = tr("Derniers correctifs et versions optimisées"),
                    gamesState = gamesState,
                    itemsList = updatedGames,
                    onSeeAll = { onSelectCategory(GameCategory.WINLATOR.label) },
                    onOpenGameDetail = onOpenGameDetail,
                    onRetryLoad = onRetryLoad
                )
            }

            // 8. Recommended Games
            item {
                HomeGameCarouselSection(
                    title = strings.recommendedGames,
                    subtitle = tr("Compatibilité optimale selon votre appareil"),
                    gamesState = gamesState,
                    itemsList = recommendedGames,
                    onSeeAll = { onSelectCategory(GameCategory.DOLPHIN.label) },
                    onOpenGameDetail = onOpenGameDetail,
                    onRetryLoad = onRetryLoad
                )
            }

            // 9. Latest Tutorials Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeSectionHeader(
                        title = strings.latestTutorials,
                        subtitle = tr("Guides vidéo & configurations 60 FPS"),
                        actionLabel = tr("Tout voir"),
                        onAction = { onOpenTutorials(null) }
                    )
                    if (allTutorials.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clickable { onOpenTutorials(null) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.School, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                Text(tr("Guides Android, ISO, PPSSPP, PS2 & Winlator"), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(allTutorials.take(6), key = { _, t -> t.id }) { idx, tut ->
                                val bannerKey = YouTubeHelper.resolveVideoBannerKey(tut.youtubeUrl, tut.coverImageKey)
                                Card(
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                    modifier = Modifier
                                        .width(245.dp)
                                        .clickable { onOpenTutorials(tut) }
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(126.dp)
                                        ) {
                                            GameCoverImage(
                                                imageKey = bannerKey,
                                                contentDescription = tut.title,
                                                fallbackImageKey = tut.coverImageKey,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            if (!tut.youtubeUrl.isNullOrBlank()) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFF050912).copy(alpha = 0.78f))
                                                        .align(Alignment.Center),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                                }
                                            }
                                        }
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = tr(tut.resolvedCategory().label),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Visibility,
                                                        contentDescription = tr("Vues"),
                                                        tint = Color(0xFF60A5FA),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(Modifier.width(3.dp))
                                                    Text(
                                                        text = tut.viewsCount.toString(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF60A5FA)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = trDynamic(tut.title),
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 2,
                                                minLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = trDynamic(tut.description),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 10. Gaming News + Quick Forum Access
            item {
                val latestNews = allNews.firstOrNull()
                val latestPost = allForum.firstOrNull()

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeSectionHeader(
                        title = tr("Actualités & Communauté"),
                        subtitle = tr("Annonces officielles et entraide du forum")
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenNewsTab)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Newspaper, null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.gamingNews.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (latestNews != null) trDynamic(latestNews.title) else tr("Découvrir toutes les actualités gaming"),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenForumTab)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Forum, null, tint = MaterialTheme.colorScheme.secondary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.quickForumAccess.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = if (latestPost != null) trDynamic(latestPost.title) else tr("Rejoindre les discussions de la communauté"),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 11. VIP Banner Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeSectionHeader(
                        title = tr("Espace VIP Premium"),
                        subtitle = tr("Liens directs haute vitesse & zéro publicité"),
                        isGoldAccent = true
                    )
                Card(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = onOpenVip)
                        .testTag("home_vip_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_vip_banner),
                            contentDescription = "Abonnements VIP HA Gaming Pro",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF050912).copy(alpha = 0.74f))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.WorkspacePremium, null, tint = VipGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("ABONNEMENTS VIP"), style = MaterialTheme.typography.labelLarge, color = VipGold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(tr("Dès 500 FCFA / semaine"), style = MaterialTheme.typography.titleLarge, color = Color.White)
                                Text(
                                    "Mobile Money, Wave, Cartes, PayPal, Virement",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            Surface(color = VipGold, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = tr("Voir"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF050912),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }

    if (showOptimizerSheet) {
        DeviceOptimizerSheet(
            onDismiss = { showOptimizerSheet = false }
        )
    }
}

@Composable
private fun AutoAnimatedFeaturedCarousel(
    featuredGames: List<GameItem>,
    featuredLabel: String,
    onOpenGameDetail: (GameItem) -> Unit,
    onExploreFallback: () -> Unit,
    onOpenAiAssistant: (String?) -> Unit
) {
    val pageCount = featuredGames.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    LaunchedEffect(pageCount) {
        if (pageCount > 1) {
            while (true) {
                delay(4000L)
                val nextPage = (pagerState.currentPage + 1) % pageCount
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_featured_carousel")
        ) { page ->
            val game = featuredGames.getOrNull(page)
            val heroKey = game?.coverImageKey?.takeIf { it.isNotBlank() }
                ?: game?.bannerImageKey?.takeIf { it.isNotBlank() }
                ?: "img_hero_gaming"

            Card(
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(194.dp)
                    .clickable {
                        if (game != null) onOpenGameDetail(game) else onExploreFallback()
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    GameCoverImage(
                        imageKey = heroKey,
                        contentDescription = game?.title ?: featuredLabel,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF050912).copy(alpha = 0.14f),
                                        Color(0xFF050912).copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = featuredLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        if (game != null) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.50f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = game.category,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Text(
                            text = if (game != null) trDynamic(game.title) else tr("Plateformes Multi-Jeux"),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        if (game != null) onOpenGameDetail(game) else onExploreFallback()
                                    }
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (game != null) tr("Découvrir") else tr("Explorer"),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        onOpenAiAssistant("Recommande-moi les meilleurs jeux compatibles avec mon téléphone.")
                                    }
                            ) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.50f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            tr("IA Pro"),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (pageCount > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pageCount) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    isGoldAccent: Boolean = false,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .height(if (subtitle != null) 34.dp else 24.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            colors = if (isGoldAccent) {
                                listOf(VipGold, Color(0xFFF59E0B))
                            } else {
                                listOf(Color(0xFF1D78FF), VipGold)
                            }
                        )
                    )
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.3).sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (isGoldAccent) VipGold.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = VipGold
                )
            }
        }
    }
}

@Composable
private fun HomeTop10DownloadedSection(
    gamesState: UiState<List<GameItem>>,
    topGames: List<GameItem>,
    onSeeAll: () -> Unit,
    onOpenGameDetail: (GameItem) -> Unit,
    onRetryLoad: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HomeSectionHeader(
            title = tr("Top 10 Téléchargements"),
            subtitle = tr("Les jeux les plus téléchargés de H.A Gaming Pro"),
            actionLabel = tr("Tout voir"),
            isGoldAccent = true,
            onAction = onSeeAll
        )
        when (gamesState) {
            is UiState.Loading -> LoadingStateBox(onRetry = onRetryLoad)
            is UiState.Error -> Box(Modifier.padding(horizontal = 16.dp)) { ErrorStateCard(trDynamic(gamesState.message)) }
            is UiState.Success -> {
                if (topGames.isEmpty()) {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateCard(
                            title = tr("Classement en préparation"),
                            subtitle = tr("Les 10 jeux les plus téléchargés apparaîtront ici.")
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.testTag("home_top10_downloads_row")
                    ) {
                        itemsIndexed(topGames, key = { _, it -> "top10_${it.id}" }) { index, game ->
                            TopDownloadedGameCard(
                                rank = index + 1,
                                game = game,
                                onClick = { onOpenGameDetail(game) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopDownloadedGameCard(
    rank: Int,
    game: GameItem,
    onClick: () -> Unit
) {
    val rankBg = when (rank) {
        1 -> VipGold
        2 -> Color(0xFFE2E8F0)
        3 -> Color(0xFFD97706)
        else -> Color(0xFF1D78FF)
    }
    val rankFg = if (rank <= 3) Color(0xFF050912) else Color.White

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(
            width = if (rank <= 3) 1.25.dp else 0.75.dp,
            color = if (rank <= 3) rankBg.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .width(205.dp)
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
            ) {
                GameCoverImage(
                    imageKey = game.coverImageKey,
                    contentDescription = game.title,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = rankBg,
                    shape = RoundedCornerShape(50),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (rank <= 3) {
                            Icon(Icons.Rounded.TrendingUp, null, tint = rankFg, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = rankFg
                        )
                    }
                }
                TierBadge(
                    tier = game.resolvedRequiredTier(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                )
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = trDynamic(game.title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Download,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${game.downloadCount} DL",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF60A5FA)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Visibility,
                                contentDescription = tr("Vues"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = game.viewsCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, null, tint = VipGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(String.format("%.1f", game.ratingAvg), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeGameCarouselSection(
    title: String,
    subtitle: String? = null,
    gamesState: UiState<List<GameItem>>,
    itemsList: List<GameItem>,
    onSeeAll: () -> Unit,
    onOpenGameDetail: (GameItem) -> Unit,
    onRetryLoad: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HomeSectionHeader(
            title = title,
            subtitle = subtitle,
            actionLabel = tr("Tout voir"),
            onAction = onSeeAll
        )

        when (gamesState) {
            is UiState.Loading -> LoadingStateBox(onRetry = onRetryLoad)
            is UiState.Error -> Box(Modifier.padding(horizontal = 16.dp)) { ErrorStateCard(trDynamic(gamesState.message)) }
            is UiState.Success -> {
                if (itemsList.isEmpty()) {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateCard(
                            title = tr("Catalogue en préparation"),
                            subtitle = tr("Les jeux multi-plateformes apparaîtront ici dès leur publication.")
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(itemsList, key = { _, it -> "${title}_${it.id}" }) { _, game ->
                            FeaturedGameCard(
                                game = game,
                                onClick = { onOpenGameDetail(game) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedGameCard(
    game: GameItem,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .width(205.dp)
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
            ) {
                GameCoverImage(
                    imageKey = game.coverImageKey,
                    contentDescription = game.title,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFF050912).copy(alpha = 0.82f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = game.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                TierBadge(
                    tier = game.resolvedRequiredTier(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                )
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = trDynamic(game.title),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = game.fileSize,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Visibility,
                                contentDescription = tr("Vues"),
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = game.viewsCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, null, tint = VipGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(String.format("%.1f", game.ratingAvg), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeGameRowCard(
    game: GameItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GameCoverImage(
                imageKey = game.coverImageKey,
                contentDescription = game.title,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(trDynamic(game.title), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${game.category} • ${game.fileSize}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TierBadge(tier = game.resolvedRequiredTier())
        }
    }
}

@Composable
private fun HomeTutorialRowCard(
    tutorial: TutorialItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.School, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(trDynamic(tutorial.title), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(tr(tutorial.resolvedCategory().label), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
