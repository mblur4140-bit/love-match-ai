package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shared semantic palette. Screens should use these tokens or MaterialTheme, never invent local palettes. */
internal object LoveUi {
    val Rose = Color(0xFFC6537B)
    val RoseDark = Color(0xFF963B60)
    val RoseAccent = Color(0xFFB85F80)
    val RoseSoft = Color(0xFFFBE8EF)
    val Lavender = Color(0xFFECE7F7)
    val LavenderInk = Color(0xFF51436D)
    val LavenderAccent = Color(0xFF8066B0)
    val Ink = Color(0xFF302936)
    val Muted = Color(0xFF716875)
    val MutedSoft = Color(0xFF807582)
    val MutedStrong = Color(0xFF756B78)
    val Canvas = Color(0xFFFFFAF7)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceSoft = Color(0xFFF7F1F4)
    val RoseTint = Color(0xFFFFEAF0)
    val SurfaceTint = Color(0xFFF1E8ED)
    val Outline = Color(0xFFE9DDE3)
    val Success = Color(0xFF28734B)
    val SuccessSoft = Color(0xFFE7F5EC)
    val Warning = Color(0xFF795500)
    val WarningSoft = Color(0xFFFFF4DB)
    val Error = Color(0xFFB33D55)
}

private val LoveMatchColors = lightColorScheme(
    primary = LoveUi.Rose,
    onPrimary = Color.White,
    primaryContainer = LoveUi.RoseSoft,
    onPrimaryContainer = LoveUi.RoseDark,
    secondary = Color(0xFF8872B5),
    onSecondary = Color.White,
    secondaryContainer = LoveUi.Lavender,
    onSecondaryContainer = LoveUi.LavenderInk,
    tertiary = Color(0xFFC18A68),
    onTertiary = Color.White,
    background = LoveUi.Canvas,
    onBackground = LoveUi.Ink,
    surface = LoveUi.Surface,
    onSurface = LoveUi.Ink,
    surfaceVariant = LoveUi.SurfaceSoft,
    onSurfaceVariant = LoveUi.Muted,
    outline = LoveUi.Outline,
    outlineVariant = Color(0xFFF0E7EB),
    error = LoveUi.Error,
    onError = Color.White
)

private val LoveMatchTypography = Typography().copy(
    displayLarge = Typography().displayLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.2).sp, lineHeight = 54.sp),
    headlineLarge = Typography().headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.7).sp, lineHeight = 38.sp),
    headlineMedium = Typography().headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.35).sp),
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = Typography().bodyLarge.copy(color = LoveUi.Ink, lineHeight = 26.sp),
    bodyMedium = Typography().bodyMedium.copy(color = LoveUi.Ink, lineHeight = 23.sp),
    bodySmall = Typography().bodySmall.copy(color = LoveUi.Muted, lineHeight = 19.sp),
    labelLarge = Typography().labelLarge.copy(fontWeight = FontWeight.SemiBold)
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
    MaterialTheme(colorScheme = LoveMatchColors, typography = LoveMatchTypography, shapes = LoveMatchShapes, content = content)
}

/** Standard page heading used by every feature area. */
@Composable
internal fun LoveScreenHeading(
    eyebrow: String,
    title: String,
    description: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            color = LoveUi.Lavender,
            contentColor = LoveUi.LavenderInk,
            shape = RoundedCornerShape(50.dp)
        ) {
            Row(
                Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✦", color = LoveUi.RoseAccent, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(6.dp))
                Text(
                    eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }
        }
        Text(
            title,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        if (!description.isNullOrBlank()) {
            Text(
                description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/** Standard elevated surface for content groups; consistent radius, border and spacing. */
@Composable
internal fun LoveContentCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        content = { Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content) }
    )
}
