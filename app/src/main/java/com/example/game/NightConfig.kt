package com.example.game

import androidx.compose.runtime.Immutable

enum class GameMode {
    CAMPAIGN_NIGHT,
    ENDLESS
}

enum class AttackWeapon {
    HAND,
    SLIPPER,
    ELECTRIC_RACKET
}

@Immutable
data class NightConfig(
    val number: Int,
    val title: String,
    val subtitle: String,
    val durationSeconds: Float,
    val annoyanceFillRate: Float, // % per second while biting
    val selfSlapBonusPct: Float, // % meter boost per perfect self-slap
    val baseSleepMinSec: Float,
    val baseSleepMaxSec: Float,
    val windUpDurationSec: Float,
    val fakeTwitchChance: Float = 0f,
    val hasLampSweep: Boolean = false,
    val hasSmokeCoil: Boolean = false,
    val hasBlanketFort: Boolean = false,
    val hasPowerCutMonsoon: Boolean = false,
    val hasGrumpyCat: Boolean = false,
    val weapon: AttackWeapon = AttackWeapon.HAND,
    val doubleSwing: Boolean = false,
    val isHalfwayBoss: Boolean = false,
    val isFinalNight: Boolean = false,
    val introTipKey: String? = null,
    val introTipText: String? = null
)

object CampaignNights {
    val all: List<NightConfig> = listOf(
        NightConfig(
            number = 1,
            title = "First Buzz",
            subtitle = "Hold to bite · Release to dodge!",
            durationSeconds = 42f,
            annoyanceFillRate = 11.5f,
            selfSlapBonusPct = 18f,
            baseSleepMinSec = 1.6f,
            baseSleepMaxSec = 2.6f,
            windUpDurationSec = 0.85f
        ),
        NightConfig(
            number = 2,
            title = "Fake Twitches",
            subtitle = "Watch out for sneaky fake raises!",
            durationSeconds = 42f,
            annoyanceFillRate = 11.0f,
            selfSlapBonusPct = 16f,
            baseSleepMinSec = 1.4f,
            baseSleepMaxSec = 2.3f,
            windUpDurationSec = 0.78f,
            fakeTwitchChance = 0.34f,
            introTipKey = "rev_tip_2",
            introTipText = "Night 2: Wait for the RED glow before releasing!"
        ),
        NightConfig(
            number = 3,
            title = "Bedroom Lamp",
            subtitle = "Dodging the sweeping light cone!",
            durationSeconds = 44f,
            annoyanceFillRate = 10.5f,
            selfSlapBonusPct = 16f,
            baseSleepMinSec = 1.35f,
            baseSleepMaxSec = 2.1f,
            windUpDurationSec = 0.74f,
            fakeTwitchChance = 0.22f,
            hasLampSweep = true,
            introTipKey = "rev_tip_3",
            introTipText = "Night 3: Bright lamp sweeps up! Dodge the beam!"
        ),
        NightConfig(
            number = 4,
            title = "Mosquito Coil",
            subtitle = "Avoid drifting green smoke rings",
            durationSeconds = 44f,
            annoyanceFillRate = 10.5f,
            selfSlapBonusPct = 16f,
            baseSleepMinSec = 1.3f,
            baseSleepMaxSec = 2.0f,
            windUpDurationSec = 0.72f,
            fakeTwitchChance = 0.20f,
            hasSmokeCoil = true,
            introTipKey = "rev_tip_4",
            introTipText = "Night 4: Green smoke rings drain your magic wings!"
        ),
        NightConfig(
            number = 5,
            title = "Slipper Fury!",
            subtitle = "Boss · Giant rubber slipper!",
            durationSeconds = 46f,
            annoyanceFillRate = 9.5f,
            selfSlapBonusPct = 15f,
            baseSleepMinSec = 1.15f,
            baseSleepMaxSec = 1.85f,
            windUpDurationSec = 0.66f,
            fakeTwitchChance = 0.24f,
            weapon = AttackWeapon.SLIPPER,
            doubleSwing = true,
            isHalfwayBoss = true,
            introTipKey = "rev_tip_5",
            introTipText = "Boss Night 5: Giant Slipper! Watch for DOUBLE swings!"
        ),
        NightConfig(
            number = 6,
            title = "Blanket Fort",
            subtitle = "Buzz near edges & time slaps",
            durationSeconds = 46f,
            annoyanceFillRate = 9.8f,
            selfSlapBonusPct = 15f,
            baseSleepMinSec = 1.15f,
            baseSleepMaxSec = 1.85f,
            windUpDurationSec = 0.64f,
            fakeTwitchChance = 0.22f,
            hasBlanketFort = true,
            introTipKey = "rev_tip_6",
            introTipText = "Night 6: Blanket Fort! Bite slowly through the cloth!"
        ),
        NightConfig(
            number = 7,
            title = "Power Cut",
            subtitle = "Monsoon rain & thunder flashes",
            durationSeconds = 46f,
            annoyanceFillRate = 10.0f,
            selfSlapBonusPct = 16f,
            baseSleepMinSec = 1.15f,
            baseSleepMaxSec = 1.80f,
            windUpDurationSec = 0.65f,
            fakeTwitchChance = 0.20f,
            hasPowerCutMonsoon = true,
            introTipKey = "rev_tip_7",
            introTipText = "Night 7: Blackout! Track his glowing angry eyes!"
        ),
        NightConfig(
            number = 8,
            title = "Electric Racket",
            subtitle = "Big zap arcs · HUGE dodge bonus!",
            durationSeconds = 48f,
            annoyanceFillRate = 9.5f,
            selfSlapBonusPct = 18f,
            baseSleepMinSec = 1.05f,
            baseSleepMaxSec = 1.75f,
            windUpDurationSec = 0.62f,
            fakeTwitchChance = 0.22f,
            weapon = AttackWeapon.ELECTRIC_RACKET,
            introTipKey = "rev_tip_8",
            introTipText = "Night 8: Electric Racket! Close dodges give +8 bonus!"
        ),
        NightConfig(
            number = 9,
            title = "Grumpy Cat Guard",
            subtitle = "Cat swipes alongside teacher!",
            durationSeconds = 48f,
            annoyanceFillRate = 9.5f,
            selfSlapBonusPct = 16f,
            baseSleepMinSec = 1.05f,
            baseSleepMaxSec = 1.70f,
            windUpDurationSec = 0.62f,
            fakeTwitchChance = 0.20f,
            hasGrumpyCat = true,
            weapon = AttackWeapon.SLIPPER,
            introTipKey = "rev_tip_9",
            introTipText = "Night 9: Watch the grumpy cat on the pillow!"
        ),
        NightConfig(
            number = 10,
            title = "Final Exam Revenge!",
            subtitle = "All twists! Win the Free Period!",
            durationSeconds = 52f,
            annoyanceFillRate = 9.0f,
            selfSlapBonusPct = 14f,
            baseSleepMinSec = 0.95f,
            baseSleepMaxSec = 1.60f,
            windUpDurationSec = 0.58f,
            fakeTwitchChance = 0.22f,
            hasLampSweep = true,
            hasSmokeCoil = true,
            hasPowerCutMonsoon = true,
            weapon = AttackWeapon.ELECTRIC_RACKET,
            doubleSwing = true,
            isFinalNight = true,
            introTipKey = "rev_tip_10",
            introTipText = "Night 10: Final Showdown! Annoy him to 100%!"
        )
    )

    fun get(number: Int): NightConfig =
        all.getOrElse((number - 1).coerceIn(0, all.lastIndex)) { all.first() }
}
