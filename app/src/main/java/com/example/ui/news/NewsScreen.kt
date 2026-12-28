package com.example.ui.news

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppStrings
import com.example.core.tr
import com.example.core.trDynamic
import com.example.model.AppNotification
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.NotificationType
import com.example.model.UiState
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GameCoverImage
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold

@Composable
fun NewsScreen(
    newsState: UiState<List<NewsArticle>>,
    notificationsState: UiState<List<AppNotification>>,
    unreadNotificationsCount: Int? = null,
    onOpenNotifications: () -> Unit,
    onOpenArticle: (NewsArticle) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var selectedCategory by remember { mutableStateOf<NewsCategory?>(null) }
    var activeArticle by remember { mutableStateOf<NewsArticle?>(null) }
    val notifCount = unreadNotificationsCount ?: ((notificationsState as? UiState.Success)?.data?.size ?: 0)

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.gamingNews, style = MaterialTheme.typography.headlineMedium)
                Text(
                    tr("Sorties, mises à jour et annonces officielles"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("news_notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (notifCount > 0) {
                            Badge { Text(notifCount.coerceAtMost(99).toString()) }
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = strings.notificationsTitle)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryPill(tr("Tout"), selectedCategory == null, { selectedCategory = null })
            NewsCategory.entries.forEach { cat ->
                CategoryPill(tr(cat.label), selectedCategory == cat, { selectedCategory = cat })
            }
        }

        when (newsState) {
            is UiState.Loading -> LoadingStateBox()
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(trDynamic(newsState.message)) }
            is UiState.Success -> {
                val filtered = remember(newsState.data, selectedCategory) {
                    if (selectedCategory == null) newsState.data
                    else newsState.data.filter { it.resolvedCategory() == selectedCategory }
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Newspaper,
                            title = tr("Aucun article disponible"),
                            subtitle = tr("Les prochaines actualités HA Gaming Pro s'afficheront ici.")
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filtered, key = { it.id }) { article ->
                            NewsArticleCard(
                                article = article,
                                onClick = { activeArticle = article }
                            )
                        }
                    }
                }
            }
        }
    }

    val article = activeArticle
    if (article != null) {
        NewsDetailSheet(
            article = article,
            onViewed = { onOpenArticle(article) },
            onDismiss = { activeArticle = null }
        )
    }
}

@Composable
private fun NewsArticleCard(
    article: NewsArticle,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                GameCoverImage(
                    imageKey = article.coverImageKey,
                    contentDescription = article.title,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = tr(article.resolvedCategory().label),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(trDynamic(article.title), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = trDynamic(article.summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${article.authorName} • ${formatTimestamp(article.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = tr("Vues"),
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${article.viewsCount} ${tr("Vues")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewsDetailSheet(
    article: NewsArticle,
    onViewed: () -> Unit = {},
    onDismiss: () -> Unit
) {
    LaunchedEffect(article.id) {
        onViewed()
    }
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = tr(article.resolvedCategory().label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Fermer"))
                }
            }

            GameCoverImage(
                imageKey = article.coverImageKey,
                contentDescription = article.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(MaterialTheme.shapes.large)
            )

            Text(trDynamic(article.title), style = MaterialTheme.typography.headlineSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tr("Par")} ${article.authorName} • ${formatTimestamp(article.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = tr("Vues"),
                        tint = Color(0xFF60A5FA),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${article.viewsCount} ${tr("Vues")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF60A5FA)
                    )
                }
            }
            Text(trDynamic(article.content), style = MaterialTheme.typography.bodyLarge)
            if (!article.externalUrl.isNullOrBlank()) {
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.externalUrl)))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.OpenInNew, null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Ouvrir la source / annonce complète"))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notificationsState: UiState<List<AppNotification>>,
    onOpenNotification: (AppNotification) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Centre de notifications"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr("Touchez une alerte pour accéder directement à sa source"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_notifications_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Fermer"))
                }
            }

            when (notificationsState) {
                is UiState.Loading -> LoadingStateBox()
                is UiState.Error -> ErrorStateCard(trDynamic(notificationsState.message))
                is UiState.Success -> {
                    if (notificationsState.data.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Notifications,
                            title = tr("Aucune notification"),
                            subtitle = tr("Vous recevrez ici les alertes de nouveaux jeux, tutoriels, annonces et récompenses VIP.")
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(notificationsState.data, key = { it.id }) { item ->
                                NotificationInteractiveCard(
                                    item = item,
                                    onClick = { onOpenNotification(item) }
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
private fun NotificationInteractiveCard(
    item: AppNotification,
    onClick: () -> Unit
) {
    val notifType = item.resolvedType()
    val (accentColor, icon) = when (notifType) {
        NotificationType.NEW_GAME -> MaterialTheme.colorScheme.primary to Icons.Rounded.SportsEsports
        NotificationType.UPDATE -> MaterialTheme.colorScheme.secondary to Icons.Rounded.SystemUpdate
        NotificationType.TUTORIAL -> SuccessGreen to Icons.Rounded.Movie
        NotificationType.NEWS -> MaterialTheme.colorScheme.secondary to Icons.Rounded.Newspaper
        NotificationType.VIP -> VipGold to Icons.Rounded.WorkspacePremium
        NotificationType.FORUM_REPLY -> MaterialTheme.colorScheme.secondary to Icons.Rounded.Forum
        NotificationType.ADMIN_MSG -> MaterialTheme.colorScheme.tertiary to Icons.Rounded.AdminPanelSettings
        NotificationType.ANNOUNCEMENT -> MaterialTheme.colorScheme.primary to Icons.Rounded.Campaign
    }

    val sourceLabel = when (item.targetRoute.trim().lowercase()) {
        "game_detail", "games", "category" -> "Voir le jeu / catégorie"
        "tutorials" -> "Ouvrir les tutoriels"
        "news" -> "Voir les actualités"
        "forum" -> "Ouvrir le forum"
        "vip" -> "Voir mon espace VIP"
        "store" -> "Ouvrir le Store"
        "wheel" -> "Ouvrir la Roue"
        else -> if (item.targetUrl.isNotBlank()) "Ouvrir le lien" else when (notifType) {
            NotificationType.NEW_GAME, NotificationType.UPDATE -> "Voir les jeux"
            NotificationType.TUTORIAL -> "Voir les tutoriels"
            NotificationType.NEWS -> "Voir les actualités"
            NotificationType.FORUM_REPLY -> "Voir le forum"
            NotificationType.VIP -> "Espace VIP"
            else -> "Ouvrir"
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("notification_card_${item.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = notifType.label,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = accentColor.copy(alpha = if (notifType == NotificationType.ADMIN_MSG) 0.24f else 0.15f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (notifType == NotificationType.ADMIN_MSG) tr("Message de l'administrateur") else tr(notifType.label),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = formatTimestamp(item.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val displayTitle = if (notifType == NotificationType.NEW_GAME) {
                    "Nouveau Jeu est disponible"
                } else {
                    item.title
                }
                val displayBody = if (notifType == NotificationType.NEW_GAME) {
                    val extractedName = item.title
                        .replace(Regex("""^\[Nouveau jeu\]\s*""", RegexOption.IGNORE_CASE), "")
                        .replace(Regex("""^Nouveau jeu\s*:\s*""", RegexOption.IGNORE_CASE), "")
                        .trim()
                        .takeIf { it.isNotEmpty() && !it.equals("Nouveau Jeu est disponible", ignoreCase = true) }
                    val cleanBodyBase = item.body
                        .replace(Regex("""\s*—\s*Disponible maintenant dans le catalogue\s*!?$""", RegexOption.IGNORE_CASE), "")
                        .trim()
                    if (extractedName != null && !cleanBodyBase.contains(extractedName, ignoreCase = true)) {
                        if (cleanBodyBase.isNotEmpty()) "$extractedName • $cleanBodyBase" else extractedName
                    } else {
                        cleanBodyBase.ifEmpty { item.body }
                    }
                } else {
                    item.body
                }
                Text(
                    text = trDynamic(displayTitle),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = trDynamic(displayBody),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = tr(sourceLabel),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

