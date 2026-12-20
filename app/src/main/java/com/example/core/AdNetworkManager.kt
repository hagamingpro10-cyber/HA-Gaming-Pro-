package com.example.core

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
        return resolveBannerUnitId(config).isNotEmpty()
    }

    internal fun logLoadFailure(error: LoadAdError) {
        Log.w(TAG, "GMA Next-Gen banner failed to load: ${error.message}")
    }
}

/**
 * Native Google Mobile Ads GMA Next-Gen anchored adaptive banner.
 * Waits for background SDK initialization and collapses cleanly on failure.
 */
@Composable
fun AdNetworkBannerBar(
    appConfig: AppPublicConfig,
    visible: Boolean,
    onOpenVip: (() -> Unit)? = null,
    reloadToken: Int = 0,
    modifier: Modifier = Modifier
) {
    if (!visible || !appConfig.adsEnabled) return
    val unitId = remember(appConfig.admobBannerUnitId) {
        AdNetworkManager.resolveBannerUnitId(appConfig)
    }
    if (unitId.isEmpty()) return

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
        modifier = modifier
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
