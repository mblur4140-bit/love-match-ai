package com.lovematchai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal object WorldThemeState {
    var selectedId by mutableStateOf("forest")
        private set
    fun update(id: String) { selectedId = id.takeIf { it in setOf("forest", "garden", "moon") } ?: "forest" }
}

private data class WorldPalette(
    val primary: Color, val primaryDark: Color, val primarySoft: Color,
    val secondary: Color, val secondaryInk: Color, val background: Color,
    val surface: Color, val surfaceSoft: Color, val ink: Color, val muted: Color, val outline: Color
)

private fun worldPalette(id: String) = when (id) {
    "garden" -> WorldPalette(Color(0xFF9B6C65), Color(0xFF704943), Color(0xFFF7E9DF),
        Color(0xFF9B8769), Color(0xFF574A3B), Color(0xFFFFF8F0), Color(0xFFFFFCF8),
        Color(0xFFF8EEE5), Color(0xFF392F2A), Color(0xFF786B62), Color(0xFFE9D9CC))
    "moon" -> WorldPalette(Color(0xFF637A9D), Color(0xFF3C5276), Color(0xFFE8EDF5),
        Color(0xFF9185A8), Color(0xFF514965), Color(0xFFF5F6FA), Color(0xFFFCFCFF),
        Color(0xFFEEF0F7), Color(0xFF2D3443), Color(0xFF697184), Color(0xFFDCE1EB))
    else -> WorldPalette(
        primary = Color(0xFF52745C), primaryDark = Color(0xFF294A37), primarySoft = Color(0xFFE3EBDD),
        secondary = Color(0xFFB58A4A), secondaryInk = Color(0xFF604820),
        background = Color(0xFFF5F1E5), surface = Color(0xFFFFFCF4), surfaceSoft = Color(0xFFECE8D9),
        ink = Color(0xFF2D3C31), muted = Color(0xFF687365), outline = Color(0xFFD8D1BD)
    )
}

internal object LoveUi {
    private val palette get() = worldPalette(WorldThemeState.selectedId)
    val Rose get() = palette.primary
    val RoseDark get() = palette.primaryDark
    val RoseAccent get() = palette.primary
    val RoseSoft get() = palette.primarySoft
    val Lavender get() = palette.secondary.copy(alpha = .14f)
    val LavenderInk get() = palette.secondaryInk
    val LavenderAccent get() = palette.secondary
    val SecondaryText get() = palette.secondaryInk
    val Ink get() = palette.ink
    val Muted get() = palette.muted
    val MutedSoft get() = palette.muted
    val MutedStrong get() = palette.muted
    val Canvas get() = palette.background
    val Surface get() = palette.surface
    val SurfaceSoft get() = palette.surfaceSoft
    val RoseTint get() = palette.primarySoft
    val SurfaceTint get() = palette.surfaceSoft
    val Outline get() = palette.outline
    val Success = Color(0xFF28734B)
    val SuccessSoft = Color(0xFFE7F5EC)
    val Warning = Color(0xFF795500)
    val WarningSoft = Color(0xFFFFF4DB)
    val Error = Color(0xFFB33D55)
}

private val LoveMatchTypography = Typography().copy(
    displayLarge = Typography().displayLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.2).sp, lineHeight = 54.sp),
    headlineLarge = Typography().headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.7).sp, lineHeight = 38.sp),
    headlineMedium = Typography().headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.35).sp),
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = Typography().bodyLarge.copy(lineHeight = 26.sp),
    bodyMedium = Typography().bodyMedium.copy(lineHeight = 23.sp),
    bodySmall = Typography().bodySmall.copy(fontSize = 13.sp, lineHeight = 20.sp),
    labelLarge = Typography().labelLarge.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = Typography().labelMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = Typography().labelSmall.copy(fontSize = 12.sp, lineHeight = 16.sp)
)

private val LoveMatchShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LoveMatchTheme(themeId: String = WorldThemeState.selectedId, content: @Composable () -> Unit) {
    val p = worldPalette(themeId)
    val colors = androidx.compose.material3.lightColorScheme(
        primary = p.primary, onPrimary = Color.White, primaryContainer = p.primarySoft, onPrimaryContainer = p.primaryDark,
        secondary = p.secondary, onSecondary = Color.White, secondaryContainer = p.secondary.copy(alpha = .16f),
        onSecondaryContainer = p.secondaryInk, tertiary = Color(0xFFC5A47C), onTertiary = Color.White,
        background = p.background, onBackground = p.ink, surface = p.surface, onSurface = p.ink,
        surfaceVariant = p.surfaceSoft, onSurfaceVariant = p.muted, outline = p.outline,
        outlineVariant = p.outline.copy(alpha = .6f), error = LoveUi.Error, onError = Color.White
    )
    MaterialTheme(colorScheme = colors, typography = LoveMatchTypography, shapes = LoveMatchShapes, content = content)
}

@Composable
internal fun LoveScreenHeading(
    eyebrow: String, title: String, description: String? = null, modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(color = LoveUi.Lavender, contentColor = LoveUi.LavenderInk, shape = RoundedCornerShape(50.dp)) {
            Row(Modifier.padding(horizontal = 11.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("✦", color = LoveUi.RoseAccent, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(6.dp))
                Text(eyebrow.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            }
        }
        Text(title, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
        if (!description.isNullOrBlank()) Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun LoveContentCard(modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        content = { Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content) })
}
