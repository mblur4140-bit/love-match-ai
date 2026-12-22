package com.lovematchai

/**
 * Immutable per-theme visual configuration. A theme owns its palette, tokens,
 * and presentation policy as one value so editing/removing another entry cannot
 * mutate any part of this definition.
 */
internal data class ThemeVisualDefinition(
    val palette: WorldPalette,
    val designTokens: SharedDesignTokens,
    val shapeStyle: String,
    val navigationStyle: String,
    val isEditorialShell: Boolean
)

internal class ThemeVisualRegistry private constructor(
    private val definitions: Map<String, ThemeVisualDefinition>
) {
    fun withTheme(themeId: String, definition: ThemeVisualDefinition): ThemeVisualRegistry {
        require(themeId.isNotBlank()) { "themeId must not be blank" }
        return ThemeVisualRegistry(definitions + (themeId to definition))
    }

    fun withoutTheme(themeId: String): ThemeVisualRegistry =
        ThemeVisualRegistry(definitions - themeId)

    fun definitionFor(themeId: String): ThemeVisualDefinition? = definitions[themeId]

    fun containsTheme(themeId: String): Boolean = definitions.containsKey(themeId)

    companion object {
        val Empty = ThemeVisualRegistry(emptyMap())
    }
}
