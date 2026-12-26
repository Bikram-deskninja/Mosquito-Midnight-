package com.example.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.game.ConfettiPiece
import com.example.game.FloatingPopup
import com.example.game.GameScreen
import com.example.game.GameUiState
import com.example.game.Particle
import com.example.game.ParticleKind
import com.example.game.PopupStyle
import com.example.game.SmokeRing
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.FakeOutPurple
import com.example.ui.theme.GoldenVip
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PerfectMint
import kotlin.math.roundToInt
import kotlin.math.sin

private val BurstColors = listOf(PerfectMint, CreamWhite, GoldenVip, AlarmRed, Color(0xFF47CFFF))
private val ConfettiColors = listOf(GoldenVip, PerfectMint, AlarmRed, FakeOutPurple, Color(0xFF70D6FF))

@Composable
fun MosquitoLayerCanvas(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val comicTypeface = remember(context) { ResourcesCompat.getFont(context, R.font.bangers) }
    val mosquitoBmp = ImageBitmap.imageResource(R.drawable.img_mosquito_cutout)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Volumetric glowing green Mosquito Coil Smoke Rings (Night 4, 10, Endless)
        state.smokeRings.forEach { ring ->
            drawSmokeRing(ring, w, h)
        }

        // Golden Mosquito King lightning buzz trail
        if (state.useGoldenKingSkin && state.trailDots.size >= 2) {
            for (i in 1 until state.trailDots.size) {
                val a = state.trailDots[i - 1]
                val b = state.trailDots[i]
                val alpha = (1f - b.life / b.maxLife).coerceIn(0f, 1f)
                val jitter = sin((b.id * 7.3f + state.worldTime * 35f).toDouble()).toFloat() * 12f
                drawLine(
                    color = GoldenVip.copy(alpha = alpha * 0.78f),
                    start = Offset(a.x * w, a.y * h),
                    end = Offset(b.x * w + jitter, b.y * h - jitter * 0.5f),
                    strokeWidth = 6f * alpha + 2f
                )
                drawLine(
                    color = CreamWhite.copy(alpha = alpha * 0.9f),
                    start = Offset(a.x * w, a.y * h),
                    end = Offset(b.x * w + jitter, b.y * h - jitter * 0.5f),
                    strokeWidth = 2.5f * alpha + 0.8f
                )
            }
        }

        // Ultra-realistic macro Mosquito Boy (red ninja headband + fluttering tails!)
        if (state.screen == GameScreen.TITLE || state.screen == GameScreen.PLAYING || state.screen == GameScreen.GAME_OVER) {
            drawPhotoMosquitoBoy(
                bmp = mosquitoBmp,
                cx = state.playerX * w,
                cy = state.playerY * h,
                widthPx = w * 0.25f,
                depth = state.playerDepth,
                wingPhase = state.wingPhase,
                isBiting = state.isHolding && state.playerDepth > 0.65f,
                isPancake = state.pancakeTimer > 0f,
                inSmokeExposure = state.smokeExposure,
                isGoldenKing = state.useGoldenKingSkin
            )
        }

        state.particles.forEach { drawParticle(it, w, h) }
        if (comicTypeface != null) {
            state.popups.forEach { drawPopup(it, w, h, comicTypeface) }
        }
        state.confetti.forEach { drawConfetti(it, w, h) }
    }
}

private fun DrawScope.drawSmokeRing(ring: SmokeRing, w: Float, h: Float) {
    val cx = ring.x * w
    val cy = ring.y * h
    val rad = ring.radius * w
    val green = Color(0xFF69F0AE)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.Transparent, green.copy(alpha = ring.alpha * 0.34f), Color.Transparent),
            center = Offset(cx, cy),
            radius = rad * 1.18f
        ),
        radius = rad * 1.18f,
        center = Offset(cx, cy)
    )
    drawCircle(green.copy(alpha = ring.alpha * 0.65f), rad, Offset(cx, cy), style = Stroke(width = 12f))
    drawCircle(Color(0xFFD0FFE6).copy(alpha = ring.alpha * 0.48f), rad * 0.90f, Offset(cx, cy), style = Stroke(width = 4f))
}

private fun DrawScope.drawPhotoMosquitoBoy(
    bmp: ImageBitmap, cx: Float, cy: Float, widthPx: Float,
    depth: Float, wingPhase: Float, isBiting: Boolean, isPancake: Boolean,
    inSmokeExposure: Float, isGoldenKing: Boolean
) {
    val aspect = bmp.height.toFloat() / bmp.width.toFloat()
    val drawW = widthPx * (0.86f + depth * 0.22f)
    val drawH = drawW * aspect
    val buzzVibY = sin(wingPhase * 2f) * 3.5f
    val hoverTilt = sin(wingPhase * 0.45f) * 7f
    val flapStretchY = 0.93f + 0.08f * sin(wingPhase * 1.6f)

    // Realistic cast shadow projected onto the pillow / teacher's face as you dive closer!
    val shadowOffset = (1f - depth) * 36f + 6f
    val shadowScale = 0.55f + depth * 0.35f
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color.Black.copy(alpha = 0.22f + depth * 0.32f), Color.Transparent),
            center = Offset(cx + shadowOffset * 0.3f, cy + shadowOffset),
            radius = drawW * 0.38f * shadowScale
        ),
        topLeft = Offset(cx + shadowOffset * 0.3f - drawW * 0.38f * shadowScale, cy + shadowOffset - drawH * 0.20f * shadowScale),
        size = Size(drawW * 0.76f * shadowScale, drawH * 0.40f * shadowScale)
    )

    // Glowing aura for Golden Mosquito King skin or while biting!
    if ((isBiting || isGoldenKing) && !isPancake) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(GoldenVip.copy(alpha = if (isGoldenKing) 0.62f else 0.42f), Color.Transparent),
                center = Offset(cx, cy),
                radius = drawW * (if (isGoldenKing) 0.72f else 0.58f)
            ),
            radius = drawW * (if (isGoldenKing) 0.72f else 0.58f),
            center = Offset(cx, cy)
        )
    }

    val tint = when {
        inSmokeExposure > 0.25f -> Color(0xFF9DF5B6)
        isGoldenKing -> Color(0xFFFFE57F)
        else -> Color.White
    }

    scale(
        scaleX = if (isPancake) 1.55f else 1f,
        scaleY = if (isPancake) 0.24f else flapStretchY,
        pivot = Offset(cx, cy + buzzVibY)
    ) {
        rotate(degrees = if (isPancake) 0f else hoverTilt, pivot = Offset(cx, cy + buzzVibY)) {
            drawImage(
                image = bmp,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(bmp.width, bmp.height),
                dstOffset = IntOffset((cx - drawW / 2f).roundToInt(), (cy + buzzVibY - drawH / 2f).roundToInt()),
                dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                colorFilter = if (tint != Color.White) ColorFilter.tint(tint, BlendMode.Modulate) else null
            )

            // Tiny Royal Crown for Golden Mosquito King!
            if (isGoldenKing && !isPancake) {
                val cw = drawW * 0.34f
                val ch = cw * 0.55f
                val crownX = cx
                val crownY = cy + buzzVibY - drawH * 0.31f
                val crownPath = Path().apply {
                    moveTo(crownX - cw * 0.5f, crownY + ch * 0.4f)
                    lineTo(crownX - cw * 0.45f, crownY - ch * 0.4f)
                    lineTo(crownX - cw * 0.16f, crownY + ch * 0.02f)
                    lineTo(crownX, crownY - ch * 0.62f)
                    lineTo(crownX + cw * 0.16f, crownY + ch * 0.02f)
                    lineTo(crownX + cw * 0.45f, crownY - ch * 0.4f)
                    lineTo(crownX + cw * 0.5f, crownY + ch * 0.4f)
                    close()
                }
                drawPath(crownPath, GoldenVip)
                drawPath(crownPath, InkBlack, style = Stroke(width = 3f))
                drawCircle(AlarmRed, radius = cw * 0.09f, center = Offset(crownX, crownY + ch * 0.12f))
                drawCircle(Color(0xFF47CFFF), radius = cw * 0.065f, center = Offset(crownX - cw * 0.25f, crownY + ch * 0.14f))
                drawCircle(PerfectMint, radius = cw * 0.065f, center = Offset(crownX + cw * 0.25f, crownY + ch * 0.14f))
            }
        }
    }
}

private fun DrawScope.drawParticle(p: Particle, w: Float, h: Float) {
    val progress = (p.life / p.maxLife).coerceIn(0f, 1f)
    val alpha = (1f - progress).coerceIn(0f, 1f)
    val px = p.x * w; val py = p.y * h
    val baseColor = BurstColors.getOrElse(p.colorIndex) { CreamWhite }.copy(alpha = alpha)
    when (p.kind) {
        ParticleKind.STEAM -> drawCircle(Color(0xFFF3F6FF).copy(alpha = alpha * 0.52f), p.size * (0.7f + progress * 0.8f), Offset(px, py))
        else -> {
            rotate(p.rotation, Offset(px, py)) {
                val r = p.size * (1f - progress * 0.35f)
                val star = Path().apply {
                    moveTo(px, py - r); lineTo(px + r * 0.32f, py - r * 0.32f)
                    lineTo(px + r, py); lineTo(px + r * 0.32f, py + r * 0.32f)
                    lineTo(px, py + r); lineTo(px - r * 0.32f, py + r * 0.32f)
                    lineTo(px - r, py); lineTo(px - r * 0.32f, py - r * 0.32f); close()
                }
                drawPath(star, baseColor)
                drawPath(star, InkBlack.copy(alpha = alpha * 0.6f), style = Stroke(2f))
            }
        }
    }
}

private fun DrawScope.drawPopup(popup: FloatingPopup, w: Float, h: Float, typeface: android.graphics.Typeface) {
    val progress = (popup.age / popup.duration).coerceIn(0f, 1f)
    val popScale = if (progress < 0.16f) 0.55f + (progress / 0.16f) * 0.6f else 1f
    val alpha = (if (progress < 0.72f) 1f else 1f - (progress - 0.72f) / 0.28f).coerceIn(0f, 1f)
    val px = popup.x * w; val py = popup.y * h
    val fill = when (popup.style) {
        PopupStyle.SELF_SLAP -> GoldenVip
        PopupStyle.ELECTRIC_BONUS -> Color(0xFF47CFFF)
        PopupStyle.CAUGHT, PopupStyle.CAT_SWIPE -> AlarmRed
        PopupStyle.FAKE_TRICK -> FakeOutPurple
        PopupStyle.LAMP_WARN -> Color(0xFFFFE57F)
        PopupStyle.SMOKE_WARN -> Color(0xFF69F0AE)
        PopupStyle.HEART_REVIVE, PopupStyle.HALFWAY_BOSS -> PerfectMint
        PopupStyle.SHIELD_BLOCKED -> Color(0xFF47CFFF)
    }
    val textSizePx = (w * 0.098f) * popScale
    drawContext.canvas.nativeCanvas.apply {
        save()
        rotate(if (popup.id % 2L == 0L) -6f else 6f, px, py)
        val stroke = android.graphics.Paint().apply {
            isAntiAlias = true; this.typeface = typeface; textAlign = android.graphics.Paint.Align.CENTER
            textSize = textSizePx; style = android.graphics.Paint.Style.STROKE; strokeWidth = 14f
            strokeJoin = android.graphics.Paint.Join.ROUND; color = InkBlack.copy(alpha = alpha).toArgb()
        }
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true; this.typeface = typeface; textAlign = android.graphics.Paint.Align.CENTER
            textSize = textSizePx; style = android.graphics.Paint.Style.FILL; color = fill.copy(alpha = alpha).toArgb()
        }
        drawText(popup.text, px, py, stroke); drawText(popup.text, px, py, paint)
        popup.subText?.let { sub ->
            stroke.textSize = textSizePx * 0.46f; stroke.strokeWidth = 9f
            paint.textSize = textSizePx * 0.46f; paint.color = CreamWhite.copy(alpha = alpha).toArgb()
            drawText(sub, px, py + textSizePx * 0.50f, stroke); drawText(sub, px, py + textSizePx * 0.50f, paint)
        }
        restore()
    }
}

private fun DrawScope.drawConfetti(c: ConfettiPiece, w: Float, h: Float) {
    rotate(c.angle, Offset(c.x * w, c.y * h)) {
        drawRect(ConfettiColors.getOrElse(c.colorIndex) { GoldenVip }, Offset(c.x * w - c.width / 2f, c.y * h - c.height / 2f), Size(c.width, c.height))
    }
}
