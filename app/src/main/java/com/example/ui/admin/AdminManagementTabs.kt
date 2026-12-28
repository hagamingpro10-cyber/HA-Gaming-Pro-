package com.example.ui.admin

import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AdNetworkBannerBar
import com.example.core.AdNetworkManager
import com.example.core.ImageImportHelper
import com.example.core.ImageImportPreset
import com.example.core.YouTubeHelper
import com.example.model.AccountAppeal
import com.example.model.AdminRoleEntry
import com.example.model.AppPublicConfig
import com.example.model.AppReport
import com.example.model.BadgeTierConfig
import com.example.model.CustomSocialLink
import com.example.model.ForumComment
import com.example.model.ForumPost
import com.example.model.ForumStatus
import com.example.model.ForumTopicType
import com.example.model.GameCategory
import com.example.model.GameCategoryItem
import com.example.model.LeaderboardEntry
import com.example.model.MonthlyWinnersRecord
import com.example.model.PaymentProvider
import com.example.model.PaymentStatus
import com.example.model.ReportStatus
import com.example.model.SubscriptionPayment
import com.example.model.TutorialCategory
import com.example.model.TutorialItem
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.model.defaultBadgeTiers
import com.example.ui.components.CategoryPill
import com.example.ui.components.GameCoverImage
import com.example.ui.components.TierBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminTutorialsTab(
    tutorials: List<TutorialItem>,
    onSaveTutorial: (String?, String, TutorialCategory, String, String, String, String, Boolean) -> Unit,
    onDeleteTutorial: (String) -> Unit
) {
    var editingTutorial by remember { mutableStateOf<TutorialItem?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = { showCreateDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Ajouter un tutoriel")
            }
        }

        items(tutorials, key = { it.id }) { tuto ->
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
                        Text(tuto.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            tuto.resolvedCategory().label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        AdminPublishStatusToggle(
                            published = tuto.published,
                            onToggle = {
                                onSaveTutorial(
                                    tuto.id,
                                    tuto.title,
                                    tuto.resolvedCategory(),
                                    tuto.description,
                                    tuto.content,
                                    tuto.coverImageKey,
                                    tuto.youtubeUrl ?: "",
                                    !tuto.published
                                )
                            }
                        )
                    }
                    IconButton(onClick = { editingTutorial = tuto }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Modifier")
                    }
                    IconButton(onClick = { onDeleteTutorial(tuto.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingTutorial != null) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var title by remember(editingTutorial) { mutableStateOf(editingTutorial?.title ?: "") }
        var category by remember(editingTutorial) { mutableStateOf(editingTutorial?.resolvedCategory() ?: TutorialCategory.ANDROID_INSTALL) }
        var description by remember(editingTutorial) { mutableStateOf(editingTutorial?.description ?: "") }
        var content by remember(editingTutorial) { mutableStateOf(editingTutorial?.content ?: "") }
        var coverKey by remember(editingTutorial) { mutableStateOf(editingTutorial?.coverImageKey ?: "img_game_retro") }
        var youtubeUrl by remember(editingTutorial) { mutableStateOf(editingTutorial?.youtubeUrl ?: "") }
        var published by remember(editingTutorial) { mutableStateOf(editingTutorial?.published ?: true) }
        var importingCover by remember { mutableStateOf(false) }
        var importError by remember { mutableStateOf<String?>(null) }

        val pickCoverLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                importingCover = true
                importError = null
                scope.launch {
                    ImageImportHelper.importUriAsDataUrl(
                        context,
                        uri,
                        ImageImportPreset.BANNER
                    ).onSuccess { dataUrl ->
                        coverKey = dataUrl
                    }.onFailure { err ->
                        importError = err.localizedMessage
                    }
                    importingCover = false
                }
            }
        }

        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                editingTutorial = null
            },
            title = { Text(if (editingTutorial == null) "Nouveau tutoriel" else "Modifier tutoriel") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre (min 3 car.)") }, singleLine = true)
                    Text("Catégorie", style = MaterialTheme.typography.labelMedium)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TutorialCategory.entries.forEach { cat ->
                            CategoryPill(cat.label, category == cat, { category = cat })
                        }
                    }
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description courte") })
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Guide détaillé (min 10 car.)") }, minLines = 4)
                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text("Lien vidéo YouTube (bannière extraite auto)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val hasVideoThumb = YouTubeHelper.extractYouTubeVideoId(youtubeUrl) != null
                    val previewBanner = YouTubeHelper.resolveVideoBannerKey(youtubeUrl, coverKey)
                    Text(
                        if (hasVideoThumb) "Aperçu bannière (miniature extraite de la vidéo)" else "Image de couverture / bannière de secours",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (hasVideoThumb) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(MaterialTheme.shapes.small)
                    ) {
                        GameCoverImage(
                            imageKey = previewBanner,
                            fallbackImageKey = coverKey,
                            contentDescription = "Aperçu couverture tutoriel",
                            modifier = Modifier.fillMaxSize()
                        )
                        if (hasVideoThumb) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            pickCoverLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !importingCover,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (importingCover) "Compression en cours..." else "Importer une image depuis le téléphone")
                    }
                    if (!coverKey.startsWith("data:image/")) {
                        OutlinedTextField(value = coverKey, onValueChange = { coverKey = it }, label = { Text("Ou clé / URL image") }, singleLine = true)
                    } else {
                        TextButton(onClick = { coverKey = "img_game_retro" }) {
                            Text("Retirer l'image importée")
                        }
                    }
                    if (importError != null) {
                        Text(importError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Text("Statut de publication", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryPill(
                            label = "Publié",
                            selected = published,
                            onClick = { published = true }
                        )
                        CategoryPill(
                            label = "Brouillon",
                            selected = !published,
                            onClick = { published = false }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveTutorial(editingTutorial?.id, title, category, description, content, coverKey, youtubeUrl, published)
                        showCreateDialog = false
                        editingTutorial = null
                    },
                    enabled = !importingCover && title.trim().length >= 3 && content.trim().length >= 10
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateDialog = false
                        editingTutorial = null
                    }
                ) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun AdminPaymentsAndUsersTab(
    payments: List<SubscriptionPayment>,
    users: List<UserProfile>,
    roles: List<AdminRoleEntry>,
    leaderboard: List<LeaderboardEntry> = emptyList(),
    monthlyWinners: List<MonthlyWinnersRecord> = emptyList(),
    accountAppeals: List<AccountAppeal> = emptyList(),
    onConfirmPayment: (SubscriptionPayment) -> Unit,
    onRejectPayment: (String) -> Unit,
    onUpdateUserVip: (String, VipTier, Long) -> Unit,
    onAwardMonthlyTop3Vip: (String, List<LeaderboardEntry>) -> Unit = { _, _ -> },
    onSetUserBanned: (String, Boolean) -> Unit,
    onContactUser: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteUser: (UserProfile) -> Unit = {},
    onResolveAppeal: (AccountAppeal, Boolean) -> Unit = { _, _ -> },
    onSetRole: (UserProfile, String) -> Unit,
    onRemoveRole: (String) -> Unit,
    appConfig: AppPublicConfig = AppPublicConfig(),
    onSaveAppConfig: (AppPublicConfig) -> Unit = {}
) {
    val rolesByUid = remember(roles) { roles.associateBy { it.uid.ifBlank { it.id } } }
    val lbByUid = remember(leaderboard) { leaderboard.associateBy { it.userId } }
    val currentMonthKey = remember { SimpleDateFormat("yyyy-MM", Locale.US).format(Date()) }
    val topThree = remember(leaderboard) { leaderboard.take(3) }
    val alreadyAwardedThisMonth = remember(monthlyWinners, currentMonthKey) {
        monthlyWinners.any { it.monthKey == currentMonthKey || it.id == currentMonthKey }
    }
    var contactTarget by remember { mutableStateOf<UserProfile?>(null) }
    var contactSubject by remember { mutableStateOf("") }
    var contactMessage by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<UserProfile?>(null) }
    var statsTarget by remember { mutableStateOf<UserProfile?>(null) }
    var paymentTierFilter by remember { mutableStateOf<VipTier?>(null) }
    var paymentPeriodDays by remember { mutableStateOf<Int?>(null) } // null = Tout, 1 = Récent (24h), 7 = 7 jours, 30 = 30 jours
    val nowMs = remember(payments, users) { System.currentTimeMillis() }
    var userSearchQuery by remember { mutableStateOf("") }

    val inSelectedPeriod: (com.google.firebase.Timestamp?) -> Boolean = remember(paymentPeriodDays, nowMs) {
        { ts ->
            val days = paymentPeriodDays
            if (days == null) true
            else {
                val ms = ts?.toDate()?.time ?: 0L
                ms > 0L && (nowMs - ms) <= days.toLong() * 24L * 60L * 60L * 1000L
            }
        }
    }

    val periodPayments = remember(payments, paymentPeriodDays, nowMs) {
        payments.filter {
            it.resolvedProvider() != PaymentProvider.BANK_TRANSFER && inSelectedPeriod(it.createdAt)
        }
    }
    val filteredPayments = remember(periodPayments, paymentTierFilter) {
        val byTier = when (paymentTierFilter) {
            null -> periodPayments
            VipTier.FREE -> emptyList()
            else -> periodPayments.filter { it.resolvedTier() == paymentTierFilter }
        }
        byTier.sortedWith(
            compareBy<SubscriptionPayment> {
                when (it.resolvedStatus()) {
                    PaymentStatus.PENDING -> 0
                    PaymentStatus.CONFIRMED -> 1
                    else -> 2
                }
            }.thenBy {
                when (it.resolvedTier()) {
                    VipTier.PREMIUM_PLUS -> 0
                    VipTier.PREMIUM -> 1
                    VipTier.STANDARD -> 2
                    VipTier.FREE -> 3
                }
            }.thenByDescending { it.createdAt?.toDate()?.time ?: 0L }
        )
    }

    val periodUsers = remember(users, paymentPeriodDays, nowMs) {
        users.filter { u ->
            if (paymentPeriodDays == null) true
            else inSelectedPeriod(u.createdAt ?: u.updatedAt)
        }.sortedByDescending { (it.createdAt ?: it.updatedAt)?.toDate()?.time ?: 0L }
    }
    val freePeriodCount = remember(periodUsers) { periodUsers.count { it.resolvedTier() == VipTier.FREE } }
    val stdPeriodCount = remember(periodUsers) { periodUsers.count { it.resolvedTier() == VipTier.STANDARD } }
    val premPeriodCount = remember(periodUsers) { periodUsers.count { it.resolvedTier() == VipTier.PREMIUM } }
    val maxPeriodCount = remember(periodUsers) { periodUsers.count { it.resolvedTier() == VipTier.PREMIUM_PLUS } }

    val filteredUsers = remember(periodUsers, paymentTierFilter, userSearchQuery) {
        val byTier = when (paymentTierFilter) {
            null -> periodUsers
            else -> periodUsers.filter { it.resolvedTier() == paymentTierFilter }
        }
        val q = userSearchQuery.trim().lowercase()
        if (q.isEmpty()) byTier
        else byTier.filter { u ->
            u.displayName.lowercase().contains(q) ||
                u.username.lowercase().contains(q) ||
                u.fullName.lowercase().contains(q) ||
                u.email.lowercase().contains(q) ||
                u.country.lowercase().contains(q) ||
                u.userId.lowercase().contains(q) ||
                u.deviceModel?.lowercase()?.contains(q) == true
        }
    }
    val vipUsers = remember(filteredUsers) {
        filteredUsers
            .filter { it.resolvedTier() != VipTier.FREE }
            .sortedWith(
                compareByDescending<UserProfile> {
                    when (it.resolvedTier()) {
                        VipTier.PREMIUM_PLUS -> 3
                        VipTier.PREMIUM -> 2
                        VipTier.STANDARD -> 1
                        VipTier.FREE -> 0
                    }
                }.thenByDescending { (it.createdAt ?: it.updatedAt)?.toDate()?.time ?: 0L }
            )
    }
    val freeUsers = remember(filteredUsers) {
        filteredUsers.filter { it.resolvedTier() == VipTier.FREE }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = VipGold.copy(alpha = 0.12f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Récompense mensuelle Top 3 Classement ($currentMonthKey)",
                        style = MaterialTheme.typography.titleSmall,
                        color = VipGold
                    )
                    if (topThree.isEmpty()) {
                        Text(
                            "Aucun joueur classé pour le moment.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        topThree.forEachIndexed { idx, entry ->
                            Text(
                                "#${idx + 1} ${entry.displayName} — ${entry.points} pts",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Button(
                        onClick = { onAwardMonthlyTop3Vip(currentMonthKey, topThree) },
                        enabled = topThree.isNotEmpty() && !alreadyAwardedThisMonth,
                        colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (alreadyAwardedThisMonth) "Top 3 déjà récompensé pour $currentMonthKey"
                            else "Attribuer 1 semaine VIP au Top 3"
                        )
                    }
                    if (monthlyWinners.isNotEmpty()) {
                        val last = monthlyWinners.first()
                        Text(
                            "Dernière attribution (${last.monthKey}) : ${last.winnerNames.joinToString(", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen
                        )
                    }
                }
            }
        }

        item {
            AdminSubscriptionPlansSection(
                appConfig = appConfig,
                onSaveAppConfig = onSaveAppConfig
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val activePeriodLabel = when (paymentPeriodDays) {
                    1 -> "Récent (24h)"
                    7 -> "7 jours"
                    30 -> "30 jours"
                    else -> "Tout"
                }
                val activeTierLabel = when (paymentTierFilter) {
                    null -> "Tous les niveaux"
                    VipTier.FREE -> "Gratuit uniquement"
                    VipTier.STANDARD -> "Standard uniquement"
                    VipTier.PREMIUM -> "Premium uniquement"
                    VipTier.PREMIUM_PLUS -> "Premium Plus Max uniquement"
                }
                Text("Filtres Membres & Abonnements", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Affichage actuel : $activePeriodLabel • $activeTierLabel (${filteredUsers.size} membre(s))",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // Rang de période : Récent (24h), 7 jours, 30 jours, Tout
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .testTag("admin_vip_period_filter_row"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CategoryPill(
                        label = "Récent (24h)",
                        selected = paymentPeriodDays == 1,
                        onClick = { paymentPeriodDays = 1 }
                    )
                    CategoryPill(
                        label = "7 jours",
                        selected = paymentPeriodDays == 7,
                        onClick = { paymentPeriodDays = 7 }
                    )
                    CategoryPill(
                        label = "30 jours",
                        selected = paymentPeriodDays == 30,
                        onClick = { paymentPeriodDays = 30 }
                    )
                    CategoryPill(
                        label = "Tout",
                        selected = paymentPeriodDays == null,
                        onClick = { paymentPeriodDays = null }
                    )
                }
                // Rang de formule : Tous, Gratuit, Standard, Premium, Premium Plus Max
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .testTag("admin_vip_tier_filter_row"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CategoryPill(
                        label = "Tous (${periodUsers.size})",
                        selected = paymentTierFilter == null,
                        onClick = { paymentTierFilter = null }
                    )
                    CategoryPill(
                        label = "Gratuit ($freePeriodCount)",
                        selected = paymentTierFilter == VipTier.FREE,
                        onClick = { paymentTierFilter = VipTier.FREE }
                    )
                    CategoryPill(
                        label = "Standard ($stdPeriodCount)",
                        selected = paymentTierFilter == VipTier.STANDARD,
                        onClick = { paymentTierFilter = VipTier.STANDARD }
                    )
                    CategoryPill(
                        label = "Premium ($premPeriodCount)",
                        selected = paymentTierFilter == VipTier.PREMIUM,
                        onClick = { paymentTierFilter = VipTier.PREMIUM }
                    )
                    CategoryPill(
                        label = "Premium Plus Max ($maxPeriodCount)",
                        selected = paymentTierFilter == VipTier.PREMIUM_PLUS,
                        onClick = { paymentTierFilter = VipTier.PREMIUM_PLUS }
                    )
                }
            }
        }
        if (paymentTierFilter != VipTier.FREE) {
            item {
                val tierTitle = paymentTierFilter?.label ?: "VIP"
                Text(
                    "Paiements & Demandes $tierTitle (${filteredPayments.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            if (filteredPayments.isEmpty()) {
                item {
                    Text(
                        "Aucun paiement sur cette période pour ce niveau.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        items(filteredPayments, key = { it.id }) { payment ->
            val st = payment.resolvedStatus()
            val provider = payment.resolvedProvider()
            val methodCategory = when (provider) {
                PaymentProvider.ORANGE_MONEY,
                PaymentProvider.MTN_MOMO,
                PaymentProvider.MOOV_MONEY,
                PaymentProvider.WAVE -> "Mobile Money"
                PaymentProvider.VISA_MASTERCARD,
                PaymentProvider.AMEX,
                PaymentProvider.PAYPAL,
                PaymentProvider.GOOGLE_PAY -> "Lien de paiement"
                else -> "Paiement mobile"
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    1.dp,
                    when (payment.resolvedTier()) {
                        VipTier.PREMIUM_PLUS -> VipGold.copy(alpha = 0.55f)
                        VipTier.PREMIUM -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(payment.userName, style = MaterialTheme.typography.titleSmall)
                            TierBadge(payment.resolvedTier())
                        }
                        Text(
                            st.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = when (st) {
                                PaymentStatus.CONFIRMED -> SuccessGreen
                                PaymentStatus.PENDING -> WarningAmber
                                else -> MaterialTheme.colorScheme.error
                            }
                        )
                    }
                    Text(
                        "${payment.amountFcfa} FCFA • ${provider.label} ($methodCategory)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Réf : ${payment.accountReference} • ${formatTimestamp(payment.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (payment.proofNote.isNotBlank()) {
                        Text(
                            "Note : ${payment.proofNote}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (st == PaymentStatus.PENDING) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onConfirmPayment(payment) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color.White),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Confirmer & Activer")
                            }
                            OutlinedButton(
                                onClick = { onRejectPayment(payment.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Close, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Refuser")
                            }
                        }
                    }
                }
            }
        }

        if (accountAppeals.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text("Examens de comptes supprimés (24h) (${accountAppeals.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(accountAppeals, key = { it.id }) { appeal ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        1.dp,
                        when (appeal.status) {
                            "APPROVED" -> SuccessGreen.copy(alpha = 0.5f)
                            "REJECTED" -> MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                            else -> WarningAmber.copy(alpha = 0.5f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(appeal.identityDisplay, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(appeal.status, style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                        }
                        Text(appeal.reason, style = MaterialTheme.typography.bodySmall)
                        if (appeal.status == "PENDING") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onResolveAppeal(appeal, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color.White),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Approuver & Débloquer")
                                }
                                OutlinedButton(
                                    onClick = { onResolveAppeal(appeal, false) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Refuser")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val membersSectionTitle = when (paymentTierFilter) {
                    null -> "Membres (${filteredUsers.size})"
                    VipTier.FREE -> "Membres Gratuit (${filteredUsers.size})"
                    VipTier.STANDARD -> "Membres Standard (${filteredUsers.size})"
                    VipTier.PREMIUM -> "Membres Premium (${filteredUsers.size})"
                    VipTier.PREMIUM_PLUS -> "Membres Premium Plus Max (${filteredUsers.size})"
                }
                Text(membersSectionTitle, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = userSearchQuery,
                    onValueChange = { userSearchQuery = it },
                    label = { Text("Rechercher (nom, @pseudo, pays, email, tél, UID...)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (userSearchQuery.isNotBlank()) {
                            IconButton(onClick = { userSearchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Effacer la recherche")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_user_search_input")
                )
            }
        }

        if (filteredUsers.isEmpty()) {
            item {
                Text(
                    "Aucun membre correspondant à ce filtre sur cette période.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (paymentTierFilter != VipTier.FREE && vipUsers.isNotEmpty()) {
            if (paymentTierFilter == null) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = VipGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Membres VIP épinglés (${vipUsers.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = VipGold
                        )
                    }
                }
            }
            items(vipUsers, key = { "vip_${it.id}" }) { user ->
                AdminUserRowCard(
                    user = user,
                    isPinnedVip = true,
                    roleEntry = rolesByUid[user.userId],
                    stats = lbByUid[user.userId],
                    onOpenStats = { statsTarget = user },
                    onUpdateUserVip = onUpdateUserVip,
                    onContact = {
                        contactTarget = user
                        contactSubject = ""
                        contactMessage = ""
                    },
                    onSetBanned = { onSetUserBanned(user.userId, !user.banned) },
                    onDelete = { deleteTarget = user },
                    onSetRole = { role -> onSetRole(user, role) },
                    onRemoveRole = { onRemoveRole(user.userId) }
                )
            }
        }

        if ((paymentTierFilter == null || paymentTierFilter == VipTier.FREE) && freeUsers.isNotEmpty()) {
            if (paymentTierFilter == null) {
                item {
                    Text(
                        text = "Membres Gratuit (${freeUsers.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            items(freeUsers, key = { "free_${it.id}" }) { user ->
                AdminUserRowCard(
                    user = user,
                    isPinnedVip = false,
                    roleEntry = rolesByUid[user.userId],
                    stats = lbByUid[user.userId],
                    onOpenStats = { statsTarget = user },
                    onUpdateUserVip = onUpdateUserVip,
                    onContact = {
                        contactTarget = user
                        contactSubject = ""
                        contactMessage = ""
                    },
                    onSetBanned = { onSetUserBanned(user.userId, !user.banned) },
                    onDelete = { deleteTarget = user },
                    onSetRole = { role -> onSetRole(user, role) },
                    onRemoveRole = { onRemoveRole(user.userId) }
                )
            }
        }
    }

    val targetForStats = statsTarget
    if (targetForStats != null) {
        val lbStats = lbByUid[targetForStats.userId]
        val identity = com.example.ui.auth.parseSyntheticPhoneFromEmail(targetForStats.email) ?: targetForStats.email
        val expiresLabel = targetForStats.vipExpiresAt?.let { formatTimestamp(it) } ?: "—"
        AlertDialog(
            onDismissRequest = { statsTarget = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val photoKey = targetForStats.photoUrl
                    if (!photoKey.isNullOrBlank()) {
                        GameCoverImage(
                            imageKey = photoKey,
                            contentDescription = targetForStats.displayName,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(targetForStats.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (targetForStats.username.isNotBlank()) {
                            Text(
                                "@${targetForStats.username}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    TierBadge(targetForStats.resolvedTier())
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UserStatLine("Nom & prénom (privé)", targetForStats.fullName.ifBlank { targetForStats.displayName })
                    UserStatLine("Identifiant / contact", identity)
                    UserStatLine("Pays (public)", targetForStats.country.ifBlank { "Non renseigné" })
                    UserStatLine("Devise choisie", targetForStats.preferredCurrency.ifBlank { "XOF (défaut)" })
                    UserStatLine("UID", targetForStats.userId)
                    UserStatLine("Inscription", formatTimestamp(targetForStats.createdAt))
                    UserStatLine("Dernière activité", formatTimestamp(targetForStats.updatedAt))
                    UserStatLine("Abonnement VIP", "${targetForStats.resolvedTier().label} (exp: $expiresLabel)")
                    UserStatLine("Points fidélité", "${lbStats?.points ?: targetForStats.bonusPoints} pts (bonus ${targetForStats.bonusPoints})")
                    UserStatLine("Vues uniques", "${targetForStats.totalViews}")
                    UserStatLine("Visites", "${targetForStats.totalVisits}")
                    UserStatLine("Téléchargements", "${lbStats?.downloadsCount ?: 0}")
                    UserStatLine("Avis publiés", "${lbStats?.reviewsCount ?: 0}")
                    UserStatLine("Posts Forum", "${lbStats?.forumPostsCount ?: 0}")
                    UserStatLine("Téléphone", "${targetForStats.deviceModel.orEmpty().ifBlank { "—" }} • ${targetForStats.ramGb ?: 4L} Go RAM")
                    val specsText = targetForStats.deviceSpecs.orEmpty()
                    if (specsText.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.PhoneAndroid, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(specsText, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    if (targetForStats.banned) {
                        Text("Statut : COMPTE BANNI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    statsTarget = null
                    contactTarget = targetForStats
                    contactSubject = ""
                    contactMessage = ""
                }) {
                    Text("Contacter")
                }
            },
            dismissButton = {
                TextButton(onClick = { statsTarget = null }) { Text("Fermer") }
            }
        )
    }

    val targetToContact = contactTarget
    if (targetToContact != null) {
        AlertDialog(
            onDismissRequest = { contactTarget = null },
            title = { Text("Contacter ${targetToContact.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Ce message apparaîtra dans l'onglet Notifications de l'utilisateur avec son sujet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = contactSubject,
                        onValueChange = { contactSubject = it },
                        label = { Text("Sujet") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contactMessage,
                        onValueChange = { contactMessage = it },
                        label = { Text("Message") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onContactUser(targetToContact.userId, contactSubject, contactMessage)
                        contactTarget = null
                    },
                    enabled = contactSubject.trim().length >= 2 && contactMessage.trim().length >= 3
                ) {
                    Text("Envoyer")
                }
            },
            dismissButton = {
                TextButton(onClick = { contactTarget = null }) { Text("Annuler") }
            }
        )
    }

    val targetToDelete = deleteTarget
    if (targetToDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Supprimer et bloquer ?") },
            text = {
                Text("Le compte de ${targetToDelete.displayName} sera supprimé. Il ne pourra plus recréer de compte avec les mêmes identifiants sans envoyer une demande d'examen 24h.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUser(targetToDelete)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White)
                ) {
                    Text("Supprimer & Bloquer")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun UserStatLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Composable
private fun AdminUserRowCard(
    user: UserProfile,
    isPinnedVip: Boolean,
    roleEntry: AdminRoleEntry?,
    stats: LeaderboardEntry?,
    onOpenStats: () -> Unit,
    onUpdateUserVip: (String, VipTier, Long) -> Unit,
    onContact: () -> Unit,
    onSetBanned: () -> Unit,
    onDelete: () -> Unit,
    onSetRole: (String) -> Unit,
    onRemoveRole: () -> Unit
) {
    val displayIdentity = com.example.ui.auth.parseSyntheticPhoneFromEmail(user.email) ?: user.email
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = if (isPinnedVip) BorderStroke(1.2.dp, VipGold.copy(alpha = 0.65f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenStats() }
            .testTag("admin_user_card_${user.userId}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!user.photoUrl.isNullOrBlank()) {
                    GameCoverImage(
                        imageKey = user.photoUrl,
                        contentDescription = user.displayName,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isPinnedVip) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "VIP épinglé",
                                tint = VipGold,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(user.displayName, style = MaterialTheme.typography.titleSmall)
                        if (user.banned) {
                            Text("BANNI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                        if (roleEntry != null) {
                            Text(
                                roleEntry.role,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        buildString {
                            if (user.username.isNotBlank()) append("@${user.username} • ")
                            append(displayIdentity)
                            if (user.country.isNotBlank()) append(" • ${user.country}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                TierBadge(user.resolvedTier())
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Stats : ${stats?.points ?: user.bonusPoints} pts • ${user.totalViews} vues • ${user.totalVisits} visites • ${stats?.downloadsCount ?: 0} téléch. • Toucher pour détails",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VipTier.entries.forEach { tier ->
                    CategoryPill(
                        label = tier.label,
                        selected = user.resolvedTier() == tier,
                        onClick = { onUpdateUserVip(user.userId, tier, tier.durationDays) }
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onContact,
                    modifier = Modifier.testTag("admin_contact_user_${user.userId}")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Contacter")
                }
                OutlinedButton(onClick = onSetBanned) {
                    Icon(Icons.Rounded.Block, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (user.banned) "Réactiver" else "Bannir")
                }
                OutlinedButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Supprimer")
                }
                OutlinedButton(onClick = { onSetRole("MODERATOR") }) {
                    Icon(Icons.Rounded.VerifiedUser, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Modérateur")
                }
                OutlinedButton(onClick = { onSetRole("ADMIN") }) {
                    Text("Admin")
                }
                if (roleEntry != null) {
                    OutlinedButton(onClick = onRemoveRole) {
                        Text("Retirer rôle")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminForumAndReportsTab(
    posts: List<ForumPost>,
    reports: List<AppReport>,
    onUpdateForumStatus: (String, ForumStatus) -> Unit,
    onDeleteForumPost: (String) -> Unit,
    onPublishOfficialAnnouncement: (title: String, content: String, platformTag: String, externalLink: String) -> Unit = { _, _, _, _ -> },
    onReplyForumPost: (postId: String, replyText: String) -> Unit = { _, _ -> },
    observePostComments: (String) -> Flow<List<ForumComment>> = { flowOf(emptyList()) },
    onUpdateReportStatus: (String, ReportStatus) -> Unit
) {
    var annTitle by remember { mutableStateOf("") }
    var annContent by remember { mutableStateOf("") }
    var annPlatform by remember { mutableStateOf(GameCategory.ANDROID.label) }
    var annLink by remember { mutableStateOf("") }
    var selectedForumFilter by remember { mutableStateOf("ALL") }
    var expandedPostId by remember { mutableStateOf<String?>(null) }
    var replyInput by remember { mutableStateOf("") }

    val filteredPosts = remember(posts, selectedForumFilter) {
        when (selectedForumFilter) {
            "DISCUSSIONS" -> posts.filter {
                val t = it.resolvedTopicType()
                t != ForumTopicType.OFFICIAL_ANNOUNCEMENT && t != ForumTopicType.ADMIN_CONTACT
            }
            "ANNOUNCEMENTS" -> posts.filter { it.resolvedTopicType() == ForumTopicType.OFFICIAL_ANNOUNCEMENT }
            "VIP_CONTACT" -> posts.filter { it.resolvedTopicType() == ForumTopicType.ADMIN_CONTACT }
            else -> posts
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Publier une Annonce Officielle (Forum)", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedTextField(
                        value = annTitle,
                        onValueChange = { if (it.length <= 120) annTitle = it },
                        label = { Text("Titre de l'annonce officielle") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_announcement_title_input")
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GameCategory.entries.forEach { cat ->
                            CategoryPill(cat.label, annPlatform == cat.label, { annPlatform = cat.label })
                        }
                    }
                    OutlinedTextField(
                        value = annContent,
                        onValueChange = { if (it.length <= 2000) annContent = it },
                        label = { Text("Message officiel pour la communauté") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_announcement_content_input")
                    )
                    OutlinedTextField(
                        value = annLink,
                        onValueChange = { annLink = it },
                        label = { Text("Lien utile (optionnel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onPublishOfficialAnnouncement(annTitle.trim(), annContent.trim(), annPlatform, annLink.trim())
                            annTitle = ""
                            annContent = ""
                            annLink = ""
                        },
                        enabled = annTitle.trim().length >= 3 && annContent.trim().length >= 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_publish_announcement_button")
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Publier l'annonce officielle")
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text("Signalements & Avis (${reports.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (reports.isEmpty()) {
            item {
                Text(
                    "Aucun signalement ou avis pour le moment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(reports, key = { it.id }) { report ->
                val st = report.resolvedStatus()
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(report.resolvedType().label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(st.label, style = MaterialTheme.typography.labelSmall)
                        }
                        if (report.targetTitle.isNotBlank()) {
                            Text("Cible : ${report.targetTitle}", style = MaterialTheme.typography.titleSmall)
                        }
                        Text(report.reason, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Par ${report.reporterName} • ${formatTimestamp(report.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (st == ReportStatus.OPEN) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onUpdateReportStatus(report.id, ReportStatus.RESOLVED) }) {
                                    Text("Marquer résolu")
                                }
                                OutlinedButton(onClick = { onUpdateReportStatus(report.id, ReportStatus.DISMISSED) }) {
                                    Text("Classer")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Modération & Messages Forum (${filteredPosts.size})", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "Tout",
                    "DISCUSSIONS" to "Discussions",
                    "ANNOUNCEMENTS" to "Annonces",
                    "VIP_CONTACT" to "Contacts VIP"
                ).forEach { (key, label) ->
                    CategoryPill(
                        label = label,
                        selected = selectedForumFilter == key,
                        onClick = { selectedForumFilter = key }
                    )
                }
            }
        }
        items(filteredPosts, key = { it.id }) { post ->
            val isExpanded = expandedPostId == post.id
            val topicType = post.resolvedTopicType()
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(post.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        if (topicType == ForumTopicType.ADMIN_CONTACT) {
                            Surface(color = VipGold.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                Text("VIP Admin", style = MaterialTheme.typography.labelSmall, color = VipGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Text(
                        "${post.authorName} • ${topicType.label} • ${post.resolvedStatus().label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (post.content.isNotBlank()) {
                        Text(post.content, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { onUpdateForumStatus(post.id, ForumStatus.PINNED) }) {
                            Icon(Icons.Rounded.PushPin, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Épingler")
                        }
                        OutlinedButton(onClick = { onUpdateForumStatus(post.id, ForumStatus.RESOLVED) }) {
                            Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Résolu")
                        }
                        OutlinedButton(onClick = {
                            expandedPostId = if (isExpanded) null else post.id
                            replyInput = ""
                        }) {
                            Icon(Icons.Rounded.ChatBubbleOutline, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Répondre (${post.commentsCount})")
                        }
                        IconButton(onClick = { onDeleteForumPost(post.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, "Supprimer", tint = MaterialTheme.colorScheme.error)
                        }
                    }

                    if (isExpanded) {
                        val threadComments by observePostComments(post.id).collectAsStateWithLifecycle(initialValue = emptyList())
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            threadComments.forEach { comment ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(comment.authorName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        Text(comment.content, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = replyInput,
                                    onValueChange = { replyInput = it },
                                    placeholder = { Text("Réponse officielle admin...") },
                                    singleLine = false,
                                    maxLines = 3,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (replyInput.isNotBlank()) {
                                            onReplyForumPost(post.id, replyInput.trim())
                                            replyInput = ""
                                        }
                                    },
                                    enabled = replyInput.isNotBlank()
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Envoyer la réponse", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminConfigTab(
    initialConfig: AppPublicConfig,
    categories: List<GameCategoryItem> = emptyList(),
    onSaveCategory: (String?, String, String, String, Long) -> Unit = { _, _, _, _, _ -> },
    onDeleteCategory: (String) -> Unit = {},
    adminAdPreviewEnabled: Boolean = false,
    onToggleAdminAdPreview: (Boolean) -> Unit = {},
    onSaveConfig: (AppPublicConfig) -> Unit
) {
    val context = LocalContext.current
    var editingCategory by remember { mutableStateOf<GameCategoryItem?>(null) }
    var showCreateCategoryDialog by remember { mutableStateOf(false) }
    var playStoreUrl by remember(initialConfig) { mutableStateOf(initialConfig.playStoreUrl) }
    var appStoreUrl by remember(initialConfig) { mutableStateOf(initialConfig.appStoreUrl) }
    var whatsappUrl by remember(initialConfig) { mutableStateOf(initialConfig.whatsappUrl) }
    var whatsappChannelUrl by remember(initialConfig) { mutableStateOf(initialConfig.whatsappChannelUrl) }
    var facebookUrl by remember(initialConfig) { mutableStateOf(initialConfig.facebookUrl) }
    var telegramUrl by remember(initialConfig) { mutableStateOf(initialConfig.telegramUrl) }
    var youtubeUrl by remember(initialConfig) { mutableStateOf(initialConfig.youtubeUrl) }
    var tiktokUrl by remember(initialConfig) { mutableStateOf(initialConfig.tiktokUrl) }
    var discordUrl by remember(initialConfig) { mutableStateOf(initialConfig.discordUrl) }
    var instagramUrl by remember(initialConfig) { mutableStateOf(initialConfig.instagramUrl) }
    var supportEmail by remember(initialConfig) { mutableStateOf(initialConfig.supportEmail) }
    var orangeMoneyNumber by remember(initialConfig) { mutableStateOf(initialConfig.orangeMoneyNumber) }
    var orangeMoneyUssd by remember(initialConfig) { mutableStateOf(initialConfig.orangeMoneyUssd) }
    var mtnMomoNumber by remember(initialConfig) { mutableStateOf(initialConfig.mtnMomoNumber) }
    var mtnMomoUssd by remember(initialConfig) { mutableStateOf(initialConfig.mtnMomoUssd) }
    var moovMoneyNumber by remember(initialConfig) { mutableStateOf(initialConfig.moovMoneyNumber) }
    var moovMoneyUssd by remember(initialConfig) { mutableStateOf(initialConfig.moovMoneyUssd) }
    var waveNumber by remember(initialConfig) { mutableStateOf(initialConfig.waveNumber) }
    var wavePaymentUrl by remember(initialConfig) { mutableStateOf(initialConfig.wavePaymentUrl) }
    var paypalPaymentUrl by remember(initialConfig) { mutableStateOf(initialConfig.paypalPaymentUrl) }
    var cardCheckoutUrl by remember(initialConfig) { mutableStateOf(initialConfig.cardCheckoutUrl) }
    var googlePayUrl by remember(initialConfig) { mutableStateOf(initialConfig.googlePayUrl) }
    var guestModeEnabled by remember(initialConfig) { mutableStateOf(initialConfig.guestModeEnabled) }
    var slackChannelLabel by remember(initialConfig) { mutableStateOf(initialConfig.slackChannelLabel) }
    var slackPaymentsEnabled by remember(initialConfig) { mutableStateOf(initialConfig.slackPaymentsEnabled) }
    var slackNewUsersEnabled by remember(initialConfig) { mutableStateOf(initialConfig.slackNewUsersEnabled) }
    var slackReportsEnabled by remember(initialConfig) { mutableStateOf(initialConfig.slackReportsEnabled) }
    var slackNewGamesEnabled by remember(initialConfig) { mutableStateOf(initialConfig.slackNewGamesEnabled) }

    // Google AdMob (Bannière native + Vidéos récompensées)
    var adsEnabled by remember(initialConfig) { mutableStateOf(initialConfig.adsEnabled) }
    var admobBannerUnitId by remember(initialConfig) {
        mutableStateOf(initialConfig.admobBannerUnitId.ifBlank { AdNetworkManager.DEFAULT_ADMOB_BANNER_UNIT_ID })
    }
    var previewReloadToken by remember { mutableIntStateOf(0) }

    // Adsterra & Monetag (after AdMob)
    var adsterraEnabled by remember(initialConfig) { mutableStateOf(initialConfig.adsterraEnabled) }
    var adsterraBannerCode by remember(initialConfig) { mutableStateOf(initialConfig.adsterraBannerCode) }
    var adsterraNativeBannerCode by remember(initialConfig) { mutableStateOf(initialConfig.adsterraNativeBannerCode) }
    var adsterraSocialBarCode by remember(initialConfig) { mutableStateOf(initialConfig.adsterraSocialBarCode) }
    var adsterraPopunderCode by remember(initialConfig) { mutableStateOf(initialConfig.adsterraPopunderCode) }
    var adsterraDirectLinkUrl by remember(initialConfig) { mutableStateOf(initialConfig.adsterraDirectLinkUrl) }
    var adsterraRedirectOnClick by remember(initialConfig) { mutableStateOf(initialConfig.adsterraRedirectOnClick) }

    var monetagEnabled by remember(initialConfig) { mutableStateOf(initialConfig.monetagEnabled) }
    var monetagBannerCode by remember(initialConfig) { mutableStateOf(initialConfig.monetagBannerCode) }
    var monetagNativeBannerCode by remember(initialConfig) { mutableStateOf(initialConfig.monetagNativeBannerCode) }
    var monetagSocialBarCode by remember(initialConfig) { mutableStateOf(initialConfig.monetagSocialBarCode) }
    var monetagPopunderCode by remember(initialConfig) { mutableStateOf(initialConfig.monetagPopunderCode) }
    var monetagDirectLinkUrl by remember(initialConfig) { mutableStateOf(initialConfig.monetagDirectLinkUrl) }
    var monetagRedirectOnClick by remember(initialConfig) { mutableStateOf(initialConfig.monetagRedirectOnClick) }

    // App Update section
    var updateEnabled by remember(initialConfig) { mutableStateOf(initialConfig.updateEnabled) }
    var recommendedVersion by remember(initialConfig) { mutableStateOf(initialConfig.recommendedVersion.ifBlank { "2.9.17" }) }
    var updateUrl by remember(initialConfig) { mutableStateOf(initialConfig.updateUrl) }
    var updateMessageMode by remember(initialConfig) { mutableStateOf(initialConfig.updateMessageMode.ifBlank { "AUTO" }) }
    var updateCustomMessage by remember(initialConfig) { mutableStateOf(initialConfig.updateCustomMessage) }

    // Dynamic Social Networks
    var hiddenSocialPlatforms by remember(initialConfig) { mutableStateOf(initialConfig.hiddenSocialPlatforms) }
    var customSocialLinks by remember(initialConfig) { mutableStateOf(initialConfig.customSocialLinks) }
    var newSocialName by remember { mutableStateOf("") }
    var newSocialUrl by remember { mutableStateOf("") }

    // Points & Loyalty Badges
    var pointsDailyOpenStr by remember(initialConfig) { mutableStateOf(initialConfig.pointsDailyOpen.toString()) }
    var pointsLikeGameStr by remember(initialConfig) { mutableStateOf(initialConfig.pointsLikeGame.toString()) }
    var pointsShareGameStr by remember(initialConfig) { mutableStateOf(initialConfig.pointsShareGame.toString()) }
    var pointsFavoriteGameStr by remember(initialConfig) { mutableStateOf(initialConfig.pointsFavoriteGame.toString()) }
    var pointsDownloadGameStr by remember(initialConfig) { mutableStateOf(initialConfig.pointsDownloadGame.toString()) }
    var pointsReviewGameStr by remember(initialConfig) { mutableStateOf(initialConfig.pointsReviewGame.toString()) }
    var pointsForumPostStr by remember(initialConfig) { mutableStateOf(initialConfig.pointsForumPost.toString()) }

    // Daily Numeric Limits (0 = unlimited)
    var dailyLimitLikesStr by remember(initialConfig) { mutableStateOf(initialConfig.dailyLimitLikes.toString()) }
    var dailyLimitSharesStr by remember(initialConfig) { mutableStateOf(initialConfig.dailyLimitShares.toString()) }
    var dailyLimitAiQuestionsStr by remember(initialConfig) { mutableStateOf(initialConfig.dailyLimitAiQuestions.toString()) }
    var dailyLimitFavoritesStr by remember(initialConfig) { mutableStateOf(initialConfig.dailyLimitFavorites.toString()) }
    var dailyLimitDownloadsStr by remember(initialConfig) { mutableStateOf(initialConfig.dailyLimitDownloads.toString()) }
    var dailyLimitVisitsStr by remember(initialConfig) { mutableStateOf(initialConfig.dailyLimitVisits.toString()) }
    var dailyLimitAppMinutesStr by remember(initialConfig) { mutableStateOf(initialConfig.dailyLimitAppMinutes.toString()) }

    var badgeTiers by remember(initialConfig) {
        mutableStateOf(initialConfig.badgeTiers.ifEmpty { defaultBadgeTiers() })
    }

    // Catalog Sources
    var customPlayModes by remember(initialConfig) { mutableStateOf(initialConfig.customPlayModes) }
    var newPlayModeInput by remember { mutableStateOf("") }
    var customGenres by remember(initialConfig) { mutableStateOf(initialConfig.customGenres) }
    var newGenreInput by remember { mutableStateOf("") }
    var customPlatforms by remember(initialConfig) { mutableStateOf(initialConfig.customPlatforms) }
    var newPlatformInput by remember { mutableStateOf("") }

    LaunchedEffect(initialConfig) {
        playStoreUrl = initialConfig.playStoreUrl
        appStoreUrl = initialConfig.appStoreUrl
        whatsappUrl = initialConfig.whatsappUrl
        whatsappChannelUrl = initialConfig.whatsappChannelUrl
        facebookUrl = initialConfig.facebookUrl
        telegramUrl = initialConfig.telegramUrl
        youtubeUrl = initialConfig.youtubeUrl
        tiktokUrl = initialConfig.tiktokUrl
        discordUrl = initialConfig.discordUrl
        instagramUrl = initialConfig.instagramUrl
        supportEmail = initialConfig.supportEmail
        orangeMoneyNumber = initialConfig.orangeMoneyNumber
        orangeMoneyUssd = initialConfig.orangeMoneyUssd
        mtnMomoNumber = initialConfig.mtnMomoNumber
        mtnMomoUssd = initialConfig.mtnMomoUssd
        moovMoneyNumber = initialConfig.moovMoneyNumber
        moovMoneyUssd = initialConfig.moovMoneyUssd
        waveNumber = initialConfig.waveNumber
        wavePaymentUrl = initialConfig.wavePaymentUrl
        paypalPaymentUrl = initialConfig.paypalPaymentUrl
        cardCheckoutUrl = initialConfig.cardCheckoutUrl
        googlePayUrl = initialConfig.googlePayUrl
        guestModeEnabled = initialConfig.guestModeEnabled
        slackChannelLabel = initialConfig.slackChannelLabel
        slackPaymentsEnabled = initialConfig.slackPaymentsEnabled
        slackNewUsersEnabled = initialConfig.slackNewUsersEnabled
        slackReportsEnabled = initialConfig.slackReportsEnabled
        slackNewGamesEnabled = initialConfig.slackNewGamesEnabled
        adsEnabled = initialConfig.adsEnabled
        admobBannerUnitId = initialConfig.admobBannerUnitId.ifBlank { AdNetworkManager.DEFAULT_ADMOB_BANNER_UNIT_ID }
        adsterraEnabled = initialConfig.adsterraEnabled
        adsterraBannerCode = initialConfig.adsterraBannerCode
        adsterraNativeBannerCode = initialConfig.adsterraNativeBannerCode
        adsterraSocialBarCode = initialConfig.adsterraSocialBarCode
        adsterraPopunderCode = initialConfig.adsterraPopunderCode
        adsterraDirectLinkUrl = initialConfig.adsterraDirectLinkUrl
        adsterraRedirectOnClick = initialConfig.adsterraRedirectOnClick
        monetagEnabled = initialConfig.monetagEnabled
        monetagBannerCode = initialConfig.monetagBannerCode
        monetagNativeBannerCode = initialConfig.monetagNativeBannerCode
        monetagSocialBarCode = initialConfig.monetagSocialBarCode
        monetagPopunderCode = initialConfig.monetagPopunderCode
        monetagDirectLinkUrl = initialConfig.monetagDirectLinkUrl
        monetagRedirectOnClick = initialConfig.monetagRedirectOnClick
        updateEnabled = initialConfig.updateEnabled
        recommendedVersion = initialConfig.recommendedVersion.ifBlank { "2.9.17" }
        updateUrl = initialConfig.updateUrl
        updateMessageMode = initialConfig.updateMessageMode.ifBlank { "AUTO" }
        updateCustomMessage = initialConfig.updateCustomMessage
        hiddenSocialPlatforms = initialConfig.hiddenSocialPlatforms
        customSocialLinks = initialConfig.customSocialLinks
        pointsDailyOpenStr = initialConfig.pointsDailyOpen.toString()
        pointsLikeGameStr = initialConfig.pointsLikeGame.toString()
        pointsShareGameStr = initialConfig.pointsShareGame.toString()
        pointsFavoriteGameStr = initialConfig.pointsFavoriteGame.toString()
        pointsDownloadGameStr = initialConfig.pointsDownloadGame.toString()
        pointsReviewGameStr = initialConfig.pointsReviewGame.toString()
        pointsForumPostStr = initialConfig.pointsForumPost.toString()
        dailyLimitLikesStr = initialConfig.dailyLimitLikes.toString()
        dailyLimitSharesStr = initialConfig.dailyLimitShares.toString()
        dailyLimitAiQuestionsStr = initialConfig.dailyLimitAiQuestions.toString()
        dailyLimitFavoritesStr = initialConfig.dailyLimitFavorites.toString()
        dailyLimitDownloadsStr = initialConfig.dailyLimitDownloads.toString()
        dailyLimitVisitsStr = initialConfig.dailyLimitVisits.toString()
        dailyLimitAppMinutesStr = initialConfig.dailyLimitAppMinutes.toString()
        badgeTiers = initialConfig.badgeTiers.ifEmpty { defaultBadgeTiers() }
        customPlayModes = initialConfig.customPlayModes
        customGenres = initialConfig.customGenres
        customPlatforms = initialConfig.customPlatforms
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Publicités Google AdMob (Bannière native)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Conforme aux règles Google sur Android (remplace Adsterra, Monetag et AdSense WebView). Actives pour les comptes Gratuit & Standard ; les abonnés Premium et Premium Plus restent sans pub.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Activer la bannière AdMob", modifier = Modifier.weight(1f))
                Switch(checked = adsEnabled, onCheckedChange = { adsEnabled = it })
            }
        }
        item {
            OutlinedTextField(
                value = admobBannerUnitId,
                onValueChange = { admobBannerUnitId = it },
                label = { Text("ID de bloc bannière AdMob (ca-app-pub-.../...)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            val draftAdConfig = remember(adsEnabled, admobBannerUnitId) {
                initialConfig.copy(
                    adsEnabled = adsEnabled,
                    adNetworkProvider = "ADMOB",
                    admobBannerUnitId = admobBannerUnitId.trim()
                )
            }
            val hasValidBannerId = AdNetworkManager.hasAnyConfiguredSource(draftAdConfig)

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    1.dp,
                    if (adsEnabled && hasValidBannerId) SuccessGreen.copy(alpha = 0.55f) else WarningAmber.copy(alpha = 0.55f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Aperçu pubs sur mon appareil (Mode Test Admin)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Les comptes Admin/VIP sont sans pub par défaut. Activez ce mode pour voir la bannière AdMob.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = adminAdPreviewEnabled,
                            onCheckedChange = onToggleAdminAdPreview,
                            modifier = Modifier.testTag("admin_ad_preview_switch")
                        )
                    }

                    Text(
                        text = buildString {
                            append("Diagnostic : ")
                            append(if (adsEnabled) "Diffusion ON" else "Diffusion OFF")
                            append(" • AdMob Bannière : ")
                            append(if (hasValidBannerId) "Valide" else "Format invalide")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (adsEnabled && hasValidBannerId) SuccessGreen else WarningAmber
                    )

                    Text(
                        text = "L'ID de test officiel Google est prérempli pour éviter tout blocage pendant vos tests. Remplacez-le par votre vrai ID AdMob (bannière + App ID dans AndroidManifest) avant publication.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (adsEnabled && hasValidBannerId) {
                        AdNetworkBannerBar(
                            appConfig = draftAdConfig,
                            visible = true,
                            reloadToken = previewReloadToken
                        )
                    }

                    OutlinedButton(
                        onClick = { previewReloadToken++ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_reload_ad_preview_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Recharger la bannière AdMob")
                    }
                }
            }
        }

        // Adsterra config (after AdMob)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Adsterra (Multi-formats)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Bannière, Native Banner, Social Bar (notification), Popunder & Smartlink", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = adsterraEnabled, onCheckedChange = { adsterraEnabled = it }, modifier = Modifier.testTag("admin_adsterra_switch"))
                    }
                    OutlinedTextField(
                        value = adsterraBannerCode,
                        onValueChange = { adsterraBannerCode = it },
                        label = { Text("Bannière classique (320×50 / 300×250) HTML/JS") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = adsterraNativeBannerCode,
                        onValueChange = { adsterraNativeBannerCode = it },
                        label = { Text("Bannière Native (Native Banner) HTML/JS") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = adsterraSocialBarCode,
                        onValueChange = { adsterraSocialBarCode = it },
                        label = { Text("Notification / Social Bar (In-Page Push) HTML/JS") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = adsterraPopunderCode,
                        onValueChange = { adsterraPopunderCode = it },
                        label = { Text("Popunder / Interstitiel HTML/JS") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = adsterraDirectLinkUrl,
                        onValueChange = { adsterraDirectLinkUrl = it },
                        label = { Text("Lien direct Adsterra (Direct Link / Smartlink)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Rediriger vers le lien direct au clic sur l'annonce", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Switch(checked = adsterraRedirectOnClick, onCheckedChange = { adsterraRedirectOnClick = it })
                    }
                }
            }
        }

        // Monetag config (after Adsterra)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, Color(0xFF2563EB).copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Monetag (Multi-formats)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Bannière, Native Banner, In-Page Push (notification), Vignette/Popunder & Direct Link", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = monetagEnabled, onCheckedChange = { monetagEnabled = it }, modifier = Modifier.testTag("admin_monetag_switch"))
                    }
                    OutlinedTextField(
                        value = monetagBannerCode,
                        onValueChange = { monetagBannerCode = it },
                        label = { Text("Bannière classique (HTML/JS)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = monetagNativeBannerCode,
                        onValueChange = { monetagNativeBannerCode = it },
                        label = { Text("Bannière Native (HTML/JS)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = monetagSocialBarCode,
                        onValueChange = { monetagSocialBarCode = it },
                        label = { Text("Notification / In-Page Push (HTML/JS)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = monetagPopunderCode,
                        onValueChange = { monetagPopunderCode = it },
                        label = { Text("Popunder / Interstitiel / Vignette (HTML/JS)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = monetagDirectLinkUrl,
                        onValueChange = { monetagDirectLinkUrl = it },
                        label = { Text("Lien direct Monetag (Direct Link)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Rediriger vers le lien direct au clic sur l'annonce", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Switch(checked = monetagRedirectOnClick, onCheckedChange = { monetagRedirectOnClick = it })
                    }
                }
            }
        }

        // App Update Management section
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Mise à jour de l'application", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Switch(checked = updateEnabled, onCheckedChange = { updateEnabled = it })
                    }
                    Text(
                        "Les utilisateurs ayant une version inférieure verront une affiche de mise à jour dès l'accueil. Le bouton « Mettre à jour » télécharge l'APK directement dans l'application (0 à 100%) sans redirection (aussi disponible dans Paramètres > Mise à jour Application).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = recommendedVersion,
                        onValueChange = { recommendedVersion = it },
                        label = { Text("Version recommandée (ex : 2.9.17)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_recommended_version_input")
                    )
                    OutlinedTextField(
                        value = updateUrl,
                        onValueChange = { updateUrl = it },
                        label = { Text("URL de téléchargement de la mise à jour") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_update_url_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryPill(
                            label = "Message Auto",
                            selected = !updateMessageMode.equals("CUSTOM", ignoreCase = true),
                            onClick = { updateMessageMode = "AUTO" }
                        )
                        CategoryPill(
                            label = "Message Personnalisé",
                            selected = updateMessageMode.equals("CUSTOM", ignoreCase = true),
                            onClick = { updateMessageMode = "CUSTOM" }
                        )
                    }
                    if (updateMessageMode.equals("CUSTOM", ignoreCase = true)) {
                        OutlinedTextField(
                            value = updateCustomMessage,
                            onValueChange = { updateCustomMessage = it },
                            label = { Text("Message affiché aux membres") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Configuration des Points d'engagement", style = MaterialTheme.typography.titleMedium)
            Text(
                "Définissez combien de points les membres gagnent pour chaque action dans l'application.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pointsDailyOpenStr,
                    onValueChange = { pointsDailyOpenStr = it.filter(Char::isDigit) },
                    label = { Text("Ouverture / jour") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pointsLikeGameStr,
                    onValueChange = { pointsLikeGameStr = it.filter(Char::isDigit) },
                    label = { Text("Like jeu") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pointsShareGameStr,
                    onValueChange = { pointsShareGameStr = it.filter(Char::isDigit) },
                    label = { Text("Partage jeu") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pointsFavoriteGameStr,
                    onValueChange = { pointsFavoriteGameStr = it.filter(Char::isDigit) },
                    label = { Text("Favoris") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pointsDownloadGameStr,
                    onValueChange = { pointsDownloadGameStr = it.filter(Char::isDigit) },
                    label = { Text("Téléchargement") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pointsReviewGameStr,
                    onValueChange = { pointsReviewGameStr = it.filter(Char::isDigit) },
                    label = { Text("Avis publié") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pointsForumPostStr,
                    onValueChange = { pointsForumPostStr = it.filter(Char::isDigit) },
                    label = { Text("Forum") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Limitations quotidiennes (0 = illimité)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Limitez chaque action par jour et par membre (les administrateurs ne sont pas limités). Mettez 0 pour laisser illimité.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dailyLimitLikesStr,
                            onValueChange = { dailyLimitLikesStr = it.filter(Char::isDigit) },
                            label = { Text("Likes / jour") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_limit_likes_input")
                        )
                        OutlinedTextField(
                            value = dailyLimitSharesStr,
                            onValueChange = { dailyLimitSharesStr = it.filter(Char::isDigit) },
                            label = { Text("Partages / jour") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_limit_shares_input")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dailyLimitAiQuestionsStr,
                            onValueChange = { dailyLimitAiQuestionsStr = it.filter(Char::isDigit) },
                            label = { Text("Questions IA / jour") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_limit_ai_input")
                        )
                        OutlinedTextField(
                            value = dailyLimitFavoritesStr,
                            onValueChange = { dailyLimitFavoritesStr = it.filter(Char::isDigit) },
                            label = { Text("Favoris / jour") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_limit_favorites_input")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dailyLimitDownloadsStr,
                            onValueChange = { dailyLimitDownloadsStr = it.filter(Char::isDigit) },
                            label = { Text("Télécharg. / jour") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_limit_downloads_input")
                        )
                        OutlinedTextField(
                            value = dailyLimitVisitsStr,
                            onValueChange = { dailyLimitVisitsStr = it.filter(Char::isDigit) },
                            label = { Text("Visites / jour") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_limit_visits_input")
                        )
                    }
                    OutlinedTextField(
                        value = dailyLimitAppMinutesStr,
                        onValueChange = { dailyLimitAppMinutesStr = it.filter(Char::isDigit) },
                        label = { Text("Durée d'ouverture de l'application (min / jour)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_limit_minutes_input")
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Badges par paliers de points", style = MaterialTheme.typography.titleMedium)
                TextButton(
                    onClick = { badgeTiers = defaultBadgeTiers() },
                    modifier = Modifier.testTag("admin_reset_badges_button")
                ) {
                    Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Défauts")
                }
            }
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    badgeTiers.forEachIndexed { idx, tier ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(tier.colorHex))
                            )
                            OutlinedTextField(
                                value = tier.title,
                                onValueChange = { newTitle ->
                                    badgeTiers = badgeTiers.mapIndexed { i, item ->
                                        if (i == idx) item.copy(title = newTitle) else item
                                    }
                                },
                                label = { Text("Nom badge") },
                                singleLine = true,
                                modifier = Modifier.weight(1.4f)
                            )
                            OutlinedTextField(
                                value = tier.minPoints.toString(),
                                onValueChange = { raw ->
                                    val pts = raw.filter(Char::isDigit).toLongOrNull() ?: 0L
                                    badgeTiers = badgeTiers.mapIndexed { i, item ->
                                        if (i == idx) item.copy(minPoints = pts) else item
                                    }
                                },
                                label = { Text("Min pts") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            if (badgeTiers.size > 1) {
                                IconButton(
                                    onClick = {
                                        badgeTiers = badgeTiers.filterIndexed { i, _ -> i != idx }
                                    }
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer badge", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val nextMin = (badgeTiers.maxOfOrNull { it.minPoints } ?: 0L) + 500L
                            val palette = listOf(0xFF60A5FA, 0xFF10B981, 0xFF3B82F6, 0xFFF59E0B, 0xFFEF4444, 0xFF8B5CF6)
                            badgeTiers = badgeTiers + BadgeTierConfig(
                                title = "Nouveau palier",
                                minPoints = nextMin,
                                colorHex = palette[badgeTiers.size % palette.size]
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_add_badge_tier_button")
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ajouter un palier de badge")
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Catégories, Catalogues & Plateformes (Onglet Jeux)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Configurez ici les catégories affichées dans la barre de navigation des Jeux et sur l'Accueil, ainsi que vos plateformes, genres et modes de jeu.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Catalogues / Catégories Jeux (${categories.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { showCreateCategoryDialog = true },
                            modifier = Modifier.testTag("admin_config_add_category_button")
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Ajouter", maxLines = 1, softWrap = false)
                        }
                    }
                    if (categories.isEmpty()) {
                        Text(
                            "Aucune catégorie personnalisée. Ajoutez-en une pour personnaliser l'onglet Jeux.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        categories.forEach { cat ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (cat.iconImageKey.isNotBlank() || cat.bannerImageKey.isNotBlank()) {
                                        GameCoverImage(
                                            imageKey = cat.iconImageKey.ifBlank { cat.bannerImageKey },
                                            contentDescription = cat.name,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cat.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "Ordre #${cat.orderIndex}",
                                            style = MaterialTheme.typography.labelSmall,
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
            }
        }
        item {
            AdminSourceChipEditorCard(
                title = "Modes de jeu (${customPlayModes.size})",
                items = customPlayModes,
                inputValue = newPlayModeInput,
                inputLabel = "Nouveau mode (ex: Multijoueur LAN)",
                onInputChange = { newPlayModeInput = it },
                onAddItem = {
                    val clean = newPlayModeInput.trim()
                    if (clean.isNotEmpty() && customPlayModes.none { it.equals(clean, true) }) {
                        customPlayModes = customPlayModes + clean
                        newPlayModeInput = ""
                    }
                },
                onRemoveItem = { target ->
                    customPlayModes = customPlayModes.filterNot { it == target }
                }
            )
        }
        item {
            AdminSourceChipEditorCard(
                title = "Genres (${customGenres.size})",
                items = customGenres,
                inputValue = newGenreInput,
                inputLabel = "Nouveau genre (ex: Battle Royale)",
                onInputChange = { newGenreInput = it },
                onAddItem = {
                    val clean = newGenreInput.trim()
                    if (clean.isNotEmpty() && customGenres.none { it.equals(clean, true) }) {
                        customGenres = customGenres + clean
                        newGenreInput = ""
                    }
                },
                onRemoveItem = { target ->
                    customGenres = customGenres.filterNot { it == target }
                }
            )
        }
        item {
            AdminSourceChipEditorCard(
                title = "Plateformes / Émulateurs (${customPlatforms.size})",
                items = customPlatforms,
                inputValue = newPlatformInput,
                inputLabel = "Nouvelle plateforme (ex: GameHub, Xbox)",
                onInputChange = { newPlatformInput = it },
                onAddItem = {
                    val clean = newPlatformInput.trim()
                    if (clean.isNotEmpty() && customPlatforms.none { it.equals(clean, true) }) {
                        customPlatforms = customPlatforms + clean
                        newPlatformInput = ""
                    }
                },
                onRemoveItem = { target ->
                    customPlatforms = customPlatforms.filterNot { it == target }
                }
            )
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Stores & Réseaux Sociaux", style = MaterialTheme.typography.titleMedium)
        }
        item {
            OutlinedTextField(value = playStoreUrl, onValueChange = { playStoreUrl = it }, label = { Text("Lien Google Play Store") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = appStoreUrl, onValueChange = { appStoreUrl = it }, label = { Text("Lien Apple App Store") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = whatsappUrl, onValueChange = { whatsappUrl = it }, label = { Text("Lien WhatsApp") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = whatsappChannelUrl, onValueChange = { whatsappChannelUrl = it }, label = { Text("Lien Chaîne WhatsApp") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = facebookUrl, onValueChange = { facebookUrl = it }, label = { Text("Lien Facebook") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = telegramUrl, onValueChange = { telegramUrl = it }, label = { Text("Lien Telegram") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = youtubeUrl, onValueChange = { youtubeUrl = it }, label = { Text("Lien YouTube") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = tiktokUrl, onValueChange = { tiktokUrl = it }, label = { Text("Lien TikTok") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = discordUrl, onValueChange = { discordUrl = it }, label = { Text("Lien Discord") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = instagramUrl, onValueChange = { instagramUrl = it }, label = { Text("Lien Instagram") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = supportEmail, onValueChange = { supportEmail = it }, label = { Text("Email support") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Afficher / masquer les réseaux intégrés", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    val builtIns = listOf(
                        "WHATSAPP" to "WhatsApp",
                        "WHATSAPP_CHANNEL" to "Chaîne WA",
                        "FACEBOOK" to "Facebook",
                        "TELEGRAM" to "Telegram",
                        "YOUTUBE" to "YouTube",
                        "TIKTOK" to "TikTok",
                        "DISCORD" to "Discord",
                        "INSTAGRAM" to "Instagram"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        builtIns.forEach { (key, label) ->
                            val isVisible = hiddenSocialPlatforms.none { it.equals(key, ignoreCase = true) }
                            CategoryPill(
                                label = if (isVisible) "✓ $label" else "✕ $label",
                                selected = isVisible,
                                onClick = {
                                    hiddenSocialPlatforms = if (isVisible) {
                                        (hiddenSocialPlatforms + key).distinct()
                                    } else {
                                        hiddenSocialPlatforms.filterNot { it.equals(key, ignoreCase = true) }
                                    }
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Réseaux personnalisés (${customSocialLinks.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    customSocialLinks.forEach { link ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(link.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(link.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            IconButton(
                                onClick = {
                                    customSocialLinks = customSocialLinks.filterNot { it.id == link.id && it.name == link.name }
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = newSocialName,
                        onValueChange = { newSocialName = it },
                        label = { Text("Nom du réseau (ex: X / Twitter, Twitch)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newSocialUrl,
                        onValueChange = { newSocialUrl = it },
                        label = { Text("URL du réseau (https://...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            val cleanName = newSocialName.trim()
                            val cleanUrl = newSocialUrl.trim()
                            if (cleanName.isNotEmpty() && cleanUrl.isNotEmpty()) {
                                val id = "soc_${cleanName.lowercase().replace(Regex("[^a-z0-9]"), "_")}_${System.currentTimeMillis() % 10000}"
                                customSocialLinks = customSocialLinks + CustomSocialLink(id = id, name = cleanName, url = cleanUrl)
                                newSocialName = ""
                                newSocialUrl = ""
                            }
                        },
                        enabled = newSocialName.trim().isNotEmpty() && newSocialUrl.trim().isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ajouter ce réseau social")
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text("Moyens de paiement connectés (VIP)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Renseignez vos numéros marchands, codes USSD et liens de paiement (Wave, PayPal, CinetPay/Stripe, Google Pay) pour qu'ils s'ouvrent directement depuis l'abonnement VIP.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = orangeMoneyNumber, onValueChange = { orangeMoneyNumber = it }, label = { Text("N° Orange Money") }, singleLine = true, modifier = Modifier.weight(1.4f))
                OutlinedTextField(value = orangeMoneyUssd, onValueChange = { orangeMoneyUssd = it }, label = { Text("USSD OM") }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = mtnMomoNumber, onValueChange = { mtnMomoNumber = it }, label = { Text("N° MTN MoMo") }, singleLine = true, modifier = Modifier.weight(1.4f))
                OutlinedTextField(value = mtnMomoUssd, onValueChange = { mtnMomoUssd = it }, label = { Text("USSD MTN") }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = moovMoneyNumber, onValueChange = { moovMoneyNumber = it }, label = { Text("N° Moov Money") }, singleLine = true, modifier = Modifier.weight(1.4f))
                OutlinedTextField(value = moovMoneyUssd, onValueChange = { moovMoneyUssd = it }, label = { Text("USSD Moov") }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        item {
            OutlinedTextField(value = waveNumber, onValueChange = { waveNumber = it }, label = { Text("Numéro Wave marchand") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = wavePaymentUrl, onValueChange = { wavePaymentUrl = it }, label = { Text("Lien paiement Wave (https://pay.wave.com/...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = cardCheckoutUrl, onValueChange = { cardCheckoutUrl = it }, label = { Text("Lien Carte Visa/Mastercard/Amex (CinetPay/FedaPay/Stripe)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = paypalPaymentUrl, onValueChange = { paypalPaymentUrl = it }, label = { Text("Lien PayPal (https://paypal.me/... ou email)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = googlePayUrl, onValueChange = { googlePayUrl = it }, label = { Text("Lien paiement Google Pay") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }


        item {
            Spacer(Modifier.height(4.dp))
            Text("Paramètres & Notifications Slack", style = MaterialTheme.typography.titleMedium)
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Mode invité autorisé", modifier = Modifier.weight(1f))
                Switch(checked = guestModeEnabled, onCheckedChange = { guestModeEnabled = it })
            }
        }
        item {
            OutlinedTextField(
                value = slackChannelLabel,
                onValueChange = { slackChannelLabel = it },
                label = { Text("Canal Slack (ex: #ha-gaming-alerts)") },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Note : l'URL secrète du Webhook Slack doit rester côté Cloud Functions (jamais dans l'APK).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Alerte Slack : Nouveaux paiements", modifier = Modifier.weight(1f))
                    Switch(checked = slackPaymentsEnabled, onCheckedChange = { slackPaymentsEnabled = it })
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Alerte Slack : Nouveaux membres", modifier = Modifier.weight(1f))
                    Switch(checked = slackNewUsersEnabled, onCheckedChange = { slackNewUsersEnabled = it })
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Alerte Slack : Signalements / bugs", modifier = Modifier.weight(1f))
                    Switch(checked = slackReportsEnabled, onCheckedChange = { slackReportsEnabled = it })
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Alerte Slack : Nouveaux jeux", modifier = Modifier.weight(1f))
                    Switch(checked = slackNewGamesEnabled, onCheckedChange = { slackNewGamesEnabled = it })
                }
            }
        }

        item {
            Button(
                onClick = {
                    val cleanedBadges = badgeTiers
                        .filter { it.title.isNotBlank() }
                        .map { it.copy(title = it.title.trim()) }
                        .sortedBy { it.minPoints }
                        .ifEmpty { defaultBadgeTiers() }

                    onSaveConfig(
                        initialConfig.copy(
                            playStoreUrl = playStoreUrl.trim(),
                            appStoreUrl = appStoreUrl.trim(),
                            whatsappUrl = whatsappUrl.trim(),
                            whatsappChannelUrl = whatsappChannelUrl.trim(),
                            facebookUrl = facebookUrl.trim(),
                            telegramUrl = telegramUrl.trim(),
                            youtubeUrl = youtubeUrl.trim(),
                            tiktokUrl = tiktokUrl.trim(),
                            discordUrl = discordUrl.trim(),
                            instagramUrl = instagramUrl.trim(),
                            supportEmail = supportEmail.trim(),
                            bankName = "",
                            bankAccountHolder = "",
                            bankIban = "",
                            orangeMoneyNumber = orangeMoneyNumber.trim(),
                            orangeMoneyUssd = orangeMoneyUssd.trim(),
                            mtnMomoNumber = mtnMomoNumber.trim(),
                            mtnMomoUssd = mtnMomoUssd.trim(),
                            moovMoneyNumber = moovMoneyNumber.trim(),
                            moovMoneyUssd = moovMoneyUssd.trim(),
                            waveNumber = waveNumber.trim(),
                            wavePaymentUrl = wavePaymentUrl.trim(),
                            paypalPaymentUrl = paypalPaymentUrl.trim(),
                            cardCheckoutUrl = cardCheckoutUrl.trim(),
                            googlePayUrl = googlePayUrl.trim(),
                            guestModeEnabled = guestModeEnabled,
                            slackChannelLabel = slackChannelLabel.trim(),
                            slackPaymentsEnabled = slackPaymentsEnabled,
                            slackNewUsersEnabled = slackNewUsersEnabled,
                            slackReportsEnabled = slackReportsEnabled,
                            slackNewGamesEnabled = slackNewGamesEnabled,
                            adsEnabled = adsEnabled,
                            adNetworkProvider = "ADMOB",
                            admobBannerUnitId = admobBannerUnitId.trim().ifBlank { AdNetworkManager.DEFAULT_ADMOB_BANNER_UNIT_ID },
                            adsterraEnabled = adsterraEnabled,
                            adsterraBannerCode = adsterraBannerCode.trim(),
                            adsterraNativeBannerCode = adsterraNativeBannerCode.trim(),
                            adsterraSocialBarCode = adsterraSocialBarCode.trim(),
                            adsterraPopunderCode = adsterraPopunderCode.trim(),
                            adsterraDirectLinkUrl = adsterraDirectLinkUrl.trim(),
                            adsterraRedirectOnClick = adsterraRedirectOnClick,
                            monetagEnabled = monetagEnabled,
                            monetagBannerCode = monetagBannerCode.trim(),
                            monetagNativeBannerCode = monetagNativeBannerCode.trim(),
                            monetagSocialBarCode = monetagSocialBarCode.trim(),
                            monetagPopunderCode = monetagPopunderCode.trim(),
                            monetagDirectLinkUrl = monetagDirectLinkUrl.trim(),
                            monetagRedirectOnClick = monetagRedirectOnClick,
                            updateEnabled = updateEnabled,
                            recommendedVersion = recommendedVersion.trim().ifBlank { "2.9.17" },
                            updateUrl = updateUrl.trim(),
                            updateMessageMode = updateMessageMode,
                            updateCustomMessage = updateCustomMessage.trim(),
                            hiddenSocialPlatforms = hiddenSocialPlatforms,
                            customSocialLinks = customSocialLinks,
                            pointsDailyOpen = pointsDailyOpenStr.toLongOrNull() ?: initialConfig.pointsDailyOpen,
                            pointsLikeGame = pointsLikeGameStr.toLongOrNull() ?: initialConfig.pointsLikeGame,
                            pointsShareGame = pointsShareGameStr.toLongOrNull() ?: initialConfig.pointsShareGame,
                            pointsFavoriteGame = pointsFavoriteGameStr.toLongOrNull() ?: initialConfig.pointsFavoriteGame,
                            pointsDownloadGame = pointsDownloadGameStr.toLongOrNull() ?: initialConfig.pointsDownloadGame,
                            pointsReviewGame = pointsReviewGameStr.toLongOrNull() ?: initialConfig.pointsReviewGame,
                            pointsForumPost = pointsForumPostStr.toLongOrNull() ?: initialConfig.pointsForumPost,
                            dailyLimitLikes = (dailyLimitLikesStr.toLongOrNull() ?: initialConfig.dailyLimitLikes).coerceIn(0L, 10_000L),
                            dailyLimitShares = (dailyLimitSharesStr.toLongOrNull() ?: initialConfig.dailyLimitShares).coerceIn(0L, 10_000L),
                            dailyLimitAiQuestions = (dailyLimitAiQuestionsStr.toLongOrNull() ?: initialConfig.dailyLimitAiQuestions).coerceIn(0L, 10_000L),
                            dailyLimitFavorites = (dailyLimitFavoritesStr.toLongOrNull() ?: initialConfig.dailyLimitFavorites).coerceIn(0L, 10_000L),
                            dailyLimitDownloads = (dailyLimitDownloadsStr.toLongOrNull() ?: initialConfig.dailyLimitDownloads).coerceIn(0L, 10_000L),
                            dailyLimitVisits = (dailyLimitVisitsStr.toLongOrNull() ?: initialConfig.dailyLimitVisits).coerceIn(0L, 10_000L),
                            dailyLimitAppMinutes = (dailyLimitAppMinutesStr.toLongOrNull() ?: initialConfig.dailyLimitAppMinutes).coerceIn(0L, 1_440L),
                            badgeTiers = cleanedBadges,
                            customPlayModes = customPlayModes,
                            customGenres = customGenres,
                            customPlatforms = customPlatforms
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_save_config_button")
            ) {
                Icon(Icons.Rounded.Save, null)
                Spacer(Modifier.width(8.dp))
                Text("Enregistrer la configuration")
            }
        }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminSourceChipEditorCard(
    title: String,
    items: List<String>,
    inputValue: String,
    inputLabel: String,
    onInputChange: (String) -> Unit,
    onAddItem: () -> Unit,
    onRemoveItem: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (items.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items.forEach { item ->
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = 2.dp)
                            ) {
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(onClick = { onRemoveItem(item) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Retirer $item",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputValue,
                    onValueChange = onInputChange,
                    label = { Text(inputLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onAddItem,
                    enabled = inputValue.trim().isNotEmpty()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Ajouter", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
