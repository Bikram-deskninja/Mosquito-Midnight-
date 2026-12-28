package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameUiState
import com.example.game.MosquitoSkin
import com.example.ui.components.TeacherResignationTracker
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.GoldenVip
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.PerfectMint

@Composable
fun TitleScreen(
    state: GameUiState,
    onPlayClick: () -> Unit,
    onNightsClick: () -> Unit,
    onEndlessClick: () -> Unit,
    onStoryClick: () -> Unit,
    onTutorialClick: () -> Unit,
    onToggleMute: () -> Unit,
    onSelectSkin: (MosquitoSkin) -> Unit,
    onWatchShieldAdClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "title_pulse")
    val playScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "play_scale"
    )
    val titleTilt by infinite.animateFloat(
        initialValue = -2.2f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(tween(2100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "title_tilt"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top bar: BEST pill + Help (?) + Mute
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MidnightSurface.copy(alpha = 0.88f),
                border = BorderStroke(2.dp, GoldenVip.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldenVip, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.best_score_format, state.bestScore),
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldenVip
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = CircleShape,
                    color = MidnightSurface.copy(alpha = 0.86f),
                    border = BorderStroke(1.5.dp, GoldenVip.copy(alpha = 0.65f))
                ) {
                    IconButton(
                        onClick = onStoryClick,
                        modifier = Modifier.testTag("story_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = stringResource(R.string.cd_story),
                            tint = GoldenVip,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MidnightSurface.copy(alpha = 0.86f),
                    border = BorderStroke(1.5.dp, MidnightOutline)
                ) {
                    IconButton(
                        onClick = onTutorialClick,
                        modifier = Modifier.testTag("tutorial_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = stringResource(R.string.cd_tutorial),
                            tint = PerfectMint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MidnightSurface.copy(alpha = 0.86f),
                    border = BorderStroke(1.5.dp, MidnightOutline)
                ) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("mute_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (state.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_mute_toggle),
                            tint = if (state.isMuted) AlarmRed else CreamWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // Upper comic stacked title
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp, start = 20.dp, end = 20.dp)
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.rotate(titleTilt),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.title_mosquito),
                    style = TextStyle(
                        fontFamily = BangersFontFamily,
                        fontSize = 62.sp,
                        letterSpacing = 3.sp,
                        color = GoldenVip,
                        shadow = Shadow(InkBlack, Offset(5f, 7f), 2f)
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.title_midnight),
                    style = TextStyle(
                        fontFamily = BangersFontFamily,
                        fontSize = 54.sp,
                        letterSpacing = 3.5.sp,
                        color = PerfectMint,
                        shadow = Shadow(InkBlack, Offset(5f, 7f), 2f)
                    ),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = MidnightDeep.copy(alpha = 0.78f),
                border = BorderStroke(1.5.dp, GoldenVip.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.student_portrait),
                        contentDescription = stringResource(R.string.story_2_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MidnightSurface)
                    )
                    Text(
                        text = stringResource(R.string.resignation_hook),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CreamWhite.copy(alpha = 0.96f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            }
            if (state.totalTeachersQuit > 0 || state.currentSeason > 1) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MidnightSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.5.dp, PerfectMint.copy(alpha = 0.8f)),
                        modifier = Modifier.testTag("title_season_badge")
                    ) {
                        Text(
                            text = stringResource(R.string.season_badge_format, state.currentSeason),
                            style = TextStyle(fontFamily = BangersFontFamily, fontSize = 16.sp, letterSpacing = 1.2.sp, color = PerfectMint),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AlarmRed.copy(alpha = 0.86f),
                        border = BorderStroke(1.5.dp, InkBlack),
                        modifier = Modifier.testTag("title_teachers_quit_badge")
                    ) {
                        Text(
                            text = stringResource(R.string.teachers_quit_format, state.totalTeachersQuit),
                            style = TextStyle(fontFamily = BangersFontFamily, fontSize = 16.sp, letterSpacing = 1.1.sp, color = CreamWhite),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            SkinSelectorBar(
                state = state,
                onSelectSkin = onSelectSkin,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            )
        }

        // Bottom controls: PLAY (highest unlocked Night) + NIGHTS + ENDLESS
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, MidnightDeep.copy(alpha = 0.75f))))
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TeacherResignationTracker(
                currentNight = state.campaignRunNight,
                completedCount = if (state.isGoldenKingUnlocked) 10 else (state.campaignRunNight - 1).coerceIn(0, 9),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(bottom = 10.dp)
            )
            Button(
                onClick = onPlayClick,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PerfectMint, contentColor = InkBlack),
                border = BorderStroke(3.dp, InkBlack),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 10.dp, pressedElevation = 2.dp),
                contentPadding = PaddingValues(horizontal = 36.dp, vertical = 12.dp),
                modifier = Modifier
                    .scale(playScale)
                    .fillMaxWidth(0.84f)
                    .height(64.dp)
                    .shadow(22.dp, RoundedCornerShape(28.dp), ambientColor = PerfectMint, spotColor = PerfectMint)
                    .testTag("play_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(34.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.night_label_format, state.campaignRunNight) + " · " + stringResource(R.string.play_button),
                    style = TextStyle(fontFamily = BangersFontFamily, fontSize = 30.sp, letterSpacing = 2.sp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(0.88f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onNightsClick,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.dp, GoldenVip.copy(alpha = 0.75f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MidnightSurface.copy(alpha = 0.85f),
                        contentColor = GoldenVip
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("nights_button")
                ) {
                    Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.nights_button),
                        style = TextStyle(fontFamily = BangersFontFamily, fontSize = 22.sp, letterSpacing = 1.4.sp)
                    )
                }

                OutlinedButton(
                    onClick = onEndlessClick,
                    enabled = state.isEndlessUnlocked,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        2.dp,
                        if (state.isEndlessUnlocked) PerfectMint else MidnightOutline.copy(alpha = 0.55f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MidnightSurface.copy(alpha = 0.85f),
                        contentColor = PerfectMint,
                        disabledContentColor = MutedLavender.copy(alpha = 0.65f),
                        disabledContainerColor = MidnightSurface.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("endless_button")
                ) {
                    Icon(
                        imageVector = if (state.isEndlessUnlocked) Icons.Rounded.AllInclusive else Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(5.dp))
                    Text(
                        text = stringResource(R.string.endless_button),
                        style = TextStyle(fontFamily = BangersFontFamily, fontSize = 22.sp, letterSpacing = 1.2.sp)
                    )
                }
            }

            if (!state.isEndlessUnlocked) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.endless_locked),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedLavender.copy(alpha = 0.82f)
                )
            }

            if (state.hasShieldBoost) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF103B4D).copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, Color(0xFF47CFFF)),
                    modifier = Modifier.testTag("title_shield_ready_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = stringResource(R.string.cd_shield_active), tint = Color(0xFF47CFFF), modifier = Modifier.size(16.dp))
                        Text(
                            text = stringResource(R.string.shield_boost_ready),
                            style = MaterialTheme.typography.labelMedium,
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
                    border = BorderStroke(1.5.dp, GoldenVip.copy(alpha = 0.72f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MidnightSurface.copy(alpha = 0.86f),
                        contentColor = GoldenVip
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("title_shield_ad_button")
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (state.isAdShowing) stringResource(R.string.ad_loading) else stringResource(R.string.watch_ad_shield_boost),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            state.shieldAdStatusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldenVip.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SkinSelectorBar(
    state: GameUiState,
    onSelectSkin: (MosquitoSkin) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = listOf(
        Triple(MosquitoSkin.CLASSIC, R.string.skin_classic, true to ""),
        Triple(
            MosquitoSkin.NEON,
            R.string.skin_neon,
            state.isNeonSkinUnlocked to "${state.totalPowerUpsUsed.coerceAtMost(5)}/5"
        ),
        Triple(
            MosquitoSkin.PHANTOM,
            R.string.skin_phantom,
            state.isPhantomSkinUnlocked to "3x SLAP"
        ),
        Triple(
            MosquitoSkin.GOLDEN_KING,
            R.string.skin_golden_short,
            state.isGoldenKingUnlocked to "N10"
        )
    )

    Row(
        modifier = modifier.testTag("title_skin_selector"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        entries.forEach { (skin, labelRes, status) ->
            val (unlocked, reqShort) = status
            val selected = state.selectedSkin == skin
            val accent = when (skin) {
                MosquitoSkin.CLASSIC -> PerfectMint
                MosquitoSkin.NEON -> Color(0xFF00F5FF)
                MosquitoSkin.PHANTOM -> Color(0xFFB388FF)
                MosquitoSkin.GOLDEN_KING -> GoldenVip
            }
            val icon = when (skin) {
                MosquitoSkin.CLASSIC -> Icons.Rounded.BugReport
                MosquitoSkin.NEON -> Icons.Rounded.Bolt
                MosquitoSkin.PHANTOM -> Icons.Rounded.AutoAwesome
                MosquitoSkin.GOLDEN_KING -> Icons.Rounded.WorkspacePremium
            }

            Surface(
                onClick = { onSelectSkin(skin) },
                enabled = unlocked,
                shape = RoundedCornerShape(14.dp),
                color = when {
                    selected -> accent.copy(alpha = 0.28f)
                    unlocked -> MidnightSurface.copy(alpha = 0.86f)
                    else -> MidnightDeep.copy(alpha = 0.72f)
                },
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.2.dp,
                    color = when {
                        selected -> accent
                        unlocked -> accent.copy(alpha = 0.65f)
                        else -> MidnightOutline.copy(alpha = 0.5f)
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("skin_${skin.name.lowercase()}_button")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                !unlocked -> Icons.Rounded.Lock
                                selected -> Icons.Rounded.CheckCircle
                                else -> icon
                            },
                            contentDescription = stringResource(labelRes),
                            tint = if (unlocked) accent else MutedLavender.copy(alpha = 0.55f),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(labelRes),
                            style = TextStyle(
                                fontFamily = BangersFontFamily,
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp,
                                color = if (unlocked) (if (selected) CreamWhite else accent) else MutedLavender.copy(alpha = 0.6f)
                            ),
                            maxLines = 1
                        )
                    }
                    if (!unlocked && reqShort.isNotEmpty()) {
                        Text(
                            text = reqShort,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = MutedLavender.copy(alpha = 0.65f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
