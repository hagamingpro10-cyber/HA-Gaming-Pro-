package com.example.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.core.ImageImportHelper
import com.example.core.ImageImportPreset
import com.example.model.AppPublicConfig
import com.example.model.PromoCode
import com.example.model.PromoRewardType
import com.example.model.StoreItem
import com.example.model.StoreItemType
import com.example.model.VipTier
import com.example.model.WheelCatalog
import com.example.ui.components.CategoryPill
import com.example.ui.components.GameCoverImage
import com.example.ui.components.TierBadge
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AdminStoreTab(
    storeItems: List<StoreItem>,
    onSeedStoreAndPromos: () -> Unit,
    onSaveStoreItem: (
        existingId: String?,
        title: String,
        itemType: StoreItemType,
        developer: String,
        description: String,
        version: String,
        fileSize: String,
        compatibility: String,
        iconImageKey: String,
        downloadUrl: String,
        requiredTier: VipTier,
        featured: Boolean,
        published: Boolean
    ) -> Unit,
    onDeleteStoreItem: (String) -> Unit
) {
    var editingItem by remember { mutableStateOf<StoreItem?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val appsCount = storeItems.count { it.resolvedItemType() == StoreItemType.APP }
    val emuCount = storeItems.count { it.resolvedItemType() == StoreItemType.EMULATOR }

    LazyColumn(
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Storefront, null, tint = MaterialTheme.colorScheme.primary)
                        Text("Store : Applications & Émulateurs", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "$appsCount applications • $emuCount émulateurs publiés dans le Store.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_add_store_item_button")
                    ) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ajouter une application / émulateur")
                    }
                    if (storeItems.isEmpty()) {
                        OutlinedButton(
                            onClick = onSeedStoreAndPromos,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Initialiser les émulateurs & applis recommandés")
                        }
                    }
                }
            }
        }

        itemsIndexed(storeItems, key = { _, item -> item.id }) { _, item ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameCoverImage(
                        imageKey = item.iconImageKey,
                        contentDescription = item.title,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f, fill = false))
                            TierBadge(item.resolvedRequiredTier())
                        }
                        Text(
                            "${item.resolvedItemType().label} • ${item.version} • ${item.downloadCount} DL",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        AdminPublishStatusToggle(
                            published = item.published,
                            onToggle = {
                                onSaveStoreItem(
                                    item.id,
                                    item.title,
                                    item.resolvedItemType(),
                                    item.developer,
                                    item.description,
                                    item.version,
                                    item.fileSize,
                                    item.compatibility,
                                    item.iconImageKey,
                                    item.downloadUrl,
                                    item.resolvedRequiredTier(),
                                    item.featured,
                                    !item.published
                                )
                            }
                        )
                    }
                    IconButton(onClick = { editingItem = item }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Modifier")
                    }
                    IconButton(onClick = { onDeleteStoreItem(item.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingItem != null) {
        AdminStoreItemEditorDialog(
            initialItem = editingItem,
            onDismiss = {
                showCreateDialog = false
                editingItem = null
            },
            onSave = { title, type, dev, desc, ver, size, compat, icon, url, tier, featured, published ->
                onSaveStoreItem(
                    editingItem?.id,
                    title, type, dev, desc, ver, size, compat, icon, url, tier, featured, published
                )
                showCreateDialog = false
                editingItem = null
            }
        )
    }
}

@Composable
private fun AdminStoreItemEditorDialog(
    initialItem: StoreItem?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        itemType: StoreItemType,
        developer: String,
        description: String,
        version: String,
        fileSize: String,
        compatibility: String,
        iconImageKey: String,
        downloadUrl: String,
        requiredTier: VipTier,
        featured: Boolean,
        published: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(initialItem) { mutableStateOf(initialItem?.title ?: "") }
    var itemType by remember(initialItem) { mutableStateOf(initialItem?.resolvedItemType() ?: StoreItemType.EMULATOR) }
    var developer by remember(initialItem) { mutableStateOf(initialItem?.developer ?: "Équipe H.A Gaming Pro") }
    var description by remember(initialItem) { mutableStateOf(initialItem?.description ?: "") }
    var version by remember(initialItem) { mutableStateOf(initialItem?.version ?: "v1.0") }
    var fileSize by remember(initialItem) { mutableStateOf(initialItem?.fileSize ?: "25 Mo") }
    var compatibility by remember(initialItem) { mutableStateOf(initialItem?.compatibility ?: "Android 8+ (ARM64)") }
    var iconKey by remember(initialItem) { mutableStateOf(initialItem?.iconImageKey ?: "img_game_retro") }
    var downloadUrl by remember(initialItem) { mutableStateOf(initialItem?.downloadUrl ?: "https://") }
    var requiredTier by remember(initialItem) { mutableStateOf(initialItem?.resolvedRequiredTier() ?: VipTier.FREE) }
    var featured by remember(initialItem) { mutableStateOf(initialItem?.featured ?: true) }
    var published by remember(initialItem) { mutableStateOf(initialItem?.published ?: true) }
    var importingIcon by remember { mutableStateOf(false) }

    val pickIconLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importingIcon = true
            scope.launch {
                ImageImportHelper.importUriAsDataUrl(context, uri, ImageImportPreset.COVER)
                    .onSuccess { iconKey = it }
                importingIcon = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialItem == null) "Publier sur le Store" else "Modifier l'élément Store") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nom (ex: PPSSPP Gold, Winlator...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Catégorie Store", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StoreItemType.entries.forEach { t ->
                        CategoryPill(t.label, itemType == t, { itemType = t })
                    }
                }
                OutlinedTextField(
                    value = developer,
                    onValueChange = { developer = it },
                    label = { Text("Développeur / Éditeur") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description & atouts") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = version, onValueChange = { version = it }, label = { Text("Version") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fileSize, onValueChange = { fileSize = it }, label = { Text("Taille") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = compatibility,
                    onValueChange = { compatibility = it },
                    label = { Text("Compatibilité Android") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GameCoverImage(
                        imageKey = iconKey,
                        contentDescription = "Icône",
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    OutlinedButton(
                        onClick = {
                            pickIconLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !importingIcon,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (importingIcon) "Import..." else "Importer icône")
                    }
                }
                if (!iconKey.startsWith("data:image/")) {
                    OutlinedTextField(
                        value = iconKey,
                        onValueChange = { iconKey = it },
                        label = { Text("Ou URL / clé icône") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = downloadUrl,
                    onValueChange = { downloadUrl = it },
                    label = { Text("Lien de téléchargement APK / site") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Accès VIP requis", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VipTier.entries.forEach { tier ->
                        CategoryPill(tier.label, requiredTier == tier, { requiredTier = tier })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = featured, onCheckedChange = { featured = it })
                    Text("Mettre en avant")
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
                    onSave(title, itemType, developer, description, version, fileSize, compatibility, iconKey, downloadUrl, requiredTier, featured, published)
                },
                enabled = !importingIcon && title.isNotBlank() && downloadUrl.isNotBlank()
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun AdminWheelAndPromosTab(
    appConfig: AppPublicConfig,
    promoCodes: List<PromoCode>,
    onSaveAppConfig: (AppPublicConfig) -> Unit,
    onSeedStoreAndPromos: () -> Unit,
    onSavePromoCode: (
        rawCode: String,
        rewardType: PromoRewardType,
        rewardValue: Long,
        maxUses: Long,
        active: Boolean,
        description: String
    ) -> Unit,
    onDeletePromoCode: (String) -> Unit
) {
    var wheelEnabled by remember(appConfig) { mutableStateOf(appConfig.wheelEnabled) }
    var spinsPer24h by remember(appConfig) { mutableLongStateOf(appConfig.wheelSpinsPer24h.coerceIn(1L, 5L)) }

    LaunchedEffect(appConfig) {
        wheelEnabled = appConfig.wheelEnabled
        spinsPer24h = appConfig.wheelSpinsPer24h.coerceIn(1L, 5L)
    }

    var editingPromo by remember { mutableStateOf<PromoCode?>(null) }
    var showCreatePromo by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section 1: Contrôle de la Roue des Récompenses
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Casino, null, tint = MaterialTheme.colorScheme.primary)
                        Text("Contrôle Roue des Récompenses", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Activer la Roue pour les membres", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "Permet de suspendre ou d'ouvrir la roue instantanément.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = wheelEnabled, onCheckedChange = { wheelEnabled = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tours gratuits toutes les 24h", style = MaterialTheme.typography.labelLarge)
                            Text("Par défaut : 2 tours / 24h (anti-triche vérifié)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (spinsPer24h > 1L) spinsPer24h-- },
                                enabled = spinsPer24h > 1L
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Diminuer")
                            }
                            Text(
                                "$spinsPer24h",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { if (spinsPer24h < 5L) spinsPer24h++ },
                                enabled = spinsPer24h < 5L
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Augmenter")
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSaveAppConfig(
                                appConfig.copy(
                                    wheelEnabled = wheelEnabled,
                                    wheelSpinsPer24h = spinsPer24h
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Save, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Enregistrer les réglages de la Roue")
                    }

                    Text("Segments actifs sur la roue (10 récompenses)", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WheelCatalog.slices.forEach { slice ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(slice.colorHex).copy(alpha = 0.25f))
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(slice.title, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Codes Promo
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.ConfirmationNumber, null, tint = MaterialTheme.colorScheme.primary)
                        Text("Codes Promo (${promoCodes.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Créez des codes à usage unique par compte (points bonus, jours VIP ou tours de roue supplémentaires).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { showCreatePromo = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_add_promo_button")
                    ) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Créer un code promo")
                    }
                    if (promoCodes.isEmpty()) {
                        OutlinedButton(
                            onClick = onSeedStoreAndPromos,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Initialiser les codes promo par défaut")
                        }
                    }
                }
            }
        }

        itemsIndexed(promoCodes, key = { _, p -> p.id }) { _, promo ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(promo.code, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                if (promo.active) "Actif" else "Inactif",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (promo.active) SuccessGreen else MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            "${promo.resolvedRewardType().label} : +${promo.rewardValue} • Utilisé ${promo.usedCount}/${promo.maxUses}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (promo.description.isNotBlank()) {
                            Text(
                                promo.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { editingPromo = promo }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Modifier")
                    }
                    IconButton(onClick = { onDeletePromoCode(promo.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showCreatePromo || editingPromo != null) {
        AdminPromoCodeEditorDialog(
            initialPromo = editingPromo,
            onDismiss = {
                showCreatePromo = false
                editingPromo = null
            },
            onSave = { code, rewardType, value, maxUses, active, desc ->
                onSavePromoCode(code, rewardType, value, maxUses, active, desc)
                showCreatePromo = false
                editingPromo = null
            }
        )
    }
}

@Composable
private fun AdminPromoCodeEditorDialog(
    initialPromo: PromoCode?,
    onDismiss: () -> Unit,
    onSave: (
        rawCode: String,
        rewardType: PromoRewardType,
        rewardValue: Long,
        maxUses: Long,
        active: Boolean,
        description: String
    ) -> Unit
) {
    var code by remember(initialPromo) { mutableStateOf(initialPromo?.code ?: "") }
    var rewardType by remember(initialPromo) { mutableStateOf(initialPromo?.resolvedRewardType() ?: PromoRewardType.POINTS) }
    var rewardValueStr by remember(initialPromo) { mutableStateOf(initialPromo?.rewardValue?.toString() ?: "100") }
    var maxUsesStr by remember(initialPromo) { mutableStateOf(initialPromo?.maxUses?.toString() ?: "200") }
    var description by remember(initialPromo) { mutableStateOf(initialPromo?.description ?: "Bonus spécial H.A Gaming Pro") }
    var active by remember(initialPromo) { mutableStateOf(initialPromo?.active ?: true) }

    val cleanCode = code.trim().uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9_-]"), "")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialPromo == null) "Nouveau code promo" else "Modifier ${initialPromo.code}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { if (initialPromo == null) code = it.uppercase(Locale.ROOT) },
                    label = { Text("Code promo (A-Z, 0-9, -, _)") },
                    enabled = initialPromo == null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Type de récompense", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PromoRewardType.entries.forEach { t ->
                        CategoryPill(t.label, rewardType == t, { rewardType = t })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rewardValueStr,
                        onValueChange = { rewardValueStr = it.filter(Char::isDigit) },
                        label = {
                            Text(
                                when (rewardType) {
                                    PromoRewardType.POINTS -> "Points (+)"
                                    PromoRewardType.VIP_DAYS -> "Jours VIP (+)"
                                    PromoRewardType.EXTRA_SPINS -> "Tours roue (+)"
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxUsesStr,
                        onValueChange = { maxUsesStr = it.filter(Char::isDigit) },
                        label = { Text("Limite d'usages") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description affichée") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = active, onCheckedChange = { active = it })
                    Text("Code actif")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        cleanCode,
                        rewardType,
                        rewardValueStr.toLongOrNull() ?: 50L,
                        maxUsesStr.toLongOrNull() ?: 100L,
                        active,
                        description
                    )
                },
                enabled = cleanCode.length in 3..32 && (rewardValueStr.toLongOrNull() ?: 0L) >= 1L
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
