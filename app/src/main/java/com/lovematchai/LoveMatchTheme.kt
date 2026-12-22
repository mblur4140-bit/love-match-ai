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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal object WorldThemeState {
    private val forestDefinition = ThemeVisualDefinition(
        palette = sharedWorldPalette(),
        designTokens = SharedLoveDesignTokens,
        shapeStyle = "rounded",
        navigationStyle = "standard",
        isEditorialShell = false
    )
    private val theme1Definition = ThemeVisualDefinition(
        palette = theme1WorldPalette(),
        designTokens = theme1DesignTokens(),
        shapeStyle = "soft",
        navigationStyle = "focused",
        isEditorialShell = true
    )
    private val catalog = ThemeVisualRegistry.Empty
        .withTheme("forest", forestDefinition)
        .withTheme("theme1", theme1Definition)

    init {
        // Register before the first shell composition so the retained theme
        // never briefly renders through a legacy fallback path.
        ThemeLayoutCatalog.register("theme1", theme1LayoutDefinition())
    }

    // Theme 1 is the retained product design. Other catalog entries can be
    // removed without mutating this immutable definition or its resources.
    val selectedId: String get() = "theme1"
    val layoutId: String get() = selectedId
    val palette: WorldPalette get() = definitionFor(selectedId).palette
    val shapeStyle: String get() = definitionFor(selectedId).shapeStyle
    val navigationStyle: String get() = definitionFor(selectedId).navigationStyle
    val isEditorialShell: Boolean get() = definitionFor(selectedId).isEditorialShell
    val definition: SharedDesignTokens get() = definitionFor(selectedId).designTokens

    fun definitionFor(themeId: String): ThemeVisualDefinition =
        catalog.definitionFor(themeId) ?: theme1Definition
}

internal data class WorldPalette(
    val primary: Color, val primaryDark: Color, val primarySoft: Color,
    val secondary: Color, val secondaryInk: Color, val background: Color,
    val surface: Color, val surfaceSoft: Color, val ink: Color, val muted: Color, val outline: Color,
    val success: Color = Color(0xFF28734B), val successSoft: Color = Color(0xFFE7F5EC),
    val warning: Color = Color(0xFF795500), val warningSoft: Color = Color(0xFFFFF4DB),
    val error: Color = Color(0xFFB33D55), val scrim: Color = Color(0x990F1713)
)

private fun sharedWorldPalette() = WorldPalette(
    primary = Color(0xFF8A766B),
    primaryDark = Color(0xFF5C5149),
    primarySoft = Color(0xFFECEDE4),
    secondary = Color(0xFF718779),
    secondaryInk = Color(0xFF40574B),
    background = Color(0xFFF7F5EE),
    surface = Color(0xFFFFFEF9),
    surfaceSoft = Color(0xFFF0F0E7),
    ink = Color(0xFF343A34),
    muted = Color(0xFF6C746B),
    outline = Color(0xFFE0E1D6)
)

private fun theme1WorldPalette() = WorldPalette(
    primary = Color(0xFF31594A),
    primaryDark = Color(0xFF203F35),
    primarySoft = Color(0xFFE6EEE8),
    secondary = Color(0xFFB58A58),
    secondaryInk = Color(0xFF5C4630),
    background = Color(0xFFF5F3EE),
    surface = Color(0xFFFFFEFC),
    surfaceSoft = Color(0xFFECEAE3),
    ink = Color(0xFF202A26),
    muted = Color(0xFF68716B),
    outline = Color(0xFFE2E0D8)
)

private fun theme1DesignTokens() = SharedDesignTokens(
    typography = SharedTypography(
        family = androidx.compose.ui.text.font.FontFamily.SansSerif,
        display = 34f,
        headline = 27f,
        title = 19f,
        body = 15f,
        supporting = 13f,
        label = 11f
    ),
    spacing = SharedSpacingTokens(
        unit = 4f,
        screen = 20f,
        section = 24f,
        card = 18f
    ),
    corners = SharedCornerTokens(
        control = 14f,
        card = 22f,
        feature = 28f,
        hero = 32f
    )
)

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
    val visualDefinition = WorldThemeState.definitionFor(themeId)
    val p = visualDefinition.palette
    val colors = androidx.compose.material3.lightColorScheme(
        primary = p.primary, onPrimary = Color.White, primaryContainer = p.primarySoft, onPrimaryContainer = p.primaryDark,
        secondary = p.secondary, onSecondary = Color.White, secondaryContainer = p.secondary.copy(alpha = .16f),
        onSecondaryContainer = p.secondaryInk, tertiary = p.secondary, onTertiary = Color.White,
        background = p.background, onBackground = p.ink, surface = p.surface, onSurface = p.ink,
        surfaceVariant = p.surfaceSoft, onSurfaceVariant = p.muted, outline = p.outline,
        outlineVariant = p.outline.copy(alpha = .6f), error = p.error, onError = Color.White
    )
    val typeScale = visualDefinition.designTokens.typography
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
    val cornerTokens = visualDefinition.designTokens.corners
    val activeShapes = when (visualDefinition.shapeStyle) {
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
