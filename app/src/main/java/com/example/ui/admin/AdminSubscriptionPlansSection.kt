package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AppPublicConfig
import com.example.model.PaymentProvider
import com.example.model.SubscriptionPlanConfig
import com.example.model.VipTier
import com.example.model.defaultPlanPaymentProviders
import com.example.model.isPaymentProviderConfigured
import com.example.ui.components.CategoryPill
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSubscriptionPlansSection(
    appConfig: AppPublicConfig,
    onSaveAppConfig: (AppPublicConfig) -> Unit
) {
    val plans = remember(appConfig.subscriptionPlans) {
        appConfig.resolvedSubscriptionPlans()
    }
    var editingPlan by remember { mutableStateOf<SubscriptionPlanConfig?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<SubscriptionPlanConfig?>(null) }

    val orderedPlans = remember(plans) {
        plans.sortedWith(
            compareBy<SubscriptionPlanConfig> { plan ->
                when (plan.id.uppercase()) {
                    "STANDARD" -> 0
                    "PREMIUM" -> 1
                    "PREMIUM_PLUS" -> 2
                    else -> 3
                }
            }.thenBy { it.priceFcfa }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_subscription_plans_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Formules d'abonnement (${orderedPlans.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Prix, durée (jours), moyens de paiement disponibles et avantages débloqués ou limités.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(
            onClick = {
                isCreatingNew = true
                editingPlan = SubscriptionPlanConfig(
                    id = "custom_${System.currentTimeMillis()}",
                    label = "",
                    baseTier = VipTier.STANDARD.name,
                    priceFcfa = 1500L,
                    durationDays = 14L,
                    enabledPaymentProviders = defaultPlanPaymentProviders(),
                    unlockedPerks = listOf(),
                    limitedPerks = listOf(),
                    enabled = true,
                    isBuiltIn = false
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_add_subscription_plan_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Ajouter une formule d'abonnement")
        }

        orderedPlans.forEach { plan ->
            val accentColor = when (plan.resolvedBaseTier()) {
                VipTier.PREMIUM_PLUS -> VipGold
                VipTier.PREMIUM -> MaterialTheme.colorScheme.primary
                else -> SuccessGreen
            }
            val planProviders = plan.resolvedProviders()

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (plan.enabled) accentColor.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_plan_card_${plan.id.lowercase()}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header: Name + Status + Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = plan.label.ifBlank { plan.id },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = (if (plan.enabled) SuccessGreen else WarningAmber).copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (plan.enabled) "Active" else "En pause",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (plan.enabled) SuccessGreen else WarningAmber,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (!plan.isBuiltIn) {
                                Text(
                                    text = "Formule personnalisée • Niveau : ${plan.resolvedBaseTier().label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                isCreatingNew = false
                                editingPlan = plan
                            },
                            modifier = Modifier.testTag("admin_edit_plan_${plan.id.lowercase()}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Modifier ${plan.label}",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (!plan.isBuiltIn) {
                            IconButton(
                                onClick = { deleteCandidate = plan },
                                modifier = Modifier.testTag("admin_delete_plan_${plan.id.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Supprimer ${plan.label}",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    // Price & Duration chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = accentColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Payments, null, tint = accentColor, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${plan.priceFcfa} FCFA",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${plan.durationDays} ${if (plan.durationDays > 1L) "jours" else "jour"}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Payment methods (same existing types — show notice if unconfigured)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Moyens de paiement (${planProviders.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        planProviders.forEach { provider ->
                            val configured = isPaymentProviderConfigured(provider, appConfig)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (configured) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (configured) SuccessGreen else WarningAmber,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = provider.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (!configured) {
                                    Text(
                                        text = "Pas encore disponible (non configuré dans Config)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarningAmber,
                                        modifier = Modifier.padding(start = 21.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    // Unlocked perks list
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Avantages débloqués (${plan.unlockedPerks.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (plan.unlockedPerks.isEmpty()) {
                            Text(
                                text = "Aucun avantage débloqué défini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            plan.unlockedPerks.forEach { perk ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(15.dp).padding(top = 1.dp)
                                    )
                                    Text(
                                        text = perk,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    // Limited perks list
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Avantages limités / non inclus (${plan.limitedPerks.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarningAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (plan.limitedPerks.isEmpty()) {
                            Text(
                                text = "Aucune limitation (accès complet).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            plan.limitedPerks.forEach { perk ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Block,
                                        contentDescription = null,
                                        tint = WarningAmber,
                                        modifier = Modifier.size(15.dp).padding(top = 1.dp)
                                    )
                                    Text(
                                        text = perk,
                                        style = MaterialTheme.typography.bodySmall,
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

    val activeEdit = editingPlan
    if (activeEdit != null) {
        SubscriptionPlanEditorDialog(
            initialPlan = activeEdit,
            isNew = isCreatingNew,
            appConfig = appConfig,
            onDismiss = { editingPlan = null },
            onSave = { updated ->
                val nextPlans = if (isCreatingNew) {
                    plans + updated
                } else {
                    plans.map { if (it.id == updated.id) updated else it }
                }
                onSaveAppConfig(appConfig.copy(subscriptionPlans = nextPlans))
                editingPlan = null
            }
        )
    }

    val toDelete = deleteCandidate
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Supprimer la formule ?") },
            text = { Text("Voulez-vous vraiment supprimer la formule « ${toDelete.label} » ?") },
            confirmButton = {
                Button(
                    onClick = {
                        val nextPlans = plans.filterNot { it.id == toDelete.id }
                        onSaveAppConfig(appConfig.copy(subscriptionPlans = nextPlans))
                        deleteCandidate = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun SubscriptionPlanEditorDialog(
    initialPlan: SubscriptionPlanConfig,
    isNew: Boolean,
    appConfig: AppPublicConfig,
    onDismiss: () -> Unit,
    onSave: (SubscriptionPlanConfig) -> Unit
) {
    val allProviders = remember {
        PaymentProvider.entries.filterNot { it == PaymentProvider.BANK_TRANSFER }
    }
    var label by remember(initialPlan) { mutableStateOf(initialPlan.label) }
    var baseTier by remember(initialPlan) { mutableStateOf(initialPlan.resolvedBaseTier()) }
    var priceStr by remember(initialPlan) { mutableStateOf(initialPlan.priceFcfa.toString()) }
    var daysStr by remember(initialPlan) { mutableStateOf(initialPlan.durationDays.toString()) }
    var enabled by remember(initialPlan) { mutableStateOf(initialPlan.enabled) }
    var selectedProviders by remember(initialPlan) {
        mutableStateOf(initialPlan.resolvedProviders().map { it.name }.toSet())
    }
    var unlockedPerks by remember(initialPlan) { mutableStateOf(initialPlan.unlockedPerks) }
    var newUnlockedPerk by remember { mutableStateOf("") }
    var limitedPerks by remember(initialPlan) { mutableStateOf(initialPlan.limitedPerks) }
    var newLimitedPerk by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isNew) "Nouvelle formule d'abonnement" else "Modifier ${initialPlan.label}")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Nom de la formule") },
                    placeholder = { Text("Ex: VIP Bronze, Pro Trimestriel...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("plan_editor_label_input")
                )

                Text("Niveau de droits appliqué dans l'app", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(VipTier.STANDARD, VipTier.PREMIUM, VipTier.PREMIUM_PLUS).forEach { tier ->
                        CategoryPill(
                            label = tier.label,
                            selected = baseTier == tier,
                            onClick = { baseTier = tier }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it.filter(Char::isDigit) },
                        label = { Text("Prix (FCFA)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("plan_editor_price_input")
                    )
                    OutlinedTextField(
                        value = daysStr,
                        onValueChange = { daysStr = it.filter(Char::isDigit) },
                        label = { Text("Durée (jours)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("plan_editor_days_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Formule visible et active", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }

                HorizontalDivider()
                Text(
                    "Moyens de paiement (identiques à l'application)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                allProviders.forEach { provider ->
                    val checked = selectedProviders.contains(provider.name)
                    val configured = isPaymentProviderConfigured(provider, appConfig)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedProviders = if (checked && selectedProviders.size > 1) {
                                    selectedProviders - provider.name
                                } else {
                                    selectedProviders + provider.name
                                }
                            }
                            .padding(vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    selectedProviders = if (isChecked) {
                                        selectedProviders + provider.name
                                    } else if (selectedProviders.size > 1) {
                                        selectedProviders - provider.name
                                    } else selectedProviders
                                }
                            )
                            Text(provider.label, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (!configured) {
                            Text(
                                text = "Pas encore disponible (non configuré dans Config)",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                                modifier = Modifier.padding(start = 48.dp)
                            )
                        }
                    }
                }

                HorizontalDivider()
                Text(
                    "Avantages débloqués (${unlockedPerks.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold
                )
                unlockedPerks.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(item, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { unlockedPerks = unlockedPerks.filterIndexed { i, _ -> i != idx } }) {
                            Icon(Icons.Rounded.DeleteOutline, "Retirer", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = newUnlockedPerk,
                        onValueChange = { newUnlockedPerk = it },
                        placeholder = { Text("Ajouter un avantage débloqué...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("plan_editor_unlocked_input")
                    )
                    OutlinedButton(
                        onClick = {
                            val clean = newUnlockedPerk.trim()
                            if (clean.isNotEmpty()) {
                                unlockedPerks = unlockedPerks + clean
                                newUnlockedPerk = ""
                            }
                        },
                        enabled = newUnlockedPerk.isNotBlank()
                    ) {
                        Text("+")
                    }
                }

                HorizontalDivider()
                Text(
                    "Avantages limités / non inclus (${limitedPerks.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = WarningAmber,
                    fontWeight = FontWeight.Bold
                )
                limitedPerks.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Block, null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(item, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { limitedPerks = limitedPerks.filterIndexed { i, _ -> i != idx } }) {
                            Icon(Icons.Rounded.DeleteOutline, "Retirer", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = newLimitedPerk,
                        onValueChange = { newLimitedPerk = it },
                        placeholder = { Text("Ajouter une limitation...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("plan_editor_limited_input")
                    )
                    OutlinedButton(
                        onClick = {
                            val clean = newLimitedPerk.trim()
                            if (clean.isNotEmpty()) {
                                limitedPerks = limitedPerks + clean
                                newLimitedPerk = ""
                            }
                        },
                        enabled = newLimitedPerk.isNotBlank()
                    ) {
                        Text("+")
                    }
                }
            }
        },
        confirmButton = {
            val cleanLabel = label.trim()
            val price = priceStr.toLongOrNull() ?: 0L
            val days = daysStr.toLongOrNull() ?: 0L
            Button(
                onClick = {
                    val safeProviders = selectedProviders
                        .ifEmpty { defaultPlanPaymentProviders().toSet() }
                        .toList()
                    onSave(
                        initialPlan.copy(
                            label = cleanLabel.ifBlank { baseTier.label },
                            baseTier = baseTier.name,
                            priceFcfa = price.coerceIn(1L, 1_000_000L),
                            durationDays = days.coerceIn(1L, 3650L),
                            enabledPaymentProviders = safeProviders,
                            unlockedPerks = unlockedPerks.map { it.trim() }.filter { it.isNotEmpty() },
                            limitedPerks = limitedPerks.map { it.trim() }.filter { it.isNotEmpty() },
                            enabled = enabled
                        )
                    )
                },
                enabled = cleanLabel.isNotBlank() && price >= 1L && days >= 1L,
                modifier = Modifier.testTag("plan_editor_save_button")
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
