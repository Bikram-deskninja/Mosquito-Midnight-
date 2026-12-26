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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DawnSkyBottom
import com.example.ui.theme.DawnSkyTop
import com.example.ui.theme.FakeOutPurple
import com.example.ui.theme.GoldenVip
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightSkyTop
import com.example.ui.theme.PerfectMint
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun StoryCutsceneOverlay(
    onSkip: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val infinite = rememberInfiniteTransition(label = "story_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "story_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "story_pulse"
    )

    val classroomBg = ImageBitmap.imageResource(R.drawable.img_classroom_bg)
    val bedroomBg = ImageBitmap.imageResource(R.drawable.img_bedroom_sleeping)
    val teacherBmp = ImageBitmap.imageResource(R.drawable.teacher_portrait)
    val studentBmp = ImageBitmap.imageResource(R.drawable.student_portrait)
    val mosquitoBmp = ImageBitmap.imageResource(R.drawable.img_mosquito_cutout)

    val isLast = pagerState.currentPage == 3

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightDeep.copy(alpha = 0.90f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MidnightSurface,
            border = BorderStroke(3.dp, GoldenVip.copy(alpha = 0.72f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 440.dp)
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
                            text = "CHAPTER ${pagerState.currentPage + 1} / 4",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldenVip,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("story_skip_button")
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
                        .height(356.dp)
                ) { page ->
                    val (titleRes, bodyRes, accent) = when (page) {
                        0 -> Triple(R.string.story_1_title, R.string.story_1_body, AlarmRed)
                        1 -> Triple(R.string.story_2_title, R.string.story_2_body, GoldenVip)
                        2 -> Triple(R.string.story_3_title, R.string.story_3_body, FakeOutPurple)
                        else -> Triple(R.string.story_4_title, R.string.story_4_body, PerfectMint)
                    }
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MidnightDeep,
                            border = BorderStroke(2.5.dp, accent.copy(alpha = 0.72f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(208.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                when (page) {
                                    0 -> drawStrictTeacherPhotoScene(classroomBg, teacherBmp, studentBmp, phase, pulse)
                                    1 -> drawMagicRescuePhotoScene(studentBmp, phase, pulse)
                                    2 -> drawMidnightSpellPhotoScene(studentBmp, mosquitoBmp, phase, pulse)
                                    else -> drawRevengeFlightPhotoScene(bedroomBg, mosquitoBmp, phase, pulse)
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    repeat(4) { idx ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .size(if (active) 11.dp else 8.dp)
                                .background(
                                    color = if (active) GoldenVip else MidnightOutline,
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (isLast) onComplete()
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
                        .testTag(if (isLast) "story_done_button" else "story_next_button")
                ) {
                    Text(
                        text = stringResource(if (isLast) R.string.how_to_play_button else R.string.next_label),
                        style = TextStyle(
                            fontFamily = BangersFontFamily,
                            fontSize = 26.sp,
                            letterSpacing = 1.8.sp
                        )
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Icon(
                        imageVector = if (isLast) Icons.Rounded.AutoAwesome else Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawBgCover(bmp: ImageBitmap) {
    val srcRatio = bmp.width.toFloat() / bmp.height.toFloat()
    val dstRatio = size.width / size.height
    val srcW: Int; val srcH: Int; val srcX: Int; val srcY: Int
    if (srcRatio > dstRatio) {
        srcH = bmp.height; srcW = (bmp.height * dstRatio).roundToInt().coerceAtMost(bmp.width)
        srcX = (bmp.width - srcW) / 2; srcY = 0
    } else {
        srcW = bmp.width; srcH = (bmp.width / dstRatio).roundToInt().coerceAtMost(bmp.height)
        srcX = 0; srcY = (bmp.height - srcH) / 2
    }
    drawImage(bmp, IntOffset(srcX, srcY), IntSize(srcW, srcH), IntOffset.Zero, IntSize(size.width.roundToInt(), size.height.roundToInt()))
}

private fun DrawScope.drawFitPortrait(bmp: ImageBitmap, cx: Float, bottomY: Float, targetH: Float) {
    val targetW = targetH * (bmp.width.toFloat() / bmp.height.toFloat())
    drawImage(
        bmp,
        IntOffset.Zero,
        IntSize(bmp.width, bmp.height),
        IntOffset((cx - targetW / 2f).roundToInt(), (bottomY - targetH).roundToInt()),
        IntSize(targetW.roundToInt(), targetH.roundToInt())
    )
}

private fun DrawScope.drawStrictTeacherPhotoScene(
    classroomBg: ImageBitmap, teacherBmp: ImageBitmap, studentBmp: ImageBitmap, phase: Float, pulse: Float
) {
    val w = size.width; val h = size.height
    drawBgCover(classroomBg)
    // Dramatic moody red classroom vignette
    drawRect(Brush.radialGradient(listOf(Color.Transparent, Color(0xFF3A0710).copy(0.68f)), Offset(w * 0.5f, h * 0.45f), w * 0.78f))
    // Real Teacher towering sternly in center
    val bounce = sin(phase * 2 * PI).toFloat() * 4f
    drawFitPortrait(teacherBmp, w * 0.54f, h + 10f + bounce, h * 0.90f)
    // Red anger vein popping
    val vx = w * 0.65f; val vy = h * 0.25f; val s = 9f + pulse * 4f
    drawLine(AlarmRed, Offset(vx - s, vy), Offset(vx + s, vy), 4.5f, StrokeCap.Round)
    drawLine(AlarmRed, Offset(vx, vy - s), Offset(vx, vy + s), 4.5f, StrokeCap.Round)
    // Real Student peeking small in bottom-left corner
    drawFitPortrait(studentBmp, w * 0.19f, h + 6f, h * 0.50f)
}

private fun DrawScope.drawMagicRescuePhotoScene(studentBmp: ImageBitmap, phase: Float, pulse: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(DawnSkyTop, DawnSkyBottom)))
    drawRect(Color(0xFF231D30), Offset(0f, h * 0.80f), Size(w, h * 0.20f))
    // Dramatic falling iron beam on left
    val drop = (phase * 1.15f).coerceIn(0f, 1f)
    val beamY = h * (0.04f + drop * 0.62f)
    drawLine(Color.Black.copy(0.6f), Offset(w * 0.26f, 0f), Offset(w * 0.26f, beamY), 3.5f)
    rotate(degrees = 14f + drop * 16f, pivot = Offset(w * 0.30f, beamY)) {
        drawRect(Color(0xFF56627D), Offset(w * 0.10f, beamY - 14f), Size(w * 0.42f, 28f))
        drawRect(InkBlack, Offset(w * 0.10f, beamY - 14f), Size(w * 0.42f, 28f), style = Stroke(3.5f))
    }
    // Glowing golden hero aura behind real student portrait!
    drawCircle(
        Brush.radialGradient(listOf(GoldenVip.copy(0.55f + pulse * 0.25f), Color.Transparent), Offset(w * 0.66f, h * 0.56f), h * 0.52f),
        h * 0.52f,
        Offset(w * 0.66f, h * 0.56f)
    )
    drawFitPortrait(studentBmp, w * 0.66f, h + 8f, h * 0.78f)
    // Sparkle bursts
    for (k in 0..5) {
        val a = (k * 60f + phase * 140f) * PI / 180.0
        val sx = w * 0.48f; val sy = h * 0.46f
        drawLine(
            GoldenVip,
            Offset(sx + cos(a).toFloat() * 8f, sy + sin(a).toFloat() * 8f),
            Offset(sx + cos(a).toFloat() * (18f + pulse * 8f), sy + sin(a).toFloat() * (18f + pulse * 8f)),
            3.5f, StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMidnightSpellPhotoScene(
    studentBmp: ImageBitmap, mosquitoBmp: ImageBitmap, phase: Float, pulse: Float
) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(NightSkyTop, Color(0xFF28185C))))
    // Magical swirling energy rings
    val cx = w * 0.5f; val cy = h * 0.50f
    for (r in 1..4) {
        drawCircle(
            if (r % 2 == 0) FakeOutPurple.copy(0.28f) else PerfectMint.copy(0.24f),
            radius = r * 30f + pulse * 10f,
            center = Offset(cx, cy),
            style = Stroke(3f)
        )
    }
    // Left: real Student portrait
    drawFitPortrait(studentBmp, w * 0.25f, h + 8f, h * 0.72f)
    // Glowing golden arrow beam morphing Student -> Mosquito Boy!
    drawLine(
        Brush.horizontalGradient(listOf(FakeOutPurple, GoldenVip, PerfectMint)),
        Offset(w * 0.40f, cy),
        Offset(w * 0.56f, cy),
        8f + pulse * 3f,
        StrokeCap.Round
    )
    // Right: ultra-realistic macro Mosquito Boy hovering!
    val mw = w * 0.40f
    val mh = mw * (mosquitoBmp.height.toFloat() / mosquitoBmp.width.toFloat())
    val bob = sin(phase * 4 * PI).toFloat() * 9f
    drawCircle(
        Brush.radialGradient(listOf(GoldenVip.copy(0.45f), Color.Transparent), Offset(w * 0.74f, cy + bob), mw * 0.62f),
        mw * 0.62f,
        Offset(w * 0.74f, cy + bob)
    )
    drawImage(
        mosquitoBmp,
        IntOffset.Zero,
        IntSize(mosquitoBmp.width, mosquitoBmp.height),
        IntOffset((w * 0.74f - mw / 2f).roundToInt(), (cy + bob - mh / 2f).roundToInt()),
        IntSize(mw.roundToInt(), mh.roundToInt())
    )
}

private fun DrawScope.drawRevengeFlightPhotoScene(
    bedroomBg: ImageBitmap, mosquitoBmp: ImageBitmap, phase: Float, pulse: Float
) {
    val w = size.width; val h = size.height
    drawBgCover(bedroomBg)
    drawRect(Color(0xFF060818).copy(alpha = 0.25f))
    // Curved golden flight trail into the night bedroom
    val mx = w * (0.20f + phase * 0.58f)
    val my = h * 0.48f - sin(phase * PI).toFloat() * h * 0.20f
    for (t in 0..8) {
        val u = t / 8f
        if (u < phase) {
            drawCircle(
                PerfectMint.copy(alpha = 0.55f),
                3.5f,
                Offset(w * (0.20f + u * 0.58f), h * 0.48f - sin(u * PI).toFloat() * h * 0.20f)
            )
        }
    }
    val mw = w * 0.34f
    val mh = mw * (mosquitoBmp.height.toFloat() / mosquitoBmp.width.toFloat())
    drawImage(
        mosquitoBmp,
        IntOffset.Zero,
        IntSize(mosquitoBmp.width, mosquitoBmp.height),
        IntOffset((mx - mw / 2f).roundToInt(), (my - mh / 2f).roundToInt()),
        IntSize(mw.roundToInt(), mh.roundToInt())
    )
    // Tiny glowing moon target badge
    drawRoundRect(
        GoldenVip.copy(alpha = 0.45f + pulse * 0.35f),
        Offset(w * 0.74f, h * 0.14f),
        Size(w * 0.20f, 30f),
        CornerRadius(15f, 15f),
        style = Stroke(2.5f)
    )
}
