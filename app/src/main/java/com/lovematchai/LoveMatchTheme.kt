package com.lovematchai

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared visual language for LOVE MATCH AI.
 * Warm ivory surfaces, rose accents and muted lavender create a calm,
 * editorial feeling while maintaining accessible text contrast.
 */
private val LoveRose = Color(0xFFCC5E83)
private val LoveRoseDark = Color(0xFF9F3F63)
private val LoveRoseSoft = Color(0xFFFBE8EF)
private val LoveLavender = Color(0xFFECE6F8)
private val LoveInk = Color(0xFF302936)
private val LoveMuted = Color(0xFF716875)
private val LoveCanvas = Color(0xFFFFFAF7)
private val LoveSurface = Color(0xFFFFFFFF)
private val LoveOutline = Color(0xFFE9DDE3)

private val LoveMatchColors = lightColorScheme(
    primary = LoveRose,
    onPrimary = Color.White,
    primaryContainer = LoveRoseSoft,
    onPrimaryContainer = LoveRoseDark,
    secondary = Color(0xFF8872B5),
    onSecondary = Color.White,
    secondaryContainer = LoveLavender,
    onSecondaryContainer = Color(0xFF493C68),
    tertiary = Color(0xFFC18A68),
    onTertiary = Color.White,
    background = LoveCanvas,
    onBackground = LoveInk,
    surface = LoveSurface,
    onSurface = LoveInk,
    surfaceVariant = Color(0xFFF5EFF2),
    onSurfaceVariant = LoveMuted,
    outline = LoveOutline,
    outlineVariant = Color(0xFFF0E7EB),
    error = Color(0xFFB33D55),
    onError = Color.White
)

private val LoveMatchTypography = Typography().copy(
    displayLarge = Typography().displayLarge.copy(
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-1.2).sp,
        lineHeight = 54.sp
    ),
    headlineLarge = Typography().headlineLarge.copy(
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.7).sp,
        lineHeight = 38.sp
    ),
    headlineMedium = Typography().headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.35).sp
    ),
    titleLarge = Typography().titleLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = Typography().titleMedium.copy(
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = Typography().bodyLarge.copy(
        color = LoveInk,
        lineHeight = 26.sp
    ),
    bodyMedium = Typography().bodyMedium.copy(
        color = LoveInk,
        lineHeight = 23.sp
    ),
    bodySmall = Typography().bodySmall.copy(
        color = LoveMuted,
        lineHeight = 19.sp
    ),
    labelLarge = Typography().labelLarge.copy(
        fontWeight = FontWeight.SemiBold
    )
)

private val LoveMatchShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LoveMatchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LoveMatchColors,
        typography = LoveMatchTypography,
        shapes = LoveMatchShapes,
        content = content
    )
}
