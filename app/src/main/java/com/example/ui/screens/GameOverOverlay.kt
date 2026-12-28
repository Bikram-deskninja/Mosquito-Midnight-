package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.ClockMonoFontFamily
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.GoldenVip
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.PerfectMint

@Composable
fun GameOverOverlay(
    state: GameUiState,
    onRetryClick: () -> Unit,
    onRetryFromNight1Click: () -> Unit,
    onWatchAdClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val cardScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.86f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "gameover_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MidnightDeep.copy(alpha = 0.60f), Color.Transparent, MidnightDeep.copy(alpha = 0.90f))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(
                    if (state.lostByDawnTimeout) R.string.game_over_dawn else R.string.game_over_wings
                ),
                style = TextStyle(
                    fontFamily = BangersFontFamily,
                    fontSize = 52.sp,
                    letterSpacing = 2.5.sp,
                    color = AlarmRed,
                    shadow = Shadow(InkBlack, Offset(4f, 6f), 2f)
                ),
                textAlign = TextAlign.Center
            )

            AnimatedVisibility(visible = state.isNewBest && state.gameMode == GameMode.ENDLESS, enter = fadeIn()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldenVip,
                    border = BorderStroke(2.5.dp, InkBlack),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = InkBlack, modifier = Modifier.size(18.dp))
                        Text(
                            text = stringResource(R.string.new_best_badge),
                            style = TextStyle(fontFamily = BangersFontFamily, fontSize = 20.sp, letterSpacing = 1.4.sp, color = InkBlack)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 18.dp, vertical = 18.dp)
                .scale(cardScale),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MidnightSurface.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, MidnightOutline),
                shadowElevation = 14.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "\"${stringResource(state.gameOverQuoteRes)}\"",
                        style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                        color = CreamWhite,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile(stringResource(R.string.score_label), state.score.toString(), PerfectMint, Modifier.weight(1f))
                        StatTile(
                            label = stringResource(if (state.gameMode == GameMode.ENDLESS) R.string.best_label else R.string.annoyance_label),
                            value = if (state.gameMode == GameMode.ENDLESS) state.bestScore.toString() else "${state.annoyancePct.toInt()}%",
                            valueColor = GoldenVip,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = stringResource(R.string.streak_label),
                            value = (if (state.gameMode == GameMode.ENDLESS) state.endlessBestSelfSlapStreak else state.selfSlapsThisRun).toString(),
                            valueColor = AlarmRed,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Optional bold Rewarded Ad button ONCE per failure (saves current Night without resetting!)
                    if (state.canShowContinueAd) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onWatchAdClick,
                            enabled = !state.isAdShowing,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldenVip,
                                contentColor = InkBlack,
                                disabledContainerColor = GoldenVip.copy(alpha = 0.5f),
                                disabledContentColor = InkBlack
                            ),
                            border = BorderStroke(2.5.dp, InkBlack),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("watch_ad_button")
                        ) {
                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = when {
                                    state.isAdShowing -> stringResource(R.string.ad_loading)
                                    state.gameMode == GameMode.CAMPAIGN_NIGHT -> stringResource(R.string.watch_ad_save_night_format, state.currentNightNumber)
                                    else -> stringResource(R.string.watch_ad_keep_streak)
                                },
                                style = TextStyle(fontFamily = BangersFontFamily, fontSize = 21.sp, letterSpacing = 1.2.sp),
                                maxLines = 1
                            )
                        }
                    }

                    state.adStatusMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GoldenVip.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("ad_status_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MidnightSurfaceHigh,
                            border = BorderStroke(2.dp, MidnightOutline)
                        ) {
                            IconButton(
                                onClick = onHomeClick,
                                modifier = Modifier.size(56.dp).testTag("home_button")
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = stringResource(R.string.cd_home), tint = CreamWhite, modifier = Modifier.size(26.dp))
                            }
                        }

                        val isCampaign = state.gameMode == GameMode.CAMPAIGN_NIGHT
                        Button(
                            onClick = if (isCampaign) onRetryFromNight1Click else onRetryClick,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PerfectMint,
                                contentColor = InkBlack
                            ),
                            border = BorderStroke(3.dp, InkBlack),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp, pressedElevation = 1.dp),
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(62.dp)
                                .testTag("retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = stringResource(if (isCampaign) R.string.retry_from_night_1 else R.string.retry_button),
                                style = TextStyle(fontFamily = BangersFontFamily, fontSize = if (isCampaign) 24.sp else 32.sp, letterSpacing = 1.5.sp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MidnightSurfaceHigh,
        border = BorderStroke(1.dp, MidnightOutline.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 24.sp, color = valueColor))
        }
    }
}
