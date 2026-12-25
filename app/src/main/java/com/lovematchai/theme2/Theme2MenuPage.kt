package com.lovematchai.theme2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

internal data class Theme2MenuEntry(
    val route: Theme2Route,
    val label: String,
    val artwork: Painter
)

@Composable
internal fun Theme2MenuPage(
    title: String,
    entries: List<Theme2MenuEntry>,
    visuals: Theme2Visuals,
    romanceEnabled: Boolean,
    premiumEnabled: Boolean,
    isAdmin: Boolean,
    onNavigate: (Theme2Route) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleEntries = entries.filter {
        it.route.isVisible(romanceEnabled, premiumEnabled, isAdmin)
    }
    Column(modifier.fillMaxSize().padding(visuals.spacingDp.dp)) {
        Text(title, color = visuals.foreground, fontSize = 24.sp)
        Spacer(Modifier.height(visuals.spacingDp.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(140.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(visuals.spacingDp.dp),
            verticalArrangement = Arrangement.spacedBy(visuals.spacingDp.dp)
        ) {
            items(visibleEntries) { entry ->
                val shape = RoundedCornerShape(26.dp)
                Theme2ImageSurface(
                    artwork = entry.artwork,
                    visuals = visuals,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.12f)
                        .border(1.5.dp, visuals.accent.copy(alpha = 0.88f), shape)
                        .clickable { onNavigate(entry.route) }
                ) {
                    // Keep each menu illustration visible while giving its title a
                    // consistent, readable CORE DNA-style foreground treatment.
                    Box(Modifier.fillMaxSize()) {
                        Box(
                            Modifier.fillMaxSize().background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.38f to Color(0x2210183F),
                                    1f to Color(0xE610183F)
                                )
                            )
                        )
                        Column(
                            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                        Text(
                            "NBTI 종합심리검사  ·  EXPLORE",
                            color = visuals.accent,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp
                        )
                        Text(
                            entry.label,
                            color = Color.White,
                            fontSize = 17.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2
                        )
                        Box(
                            Modifier.width(34.dp).height(3.dp)
                                .background(visuals.accent, RoundedCornerShape(3.dp))
                        )
                        }
                    }
                }
            }
        }
    }
}
