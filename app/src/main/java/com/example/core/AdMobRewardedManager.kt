package com.example.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

sealed interface RewardedAdUiState {
    data object Idle : RewardedAdUiState
    data object Loading : RewardedAdUiState
    data object Ready : RewardedAdUiState
    data class Unavailable(val reason: String) : RewardedAdUiState
}

/**
 * Manages normal Google Mobile Ads Rewarded Ads only.
 * Never auto-shows ads on launch and grants rewards exclusively inside OnUserEarnedRewardListener.
 */
object AdMobRewardedManager {
    private const val TAG = "AdMobRewardedManager"
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    private val initialized = AtomicBoolean(false)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var rewardedAd: RewardedAd? = null
    private var isLoading = false

    private val _adState = MutableStateFlow<RewardedAdUiState>(RewardedAdUiState.Idle)
    val adState: StateFlow<RewardedAdUiState> = _adState.asStateFlow()

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        if (initialized.compareAndSet(false, true)) {
            runCatching {
                MobileAds.initialize(appContext) {
                    mainHandler.post { loadRewardedAd(appContext) }
                }
            }.onFailure { err ->
                initialized.set(false)
                Log.w(TAG, "MobileAds initialization failed: ${err.message}")
                _adState.value = RewardedAdUiState.Unavailable(
                    "Service publicitaire temporairement indisponible."
                )
            }
        }
    }

    fun isAdReady(): Boolean = rewardedAd != null

    fun loadRewardedAd(context: Context) {
        val appContext = context.applicationContext
        mainHandler.post {
            if (!initialized.get()) {
                initialize(appContext)
                return@post
            }
            if (rewardedAd != null) {
                _adState.value = RewardedAdUiState.Ready
                return@post
            }
            if (isLoading) return@post

            isLoading = true
            _adState.value = RewardedAdUiState.Loading

            val adRequest = AdRequest.Builder().build()
            runCatching {
                RewardedAd.load(
                    appContext,
                    REWARDED_AD_UNIT_ID,
                    adRequest,
                    object : RewardedAdLoadCallback() {
                        override fun onAdLoaded(ad: RewardedAd) {
                            isLoading = false
                            rewardedAd = ad
                            _adState.value = RewardedAdUiState.Ready
                            Log.d(TAG, "Rewarded ad loaded.")
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            isLoading = false
                            rewardedAd = null
                            Log.w(TAG, "Rewarded ad failed to load: ${loadAdError.message}")
                            _adState.value = RewardedAdUiState.Unavailable(
                                "Aucune vidéo publicitaire disponible pour le moment."
                            )
                        }
                    }
                )
            }.onFailure { err ->
                isLoading = false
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
        // Clear reference immediately before showing so the same instance is never shown twice.
        rewardedAd = null
        _adState.value = RewardedAdUiState.Loading

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded ad showed fullscreen content.")
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Rewarded ad failed to show: ${adError.message}")
                rewardedAd = null
                _adState.value = RewardedAdUiState.Unavailable(
                    "La vidéo n'a pas pu s'afficher."
                )
                onUnavailable("La vidéo n'a pas pu s'afficher. Réessayez plus tard.")
                loadRewardedAd(appContext)
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded ad dismissed. rewardEarned=$rewardEarned")
                rewardedAd = null
                loadRewardedAd(appContext)
                if (!rewardEarned) {
                    onClosedWithoutReward()
                }
            }
        }

        runCatching {
            ad.show(activity) { rewardItem ->
                rewardEarned = true
                onRewardEarned(rewardItem.amount, rewardItem.type)
            }
        }.onFailure { err ->
            Log.w(TAG, "Exception showing rewarded ad: ${err.message}")
            rewardedAd = null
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
