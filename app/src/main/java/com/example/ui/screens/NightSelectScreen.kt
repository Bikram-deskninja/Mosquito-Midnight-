package com.example.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CampaignNights
import com.example.game.GameUiState
import com.example.game.NightConfig
import com.example.ui.components.HighStakesWarningPill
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
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.PerfectMint

@Composable
fun NightSelectScreen(
    state: GameUiState,
    onSelectNight: (Int) -> Unit,
    onSelectEndless: () -> Unit,
    onToggleGoldenKing: () -> Unit,
    onWatchShieldAdClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(MidnightDeep.copy(alpha = 0.92f), MidnightSurface.copy(alpha = 0.95f)))
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MidnightSurfaceHigh,
                    border = BorderStroke(1.5.dp, MidnightOutline)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("nights_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = CreamWhite
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.nights_screen_title),
                    style = TextStyle(
                        fontFamily = BangersFontFamily,
                        fontSize = 38.sp,
                        letterSpacing = 2.sp,
                        color = GoldenVip
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MidnightSurfaceHigh,
                    border = BorderStroke(1.5.dp, PerfectMint.copy(alpha = 0.72f))
                ) {
                    Text(
                        text = stringResource(R.string.season_badge_format, state.currentSeason),
                        style = TextStyle(fontFamily = BangersFontFamily, fontSize = 16.sp, letterSpacing = 1.2.sp, color = PerfectMint),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TeacherResignationTracker(
                currentNight = state.campaignRunNight,
                completedCount = if (state.totalTeachersQuit > 0 && state.campaignRunNight == 1) 0 else (state.campaignRunNight - 1).coerceIn(0, 9),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            HighStakesWarningPill(modifier = Modifier.align(Alignment.CenterHorizontally))
            if (state.hasShieldBoost) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF103B4D).copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, Color(0xFF47CFFF)),
                    modifier = Modifier.align(Alignment.CenterHorizontally).testTag("nights_shield_ready_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = stringResource(R.string.cd_shield_active), tint = Color(0xFF47CFFF), modifier = Modifier.size(16.dp))
                        Text(
                            text = stringResource(R.string.shield_boost_ready),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF47CFFF)
                        )
                    }
                }
            } else if (state.canShowShieldBoostAd) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onWatchShieldAdClick,
                    enabled = !state.isAdShowing,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, GoldenVip.copy(alpha = 0.75f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MidnightSurfaceHigh,
                        contentColor = GoldenVip
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .height(48.dp)
                        .testTag("nights_shield_ad_button")
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (state.isAdShowing) stringResource(R.string.ad_loading) else stringResource(R.string.watch_ad_shield_boost),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Full-width Endless Survival Mode card at top
                item(span = { GridItemSpan(2) }) {
                    EndlessCard(
                        unlocked = state.isEndlessUnlocked,
                        bestScore = state.bestScore,
                        bestStreak = state.endlessBestSelfSlapStreak,
                        onClick = onSelectEndless
                    )
                }

                if (state.isGoldenKingUnlocked) {
                    item(span = { GridItemSpan(2) }) {
                        Surface(
                            onClick = onToggleGoldenKing,
                            shape = RoundedCornerShape(18.dp),
                            color = if (state.useGoldenKingSkin) GoldenVip.copy(alpha = 0.22f) else MidnightSurfaceHigh,
                            border = BorderStroke(2.dp, GoldenVip),
                            modifier = Modifier.fillMaxWidth().testTag("nights_golden_king_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldenVip, modifier = Modifier.size(28.dp))
                                    Column {
                                        Text(
                                            text = stringResource(R.string.golden_king_name),
                                            style = TextStyle(fontFamily = BangersFontFamily, fontSize = 20.sp, letterSpacing = 1.2.sp, color = GoldenVip)
                                        )
                                        Text(
                                            text = stringResource(R.string.golden_king_perk),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CreamWhite.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (state.useGoldenKingSkin) GoldenVip else MidnightDeep,
                                    border = BorderStroke(1.5.dp, GoldenVip)
                                ) {
                                    Text(
                                        text = if (state.useGoldenKingSkin) "ON" else "OFF",
                                        style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 12.sp, color = if (state.useGoldenKingSkin) InkBlack else GoldenVip),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                items(CampaignNights.all, key = { it.number }) { night ->
                    // True campaign lock: strictly behind current active run (campaignRunNight)!
                    val unlocked = night.number <= state.campaignRunNight
                    val stars = state.nightStarsMap[night.number] ?: 0
                    NightCard(
                        night = night,
                        unlocked = unlocked,
                        stars = stars,
                        onClick = { if (unlocked) onSelectNight(night.number) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EndlessCard(
    unlocked: Boolean,
    bestScore: Int,
    bestStreak: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = { if (unlocked) onClick() },
        enabled = unlocked,
        shape = RoundedCornerShape(22.dp),
        color = if (unlocked) MidnightSurfaceHigh else MidnightSurface.copy(alpha = 0.65f),
        border = BorderStroke(2.dp, if (unlocked) PerfectMint else MidnightOutline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("endless_mode_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (unlocked) PerfectMint else MidnightOutline.copy(alpha = 0.35f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.AllInclusive else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (unlocked) InkBlack else MutedLavender,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = stringResource(R.string.endless_button),
                        style = TextStyle(
                            fontFamily = BangersFontFamily,
                            fontSize = 26.sp,
                            letterSpacing = 1.5.sp,
                            color = if (unlocked) PerfectMint else MutedLavender
                        )
                    )
                    Text(
                        text = if (unlocked) "All traps · Escalating revenge!" else stringResource(R.string.endless_locked),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLavender
                    )
                }
            }

            if (unlocked) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.best_score_format, bestScore),
                        style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 13.sp, color = GoldenVip)
                    )
                    Text(
                        text = stringResource(R.string.best_streak_format, bestStreak),
                        style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 12.sp, color = CreamWhite.copy(alpha = 0.85f))
                    )
                }
            }
        }
    }
}

@Composable
private fun NightCard(
    night: NightConfig,
    unlocked: Boolean,
    stars: Int,
    onClick: () -> Unit
) {
    val isBossNight = night.isHalfwayBoss || night.isFinalNight
    val accent = if (isBossNight) AlarmRed else if (unlocked) GoldenVip else MutedLavender
    Surface(
        onClick = onClick,
        enabled = unlocked,
        shape = RoundedCornerShape(20.dp),
        color = if (unlocked) MidnightSurfaceHigh else MidnightSurface.copy(alpha = 0.58f),
        border = BorderStroke(
            width = if (unlocked && isBossNight) 2.2.dp else 1.5.dp,
            color = if (unlocked) accent.copy(alpha = 0.72f) else MidnightOutline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("night_card_${night.number}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.night_label_format, night.number),
                    style = TextStyle(
                        fontFamily = BangersFontFamily,
                        fontSize = 22.sp,
                        letterSpacing = 1.2.sp,
                        color = if (unlocked) accent else MutedLavender
                    )
                )
                if (!unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MutedLavender.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = night.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (unlocked) CreamWhite else MutedLavender.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = night.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MutedLavender.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Earned 1-3 stars
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (s in 1..3) {
                    val earned = s <= stars
                    Icon(
                        imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = null,
                        tint = if (earned) GoldenVip else MutedLavender.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
