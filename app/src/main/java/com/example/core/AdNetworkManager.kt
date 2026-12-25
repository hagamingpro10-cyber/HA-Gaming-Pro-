package com.example.core

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppPublicConfig
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError

object AdNetworkManager {
    private const val TAG = "GmaNextGenBanner"
    private const val LEGACY_SAMPLE_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
    const val DEFAULT_ADMOB_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"

    private val AD_UNIT_ID_REGEX = Regex("^ca-app-pub-\\d{10,20}/\\d{6,20}$")

    fun resolveBannerUnitId(config: AppPublicConfig): String {
        val candidate = config.admobBannerUnitId.trim()
        return when {
            candidate.isBlank() || candidate == LEGACY_SAMPLE_BANNER_ID -> DEFAULT_ADMOB_BANNER_UNIT_ID
            candidate.matches(AD_UNIT_ID_REGEX) -> candidate
            else -> ""
        }
    }

    fun hasAnyConfiguredSource(config: AppPublicConfig): Boolean {
        return (config.adsEnabled && resolveBannerUnitId(config).isNotEmpty()) ||
            (config.adsterraEnabled && hasAdsterraContent(config)) ||
            (config.monetagEnabled && hasMonetagContent(config))
    }

    fun hasAdsterraContent(config: AppPublicConfig): Boolean {
        return config.adsterraBannerCode.isNotBlank() ||
            config.adsterraNativeBannerCode.isNotBlank() ||
            config.adsterraSocialBarCode.isNotBlank() ||
            config.adsterraPopunderCode.isNotBlank() ||
            config.adsterraDirectLinkUrl.isNotBlank()
    }

    fun hasMonetagContent(config: AppPublicConfig): Boolean {
        return config.monetagBannerCode.isNotBlank() ||
            config.monetagNativeBannerCode.isNotBlank() ||
            config.monetagSocialBarCode.isNotBlank() ||
            config.monetagPopunderCode.isNotBlank() ||
            config.monetagDirectLinkUrl.isNotBlank()
    }

    private var lastDirectRedirectAtMs: Long = 0L
    private const val DIRECT_REDIRECT_COOLDOWN_MS = 75_000L

    fun resolveDirectLinkUrl(config: AppPublicConfig): String {
        val adsterra = if (config.adsterraEnabled && config.adsterraRedirectOnClick) config.adsterraDirectLinkUrl.trim() else ""
        if (adsterra.startsWith("https://") || adsterra.startsWith("http://")) return adsterra
        val monetag = if (config.monetagEnabled && config.monetagRedirectOnClick) config.monetagDirectLinkUrl.trim() else ""
        if (monetag.startsWith("https://") || monetag.startsWith("http://")) return monetag
        return ""
    }

    /**
     * Opens the configured Adsterra / Monetag direct link (Smartlink) on user content tap
     * for non-VIP users, with a cooldown so users can browse normally right after.
     */
    fun tryOpenDirectAdRedirect(
        context: android.content.Context,
        config: AppPublicConfig,
        canShowAds: Boolean
    ): Boolean {
        if (!canShowAds) return false
        val url = resolveDirectLinkUrl(config)
        if (url.isEmpty()) return false
        val now = System.currentTimeMillis()
        if (now - lastDirectRedirectAtMs < DIRECT_REDIRECT_COOLDOWN_MS) return false
        lastDirectRedirectAtMs = now
        return runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            true
        }.getOrDefault(false)
    }

    fun resolveOverlayHtmlCode(config: AppPublicConfig): Pair<String, String>? {
        if (config.adsterraEnabled) {
            when {
                config.adsterraSocialBarCode.isNotBlank() -> return "Adsterra" to config.adsterraSocialBarCode.trim()
                config.adsterraPopunderCode.isNotBlank() -> return "Adsterra" to config.adsterraPopunderCode.trim()
                config.adsterraNativeBannerCode.isNotBlank() -> return "Adsterra Native" to config.adsterraNativeBannerCode.trim()
            }
        }
        if (config.monetagEnabled) {
            when {
                config.monetagSocialBarCode.isNotBlank() -> return "Monetag" to config.monetagSocialBarCode.trim()
                config.monetagPopunderCode.isNotBlank() -> return "Monetag" to config.monetagPopunderCode.trim()
                config.monetagNativeBannerCode.isNotBlank() -> return "Monetag Native" to config.monetagNativeBannerCode.trim()
            }
        }
        return null
    }

    internal fun logLoadFailure(error: LoadAdError) {
        Log.w(TAG, "GMA Next-Gen banner failed to load: ${error.message}")
    }
}

/**
 * Supports Google AdMob (native GMA Next-Gen banner), Adsterra, and Monetag
 * (classic banner, native banner, and direct link click redirect).
 */
@Composable
fun AdNetworkBannerBar(
    appConfig: AppPublicConfig,
    visible: Boolean,
    onOpenVip: (() -> Unit)? = null,
    reloadToken: Int = 0,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    val hasAdMob = appConfig.adsEnabled && AdNetworkManager.resolveBannerUnitId(appConfig).isNotEmpty()
    val hasAdsterraBanner = appConfig.adsterraEnabled &&
        (appConfig.adsterraBannerCode.isNotBlank() || appConfig.adsterraNativeBannerCode.isNotBlank() || appConfig.adsterraDirectLinkUrl.isNotBlank())
    val hasMonetagBanner = appConfig.monetagEnabled &&
        (appConfig.monetagBannerCode.isNotBlank() || appConfig.monetagNativeBannerCode.isNotBlank() || appConfig.monetagDirectLinkUrl.isNotBlank())

    if (!hasAdMob && !hasAdsterraBanner && !hasMonetagBanner) return

    Column(modifier = modifier.fillMaxWidth()) {
        if (hasAdMob) {
            AdMobBannerHost(
                unitId = AdNetworkManager.resolveBannerUnitId(appConfig),
                reloadToken = reloadToken
            )
        } else if (hasAdsterraBanner) {
            val useNative = appConfig.adsterraBannerCode.isBlank() && appConfig.adsterraNativeBannerCode.isNotBlank()
            SponsoredWebAdBar(
                networkLabel = if (useNative) "Adsterra Native" else "Adsterra",
                htmlCode = if (useNative) appConfig.adsterraNativeBannerCode else appConfig.adsterraBannerCode,
                directLinkUrl = appConfig.adsterraDirectLinkUrl,
                redirectOnClick = appConfig.adsterraRedirectOnClick,
                accentColor = Color(0xFFEF4444),
                heightDp = if (useNative) 96 else 54,
                onOpenVip = onOpenVip
            )
        } else if (hasMonetagBanner) {
            val useNative = appConfig.monetagBannerCode.isBlank() && appConfig.monetagNativeBannerCode.isNotBlank()
            SponsoredWebAdBar(
                networkLabel = if (useNative) "Monetag Native" else "Monetag",
                htmlCode = if (useNative) appConfig.monetagNativeBannerCode else appConfig.monetagBannerCode,
                directLinkUrl = appConfig.monetagDirectLinkUrl,
                redirectOnClick = appConfig.monetagRedirectOnClick,
                accentColor = Color(0xFF2563EB),
                heightDp = if (useNative) 96 else 54,
                onOpenVip = onOpenVip
            )
        }
    }
}

/**
 * Centered modal/overlay ad host for pasted Adsterra/Monetag Social Bar, In-Page Push,
 * Popunder or Native Banner HTML/JS codes (dismissible, hidden for VIP users).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SponsoredCenterOverlayAd(
    appConfig: AppPublicConfig,
    visible: Boolean,
    onDismiss: () -> Unit,
    onOpenVip: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    val resolved = remember(appConfig) { AdNetworkManager.resolveOverlayHtmlCode(appConfig) } ?: return
    val (networkLabel, htmlCode) = resolved
    val context = LocalContext.current
    val redirectUrl = remember(appConfig) { AdNetworkManager.resolveDirectLinkUrl(appConfig) }
    val accent = if (networkLabel.startsWith("Adsterra")) Color(0xFFEF4444) else Color(0xFF2563EB)

    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onDismiss)
            .padding(horizontal = 16.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = redirectUrl.isNotEmpty()) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(redirectUrl)))
                    }
                }
                .testTag("sponsored_center_overlay_ad")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Annonce • $networkLabel",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onOpenVip != null) {
                            Text(
                                text = "Retirer (VIP)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.clickable { onOpenVip() }
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clickable { onDismiss() }
                                .testTag("sponsored_center_overlay_close")
                        ) {
                            Text(
                                text = "Fermer ✕",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                val wrapped = remember(htmlCode) {
                    "<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head><body style='margin:0;padding:8px;background:transparent;display:flex;align-items:center;justify-content:center;min-height:220px;'>$htmlCode</body></html>"
                }
                val webView = remember(context, wrapped) {
                    WebView(context).apply {
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.setSupportMultipleWindows(true)
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val target = request?.url?.toString().orEmpty()
                                if (target.startsWith("https://") || target.startsWith("http://")) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                                    }
                                    return true
                                }
                                return false
                            }
                        }
                        loadDataWithBaseURL("https://hagamingpro.blogspot.com", wrapped, "text/html", "utf-8", null)
                    }
                }
                DisposableEffect(webView) {
                    onDispose {
                        runCatching {
                            webView.stopLoading()
                            webView.destroy()
                        }
                    }
                }
                AndroidView(
                    factory = { webView },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                )
            }
        }
    }
}

/**
 * Dismissible In-Page Push / Social Bar slot for Adsterra & Monetag (hidden for VIP users).
 */
@Composable
fun SponsoredSocialBarOverlay(
    appConfig: AppPublicConfig,
    visible: Boolean,
    onDismiss: () -> Unit,
    onOpenVip: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    val useAdsterra = appConfig.adsterraEnabled && appConfig.adsterraSocialBarCode.isNotBlank()
    val useMonetag = appConfig.monetagEnabled && appConfig.monetagSocialBarCode.isNotBlank()
    if (!useAdsterra && !useMonetag) return

    val label = if (useAdsterra) "Adsterra Push" else "Monetag Push"
    val code = if (useAdsterra) appConfig.adsterraSocialBarCode else appConfig.monetagSocialBarCode
    val directUrl = if (useAdsterra) appConfig.adsterraDirectLinkUrl else appConfig.monetagDirectLinkUrl
    val redirect = if (useAdsterra) appConfig.adsterraRedirectOnClick else appConfig.monetagRedirectOnClick
    val accent = if (useAdsterra) Color(0xFFEF4444) else Color(0xFF2563EB)

    Column(modifier = modifier.fillMaxWidth()) {
        SponsoredWebAdBar(
            networkLabel = label,
            htmlCode = code,
            directLinkUrl = directUrl,
            redirectOnClick = redirect,
            accentColor = accent,
            heightDp = 76,
            onOpenVip = onOpenVip,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun AdMobBannerHost(
    unitId: String,
    reloadToken: Int
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val isSdkInitialized by AdMobRewardedManager.isInitialized.collectAsStateWithLifecycle()
    var isLoaded by remember(unitId, reloadToken) { mutableStateOf(false) }

    LaunchedEffect(context) {
        AdMobRewardedManager.initialize(context)
    }

    if (!isSdkInitialized) return

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isLoaded) Modifier else Modifier.height(0.dp))
            .testTag("admob_banner_bar")
    ) {
        val widthDp = maxWidth.value.toInt().coerceAtLeast(320)
        val adSize = remember(context, widthDp) {
            runCatching {
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
            }.getOrDefault(AdSize.BANNER)
        }

        val adView = remember(context, unitId, adSize, reloadToken) {
            runCatching {
                AdView(context).apply {
                    val request = BannerAdRequest.Builder(unitId, adSize).build()
                    loadAd(
                        request,
                        object : AdLoadCallback<BannerAd> {
                            override fun onAdLoaded(ad: BannerAd) {
                                mainHandler.post { isLoaded = true }
                            }

                            override fun onAdFailedToLoad(adError: LoadAdError) {
                                mainHandler.post { isLoaded = false }
                                AdNetworkManager.logLoadFailure(adError)
                            }
                        }
                    )
                }
            }.getOrNull()
        }

        if (adView != null) {
            DisposableEffect(adView) {
                onDispose {
                    runCatching { adView.destroy() }
                }
            }
            AndroidView(
                factory = { adView },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SponsoredWebAdBar(
    networkLabel: String,
    htmlCode: String,
    directLinkUrl: String,
    redirectOnClick: Boolean,
    accentColor: Color,
    heightDp: Int = 54,
    onOpenVip: (() -> Unit)?,
    onDismiss: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val cleanUrl = directLinkUrl.trim()
    val hasValidUrl = cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")
    val cleanCode = htmlCode.trim()

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clickable(enabled = hasValidUrl && redirectOnClick) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl)))
                }
            }
            .testTag("sponsored_ad_bar_${networkLabel.lowercase().replace(" ", "_")}")
    ) {
        if (cleanCode.isNotEmpty()) {
            val wrapped = remember(cleanCode) {
                "<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head><body style='margin:0;padding:0;background:transparent;text-align:center;'>$cleanCode</body></html>"
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Annonce • $networkLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onOpenVip != null) {
                            Text(
                                text = "Retirer (VIP)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accentColor,
                                modifier = Modifier.clickable { onOpenVip() }
                            )
                        }
                        if (onDismiss != null) {
                            Text(
                                text = "Fermer",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable { onDismiss() }
                            )
                        }
                    }
                }
                val webView = remember(context, wrapped) {
                    WebView(context).apply {
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val target = request?.url?.toString().orEmpty()
                                if (redirectOnClick && (target.startsWith("https://") || target.startsWith("http://"))) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                                    }
                                    return true
                                }
                                return false
                            }
                        }
                        loadDataWithBaseURL("https://hagamingpro.blogspot.com", wrapped, "text/html", "utf-8", null)
                    }
                }
                DisposableEffect(webView) {
                    onDispose {
                        runCatching {
                            webView.stopLoading()
                            webView.destroy()
                        }
                    }
                }
                AndroidView(
                    factory = { webView },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heightDp.dp)
                )
            }
        } else if (hasValidUrl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Annonce sponsorisée • $networkLabel",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                    Text(
                        text = "Appuie pour découvrir le lien partenaire",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = "Ouvrir l'annonce",
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
