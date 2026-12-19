package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppReport
import com.example.model.ForumPost
import com.example.model.GameItem
import com.example.model.LeaderboardEntry
import com.example.model.NewsArticle
import com.example.model.PaymentProvider
import com.example.model.PaymentStatus
import com.example.model.ReportStatus
import com.example.model.StoreItem
import com.example.model.StoreItemType
import com.example.model.SubscriptionPayment
import com.example.model.TutorialItem
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.ui.theme.VipGold
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class AdminKpiItem(
    val value: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color? = null
)

private data class ActiveWindowStat(
    val title: String,
    val total: Int,
    val visitors: Int,
    val members: Int
)

@Composable
fun AdminStatsSection(
    games: List<GameItem>,
    users: List<UserProfile>,
    payments: List<SubscriptionPayment>,
    newsList: List<NewsArticle>,
    tutorials: List<TutorialItem>,
    reports: List<AppReport>,
    posts: List<ForumPost>,
    storeItems: List<StoreItem>,
    leaderboard: List<LeaderboardEntry>,
    onSeedCatalog: () -> Unit
) {
    val nowMs = remember(users, posts, payments, games) { System.currentTimeMillis() }

    val analytics = remember(games, users, payments, newsList, tutorials, reports, posts, storeItems, leaderboard) {
        val fiveMinMs = 5L * 60L * 1000L
        val oneHourMs = 60L * 60L * 1000L
        val oneDayMs = 24L * 60L * 60L * 1000L
        val sevenDaysMs = 7L * oneDayMs
        val thirtyDaysMs = 30L * oneDayMs

        fun UserProfile.lastSeenMs(): Long =
            updatedAt?.toDate()?.time ?: createdAt?.toDate()?.time ?: 0L

        fun UserProfile.isVisitor(): Boolean = email.isBlank()

        fun windowStat(title: String, windowMs: Long): ActiveWindowStat {
            val active = users.filter { u ->
                val seen = u.lastSeenMs()
                seen > 0L && (nowMs - seen) <= windowMs
            }
            val visitors = active.count { it.isVisitor() }
            val members = active.size - visitors
            return ActiveWindowStat(title, active.size, visitors, members)
        }

        val activeWindows = listOf(
            windowStat("Actifs il y a 5 min", fiveMinMs),
            windowStat("Actifs dernière heure", oneHourMs),
            windowStat("Actifs 24 h", oneDayMs),
            windowStat("Actifs 7 jours", sevenDaysMs)
        )

        val membersList = users.filter { !it.isVisitor() }
        val visitorsList = users.filter { it.isVisitor() }
        val activeMembersPeriod = membersList.count { (nowMs - it.lastSeenMs()) <= thirtyDaysMs }
        val newMembersCount = membersList.count {
            val created = it.createdAt?.toDate()?.time ?: 0L
            created > 0L && (nowMs - created) <= sevenDaysMs
        }

        val totalViews = games.sumOf { it.viewsCount } +
            newsList.sumOf { it.viewsCount } +
            tutorials.sumOf { it.viewsCount } +
            posts.sumOf { it.viewsCount }
        val totalLikes = games.sumOf { it.likesCount } + posts.sumOf { it.likesCount }
        val totalShares = games.sumOf { it.sharesCount }
        val totalDownloads = games.sumOf { it.downloadCount } + storeItems.sumOf { it.downloadCount }
        val totalPointsDistributed = maxOf(
            leaderboard.sumOf { it.points },
            users.sumOf { it.bonusPoints }
        )
        val emulatorsCount = storeItems.count { it.resolvedItemType() == StoreItemType.EMULATOR }
        val appsCount = storeItems.count { it.resolvedItemType() == StoreItemType.APP }

        val pendingPayments = payments.count { it.resolvedStatus() == PaymentStatus.PENDING }
        val pendingBank = payments.count {
            it.resolvedStatus() == PaymentStatus.PENDING && it.resolvedProvider() == PaymentProvider.BANK_TRANSFER
        }
        val openReports = reports.count { it.resolvedStatus() == ReportStatus.OPEN }
        val confirmedRevenue = payments.filter { it.resolvedStatus() == PaymentStatus.CONFIRMED }.sumOf { it.amountFcfa }
        val activeVipUsers = users.count { it.resolvedTier() != VipTier.FREE }

        val allTimestamps = buildList {
            users.forEach { u ->
                u.createdAt?.toDate()?.let { add(it) }
                u.updatedAt?.toDate()?.let { add(it) }
            }
            games.forEach { g ->
                g.createdAt?.toDate()?.let { add(it) }
                g.updatedAt?.toDate()?.let { add(it) }
            }
            newsList.forEach { it.createdAt?.toDate()?.let { d -> add(d) } }
            tutorials.forEach { it.createdAt?.toDate()?.let { d -> add(d) } }
            posts.forEach { p ->
                p.createdAt?.toDate()?.let { add(it) }
                p.updatedAt?.toDate()?.let { add(it) }
            }
            payments.forEach { it.createdAt?.toDate()?.let { d -> add(d) } }
            reports.forEach { it.createdAt?.toDate()?.let { d -> add(d) } }
        }

        // 24 hours bucket (0..23)
        val hourlyCounts = IntArray(24)
        val weekdayCounts = IntArray(7) // 0 = Lun ... 6 = Dim
        val cal = Calendar.getInstance()
        allTimestamps.forEach { d ->
            cal.time = d
            val hour = cal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
            hourlyCounts[hour]++
            val dow = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                else -> 6
            }
            weekdayCounts[dow]++
        }

        // Last 14 days labels and buckets
        val dayKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayLabelFmt = SimpleDateFormat("MM/dd", Locale.US)
        val dayKeys = mutableListOf<String>()
        val dayLabels = mutableListOf<String>()
        val dayCal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -13)
        }
        repeat(14) {
            dayKeys.add(dayKeyFmt.format(dayCal.time))
            dayLabels.add(dayLabelFmt.format(dayCal.time))
            dayCal.add(Calendar.DAY_OF_YEAR, 1)
        }
        val dailyActivityCounts = IntArray(14)
        val dailyNewMembersCounts = IntArray(14)
        val dailyPointsCounts = LongArray(14)

        allTimestamps.forEach { d ->
            val idx = dayKeys.indexOf(dayKeyFmt.format(d))
            if (idx in 0..13) dailyActivityCounts[idx]++
        }
        users.forEach { u ->
            u.createdAt?.toDate()?.let { d ->
                val idx = dayKeys.indexOf(dayKeyFmt.format(d))
                if (idx in 0..13) dailyNewMembersCounts[idx]++
            }
        }
        if (leaderboard.isNotEmpty()) {
            leaderboard.forEach { entry ->
                val d = entry.updatedAt?.toDate() ?: Date(nowMs)
                val idx = dayKeys.indexOf(dayKeyFmt.format(d))
                if (idx in 0..13) {
                    dailyPointsCounts[idx] += entry.points
                } else {
                    dailyPointsCounts[13] += entry.points
                }
            }
        } else {
            users.forEach { u ->
                val d = u.updatedAt?.toDate() ?: u.createdAt?.toDate() ?: Date(nowMs)
                val idx = dayKeys.indexOf(dayKeyFmt.format(d))
                if (idx in 0..13) {
                    dailyPointsCounts[idx] += u.bonusPoints
                } else {
                    dailyPointsCounts[13] += u.bonusPoints
                }
            }
        }

        // Also seed daily activity visual baseline with latest views proportion if all stamps are concentrated today
        if (totalViews > 0L && dailyActivityCounts.sum() == 0) {
            dailyActivityCounts[13] = totalViews.toInt().coerceAtLeast(1)
        }

        StatsSnapshot(
            activeWindows = activeWindows,
            membersCount = membersList.size,
            activeMembersCount = activeMembersPeriod,
            visitorsCount = visitorsList.size.coerceAtLeast(activeWindows[3].visitors),
            newMembersCount = newMembersCount,
            publishedGames = games.size,
            publishedNews = newsList.size,
            totalViews = totalViews,
            totalLikes = totalLikes,
            totalShares = totalShares,
            totalDownloads = totalDownloads,
            totalPoints = totalPointsDistributed,
            emulatorsCount = emulatorsCount,
            appsCount = appsCount,
            activeVipUsers = activeVipUsers,
            tutorialsCount = tutorials.size,
            postsCount = posts.size,
            pendingPayments = pendingPayments,
            pendingBank = pendingBank,
            openReports = openReports,
            confirmedRevenue = confirmedRevenue,
            hourlyCounts = hourlyCounts.toList(),
            weekdayCounts = weekdayCounts.toList(),
            dayLabels = dayLabels,
            dailyActivityCounts = dailyActivityCounts.toList(),
            dailyNewMembersCounts = dailyNewMembersCounts.toList(),
            dailyPointsCounts = dailyPointsCounts.map { it.toInt().coerceAtLeast(0) }
        )
    }

    val kpiCards = remember(analytics) {
        listOf(
            AdminKpiItem(analytics.membersCount.toString(), "Membres", Icons.Rounded.Group),
            AdminKpiItem(analytics.activeMembersCount.toString(), "Membres actifs", Icons.Rounded.Bolt),
            AdminKpiItem(analytics.visitorsCount.toString(), "Visiteurs (période)", Icons.Rounded.Visibility),
            AdminKpiItem(analytics.newMembersCount.toString(), "Nouveaux membres", Icons.Rounded.PersonAdd),
            AdminKpiItem(analytics.publishedGames.toString(), "Jeux publiés", Icons.Rounded.SportsEsports),
            AdminKpiItem(analytics.publishedNews.toString(), "Actualités", Icons.Rounded.Newspaper),
            AdminKpiItem(analytics.totalViews.toString(), "Vues", Icons.Rounded.Visibility),
            AdminKpiItem(analytics.totalLikes.toString(), "J'aime", Icons.Rounded.FavoriteBorder),
            AdminKpiItem(analytics.totalShares.toString(), "Partages", Icons.Rounded.Share),
            AdminKpiItem(analytics.totalDownloads.toString(), "Téléchargements", Icons.Rounded.Download),
            AdminKpiItem(analytics.totalPoints.toString(), "Points distribués", Icons.Rounded.EmojiEvents, VipGold),
            AdminKpiItem(analytics.emulatorsCount.toString(), "Émul. / BIOS / Firm.", Icons.Rounded.Widgets),
            AdminKpiItem(analytics.appsCount.toString(), "Applications", Icons.Rounded.Apps),
            AdminKpiItem(analytics.activeVipUsers.toString(), "Membres VIP", Icons.Rounded.WorkspacePremium, VipGold),
            AdminKpiItem(analytics.tutorialsCount.toString(), "Tutoriels", Icons.Rounded.MenuBook),
            AdminKpiItem(analytics.postsCount.toString(), "Sujets Forum", Icons.Rounded.Forum),
            AdminKpiItem(
                "${analytics.pendingPayments} (${analytics.pendingBank} vir.)",
                "Paie en attente",
                Icons.Rounded.Payments
            ),
            AdminKpiItem(analytics.openReports.toString(), "Signalements ouverts", Icons.Rounded.ReportProblem)
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_stats_list")
    ) {
        item {
            Text(
                text = "Statistiques en temps réel",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // 1. Active Presence Strip (5m / 1h / 24h / 7j)
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 600.dp) 4 else 2
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    analytics.activeWindows.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { win ->
                                ActiveWindowCard(
                                    stat = win,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 2. Revenue Highlight Tile
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, VipGold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Revenus confirmés (VIP)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${analytics.confirmedRevenue} FCFA",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = VipGold
                        )
                    }
                    Surface(
                        color = VipGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = "Revenus confirmés",
                            tint = VipGold,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(24.dp)
                        )
                    }
                }
            }
        }

        // 3. KPI Grid (all metrics from Image 1)
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = when {
                    maxWidth >= 700.dp -> 4
                    maxWidth >= 460.dp -> 3
                    else -> 2
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    kpiCards.chunked(columns).forEach { rowCards ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowCards.forEach { card ->
                                KpiGridCard(
                                    item = card,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowCards.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 4. Charts (all 5 charts from Image 2)
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Analytique d'activité",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Chart 1: Heures de pointe (24h)
        item {
            val peakHourIdx = analytics.hourlyCounts.indices.maxByOrNull { analytics.hourlyCounts[it] } ?: 20
            val peakCount = analytics.hourlyCounts.getOrNull(peakHourIdx) ?: 0
            val nextHour = (peakHourIdx + 1) % 24
            BarChartCard(
                title = "Heures de pointe",
                badgeText = "Pic : ${peakHourIdx}h-${nextHour}h ($peakCount actions)",
                footerText = "Heures affichées en heure locale.",
                leadingIcon = Icons.Rounded.Schedule,
                values = analytics.hourlyCounts,
                highlightIndex = peakHourIdx,
                axisLabels = (0..23).map { h -> if (h % 3 == 0) "$h" else "" }
            )
        }

        // Chart 2: Jours les plus actifs
        item {
            val dayNamesFull = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
            val dayNamesShort = listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")
            val peakDayIdx = analytics.weekdayCounts.indices.maxByOrNull { analytics.weekdayCounts[it] } ?: 0
            BarChartCard(
                title = "Jours les plus actifs",
                badgeText = dayNamesFull.getOrElse(peakDayIdx) { "Lundi" },
                footerText = null,
                leadingIcon = null,
                values = analytics.weekdayCounts,
                highlightIndex = peakDayIdx,
                axisLabels = dayNamesShort
            )
        }

        // Chart 3: Activité quotidienne (vues)
        item {
            val peakIdx = analytics.dailyActivityCounts.indices.maxByOrNull { analytics.dailyActivityCounts[it] } ?: 13
            val sparseLabels = analytics.dayLabels.mapIndexed { idx, lbl ->
                if (idx == 0 || idx == 4 || idx == 8 || idx == 13) lbl else ""
            }
            BarChartCard(
                title = "Activité quotidienne (vues)",
                badgeText = "${analytics.totalViews} vues",
                footerText = null,
                leadingIcon = null,
                values = analytics.dailyActivityCounts,
                highlightIndex = peakIdx,
                axisLabels = sparseLabels
            )
        }

        // Chart 4: Nouveaux membres
        item {
            val peakIdx = analytics.dailyNewMembersCounts.indices.maxByOrNull { analytics.dailyNewMembersCounts[it] } ?: 13
            val sparseLabels = analytics.dayLabels.mapIndexed { idx, lbl ->
                if (idx == 0 || idx == 4 || idx == 8 || idx == 13) lbl else ""
            }
            BarChartCard(
                title = "Nouveaux membres",
                badgeText = "${analytics.membersCount} total",
                footerText = null,
                leadingIcon = null,
                values = analytics.dailyNewMembersCounts,
                highlightIndex = peakIdx,
                axisLabels = sparseLabels
            )
        }

        // Chart 5: Points distribués
        item {
            val peakIdx = analytics.dailyPointsCounts.indices.maxByOrNull { analytics.dailyPointsCounts[it] } ?: 13
            val sparseLabels = analytics.dayLabels.mapIndexed { idx, lbl ->
                if (idx == 0 || idx == 4 || idx == 8 || idx == 13) lbl else ""
            }
            BarChartCard(
                title = "Points distribués",
                badgeText = "${analytics.totalPoints} pts",
                footerText = null,
                leadingIcon = null,
                values = analytics.dailyPointsCounts,
                highlightIndex = peakIdx,
                axisLabels = sparseLabels
            )
        }

        if (games.isEmpty() || tutorials.isEmpty()) {
            item {
                Button(
                    onClick = onSeedCatalog,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Initialiser / compléter le catalogue (10 plateformes + tutos)")
                }
            }
        }
    }
}

@Composable
private fun ActiveWindowCard(
    stat: ActiveWindowStat,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stat.title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stat.total.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${stat.visitors} visiteurs · ${stat.members} membres",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KpiGridCard(
    item: AdminKpiItem,
    modifier: Modifier = Modifier
) {
    val iconColor = item.accent ?: MaterialTheme.colorScheme.primary
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = item.accent ?: MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BarChartCard(
    title: String,
    badgeText: String,
    footerText: String?,
    leadingIcon: ImageVector?,
    values: List<Int>,
    highlightIndex: Int,
    axisLabels: List<String>
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val regularBarColor = primaryColor.copy(alpha = 0.44f)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val maxVal = (values.maxOrNull() ?: 0).coerceAtLeast(1)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryColor
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                val count = values.size.coerceAtLeast(1)
                val gapPx = if (count > 16) 4.dp.toPx() else 8.dp.toPx()
                val totalGap = gapPx * (count - 1)
                val barWidth = ((size.width - totalGap) / count).coerceAtLeast(4f)
                val minBarHeight = 8.dp.toPx()
                val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                values.forEachIndexed { idx, value ->
                    val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                    val barHeight = if (value <= 0) {
                        minBarHeight
                    } else {
                        (size.height * ratio).coerceAtLeast(minBarHeight)
                    }
                    val left = idx * (barWidth + gapPx)
                    val top = size.height - barHeight
                    val barColor = when {
                        value <= 0 -> trackColor
                        idx == highlightIndex -> primaryColor
                        else -> regularBarColor
                    }
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = corner
                    )
                }
            }

            if (axisLabels.any { it.isNotEmpty() }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    axisLabels.forEach { label ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (label.isNotEmpty()) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (!footerText.isNullOrBlank()) {
                Text(
                    text = footerText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private data class StatsSnapshot(
    val activeWindows: List<ActiveWindowStat>,
    val membersCount: Int,
    val activeMembersCount: Int,
    val visitorsCount: Int,
    val newMembersCount: Int,
    val publishedGames: Int,
    val publishedNews: Int,
    val totalViews: Long,
    val totalLikes: Long,
    val totalShares: Long,
    val totalDownloads: Long,
    val totalPoints: Long,
    val emulatorsCount: Int,
    val appsCount: Int,
    val activeVipUsers: Int,
    val tutorialsCount: Int,
    val postsCount: Int,
    val pendingPayments: Int,
    val pendingBank: Int,
    val openReports: Int,
    val confirmedRevenue: Long,
    val hourlyCounts: List<Int>,
    val weekdayCounts: List<Int>,
    val dayLabels: List<String>,
    val dailyActivityCounts: List<Int>,
    val dailyNewMembersCounts: List<Int>,
    val dailyPointsCounts: List<Int>
)
