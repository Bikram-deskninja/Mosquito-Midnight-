package com.example.ads

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Unity Ads configuration for Rewarded Video ONLY.
 * No banners, no interstitial popups.
 */
object UnityAdsConfig {
    const val GAME_ID = "800560904"
    const val REWARDED_PLACEMENT_ID = "Rewarded_Android"
    const val TEST_MODE = false
    const val NOT_READY_MESSAGE = "Ad not ready yet, please try again."

    fun isPlaceholderGameId(): Boolean =
        GAME_ID.isBlank() || GAME_ID == "REPLACE_WITH_UNITY_GAME_ID"
}

enum class RewardedAdState {
    IDLE,
    LOADING,
    READY,
    SHOWING,
    UNAVAILABLE
}

class UnityAdsManager(private val appContext: Context) {

    private val _adState = MutableStateFlow(RewardedAdState.IDLE)
    val adState: StateFlow<RewardedAdState> = _adState.asStateFlow()

    @Volatile
    private var isInitialized = false

    @Volatile
    private var isInitializing = false

    fun initialize() {
        if (isInitialized || isInitializing) return
        if (UnityAdsConfig.isPlaceholderGameId()) {
            Log.d(TAG, "Unity Ads Game ID is still placeholder; running in safe offline fallback.")
            _adState.value = RewardedAdState.UNAVAILABLE
            return
        }
        if (!hasNetworkConnection()) {
            _adState.value = RewardedAdState.UNAVAILABLE
            return
        }

        isInitializing = true
        _adState.value = RewardedAdState.LOADING
        try {
            UnityAds.initialize(
                appContext,
                UnityAdsConfig.GAME_ID,
                UnityAdsConfig.TEST_MODE,
                object : IUnityAdsInitializationListener {
                    override fun onInitializationComplete() {
                        isInitializing = false
                        isInitialized = true
                        Log.d(TAG, "Unity Ads initialization complete")
                        loadRewardedAd()
                    }

                    override fun onInitializationFailed(
                        error: UnityAds.UnityAdsInitializationError,
                        message: String
                    ) {
                        isInitializing = false
                        isInitialized = false
                        Log.w(TAG, "Unity Ads init failed: $error - $message")
                        _adState.value = RewardedAdState.UNAVAILABLE
                    }
                }
            )
        } catch (t: Throwable) {
            isInitializing = false
            isInitialized = false
            Log.w(TAG, "Unity Ads init threw exception", t)
            _adState.value = RewardedAdState.UNAVAILABLE
        }
    }

    fun loadRewardedAd() {
        if (!isInitialized || UnityAdsConfig.isPlaceholderGameId()) {
            _adState.value = RewardedAdState.UNAVAILABLE
            return
        }
        if (!hasNetworkConnection()) {
            _adState.value = RewardedAdState.UNAVAILABLE
            return
        }
        if (_adState.value == RewardedAdState.LOADING || _adState.value == RewardedAdState.READY) {
            return
        }
        _adState.value = RewardedAdState.LOADING
        try {
            UnityAds.load(
                UnityAdsConfig.REWARDED_PLACEMENT_ID,
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        Log.d(TAG, "Rewarded ad loaded: $placementId")
                        _adState.value = RewardedAdState.READY
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        Log.w(TAG, "Rewarded ad failed to load: $error - $message")
                        _adState.value = RewardedAdState.UNAVAILABLE
                    }
                }
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Unity Ads load threw exception", t)
            _adState.value = RewardedAdState.UNAVAILABLE
        }
    }

    /**
     * Shows a Rewarded Video if ready.
     * Reward is granted ONLY when onUnityAdsShowComplete receives COMPLETED.
     */
    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onAdSkipped: () -> Unit,
        onNotReady: (String) -> Unit
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onNotReady(UnityAdsConfig.NOT_READY_MESSAGE)
            return
        }
        if (UnityAdsConfig.isPlaceholderGameId() || !hasNetworkConnection()) {
            _adState.value = RewardedAdState.UNAVAILABLE
            onNotReady(UnityAdsConfig.NOT_READY_MESSAGE)
            return
        }
        if (!isInitialized) {
            initialize()
            onNotReady(UnityAdsConfig.NOT_READY_MESSAGE)
            return
        }
        if (_adState.value != RewardedAdState.READY) {
            loadRewardedAd()
            onNotReady(UnityAdsConfig.NOT_READY_MESSAGE)
            return
        }

        _adState.value = RewardedAdState.SHOWING
        try {
            UnityAds.show(
                activity,
                UnityAdsConfig.REWARDED_PLACEMENT_ID,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowFailure(
                        placementId: String,
                        error: UnityAds.UnityAdsShowError,
                        message: String
                    ) {
                        Log.w(TAG, "Rewarded ad show failed: $error - $message")
                        _adState.value = RewardedAdState.UNAVAILABLE
                        loadRewardedAd()
                        onNotReady(UnityAdsConfig.NOT_READY_MESSAGE)
                    }

                    override fun onUnityAdsShowStart(placementId: String) {
                        Log.d(TAG, "Rewarded ad started: $placementId")
                    }

                    override fun onUnityAdsShowClick(placementId: String) {
                        Log.d(TAG, "Rewarded ad clicked: $placementId")
                    }

                    override fun onUnityAdsShowComplete(
                        placementId: String,
                        state: UnityAds.UnityAdsShowCompletionState
                    ) {
                        _adState.value = RewardedAdState.IDLE
                        val completed = placementId == UnityAdsConfig.REWARDED_PLACEMENT_ID &&
                            state == UnityAds.UnityAdsShowCompletionState.COMPLETED
                        if (completed) {
                            onRewardEarned()
                        } else {
                            onAdSkipped()
                        }
                        loadRewardedAd()
                    }
                }
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Unity Ads show threw exception", t)
            _adState.value = RewardedAdState.UNAVAILABLE
            onNotReady(UnityAdsConfig.NOT_READY_MESSAGE)
        }
    }

    private fun hasNetworkConnection(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Throwable) {
            false
        }
    }

    companion object {
        private const val TAG = "UnityAdsManager"
    }
}
