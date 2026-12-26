package com.example.ui.update

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.core.ApkDownloadState
import com.example.core.InAppApkDownloader
import com.example.core.tr
import com.example.model.AppPublicConfig
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

fun compareAppVersions(current: String, recommended: String): Int {
    val curParts = current.trim().split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
    val recParts = recommended.trim().split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
    val maxLen = maxOf(curParts.size, recParts.size)
    for (i in 0 until maxLen) {
        val c = curParts.getOrElse(i) { 0 }
        val r = recParts.getOrElse(i) { 0 }
        if (c != r) return c.compareTo(r)
    }
    return 0
}

fun isAppUpdateAvailable(appConfig: AppPublicConfig): Boolean {
    val target = appConfig.recommendedVersion.trim()
    if (target.isEmpty()) return false
    return compareAppVersions(BuildConfig.VERSION_NAME, target) < 0
}

private fun resolveUpdateMessage(
    appConfig: AppPublicConfig,
    updateNeeded: Boolean,
    recommendedVersion: String,
    currentVersion: String
): String {
    return if (appConfig.updateMessageMode.equals("CUSTOM", ignoreCase = true) &&
        appConfig.updateCustomMessage.isNotBlank()
    ) {
        appConfig.updateCustomMessage.trim()
    } else if (updateNeeded) {
        "Une nouvelle version ($recommendedVersion) de H.A Gaming Pro est disponible ! Ta version actuelle ($currentVersion) est obsolète. Installe la mise à jour directement dans l'application pour profiter des nouveautés et correctifs."
    } else {
        "Parfait ! Ton application est à jour sur la version recommandée ($recommendedVersion) par l'administrateur."
    }
}

@Composable
fun InAppUpdateDialog(
    appConfig: AppPublicConfig,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentVersion = BuildConfig.VERSION_NAME
    val recommendedVersion = appConfig.recommendedVersion.trim().ifBlank { currentVersion }
    val cleanUrl = appConfig.updateUrl.trim()
    val message = remember(appConfig, recommendedVersion, currentVersion) {
        resolveUpdateMessage(appConfig, true, recommendedVersion, currentVersion)
    }

    var downloadState by remember { mutableStateOf<ApkDownloadState>(ApkDownloadState.Idle) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }

    val isDownloading = downloadState is ApkDownloadState.Resolving ||
        downloadState is ApkDownloadState.Downloading

    fun startInAppDownload() {
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) {
            Toast.makeText(
                context,
                "URL de mise à jour non encore configurée par l'administrateur.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        downloadJob?.cancel()
        downloadJob = scope.launch {
            val result = InAppApkDownloader.downloadApk(context, cleanUrl) { st ->
                downloadState = st
            }
            result.onSuccess { file ->
                downloadState = ApkDownloadState.ReadyToInstall(file)
                InAppApkDownloader.launchApkInstaller(context, file)
            }.onFailure { err ->
                downloadState = ApkDownloadState.Error(
                    err.localizedMessage ?: "Échec du téléchargement."
                )
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!isDownloading) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isDownloading,
            dismissOnClickOutside = !isDownloading
        ),
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Text(
                text = tr("Mise à jour disponible"),
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_update_popup_dialog")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VersionPillCard(
                        label = tr("Installée"),
                        value = "v$currentVersion",
                        accent = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    VersionPillCard(
                        label = tr("Nouvelle"),
                        value = "v$recommendedVersion",
                        accent = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                DownloadProgressSection(
                    downloadState = downloadState,
                    onInstall = { file -> InAppApkDownloader.launchApkInstaller(context, file) }
                )
            }
        },
        confirmButton = {
            when (val st = downloadState) {
                is ApkDownloadState.Idle -> {
                    Button(
                        onClick = { startInAppDownload() },
                        enabled = cleanUrl.isNotBlank(),
                        modifier = Modifier.testTag("popup_update_start_button")
                    ) {
                        Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Mettre à jour"), fontWeight = FontWeight.Bold)
                    }
                }
                is ApkDownloadState.Resolving, is ApkDownloadState.Downloading -> {
                    OutlinedButton(
                        onClick = {
                            downloadJob?.cancel()
                            downloadJob = null
                            downloadState = ApkDownloadState.Idle
                        },
                        modifier = Modifier.testTag("popup_update_cancel_button")
                    ) {
                        Text(tr("Annuler"))
                    }
                }
                is ApkDownloadState.ReadyToInstall -> {
                    Button(
                        onClick = { InAppApkDownloader.launchApkInstaller(context, st.file) },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color.White),
                        modifier = Modifier.testTag("popup_update_install_button")
                    ) {
                        Icon(Icons.Rounded.InstallMobile, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Installer maintenant"), fontWeight = FontWeight.Bold)
                    }
                }
                is ApkDownloadState.Error -> {
                    Button(
                        onClick = { startInAppDownload() },
                        modifier = Modifier.testTag("popup_update_retry_button")
                    ) {
                        Text(tr("Réessayer"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("popup_update_later_button")
                ) {
                    Text(tr("Plus tard"))
                }
            }
        }
    )
}

@Composable
fun AppUpdateScreen(
    appConfig: AppPublicConfig,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentVersion = BuildConfig.VERSION_NAME
    val recommendedVersion = appConfig.recommendedVersion.trim().ifBlank { currentVersion }
    val updateNeeded = remember(currentVersion, recommendedVersion) {
        compareAppVersions(currentVersion, recommendedVersion) < 0
    }
    val statusColor = if (updateNeeded) WarningAmber else SuccessGreen
    val resolvedMessage = remember(appConfig, updateNeeded, recommendedVersion, currentVersion) {
        resolveUpdateMessage(appConfig, updateNeeded, recommendedVersion, currentVersion)
    }

    var downloadState by remember { mutableStateOf<ApkDownloadState>(ApkDownloadState.Idle) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }

    val cleanUrl = appConfig.updateUrl.trim()

    fun startInAppDownload() {
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) {
            Toast.makeText(
                context,
                "URL de mise à jour non encore configurée par l'administrateur.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        downloadJob?.cancel()
        downloadJob = scope.launch {
            val result = InAppApkDownloader.downloadApk(context, cleanUrl) { st ->
                downloadState = st
            }
            result.onSuccess { file ->
                downloadState = ApkDownloadState.ReadyToInstall(file)
                InAppApkDownloader.launchApkInstaller(context, file)
            }.onFailure { err ->
                downloadState = ApkDownloadState.Error(
                    err.localizedMessage ?: "Échec du téléchargement."
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .testTag("app_update_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = tr("Mise à jour de l'application"),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold)
                )
                Text(
                    text = tr("Téléchargement direct dans l'application (0 à 100%)"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (updateNeeded) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = if (updateNeeded) tr("Nouvelle mise à jour disponible") else tr("Application à jour !"),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = statusColor,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = resolvedMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VersionPillCard(
                        label = tr("Version installée"),
                        value = "v$currentVersion",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    VersionPillCard(
                        label = tr("Version recommandée"),
                        value = "v$recommendedVersion",
                        accent = statusColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                DownloadProgressSection(
                    downloadState = downloadState,
                    onInstall = { file -> InAppApkDownloader.launchApkInstaller(context, file) }
                )

                if (updateNeeded || cleanUrl.isNotBlank()) {
                    when (val st = downloadState) {
                        is ApkDownloadState.Idle -> {
                            Button(
                                onClick = { startInAppDownload() },
                                enabled = cleanUrl.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (updateNeeded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (updateNeeded) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("app_update_download_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (updateNeeded) tr("Télécharger la mise à jour") else tr("Retélécharger la version"),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        is ApkDownloadState.Resolving, is ApkDownloadState.Downloading -> {
                            OutlinedButton(
                                onClick = {
                                    downloadJob?.cancel()
                                    downloadJob = null
                                    downloadState = ApkDownloadState.Idle
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("app_update_cancel_button")
                            ) {
                                Text(tr("Annuler le téléchargement"), fontWeight = FontWeight.Bold)
                            }
                        }
                        is ApkDownloadState.ReadyToInstall -> {
                            Button(
                                onClick = { InAppApkDownloader.launchApkInstaller(context, st.file) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SuccessGreen,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("app_update_install_button")
                            ) {
                                Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Installer maintenant"), fontWeight = FontWeight.Bold)
                            }
                        }
                        is ApkDownloadState.Error -> {
                            Button(
                                onClick = { startInAppDownload() },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("app_update_retry_button")
                            ) {
                                Text(tr("Réessayer le téléchargement"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadProgressSection(
    downloadState: ApkDownloadState,
    onInstall: (java.io.File) -> Unit
) {
    when (downloadState) {
        is ApkDownloadState.Idle -> Unit
        is ApkDownloadState.Resolving -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(
                    text = tr("Préparation du téléchargement direct..."),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        is ApkDownloadState.Downloading -> {
            val fraction = (downloadState.percent / 100f).coerceIn(0f, 1f)
            val sizeLabel = if (downloadState.totalBytes > 0L) {
                "${InAppApkDownloader.formatMb(downloadState.downloadedBytes)} / ${InAppApkDownloader.formatMb(downloadState.totalBytes)}"
            } else {
                InAppApkDownloader.formatMb(downloadState.downloadedBytes)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("in_app_update_progress_box"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${downloadState.percent}%",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = sizeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        is ApkDownloadState.ReadyToInstall -> {
            Surface(
                color = SuccessGreen.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "100% — ${tr("Téléchargement terminé !")}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SuccessGreen
                    )
                    Text(
                        text = tr("L'installateur Android est prêt. Appuie sur « Installer maintenant » si la fenêtre ne s'est pas ouverte."),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        is ApkDownloadState.Error -> {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = downloadState.message,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun VersionPillCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
        }
    }
}
