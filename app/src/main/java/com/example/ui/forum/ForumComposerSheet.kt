package com.example.ui.forum

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.ForumTopicType
import com.example.model.GameCategory
import com.example.model.GameItem
import com.example.model.VipTier
import com.example.ui.components.CategoryPill
import com.example.ui.theme.VipGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumComposerSheet(
    isAdmin: Boolean,
    userTier: VipTier,
    gamesCatalog: List<GameItem>,
    initialTopicType: ForumTopicType,
    savedDraft: Pair<String, String>,
    onSaveDraft: (String, String) -> Unit,
    onDismiss: () -> Unit,
    onOpenVip: () -> Unit,
    onSubmit: (
        title: String,
        content: String,
        topicType: ForumTopicType,
        platformTag: String,
        relatedGame: String,
        externalLink: String,
        pollQuestion: String,
        pollOptions: List<String>
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(savedDraft.first) }
    var content by remember { mutableStateOf(savedDraft.second) }
    var topicType by remember { mutableStateOf(initialTopicType) }
    var platformTag by remember { mutableStateOf(GameCategory.ANDROID.label) }
    var relatedGame by remember { mutableStateOf("") }
    var externalLink by remember { mutableStateOf("") }
    var includePoll by remember { mutableStateOf(false) }
    var pollQuestion by remember { mutableStateOf("") }
    var pollOpt1 by remember { mutableStateOf("") }
    var pollOpt2 by remember { mutableStateOf("") }
    var pollOpt3 by remember { mutableStateOf("") }
    var previewMode by remember { mutableStateOf(false) }

    val pickedImages = remember { mutableStateListOf<Uri>() }
    val pickedVideos = remember { mutableStateListOf<Uri>() }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris ->
        pickedImages.clear()
        pickedImages.addAll(uris.take(5))
    }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(2)
    ) { uris ->
        pickedVideos.clear()
        pickedVideos.addAll(uris.take(2))
    }

    LaunchedEffect(title, content) {
        onSaveDraft(title, content)
    }

    val allowedTopics = remember(isAdmin) {
        ForumTopicType.entries.filter { topic ->
            when (topic) {
                ForumTopicType.OFFICIAL_ANNOUNCEMENT -> isAdmin
                else -> true
            }
        }
    }

    val needsPremiumPlus = topicType == ForumTopicType.ADMIN_CONTACT &&
        !isAdmin && userTier == VipTier.FREE

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nouveau sujet",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { previewMode = !previewMode }) {
                    Icon(
                        imageVector = Icons.Rounded.Preview,
                        contentDescription = "Aperçu",
                        tint = if (previewMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fermer")
                }
            }

            // Topic selector
            Text("Catégorie de discussion", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allowedTopics.forEach { t ->
                    val topicLocked = t == ForumTopicType.ADMIN_CONTACT && !isAdmin && userTier == VipTier.FREE
                    CategoryPill(
                        label = if (topicLocked) "🔒 ${t.label}" else t.label,
                        selected = topicType == t,
                        onClick = {
                            if (topicLocked) {
                                Toast.makeText(
                                    context,
                                    "Contact avec l'administrateur réservé aux membres VIP (Standard, Premium, Premium Plus Max) !",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onOpenVip()
                            } else {
                                topicType = t
                            }
                        }
                    )
                }
            }

            if (needsPremiumPlus) {
                Surface(
                    color = VipGold.copy(alpha = 0.14f),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, VipGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "La catégorie « Contact avec Administrateur » est réservée aux membres VIP (Standard, Premium ou Premium Plus MAX).",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(onClick = onOpenVip) {
                            Text("Passer VIP")
                        }
                    }
                }
            }

            // Platform tag
            Text("Plateforme concernée", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GameCategory.entries.forEach { cat ->
                    CategoryPill(cat.label, platformTag == cat.label, { platformTag = cat.label })
                }
            }

            if (previewMode) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("APERÇU DU SUJET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(title.ifBlank { "(Sans titre)" }, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${topicType.label} • $platformTag" + if (relatedGame.isNotBlank()) " • $relatedGame" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(content.ifBlank { "(Contenu vide)" }, style = MaterialTheme.typography.bodyMedium)
                        if (includePoll && pollQuestion.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Sondage : $pollQuestion", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Titre du sujet (3 - 120 car.)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_post_title_input")
                )

                // Formatting + Emoji + @mention toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { content += " **texte** " }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.FormatBold, "Gras", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { content += " *italique* " }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.FormatItalic, "Italique", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { content += "\n• " }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.FormatListBulleted, "Liste", modifier = Modifier.size(18.dp))
                    }
                    listOf("🔥", "🎮", "⚡", "✅", "🙏", "@Admin").forEach { token ->
                        AssistChip(
                            onClick = { content += if (content.endsWith(" ") || content.isEmpty()) "$token " else " $token " },
                            label = { Text(token, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                OutlinedTextField(
                    value = content,
                    onValueChange = { if (it.length <= 3000) content = it },
                    label = { Text("Description détaillée (min 5 car.)") },
                    supportingText = { Text("${content.length} / 3000 caractères") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_post_content_input")
                )

                OutlinedTextField(
                    value = relatedGame,
                    onValueChange = { relatedGame = it },
                    label = { Text("Jeu concerné (optionnel)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (gamesCatalog.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        gamesCatalog.take(6).forEach { game ->
                            val shortName = game.title.substringBefore("—").trim()
                            AssistChip(
                                onClick = { relatedGame = shortName },
                                label = { Text(shortName, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = externalLink,
                    onValueChange = { externalLink = it },
                    label = { Text("Lien utile ou vidéo (optionnel)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Zero-permission Photo Picker for images (up to 5) & videos (up to 2)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Photos (${pickedImages.size}/5)", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            videoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.VideoLibrary, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Vidéos (${pickedVideos.size}/2)", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (pickedImages.isNotEmpty() || pickedVideos.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(pickedImages) { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = "Aperçu photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        }
                        items(pickedVideos) { _ ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(72.dp)
                            ) {
                                Icon(Icons.Rounded.VideoLibrary, "Vidéo sélectionnée", modifier = Modifier.padding(20.dp))
                            }
                        }
                    }
                    Text(
                        text = "Note : les médias sélectionnés s'affichent en aperçu local ; collez un lien public si vous souhaitez les héberger.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Poll toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { includePoll = !includePoll }
                ) {
                    Icon(Icons.Rounded.Poll, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (includePoll) "Masquer le sondage" else "+ Ajouter un sondage",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (includePoll) {
                    OutlinedTextField(
                        value = pollQuestion,
                        onValueChange = { pollQuestion = it },
                        label = { Text("Question du sondage") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pollOpt1,
                        onValueChange = { pollOpt1 = it },
                        label = { Text("Option 1") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pollOpt2,
                        onValueChange = { pollOpt2 = it },
                        label = { Text("Option 2") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pollOpt3,
                        onValueChange = { pollOpt3 = it },
                        label = { Text("Option 3 (optionnelle)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onSaveDraft(title, content) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Save, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Brouillon")
                }
                Button(
                    onClick = {
                        if (needsPremiumPlus) {
                            Toast.makeText(
                                context,
                                "Contact avec l'administrateur réservé aux membres VIP (Standard, Premium, Premium Plus Max) !",
                                Toast.LENGTH_SHORT
                            ).show()
                            onOpenVip()
                            return@Button
                        }
                        val pollOpts = if (includePoll) {
                            listOf(pollOpt1, pollOpt2, pollOpt3).map { it.trim() }.filter { it.isNotEmpty() }
                        } else emptyList()
                        onSubmit(
                            title,
                            content,
                            topicType,
                            platformTag,
                            relatedGame,
                            externalLink,
                            if (includePoll) pollQuestion else "",
                            pollOpts
                        )
                        onSaveDraft("", "")
                    },
                    enabled = !needsPremiumPlus && title.trim().length >= 3 && content.trim().length >= 5,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("forum_post_submit")
                ) {
                    Text("Publier le sujet")
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}
