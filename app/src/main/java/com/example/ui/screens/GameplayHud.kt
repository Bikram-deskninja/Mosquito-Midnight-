package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.GameUiState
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

@Composable
fun GameplayHud(
    state: GameUiState,
    onToggleMute: () -> Unit,
    onPauseClick: () -> Unit,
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
                        val isDecaying = !state.isHolding && state.notHoldingDuration >= 0.6f && state.annoyancePct > 0f
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isDecaying) "${stringResource(R.string.annoyance_label)} ▼" else stringResource(R.string.annoyance_label),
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

            Spacer(modifier = Modifier.height(6.dp))

            // First-time twist tip pill (non-blocking)
            AnimatedVisibility(
                visible = state.tipBannerText != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier.align(Alignment.CenterHorizontally)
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

        // Bottom safe zone: live contextual hold/dodge pill
        val dangerActive = state.teacherState == TeacherState.WIND_UP || state.lampWarning || state.lampOn
        val hintColor = when {
            dangerActive -> AlarmRed
            state.isHolding -> GoldenVip
            else -> PerfectMint
        }
        val hintText = when {
            state.teacherState == TeacherState.WIND_UP -> "RELEASE NOW!"
            state.lampWarning -> "LAMP! RELEASE!"
            state.isHolding -> "BUZZING… HOLD FOR COMBO!"
            else -> stringResource(R.string.hold_hint)
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = MidnightDeep.copy(alpha = 0.80f),
            border = BorderStroke(1.5.dp, hintColor.copy(alpha = 0.82f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 22.dp, start = 20.dp, end = 20.dp)
        ) {
            Text(
                text = hintText,
                style = MaterialTheme.typography.labelLarge,
                color = hintColor,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
            )
        }
    }
}
