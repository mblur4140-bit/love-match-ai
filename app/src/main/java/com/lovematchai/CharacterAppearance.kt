package com.lovematchai

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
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
    val equippedAppearance: String = "",
    val outfit: String = "",
    val hairstyle: String = "",
    val hat: String = "",
    val accessory: String = "",
    val wings: String = "",
    val aura: String = "",
    val shopFrame: String = "",
    val shopBadge: String = "",
    val shopAvatarDecor: String = ""
)

@Composable
internal fun SharedCharacterAvatar(
    avatarGender: String,
    avatarStyle: Int,
    photoUri: String?,
    equippedAppearance: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 43.sp,
    outfit: String = "",
    hairstyle: String = "",
    hat: String = "",
    accessory: String = "",
    wings: String = "",
    aura: String = "",
    shopFrame: String = "",
    shopBadge: String = "",
    shopAvatarDecor: String = ""
) {
    val avatars = if (avatarGender == "female") {
        listOf("👩🏻", "👩🏼", "👩🏽", "👩🏻‍🦰", "👩🏻‍🦱", "👩🏼‍🦰", "👩🏾", "👩🏿")
    } else {
        listOf("👨🏻", "👨🏼", "👨🏽", "👨🏻‍🦱", "👨🏻‍🦰", "👨🏼‍🦰", "👨🏾", "👨🏿")
    }
    fun icon(name: String): String? = CharacterAppearanceRewards.firstOrNull { it.second == name }?.third
    val legacyAccessory = icon(equippedAppearance)
    Box(modifier, contentAlignment = Alignment.Center) {
        if (aura.isNotBlank()) Text(icon(aura) ?: "✨", modifier = Modifier.align(Alignment.Center), fontSize = (fontSize.value * 1.12f).sp)
        if (wings.isNotBlank()) Text(icon(wings) ?: "🪽", modifier = Modifier.align(Alignment.Center), fontSize = (fontSize.value * 0.88f).sp)
        if (!photoUri.isNullOrBlank()) {
            Image(painter = rememberAsyncImagePainter(photoUri), contentDescription = "나의 캐릭터",
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(50)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        } else Text(avatars.getOrElse(avatarStyle) { avatars.first() }, fontSize = fontSize, fontWeight = FontWeight.Normal)
        if (outfit.isNotBlank()) Text(icon(outfit) ?: "👗", modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp), fontSize = (fontSize.value * 0.48f).sp)
        if (hairstyle.isNotBlank()) Text(icon(hairstyle) ?: "💇", modifier = Modifier.align(Alignment.TopCenter), fontSize = (fontSize.value * 0.42f).sp)
        if (hat.isNotBlank()) Text(icon(hat) ?: "👑", modifier = Modifier.align(Alignment.TopEnd).padding(1.dp), fontSize = (fontSize.value * 0.48f).sp)
        val visibleAccessory = accessory.ifBlank { if (outfit.isBlank() && hairstyle.isBlank() && hat.isBlank() && wings.isBlank() && aura.isBlank()) equippedAppearance else "" }
        if (visibleAccessory.isNotBlank() || legacyAccessory != null) Text(icon(visibleAccessory).orEmpty().ifBlank { legacyAccessory.orEmpty() },
            modifier = Modifier.align(Alignment.CenterEnd).padding(1.dp), fontSize = (fontSize.value * 0.38f).sp)
        if (shopAvatarDecor == "garden_avatar") Text("🌿", modifier = Modifier.align(Alignment.BottomStart).padding(1.dp), fontSize = (fontSize.value * 0.42f).sp)
        if (shopBadge == "star_badge") Text("⭐", modifier = Modifier.align(Alignment.TopEnd).padding(1.dp), fontSize = (fontSize.value * 0.34f).sp)
        if (shopFrame == "rose_frame") Box(Modifier.fillMaxSize().border(2.dp,Color(0xFFE7A0BC),RoundedCornerShape(50)))
    }
}
