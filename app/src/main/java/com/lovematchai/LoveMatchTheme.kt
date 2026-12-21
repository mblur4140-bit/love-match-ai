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
    fun update(id: String) { selectedId = id.takeIf { it in setOf("forest", "garden", "moon", "atelier", "afterglow") } ?: "forest" }
}

private data class WorldPalette(
    val primary: Color, val primaryDark: Color, val primarySoft: Color,
    val secondary: Color, val secondaryInk: Color, val background: Color,
    val surface: Color, val surfaceSoft: Color, val ink: Color, val muted: Color, val outline: Color
)

private fun worldPalette(id: String) = when (id) {
    "garden" -> WorldPalette(Color(0xFF9C565D), Color(0xFF713B43), Color(0xFFF8E5E3),
        Color(0xFF5E785F), Color(0xFF354D3B), Color(0xFFFFF8F1), Color(0xFFFFFDF9),
        Color(0xFFF0F2E8), Color(0xFF3A3731), Color(0xFF77756A), Color(0xFFE7DDD0))
    "moon" -> WorldPalette(Color(0xFF5B4BC4), Color(0xFF352A82), Color(0xFFEAE7FF),
        Color(0xFF008F9C), Color(0xFF064C54), Color(0xFFF4F5FF), Color(0xFFFFFFFF),
        Color(0xFFE9EEFA), Color(0xFF252544), Color(0xFF656783), Color(0xFFD8D9EF))
    "atelier" -> WorldPalette(Color(0xFF292A2E), Color(0xFF151619), Color(0xFFE8E7E3),
        Color(0xFFC4513D), Color(0xFF783326), Color(0xFFF2F0EB), Color(0xFFFFFEFA),
        Color(0xFFE8E5DE), Color(0xFF27272A), Color(0xFF69676A), Color(0xFFD8D4CC))
    "afterglow" -> WorldPalette(Color(0xFF49334F), Color(0xFF2B1D32), Color(0xFFF0E7F0),
        Color(0xFFB17B62), Color(0xFF624333), Color(0xFFF7F2F0), Color(0xFFFFFCFA),
        Color(0xFFEEE5E2), Color(0xFF302832), Color(0xFF756B73), Color(0xFFDED2D6))
    else -> WorldPalette(Color(0xFF8A766B), Color(0xFF5C5149), Color(0xFFECEDE4),
        Color(0xFF718779), Color(0xFF40574B), Color(0xFFF7F5EE), Color(0xFFFFFEF9),
        Color(0xFFF0F0E7), Color(0xFF343A34), Color(0xFF6C746B), Color(0xFFE0E1D6))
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
    bodySmall = Typography().bodySmall.copy(lineHeight = 19.sp),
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
