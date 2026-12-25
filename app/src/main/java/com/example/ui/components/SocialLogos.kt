package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.tr
import com.example.model.AppPublicConfig

enum class SocialPlatform(
    val id: String,
    val label: String,
    val accentColor: Color
) {
    YOUTUBE("youtube", "YouTube", Color(0xFFFF0000)),
    TELEGRAM("telegram", "Telegram", Color(0xFF26A5E4)),
    WHATSAPP("whatsapp", "WhatsApp", Color(0xFF25D366)),
    WHATSAPP_CHANNEL("whatsapp_channel", "Chaîne WA", Color(0xFF128C7E)),
    TIKTOK("tiktok", "TikTok", Color(0xFFFE2C55)),
    DISCORD("discord", "Discord", Color(0xFF5865F2)),
    FACEBOOK("facebook", "Facebook", Color(0xFF1877F2)),
    INSTAGRAM("instagram", "Instagram", Color(0xFFE1306C))
}

@Composable
fun SocialBrandLogo(
    platform: SocialPlatform,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = platform.label }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val minSide = minOf(w, h)
            val cx = w / 2f
            val cy = h / 2f

            when (platform) {
                SocialPlatform.YOUTUBE -> {
                    drawRoundRect(
                        color = Color(0xFFFF0000),
                        topLeft = Offset(0f, h * 0.14f),
                        size = Size(w, h * 0.72f),
                        cornerRadius = CornerRadius(minSide * 0.22f, minSide * 0.22f)
                    )
                    val playPath = Path().apply {
                        moveTo(w * 0.41f, h * 0.34f)
                        lineTo(w * 0.67f, cy)
                        lineTo(w * 0.41f, h * 0.66f)
                        close()
                    }
                    drawPath(playPath, color = Color.White)
                }

                SocialPlatform.TELEGRAM -> {
                    drawCircle(color = Color(0xFF26A5E4), radius = minSide / 2f)
                    val plane = Path().apply {
                        moveTo(w * 0.22f, h * 0.50f)
                        lineTo(w * 0.76f, h * 0.28f)
                        lineTo(w * 0.64f, h * 0.74f)
                        lineTo(w * 0.46f, h * 0.59f)
                        lineTo(w * 0.39f, h * 0.68f)
                        lineTo(w * 0.40f, h * 0.55f)
                        close()
                    }
                    drawPath(plane, color = Color.White)
                    drawLine(
                        color = Color(0xFF1A84BC),
                        start = Offset(w * 0.40f, h * 0.55f),
                        end = Offset(w * 0.73f, h * 0.31f),
                        strokeWidth = minSide * 0.045f,
                        cap = StrokeCap.Round
                    )
                }

                SocialPlatform.WHATSAPP -> {
                    drawCircle(color = Color(0xFF25D366), radius = minSide / 2f)
                    val bubbleStroke = minSide * 0.085f
                    drawCircle(
                        color = Color.White,
                        radius = minSide * 0.28f,
                        style = Stroke(width = bubbleStroke)
                    )
                    val tail = Path().apply {
                        moveTo(w * 0.28f, h * 0.66f)
                        lineTo(w * 0.22f, h * 0.80f)
                        lineTo(w * 0.38f, h * 0.74f)
                        close()
                    }
                    drawPath(tail, color = Color.White)
                    val handset = Path().apply {
                        moveTo(w * 0.39f, h * 0.39f)
                        quadraticTo(w * 0.43f, h * 0.55f, w * 0.60f, h * 0.61f)
                    }
                    drawPath(
                        handset,
                        color = Color.White,
                        style = Stroke(width = minSide * 0.08f, cap = StrokeCap.Round)
                    )
                }

                SocialPlatform.WHATSAPP_CHANNEL -> {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF25D366), Color(0xFF075E54))
                        ),
                        radius = minSide / 2f
                    )
                    // Outer broadcast arcs & core center dot representing channel feed
                    drawCircle(color = Color.White, radius = minSide * 0.085f, center = Offset(w * 0.34f, h * 0.66f))
                    drawArc(
                        color = Color.White,
                        startAngle = -90f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(w * 0.04f, h * 0.36f),
                        size = Size(w * 0.60f, h * 0.60f),
                        style = Stroke(width = minSide * 0.08f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = -90f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(-w * 0.14f, h * 0.18f),
                        size = Size(w * 0.96f, h * 0.96f),
                        style = Stroke(width = minSide * 0.08f, cap = StrokeCap.Round)
                    )
                }

                SocialPlatform.TIKTOK -> {
                    drawRoundRect(
                        color = Color(0xFF0B0E14),
                        cornerRadius = CornerRadius(minSide * 0.24f, minSide * 0.24f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.16f),
                        cornerRadius = CornerRadius(minSide * 0.24f, minSide * 0.24f),
                        style = Stroke(width = minSide * 0.04f)
                    )
                    fun drawNote(dx: Float, dy: Float, tint: Color) {
                        val sw = minSide * 0.10f
                        drawArc(
                            color = tint,
                            startAngle = 90f,
                            sweepAngle = 225f,
                            useCenter = false,
                            topLeft = Offset(w * 0.26f + dx, h * 0.48f + dy),
                            size = Size(w * 0.28f, h * 0.28f),
                            style = Stroke(width = sw, cap = StrokeCap.Round)
                        )
                        drawLine(
                            color = tint,
                            start = Offset(w * 0.54f + dx, h * 0.62f + dy),
                            end = Offset(w * 0.54f + dx, h * 0.24f + dy),
                            strokeWidth = sw,
                            cap = StrokeCap.Round
                        )
                        drawArc(
                            color = tint,
                            startAngle = 180f,
                            sweepAngle = -90f,
                            useCenter = false,
                            topLeft = Offset(w * 0.54f + dx, h * 0.10f + dy),
                            size = Size(w * 0.36f, h * 0.28f),
                            style = Stroke(width = sw, cap = StrokeCap.Round)
                        )
                    }
                    drawNote(-minSide * 0.045f, -minSide * 0.03f, Color(0xFF25F4EE))
                    drawNote(minSide * 0.045f, minSide * 0.03f, Color(0xFFFE2C55))
                    drawNote(0f, 0f, Color.White)
                }

                SocialPlatform.DISCORD -> {
                    drawRoundRect(
                        color = Color(0xFF5865F2),
                        cornerRadius = CornerRadius(minSide * 0.24f, minSide * 0.24f)
                    )
                    val mascot = Path().apply {
                        moveTo(w * 0.30f, h * 0.32f)
                        lineTo(w * 0.70f, h * 0.32f)
                        quadraticTo(w * 0.80f, h * 0.48f, w * 0.75f, h * 0.68f)
                        lineTo(w * 0.62f, h * 0.71f)
                        lineTo(w * 0.57f, h * 0.64f)
                        lineTo(w * 0.43f, h * 0.64f)
                        lineTo(w * 0.38f, h * 0.71f)
                        lineTo(w * 0.25f, h * 0.68f)
                        quadraticTo(w * 0.20f, h * 0.48f, w * 0.30f, h * 0.32f)
                        close()
                    }
                    drawPath(mascot, color = Color.White)
                    drawCircle(color = Color(0xFF5865F2), radius = minSide * 0.065f, center = Offset(w * 0.40f, h * 0.50f))
                    drawCircle(color = Color(0xFF5865F2), radius = minSide * 0.065f, center = Offset(w * 0.60f, h * 0.50f))
                }

                SocialPlatform.FACEBOOK -> {
                    drawCircle(color = Color(0xFF1877F2), radius = minSide / 2f)
                    val fPath = Path().apply {
                        moveTo(w * 0.64f, h * 0.22f)
                        lineTo(w * 0.54f, h * 0.22f)
                        quadraticTo(w * 0.46f, h * 0.22f, w * 0.46f, h * 0.34f)
                        lineTo(w * 0.46f, h * 0.84f)
                    }
                    drawPath(
                        fPath,
                        color = Color.White,
                        style = Stroke(width = minSide * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.35f, h * 0.49f),
                        end = Offset(w * 0.62f, h * 0.49f),
                        strokeWidth = minSide * 0.12f,
                        cap = StrokeCap.Round
                    )
                }

                SocialPlatform.INSTAGRAM -> {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF58529),
                                Color(0xFFDD2A7B),
                                Color(0xFF8134AF),
                                Color(0xFF515BD4)
                            ),
                            start = Offset(0f, h),
                            end = Offset(w, 0f)
                        ),
                        cornerRadius = CornerRadius(minSide * 0.26f, minSide * 0.26f)
                    )
                    val inset = minSide * 0.19f
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(inset, inset),
                        size = Size(w - inset * 2, h - inset * 2),
                        cornerRadius = CornerRadius(minSide * 0.17f, minSide * 0.17f),
                        style = Stroke(width = minSide * 0.08f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = minSide * 0.16f,
                        style = Stroke(width = minSide * 0.08f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = minSide * 0.055f,
                        center = Offset(w * 0.69f, h * 0.31f)
                    )
                }
            }
        }
    }
}

fun resolveSocialUrl(platform: SocialPlatform, appConfig: AppPublicConfig): String = when (platform) {
    SocialPlatform.YOUTUBE -> appConfig.youtubeUrl
    SocialPlatform.TELEGRAM -> appConfig.telegramUrl
    SocialPlatform.WHATSAPP -> appConfig.whatsappUrl
    SocialPlatform.WHATSAPP_CHANNEL -> appConfig.whatsappChannelUrl
    SocialPlatform.TIKTOK -> appConfig.tiktokUrl
    SocialPlatform.DISCORD -> appConfig.discordUrl
    SocialPlatform.FACEBOOK -> appConfig.facebookUrl
    SocialPlatform.INSTAGRAM -> appConfig.instagramUrl
}

fun launchSocialUrl(context: Context, platform: SocialPlatform, url: String) {
    val clean = url.trim()
    if (clean.isBlank() || (!clean.startsWith("http://") && !clean.startsWith("https://"))) {
        Toast.makeText(context, "${platform.label} : lien non configuré", Toast.LENGTH_SHORT).show()
        return
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(clean)))
    }.onFailure {
        Toast.makeText(context, "${platform.label} indisponible", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun SocialNetworksGrid(
    appConfig: AppPublicConfig,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    val context = LocalContext.current

    val visiblePlatforms = SocialPlatform.entries.filter { platform ->
        appConfig.hiddenSocialPlatforms.none { it.equals(platform.id, ignoreCase = true) }
    }
    val customLinks = appConfig.customSocialLinks.filter { it.name.isNotBlank() && it.url.isNotBlank() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
        visiblePlatforms.chunked(4).forEach { rowPlatforms ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowPlatforms.forEach { platform ->
                    val url = resolveSocialUrl(platform, appConfig)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, platform.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { launchSocialUrl(context, platform, url) }
                            .testTag("social_link_${platform.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            SocialBrandLogo(platform = platform, size = 34.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = tr(platform.label),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                repeat(4 - rowPlatforms.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
        if (customLinks.isNotEmpty()) {
            customLinks.chunked(2).forEach { rowLinks ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowLinks.forEach { link ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val clean = link.url.trim()
                                    if (clean.startsWith("http://") || clean.startsWith("https://")) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(clean)))
                                        }.onFailure {
                                            Toast.makeText(context, "${link.name} indisponible", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        Toast.makeText(context, "${link.name} : lien invalide", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .testTag("custom_social_${link.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = link.name,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (rowLinks.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
