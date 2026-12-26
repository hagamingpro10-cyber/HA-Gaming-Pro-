package com.example.ui.profile

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.core.AppLanguage
import com.example.core.DeviceCompatibilityHelper
import com.example.core.ImageImportHelper
import com.example.core.ImageImportPreset
import com.example.core.LocalAppStrings
import com.example.core.LocalNotificationHelper
import com.example.core.NotificationSoundOption
import com.example.core.ThemePreferences
import com.example.core.tr
import com.example.core.trDynamic
import com.example.model.AppPublicConfig
import com.example.model.GameCategory
import com.example.model.GameItem
import com.example.model.LeaderboardEntry
import com.example.model.MonthlyWinnersRecord
import com.example.model.NotificationType
import com.example.model.PlayMode
import com.example.model.UiState
import com.example.model.UserDownloadRecord
import com.example.model.UserFavorite
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.ui.auth.CredentialsAuthDialog
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.onOAuthProviderSignInClicked
import com.example.ui.auth.parseSyntheticPhoneFromEmail
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GameCoverImage
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.TierBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VipGold
import com.example.ui.theme.WarningAmber
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToLong

enum class SettingsDestination {
    PERSONAL_INFO,
    SECURITY,
    LEADERBOARD,
    FAVORITES,
    DOWNLOADS,
    MINI_GAMES,
    APPEARANCE_LANGUAGE,
    NOTIFICATIONS,
    CONTACT_SUPPORT,
    ABOUT_US
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsSheetContainer(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr(title), style = MaterialTheme.typography.titleLarge)
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            tr(subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Fermer"))
                }
            }
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalInfoSheet(
    profile: UserProfile?,
    firebaseUser: FirebaseUser?,
    isAnonymous: Boolean,
    onRequireAuth: () -> Unit,
    onSaveProfile: (
        name: String,
        device: String,
        ram: Long,
        notifications: Boolean,
        photoUrl: String?,
        preferredPlatforms: List<String>,
        preferredPlayMode: String,
        performancePreference: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var nameInput by remember(profile?.id, profile?.displayName) {
        mutableStateOf(profile?.displayName ?: firebaseUser?.displayName ?: "Joueur Pro")
    }
    var deviceInput by remember(profile?.id, profile?.deviceModel) {
        mutableStateOf(profile?.deviceModel ?: "${Build.MANUFACTURER} ${Build.MODEL}")
    }
    var ramInput by remember(profile?.id, profile?.ramGb) {
        mutableStateOf((profile?.ramGb ?: 8L).toString())
    }
    var photoUrlInput by remember(profile?.id, profile?.photoUrl) {
        mutableStateOf(profile?.photoUrl)
    }
    var preferredPlatforms by remember(profile?.id, profile?.preferredPlatforms) {
        mutableStateOf(profile?.preferredPlatforms?.ifEmpty { listOf("Android", "PSP") } ?: listOf("Android", "PSP"))
    }
    var preferredPlayMode by remember(profile?.id, profile?.preferredPlayMode) {
        mutableStateOf(profile?.preferredPlayMode?.ifBlank { PlayMode.HYBRID.name } ?: PlayMode.HYBRID.name)
    }
    var performancePreference by remember(profile?.id, profile?.performancePreference) {
        mutableStateOf(profile?.performancePreference?.ifBlank { "Équilibré (60 FPS)" } ?: "Équilibré (60 FPS)")
    }
    var hardwareSnapshot by remember(context) {
        mutableStateOf(DeviceCompatibilityHelper.detectRealHardware(context))
    }
    var importingAvatar by remember { mutableStateOf(false) }
    var avatarError by remember { mutableStateOf<String?>(null) }

    val pickAvatarLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importingAvatar = true
            avatarError = null
            scope.launch {
                ImageImportHelper.importUriAsDataUrl(context, uri, ImageImportPreset.AVATAR)
                    .onSuccess { photoUrlInput = it }
                    .onFailure { avatarError = it.localizedMessage }
                importingAvatar = false
            }
        }
    }

    SettingsSheetContainer(
        title = "Informations personnelles",
        subtitle = "Profil, préférences de jeu & compatibilité appareil",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            photoUrl = photoUrlInput,
                            displayName = nameInput,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    pickAvatarLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !importingAvatar
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (importingAvatar) trDynamic("Import...") else trDynamic("Importer une photo"))
                            }
                            if (avatarError != null) {
                                Text(avatarError ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            item {
                val accountIdentity = when {
                    isAnonymous -> trDynamic("Session Invité (Anonyme)")
                    !firebaseUser?.email.isNullOrBlank() -> parseSyntheticPhoneFromEmail(firebaseUser?.email) ?: (firebaseUser?.email ?: "")
                    !firebaseUser?.phoneNumber.isNullOrBlank() -> firebaseUser?.phoneNumber ?: ""
                    else -> parseSyntheticPhoneFromEmail(profile?.email) ?: (profile?.email ?: "")
                }
                OutlinedTextField(
                    value = accountIdentity,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(trDynamic("Identifiant du compte")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(trDynamic("Pseudo / Nom d'affichage")) },
                    leadingIcon = { Icon(Icons.Rounded.Person, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = deviceInput,
                    onValueChange = { deviceInput = it },
                    label = { Text(trDynamic("Modèle smartphone / PC")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = ramInput,
                    onValueChange = { ramInput = it.filter(Char::isDigit) },
                    label = { Text(trDynamic("Mémoire RAM (Go)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Préférences de jeu
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SportsEsports, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(trDynamic("Préférences de jeu"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(trDynamic("Plateformes favorites"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GameCategory.entries.forEach { cat ->
                                val selected = preferredPlatforms.any { it.equals(cat.label, ignoreCase = true) }
                                CategoryPill(
                                    label = cat.label,
                                    selected = selected,
                                    onClick = {
                                        preferredPlatforms = if (selected) {
                                            preferredPlatforms.filterNot { it.equals(cat.label, ignoreCase = true) }
                                        } else {
                                            preferredPlatforms + cat.label
                                        }
                                    }
                                )
                            }
                        }
                        Text(trDynamic("Mode de jeu préféré"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PlayMode.entries.forEach { mode ->
                                CategoryPill(
                                    label = tr(mode.label),
                                    selected = preferredPlayMode == mode.name,
                                    onClick = { preferredPlayMode = mode.name }
                                )
                            }
                        }
                        Text(trDynamic("Profil de performance"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Économie batterie", "Équilibré (60 FPS)", "Performance Max").forEach { perf ->
                                CategoryPill(
                                    label = trDynamic(perf),
                                    selected = performancePreference == perf,
                                    onClick = { performancePreference = perf }
                                )
                            }
                        }
                    }
                }
            }

            // Vérification compatibilité & état du téléphone
            item {
                val ramGbVal = hardwareSnapshot.ramGb ?: (ramInput.toDoubleOrNull() ?: 4.0)
                val pspOk = ramGbVal >= 2.0
                val ps2Ok = ramGbVal >= 4.0 && hardwareSnapshot.androidSdk >= 26
                val dolphinOk = ramGbVal >= 6.0 && hardwareSnapshot.androidSdk >= 28
                val winlatorOk = ramGbVal >= 8.0 && hardwareSnapshot.androidSdk >= 29

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Smartphone, null, tint = SuccessGreen)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                trDynamic("Compatibilité & État du téléphone"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    hardwareSnapshot = DeviceCompatibilityHelper.detectRealHardware(context)
                                    Toast.makeText(context, "Diagnostic matériel actualisé", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Actualiser", modifier = Modifier.size(18.dp))
                            }
                        }
                        DeviceSpecLine(Icons.Rounded.Smartphone, trDynamic("Appareil"), hardwareSnapshot.modelName)
                        DeviceSpecLine(Icons.Rounded.Memory, trDynamic("Processeur"), hardwareSnapshot.processor)
                        DeviceSpecLine(Icons.Rounded.Memory, trDynamic("RAM détectée"), hardwareSnapshot.ramLabel)
                        DeviceSpecLine(Icons.Rounded.Android, trDynamic("Système"), hardwareSnapshot.androidVersion)
                        DeviceSpecLine(Icons.Rounded.SportsEsports, "GPU", hardwareSnapshot.gpuRenderer)
                        DeviceSpecLine(Icons.Rounded.Storage, trDynamic("Stockage libre"), hardwareSnapshot.freeStorageLabel)

                        Text(trDynamic("Émulateurs compatibles :"), style = MaterialTheme.typography.labelMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EmulatorCompatChip("PPSSPP", pspOk)
                            EmulatorCompatChip("PS2 / Vita", ps2Ok)
                            EmulatorCompatChip("Dolphin", dolphinOk)
                            EmulatorCompatChip("Winlator / PS3", winlatorOk)
                        }

                        OutlinedButton(
                            onClick = {
                                deviceInput = hardwareSnapshot.modelName
                                hardwareSnapshot.ramGb?.let { ramInput = it.roundToLong().coerceAtLeast(1L).toString() }
                                Toast.makeText(context, "Caractéristiques détectées appliquées au profil", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(trDynamic("Appliquer ces infos matérielles à mon profil"))
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (isAnonymous) {
                            onRequireAuth()
                        } else {
                            onSaveProfile(
                                nameInput,
                                deviceInput,
                                ramInput.toLongOrNull() ?: 8L,
                                profile?.notificationsEnabled ?: true,
                                photoUrlInput,
                                preferredPlatforms,
                                preferredPlayMode,
                                performancePreference
                            )
                            onDismiss()
                        }
                    },
                    enabled = !importingAvatar && nameInput.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_profile_button")
                ) {
                    Icon(Icons.Rounded.Save, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isAnonymous) trDynamic("Créer un compte pour sauvegarder") else tr("Enregistrer"))
                }
            }
        }
    }
}

@Composable
private fun DeviceSpecLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$label : ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmulatorCompatChip(name: String, supported: Boolean) {
    Surface(
        color = if (supported) SuccessGreen.copy(alpha = 0.16f) else WarningAmber.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (supported) SuccessGreen.copy(alpha = 0.5f) else WarningAmber.copy(alpha = 0.5f))
    ) {
        Text(
            text = if (supported) "✓ $name" else "• $name (limité)",
            style = MaterialTheme.typography.labelSmall,
            color = if (supported) SuccessGreen else WarningAmber,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SecurityAndPasswordSheet(
    firebaseUser: FirebaseUser?,
    onAuthLinked: () -> Unit,
    onShowStatus: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val providerIds = firebaseUser?.providerData?.map { it.providerId }.orEmpty()
    val isAnonymous = firebaseUser?.isAnonymous == true
    val hasEmailProvider = providerIds.contains("password")
    val hasGoogleProvider = providerIds.contains("google.com")
    val hasTwitterProvider = providerIds.contains("twitter.com")
    val hasGitHubProvider = providerIds.contains("github.com")

    var newPassword by remember { mutableStateOf("") }
    var showPwd by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var feedbackMsg by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showLinkCredentialsDialog by remember { mutableStateOf(false) }

    SettingsSheetContainer(
        title = "Sécurité et mot de passe",
        subtitle = "Méthodes Firebase Auth reliées & protection du compte",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr("Fournisseurs de connexion intégrés"), style = MaterialTheme.typography.titleSmall)
                        ProviderStatusRow(tr("Adresse e-mail / Mot de passe"), hasEmailProvider)
                        ProviderStatusRow("Google", hasGoogleProvider)
                        ProviderStatusRow("X (Twitter)", hasTwitterProvider)
                        ProviderStatusRow("GitHub", hasGitHubProvider)
                        ProviderStatusRow(tr("Anonyme (Mode invité)"), isAnonymous)
                    }
                }
            }

            if (firebaseUser != null && (isAnonymous || !hasEmailProvider || !hasGoogleProvider || !hasTwitterProvider || !hasGitHubProvider)) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (isAnonymous) tr("Convertir mon compte anonyme en compte complet") else tr("Lier une autre méthode"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (!hasEmailProvider) {
                                OutlinedButton(
                                    onClick = { showLinkCredentialsDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Email, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(tr("Lier Adresse e-mail / Mot de passe"))
                                }
                            }
                            if (!hasGoogleProvider) {
                                OutlinedButton(
                                    onClick = {
                                        isBusy = true
                                        errorMsg = null
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {
                                                isBusy = false
                                                onShowStatus("Compte Google relié !")
                                                onAuthLinked()
                                            },
                                            onAuthError = {
                                                isBusy = false
                                                errorMsg = it
                                            },
                                            scope = scope,
                                            onAuthCancelled = { isBusy = false },
                                            linkToCurrentAnonymousUser = isAnonymous,
                                            linkToCurrentUser = true
                                        )
                                    },
                                    enabled = !isBusy,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(tr("Lier Google"))
                                }
                            }
                            if (!hasTwitterProvider) {
                                OutlinedButton(
                                    onClick = {
                                        isBusy = true
                                        errorMsg = null
                                        onOAuthProviderSignInClicked(
                                            context = context,
                                            providerId = "twitter.com",
                                            providerLabel = "X (Twitter)",
                                            scopes = emptyList(),
                                            onAuthSuccess = {
                                                isBusy = false
                                                onShowStatus("Compte X (Twitter) relié !")
                                                onAuthLinked()
                                            },
                                            onAuthError = {
                                                isBusy = false
                                                errorMsg = it
                                            },
                                            scope = scope,
                                            linkToCurrentAnonymousUser = isAnonymous,
                                            linkToCurrentUser = true
                                        )
                                    },
                                    enabled = !isBusy,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(tr("Lier X (Twitter)"))
                                }
                            }
                            if (!hasGitHubProvider) {
                                OutlinedButton(
                                    onClick = {
                                        isBusy = true
                                        errorMsg = null
                                        onOAuthProviderSignInClicked(
                                            context = context,
                                            providerId = "github.com",
                                            providerLabel = "GitHub",
                                            scopes = listOf("read:user", "user:email"),
                                            onAuthSuccess = {
                                                isBusy = false
                                                onShowStatus("Compte GitHub relié !")
                                                onAuthLinked()
                                            },
                                            onAuthError = {
                                                isBusy = false
                                                errorMsg = it
                                            },
                                            scope = scope,
                                            linkToCurrentAnonymousUser = isAnonymous,
                                            linkToCurrentUser = true
                                        )
                                    },
                                    enabled = !isBusy,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(tr("Lier GitHub"))
                                }
                            }
                        }
                    }
                }
            }

            if (hasEmailProvider && firebaseUser != null) {
                val syntheticPhone = parseSyntheticPhoneFromEmail(firebaseUser.email)
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                if (syntheticPhone != null) "Mot de passe & Compte téléphone" else "Mot de passe & Vérification e-mail",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = when {
                                    syntheticPhone != null -> "Numéro connecté (sans SMS) : $syntheticPhone"
                                    firebaseUser.isEmailVerified -> "Adresse e-mail vérifiée (${firebaseUser.email})"
                                    else -> "E-mail non vérifié (${firebaseUser.email})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (syntheticPhone != null || firebaseUser.isEmailVerified) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (syntheticPhone == null && !firebaseUser.isEmailVerified) {
                                OutlinedButton(
                                    onClick = {
                                        isBusy = true
                                        scope.launch {
                                            try {
                                                firebaseUser.sendEmailVerification().await()
                                                feedbackMsg = "Lien de vérification envoyé à ${firebaseUser.email}."
                                            } catch (e: CancellationException) {
                                                throw e
                                            } catch (e: Exception) {
                                                errorMsg = e.localizedMessage
                                            } finally {
                                                isBusy = false
                                            }
                                        }
                                    },
                                    enabled = !isBusy,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Renvoyer l'e-mail de vérification")
                                }
                            }
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("Nouveau mot de passe (min 6 car.)") },
                                trailingIcon = {
                                    IconButton(onClick = { showPwd = !showPwd }) {
                                        Icon(
                                            if (showPwd) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Afficher/Masquer"
                                        )
                                    }
                                },
                                visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    isBusy = true
                                    errorMsg = null
                                    feedbackMsg = null
                                    scope.launch {
                                        try {
                                            firebaseUser.updatePassword(newPassword).await()
                                            newPassword = ""
                                            feedbackMsg = "Mot de passe mis à jour !"
                                        } catch (e: CancellationException) {
                                            throw e
                                        } catch (e: Exception) {
                                            errorMsg = e.localizedMessage ?: "Reconnectez-vous récemment pour modifier le mot de passe."
                                        } finally {
                                            isBusy = false
                                        }
                                    }
                                },
                                enabled = !isBusy && newPassword.length >= 6,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Mettre à jour le mot de passe")
                            }
                            if (syntheticPhone == null) {
                                TextButton(
                                    onClick = {
                                        val mail = firebaseUser.email.orEmpty()
                                        if (mail.isNotBlank()) {
                                            scope.launch {
                                                try {
                                                    Firebase.auth.sendPasswordResetEmail(mail).await()
                                                    feedbackMsg = "Lien de réinitialisation envoyé à $mail."
                                                } catch (e: CancellationException) {
                                                    throw e
                                                } catch (e: Exception) {
                                                    errorMsg = e.localizedMessage
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Réinitialiser par e-mail")
                                }
                            }
                        }
                    }
                }
            }

            if (feedbackMsg != null) {
                item {
                    Text(feedbackMsg ?: "", color = SuccessGreen, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (errorMsg != null) {
                item {
                    Text(errorMsg ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showLinkCredentialsDialog) {
        CredentialsAuthDialog(
            isCreateAccount = true,
            linkToCurrentUser = firebaseUser != null,
            onToggleMode = {},
            onDismiss = { showLinkCredentialsDialog = false },
            onAuthSuccess = {
                showLinkCredentialsDialog = false
                onShowStatus("Méthode reliée avec succès !")
                onAuthLinked()
            },
            onSwitchToGoogle = {
                showLinkCredentialsDialog = false
                isBusy = true
                errorMsg = null
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        isBusy = false
                        onShowStatus("Compte Google relié !")
                        onAuthLinked()
                    },
                    onAuthError = {
                        isBusy = false
                        errorMsg = it
                    },
                    scope = scope,
                    onAuthCancelled = { isBusy = false },
                    linkToCurrentAnonymousUser = isAnonymous,
                    linkToCurrentUser = true
                )
            }
        )
    }
}

@Composable
private fun ProviderStatusRow(label: String, active: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Surface(
            color = if (active) SuccessGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = if (active) tr("Connecté") else tr("Disponible"),
                style = MaterialTheme.typography.labelSmall,
                color = if (active) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun LeaderboardSheet(
    leaderboardState: UiState<List<LeaderboardEntry>>,
    monthlyWinnersState: UiState<List<MonthlyWinnersRecord>> = UiState.Success(emptyList()),
    appConfig: AppPublicConfig = AppPublicConfig(),
    currentUserId: String,
    onDismiss: () -> Unit
) {
    SettingsSheetContainer(
        title = "Classement HA Gaming Pro",
        subtitle = "Top 3 du mois = 1 semaine VIP offerte automatiquement !",
        onDismiss = onDismiss
    ) {
        when (leaderboardState) {
            is UiState.Loading -> LoadingStateBox()
            is UiState.Error -> ErrorStateCard(leaderboardState.message)
            is UiState.Success -> {
                val entries = leaderboardState.data
                val latestMonthlyAward = (monthlyWinnersState as? UiState.Success)?.data?.firstOrNull()
                if (entries.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.EmojiEvents,
                        title = trDynamic("Classement en cours d'initialisation"),
                        subtitle = trDynamic("Télécharge des jeux, publie des avis et participe au forum pour gagner 1 semaine VIP !")
                    )
                } else {
                    val topThree = entries.take(3)
                    val remaining = entries.drop(3)
                    val myIndex = entries.indexOfFirst { it.userId == currentUserId }

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Monthly VIP Reward Banner
                        item {
                            Surface(
                                color = VipGold.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, VipGold.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = VipGold,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = trDynamic("Récompense mensuelle Top 3"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = VipGold
                                        )
                                        Text(
                                            text = trDynamic("Les 3 meilleurs joueurs du mois gagnent 1 semaine VIP (+10 DL, +15 avis, +20 forum)."),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (latestMonthlyAward != null && latestMonthlyAward.winnerNames.isNotEmpty()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "Derniers gagnants (${latestMonthlyAward.monthKey}) : ${latestMonthlyAward.winnerNames.joinToString(", ")}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SuccessGreen,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Podium Top 3 (#2 Left, #1 Center Raised, #3 Right)
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                val second = topThree.getOrNull(1)
                                val first = topThree.getOrNull(0)
                                val third = topThree.getOrNull(2)

                                Box(modifier = Modifier.weight(1f)) {
                                    if (second != null) {
                                        LeaderboardPodiumCard(
                                            rank = 2,
                                            entry = second,
                                            badgeTitle = com.example.model.resolveLoyaltyBadge(second.points, appConfig.badgeTiers).title,
                                            accentColor = Color(0xFFCBD5E1),
                                            podiumHeight = 162
                                        )
                                    }
                                }
                                Box(modifier = Modifier.weight(1.1f)) {
                                    if (first != null) {
                                        LeaderboardPodiumCard(
                                            rank = 1,
                                            entry = first,
                                            badgeTitle = com.example.model.resolveLoyaltyBadge(first.points, appConfig.badgeTiers).title,
                                            accentColor = VipGold,
                                            podiumHeight = 186
                                        )
                                    }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    if (third != null) {
                                        LeaderboardPodiumCard(
                                            rank = 3,
                                            entry = third,
                                            badgeTitle = com.example.model.resolveLoyaltyBadge(third.points, appConfig.badgeTiers).title,
                                            accentColor = Color(0xFFD97706),
                                            podiumHeight = 148
                                        )
                                    }
                                }
                            }
                        }

                        if (myIndex >= 0) {
                            val me = entries[myIndex]
                            val myBadge = com.example.model.resolveLoyaltyBadge(me.points, appConfig.badgeTiers)
                            val myBadgeColor = Color(myBadge.colorHex)
                            val nextTier = appConfig.badgeTiers
                                .ifEmpty { com.example.model.defaultBadgeTiers() }
                                .sortedBy { it.minPoints }
                                .firstOrNull { it.minPoints > me.points }
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "#${myIndex + 1}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text("Ta position (${me.displayName})", style = MaterialTheme.typography.titleSmall)
                                                Surface(
                                                    color = myBadgeColor.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        text = myBadge.title,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = myBadgeColor,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                "${me.downloadsCount} DL • ${me.reviewsCount} avis • ${me.forumPostsCount} sujets",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (nextTier != null) {
                                                Text(
                                                    "Prochain badge « ${nextTier.title} » à ${nextTier.minPoints} pts",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = VipGold
                                                )
                                            }
                                        }
                                        Text("${me.points} pts", style = MaterialTheme.typography.titleMedium, color = VipGold)
                                    }
                                }
                            }
                        }

                        if (remaining.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Autres joueurs classés",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        itemsIndexed(remaining, key = { _, item -> item.userId }) { idx, item ->
                            val rank = idx + 4
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "#$rank",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(38.dp)
                                    )
                                    UserAvatar(
                                        photoUrl = item.photoUrl,
                                        displayName = item.displayName,
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        val badge = com.example.model.resolveLoyaltyBadge(item.points, appConfig.badgeTiers)
                                        val badgeColor = Color(badge.colorHex)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                item.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            TierBadge(tier = item.resolvedTier())
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                badge.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = badgeColor
                                            )
                                            Text(
                                                "• ${item.downloadsCount} DL • ${item.reviewsCount} avis",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        "${item.points} pts",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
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

@Composable
private fun LeaderboardPodiumCard(
    rank: Int,
    entry: LeaderboardEntry,
    badgeTitle: String = "",
    accentColor: Color,
    podiumHeight: Int
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (rank == 1) 1.6.dp else 1.dp, accentColor.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(podiumHeight.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.18f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            UserAvatar(
                photoUrl = entry.photoUrl,
                displayName = entry.displayName,
                modifier = Modifier.size(if (rank == 1) 48.dp else 38.dp)
            )
            Text(
                text = entry.displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (badgeTitle.isNotBlank()) {
                Text(
                    text = badgeTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF93C5FD),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${entry.points} pts",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
                Text(
                    text = "+1 sem VIP",
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessGreen
                )
            }
        }
    }
}

@Composable
fun FavoritesSheet(
    favoritesState: UiState<List<UserFavorite>>,
    gamesCatalog: List<GameItem>,
    onOpenGame: (GameItem) -> Unit,
    onRemoveFavorite: (GameItem) -> Unit,
    onRemoveFavoriteById: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    SettingsSheetContainer(
        title = "Jeux favoris",
        subtitle = "Accès rapide à tes titres enregistrés",
        onDismiss = onDismiss
    ) {
        when (favoritesState) {
            is UiState.Loading -> LoadingStateBox()
            is UiState.Error -> ErrorStateCard(favoritesState.message)
            is UiState.Success -> {
                val list = favoritesState.data
                if (list.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Favorite,
                        title = tr("Aucun jeu favori"),
                        subtitle = tr("Appuie sur le cœur depuis la fiche d'un jeu pour l'ajouter ici.")
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(list, key = { it.id }) { fav ->
                            val match = gamesCatalog.firstOrNull {
                                it.id == fav.gameId || it.title.equals(fav.title, ignoreCase = true)
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (match != null) {
                                            onDismiss()
                                            onOpenGame(match)
                                        } else {
                                            Toast.makeText(context, "Ce jeu n'est plus dans le catalogue.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    GameCoverImage(
                                        imageKey = match?.coverImageKey ?: fav.coverImageKey,
                                        contentDescription = fav.title,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = trDynamic(match?.title ?: fav.title),
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = match?.category ?: fav.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (match == null) {
                                            Text(
                                                text = tr("Indisponible dans le catalogue"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            if (match != null) onRemoveFavorite(match)
                                            else onRemoveFavoriteById(fav.gameId.ifBlank { fav.id })
                                        }
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Retirer des favoris", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DownloadsSheet(
    downloadHistoryState: UiState<List<UserDownloadRecord>>,
    gamesCatalog: List<GameItem>,
    onOpenGame: (GameItem) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    SettingsSheetContainer(
        title = "Téléchargements",
        subtitle = "Historique complet de tes packages (${((downloadHistoryState as? UiState.Success)?.data?.size ?: 0)})",
        onDismiss = onDismiss
    ) {
        when (downloadHistoryState) {
            is UiState.Loading -> LoadingStateBox()
            is UiState.Error -> ErrorStateCard(downloadHistoryState.message)
            is UiState.Success -> {
                val list = downloadHistoryState.data
                if (list.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.DownloadDone,
                        title = tr("Aucun téléchargement"),
                        subtitle = tr("Tes téléchargements de jeux et applications Store apparaîtront automatiquement ici.")
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(list, key = { it.id }) { dl ->
                            val match = gamesCatalog.firstOrNull {
                                it.id == dl.gameId || it.title.equals(dl.title, ignoreCase = true)
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (match != null) {
                                            onDismiss()
                                            onOpenGame(match)
                                        } else {
                                            openExternalLink(context, dl.downloadUrl, "Lien de téléchargement indisponible")
                                        }
                                    }
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.DownloadDone, null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(trDynamic(dl.title), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${dl.category} • ${dl.version.ifBlank { "v${BuildConfig.VERSION_NAME}" }} • ${formatTimestamp(dl.downloadedAt)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (dl.downloadUrl.startsWith("http://") || dl.downloadUrl.startsWith("https://")) {
                                        IconButton(
                                            onClick = {
                                                openExternalLink(context, dl.downloadUrl, "Impossible d'ouvrir le lien")
                                            }
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = "Ouvrir le lien",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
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
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceAndLanguageSheet(
    userTier: VipTier,
    isAdmin: Boolean = false,
    currentThemeStyle: AppThemeStyle,
    onSelectThemeStyle: (AppThemeStyle) -> Unit,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenVip: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val canUseAllThemes = isAdmin || userTier.isAdFree
    val canUseAllLanguages = isAdmin || userTier != VipTier.FREE
    SettingsSheetContainer(
        title = "Apparence et langue",
        subtitle = "8 thèmes (${if (canUseAllThemes) "tous débloqués" else "1 gratuit + 7 VIP"}) & ${AppLanguage.entries.size} langues (${if (canUseAllLanguages) "toutes débloquées" else "FR gratuit + 14 VIP"})",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isAdmin) {
                item {
                    Surface(
                        color = VipGold.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VipGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = VipGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Compte Admin : aperçu complet débloqué. Pour les membres Gratuits, seuls « Mode clair » et « Français » sont accessibles (les 7 autres thèmes et 14 langues sont verrouillés VIP).",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.appearanceTitle, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppThemeStyle.entries.forEach { style ->
                        val isLocked = style.isVipOnly && !canUseAllThemes
                        val isSelected = currentThemeStyle == style
                        Surface(
                            onClick = {
                                if (isLocked) {
                                    Toast.makeText(context, "Thème VIP réservé aux abonnés Premium !", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                    onOpenVip()
                                } else {
                                    onSelectThemeStyle(style)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                width = if (isSelected) 1.6.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.testTag("theme_option_${style.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(style.previewColor)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(trDynamic(style.label), style = MaterialTheme.typography.labelMedium)
                                if (isLocked) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Rounded.Lock, contentDescription = "VIP", tint = VipGold, modifier = Modifier.size(14.dp))
                                } else if (isSelected) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Language, null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.languageTitle} (${AppLanguage.entries.size})", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val isLangLocked = lang != AppLanguage.FR && !isAdmin && userTier == VipTier.FREE
                        val isSelected = currentLanguage == lang
                        Surface(
                            onClick = {
                                if (isLangLocked) {
                                    Toast.makeText(context, "Langues étrangères réservées aux membres VIP !", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                    onOpenVip()
                                } else {
                                    onSelectLanguage(lang)
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.testTag("language_option_${lang.code}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${lang.flag} ${lang.nativeName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                if (isLangLocked) {
                                    Spacer(Modifier.width(5.dp))
                                    Icon(Icons.Rounded.Lock, contentDescription = "VIP", tint = VipGold, modifier = Modifier.size(13.dp))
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
fun NotificationsSettingsSheet(
    profile: UserProfile?,
    isAnonymous: Boolean,
    isVipOrAdmin: Boolean = false,
    isAdmin: Boolean = false,
    onOpenVip: () -> Unit = {},
    onToggleNotifications: (Boolean) -> Unit,
    onOpenNotificationsInbox: () -> Unit,
    onSyncFcmToken: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val themePrefs = remember(context) { ThemePreferences(context.applicationContext) }
    val newGamesEnabled by themePrefs.notifNewGames.collectAsStateWithLifecycle(initialValue = true)
    val announcementsEnabled by themePrefs.notifAnnouncements.collectAsStateWithLifecycle(initialValue = true)
    val tutorialsEnabled by themePrefs.notifTutorials.collectAsStateWithLifecycle(initialValue = true)
    val notifSound by themePrefs.notifSound.collectAsStateWithLifecycle(initialValue = NotificationSoundOption.SYSTEM.key)
    val storedFcmToken by themePrefs.fcmToken.collectAsStateWithLifecycle(initialValue = "")

    var notifPermissionGranted by remember {
        mutableStateOf(LocalNotificationHelper.hasNotificationPermission(context))
    }
    var enabled by remember(profile?.notificationsEnabled) {
        mutableStateOf(profile?.notificationsEnabled ?: true)
    }
    var refreshingToken by remember { mutableStateOf(false) }

    val activeToken = storedFcmToken.ifBlank { profile?.fcmToken.orEmpty() }

    LaunchedEffect(Unit) {
        if (activeToken.isBlank()) {
            refreshingToken = true
            LocalNotificationHelper.fetchAndSyncFcmToken(context) { token ->
                if (!isAnonymous) onSyncFcmToken?.invoke(token)
            }
            refreshingToken = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifPermissionGranted = granted
        if (granted) {
            enabled = true
            LocalNotificationHelper.ensureChannel(context)
            LocalNotificationHelper.syncFcmTopics(
                globalEnabled = true,
                newGamesEnabled = newGamesEnabled,
                announcementsEnabled = announcementsEnabled,
                tutorialsEnabled = tutorialsEnabled
            )
            if (!isAnonymous) {
                onToggleNotifications(true)
            }
            Toast.makeText(context, "Notifications push activées !", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permission refusée dans Android.", Toast.LENGTH_SHORT).show()
        }
    }

    SettingsSheetContainer(
        title = "Notifications Push",
        subtitle = "Alertes nouveaux jeux, annonces & tutoriels",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Permission Status Card
            item {
                Surface(
                    color = if (notifPermissionGranted) SuccessGreen.copy(alpha = 0.12f)
                    else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        1.dp,
                        if (notifPermissionGranted) SuccessGreen.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (notifPermissionGranted) Icons.Rounded.CheckCircle else Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = if (notifPermissionGranted) SuccessGreen else MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (notifPermissionGranted) trDynamic("Permission système autorisée")
                                    else trDynamic("Autorisation système requise"),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (notifPermissionGranted) {
                                        trDynamic("Votre appareil peut recevoir les alertes push en direct.")
                                    } else {
                                        trDynamic("Autorisez les notifications Android pour recevoir les nouveaux jeux, annonces et tutoriels.")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (!notifPermissionGranted) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                            }
                                            runCatching { context.startActivity(intent) }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("grant_notif_permission_button")
                                ) {
                                    Text(trDynamic("Autoriser"))
                                }
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                        runCatching { context.startActivity(intent) }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(trDynamic("Réglages Android"))
                                }
                            }
                        }
                    }
                }
            }

            // Master Toggle
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Notifications, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(trDynamic("Recevoir les notifications push"), style = MaterialTheme.typography.titleSmall)
                            Text(
                                trDynamic("Active ou désactive toutes les alertes"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { checked ->
                                enabled = checked
                                if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifPermissionGranted) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                LocalNotificationHelper.syncFcmTopics(
                                    globalEnabled = checked,
                                    newGamesEnabled = newGamesEnabled,
                                    announcementsEnabled = announcementsEnabled,
                                    tutorialsEnabled = tutorialsEnabled
                                )
                                if (!isAnonymous) {
                                    onToggleNotifications(checked)
                                }
                            },
                            modifier = Modifier.testTag("notifications_switch")
                        )
                    }
                }
            }

            // Per-topic subscriptions
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(trDynamic("Catégories d'alertes push"), style = MaterialTheme.typography.titleSmall)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(trDynamic("Nouveaux jeux & Mises à jour"), style = MaterialTheme.typography.bodyMedium)
                                Text(trDynamic("Alertes dès qu'un jeu est publié"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = newGamesEnabled,
                                enabled = enabled,
                                onCheckedChange = { checked ->
                                    scope.launch {
                                        themePrefs.setNotifTopics(newGames = checked)
                                        LocalNotificationHelper.syncFcmTopics(enabled, checked, announcementsEnabled, tutorialsEnabled)
                                    }
                                }
                            )
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(trDynamic("Annonces & Actualités"), style = MaterialTheme.typography.bodyMedium)
                                Text(trDynamic("Communiqués officiels HA Gaming Pro"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = announcementsEnabled,
                                enabled = enabled,
                                onCheckedChange = { checked ->
                                    scope.launch {
                                        themePrefs.setNotifTopics(announcements = checked)
                                        LocalNotificationHelper.syncFcmTopics(enabled, newGamesEnabled, checked, tutorialsEnabled)
                                    }
                                }
                            )
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(trDynamic("Nouveaux tutoriels"), style = MaterialTheme.typography.bodyMedium)
                                Text(trDynamic("Guides PPSSPP, PS2, Winlator & APK"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = tutorialsEnabled,
                                enabled = enabled,
                                onCheckedChange = { checked ->
                                    scope.launch {
                                        themePrefs.setNotifTopics(tutorials = checked)
                                        LocalNotificationHelper.syncFcmTopics(enabled, newGamesEnabled, announcementsEnabled, checked)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Notification Sound Selector (including System sound)
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(trDynamic("Sonnerie des notifications"), style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            trDynamic("Choisis un son personnalisé ou le son système de ton téléphone. Il sera joué automatiquement à chaque nouvelle alerte."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!isVipOrAdmin) {
                            Surface(
                                color = VipGold.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, VipGold.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onDismiss()
                                        onOpenVip()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = VipGold, modifier = Modifier.size(16.dp))
                                    Text(
                                        trDynamic("Sonneries personnalisées réservées aux abonnés VIP (Standard, Premium, Premium Plus Max). Seul le son système est gratuit."),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        NotificationSoundOption.entries.forEach { opt ->
                            val isSelected = notifSound.equals(opt.key, ignoreCase = true)
                            val isLocked = opt.isVipOnly && !isVipOrAdmin
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else if (isLocked) VipGold.copy(alpha = 0.35f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (isLocked) {
                                            Toast.makeText(context, "Sonnerie réservée aux membres VIP (Standard, Premium, Premium Plus Max) !", Toast.LENGTH_SHORT).show()
                                            onDismiss()
                                            onOpenVip()
                                        } else {
                                            scope.launch {
                                                themePrefs.setNotifSound(opt.key)
                                                LocalNotificationHelper.ensureChannel(context, opt.key)
                                                LocalNotificationHelper.playNotificationSound(context, opt.key)
                                            }
                                        }
                                    }
                                    .testTag("notif_sound_option_${opt.key.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isLocked) Icons.Rounded.Lock
                                        else if (isSelected) Icons.Rounded.RadioButtonChecked
                                        else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isLocked) VipGold
                                        else if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(trDynamic(opt.label), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            if (opt.isVipOnly) {
                                                Surface(
                                                    color = VipGold.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        "VIP",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = VipGold,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            trDynamic(opt.description),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (isLocked) {
                                                Toast.makeText(context, "Sonnerie réservée aux membres VIP (Standard, Premium, Premium Plus Max) !", Toast.LENGTH_SHORT).show()
                                                onDismiss()
                                                onOpenVip()
                                            } else {
                                                LocalNotificationHelper.playNotificationSound(context, opt.key)
                                            }
                                        },
                                        modifier = Modifier.testTag("play_notif_sound_${opt.key.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.VolumeUp,
                                            contentDescription = if (isLocked) "Sonnerie VIP" else "Écouter ${opt.label}",
                                            tint = if (isLocked) VipGold else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        if (!LocalNotificationHelper.hasNotificationPermission(context)) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                Toast.makeText(context, "Activez les notifications dans les réglages Android.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            LocalNotificationHelper.playNotificationSound(context, notifSound)
                            LocalNotificationHelper.showNotification(
                                context = context,
                                id = (System.currentTimeMillis() and 0xFFFF).toInt(),
                                title = "Test Push HA Gaming Pro",
                                body = "Vos notifications push sont bien activées pour les nouveaux jeux, annonces et tutoriels !",
                                type = NotificationType.ANNOUNCEMENT,
                                soundKey = notifSound
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(trDynamic("Tester une notification push"))
                }
            }

            // Firebase Cloud Messaging (FCM) Connection & Device Token Card (Admin only)
            if (isAdmin) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(
                            1.dp,
                            if (activeToken.isNotBlank()) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Firebase Cloud Messaging", style = MaterialTheme.typography.titleSmall)
                                Surface(
                                    color = if (activeToken.isNotBlank()) SuccessGreen.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (activeToken.isNotBlank()) tr("Connecté") else trDynamic("Initialisation..."),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (activeToken.isNotBlank()) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (activeToken.isNotBlank()) {
                                    "${trDynamic("Jeton appareil :")} ${activeToken.take(18)}...${activeToken.takeLast(12)}"
                                } else {
                                    trDynamic("En attente du jeton d'enregistrement Firebase Messaging.")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        if (activeToken.isNotBlank()) {
                                            clipboard.setText(AnnotatedString(activeToken))
                                            Toast.makeText(context, "Token FCM copié !", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Token non prêt, appuyez sur Actualiser.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    enabled = activeToken.isNotBlank(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("copy_fcm_token_button")
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(trDynamic("Copier token"), maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            refreshingToken = true
                                            LocalNotificationHelper.syncFcmTopics(
                                                globalEnabled = enabled && notifPermissionGranted,
                                                newGamesEnabled = newGamesEnabled,
                                                announcementsEnabled = announcementsEnabled,
                                                tutorialsEnabled = tutorialsEnabled
                                            )
                                            val fetched = LocalNotificationHelper.fetchAndSyncFcmToken(context) { token ->
                                                if (!isAnonymous) onSyncFcmToken?.invoke(token)
                                            }
                                            refreshingToken = false
                                            Toast.makeText(
                                                context,
                                                if (fetched != null) "Token & topics FCM synchronisés !" else "Impossible de joindre FCM.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    enabled = !refreshingToken,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("refresh_fcm_token_button")
                                ) {
                                    if (refreshingToken) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(trDynamic("Actualiser"), maxLines = 1)
                                }
                            }
                            Text(
                                text = "Topics : ${LocalNotificationHelper.allTopicNames.joinToString(" • ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenNotificationsInbox()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(trDynamic("Consulter l'historique des notifications"))
                }
            }
        }
    }
}

@Composable
fun ContactAndSupportSheet(
    appConfig: AppPublicConfig,
    isAnonymous: Boolean,
    isVipOrAdmin: Boolean = false,
    onOpenVip: () -> Unit = {},
    onRequireAuth: () -> Unit,
    onSubmitSupportIssue: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var issueText by remember { mutableStateOf("") }

    SettingsSheetContainer(
        title = "Contact et assistance",
        subtitle = "Réseaux officiels & signalement technique",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        com.example.ui.components.SocialNetworksGrid(
                            appConfig = appConfig,
                            title = tr("Réseaux sociaux")
                        )
                        OutlinedButton(
                            onClick = { openExternalLink(context, "mailto:${appConfig.supportEmail}", appConfig.supportEmail) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Email, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(appConfig.supportEmail)
                        }
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = if (!isVipOrAdmin) BorderStroke(1.dp, VipGold.copy(alpha = 0.45f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (isVipOrAdmin) Icons.Rounded.BugReport else Icons.Rounded.Lock,
                                null,
                                tint = if (isVipOrAdmin) MaterialTheme.colorScheme.primary else VipGold
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(trDynamic("Contact direct administrateur"), style = MaterialTheme.typography.titleSmall)
                        }
                        if (!isVipOrAdmin) {
                            Text(
                                trDynamic("Le contact direct avec l'administrateur est réservé aux membres VIP (Standard, Premium, Premium Plus Max)."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onOpenVip,
                                modifier = Modifier.fillMaxWidth().testTag("support_vip_upgrade_button")
                            ) {
                                Text(trDynamic("Débloquer avec un pass VIP"))
                            }
                        } else {
                            OutlinedTextField(
                                value = issueText,
                                onValueChange = { issueText = it },
                                label = { Text(trDynamic("Décris ton problème (min 5 car.)")) },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (isAnonymous) {
                                        onRequireAuth()
                                    } else {
                                        onSubmitSupportIssue(issueText)
                                        issueText = ""
                                        onDismiss()
                                    }
                                },
                                enabled = isAnonymous || issueText.trim().length >= 5,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isAnonymous) trDynamic("Se connecter pour contacter le support") else trDynamic("Envoyer au support"))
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
fun AboutUsSheet(
    appConfig: AppPublicConfig,
    onDismiss: () -> Unit
) {
    var selectedLegalDoc by remember { mutableStateOf<LegalDocumentType?>(null) }

    SettingsSheetContainer(
        title = "À propos de nous",
        subtitle = "HA Gaming Pro • Plateforme Multi-Plateformes",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ha_gaming_icon),
                        contentDescription = "Logo HA Gaming Pro",
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("HA Gaming Pro", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${tr("Version")} ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tr("Notre mission"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            tr("HA Gaming Pro rassemble les passionnés de jeux vidéo en Afrique et dans le monde : téléchargements vérifiés, analyse réelle de compatibilité smartphone, tutoriels détaillés, forum communautaire et assistance IA."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                Text(tr("Plateformes supportées"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameCategory.entries.forEach { cat ->
                        CategoryPill(label = cat.label, selected = false, onClick = {})
                    }
                }
            }
            item {
                AboutLegalLinksCard(
                    onSelectDocument = { doc -> selectedLegalDoc = doc }
                )
            }
            item {
                Text(
                    text = "${tr("Contact officiel")} : ${appConfig.supportEmail}\n© HA Gaming Pro — ${tr("Tous droits réservés.")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    selectedLegalDoc?.let { doc ->
        LegalDocumentSheet(
            documentType = doc,
            supportEmail = appConfig.supportEmail,
            onDismiss = { selectedLegalDoc = null }
        )
    }
}

private fun openExternalLink(context: android.content.Context, url: String, fallbackMsg: String) {
    if (url.isBlank() || (!url.startsWith("http://") && !url.startsWith("https://") && !url.startsWith("mailto:"))) {
        Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
    } else {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
        }
    }
}
