package com.lovematchai

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Renders a real remote member snapshot in the same world-map coordinate system
 * as the local avatar. The caller must supply only members from the assigned
 * authenticated lobby channel.
 */
@Composable
internal fun WorldRemoteCharacter(
    player: WorldRemotePlayer,
    modifier: Modifier = Modifier
) {
    val visual = WorldVisuals.palette
    val direction = when (player.facing) {
        WorldFacing.UP -> "↑"
        WorldFacing.DOWN -> "↓"
        WorldFacing.LEFT -> "←"
        WorldFacing.RIGHT -> "→"
    }
    val animatedX by animateFloatAsState(
        targetValue = player.x - 120f,
        animationSpec = tween(durationMillis = 100),
        label = "remote_player_x"
    )
    val animatedY by animateFloatAsState(
        targetValue = player.y - 140f,
        animationSpec = tween(durationMillis = 100),
        label = "remote_player_y"
    )
    Column(
        modifier = modifier.offset(x = animatedX.dp, y = animatedY.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(direction, color = visual.title, fontSize = 12.sp, fontWeight = FontWeight.Black)
        Box(
            Modifier.size(42.dp)
                .background(visual.hudPanelAlt, RoundedCornerShape(21.dp))
                .border(1.5.dp, visual.hudBorder, RoundedCornerShape(21.dp)),
            contentAlignment = Alignment.Center
        ) {
            SharedCharacterAvatar(
                avatarGender = player.appearance.avatarGender,
                avatarStyle = player.appearance.avatarStyle,
                photoUri = null,
                equippedAppearance = player.appearance.equippedAppearance,
                outfit = player.appearance.outfit,
                hairstyle = player.appearance.hairstyle,
                hat = player.appearance.hat,
                accessory = player.appearance.accessory,
                wings = player.appearance.wings,
                aura = player.appearance.aura,
                modifier = Modifier.fillMaxSize().padding(1.dp),
                fontSize = 30.sp
            )
        }
        Surface(color = Color(0xE62A3435), shape = RoundedCornerShape(7.dp)) {
            androidx.compose.foundation.layout.Row(
                Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    player.nickname,
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}
