package com.example.ui.profile

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.core.CountriesAndCurrencies
import com.example.model.AppPublicConfig
import com.example.model.PaymentCountry
import com.example.model.PaymentProvider
import com.example.model.PaymentStatus
import com.example.model.SubscriptionPayment
import com.example.model.SubscriptionPlanConfig
import com.example.model.VipTier
import com.example.model.isPaymentProviderConfigured
import com.example.ui.components.CategoryPill
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VipSubscriptionSheet(
    currentTier: VipTier,
    preferredCurrency: String? = null,
    appConfig: AppPublicConfig = AppPublicConfig(),
    paymentHistory: List<SubscriptionPayment>,
    onDismiss: () -> Unit,
    onSubmitPaymentOrder: (VipTier, PaymentProvider, String, String) -> Unit,
    onSubmitPlanOrder: ((SubscriptionPlanConfig, PaymentProvider, String, String) -> Unit)? = null
) {
    val activeCurrency = remember(preferredCurrency) {
        CountriesAndCurrencies.findCurrency(preferredCurrency)
    }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val paidPlans = remember(appConfig.subscriptionPlans) {
        appConfig.resolvedSubscriptionPlans()
            .filter { it.enabled }
            .ifEmpty { appConfig.resolvedSubscriptionPlans() }
            .sortedWith(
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
    var selectedPlanId by remember(paidPlans) {
        mutableStateOf(
            paidPlans.firstOrNull { it.id == "PREMIUM" }?.id
                ?: paidPlans.first().id
        )
    }
    val selectedPlan = paidPlans.firstOrNull { it.id == selectedPlanId } ?: paidPlans.first()
    var selectedCountry by remember { mutableStateOf(PaymentCountry.ALL_REGIONS) }
    val planAllowedProviders = remember(selectedPlan) { selectedPlan.resolvedProviders().toSet() }
    val availableProviders = remember(selectedCountry, planAllowedProviders) {
        selectedCountry.providers.filter { it in planAllowedProviders }.ifEmpty { selectedPlan.resolvedProviders() }
    }
    var selectedProvider by remember(selectedCountry, selectedPlanId) {
        mutableStateOf(availableProviders.first())
    }
    var accountReference by remember { mutableStateOf("") }
    var proofNote by remember { mutableStateOf("") }

    val uniqueTransferCode = remember { "HA-VIP-${(1000..9999).random()}" }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, null, tint = VipGold)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Abonnements VIP", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Formule actuelle : ${currentTier.label} • Devise : ${activeCurrency.flag} ${activeCurrency.code}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fermer")
                    }
                }
            }

            // Configured VIP Plans (Standard, Premium, Premium Plus Max + custom plans)
            items(paidPlans, key = { it.id }) { plan ->
                val isSelected = selectedPlan.id == plan.id
                val baseTier = plan.resolvedBaseTier()
                val durationLabel = "${plan.durationDays} ${if (plan.durationDays > 1L) "jours" else "jour"}"
                Surface(
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedPlanId = plan.id }
                        .testTag("vip_plan_${plan.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(plan.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = if (baseTier == VipTier.PREMIUM_PLUS) VipGold else MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${CountriesAndCurrencies.formatAmountFromFcfa(plan.priceFcfa, activeCurrency.code)} / $durationLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (baseTier == VipTier.PREMIUM_PLUS) Color(0xFF050912) else Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (plan.unlockedPerks.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            plan.unlockedPerks.forEach { perk ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(perk, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        if (plan.limitedPerks.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            plan.limitedPerks.forEach { perk ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Icon(Icons.Rounded.Block, null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(8.dp))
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

            // Country Filtering
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Public, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pays / Région de paiement", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaymentCountry.entries.forEach { country ->
                            CategoryPill(
                                label = "${country.flagEmoji} ${country.label}",
                                selected = selectedCountry == country,
                                onClick = { selectedCountry = country }
                            )
                        }
                    }
                }
            }

            // Payment Methods Grid + Live Execution Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Moyens de paiement (${selectedCountry.label})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    availableProviders.chunked(2).forEach { rowProviders ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowProviders.forEach { provider ->
                                val selected = selectedProvider == provider
                                val configured = isPaymentProviderConfigured(provider, appConfig)
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    shape = MaterialTheme.shapes.small,
                                    border = if (selected) null else BorderStroke(
                                        1.dp,
                                        if (configured) MaterialTheme.colorScheme.outline else WarningAmber.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedProvider = provider }
                                        .testTag("provider_${provider.name}")
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                                        Text(
                                            text = provider.label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        if (!configured) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(top = 2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ErrorOutline,
                                                    contentDescription = null,
                                                    tint = if (selected) Color.White.copy(alpha = 0.9f) else WarningAmber,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = "Pas encore disponible",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) Color.White.copy(alpha = 0.9f) else WarningAmber
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (rowProviders.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Connected Payment Gateway / Action Card for EVERY provider
                    ConnectedPaymentActionCard(
                        provider = selectedProvider,
                        plan = selectedPlan,
                        currencyCode = activeCurrency.code,
                        uniqueTransferCode = uniqueTransferCode,
                        appConfig = appConfig,
                        onCopy = { value, label ->
                            clipboardManager.setText(AnnotatedString(value))
                            Toast.makeText(context, "$label copié !", Toast.LENGTH_SHORT).show()
                        },
                        onDialUssd = { ussd ->
                            runCatching {
                                val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(ussd)}"))
                                context.startActivity(dial)
                            }.onFailure {
                                Toast.makeText(context, "Composez $ussd sur votre téléphone.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onOpenUrlOrApp = { url, packageId, fallbackMsg ->
                            when {
                                url.startsWith("http://") || url.startsWith("https://") -> {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }.onFailure {
                                        Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                                !packageId.isNullOrBlank() -> {
                                    val launch = context.packageManager.getLaunchIntentForPackage(packageId)
                                    if (launch != null) {
                                        context.startActivity(launch)
                                    } else {
                                        runCatching {
                                            context.startActivity(
                                                Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://play.google.com/store/apps/details?id=$packageId")
                                                )
                                            )
                                        }.onFailure {
                                            Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                                else -> {
                                    Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onContactWhatsAppVip = {
                            val base = appConfig.whatsappUrl
                            if (base.startsWith("http://") || base.startsWith("https://")) {
                                val convertedLabel = CountriesAndCurrencies.formatPlanPriceWithRef(selectedPlan.priceFcfa, activeCurrency.code)
                                val msg = "Bonjour H.A Gaming Pro, je souhaite payer le pass ${selectedPlan.label} ($convertedLabel) par ${selectedProvider.label} (Réf: $uniqueTransferCode)."
                                val separator = if (base.contains("?")) "&" else "?"
                                val full = "$base${separator}text=${Uri.encode(msg)}"
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(full)))
                                }.onFailure {
                                    Toast.makeText(context, "WhatsApp indisponible.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "Contact : ${appConfig.supportEmail}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )

                    Spacer(Modifier.height(2.dp))
                    OutlinedTextField(
                        value = accountReference,
                        onValueChange = { accountReference = it },
                        label = { Text(selectedProvider.hint) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_reference_input")
                    )

                    OutlinedTextField(
                        value = proofNote,
                        onValueChange = { if (it.length <= 300) proofNote = it },
                        label = {
                            Text("ID de transaction / Code reçu SMS (optionnel)")
                        },
                        placeholder = { Text("Ex: Réf $uniqueTransferCode / ID transaction...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val combinedNote = buildString {
                                append("[$uniqueTransferCode]")
                                if (proofNote.isNotBlank()) {
                                    append(" ")
                                    append(proofNote.trim())
                                }
                            }.take(300)
                            if (onSubmitPlanOrder != null) {
                                onSubmitPlanOrder(selectedPlan, selectedProvider, accountReference, combinedNote)
                            } else {
                                onSubmitPaymentOrder(selectedPlan.resolvedBaseTier(), selectedProvider, accountReference, combinedNote)
                            }
                            accountReference = ""
                            proofNote = ""
                        },
                        enabled = accountReference.trim().length >= 3,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_vip_payment_button")
                    ) {
                        Icon(Icons.Rounded.Payment, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Confirmer ${selectedPlan.label} (${CountriesAndCurrencies.formatAmountFromFcfa(selectedPlan.priceFcfa, activeCurrency.code)})",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }

            // User Payment History
            if (paymentHistory.isNotEmpty()) {
                item {
                    Text("Historique des paiements", style = MaterialTheme.typography.titleMedium)
                }
                items(paymentHistory, key = { it.id }) { pay ->
                    val st = pay.resolvedStatus()
                    val statusColor = when (st) {
                        PaymentStatus.CONFIRMED -> SuccessGreen
                        PaymentStatus.PENDING -> WarningAmber
                        PaymentStatus.REJECTED, PaymentStatus.EXPIRED -> MaterialTheme.colorScheme.error
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${pay.resolvedTier().label} • ${pay.resolvedProvider().label}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${CountriesAndCurrencies.formatPlanPriceWithRef(pay.amountFcfa, activeCurrency.code)} • ${formatTimestamp(pay.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = statusColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = st.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
private fun ConnectedPaymentActionCard(
    provider: PaymentProvider,
    plan: SubscriptionPlanConfig,
    currencyCode: String,
    uniqueTransferCode: String,
    appConfig: AppPublicConfig,
    onCopy: (value: String, label: String) -> Unit,
    onDialUssd: (String) -> Unit,
    onOpenUrlOrApp: (url: String, packageId: String?, fallbackMsg: String) -> Unit,
    onContactWhatsAppVip: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (provider) {
                        PaymentProvider.BANK_TRANSFER -> Icons.Rounded.AccountBalance
                        PaymentProvider.VISA_MASTERCARD, PaymentProvider.AMEX -> Icons.Rounded.CreditCard
                        PaymentProvider.ORANGE_MONEY, PaymentProvider.MTN_MOMO, PaymentProvider.MOOV_MONEY -> Icons.Rounded.PhoneAndroid
                        else -> Icons.Rounded.Payment
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Paiement ${provider.label} • ${CountriesAndCurrencies.formatPlanPriceWithRef(plan.priceFcfa, currencyCode)}",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            when (provider) {
                PaymentProvider.ORANGE_MONEY, PaymentProvider.MTN_MOMO, PaymentProvider.MOOV_MONEY -> {
                    val number = when (provider) {
                        PaymentProvider.ORANGE_MONEY -> appConfig.orangeMoneyNumber
                        PaymentProvider.MTN_MOMO -> appConfig.mtnMomoNumber
                        else -> appConfig.moovMoneyNumber
                    }
                    val ussd = when (provider) {
                        PaymentProvider.ORANGE_MONEY -> appConfig.orangeMoneyUssd.ifBlank { "#144#" }
                        PaymentProvider.MTN_MOMO -> appConfig.mtnMomoUssd.ifBlank { "*133#" }
                        else -> appConfig.moovMoneyUssd.ifBlank { "*155#" }
                    }
                    if (number.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "N° marchand : $number",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onCopy(number, "Numéro ${provider.label}") }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, "Copier numéro", modifier = Modifier.size(18.dp))
                            }
                        }
                    } else {
                        Text(
                            text = "Envoyez ${CountriesAndCurrencies.formatPlanPriceWithRef(plan.priceFcfa, currencyCode)} via ${provider.label} (référence $uniqueTransferCode) ou finalisez via WhatsApp VIP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onDialUssd(ussd) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Call, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Composer $ussd", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onContactWhatsAppVip,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.SupportAgent, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp VIP", maxLines = 1)
                        }
                    }
                }

                PaymentProvider.WAVE -> {
                    if (appConfig.waveNumber.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Wave marchand : ${appConfig.waveNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onCopy(appConfig.waveNumber, "Numéro Wave") }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, "Copier Wave", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onOpenUrlOrApp(
                                    appConfig.wavePaymentUrl,
                                    "com.wave.personal",
                                    "Ouvrez l'application Wave pour effectuer le transfert de ${CountriesAndCurrencies.formatPlanPriceWithRef(plan.priceFcfa, currencyCode)}."
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Payer avec Wave", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onContactWhatsAppVip,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Aide WhatsApp", maxLines = 1)
                        }
                    }
                }

                PaymentProvider.VISA_MASTERCARD, PaymentProvider.AMEX -> {
                    Text(
                        text = if (appConfig.cardCheckoutUrl.isNotBlank())
                            "Cliquez ci-dessous pour ouvrir la page de paiement carte sécurisée (${CountriesAndCurrencies.formatPlanPriceWithRef(plan.priceFcfa, currencyCode)})."
                        else
                            "Passerelle carte en cours d'association : finalisez instantanément via WhatsApp VIP ou saisissez votre référence.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (appConfig.cardCheckoutUrl.isNotBlank()) {
                            Button(
                                onClick = {
                                    onOpenUrlOrApp(
                                        appConfig.cardCheckoutUrl,
                                        null,
                                        "Lien de paiement carte indisponible."
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Payer par Carte", maxLines = 1)
                            }
                        } else {
                            Button(
                                onClick = onContactWhatsAppVip,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CreditCard, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Lien Carte (VIP)", maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = onContactWhatsAppVip,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.SupportAgent, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Assistance VIP", maxLines = 1)
                        }
                    }
                }

                PaymentProvider.PAYPAL -> {
                    val ppTarget = appConfig.paypalPaymentUrl
                    if (ppTarget.isNotBlank() && !ppTarget.startsWith("http")) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "PayPal : $ppTarget",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onCopy(ppTarget, "Compte PayPal") }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, "Copier PayPal", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onOpenUrlOrApp(
                                    ppTarget,
                                    "com.paypal.android.p2pmobile",
                                    "Ouvrez PayPal pour régler ${CountriesAndCurrencies.formatPlanPriceWithRef(plan.priceFcfa, currencyCode)}."
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ouvrir PayPal", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onContactWhatsAppVip,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("WhatsApp VIP", maxLines = 1)
                        }
                    }
                }

                PaymentProvider.GOOGLE_PAY -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onOpenUrlOrApp(
                                    appConfig.googlePayUrl,
                                    "com.google.android.apps.walletnfcrel",
                                    "Ouvrez Google Pay / Google Wallet ou contactez l'assistance VIP."
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ouvrir Google Pay", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onContactWhatsAppVip,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("WhatsApp VIP", maxLines = 1)
                        }
                    }
                }

                PaymentProvider.BANK_TRANSFER -> {
                    Text(
                        "Ce moyen de paiement n'est plus disponible. Choisissez Mobile Money ou un lien de paiement.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text(
                text = "Référence commande à conserver : $uniqueTransferCode",
                style = MaterialTheme.typography.labelMedium,
                color = VipGold
            )
        }
    }
}
