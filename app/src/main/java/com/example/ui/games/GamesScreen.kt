package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.EmulatorOptimizationEngine
import com.example.core.ExtendedDeviceCapabilities
import com.example.core.LocalAppStrings
import com.example.core.tr
import com.example.core.trCategoryTitle
import com.example.core.trDynamic
import com.example.core.trGameCount
import com.example.core.trGameCountAvailable
import com.example.data.SeedCatalog
import com.example.model.GameCategory
import com.example.model.GameCategoryItem
import com.example.model.GameItem
import com.example.model.UiState
import com.example.ui.components.CategoryPill
import com.example.ui.components.DeviceOptimizerSheet
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GameCoverImage
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.TierBadge
import com.example.ui.theme.VipGold

@Composable
fun GamesScreen(
    gamesState: UiState<List<GameItem>>,
    categoriesState: UiState<List<GameCategoryItem>> = UiState.Success(emptyList()),
    selectedCategoryName: String?,
    notificationCount: Int = 0,
    onSelectCategory: (String?) -> Unit,
    onOpenGameDetail: (GameItem) -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenAiRecommendations: () -> Unit = {},
    onRetryLoad: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var showOptimizerSheet by remember { mutableStateOf(false) }
    var deviceCapabilities by remember { mutableStateOf<ExtendedDeviceCapabilities?>(null) }

    LaunchedEffect(Unit) {
        deviceCapabilities = EmulatorOptimizationEngine.analyzeDevice(context)
    }

    BackHandler(enabled = selectedCategoryName != null || searchQuery.isNotBlank()) {
        searchQuery = ""
        onSelectCategory(null)
    }

    val allGames = (gamesState as? UiState.Success)?.data.orEmpty()
    val rawCategories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val mergedCategories = remember(rawCategories, allGames) {
        val base = if (rawCategories.isNotEmpty()) {
            rawCategories.sortedBy { it.orderIndex }
        } else {
            SeedCatalog.previewCategoriesForGuest()
        }
        val knownNames = base.map { it.name.lowercase() }.toMutableSet()
        val requiredDefaults = mutableListOf<GameCategoryItem>()
        if (knownNames.none { it.contains("gamehub") }) {
            knownNames.add("gamehub")
            requiredDefaults.add(
                GameCategoryItem(
                    id = "cat_gamehub",
                    name = GameCategory.GAMEHUB.label,
                    iconImageKey = "img_cat_gamehub",
                    bannerImageKey = "img_cat_gamehub_banner",
                    orderIndex = (base.size + requiredDefaults.size).toLong()
                )
            )
        }
        if (knownNames.none { it == "pc" || it == "jeux de pc" || it.contains("windows") }) {
            knownNames.add("pc")
            requiredDefaults.add(
                GameCategoryItem(
                    id = "cat_pc",
                    name = GameCategory.PC.label,
                    iconImageKey = "img_cat_pc",
                    bannerImageKey = "img_cat_pc_banner",
                    orderIndex = (base.size + requiredDefaults.size).toLong()
                )
            )
        }
        val extras = allGames
            .map { it.category.trim() }
            .filter { it.isNotBlank() && knownNames.add(it.lowercase()) }
            .mapIndexed { idx, name ->
                GameCategoryItem(
                    id = "auto_${name.lowercase().replace(" ", "_")}",
                    name = name,
                    iconImageKey = SeedCatalog.defaultIconKeyForCategory(name),
                    bannerImageKey = SeedCatalog.defaultBannerKeyForCategory(name),
                    orderIndex = (base.size + requiredDefaults.size + idx).toLong()
                )
            }
        base + requiredDefaults + extras
    }

    val countsByCategory = remember(allGames, mergedCategories) {
        mergedCategories.associate { cat ->
            cat.name to allGames.count { it.category.equals(cat.name, ignoreCase = true) }
        }
    }

    val visibleCategories = remember(mergedCategories) {
        mergedCategories
    }

    val activeCategoryItem = remember(mergedCategories, selectedCategoryName) {
        selectedCategoryName?.let { sel ->
            mergedCategories.firstOrNull { it.name.equals(sel, ignoreCase = true) }
                ?: GameCategoryItem(id = sel, name = sel)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar: "HA Gaming Pro" + Search + Notification bell
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "HA Gaming Pro",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = if (selectedCategoryName == null) strings.searchCategoryPlaceholder else tr("Rechercher un jeu..."),
                                style = MaterialTheme.typography.bodySmall,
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
                                fontSize = 13.sp
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("games_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = tr("Effacer"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("games_notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (notificationCount > 0) {
                                Badge(containerColor = Color(0xFF1D78FF)) {
                                    Text(
                                        text = notificationCount.coerceAtMost(99).toString(),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = strings.notificationsTitle,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        val matchingCategories = remember(searchQuery, visibleCategories) {
            val q = searchQuery.trim()
            if (q.isEmpty()) visibleCategories
            else visibleCategories.filter { it.name.contains(q, ignoreCase = true) }
        }

        // Categories-Only Landing when no category is entered
        if (selectedCategoryName == null && (searchQuery.isBlank() || matchingCategories.isNotEmpty())) {
            val caps = deviceCapabilities
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showOptimizerSheet = true }
                    .testTag("games_optimizer_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (caps != null) {
                                "${tr("Mon appareil")} : ${caps.snapshot.ramLabel} • ${caps.gpuFamily}"
                            } else {
                                tr("Optimiseur d'émulateurs")
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tr("Voir les réglages recommandés pour votre téléphone"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (caps != null) "${caps.readinessScore}/100" else tr("Ouvrir"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("games_sections_grid")
            ) {
                items(matchingCategories, key = { it.id.ifBlank { it.name } }) { categoryItem ->
                    val count = countsByCategory[categoryItem.name] ?: 0
                    PlatformCategoryCard(
                        categoryItem = categoryItem,
                        gameCount = count,
                        onClick = { onSelectCategory(categoryItem.name) }
                    )
                }
            }
        } else {
            // Inside a selected category (or direct game search)
            if (activeCategoryItem != null) {
                val activeDefaultBanner = SeedCatalog.defaultBannerKeyForCategory(activeCategoryItem.name)
                val activeBannerKey = when {
                    activeCategoryItem.bannerImageKey.isBlank() ||
                        activeCategoryItem.bannerImageKey in setOf(
                            "img_cat_mobile_banner",
                            "img_cat_ps_banner",
                            "img_hero_gaming",
                            "img_cat_gamehub",
                            "img_cat_pc",
                            "img_cat_dolphin"
                        ) -> activeDefaultBanner
                    else -> activeCategoryItem.bannerImageKey
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .height(104.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                ) {
                    GameCoverImage(
                        imageKey = activeBannerKey,
                        contentDescription = activeCategoryItem.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF050811).copy(alpha = 0.90f),
                                        Color(0xFF050811).copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = trCategoryTitle(activeCategoryItem.name),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            val count = countsByCategory[activeCategoryItem.name] ?: 0
                            Text(
                                text = trGameCountAvailable(count),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onSelectCategory(null)
                            searchQuery = ""
                        }
                        .testTag("games_back_to_categories_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = tr("Retour aux catégories"),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("Catégories"), style = MaterialTheme.typography.labelMedium)
                    }
                }
                visibleCategories.forEach { catItem ->
                    CategoryPill(
                        label = tr(catItem.name),
                        selected = selectedCategoryName.equals(catItem.name, ignoreCase = true),
                        onClick = { onSelectCategory(catItem.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            when (gamesState) {
                is UiState.Loading -> LoadingStateBox(onRetry = onRetryLoad)
                is UiState.Error -> Box(Modifier.padding(16.dp)) {
                    ErrorStateCard(trDynamic(gamesState.message))
                }
                is UiState.Success -> {
                    val filtered = remember(gamesState.data, selectedCategoryName, searchQuery) {
                        gamesState.data.filter { game ->
                            val matchesCategory = selectedCategoryName == null ||
                                game.category.equals(selectedCategoryName, ignoreCase = true)
                            val q = searchQuery.trim()
                            val matchesQuery = q.isEmpty() ||
                                game.title.contains(q, ignoreCase = true) ||
                                game.shortDescription.contains(q, ignoreCase = true) ||
                                game.category.contains(q, ignoreCase = true)
                            matchesCategory && matchesQuery
                        }
                    }

                    if (filtered.isEmpty()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EmptyStateCard(
                                icon = Icons.Rounded.SportsEsports,
                                title = tr("Aucun jeu dans cette catégorie"),
                                subtitle = tr("Revenez aux catégories ou demandez une recommandation à l'Assistant IA."),
                                actionLabel = tr("Retour aux catégories"),
                                onAction = {
                                    onSelectCategory(null)
                                    searchQuery = ""
                                }
                            )
                            Surface(
                                color = Color(0xFF071A17),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenAiRecommendations)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFF34D399))
                                    Text(
                                        text = tr("Demander un jeu à l'Assistant IA"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 112.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("games_grid")
                        ) {
                            items(filtered, key = { it.id }) { game ->
                                GameGridCard(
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

    if (showOptimizerSheet) {
        val initialPreset = remember(selectedCategoryName) {
            when {
                selectedCategoryName.equals("PSP", ignoreCase = true) -> "ppsspp"
                selectedCategoryName.equals("PS2", ignoreCase = true) -> "nethersx2"
                selectedCategoryName.equals("Dolphin", ignoreCase = true) -> "dolphin"
                selectedCategoryName.equals("PS Vita", ignoreCase = true) -> "vita3k"
                selectedCategoryName.equals("Winlator", ignoreCase = true) -> "winlator"
                selectedCategoryName.equals("Android", ignoreCase = true) -> "android_native"
                else -> "ppsspp"
            }
        }
        DeviceOptimizerSheet(
            onDismiss = { showOptimizerSheet = false },
            initialPresetId = initialPreset
        )
    }
}

private fun formatCategoryCardTitle(name: String): String {
    val clean = name.trim()
    return when {
        clean.startsWith("Jeux", ignoreCase = true) -> clean
        clean.equals("Mobile", ignoreCase = true) -> "Jeux Mobile"
        else -> "Jeux de $clean"
    }
}

@Composable
private fun PlatformCategoryCard(
    categoryItem: GameCategoryItem,
    gameCount: Int,
    onClick: () -> Unit
) {
    val cleanName = categoryItem.name.trim().lowercase()
    val builtIn = remember(cleanName) {
        GameCategory.entries.firstOrNull {
            it.label.equals(cleanName, ignoreCase = true) ||
                it.name.equals(cleanName, ignoreCase = true)
        } ?: when {
            cleanName.contains("vita") -> GameCategory.PS_VITA
            cleanName.contains("psp") -> GameCategory.PSP
            cleanName.contains("ps3") -> GameCategory.PS3
            cleanName.contains("ps2") -> GameCategory.PS2
            cleanName.contains("switch") || cleanName.contains("nintendo") -> GameCategory.NINTENDO
            cleanName.contains("dolphin") || cleanName.contains("wii") || cleanName.contains("gamecube") -> GameCategory.DOLPHIN
            cleanName.contains("winlator") -> GameCategory.WINLATOR
            cleanName.contains("gamehub") -> GameCategory.GAMEHUB
            cleanName.contains("ios") || cleanName.contains("iphone") -> GameCategory.IOS
            cleanName.contains("mobile") || cleanName.contains("android") -> GameCategory.ANDROID
            cleanName.contains("pc") || cleanName.contains("windows") -> GameCategory.PC
            else -> null
        }
    }

    val bundledLogoKey = remember(cleanName) {
        SeedCatalog.defaultIconKeyForCategory(cleanName)
    }

    val badgeGradient = when {
        cleanName.contains("xbox") -> Brush.linearGradient(listOf(Color(0xFF107C10), Color(0xFF0A4F0A)))
        builtIn == GameCategory.GAMEHUB || cleanName.contains("gamehub") -> Brush.linearGradient(listOf(Color(0xFF0A101E), Color(0xFF05080F)))
        builtIn == GameCategory.ANDROID -> Brush.linearGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0)))
        builtIn == GameCategory.IOS -> Brush.linearGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0)))
        builtIn == GameCategory.PSP -> Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF1E293B)))
        builtIn == GameCategory.PS_VITA -> Brush.linearGradient(listOf(Color(0xFF0052CC), Color(0xFF002B75)))
        builtIn == GameCategory.PS2 -> Brush.linearGradient(listOf(Color(0xFF04060A), Color(0xFF111827)))
        builtIn == GameCategory.PS3 -> Brush.linearGradient(listOf(Color(0xFF0041A3), Color(0xFF002366)))
        builtIn == GameCategory.PC -> Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0F172A)))
        builtIn == GameCategory.NINTENDO -> Brush.linearGradient(listOf(Color(0xFFE60012), Color(0xFFC2000E)))
        builtIn == GameCategory.DOLPHIN -> Brush.linearGradient(listOf(Color.White, Color.White))
        builtIn == GameCategory.WINLATOR -> Brush.linearGradient(listOf(Color.White, Color.White))
        else -> Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF0F172A)))
    }

    val effectiveIconKey = when {
        bundledLogoKey.isNotBlank() -> bundledLogoKey
        else -> categoryItem.iconImageKey
    }
    val iconScale = when (effectiveIconKey) {
        "img_cat_pc" -> 1.28f
        "img_cat_gamehub" -> 1.06f
        else -> 1f
    }

    val defaultBannerKey = remember(categoryItem.name) {
        SeedCatalog.defaultBannerKeyForCategory(categoryItem.name)
    }
    val effectiveBannerKey = when {
        categoryItem.bannerImageKey.isBlank() ||
            categoryItem.bannerImageKey in setOf(
                "img_cat_mobile_banner",
                "img_cat_ps_banner",
                "img_hero_gaming",
                "img_cat_gamehub",
                "img_cat_pc",
                "img_cat_dolphin"
            ) -> defaultBannerKey
        else -> categoryItem.bannerImageKey
    }

    Surface(
        color = Color(0xFF060B14),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.18f)
        ),
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("platform_card_${categoryItem.name.lowercase().replace(" ", "_")}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GameCoverImage(
                imageKey = effectiveBannerKey,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.68f),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF050A14).copy(alpha = 0.22f),
                                Color(0xFF050A14).copy(alpha = 0.62f),
                                Color(0xFF050A14).copy(alpha = 0.90f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(badgeGradient)
                        .border(1.2.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (effectiveIconKey.isNotBlank()) {
                        GameCoverImage(
                            imageKey = effectiveIconKey,
                            contentDescription = categoryItem.name,
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(iconScale),
                            contentScale = ContentScale.Crop
                        )
                    } else if (builtIn != null || cleanName.contains("xbox") || cleanName.contains("gamehub")) {
                        PlatformSectionLogo(
                            category = builtIn,
                            rawName = cleanName,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = categoryItem.name,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = categoryItem.name.take(6).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = trCategoryTitle(categoryItem.name),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        lineHeight = 17.sp
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    color = Color.Black.copy(alpha = 0.36f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    Text(
                        text = trGameCount(gameCount),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFBFDBFE),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlatformSectionLogo(
    category: GameCategory?,
    rawName: String,
    modifier: Modifier = Modifier
) {
    when {
        category == GameCategory.PSP -> {
            PlatformSectionArtwork(
                category = GameCategory.PSP,
                modifier = modifier.padding(10.dp)
            )
        }
        category == GameCategory.PS_VITA -> {
            Column(
                modifier = modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                PlatformSectionArtwork(
                    category = GameCategory.PS_VITA,
                    modifier = Modifier.size(width = 48.dp, height = 32.dp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "PS VITA",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
        category == GameCategory.PS3 -> {
            Column(
                modifier = modifier.padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "PS3",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "PlayStation 3",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1
                )
            }
        }
        category == GameCategory.PS2 -> {
            Column(
                modifier = modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                PlatformSectionArtwork(
                    category = GameCategory.PS2,
                    modifier = Modifier.size(width = 46.dp, height = 36.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "PlayStation 2",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
        category == GameCategory.NINTENDO -> {
            Column(
                modifier = modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                PlatformSectionArtwork(
                    category = GameCategory.NINTENDO,
                    modifier = Modifier.size(width = 38.dp, height = 34.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "NINTENDO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = "SWITCH",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
        category == GameCategory.ANDROID || category == GameCategory.IOS -> {
            Box(modifier = modifier.padding(6.dp), contentAlignment = Alignment.Center) {
                PlatformSectionArtwork(
                    category = category,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = if (category == GameCategory.IOS) "iOS" else if (rawName.contains("mobile")) "MOBILE" else "ANDROID",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color(0xFF0F172A),
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
        else -> {
            val label = when {
                rawName.contains("xbox") -> "XBOX"
                rawName.contains("gamehub") -> "GAMEHUB"
                category == GameCategory.PC -> "PC"
                category == GameCategory.DOLPHIN -> "DOLPHIN"
                category == GameCategory.WINLATOR -> "WINLATOR"
                else -> rawName.take(8).uppercase()
            }
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                if (category != null) {
                    PlatformSectionArtwork(
                        category = category,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = label,
                        tint = Color.White,
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .size(30.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun PlatformSectionArtwork(
    category: GameCategory,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (category) {
            GameCategory.ANDROID, GameCategory.IOS -> {
                val phoneW = w * 0.34f
                val phoneH = h * 0.66f
                // Left smartphone (Android)
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(cx - phoneW - 3f, cy - phoneH / 2f - 4f),
                    size = Size(phoneW, phoneH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = Color(0xFFF1F5F9),
                    topLeft = Offset(cx - phoneW, cy - phoneH / 2f),
                    size = Size(phoneW - 6f, phoneH - 8f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                // Android robot green head inside left phone
                val ax = cx - phoneW * 0.5f - 3f
                val ay = cy - 4f
                val ar = phoneW * 0.25f
                drawArc(
                    color = Color(0xFF22C55E),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(ax - ar, ay - ar * 0.6f),
                    size = Size(ar * 2f, ar * 1.8f)
                )
                // Right smartphone (iOS / Apple dark card)
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(cx + 3f, cy - phoneH / 2f - 4f),
                    size = Size(phoneW, phoneH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    topLeft = Offset(cx + 6f, cy - phoneH / 2f),
                    size = Size(phoneW - 6f, phoneH - 8f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                // Minimal Apple-like dark emblem inside right phone
                val ix = cx + 3f + phoneW * 0.5f
                drawCircle(color = Color(0xFF0F172A), radius = phoneW * 0.19f, center = Offset(ix, cy - 2f))
                drawCircle(color = Color(0xFFE2E8F0), radius = phoneW * 0.08f, center = Offset(ix + phoneW * 0.16f, cy - 3f))
            }

            GameCategory.PSP -> {
                // Iconic 4-way beveled silver-ice-blue diamond D-pad (matches card 1 in reference)
                val gap = minOf(w, h) * 0.08f
                val armLen = minOf(w, h) * 0.42f
                val armHalf = minOf(w, h) * 0.19f

                // Top arrow
                val top = Path().apply {
                    moveTo(cx, cy - gap)
                    lineTo(cx - armHalf, cy - armLen * 0.58f)
                    lineTo(cx - armHalf * 0.72f, cy - armLen)
                    lineTo(cx + armHalf * 0.72f, cy - armLen)
                    lineTo(cx + armHalf, cy - armLen * 0.58f)
                    close()
                }
                // Bottom arrow
                val bottom = Path().apply {
                    moveTo(cx, cy + gap)
                    lineTo(cx - armHalf, cy + armLen * 0.58f)
                    lineTo(cx - armHalf * 0.72f, cy + armLen)
                    lineTo(cx + armHalf * 0.72f, cy + armLen)
                    lineTo(cx + armHalf, cy + armLen * 0.58f)
                    close()
                }
                // Left arrow
                val left = Path().apply {
                    moveTo(cx - gap, cy)
                    lineTo(cx - armLen * 0.58f, cy - armHalf)
                    lineTo(cx - armLen, cy - armHalf * 0.72f)
                    lineTo(cx - armLen, cy + armHalf * 0.72f)
                    lineTo(cx - armLen * 0.58f, cy + armHalf)
                    close()
                }
                // Right arrow
                val right = Path().apply {
                    moveTo(cx + gap, cy)
                    lineTo(cx + armLen * 0.58f, cy - armHalf)
                    lineTo(cx + armLen, cy - armHalf * 0.72f)
                    lineTo(cx + armLen, cy + armHalf * 0.72f)
                    lineTo(cx + armLen * 0.58f, cy + armHalf)
                    close()
                }
                val facetFill = Brush.linearGradient(listOf(Color(0xFFDBEAFE), Color(0xFF60A5FA)))
                listOf(top, bottom, left, right).forEach { facet ->
                    drawPath(path = facet, brush = facetFill)
                    drawPath(path = facet, color = Color(0xFF93C5FD), style = Stroke(width = 2.5f, join = StrokeJoin.Round))
                }
            }

            GameCategory.PS_VITA -> {
                // Classic white PlayStation P + S ribbon mark
                val s = minOf(w, h) * 0.72f
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(cx - s * 0.22f, cy - s * 0.45f),
                    size = Size(s * 0.18f, s * 0.85f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawArc(
                    color = Color.White,
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - s * 0.22f, cy - s * 0.45f),
                    size = Size(s * 0.52f, s * 0.46f)
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.92f),
                    topLeft = Offset(cx - s * 0.56f, cy + s * 0.16f),
                    size = Size(s * 1.12f, s * 0.28f),
                    style = Stroke(width = s * 0.10f)
                )
            }

            GameCategory.PS2 -> {
                val s = minOf(w, h) * 0.74f
                drawRoundRect(
                    color = Color(0xFFE11D48),
                    topLeft = Offset(cx - s * 0.22f, cy - s * 0.48f),
                    size = Size(s * 0.19f, s * 0.86f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawArc(
                    color = Color(0xFFE11D48),
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - s * 0.22f, cy - s * 0.48f),
                    size = Size(s * 0.54f, s * 0.46f)
                )
                drawOval(
                    color = Color(0xFFFACC15),
                    topLeft = Offset(cx - s * 0.52f, cy + s * 0.16f),
                    size = Size(s * 1.04f, s * 0.26f),
                    style = Stroke(width = s * 0.11f)
                )
                drawArc(
                    color = Color(0xFF0EA5E9),
                    startAngle = 0f,
                    sweepAngle = 175f,
                    useCenter = false,
                    topLeft = Offset(cx - s * 0.48f, cy + s * 0.18f),
                    size = Size(s * 0.96f, s * 0.24f),
                    style = Stroke(width = s * 0.10f, cap = StrokeCap.Round)
                )
            }

            GameCategory.PS3 -> {
                val r = minOf(w, h) * 0.45f
                drawArc(
                    color = Color(0xFFE2E8F0),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.0f, cy - r * 0.6f),
                    size = Size(r * 2.0f, r * 1.2f),
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
            }

            GameCategory.PC -> {
                val gridSize = minOf(w, h) * 0.72f
                val half = gridSize / 2f
                val gap = 5f
                val startX = cx - half
                val startY = cy - half
                listOf(
                    Offset(startX, startY),
                    Offset(startX + half + gap / 2f, startY),
                    Offset(startX, startY + half + gap / 2f),
                    Offset(startX + half + gap / 2f, startY + half + gap / 2f)
                ).forEach { pane ->
                    drawRoundRect(
                        color = Color(0xFFBAE6FD).copy(alpha = 0.4f),
                        topLeft = pane,
                        size = Size(half - gap / 2f, half - gap / 2f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.85f),
                        topLeft = pane,
                        size = Size(half - gap / 2f, half - gap / 2f),
                        cornerRadius = CornerRadius(5f, 5f),
                        style = Stroke(width = 3f)
                    )
                }
            }

            GameCategory.NINTENDO -> {
                val jcW = w * 0.30f
                val jcH = h * 0.80f
                val gap = w * 0.05f
                val leftX = cx - jcW - gap
                val rightX = cx + gap
                val topY = cy - jcH / 2f

                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(leftX, topY),
                    size = Size(jcW, jcH),
                    cornerRadius = CornerRadius(jcW * 0.55f, jcW * 0.55f),
                    style = Stroke(width = minOf(w, h) * 0.085f)
                )
                drawCircle(color = Color.White, radius = jcW * 0.24f, center = Offset(leftX + jcW / 2f, topY + jcH * 0.33f))

                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(rightX, topY),
                    size = Size(jcW, jcH),
                    cornerRadius = CornerRadius(jcW * 0.55f, jcW * 0.55f)
                )
                drawCircle(color = Color(0xFFC2000E), radius = jcW * 0.24f, center = Offset(rightX + jcW / 2f, topY + jcH * 0.63f))
            }

            GameCategory.DOLPHIN -> {
                val arcW = w * 0.82f
                val arcH = h * 0.7f
                val path = Path().apply {
                    moveTo(cx - arcW * 0.48f, cy + arcH * 0.25f)
                    cubicTo(cx - arcW * 0.25f, cy - arcH * 0.55f, cx + arcW * 0.28f, cy - arcH * 0.52f, cx + arcW * 0.48f, cy + arcH * 0.08f)
                    cubicTo(cx + arcW * 0.22f, cy - arcH * 0.1f, cx - arcW * 0.14f, cy - arcH * 0.08f, cx - arcW * 0.35f, cy + arcH * 0.38f)
                    close()
                }
                drawPath(path = path, color = Color.White)
            }

            GameCategory.WINLATOR, GameCategory.GAMEHUB -> {
                val r = minOf(w, h) * 0.42f
                val hex = Path().apply {
                    moveTo(cx - r * 0.85f, cy - r * 0.42f)
                    lineTo(cx, cy - r * 0.85f)
                    lineTo(cx + r * 0.85f, cy - r * 0.42f)
                    lineTo(cx + r * 0.85f, cy + r * 0.42f)
                    lineTo(cx, cy + r * 0.85f)
                    lineTo(cx - r * 0.85f, cy + r * 0.42f)
                    close()
                }
                drawPath(path = hex, color = Color.White.copy(alpha = 0.9f), style = Stroke(width = 6f, join = StrokeJoin.Round))
                drawCircle(color = Color(0xFF10B981), radius = 5f, center = Offset(cx + r * 0.18f, cy))
                drawCircle(color = Color(0xFF38BDF8), radius = 5f, center = Offset(cx - r * 0.18f, cy))
            }
        }
    }
}

@Composable
private fun GameGridCard(
    game: GameItem,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
            ) {
                GameCoverImage(
                    imageKey = game.coverImageKey,
                    contentDescription = game.title,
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
                        text = game.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                TierBadge(
                    tier = game.resolvedRequiredTier(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                )
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = trDynamic(game.title),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${game.version} • ${game.fileSize}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, null, tint = VipGold, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(String.format("%.1f", game.ratingAvg), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (game.genre.isNotBlank()) trDynamic(game.genre) else tr(game.resolvedPlayModeLabel()),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = tr("Vues"),
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = game.viewsCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (game.likesCount > 0L) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = game.likesCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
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
