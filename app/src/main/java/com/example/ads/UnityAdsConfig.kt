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

    @Volatile
    private var lastErrorDetail: String? = null

    fun ensureLoaded() {
        if (!isInitialized) {
            if (!isInitializing) initialize()
        } else if (_adState.value != RewardedAdState.READY &&
            _adState.value != RewardedAdState.LOADING &&
            _adState.value != RewardedAdState.SHOWING
        ) {
            loadRewardedAd(preserveLastError = true)
        }
    }

    fun initialize() {
        if (isInitialized || isInitializing) return
        if (UnityAdsConfig.isPlaceholderGameId()) {
            lastErrorDetail = "Init error [INVALID_ARGUMENT]: Placeholder Game ID"
            Log.d(TAG, lastErrorDetail ?: "")
            _adState.value = RewardedAdState.UNAVAILABLE
            return
        }
        if (!hasNetworkConnection()) {
            lastErrorDetail = "Init error [NO_NETWORK]: No internet connection"
            _adState.value = RewardedAdState.UNAVAILABLE
            return
        }

        isInitializing = true
        lastErrorDetail = null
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
                        lastErrorDetail = null
                        _adState.value = RewardedAdState.IDLE
                        Log.d(TAG, "Unity Ads initialization complete")
                        loadRewardedAd()
                    }

                    override fun onInitializationFailed(
                        error: UnityAds.UnityAdsInitializationError,
                        message: String
                    ) {
                        isInitializing = false
                        isInitialized = false
                        val detail = "Init error [$error]: ${message.ifBlank { "unknown" }}"
                        lastErrorDetail = detail
                        Log.w(TAG, detail)
                        _adState.value = RewardedAdState.UNAVAILABLE
                    }
                }
            )
        } catch (t: Throwable) {
            isInitializing = false
            isInitialized = false
            val detail = "Init error [${t.javaClass.simpleName}]: ${t.message ?: "exception"}"
            lastErrorDetail = detail
            Log.w(TAG, detail, t)
            _adState.value = RewardedAdState.UNAVAILABLE
        }
    }

    fun loadRewardedAd(preserveLastError: Boolean = false) {
        if (!isInitialized) {
            if (lastErrorDetail == null) {
                lastErrorDetail = "Load error [NOT_INITIALIZED]: Unity Ads not initialized"
            }
            _adState.value = RewardedAdState.UNAVAILABLE
            return
        }
        if (UnityAdsConfig.isPlaceholderGameId()) {
            lastErrorDetail = "Load error [INVALID_ARGUMENT]: Placeholder Game ID"
            _adState.value = RewardedAdState.UNAVAILABLE
            return
        }
        if (!hasNetworkConnection()) {
            lastErrorDetail = "Load error [NO_NETWORK]: No internet connection"
            _adState.value = RewardedAdState.UNAVAILABLE
            return
        }
        if (_adState.value == RewardedAdState.LOADING || _adState.value == RewardedAdState.READY) {
            return
        }
        if (!preserveLastError) {
            lastErrorDetail = null
        }
        _adState.value = RewardedAdState.LOADING
        try {
            UnityAds.load(
                UnityAdsConfig.REWARDED_PLACEMENT_ID,
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        Log.d(TAG, "Rewarded ad loaded: $placementId")
                        lastErrorDetail = null
                        _adState.value = RewardedAdState.READY
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        val detail = "Load error [$error]: ${message.ifBlank { "unknown" }}"
                        lastErrorDetail = detail
                        Log.w(TAG, "$detail (placement=$placementId)")
                        _adState.value = RewardedAdState.UNAVAILABLE
                    }
                }
            )
        } catch (t: Throwable) {
            val detail = "Load error [${t.javaClass.simpleName}]: ${t.message ?: "exception"}"
            lastErrorDetail = detail
            Log.w(TAG, detail, t)
            _adState.value = RewardedAdState.UNAVAILABLE
        }
    }

    /**
     * Shows a Rewarded Video if ready.
     * Reward is granted ONLY when onUnityAdsShowComplete receives COMPLETED.
     * Always reports the exact Unity Ads init/load/show error code and message on failure.
     */
    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onAdSkipped: () -> Unit,
        onNotReady: (String) -> Unit
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onNotReady("Show error [INVALID_ACTIVITY]: Activity unavailable")
            return
        }
        if (UnityAdsConfig.isPlaceholderGameId()) {
            _adState.value = RewardedAdState.UNAVAILABLE
            onNotReady("Init error [INVALID_ARGUMENT]: Placeholder Game ID")
            return
        }
        if (!hasNetworkConnection()) {
            val detail = "Load error [NO_NETWORK]: No internet connection"
            lastErrorDetail = detail
            _adState.value = RewardedAdState.UNAVAILABLE
            onNotReady(detail)
            return
        }
        if (!isInitialized) {
            val reason = lastErrorDetail ?: if (isInitializing) {
                "Init status [INITIALIZING]: Please wait..."
            } else {
                "Init error [NOT_INITIALIZED]: Retrying init..."
            }
            if (!isInitializing) initialize()
            onNotReady(reason)
            return
        }
        if (_adState.value != RewardedAdState.READY) {
            val reason = lastErrorDetail ?: when (_adState.value) {
                RewardedAdState.LOADING -> "Load status [LOADING]: Ad still loading..."
                RewardedAdState.SHOWING -> "Show status [ALREADY_SHOWING]: Ad already active"
                else -> "Load error [NOT_READY]: ${UnityAdsConfig.NOT_READY_MESSAGE}"
            }
            loadRewardedAd(preserveLastError = true)
            onNotReady(reason)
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
                        val detail = "Show error [$error]: ${message.ifBlank { "unknown" }}"
                        lastErrorDetail = detail
                        Log.w(TAG, "$detail (placement=$placementId)")
                        _adState.value = RewardedAdState.UNAVAILABLE
                        loadRewardedAd(preserveLastError = true)
                        onNotReady(detail)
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
                        lastErrorDetail = null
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
            val detail = "Show error [${t.javaClass.simpleName}]: ${t.message ?: "exception"}"
            lastErrorDetail = detail
            Log.w(TAG, detail, t)
            _adState.value = RewardedAdState.UNAVAILABLE
            loadRewardedAd(preserveLastError = true)
            onNotReady(detail)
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
