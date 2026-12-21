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


/**
 * Semantic art direction for every game-world visualization.
 * Screen components consume roles, never another theme's raw hex values.
 */
internal data class WorldVisualPalette(
    val skyTop: Color, val skyMid: Color, val horizon: Color,
    val farLand: Color, val nearLand: Color, val canopy: Color, val canopyDeep: Color,
    val trail: Color, val cave: Color, val caveRim: Color, val glowA: Color, val glowB: Color,
    val hudPanel: Color, val hudPanelAlt: Color, val hudBorder: Color,
    val title: Color, val body: Color, val accent: Color, val accentAlt: Color,
    val hpTrack: Color, val hpFill: Color, val xpTrack: Color, val xpFill: Color,
    val portalCave: Color, val portalRomance: Color, val portalLab: Color, val portalArchive: Color,
    val questPanel: Color, val questPanelAlt: Color, val questBorder: Color,
    val questText: Color, val questMuted: Color, val questOption: Color, val questOptionSelected: Color,
    val success: Color, val warning: Color, val heart: Color, val heartMuted: Color,
    val romancePanel: Color, val romanceCard: Color, val romanceBorder: Color,
    val romanceText: Color, val romanceMuted: Color
)

internal object WorldVisuals {
    val palette: WorldVisualPalette
        get() = when (WorldThemeState.selectedId) {
            "garden" -> WorldVisualPalette(
                Color(0xFF344A45), Color(0xFF718A76), Color(0xFFC8AD91),
                Color(0xFF718A76), Color(0xFF405C4B), Color(0xFF294A3A), Color(0xFF203C31),
                Color(0xFFD9BE9B), Color(0xFF263B3A), Color(0xFFB5C7B1), Color(0xFFFFD9B4), Color(0xFFF4B7C3),
                Color(0xE94A373C), Color(0xD95A4845), Color(0xFFE5C8B9),
                Color(0xFFFFF0E8), Color(0xFFE9DCD4), Color(0xFFFFC2CF), Color(0xFFC3D7B8),
                Color(0xFF593B45), Color(0xFFE45B70), Color(0xFF40564D), Color(0xFF9DBB91),
                Color(0xFF9C8A78), Color(0xFFE79BAE), Color(0xFF9EBB8D), Color(0xFFD8B58B),
                Color(0xFF3F4B45), Color(0xFF536458), Color(0xFFE3C4B2),
                Color(0xFFFFF4E9), Color(0xFFE4D9D0), Color(0xFF465A4C), Color(0xFF8C6570),
                Color(0xFFB5D7B2), Color(0xFFE6A65F), Color(0xFFE96D82), Color(0xFF89968A),
                Color(0xE96B4656), Color(0xFFF9ECE7), Color(0xFFFFC5D1), Color(0xFFFFF3EC), Color(0xFFE8D5D0)
            )
            "moon" -> WorldVisualPalette(
                Color(0xFF171C45), Color(0xFF394A86), Color(0xFF778AB8),
                Color(0xFF465B88), Color(0xFF26365E), Color(0xFF1B2B51), Color(0xFF111E3F),
                Color(0xFFB7A9D9), Color(0xFF171D35), Color(0xFF7B9DBB), Color(0xFF9CE8F0), Color(0xFFC9B8FF),
                Color(0xE91C2348), Color(0xD92A3561), Color(0xFF899CCB),
                Color(0xFFF0F2FF), Color(0xFFD4DCF4), Color(0xFFB9DFFF), Color(0xFFA7F0E6),
                Color(0xFF542D55), Color(0xFFFF6C91), Color(0xFF243A68), Color(0xFF70D7E8),
                Color(0xFF8DC9E8), Color(0xFFE3A6F5), Color(0xFF70D7D0), Color(0xFFFFD58A),
                Color(0xFF202A55), Color(0xFF2B3968), Color(0xFF9DADE0),
                Color(0xFFF0F3FF), Color(0xFFCFD9F2), Color(0xFF27365F), Color(0xFF5365A1),
                Color(0xFF91E3C2), Color(0xFFFFC078), Color(0xFFFF739F), Color(0xFF64749C),
                Color(0xE92B2A62), Color(0xFFEBEDFF), Color(0xFFA8B7F0), Color(0xFFF5F3FF), Color(0xFFD5D5EF)
            )
            "atelier" -> WorldVisualPalette(
                Color(0xFF24262B), Color(0xFF55565A), Color(0xFF9B9488),
                Color(0xFF77756F), Color(0xFF45464A), Color(0xFF303136), Color(0xFF202125),
                Color(0xFFD0C5B2), Color(0xFF1D2025), Color(0xFFB7AEA0), Color(0xFFE5D8C3), Color(0xFFCE604B),
                Color(0xE927282B), Color(0xD93A3B3F), Color(0xFFC4513D),
                Color(0xFFFFFCF5), Color(0xFFE0DDD5), Color(0xFFE16A53), Color(0xFFD1C6B5),
                Color(0xFF552C2B), Color(0xFFE05A4A), Color(0xFF414247), Color(0xFFB9B5AC),
                Color(0xFF8D9699), Color(0xFFC4513D), Color(0xFF9A9B91), Color(0xFFB6A58B),
                Color(0xFF292A2E), Color(0xFF393A3F), Color(0xFFC4513D),
                Color(0xFFFFFCF7), Color(0xFFD8D4CC), Color(0xFF3C3D42), Color(0xFF6B443E),
                Color(0xFF8AA58F), Color(0xFFD5A15E), Color(0xFFD75B55), Color(0xFF777A7C),
                Color(0xE9343438), Color(0xFFF6F3ED), Color(0xFFC4513D), Color(0xFF292A2E), Color(0xFF77736D)
            )
            "afterglow" -> WorldVisualPalette(
                Color(0xFF292039), Color(0xFF65506C), Color(0xFFB18B8A),
                Color(0xFF715C70), Color(0xFF49394F), Color(0xFF35283D), Color(0xFF281E32),
                Color(0xFFD0B39A), Color(0xFF241D2C), Color(0xFFB49BAF), Color(0xFFF2C6A4), Color(0xFFE7A5B5),
                Color(0xE9342938), Color(0xD94B3849), Color(0xFFC69A8B),
                Color(0xFFFFF2E9), Color(0xFFE4D4D6), Color(0xFFF0BEA0), Color(0xFFD7B7D6),
                Color(0xFF58313D), Color(0xFFE46A78), Color(0xFF403448), Color(0xFFD0A184),
                Color(0xFF9A829B), Color(0xFFE5A0B8), Color(0xFFC19A9E), Color(0xFFE9C49B),
                Color(0xFF3B2E43), Color(0xFF514052), Color(0xFFC99A8B),
                Color(0xFFFFF3ED), Color(0xFFE3D4D8), Color(0xFF49384F), Color(0xFF79566D),
                Color(0xFFA8C7AE), Color(0xFFE6AD72), Color(0xFFE36E83), Color(0xFF827384),
                Color(0xE94D3548), Color(0xFFF8ECE9), Color(0xFFE3B0B5), Color(0xFFFFF3EF), Color(0xFFE2D2D8)
            )
            else -> WorldVisualPalette(
                Color(0xFF182F42), Color(0xFF496B68), Color(0xFF9A9A78),
                Color(0xFF405C57), Color(0xFF294A3C), Color(0xFF18382F), Color(0xFF1D4034),
                Color(0xFFC8B58A), Color(0xFF17242B), Color(0xFF8CA4A0), Color(0xFFB7D8F4), Color(0xFFFFD2E6),
                Color(0xE923302F), Color(0xB92A3C36), Color(0xFFFFD995),
                Color(0xFFFFF0C8), Color(0xFFE3EAD8), Color(0xFFFFD99C), Color(0xFFB7D8F4),
                Color(0xFF452B32), Color(0xFFE45B68), Color(0xFF263B55), Color(0xFF63BDE0),
                Color(0xFF9FC5DB), Color(0xFFFFA9D0), Color(0xFFB8D9A7), Color(0xFFFFD28D),
                Color(0xFF2B3F51), Color(0xFF354C5C), Color(0xFFFFD99C),
                Color(0xFFFFE5B5), Color(0xFFD5E0E8), Color(0xFF263A49), Color(0xFF84684C),
                Color(0xFFBFE3C0), Color(0xFFFFB8BE), Color(0xFFFF6B78), Color(0xFF82909A),
                Color(0xE64B294B), Color(0xFFEAFBF4F8), Color(0xFFFFC1DC), Color(0xFFFFF0F6), Color(0xFFECC5D9)
            )
        }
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
