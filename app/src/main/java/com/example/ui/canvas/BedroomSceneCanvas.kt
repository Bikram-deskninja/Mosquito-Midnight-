package com.example.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.game.AttackWeapon
import com.example.game.BiteSpot
import com.example.game.CatState
import com.example.game.GameUiState
import com.example.game.RainDrop
import com.example.game.TeacherState
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.GoldenVip
import com.example.ui.theme.InkBlack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BedroomSceneCanvas(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clockTypeface = remember(context) { ResourcesCompat.getFont(context, R.font.share_tech_mono) }
    val comicTypeface = remember(context) { ResourcesCompat.getFont(context, R.font.bangers) }

    val bedroomSleeping = ImageBitmap.imageResource(R.drawable.img_bedroom_sleeping)
    val bedroomAwake = ImageBitmap.imageResource(R.drawable.img_bedroom_awake)
    val catBmp = ImageBitmap.imageResource(R.drawable.img_cat_cutout)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val shakeDx = state.screenShakeX * w
        val shakeDy = state.screenShakeY * h
        val breath = sin(state.breathPhase)
        val bounceDy = sin(state.worldTime * 34f) * state.bedBounce * h * 0.012f
        val twitchJitterX = when (state.teacherState) {
            TeacherState.TWITCH, TeacherState.FAKE_TWITCH -> sin(state.worldTime * 54f) * 4.5f
            TeacherState.SELF_SLAP_STUN -> sin(state.worldTime * 42f) * 10f
            else -> 0f
        }

        // Exact pixel coordinates matching the man's real head on the pillow in img_bedroom_sleeping/awake!
        val faceCx = w * 0.50f
        val faceCy = h * 0.548f
        val faceRx = w * 0.145f
        val faceRy = h * 0.095f

        translate(left = shakeDx + twitchJitterX * 0.45f, top = shakeDy + bounceDy * 0.55f) {
            // Subtle breathing zoom makes the sleeping chest/blanket feel alive without distorting sharpness!
            val breathScale = 1.0f + breath * 0.005f
            scale(scaleX = breathScale, scaleY = breathScale, pivot = Offset(w * 0.5f, h * 0.62f)) {
                // 1. Base ultra-sharp 35mm bedroom photograph with the real teacher deeply ASLEEP seamlessly on the pillow!
                drawCoverBitmap(bedroomSleeping, w, h, alpha = 1f)

                // 2. Seamlessly blend to the IDENTICAL pixel-aligned angry AWAKE frame when twitching / attacking / stunned!
                val awakeAlpha = when (state.teacherState) {
                    TeacherState.SLEEPING -> 0f
                    TeacherState.TWITCH -> (0.35f + 0.35f * sin(state.worldTime * 28f)).coerceIn(0f, 0.72f)
                    TeacherState.FAKE_TWITCH -> (0.28f + 0.25f * sin(state.teacherStateProgress * PI).toFloat()).coerceIn(0f, 0.55f)
                    TeacherState.WIND_UP, TeacherState.STRIKE, TeacherState.SELF_SLAP_STUN -> 1f
                }
                if (awakeAlpha > 0.01f) {
                    drawCoverBitmap(bedroomAwake, w, h, alpha = awakeAlpha)
                }
            }

            // Warm sunrise tint shift as the clock climbs from 2:00 AM toward 6:00 AM
            if (state.dawnProgress > 0.01f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFFFFA764).copy(alpha = state.dawnProgress * 0.22f),
                            Color(0xFFFFD094).copy(alpha = state.dawnProgress * 0.12f),
                            Color.Transparent
                        )
                    )
                )
            }

            // Subtle angry crimson flush over the face when slapped/enraged
            if (state.teacherState == TeacherState.SELF_SLAP_STUN) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(AlarmRed.copy(alpha = 0.38f), Color.Transparent),
                        center = Offset(faceCx, faceCy),
                        radius = faceRx * 1.45f
                    ),
                    radius = faceRx * 1.45f,
                    center = Offset(faceCx, faceCy)
                )
            }

            // Translucent bruised red handprint stamped directly onto his REAL cheek after self-slap!
            if (state.redHandprintAlpha > 0.02f) {
                val hx = faceCx + state.redHandprintSpot.relX * (faceRx * 0.65f)
                val hy = faceCy + state.redHandprintSpot.relY * (faceRy * 0.65f)
                val col = Color(0xFFD91E36).copy(alpha = state.redHandprintAlpha * 0.58f)
                rotate(-16f, Offset(hx, hy)) {
                    drawOval(col, Offset(hx - 18f, hy - 14f), Size(36f, 30f))
                    listOf(-13f, -4f, 4f, 13f).forEach { fx ->
                        drawLine(col, Offset(hx + fx, hy - 6f), Offset(hx + fx * 1.12f, hy - 32f), 8f, StrokeCap.Round)
                    }
                }
            }

            // 3. Soft spinning ceiling fan shadow above bed
            drawCeilingFanShadow(w, h, state.fanAngle, state.isPowerCut)

            // 4. Live monsoon rain & lightning bolts inside the real left window glass
            if (state.rainEnabled || state.thunderFlashAlpha > 0.05f) {
                drawWindowWeather(w, h, state.rainEnabled, state.rainDrops, state.thunderFlashAlpha)
            }

            // 5. Crisp glowing red LED digital alarm clock resting on the real dark wooden nightstand
            drawRealisticAlarmClock(w, h, state.formattedClock, clockTypeface, state.worldTime, state.isPowerCut)

            // 6. Volumetric sweeping Bedside Lamp Light Cone (Night 3, 10, Endless)
            if (state.lampOn || state.lampWarning) {
                drawRealisticLampCone(w, h, state.lampOn, state.worldTime)
            }

            // 7. Blanket Fort pull-up matching the real deep navy linen duvet (Night 6)
            if (state.blanketFortProgress > 0.01f) {
                drawRealisticBlanketFort(w, h, faceCy, faceRy, breath, state.blanketFortProgress)
            }

            // 8. Real Grumpy Orange Tabby Cat curled beside the pillow (Night 9, 10, Endless)
            if (state.catPresent) {
                drawPhotoGrumpyCat(
                    catBmp = catBmp,
                    cx = w * 0.19f,
                    cy = h * 0.65f,
                    catSize = w * 0.25f,
                    catState = state.catState,
                    catProg = state.catStateProgress,
                    worldTime = state.worldTime,
                    breath = breath
                )
            }

            // 9. Floating snoring Zzz letters
            if (state.zzzBubbles.isNotEmpty() && comicTypeface != null) {
                drawZzzBubbles(faceCx, faceCy, faceRx, faceRy, state, comicTypeface)
            }

            // 10. Dramatic Hand / Rubber Slipper / Electric Bug Zapper Racket attack!
            if (state.teacherState == TeacherState.FAKE_TWITCH ||
                state.teacherState == TeacherState.WIND_UP ||
                state.teacherState == TeacherState.STRIKE
            ) {
                drawTeacherAttackWeapon(w, h, faceCx, faceCy, w * 0.22f, state)
            }

            // Soft outer cinema vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0xFF040614).copy(alpha = 0.36f)),
                    center = Offset(w * 0.50f, h * 0.48f),
                    radius = maxOf(w, h) * 0.72f
                )
            )

            // Power Cut Blackout Darkness (piercing glowing eyes aligned precisely with real eyes!)
            val effDark = (state.blackoutDarkness - state.thunderFlashAlpha * 0.85f).coerceIn(0f, 0.88f)
            if (effDark > 0.02f) {
                drawRect(color = Color(0xFF03040D).copy(alpha = effDark))
                if (state.teacherState == TeacherState.WIND_UP ||
                    state.teacherState == TeacherState.STRIKE ||
                    state.teacherState == TeacherState.TWITCH
                ) {
                    val eyeColor = if (state.teacherState == TeacherState.WIND_UP) AlarmRed else GoldenVip
                    listOf(w * 0.468f, w * 0.532f).forEach { ex ->
                        drawCircle(eyeColor.copy(alpha = 0.38f), w * 0.036f, Offset(ex, h * 0.542f))
                        drawCircle(eyeColor, w * 0.012f, Offset(ex, h * 0.542f))
                    }
                }
            }

            if (state.thunderFlashAlpha > 0.02f) {
                drawRect(color = Color(0xFFD8ECFF).copy(alpha = state.thunderFlashAlpha * 0.55f))
            }

            if (state.redFlashAlpha > 0.01f) {
                drawRect(
                    brush = Brush.radialGradient(
                        listOf(Color.Transparent, AlarmRed.copy(alpha = state.redFlashAlpha * 0.82f)),
                        center = Offset(w * 0.5f, h * 0.5f),
                        radius = maxOf(w, h) * 0.72f
                    )
                )
            }
            if (state.goldFlashAlpha > 0.01f) {
                drawRect(color = GoldenVip.copy(alpha = state.goldFlashAlpha * 0.28f))
            }
        }
    }
}

private fun DrawScope.drawCoverBitmap(bitmap: ImageBitmap, dstW: Float, dstH: Float, alpha: Float) {
    val srcRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
    val dstRatio = dstW / dstH
    val srcW: Int; val srcH: Int; val srcX: Int; val srcY: Int
    if (srcRatio > dstRatio) {
        srcH = bitmap.height
        srcW = (bitmap.height * dstRatio).roundToInt().coerceAtMost(bitmap.width)
        srcX = (bitmap.width - srcW) / 2
        srcY = 0
    } else {
        srcW = bitmap.width
        srcH = (bitmap.width / dstRatio).roundToInt().coerceAtMost(bitmap.height)
        srcX = 0
        srcY = (bitmap.height - srcH) / 2
    }
    drawImage(
        image = bitmap,
        srcOffset = IntOffset(srcX, srcY),
        srcSize = IntSize(srcW, srcH),
        dstOffset = IntOffset.Zero,
        dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
        alpha = alpha
    )
}

private fun DrawScope.drawWindowWeather(
    w: Float, h: Float, rainEnabled: Boolean, rainDrops: List<RainDrop>, thunderFlash: Float
) {
    val wl = w * 0.045f; val wt = h * 0.065f; val ww = w * 0.405f; val wh = h * 0.285f
    clipRect(wl, wt, wl + ww, wt + wh) {
        if (rainEnabled) {
            rainDrops.forEach { d ->
                val rx = wl + d.x * ww; val ry = wt + d.y * wh
                drawLine(
                    color = Color(0xFFC2E3FF).copy(alpha = 0.56f),
                    start = Offset(rx, ry),
                    end = Offset(rx - 10f, ry + d.length * wh * 2.5f),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
            }
        }
        if (thunderFlash > 0.35f) {
            val bolt = Path().apply {
                moveTo(wl + ww * 0.54f, wt); lineTo(wl + ww * 0.42f, wt + wh * 0.44f)
                lineTo(wl + ww * 0.58f, wt + wh * 0.46f); lineTo(wl + ww * 0.36f, wt + wh)
            }
            drawPath(bolt, Color(0xFFFFFFD6).copy(alpha = thunderFlash), style = Stroke(7f, join = StrokeJoin.Round))
        }
    }
}

private fun DrawScope.drawCeilingFanShadow(w: Float, h: Float, angleDeg: Float, isPowerCut: Boolean) {
    val cx = w * 0.50f; val cy = h * 0.03f; val len = w * 0.36f
    val alpha = if (isPowerCut) 0.14f else 0.22f
    for (b in 0..3) {
        val rad = (angleDeg + b * 90f) * (PI / 180.0)
        drawLine(
            color = Color.Black.copy(alpha = alpha),
            start = Offset(cx, cy),
            end = Offset(cx + cos(rad).toFloat() * len, cy + sin(rad).toFloat() * len * 0.18f),
            strokeWidth = 22f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRealisticAlarmClock(
    w: Float, h: Float, clockText: String,
    clockTypeface: android.graphics.Typeface?, worldTime: Float, isPowerCut: Boolean
) {
    val clkW = w * 0.16f; val clkH = h * 0.034f; val clkX = w * 0.825f; val clkY = h * 0.558f
    drawRoundRect(Color(0xFF0A0B10).copy(alpha = 0.88f), Offset(clkX, clkY), Size(clkW, clkH), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF473E40).copy(alpha = 0.72f), Offset(clkX, clkY), Size(clkW, clkH), CornerRadius(10f, 10f), style = Stroke(2f))
    val shortClock = if ((worldTime * 2f).toInt() % 2 == 0) {
        clockText.removeSuffix(" AM")
    } else {
        clockText.removeSuffix(" AM").replace(':', ' ')
    }
    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = if (isPowerCut) android.graphics.Color.parseColor("#541D28") else android.graphics.Color.parseColor("#FF3B5C")
            textSize = clkH * 0.62f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = clockTypeface
            if (!isPowerCut) setShadowLayer(10f, 0f, 0f, android.graphics.Color.parseColor("#FF3B5C"))
        }
        drawText(shortClock, clkX + clkW / 2f, clkY + clkH * 0.73f, paint)
    }
}

private fun DrawScope.drawRealisticLampCone(w: Float, h: Float, lampOn: Boolean, worldTime: Float) {
    val lampX = w * 0.94f; val lampY = h * 0.44f
    val alpha = if (lampOn) 0.44f else (0.14f + 0.12f * sin(worldTime * 28f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFEEAA).copy(alpha = alpha * 1.1f), Color.Transparent), Offset(lampX, lampY), w * 0.24f),
        radius = w * 0.24f,
        center = Offset(lampX, lampY)
    )
    val cone = Path().apply {
        moveTo(lampX, lampY - h * 0.02f); lineTo(0f, h * 0.04f)
        lineTo(0f, h * 0.38f); lineTo(lampX, lampY + h * 0.04f); close()
    }
    drawPath(cone, Brush.horizontalGradient(listOf(GoldenVip.copy(alpha = alpha * 0.22f), Color(0xFFFFE082).copy(alpha = alpha * 0.78f))))
    if (lampOn) drawPath(cone, Color(0xFFFFE57F).copy(alpha = 0.50f), style = Stroke(3.5f))
}

private fun DrawScope.drawPhotoGrumpyCat(
    catBmp: ImageBitmap, cx: Float, cy: Float, catSize: Float,
    catState: CatState, catProg: Float, worldTime: Float, breath: Float
) {
    val aspect = catBmp.height.toFloat() / catBmp.width.toFloat()
    val dw = catSize; val dh = catSize * aspect
    val jitter = if (catState == CatState.WARNING) sin(worldTime * 46f) * 8f else 0f
    val lungeY = if (catState == CatState.SWIPE) -catSize * 0.35f * sin(catProg * PI).toFloat() else breath * 3f
    translate(left = jitter, top = lungeY) {
        if (catState == CatState.WARNING) drawCircle(AlarmRed.copy(alpha = 0.35f + catProg * 0.28f), catSize * 0.62f, Offset(cx, cy))
        drawOval(Color.Black.copy(alpha = 0.52f), Offset(cx - dw * 0.48f, cy + dh * 0.26f), Size(dw * 0.96f, dh * 0.26f))
        val tint = if (catState == CatState.SLEEPING) Color(0xFF9EB0CC) else Color(0xFFFFECD1)
        drawImage(
            catBmp,
            IntOffset.Zero,
            IntSize(catBmp.width, catBmp.height),
            IntOffset((cx - dw / 2f).roundToInt(), (cy - dh / 2f).roundToInt()),
            IntSize(dw.roundToInt(), dh.roundToInt()),
            colorFilter = ColorFilter.tint(tint, BlendMode.Modulate)
        )
        if (catState == CatState.SWIPE) {
            for (i in 0..2) {
                drawLine(AlarmRed, Offset(cx + dw * 0.22f + i * 20f, cy - dh * 0.55f), Offset(cx + dw * 0.78f + i * 20f, cy - dh * 0.08f), 9f, StrokeCap.Round)
            }
        }
    }
}

private fun DrawScope.drawTeacherAttackWeapon(
    w: Float, h: Float, faceCx: Float, faceCy: Float, faceRx: Float, state: GameUiState
) {
    val fromRight = state.strikeSideRight
    val sideDir = if (fromRight) 1f else -1f
    val t = state.teacherStateProgress
    if (state.teacherState == TeacherState.WIND_UP) {
        val pulse = 0.55f + 0.45f * sin(state.worldTime * 36f)
        val warnCol = if (state.weapon == AttackWeapon.ELECTRIC_RACKET) Color(0xFF47CFFF) else AlarmRed
        drawCircle(warnCol.copy(alpha = 0.24f * pulse), faceRx * (0.98f + t * 0.22f), Offset(faceCx, faceCy))
        drawCircle(warnCol.copy(alpha = 0.88f * pulse), faceRx * (0.98f + t * 0.22f), Offset(faceCx, faceCy), style = Stroke(8f))
    }
    val hx: Float; val hy: Float; val rot: Float
    when (state.teacherState) {
        TeacherState.FAKE_TWITCH -> {
            val lift = sin(t * PI).toFloat()
            hx = faceCx + sideDir * (faceRx * 1.48f - lift * faceRx * 0.32f)
            hy = h * (0.76f - lift * 0.12f); rot = sideDir * -18f
        }
        TeacherState.WIND_UP -> {
            hx = faceCx + sideDir * faceRx * (1.56f - t * 0.18f)
            hy = h * (0.70f - t * 0.24f); rot = sideDir * (20f + t * 38f)
        }
        else -> {
            hx = faceCx + sideDir * faceRx * (1.30f - t * 1.38f)
            hy = h * 0.54f; rot = sideDir * (58f - t * 72f)
        }
    }
    rotate(rot, Offset(hx, hy)) {
        val hs = faceRx * 0.54f
        when (state.weapon) {
            AttackWeapon.HAND -> {
                drawLine(Color(0xFF1F3254), Offset(hx, hy + hs), Offset(hx + sideDir * hs * 1.7f, hy + hs * 3.6f), hs * 1.25f, StrokeCap.Round)
                drawOval(Color(0xFFC48C68), Offset(hx - hs * 0.72f, hy - hs * 0.52f), Size(hs * 1.44f, hs * 1.34f))
                drawOval(Color(0xFF422A1E), Offset(hx - hs * 0.72f, hy - hs * 0.52f), Size(hs * 1.44f, hs * 1.34f), style = Stroke(4f))
                listOf(-0.5f, -0.18f, 0.18f, 0.5f).forEach { fx ->
                    drawLine(Color(0xFF422A1E), Offset(hx + fx * hs, hy - hs * 0.16f), Offset(hx + fx * hs, hy - hs * 1.08f), hs * 0.34f, StrokeCap.Round)
                    drawLine(Color(0xFFD09A77), Offset(hx + fx * hs, hy - hs * 0.16f), Offset(hx + fx * hs, hy - hs * 1.08f), hs * 0.24f, StrokeCap.Round)
                }
            }
            AttackWeapon.SLIPPER -> {
                drawRoundRect(Color(0xFFB71C3A), Offset(hx - hs * 0.76f, hy - hs * 1.42f), Size(hs * 1.52f, hs * 2.75f), CornerRadius(hs * 0.75f, hs * 0.75f))
                drawRoundRect(Color(0xFF1E3A8A), Offset(hx - hs * 0.52f, hy - hs * 0.55f), Size(hs * 1.04f, hs * 0.75f), CornerRadius(hs * 0.2f, hs * 0.2f))
                drawRoundRect(InkBlack, Offset(hx - hs * 0.76f, hy - hs * 1.42f), Size(hs * 1.52f, hs * 2.75f), CornerRadius(hs * 0.75f, hs * 0.75f), style = Stroke(5f))
            }
            AttackWeapon.ELECTRIC_RACKET -> {
                drawLine(Color(0xFF1F2B4D), Offset(hx, hy + hs * 0.6f), Offset(hx, hy + hs * 2.6f), hs * 0.42f, StrokeCap.Round)
                drawCircle(Color(0xFF47CFFF).copy(alpha = 0.34f), hs * 1.32f, Offset(hx, hy - hs * 0.35f))
                drawOval(Color(0xFF0A2444).copy(alpha = 0.85f), Offset(hx - hs * 0.95f, hy - hs * 1.45f), Size(hs * 1.9f, hs * 2.2f))
                for (g in -1..1) {
                    drawLine(Color(0xFF9DF0FF), Offset(hx + g * hs * 0.38f, hy - hs * 1.35f), Offset(hx + g * hs * 0.38f, hy + hs * 0.65f), 2.5f)
                    drawLine(Color(0xFF9DF0FF), Offset(hx - hs * 0.82f, hy - hs * 0.35f + g * hs * 0.42f), Offset(hx + hs * 0.82f, hy - hs * 0.35f + g * hs * 0.42f), 2.5f)
                }
                drawOval(Color(0xFF47CFFF), Offset(hx - hs * 0.95f, hy - hs * 1.45f), Size(hs * 1.9f, hs * 2.2f), style = Stroke(7f))
            }
        }
    }
}

private fun DrawScope.drawRealisticBlanketFort(w: Float, h: Float, faceCy: Float, faceRy: Float, breath: Float, blanketFort: Float) {
    val restY = faceCy + faceRy * 1.35f - breath * h * 0.008f
    val fortY = faceCy - faceRy * 0.45f
    val topY = restY + (fortY - restY) * blanketFort.coerceIn(0f, 1f)
    val path = Path().apply {
        moveTo(-20f, topY + h * 0.04f); quadraticTo(w * 0.50f, topY - h * 0.04f, w + 20f, topY + h * 0.04f)
        lineTo(w + 20f, h + 40f); lineTo(-20f, h + 40f); close()
    }
    drawPath(path, Brush.verticalGradient(listOf(Color(0xFF1A2942), Color(0xFF0C1524)), startY = topY, endY = h))
    drawPath(path, Color(0xFF3E5682).copy(alpha = 0.42f), style = Stroke(5f))
}

private fun DrawScope.drawZzzBubbles(faceCx: Float, faceCy: Float, faceRx: Float, faceRy: Float, state: GameUiState, typeface: android.graphics.Typeface) {
    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true; this.typeface = typeface; textAlign = android.graphics.Paint.Align.CENTER
        }
        state.zzzBubbles.forEach { z ->
            val p = z.progress
            val alpha = (sin(p * PI).toFloat() * 235).toInt().coerceIn(0, 255)
            paint.textSize = faceRx * (0.36f + p * 0.30f) * z.scale
            paint.color = android.graphics.Color.argb(alpha, 215, 232, 255)
            paint.setShadowLayer(10f, 2f, 2f, android.graphics.Color.argb(alpha, 0, 0, 0))
            drawText("Z", faceCx + faceRx * 0.58f + (z.offsetX + sin(p * 6f) * 0.04f) * size.width, faceCy - faceRy * 0.72f - p * size.height * 0.17f, paint)
        }
    }
}
