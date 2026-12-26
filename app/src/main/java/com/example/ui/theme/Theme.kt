package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorDangerContainer = androidx.compose.ui.graphics.Color(0xFF5C192C)

private val MosquitoMidnightColorScheme = darkColorScheme(
    primary = PerfectMint,
    onPrimary = InkBlack,
    primaryContainer = PerfectMintDark,
    onPrimaryContainer = CreamWhite,
    secondary = GoldenVip,
    onSecondary = InkBlack,
    secondaryContainer = MidnightSurfaceHigh,
    onSecondaryContainer = GoldenVip,
    tertiary = AlarmRed,
    onTertiary = CreamWhite,
    tertiaryContainer = ColorDangerContainer,
    onTertiaryContainer = CreamWhite,
    background = MidnightDeep,
    onBackground = CreamWhite,
    surface = MidnightSurface,
    onSurface = CreamWhite,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = MutedLavender,
    outline = MidnightOutline,
    error = BossCrimson,
    onError = CreamWhite
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun MosquitoMidnightTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MosquitoMidnightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
