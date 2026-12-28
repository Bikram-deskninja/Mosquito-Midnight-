package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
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
import androidx.core.content.res.ResourcesCompat
import com.example.R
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
import com.example.ui.theme.PerfectMint
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ClassroomEndingOverlay(
    state: GameUiState,
    onStartNextSeasonClick: () -> Unit,
    onPlayEndlessClick: () -> Unit,
    onHomeClick: () -> Unit,
    onAdvanceBeatClick: () -> Unit,
    onSkipToNewspaperClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val beat = state.endingBeat.coerceIn(0, 3)

    if (beat >= 3) {
        BreakingNewsNewspaperScreen(
            state = state,
            onStartNextSeasonClick = onStartNextSeasonClick,
            onPlayGoldenKingEndlessClick = onPlayEndlessClick,
            onHomeClick = onHomeClick,
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val comicTypeface = remember(context) { ResourcesCompat.getFont(context, R.font.bangers) }
    val classroomBg = ImageBitmap.imageResource(R.drawable.img_classroom_bg)
    val teacherBmp = ImageBitmap.imageResource(R.drawable.teacher_portrait)
    val studentBmp = ImageBitmap.imageResource(R.drawable.student_portrait)

    val infinite = rememberInfiniteTransition(label = "ending_beats")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "ending_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ending_pulse"
    )

    val (beatTitleRes, beatBodyRes) = when (beat) {
        0 -> R.string.ending_beat_1_title to R.string.ending_beat_1_body
        1 -> R.string.ending_beat_2_title to R.string.ending_beat_2_body
        else -> R.string.ending_beat_3_title to R.string.ending_beat_3_body
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightDeep)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onAdvanceBeatClick
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawClassroomBg(classroomBg, w, h)

            when (beat) {
                0 -> drawBeat1StumbleIn(teacherBmp, phase, w, h)
                1 -> drawBeat2ResignationSlam(teacherBmp, comicTypeface, pulse, w, h)
                else -> drawBeat3SprintAndWink(teacherBmp, studentBmp, comicTypeface, phase, pulse, w, h)
            }

            // Soft vignette for crisp text
            drawRect(
                Brush.verticalGradient(
                    listOf(MidnightDeep.copy(alpha = 0.65f), Color.Transparent, MidnightDeep.copy(alpha = 0.85f))
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = InkBlack.copy(alpha = 0.86f),
                    border = BorderStroke(2.dp, GoldenVip)
                ) {
                    Text(
                        text = "FINALE · BEAT ${beat + 1}/3",
                        style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 12.sp, color = GoldenVip),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                TextButton(
                    onClick = onSkipToNewspaperClick,
                    modifier = Modifier.testTag("ending_skip_button")
                ) {
                    Text(stringResource(R.string.skip_label), color = CreamWhite, style = MaterialTheme.typography.labelLarge)
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MidnightSurface.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, GoldenVip),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(beatTitleRes),
                        style = TextStyle(
                            fontFamily = BangersFontFamily,
                            fontSize = 32.sp,
                            letterSpacing = 1.8.sp,
                            color = if (beat == 1) AlarmRed else PerfectMint
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(beatBodyRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CreamWhite.copy(alpha = 0.94f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (beat < 2) "Tap anywhere for next beat →" else "Tap for Breaking News →",
                        style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 11.sp, color = GoldenVip)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawClassroomBg(bmp: ImageBitmap, w: Float, h: Float) {
    val srcRatio = bmp.width.toFloat() / bmp.height.toFloat()
    val dstRatio = w / h
    val srcW: Int; val srcH: Int; val srcX: Int; val srcY: Int
    if (srcRatio > dstRatio) {
        srcH = bmp.height; srcW = (bmp.height * dstRatio).roundToInt().coerceAtMost(bmp.width)
        srcX = (bmp.width - srcW) / 2; srcY = 0
    } else {
        srcW = bmp.width; srcH = (bmp.width / dstRatio).roundToInt().coerceAtMost(bmp.height)
        srcX = 0; srcY = (bmp.height - srcH) / 2
    }
    drawImage(bmp, IntOffset(srcX, srcY), IntSize(srcW, srcH), IntOffset.Zero, IntSize(w.roundToInt(), h.roundToInt()))
}

private fun DrawScope.drawBeat1StumbleIn(teacherBmp: ImageBitmap, phase: Float, w: Float, h: Float) {
    // Exhausted teacher stumbles into class clutching a pillow!
    val wobble = sin(phase * 2 * PI).toFloat() * 14f
    val tx = w * (0.48f + sin(phase * 2 * PI).toFloat() * 0.04f)
    val ty = h * 0.56f + kotlin.math.abs(sin(phase * 2 * PI).toFloat()) * 14f
    val tw = w * 0.62f
    val th = tw * (teacherBmp.height.toFloat() / teacherBmp.width.toFloat())
    rotate(degrees = wobble * 0.45f, pivot = Offset(tx, ty)) {
        drawImage(
            teacherBmp, IntOffset.Zero, IntSize(teacherBmp.width, teacherBmp.height),
            IntOffset((tx - tw / 2f).roundToInt(), (ty - th / 2f).roundToInt()),
            IntSize(tw.roundToInt(), th.roundToInt()),
            colorFilter = ColorFilter.tint(Color(0xFFDFC7BC), BlendMode.Modulate)
        )
        // HUGE dark eye circles + red handprints on BOTH cheeks!
        val eyeY = ty - th * 0.045f
        listOf(tx - tw * 0.095f, tx + tw * 0.088f).forEach { ex ->
            drawOval(Color(0xFF281A33).copy(0.76f), Offset(ex - 26f, eyeY + 3f), Size(52f, 26f))
        }
        listOf(tx - tw * 0.14f, tx + tw * 0.14f).forEach { hx ->
            val hy = ty + th * 0.10f
            drawOval(AlarmRed.copy(0.66f), Offset(hx - 20f, hy - 16f), Size(40f, 34f))
            listOf(-14f, -5f, 5f, 14f).forEach { fx ->
                drawLine(AlarmRed.copy(0.66f), Offset(hx + fx, hy - 6f), Offset(hx + fx * 1.1f, hy - 34f), 8f, StrokeCap.Round)
            }
        }
        // White pillow hugged tightly against chest
        drawRoundRect(
            color = CreamWhite.copy(0.95f),
            topLeft = Offset(tx - tw * 0.34f, ty + th * 0.18f),
            size = Size(tw * 0.68f, th * 0.30f),
            cornerRadius = CornerRadius(32f, 32f)
        )
        drawRoundRect(
            color = InkBlack.copy(0.35f),
            topLeft = Offset(tx - tw * 0.34f, ty + th * 0.18f),
            size = Size(tw * 0.68f, th * 0.30f),
            cornerRadius = CornerRadius(32f, 32f),
            style = Stroke(4f)
        )
    }
}

private fun DrawScope.drawBeat2ResignationSlam(
    teacherBmp: ImageBitmap, comicTypeface: android.graphics.Typeface?, pulse: Float, w: Float, h: Float
) {
    // Teacher behind the giant glowing RESIGNATION LETTER slammed onto the desk!
    val tx = w * 0.50f; val ty = h * 0.36f
    val tw = w * 0.44f
    val th = tw * (teacherBmp.height.toFloat() / teacherBmp.width.toFloat())
    drawImage(
        teacherBmp, IntOffset.Zero, IntSize(teacherBmp.width, teacherBmp.height),
        IntOffset((tx - tw / 2f).roundToInt(), (ty - th / 2f).roundToInt()),
        IntSize(tw.roundToInt(), th.roundToInt())
    )

    // Giant glowing paper on desk!
    val pw = w * 0.80f; val ph = h * 0.32f
    val px = (w - pw) / 2f; val py = h * 0.44f
    drawCircle(
        Brush.radialGradient(listOf(GoldenVip.copy(0.55f + pulse * 0.25f), Color.Transparent), Offset(w / 2f, py + ph / 2f), pw * 0.72f),
        pw * 0.72f,
        Offset(w / 2f, py + ph / 2f)
    )
    rotate(degrees = -3f, pivot = Offset(w / 2f, py + ph / 2f)) {
        drawRoundRect(Color(0xFFFFFDF0), Offset(px, py), Size(pw, ph), CornerRadius(18f, 18f))
        drawRoundRect(AlarmRed, Offset(px + 10f, py + 10f), Size(pw - 20f, ph - 20f), CornerRadius(12f, 12f), style = Stroke(5f))
        if (comicTypeface != null) {
            drawContext.canvas.nativeCanvas.apply {
                val p = android.graphics.Paint().apply {
                    isAntiAlias = true
                    typeface = comicTypeface
                    textAlign = android.graphics.Paint.Align.CENTER
                    color = android.graphics.Color.rgb(217, 30, 54)
                    textSize = w * 0.088f
                }
                drawText("RESIGNATION LETTER", w / 2f, py + ph * 0.30f, p)
                p.color = android.graphics.Color.rgb(25, 25, 35)
                p.textSize = w * 0.052f
                drawText("Reason: Zero sleep!", w / 2f, py + ph * 0.50f, p)
                drawText("Too many mosquitoes!", w / 2f, py + ph * 0.64f, p)
                p.color = android.graphics.Color.rgb(217, 30, 54)
                p.textSize = w * 0.11f
                drawText("I QUIT!", w / 2f, py + ph * 0.87f, p)
            }
        }
    }
}

private fun DrawScope.drawBeat3SprintAndWink(
    teacherBmp: ImageBitmap, studentBmp: ImageBitmap, comicTypeface: android.graphics.Typeface?,
    phase: Float, pulse: Float, w: Float, h: Float
) {
    // Teacher holding cardboard CHALK box sprinting out the school gate on the right with speed lines!
    val runX = w * (0.48f + phase * 0.65f)
    val runY = h * 0.36f - kotlin.math.abs(sin(phase * 6 * PI).toFloat()) * 18f
    val tw = w * 0.28f
    val th = tw * (teacherBmp.height.toFloat() / teacherBmp.width.toFloat())
    for (i in 0..4) {
        val ly = runY - th * 0.3f + i * 26f
        drawLine(CreamWhite.copy(0.65f), Offset(runX - tw * 0.9f, ly), Offset(runX - tw * 0.35f, ly), 5f, StrokeCap.Round)
    }
    rotate(degrees = 14f, pivot = Offset(runX, runY)) {
        drawImage(
            teacherBmp, IntOffset.Zero, IntSize(teacherBmp.width, teacherBmp.height),
            IntOffset((runX - tw / 2f).roundToInt(), (runY - th / 2f).roundToInt()),
            IntSize(tw.roundToInt(), th.roundToInt())
        )
        // Cardboard CHALK box
        drawRect(Color(0xFFC58C55), Offset(runX - tw * 0.32f, runY + th * 0.18f), Size(tw * 0.64f, th * 0.28f))
        drawRect(InkBlack, Offset(runX - tw * 0.32f, runY + th * 0.18f), Size(tw * 0.64f, th * 0.28f), style = Stroke(3f))
        if (comicTypeface != null) {
            drawContext.canvas.nativeCanvas.apply {
                val p = android.graphics.Paint().apply {
                    isAntiAlias = true; typeface = comicTypeface; textAlign = android.graphics.Paint.Align.CENTER
                    color = android.graphics.Color.rgb(30, 20, 10); textSize = tw * 0.22f
                }
                drawText("CHALK", runX, runY + th * 0.36f, p)
            }
        }
    }

    // Class confetti shower!
    val colors = listOf(GoldenVip, PerfectMint, AlarmRed, Color(0xFF70D6FF), CreamWhite)
    for (i in 0..24) {
        val cx = ((i * 73f + sin(phase * 2 * PI + i).toFloat() * 25f) % w)
        val cy = ((i * 97f + phase * h) % h)
        drawRect(colors[i % colors.size], Offset(cx, cy), Size(14f, 8f))
    }

    // Smiling Student portrait foreground + animated wink!
    val sx = w * 0.36f; val sy = h * 0.60f
    val sw = w * 0.50f
    val sh = sw * (studentBmp.height.toFloat() / studentBmp.width.toFloat())
    drawCircle(
        Brush.radialGradient(listOf(GoldenVip.copy(0.45f + pulse * 0.2f), Color.Transparent), Offset(sx, sy), sw * 0.7f),
        sw * 0.7f,
        Offset(sx, sy)
    )
    drawImage(
        studentBmp, IntOffset.Zero, IntSize(studentBmp.width, studentBmp.height),
        IntOffset((sx - sw / 2f).roundToInt(), (sy - sh / 2f).roundToInt()),
        IntSize(sw.roundToInt(), sh.roundToInt())
    )
    // Cute winking curve overlay on student's left eye during pulse
    if (pulse > 0.45f) {
        val wx = sx - sw * 0.082f
        val wy = sy - sh * 0.145f
        drawOval(Color(0xFFF2C8AF), Offset(wx - 15f, wy - 10f), Size(30f, 20f))
        drawLine(InkBlack, Offset(wx - 12f, wy), Offset(wx + 12f, wy), 4.5f, StrokeCap.Round)
    }

    // Floating happy comic cheer words ("YIPPIE!", "YAY!", "HOORAY!")
    if (comicTypeface != null) {
        val cheers = listOf(
            Triple("YIPPIE!", w * 0.24f, h * (0.20f - sin(phase * 2 * PI).toFloat() * 0.025f)),
            Triple("YAY!", w * 0.72f, h * (0.56f - kotlin.math.abs(sin(phase * 2 * PI + 1.1).toFloat()) * 0.03f)),
            Triple("HOORAY!", w * 0.68f, h * (0.24f - sin(phase * 2 * PI + 2.2).toFloat() * 0.022f))
        )
        drawContext.canvas.nativeCanvas.apply {
            cheers.forEachIndexed { idx, (label, tx, ty) ->
                save()
                rotate(if (idx % 2 == 0) -10f else 10f, tx, ty)
                val sizePx = w * (if (idx == 0) 0.10f else 0.078f) * (0.94f + pulse * 0.12f)
                val strokePaint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    typeface = comicTypeface
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = sizePx
                    style = android.graphics.Paint.Style.STROKE
                    strokeWidth = 12f
                    strokeJoin = android.graphics.Paint.Join.ROUND
                    color = android.graphics.Color.rgb(18, 16, 28)
                }
                val fillPaint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    typeface = comicTypeface
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = sizePx
                    style = android.graphics.Paint.Style.FILL
                    color = when (idx) {
                        0 -> android.graphics.Color.rgb(255, 214, 70)
                        1 -> android.graphics.Color.rgb(94, 242, 168)
                        else -> android.graphics.Color.rgb(112, 214, 255)
                    }
                }
                drawText(label, tx, ty, strokePaint)
                drawText(label, tx, ty, fillPaint)
                restore()
            }
        }
    }
}

@Composable
private fun BreakingNewsNewspaperScreen(
    state: GameUiState,
    onStartNextSeasonClick: () -> Unit,
    onPlayGoldenKingEndlessClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shareMessage = stringResource(R.string.share_resignation_format, state.currentSeason)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1A152E), Color(0xFF0E0A1A)))
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Shareable-looking front-page Newspaper Card!
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF6EFDC),
                border = BorderStroke(4.dp, InkBlack),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .rotate(-1.2f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = AlarmRed,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.newspaper_kicker),
                            style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 12.sp, letterSpacing = 1.6.sp, color = CreamWhite, fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.newspaper_headline),
                        style = TextStyle(
                            fontFamily = BangersFontFamily,
                            fontSize = 44.sp,
                            letterSpacing = 2.sp,
                            color = InkBlack,
                            lineHeight = 46.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                    HorizontalDivider(thickness = 2.5.dp, color = InkBlack, modifier = Modifier.padding(vertical = 8.dp))

                    // Golden Badge
                    Surface(
                        color = GoldenVip,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(2.dp, InkBlack)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = InkBlack, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.newspaper_badge),
                                style = TextStyle(fontFamily = BangersFontFamily, fontSize = 20.sp, letterSpacing = 1.2.sp, color = InkBlack)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Stats box
                    Surface(
                        color = Color(0xFFEBE1C6),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, InkBlack.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.newspaper_season_cleared_format, state.currentSeason, state.totalTeachersQuit),
                                style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 13.sp, color = AlarmRed, fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.newspaper_nights),
                                style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 15.sp, color = InkBlack, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = stringResource(R.string.newspaper_self_slaps_format, state.totalSelfSlapsAllTime),
                                style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 14.sp, color = AlarmRed, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = stringResource(R.string.newspaper_total_stars_format, state.totalStarsAllTime),
                                style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 14.sp, color = InkBlack)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Golden Mosquito King Unlock Banner!
                    Surface(
                        color = InkBlack,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(2.dp, GoldenVip),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldenVip, modifier = Modifier.size(32.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.golden_king_unlocked_badge),
                                    style = TextStyle(fontFamily = BangersFontFamily, fontSize = 18.sp, letterSpacing = 1.sp, color = GoldenVip)
                                )
                                Text(
                                    text = stringResource(R.string.golden_king_perk),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CreamWhite
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartNextSeasonClick,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AlarmRed, contentColor = CreamWhite),
                    border = BorderStroke(3.dp, InkBlack),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("ending_next_season_button")
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.start_season_format, state.currentSeason + 1),
                        style = TextStyle(fontFamily = BangersFontFamily, fontSize = 23.sp, letterSpacing = 1.3.sp),
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onPlayGoldenKingEndlessClick,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldenVip, contentColor = InkBlack),
                    border = BorderStroke(3.dp, InkBlack),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("ending_endless_button")
                ) {
                    Icon(Icons.Rounded.AllInclusive, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.play_golden_king_endless),
                        style = TextStyle(fontFamily = BangersFontFamily, fontSize = 20.sp, letterSpacing = 1.2.sp),
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            try {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, shareChooserTitle))
                            } catch (_: Throwable) {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Mosquito Midnight", shareMessage))
                                Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PerfectMint, contentColor = InkBlack),
                        border = BorderStroke(2.5.dp, InkBlack),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("ending_share_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.share_button), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.share_button),
                            style = TextStyle(fontFamily = BangersFontFamily, fontSize = 22.sp, letterSpacing = 1.4.sp)
                        )
                    }

                    OutlinedButton(
                        onClick = onHomeClick,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(2.dp, MidnightOutline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("ending_home_button")
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.home_button),
                            style = TextStyle(fontFamily = BangersFontFamily, fontSize = 22.sp, letterSpacing = 1.4.sp)
                        )
                    }
                }
            }
        }
    }
}
