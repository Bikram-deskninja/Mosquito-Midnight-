package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.PowerUpType
import com.example.game.TeacherState
import com.example.ui.components.TeacherResignationTracker
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.ClockMonoFontFamily
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.GoldenVip
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.PerfectMint
import java.util.Locale

private data class PowerUpMeta(
    val type: PowerUpType,
    val labelRes: Int,
    val icon: ImageVector,
    val accent: Color
)

private val PowerUpItems = listOf(
    PowerUpMeta(PowerUpType.SWARM, R.string.powerup_swarm, Icons.Rounded.BugReport, Color(0xFFFF6E40)),
    PowerUpMeta(PowerUpType.GHOST, R.string.powerup_ghost, Icons.Rounded.VisibilityOff, Color(0xFF81D4FA)),
    PowerUpMeta(PowerUpType.TURBO, R.string.powerup_turbo, Icons.Rounded.Bolt, GoldenVip),
    PowerUpMeta(PowerUpType.SLOW_MO, R.string.powerup_slow_mo, Icons.Rounded.SlowMotionVideo, Color(0xFF47CFFF)),
    PowerUpMeta(PowerUpType.MEGA_BUZZ, R.string.powerup_mega_buzz, Icons.Rounded.GraphicEq, Color(0xFFFF4081))
)

@Composable
fun GameplayHud(
    state: GameUiState,
    onToggleMute: () -> Unit,
    onPauseClick: () -> Unit,
    onPowerUpClick: (PowerUpType) -> Unit,
    modifier: Modifier = Modifier
) {
    val scorePopScale by animateFloatAsState(
        targetValue = if (state.bedBounce > 0.1f) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "score_pop"
    )
    val annoyanceFrac = (state.annoyancePct / 100f).coerceIn(0f, 1f)
    val meterColor = when {
        annoyanceFrac >= 0.78f -> AlarmRed
        annoyanceFrac >= 0.45f -> GoldenVip
        else -> PerfectMint
    }
    val activeMeta = PowerUpItems.firstOrNull { it.type == state.activePowerUp }
    val panicTransition = rememberInfiniteTransition(label = "panic_pulse")
    val panicPulseScale by panicTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "panic_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Top HUD bar: Score + Combo | Clock + Night | Mute + Pause
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightSurface.copy(alpha = 0.88f),
                        border = BorderStroke(2.dp, MidnightOutline),
                        modifier = Modifier.scale(scorePopScale)
                    ) {
                        Text(
                            text = state.score.toString(),
                            style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 22.sp, color = CreamWhite),
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("score_value")
                        )
                    }
                    AnimatedVisibility(visible = state.comboMultiplier > 1, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldenVip,
                            border = BorderStroke(2.dp, InkBlack)
                        ) {
                            Text(
                                text = stringResource(R.string.combo_format, state.comboMultiplier),
                                style = TextStyle(fontFamily = BangersFontFamily, fontSize = 18.sp, letterSpacing = 1.sp, color = InkBlack),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Center: Night / Endless + Alarm Clock
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = InkBlack.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, AlarmRed.copy(alpha = 0.72f))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (state.gameMode == GameMode.CAMPAIGN_NIGHT) {
                                val nightLabel = stringResource(R.string.night_label_format, state.currentNightNumber)
                                if (state.currentSeason > 1) "S${state.currentSeason} · $nightLabel" else nightLabel
                            } else {
                                stringResource(R.string.endless_button)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldenVip
                        )
                        Text(
                            text = state.formattedClock,
                            style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 14.sp, letterSpacing = 0.8.sp, color = AlarmRed),
                            modifier = Modifier.testTag("clock_label")
                        )
                    }
                }

                // Right: Mute & Pause (48dp touch targets)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(shape = CircleShape, color = MidnightSurface.copy(alpha = 0.85f), border = BorderStroke(1.5.dp, MidnightOutline)) {
                        IconButton(onClick = onToggleMute, modifier = Modifier.testTag("hud_mute_button")) {
                            Icon(
                                imageVector = if (state.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_mute_toggle),
                                tint = if (state.isMuted) AlarmRed else CreamWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Surface(shape = CircleShape, color = MidnightSurface.copy(alpha = 0.85f), border = BorderStroke(1.5.dp, MidnightOutline)) {
                        IconButton(onClick = onPauseClick, modifier = Modifier.testTag("pause_button")) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = stringResource(R.string.cd_pause),
                                tint = CreamWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Magic Wing Hearts + Self-Slap Streak + Time Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MidnightDeep.copy(alpha = 0.68f),
                    border = BorderStroke(1.dp, MidnightOutline.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until state.maxHearts) {
                            val isFull = i < state.hearts
                            val scale by animateFloatAsState(
                                targetValue = if (isFull) 1f else 0.78f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "heart_$i"
                            )
                            Icon(
                                imageVector = if (isFull) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(if (isFull) R.string.cd_heart_full else R.string.cd_heart_empty),
                                tint = if (isFull) AlarmRed else MutedLavender.copy(alpha = 0.45f),
                                modifier = Modifier.size(21.dp).scale(scale)
                            )
                        }

                        if (state.hasShieldBoost) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = stringResource(R.string.cd_shield_active),
                                tint = Color(0xFF47CFFF),
                                modifier = Modifier.size(19.dp).testTag("hud_shield_icon")
                            )
                        }

                        if (state.selfSlapStreak > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AlarmRed.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, AlarmRed)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = GoldenVip, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "${state.selfSlapStreak}",
                                        style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 11.sp, color = GoldenVip)
                                    )
                                }
                            }
                        }

                        if (state.gameMode == GameMode.CAMPAIGN_NIGHT) {
                            LinearProgressIndicator(
                                progress = { state.timeProgress },
                                color = MutedLavender,
                                trackColor = MidnightOutline.copy(alpha = 0.42f),
                                modifier = Modifier
                                    .widthIn(max = 72.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }

            // Annoyance / Revenge Meter (0% -> 100%) in Campaign Mode
            if (state.gameMode == GameMode.CAMPAIGN_NIGHT) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MidnightSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, meterColor.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .widthIn(max = 280.dp)
                        .fillMaxWidth(0.76f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val decayThreshold = if (state.isPowerUpActive) 0.35f else 0.6f
                        val isDecaying = !state.isHolding && state.notHoldingDuration >= decayThreshold && state.annoyancePct > 0f
                        val fastDecay = isDecaying && state.isPowerUpActive
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = when {
                                    fastDecay -> stringResource(R.string.powerup_decay_fast)
                                    isDecaying -> "${stringResource(R.string.annoyance_label)} ▼"
                                    else -> stringResource(R.string.annoyance_label)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDecaying) AlarmRed else meterColor
                            )
                            Text(
                                text = "${state.annoyancePct.toInt().coerceIn(0, 100)}%",
                                style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 12.sp, color = CreamWhite),
                                modifier = Modifier.testTag("annoyance_pct_label")
                            )
                        }
                        LinearProgressIndicator(
                            progress = { annoyanceFrac },
                            color = meterColor,
                            trackColor = MidnightDeep,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeacherResignationTracker(
                        currentNight = state.currentNightNumber,
                        completedCount = (state.currentNightNumber - 1).coerceIn(0, 9),
                        isCompact = true,
                        modifier = Modifier.widthIn(max = 160.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AlarmRed.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, AlarmRed.copy(alpha = 0.72f))
                    ) {
                        Text(
                            text = "FAIL → N1",
                            style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 10.sp, color = CreamWhite),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Active Power-Up Countdown Pill (with circular ring!)
            AnimatedVisibility(
                visible = activeMeta != null && !state.isPausedForPowerUpAd,
                enter = scaleIn() + fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 6.dp)
            ) {
                activeMeta?.let { meta ->
                    val label = stringResource(meta.labelRes)
                    val remainingText = String.format(Locale.US, "%.1fs", state.powerUpRemainingSec.coerceAtLeast(0f))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = InkBlack.copy(alpha = 0.90f),
                        border = BorderStroke(2.dp, meta.accent),
                        modifier = Modifier.testTag("active_powerup_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(22.dp)) {
                                CircularProgressIndicator(
                                    progress = { state.powerUpProgress },
                                    color = meta.accent,
                                    trackColor = meta.accent.copy(alpha = 0.22f),
                                    strokeWidth = 2.6.dp,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Icon(
                                    imageVector = meta.icon,
                                    contentDescription = null,
                                    tint = meta.accent,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = label,
                                style = TextStyle(
                                    fontFamily = BangersFontFamily,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.sp,
                                    color = meta.accent
                                )
                            )
                            Text(
                                text = remainingText,
                                style = TextStyle(
                                    fontFamily = ClockMonoFontFamily,
                                    fontSize = 13.sp,
                                    color = CreamWhite
                                )
                            )
                        }
                    }
                }
            }

            // First-time twist tip pill (non-blocking)
            AnimatedVisibility(
                visible = state.tipBannerText != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MidnightSurface.copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, PerfectMint)
                ) {
                    Text(
                        text = state.tipBannerText.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = PerfectMint,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Smoke exposure warning pill (Night 4 & 10)
            AnimatedVisibility(
                visible = state.smokeExposure > 0.25f,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AlarmRed.copy(alpha = 0.90f),
                    border = BorderStroke(1.5.dp, InkBlack)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = CreamWhite, modifier = Modifier.size(16.dp))
                        Text(
                            text = "SMOKE! ${(state.smokeExposure * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamWhite
                        )
                    }
                }
            }
        }

        // Bottom safe zone: contextual hold/dodge pill neatly above the 5 rewarded-ad power-up buttons
        val dangerActive = state.teacherState == TeacherState.WIND_UP || state.lampWarning || state.lampOn
        val hintColor = when {
            state.isPausedForPowerUpAd -> GoldenVip
            state.activePowerUp == PowerUpType.GHOST -> Color(0xFF81D4FA)
            dangerActive -> AlarmRed
            state.isHolding -> GoldenVip
            else -> PerfectMint
        }
        val hintText = when {
            state.isPausedForPowerUpAd -> stringResource(R.string.powerup_ad_paused)
            state.activePowerUp == PowerUpType.GHOST -> "GHOST MODE! SAFE TO BITE!"
            state.teacherState == TeacherState.WIND_UP -> "RELEASE NOW!"
            state.lampWarning -> "LAMP! RELEASE!"
            state.isHolding -> "BUZZING… HOLD FOR COMBO!"
            else -> stringResource(R.string.hold_hint)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MidnightDeep.copy(alpha = 0.80f),
                border = BorderStroke(1.5.dp, hintColor.copy(alpha = 0.82f))
            ) {
                Text(
                    text = hintText,
                    style = MaterialTheme.typography.labelLarge,
                    color = hintColor,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }

            // Compact, evenly spaced row of 5 bold, thumb-friendly rewarded-ad power-up buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("powerup_bar"),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PowerUpItems.forEach { meta ->
                    val isActive = state.activePowerUp == meta.type
                    val isLoadingAd = state.isPausedForPowerUpAd && state.pendingPowerUpAd == meta.type
                    val cooldownSec = state.powerUpCooldownRemaining(meta.type)
                    val isCoolingDown = cooldownSec > 0f && !isActive
                    val isFree = state.isPowerUpFree(meta.type)
                    val isDimmed = (state.isPowerUpActive && !isActive) ||
                        (state.isPausedForPowerUpAd && !isLoadingAd) ||
                        isCoolingDown
                    val isPanicPulsing = state.isPanicPulseActive &&
                        !state.isPowerUpActive &&
                        !isCoolingDown &&
                        (meta.type == PowerUpType.SWARM || meta.type == PowerUpType.TURBO)
                    val label = stringResource(meta.labelRes)
                    val cdText = if (isFree) {
                        stringResource(R.string.cd_powerup_free_format, label)
                    } else {
                        stringResource(R.string.cd_powerup_format, label)
                    }

                    PowerUpButton(
                        meta = meta,
                        label = label,
                        contentDescriptionText = cdText,
                        isFree = isFree,
                        isActive = isActive,
                        isLoadingAd = isLoadingAd,
                        isCoolingDown = isCoolingDown,
                        isDimmed = isDimmed,
                        isPanicPulsing = isPanicPulsing,
                        panicScale = if (isPanicPulsing) panicPulseScale else 1f,
                        remainingSec = if (isActive) state.powerUpRemainingSec else 0f,
                        cooldownSec = cooldownSec,
                        progress = if (isActive) state.powerUpProgress else 0f,
                        onClick = { onPowerUpClick(meta.type) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 58.dp)
                            .testTag("powerup_${meta.type.name.lowercase(Locale.ROOT)}_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun PowerUpButton(
    meta: PowerUpMeta,
    label: String,
    contentDescriptionText: String,
    isFree: Boolean,
    isActive: Boolean,
    isLoadingAd: Boolean,
    isCoolingDown: Boolean,
    isDimmed: Boolean,
    isPanicPulsing: Boolean,
    panicScale: Float,
    remainingSec: Float,
    cooldownSec: Float,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isActive || isLoadingAd || isPanicPulsing -> meta.accent
        isCoolingDown -> MidnightOutline
        else -> meta.accent.copy(alpha = 0.72f)
    }
    val containerColor = when {
        isActive -> meta.accent.copy(alpha = 0.28f)
        isPanicPulsing -> meta.accent.copy(alpha = 0.20f)
        else -> InkBlack.copy(alpha = 0.88f)
    }

    Surface(
        onClick = onClick,
        enabled = !isLoadingAd && !isCoolingDown,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (isActive || isPanicPulsing) 2.5.dp else 1.5.dp, borderColor),
        modifier = modifier
            .scale(panicScale)
            .alpha(if (isDimmed) 0.45f else 1f)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Draining horizontal countdown bar fill when active
            if (isActive && progress > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(5.dp)
                        .background(meta.accent)
                )
            }
            // Brief 2-second visual cooldown bar sweeping down
            if (isCoolingDown) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth((cooldownSec / 2.0f).coerceIn(0f, 1f))
                        .height(4.dp)
                        .background(MutedLavender.copy(alpha = 0.75f))
                )
            }

            // Small FREE / AD badge in top-right corner when not active/cooling
            if (!isActive && !isCoolingDown && !isLoadingAd) {
                Surface(
                    shape = RoundedCornerShape(bottomStart = 7.dp, topEnd = 12.dp),
                    color = if (isFree) PerfectMint else GoldenVip.copy(alpha = 0.90f),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                    ) {
                        if (!isFree) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(8.dp)
                            )
                        }
                        Text(
                            text = stringResource(if (isFree) R.string.powerup_free_badge else R.string.powerup_ad_badge),
                            style = TextStyle(
                                fontFamily = ClockMonoFontFamily,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (isLoadingAd) {
                    CircularProgressIndicator(
                        color = meta.accent,
                        strokeWidth = 2.2.dp,
                        modifier = Modifier.size(19.dp)
                    )
                } else {
                    Icon(
                        imageVector = meta.icon,
                        contentDescription = null,
                        tint = when {
                            isActive -> CreamWhite
                            isCoolingDown -> MutedLavender
                            else -> meta.accent
                        },
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = when {
                        isActive -> String.format(Locale.US, "%.1fs", remainingSec.coerceAtLeast(0f))
                        isCoolingDown -> String.format(Locale.US, "%.1fs", cooldownSec.coerceAtLeast(0f))
                        else -> label
                    },
                    style = TextStyle(
                        fontFamily = if (isActive || isCoolingDown) ClockMonoFontFamily else BangersFontFamily,
                        fontSize = if (isActive || isCoolingDown) 10.sp else 11.5.sp,
                        letterSpacing = 0.4.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isActive -> CreamWhite
                            isCoolingDown -> MutedLavender
                            else -> meta.accent
                        }
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.fillMaxHeight(0f))
            }
        }
    }
}
