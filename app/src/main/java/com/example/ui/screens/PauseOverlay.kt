package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameUiState
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PerfectMint

@Composable
fun PauseOverlay(
    state: GameUiState,
    onResumeClick: () -> Unit,
    onRetryClick: () -> Unit,
    onHomeClick: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightDeep.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MidnightSurface,
            border = BorderStroke(3.dp, MidnightOutline),
            shadowElevation = 18.dp,
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.paused_title),
                    style = TextStyle(
                        fontFamily = BangersFontFamily,
                        fontSize = 42.sp,
                        letterSpacing = 2.sp,
                        color = CreamWhite
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onResumeClick,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PerfectMint,
                        contentColor = InkBlack
                    ),
                    border = BorderStroke(2.5.dp, InkBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("resume_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.resume_button),
                        style = TextStyle(
                            fontFamily = BangersFontFamily,
                            fontSize = 26.sp,
                            letterSpacing = 1.5.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onRetryClick,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(2.dp, MidnightOutline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_retry_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.retry_button),
                        style = TextStyle(
                            fontFamily = BangersFontFamily,
                            fontSize = 22.sp,
                            letterSpacing = 1.4.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleMute,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, MidnightOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (state.isMuted) AlarmRed else CreamWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_mute_button")
                    ) {
                        Icon(
                            imageVector = if (state.isMuted) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = stringResource(R.string.cd_mute_toggle),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = onToggleMusic,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, MidnightOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (state.isMusicEnabled && !state.isMuted) PerfectMint else AlarmRed
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_music_button")
                    ) {
                        Icon(
                            imageVector = if (state.isMusicEnabled && !state.isMuted) {
                                Icons.Rounded.MusicNote
                            } else {
                                Icons.Rounded.MusicOff
                            },
                            contentDescription = stringResource(R.string.cd_music_toggle),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = onHomeClick,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, MidnightOutline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = stringResource(R.string.cd_home),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
