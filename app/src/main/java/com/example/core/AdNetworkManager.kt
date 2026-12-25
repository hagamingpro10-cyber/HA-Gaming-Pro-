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
            heightDp = 64,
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
