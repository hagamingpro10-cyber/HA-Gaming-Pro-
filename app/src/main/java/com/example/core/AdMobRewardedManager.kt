package com.example.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

sealed interface RewardedAdUiState {
    data object Idle : RewardedAdUiState
    data object Loading : RewardedAdUiState
    data object Ready : RewardedAdUiState
    data class Unavailable(val reason: String) : RewardedAdUiState
}

/**
 * Manages Google Mobile Ads GMA Next-Gen SDK initialization (on a background thread),
 * test Interstitial ads (shown only at natural transitions with cooldown), and
 * Rewarded ads (opt-in only, granting rewards strictly in OnUserEarnedRewardListener).
 */
object AdMobRewardedManager {
    private const val TAG = "GmaNextGenAds"
    const val ADMOB_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    private const val INTERSTITIAL_COOLDOWN_MS = 90L * 1000L

    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initStarted = AtomicBoolean(false)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    @Volatile
    private var rewardedAd: RewardedAd? = null
    @Volatile
    private var isRewardedLoading = false

    @Volatile
    private var interstitialAd: InterstitialAd? = null
    @Volatile
    private var isInterstitialLoading = false
    @Volatile
    private var lastInterstitialShownMs = 0L

    private val _adState = MutableStateFlow<RewardedAdUiState>(RewardedAdUiState.Idle)
    val adState: StateFlow<RewardedAdUiState> = _adState.asStateFlow()

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        if (!initStarted.compareAndSet(false, true)) return

        initScope.launch {
            runCatching {
                val config = InitializationConfig.Builder(ADMOB_APP_ID).build()
                MobileAds.initialize(appContext, config) {
                    _isInitialized.value = true
                    mainHandler.post {
                        loadInterstitialAd(appContext)
                        loadRewardedAd(appContext)
                    }
                }
            }.onFailure { err ->
                initStarted.set(false)
                _isInitialized.value = false
                Log.w(TAG, "GMA Next-Gen initialization failed: ${err.message}")
                mainHandler.post {
                    _adState.value = RewardedAdUiState.Unavailable(
                        "Service publicitaire temporairement indisponible."
                    )
                }
            }
        }
    }

    fun isAdReady(): Boolean = rewardedAd != null

    fun loadInterstitialAd(context: Context) {
        val appContext = context.applicationContext
        if (!_isInitialized.value) {
            initialize(appContext)
            return
        }
        mainHandler.post {
            if (interstitialAd != null || isInterstitialLoading) return@post
            isInterstitialLoading = true

            runCatching {
                val request = AdRequest.Builder(INTERSTITIAL_AD_UNIT_ID).build()
                InterstitialAd.load(
                    request,
                    object : AdLoadCallback<InterstitialAd> {
                        override fun onAdLoaded(ad: InterstitialAd) {
                            isInterstitialLoading = false
                            interstitialAd = ad
                            Log.d(TAG, "Interstitial ad loaded.")
                        }

                        override fun onAdFailedToLoad(adError: LoadAdError) {
                            isInterstitialLoading = false
                            interstitialAd = null
                            Log.w(TAG, "Interstitial failed to load: ${adError.message}")
                        }
                    }
                )
            }.onFailure { err ->
                isInterstitialLoading = false
                interstitialAd = null
                Log.w(TAG, "Interstitial load error: ${err.message}")
            }
        }
    }

    /**
     * Shows a preloaded test Interstitial only if ready and past cooldown.
     * Never blocks navigation if unavailable or on failure.
     */
    fun showInterstitialIfReady(
        activity: Activity,
        onComplete: () -> Unit = {}
    ) {
        val appContext = activity.applicationContext
        val now = System.currentTimeMillis()
        if ((now - lastInterstitialShownMs) < INTERSTITIAL_COOLDOWN_MS) {
            onComplete()
            return
        }

        val ad = interstitialAd
        if (ad == null || activity.isFinishing || activity.isDestroyed) {
            loadInterstitialAd(appContext)
            onComplete()
            return
        }

        interstitialAd = null
        lastInterstitialShownMs = now

        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                mainHandler.post {
                    loadInterstitialAd(appContext)
                    onComplete()
                }
            }

            override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                Log.w(TAG, "Interstitial failed to show: ${fullScreenContentError.message}")
                mainHandler.post {
                    loadInterstitialAd(appContext)
                    onComplete()
                }
            }
        }

        runCatching {
            ad.show(activity)
        }.onFailure { err ->
            Log.w(TAG, "Exception showing interstitial: ${err.message}")
            loadInterstitialAd(appContext)
            onComplete()
        }
    }

    fun loadRewardedAd(context: Context) {
        val appContext = context.applicationContext
        if (!_isInitialized.value) {
            initialize(appContext)
            return
        }
        mainHandler.post {
            if (rewardedAd != null) {
                _adState.value = RewardedAdUiState.Ready
                return@post
            }
            if (isRewardedLoading) return@post

            isRewardedLoading = true
            _adState.value = RewardedAdUiState.Loading

            runCatching {
                val adRequest = AdRequest.Builder(REWARDED_AD_UNIT_ID).build()
                RewardedAd.load(
                    adRequest,
                    object : AdLoadCallback<RewardedAd> {
                        override fun onAdLoaded(ad: RewardedAd) {
                            isRewardedLoading = false
                            rewardedAd = ad
                            mainHandler.post { _adState.value = RewardedAdUiState.Ready }
                            Log.d(TAG, "Rewarded ad loaded.")
                        }

                        override fun onAdFailedToLoad(adError: LoadAdError) {
                            isRewardedLoading = false
                            rewardedAd = null
                            Log.w(TAG, "Rewarded ad failed to load: ${adError.message}")
                            mainHandler.post {
                                _adState.value = RewardedAdUiState.Unavailable(
                                    "Aucune vidéo publicitaire disponible pour le moment."
                                )
                            }
                        }
                    }
                )
            }.onFailure { err ->
                isRewardedLoading = false
                rewardedAd = null
                Log.w(TAG, "Rewarded ad load error: ${err.message}")
                _adState.value = RewardedAdUiState.Unavailable(
                    "Impossible de charger la vidéo publicitaire."
                )
            }
        }
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: (amount: Int, type: String) -> Unit,
        onClosedWithoutReward: () -> Unit,
        onUnavailable: (reason: String) -> Unit
    ) {
        val appContext = activity.applicationContext
        val ad = rewardedAd
        if (ad == null) {
            onUnavailable("Aucune vidéo disponible pour le moment. Réessayez dans quelques instants.")
            loadRewardedAd(appContext)
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            onUnavailable("Impossible d'afficher la vidéo actuellement.")
            return
        }

        var rewardEarned = false
        rewardedAd = null
        _adState.value = RewardedAdUiState.Loading

        ad.adEventCallback = object : RewardedAdEventCallback {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded ad showed fullscreen content.")
            }

            override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                Log.w(TAG, "Rewarded ad failed to show: ${fullScreenContentError.message}")
                mainHandler.post {
                    _adState.value = RewardedAdUiState.Unavailable(
                        "La vidéo n'a pas pu s'afficher."
                    )
                    onUnavailable("La vidéo n'a pas pu s'afficher. Réessayez plus tard.")
                    loadRewardedAd(appContext)
                }
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded ad dismissed. rewardEarned=$rewardEarned")
                mainHandler.post {
                    loadRewardedAd(appContext)
                    if (!rewardEarned) {
                        onClosedWithoutReward()
                    }
                }
            }
        }

        runCatching {
            ad.show(activity) { rewardItem ->
                rewardEarned = true
                mainHandler.post {
                    onRewardEarned(rewardItem.amount, rewardItem.type)
                }
            }
        }.onFailure { err ->
            Log.w(TAG, "Exception showing rewarded ad: ${err.message}")
            _adState.value = RewardedAdUiState.Unavailable(
                "Erreur lors de l'affichage de la vidéo."
            )
            onUnavailable("Erreur lors de l'affichage de la vidéo. Réessayez plus tard.")
            loadRewardedAd(appContext)
        }
    }
}

fun Context.findHostActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
