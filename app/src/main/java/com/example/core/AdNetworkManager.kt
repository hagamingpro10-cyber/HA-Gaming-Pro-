package com.example.core

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.RectF
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.MotionEvent
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.AppPublicConfig
import kotlinx.coroutines.delay
import org.json.JSONArray

object AdNetworkManager {
    private const val AD_BASE_HOST = "hagamingpro.com"
    const val AD_BASE_URL = "https://hagamingpro.com/"
    const val DEFAULT_ADSTERRA_POPUNDER_SCRIPT =
        """<script data-cfasync="false" src="https://abscloud.org/1/904b08224e1c3249e78cb1eff195abde"></script>"""
    private const val POPUNDER_COOLDOWN_MS = 90L * 1000L

    @Volatile
    private var lastPopunderAttemptMs: Long = 0L

    @Volatile
    private var popunderWebViewRef: java.lang.ref.WeakReference<WebView>? = null

    @Volatile
    private var popunderOpenedDuringCurrentAttempt: Boolean = false

    fun registerPopunderWebView(webView: WebView?) {
        popunderWebViewRef = webView?.let { java.lang.ref.WeakReference(it) }
    }

    fun markPopunderOpened() {
        popunderOpenedDuringCurrentAttempt = true
    }

    fun notifyUserTapForPopunder(context: Context, config: AppPublicConfig) {
        if (!config.adsEnabled) return
        val now = System.currentTimeMillis()
        if (!canAttemptPopunder(now)) return
        markPopunderAttempted(now)
        popunderOpenedDuringCurrentAttempt = false

        val webView = popunderWebViewRef?.get()
        if (webView != null) {
            Handler(Looper.getMainLooper()).post {
                runCatching {
                    // Dispatch real synthetic JS gesture events to the loaded Adsterra popunder script
                    webView.evaluateJavascript(
                        """
                        (function() {
                          try {
                            var cx = Math.floor((window.innerWidth || 360) / 2);
                            var cy = Math.floor((window.innerHeight || 640) / 2);
                            var opts = { bubbles: true, cancelable: true, view: window, clientX: cx, clientY: cy };
                            ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click'].forEach(function(type) {
                              var ev = new MouseEvent(type, opts);
                              document.dispatchEvent(ev);
                              if (document.body) document.body.dispatchEvent(ev);
                            });
                          } catch (e) {}
                        })();
                        """.trimIndent(),
                        null
                    )
                }
                // Fallback to Direct Link only if the popunder script didn't open a window within 1.5s
                val direct = activeDirectLink(config)
                if (direct.startsWith("http://") || direct.startsWith("https://")) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (!popunderOpenedDuringCurrentAttempt) {
                            markPopunderOpened()
                            openExternalUrl(context, Uri.parse(direct))
                        }
                    }, 1500L)
                }
            }
        } else {
            val direct = activeDirectLink(config)
            if (direct.startsWith("http://") || direct.startsWith("https://")) {
                markPopunderOpened()
                openExternalUrl(context, Uri.parse(direct))
            }
        }
    }

    fun activeDirectLink(config: AppPublicConfig): String {
        val provider = config.adNetworkProvider.uppercase()
        return when (provider) {
            "ADSTERRA" -> config.adsterraDirectLink.ifBlank { config.monetagDirectLink }
            "BOTH" -> config.monetagDirectLink.ifBlank { config.adsterraDirectLink }
            else -> config.monetagDirectLink.ifBlank { config.adsterraDirectLink }
        }.trim()
    }

    fun hasAnyConfiguredSource(config: AppPublicConfig): Boolean {
        return config.monetagZoneId.isNotBlank() ||
            config.monetagScriptTag.isNotBlank() ||
            config.monetagDirectLink.isNotBlank() ||
            config.adsterraBannerKey.isNotBlank() ||
            config.adsterraSocialBarScript.isNotBlank() ||
            config.adsterraDirectLink.isNotBlank() ||
            DEFAULT_ADSTERRA_POPUNDER_SCRIPT.isNotBlank()
    }

    fun hasOverlayScript(config: AppPublicConfig): Boolean {
        return config.adsEnabled && (
            config.monetagScriptTag.isNotBlank() ||
                config.monetagZoneId.isNotBlank() ||
                config.adsterraSocialBarScript.isNotBlank() ||
                DEFAULT_ADSTERRA_POPUNDER_SCRIPT.isNotBlank() ||
                (config.adsterraBannerKey.contains("<script", ignoreCase = true) &&
                    !config.adsterraBannerKey.contains("atOptions", ignoreCase = true))
            )
    }

    fun openSponsoredDirectLink(context: Context, config: AppPublicConfig): Boolean {
        val url = activeDirectLink(config)
        if (url.isBlank() || (!url.startsWith("http://") && !url.startsWith("https://"))) {
            return false
        }
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun normalizeSnippet(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val withScriptWrapper = if (
            (trimmed.startsWith("https://", ignoreCase = true) ||
                trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("//")) &&
            !trimmed.contains("<script", ignoreCase = true)
        ) {
            val fixedUrl = if (trimmed.startsWith("//")) "https:$trimmed" else trimmed
            """<script src="$fixedUrl" async data-cfasync="false"></script>"""
        } else {
            trimmed
        }
        return withScriptWrapper
            .replace("src=\"//", "src=\"https://")
            .replace("src='//", "src='https://")
            .replace("\"//", "\"https://")
            .replace("'//", "'https://")
    }

    private fun buildMonetagSnippet(config: AppPublicConfig): String? {
        val tag = normalizeSnippet(config.monetagScriptTag)
        if (tag.isNotEmpty()) return tag
        val zone = config.monetagZoneId.trim()
        if (zone.isNotEmpty()) {
            return """<script src="https://alwingulla.com/88/tag.min.js" data-zone="$zone" async data-cfasync="false"></script>"""
        }
        return null
    }

    private fun buildAdsterraBannerSnippet(config: AppPublicConfig): String? {
        val rawKey = config.adsterraBannerKey.trim()
        if (rawKey.isEmpty()) return null
        return when {
            rawKey.contains("<script", ignoreCase = true) ||
                rawKey.contains("<div", ignoreCase = true) ||
                rawKey.contains("<ins", ignoreCase = true) -> normalizeSnippet(rawKey)
            rawKey.startsWith("http://", true) || rawKey.startsWith("https://", true) || rawKey.startsWith("//") ->
                normalizeSnippet(rawKey)
            else -> """
                <script type="text/javascript">
                  atOptions = {'key':'$rawKey','format':'iframe','height':50,'width':320,'params':{}};
                </script>
                <script type="text/javascript" src="https://www.highperformanceformat.com/$rawKey/invoke.js"></script>
            """.trimIndent()
        }
    }

    private fun buildAdsterraOverlaySnippet(config: AppPublicConfig): String? {
        val parts = buildList {
            val socialSource = config.adsterraSocialBarScript.ifBlank { DEFAULT_ADSTERRA_POPUNDER_SCRIPT }
            val social = normalizeSnippet(socialSource)
            if (social.isNotEmpty()) add(social)
            val rawBanner = config.adsterraBannerKey.trim()
            if (rawBanner.contains("<script", ignoreCase = true) &&
                !rawBanner.contains("atOptions", ignoreCase = true)
            ) {
                add(normalizeSnippet(rawBanner))
            }
        }
        return parts.joinToString("\n").ifBlank { null }
    }

    fun canAttemptPopunder(nowMs: Long = System.currentTimeMillis()): Boolean {
        return (nowMs - lastPopunderAttemptMs) >= POPUNDER_COOLDOWN_MS
    }

    fun markPopunderAttempted(nowMs: Long = System.currentTimeMillis()) {
        lastPopunderAttemptMs = nowMs
    }

    fun buildBannerHtml(config: AppPublicConfig, preferAdsterraOnBoth: Boolean = false): String? {
        val provider = config.adNetworkProvider.uppercase()
        val adsterraBanner = buildAdsterraBannerSnippet(config)
        val monetagBanner = buildMonetagSnippet(config)

        val snippet = when (provider) {
            "ADSTERRA" -> adsterraBanner
            "BOTH" -> if (preferAdsterraOnBoth) {
                adsterraBanner ?: monetagBanner
            } else {
                adsterraBanner ?: monetagBanner
            }
            else -> monetagBanner ?: adsterraBanner
        } ?: return null

        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0" />
              <style>
                html, body {
                  margin: 0;
                  padding: 0;
                  width: 100%;
                  height: 54px;
                  background: transparent;
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  overflow: hidden;
                }
                img, iframe {
                  max-width: 100% !important;
                  max-height: 54px !important;
                  border: 0;
                }
              </style>
            </head>
            <body>
              $snippet
            </body>
            </html>
        """.trimIndent()
    }

    fun buildOverlayHtml(config: AppPublicConfig, preferAdsterraOnBoth: Boolean = false): String? {
        val provider = config.adNetworkProvider.uppercase()
        val adsterraOverlay = buildAdsterraOverlaySnippet(config)
        val monetagOverlay = buildMonetagSnippet(config)

        val snippets = when (provider) {
            "ADSTERRA" -> listOfNotNull(adsterraOverlay, monetagOverlay)
            "BOTH" -> if (preferAdsterraOnBoth) {
                listOfNotNull(adsterraOverlay, monetagOverlay)
            } else {
                listOfNotNull(monetagOverlay, adsterraOverlay)
            }
            else -> listOfNotNull(adsterraOverlay, monetagOverlay)
        }.distinct()
        val combined = snippets.joinToString("\n").trim()
        if (combined.isEmpty()) return null

        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
              <style>
                html, body {
                  margin: 0;
                  padding: 0;
                  width: 100%;
                  height: 100%;
                  background: transparent !important;
                  overflow: hidden;
                }
              </style>
            </head>
            <body>
              $combined
              <script>
                (function() {
                  function sendRects() {
                    try {
                      var vw = window.innerWidth || 1;
                      var vh = window.innerHeight || 1;
                      var rects = [];
                      var hasLargeModal = false;
                      var nodes = document.body.querySelectorAll('iframe, img, a, ins, div, section, aside');
                      for (var i = 0; i < nodes.length; i++) {
                        var el = nodes[i];
                        if (el.tagName === 'SCRIPT' || el.tagName === 'STYLE') continue;
                        var st = window.getComputedStyle(el);
                        if (!st || st.display === 'none' || st.visibility === 'hidden' || parseFloat(st.opacity || '1') <= 0.05) continue;
                        var r = el.getBoundingClientRect();
                        if (r.width < 48 || r.height < 28) continue;
                        if (r.bottom <= 0 || r.right <= 0 || r.top >= vh || r.left >= vw) continue;
                        var isPositioned = st.position === 'fixed' || st.position === 'absolute' || el.tagName === 'IFRAME';
                        var hasBg = st.backgroundColor && st.backgroundColor !== 'rgba(0, 0, 0, 0)' && st.backgroundColor !== 'transparent';
                        var hasDirectVisual = el.tagName === 'IFRAME' || el.tagName === 'IMG' || el.tagName === 'INS' || hasBg || (el.children.length === 0 && (el.innerText || '').trim().length > 2);
                        if (!isPositioned && !hasDirectVisual) continue;
                        if (el.tagName === 'DIV' && r.width >= vw * 0.98 && r.height >= vh * 0.95 && !hasBg) continue;
                        if (r.height >= vh * 0.35 && r.width >= vw * 0.55) {
                          hasLargeModal = true;
                        }
                        rects.push({
                          l: Math.max(0, r.left) / vw,
                          t: Math.max(0, r.top) / vh,
                          r: Math.min(vw, r.right) / vw,
                          b: Math.min(vh, r.bottom) / vh
                        });
                      }
                      if (window.HaAdBridge && window.HaAdBridge.onAdRects) {
                        window.HaAdBridge.onAdRects(JSON.stringify(rects), hasLargeModal);
                      }
                    } catch (e) {}
                  }
                  var obs = new MutationObserver(function() { sendRects(); });
                  if (document.body) {
                    obs.observe(document.body, { childList: true, subtree: true, attributes: true });
                  }
                  setInterval(sendRects, 650);
                  setTimeout(sendRects, 300);
                  setTimeout(sendRects, 1200);
                  setTimeout(sendRects, 2800);
                })();
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    internal fun isInternalAdHost(url: Uri): Boolean {
        val host = url.host?.lowercase() ?: return false
        return host == AD_BASE_HOST || host == "www.$AD_BASE_HOST" || host == "hagamingpro.app"
    }

    internal fun openExternalUrl(context: Context, uri: Uri) {
        val scheme = uri.scheme?.lowercase() ?: return
        if (scheme != "http" && scheme != "https") return
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}

private class PassThroughAdWebView(context: Context) : WebView(context) {
    @Volatile
    var adHitZonesNormalized: List<RectF> = emptyList()

    @Volatile
    var modalActive: Boolean = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (modalActive) {
            return super.onTouchEvent(event)
        }
        val zones = adHitZonesNormalized
        if (zones.isEmpty() || width <= 0 || height <= 0) {
            return false
        }
        val nx = event.x / width.toFloat()
        val ny = event.y / height.toFloat()
        val insideAd = zones.any { it.contains(nx, ny) }
        return if (insideAd) super.onTouchEvent(event) else false
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun configureAdWebView(
    webView: WebView,
    context: Context,
    transparentBackground: Boolean,
    onPageFinishedCallback: () -> Unit = {},
    onMainFrameError: () -> Unit = {}
) {
    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        loadWithOverviewMode = true
        useWideViewPort = true
        javaScriptCanOpenWindowsAutomatically = true
        setSupportMultipleWindows(true)
        mediaPlaybackRequiresUserGesture = false
        userAgentString = userAgentString.replace("; wv", "")
    }
    CookieManager.getInstance().setAcceptCookie(true)
    CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
    webView.isVerticalScrollBarEnabled = false
    webView.isHorizontalScrollBarEnabled = false
    webView.setBackgroundColor(if (transparentBackground) AndroidColor.TRANSPARENT else 0x00000000)
    webView.webChromeClient = object : WebChromeClient() {
        override fun onCreateWindow(
            view: WebView?,
            isDialog: Boolean,
            isUserGesture: Boolean,
            resultMsg: Message?
        ): Boolean {
            val href = view?.hitTestResult?.extra
            if (!href.isNullOrBlank() && (href.startsWith("http://") || href.startsWith("https://"))) {
                AdNetworkManager.markPopunderOpened()
                AdNetworkManager.openExternalUrl(context, Uri.parse(href))
                return false
            }
            val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
            val helperWebView = WebView(context).apply {
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        v: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val target = request?.url ?: return false
                        AdNetworkManager.markPopunderOpened()
                        AdNetworkManager.openExternalUrl(context, target)
                        v?.destroy()
                        return true
                    }
                }
            }
            transport.webView = helperWebView
            resultMsg.sendToTarget()
            return true
        }
    }
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            onPageFinishedCallback()
        }

        override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?
        ) {
            if (request?.isForMainFrame == true) {
                onMainFrameError()
            }
        }

        override fun onReceivedHttpError(
            view: WebView?,
            request: WebResourceRequest?,
            errorResponse: WebResourceResponse?
        ) {
            if (request?.isForMainFrame == true) {
                onMainFrameError()
            }
        }

        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean {
            val target = request?.url ?: return false
            if (AdNetworkManager.isInternalAdHost(target)) return false
            AdNetworkManager.markPopunderOpened()
            AdNetworkManager.openExternalUrl(context, target)
            return true
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AdNetworkBannerBar(
    appConfig: AppPublicConfig,
    visible: Boolean,
    onOpenVip: (() -> Unit)? = null,
    preferAdsterraOnBoth: Boolean = false,
    reloadToken: Int = 0,
    modifier: Modifier = Modifier
) {
    if (!visible || !appConfig.adsEnabled) return
    val context = LocalContext.current
    val bannerHtml = remember(
        appConfig.adNetworkProvider,
        appConfig.monetagZoneId,
        appConfig.monetagScriptTag,
        appConfig.adsterraBannerKey,
        preferAdsterraOnBoth,
        reloadToken
    ) {
        AdNetworkManager.buildBannerHtml(appConfig, preferAdsterraOnBoth = preferAdsterraOnBoth)
    } ?: return

    var pageFinished by remember(bannerHtml) { mutableStateOf(false) }
    var hasVisualCreative by remember(bannerHtml) { mutableStateOf(false) }
    var loadTimedOut by remember(bannerHtml) { mutableStateOf(false) }
    var webViewRef by remember(bannerHtml) { mutableStateOf<WebView?>(null) }

    LaunchedEffect(bannerHtml, pageFinished, webViewRef) {
        val view = webViewRef ?: return@LaunchedEffect
        val probes = listOf(600L, 1400L, 2600L, 4500L, 7000L)
        probes.forEach { waitMs ->
            delay(waitMs)
            view.evaluateJavascript(
                """
                (function() {
                    var b = document.body;
                    if (!b) return false;
                    var els = b.querySelectorAll('img, iframe, ins, canvas, svg, a');
                    for (var i = 0; i < els.length; i++) {
                        var r = els[i].getBoundingClientRect();
                        if (r.width >= 24 && r.height >= 14) return true;
                    }
                    return ((b.innerText || '').trim().length > 4);
                })();
                """.trimIndent()
            ) { result ->
                if (result == "true") {
                    hasVisualCreative = true
                }
            }
        }
        if (!hasVisualCreative) {
            loadTimedOut = true
        }
    }

    val keepViewportMounted = !loadTimedOut || hasVisualCreative
    if (!keepViewportMounted) return

    Surface(
        color = Color.Transparent,
        border = if (hasVisualCreative) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        } else null,
        modifier = modifier
            .fillMaxWidth()
            .height(if (hasVisualCreative) 54.dp else 0.dp)
            .alpha(if (hasVisualCreative) 1f else 0f)
            .testTag("ad_network_banner_bar")
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val webView = remember(context, bannerHtml) {
                runCatching {
                    WebView(context).apply {
                        configureAdWebView(
                            webView = this,
                            context = context,
                            transparentBackground = true,
                            onPageFinishedCallback = { pageFinished = true },
                            onMainFrameError = { hasVisualCreative = false }
                        )
                        loadDataWithBaseURL(
                            AdNetworkManager.AD_BASE_URL,
                            bannerHtml,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                }.getOrNull()
            }
            if (webView != null) {
                webViewRef = webView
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
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Transparent full-screen overlay host for Adsterra Social Bar, In-Page Push,
 * and Monetag Vignette / Pop-up / MultiTag scripts — identical to how these ads
 * float over content on websites, while passing touches outside ad boxes through
 * to the app and providing a native close button when a modal overlay is displayed.
 */
@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Composable
fun AdNetworkOverlayLayer(
    appConfig: AppPublicConfig,
    visible: Boolean,
    preferAdsterraOnBoth: Boolean = true,
    reloadToken: Int = 0,
    modifier: Modifier = Modifier
) {
    if (!visible || !appConfig.adsEnabled) return
    val context = LocalContext.current
    val overlayHtml = remember(
        appConfig.adNetworkProvider,
        appConfig.monetagZoneId,
        appConfig.monetagScriptTag,
        appConfig.adsterraSocialBarScript,
        appConfig.adsterraBannerKey,
        preferAdsterraOnBoth,
        reloadToken
    ) {
        AdNetworkManager.buildOverlayHtml(appConfig, preferAdsterraOnBoth = preferAdsterraOnBoth)
    } ?: return

    var dismissedByUser by remember(overlayHtml) { mutableStateOf(false) }
    var hasModalOverlay by remember(overlayHtml) { mutableStateOf(false) }
    var hasAnyOverlay by remember(overlayHtml) { mutableStateOf(false) }
    var overlayPageFinished by remember(overlayHtml) { mutableStateOf(false) }
    var overlayWebViewRef by remember(overlayHtml) { mutableStateOf<PassThroughAdWebView?>(null) }

    if (dismissedByUser) return

    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    DisposableEffect(overlayWebViewRef) {
        AdNetworkManager.registerPopunderWebView(overlayWebViewRef)
        onDispose {
            AdNetworkManager.registerPopunderWebView(null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ad_network_overlay_layer")
    ) {
        val webView = remember(context, overlayHtml) {
            runCatching {
                PassThroughAdWebView(context).apply {
                    configureAdWebView(
                        webView = this,
                        context = context,
                        transparentBackground = true,
                        onPageFinishedCallback = { overlayPageFinished = true }
                    )
                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun onAdRects(rectsJson: String, isLargeModal: Boolean) {
                                val parsed = runCatching {
                                    val arr = JSONArray(rectsJson)
                                    buildList {
                                        for (i in 0 until arr.length()) {
                                            val o = arr.getJSONObject(i)
                                            add(
                                                RectF(
                                                    o.optDouble("l", 0.0).toFloat(),
                                                    o.optDouble("t", 0.0).toFloat(),
                                                    o.optDouble("r", 0.0).toFloat(),
                                                    o.optDouble("b", 0.0).toFloat()
                                                )
                                            )
                                        }
                                    }
                                }.getOrDefault(emptyList())
                                adHitZonesNormalized = parsed
                                modalActive = isLargeModal
                                mainHandler.post {
                                    hasAnyOverlay = parsed.isNotEmpty()
                                    hasModalOverlay = isLargeModal
                                }
                            }
                        },
                        "HaAdBridge"
                    )
                    loadDataWithBaseURL(
                        AdNetworkManager.AD_BASE_URL,
                        overlayHtml,
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            }.getOrNull()
        }

        if (webView != null) {
            overlayWebViewRef = webView
            DisposableEffect(webView) {
                onDispose {
                    runCatching {
                        webView.removeJavascriptInterface("HaAdBridge")
                        webView.stopLoading()
                        webView.destroy()
                    }
                }
            }
            AndroidView(
                factory = { webView },
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (hasAnyOverlay) 1f else 0.01f)
            )
        }

        if (hasModalOverlay) {
            Surface(
                color = Color(0xCC0B111E),
                shape = CircleShape,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(12.dp)
            ) {
                IconButton(
                    onClick = { dismissedByUser = true },
                    modifier = Modifier.testTag("dismiss_ad_overlay_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Fermer la publicité",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
