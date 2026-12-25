package com.example.ui.profile

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.CountriesAndCurrencies
import com.example.core.ImageImportHelper
import com.example.core.ImageImportPreset
import com.example.core.tr
import com.example.model.UserProfile
import com.example.ui.components.GameCoverImage
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

private data class DetectedPhoneInfo(
    val modelLabel: String,
    val ramGb: Long,
    val specsSummary: String
)

private fun readDeviceHardwareInfo(context: Context): DetectedPhoneInfo {
    val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    val model = Build.MODEL.orEmpty().trim()
    val modelLabel = when {
        model.startsWith(manufacturer, ignoreCase = true) -> model
        manufacturer.isNotBlank() && model.isNotBlank() -> "$manufacturer $model"
        else -> model.ifBlank { manufacturer.ifBlank { "Appareil Android" } }
    }

    val memInfo = ActivityManager.MemoryInfo()
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    activityManager?.getMemoryInfo(memInfo)
    val totalRamGb = if (memInfo.totalMem > 0L) {
        (memInfo.totalMem.toDouble() / (1024.0 * 1024.0 * 1024.0)).roundToLong().coerceAtLeast(1L)
    } else {
        4L
    }

    val androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "?" }
    val sdkInt = Build.VERSION.SDK_INT
    val primaryAbi = Build.SUPPORTED_ABIS?.firstOrNull().orEmpty().ifBlank { "arm64" }
    val dm = context.resources.displayMetrics
    val resolution = "${dm.widthPixels}x${dm.heightPixels}"
    val brandTag = Build.BRAND.orEmpty().takeIf { it.isNotBlank() }?.let { " • Marque: $it" }.orEmpty()
    val summary = "Modèle: $modelLabel • RAM: ${totalRamGb} Go • Android $androidVersion (API $sdkInt) • CPU: $primaryAbi • Écran: $resolution$brandTag"

    return DetectedPhoneInfo(
        modelLabel = modelLabel,
        ramGb = totalRamGb,
        specsSummary = summary
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompleteProfileScreen(
    profile: UserProfile,
    fallbackPhotoUrl: String?,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSubmitProfile: (
        username: String,
        fullName: String,
        country: String,
        preferredCurrency: String,
        deviceModel: String,
        deviceSpecs: String,
        ramGb: Long,
        photoUrl: String
    ) -> Unit,
    onAdminSkip: () -> Unit = {},
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var photoUrl by remember(profile.photoUrl, fallbackPhotoUrl) {
        mutableStateOf(profile.photoUrl?.takeIf { it.isNotBlank() } ?: fallbackPhotoUrl.orEmpty())
    }
    var username by remember(profile.username, profile.displayName) {
        mutableStateOf(profile.username.ifBlank { profile.displayName.replace(" ", "").lowercase() })
    }
    var fullName by remember(profile.fullName, profile.displayName) {
        mutableStateOf(profile.fullName.ifBlank { profile.displayName })
    }
    var country by remember(profile.country) {
        mutableStateOf(profile.country)
    }
    var countryNotListed by remember(profile.country) {
        mutableStateOf(profile.country == CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL)
    }
    var showCountryPicker by remember { mutableStateOf(false) }
    var selectedCurrencyCode by remember(profile.preferredCurrency) {
        mutableStateOf(profile.preferredCurrency)
    }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var deviceModel by remember(profile.deviceModel) {
        mutableStateOf(profile.deviceModel.orEmpty())
    }
    var deviceSpecs by remember(profile.deviceSpecs) {
        mutableStateOf(profile.deviceSpecs.orEmpty())
    }
    var ramGb by remember(profile.ramGb) {
        mutableLongStateOf((profile.ramGb ?: 4L).coerceAtLeast(1L))
    }
    var isImportingPhoto by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isImportingPhoto = true
                ImageImportHelper.importUriAsDataUrl(context, uri, ImageImportPreset.AVATAR)
                    .onSuccess { dataUrl ->
                        photoUrl = dataUrl
                    }
                    .onFailure { err ->
                        Toast.makeText(
                            context,
                            err.localizedMessage ?: "Impossible d'importer la photo.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                isImportingPhoto = false
            }
        }
    }

    val cleanUsername = username.trim().removePrefix("@")
    val cleanFullName = fullName.trim()
    val effectiveCountry = if (countryNotListed) {
        country.trim().ifBlank { CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL }
    } else {
        country.trim()
    }
    val cleanCurrency = selectedCurrencyCode.trim().uppercase()
    val selectedCurrencyOption = remember(cleanCurrency) {
        if (cleanCurrency.isEmpty()) null else CountriesAndCurrencies.SUPPORTED_CURRENCIES.firstOrNull { it.code == cleanCurrency }
    }
    val cleanPhoto = photoUrl.trim()
    val canSubmit = !isBusy && !isImportingPhoto &&
        cleanUsername.length >= 2 &&
        cleanFullName.length >= 2 &&
        (countryNotListed || effectiveCountry.isNotEmpty()) &&
        cleanCurrency.isNotEmpty() &&
        cleanPhoto.isNotBlank()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .testTag("complete_profile_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tr("Finaliser votre profil"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = tr("Ces informations sont obligatoires avant d'accéder à l'application H.A Gaming Pro."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Reward banner
            Surface(
                color = VipGold.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VipGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = VipGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = tr("Cadeau de bienvenue automatique"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = VipGold
                        )
                        Text(
                            text = tr("Après validation, tu recevras une notification de bienvenue et un abonnement gratuit STANDARD d'1 semaine activé automatiquement dans 1 heure !"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 1. Mandatory Profile Photo (PUBLIC)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (cleanPhoto.isNotBlank()) SuccessGreen.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("Photo de profil *"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        VisibilityBadge(isPublic = true, label = "Public • Obligatoire")
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .clickable(enabled = !isImportingPhoto) {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("complete_profile_avatar_picker")
                    ) {
                        if (isImportingPhoto) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        } else if (cleanPhoto.isNotBlank()) {
                            GameCoverImage(
                                imageKey = cleanPhoto,
                                contentDescription = tr("Photo de profil"),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AddAPhoto,
                                contentDescription = tr("Ajouter une photo de profil"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isImportingPhoto,
                        modifier = Modifier.testTag("complete_profile_photo_button")
                    ) {
                        Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (cleanPhoto.isNotBlank()) tr("Changer la photo")
                            else tr("Choisir une photo de profil")
                        )
                    }
                }
            }

            // 2. Public Username
            FieldCard(
                title = tr("Nom d'utilisateur (identifiant) *"),
                isPublic = true,
                badgeLabel = "Public"
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.take(30) },
                    label = { Text(tr("Ex : pro_gamer_225")) },
                    leadingIcon = { Icon(Icons.Rounded.AlternateEmail, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complete_profile_username_input")
                )
            }

            // 3. Private Full Name
            FieldCard(
                title = tr("Nom et prénom *"),
                isPublic = false,
                badgeLabel = "Privé • vous et admin uniquement"
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it.take(80) },
                    label = { Text(tr("Votre nom complet")) },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complete_profile_fullname_input")
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = tr("Seul vous (et l'administrateur) pouvez voir votre nom et prénom."),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 4. Public Country (searchable modal with 54 African countries + "not listed" checkbox)
            FieldCard(
                title = tr("Pays *"),
                isPublic = true,
                badgeLabel = "Public"
            ) {
                val matchedCountryFlag = remember(country) {
                    CountriesAndCurrencies.AFRICAN_COUNTRIES.firstOrNull {
                        it.name.equals(country.trim(), ignoreCase = true)
                    }?.flag
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (!countryNotListed && effectiveCountry.isEmpty()) MaterialTheme.colorScheme.outline
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCountryPicker = true }
                        .testTag("complete_profile_country_input")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = when {
                                countryNotListed -> country.trim().ifBlank { CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL }
                                country.isNotBlank() -> listOfNotNull(matchedCountryFlag, country).joinToString(" ")
                                else -> tr("Appuyez pour choisir parmi 54 pays africains...")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (countryNotListed || country.isNotBlank()) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = tr("Ouvrir la liste des pays")
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            countryNotListed = !countryNotListed
                            if (countryNotListed && country.isBlank()) {
                                country = CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL
                            } else if (!countryNotListed && country == CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL) {
                                country = ""
                            }
                        }
                        .padding(vertical = 2.dp)
                        .testTag("complete_profile_country_not_listed_checkbox")
                ) {
                    Checkbox(
                        checked = countryNotListed,
                        onCheckedChange = { checked ->
                            countryNotListed = checked
                            if (checked && country.isBlank()) {
                                country = CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL
                            } else if (!checked && country == CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL) {
                                country = ""
                            }
                        }
                    )
                    Text(
                        text = tr("Mon pays ne figure pas dans la liste (pas de problème)"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (countryNotListed) {
                    OutlinedTextField(
                        value = if (country == CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL) "" else country,
                        onValueChange = { country = it.take(60) },
                        label = { Text(tr("Nom de votre pays (optionnel)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 4B. Mandatory Currency Selection (used to convert VIP subscription prices)
            FieldCard(
                title = tr("Devise / Monnaie locale *"),
                isPublic = true,
                badgeLabel = "Obligatoire"
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (selectedCurrencyOption != null) SuccessGreen.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCurrencyPicker = true }
                        .testTag("complete_profile_currency_picker")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CurrencyExchange,
                            contentDescription = null,
                            tint = if (selectedCurrencyOption != null) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedCurrencyOption != null) {
                                    "${selectedCurrencyOption.flag} ${selectedCurrencyOption.label} (${selectedCurrencyOption.code})"
                                } else {
                                    tr("Choisissez votre devise monétaire locale *")
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedCurrencyOption != null) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = if (selectedCurrencyOption != null) {
                                    "Ex : 1 500 FCFA ≈ ${CountriesAndCurrencies.formatAmountFromFcfa(1500, selectedCurrencyOption.code)}"
                                } else {
                                    tr("Les prix d'abonnement VIP seront convertis automatiquement.")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = tr("Ouvrir la liste des devises")
                        )
                    }
                }
            }

            // 5. Public Device Info + Auto-Read Button
            FieldCard(
                title = tr("Informations de mon téléphone"),
                isPublic = true,
                badgeLabel = "Public"
            ) {
                Button(
                    onClick = {
                        val info = readDeviceHardwareInfo(context)
                        deviceModel = info.modelLabel
                        ramGb = info.ramGb
                        deviceSpecs = info.specsSummary
                        Toast.makeText(
                            context,
                            "Appareil détecté : ${info.modelLabel} (${info.ramGb} Go RAM)",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complete_profile_read_device_button")
                ) {
                    Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Lire l'état de mon téléphone"))
                }

                OutlinedTextField(
                    value = deviceModel,
                    onValueChange = { deviceModel = it.take(80) },
                    label = { Text(tr("Modèle du téléphone")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complete_profile_device_model_input")
                )

                OutlinedTextField(
                    value = deviceSpecs,
                    onValueChange = { deviceSpecs = it.take(260) },
                    label = { Text(tr("Détails (RAM, Android, processeur, écran)")) },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complete_profile_device_specs_input")
                )

                if (deviceSpecs.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${tr("RAM détectée")} : ${ramGb} Go",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (!canSubmit) {
                Text(
                    text = buildString {
                        val missing = mutableListOf<String>()
                        if (cleanPhoto.isBlank()) missing.add("photo de profil")
                        if (cleanUsername.length < 2) missing.add("nom d'utilisateur")
                        if (cleanFullName.length < 2) missing.add("nom et prénom")
                        if (!countryNotListed && effectiveCountry.isEmpty()) missing.add("pays")
                        if (cleanCurrency.isEmpty()) missing.add("devise monétaire")
                        append("Requis : ")
                        append(missing.joinToString(", "))
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    val resolvedModel = deviceModel.trim().ifBlank {
                        readDeviceHardwareInfo(context).modelLabel
                    }
                    val resolvedSpecs = deviceSpecs.trim().ifBlank {
                        readDeviceHardwareInfo(context).specsSummary
                    }
                    onSubmitProfile(
                        cleanUsername,
                        cleanFullName,
                        effectiveCountry,
                        cleanCurrency,
                        resolvedModel,
                        resolvedSpecs,
                        ramGb,
                        cleanPhoto
                    )
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("complete_profile_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = tr("Valider et accéder à H.A Gaming Pro"),
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onSignOut) {
                    Text(tr("Se déconnecter"))
                }
                if (isAdmin) {
                    TextButton(onClick = onAdminSkip) {
                        Text(tr("Passer (Admin)"))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showCountryPicker) {
        SearchableCountryPickerDialog(
            selectedCountry = country,
            notListedChecked = countryNotListed,
            onToggleNotListed = { checked ->
                countryNotListed = checked
                if (checked) {
                    if (country.isBlank()) country = CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL
                    showCountryPicker = false
                } else if (country == CountriesAndCurrencies.COUNTRY_NOT_LISTED_LABEL) {
                    country = ""
                }
            },
            onSelectCountry = { picked ->
                countryNotListed = false
                country = picked.name
                val suggested = CountriesAndCurrencies.defaultCurrencyForCountry(picked.name)
                if (suggested != null) {
                    selectedCurrencyCode = suggested.code
                }
                showCountryPicker = false
            },
            onDismiss = { showCountryPicker = false }
        )
    }

    if (showCurrencyPicker) {
        SearchableCurrencyPickerDialog(
            selectedCode = cleanCurrency,
            onSelectCurrency = { currency ->
                selectedCurrencyCode = currency.code
                showCurrencyPicker = false
            },
            onDismiss = { showCurrencyPicker = false }
        )
    }
}

@Composable
private fun SearchableCountryPickerDialog(
    selectedCountry: String,
    notListedChecked: Boolean,
    onToggleNotListed: (Boolean) -> Unit,
    onSelectCountry: (com.example.core.AfricanCountryOption) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) CountriesAndCurrencies.AFRICAN_COUNTRIES
        else CountriesAndCurrencies.AFRICAN_COUNTRIES.filter {
            it.name.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr("Choisir votre pays (54 pays africains)"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(tr("Rechercher un pays...")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = tr("Effacer"))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("country_picker_search_input")
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = tr("Aucun pays trouvé dans la liste pour cette recherche. Cochez l'option ci-dessous."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                    ) {
                        items(filtered, key = { it.name }) { item ->
                            val isSelected = selectedCountry.equals(item.name, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectCountry(item) }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = item.flag, style = MaterialTheme.typography.titleMedium)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Devise suggérée : ${item.defaultCurrencyCode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleNotListed(!notListedChecked) }
                        .padding(vertical = 2.dp)
                ) {
                    Checkbox(
                        checked = notListedChecked,
                        onCheckedChange = onToggleNotListed
                    )
                    Text(
                        text = tr("Mon pays ne figure pas dans la liste"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tr("Fermer")) }
        }
    )
}

@Composable
private fun SearchableCurrencyPickerDialog(
    selectedCode: String,
    onSelectCurrency: (com.example.core.CurrencyOption) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) CountriesAndCurrencies.SUPPORTED_CURRENCIES
        else CountriesAndCurrencies.SUPPORTED_CURRENCIES.filter {
            it.code.lowercase().contains(q) ||
                it.label.lowercase().contains(q) ||
                it.symbol.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr("Choisir votre devise locale"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(tr("Rechercher (XOF, NGN, EUR, USD, MAD...)")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = tr("Effacer"))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("currency_picker_search_input")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                ) {
                    items(filtered, key = { it.code }) { currency ->
                        val isSelected = selectedCode.equals(currency.code, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCurrency(currency) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = currency.flag, style = MaterialTheme.typography.titleMedium)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${currency.label} (${currency.code})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Ex : 1 500 FCFA ≈ ${CountriesAndCurrencies.formatAmountFromFcfa(1500, currency.code)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tr("Fermer")) }
        }
    )
}

@Composable
private fun FieldCard(
    title: String,
    isPublic: Boolean,
    badgeLabel: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                VisibilityBadge(isPublic = isPublic, label = badgeLabel)
            }
            content()
        }
    }
}

@Composable
private fun VisibilityBadge(isPublic: Boolean, label: String) {
    val tint = if (isPublic) MaterialTheme.colorScheme.primary else VipGold
    Surface(
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.6.dp, tint.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isPublic) Icons.Rounded.Public else Icons.Rounded.Lock,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
