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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

internal object WorldThemeState {
    const val DEFAULT_THEME_ID = "theme1"
    private val theme1Definition = ThemeVisualDefinition(
        palette = theme1WorldPalette(),
        designTokens = theme1DesignTokens(),
        shapeStyle = "soft",
        navigationStyle = "focused",
        isEditorialShell = true
    )

    init {
        // Register before the first shell composition so the retained theme
        // never briefly renders through a legacy fallback path.
        ThemeLayoutCatalog.register("theme1", theme1LayoutDefinition())
        ThemePackageCatalog.register(
            ThemePackageDefinition(
                id = DEFAULT_THEME_ID,
                version = 1,
                displayName = "LOVE MATCH · 시그니처",
                description = "내장된 안전한 기본 테마 패키지",
                tokens = ThemePackageTokens(
                    palette = mapOf(
                        "primary" to "#31594A",
                        "primaryDark" to "#203F35",
                        "primarySoft" to "#E6EEE8",
                        "secondary" to "#B58A58",
                        "background" to "#F5F3EE",
                        "surface" to "#FFFEFC"
                    ),
                    typography = mapOf("family" to "sans"),
                    spacing = mapOf("unit" to 4f, "screen" to 20f, "section" to 24f, "card" to 18f),
                    shapes = mapOf("control" to 14f, "card" to 22f, "feature" to 28f, "hero" to 32f)
                )
            )
        )
    }

    // The server's administrator-selected theme is the only runtime source of truth.
    // Theme 1 is the safe initial value until the first server sync completes.
    private val activeThemeId = mutableStateOf(DEFAULT_THEME_ID)
    private val activeDefinition = mutableStateOf(theme1Definition)
    private val activePackage = mutableStateOf<ThemePackageDefinition?>(null)
    val activePackageDefinition: ThemePackageDefinition? get() = activePackage.value
    val structure: ThemeStructure get() = activePackage.value?.structure ?: ThemeStructure()
    val selectedId: String get() = activeThemeId.value
    val layoutId: String get() = selectedId
    val palette: WorldPalette get() = definitionFor(selectedId).palette
    val shapeStyle: String get() = definitionFor(selectedId).shapeStyle
    val navigationStyle: String get() = definitionFor(selectedId).navigationStyle
    val isEditorialShell: Boolean get() = definitionFor(selectedId).isEditorialShell
    val definition: SharedDesignTokens get() = definitionFor(selectedId).designTokens

    fun applyServerTheme(theme: JSONObject) {
        // Never partially activate a malformed manifest.
        val packageDefinition = ThemePackageParser.fromServerJson(theme) ?: return
        val themeId = packageDefinition.id
        val tokens = theme.optJSONObject("design_tokens") ?: JSONObject()
        val remotePalette = tokens.optJSONObject("palette") ?: JSONObject()
        val base = if (themeId == Theme2Design.ID) Theme2Design.palette else theme1Definition.palette
        fun color(key: String, fallback: Color): Color = runCatching {
            val hex = remotePalette.optString(key).removePrefix("#")
            require(hex.length == 6 || hex.length == 8)
            require(hex.all { it in "0123456789abcdefABCDEF" })
            val value = hex.toLong(16)
            Color(if (hex.length == 6) (0xFF000000L or value).toInt() else value.toInt())
        }.getOrDefault(fallback)
        val presentation = tokens.optJSONObject("presentation") ?: JSONObject()
        val style = presentation.optString("style", "editorial")
        val typography = tokens.optJSONObject("typography") ?: JSONObject()
        val spacing = tokens.optJSONObject("spacing") ?: JSONObject()
        val corners = tokens.optJSONObject("corners") ?: JSONObject()
        fun metric(source: JSONObject, key: String, fallback: Float, min: Float, max: Float): Float {
            val value = source.optDouble(key, fallback.toDouble()).toFloat()
            return value.takeIf { it.isFinite() && it in min..max } ?: fallback
        }
        val fontFamily = when (typography.optString("family", "sans").lowercase()) {
            "serif" -> FontFamily.Serif
            "monospace" -> FontFamily.Monospace
            else -> FontFamily.SansSerif
        }
        val baseTokens = if (themeId == Theme2Design.ID) Theme2Design.tokens else theme1Definition.designTokens
        val remoteDesignTokens = SharedDesignTokens(
            typography = SharedTypography(
                family = fontFamily,
                display = metric(typography, "display", baseTokens.typography.display, 20f, 64f),
                headline = metric(typography, "headline", baseTokens.typography.headline, 16f, 48f),
                title = metric(typography, "title", baseTokens.typography.title, 12f, 36f),
                body = metric(typography, "body", baseTokens.typography.body, 10f, 24f),
                supporting = metric(typography, "supporting", baseTokens.typography.supporting, 9f, 20f),
                label = metric(typography, "label", baseTokens.typography.label, 8f, 18f)
            ),
            spacing = SharedSpacingTokens(
                unit = metric(spacing, "unit", baseTokens.spacing.unit, 2f, 12f),
                screen = metric(spacing, "screen", baseTokens.spacing.screen, 8f, 40f),
                section = metric(spacing, "section", baseTokens.spacing.section, 8f, 48f),
                card = metric(spacing, "card", baseTokens.spacing.card, 4f, 36f)
            ),
            corners = SharedCornerTokens(
                control = metric(corners, "control", baseTokens.corners.control, 0f, 32f),
                card = metric(corners, "card", baseTokens.corners.card, 0f, 40f),
                feature = metric(corners, "feature", baseTokens.corners.feature, 0f, 48f),
                hero = metric(corners, "hero", baseTokens.corners.hero, 0f, 56f)
            )
        )
        val visualDefinition = ThemeVisualDefinition(
            palette = WorldPalette(
                primary = color("primary", base.primary),
                primaryDark = color("primaryDark", base.primaryDark),
                primarySoft = color("primarySoft", base.primarySoft),
                secondary = color("secondary", base.secondary),
                secondaryInk = color("secondaryInk", base.secondaryInk),
                background = color("background", base.background),
                surface = color("surface", base.surface),
                surfaceSoft = color("surfaceSoft", base.surfaceSoft),
                ink = color("ink", base.ink),
                muted = color("muted", base.muted),
                outline = color("outline", base.outline)
            ),
            designTokens = remoteDesignTokens,
            shapeStyle = presentation.optString("shape", "soft"),
            navigationStyle = presentation.optString("navigation", "focused"),
            isEditorialShell = style == "editorial"
        )
        ThemePackageCatalog.register(packageDefinition)
        Snapshot.withMutableSnapshot {
            activeDefinition.value = visualDefinition
            activePackage.value = packageDefinition
            activeThemeId.value = themeId
        }
    }

    fun definitionFor(themeId: String): ThemeVisualDefinition =
        if (themeId == selectedId) activeDefinition.value else if (themeId == Theme2Design.ID) ThemeVisualDefinition(Theme2Design.palette, Theme2Design.tokens, "soft", "focused", true) else theme1Definition
}

internal data class WorldPalette(
    val primary: Color, val primaryDark: Color, val primarySoft: Color,
    val secondary: Color, val secondaryInk: Color, val background: Color,
    val surface: Color, val surfaceSoft: Color, val ink: Color, val muted: Color, val outline: Color,
    val success: Color = Color(0xFF28734B), val successSoft: Color = Color(0xFFE7F5EC),
    val warning: Color = Color(0xFF795500), val warningSoft: Color = Color(0xFFFFF4DB),
    val error: Color = Color(0xFFB33D55), val scrim: Color = Color(0x990F1713)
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
    val activeShapes = Shapes(
        extraSmall = RoundedCornerShape(cornerTokens.control.dp),
        small = RoundedCornerShape(cornerTokens.control.dp),
        medium = RoundedCornerShape(cornerTokens.card.dp),
        large = RoundedCornerShape(cornerTokens.feature.dp),
        extraLarge = RoundedCornerShape(cornerTokens.hero.dp)
    )
    MaterialTheme(colorScheme = colors, typography = activeTypography, shapes = activeShapes, content = content)
}

@Composable
internal fun LoveScreenHeading(
    eyebrow: String, title: String, description: String? = null, modifier: Modifier = Modifier
) {
    if (Theme2Design.active) {
        Theme2FeatureHeader(title, description, modifier = modifier)
        return
    }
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
    ThemeScopedCard(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        content = { Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content) })
}
