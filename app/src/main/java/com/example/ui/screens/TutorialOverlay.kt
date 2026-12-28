package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.GoldenVip
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.PerfectMint
import com.example.ui.theme.SkinBase
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun TutorialOverlay(
    onSkip: () -> Unit,
    onStartPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val infinite = rememberInfiniteTransition(label = "tutorial_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "tut_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tut_pulse"
    )

    val sleepingBed = ImageBitmap.imageResource(R.drawable.img_bedroom_sleeping)
    val awakeBed = ImageBitmap.imageResource(R.drawable.img_bedroom_awake)
    val mosquitoBmp = ImageBitmap.imageResource(R.drawable.img_mosquito_cutout)
    val isLast = pagerState.currentPage == 3

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightDeep.copy(alpha = 0.88f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MidnightSurface,
            border = BorderStroke(3.dp, PerfectMint.copy(alpha = 0.72f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MidnightSurfaceHigh,
                        border = BorderStroke(1.5.dp, MidnightOutline)
                    ) {
                        Text(
                            text = "HOW TO PLAY · ${pagerState.currentPage + 1}/4",
                            style = MaterialTheme.typography.labelLarge,
                            color = PerfectMint,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("tutorial_skip_button")
                    ) {
                        Text(
                            text = stringResource(R.string.skip_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedLavender
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(378.dp)
                ) { page ->
                    if (page == 3) {
                        PowerUpsTutorialPage(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("tutorial_powerups_page")
                        )
                    } else {
                        val (titleRes, bodyRes, accent) = when (page) {
                            0 -> Triple(R.string.tutorial_1_title, R.string.tutorial_1_body, PerfectMint)
                            1 -> Triple(R.string.tutorial_2_title, R.string.tutorial_2_body, AlarmRed)
                            else -> Triple(R.string.tutorial_3_title, R.string.tutorial_3_body, GoldenVip)
                        }
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MidnightDeep,
                                border = BorderStroke(2.5.dp, accent.copy(alpha = 0.72f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    when (page) {
                                        0 -> drawPhotoHoldDemo(sleepingBed, mosquitoBmp, phase, pulse)
                                        1 -> drawPhotoReleaseDemo(awakeBed, mosquitoBmp, phase, pulse)
                                        else -> drawPhotoSelfSlapDemo(awakeBed, mosquitoBmp, phase, pulse)
                                    }
                                }
                            }
                            Text(
                                text = stringResource(titleRes),
                                style = TextStyle(
                                    fontFamily = BangersFontFamily,
                                    fontSize = 30.sp,
                                    letterSpacing = 1.6.sp,
                                    color = accent
                                ),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(bodyRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CreamWhite.copy(alpha = 0.92f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    repeat(4) { idx ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .size(if (active) 11.dp else 8.dp)
                                .background(if (active) PerfectMint else MidnightOutline, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (isLast) onStartPlaying()
                        else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLast) PerfectMint else GoldenVip,
                        contentColor = InkBlack
                    ),
                    border = BorderStroke(2.5.dp, InkBlack),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag(if (isLast) "tutorial_play_button" else "tutorial_next_button")
                ) {
                    Text(
                        text = stringResource(if (isLast) R.string.got_it_play else R.string.next_label),
                        style = TextStyle(fontFamily = BangersFontFamily, fontSize = 26.sp, letterSpacing = 1.8.sp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Icon(
                        imageVector = if (isLast) Icons.Rounded.PlayArrow else Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

private data class TutorialPowerUpRowData(
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun PowerUpsTutorialPage(
    modifier: Modifier = Modifier
) {
    val rows = listOf(
        TutorialPowerUpRowData(R.string.powerup_swarm, R.string.tutorial_powerup_swarm_desc, Icons.Rounded.BugReport, Color(0xFFFF6E40)),
        TutorialPowerUpRowData(R.string.powerup_ghost, R.string.tutorial_powerup_ghost_desc, Icons.Rounded.VisibilityOff, Color(0xFF81D4FA)),
        TutorialPowerUpRowData(R.string.powerup_turbo, R.string.tutorial_powerup_turbo_desc, Icons.Rounded.Bolt, GoldenVip),
        TutorialPowerUpRowData(R.string.powerup_slow_mo, R.string.tutorial_powerup_slow_mo_desc, Icons.Rounded.SlowMotionVideo, Color(0xFF47CFFF)),
        TutorialPowerUpRowData(R.string.powerup_mega_buzz, R.string.tutorial_powerup_mega_buzz_desc, Icons.Rounded.GraphicEq, Color(0xFFFF4081))
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = stringResource(R.string.tutorial_4_title),
            style = TextStyle(
                fontFamily = BangersFontFamily,
                fontSize = 28.sp,
                letterSpacing = 1.6.sp,
                color = GoldenVip
            ),
            textAlign = TextAlign.Center
        )

        rows.forEach { row ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MidnightDeep,
                border = BorderStroke(1.5.dp, row.accent.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = row.accent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, row.accent),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = row.icon,
                                contentDescription = null,
                                tint = row.accent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(row.titleRes),
                            style = TextStyle(
                                fontFamily = BangersFontFamily,
                                fontSize = 16.sp,
                                letterSpacing = 0.8.sp,
                                color = row.accent
                            )
                        )
                        Text(
                            text = stringResource(row.descRes),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 15.sp
                            ),
                            color = CreamWhite.copy(alpha = 0.90f)
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MidnightSurfaceHigh,
            border = BorderStroke(1.5.dp, PerfectMint.copy(alpha = 0.68f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
        ) {
            Text(
                text = stringResource(R.string.tutorial_powerup_note),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = PerfectMint,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
            )
        }
    }
}

private fun DrawScope.drawPillowCrop(bedBmp: ImageBitmap) {
    // Tight HD crop focusing cleanly on the real teacher resting on the white pillow inside the bedroom!
    val srcX = (bedBmp.width * 0.14f).roundToInt()
    val srcY = (bedBmp.height * 0.42f).roundToInt()
    val srcW = (bedBmp.width * 0.72f).roundToInt()
    val srcH = (bedBmp.height * 0.28f).roundToInt()
    drawImage(
        bedBmp,
        IntOffset(srcX, srcY),
        IntSize(srcW, srcH),
        IntOffset.Zero,
        IntSize(size.width.roundToInt(), size.height.roundToInt())
    )
}

private fun DrawScope.drawDemoMosquito(bmp: ImageBitmap, cx: Float, cy: Float, targetW: Float) {
    val h = targetW * (bmp.height.toFloat() / bmp.width.toFloat())
    drawImage(bmp, IntOffset.Zero, IntSize(bmp.width, bmp.height), IntOffset((cx - targetW / 2f).roundToInt(), (cy - h / 2f).roundToInt()), IntSize(targetW.roundToInt(), h.roundToInt()))
}

private fun DrawScope.drawPhotoHoldDemo(sleepingBed: ImageBitmap, mosquitoBmp: ImageBitmap, phase: Float, pulse: Float) {
    drawPillowCrop(sleepingBed)
    val cx = size.width * 0.5f
    drawRoundRect(MidnightSurfaceHigh.copy(0.85f), Offset(size.width * 0.16f, 16f), Size(size.width * 0.68f, 14f), CornerRadius(7f, 7f))
    drawRoundRect(PerfectMint, Offset(size.width * 0.16f, 16f), Size(size.width * 0.68f * (0.22f + phase * 0.78f).coerceIn(0f, 1f), 14f), CornerRadius(7f, 7f))
    val my = size.height * (0.26f + 0.30f * (0.5f + 0.5f * sin(phase * 2 * PI).toFloat()))
    drawCircle(PerfectMint.copy(0.28f + pulse * 0.2f), 38f + pulse * 8f, Offset(cx, my))
    drawDemoMosquito(mosquitoBmp, cx, my, size.width * 0.24f)
}

private fun DrawScope.drawPhotoReleaseDemo(awakeBed: ImageBitmap, mosquitoBmp: ImageBitmap, phase: Float, pulse: Float) {
    drawPillowCrop(awakeBed)
    val cx = size.width * 0.5f
    drawRect(AlarmRed.copy(0.16f + pulse * 0.16f))
    val hx = cx + 100f - pulse * 24f
    drawCircle(SkinBase, 24f, Offset(hx, size.height * 0.60f))
    drawCircle(AlarmRed, 29f, Offset(hx, size.height * 0.60f), style = Stroke(4f))
    val upY = size.height * (0.60f - phase * 0.38f)
    drawLine(PerfectMint.copy(0.75f), Offset(cx, upY + 20f), Offset(cx, size.height * 0.68f), 4f, StrokeCap.Round)
    drawDemoMosquito(mosquitoBmp, cx, upY, size.width * 0.24f)
}

private fun DrawScope.drawPhotoSelfSlapDemo(awakeBed: ImageBitmap, mosquitoBmp: ImageBitmap, phase: Float, pulse: Float) {
    drawPillowCrop(awakeBed)
    val cx = size.width * 0.5f
    for (k in 0..7) {
        val a = (k * 45f + phase * 60f) * PI / 180.0
        drawLine(
            GoldenVip.copy(0.90f),
            Offset(cx + cos(a).toFloat() * 44f, size.height * 0.54f + sin(a).toFloat() * 44f),
            Offset(cx + cos(a).toFloat() * (64f + pulse * 14f), size.height * 0.54f + sin(a).toFloat() * (64f + pulse * 14f)),
            4.5f, StrokeCap.Round
        )
    }
    drawOval(Color(0xFFD91E36).copy(0.68f), Offset(cx + 4f, size.height * 0.52f), Size(28f, 24f))
    drawDemoMosquito(mosquitoBmp, cx, size.height * 0.22f - pulse * 4f, size.width * 0.22f)
}
