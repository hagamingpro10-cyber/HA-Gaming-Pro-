package com.example.ui.store

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.tr
import com.example.core.trDynamic
import com.example.model.AppPublicConfig
import com.example.model.StoreItem
import com.example.model.StoreItemType
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GameCoverImage
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.TierBadge
import com.example.ui.theme.VipGold
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreSheet(
    storeState: UiState<List<StoreItem>>,
    userProfile: UserProfile?,
    appConfig: AppPublicConfig,
    isGuest: Boolean,
    onRequireAuth: () -> Unit,
    onRecordStoreDownload: (StoreItem) -> Unit,
    onProposeAddition: (String) -> Unit,
    onRedeemPromoCode: suspend (String) -> Result<String>,
    onOpenVip: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember { mutableStateOf(StoreItemType.APP) }
    var searchQuery by remember { mutableStateOf("") }
    var showProposalDialog by remember { mutableStateOf(false) }
    var proposalText by remember { mutableStateOf("") }
    var promoCodeInput by remember { mutableStateOf("") }
    var promoBusy by remember { mutableStateOf(false) }
    var promoResultMessage by remember { mutableStateOf<String?>(null) }

    val userTier = userProfile?.resolvedTier() ?: VipTier.FREE

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .testTag("store_sheet")
        ) {
            // Header: "Store" + "Proposer un ajout" + close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Store"),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = tr("Applications et émulateurs conseillés par l'équipe HA Gaming Pro."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = {
                        if (isGuest) onRequireAuth()
                        else showProposalDialog = true
                    }
                ) {
                    Icon(Icons.Rounded.AddCircleOutline, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Proposer un ajout"), style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Fermer"))
                }
            }

            // Filter Pills: "Applications" & "Émulateurs"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StoreItemType.entries.forEach { type ->
                    val selected = selectedType == type
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(50),
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedType = type }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (type == StoreItemType.APP) Icons.Rounded.Apps else Icons.Rounded.Memory,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(tr(type.label), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(tr("Rechercher dans le store...")) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .testTag("store_search_input")
            )

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                when (storeState) {
                    is UiState.Loading -> item { LoadingStateBox() }
                    is UiState.Error -> item { ErrorStateCard(storeState.message) }
                    is UiState.Success -> {
                        val filtered = storeState.data.filter { item ->
                            val matchesType = item.resolvedItemType() == selectedType
                            val q = searchQuery.trim()
                            val matchesQ = q.isEmpty() ||
                                item.title.contains(q, true) ||
                                item.description.contains(q, true) ||
                                item.developer.contains(q, true)
                            matchesType && matchesQ
                        }
                        if (filtered.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Storefront,
                                    title = tr("Rien dans cette catégorie pour le moment."),
                                    subtitle = tr("L'équipe ajoute régulièrement de nouvelles applications et de nouveaux émulateurs.")
                                )
                            }
                        } else {
                            itemsIndexed(filtered, key = { _, it -> it.id }) { _, item ->
                                val required = item.resolvedRequiredTier()
                                val hasAccess = !isGuest && userTier.rank >= required.rank
                                StoreItemCard(
                                    item = item,
                                    hasAccess = hasAccess,
                                    isGuest = isGuest,
                                    onDownloadClick = {
                                        if (isGuest) {
                                            onRequireAuth()
                                        } else if (!hasAccess) {
                                            onOpenVip()
                                        } else {
                                            onRecordStoreDownload(item)
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.downloadUrl)))
                                            }.onFailure {
                                                Toast.makeText(context, "Lien invalide.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Code Promo section in Store
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ConfirmationNumber, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Activer un code promo"), style = MaterialTheme.typography.titleSmall)
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = promoCodeInput,
                                    onValueChange = { promoCodeInput = it.uppercase() },
                                    placeholder = { Text("Ex: HAGAMING100") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        if (isGuest) {
                                            onRequireAuth()
                                        } else if (promoCodeInput.isNotBlank() && !promoBusy) {
                                            promoBusy = true
                                            scope.launch {
                                                val res = onRedeemPromoCode(promoCodeInput)
                                                promoResultMessage = res.fold(
                                                    onSuccess = { msg ->
                                                        promoCodeInput = ""
                                                        msg
                                                    },
                                                    onFailure = { it.localizedMessage ?: "Code invalide." }
                                                )
                                                promoBusy = false
                                            }
                                        }
                                    },
                                    enabled = !promoBusy && (isGuest || promoCodeInput.isNotBlank())
                                ) {
                                    Text(if (promoBusy) "..." else tr("Valider"))
                                }
                            }
                            promoResultMessage?.let { msg ->
                                Text(
                                    text = trDynamic(msg),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Pass VIP & Official Store links
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, null, tint = VipGold)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr("Pass VIP H.A Gaming Pro"), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Standard 500 FCFA • Premium 2 000 FCFA • Plus Max 10 000 FCFA",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = {
                                onDismiss()
                                onOpenVip()
                            }) {
                                Text(tr("Voir"))
                            }
                        }
                    }
                }

                if (appConfig.playStoreUrl.isNotBlank() || appConfig.appStoreUrl.isNotBlank()) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (appConfig.playStoreUrl.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(appConfig.playStoreUrl)))
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Play Store") }
                            }
                            if (appConfig.appStoreUrl.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(appConfig.appStoreUrl)))
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("App Store") }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showProposalDialog) {
        AlertDialog(
            onDismissRequest = { showProposalDialog = false },
            title = { Text(tr("Proposer une app ou émulateur")) },
            text = {
                OutlinedTextField(
                    value = proposalText,
                    onValueChange = { proposalText = it },
                    label = { Text(tr("Nom de l'app / émulateur et lien conseillé")) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onProposeAddition(proposalText)
                        proposalText = ""
                        showProposalDialog = false
                    },
                    enabled = proposalText.trim().length >= 3
                ) { Text(tr("Envoyer")) }
            },
            dismissButton = {
                TextButton(onClick = { showProposalDialog = false }) { Text(tr("Annuler")) }
            }
        )
    }
}

@Composable
private fun StoreItemCard(
    item: StoreItem,
    hasAccess: Boolean,
    isGuest: Boolean,
    onDownloadClick: () -> Unit
) {
    val requiredTier = item.resolvedRequiredTier()
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GameCoverImage(
                    imageKey = item.iconImageKey,
                    contentDescription = item.title,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = trDynamic(item.title),
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (requiredTier != VipTier.FREE) {
                            Spacer(Modifier.width(6.dp))
                            TierBadge(tier = requiredTier)
                        }
                    }
                    Text(
                        text = "${item.developer} • ${item.version} • ${item.fileSize}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = trDynamic(item.compatibility),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = trDynamic(item.description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.downloadCount} ${tr("téléchargements")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onDownloadClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasAccess || requiredTier == VipTier.FREE) MaterialTheme.colorScheme.primary else VipGold,
                        contentColor = if (hasAccess || requiredTier == VipTier.FREE) Color.White else Color(0xFF050912)
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (hasAccess || requiredTier == VipTier.FREE) Icons.Rounded.Download else Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            isGuest -> tr("Connexion")
                            !hasAccess -> tr(requiredTier.label)
                            else -> tr("Installer")
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
