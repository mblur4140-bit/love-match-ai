package com.lovematchai

import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import org.json.JSONObject

/**
 * Immutable, versioned design package for one theme.
 *
 * A theme is parsed into a complete snapshot before it becomes active. No theme
 * stores mutable references to another theme, and assets are namespaced by ID.
 */
internal data class ThemeDefinition(
    val id: String,
    val version: Long,
    val schemaVersion: Int,
    /** Stable renderer namespace derived from the theme identity, never from mutable style tokens. */
    val layoutId: String,
    val palette: WorldPalette,
    val style: String,
    val shell: String,
    val shape: String,
    val motion: String,
    val navigation: String,
    val typography: ThemeTypography,
    val spacing: ThemeSpacing,
    val corners: ThemeCorners,
    val assets: Map<String, String>
) {
    fun asset(role: String): String? = assets[role]

    companion object {
        fun fromServer(
            id: String,
            version: Long,
            tokens: JSONObject?,
            manifest: JSONObject?,
            fallback: WorldPalette
        ): ThemeDefinition {
            val safeId = id.trim().takeIf { it.matches(Regex("^[a-z0-9][a-z0-9_-]{1,63}$")) } ?: "forest"
            val paletteJson = tokens?.optJSONObject("palette")
            val presentation = tokens?.optJSONObject("presentation")
            val typographyJson = tokens?.optJSONObject("typography")
            val spacingJson = tokens?.optJSONObject("spacing")
            val cornersJson = tokens?.optJSONObject("corners")

            fun color(key: String, default: Color): Color {
                val raw = paletteJson?.optString(key).orEmpty()
                return runCatching { Color(AndroidColor.parseColor(raw)) }.getOrDefault(default)
            }
            fun dimension(json: JSONObject?, key: String, default: Float, min: Float, max: Float): Float {
                val value = json?.optDouble(key, default.toDouble())?.toFloat() ?: default
                return value.takeIf { it.isFinite() && it in min..max } ?: default
            }
            val palette = WorldPalette(
                color("primary", fallback.primary), color("primaryDark", fallback.primaryDark),
                color("primarySoft", fallback.primarySoft), color("secondary", fallback.secondary),
                color("secondaryInk", fallback.secondaryInk), color("background", fallback.background),
                color("surface", fallback.surface), color("surfaceSoft", fallback.surfaceSoft),
                color("ink", fallback.ink), color("muted", fallback.muted), color("outline", fallback.outline),
                color("success", fallback.success), color("successSoft", fallback.successSoft),
                color("warning", fallback.warning), color("warningSoft", fallback.warningSoft),
                color("error", fallback.error), color("scrim", fallback.scrim)
            )
            val safeAssets = buildMap {
                manifest?.keys()?.forEach { role ->
                    val path = manifest.optString(role)
                    if (role.matches(Regex("^[a-z][a-z0-9_]{1,47}$")) &&
                        path.startsWith("themes/$safeId/") && !path.contains("..")) {
                        put(role, path)
                    }
                }
            }
            return ThemeDefinition(
                id = safeId,
                version = version.coerceAtLeast(0),
                schemaVersion = (tokens?.optInt("schema_version", 1) ?: 1).coerceIn(1, 100),
                // Layout ownership is identity-bound: editing one theme's presentation tokens
                // must never switch another theme into its renderer.
                layoutId = safeId,
                palette = palette,
                style = presentation?.optString("style")?.takeIf { it in setOf("editorial", "fantasy", "minimal", "playful") } ?: "fantasy",
                shell = presentation?.optString("shell")?.takeIf { it in setOf("classic", "editorial") }
                    ?: if (safeId == "theme1") "editorial" else "classic",
                shape = presentation?.optString("shape")?.takeIf { it in setOf("rounded", "soft", "square", "pixel") }
                    ?: if (safeId == "pixel") "pixel" else "rounded",
                motion = presentation?.optString("motion")?.takeIf { it in setOf("none", "minimal", "standard", "expressive") } ?: "standard",
                navigation = presentation?.optString("navigation")?.takeIf { it in setOf("standard", "focused", "compact", "floating") } ?: "standard",
                typography = ThemeTypography(
                    family = when (typographyJson?.optString("family")?.lowercase()) {
                        "serif" -> FontFamily.Serif
                        "monospace" -> FontFamily.Monospace
                        "cursive" -> FontFamily.Cursive
                        else -> FontFamily.SansSerif
                    },
                    display = dimension(typographyJson, "display", 34f, 24f, 52f),
                    headline = dimension(typographyJson, "headline", 27f, 18f, 40f),
                    title = dimension(typographyJson, "title", 19f, 14f, 30f),
                    body = dimension(typographyJson, "body", 15f, 12f, 22f),
                    supporting = dimension(typographyJson, "supporting", 13f, 10f, 18f),
                    label = dimension(typographyJson, "label", 11f, 9f, 16f)
                ),
                spacing = ThemeSpacing(
                    unit = dimension(spacingJson, "unit", 4f, 2f, 8f),
                    screen = dimension(spacingJson, "screen", 20f, 12f, 40f),
                    section = dimension(spacingJson, "section", 24f, 12f, 48f),
                    card = dimension(spacingJson, "card", 18f, 8f, 32f)
                ),
                corners = ThemeCorners(
                    control = dimension(cornersJson, "control", 12f, 0f, 32f),
                    card = dimension(cornersJson, "card", 20f, 0f, 40f),
                    feature = dimension(cornersJson, "feature", 26f, 0f, 48f),
                    hero = dimension(cornersJson, "hero", 30f, 0f, 56f)
                ),
                assets = safeAssets
            )
        }
    }
}

internal data class ThemeTypography(
    val family: FontFamily,
    val display: Float, val headline: Float, val title: Float,
    val body: Float, val supporting: Float, val label: Float
)
internal data class ThemeSpacing(
    val unit: Float, val screen: Float, val section: Float, val card: Float
)
internal data class ThemeCorners(
    val control: Float, val card: Float, val feature: Float, val hero: Float
)
