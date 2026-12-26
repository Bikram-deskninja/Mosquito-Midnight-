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
    val annoyanceDecayRate: Float, // % per second lost while NOT holding (after 0.6s grace)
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
            durationSeconds = 36f,
            annoyanceFillRate = 9.2f,
            annoyanceDecayRate = 2.5f,
            selfSlapBonusPct = 15f,
            baseSleepMinSec = 1.25f,
            baseSleepMaxSec = 2.05f,
            windUpDurationSec = 0.76f
        ),
        NightConfig(
            number = 2,
            title = "Fake Twitches",
            subtitle = "Watch out for sneaky fake raises!",
            durationSeconds = 36f,
            annoyanceFillRate = 8.8f,
            annoyanceDecayRate = 2.8f,
            selfSlapBonusPct = 14f,
            baseSleepMinSec = 1.15f,
            baseSleepMaxSec = 1.85f,
            windUpDurationSec = 0.70f,
            fakeTwitchChance = 0.38f,
            introTipKey = "rev_tip_2",
            introTipText = "Night 2: Wait for the RED glow before releasing!"
        ),
        NightConfig(
            number = 3,
            title = "Bedroom Lamp",
            subtitle = "Dodging the sweeping light cone!",
            durationSeconds = 38f,
            annoyanceFillRate = 8.4f,
            annoyanceDecayRate = 3.2f,
            selfSlapBonusPct = 14f,
            baseSleepMinSec = 1.00f,
            baseSleepMaxSec = 1.65f,
            windUpDurationSec = 0.63f,
            fakeTwitchChance = 0.30f,
            hasLampSweep = true,
            introTipKey = "rev_tip_3",
            introTipText = "Night 3: Bright lamp sweeps up! Dodge the beam!"
        ),
        NightConfig(
            number = 4,
            title = "Mosquito Coil",
            subtitle = "Avoid drifting green smoke rings",
            durationSeconds = 38f,
            annoyanceFillRate = 8.2f,
            annoyanceDecayRate = 3.5f,
            selfSlapBonusPct = 14f,
            baseSleepMinSec = 0.95f,
            baseSleepMaxSec = 1.55f,
            windUpDurationSec = 0.60f,
            fakeTwitchChance = 0.28f,
            hasSmokeCoil = true,
            introTipKey = "rev_tip_4",
            introTipText = "Night 4: Green smoke rings drain your magic wings!"
        ),
        NightConfig(
            number = 5,
            title = "Slipper Fury!",
            subtitle = "Boss · Giant rubber slipper!",
            durationSeconds = 40f,
            annoyanceFillRate = 7.6f,
            annoyanceDecayRate = 3.8f,
            selfSlapBonusPct = 13f,
            baseSleepMinSec = 0.85f,
            baseSleepMaxSec = 1.40f,
            windUpDurationSec = 0.56f,
            fakeTwitchChance = 0.30f,
            weapon = AttackWeapon.SLIPPER,
            doubleSwing = true,
            isHalfwayBoss = true,
            introTipKey = "rev_tip_5",
            introTipText = "Boss Night 5: Giant Slipper! Watch for DOUBLE swings!"
        ),
        NightConfig(
            number = 6,
            title = "Blanket Fort",
            subtitle = "2 Hearts · Stay sharp & bait slaps!",
            durationSeconds = 40f,
            annoyanceFillRate = 7.8f,
            annoyanceDecayRate = 4.1f,
            selfSlapBonusPct = 14f,
            baseSleepMinSec = 0.80f,
            baseSleepMaxSec = 1.32f,
            windUpDurationSec = 0.53f,
            fakeTwitchChance = 0.28f,
            hasBlanketFort = true,
            doubleSwing = true,
            introTipKey = "rev_tip_6",
            introTipText = "Night 6: Only 2 Hearts! Don't camp — bait self-slaps!"
        ),
        NightConfig(
            number = 7,
            title = "Power Cut",
            subtitle = "2 Hearts · Monsoon & lightning",
            durationSeconds = 40f,
            annoyanceFillRate = 7.8f,
            annoyanceDecayRate = 4.3f,
            selfSlapBonusPct = 14f,
            baseSleepMinSec = 0.78f,
            baseSleepMaxSec = 1.28f,
            windUpDurationSec = 0.52f,
            fakeTwitchChance = 0.26f,
            hasPowerCutMonsoon = true,
            doubleSwing = true,
            introTipKey = "rev_tip_7",
            introTipText = "Night 7: Blackout! Track his glowing angry eyes!"
        ),
        NightConfig(
            number = 8,
            title = "Electric Racket",
            subtitle = "2 Hearts · Fast zap arcs!",
            durationSeconds = 42f,
            annoyanceFillRate = 7.4f,
            annoyanceDecayRate = 4.5f,
            selfSlapBonusPct = 16f,
            baseSleepMinSec = 0.72f,
            baseSleepMaxSec = 1.22f,
            windUpDurationSec = 0.49f,
            fakeTwitchChance = 0.28f,
            weapon = AttackWeapon.ELECTRIC_RACKET,
            doubleSwing = true,
            introTipKey = "rev_tip_8",
            introTipText = "Night 8: Electric Racket! Fast arcs — HUGE dodge bonus!"
        ),
        NightConfig(
            number = 9,
            title = "Grumpy Cat Guard",
            subtitle = "2 Hearts · Quick cat swipes!",
            durationSeconds = 42f,
            annoyanceFillRate = 7.4f,
            annoyanceDecayRate = 4.8f,
            selfSlapBonusPct = 14f,
            baseSleepMinSec = 0.70f,
            baseSleepMaxSec = 1.18f,
            windUpDurationSec = 0.48f,
            fakeTwitchChance = 0.26f,
            hasGrumpyCat = true,
            weapon = AttackWeapon.SLIPPER,
            doubleSwing = true,
            introTipKey = "rev_tip_9",
            introTipText = "Night 9: Quicker grumpy cat + fast double slippers!"
        ),
        NightConfig(
            number = 10,
            title = "Final Exam Revenge!",
            subtitle = "2 Hearts · All twists! Make him QUIT!",
            durationSeconds = 46f,
            annoyanceFillRate = 7.0f,
            annoyanceDecayRate = 5.0f,
            selfSlapBonusPct = 13f,
            baseSleepMinSec = 0.66f,
            baseSleepMaxSec = 1.10f,
            windUpDurationSec = 0.46f,
            fakeTwitchChance = 0.30f,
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
