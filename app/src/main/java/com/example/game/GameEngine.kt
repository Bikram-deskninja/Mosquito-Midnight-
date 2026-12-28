package com.example.game

import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

sealed interface GameEvent {
    data object HoldBuzzCue : GameEvent
    data object DodgeWhoosh : GameEvent
    data class SelfSlap(val isElectric: Boolean) : GameEvent
    data class Caught(val isElectric: Boolean) : GameEvent
    data object TeacherGroan : GameEvent
    data object TeacherSnore : GameEvent
    data object LampClick : GameEvent
    data object SmokeWarn : GameEvent
    data object CatHiss : GameEvent
    data object Thunder : GameEvent
    data class NightCleared(val nightNumber: Int, val stars: Int, val selfSlaps: Int, val isFinal: Boolean) : GameEvent
    data class TeacherBreakdown(val nightNumber: Int) : GameEvent
    data object PaperSlam : GameEvent
    data object YippieCheer : GameEvent
    data object NewspaperFanfare : GameEvent
    data class GameOver(val score: Int, val bestStreak: Int, val selfSlaps: Int, val mode: GameMode) : GameEvent
    data object NewBest : GameEvent
    data object MegaBuzzPulse : GameEvent
    data object SwarmBuzzPulse : GameEvent
    data object PowerUpActivated : GameEvent
}

data class EngineStepResult(
    val state: GameUiState,
    val events: List<GameEvent>
)

/**
 * Pure Kotlin 60fps simulation engine for Mosquito Boy vs The Strict Teacher.
 * HOLD anywhere -> dive down onto face & fill Annoyance Meter.
 * RELEASE -> zip up into ceiling shadows to dodge slaps & bait hilarious self-slaps!
 */
class GameEngine(private val rng: Random = Random.Default) {

    private var nextId = 1L
    private var stateTimer = 0f
    private var stateDuration = 1.8f
    private var baitedDodgeInWindUp = false
    private var secondSwingQueued = false
    private var buzzCooldown = 0f
    private var groanCooldown = 0f
    private var snoreCooldown = 2.5f
    private var zzzCooldown = 0.8f
    private var biteTickScore = 0f
    private var trailCooldown = 0f

    // Twist timers
    private var lampCooldown = 7.5f
    private var lampRemaining = 0f
    private var lampWarnRemaining = 0f
    private var smokeSpawnCooldown = 2.6f
    private var blanketCooldown = 6.5f
    private var blanketRemaining = 0f
    private var powerCutCooldown = 7.0f
    private var powerCutRemaining = 0f
    private var thunderCooldown = 4.2f
    private var catCooldown = 5.5f
    private var catTimer = 0f
    private var megaBuzzCooldown = 0f
    private var swarmBuzzCooldown = 0f

    private val gameOverQuotes = listOf(
        R.string.quote_1, R.string.quote_2, R.string.quote_3,
        R.string.quote_4, R.string.quote_5, R.string.quote_6
    )

    fun createTitleState(
        bestScore: Int,
        bestSelfSlapStreak: Int,
        isMuted: Boolean,
        highestUnlockedNight: Int,
        campaignRunNight: Int,
        currentSeason: Int,
        bestSeasonReached: Int,
        totalTeachersQuit: Int,
        nightStarsMap: Map<Int, Int>,
        isGoldenKingUnlocked: Boolean,
        useGoldenKingSkin: Boolean,
        totalSelfSlapsAllTime: Int,
        totalStarsAllTime: Int,
        showStory: Boolean,
        showTutorial: Boolean,
        hasShieldBoost: Boolean = false
    ): GameUiState = GameUiState(
        screen = GameScreen.TITLE,
        bestScore = bestScore,
        endlessBestSelfSlapStreak = bestSelfSlapStreak,
        isMuted = isMuted,
        highestUnlockedNight = highestUnlockedNight,
        campaignRunNight = campaignRunNight,
        currentSeason = currentSeason,
        bestSeasonReached = bestSeasonReached,
        totalTeachersQuit = totalTeachersQuit,
        nightStarsMap = nightStarsMap,
        isGoldenKingUnlocked = isGoldenKingUnlocked,
        useGoldenKingSkin = useGoldenKingSkin,
        totalSelfSlapsAllTime = totalSelfSlapsAllTime,
        totalStarsAllTime = totalStarsAllTime,
        showStory = showStory,
        showTutorial = showTutorial,
        hasShieldBoost = hasShieldBoost
    )

    fun startNight(current: GameUiState, nightNumber: Int, introTip: String?): GameUiState {
        val cfg = CampaignNights.get(nightNumber)
        resetTimers(cfg)
        val maxH = if (cfg.number >= 6) 2 else 3
        return current.copy(
            screen = GameScreen.PLAYING,
            gameMode = GameMode.CAMPAIGN_NIGHT,
            currentNightNumber = cfg.number,
            tipBannerText = introTip,
            tipBannerAge = 0f,
            isHolding = false,
            playerX = 0.50f,
            playerY = 0.22f,
            playerDepth = 0f,
            pancakeTimer = 0f,
            biteSpot = BiteSpot.NOSE,
            annoyancePct = 0f,
            notHoldingDuration = 0f,
            score = 0,
            selfSlapStreak = 0,
            bestSelfSlapStreakThisRun = 0,
            selfSlapsThisRun = 0,
            comboMultiplier = 1,
            holdDurationCurrent = 0f,
            hearts = maxH,
            maxHearts = maxH,
            shieldUsedThisRun = current.hasShieldBoost,
            shieldAdStatusMessage = null,
            isNewBest = false,
            isHalfwayVictory = false,
            unlockedEndlessJustNow = false,
            unlockedGoldenKingJustNow = false,
            breakdownTimer = 0f,
            showVictoryCard = false,
            endingBeat = 0,
            continueUsedThisRun = false,
            adStatusMessage = null,
            isAdShowing = false,
            lostByDawnTimeout = false,
            teacherState = TeacherState.SLEEPING,
            teacherStateProgress = 0f,
            weapon = cfg.weapon,
            redHandprintAlpha = 0f,
            blanketFortProgress = 0f,
            nightElapsedSec = 0f,
            nightDurationSec = cfg.durationSeconds,
            clockHour = 2,
            clockMinute = 0,
            dawnProgress = 0f,
            lampWarning = false,
            lampOn = false,
            smokeEnabled = cfg.hasSmokeCoil,
            smokeRings = emptyList(),
            smokeExposure = 0f,
            isPowerCut = false,
            blackoutDarkness = 0f,
            thunderFlashAlpha = 0f,
            rainEnabled = cfg.hasPowerCutMonsoon,
            rainDrops = if (cfg.hasPowerCutMonsoon) createRainDrops(28) else emptyList(),
            catPresent = cfg.hasGrumpyCat,
            catState = CatState.SLEEPING,
            catStateProgress = 0f,
            screenShakeIntensity = 0f,
            bedBounce = 0f,
            redFlashAlpha = 0f,
            goldFlashAlpha = 0f,
            particles = emptyList(),
            trailDots = emptyList(),
            popups = emptyList(),
            confetti = emptyList(),
            activePowerUp = null,
            powerUpRemainingSec = 0f,
            isPausedForPowerUpAd = false,
            pendingPowerUpAd = null,
            teacherIrritation = 0f,
            swarmMosquitoes = emptyList(),
            soundWavePhase = 0f,
            powerUpCooldowns = emptyMap(),
            teacherSpeechBubble = null,
            teacherSpeechAge = 0f,
            hitStopTimer = 0f
        )
    }

    fun startEndless(current: GameUiState): GameUiState {
        val endlessCfg = CampaignNights.get(5).copy(
            durationSeconds = 9999f,
            baseSleepMinSec = 1.25f,
            baseSleepMaxSec = 2.0f,
            windUpDurationSec = 0.70f,
            fakeTwitchChance = 0.22f,
            hasLampSweep = true,
            hasSmokeCoil = true,
            hasPowerCutMonsoon = true,
            hasGrumpyCat = true,
            weapon = AttackWeapon.HAND
        )
        resetTimers(endlessCfg)
        return current.copy(
            screen = GameScreen.PLAYING,
            gameMode = GameMode.ENDLESS,
            tipBannerText = null,
            isHolding = false,
            playerX = 0.50f,
            playerY = 0.22f,
            playerDepth = 0f,
            pancakeTimer = 0f,
            biteSpot = BiteSpot.NOSE,
            annoyancePct = 0f,
            notHoldingDuration = 0f,
            score = 0,
            selfSlapStreak = 0,
            bestSelfSlapStreakThisRun = 0,
            selfSlapsThisRun = 0,
            comboMultiplier = 1,
            holdDurationCurrent = 0f,
            hearts = 3,
            maxHearts = 3,
            shieldUsedThisRun = current.hasShieldBoost,
            shieldAdStatusMessage = null,
            isNewBest = false,
            continueUsedThisRun = false,
            adStatusMessage = null,
            isAdShowing = false,
            lostByDawnTimeout = false,
            teacherState = TeacherState.SLEEPING,
            teacherStateProgress = 0f,
            weapon = AttackWeapon.HAND,
            redHandprintAlpha = 0f,
            blanketFortProgress = 0f,
            nightElapsedSec = 0f,
            nightDurationSec = 9999f,
            clockHour = 2,
            clockMinute = 0,
            dawnProgress = 0f,
            lampWarning = false,
            lampOn = false,
            smokeEnabled = true,
            smokeRings = emptyList(),
            smokeExposure = 0f,
            isPowerCut = false,
            blackoutDarkness = 0f,
            thunderFlashAlpha = 0f,
            rainEnabled = true,
            rainDrops = createRainDrops(22),
            catPresent = true,
            catState = CatState.SLEEPING,
            catStateProgress = 0f,
            screenShakeIntensity = 0f,
            bedBounce = 0f,
            redFlashAlpha = 0f,
            goldFlashAlpha = 0f,
            particles = emptyList(),
            trailDots = emptyList(),
            popups = emptyList(),
            confetti = emptyList(),
            activePowerUp = null,
            powerUpRemainingSec = 0f,
            isPausedForPowerUpAd = false,
            pendingPowerUpAd = null,
            teacherIrritation = 0f,
            swarmMosquitoes = emptyList(),
            soundWavePhase = 0f,
            powerUpCooldowns = emptyMap(),
            teacherSpeechBubble = null,
            teacherSpeechAge = 0f,
            hitStopTimer = 0f
        )
    }

    /** Activates a free-trial or rewarded-ad power-up for 5 seconds with no timer overlap. */
    fun activatePowerUp(current: GameUiState, type: PowerUpType): EngineStepResult {
        if (current.isPowerUpActive || current.powerUpCooldownRemaining(type) > 0f) {
            return EngineStepResult(current, emptyList())
        }
        megaBuzzCooldown = 0.02f
        swarmBuzzCooldown = 0.04f
        val swarm = if (type == PowerUpType.SWARM) createSwarmMosquitoes(14) else emptyList()
        val label = when (type) {
            PowerUpType.SWARM -> "SWARM!"
            PowerUpType.GHOST -> "GHOST!"
            PowerUpType.TURBO -> "TURBO 2x!"
            PowerUpType.SLOW_MO -> "SLOW-MO!"
            PowerUpType.MEGA_BUZZ -> "MEGA BUZZ!"
        }
        val sub = when (type) {
            PowerUpType.SWARM -> "HORDE ATTACK · 5s"
            PowerUpType.GHOST -> "INVINCIBLE · 5s"
            PowerUpType.TURBO -> "DOUBLE FILL · 5s"
            PowerUpType.SLOW_MO -> "50% SLOWER TEACHER · 5s"
            PowerUpType.MEGA_BUZZ -> "SUPER BUZZ · 5s"
        }
        val speechPool = when (type) {
            PowerUpType.SWARM -> listOf("SHOO! SHOO!", "SO MANY BUGS!", "GET OFF!!")
            PowerUpType.GHOST -> listOf("HOLD STILL!", "WHERE'D IT GO?!", "STOP VANISHING!")
            PowerUpType.TURBO -> listOf("ENOUGH!!", "STOP THAT!", "MY PATIENCE!!")
            PowerUpType.SLOW_MO -> listOf("SO... SLOW...", "HOLD STILL!", "WHY AM I STUCK?!")
            PowerUpType.MEGA_BUZZ -> listOf("MY EARS!!", "STOP BUZZING!", "MAKE IT STOP!!")
        }
        val speechLine = speechPool[rng.nextInt(speechPool.size)]
        return EngineStepResult(
            state = current.copy(
                screen = GameScreen.PLAYING,
                isPausedForPowerUpAd = false,
                pendingPowerUpAd = null,
                isAdShowing = false,
                isHolding = false,
                activePowerUp = type,
                powerUpRemainingSec = type.durationSec,
                powerUpTotalSec = type.durationSec,
                swarmMosquitoes = swarm,
                soundWavePhase = 0f,
                teacherSpeechBubble = speechLine,
                teacherSpeechAge = 0f,
                teacherSpeechDuration = 2.4f,
                bedBounce = 0.72f,
                goldFlashAlpha = 0.30f,
                screenShakeIntensity = if (type == PowerUpType.MEGA_BUZZ) 0.028f else 0.020f,
                popups = current.popups + FloatingPopup(
                    id = nextId++,
                    text = label,
                    subText = sub,
                    x = 0.50f,
                    y = 0.36f,
                    duration = 1.15f,
                    style = PopupStyle.POWER_UP
                ),
                particles = current.particles + spawnStarBurst(0.50f, 0.42f, 12, 2)
            ),
            events = listOf(GameEvent.PowerUpActivated)
        )
    }

    fun continueAfterRewardedAd(current: GameUiState): GameUiState {
        stateTimer = 0f
        stateDuration = 1.6f
        baitedDodgeInWindUp = false
        secondSwingQueued = false
        val extraTime = if (current.lostByDawnTimeout && current.gameMode == GameMode.CAMPAIGN_NIGHT) {
            15f
        } else 0f
        return current.copy(
            screen = GameScreen.PLAYING,
            hearts = 1,
            continueUsedThisRun = true,
            adStatusMessage = null,
            isAdShowing = false,
            lostByDawnTimeout = false,
            nightElapsedSec = (current.nightElapsedSec - extraTime).coerceAtLeast(0f),
            isHolding = false,
            playerDepth = 0f,
            playerY = 0.22f,
            pancakeTimer = 0f,
            teacherState = TeacherState.SLEEPING,
            teacherStateProgress = 0f,
            lampOn = false,
            lampWarning = false,
            smokeExposure = 0f,
            popups = current.popups + FloatingPopup(
                id = nextId++,
                text = "MAGIC REVIVE!",
                subText = "+1 WING ♥",
                x = 0.5f,
                y = 0.36f,
                duration = 1.15f,
                style = PopupStyle.HEART_REVIVE
            ),
            particles = current.particles + spawnStarBurst(0.5f, 0.38f, 12, 2)
        )
    }

    fun setHolding(state: GameUiState, holding: Boolean): EngineStepResult {
        if (state.screen != GameScreen.PLAYING) return EngineStepResult(state, emptyList())
        if (state.isHolding == holding) return EngineStepResult(state, emptyList())

        val events = mutableListOf<GameEvent>()
        var nextState = state.copy(isHolding = holding)

        if (!holding) {
            // Player released to zip back up into ceiling shadows!
            events.add(GameEvent.DodgeWhoosh)
            nextState = nextState.copy(holdDurationCurrent = 0f, comboMultiplier = 1)
            if (state.teacherState == TeacherState.WIND_UP && state.teacherStateProgress >= 0.22f) {
                baitedDodgeInWindUp = true
            }
        } else {
            // Pick a funny new spot on the teacher's face to bite!
            val newSpot = BiteSpot.entries[rng.nextInt(BiteSpot.entries.size)]
            nextState = nextState.copy(biteSpot = newSpot)
        }
        return EngineStepResult(nextState, events)
    }

    fun tick(state: GameUiState, rawDt: Float): EngineStepResult {
        val dt = rawDt.coerceIn(0f, 0.05f)
        val events = mutableListOf<GameEvent>()
        val worldTime = state.worldTime + dt

        if (state.screen == GameScreen.PAUSED || state.screen == GameScreen.NIGHT_SELECT) {
            return EngineStepResult(state.copy(worldTime = worldTime), events)
        }

        val fanSpeed = if (state.isPowerCut) 0f else 66f
        val fanAngle = (state.fanAngle + dt * fanSpeed) % 360f
        val breathPhase = state.breathPhase + dt * (1.8f + (state.annoyancePct / 100f) * 1.6f)
        val wingPhase = state.wingPhase + dt * (if (state.isHolding) 64f else 38f)

        val zzz = updateZzz(state.zzzBubbles, state.teacherState, state.screen, dt)
        val particles = updateParticles(state.particles, dt)
        val popups = updatePopups(state.popups, dt)
        val confetti = updateConfetti(state.confetti, dt)
        val rain = if (state.rainEnabled) updateRain(state.rainDrops, dt) else emptyList()

        val shakeIntensity = (state.screenShakeIntensity - dt * 3.8f).coerceAtLeast(0f)
        val shakeX = if (shakeIntensity > 0.01f) rng.nextFloat() * 2f * shakeIntensity - shakeIntensity else 0f
        val shakeY = if (shakeIntensity > 0.01f) rng.nextFloat() * 2f * shakeIntensity - shakeIntensity else 0f
        val bedBounce = state.bedBounce * (1f - (dt * 9.5f).coerceAtMost(0.95f))
        val redFlash = (state.redFlashAlpha - dt * 2.8f).coerceAtLeast(0f)
        val goldFlash = (state.goldFlashAlpha - dt * 2.6f).coerceAtLeast(0f)
        val thunderFlash = (state.thunderFlashAlpha - dt * 2.3f).coerceAtLeast(0f)
        val redPrintFade = (state.redHandprintAlpha - dt * 0.16f).coerceAtLeast(0f)
        val pancake = (state.pancakeTimer - dt).coerceAtLeast(0f)
        val tipAge = state.tipBannerAge + dt
        val tipText = if (state.tipBannerText != null && tipAge < 4.5f) state.tipBannerText else null

        val trail = updateTrailDots(state.trailDots, dt)
        val nextTrail = if (state.selectedSkin != MosquitoSkin.CLASSIC && (state.screen == GameScreen.TITLE || state.screen == GameScreen.PLAYING)) {
            trailCooldown -= dt
            if (trailCooldown <= 0f) {
                trailCooldown = 0.035f
                trail + TrailDot(nextId++, state.playerX, state.playerY, life = 0f, maxLife = 0.30f)
            } else trail
        } else trail

        // Idle hover on Title Screen
        if (state.screen == GameScreen.TITLE) {
            return EngineStepResult(
                state = state.copy(
                    worldTime = worldTime,
                    fanAngle = fanAngle,
                    breathPhase = breathPhase,
                    wingPhase = wingPhase,
                    playerX = 0.50f + sin(worldTime * 1.6f) * 0.24f,
                    playerY = 0.30f + sin(worldTime * 3.2f) * 0.04f,
                    zzzBubbles = zzz,
                    particles = particles,
                    trailDots = nextTrail,
                    confetti = confetti
                ),
                events = events
            )
        }

        if (state.screen == GameScreen.NIGHT_VICTORY) {
            val nextBreakdown = (state.breakdownTimer - dt).coerceAtLeast(0f)
            val showCard = state.showVictoryCard || nextBreakdown <= 0f
            val breakdownShake = if (!showCard && nextBreakdown > 0.6f) 0.022f else shakeIntensity * 0.7f
            val bx = if (breakdownShake > 0.005f) rng.nextFloat() * 2f * breakdownShake - breakdownShake else 0f
            val by = if (breakdownShake > 0.005f) rng.nextFloat() * 2f * breakdownShake - breakdownShake else 0f
            return EngineStepResult(
                state = state.copy(
                    worldTime = worldTime,
                    fanAngle = fanAngle,
                    wingPhase = wingPhase,
                    breakdownTimer = nextBreakdown,
                    showVictoryCard = showCard,
                    screenShakeX = bx,
                    screenShakeY = by,
                    screenShakeIntensity = breakdownShake,
                    confetti = confetti,
                    particles = particles,
                    popups = popups,
                    dawnProgress = 1f,
                    isPowerCut = false,
                    blackoutDarkness = 0f
                ),
                events = events
            )
        }

        if (state.screen == GameScreen.CLASSROOM_ENDING) {
            val prevTime = state.classroomEndingTime
            val nextTime = prevTime + dt
            var nextBeat = state.endingBeat
            if (nextBeat < 3) {
                val targetBeat = when {
                    nextTime >= 9.6f -> 3
                    nextTime >= 6.4f -> 2
                    nextTime >= 3.0f -> 1
                    else -> 0
                }
                if (targetBeat > nextBeat) {
                    nextBeat = targetBeat
                    when (nextBeat) {
                        1 -> events.add(GameEvent.PaperSlam)
                        2 -> events.add(GameEvent.YippieCheer)
                        3 -> events.add(GameEvent.NewspaperFanfare)
                    }
                }
            }
            return EngineStepResult(
                state = state.copy(
                    worldTime = worldTime,
                    classroomEndingTime = nextTime,
                    endingBeat = nextBeat,
                    confetti = if (nextBeat >= 2 && confetti.size < 45) confetti + spawnConfetti(18) else confetti,
                    zzzBubbles = zzz
                ),
                events = events
            )
        }

        if (state.screen == GameScreen.GAME_OVER) {
            return EngineStepResult(
                state = state.copy(
                    worldTime = worldTime,
                    fanAngle = fanAngle,
                    breathPhase = breathPhase,
                    wingPhase = wingPhase,
                    pancakeTimer = pancake,
                    screenShakeX = shakeX,
                    screenShakeY = shakeY,
                    screenShakeIntensity = shakeIntensity,
                    bedBounce = bedBounce,
                    redFlashAlpha = redFlash,
                    particles = particles,
                    popups = popups,
                    confetti = confetti,
                    rainDrops = rain
                ),
                events = events
            )
        }

        // === ACTIVE GAMEPLAY ===
        // Brief ~50ms hit-stop freeze on self-slap impact for crisp arcade punch!
        if (state.hitStopTimer > 0f) {
            val nextHitStop = (state.hitStopTimer - dt).coerceAtLeast(0f)
            val hsShake = state.screenShakeIntensity.coerceAtLeast(0.022f)
            val hsX = rng.nextFloat() * 2f * hsShake - hsShake
            val hsY = rng.nextFloat() * 2f * hsShake - hsShake
            return EngineStepResult(
                state = state.copy(
                    worldTime = worldTime,
                    hitStopTimer = nextHitStop,
                    screenShakeX = hsX,
                    screenShakeY = hsY,
                    particles = particles,
                    popups = popups
                ),
                events = events
            )
        }

        val nightCfg = if (state.gameMode == GameMode.CAMPAIGN_NIGHT) {
            CampaignNights.get(state.currentNightNumber)
        } else null

        val seasonSpeedMult = if (state.gameMode == GameMode.CAMPAIGN_NIGHT) {
            1f + (state.currentSeason - 1).coerceAtLeast(0) * 0.15f
        } else 1f
        val seasonDecayMult = if (state.gameMode == GameMode.CAMPAIGN_NIGHT) {
            1f + (state.currentSeason - 1).coerceAtLeast(0) * 0.15f
        } else 1f

        val speedScale = if (state.gameMode == GameMode.ENDLESS) {
            (1f + state.score * 0.008f).coerceAtMost(1.85f)
        } else seasonSpeedMult

        // === ACTIVE POWER-UP TIMER (5.0s, no overlap), 2.0s BUTTON COOLDOWN & GLOBAL EFFECTS ===
        val prevPowerUp = state.activePowerUp
        val nextPowerUpRem = if (prevPowerUp != null) (state.powerUpRemainingSec - dt).coerceAtLeast(0f) else 0f
        val nextPowerUp = if (prevPowerUp != null && nextPowerUpRem > 0f) prevPowerUp else null
        val anyPowerUpActive = nextPowerUp != null
        val isGhost = nextPowerUp == PowerUpType.GHOST
        val isTurbo = nextPowerUp == PowerUpType.TURBO
        val isSlowMo = nextPowerUp == PowerUpType.SLOW_MO
        val isSwarm = nextPowerUp == PowerUpType.SWARM
        val isMegaBuzz = nextPowerUp == PowerUpType.MEGA_BUZZ

        // Tick down existing button cooldowns and start a 2.0s cooldown right when a power-up ends
        val nextCooldowns = mutableMapOf<PowerUpType, Float>()
        state.powerUpCooldowns.forEach { (pType, rem) ->
            val updated = rem - dt
            if (updated > 0f) nextCooldowns[pType] = updated
        }
        if (prevPowerUp != null && nextPowerUp == null) {
            nextCooldowns[prevPowerUp] = 2.0f
        }

        // Comic speech bubble above teacher fades cleanly after ~2.4s
        val nextSpeechAge = if (state.teacherSpeechBubble != null) state.teacherSpeechAge + dt else 0f
        val nextSpeechBubble = if (state.teacherSpeechBubble != null && nextSpeechAge < state.teacherSpeechDuration) {
            state.teacherSpeechBubble
        } else null

        // Teacher's irritated expression smoothly ramps up during ANY power-up and fades smoothly after!
        val nextIrritation = if (anyPowerUpActive) {
            (state.teacherIrritation + dt * 4.5f).coerceAtMost(1f)
        } else {
            (state.teacherIrritation - dt * 2.1f).coerceAtLeast(0f)
        }
        val nextSwarm = if (isSwarm) state.swarmMosquitoes else emptyList()
        val nextSoundWavePhase = if (isMegaBuzz) (state.soundWavePhase + dt * 2.8f) % 1f else 0f

        // SLOW-MO slows teacher & hazards by 50% while player controls remain 100% responsive!
        val teacherDt = if (isSlowMo) dt * 0.5f else dt

        val elapsed = state.nightElapsedSec + dt
        val dawnProgress = if (nightCfg != null) {
            (elapsed / nightCfg.durationSeconds).coerceIn(0f, 1f)
        } else {
            (state.score / 120f).coerceIn(0f, 1f)
        }
        val totalMins = (dawnProgress * 240f).toInt().coerceIn(0, 240)
        val clockHour = 2 + (totalMins / 60)
        val clockMinute = totalMins % 60

        // Player smooth vertical movement (HOLD -> dive onto face, RELEASE -> zip into shadows!)
        val targetDepth = if (state.isHolding && pancake <= 0f) 1f else 0f
        val moveRate = if (state.isHolding) 10.5f else 17.5f // zip up super fast & crisp!
        val newDepth = (state.playerDepth + (targetDepth - state.playerDepth) * (dt * moveRate).coerceAtMost(1f)).coerceIn(0f, 1f)
        val faceTargetX = 0.50f + state.biteSpot.relX * 0.22f
        val faceTargetY = 0.52f + state.biteSpot.relY * 0.14f
        val shadowX = 0.50f + sin(worldTime * 2.1f) * 0.14f
        val shadowY = 0.21f + sin(worldTime * 4.4f) * 0.015f
        val newPlayerX = lerp(shadowX, faceTargetX + sin(worldTime * 26f) * 0.012f, newDepth)
        val newPlayerY = lerp(shadowY, faceTargetY + cos(worldTime * 22f) * 0.009f, newDepth)

        // Biting fills Annoyance Meter & ticks combo score!
        var nextAnnoyance = state.annoyancePct
        var nextScore = state.score
        var nextHoldDur = state.holdDurationCurrent
        var nextCombo = state.comboMultiplier
        var isNewBest = state.isNewBest
        var nextPopups = popups
        var nextParticles = particles
        var nextHearts = state.hearts
        var nextHasShield = state.hasShieldBoost
        var nextNotHoldingDur = state.notHoldingDuration
        var nextStreak = state.selfSlapStreak
        var nextBestStreak = state.bestSelfSlapStreakThisRun
        var nextSelfSlaps = state.selfSlapsThisRun
        var nextRedFlash = redFlash
        var nextGoldFlash = goldFlash
        var nextShake = shakeIntensity
        var nextBedBounce = bedBounce
        var nextRedPrint = redPrintFade
        var nextRedSpot = state.redHandprintSpot
        var nextPancake = pancake
        var nextHitStop = 0f

        fun applyPlayerHit(hitX: Float, hitY: Float, isElectric: Boolean, caughtText: String, caughtSub: String, popupStyle: PopupStyle, hitPancakeDur: Float, shakeAmt: Float, flashAmt: Float) {
            if (isGhost) {
                events.add(GameEvent.DodgeWhoosh)
                nextPopups = nextPopups + FloatingPopup(
                    id = nextId++,
                    text = "PHASED!",
                    subText = "GHOST IMMUNE",
                    x = hitX,
                    y = (hitY - 0.09f).coerceAtLeast(0.24f),
                    duration = 0.72f,
                    style = PopupStyle.GHOST_PHASE
                )
            } else if (nextHasShield) {
                nextHasShield = false
                nextPancake = 0.25f
                nextGoldFlash = 0.42f
                nextShake = 0.022f
                events.add(GameEvent.NewBest)
                nextParticles = nextParticles + spawnStarBurst(hitX, hitY, 10, 2)
                nextPopups = nextPopups + FloatingPopup(
                    id = nextId++,
                    text = "SHIELD BLOCKED!",
                    subText = "SAVED A WING!",
                    x = hitX,
                    y = (hitY - 0.09f).coerceAtLeast(0.24f),
                    duration = 0.95f,
                    style = PopupStyle.SHIELD_BLOCKED
                )
            } else {
                nextHearts = (nextHearts - 1).coerceAtLeast(0)
                nextPancake = hitPancakeDur
                nextRedFlash = flashAmt
                nextShake = shakeAmt
                events.add(GameEvent.Caught(isElectric))
                nextParticles = nextParticles + spawnStarBurst(hitX, hitY, 10, if (isElectric) 4 else 3)
                nextPopups = nextPopups + FloatingPopup(
                    id = nextId++,
                    text = caughtText,
                    subText = caughtSub,
                    x = hitX,
                    y = (hitY - 0.09f).coerceAtLeast(0.24f),
                    duration = 0.95f,
                    style = popupStyle
                )
            }
        }

        // Power-up ambient sound & vibration pulses
        if (isMegaBuzz) {
            nextShake = maxOf(nextShake, 0.011f)
            megaBuzzCooldown -= dt
            if (megaBuzzCooldown <= 0f) {
                megaBuzzCooldown = 0.25f
                events.add(GameEvent.MegaBuzzPulse)
            }
        } else {
            megaBuzzCooldown = 0f
        }
        if (isSwarm) {
            swarmBuzzCooldown -= dt
            if (swarmBuzzCooldown <= 0f) {
                swarmBuzzCooldown = 0.36f
                events.add(GameEvent.SwarmBuzzPulse)
            }
        } else {
            swarmBuzzCooldown = 0f
        }

        val isBiting = newDepth >= 0.72f && state.isHolding && nextPancake <= 0f
        if (state.isHolding) {
            nextNotHoldingDur = 0f
        } else {
            nextNotHoldingDur += dt
        }

        val decayGraceSec = if (anyPowerUpActive) 0.35f else 0.6f
        val baseDecay = (nightCfg?.annoyanceDecayRate ?: 3.2f) * seasonDecayMult
        val effectiveDecay = if (anyPowerUpActive) baseDecay * 2.1f else baseDecay

        if (isBiting) {
            nextHoldDur += dt
            nextCombo = when {
                nextHoldDur >= 4.5f -> 4
                nextHoldDur >= 2.6f -> 3
                nextHoldDur >= 1.2f -> 2
                else -> 1
            }
            val blanketFactor = if (state.blanketFortProgress > 0.4f) 0.55f else 1f
            val kingBoost = if (state.useGoldenKingSkin) 1.25f else 1f
            val turboBoost = if (isTurbo) 2.0f else 1f
            val megaBuzzBoost = if (isMegaBuzz) 1.55f else 1f
            val swarmBonus = if (isSwarm) 8.5f else 0f
            val fillRate = (nightCfg?.annoyanceFillRate ?: 8.5f) * blanketFactor * kingBoost * turboBoost * megaBuzzBoost + swarmBonus
            nextAnnoyance = (nextAnnoyance + fillRate * dt).coerceAtMost(100f)

            biteTickScore += dt * (1.6f * nextCombo)
            if (biteTickScore >= 1f) {
                val add = biteTickScore.toInt()
                biteTickScore -= add
                nextScore += add
            }

            if (!isMegaBuzz) {
                buzzCooldown -= dt
                if (buzzCooldown <= 0f) {
                    buzzCooldown = 0.24f
                    events.add(GameEvent.HoldBuzzCue)
                }
            }
            groanCooldown -= dt
            if (groanCooldown <= 0f) {
                groanCooldown = if (anyPowerUpActive) 0.95f else 1.6f
                events.add(GameEvent.TeacherGroan)
            }
        } else {
            // Global power-up risk/reward: Annoyance Meter drains noticeably faster when you let go!
            if (nightCfg != null && nextNotHoldingDur >= decayGraceSec && nextAnnoyance > 0f) {
                nextAnnoyance = (nextAnnoyance - effectiveDecay * dt).coerceAtLeast(0f)
            }
            // SWARM still steadily fills the annoyance meter even while you dodge!
            if (nightCfg != null && isSwarm) {
                val swarmFill = maxOf(6.8f, effectiveDecay + 6.0f)
                nextAnnoyance = (nextAnnoyance + swarmFill * dt).coerceAtMost(100f)
            }
            buzzCooldown = 0.05f
            snoreCooldown -= dt
            if (snoreCooldown <= 0f && state.teacherState == TeacherState.SLEEPING && !anyPowerUpActive) {
                snoreCooldown = 3.2f
                events.add(GameEvent.TeacherSnore)
            }
        }

        // Check Night Victory (Annoyance Meter reaches 100%!)
        if (nightCfg != null && nextAnnoyance >= 100f) {
            val stars = when {
                nextHearts >= state.maxHearts -> 3
                state.maxHearts == 2 && nextHearts == 1 && !state.continueUsedThisRun -> 2
                nextHearts == 2 -> 2
                else -> 1
            }
            events.add(GameEvent.NightCleared(nightCfg.number, stars, nextSelfSlaps, nightCfg.isFinalNight))
            if (!nightCfg.isFinalNight) {
                events.add(GameEvent.TeacherBreakdown(nightCfg.number))
            }
            return EngineStepResult(
                state = state.copy(
                    screen = if (nightCfg.isFinalNight) GameScreen.CLASSROOM_ENDING else GameScreen.NIGHT_VICTORY,
                    annoyancePct = 100f,
                    score = nextScore + nextHearts * 10,
                    lastVictoryStars = stars,
                    isHalfwayVictory = nightCfg.isHalfwayBoss,
                    hearts = nextHearts,
                    hasShieldBoost = false,
                    activePowerUp = null,
                    powerUpRemainingSec = 0f,
                    teacherIrritation = 0f,
                    swarmMosquitoes = emptyList(),
                    powerUpCooldowns = emptyMap(),
                    teacherSpeechBubble = null,
                    teacherSpeechAge = 0f,
                    dawnProgress = 1f,
                    clockHour = 6,
                    clockMinute = 0,
                    isHolding = false,
                    lampOn = false,
                    isPowerCut = false,
                    blackoutDarkness = 0f,
                    breakdownTimer = if (nightCfg.isFinalNight) 0f else 2.15f,
                    showVictoryCard = false,
                    endingBeat = 0,
                    classroomEndingTime = 0f,
                    screenShakeIntensity = if (nightCfg.isFinalNight) 0f else 0.036f,
                    selfSlapsThisRun = nextSelfSlaps,
                    confetti = confetti + spawnConfetti(if (nightCfg.isFinalNight) 80 else 54)
                ),
                events = events
            )
        }

        // Check Dawn Timeout (6:00 AM reached before 100% Annoyance!)
        if (nightCfg != null && elapsed >= nightCfg.durationSeconds) {
            events.add(GameEvent.GameOver(nextScore, nextBestStreak, nextSelfSlaps, state.gameMode))
            return EngineStepResult(
                state = state.copy(
                    screen = GameScreen.GAME_OVER,
                    lostByDawnTimeout = true,
                    hasShieldBoost = false,
                    activePowerUp = null,
                    powerUpRemainingSec = 0f,
                    teacherIrritation = 0f,
                    swarmMosquitoes = emptyList(),
                    powerUpCooldowns = emptyMap(),
                    teacherSpeechBubble = null,
                    teacherSpeechAge = 0f,
                    clockHour = 6,
                    clockMinute = 0,
                    dawnProgress = 1f,
                    isHolding = false,
                    gameOverQuoteRes = gameOverQuotes[rng.nextInt(gameOverQuotes.size)]
                ),
                events = events
            )
        }

        // === TWIST 1: Bedroom Lamp Light Cone (Night 3, 10, Endless) ===
        var lampWarn = state.lampWarning
        var lampOn = state.lampOn
        val hasLamp = nightCfg?.hasLampSweep ?: (state.score >= 20)
        if (hasLamp) {
            if (lampOn) {
                lampRemaining -= teacherDt
                // Being caught HIGH in the bright ceiling beam exposes you! (Dive down to hide!)
                if (newDepth < 0.30f && nextPancake <= 0f) {
                    applyPlayerHit(
                        hitX = 0.5f,
                        hitY = 0.34f,
                        isElectric = false,
                        caughtText = "SPOTTED!",
                        caughtSub = "HOLD TO DUCK LAMP!",
                        popupStyle = PopupStyle.LAMP_WARN,
                        hitPancakeDur = 0.72f,
                        shakeAmt = 0.032f,
                        flashAmt = 0.45f
                    )
                    lampOn = false
                    lampCooldown = (5.6f / speedScale).coerceAtLeast(3.2f)
                } else if (lampRemaining <= 0f) {
                    lampOn = false
                    lampCooldown = ((rng.nextFloat() * 2.5f + 5.2f) / speedScale).coerceAtLeast(3.0f)
                }
            } else if (lampWarn) {
                lampWarnRemaining -= teacherDt
                if (lampWarnRemaining <= 0f) {
                    lampWarn = false
                    lampOn = true
                    lampRemaining = 1.65f
                    events.add(GameEvent.LampClick)
                }
            } else {
                lampCooldown -= teacherDt
                if (lampCooldown <= 0f) {
                    lampWarn = true
                    lampWarnRemaining = if ((nightCfg?.number ?: 5) >= 5) 0.76f else 0.90f
                    nextPopups = nextPopups + FloatingPopup(
                        id = nextId++,
                        text = "LAMP!",
                        subText = "DIVE LOW!",
                        x = 0.74f,
                        y = 0.32f,
                        duration = 0.80f,
                        style = PopupStyle.LAMP_WARN
                    )
                }
            }
        }

        // === TWIST 2: Mosquito Coil Green Smoke Rings (Night 4, 10, Endless) ===
        var smokeList = state.smokeRings
        var smokeExposure = state.smokeExposure
        val hasSmoke = nightCfg?.hasSmokeCoil ?: (state.score >= 30)
        if (hasSmoke) {
            smokeSpawnCooldown -= dt
            if (smokeSpawnCooldown <= 0f) {
                smokeSpawnCooldown = ((rng.nextFloat() * 1.1f + 1.9f) / speedScale).coerceAtLeast(1.15f)
                smokeList = smokeList + SmokeRing(
                    id = nextId++,
                    x = 0.42f + rng.nextFloat() * 0.16f,
                    y = 0.74f,
                    radius = 0.095f + rng.nextFloat() * 0.025f,
                    speed = 0.20f + rng.nextFloat() * 0.06f
                )
            }
            smokeList = smokeList.mapNotNull { ring ->
                val ny = ring.y - ring.speed * dt
                if (ny < 0.08f) null else ring.copy(y = ny, radius = ring.radius + dt * 0.015f)
            }
            val inSmoke = smokeList.any { ring ->
                hypot(newPlayerX - ring.x, newPlayerY - ring.y) < ring.radius * 0.95f
            }
            if (inSmoke && nextPancake <= 0f) {
                smokeExposure = (smokeExposure + dt * 1.55f).coerceAtMost(1f)
                if (smokeExposure >= 0.42f && state.smokeExposure < 0.42f) {
                    events.add(GameEvent.SmokeWarn)
                }
                if (smokeExposure >= 1f) {
                    smokeExposure = 0f
                    applyPlayerHit(
                        hitX = newPlayerX,
                        hitY = newPlayerY,
                        isElectric = false,
                        caughtText = "COUGH!",
                        caughtSub = "SMOKE COIL!",
                        popupStyle = PopupStyle.SMOKE_WARN,
                        hitPancakeDur = 0.65f,
                        shakeAmt = 0.026f,
                        flashAmt = 0.38f
                    )
                }
            } else {
                smokeExposure = (smokeExposure - dt * 1.0f).coerceAtLeast(0f)
            }
        }

        // === TWIST 3: Blanket Fort (Night 6) ===
        var blanketProg = state.blanketFortProgress
        if (nightCfg?.hasBlanketFort == true) {
            if (blanketRemaining > 0f) {
                blanketRemaining -= dt
                blanketProg = (blanketProg + dt * 3.5f).coerceAtMost(1f)
            } else {
                blanketProg = (blanketProg - dt * 3.5f).coerceAtLeast(0f)
                blanketCooldown -= dt
                if (blanketCooldown <= 0f) {
                    blanketRemaining = 4.2f
                    blanketCooldown = 6.5f
                }
            }
        }

        // === TWIST 4: Power Cut & Monsoon (Night 7, 10, Endless) ===
        var isPowerCut = state.isPowerCut
        var newThunder = thunderFlash
        val hasMonsoon = nightCfg?.hasPowerCutMonsoon ?: (state.score >= 40)
        if (hasMonsoon) {
            if (isPowerCut) {
                powerCutRemaining -= dt
                if (powerCutRemaining <= 0f) {
                    isPowerCut = false
                    powerCutCooldown = 9.5f
                }
            } else {
                powerCutCooldown -= dt
                if (powerCutCooldown <= 0f) {
                    isPowerCut = true
                    powerCutRemaining = 4.6f
                }
            }
            thunderCooldown -= dt
            if (thunderCooldown <= 0f) {
                thunderCooldown = rng.nextFloat() * 4.5f + 4.5f
                newThunder = 0.90f
                events.add(GameEvent.Thunder)
            }
        }
        val blackoutDarkness = state.blackoutDarkness + ((if (isPowerCut) 0.86f else 0f) - state.blackoutDarkness) * (dt * 6f).coerceAtMost(1f)

        // === TWIST 5: Grumpy Cat Guard (Night 9, Endless) ===
        var catState = state.catState
        var catProg = state.catStateProgress
        if (state.catPresent) {
            when (catState) {
                CatState.SLEEPING -> {
                    catCooldown -= teacherDt
                    if (catCooldown <= 0f) {
                        catState = CatState.WARNING
                        catTimer = 0f
                        events.add(GameEvent.CatHiss)
                    }
                }
                CatState.WARNING -> {
                    val catWarnDur = if ((nightCfg?.number ?: 5) >= 9) 0.54f else 0.64f
                    catTimer += teacherDt
                    catProg = (catTimer / catWarnDur).coerceIn(0f, 1f)
                    if (catTimer >= catWarnDur) {
                        catState = CatState.SWIPE
                        catTimer = 0f
                        if (newDepth >= 0.46f && nextPancake <= 0f) {
                            applyPlayerHit(
                                hitX = 0.38f,
                                hitY = 0.48f,
                                isElectric = false,
                                caughtText = "HISSS!",
                                caughtSub = "CAT SWIPE!",
                                popupStyle = PopupStyle.CAT_SWIPE,
                                hitPancakeDur = 0.72f,
                                shakeAmt = 0.030f,
                                flashAmt = 0.42f
                            )
                        }
                    }
                }
                CatState.SWIPE -> {
                    catTimer += teacherDt
                    catProg = (catTimer / 0.30f).coerceIn(0f, 1f)
                    if (catTimer >= 0.30f) {
                        catState = CatState.SLEEPING
                        catProg = 0f
                        catCooldown = ((rng.nextFloat() * 2.0f + 3.6f) / speedScale).coerceAtLeast(2.2f)
                    }
                }
            }
        }

        // === TEACHER SLAP STATE MACHINE (50% slower during SLOW-MO!) ===
        var tState = state.teacherState
        var strikeSideRight = state.strikeSideRight
        stateTimer += teacherDt
        val tProgress = (stateTimer / stateDuration.coerceAtLeast(0.1f)).coerceIn(0f, 1f)

        val currentWeapon = if (state.gameMode == GameMode.ENDLESS) {
            when {
                state.score >= 55 -> AttackWeapon.ELECTRIC_RACKET
                state.score >= 25 -> AttackWeapon.SLIPPER
                else -> AttackWeapon.HAND
            }
        } else {
            nightCfg?.weapon ?: AttackWeapon.HAND
        }

        if (stateTimer >= stateDuration) {
            stateTimer = 0f
            when (tState) {
                TeacherState.SLEEPING -> {
                    val fakeChance = nightCfg?.fakeTwitchChance ?: 0.28f
                    if (rng.nextFloat() < fakeChance && state.annoyancePct < 92f) {
                        tState = TeacherState.FAKE_TWITCH
                        stateDuration = (0.62f / speedScale).coerceAtLeast(0.42f)
                    } else {
                        tState = TeacherState.TWITCH
                        stateDuration = (0.42f / speedScale).coerceAtLeast(0.24f)
                        events.add(GameEvent.TeacherGroan)
                    }
                }

                TeacherState.FAKE_TWITCH -> {
                    tState = TeacherState.SLEEPING
                    stateDuration = ((rng.nextFloat() * 0.6f + 0.72f) / speedScale).coerceAtLeast(0.45f)
                    nextPopups = nextPopups + FloatingPopup(
                        id = nextId++,
                        text = "FAKE!",
                        x = 0.50f,
                        y = 0.42f,
                        duration = 0.6f,
                        style = PopupStyle.FAKE_TRICK
                    )
                }

                TeacherState.TWITCH -> {
                    tState = TeacherState.WIND_UP
                    strikeSideRight = rng.nextBoolean()
                    baitedDodgeInWindUp = false
                    stateDuration = ((nightCfg?.windUpDurationSec ?: 0.64f) / speedScale).coerceAtLeast(0.34f)
                }

                TeacherState.WIND_UP -> {
                    tState = TeacherState.STRIKE
                    stateDuration = 0.24f
                    val isElectric = currentWeapon == AttackWeapon.ELECTRIC_RACKET
                    val hitDepthThreshold = if (isElectric) 0.40f else 0.46f

                    val playerInZone = newDepth >= hitDepthThreshold && nextPancake <= 0f
                    val triggerGhostSelfSlap = playerInZone && isGhost
                    val triggerSwarmSelfSlap = !playerInZone && isSwarm

                    if (playerInZone) {
                        // CAUGHT (or Ghost Phased / Shield Blocked)!
                        if (!isGhost && !nextHasShield) {
                            nextStreak = 0
                            nextCombo = 1
                            nextHoldDur = 0f
                            nextBedBounce = 0.85f
                        }
                        applyPlayerHit(
                            hitX = newPlayerX,
                            hitY = newPlayerY,
                            isElectric = isElectric,
                            caughtText = if (isElectric) "ZAPPED!!" else "SQUASHED!",
                            caughtSub = "-1 MAGIC WING",
                            popupStyle = PopupStyle.CAUGHT,
                            hitPancakeDur = 0.85f,
                            shakeAmt = 0.036f,
                            flashAmt = 0.48f
                        )
                    }

                    if (baitedDodgeInWindUp || triggerGhostSelfSlap || triggerSwarmSelfSlap) {
                        // PERFECT SELF-SLAP!! Teacher smacks his own face (even during GHOST or SWARM)!
                        val bonus = if (isElectric) 8 else 5
                        val kingBoost = if (state.useGoldenKingSkin) 1.25f else 1f
                        val turboBoost = if (isTurbo) 1.5f else 1f
                        val baseSpike = if (baitedDodgeInWindUp) (nightCfg?.selfSlapBonusPct ?: 14f) else 9f
                        val meterBoost = baseSpike * kingBoost * turboBoost
                        nextScore += bonus
                        nextSelfSlaps += 1
                        nextStreak += 1
                        nextBestStreak = maxOf(nextBestStreak, nextStreak)
                        nextAnnoyance = (nextAnnoyance + meterBoost).coerceAtMost(100f)
                        nextRedPrint = 1f
                        nextRedSpot = state.biteSpot
                        nextGoldFlash = 0.34f
                        nextShake = maxOf(nextShake, 0.034f)
                        nextBedBounce = 1.0f
                        nextHitStop = 0.052f // ~50ms punchy hit-stop freeze!
                        events.add(GameEvent.SelfSlap(isElectric))

                        if (state.gameMode == GameMode.ENDLESS && nextScore > state.bestScore && state.bestScore > 0 && !isNewBest) {
                            isNewBest = true
                            events.add(GameEvent.NewBest)
                        }

                        val comicWord = if (isElectric) {
                            "BZZ-SMACK!"
                        } else if (rng.nextBoolean()) {
                            "SMACK!"
                        } else {
                            "OUCH!"
                        }
                        nextParticles = nextParticles + spawnSteamPuffs(0.23f, 0.49f, 4) +
                            spawnSteamPuffs(0.77f, 0.49f, 4) +
                            spawnStarBurst(0.50f, 0.50f, 12, if (isElectric) 4 else 2)
                        nextPopups = nextPopups + FloatingPopup(
                            id = nextId++,
                            text = comicWord,
                            subText = "SELF-SLAP x$nextStreak · +${meterBoost.toInt()}%",
                            x = 0.50f,
                            y = 0.38f,
                            duration = 0.98f,
                            style = if (isElectric) PopupStyle.ELECTRIC_BONUS else PopupStyle.SELF_SLAP
                        )
                    }
                    baitedDodgeInWindUp = false
                }

                TeacherState.STRIKE -> {
                    val doubleChance = if (nightCfg?.doubleSwing == true || state.score >= 30) 0.58f else 0f
                    if (!secondSwingQueued && rng.nextFloat() < doubleChance) {
                        secondSwingQueued = true
                        tState = TeacherState.WIND_UP
                        strikeSideRight = !strikeSideRight
                        baitedDodgeInWindUp = false
                        stateDuration = (0.40f / speedScale).coerceAtLeast(0.28f)
                    } else {
                        secondSwingQueued = false
                        tState = TeacherState.SELF_SLAP_STUN
                        stateDuration = (0.46f / speedScale).coerceAtLeast(0.32f)
                    }
                }

                TeacherState.SELF_SLAP_STUN -> {
                    tState = TeacherState.SLEEPING
                    val minS = nightCfg?.baseSleepMinSec ?: 0.95f
                    val maxS = nightCfg?.baseSleepMaxSec ?: 1.55f
                    stateDuration = ((minS + rng.nextFloat() * (maxS - minS)) / speedScale).coerceAtLeast(0.42f)
                }
            }
        }

        // Check if player ran out of hearts!
        if (nextHearts <= 0) {
            events.add(GameEvent.GameOver(nextScore, nextBestStreak, nextSelfSlaps, state.gameMode))
            return EngineStepResult(
                state = state.copy(
                    screen = GameScreen.GAME_OVER,
                    hearts = 0,
                    hasShieldBoost = false,
                    activePowerUp = null,
                    powerUpRemainingSec = 0f,
                    teacherIrritation = 0f,
                    swarmMosquitoes = emptyList(),
                    powerUpCooldowns = emptyMap(),
                    teacherSpeechBubble = null,
                    teacherSpeechAge = 0f,
                    lostByDawnTimeout = false,
                    isHolding = false,
                    score = nextScore,
                    bestScore = if (state.gameMode == GameMode.ENDLESS) maxOf(state.bestScore, nextScore) else state.bestScore,
                    isNewBest = isNewBest || (state.gameMode == GameMode.ENDLESS && nextScore > state.bestScore),
                    selfSlapsThisRun = nextSelfSlaps,
                    selfSlapStreak = nextStreak,
                    bestSelfSlapStreakThisRun = nextBestStreak,
                    teacherState = TeacherState.SELF_SLAP_STUN,
                    redFlashAlpha = 0.48f,
                    screenShakeIntensity = 0.04f,
                    bedBounce = 1f,
                    pancakeTimer = 1.5f,
                    gameOverQuoteRes = gameOverQuotes[rng.nextInt(gameOverQuotes.size)],
                    particles = nextParticles,
                    popups = nextPopups
                ),
                events = events
            )
        }

        return EngineStepResult(
            state = state.copy(
                worldTime = worldTime,
                fanAngle = fanAngle,
                breathPhase = breathPhase,
                wingPhase = wingPhase,
                nightElapsedSec = elapsed,
                clockHour = clockHour,
                clockMinute = clockMinute,
                dawnProgress = dawnProgress,
                playerX = newPlayerX,
                playerY = newPlayerY,
                playerDepth = newDepth,
                pancakeTimer = nextPancake,
                annoyancePct = nextAnnoyance,
                notHoldingDuration = nextNotHoldingDur,
                score = nextScore,
                isNewBest = isNewBest,
                holdDurationCurrent = nextHoldDur,
                comboMultiplier = nextCombo,
                hearts = nextHearts,
                hasShieldBoost = nextHasShield,
                selfSlapStreak = nextStreak,
                bestSelfSlapStreakThisRun = nextBestStreak,
                selfSlapsThisRun = nextSelfSlaps,
                teacherState = tState,
                teacherStateProgress = tProgress,
                weapon = currentWeapon,
                strikeSideRight = strikeSideRight,
                redHandprintAlpha = nextRedPrint,
                redHandprintSpot = nextRedSpot,
                blanketFortProgress = blanketProg,
                lampWarning = lampWarn,
                lampOn = lampOn,
                smokeRings = smokeList,
                smokeExposure = smokeExposure,
                isPowerCut = isPowerCut,
                blackoutDarkness = blackoutDarkness,
                thunderFlashAlpha = newThunder,
                rainDrops = rain,
                catState = catState,
                catStateProgress = catProg,
                screenShakeX = shakeX,
                screenShakeY = shakeY,
                screenShakeIntensity = nextShake,
                bedBounce = nextBedBounce,
                redFlashAlpha = nextRedFlash,
                goldFlashAlpha = nextGoldFlash,
                zzzBubbles = zzz,
                particles = nextParticles,
                trailDots = nextTrail,
                popups = nextPopups,
                confetti = confetti,
                tipBannerText = tipText,
                tipBannerAge = if (tipText == null) 0f else tipAge,
                activePowerUp = nextPowerUp,
                powerUpRemainingSec = nextPowerUpRem,
                teacherIrritation = nextIrritation,
                swarmMosquitoes = nextSwarm,
                soundWavePhase = nextSoundWavePhase,
                powerUpCooldowns = nextCooldowns,
                teacherSpeechBubble = nextSpeechBubble,
                teacherSpeechAge = nextSpeechAge,
                hitStopTimer = nextHitStop
            ),
            events = events
        )
    }

    private fun createSwarmMosquitoes(count: Int): List<SwarmMosquito> = List(count) { i ->
        SwarmMosquito(
            id = i,
            orbitRadiusX = 0.14f + rng.nextFloat() * 0.18f,
            orbitRadiusY = 0.07f + rng.nextFloat() * 0.11f,
            orbitSpeed = (2.6f + rng.nextFloat() * 2.8f) * if (i % 2 == 0) 1f else -1f,
            phaseOffset = rng.nextFloat() * (2f * PI.toFloat()),
            sizeScale = 0.72f + rng.nextFloat() * 0.45f
        )
    }

    private fun resetTimers(cfg: NightConfig) {
        stateTimer = 0f
        stateDuration = 1.4f
        baitedDodgeInWindUp = false
        secondSwingQueued = false
        biteTickScore = 0f
        lampCooldown = 7.0f
        lampRemaining = 0f
        lampWarnRemaining = 0f
        smokeSpawnCooldown = 2.4f
        blanketCooldown = 6.0f
        blanketRemaining = 0f
        powerCutCooldown = 6.5f
        powerCutRemaining = 0f
        thunderCooldown = 4.0f
        catCooldown = 5.2f
        catTimer = 0f
        megaBuzzCooldown = 0f
        swarmBuzzCooldown = 0f
    }

    private fun createRainDrops(count: Int) = List(count) {
        RainDrop(rng.nextFloat(), rng.nextFloat(), 0.9f + rng.nextFloat() * 0.5f, 0.045f + rng.nextFloat() * 0.04f)
    }

    private fun updateRain(list: List<RainDrop>, dt: Float) = list.map { d ->
        var ny = d.y + d.speed * dt
        var nx = d.x - d.speed * 0.22f * dt
        if (ny > 1.05f) { ny = -0.08f; nx = rng.nextFloat() * 1.2f }
        d.copy(x = nx, y = ny)
    }

    private fun updateZzz(existing: List<ZzzBubble>, tState: TeacherState, screen: GameScreen, dt: Float): List<ZzzBubble> {
        val advanced = existing.mapNotNull { z ->
            val np = z.progress + dt * 0.42f
            if (np >= 1f) null else z.copy(progress = np)
        }.toMutableList()
        if (screen == GameScreen.TITLE || screen == GameScreen.CLASSROOM_ENDING || tState == TeacherState.SLEEPING) {
            zzzCooldown -= dt
            if (zzzCooldown <= 0f) {
                zzzCooldown = 0.85f
                advanced.add(ZzzBubble(nextId++, rng.nextFloat() * 0.06f - 0.03f, 0f, rng.nextFloat() * 0.25f + 0.85f))
            }
        }
        return advanced
    }

    private fun spawnStarBurst(x: Float, y: Float, count: Int, colorIndex: Int) = List(count) { i ->
        val angle = (2.0 * PI * i / count) + rng.nextDouble(-0.25, 0.25)
        val speed = rng.nextFloat() * 0.34f + 0.16f
        Particle(
            id = nextId++,
            x = x, y = y,
            vx = (cos(angle) * speed).toFloat(),
            vy = (sin(angle) * speed).toFloat() - 0.06f,
            size = rng.nextFloat() * 12f + 10f,
            rotation = rng.nextFloat() * 360f,
            vRot = rng.nextFloat() * 300f - 150f,
            life = 0f,
            maxLife = 0.46f + rng.nextFloat() * 0.2f,
            kind = if (colorIndex == 4) ParticleKind.ZAP else ParticleKind.STAR,
            colorIndex = colorIndex
        )
    }

    private fun spawnSteamPuffs(x: Float, y: Float, count: Int) = List(count) {
        Particle(
            id = nextId++,
            x = x + rng.nextFloat() * 0.04f - 0.02f,
            y = y,
            vx = (if (x < 0.5f) -1f else 1f) * (rng.nextFloat() * 0.12f + 0.06f),
            vy = -(rng.nextFloat() * 0.22f + 0.14f),
            size = rng.nextFloat() * 18f + 14f,
            rotation = 0f, vRot = 0f, life = 0f, maxLife = 0.55f + rng.nextFloat() * 0.25f,
            kind = ParticleKind.STEAM, colorIndex = 4
        )
    }

    private fun spawnConfetti(count: Int) = List(count) {
        ConfettiPiece(
            id = nextId++,
            x = rng.nextFloat(), y = -rng.nextFloat() * 0.3f,
            vx = rng.nextFloat() * 0.16f - 0.08f,
            vy = rng.nextFloat() * 0.32f + 0.26f,
            width = rng.nextFloat() * 10f + 8f,
            height = rng.nextFloat() * 6f + 5f,
            angle = rng.nextFloat() * 360f,
            spin = rng.nextFloat() * 260f - 130f,
            colorIndex = rng.nextInt(5)
        )
    }

    private fun updateParticles(list: List<Particle>, dt: Float) = list.mapNotNull { p ->
        val life = p.life + dt
        if (life >= p.maxLife) null else p.copy(
            x = p.x + p.vx * dt,
            y = p.y + p.vy * dt,
            vy = p.vy + (if (p.kind == ParticleKind.STEAM) -0.10f else 0.5f) * dt,
            rotation = p.rotation + p.vRot * dt,
            life = life
        )
    }

    private fun updatePopups(list: List<FloatingPopup>, dt: Float) = list.mapNotNull { p ->
        val age = p.age + dt
        if (age >= p.duration) null else p.copy(age = age, y = p.y - dt * 0.085f)
    }

    private fun updateConfetti(list: List<ConfettiPiece>, dt: Float) = list.mapNotNull { c ->
        val ny = c.y + c.vy * dt
        if (ny > 1.15f) null else c.copy(x = c.x + (c.vx + sin(ny * 10f + c.id) * 0.04f) * dt, y = ny, angle = c.angle + c.spin * dt)
    }

    private fun updateTrailDots(list: List<TrailDot>, dt: Float) = list.mapNotNull { t ->
        val life = t.life + dt
        if (life >= t.maxLife) null else t.copy(life = life)
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
