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
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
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
import com.example.game.GameUiState
import com.example.game.breakdownQuoteResForNight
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
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun NightVictoryOverlay(
    state: GameUiState,
    onNextNightClick: () -> Unit,
    onReplayClick: () -> Unit,
    onNightsListClick: () -> Unit,
    onSkipBreakdownClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val awakeBmp = ImageBitmap.imageResource(R.drawable.img_bedroom_awake)
    val night = state.currentNightNumber.coerceIn(1, 9)
    val quote = stringResource(breakdownQuoteResForNight(night))
    val infinite = rememberInfiniteTransition(label = "breakdown_anim")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "breakdown_phase"
    )
    val cardScale by animateFloatAsState(
        targetValue = if (state.showVictoryCard) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "victory_card_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightDeep)
            .clickable(
                enabled = !state.showVictoryCard,
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onSkipBreakdownClick
            )
    ) {
        // Zoomed-in "Teacher Breakdown" photo canvas with escalating dark circles, handprints, messy hair & tears!
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shakePxX = state.screenShakeX * w * 0.8f
            val shakePxY = state.screenShakeY * h * 0.8f

            translate(left = shakePxX, top = shakePxY) {
                drawZoomedBreakdownTeacher(
                    bmp = awakeBmp,
                    night = night,
                    phase = animPhase,
                    isSobbing = !state.showVictoryCard,
                    w = w,
                    h = h
                )
            }

            // Dramatic top & bottom vignettes for readable speech bubble + victory stars
            drawRect(
                Brush.verticalGradient(
                    listOf(MidnightDeep.copy(alpha = 0.72f), Color.Transparent, MidnightDeep.copy(alpha = 0.90f))
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Breakdown Label + SKIP button (during the 2s cutscene)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AlarmRed,
                        border = BorderStroke(2.dp, InkBlack)
                    ) {
                        Text(
                            text = stringResource(R.string.breakdown_label, night),
                            style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 11.sp, color = CreamWhite),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    if (!state.showVictoryCard) {
                        TextButton(
                            onClick = onSkipBreakdownClick,
                            modifier = Modifier.testTag("breakdown_skip_button")
                        ) {
                            Text(
                                text = stringResource(R.string.skip_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = CreamWhite
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Comic Shout Speech Bubble with exact breakdown quote!
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CreamWhite,
                    border = BorderStroke(3.dp, InkBlack),
                    shadowElevation = 10.dp,
                    modifier = Modifier.widthIn(max = 380.dp)
                ) {
                    Text(
                        text = "\"$quote\"",
                        style = TextStyle(
                            fontFamily = BangersFontFamily,
                            fontSize = 29.sp,
                            letterSpacing = 1.4.sp,
                            color = InkBlack,
                            lineHeight = 32.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }

                AnimatedVisibility(visible = state.showVictoryCard, enter = fadeIn()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (state.isHalfwayVictory) R.string.halfway_victory_title else R.string.victory_title
                            ),
                            style = TextStyle(
                                fontFamily = BangersFontFamily,
                                fontSize = 40.sp,
                                letterSpacing = 2.sp,
                                color = if (state.isHalfwayVictory) GoldenVip else PerfectMint,
                                shadow = Shadow(InkBlack, Offset(4f, 5f), 2f)
                            ),
                            textAlign = TextAlign.Center
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (s in 1..3) {
                                val earned = s <= state.lastVictoryStars
                                Icon(
                                    imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = null,
                                    tint = if (earned) GoldenVip else MutedLavender.copy(alpha = 0.5f),
                                    modifier = Modifier.size(if (s == 2) 48.dp else 40.dp)
                                )
                            }
                        }

                        if (state.unlockedEndlessJustNow) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldenVip,
                                border = BorderStroke(2.dp, InkBlack)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.AllInclusive, contentDescription = null, tint = InkBlack, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.endless_unlocked_badge),
                                        style = TextStyle(fontFamily = BangersFontFamily, fontSize = 18.sp, letterSpacing = 1.2.sp, color = InkBlack)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Victory Stats + NEXT NIGHT button (slides up smoothly after 2s breakdown or SKIP!)
            AnimatedVisibility(
                visible = state.showVictoryCard,
                enter = slideInVertically { it / 2 } + fadeIn()
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MidnightSurface.copy(alpha = 0.94f),
                    border = BorderStroke(2.5.dp, MidnightOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                        .scale(cardScale)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MiniVictoryStat(stringResource(R.string.score_label), state.score.toString(), PerfectMint, Modifier.weight(1f))
                            MiniVictoryStat(stringResource(R.string.streak_label), state.selfSlapsThisRun.toString(), GoldenVip, Modifier.weight(1f))
                            MiniVictoryStat("WINGS", "${state.hearts}/${state.maxHearts}", CreamWhite, Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(2.dp, MidnightOutline)
                            ) {
                                IconButton(
                                    onClick = onNightsListClick,
                                    modifier = Modifier.size(54.dp).testTag("victory_nights_button")
                                ) {
                                    Icon(Icons.Rounded.GridView, contentDescription = stringResource(R.string.nights_button), tint = CreamWhite)
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(2.dp, MidnightOutline)
                            ) {
                                IconButton(
                                    onClick = onReplayClick,
                                    modifier = Modifier.size(54.dp).testTag("victory_replay_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.retry_button), tint = CreamWhite)
                                }
                            }
                            Button(
                                onClick = onNextNightClick,
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PerfectMint, contentColor = InkBlack),
                                border = BorderStroke(3.dp, InkBlack),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .testTag("next_night_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.next_night_button),
                                    style = TextStyle(fontFamily = BangersFontFamily, fontSize = 26.sp, letterSpacing = 1.6.sp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawZoomedBreakdownTeacher(
    bmp: ImageBitmap,
    night: Int,
    phase: Float,
    isSobbing: Boolean,
    w: Float,
    h: Float
) {
    // Tight dramatic crop around teacher's face at (0.50, 0.548) in img_bedroom_awake.jpg
    val cropW = (bmp.width * 0.48f).roundToInt()
    val cropH = (bmp.height * 0.42f).roundToInt()
    val srcX = ((bmp.width * 0.50f) - cropW / 2f).roundToInt().coerceIn(0, bmp.width - cropW)
    val srcY = ((bmp.height * 0.52f) - cropH / 2f).roundToInt().coerceIn(0, bmp.height - cropH)

    // Maintain cover scaling onto screen
    val srcRatio = cropW.toFloat() / cropH.toFloat()
    val dstRatio = w / h
    val adjW: Int; val adjH: Int; val adjX: Int; val adjY: Int
    if (srcRatio > dstRatio) {
        adjH = cropH
        adjW = (cropH * dstRatio).roundToInt().coerceAtMost(cropW)
        adjX = srcX + (cropW - adjW) / 2
        adjY = srcY
    } else {
        adjW = cropW
        adjH = (cropW / dstRatio).roundToInt().coerceAtMost(cropH)
        adjX = srcX
        adjY = srcY + (cropH - adjH) / 2
    }

    drawImage(
        image = bmp,
        srcOffset = IntOffset(adjX, adjY),
        srcSize = IntSize(adjW, adjH),
        dstOffset = IntOffset.Zero,
        dstSize = IntSize(w.roundToInt(), h.roundToInt())
    )

    // Night-specific mood tint overlays
    when (night) {
        3 -> drawRect(Brush.radialGradient(listOf(GoldenVip.copy(0.32f), Color.Transparent), Offset(w * 0.85f, h * 0.25f), w * 0.9f))
        4 -> drawRect(Color(0xFF43E885).copy(alpha = 0.16f))
        7 -> {
            val flash = if (phase > 0.86f) 0.55f else 0.08f
            drawRect(Color(0xFFD0F0FF).copy(alpha = flash))
        }
        8 -> drawRect(Color(0xFF47CFFF).copy(alpha = 0.18f))
        9 -> drawRect(Color(0xFF1D3557).copy(alpha = 0.30f))
    }

    // Approximate zoomed eye & cheek landmarks inside the tight crop
    val leftEye = Offset(w * 0.37f, h * 0.48f)
    val rightEye = Offset(w * 0.63f, h * 0.48f)
    val headTopY = h * 0.28f

    // 1. Progressively BIGGER dark eye circles each Night!
    val circleAlpha = (0.30f + night * 0.065f).coerceAtMost(0.86f)
    val circleR = w * (0.065f + night * 0.008f)
    listOf(leftEye, rightEye).forEach { eye ->
        drawOval(
            color = Color(0xFF2B1C36).copy(alpha = circleAlpha),
            topLeft = Offset(eye.x - circleR, eye.y + circleR * 0.08f),
            size = Size(circleR * 2f, circleR * 0.92f)
        )
    }

    // 2. Progressively MORE red handprints across cheeks/forehead!
    val printCount = (night.coerceAtLeast(1) + 1) / 2 // 1..5
    val printSpots = listOf(
        Offset(w * 0.72f, h * 0.57f),
        Offset(w * 0.28f, h * 0.56f),
        Offset(w * 0.50f, h * 0.36f),
        Offset(w * 0.67f, h * 0.41f),
        Offset(w * 0.34f, h * 0.41f)
    )
    for (i in 0 until printCount.coerceAtMost(printSpots.size)) {
        val sp = printSpots[i]
        val c = AlarmRed.copy(alpha = 0.56f + if (night == 2 && i == 0) sin(phase * 2 * PI).toFloat() * 0.2f else 0f)
        drawOval(c, Offset(sp.x - 24f, sp.y - 20f), Size(48f, 40f))
        listOf(-18f, -6f, 6f, 18f).forEach { fx ->
            drawLine(c, Offset(sp.x + fx, sp.y - 10f), Offset(sp.x + fx * 1.15f, sp.y - 40f), 10f, StrokeCap.Round)
        }
    }

    // 3. Wild messy hair spikes growing crazier each Night (and smoking on Night 8!)
    val spikeCount = 4 + night
    for (k in 0 until spikeCount) {
        val t = (k.toFloat() / (spikeCount - 1).coerceAtLeast(1)) - 0.5f
        val hx = w * (0.50f + t * 0.56f)
        val sway = sin(phase * 2 * PI + k).toFloat() * 14f
        val spikeH = 42f + night * 6f + (k % 2) * 20f
        val spike = Path().apply {
            moveTo(hx - 14f, headTopY + 30f)
            lineTo(hx + sway, headTopY - spikeH)
            lineTo(hx + 14f, headTopY + 30f)
            close()
        }
        drawPath(spike, InkBlack.copy(alpha = 0.88f))
    }

    // 4. Night 8 electric smoke plumes + blue sparks
    if (night == 8) {
        for (s in 0..5) {
            val sy = headTopY - 20f - ((phase * 180f + s * 36f) % 190f)
            val sx = w * (0.30f + s * 0.08f) + sin(phase * 2 * PI + s).toFloat() * 18f
            drawCircle(Color(0xFF424242).copy(alpha = 0.52f), 28f + s * 4f, Offset(sx, sy))
        }
        listOf(Offset(w * 0.25f, h * 0.34f), Offset(w * 0.76f, h * 0.36f)).forEachIndexed { idx, p ->
            val r = 24f + sin(phase * 4 * PI + idx).toFloat() * 10f
            drawLine(Color(0xFF47CFFF), Offset(p.x - r, p.y - r), Offset(p.x + r, p.y + r), 6f, StrokeCap.Round)
            drawLine(Color(0xFF47CFFF), Offset(p.x + r, p.y - r), Offset(p.x - r, p.y + r), 6f, StrokeCap.Round)
        }
    }

    // 5. Night 4 green smoke puffs
    if (night == 4) {
        for (s in 0..4) {
            val sy = h * 0.72f - ((phase * 260f + s * 55f) % 280f)
            val sx = w * (0.20f + s * 0.16f)
            drawCircle(Color(0xFF69F0AE).copy(alpha = 0.38f), 42f, Offset(sx, sy), style = Stroke(12f))
        }
    }

    // 6. Animated Tears! Huge dramatic waterfall tears on Night 5 & Night 9!
    val isWaterfall = night == 5 || night == 9
    listOf(leftEye, rightEye).forEachIndexed { idx, eye ->
        if (isWaterfall) {
            val streamW = 28f + sin(phase * 4 * PI + idx).toFloat() * 5f
            drawRoundRect(
                color = Color(0xFF6BD4FF).copy(alpha = 0.78f),
                topLeft = Offset(eye.x - streamW / 2f, eye.y + 8f),
                size = Size(streamW, h * 0.42f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = CreamWhite.copy(alpha = 0.65f),
                topLeft = Offset(eye.x - streamW * 0.18f, eye.y + 18f),
                size = Size(streamW * 0.25f, h * 0.36f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        } else {
            val dropOffset = ((phase + idx * 0.45f) % 1f) * 140f
            drawCircle(Color(0xFF6BD4FF).copy(alpha = 0.85f), 11f, Offset(eye.x + (if (idx == 0) -14f else 14f), eye.y + 18f + dropOffset))
        }
    }

    // 7. Comic white steam puffs blasting off ears during breakdown!
    if (isSobbing || night >= 3) {
        val puffSpread = phase * 90f
        listOf(-1f, 1f).forEach { side ->
            val bx = w * 0.50f + side * (w * 0.36f + puffSpread)
            val by = h * 0.46f - puffSpread * 0.45f
            drawCircle(CreamWhite.copy(alpha = (1f - phase) * 0.78f), 26f + phase * 18f, Offset(bx, by))
        }
    }

    // 8. Night 6 blanket hugged high over chin!
    if (night == 6) {
        drawRoundRect(
            color = Color(0xFF1F2B47),
            topLeft = Offset(-20f, h * 0.62f),
            size = Size(w + 40f, h * 0.42f),
            cornerRadius = CornerRadius(48f, 48f)
        )
        drawRoundRect(
            color = Color(0xFF394F7C),
            topLeft = Offset(-20f, h * 0.62f),
            size = Size(w + 40f, 34f),
            cornerRadius = CornerRadius(18f, 18f)
        )
    }

    // 9. Night 9 white pillow hugged tightly at corners!
    if (night == 9) {
        drawRoundRect(
            color = CreamWhite.copy(alpha = 0.88f),
            topLeft = Offset(-40f, h * 0.67f),
            size = Size(w * 0.44f, h * 0.28f),
            cornerRadius = CornerRadius(40f, 40f)
        )
        drawRoundRect(
            color = CreamWhite.copy(alpha = 0.88f),
            topLeft = Offset(w * 0.60f, h * 0.67f),
            size = Size(w * 0.44f, h * 0.28f),
            cornerRadius = CornerRadius(40f, 40f)
        )
    }

    // 10. Night 7 pouring rain streaks
    if (night == 7) {
        for (i in 0..18) {
            val rx = ((i * 89f) % w) - phase * 60f
            val ry = ((i * 130f + phase * h) % h)
            drawLine(Color(0xFFB3E5FC).copy(alpha = 0.45f), Offset(rx, ry), Offset(rx - 18f, ry + 52f), 3f)
        }
    }
}

@Composable
private fun MiniVictoryStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurfaceHigh,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
            Text(value, style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 22.sp, color = color))
        }
    }
}
