package com.lovematchai

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import coil.compose.rememberAsyncImagePainter

internal data class SharedCharacterAppearance(
    val avatarGender: String = "female",
    val avatarStyle: Int = 0,
    val photoUri: String? = null,
    val equippedAppearance: String = ""
)

@Composable
internal fun SharedCharacterAvatar(
    avatarGender: String,
    avatarStyle: Int,
    photoUri: String?,
    equippedAppearance: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 43.sp
) {
    val avatars = if (avatarGender == "female") {
        listOf("👩🏻", "👩🏼", "👩🏽", "👩🏻‍🦰", "👩🏻‍🦱", "👩🏼‍🦰", "👩🏾", "👩🏿")
    } else {
        listOf("👨🏻", "👨🏼", "👨🏽", "👨🏻‍🦱", "👨🏻‍🦰", "👨🏼‍🦰", "👨🏾", "👨🏿")
    }
    val accessory = CharacterAppearanceRewards.firstOrNull { it.second == equippedAppearance }?.third
    Box(modifier, contentAlignment = Alignment.Center) {
        if (!photoUri.isNullOrBlank()) {
            Image(
                painter = rememberAsyncImagePainter(photoUri),
                contentDescription = appText("나의 캐릭터"),
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(50)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
        } else {
            Text(
                avatars.getOrElse(avatarStyle) { avatars.first() },
                fontSize = fontSize,
                fontWeight = FontWeight.Normal
            )
        }
        if (accessory != null) {
            Text(
                accessory,
                modifier = Modifier.align(Alignment.TopEnd).padding(1.dp),
                fontSize = (fontSize.value * 0.45f).sp
            )
        }
    }
}
