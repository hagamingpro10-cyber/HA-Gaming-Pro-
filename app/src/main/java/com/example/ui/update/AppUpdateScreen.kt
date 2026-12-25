package com.example.ui.update

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.tr
import com.example.model.AppPublicConfig
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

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

@Composable
fun AppUpdateScreen(
    appConfig: AppPublicConfig,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentVersion = BuildConfig.VERSION_NAME
    val recommendedVersion = appConfig.recommendedVersion.trim().ifBlank { currentVersion }
    val updateNeeded = remember(currentVersion, recommendedVersion) {
        compareAppVersions(currentVersion, recommendedVersion) < 0
    }
    val statusColor = if (updateNeeded) WarningAmber else SuccessGreen
    val resolvedMessage = remember(appConfig, updateNeeded, recommendedVersion, currentVersion) {
        if (appConfig.updateMessageMode.equals("CUSTOM", ignoreCase = true) &&
            appConfig.updateCustomMessage.isNotBlank()
        ) {
            appConfig.updateCustomMessage.trim()
        } else if (updateNeeded) {
            "Une nouvelle version ($recommendedVersion) de H.A Gaming Pro est disponible ! Ta version actuelle ($currentVersion) est obsolète. Installe la mise à jour pour profiter des dernières fonctionnalités et correctifs."
        } else {
            "Parfait ! Ton application est à jour sur la version recommandée ($recommendedVersion) par l'administrateur."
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
                    text = tr("Vérification de la version recommandée"),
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

                if (updateNeeded || appConfig.updateUrl.isNotBlank()) {
                    val cleanUrl = appConfig.updateUrl.trim()
                    Button(
                        onClick = {
                            if (cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl)))
                                }.onFailure {
                                    Toast.makeText(context, "Impossible d'ouvrir le lien de mise à jour.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "URL de mise à jour non encore configurée par l'administrateur.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = cleanUrl.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (updateNeeded) Color(0xFF1D78FF) else MaterialTheme.colorScheme.surfaceContainerHigh,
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
                            text = if (updateNeeded) tr("Mettre à jour maintenant") else tr("Ouvrir la page de téléchargement"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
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
