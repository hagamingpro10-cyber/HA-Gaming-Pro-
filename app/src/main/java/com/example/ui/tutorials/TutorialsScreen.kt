package com.example.ui.tutorials

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppStrings
import com.example.core.YouTubeHelper
import com.example.core.tr
import com.example.core.trDynamic
import com.example.model.TutorialCategory
import com.example.model.TutorialItem
import com.example.model.UiState
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GameCoverImage
import com.example.ui.components.InAppYouTubePlayerDialog
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.formatTimestamp

@Composable
fun TutorialsScreen(
    tutorialsState: UiState<List<TutorialItem>>,
    initialTutorial: TutorialItem? = null,
    onConsumeInitialTutorial: () -> Unit = {},
    onOpenTutorial: (TutorialItem) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var selectedCategory by remember { mutableStateOf<TutorialCategory?>(null) }
    var query by remember { mutableStateOf("") }
    var activeTutorial by remember { mutableStateOf(initialTutorial) }

    LaunchedEffect(initialTutorial?.id) {
        if (initialTutorial != null) {
            activeTutorial = initialTutorial
            onConsumeInitialTutorial()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tutorials_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Movie,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.tutorialsTitle,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = tr("Bannières vidéo et guides d'installation pas-à-pas"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        TutorialsContentBody(
            tutorialsState = tutorialsState,
            selectedCategory = selectedCategory,
            query = query,
            onSelectCategory = { selectedCategory = it },
            onQueryChange = { query = it },
            onOpenTutorial = { activeTutorial = it },
            modifier = Modifier.weight(1f)
        )
    }

    val currentTut = activeTutorial
    if (currentTut != null) {
        TutorialReaderSheet(
            tutorial = currentTut,
            onViewed = { onOpenTutorial(currentTut) },
            onDismiss = { activeTutorial = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialsSheet(
    tutorialsState: UiState<List<TutorialItem>>,
    initialTutorial: TutorialItem? = null,
    onOpenTutorial: (TutorialItem) -> Unit = {},
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf<TutorialCategory?>(null) }
    var query by remember { mutableStateOf("") }
    var activeTutorial by remember(initialTutorial) { mutableStateOf(initialTutorial) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.School, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = strings.tutorialsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("tutorials_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Fermer"))
                }
            }

            TutorialsContentBody(
                tutorialsState = tutorialsState,
                selectedCategory = selectedCategory,
                query = query,
                onSelectCategory = { selectedCategory = it },
                onQueryChange = { query = it },
                onOpenTutorial = { activeTutorial = it },
                modifier = Modifier.weight(1f)
            )
        }
    }

    val currentTut = activeTutorial
    if (currentTut != null) {
        TutorialReaderSheet(
            tutorial = currentTut,
            onViewed = { onOpenTutorial(currentTut) },
            onDismiss = { activeTutorial = null }
        )
    }
}

@Composable
private fun TutorialsContentBody(
    tutorialsState: UiState<List<TutorialItem>>,
    selectedCategory: TutorialCategory?,
    query: String,
    onSelectCategory: (TutorialCategory?) -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenTutorial: (TutorialItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text(tr("Rechercher un tutoriel...")) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("tutorials_search_input")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryPill(tr("Tout"), selectedCategory == null, { onSelectCategory(null) })
            TutorialCategory.entries.forEach { cat ->
                CategoryPill(tr(cat.label), selectedCategory == cat, { onSelectCategory(cat) })
            }
        }

        when (tutorialsState) {
            is UiState.Loading -> LoadingStateBox()
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(trDynamic(tutorialsState.message)) }
            is UiState.Success -> {
                val filtered = remember(tutorialsState.data, selectedCategory, query) {
                    tutorialsState.data.filter { tut ->
                        val matchesCat = selectedCategory == null || tut.resolvedCategory() == selectedCategory
                        val q = query.trim()
                        val matchesQ = q.isEmpty() ||
                            tut.title.contains(q, ignoreCase = true) ||
                            tut.description.contains(q, ignoreCase = true)
                        matchesCat && matchesQ
                    }
                }

                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.School,
                            title = tr("Aucun tutoriel trouvé"),
                            subtitle = tr("Sélectionnez une autre catégorie pour afficher nos guides complets.")
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(filtered, key = { _, tut -> tut.id }) { _, tut ->
                            TutorialCard(
                                tutorial = tut,
                                onClick = { onOpenTutorial(tut) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorialCard(
    tutorial: TutorialItem,
    onClick: () -> Unit
) {
    val bannerImageKey = remember(tutorial.youtubeUrl, tutorial.coverImageKey) {
        YouTubeHelper.resolveVideoBannerKey(tutorial.youtubeUrl, tutorial.coverImageKey)
    }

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
                    .height(190.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            ) {
                GameCoverImage(
                    imageKey = bannerImageKey,
                    fallbackImageKey = tutorial.coverImageKey,
                    contentDescription = tutorial.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF050912).copy(alpha = 0.18f),
                                    Color(0xFF050912).copy(alpha = 0.55f)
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
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = tr(tutorial.resolvedCategory().label),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (!tutorial.youtubeUrl.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.92f),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = tr("Vidéo du tutoriel"),
                                tint = Color(0xFF050912),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = trDynamic(tutorial.title),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = trDynamic(tutorial.description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("Par HA GAMING PRO"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = tr("Vues"),
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = tutorial.viewsCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF60A5FA)
                            )
                        }
                        Text(
                            text = formatTimestamp(tutorial.updatedAt ?: tutorial.createdAt),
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
private fun TutorialReaderSheet(
    tutorial: TutorialItem,
    onViewed: () -> Unit = {},
    onDismiss: () -> Unit
) {
    LaunchedEffect(tutorial.id) {
        onViewed()
    }
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val bannerImageKey = remember(tutorial.youtubeUrl, tutorial.coverImageKey) {
        YouTubeHelper.resolveVideoBannerKey(tutorial.youtubeUrl, tutorial.coverImageKey)
    }

    var activeVideoId by remember { mutableStateOf<String?>(null) }

    fun openVideoUrl() {
        val url = tutorial.youtubeUrl?.trim().orEmpty()
        if (url.isEmpty()) return
        val ytId = YouTubeHelper.extractYouTubeVideoId(url)
        if (!ytId.isNullOrBlank()) {
            activeVideoId = ytId
        } else {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }.onFailure {
                Toast.makeText(context, "Impossible d'ouvrir le lien vidéo.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = tr(tutorial.resolvedCategory().label),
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(MaterialTheme.shapes.large)
                    .clickable(enabled = !tutorial.youtubeUrl.isNullOrBlank()) { openVideoUrl() }
            ) {
                GameCoverImage(
                    imageKey = bannerImageKey,
                    fallbackImageKey = tutorial.coverImageKey,
                    contentDescription = tutorial.title,
                    modifier = Modifier.fillMaxSize()
                )
                if (!tutorial.youtubeUrl.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF050912).copy(alpha = 0.25f))
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = tr("Lire la vidéo"),
                                tint = Color(0xFF050912),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
            }

            Text(trDynamic(tutorial.title), style = MaterialTheme.typography.headlineSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tr("Mis à jour le")} ${formatTimestamp(tutorial.updatedAt ?: tutorial.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        text = "${tutorial.viewsCount} ${tr("Vues")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF60A5FA)
                    )
                }
            }

            if (!tutorial.youtubeUrl.isNullOrBlank()) {
                Button(
                    onClick = { openVideoUrl() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PlayCircleFilled, null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Regarder le tutoriel vidéo"))
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = trDynamic(tutorial.content),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    val playingVideoId = activeVideoId
    if (!playingVideoId.isNullOrBlank()) {
        InAppYouTubePlayerDialog(
            videoId = playingVideoId,
            title = trDynamic(tutorial.title),
            onDismiss = { activeVideoId = null }
        )
    }
}
