package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Local-only SharedPreferences storage. No login, no backend, no personal data.
 */
class GamePrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var endlessBestScore: Int
        get() = prefs.getInt(KEY_ENDLESS_BEST_SCORE, 0)
        set(value) { prefs.edit().putInt(KEY_ENDLESS_BEST_SCORE, value).apply() }

    var endlessBestSelfSlapStreak: Int
        get() = prefs.getInt(KEY_ENDLESS_BEST_STREAK, 0)
        set(value) { prefs.edit().putInt(KEY_ENDLESS_BEST_STREAK, value).apply() }

    var totalSelfSlaps: Int
        get() = prefs.getInt(KEY_TOTAL_SELF_SLAPS, 0)
        set(value) { prefs.edit().putInt(KEY_TOTAL_SELF_SLAPS, value).apply() }

    var isMuted: Boolean
        get() = prefs.getBoolean(KEY_IS_MUTED, false)
        set(value) { prefs.edit().putBoolean(KEY_IS_MUTED, value).apply() }

    var isMusicEnabled: Boolean
        get() = prefs.getBoolean(KEY_MUSIC_ENABLED, true)
        set(value) { prefs.edit().putBoolean(KEY_MUSIC_ENABLED, value).apply() }

    var hasSeenStory: Boolean
        get() = prefs.getBoolean(KEY_HAS_SEEN_STORY, false)
        set(value) { prefs.edit().putBoolean(KEY_HAS_SEEN_STORY, value).apply() }

    var hasSeenTutorial: Boolean
        get() = prefs.getBoolean(KEY_HAS_SEEN_TUTORIAL, false)
        set(value) { prefs.edit().putBoolean(KEY_HAS_SEEN_TUTORIAL, value).apply() }

    var highestUnlockedNight: Int
        get() = prefs.getInt(KEY_HIGHEST_UNLOCKED_NIGHT, 1).coerceIn(1, 10)
        set(value) { prefs.edit().putInt(KEY_HIGHEST_UNLOCKED_NIGHT, value.coerceIn(1, 10)).apply() }

    /** Tracks the active high-stakes campaign run night (strictly resets to 1 on campaign failure). */
    var campaignRunNight: Int
        get() = prefs.getInt(KEY_CAMPAIGN_RUN_NIGHT, 1).coerceIn(1, 10)
        set(value) { prefs.edit().putInt(KEY_CAMPAIGN_RUN_NIGHT, value.coerceIn(1, 10)).apply() }

    /** Endless Season loop (1, 2, 3...) — increments after beating Night 10. */
    var currentSeason: Int
        get() = prefs.getInt(KEY_CURRENT_SEASON, 1).coerceAtLeast(1)
        set(value) { prefs.edit().putInt(KEY_CURRENT_SEASON, value.coerceAtLeast(1)).apply() }

    var bestSeasonReached: Int
        get() = prefs.getInt(KEY_BEST_SEASON_REACHED, 1).coerceAtLeast(1)
        set(value) { prefs.edit().putInt(KEY_BEST_SEASON_REACHED, value.coerceAtLeast(1)).apply() }

    var totalTeachersQuit: Int
        get() = prefs.getInt(KEY_TOTAL_TEACHERS_QUIT, 0).coerceAtLeast(0)
        set(value) { prefs.edit().putInt(KEY_TOTAL_TEACHERS_QUIT, value.coerceAtLeast(0)).apply() }

    var isGoldenKingUnlocked: Boolean
        get() = prefs.getBoolean(KEY_GOLDEN_KING_UNLOCKED, false)
        set(value) { prefs.edit().putBoolean(KEY_GOLDEN_KING_UNLOCKED, value).apply() }

    var useGoldenKingSkin: Boolean
        get() = prefs.getBoolean(KEY_USE_GOLDEN_KING, false) && isGoldenKingUnlocked
        set(value) { prefs.edit().putBoolean(KEY_USE_GOLDEN_KING, value && isGoldenKingUnlocked).apply() }

    val isEndlessUnlocked: Boolean
        get() = highestUnlockedNight >= 4

    fun getStarsForNight(nightNumber: Int): Int =
        prefs.getInt("$KEY_NIGHT_STARS_PREFIX$nightNumber", 0).coerceIn(0, 3)

    fun getAllNightStars(): Map<Int, Int> =
        (1..10).associateWith { getStarsForNight(it) }

    fun getTotalStars(): Int = (1..10).sumOf { getStarsForNight(it) }

    fun addSelfSlaps(count: Int) {
        if (count > 0) {
            prefs.edit().putInt(KEY_TOTAL_SELF_SLAPS, totalSelfSlaps + count).apply()
        }
    }

    /** Advances into the next harder Season and resets the active campaign run back to Night 1. */
    fun startNextSeason(): Int {
        val nextSeason = currentSeason + 1
        val bestSeason = maxOf(bestSeasonReached, nextSeason)
        prefs.edit().apply {
            putInt(KEY_CURRENT_SEASON, nextSeason)
            putInt(KEY_BEST_SEASON_REACHED, bestSeason)
            putInt(KEY_CAMPAIGN_RUN_NIGHT, 1)
        }.apply()
        return nextSeason
    }

    fun recordNightVictory(nightNumber: Int, starsEarned: Int, selfSlapsInRun: Int): Pair<Boolean, Boolean> {
        val bestStars = maxOf(getStarsForNight(nightNumber), starsEarned.coerceIn(1, 3))
        val prevUnlocked = highestUnlockedNight
        val nextUnlocked = if (nightNumber < 10) maxOf(prevUnlocked, nightNumber + 1) else 10
        val nextRunNight = if (nightNumber < 10) (nightNumber + 1).coerceAtMost(10) else 10
        val unlockedEndlessNow = prevUnlocked < 4 && nextUnlocked >= 4
        val wasGoldenUnlocked = isGoldenKingUnlocked
        val unlockedGoldenNow = nightNumber == 10 && !wasGoldenUnlocked
        val nextTeachersQuit = if (nightNumber == 10) totalTeachersQuit + 1 else totalTeachersQuit
        val nextBestSeason = if (nightNumber == 10) maxOf(bestSeasonReached, currentSeason + 1) else bestSeasonReached
        prefs.edit().apply {
            putInt("$KEY_NIGHT_STARS_PREFIX$nightNumber", bestStars)
            putInt(KEY_HIGHEST_UNLOCKED_NIGHT, nextUnlocked)
            putInt(KEY_CAMPAIGN_RUN_NIGHT, nextRunNight)
            putInt(KEY_TOTAL_SELF_SLAPS, totalSelfSlaps + selfSlapsInRun)
            if (nightNumber == 10) {
                putBoolean(KEY_GOLDEN_KING_UNLOCKED, true)
                putBoolean(KEY_USE_GOLDEN_KING, true)
                putInt(KEY_TOTAL_TEACHERS_QUIT, nextTeachersQuit)
                putInt(KEY_BEST_SEASON_REACHED, nextBestSeason)
            }
        }.apply()
        return unlockedEndlessNow to unlockedGoldenNow
    }

    fun recordEndlessRun(score: Int, bestStreak: Int, selfSlapsInRun: Int): Boolean {
        val isNewBest = score > endlessBestScore
        val isNewStreak = bestStreak > endlessBestSelfSlapStreak
        prefs.edit().apply {
            putInt(KEY_TOTAL_SELF_SLAPS, totalSelfSlaps + selfSlapsInRun)
            if (isNewBest) putInt(KEY_ENDLESS_BEST_SCORE, score)
            if (isNewStreak) putInt(KEY_ENDLESS_BEST_STREAK, bestStreak)
        }.apply()
        return isNewBest
    }

    fun hasSeenTip(key: String): Boolean =
        prefs.getStringSet(KEY_SEEN_TIPS, emptySet())?.contains(key) == true

    fun markTipSeen(key: String) {
        val existing = prefs.getStringSet(KEY_SEEN_TIPS, emptySet())?.toMutableSet() ?: mutableSetOf()
        existing.add(key)
        prefs.edit().putStringSet(KEY_SEEN_TIPS, existing).apply()
    }

    /** Per-power-up first-time free trial tracking (persisted permanently on device). */
    fun isPowerUpFreeUsed(powerUpKey: String): Boolean =
        prefs.getBoolean("$KEY_POWERUP_FREE_USED_PREFIX$powerUpKey", false)

    fun markPowerUpFreeUsed(powerUpKey: String) {
        prefs.edit().putBoolean("$KEY_POWERUP_FREE_USED_PREFIX$powerUpKey", true).apply()
    }

    fun getUsedFreePowerUps(allKeys: List<String>): Set<String> =
        allKeys.filter { isPowerUpFreeUsed(it) }.toSet()

    var totalPowerUpsUsed: Int
        get() = prefs.getInt(KEY_TOTAL_POWERUPS_USED, 0).coerceAtLeast(0)
        set(value) { prefs.edit().putInt(KEY_TOTAL_POWERUPS_USED, value.coerceAtLeast(0)).apply() }

    var isNeonSkinUnlocked: Boolean
        get() = prefs.getBoolean(KEY_NEON_SKIN_UNLOCKED, false) || totalPowerUpsUsed >= 5
        set(value) { prefs.edit().putBoolean(KEY_NEON_SKIN_UNLOCKED, value).apply() }

    var isPhantomSkinUnlocked: Boolean
        get() = prefs.getBoolean(KEY_PHANTOM_SKIN_UNLOCKED, false)
        set(value) { prefs.edit().putBoolean(KEY_PHANTOM_SKIN_UNLOCKED, value).apply() }

    var selectedSkinName: String
        get() {
            val saved = prefs.getString(KEY_SELECTED_SKIN, null)
            if (saved != null) return saved
            return if (useGoldenKingSkin) "GOLDEN_KING" else "CLASSIC"
        }
        set(value) {
            prefs.edit().apply {
                putString(KEY_SELECTED_SKIN, value)
                putBoolean(KEY_USE_GOLDEN_KING, value == "GOLDEN_KING" && isGoldenKingUnlocked)
            }.apply()
        }

    /** Increments total power-ups used and returns true if NEON MOSQUITO just unlocked! */
    fun recordPowerUpUsed(): Boolean {
        val wasUnlocked = isNeonSkinUnlocked
        val nextTotal = totalPowerUpsUsed + 1
        val unlockedNow = !wasUnlocked && nextTotal >= 5
        prefs.edit().apply {
            putInt(KEY_TOTAL_POWERUPS_USED, nextTotal)
            if (nextTotal >= 5) putBoolean(KEY_NEON_SKIN_UNLOCKED, true)
        }.apply()
        return unlockedNow
    }

    /** Unlocks PHANTOM BUZZ permanently if 3+ self-slaps occur in one night; returns true if newly unlocked. */
    fun checkUnlockPhantomSkin(selfSlapsThisRun: Int): Boolean {
        if (isPhantomSkinUnlocked || selfSlapsThisRun < 3) return false
        prefs.edit().putBoolean(KEY_PHANTOM_SKIN_UNLOCKED, true).apply()
        return true
    }

    companion object {
        private const val PREFS_NAME = "mosquito_midnight_revenge_prefs"
        private const val KEY_ENDLESS_BEST_SCORE = "endless_best_score"
        private const val KEY_ENDLESS_BEST_STREAK = "endless_best_streak"
        private const val KEY_TOTAL_SELF_SLAPS = "total_self_slaps"
        private const val KEY_IS_MUTED = "is_muted"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_HAS_SEEN_STORY = "has_seen_story_v2"
        private const val KEY_HAS_SEEN_TUTORIAL = "has_seen_tutorial_v2"
        private const val KEY_HIGHEST_UNLOCKED_NIGHT = "highest_unlocked_night"
        private const val KEY_CAMPAIGN_RUN_NIGHT = "campaign_run_night"
        private const val KEY_CURRENT_SEASON = "current_season"
        private const val KEY_BEST_SEASON_REACHED = "best_season_reached"
        private const val KEY_TOTAL_TEACHERS_QUIT = "total_teachers_quit"
        private const val KEY_GOLDEN_KING_UNLOCKED = "golden_king_unlocked"
        private const val KEY_USE_GOLDEN_KING = "use_golden_king_skin"
        private const val KEY_NIGHT_STARS_PREFIX = "night_stars_"
        private const val KEY_SEEN_TIPS = "seen_tips"
        private const val KEY_POWERUP_FREE_USED_PREFIX = "powerup_free_used_"
        private const val KEY_TOTAL_POWERUPS_USED = "total_powerups_used"
        private const val KEY_NEON_SKIN_UNLOCKED = "neon_skin_unlocked"
        private const val KEY_PHANTOM_SKIN_UNLOCKED = "phantom_skin_unlocked"
        private const val KEY_SELECTED_SKIN = "selected_skin"
    }
}
