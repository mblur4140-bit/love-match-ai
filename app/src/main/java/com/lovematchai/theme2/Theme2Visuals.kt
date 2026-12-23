package com.lovematchai.theme2

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

/**
 * Theme 2 owns its visual values. Final colors and artwork are supplied
 * by its own presentation layer, not by another theme.
 */
internal data class Theme2Visuals(
    val foreground: Color,
    val accent: Color,
    val surface: Color,
    val overlay: Color = Color.Transparent,
    val cornerRadiusDp: Int = 20,
    val spacingDp: Int = 12
) {
    init {
        require(cornerRadiusDp >= 0)
        require(spacingDp >= 0)
    }
}

@Composable
internal fun Theme2ImageSurface(
    artwork: Painter,
    visuals: Theme2Visuals,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier.clip(RoundedCornerShape(visuals.cornerRadiusDp.dp))) {
        Image(
            painter = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
            alpha = 0.30f
        )
        Box(Modifier.matchParentSize().background(visuals.overlay))
        content()
    }
}
