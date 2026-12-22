package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/**
 * Theme 1's independent visual foundation.
 *
 * Keep these tokens separate from the legacy world themes so the redesign can be
 * developed without changing existing feature behavior or user preferences.
 */
internal object Theme1Palette {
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
    val Scrim = Color(0x990F1713)
    val Success get() = LoveUi.Success
    val Warning get() = LoveUi.Warning
    val Error get() = LoveUi.Error
}

internal object Theme1Spacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 40.dp
}

internal object Theme1Corners {
    val control = 12.dp
    val card = 20.dp
    val feature = 26.dp
    val hero = 30.dp
    val pill = 100.dp
}

internal object Theme1TypeScale {
    val display = 34.sp
    val headline = 27.sp
    val title = 19.sp
    val body = 15.sp
    val supporting = 13.sp
    val label = 11.sp
}

/**
 * Photography-led feature card. The caller supplies an existing, licensed local
 * image or a verified image model; this component does not invent image URLs.
 */
@Composable
internal fun Theme1PhotoFeatureCard(
    imageModel: Any?,
    eyebrow: String,
    title: String,
    description: String? = null,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 216.dp,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(Theme1Corners.feature)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(Theme1Palette.SurfaceMuted)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        if (imageModel != null) {
            AsyncImage(
                model = imageModel,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        .38f to Color(0x330F1713),
                        1f to Theme1Palette.Scrim
                    )
                )
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = Theme1Spacing.lg, vertical = Theme1Spacing.lg)
        ) {
            Text(
                eyebrow.uppercase(),
                color = Color.White.copy(alpha = .82f),
                fontSize = Theme1TypeScale.label,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Text(
                title,
                color = Color.White,
                fontSize = Theme1TypeScale.headline,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold
            )
            if (!description.isNullOrBlank()) {
                Text(
                    description,
                    color = Color.White.copy(alpha = .88f),
                    fontSize = Theme1TypeScale.supporting,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

/** Compact, consistent section heading for focused Theme 1 screens. */
@Composable
internal fun Theme1SectionHeading(
    title: String,
    supportingText: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            title,
            color = Theme1Palette.Ink,
            fontSize = Theme1TypeScale.title,
            fontWeight = FontWeight.Bold,
            lineHeight = 25.sp
        )
        if (!supportingText.isNullOrBlank()) {
            Text(
                supportingText,
                modifier = Modifier.padding(top = Theme1Spacing.xxs),
                color = Theme1Palette.InkMuted,
                fontSize = Theme1TypeScale.supporting,
                lineHeight = 19.sp
            )
        }
    }
}
