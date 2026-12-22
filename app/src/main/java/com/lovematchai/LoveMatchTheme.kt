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
import org.json.JSONObject

internal object WorldThemeState {
    // One atomic immutable snapshot prevents mixed palette/assets/layout during theme swaps.
    private var current by mutableStateOf(
        ThemeDefinition.fromServer("forest", 1L, null, null, knownWorldPalette("forest"))
    )
    val selectedId: String get() = current.id
    /** Stable per-theme renderer namespace; visual token edits cannot mutate this identity. */
    val layoutId: String get() = current.layoutId
    val palette: WorldPalette get() = current.palette
    val shapeStyle: String get() = current.shape
    val visualStyle: String get() = current.style
    val motionStyle: String get() = current.motion
    val navigationStyle: String get() = current.navigation
    val shellStyle: String get() = current.shell
    // Keep the legacy Theme 1 shell bound to Theme 1 only. The server-controlled
    // presentation.shell token remains descriptive and cannot re-route other themes.
    val isEditorialShell: Boolean get() = ThemeLayoutRegistry.resolve(current.layoutId).isTheme1
    val definition: ThemeDefinition get() = current

    fun update(
        id: String,
        designTokens: JSONObject? = null,
        assetManifest: JSONObject? = null,
        version: Long = 0L
    ) {
        // The visual theme catalog is retired from runtime rendering.
        // Keep the server metadata untouched, but render every member with one
        // stable built-in world design so remote theme changes cannot reroute UI.
        current = ThemeDefinition.fromServer(
            "forest",
            1L,
            null,
            null,
            knownWorldPalette("forest")
        )
    }

    fun asset(role: String): String? = current.asset(role)
}

internal data class WorldPalette(
    val primary: Color, val primaryDark: Color, val primarySoft: Color,
    val secondary: Color, val secondaryInk: Color, val background: Color,
    val surface: Color, val surfaceSoft: Color, val ink: Color, val muted: Color, val outline: Color,
    val success: Color = Color(0xFF28734B), val successSoft: Color = Color(0xFFE7F5EC),
    val warning: Color = Color(0xFF795500), val warningSoft: Color = Color(0xFFFFF4DB),
    val error: Color = Color(0xFFB33D55), val scrim: Color = Color(0x990F1713)
)

private fun knownWorldPalette(id: String) = when (id) {
    "garden" -> WorldPalette(Color(0xFF9B6C65), Color(0xFF704943), Color(0xFFF7E9DF),
        Color(0xFF9B8769), Color(0xFF574A3B), Color(0xFFFFF8F0), Color(0xFFFFFCF8),
        Color(0xFFF8EEE5), Color(0xFF392F2A), Color(0xFF786B62), Color(0xFFE9D9CC))
    "moon" -> WorldPalette(Color(0xFF637A9D), Color(0xFF3C5276), Color(0xFFE8EDF5),
        Color(0xFF9185A8), Color(0xFF514965), Color(0xFFF5F6FA), Color(0xFFFCFCFF),
        Color(0xFFEEF0F7), Color(0xFF2D3443), Color(0xFF697184), Color(0xFFDCE1EB))
    "atelier" -> WorldPalette(Color(0xFF3F5965), Color(0xFF243B46), Color(0xFFE2EAEC),
        Color(0xFFB28C64), Color(0xFF5B4634), Color(0xFFF1F3F2), Color(0xFFFFFFFF),
        Color(0xFFE8ECEB), Color(0xFF273238), Color(0xFF69777B), Color(0xFFD3DCDD))
    "afterglow" -> WorldPalette(Color(0xFF874A59), Color(0xFF592D3B), Color(0xFFF1E1E5),
        Color(0xFFB18A68), Color(0xFF5C4738), Color(0xFFFAF4F1), Color(0xFFFFFCFA),
        Color(0xFFF2E8E3), Color(0xFF3D2B31), Color(0xFF806D70), Color(0xFFE8D9D7))
    "pixel" -> WorldPalette(Color(0xFFFFB84D), Color(0xFFB96C2B), Color(0xFF493A5A),
        Color(0xFF62D8D0), Color(0xFF173F50), Color(0xFF11182F), Color(0xFF202A49),
        Color(0xFF2B3658), Color(0xFFF5F2E9), Color(0xFFB9C7DE), Color(0xFF56658A))
    "theme1" -> WorldPalette(Color(0xFF31594A), Color(0xFF203F35), Color(0xFFE6EEE8),
        Color(0xFFB58A58), Color(0xFF5C4630), Color(0xFFF5F3EE), Color(0xFFFFFEFC),
        Color(0xFFECEAE3), Color(0xFF202A26), Color(0xFF68716B), Color(0xFFE2E0D8))
    "starlight" -> WorldPalette(Color(0xFF315FD4), Color(0xFF183B9A), Color(0xFFE8EEFF),
        Color(0xFFB66BEA), Color(0xFF603B8A), Color(0xFFF3F5FF), Color(0xFFFFFCFF),
        Color(0xFFF0E9FF), Color(0xFF29264A), Color(0xFF716B91), Color(0xFFDAD6F0))
    "celestial" -> WorldPalette(Color(0xFFFFD66E), Color(0xFF273FC1), Color(0xFFFFF4FF),
        Color(0xFFFF6DB7), Color(0xFF8D35C5), Color(0xFFF9F5FF), Color(0xFFFFFCFF),
        Color(0xFFF0E9FF), Color(0xFF22285D), Color(0xFF686D9E), Color(0xFFD5D8FF))
    else -> WorldPalette(Color(0xFF8A766B), Color(0xFF5C5149), Color(0xFFECEDE4),
        Color(0xFF718779), Color(0xFF40574B), Color(0xFFF7F5EE), Color(0xFFFFFEF9),
        Color(0xFFF0F0E7), Color(0xFF343A34), Color(0xFF6C746B), Color(0xFFE0E1D6))
}

internal object LoveUi {
    private val palette get() = WorldThemeState.palette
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
    val Success get() = palette.success
    val SuccessSoft get() = palette.successSoft
    val Warning get() = palette.warning
    val WarningSoft get() = palette.warningSoft
    val Error get() = palette.error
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
    val p = WorldThemeState.palette
    val colors = androidx.compose.material3.lightColorScheme(
        primary = p.primary, onPrimary = Color.White, primaryContainer = p.primarySoft, onPrimaryContainer = p.primaryDark,
        secondary = p.secondary, onSecondary = Color.White, secondaryContainer = p.secondary.copy(alpha = .16f),
        onSecondaryContainer = p.secondaryInk, tertiary = p.secondary, onTertiary = Color.White,
        background = p.background, onBackground = p.ink, surface = p.surface, onSurface = p.ink,
        surfaceVariant = p.surfaceSoft, onSurfaceVariant = p.muted, outline = p.outline,
        outlineVariant = p.outline.copy(alpha = .6f), error = LoveUi.Error, onError = Color.White
    )
    val typeScale = WorldThemeState.definition.typography
    val activeTypography = LoveMatchTypography.copy(
        displayLarge = LoveMatchTypography.displayLarge.copy(fontFamily = typeScale.family, fontSize = typeScale.display.sp),
        headlineLarge = LoveMatchTypography.headlineLarge.copy(fontFamily = typeScale.family, fontSize = typeScale.headline.sp),
        headlineMedium = LoveMatchTypography.headlineMedium.copy(fontFamily = typeScale.family, fontSize = (typeScale.headline - 2f).sp),
        titleLarge = LoveMatchTypography.titleLarge.copy(fontFamily = typeScale.family, fontSize = typeScale.title.sp),
        bodyLarge = LoveMatchTypography.bodyLarge.copy(fontFamily = typeScale.family, fontSize = (typeScale.body + 1f).sp),
        bodyMedium = LoveMatchTypography.bodyMedium.copy(fontFamily = typeScale.family, fontSize = typeScale.body.sp),
        bodySmall = LoveMatchTypography.bodySmall.copy(fontFamily = typeScale.family, fontSize = typeScale.supporting.sp),
        labelLarge = LoveMatchTypography.labelLarge.copy(fontFamily = typeScale.family, fontSize = typeScale.body.sp),
        labelMedium = LoveMatchTypography.labelMedium.copy(fontFamily = typeScale.family, fontSize = typeScale.supporting.sp),
        labelSmall = LoveMatchTypography.labelSmall.copy(fontFamily = typeScale.family, fontSize = typeScale.label.sp)
    )
    val cornerTokens = WorldThemeState.definition.corners
    val activeShapes = when (WorldThemeState.shapeStyle) {
        "pixel" -> Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(7.dp),
            medium = RoundedCornerShape(9.dp),
            large = RoundedCornerShape(11.dp),
            extraLarge = RoundedCornerShape(14.dp)
        )
        "square" -> Shapes(
            extraSmall = RoundedCornerShape(0.dp),
            small = RoundedCornerShape(2.dp),
            medium = RoundedCornerShape(4.dp),
            large = RoundedCornerShape(6.dp),
            extraLarge = RoundedCornerShape(8.dp)
        )
        else -> Shapes(
            extraSmall = RoundedCornerShape(cornerTokens.control.dp),
            small = RoundedCornerShape(cornerTokens.control.dp),
            medium = RoundedCornerShape(cornerTokens.card.dp),
            large = RoundedCornerShape(cornerTokens.feature.dp),
            extraLarge = RoundedCornerShape(cornerTokens.hero.dp)
        )
    }
    MaterialTheme(colorScheme = colors, typography = activeTypography, shapes = activeShapes, content = content)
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
