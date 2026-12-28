package com.example.game

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.UnityAdsManager
import com.example.audio.SoundEngine
import com.example.data.GamePrefs
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = GamePrefs(application)
    private val soundEngine = SoundEngine(application)
    private val engine = GameEngine()
    val adsManager = UnityAdsManager(application)

    private val _uiState = MutableStateFlow(
        engine.createTitleState(
            bestScore = prefs.endlessBestScore,
            bestSelfSlapStreak = prefs.endlessBestSelfSlapStreak,
            isMuted = prefs.isMuted,
            highestUnlockedNight = prefs.highestUnlockedNight,
            campaignRunNight = prefs.campaignRunNight,
            currentSeason = prefs.currentSeason,
            bestSeasonReached = prefs.bestSeasonReached,
            totalTeachersQuit = prefs.totalTeachersQuit,
            nightStarsMap = prefs.getAllNightStars(),
            isGoldenKingUnlocked = prefs.isGoldenKingUnlocked,
            useGoldenKingSkin = prefs.useGoldenKingSkin,
            totalSelfSlapsAllTime = prefs.totalSelfSlaps,
            totalStarsAllTime = prefs.getTotalStars(),
            showStory = !prefs.hasSeenStory,
            showTutorial = false
        ).copy(
            usedFreePowerUps = prefs.getUsedFreePowerUps(PowerUpType.entries.map { it.name }),
            totalPowerUpsUsed = prefs.totalPowerUpsUsed,
            isNeonSkinUnlocked = prefs.isNeonSkinUnlocked,
            isPhantomSkinUnlocked = prefs.isPhantomSkinUnlocked,
            selectedSkin = parseSkin(prefs.selectedSkinName)
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        soundEngine.isMuted = prefs.isMuted
        soundEngine.setMusicEnabled(prefs.isMusicEnabled)
        _uiState.value = _uiState.value.copy(isMusicEnabled = prefs.isMusicEnabled)
        soundEngine.startBackgroundMusic()
        adsManager.initialize()
    }

    fun onFrame(dtSeconds: Float) {
        val result = engine.tick(_uiState.value, dtSeconds)
        _uiState.value = result.state
        soundEngine.setHighTension(result.state.isHighTension)
        if (result.events.isNotEmpty()) dispatchEvents(result.events)
    }

    fun onShowStory() {
        _uiState.value = _uiState.value.copy(showStory = true, showTutorial = false)
    }

    fun onFinishStory(openTutorialIfFirst: Boolean, forceOpenTutorial: Boolean = false) {
        prefs.hasSeenStory = true
        val showTut = forceOpenTutorial || (openTutorialIfFirst && !prefs.hasSeenTutorial)
        _uiState.value = _uiState.value.copy(showStory = false, showTutorial = showTut)
    }

    fun onShowTutorial() {
        _uiState.value = _uiState.value.copy(showTutorial = true, showStory = false)
    }

    fun onFinishTutorial(startPlaying: Boolean) {
        prefs.hasSeenTutorial = true
        _uiState.value = _uiState.value.copy(showTutorial = false)
        if (startPlaying && _uiState.value.screen == GameScreen.TITLE) {
            onStartNight(1)
        }
    }

    fun onOpenNightSelect() {
        _uiState.value = _uiState.value.copy(
            screen = GameScreen.NIGHT_SELECT,
            highestUnlockedNight = prefs.highestUnlockedNight,
            campaignRunNight = prefs.campaignRunNight,
            currentSeason = prefs.currentSeason,
            bestSeasonReached = prefs.bestSeasonReached,
            totalTeachersQuit = prefs.totalTeachersQuit,
            nightStarsMap = prefs.getAllNightStars(),
            isGoldenKingUnlocked = prefs.isGoldenKingUnlocked,
            useGoldenKingSkin = prefs.useGoldenKingSkin,
            totalSelfSlapsAllTime = prefs.totalSelfSlaps,
            totalStarsAllTime = prefs.getTotalStars(),
            bestScore = prefs.endlessBestScore,
            endlessBestSelfSlapStreak = prefs.endlessBestSelfSlapStreak,
            shieldAdStatusMessage = null
        )
    }

    fun onStartNight(nightNumber: Int) {
        // True campaign lock: cannot jump to any Night beyond the current active run!
        if (nightNumber > prefs.campaignRunNight) return
        val clampedNight = nightNumber.coerceIn(1, 10)
        prefs.campaignRunNight = clampedNight
        val cfg = CampaignNights.get(clampedNight)
        val tip = if (cfg.introTipKey != null && !prefs.hasSeenTip(cfg.introTipKey)) {
            prefs.markTipSeen(cfg.introTipKey)
            cfg.introTipText
        } else null
        _uiState.value = engine.startNight(
            _uiState.value.copy(
                campaignRunNight = clampedNight,
                currentSeason = prefs.currentSeason,
                bestSeasonReached = prefs.bestSeasonReached,
                totalTeachersQuit = prefs.totalTeachersQuit
            ),
            clampedNight,
            tip
        )
        soundEngine.playVictoryChime()
    }

    fun onStartNextNight() {
        onStartNight((_uiState.value.currentNightNumber + 1).coerceAtMost(10))
    }

    fun onQuickPlay() {
        onStartNight(prefs.campaignRunNight)
    }

    fun onStartEndless() {
        if (!prefs.isEndlessUnlocked) return
        _uiState.value = engine.startEndless(_uiState.value)
        soundEngine.playVictoryChime()
    }

    fun onPlayEndlessAsGoldenKing() {
        if (prefs.isGoldenKingUnlocked) {
            prefs.useGoldenKingSkin = true
            _uiState.value = _uiState.value.copy(useGoldenKingSkin = true)
        }
        if (!prefs.isEndlessUnlocked) {
            prefs.highestUnlockedNight = maxOf(prefs.highestUnlockedNight, 4)
        }
        onStartEndless()
    }

    fun onRetryCurrent() {
        if (_uiState.value.gameMode == GameMode.ENDLESS) onStartEndless()
        else onStartNight(_uiState.value.currentNightNumber)
    }

    /** High-stakes campaign reset: keeps lifetime stars/records/skins, restarts run at Night 1. */
    fun onRetryFromNight1() {
        prefs.campaignRunNight = 1
        onStartNight(1)
    }

    /** Starts the next harder Season (+15% faster slaps & decay) from Night 1. */
    fun onStartNextSeason() {
        val nextSeason = prefs.startNextSeason()
        _uiState.value = _uiState.value.copy(
            currentSeason = nextSeason,
            bestSeasonReached = prefs.bestSeasonReached,
            totalTeachersQuit = prefs.totalTeachersQuit,
            campaignRunNight = 1,
            hasShieldBoost = false,
            shieldAdStatusMessage = null
        )
        onStartNight(1)
    }

    fun onSkipBreakdown() {
        if (_uiState.value.screen == GameScreen.NIGHT_VICTORY) {
            _uiState.value = _uiState.value.copy(showVictoryCard = true, breakdownTimer = 0f, screenShakeIntensity = 0f)
        }
    }

    fun onToggleGoldenKingSkin() {
        if (!prefs.isGoldenKingUnlocked) return
        val next = if (_uiState.value.selectedSkin == MosquitoSkin.GOLDEN_KING) {
            MosquitoSkin.CLASSIC
        } else {
            MosquitoSkin.GOLDEN_KING
        }
        onSelectSkin(next)
    }

    fun onSelectSkin(skin: MosquitoSkin) {
        val unlocked = when (skin) {
            MosquitoSkin.CLASSIC -> true
            MosquitoSkin.GOLDEN_KING -> prefs.isGoldenKingUnlocked
            MosquitoSkin.NEON -> prefs.isNeonSkinUnlocked
            MosquitoSkin.PHANTOM -> prefs.isPhantomSkinUnlocked
        }
        if (!unlocked) return
        prefs.selectedSkinName = skin.name
        _uiState.value = _uiState.value.copy(
            selectedSkin = skin,
            useGoldenKingSkin = skin == MosquitoSkin.GOLDEN_KING
        )
        soundEngine.playVictoryChime()
    }

    private fun parseSkin(name: String): MosquitoSkin = when (name) {
        "GOLDEN_KING" -> if (prefs.isGoldenKingUnlocked) MosquitoSkin.GOLDEN_KING else MosquitoSkin.CLASSIC
        "NEON" -> if (prefs.isNeonSkinUnlocked) MosquitoSkin.NEON else MosquitoSkin.CLASSIC
        "PHANTOM" -> if (prefs.isPhantomSkinUnlocked) MosquitoSkin.PHANTOM else MosquitoSkin.CLASSIC
        else -> MosquitoSkin.CLASSIC
    }

    fun onAdvanceEndingBeat() {
        val current = _uiState.value
        if (current.screen != GameScreen.CLASSROOM_ENDING) return
        val nextBeat = (current.endingBeat + 1).coerceAtMost(3)
        val nextTime = when (nextBeat) {
            1 -> 3.05f
            2 -> 6.45f
            else -> 9.65f
        }
        _uiState.value = current.copy(endingBeat = nextBeat, classroomEndingTime = nextTime)
        when (nextBeat) {
            1 -> soundEngine.playPaperSlam()
            2 -> soundEngine.playYippieCheer()
            3 -> soundEngine.playNewspaperFanfare()
        }
    }

    fun onSkipEndingToNewspaper() {
        if (_uiState.value.screen == GameScreen.CLASSROOM_ENDING) {
            _uiState.value = _uiState.value.copy(endingBeat = 3, classroomEndingTime = 9.65f)
            soundEngine.playNewspaperFanfare()
        }
    }

    fun onHoldChange(holding: Boolean) {
        val result = engine.setHolding(_uiState.value, holding)
        _uiState.value = result.state
        if (result.events.isNotEmpty()) dispatchEvents(result.events)
    }

    fun onToggleMute() {
        val next = !_uiState.value.isMuted
        prefs.isMuted = next
        soundEngine.isMuted = next
        _uiState.value = _uiState.value.copy(isMuted = next)
    }

    fun onToggleMusic() {
        val next = !_uiState.value.isMusicEnabled
        prefs.isMusicEnabled = next
        soundEngine.setMusicEnabled(next)
        _uiState.value = _uiState.value.copy(isMusicEnabled = next)
    }

    fun onAppPaused() {
        soundEngine.setMusicLifecyclePaused(true)
    }

    fun onAppResumed() {
        soundEngine.setMusicLifecyclePaused(false)
        adsManager.ensureLoaded()
    }

    fun onPause() {
        if (_uiState.value.screen == GameScreen.PLAYING) {
            soundEngine.setMusicDucked(true)
            _uiState.value = _uiState.value.copy(screen = GameScreen.PAUSED, isHolding = false)
        }
    }

    fun onResume() {
        if (_uiState.value.screen == GameScreen.PAUSED && !_uiState.value.isPausedForPowerUpAd) {
            soundEngine.setMusicDucked(false)
            _uiState.value = _uiState.value.copy(screen = GameScreen.PLAYING)
        }
    }

    fun onGoHome() {
        soundEngine.setMusicDucked(false)
        _uiState.value = engine.createTitleState(
            bestScore = prefs.endlessBestScore,
            bestSelfSlapStreak = prefs.endlessBestSelfSlapStreak,
            isMuted = prefs.isMuted,
            highestUnlockedNight = prefs.highestUnlockedNight,
            campaignRunNight = prefs.campaignRunNight,
            currentSeason = prefs.currentSeason,
            bestSeasonReached = prefs.bestSeasonReached,
            totalTeachersQuit = prefs.totalTeachersQuit,
            nightStarsMap = prefs.getAllNightStars(),
            isGoldenKingUnlocked = prefs.isGoldenKingUnlocked,
            useGoldenKingSkin = prefs.useGoldenKingSkin,
            totalSelfSlapsAllTime = prefs.totalSelfSlaps,
            totalStarsAllTime = prefs.getTotalStars(),
            showStory = false,
            showTutorial = false,
            hasShieldBoost = _uiState.value.hasShieldBoost && _uiState.value.screen != GameScreen.PLAYING
        ).copy(
            isMusicEnabled = prefs.isMusicEnabled,
            usedFreePowerUps = prefs.getUsedFreePowerUps(PowerUpType.entries.map { it.name }),
            totalPowerUpsUsed = prefs.totalPowerUpsUsed,
            isNeonSkinUnlocked = prefs.isNeonSkinUnlocked,
            isPhantomSkinUnlocked = prefs.isPhantomSkinUnlocked,
            selectedSkin = parseSkin(prefs.selectedSkinName)
        )
    }

    fun onWatchShieldBoostAd(activity: Activity?) {
        if (!_uiState.value.canShowShieldBoostAd || _uiState.value.isAdShowing) return
        soundEngine.setMusicAdPaused(true)
        _uiState.value = _uiState.value.copy(shieldAdStatusMessage = null, isAdShowing = true)

        adsManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    soundEngine.setMusicAdPaused(false)
                    _uiState.value = _uiState.value.copy(
                        isAdShowing = false,
                        hasShieldBoost = true,
                        shieldAdStatusMessage = null
                    )
                    soundEngine.playVictoryChime()
                }
            },
            onAdSkipped = {
                viewModelScope.launch {
                    soundEngine.setMusicAdPaused(false)
                    _uiState.value = _uiState.value.copy(
                        isAdShowing = false,
                        shieldAdStatusMessage = "Watch the full ad to earn +1 Shield Heart."
                    )
                }
            },
            onNotReady = { msg ->
                viewModelScope.launch {
                    soundEngine.setMusicAdPaused(false)
                    _uiState.value = _uiState.value.copy(
                        isAdShowing = false,
                        shieldAdStatusMessage = msg
                    )
                    _toastEvents.tryEmit(msg)
                }
            }
        )
    }

    /**
     * Activates a power-up for FREE on the player's very first use (persisted per button).
     * After the free trial is spent, pauses gameplay, launches live Unity Ads Rewarded Video,
     * and ONLY activates the 5-second power-up after COMPLETED. Prevents overlapping timers & double-taps.
     */
    fun onTriggerPowerUpAd(
        type: PowerUpType,
        activity: Activity?,
        onShowToast: (String) -> Unit
    ) {
        val current = _uiState.value
        if (current.screen != GameScreen.PLAYING || current.isAdShowing) return

        val label = when (type) {
            PowerUpType.SWARM -> "SWARM"
            PowerUpType.GHOST -> "GHOST"
            PowerUpType.TURBO -> "TURBO"
            PowerUpType.SLOW_MO -> "SLOW-MO"
            PowerUpType.MEGA_BUZZ -> "MEGA BUZZ"
        }

        if (current.powerUpCooldownRemaining(type) > 0f) {
            onShowToast("$label cooling down…")
            return
        }
        if (current.isPowerUpActive) {
            onShowToast("Wait for active power-up to finish!")
            return
        }

        // First-time free trial (no ad required, saved permanently in SharedPreferences!)
        if (!prefs.isPowerUpFreeUsed(type.name)) {
            prefs.markPowerUpFreeUsed(type.name)
            val updatedUsed = prefs.getUsedFreePowerUps(PowerUpType.entries.map { it.name })
            val result = engine.activatePowerUp(current.copy(usedFreePowerUps = updatedUsed), type)
            _uiState.value = result.state
            if (result.events.isNotEmpty()) dispatchEvents(result.events)
            return
        }

        // Pause game immediately before showing Rewarded Video
        soundEngine.setMusicAdPaused(true)
        _uiState.value = current.copy(
            screen = GameScreen.PAUSED,
            isPausedForPowerUpAd = true,
            pendingPowerUpAd = type,
            isAdShowing = true,
            isHolding = false
        )

        adsManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    soundEngine.setMusicAdPaused(false)
                    soundEngine.setMusicDucked(false)
                    val result = engine.activatePowerUp(_uiState.value, type)
                    _uiState.value = result.state
                    if (result.events.isNotEmpty()) dispatchEvents(result.events)
                }
            },
            onAdSkipped = {
                viewModelScope.launch {
                    soundEngine.setMusicAdPaused(false)
                    soundEngine.setMusicDucked(false)
                    _uiState.value = _uiState.value.copy(
                        screen = GameScreen.PLAYING,
                        isPausedForPowerUpAd = false,
                        pendingPowerUpAd = null,
                        isAdShowing = false
                    )
                    onShowToast("Watch the full ad to activate $label!")
                }
            },
            onNotReady = { msg ->
                viewModelScope.launch {
                    soundEngine.setMusicAdPaused(false)
                    soundEngine.setMusicDucked(false)
                    _uiState.value = _uiState.value.copy(
                        screen = GameScreen.PLAYING,
                        isPausedForPowerUpAd = false,
                        pendingPowerUpAd = null,
                        isAdShowing = false
                    )
                    onShowToast(msg)
                }
            }
        )
    }

    fun onWatchRewardedAd(activity: Activity?) {
        if (!_uiState.value.canShowContinueAd || _uiState.value.isAdShowing) return
        soundEngine.setMusicAdPaused(true)
        _uiState.value = _uiState.value.copy(adStatusMessage = null, isAdShowing = true)

        adsManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    soundEngine.setMusicAdPaused(false)
                    soundEngine.setMusicDucked(false)
                    val cur = _uiState.value
                    if (cur.gameMode == GameMode.CAMPAIGN_NIGHT) {
                        // Restore saved campaign Night so player continues without resetting to Night 1!
                        prefs.campaignRunNight = cur.currentNightNumber
                    }
                    _uiState.value = engine.continueAfterRewardedAd(
                        cur.copy(
                            campaignRunNight = if (cur.gameMode == GameMode.CAMPAIGN_NIGHT) cur.currentNightNumber else cur.campaignRunNight
                        )
                    )
                    soundEngine.playVictoryChime()
                }
            },
            onAdSkipped = {
                viewModelScope.launch {
                    soundEngine.setMusicAdPaused(false)
                    _uiState.value = _uiState.value.copy(
                        isAdShowing = false,
                        adStatusMessage = "Watch the full ad to earn Magic Revive."
                    )
                }
            },
            onNotReady = { msg ->
                viewModelScope.launch {
                    soundEngine.setMusicAdPaused(false)
                    _uiState.value = _uiState.value.copy(isAdShowing = false, adStatusMessage = msg)
                    _toastEvents.tryEmit(msg)
                }
            }
        )
    }

    private fun dispatchEvents(events: List<GameEvent>) {
        for (e in events) {
            when (e) {
                GameEvent.HoldBuzzCue -> soundEngine.playHoldBuzz()
                GameEvent.DodgeWhoosh -> soundEngine.playDodgeWhoosh()
                is GameEvent.SelfSlap -> {
                    soundEngine.playSelfSlapThwack(e.isElectric)
                    if (prefs.checkUnlockPhantomSkin(_uiState.value.selfSlapsThisRun)) {
                        _uiState.value = _uiState.value.copy(isPhantomSkinUnlocked = true)
                        soundEngine.playVictoryChime()
                        _toastEvents.tryEmit("PHANTOM BUZZ UNLOCKED!")
                    }
                }
                is GameEvent.Caught -> soundEngine.playCaughtSquash(e.isElectric)
                GameEvent.TeacherGroan -> soundEngine.playTeacherGroan()
                GameEvent.TeacherSnore -> soundEngine.playSnore()
                GameEvent.LampClick -> soundEngine.playLampClick()
                GameEvent.SmokeWarn -> soundEngine.playSmokeWarning()
                GameEvent.CatHiss -> soundEngine.playCatHiss()
                GameEvent.Thunder -> soundEngine.playThunder()
                GameEvent.NewBest -> soundEngine.playVictoryChime()
                is GameEvent.TeacherBreakdown -> soundEngine.playBreakdownShout(e.nightNumber)
                GameEvent.PaperSlam -> soundEngine.playPaperSlam()
                GameEvent.YippieCheer -> soundEngine.playYippieCheer()
                GameEvent.NewspaperFanfare -> soundEngine.playNewspaperFanfare()
                GameEvent.MegaBuzzPulse -> soundEngine.playMegaBuzzPulse()
                GameEvent.SwarmBuzzPulse -> soundEngine.playSwarmBuzzPulse()
                GameEvent.PowerUpActivated -> {
                    soundEngine.playPowerUpActivate()
                    val neonUnlockedNow = prefs.recordPowerUpUsed()
                    _uiState.value = _uiState.value.copy(
                        totalPowerUpsUsed = prefs.totalPowerUpsUsed,
                        isNeonSkinUnlocked = prefs.isNeonSkinUnlocked
                    )
                    if (neonUnlockedNow) {
                        soundEngine.playVictoryChime()
                        _toastEvents.tryEmit("NEON MOSQUITO UNLOCKED!")
                    }
                }
                is GameEvent.NightCleared -> {
                    val (unlockedEndless, unlockedGolden) = prefs.recordNightVictory(e.nightNumber, e.stars, e.selfSlaps)
                    _uiState.value = _uiState.value.copy(
                        highestUnlockedNight = prefs.highestUnlockedNight,
                        campaignRunNight = prefs.campaignRunNight,
                        currentSeason = prefs.currentSeason,
                        bestSeasonReached = prefs.bestSeasonReached,
                        totalTeachersQuit = prefs.totalTeachersQuit,
                        nightStarsMap = prefs.getAllNightStars(),
                        unlockedEndlessJustNow = unlockedEndless,
                        unlockedGoldenKingJustNow = unlockedGolden,
                        isGoldenKingUnlocked = prefs.isGoldenKingUnlocked,
                        useGoldenKingSkin = prefs.useGoldenKingSkin,
                        selectedSkin = parseSkin(prefs.selectedSkinName),
                        totalSelfSlapsAllTime = prefs.totalSelfSlaps,
                        totalStarsAllTime = prefs.getTotalStars()
                    )
                    if (e.isFinal) soundEngine.playClassroomBell()
                }
                is GameEvent.GameOver -> {
                    if (e.mode == GameMode.ENDLESS) {
                        val newBest = prefs.recordEndlessRun(e.score, e.bestStreak, e.selfSlaps)
                        _uiState.value = _uiState.value.copy(
                            bestScore = prefs.endlessBestScore,
                            endlessBestSelfSlapStreak = prefs.endlessBestSelfSlapStreak,
                            totalSelfSlapsAllTime = prefs.totalSelfSlaps,
                            isNewBest = newBest || _uiState.value.isNewBest
                        )
                        if (newBest) soundEngine.playVictoryChime()
                    } else {
                        prefs.addSelfSlaps(e.selfSlaps)
                        prefs.campaignRunNight = 1
                        _uiState.value = _uiState.value.copy(
                            campaignRunNight = 1,
                            totalSelfSlapsAllTime = prefs.totalSelfSlaps
                        )
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
