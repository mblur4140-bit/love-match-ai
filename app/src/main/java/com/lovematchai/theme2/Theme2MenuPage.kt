package com.lovematchai.theme2

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
                Theme2ImageSurface(
                    artwork = entry.artwork,
                    visuals = visuals,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.2f)
                        .clickable { onNavigate(entry.route) }
                ) {
                    Box(Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.BottomStart) {
                        Text(entry.label, color = visuals.foreground, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
