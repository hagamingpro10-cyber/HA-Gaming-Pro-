package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.ImageImportHelper
import com.example.core.tr
import com.example.model.VipTier
import com.example.ui.theme.VipGold
import com.google.firebase.Timestamp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale

private fun resolveBundledDrawable(imageKey: String): Int? = when (imageKey) {
    "img_hero_gaming" -> R.drawable.img_hero_gaming
    "img_game_action" -> R.drawable.img_game_action
    "img_game_retro" -> R.drawable.img_game_retro
    "img_vip_banner" -> R.drawable.img_vip_banner
    "ha_gaming_icon" -> R.drawable.ha_gaming_icon
    "img_cat_psp_banner" -> R.drawable.img_cat_psp_banner
    "img_cat_ps_banner" -> R.drawable.img_cat_ps_banner
    "img_cat_ps2_banner" -> R.drawable.img_cat_ps2_banner
    "img_cat_nintendo_banner" -> R.drawable.img_cat_nintendo_banner
    "img_cat_mobile_banner" -> R.drawable.img_cat_mobile_banner
    "img_cat_gamehub" -> R.drawable.img_cat_gamehub
    "img_cat_gamehub_banner" -> R.drawable.img_cat_gamehub_banner
    "img_cat_winlator" -> R.drawable.img_cat_winlator
    "img_cat_dolphin" -> R.drawable.img_cat_dolphin
    "img_cat_dolphin_banner" -> R.drawable.img_cat_dolphin_banner
    "img_cat_pc" -> R.drawable.img_cat_pc
    "img_cat_pc_banner" -> R.drawable.img_cat_pc_banner
    else -> null
}

@Composable
fun GameCoverImage(
    imageKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackImageKey: String = "img_game_retro"
) {
    val bundledRes = resolveBundledDrawable(imageKey)
    val fallbackRes = resolveBundledDrawable(fallbackImageKey) ?: R.drawable.img_game_retro
    val decodedDataBitmap = remember(imageKey) {
        if (imageKey.startsWith("data:image/")) {
            ImageImportHelper.decodeDataUriToImageBitmap(imageKey)
        } else {
            null
        }
    }

    if (bundledRes != null) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(id = bundledRes)
        } else {
            null
        }
        AsyncImage(
            model = bundledRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            modifier = modifier,
            contentScale = contentScale
        )
    } else if (decodedDataBitmap != null) {
        Image(
            bitmap = decodedDataBitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else if (imageKey.startsWith("http://") || imageKey.startsWith("https://")) {
        AsyncImage(
            model = imageKey,
            contentDescription = contentDescription,
            placeholder = painterResource(id = fallbackRes),
            error = painterResource(id = fallbackRes),
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun SectionNumberBadge(
    number: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Text(
            text = number.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ItemIndexBadge(
    index: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF050912).copy(alpha = 0.82f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Text(
            text = "#${index + 1}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun UserAvatar(
    photoUrl: String?,
    displayName: String,
    modifier: Modifier = Modifier
) {
    val decodedDataBitmap = remember(photoUrl) {
        if (!photoUrl.isNullOrBlank() && photoUrl.startsWith("data:image/")) {
            ImageImportHelper.decodeDataUriToImageBitmap(photoUrl)
        } else {
            null
        }
    }
    if (decodedDataBitmap != null) {
        Image(
            bitmap = decodedDataBitmap,
            contentDescription = "Avatar de $displayName",
            modifier = modifier.clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else if (!photoUrl.isNullOrBlank()) {
        AsyncImage(
            model = photoUrl,
            contentDescription = "Avatar de $displayName",
            modifier = modifier.clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        val initials = displayName.trim().take(2).uppercase().ifBlank { "HA" }
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun TierBadge(
    tier: VipTier,
    modifier: Modifier = Modifier,
    labelOverride: String? = null
) {
    val bgColor = when (tier) {
        VipTier.FREE -> MaterialTheme.colorScheme.surfaceVariant
        VipTier.STANDARD -> MaterialTheme.colorScheme.primaryContainer
        VipTier.PREMIUM -> MaterialTheme.colorScheme.primary
        VipTier.PREMIUM_PLUS -> VipGold
    }
    val fgColor = when (tier) {
        VipTier.FREE -> MaterialTheme.colorScheme.onSurfaceVariant
        VipTier.STANDARD -> MaterialTheme.colorScheme.onPrimaryContainer
        VipTier.PREMIUM -> Color.White
        VipTier.PREMIUM_PLUS -> Color(0xFF050912)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (tier != VipTier.FREE) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = labelOverride ?: tier.label,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CategoryPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(50),
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun LoadingStateBox(
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    var isSlow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(8000L)
        isSlow = true
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
        Text(
            text = if (isSlow) {
                tr("Connexion lente… Tes contenus sont bien enregistrés, chargement en cours.")
            } else {
                tr("Chargement en cours...")
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (isSlow && onRetry != null) {
            OutlinedButton(
                onClick = {
                    isSlow = false
                    onRetry()
                },
                modifier = Modifier.testTag("loading_retry_button")
            ) {
                Text(tr("Réessayer"))
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector = Icons.Rounded.Inbox,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ErrorStateCard(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

fun formatTimestamp(ts: Timestamp?): String {
    if (ts == null) return "À l'instant"
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH)
    return sdf.format(ts.toDate())
}
