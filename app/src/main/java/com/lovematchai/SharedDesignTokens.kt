package com.lovematchai

import androidx.compose.ui.text.font.FontFamily

/**
 * Immutable baseline tokens for the legacy forest presentation.
 * Theme 1 owns a separate token instance in the per-theme visual registry.
 */
internal data class SharedDesignTokens(
    val typography: SharedTypography,
    val spacing: SharedSpacingTokens,
    val corners: SharedCornerTokens
)

internal data class SharedTypography(
    val family: FontFamily,
    val display: Float,
    val headline: Float,
    val title: Float,
    val body: Float,
    val supporting: Float,
    val label: Float
)

internal data class SharedSpacingTokens(
    val unit: Float,
    val screen: Float,
    val section: Float,
    val card: Float
)

internal data class SharedCornerTokens(
    val control: Float,
    val card: Float,
    val feature: Float,
    val hero: Float
)

internal val SharedLoveDesignTokens = SharedDesignTokens(
    typography = SharedTypography(
        family = FontFamily.SansSerif,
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
        control = 12f,
        card = 20f,
        feature = 26f,
        hero = 30f
    )
)
