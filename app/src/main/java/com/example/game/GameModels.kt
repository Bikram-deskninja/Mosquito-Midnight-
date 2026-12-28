package com.example.game

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.R

enum class GameScreen {
    TITLE,
    NIGHT_SELECT,
    PLAYING,
    PAUSED,
    NIGHT_VICTORY,
    CLASSROOM_ENDING,
    GAME_OVER
}

enum class TeacherState {
    SLEEPING,
    TWITCH,
    FAKE_TWITCH,
    WIND_UP,
    STRIKE,
    SELF_SLAP_STUN
}

enum class BiteSpot(val relX: Float, val relY: Float) {
    FOREHEAD(0.0f, -0.45f),
    LEFT_CHEEK(-0.46f, 0.12f),
    RIGHT_CHEEK(0.46f, 0.12f),
    NOSE(0.0f, 0.04f)
}

enum class CatState {
    SLEEPING,
    WARNING,
    SWIPE
}

@Immutable
data class SmokeRing(
    val id: Long,
    val x: Float, // normalized 0..1
    val y: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float = 0.78f
)

@Immutable
data class RainDrop(
    val x: Float,
    val y: Float,
    val speed: Float,
    val length: Float
)

@Immutable
data class Particle(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val rotation: Float,
    val vRot: Float,
    val life: Float,
    val maxLife: Float,
    val kind: ParticleKind,
    val colorIndex: Int
)

enum class ParticleKind {
    STAR,
    SPARK,
    STEAM,
    ZAP,
    FEATHER
}

@Immutable
data class ConfettiPiece(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val width: Float,
    val height: Float,
    val angle: Float,
    val spin: Float,
    val colorIndex: Int
)

@Immutable
data class FloatingPopup(
    val id: Long,
    val text: String,
    val subText: String? = null,
    val x: Float,
    val y: Float,
    val age: Float = 0f,
    val duration: Float = 0.9f,
    val style: PopupStyle
)

enum class PopupStyle {
    SELF_SLAP,
    ELECTRIC_BONUS,
    CAUGHT,
    FAKE_TRICK,
    LAMP_WARN,
    SMOKE_WARN,
    HEART_REVIVE,
    HALFWAY_BOSS,
    CAT_SWIPE,
    SHIELD_BLOCKED,
    GHOST_PHASE,
    POWER_UP
}

enum class PowerUpType(val durationSec: Float = 5f) {
    SWARM(5f),
    GHOST(5f),
    TURBO(5f),
    SLOW_MO(5f),
    MEGA_BUZZ(5f)
}

enum class MosquitoSkin {
    CLASSIC,
    GOLDEN_KING,
    NEON,
    PHANTOM
}

@Immutable
data class SwarmMosquito(
    val id: Int,
    val orbitRadiusX: Float,
    val orbitRadiusY: Float,
    val orbitSpeed: Float,
    val phaseOffset: Float,
    val sizeScale: Float
)

@Immutable
data class ZzzBubble(
    val id: Long,
    val offsetX: Float,
    val progress: Float,
    val scale: Float
)

@Immutable
data class TrailDot(
    val id: Long,
    val x: Float,
    val y: Float,
    val life: Float,
    val maxLife: Float = 0.28f
)

@StringRes
fun breakdownQuoteResForNight(nightNumber: Int): Int = when (nightNumber) {
    1 -> R.string.breakdown_1
    2 -> R.string.breakdown_2
    3 -> R.string.breakdown_3
    4 -> R.string.breakdown_4
    5 -> R.string.breakdown_5
    6 -> R.string.breakdown_6
    7 -> R.string.breakdown_7
    8 -> R.string.breakdown_8
    else -> R.string.breakdown_9
}

@Immutable
data class GameUiState(
    val screen: GameScreen = GameScreen.TITLE,
    val gameMode: GameMode = GameMode.CAMPAIGN_NIGHT,
    val currentNightNumber: Int = 1,
    val campaignRunNight: Int = 1,
    val highestUnlockedNight: Int = 1,
    val currentSeason: Int = 1,
    val bestSeasonReached: Int = 1,
    val totalTeachersQuit: Int = 0,
    val nightStarsMap: Map<Int, Int> = emptyMap(),
    val lastVictoryStars: Int = 0,
    val unlockedEndlessJustNow: Boolean = false,
    val unlockedGoldenKingJustNow: Boolean = false,
    val isGoldenKingUnlocked: Boolean = false,
    val useGoldenKingSkin: Boolean = false,
    val totalSelfSlapsAllTime: Int = 0,
    val totalStarsAllTime: Int = 0,
    val isHalfwayVictory: Boolean = false,
    val breakdownTimer: Float = 0f,
    val showVictoryCard: Boolean = false,
    val endingBeat: Int = 0,
    val showStory: Boolean = false,
    val showTutorial: Boolean = false,
    val tipBannerText: String? = null,
    val tipBannerAge: Float = 0f,
    // Player (Mosquito Boy)
    val isHolding: Boolean = false,
    val playerX: Float = 0.50f,
    val playerY: Float = 0.22f, // 0.22 = safe ceiling shadows, 0.53 = biting face
    val playerDepth: Float = 0f, // 0 = ceiling, 1 = on face
    val wingPhase: Float = 0f,
    val pancakeTimer: Float = 0f, // > 0 when squashed flat
    val biteSpot: BiteSpot = BiteSpot.NOSE,
    // Meter, Score & Progression
    val annoyancePct: Float = 0f, // 0..100% -> reaching 100% wins the Night!
    val score: Int = 0,
    val bestScore: Int = 0,
    val endlessBestSelfSlapStreak: Int = 0,
    val selfSlapStreak: Int = 0,
    val bestSelfSlapStreakThisRun: Int = 0,
    val selfSlapsThisRun: Int = 0,
    val comboMultiplier: Int = 1,
    val holdDurationCurrent: Float = 0f,
    val hearts: Int = 3,
    val maxHearts: Int = 3,
    val isMuted: Boolean = false,
    val isMusicEnabled: Boolean = true,
    val isNewBest: Boolean = false,
    val continueUsedThisRun: Boolean = false,
    val hasShieldBoost: Boolean = false,
    val shieldUsedThisRun: Boolean = false,
    val shieldAdStatusMessage: String? = null,
    val notHoldingDuration: Float = 0f,
    val adStatusMessage: String? = null,
    val isAdShowing: Boolean = false,
    val lostByDawnTimeout: Boolean = false,
    @StringRes val gameOverQuoteRes: Int = R.string.quote_1,
    // Teacher AI & Visuals
    val teacherState: TeacherState = TeacherState.SLEEPING,
    val teacherStateProgress: Float = 0f, // 0..1 inside current state
    val weapon: AttackWeapon = AttackWeapon.HAND,
    val strikeSideRight: Boolean = true,
    val redHandprintAlpha: Float = 0f,
    val redHandprintSpot: BiteSpot = BiteSpot.RIGHT_CHEEK,
    val blanketFortProgress: Float = 0f, // 0..1 (Night 6)
    // Clock & Atmosphere
    val nightElapsedSec: Float = 0f,
    val nightDurationSec: Float = 42f,
    val clockHour: Int = 2,
    val clockMinute: Int = 0,
    val dawnProgress: Float = 0f,
    val worldTime: Float = 0f,
    val fanAngle: Float = 0f,
    val breathPhase: Float = 0f,
    // Twists
    val lampWarning: Boolean = false,
    val lampOn: Boolean = false,
    val smokeEnabled: Boolean = false,
    val smokeRings: List<SmokeRing> = emptyList(),
    val smokeExposure: Float = 0f, // 0..1 danger meter when lingering in green smoke
    val isPowerCut: Boolean = false,
    val blackoutDarkness: Float = 0f,
    val thunderFlashAlpha: Float = 0f,
    val rainEnabled: Boolean = false,
    val rainDrops: List<RainDrop> = emptyList(),
    val catPresent: Boolean = false,
    val catState: CatState = CatState.SLEEPING,
    val catStateProgress: Float = 0f,
    // Feedback & Juice
    val screenShakeX: Float = 0f,
    val screenShakeY: Float = 0f,
    val screenShakeIntensity: Float = 0f,
    val bedBounce: Float = 0f,
    val redFlashAlpha: Float = 0f,
    val goldFlashAlpha: Float = 0f,
    val particles: List<Particle> = emptyList(),
    val trailDots: List<TrailDot> = emptyList(),
    val popups: List<FloatingPopup> = emptyList(),
    val zzzBubbles: List<ZzzBubble> = emptyList(),
    val confetti: List<ConfettiPiece> = emptyList(),
    val classroomEndingTime: Float = 0f,
    // Rewarded-ad Power-Ups (5s duration, 2s button cooldown, per-button first-time free trial)
    val activePowerUp: PowerUpType? = null,
    val powerUpRemainingSec: Float = 0f,
    val powerUpTotalSec: Float = 5f,
    val isPausedForPowerUpAd: Boolean = false,
    val pendingPowerUpAd: PowerUpType? = null,
    val teacherIrritation: Float = 0f, // 0..1 smooth irritated expression blend
    val swarmMosquitoes: List<SwarmMosquito> = emptyList(),
    val soundWavePhase: Float = 0f,
    val usedFreePowerUps: Set<String> = emptySet(),
    val powerUpCooldowns: Map<PowerUpType, Float> = emptyMap(),
    val teacherSpeechBubble: String? = null,
    val teacherSpeechAge: Float = 0f,
    val teacherSpeechDuration: Float = 2.4f,
    // Hit-stop freeze (~50ms) on teacher self-slaps + meta unlockable skins
    val hitStopTimer: Float = 0f,
    val totalPowerUpsUsed: Int = 0,
    val isNeonSkinUnlocked: Boolean = false,
    val isPhantomSkinUnlocked: Boolean = false,
    val selectedSkin: MosquitoSkin = MosquitoSkin.CLASSIC
) {
    val isPowerUpActive: Boolean
        get() = activePowerUp != null && powerUpRemainingSec > 0f

    val powerUpProgress: Float
        get() = if (isPowerUpActive && powerUpTotalSec > 0f) {
            (powerUpRemainingSec / powerUpTotalSec).coerceIn(0f, 1f)
        } else 0f

    fun isPowerUpFree(type: PowerUpType): Boolean = !usedFreePowerUps.contains(type.name)

    fun powerUpCooldownRemaining(type: PowerUpType): Float =
        (powerUpCooldowns[type] ?: 0f).coerceAtLeast(0f)

    val timeRemainingSec: Float
        get() = if (gameMode == GameMode.CAMPAIGN_NIGHT) {
            (nightDurationSec - nightElapsedSec).coerceAtLeast(0f)
        } else Float.POSITIVE_INFINITY

    /** Gently pulses SWARM and TURBO when < 12s remain and annoyance > 60%. */
    val isPanicPulseActive: Boolean
        get() = screen == GameScreen.PLAYING &&
            gameMode == GameMode.CAMPAIGN_NIGHT &&
            timeRemainingSec > 0f &&
            timeRemainingSec < 12f &&
            annoyancePct > 60f

    /** True when annoyance crosses 80% during active Campaign gameplay for tension vignette + audio! */
    val isHighTension: Boolean
        get() = screen == GameScreen.PLAYING &&
            gameMode == GameMode.CAMPAIGN_NIGHT &&
            annoyancePct >= 80f

    val isEndlessUnlocked: Boolean
        get() = highestUnlockedNight >= 4

    val timeProgress: Float
        get() = if (gameMode == GameMode.CAMPAIGN_NIGHT && nightDurationSec > 0f) {
            (nightElapsedSec / nightDurationSec).coerceIn(0f, 1f)
        } else 0f

    val formattedClock: String
        get() {
            val h12 = if (clockHour == 0) 12 else if (clockHour > 12) clockHour - 12 else clockHour
            return String.format("%02d:%02d AM", h12, clockMinute.coerceIn(0, 59))
        }

    val canShowContinueAd: Boolean
        get() = screen == GameScreen.GAME_OVER &&
            !continueUsedThisRun &&
            (gameMode == GameMode.CAMPAIGN_NIGHT || score >= 5)

    val canShowShieldBoostAd: Boolean
        get() = (screen == GameScreen.TITLE || screen == GameScreen.NIGHT_SELECT) &&
            (campaignRunNight >= 4 || isEndlessUnlocked) &&
            !hasShieldBoost
}
