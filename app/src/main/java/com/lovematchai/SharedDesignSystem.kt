package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shared tokens used by the single LOVE MATCH design system. */
internal object SharedPalette {
    val Canvas get() = LoveUi.Canvas
    val Surface get() = LoveUi.Surface
    val SurfaceMuted get() = LoveUi.SurfaceSoft
    val Ink get() = LoveUi.Ink
    val InkMuted get() = LoveUi.Muted
    val Primary get() = LoveUi.Rose
    val PrimaryDeep get() = LoveUi.RoseDark
    val Accent get() = LoveUi.LavenderAccent
    val AccentSoft get() = LoveUi.RoseSoft
    val Border get() = LoveUi.Outline
    val Scrim get() = Color(0x990F1713)
    val Success get() = LoveUi.Success
    val Warning get() = LoveUi.Warning
    val Error get() = LoveUi.Error
}

internal object SharedSpacing {
    private val tokens get() = WorldThemeState.definition.spacing
    val xxs get() = tokens.unit.dp
    val xs get() = (tokens.unit * 2).dp
    val sm get() = (tokens.unit * 3).dp
    val md get() = (tokens.unit * 4).dp
    val lg get() = tokens.section.dp
    val screen get() = tokens.screen.dp
    val card get() = tokens.card.dp
    val xl get() = (tokens.section + tokens.unit * 2).dp
    val xxl get() = (tokens.section + tokens.unit * 4).dp
}

internal object SharedCorners {
    private val tokens get() = WorldThemeState.definition.corners
    val control get() = tokens.control.dp
    val card get() = tokens.card.dp
    val feature get() = tokens.feature.dp
    val hero get() = tokens.hero.dp
    val pill = 100.dp
}

internal object SharedTypeScale {
    private val tokens get() = WorldThemeState.definition.typography
    val display get() = tokens.display.sp
    val headline get() = tokens.headline.sp
    val title get() = tokens.title.sp
    val body get() = tokens.body.sp
    val supporting get() = tokens.supporting.sp
    val label get() = tokens.label.sp
}


@androidx.compose.runtime.Composable
internal fun SharedProfileMetric(
    label: String,
    value: String,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(SharedCorners.control))
            .background(SharedPalette.SurfaceMuted)
            .padding(horizontal = SharedSpacing.sm, vertical = SharedSpacing.sm),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(3.dp)
    ) {
        androidx.compose.material3.Text(label, color = SharedPalette.InkMuted, fontSize = SharedTypeScale.label)
        androidx.compose.material3.Text(value, color = SharedPalette.Ink, fontSize = SharedTypeScale.supporting, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
    }
}
