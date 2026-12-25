package com.example.ui.forum

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.tr
import com.example.core.trDynamic
import com.example.model.ForumComment
import com.example.model.ForumPost
import com.example.model.ForumStatus
import com.example.model.ForumTopicType
import com.example.model.GameItem
import com.example.model.LiveChatMessage
import com.example.model.UiState
import com.example.model.VipTier
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.TierBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow

private enum class ForumSection(val label: String) {
    DISCUSSIONS("Commentaires & Discussions"),
    LIVE_CHAT("Chat Live"),
    ANNOUNCEMENTS("Annonces Officielles"),
    OWNER_VIP("Contact avec Administrateur")
}

private enum class ForumSortTab(val label: String) {
    RECENT("Récents"),
    POPULAR("Populaires"),
    UNANSWERED("Sans réponse"),
    RESOLVED("Résolus")
}

@Composable
fun ForumScreen(
    currentUserId: String,
    isAdmin: Boolean,
    userTier: VipTier,
    isGuest: Boolean = false,
    onRequireAuth: () -> Unit = {},
    gamesCatalog: List<GameItem>,
    forumState: UiState<List<ForumPost>>,
    likedPostIds: Set<String>,
    savedDraft: Pair<String, String>,
    onSaveDraft: (String, String) -> Unit,
    observeComments: (String) -> Flow<List<ForumComment>>,
    onCreatePost: (
        title: String,
        content: String,
        topicType: ForumTopicType,
        platformTag: String,
        relatedGame: String,
        externalLink: String,
        pollQuestion: String,
        pollOptions: List<String>
    ) -> Unit,
    onIncrementViews: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onAddComment: (String, String, String?) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (ForumPost, String) -> Unit,
    onOpenVip: () -> Unit,
    liveChatState: UiState<List<LiveChatMessage>> = UiState.Success(emptyList()),
    onSendLiveChat: (String) -> Unit = {},
    onDeleteLiveChat: (String) -> Unit = {}
) {
    var activeSection by remember { mutableStateOf<ForumSection?>(null) }
    var activeSortTab by remember { mutableIntStateOf(0) }
    var selectedTopic by remember { mutableStateOf<ForumTopicType?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateSheet by remember { mutableStateOf(false) }
    var activePost by remember { mutableStateOf<ForumPost?>(null) }
    var reportingPost by remember { mutableStateOf<ForumPost?>(null) }
    var reportReason by remember { mutableStateOf("") }

    BackHandler(enabled = activeSection != null) {
        activeSection = null
    }

    val forumContext = LocalContext.current
    val currentSection = activeSection
    val isVipOrAdmin = isAdmin || userTier != VipTier.FREE
    LaunchedEffect(isVipOrAdmin, activeSection) {
        if (!isVipOrAdmin && (activeSection == ForumSection.LIVE_CHAT || activeSection == ForumSection.OWNER_VIP)) {
            activeSection = null
        }
    }
    val canCreateInActiveSection = when (currentSection) {
        ForumSection.ANNOUNCEMENTS -> isAdmin
        ForumSection.OWNER_VIP -> isVipOrAdmin
        ForumSection.DISCUSSIONS -> true
        ForumSection.LIVE_CHAT -> false
        null -> true
    }

    val allPosts = (forumState as? UiState.Success)?.data.orEmpty()
    val discussionsCount = remember(allPosts) {
        allPosts.count {
            val t = it.resolvedTopicType()
            t != ForumTopicType.ADMIN_CONTACT && t != ForumTopicType.OFFICIAL_ANNOUNCEMENT
        }
    }
    val announcementsCount = remember(allPosts) {
        allPosts.count { it.resolvedTopicType() == ForumTopicType.OFFICIAL_ANNOUNCEMENT }
    }
    val vipContactCount = remember(allPosts) {
        allPosts.count { it.resolvedTopicType() == ForumTopicType.ADMIN_CONTACT }
    }
    val liveChatCount = (liveChatState as? UiState.Success)?.data?.size ?: 0

    Scaffold(
        floatingActionButton = {
            if (currentSection != null && canCreateInActiveSection) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (isGuest) onRequireAuth() else showCreateSheet = true
                    },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(tr("+ Sujet")) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier
                        .padding(bottom = 64.dp)
                        .testTag("new_forum_post_fab")
                )
            }
        }
    ) { innerPadding ->
        if (currentSection == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("forum_hub_menu"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = tr("Forum & Communauté"),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr("Choisissez une rubrique pour accéder aux échanges"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ForumHubMenuCard(
                    title = tr("Commentaires & Discussions"),
                    subtitle = tr("Échanges entre joueurs, entraide, avis et résolution de bugs."),
                    badgeText = tr("Réservé aux membres"),
                    badgeColor = MaterialTheme.colorScheme.primary,
                    countLabel = discussionsCount.toString(),
                    icon = Icons.Rounded.Forum,
                    locked = false,
                    testTagName = "forum_menu_discussions",
                    onClick = {
                        activeSection = ForumSection.DISCUSSIONS
                        selectedTopic = null
                    }
                )

                val vipLocked = !isVipOrAdmin
                ForumHubMenuCard(
                    title = tr("Chat Live"),
                    subtitle = tr("Discutez en direct avec toute la communauté H.A Gaming Pro."),
                    badgeText = if (vipLocked) tr("Réservé aux membres VIP") else tr("En direct"),
                    badgeColor = if (vipLocked) VipGold else SuccessGreen,
                    countLabel = liveChatCount.toString(),
                    icon = if (vipLocked) Icons.Rounded.Lock else Icons.Rounded.Chat,
                    locked = vipLocked,
                    testTagName = "forum_menu_live_chat",
                    onClick = {
                        if (vipLocked) {
                            Toast.makeText(
                                forumContext,
                                "Chat Live réservé aux membres VIP (Standard, Premium, Premium Plus Max) !",
                                Toast.LENGTH_SHORT
                            ).show()
                            onOpenVip()
                        } else {
                            activeSection = ForumSection.LIVE_CHAT
                            selectedTopic = null
                        }
                    }
                )

                ForumHubMenuCard(
                    title = tr("Annonces Officielles"),
                    subtitle = tr("Mises à jour, nouveaux tournois et informations de H.A Gaming Pro."),
                    badgeText = "H.A Gaming Pro",
                    badgeColor = SuccessGreen,
                    countLabel = announcementsCount.toString(),
                    icon = Icons.Rounded.Campaign,
                    locked = false,
                    testTagName = "forum_menu_announcements",
                    onClick = {
                        activeSection = ForumSection.ANNOUNCEMENTS
                        selectedTopic = null
                    }
                )

                ForumHubMenuCard(
                    title = tr("Contact avec Administrateur"),
                    subtitle = tr("Message prioritaire et support direct avec l'administrateur."),
                    badgeText = tr("Réservé aux membres VIP"),
                    badgeColor = VipGold,
                    countLabel = vipContactCount.toString(),
                    icon = if (vipLocked) Icons.Rounded.Lock else Icons.Rounded.WorkspacePremium,
                    locked = vipLocked,
                    testTagName = "forum_menu_vip_contact",
                    onClick = {
                        if (vipLocked) {
                            Toast.makeText(
                                forumContext,
                                "Contact avec l'administrateur réservé aux membres VIP (Standard, Premium, Premium Plus Max) !",
                                Toast.LENGTH_SHORT
                            ).show()
                            onOpenVip()
                        } else {
                            activeSection = ForumSection.OWNER_VIP
                            selectedTopic = null
                        }
                    }
                )

                Spacer(Modifier.height(72.dp))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { activeSection = null },
                        modifier = Modifier.testTag("forum_back_to_menu")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = tr("Menu Forum")
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(currentSection.label),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tr("Forum & Communauté"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 3 Main Sections switcher pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForumSection.entries.forEach { sec ->
                        CategoryPill(
                            label = tr(sec.label),
                            selected = currentSection == sec,
                            onClick = {
                                activeSection = sec
                                selectedTopic = null
                            }
                        )
                    }
                }

                if (currentSection == ForumSection.LIVE_CHAT) {
                    if (!isVipOrAdmin) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(24.dp)
                                .testTag("live_chat_vip_lock"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = VipGold, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(tr("Chat Live réservé aux VIP"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                tr("Passez à Standard, Premium ou Premium Plus Max pour accéder au Chat Live en direct."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onOpenVip,
                                modifier = Modifier.testTag("live_chat_vip_button")
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Voir les pass VIP"))
                            }
                        }
                    } else {
                        LiveChatPanel(
                            currentUserId = currentUserId,
                            isAdmin = isAdmin,
                            isGuest = isGuest,
                            messagesState = liveChatState,
                            onSendMessage = onSendLiveChat,
                            onDeleteMessage = onDeleteLiveChat,
                            onRequireAuth = onRequireAuth,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(tr("Rechercher un sujet, jeu ou membre...")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )

                // Sub-filters inside Discussions
                if (currentSection == ForumSection.DISCUSSIONS) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryPill(tr("Tout"), selectedTopic == null, { selectedTopic = null })
                        listOf(
                            ForumTopicType.DISCUSSION,
                            ForumTopicType.EXPERIENCE,
                            ForumTopicType.SUPPORT,
                            ForumTopicType.BUG_REPORT
                        ).forEach { topic ->
                            CategoryPill(tr(topic.label), selectedTopic == topic, { selectedTopic = topic })
                        }
                    }
                }

                // 4 Organization Tabs
                TabRow(selectedTabIndex = activeSortTab) {
                    ForumSortTab.entries.forEachIndexed { idx, tab ->
                        Tab(
                            selected = activeSortTab == idx,
                            onClick = { activeSortTab = idx },
                            text = { Text(tr(tab.label), maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                if (currentSection == ForumSection.OWNER_VIP && !canCreateInActiveSection) {
                    Surface(
                        color = VipGold.copy(alpha = 0.14f),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, VipGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Lock, null, tint = VipGold)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr("Contact avec Administrateur"), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    tr("Réservé aux membres VIP (Standard, Premium ou Premium Plus MAX)."),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            TextButton(onClick = onOpenVip) {
                                Text(tr("Débloquer"), color = VipGold)
                            }
                        }
                    }
                }

                when (forumState) {
                    is UiState.Loading -> LoadingStateBox()
                    is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(forumState.message) }
                    is UiState.Success -> {
                        val sortMode = ForumSortTab.entries[activeSortTab]
                        val filtered = remember(forumState.data, currentSection, selectedTopic, sortMode, searchQuery) {
                            val sectionList = forumState.data.filter { post ->
                                val t = post.resolvedTopicType()
                                val matchesSection = when (currentSection) {
                                    ForumSection.DISCUSSIONS -> t != ForumTopicType.ADMIN_CONTACT && t != ForumTopicType.OFFICIAL_ANNOUNCEMENT
                                    ForumSection.LIVE_CHAT -> false
                                    ForumSection.ANNOUNCEMENTS -> t == ForumTopicType.OFFICIAL_ANNOUNCEMENT
                                    ForumSection.OWNER_VIP -> t == ForumTopicType.ADMIN_CONTACT
                                }
                                val matchesTopic = selectedTopic == null || t == selectedTopic
                                val q = searchQuery.trim()
                                val matchesQ = q.isEmpty() ||
                                    post.title.contains(q, ignoreCase = true) ||
                                    post.content.contains(q, ignoreCase = true) ||
                                    post.authorName.contains(q, ignoreCase = true) ||
                                    (post.relatedGame?.contains(q, ignoreCase = true) == true)
                                matchesSection && matchesTopic && matchesQ
                            }
                            when (sortMode) {
                                ForumSortTab.RECENT -> sectionList.sortedWith(
                                    compareByDescending<ForumPost> { it.status == ForumStatus.PINNED.name }
                                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                                )
                                ForumSortTab.POPULAR -> sectionList.sortedByDescending { it.likesCount + it.commentsCount * 2 }
                                ForumSortTab.UNANSWERED -> sectionList.filter { it.commentsCount == 0L }
                                ForumSortTab.RESOLVED -> sectionList.filter { it.resolvedStatus() == ForumStatus.RESOLVED }
                            }
                        }

                        if (filtered.isEmpty()) {
                            Box(Modifier.padding(16.dp)) {
                                EmptyStateCard(
                                    icon = if (currentSection == ForumSection.ANNOUNCEMENTS) Icons.Rounded.Campaign else Icons.Rounded.Forum,
                                    title = tr("Aucun sujet dans cette vue"),
                                    subtitle = tr(if (canCreateInActiveSection) "Lancez le premier sujet ou ajustez les filtres." else "Les publications de cette rubrique apparaîtront ici."),
                                    actionLabel = if (canCreateInActiveSection) tr("Nouveau sujet") else null,
                                    onAction = if (canCreateInActiveSection) {
                                        { if (isGuest) onRequireAuth() else showCreateSheet = true }
                                    } else null
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(filtered, key = { _, it -> it.id }) { _, post ->
                                    ForumPostCard(
                                        post = post,
                                        isLiked = likedPostIds.contains(post.id),
                                        canDelete = isAdmin || post.authorId == currentUserId,
                                        onLike = { if (isGuest) onRequireAuth() else onToggleLike(post.id) },
                                        onOpenThread = { activePost = post },
                                        onDelete = { onDeletePost(post.id) },
                                        onReport = { if (isGuest) onRequireAuth() else reportingPost = post }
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

    if (showCreateSheet) {
        val initialTopic = when (currentSection) {
            ForumSection.ANNOUNCEMENTS -> if (isAdmin) ForumTopicType.OFFICIAL_ANNOUNCEMENT else ForumTopicType.DISCUSSION
            ForumSection.OWNER_VIP -> ForumTopicType.ADMIN_CONTACT
            ForumSection.DISCUSSIONS, ForumSection.LIVE_CHAT, null -> ForumTopicType.DISCUSSION
        }
        ForumComposerSheet(
            isAdmin = isAdmin,
            userTier = userTier,
            gamesCatalog = gamesCatalog,
            initialTopicType = initialTopic,
            savedDraft = savedDraft,
            onSaveDraft = onSaveDraft,
            onDismiss = { showCreateSheet = false },
            onOpenVip = {
                showCreateSheet = false
                onOpenVip()
            },
            onSubmit = { title, content, topic, platform, game, link, pollQ, pollOpts ->
                onCreatePost(title, content, topic, platform, game, link, pollQ, pollOpts)
                showCreateSheet = false
            }
        )
    }

    val selected = activePost
    if (selected != null) {
        LaunchedEffect(selected.id, isGuest) {
            if (!isGuest) {
                onIncrementViews(selected.id)
            }
        }
        ForumThreadSheet(
            post = selected,
            commentsFlow = observeComments(selected.id),
            onDismiss = { activePost = null },
            onAddComment = { text, replyTo ->
                if (isGuest) {
                    onRequireAuth()
                } else {
                    onAddComment(selected.id, text, replyTo)
                }
            }
        )
    }

    val targetReport = reportingPost
    if (targetReport != null) {
        AlertDialog(
            onDismissRequest = { reportingPost = null },
            title = { Text(tr("Signaler ce sujet")) },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text(tr("Motif du signalement")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportPost(targetReport, reportReason)
                        reportReason = ""
                        reportingPost = null
                    },
                    enabled = reportReason.trim().length >= 3
                ) {
                    Text(tr("Signaler"))
                }
            },
            dismissButton = {
                TextButton(onClick = { reportingPost = null }) { Text(tr("Annuler")) }
            }
        )
    }
}

@Composable
private fun ForumHubMenuCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    countLabel: String,
    icon: ImageVector,
    locked: Boolean,
    testTagName: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(
            width = 1.dp,
            color = if (locked) VipGold.copy(alpha = 0.5f) else badgeColor.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .testTag(testTagName)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = badgeColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = badgeColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = badgeColor.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = countLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeColor,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ForumPostCard(
    post: ForumPost,
    isLiked: Boolean,
    canDelete: Boolean,
    onLike: () -> Unit,
    onOpenThread: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit
) {
    val context = LocalContext.current
    val status = post.resolvedStatus()
    val authorTier = post.resolvedAuthorTier()

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenThread)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatar(
                    photoUrl = post.authorPhotoUrl,
                    displayName = post.authorName,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                        if (post.authorVerified) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Vérifié",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (authorTier != VipTier.FREE) {
                            Spacer(Modifier.width(6.dp))
                            TierBadge(tier = authorTier)
                        }
                    }
                    Text(
                        formatTimestamp(post.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (status != ForumStatus.OPEN) {
                    Surface(
                        color = if (status == ForumStatus.RESOLVED) SuccessGreen.copy(alpha = 0.2f)
                        else VipGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = tr(status.label),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status == ForumStatus.RESOLVED) SuccessGreen else VipGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                IconButton(onClick = onReport, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Flag, tr("Signaler"), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
                if (canDelete) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, tr("Supprimer"), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = tr(post.resolvedTopicType().label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = post.platformTag,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (!post.relatedGame.isNullOrBlank()) {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = trDynamic(post.relatedGame),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(trDynamic(post.title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = trDynamic(post.content),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (!post.pollQuestion.isNullOrBlank() && post.pollOptions.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${tr("Sondage")} : ${trDynamic(post.pollQuestion)}", style = MaterialTheme.typography.labelLarge)
                        post.pollOptions.forEach { opt ->
                            Text("• ${trDynamic(opt)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable(onClick = onLike)
                        .padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "J'aime",
                        tint = if (isLiked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("${post.likesCount}", style = MaterialTheme.typography.labelMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ChatBubbleOutline, "Commentaires", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${post.commentsCount}", style = MaterialTheme.typography.labelMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Visibility, "Vues", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${post.viewsCount}", style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${post.title} — HA Gaming Pro\n${post.content.take(180)}")
                        }
                        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Partager")) }
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(Icons.Rounded.Share, "Partager", modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForumThreadSheet(
    post: ForumPost,
    commentsFlow: Flow<List<ForumComment>>,
    onDismiss: () -> Unit,
    onAddComment: (String, String?) -> Unit
) {
    val context = LocalContext.current
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var commentText by remember { mutableStateOf("") }
    var replyToName by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trDynamic(post.title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Fermer"))
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${post.authorName} • ${post.platformTag}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(trDynamic(post.content), style = MaterialTheme.typography.bodyMedium)
                            if (!post.externalLink.isNullOrBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.clickable {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(post.externalLink)))
                                        }
                                    }
                                ) {
                                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Link, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(post.externalLink, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                items(comments, key = { it.id }) { comment ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UserAvatar(
                                    photoUrl = comment.authorPhotoUrl,
                                    displayName = comment.authorName,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = comment.authorName,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { replyToName = comment.authorName },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Reply, tr("Répondre"), modifier = Modifier.size(16.dp))
                                }
                            }
                            if (!comment.replyToName.isNullOrBlank()) {
                                Text(
                                    text = "${tr("En réponse à")} @${comment.replyToName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(trDynamic(comment.content), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (replyToName != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${tr("Réponse à")} @$replyToName",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { replyToName = null }) { Text(tr("Annuler")) }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text(tr("Écrire une réponse...")) },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (commentText.isNotBlank()) {
                            onAddComment(commentText, replyToName)
                            commentText = ""
                            replyToName = null
                        }
                    },
                    enabled = commentText.isNotBlank()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, tr("Envoyer"), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
