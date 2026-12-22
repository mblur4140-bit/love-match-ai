package com.lovematchai

import android.os.Bundle
import org.json.JSONArray
import android.os.SystemClock
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.rememberAsyncImagePainter
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.coroutineScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner

internal val Rose get() = LoveUi.Rose
internal val Ink get() = LoveUi.Ink
internal val Lavender get() = LoveUi.Lavender
private val Cream get() = LoveUi.Canvas

internal val Context.profileDataStore by preferencesDataStore(name = "member_profile")
internal val ProfileNameKey = stringPreferencesKey("display_name")
internal val RomanceMemoryBadgeIconKey = stringPreferencesKey("romance_memory_badge_icon")
internal val RomanceMemoryBadgeNameKey = stringPreferencesKey("romance_memory_badge_name")
private val ProfileIntroKey = stringPreferencesKey("introduction")
internal val ProfileAvatarGenderKey = stringPreferencesKey("avatar_gender")
internal val ProfileAvatarStyleKey = stringPreferencesKey("avatar_style")
internal val ProfilePhotoUriKey = stringPreferencesKey("photo_uri")
private val ProfileInterestsKey = stringPreferencesKey("interests")
private val ProfileVisibilityKey = stringPreferencesKey("visibility")
private val ProfileDiscoveryAllowedKey = stringPreferencesKey("discovery_allowed")
private val MinimumMatchKey = stringPreferencesKey("minimum_match")
private val ReceiveMessagesKey = stringPreferencesKey("receive_messages")
internal fun characterTitleStorageKeys(accessToken: String): Pair<androidx.datastore.preferences.core.Preferences.Key<String>, androidx.datastore.preferences.core.Preferences.Key<String>>? {
    val subject = runCatching {
        val payload = accessToken.split(".").getOrNull(1) ?: error("JWT payload missing")
        val decoded = android.util.Base64.decode(
            payload,
            android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP
        )
        org.json.JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
    }.getOrDefault("").takeIf { it.isNotBlank() } ?: return null
    val digest = java.security.MessageDigest.getInstance("SHA-256")
        .digest(subject.toByteArray(Charsets.UTF_8))
    val accountHash = digest.take(12).joinToString("") { "%02x".format(it) }
    return stringPreferencesKey("claimed_character_titles_$accountHash") to
        stringPreferencesKey("equipped_character_title_$accountHash")
}
private val CharacterTitleRewards = listOf(
    1 to "마음의 새싹",
    3 to "마음 탐험가",
    6 to "마음의 발견자",
    9 to "마음의 이해자",
    12 to "마음의 통찰자",
    14 to "마음의 현자",
    15 to "마음의 마스터",
    101 to "첫 설렘",
    103 to "추억 수집가",
    105 to "마음 기록가",
    110 to "사랑 이야기 작가",
    120 to "추억 앨범 마스터"
)
private val CharacterLevelTitleRewards = listOf(
    20 to "별빛의 길잡이",
    30 to "인연의 수호자",
    50 to "마음의 대현자",
    75 to "운명의 개척자",
    100 to "영원의 모험가",
    150 to "별들의 전설",
    200 to "세계의 창조자",
    300 to "은하의 수호자",
    500 to "시간을 걷는 현자",
    750 to "운명의 설계자",
    1000 to "무한한 별의 전설"
)
private val CharacterAttributeTitleRewards = listOf(
    Triple("evidence", 5, "진실의 감별사"),
    Triple("evidence", 10, "근거의 수호자"),
    Triple("evidence", 50, "진실을 밝히는 현자"),
    Triple("pattern", 5, "흐름의 관찰자"),
    Triple("pattern", 10, "패턴의 추적자"),
    Triple("pattern", 50, "운명의 결을 읽는 자"),
    Triple("trust", 5, "신뢰의 파수꾼"),
    Triple("trust", 10, "약속의 감시자"),
    Triple("trust", 50, "믿음의 현자"),
    Triple("empathy", 5, "마음의 공감자"),
    Triple("empathy", 10, "감정의 길잡이"),
    Triple("empathy", 50, "마음을 비추는 별"),
    Triple("boundaries", 5, "경계의 수호자"),
    Triple("boundaries", 10, "존중의 수호자"),
    Triple("boundaries", 50, "균형의 현자"),
    Triple("insight", 5, "관계의 탐험가"),
    Triple("insight", 10, "통찰의 안내자"),
    Triple("insight", 50, "관계의 지혜로운 별")
)
internal val CharacterAppearanceRewards = listOf(
    Triple(10, "별빛 머리장식", "✨"),
    Triple(15, "숲의 탐험가 의상", "🥻"),
    Triple(35, "별빛 웨이브 헤어", "💇"),
    Triple(80, "달의 무도회 드레스", "👗"),
    Triple(120, "은하의 별무늬 헤어", "🌟"),
    Triple(25, "숲의 꽃관", "🌸"),
    Triple(40, "달빛 오라", "🌙"),
    Triple(60, "인연의 날개", "🪽"),
    Triple(100, "은하의 왕관", "👑"),
    Triple(150, "은하수 망토", "🌌"),
    Triple(200, "별의 정령 날개", "🦋"),
    Triple(300, "오로라 왕관", "💫"),
    Triple(500, "영원의 별빛 오라", "🔮"),
    Triple(1000, "우주의 수호자 장식", "🪄")
)
private val ClaimedAppearanceKey = stringPreferencesKey("claimed_character_appearances")
internal val EquippedAppearanceKey = stringPreferencesKey("equipped_character_appearance")
internal val EquippedOutfitKey = stringPreferencesKey("equipped_character_outfit")
internal val EquippedHairKey = stringPreferencesKey("equipped_character_hair")
internal val EquippedHatKey = stringPreferencesKey("equipped_character_hat")
internal val EquippedAccessoryKey = stringPreferencesKey("equipped_character_accessory")
internal val EquippedWingsKey = stringPreferencesKey("equipped_character_wings")
internal val EquippedAuraKey = stringPreferencesKey("equipped_character_aura")
private fun appearanceSlot(name: String): String = when {
    name.contains("의상") || name.contains("드레스") -> "outfit"
    name.contains("헤어") -> "hair"
    name.contains("날개") || name.contains("망토") -> "wings"
    name.contains("오라") -> "aura"
    name.contains("왕관") || name.contains("꽃관") -> "hat"
    name.contains("머리") -> "hair"
    else -> "accessory"
}
private fun appearanceSlotKey(slot: String) = when (slot) {
    "outfit" -> EquippedOutfitKey
    "hair" -> EquippedHairKey
    "hat" -> EquippedHatKey
    "wings" -> EquippedWingsKey
    "aura" -> EquippedAuraKey
    else -> EquippedAccessoryKey
}
private val AppearanceSlotLabels = listOf(
    "outfit" to "의상", "hair" to "헤어", "hat" to "모자",
    "accessory" to "액세서리", "wings" to "날개·망토", "aura" to "오라"
)




private fun createLoveDnaShareCard(context: Context, report: LoveDnaReport): Uri {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val background = android.graphics.LinearGradient(
        0f, 0f, width.toFloat(), height.toFloat(),
        intArrayOf(android.graphics.Color.rgb(255, 239, 244), android.graphics.Color.rgb(242, 237, 255), android.graphics.Color.rgb(255, 248, 240)),
        null, android.graphics.Shader.TileMode.CLAMP
    )
    paint.shader = background
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    paint.shader = null
    paint.color = android.graphics.Color.WHITE
    canvas.drawRoundRect(RectF(58f, 58f, 1022f, 1292f), 54f, 54f, paint)

    paint.color = android.graphics.Color.rgb(205, 112, 147)
    paint.textSize = 36f
    paint.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    canvas.drawText("LOVE MATCH AI", 112f, 150f, paint)
    paint.color = android.graphics.Color.rgb(181, 139, 191)
    paint.textSize = 30f
    paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    canvas.drawText("MY LOVE DNA  ·  SELF DISCOVERY", 112f, 205f, paint)

    paint.color = android.graphics.Color.rgb(53, 43, 58)
    paint.textSize = 66f
    paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    canvas.drawText(appText("나의 관계 성향"), 112f, 330f, paint)
    paint.color = android.graphics.Color.rgb(119, 105, 124)
    paint.textSize = 34f
    paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    canvas.drawText(appText("나를 이해하는 작은 발견 세 가지"), 112f, 395f, paint)
    paint.color = android.graphics.Color.rgb(226, 170, 190)
    canvas.drawRoundRect(RectF(112f, 430f, 520f, 482f), 26f, 26f, paint)
    paint.color = android.graphics.Color.rgb(128, 83, 112)
    paint.textSize = 23f
    paint.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    canvas.drawText("CORE DNA  ·  MY STORY", 138f, 465f, paint)
    val highlights = report.dimensions
        .sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }
        .take(3)
    var y = 535f
    highlights.forEachIndexed { index, item ->
        paint.color = android.graphics.Color.rgb(255, 244, 248)
        canvas.drawRoundRect(RectF(100f, y - 75f, 980f, y + 125f), 28f, 28f, paint)
        paint.color = android.graphics.Color.rgb(205, 112, 147)
        paint.textSize = 28f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        canvas.drawText("0${index + 1}  ·  ${appText(item.dimension.title)}".take(34), 140f, y - 20f, paint)
        paint.color = android.graphics.Color.rgb(53, 43, 58)
        paint.textSize = 38f
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        canvas.drawText(appText(item.tendency).take(30), 140f, y + 48f, paint)
        y += 225f
    }

    paint.color = android.graphics.Color.rgb(130, 108, 139)
    paint.textSize = 28f
    canvas.drawText(appText("성향은 나를 가두는 이름이 아니라,"), 112f, 1170f, paint)
    canvas.drawText(appText("서로를 이해하는 대화의 시작입니다."), 112f, 1215f, paint)
    paint.color = android.graphics.Color.rgb(205, 112, 147)
    paint.textSize = 25f
    paint.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    canvas.drawText(appText("당신의 LOVE DNA도 발견해 보세요"), 112f, 1260f, paint)
    paint.color = android.graphics.Color.rgb(160, 139, 164)
    paint.textSize = 20f
    paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    canvas.drawText(appText("LOVE MATCH AI  ·  마음을 이해하는 관계의 시작"), 112f, 1300f, paint)

    val directory = File(context.cacheDir, "shared").apply { mkdirs() }
    val output = File(directory, "love_dna_${System.currentTimeMillis()}.png")
    java.io.FileOutputStream(output).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    bitmap.recycle()
    return androidx.core.content.FileProvider.getUriForFile(
        context, "${context.packageName}.fileprovider", output
    )
}

private fun shareLoveDnaResult(context: Context, report: LoveDnaReport, referralCode: String) {
    val highlights = report.dimensions
        .sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }
        .take(3)
        .joinToString("\n") { "• ${appText(it.dimension.title)}: ${appText(it.tendency)}" }
    val message = buildString {
        appendLine(appText("🌷 요즘의 나를 조금 더 알게 됐어요."))
        appendLine(appText("LOVE MATCH AI에서 발견한 나의 관계 성향이에요."))
        appendLine()
        appendLine(highlights)
        appendLine()
        appendLine(appText("성향은 나를 가두는 이름이 아니라, 서로를 이해하는 대화의 시작이라고 생각해요."))
        appendLine()
        appendLine(appText("궁금하다면 당신의 LOVE DNA도 발견해 봐요. 결과는 원하는 사람에게만 공유할 수 있어요."))
        appendLine(if (AppLanguage.language == "ko") "나의 초대 코드: $referralCode" else "My invite code: $referralCode")
        appendLine(ReferralInstallTracker.playStoreInviteUrl(referralCode))
        appendLine()
        append(appText("— LOVE MATCH AI · 마음을 이해하는 관계의 시작"))
    }
    val sendIntent = runCatching {
        val imageUri = createLoveDnaShareCard(context, report)
        Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_SUBJECT, appText("나의 LOVE DNA 결과"))
            putExtra(Intent.EXTRA_TEXT, message)
            putExtra(Intent.EXTRA_STREAM, imageUri)
            clipData = android.content.ClipData.newUri(context.contentResolver, "LOVE DNA 결과 카드", imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }.getOrElse {
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "나의 LOVE DNA 결과")
            putExtra(Intent.EXTRA_TEXT, message)
        }
    }
    context.startActivity(Intent.createChooser(sendIntent, appText("LOVE DNA 결과 공유하기")))
}


private fun createRelationshipSelfShareCard(
    context: Context,
    relationship: RelationshipContext,
    result: MbtiResult,
    insight: RelationshipContextInsightReport,
    referralCode: String
): Uri {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.shader = android.graphics.LinearGradient(
        0f, 0f, width.toFloat(), height.toFloat(),
        intArrayOf(android.graphics.Color.rgb(255, 239, 245), android.graphics.Color.rgb(241, 237, 255), android.graphics.Color.rgb(255, 248, 240)),
        null, android.graphics.Shader.TileMode.CLAMP
    )
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    paint.shader = null
    paint.color = android.graphics.Color.WHITE
    canvas.drawRoundRect(RectF(58f, 58f, 1022f, 1292f), 54f, 54f, paint)

    fun text(value: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = false) {
        paint.color = color
        paint.textSize = size
        paint.typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        canvas.drawText(value, x, y, paint)
    }
    fun wrapped(value: String, x: Float, startY: Float, maxWidth: Float, size: Float, color: Int, maxLines: Int = 4): Float {
        paint.textSize = size
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        paint.color = color
        val words = value.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var line = ""
        words.forEach { word ->
            val candidate = if (line.isBlank()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth && line.isNotBlank()) {
                lines += line
                line = word
            } else line = candidate
        }
        if (line.isNotBlank()) lines += line
        lines.take(maxLines).forEachIndexed { index, valueLine ->
            canvas.drawText(valueLine, x, startY + index * (size + 22f), paint)
        }
        return startY + minOf(lines.size, maxLines) * (size + 22f)
    }

    text("LOVE MATCH AI", 112f, 150f, 36f, android.graphics.Color.rgb(205, 112, 147), true)
    text(appText("MY RELATIONSHIP STORY"), 112f, 205f, 28f, android.graphics.Color.rgb(153, 120, 165))
    text(appText("관계 속 나를 발견하다"), 112f, 340f, 62f, android.graphics.Color.rgb(53, 43, 58), true)
    text(appText(relationship.label) + " NBTI", 112f, 410f, 34f, android.graphics.Color.rgb(181, 104, 145), true)
    paint.color = android.graphics.Color.rgb(255, 244, 248)
    canvas.drawRoundRect(RectF(100f, 465f, 980f, 690f), 30f, 30f, paint)
    text(appText("이번 응답에서 가까웠던 유형"), 140f, 530f, 27f, android.graphics.Color.rgb(145, 110, 137), true)
    text(result.type, 140f, 625f, 92f, android.graphics.Color.rgb(53, 43, 58), true)
    text(appText("응답 ${result.answeredCount}개 · 자기이해를 위한 참고 결과"), 140f, 670f, 23f, android.graphics.Color.rgb(130, 108, 139))
    text(appText("이 관계에서 나타난 나의 모습"), 112f, 780f, 32f, android.graphics.Color.rgb(53, 43, 58), true)
    wrapped(appText(insight.overview), 112f, 840f, 850f, 29f, android.graphics.Color.rgb(100, 88, 108), 4)
    text(if (AppLanguage.language == "ko") "초대 코드  $referralCode" else "Invite code  $referralCode", 112f, 1085f, 27f, android.graphics.Color.rgb(181, 104, 145), true)
    text(appText("성향은 나를 가두는 이름이 아니라,"), 112f, 1135f, 27f, android.graphics.Color.rgb(130, 108, 139))
    text(appText("서로를 이해하는 대화의 시작입니다."), 112f, 1180f, 27f, android.graphics.Color.rgb(130, 108, 139))
    text(appText("당신의 관계 성향도 발견해 보세요"), 112f, 1250f, 25f, android.graphics.Color.rgb(205, 112, 147), true)
    text(appText("LOVE MATCH AI · 마음을 이해하는 관계의 시작"), 112f, 1300f, 20f, android.graphics.Color.rgb(160, 139, 164))

    val directory = File(context.cacheDir, "shared").apply { mkdirs() }
    val output = File(directory, "relationship_story_${System.currentTimeMillis()}.png")
    java.io.FileOutputStream(output).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    bitmap.recycle()
    return androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", output)
}

private fun shareRelationshipSelfResult(
    context: Context,
    relationship: RelationshipContext,
    result: MbtiResult,
    insight: RelationshipContextInsightReport,
    referralCode: String
) {
    val message = buildString {
        appendLine(if (AppLanguage.language == "ko") "🌷 이번에는 ${relationship.label} 관계 속 나의 모습을 살펴봤어요." else "🌷 I explored how I show up in my ${appText(relationship.label).lowercase()} relationship.")
        appendLine(if (AppLanguage.language == "ko") "나의 자기이해용 NBTI 결과는 ${result.type}이에요." else "My NBTI reflection result is ${result.type}.")
        appendLine(appText(insight.overview))
        appendLine()
        appendLine("성향은 나를 가두는 이름이 아니라, 서로를 이해하는 대화의 시작이라고 생각해요.")
        appendLine("나의 초대 코드: $referralCode")
        appendLine(ReferralInstallTracker.playStoreInviteUrl(referralCode))
        appendLine()
        append("— LOVE MATCH AI · 마음을 이해하는 관계의 시작")
    }
    val sendIntent = runCatching {
        val imageUri = createRelationshipSelfShareCard(context, relationship, result, insight, referralCode)
        Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_SUBJECT, if (AppLanguage.language == "ko") "나의 ${relationship.label} 관계 성향" else "My ${appText(relationship.label).lowercase()} relationship style")
            putExtra(Intent.EXTRA_TEXT, message)
            putExtra(Intent.EXTRA_STREAM, imageUri)
            clipData = android.content.ClipData.newUri(context.contentResolver, "관계 성향 자기소개 카드", imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }.getOrElse {
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "나의 ${relationship.label} 관계 성향")
            putExtra(Intent.EXTRA_TEXT, message)
        }
    }
    context.startActivity(Intent.createChooser(sendIntent, appText("나의 관계 성향 공유하기")))
}


private const val MAX_PROFILE_PHOTO_BYTES = 300L * 1024L
private const val TARGET_PROFILE_PHOTO_BYTES = 280L * 1024L
private const val MAX_PROFILE_PHOTO_SIDE = 720

private fun deleteGeneratedProfilePhoto(context: Context, photoUri: String?) {
    if (photoUri.isNullOrBlank()) return
    runCatching {
        val uri = Uri.parse(photoUri)
        if (uri.scheme != "file") return@runCatching
        val photoFile = File(uri.path ?: return@runCatching).canonicalFile
        val profileDirectory = File(context.filesDir, "profile_photos").canonicalFile
        if (photoFile.parentFile == profileDirectory) photoFile.delete()
    }
}

/**
 * Validate the source format, decode at a memory-conscious sample size,
 * respect EXIF orientation, resize to a maximum 720px edge, and compress to a JPEG under 280KB (hard limit 300KB).
 * The original photo is never uploaded or retained by this operation.
 */
private fun compressProfilePhoto(context: Context, uri: Uri): Uri {
    val mime = context.contentResolver.getType(uri)?.lowercase()
    require(mime in setOf("image/jpeg", "image/png", "image/webp")) {
        "JPG, PNG, WEBP 형식의 사진만 사용할 수 있어요."
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    } ?: throw IllegalArgumentException("사진 파일을 읽을 수 없습니다.")
    require(bounds.outWidth > 0 && bounds.outHeight > 0) { "올바른 이미지 파일이 아닙니다." }

    // Decode close to the target resolution to avoid loading huge camera images into memory.
    var sample = 1
    while (bounds.outWidth / sample > MAX_PROFILE_PHOTO_SIDE * 2 ||
        bounds.outHeight / sample > MAX_PROFILE_PHOTO_SIDE * 2) sample *= 2
    var bitmap = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    } ?: throw IllegalArgumentException("사진을 불러오지 못했습니다.")

    try {
        // Correct phone-camera orientation before resizing and encoding.
        val orientation = context.contentResolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.postScale(-1f, 1f); matrix.postRotate(90f) }
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.postScale(-1f, 1f); matrix.postRotate(270f) }
        }
        if (!matrix.isIdentity) {
            val oriented = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (oriented !== bitmap) bitmap.recycle()
            bitmap = oriented
        }

        if (maxOf(bitmap.width, bitmap.height) > MAX_PROFILE_PHOTO_SIDE) {
            val scale = MAX_PROFILE_PHOTO_SIDE.toFloat() / maxOf(bitmap.width, bitmap.height)
            val resized = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt().coerceAtLeast(1),
                (bitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
            if (resized !== bitmap) bitmap.recycle()
            bitmap = resized
        }

        val directory = File(context.filesDir, "profile_photos").apply { mkdirs() }
        val output = File(directory, "profile_${System.currentTimeMillis()}.jpg")
        var quality = 86
        var bytes: ByteArray
        while (true) {
            val stream = java.io.ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
            bytes = stream.toByteArray()
            if (bytes.size <= TARGET_PROFILE_PHOTO_BYTES) break

            // Preserve facial detail by reducing quality in small steps first.
            if (quality > 58) {
                quality -= 4
            } else {
                val smaller = Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * 0.88f).toInt().coerceAtLeast(1),
                    (bitmap.height * 0.88f).toInt().coerceAtLeast(1),
                    true
                )
                if (smaller !== bitmap) bitmap.recycle()
                bitmap = smaller
                quality = 82
                require(maxOf(bitmap.width, bitmap.height) >= 320) {
                    "사진을 300KB 이하로 최적화하지 못했습니다. 다른 사진을 선택해 주세요."
                }
            }
        }
        require(bytes.size <= MAX_PROFILE_PHOTO_BYTES) { "사진을 300KB 이하로 줄이지 못했습니다." }
        FileOutputStream(output).use { it.write(bytes) }
        return Uri.fromFile(output)
    } finally {
        if (!bitmap.isRecycled) bitmap.recycle()
    }
}

private object LoveGameAudio {
    private val tone by lazy { ToneGenerator(AudioManager.STREAM_MUSIC, 35) }
    fun play(enabled: Boolean, reward: Boolean = false) {
        if (enabled) tone.startTone(if (reward) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP, if (reward) 180 else 70)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LoveMatchApp(initialTab = intent.getIntExtra("open_tab", 0)) }
    }
}

@Composable
private fun WorldQuickIcon(symbol: String, label: String, selected: Boolean, onClick: () -> Unit, badge: String? = null) {
    val jewel = when (label) {
        "공지" -> Color(0xFFFFC66D)
        "친구" -> Color(0xFFF29AB8)
        "쪽지" -> Color(0xFF9ED9F0)
        "가방" -> Color(0xFFB9D99A)
        "캐릭터" -> Color(0xFFC8B2F0)
        else -> Color(0xFFFFD995)
    }
    Column(
        Modifier.width(36.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            Modifier.fillMaxWidth().height(36.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.colorScheme.surface
                        )
                    ),
                    RoundedCornerShape(12.dp)
                )
                .border(
                    BorderStroke(if (selected) 1.8.dp else 1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (selected) 1f else .55f)),
                    RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.fillMaxSize().padding(2.dp).border(1.dp, Color.White.copy(alpha = .10f), RoundedCornerShape(9.dp)))
            Text(symbol, fontSize = 20.sp)
            if (!badge.isNullOrBlank()) {
                Surface(
                    Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp),
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE74755),
                    border = BorderStroke(1.dp, Color(0xFFFFE7B0))
                ) {
                    Text(
                        badge,
                        Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        color = Color.White,
                        fontSize=9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
        Text(
            appText(label),
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize=9.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun LoveMatchApp(initialTab: Int = 0) {
    AuthGate { signedInEmail, connection, onSignOut ->
        var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 10)) }
        var showWorldMenu by rememberSaveable { mutableStateOf(false) }
        var gameSoundEnabled by rememberSaveable { mutableStateOf(true) }
        val playGameSound: () -> Unit = { LoveGameAudio.play(gameSoundEnabled) }
        var isAdmin by remember { mutableStateOf(false) }
        var unreadNoteCount by remember { mutableIntStateOf(0) }
        var unreadAnnouncementCount by remember { mutableIntStateOf(0) }
        var unreadSupportCount by remember { mutableIntStateOf(0) }
        var pendingFriendRequestCount by remember { mutableIntStateOf(0) }
        var showCompatibilityFriendRequired by rememberSaveable { mutableStateOf(false) }
        var compatibilityGateMessage by remember { mutableStateOf("") }
        var checkingCompatibilityAccess by remember { mutableStateOf(false) }
        val appScope = rememberCoroutineScope()
        var premiumAvailable by remember { mutableStateOf(false) }
        var seekingRomantic by rememberSaveable { mutableStateOf(false) }
        var selectedRelationshipContextName by rememberSaveable { mutableStateOf(RelationshipContext.ROMANTIC.name) }
        var selectedRelationshipNbtiLevel by rememberSaveable { mutableIntStateOf(0) }
        var latestLoveReport by remember { mutableStateOf<LoveDnaReport?>(null) }
        var latestPartnerReport by remember { mutableStateOf<LoveDnaReport?>(null) }
        val appContext = LocalContext.current
        LaunchedEffect(connection.accessToken, Theme2Design.active) {
            if (Theme2Design.active && latestLoveReport == null) {
                runCatching {
                    val saved = CoreDnaProgressStore.load(appContext, connection.accessToken)
                    val questions = saved?.questionIds.orEmpty().mapNotNull { id ->
                        AssessmentQuestionRotation.allQuestions.firstOrNull { it.id == id }
                    }
                    if (saved != null && saved.showReport && questions.isNotEmpty() &&
                        questions.size == saved.questionIds.size && questions.all { saved.answers[it.id] != null }) {
                        latestLoveReport = LoveDnaEngine.buildReport(saved.depth,
                            questions.map { LoveAnswer(it.id, saved.answers.getValue(it.id)) }, questions)
                    }
                }
            }
        }
        var theme2PairMode by rememberSaveable { mutableStateOf(false) }
        var theme2History by rememberSaveable { mutableStateOf(arrayListOf<Int>()) }
        val theme2BackRegistry = remember { Theme2BackRegistry() }
        fun openTheme2(target: Int, reset: Boolean = false) {
            if (target == selectedTab && !reset) return
            theme2History = Theme2Routes.historyAfterOpen(selectedTab, target, theme2History, reset)
            selectedTab = target
        }
        fun backTheme2() {
            if (theme2BackRegistry.dispatch()) return
            val previous = theme2History.lastOrNull()
            if (previous != null) {
                theme2History = ArrayList(theme2History.dropLast(1))
                selectedTab = previous
            } else selectedTab = Theme2Routes.parent(selectedTab, theme2PairMode)
        }
        BackHandler(enabled = Theme2Design.active && selectedTab != 0) {
            playGameSound()
            backTheme2()
        }
        val theme2OpenRelation: (RelationshipContext) -> Unit = { relationship ->
            playGameSound()
            theme2PairMode = false
            selectedRelationshipContextName = relationship.name
            selectedRelationshipNbtiLevel = 0
            openTheme2(2)
        }
        val openTheme2Pair: () -> Unit = {
            if (!checkingCompatibilityAccess) {
                checkingCompatibilityAccess = true
                compatibilityGateMessage = ""
                appScope.launch {
                    try {
                        val friends = RelationshipNetworkApi.connections(connection).count { item ->
                            item.status == "accepted" && (item.requesterType == "friend" || item.recipientType == "friend")
                        }
                        if (!Theme2Design.active || selectedTab != Theme2Routes.PAIR) return@launch
                        if (friends > 0) {
                            theme2PairMode = true
                            selectedRelationshipContextName = RelationshipContext.ROMANTIC.name
                            selectedRelationshipNbtiLevel = 0
                            openTheme2(2)
                        } else showCompatibilityFriendRequired = true
                    } catch (error: Exception) {
                        if (Theme2Design.active && selectedTab == Theme2Routes.PAIR) {
                            compatibilityGateMessage = error.message ?: "친구 연결 상태를 확인하지 못했습니다."
                            showCompatibilityFriendRequired = true
                        }
                    } finally { checkingCompatibilityAccess = false }
                }
            }
        }
        LaunchedEffect(WorldThemeState.selectedId) {
            if (!Theme2Design.active) {
                theme2History = arrayListOf()
                theme2PairMode = false
                if (selectedTab in Theme2Routes.presentationOnly) selectedTab = 0
            }
        }
        val processLifecycle = remember { ProcessLifecycleOwner.get().lifecycle }
        var appForeground by remember { mutableStateOf(processLifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
        DisposableEffect(processLifecycle) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START -> appForeground = true
                    Lifecycle.Event.ON_STOP -> appForeground = false
                    else -> Unit
                }
            }
            processLifecycle.addObserver(observer)
            onDispose { processLifecycle.removeObserver(observer) }
        }
        LaunchedEffect(connection.accessToken) {
            if (connection.accessToken.isNotBlank()) {
                unreadNoteCount = runCatching { NoteInboxApi.unreadCount(connection) }.getOrDefault(0)
                unreadAnnouncementCount = runCatching { AnnouncementApi.unreadCount(connection) }.getOrDefault(0)
                unreadSupportCount = runCatching { CustomerSupportApi.unreadCount(connection) }.getOrDefault(0)
                pendingFriendRequestCount = runCatching { RelationshipNetworkApi.pendingIncomingCount(connection) }.getOrDefault(0)
            }
            AppFeatureFlags.beginSession()
            runCatching { AdRuntimeConfigApi.refresh(connection) }
            isAdmin = runCatching { CloudAdminApi.myAdminRole(connection).isNotBlank() }.getOrDefault(false)
            AppFeatureFlags.setAdminSession(isAdmin)
            if (!isAdmin && selectedTab == 7) selectedTab = 0
        }

        // The administrator-selected server theme is the only global source of truth.
        // Poll while foregrounded so every signed-in member receives an admin change
        // without signing out or restarting the app. Theme 1 remains the safe startup value.
        LaunchedEffect(connection.accessToken, appForeground) {
            if (appForeground && connection.accessToken.isNotBlank()) {
                while (true) {
                    runCatching { CloudAdminApi.activeWorldTheme(connection) }
                        .onSuccess { WorldThemeState.applyServerTheme(it) }
                    delay(30_000)
                }
            }
        }
        LaunchedEffect(connection.accessToken, selectedTab) {
            if (connection.accessToken.isNotBlank()) {
                if (selectedTab == 10) unreadNoteCount = runCatching { NoteInboxApi.unreadCount(connection) }.getOrDefault(0)
                if (selectedTab == 5) unreadAnnouncementCount = runCatching { AnnouncementApi.unreadCount(connection) }.getOrDefault(0)
                if (selectedTab == 4) unreadSupportCount = runCatching { CustomerSupportApi.unreadCount(connection) }.getOrDefault(0)
                if (selectedTab == 14) pendingFriendRequestCount = runCatching { RelationshipNetworkApi.pendingIncomingCount(connection) }.getOrDefault(0)
            }
            AppFeatureFlags.updateRomanticDiscoveryEnabled(runCatching { CloudAdminApi.romanticDiscoveryEnabled(connection) }.getOrDefault(false))
            premiumAvailable = AppFeatureFlags.countryPaidServicesEnabled &&
                runCatching { memberPremiumCatalogAvailable(connection) }.getOrDefault(false)
            if (!premiumAvailable && selectedTab == 6) selectedTab = 0
        }
        LaunchedEffect(connection.accessToken) {
            AppFeatureFlags.updateRomanticDiscoveryEnabled(runCatching { CloudAdminApi.romanticDiscoveryEnabled(connection) }.getOrDefault(false))
            seekingRomantic = runCatching { CloudProfileApi.load(connection).optBoolean("seeking_romantic", false) }.getOrDefault(false)
        }
        LoveMatchTheme {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                if (Theme2Design.active) {
                    Theme2TopBar(
                        tab = selectedTab, sound = gameSoundEnabled, isAdmin = isAdmin,
                        notificationCount = unreadNoteCount + unreadAnnouncementCount + unreadSupportCount + pendingFriendRequestCount,
                        onBack = { playGameSound(); backTheme2() },
                        onHome = { playGameSound(); openTheme2(0, reset = true) },
                        onSound = { gameSoundEnabled = !gameSoundEnabled; if (gameSoundEnabled) LoveGameAudio.play(true) },
                        onSettings = { openTheme2(16) },
                        onMore = { openTheme2(Theme2Routes.MORE) },
                        onAdmin = { if (isAdmin) openTheme2(7) },
                        onProfile = { openTheme2(3) }
                    )
                } else ThemeTopBarRenderer(
                    layoutId = WorldThemeState.layoutId,
                    fallbackContent = {
                val themedHeader = if (WorldThemeState.isEditorialShell) {
                    Triple("✦", "LOVE MATCH", "나를 이해하고 소중한 인연을 발견하는 공간")
                } else {
                    Triple("❀", "숲속의 인연", "초록빛 길에서 마음을 발견해요")
                }
                ThemeHeaderSlots(
                    structure = WorldThemeState.structure,
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .background(WorldThemeState.palette.surface.copy(alpha = .96f), RoundedCornerShape(18.dp))
                        .border(1.dp, WorldThemeState.palette.secondary.copy(alpha = .72f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    brand = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(38.dp).background(WorldThemeState.palette.primarySoft, RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        val logo = WorldThemeState.activePackageDefinition?.assets?.get("logo")
                            ?.takeIf { it.contentType.startsWith("image/") }
                        if (logo == null) {
                            Text(WorldThemeState.structure.headerSymbol ?: themedHeader.first, color = WorldThemeState.palette.primary, fontSize = 23.sp)
                        } else {
                            coil.compose.AsyncImage(
                                model = logo.publicThemeAssetUrl(),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(WorldThemeState.structure.headerTitle ?: themedHeader.second, color = WorldThemeState.palette.ink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .6.sp, maxLines = 1)
                        Text(WorldThemeState.structure.headerSubtitle ?: themedHeader.third, color = WorldThemeState.palette.muted, fontSize = 9.sp, maxLines = 1)
                    }
                        }
                    },
                    shortcuts = {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        WorldQuickIcon("📜", "공지", selectedTab == 5, { playGameSound(); selectedTab = 5 }, if (unreadAnnouncementCount > 0) "NEW" else null)
                        WorldQuickIcon("💌", "친구", selectedTab == 14, { playGameSound(); selectedTab = 14 }, if (pendingFriendRequestCount > 0) if (pendingFriendRequestCount > 99) "99+" else pendingFriendRequestCount.toString() else null)
                        WorldQuickIcon("✉️", "쪽지", selectedTab == 10, { playGameSound(); selectedTab = 10 }, if (unreadNoteCount > 0) if (unreadNoteCount > 99) "99+" else unreadNoteCount.toString() else null)
                        WorldQuickIcon("🎒", "가방", selectedTab == 11, { playGameSound(); selectedTab = 11 })
                        WorldQuickIcon("🧑‍🚀", "캐릭터", selectedTab == 3, { playGameSound(); selectedTab = 3 })
                        }
                    },
                    controls = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { gameSoundEnabled = !gameSoundEnabled; if (gameSoundEnabled) LoveGameAudio.play(true) }) {
                        Text(if (gameSoundEnabled) "🔊" else "🔇", color = MaterialTheme.colorScheme.primary, fontSize = 17.sp)
                    }
                    Box {
                        TextButton(onClick = { showWorldMenu = true }) { Text("⋯", color = MaterialTheme.colorScheme.primary, fontSize = 23.sp) }
                        DropdownMenu(expanded = showWorldMenu, onDismissRequest = { showWorldMenu = false }) {
                            DropdownMenuItem(text = { Text(appText("고객 지원")) }, onClick = { showWorldMenu = false; selectedTab = 4 })
                            if (premiumAvailable) DropdownMenuItem(text = { Text(appText("프리미엄 공간")) }, onClick = { showWorldMenu = false; selectedTab = 6 })
                            if (isAdmin) DropdownMenuItem(text = { Text(appText("관리자 메뉴")) }, onClick = { showWorldMenu = false; selectedTab = 7 })
                            DropdownMenuItem(text = { Text(appText("로그아웃")) }, onClick = { showWorldMenu = false; playGameSound(); onSignOut() })
                        }
                    }
                        }
                    }
                )
                    }
                )
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = WorldThemeState.palette.background,
                    bottomBar = {
                        if (Theme2Design.active) {
                            if (!Theme2Routes.hideBottom(selectedTab)) {
                                Theme2BottomBar(selectedTab, Theme2Routes.bottomSelected(selectedTab, theme2History, theme2PairMode)) { tab -> playGameSound(); openTheme2(tab, reset = true) }
                            }
                        } else ThemeBottomNavigationRenderer(
                            layoutId = WorldThemeState.layoutId,
                            fallbackContent = {
                        val navigationStyle = WorldThemeState.navigationStyle
                        Surface(
                            color = WorldThemeState.palette.surface,
                            shape = if (navigationStyle == "floating") RoundedCornerShape(SharedCorners.hero) else RoundedCornerShape(0.dp),
                            tonalElevation = 8.dp,
                            shadowElevation = 12.dp,
                            border = BorderStroke(1.dp, WorldThemeState.palette.secondary)
                        ) {
                            val destinations = listOf(
                                    Triple(0, "⌂", "홈"),
                                    Triple(1, "✦", "탐험"),
                                    Triple(2, "♡", "관계망"),
                                    Triple(4, "☏", "도움말"),
                                    Triple(9, "🎁", "출석")
                            )
                            ThemeNavigationSlots(
                                structure = WorldThemeState.structure,
                                destinations = destinations,
                                horizontalPadding = if (navigationStyle == "floating") 12.dp else if (navigationStyle == "compact") 4.dp else 7.dp,
                                verticalPadding = if (navigationStyle == "compact") 4.dp else 7.dp
                            ) { destination ->
                                val (tab, symbol, label) = destination
                                    val selected = selectedTab == tab
                                    Column(
                                        Modifier.width(if (navigationStyle == "compact") 54.dp else 62.dp)
                                            .clip(when (navigationStyle) {
                                                "compact" -> RoundedCornerShape(SharedCorners.control)
                                                "floating" -> RoundedCornerShape(SharedCorners.hero)
                                                else -> RoundedCornerShape(SharedCorners.card)
                                            })
                                            .background(
                                                if (selected) WorldThemeState.palette.primarySoft else Color.Transparent
                                            )
                                            .clickable { playGameSound(); selectedTab = tab }
                                            .padding(vertical = 5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Box(
                                            Modifier.size(30.dp)
                                                .background(
                                                    if (selected) WorldThemeState.palette.secondary else WorldThemeState.palette.surfaceSoft,
                                                    RoundedCornerShape(11.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(symbol, color = if (selected) WorldThemeState.palette.secondaryInk else WorldThemeState.palette.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text(
                                            appText(label),
                                            color = if (selected) WorldThemeState.palette.primary else WorldThemeState.palette.muted,
                                            fontSize = 9.sp,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                            }
                        }
                            }
                        )
                    }
                ) { padding ->
                    Box(Modifier.padding(padding).fillMaxSize()) {
                        ThemeBackdropRenderer(
                            layoutId = WorldThemeState.layoutId,
                            fallbackContent = {
                                ThemeAwareBackdrop(Modifier.matchParentSize(), screen = themeScreenKey(selectedTab))
                            }
                        )
                        CompositionLocalProvider(LocalThemeScreenKey provides themeScreenKey(selectedTab),
                            LocalTheme2BackRegistry provides if (Theme2Design.active) theme2BackRegistry else null) {
                        when (when {
                            !Theme2Design.active && selectedTab in Theme2Routes.presentationOnly -> 0
                            Theme2Design.active && selectedTab in setOf(12, 17, 19) -> Theme2Routes.ROMANCE
                            else -> selectedTab
                        }) {
                            0 -> if (Theme2Design.active) Theme2HomeScreen(
                                onStart = { playGameSound(); openTheme2(Theme2Routes.SELF) }
                            ) else HomeScreen(
                                Modifier.fillMaxSize(), connection,
                                onStart = { playGameSound(); selectedTab = 1 },
                                onFindPartner = { playGameSound(); selectedTab = 13 },
                                onPremium = { selectedTab = 6 },
                                showPremium = premiumAvailable,
                                seekingRomantic = seekingRomantic,
                                onGuessOther = { selectedTab = 12 },
                                onInventory = { selectedTab = 11 },
                                onOpenMail = { selectedTab = 10 },
                                onOpenNotice = { selectedTab = 5 },
                                onOpenSettings = { selectedTab = 16 },
                                onLoveTraining = { selectedTab = 18 },
                                onOpenRelationship = { context ->
                                    selectedRelationshipContextName = context.name
                                    selectedRelationshipNbtiLevel = 1
                                    selectedTab = 2
                                },
                                coreReport = latestLoveReport
                            )
                            1 -> AssessmentScreen(Modifier.fillMaxSize(), connection, onReportReady = { latestLoveReport = it }, onOpenRelationship = { context, level ->
                                playGameSound(); selectedRelationshipContextName = context.name; selectedRelationshipNbtiLevel = level
                                if (Theme2Design.active) { theme2PairMode = false; openTheme2(2) } else selectedTab = 2
                            })
                            2 -> CompatibilityScreen(Modifier.fillMaxSize(), connection, connection.accessToken, latestLoveReport, seekingRomantic = seekingRomantic, initialContext = runCatching { RelationshipContext.valueOf(selectedRelationshipContextName) }.getOrDefault(RelationshipContext.ROMANTIC), initialNbtiLevel = selectedRelationshipNbtiLevel, theme2PairMode = theme2PairMode, onTheme2Core = { openTheme2(1) }, onTheme2Friends = { openTheme2(14) }, onPartnerReportReady = { latestPartnerReport = it }, onGuessOther = { if (Theme2Design.active) openTheme2(8) else selectedTab = 8 }, onOpenProfile = { if (Theme2Design.active) openTheme2(3) else selectedTab = 3 })
                            3 -> PersonalProfileScreen(Modifier.fillMaxSize(), latestLoveReport, latestPartnerReport, connection, seekingRomantic, onSeekingRomanticChange = { seekingRomantic = it }, onAccountDeleted = onSignOut, onTheme2Aux = if (Theme2Design.active) ({ openTheme2(it) }) else null)
                            4 -> CustomerSupportScreen(connection, Modifier.fillMaxSize())
                            5 -> AnnouncementScreen(connection, Modifier.fillMaxSize())
                            6 -> if (premiumAvailable) PremiumServicesScreen(connection, Modifier.fillMaxSize()) else HomeScreen(Modifier.fillMaxSize(), connection, onStart = { selectedTab = 1 }, onFindPartner = { selectedTab = 13 }, onPremium = { selectedTab = 6 }, showPremium = false, seekingRomantic = seekingRomantic, onGuessOther = { selectedTab = 12 }, onInventory = { selectedTab = 11 }, onLoveTraining = { selectedTab = 18 }, coreReport = latestLoveReport)
                            7 -> if (isAdmin) AdminCenterScreen(connection, Modifier.fillMaxSize()) else CustomerSupportScreen(connection, Modifier.fillMaxSize())
                            8 -> GuessOtherNbtiScreen(Modifier.fillMaxSize()) { if (Theme2Design.active) backTheme2() else selectedTab = 0 }
                            9 -> AttendanceEventScreen(Modifier.fillMaxSize(), connection)
                            10 -> NoteInboxScreen(connection, Modifier.fillMaxSize())
                            14 -> FriendRequestsInboxScreen(connection, Modifier.fillMaxSize(), onPendingCountChanged = { pendingFriendRequestCount = it })
                            15 -> if (!Theme2Design.active || AppFeatureFlags.romanticDiscoveryAvailable) MemberDiscoveryScreen(connection, Modifier.fillMaxSize(), onBack = { if (Theme2Design.active) backTheme2() else selectedTab = 13 })
                                else Theme2RomanceLanding(onPair = { openTheme2(Theme2Routes.PAIR) }, onFriends = { openTheme2(14) },
                                    onExplore = null, onGuess = { openTheme2(8) }, onRelation = { openTheme2(Theme2Routes.SELF) })
                            16 -> if (Theme2Design.active) Theme2SettingsScreen(
                                sound = gameSoundEnabled, onSound = { gameSoundEnabled = it },
                                onProfile = { openTheme2(3) }, onNotice = { openTheme2(5) },
                                onSupport = { openTheme2(4) },
                                onPremium = if (premiumAvailable) ({ openTheme2(6) }) else null,
                                onSignOut = onSignOut
                            ) else WorldSettingsScreen(Modifier.fillMaxSize(), soundEnabled = gameSoundEnabled, onSoundChange = { gameSoundEnabled = it }, onProfile = { selectedTab = 3 }, onSupport = { selectedTab = 4 }, onPremium = { selectedTab = 6 }, showPremium = premiumAvailable, onBack = { selectedTab = 0 }, onSignOut = onSignOut)
                            Theme2Routes.SELF -> Theme2SelfScreen(
                                onCore = { playGameSound(); openTheme2(1) },
                                onRelation = theme2OpenRelation,
                                onInner = { playGameSound(); openTheme2(Theme2Routes.INNER) }
                            )
                            Theme2Routes.POINTS -> Theme2PointsScreen(connection, premiumAvailable,
                                onAttendance = { openTheme2(9) }, onPremium = { openTheme2(6) })
                            Theme2Routes.INNER -> Theme2InnerScreen(connection)
                            Theme2Routes.PAIR -> Theme2PairScreen(
                                onPair = openTheme2Pair, onSelf = { openTheme2(Theme2Routes.SELF) },
                                onFriends = { openTheme2(14) },
                                onExplore = if (AppFeatureFlags.romanticDiscoveryAvailable) ({ openTheme2(15) }) else null,
                                checking = checkingCompatibilityAccess
                            )
                            Theme2Routes.ROMANCE -> Theme2RomanceLanding(
                                onPair = { openTheme2(Theme2Routes.PAIR) },
                                onFriends = { openTheme2(14) },
                                onExplore = if (AppFeatureFlags.romanticDiscoveryAvailable) ({ openTheme2(15) }) else null,
                                onGuess = { openTheme2(8) }, onRelation = { openTheme2(Theme2Routes.SELF) }
                            )
                            Theme2Routes.RECORDS -> Theme2RecordsLanding(
                                onReports = { openTheme2(11) }, onTitles = { openTheme2(Theme2Routes.TITLES) },
                                onAppearance = { openTheme2(Theme2Routes.APPEARANCE) }
                            )
                            Theme2Routes.TRAINING -> Theme2TrainingLanding { openTheme2(it) }
                            in Theme2Routes.modeRoutes -> key(selectedTab) {
                                LoveTrainingTowerExperienceScreen(connection.accessToken, Modifier.fillMaxSize(),
                                    onBack = { backTheme2() }, coreReport = latestLoveReport,
                                    initialMode = Theme2Routes.trainingMode(selectedTab))
                            }
                            Theme2Routes.TITLES, Theme2Routes.APPEARANCE -> ReportInventoryScreen(
                                Modifier.fillMaxSize(), connection,
                                onOpenCore = { openTheme2(1) },
                                onOpenRelationship = { relationship, level ->
                                    theme2PairMode = false
                                    selectedRelationshipContextName = relationship.name
                                    selectedRelationshipNbtiLevel = level
                                    openTheme2(2)
                                },
                                theme2Section = if (selectedTab == Theme2Routes.TITLES) "titles" else "appearance"
                            )
                            Theme2Routes.MORE -> Theme2MoreScreen(buildList {
                                add(Theme2MenuItem("♙", "내 프로필", "계정과 성장 기록") { openTheme2(3) })
                                add(Theme2MenuItem("★", "포인트", "지갑 및 출석") { openTheme2(Theme2Routes.POINTS) })
                                add(Theme2MenuItem("✉", "쪽지함", if (unreadNoteCount > 0) "새 쪽지 $unreadNoteCount" else "받은 쪽지 확인") { openTheme2(10) })
                                add(Theme2MenuItem("♙", "친구", if (pendingFriendRequestCount > 0) "새 요청 $pendingFriendRequestCount" else "친구 요청 확인") { openTheme2(14) })
                                add(Theme2MenuItem("✦", "공지사항", if (unreadAnnouncementCount > 0) "새 공지" else "앱 소식") { openTheme2(5) })
                                add(Theme2MenuItem("?", "고객센터", if (unreadSupportCount > 0) "새 답변" else "문의 및 도움말") { openTheme2(4) })
                                if (premiumAvailable) add(Theme2MenuItem("★", "프리미엄", "추가 서비스") { openTheme2(6) })
                                add(Theme2MenuItem("⚙", "설정", "계정 및 효과음") { openTheme2(16) })
                                if (isAdmin) add(Theme2MenuItem("♔", "관리자", "운영 설정") { openTheme2(7) })
                            })
                            17 -> RomanceJournalScreen(connection.accessToken, Modifier.fillMaxSize(), onBack = { selectedTab = 13 }, onOpenReports = { selectedTab = 11 })
                            18 -> if (Theme2Design.active) Theme2TrainingLanding { openTheme2(it) } else LoveTrainingTowerScreen(connection.accessToken, Modifier.fillMaxSize(), onBack = { selectedTab = 0 }, coreReport = latestLoveReport)
                            19 -> RomanceStoryScreen(connection, Modifier.fillMaxSize(), onBack = { selectedTab = 13 })
                            12 -> RelationshipQuestScreen(connection.accessToken, Modifier.fillMaxSize(), onBack = { if (Theme2Design.active) backTheme2() else selectedTab = 13 }, onGuessOther = { if (Theme2Design.active) openTheme2(8) else selectedTab = 8 }, initialRealm = "romantic")
                            13 -> if (Theme2Design.active) Theme2RomanceLanding(
                                onPair = { openTheme2(Theme2Routes.PAIR) }, onFriends = { openTheme2(14) },
                                onExplore = if (AppFeatureFlags.romanticDiscoveryAvailable) ({ openTheme2(15) }) else null,
                                onGuess = { openTheme2(8) }, onRelation = { openTheme2(Theme2Routes.SELF) }
                            ) else RomanceGardenScreen(
                                Modifier.fillMaxSize(),
                                onDiscover = { selectedTab = 15 },
                                onCompatibility = {
                                    if (!checkingCompatibilityAccess) {
                                        checkingCompatibilityAccess = true
                                        compatibilityGateMessage = ""
                                        appScope.launch {
                                            try {
                                                val friends = RelationshipNetworkApi.connections(connection).count { item ->
                                                    item.status == "accepted" &&
                                                        (item.requesterType == "friend" || item.recipientType == "friend")
                                                }
                                                if (friends > 0) {
                                                    selectedRelationshipContextName = RelationshipContext.ROMANTIC.name
                                                    selectedRelationshipNbtiLevel = 0
                                                    selectedTab = 2
                                                } else {
                                                    showCompatibilityFriendRequired = true
                                                }
                                            } catch (error: Exception) {
                                                compatibilityGateMessage = error.message
                                                    ?.takeIf { it.isNotBlank() }
                                                    ?: "친구 연결 상태를 확인하지 못했습니다. 잠시 후 다시 시도해 주세요."
                                                showCompatibilityFriendRequired = true
                                            } finally {
                                                checkingCompatibilityAccess = false
                                            }
                                        }
                                    }
                                },
                                onRomanceScenario = { selectedTab = 19 },
                                onBack = { selectedTab = 0 }
                            )
                            11 -> ReportInventoryScreen(
                                Modifier.fillMaxSize(), connection,
                                onOpenCore = { playGameSound(); if (Theme2Design.active) openTheme2(1) else selectedTab = 1 },
                                onOpenRelationship = { relationship, level ->
                                    playGameSound(); selectedRelationshipContextName = relationship.name; selectedRelationshipNbtiLevel = level
                                    if (Theme2Design.active) { theme2PairMode = false; openTheme2(2) } else selectedTab = 2
                                },
                                theme2Section = if (Theme2Design.active) "reports" else null
                            )
                            else -> PersonalProfileScreen(Modifier.fillMaxSize(), latestLoveReport, latestPartnerReport, connection, seekingRomantic, onSeekingRomanticChange = { seekingRomantic = it }, onAccountDeleted = onSignOut)
                        }
                        }
                        FriendPresenceMonitor(connection, appForeground, Modifier.align(Alignment.TopCenter))
                    }
                    if (showCompatibilityFriendRequired) {
                        ThemeScopedAlertDialog(
                            onDismissRequest = { showCompatibilityFriendRequired = false; compatibilityGateMessage = "" },
                            title = { Text(if (compatibilityGateMessage.isBlank()) "친구 연결이 필요해요" else "접근 상태를 확인할 수 없어요") },
                            text = {
                                Text(
                                    compatibilityGateMessage.ifBlank {
                                        "궁합의 별자리는 친구로 연결된 상대가 있어야 이용할 수 있어요. 인연 탐색에서 친구 연결 요청을 보내고, 상대방이 수락하면 입장할 수 있습니다."
                                    }
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    showCompatibilityFriendRequired = false
                                    compatibilityGateMessage = ""
                                    if (Theme2Design.active) openTheme2(if (AppFeatureFlags.romanticDiscoveryAvailable) 15 else 14) else selectedTab = 15
                                }) { Text(if (Theme2Design.active && !AppFeatureFlags.romanticDiscoveryAvailable) "친구 메뉴로 이동" else "인연 탐색으로 이동") }
                            },
                            dismissButton = {
                                TextButton(onClick = {
                                    showCompatibilityFriendRequired = false
                                    compatibilityGateMessage = ""
                                }) { Text("닫기") }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun ThemeAssetReference.publicThemeAssetUrl(): String =
    BuildConfig.SUPABASE_URL.trimEnd('/') + "/storage/v1/object/public/theme-assets/" +
        path.split('/').joinToString("/") { Uri.encode(it) }

@Composable
internal fun ThemeAwareBackdrop(modifier: Modifier = Modifier, screen: String = LocalThemeScreenKey.current) {
    val activePackage = WorldThemeState.activePackageDefinition
    val asset = activePackage?.backgroundAssetFor(screen)
    val palette = WorldThemeState.palette
    val builtIn = WorldThemeState.selectedId == WorldThemeState.DEFAULT_THEME_ID
    val effect = WorldThemeState.structure.backdropEffect
    val firefliesEnabled = effect == "fireflies" || (effect == "default" && builtIn)
    Box(modifier = modifier.background(palette.background)) {
        if (asset != null) {
            // Encode each path segment; package validation disallows traversal and foreign IDs.
            val url = asset.publicThemeAssetUrl()
            coil.compose.AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (Theme2Design.active) {
            Image(
                painter = painterResource(if (screen == "home") R.drawable.theme2_home else R.drawable.theme2_garden),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (builtIn) {
            Image(
                painter = painterResource(id = R.drawable.world_theme1_game_background),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (firefliesEnabled) {
            ThemeFireflies(activePackage, Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun ThemeFireflies(theme: ThemePackageDefinition?, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "theme_backdrop")
    // Animations are bounded and theme-local. Non-looping motion entries do not drive ambient loops.
    val driftDuration = theme?.motion?.get("backdrop_drift")?.takeIf { it.loop }?.durationMillis?.coerceIn(300, 12000) ?: 5200
    val shimmerDuration = theme?.motion?.get("backdrop_shimmer")?.takeIf { it.loop }?.durationMillis?.coerceIn(300, 12000) ?: 1800
    val drift by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(driftDuration), RepeatMode.Reverse),
        label = "world_drift"
    )
    val shimmer by transition.animateFloat(
        initialValue = .25f, targetValue = .85f,
        animationSpec = infiniteRepeatable(tween(shimmerDuration), RepeatMode.Reverse),
        label = "world_shimmer"
    )
    val palette = WorldThemeState.palette
    ComposeCanvas(modifier) {
        val w = size.width
        val h = size.height
        val fireflies = listOf(
            Offset(w * (.13f + drift * .025f), h * .28f),
            Offset(w * .31f, h * (.47f - drift * .018f)),
            Offset(w * (.69f - drift * .02f), h * .34f),
            Offset(w * .84f, h * (.52f + drift * .02f)),
            Offset(w * .54f, h * (.73f - drift * .015f))
        )
        fireflies.forEachIndexed { index, point ->
            val alpha = shimmer * if (index % 2 == 0) .78f else .48f
            drawCircle(palette.primarySoft.copy(alpha = alpha * .20f), 15.dp.toPx(), point)
            drawCircle(palette.secondary.copy(alpha = alpha), 2.2.dp.toPx(), point)
        }
    }
}

@Composable
private fun WorldThemeHomeFrame(
    modifier: Modifier = Modifier,
    accent: Color,
    content: @Composable () -> Unit
) {
    Box(
        modifier.fillMaxSize()
            .border(2.dp, accent.copy(alpha = .24f), RoundedCornerShape(18.dp))
            .padding(2.dp)
    ) {
        content()
    }
}

@Composable
private fun ForestWorldHomeScreen(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    WorldThemeHomeFrame(modifier, Color(0xFF568B69), content)
}

@Composable
private fun GardenWorldHomeScreen(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    WorldThemeHomeFrame(modifier, Color(0xFFCB829F), content)
}

@Composable
private fun MoonWorldHomeScreen(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    WorldThemeHomeFrame(modifier, Color(0xFF7189C5), content)
}

@Composable
private fun AtelierWorldHomeScreen(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    WorldThemeHomeFrame(modifier, Color(0xFFB58B70), content)
}

@Composable
private fun AfterglowWorldHomeScreen(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    WorldThemeHomeFrame(modifier, Color(0xFFD58A68), content)
}

@Composable
private fun PixelGameTile(
    icon: String,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ThemeScopedCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF263252)),
        border = BorderStroke(2.dp, accent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.size(38.dp).background(accent.copy(alpha = .18f), RoundedCornerShape(6.dp))
                        .border(1.dp, accent, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) { Text(icon, fontSize = 21.sp) }
                Text("▶", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
            Text(title, color = Color(0xFFFFF4D9), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(subtitle, color = Color(0xFFB9C8E3), fontSize = 10.sp, lineHeight = 14.sp, maxLines = 2)
            Spacer(Modifier.weight(1f))
            Text("STAGE SELECT  ›", color = accent, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = .6.sp)
        }
    }
}

@Composable
private fun PixelAdventureHomeScreen(
    modifier: Modifier = Modifier,
    onStart: () -> Unit,
    onInventory: () -> Unit,
    onOpenMail: () -> Unit,
    onOpenNotice: () -> Unit,
    onOpenSettings: () -> Unit,
    onLoveTraining: () -> Unit,
    onOpenRelationship: (RelationshipContext) -> Unit
) {
    Box(modifier.fillMaxSize()) {
        ThemeAwareBackdrop(Modifier.matchParentSize())
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThemeScopedCard(
                colors = CardDefaults.cardColors(containerColor = Color(0xE91D2948)),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(2.dp, Color(0xFFFFC56B))
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("✦ PIXEL ADVENTURE ✦", color = Color(0xFFFFC56B), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Text("나를 발견하는 여섯 개의 스테이지", color = Color(0xFFFFF4D9), fontSize = 20.sp, fontWeight = FontWeight.Black, lineHeight = 26.sp)
                    Text("원하는 공간을 선택해 나와 관계의 새로운 장면을 탐험하세요.", color = Color(0xFFC7D5EB), fontSize = 11.sp, lineHeight = 17.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                PixelGameTile("🔮", "CORE DNA", "나의 기본 성향과 마음 탐색", Color(0xFFFFC56B), Modifier.weight(1f).height(132.dp), onStart)
                PixelGameTile("💗", "LOVE DNA", "사랑과 관계 속의 나", Color(0xFFFF8EAD), Modifier.weight(1f).height(132.dp)) { onOpenRelationship(RelationshipContext.ROMANTIC) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                PixelGameTile("🤝", "FRIEND NBTI", "친구와 소통하는 방식", Color(0xFF74D8C8), Modifier.weight(1f).height(132.dp)) { onOpenRelationship(RelationshipContext.FRIENDSHIP) }
                PixelGameTile("🧭", "WORK NBTI", "일과 협업 속의 나", Color(0xFF91B9FF), Modifier.weight(1f).height(132.dp)) { onOpenRelationship(RelationshipContext.WORKPLACE) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                PixelGameTile("🏡", "FAMILY NBTI", "가족 안에서의 나", Color(0xFFFFB978), Modifier.weight(1f).height(132.dp)) { onOpenRelationship(RelationshipContext.FAMILY) }
                PixelGameTile("⚔️", "LOVE TRAINING", "대화 훈련과 상황극", Color(0xFFC5A2FF), Modifier.weight(1f).height(132.dp), onLoveTraining)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onInventory, modifier = Modifier.weight(1f)) { Text("🎒 기록 보관함", color = Color(0xFFFFD58C), fontSize = 11.sp) }
                TextButton(onClick = onOpenMail, modifier = Modifier.weight(1f)) { Text("✉ 쪽지함", color = Color(0xFFFFD58C), fontSize = 11.sp) }
                TextButton(onClick = onOpenNotice, modifier = Modifier.weight(1f)) { Text("📜 공지", color = Color(0xFFFFD58C), fontSize = 11.sp) }
                TextButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) { Text("⚙ 설정", color = Color(0xFFFFD58C), fontSize = 11.sp) }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier = Modifier, connection: SupabaseConnection, onStart: () -> Unit,
    onFindPartner: () -> Unit, onPremium: () -> Unit, showPremium: Boolean,
    seekingRomantic: Boolean, onGuessOther: () -> Unit, onInventory: () -> Unit,
    onOpenMail: () -> Unit = {}, onOpenNotice: () -> Unit = {}, onOpenSettings: () -> Unit = {},
    onLoveTraining: () -> Unit = {}, onOpenRelationship: (RelationshipContext) -> Unit = {}, coreReport: LoveDnaReport? = null
) {
    val context = LocalContext.current
    val worldQuestProgress = remember(connection.accessToken) { CharacterQuestProgressStore.load(context, connection.accessToken) }
    val worldAssessmentStageCount = remember(connection.accessToken, coreReport?.answeredCount, coreReport?.totalCount) {
        completedCharacterAssessmentStages(context, connection.accessToken, coreReport).size.coerceIn(0, 15)
    }
    val worldCharacterLevel = loveCharacterLevelSnapshot(characterTotalXp(worldAssessmentStageCount, worldQuestProgress.totalXp))
    var selectedWorldPlace by remember { mutableStateOf<String?>(null) }
    var playerX by remember { mutableFloatStateOf(0f) }
    var playerY by remember { mutableFloatStateOf(0f) }
    var playerFacing by remember { mutableStateOf("↓") }
    var playerStep by remember { mutableIntStateOf(0) }
    var playerMoving by remember { mutableStateOf(false) }
    var worldMapScale by remember { mutableFloatStateOf(1f) }
    var worldMapPanX by remember { mutableFloatStateOf(0f) }
    var worldMapPanY by remember { mutableFloatStateOf(0f) }
    val gestureMapScale by rememberUpdatedState(worldMapScale)
    val gestureMapPanX by rememberUpdatedState(worldMapPanX)
    val gestureMapPanY by rememberUpdatedState(worldMapPanY)
    var lastProximityPlace by remember { mutableStateOf<String?>(null) }
    val walkTransition = rememberInfiniteTransition(label = "world_player_walk")
    val walkBounce by walkTransition.animateFloat(
        initialValue = -2.5f, targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(180), RepeatMode.Reverse),
        label = "world_player_step"
    )
    // Ambient world lighting breathes gently to make the map feel alive.
    val worldLightTransition = rememberInfiniteTransition(label = "world_ambient_lighting")
    val ambientGlow by worldLightTransition.animateFloat(
        initialValue = .34f, targetValue = .88f,
        animationSpec = infiniteRepeatable(tween(2100), RepeatMode.Reverse),
        label = "world_ambient_glow"
    )
    val fireflyDrift by worldLightTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200), RepeatMode.Restart),
        label = "world_firefly_drift"
    )
    fun movePlayer(dx: Float, dy: Float, direction: String) {
        val nextX = (playerX + dx).coerceIn(-105f, 105f)
        val nextY = (playerY + dy).coerceIn(-120f, 145f)
        playerX = nextX
        playerY = nextY
        playerFacing = direction
        playerStep = 1 - playerStep

        // Approximate landmark coordinates in the walkable world-map area.
        val landmarks = listOf(
            Triple("cave", -88f, 0f),
            Triple("romance", 0f, -88f),
            Triple("lab", 88f, 0f),
            Triple("treasure", 0f, 112f),
            Triple("training", 88f, 112f),
            Triple("friendship", -88f, -112f),
            Triple("workplace", 88f, -112f),
            Triple("family", -88f, 112f)
        )
        val nearest = landmarks.minByOrNull { place ->
            val x = nextX - place.second
            val y = nextY - place.third
            x * x + y * y
        }
        if (nearest != null) {
            val x = nextX - nearest.second
            val y = nextY - nearest.third
            val distanceSquared = x * x + y * y
            if (distanceSquared <= 1156f && lastProximityPlace != nearest.first) {
                lastProximityPlace = nearest.first
                selectedWorldPlace = nearest.first
            } else if (distanceSquared > 2704f) {
                lastProximityPlace = null
            }
        }
    }
    var sharedAppearance by remember { mutableStateOf(SharedCharacterAppearance()) }
    var sharedNickname by remember { mutableStateOf("모험가") }
    var sharedEquippedTitle by remember { mutableStateOf("") }
    var sharedMemoryBadgeIcon by remember { mutableStateOf("") }
    var sharedMemoryBadgeName by remember { mutableStateOf("") }
    var worldMapVisitors by remember { mutableStateOf<List<WorldMapVisitor>>(emptyList()) }
    var visitorsLoading by remember { mutableStateOf(false) }
    val visitorsScope = rememberCoroutineScope()
    LaunchedEffect(connection.accessToken) {
        visitorsLoading = true
        worldMapVisitors = runCatching { RelationshipNetworkApi.worldMapVisitors(connection) }.getOrDefault(emptyList())
        visitorsLoading = false
    }
    val worldBadgeTier = when (sharedMemoryBadgeName) {
        "첫 설렘" -> 1
        "추억 수집가" -> 2
        "마음 기록가" -> 3
        "사랑 이야기 작가" -> 4
        "추억 앨범 마스터" -> 5
        else -> 0
    }
    val worldBadgeGlow = when (worldBadgeTier) {
        1 -> Color(0xFF9BCB9E)
        2 -> Color(0xFF91C9D8)
        3 -> Color(0xFFE7A8C8)
        4 -> Color(0xFFE7A96F)
        5 -> Color(0xFFFFD66F)
        else -> Color(0xFFFFD995)
    }
    val titleSigil = when {
        sharedEquippedTitle.contains("별") || sharedEquippedTitle.contains("은하") -> "✦"
        sharedEquippedTitle.contains("사랑") || sharedEquippedTitle.contains("마음") -> "♡"
        sharedEquippedTitle.contains("숲") || sharedEquippedTitle.contains("자연") -> "❀"
        sharedEquippedTitle.isNotBlank() -> "♛"
        else -> ""
    }
    LaunchedEffect(connection.accessToken) {
        context.profileDataStore.data.collect { prefs ->
            sharedNickname = prefs[ProfileNameKey].orEmpty().ifBlank { "모험가" }
            sharedEquippedTitle = characterTitleStorageKeys(connection.accessToken)?.let { prefs[it.second] }.orEmpty()
            sharedMemoryBadgeIcon = prefs[RomanceMemoryBadgeIconKey].orEmpty()
            sharedMemoryBadgeName = prefs[RomanceMemoryBadgeNameKey].orEmpty()
            sharedAppearance = SharedCharacterAppearance(
                avatarGender = prefs[ProfileAvatarGenderKey] ?: "female",
                avatarStyle = prefs[ProfileAvatarStyleKey]?.toIntOrNull() ?: 0,
                photoUri = prefs[ProfilePhotoUriKey],
                equippedAppearance = prefs[EquippedAppearanceKey].orEmpty(),
                outfit = prefs[EquippedOutfitKey].orEmpty(),
                hairstyle = prefs[EquippedHairKey].orEmpty(),
                hat = prefs[EquippedHatKey].orEmpty(),
                accessory = prefs[EquippedAccessoryKey].orEmpty(),
                wings = prefs[EquippedWingsKey].orEmpty(),
                aura = prefs[EquippedAuraKey].orEmpty()
            )
        }
    }
    var attendanceMessage by remember { mutableStateOf("오늘의 출석 보물이 기다리고 있어요.") }
    var attendanceBusy by remember { mutableStateOf(false) }
    var attendanceRewardOpened by rememberSaveable { mutableStateOf(false) }
    val attendanceScope = rememberCoroutineScope()

    // World artwork and HUD colors are derived from the active theme package.
    val activePalette = WorldThemeState.palette
    val mapSkyTop = activePalette.primaryDark
    val mapSkyBottom = activePalette.primarySoft
    val mapMountainColor = activePalette.primary.copy(alpha = .78f)
    val mapFarHillColor = activePalette.secondary.copy(alpha = .72f)
    val mapNearHillColor = activePalette.primaryDark.copy(alpha = .88f)
    val mapLightColor = activePalette.secondary.copy(alpha = .88f)
    val hudPanelColor = activePalette.surface.copy(alpha = .94f)
    val hudAccentColor = activePalette.secondary
    val worldSceneTitle = "마음이 이어지는 판타지 월드"


    // Portal identities remain distinct, while their visual palette belongs to the active theme.
    val portalTints = listOf(
        activePalette.primary,
        activePalette.secondary,
        activePalette.primarySoft,
        activePalette.secondaryInk
    )

    Box(modifier.fillMaxSize()) {
        val structure = WorldThemeState.structure
        Column(
            Modifier.fillMaxSize().padding(horizontal = structure.homePadding.dp),
            verticalArrangement = Arrangement.spacedBy(structure.homeSpacing.dp)
        ) {
            for (slot in structure.homeOrder) {
                key(slot) {
                    when (slot) {
                        "profile" -> {
                            // Host-owned player HUD.
                            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.Top) {
                Surface(color=hudPanelColor, shape=RoundedCornerShape(16.dp), border=BorderStroke(1.dp,hudAccentColor.copy(alpha=.8f)), shadowElevation=8.dp) {
                    Row(Modifier.padding(8.dp),verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(58.dp).background(activePalette.primaryDark,RoundedCornerShape(13.dp)).border(1.dp,hudAccentColor.copy(alpha = .9f),RoundedCornerShape(13.dp)),contentAlignment=Alignment.Center) {
                            SharedCharacterAvatar(
                                avatarGender=sharedAppearance.avatarGender, avatarStyle=sharedAppearance.avatarStyle,
                                photoUri=sharedAppearance.photoUri, equippedAppearance=sharedAppearance.equippedAppearance,
                                outfit=sharedAppearance.outfit, hairstyle=sharedAppearance.hairstyle, hat=sharedAppearance.hat,
                                accessory=sharedAppearance.accessory, wings=sharedAppearance.wings, aura=sharedAppearance.aura,
                                modifier=Modifier.fillMaxSize().padding(2.dp), fontSize=42.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.width(112.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            Text("$sharedNickname  Lv. ${worldCharacterLevel.level}",color=activePalette.secondaryInk,fontSize=11.sp,fontWeight=FontWeight.Black)
                            Box(Modifier.fillMaxWidth().height(8.dp).background(activePalette.primaryDark.copy(alpha = .28f),RoundedCornerShape(8.dp))) {
                                Box(Modifier.fillMaxWidth().fillMaxHeight().background(activePalette.primary,RoundedCornerShape(8.dp)))
                            }
                            Text("HP  100 / 100",color=activePalette.surface,fontSize=9.sp,fontWeight=FontWeight.Bold)
                            Box(Modifier.fillMaxWidth().height(6.dp).background(activePalette.primarySoft,RoundedCornerShape(8.dp))) {
                                Box(Modifier.fillMaxWidth().fillMaxHeight().background(activePalette.secondary,RoundedCornerShape(8.dp)))
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(1.dp))
                            }
                        }
                        "title" -> {
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Column {
                    Text("✦ LOVE MATCH WORLD",color=activePalette.ink,fontSize=14.sp,fontWeight=FontWeight.Black,letterSpacing=1.1.sp)
                    Text(worldSceneTitle,color=activePalette.muted,fontSize=10.sp)
                }
                Spacer(Modifier.weight(1f))
                Surface(color=hudPanelColor.copy(alpha = .72f),shape=RoundedCornerShape(50.dp),border=BorderStroke(1.dp,hudAccentColor.copy(alpha=.6f))) {
                    Text("🧭 월드맵",Modifier.padding(horizontal=10.dp,vertical=6.dp),color=activePalette.secondaryInk,fontSize=10.sp,fontWeight=FontWeight.Bold)
                }
                            }
                        }
                        "world" -> {
                            // Host-owned interactive world and controls.
                            Box(Modifier.weight(1f).fillMaxWidth()) {
                // Use the full-bleed illustrated background instead of drawing a framed mini-map.
                Box(Modifier.fillMaxSize().pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (gestureMapScale * zoom).coerceIn(1f, 1.75f)
                        worldMapScale = nextScale
                        val maxPanX = size.width * (nextScale - 1f) / 2f
                        val maxPanY = size.height * (nextScale - 1f) / 2f
                        worldMapPanX = (gestureMapPanX + pan.x).coerceIn(-maxPanX, maxPanX)
                        worldMapPanY = (gestureMapPanY + pan.y).coerceIn(-maxPanY, maxPanY)
                    }
                }.graphicsLayer {
                    scaleX = worldMapScale
                    scaleY = worldMapScale
                    translationX = worldMapPanX
                    translationY = worldMapPanY
                }) {
                // Four landmarks are spread through the landscape like explorable RPG locations.
                Box(Modifier.fillMaxSize().padding(end = 58.dp)) {
                    WorldPortal("💎","CORE DNA","나의 성향과 마음 탐색",Modifier.align(Alignment.TopStart).offset(x=22.dp,y=34.dp),portalTints[3],compact=true) { selectedWorldPlace="lab" }
                    WorldPortal("🌹","로맨스 가든","사랑과 인연의 정원",Modifier.align(Alignment.TopEnd).offset(x=(-12).dp,y=92.dp),portalTints[0],special=true,compact=true) { selectedWorldPlace="romance" }
                    WorldPortal("🏛️","기억의 보물창고","모험과 검사 기록",Modifier.align(Alignment.BottomStart).offset(x=18.dp,y=(-42).dp),portalTints[2],compact=true) { selectedWorldPlace="treasure" }
                    WorldPortal("🗼","러브트레이딩","대화와 관계 성장",Modifier.align(Alignment.BottomEnd).offset(x=(-8).dp,y=(-104).dp),portalTints[1],compact=true) { selectedWorldPlace="training" }
                }
                // Utility icons form a quiet vertical game HUD rail instead of a crowded icon grid.
                Column(
                    Modifier.align(Alignment.CenterEnd).padding(end=7.dp),
                    verticalArrangement=Arrangement.spacedBy(8.dp),
                    horizontalAlignment=Alignment.CenterHorizontally
                ) {
                    WorldHudIcon("✉","쪽지") { onOpenMail() }
                    WorldHudIcon("📜","공지") { onOpenNotice() }
                    WorldHudIcon("👥","친구") { onFindPartner() }
                    WorldHudIcon("🎒","가방") { onInventory() }
                    WorldHudIcon("🎁","출석") {
                        attendanceScope.launch {
                            attendanceBusy=true
                            try {
                                val result=CloudAdminApi.markAttendance(connection)
                                val checkedIn=result.optBoolean("checked_in")
                                attendanceRewardOpened=checkedIn || attendanceRewardOpened
                                attendanceMessage=if(checkedIn) "+${result.optInt("points_awarded")}P 획득!" else "오늘 보상은 이미 받았어요."
                            } catch(e:Exception) { attendanceMessage=e.message ?: "출석 처리에 실패했습니다." }
                            finally { attendanceBusy=false }
                        }
                    }
                    WorldHudIcon("⚙","설정") { onOpenSettings() }
                }
                if (worldMapVisitors.isNotEmpty()) {
                    Row(
                        Modifier.align(Alignment.TopStart).padding(start=5.dp, top=5.dp),
                        horizontalArrangement=Arrangement.spacedBy(7.dp),
                        verticalAlignment=Alignment.Top
                    ) {
                        worldMapVisitors.take(3).forEach { visitor ->
                            Column(horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(2.dp)) {
                                Box(Modifier.size(39.dp)
                                    .background(activePalette.primaryDark.copy(alpha = .72f), RoundedCornerShape(22.dp))
                                    .border(1.5.dp, hudAccentColor, RoundedCornerShape(22.dp)),
                                    contentAlignment=Alignment.Center) {
                                    SharedCharacterAvatar(
                                        avatarGender=visitor.avatarGender,
                                        avatarStyle=visitor.avatarStyle,
                                        photoUri=null,
                                        equippedAppearance="",
                                        modifier=Modifier.fillMaxSize().padding(2.dp),
                                        fontSize=27.sp
                                    )
                                    if (visitor.badgeIcon.isNotBlank()) {
                                        Surface(
                                            Modifier.align(Alignment.TopEnd).offset(x=3.dp,y=(-3).dp),
                                            color=activePalette.primaryDark, shape=RoundedCornerShape(50),
                                            border=BorderStroke(1.dp,hudAccentColor)
                                        ) { Text(visitor.badgeIcon,Modifier.padding(horizontal=3.dp,vertical=1.dp),fontSize=9.sp) }
                                    }
                                }
                                Surface(color=activePalette.primaryDark.copy(alpha = .84f),shape=RoundedCornerShape(6.dp)) {
                                    Column(Modifier.padding(horizontal=5.dp,vertical=2.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                        Text(visitor.nickname, color=activePalette.secondaryInk, fontSize=9.sp, fontWeight=FontWeight.Bold, maxLines=1)
                                        if (visitor.badgeName.isNotBlank()) Text(visitor.badgeName,color=activePalette.secondaryInk,fontSize=9.sp,maxLines=1)
                                        if (visitor.equippedTitle.isNotBlank()) Text("✦ ${visitor.equippedTitle}",color=hudAccentColor,fontSize=9.sp,maxLines=1)
                                    }
                                }
                            }
                        }
                    }
                }
                // Player avatar is independently movable over the world scene.
                Box(Modifier.align(Alignment.Center).offset(x=playerX.dp,y=playerY.dp),contentAlignment=Alignment.Center) {
                    Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(0.dp)) {
                        Text(playerFacing,color=activePalette.secondaryInk,fontSize=15.sp,fontWeight=FontWeight.Black)
                        Box(Modifier.size(52.dp).offset(y=if(playerMoving) walkBounce.dp else 0.dp)
                            .background(worldBadgeGlow.copy(alpha=if(worldBadgeTier>0) .20f else .08f),RoundedCornerShape(26.dp))
                            .border((if(worldBadgeTier>=4) 3.dp else 2.dp),worldBadgeGlow.copy(alpha=if(worldBadgeTier>0) 1f else .75f),RoundedCornerShape(26.dp)),
                            contentAlignment=Alignment.Center) {
                            Box(Modifier.size(46.dp).background(hudPanelColor.copy(alpha = .82f),RoundedCornerShape(23.dp))
                                .border(1.dp,hudAccentColor.copy(alpha = .85f).copy(alpha=.8f),RoundedCornerShape(23.dp)),contentAlignment=Alignment.Center) {
                                SharedCharacterAvatar(
                                    avatarGender=sharedAppearance.avatarGender, avatarStyle=sharedAppearance.avatarStyle,
                                    photoUri=sharedAppearance.photoUri, equippedAppearance=sharedAppearance.equippedAppearance,
                                    outfit=sharedAppearance.outfit, hairstyle=sharedAppearance.hairstyle, hat=sharedAppearance.hat,
                                    accessory=sharedAppearance.accessory, wings=sharedAppearance.wings, aura=sharedAppearance.aura,
                                    modifier=Modifier.fillMaxSize().padding(1.dp), fontSize=32.sp
                                )
                            }
                            if (worldBadgeTier >= 3) {
                                Text(if(worldBadgeTier==5) "✧" else "✦",
                                    modifier=Modifier.align(Alignment.TopStart).offset(x=(-2).dp,y=(-3).dp),
                                    color=worldBadgeGlow,fontSize=13.sp,fontWeight=FontWeight.Black)
                            }
                            if (titleSigil.isNotBlank()) {
                                Text(titleSigil,modifier=Modifier.align(Alignment.BottomStart).offset(x=(-3).dp,y=3.dp),
                                    color=activePalette.secondary,fontSize=11.sp,fontWeight=FontWeight.Black)
                            }
                        }
                        if (sharedMemoryBadgeIcon.isNotBlank()) {
                            Surface(
                                modifier=Modifier.align(Alignment.CenterHorizontally).offset(x=5.dp,y=(-5).dp),
                                color=activePalette.primaryDark,shape=RoundedCornerShape(50),
                                border=BorderStroke(1.dp,hudAccentColor),shadowElevation=4.dp
                            ) {
                                Text(sharedMemoryBadgeIcon,Modifier.padding(horizontal=5.dp,vertical=2.dp),fontSize=11.sp)
                            }
                        }
                        Surface(color=hudPanelColor.copy(alpha = .86f),shape=RoundedCornerShape(8.dp)) {
                            Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(1.dp)) {
                                Text(sharedNickname,Modifier.padding(horizontal=8.dp,vertical=2.dp),color=activePalette.secondaryInk,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                if (sharedEquippedTitle.isNotBlank()) Text("✦ $sharedEquippedTitle",Modifier.padding(horizontal=5.dp,vertical=1.dp),color=hudAccentColor,fontSize=9.sp,fontWeight=FontWeight.Bold,maxLines=1)
                                if (sharedMemoryBadgeName.isNotBlank()) Text("🏅 $sharedMemoryBadgeName",Modifier.padding(horizontal=5.dp,vertical=1.dp),color=activePalette.secondaryInk,fontSize=9.sp,fontWeight=FontWeight.Bold,maxLines=1)
                            }
                        }
                    }
                }
                }
                WorldZoomControls(
                    scale = worldMapScale,
                    onZoomIn = { worldMapScale = (worldMapScale * 1.15f).coerceAtMost(1.75f) },
                    onZoomOut = {
                        worldMapScale = (worldMapScale / 1.15f).coerceAtLeast(1f)
                        if (worldMapScale <= 1f) { worldMapPanX = 0f; worldMapPanY = 0f }
                    },
                    onReset = { worldMapScale = 1f; worldMapPanX = 0f; worldMapPanY = 0f },
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 5.dp, end = 4.dp)
                )
                // Four-way touch controller; each press advances the avatar along that direction.
                Surface(
                    Modifier.align(Alignment.BottomEnd).padding(end=4.dp,bottom=48.dp),
                    color=hudPanelColor.copy(alpha = .72f),shape=RoundedCornerShape(17.dp),
                    border=BorderStroke(1.dp,hudAccentColor.copy(alpha=.72f)),shadowElevation=7.dp
                ) {
                    Column(Modifier.padding(6.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        WorldMoveButton("▲", onMovingChange={ playerMoving=it }) { movePlayer(0f,-22f,"↑") }
                        Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                            WorldMoveButton("◀", onMovingChange={ playerMoving=it }) { movePlayer(-22f,0f,"←") }
                            WorldMoveButton("●") { playerFacing="↓" }
                            WorldMoveButton("▶", onMovingChange={ playerMoving=it }) { movePlayer(22f,0f,"→") }
                        }
                        WorldMoveButton("▼", onMovingChange={ playerMoving=it }) { movePlayer(0f,22f,"↓") }
                    }
                }
                Surface(Modifier.align(Alignment.BottomStart).padding(bottom=4.dp),color=hudPanelColor.copy(alpha = .72f),shape=RoundedCornerShape(12.dp)) {
                    Text("네 곳의 장소를 선택해 모험을 시작하세요",Modifier.padding(horizontal=10.dp,vertical=7.dp),color=activePalette.secondaryInk,fontSize=9.sp)
                }
                            }
                        }
                        "attendance" -> {
                            // Host-owned attendance feature.
                            Surface(color=hudPanelColor,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,hudAccentColor.copy(alpha=.55f))) {
                Row(Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text("🎁",fontSize=22.sp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                        Text(if(attendanceRewardOpened) "오늘의 출석 보물 획득 완료" else "숲의 출석 보물",color=activePalette.secondaryInk,fontSize=10.sp,fontWeight=FontWeight.Bold)
                        Text(attendanceMessage,color=activePalette.muted,fontSize=9.sp,maxLines=1)
                    }
                    TextButton(onClick={
                        attendanceScope.launch {
                            attendanceBusy=true
                            try {
                                val result=CloudAdminApi.markAttendance(connection)
                                val checkedIn=result.optBoolean("checked_in")
                                attendanceRewardOpened=checkedIn || attendanceRewardOpened
                                attendanceMessage=if(checkedIn) "+${result.optInt("points_awarded")}P 획득!" else "오늘 보상은 이미 받았어요."
                            } catch(e:Exception) { attendanceMessage=e.message ?: "출석 처리에 실패했습니다." }
                            finally { attendanceBusy=false }
                        }
                    },enabled=!attendanceBusy && !attendanceRewardOpened) {
                        Text(if(attendanceBusy) "수령 중" else if(attendanceRewardOpened) "완료 ✓" else "보상 받기",color=hudAccentColor,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                }
                            }
                        }
                        "premium" -> { if(showPremium) TextButton(onClick=onPremium,modifier=Modifier.align(Alignment.End)) { Text("✦ 프리미엄",color=activePalette.secondaryInk,fontSize=9.sp) }; Unit }
                        else -> Unit // Invalid slot names are rejected during manifest parsing.
                    }
                }
            }
        }

        val placeTitle = when(selectedWorldPlace) {
            "lab" -> "💎 CORE DNA"
            "romance" -> "🌹 로맨스 가든"
            "cave" -> "🕯️ 마음의 동굴"
            "treasure" -> "🏛️ 기억의 보물창고"
            "training" -> "🗼 러브트레이딩"
            "friendship" -> "🤝 우정의 광장"
            "workplace" -> "🏰 직장인의 캐슬"
            "family" -> "🏡 가족의 집"
            "mail" -> "✉ 쪽지함"
            "notice" -> "📜 공지와 이벤트"
            "settings" -> "⚙ 설정"
            else -> ""
        }
        val placeDescription = when(selectedWorldPlace) {
            "lab" -> "CORE DNA에서 나 자신의 기본 성향과 마음의 패턴을 발견해요."
            "romance" -> "별빛과 장미가 피어나는 정원에서 사랑할 때의 나를 발견하고, 상대의 마음과 두 사람의 인연을 살펴봐요."
            "cave" -> "동굴의 등불을 따라 상대의 성향을 탐험해요. 모르는 내용은 억지로 추측하지 않고 '잘 모르겠어요'라고 선택할 수 있어요."
            "treasure" -> "지금까지 모은 검사 결과와 리포트를 보관하는 기록의 방이에요."
            "training" -> "NBTI 성향별 이성과 대화하고, 첫 만남부터 갈등 해결까지 체험하는 러브트레이딩 탑이에요. 네 가지 훈련실에서 경험과 관계 능력을 키워 보세요."
            "friendship" -> "우정의 광장에서는 친구와 가까워지는 방식, 소통과 신뢰, 편안한 거리감을 살펴볼 수 있어요."
            "workplace" -> "직장인의 캐슬에서는 업무 소통, 협업, 의사결정과 피드백 속에서 드러나는 관계 성향을 알아봐요."
            "family" -> "가족의 집에서는 가족에게 마음을 표현하는 방식과 생활 속 배려, 서로의 경계를 살펴봐요."
            "mail" -> "받은 쪽지와 대화를 확인하는 곳입니다."
            "notice" -> "새로운 소식과 이벤트, 모험의 공지를 확인해요."
            "settings" -> "게임의 환경과 계정 설정을 관리합니다."
            else -> ""
        }
        if(selectedWorldPlace != null && selectedWorldPlace in listOf("lab","romance","cave","treasure","training","friendship","workplace","family")) {
            ThemeScopedAlertDialog(
                onDismissRequest={selectedWorldPlace=null},containerColor=activePalette.surface,
                title={Text(placeTitle,color=activePalette.secondaryInk,fontWeight=FontWeight.Black)},
                text={Text(placeDescription,color=activePalette.ink,fontSize=13.sp,lineHeight=20.sp)},
                confirmButton={
                    TextButton(onClick={
                        val destination=selectedWorldPlace
                        selectedWorldPlace=null
                        when(destination) {
                            "lab" -> onStart()
                            "romance" -> onFindPartner()
                            "cave" -> onGuessOther()
                            "treasure" -> onInventory()
                            "training" -> onLoveTraining()
                            "friendship" -> onOpenRelationship(RelationshipContext.FRIENDSHIP)
                            "workplace" -> onOpenRelationship(RelationshipContext.WORKPLACE)
                            "family" -> onOpenRelationship(RelationshipContext.FAMILY)
                        }
                    }) { Text("탐험 시작하기  ›",color=hudAccentColor,fontWeight=FontWeight.Bold) }
                },
                dismissButton={TextButton(onClick={selectedWorldPlace=null}) { Text("돌아가기",color=activePalette.muted) }}
            )
        } else if(selectedWorldPlace != null) {
            ThemeScopedAlertDialog(onDismissRequest={selectedWorldPlace=null},containerColor=activePalette.surface,
                title={Text(placeTitle,color=activePalette.secondaryInk,fontWeight=FontWeight.Black)},
                text={Text(placeDescription,color=activePalette.ink,fontSize=13.sp)},
                confirmButton={TextButton(onClick={selectedWorldPlace=null}) { Text("확인",color=hudAccentColor) }})
        }
    }
}


@Composable
private fun LoveTrainingTowerScreen(accessToken:String, modifier:Modifier=Modifier, onBack:()->Unit, coreReport:LoveDnaReport?=null) {
    LoveTrainingTowerExperienceScreen(accessToken, modifier, onBack, coreReport)
}

@Composable
private fun WorldHudIcon(symbol:String,label:String,onClick:()->Unit) {
    Surface(Modifier.size(43.dp).clickable(onClick=onClick),color=LoveUi.Surface.copy(alpha = .94f),
        shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,LoveUi.Outline.copy(alpha=.7f)),shadowElevation=5.dp) {
        Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            Text(symbol,fontSize=17.sp)
            Text(label,color=LoveUi.Ink,fontSize=9.sp,fontWeight=FontWeight.Bold,maxLines=1)
        }
    }
}

@Composable
private fun WorldZoomControls(
    scale: Float,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier,
        color = LoveUi.Surface.copy(alpha = .94f),
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(1.dp, LoveUi.Outline.copy(alpha = .75f))
    ) {
        Row(
            Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            TextButton(onClick = onZoomOut, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)) {
                Text("−", color = LoveUi.Ink, fontSize = 18.sp, fontWeight = FontWeight.Black)
            }
            Text("${(scale * 100).toInt()}%", color = LoveUi.Ink, fontSize=9.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onZoomIn, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)) {
                Text("+", color = LoveUi.Ink, fontSize = 18.sp, fontWeight = FontWeight.Black)
            }
            TextButton(onClick = onReset, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 2.dp)) {
                Text("↺", color = LoveUi.Outline, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorldMoveButton(symbol:String,onMovingChange:(Boolean)->Unit = {},onClick:()->Unit) {
    Surface(
        modifier=Modifier.size(35.dp).pointerInput(onClick) {
            detectTapGestures(onPress = {
                onMovingChange(true)
                try {
                    onClick()
                    coroutineScope {
                        val repeatMove = launch {
                            while (true) { delay(155); onClick() }
                        }
                        tryAwaitRelease()
                        repeatMove.cancel()
                    }
                } finally {
                    onMovingChange(false)
                }
            })
        },
        color=LoveUi.Surface,shape=RoundedCornerShape(11.dp),
        border=BorderStroke(1.dp,LoveUi.Outline.copy(alpha=.8f)),shadowElevation=4.dp
    ) {
        Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
            Text(symbol,color=LoveUi.Ink,fontSize=15.sp,fontWeight=FontWeight.Black)
        }
    }
}


@Composable
private fun WorkplaceCastleLandmark(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shimmer = rememberInfiniteTransition(label = "workplace_castle_glow")
    val glow by shimmer.animateFloat(
        initialValue = 0.35f, targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "castle_glow"
    )
    Column(
        modifier.widthIn(min = 104.dp, max = 122.dp).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            Modifier.size(78.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.size(72.dp)
                    .background(
                        Brush.radialGradient(listOf(Color(0xFFAFC5F5).copy(alpha = glow * .55f), Color(0x443E5688), Color.Transparent)),
                        androidx.compose.foundation.shape.CircleShape
                    )
                    .border(1.dp, Color(0xFFCFDFFF).copy(alpha = glow), androidx.compose.foundation.shape.CircleShape)
            )
            Text("🏰", fontSize = 49.sp)
            Surface(
                Modifier.align(Alignment.TopCenter).offset(y = (-1).dp),
                color = Color(0xFF3E527C), shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFFFD995))
            ) { Text("✦", Modifier.padding(horizontal = 5.dp, vertical = 1.dp), color = Color(0xFFFFE3A4), fontSize = 9.sp) }
            Surface(
                Modifier.align(Alignment.BottomCenter).offset(y = 3.dp),
                color = Color(0xFF293B59), shape = RoundedCornerShape(7.dp),
                border = BorderStroke(1.dp, Color(0xFFB9D0FF))
            ) { Text("💼", Modifier.padding(horizontal = 5.dp, vertical = 1.dp), fontSize = 10.sp) }
        }
        Surface(
            color = Color(0xF02B3856),
            shape = RoundedCornerShape(11.dp),
            border = BorderStroke(1.dp, Color(0xFFB9D0FF)),
            shadowElevation = 8.dp
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("직장인의 캐슬", color = Color(0xFFFFEBC3), fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1)
                Text("협업과 소통의 성", color = Color(0xFFE0E9FF), fontSize=9.sp, maxLines = 1)
                Text("탭하여 입장  ›", color = Color(0xFFB9D0FF), fontSize=9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorldPortal(symbol:String,title:String,subtitle:String,modifier:Modifier=Modifier,tint:Color,special:Boolean=false,compact:Boolean=false,onClick:()->Unit) {
    val pulse = rememberInfiniteTransition(label = "world_portal_${title}")
    val aura by pulse.animateFloat(initialValue = .48f, targetValue = .92f,
        animationSpec = infiniteRepeatable(tween(1900), RepeatMode.Reverse), label = "portal_aura")
    val sparkleRotation by pulse.animateFloat(initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7200), RepeatMode.Restart), label = "portal_sparkle_rotation")
    val portalTop = Color(0xFF526D65)
    val portalBottom = Color(0xFF263E3C)
    val portalLabel = Color(0xE83D5545)
    val portalShape = RoundedCornerShape(24.dp)
    Column(
        modifier.widthIn(min=if(compact) 112.dp else 122.dp,max=if(compact) 132.dp else 146.dp).clickable(onClick=onClick),
        horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(5.dp)
    ) {
        Box(Modifier.size(if(special) 86.dp else if(compact) 76.dp else 82.dp),contentAlignment=Alignment.Center) {
            Box(Modifier.fillMaxSize(.98f)
                .background(Brush.radialGradient(listOf(tint.copy(alpha=aura*.52f),tint.copy(alpha=.13f),Color.Transparent)),androidx.compose.foundation.shape.CircleShape)
                .border(1.5.dp,tint.copy(alpha=aura),androidx.compose.foundation.shape.CircleShape))
            Box(Modifier.size(if(special) 66.dp else 58.dp)
                .background(Brush.verticalGradient(listOf(portalTop,portalBottom)),portalShape)
                .border(2.dp,tint.copy(alpha=.95f),portalShape),contentAlignment=Alignment.Center) {
                Text(symbol,fontSize=if(special) 38.sp else 32.sp)
            }
            Text("✦",Modifier.align(Alignment.TopEnd).offset(x=(-7).dp,y=5.dp).graphicsLayer { rotationZ = sparkleRotation },
                color=Color(0xFFFFF0C0).copy(alpha = aura),fontSize=15.sp)
            Text("✧",Modifier.align(Alignment.BottomStart).offset(x=8.dp,y=(-4).dp).graphicsLayer { rotationZ = -sparkleRotation * .7f },
                color=tint.copy(alpha = aura),fontSize=17.sp)
        }
        Surface(
            color = portalLabel,
            shape = portalShape,
            border = BorderStroke(1.2.dp, tint.copy(alpha = .95f)),
            shadowElevation = 9.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal=8.dp,vertical=7.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                Text(title,color=Color(0xFFFFF4D8),fontSize=if(compact) 10.sp else 11.sp,fontWeight=FontWeight.Black,maxLines=1)
                Text(subtitle,color=Color(0xFFF0F0D9),fontSize=if(compact) 9.sp else 10.sp,lineHeight=12.sp,textAlign=TextAlign.Center,maxLines=2)
                Text("입장하기  ›",color=tint,fontSize=9.sp,fontWeight=FontWeight.ExtraBold)
            }
        }
    }
}
@Composable
private fun RomanceGardenScreen(
    modifier: Modifier = Modifier,
    onDiscover: () -> Unit,
    onCompatibility: () -> Unit,
    onRomanceScenario: () -> Unit,
    onBack: () -> Unit
) {
    val palette = WorldThemeState.palette
    val transition = rememberInfiniteTransition(label = "romance_garden_menu")
    val glow by transition.animateFloat(
        initialValue = 0.35f, targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "garden_glow"
    )
    Box(modifier.fillMaxSize()) {
        ThemeAwareBackdrop(Modifier.matchParentSize())
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("‹ 로비", color = palette.primary, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.weight(1f))
                Text("SPECIAL WORLD", color = palette.secondary, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
            }
            ThemeScopedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = palette.primaryDark),
                border = BorderStroke(1.dp, palette.secondary.copy(alpha = glow))
            ) {
                Box(Modifier.fillMaxWidth().padding(vertical = 23.dp, horizontal = 20.dp)) {
                    Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("✦  ROMANCE GARDEN  ✦", color = palette.secondaryInk, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Box(
                            Modifier.size(116.dp)
                                .background(palette.primarySoft.copy(alpha = 0.10f + glow * 0.10f), RoundedCornerShape(60.dp))
                                .border(1.dp, palette.secondary.copy(alpha = glow), RoundedCornerShape(60.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🌹", fontSize = 58.sp)
                        }
                        Text("로맨스 가든", color = palette.ink, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("사랑을 발견하고, 마음을 이해하고, 인연을 가꾸는 곳", color = palette.muted, fontSize = 12.sp)
                        Text("YOUR LOVE STORY BEGINS HERE", color = palette.muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("🌸  정원에서 시작하기", color = palette.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.weight(1f))
                Text("3개의 핵심 포털", color = palette.muted, fontSize = 9.sp)
            }
            RomanceGardenStage(
                number = "01", symbol = "🔎", title = "인연 탐색",
                subtitle = "상대의 마음과 성향을 조심스럽게 살펴보기",
                detail = "상대 성향 탐색", tint = palette.primary, onClick = onDiscover
            )
            RomanceGardenStage(
                number = "02", symbol = "💞", title = "궁합의 별자리",
                subtitle = "서로 다른 마음이 만나는 지점 알아보기",
                detail = "연인 궁합 분석", tint = palette.secondary, onClick = onCompatibility
            )
            RomanceGardenStage(
                number = "03", symbol = "🌹", title = "연인 시나리오",
                subtitle = "친구의 공유된 검사 특성으로 가상 주인공을 만들고 연애 이야기 펼치기",
                detail = "외부 AI API 없이 작동하는 가상 연애게임", tint = palette.primaryDark, onClick = onRomanceScenario
            )
            Text(
                "서로를 점수로 판단하기보다, 마음을 이해하는 모험을 시작해 보세요.",
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                color = palette.ink, fontSize = 11.sp, lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun RomanceGardenStage(
    number: String,
    symbol: String,
    title: String,
    subtitle: String,
    detail: String,
    tint: Color,
    onClick: () -> Unit
) {
    val palette = WorldThemeState.palette
    ThemeScopedCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = 94.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(54.dp).background(tint.copy(alpha = 0.15f), RoundedCornerShape(17.dp))
                    .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center
            ) { Text(symbol, fontSize = 27.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("STAGE $number", color = tint, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                Text(title, color = palette.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = palette.muted, fontSize = 11.sp, lineHeight = 15.sp)
                Text(detail, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text("›", color = tint, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WorldMapLandmark(
    symbol: String, title: String, subtitle: String, tint: Color,
    modifier: Modifier = Modifier, special: Boolean = false, onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(76.dp).clickable(onClick=onClick),
        color = if(special) Color(0xCC653B59) else Color(0xB9253432),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if(special) 1.5.dp else 1.dp, tint.copy(alpha=if(special) .95f else .65f)),
        shadowElevation = if(special) 7.dp else 3.dp
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal=8.dp, vertical=7.dp), verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(tint.copy(alpha=.18f), RoundedCornerShape(12.dp)).border(1.dp, tint.copy(alpha=.55f), RoundedCornerShape(12.dp)), contentAlignment=Alignment.Center) {
                Text(symbol, fontSize=25.sp)
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(3.dp)) {
                Text(title, color=Color(0xFFFFF0CF), fontSize=11.sp, fontWeight=FontWeight.ExtraBold, maxLines=1)
                Text(subtitle, color=Color(0xFFD9DED5), fontSize=9.sp, lineHeight=10.sp, maxLines=2)
                Text("탐험 정보 보기  ›", color=tint, fontSize=9.sp, fontWeight=FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorldAdventureMenu(symbol:String,title:String,subtitle:String,tint:Color,onClick:()->Unit,modifier:Modifier=Modifier,special:Boolean=false) {
    Surface(
        modifier=modifier.height(62.dp).clickable(onClick=onClick),
        color=if(special) Color(0xE64A2948) else Color(0xCC25283A),
        shape=RoundedCornerShape(13.dp),
        border=BorderStroke(if(special) 1.5.dp else 1.dp,if(special) Color(0xFFFFA9D2) else Color(0xFFFFD995).copy(alpha=.72f)),
        shadowElevation=4.dp
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal=9.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).fillMaxHeight().background(tint, RoundedCornerShape(3.dp)))
            Spacer(Modifier.width(8.dp))
            Text(symbol,fontSize=22.sp)
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                Text(title,color=Color(0xFFFFF0CF),fontSize=11.sp,fontWeight=FontWeight.ExtraBold,maxLines=1)
                Text(subtitle,color=Color(0xFFD6D3D9),fontSize=9.sp,lineHeight=12.sp,maxLines=2)
            }
            if(special) Text("SPECIAL",color=Color(0xFFFFB8D9),fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=.6.sp)
            Text("›",color=if(special) Color(0xFFFFB8D9) else Color(0xFFFFD995),fontSize=18.sp,fontWeight=FontWeight.Black)
        }
    }
}

@Composable
private fun FeatureCard(emoji: String, title: String, description: String, tint: Color) {
    ThemeScopedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(46.dp).background(tint, RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) { Text(emoji, color = Rose, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(description, color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 21.sp)
            }
        }
    }
}


@Composable
private fun IllustratedCharacter(isSecond: Boolean) {
    ComposeCanvas(Modifier.size(66.dp)) {
        val cx = size.width / 2f
        val faceY = size.height * .37f
        val skin = if (isSecond) Color(0xFFFFD8C7) else Color(0xFFFFE0CF)
        val hair = if (isSecond) Color(0xFF76566A) else Color(0xFF493D58)
        val clothes = if (isSecond) Color(0xFF9B8ACB) else Color(0xFFE58DAA)
        drawRoundRect(color = clothes, topLeft = Offset(cx - size.width * .31f, size.height * .57f), size = Size(size.width * .62f, size.height * .48f), cornerRadius = CornerRadius(size.width * .2f))
        drawCircle(skin, radius = size.width * .27f, center = Offset(cx, faceY))
        drawArc(color = hair, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - size.width * .28f, faceY - size.width * .29f), size = Size(size.width * .56f, size.width * .56f))
        drawCircle(Color(0xFF493D58), radius = size.width * .025f, center = Offset(cx - size.width * .09f, faceY + size.width * .025f))
        drawCircle(Color(0xFF493D58), radius = size.width * .025f, center = Offset(cx + size.width * .09f, faceY + size.width * .025f))
        drawCircle(Color(0xFFF1A0A5), radius = size.width * .035f, center = Offset(cx - size.width * .15f, faceY + size.width * .12f))
        drawCircle(Color(0xFFF1A0A5), radius = size.width * .035f, center = Offset(cx + size.width * .15f, faceY + size.width * .12f))
        val smile = Path().apply { moveTo(cx - size.width * .07f, faceY + size.width * .13f); quadraticTo(cx, faceY + size.width * .21f, cx + size.width * .07f, faceY + size.width * .13f) }
        drawPath(smile, Color(0xFF9A5D68), style = Stroke(width = size.width * .025f))
    }
}
@Composable
private fun QuestionIllustration(index: Int) {
    val scenes = listOf(
        Triple("🗓️", "약속이 바뀐 순간", "🌷"),
        Triple("📱", "기다림이 길어진 순간", "💬"),
        Triple("☁️", "말없이 곁을 살피는 순간", "🫶"),
        Triple("🏡", "함께와 혼자 사이의 균형", "🌙"),
        Triple("💭", "오해를 풀어가는 순간", "🕊️"),
        Triple("👥", "각자의 친구를 만나는 날", "🎈"),
        Triple("🎁", "기대와 표현이 만나는 날", "✨"),
        Triple("🧳", "예상 밖의 여행", "🗺️"),
        Triple("🌅", "우리의 미래를 이야기할 때", "💗"),
        Triple("☕", "서로의 세계를 소개하는 날", "🌼"),
        Triple("🤲", "힘든 마음을 돌보는 순간", "💛"),
        Triple("🛋️", "나도 위로가 필요한 날", "🕯️"),
        Triple("💌", "서로의 속도를 맞추는 순간", "🌸"),
        Triple("⚖️", "다른 생각을 마주한 순간", "🤝"),
        Triple("🌦️", "사과 뒤에 남은 마음", "🩷"),
        Triple("🌃", "평범한 저녁의 행복", "⭐")
    )
    val scene = scenes[index.mod(scenes.size)]
    Box(
        Modifier.fillMaxWidth().height(174.dp)
            .background(
                Brush.linearGradient(listOf(Color(0xFFFFE6EE), Color(0xFFF1EAFE), Color(0xFFFFF1E6))),
                RoundedCornerShape(22.dp)
            )
    ) {
        Text(appText("✦"), Modifier.align(Alignment.TopStart).padding(start = 22.dp, top = 15.dp),
            color = Color(0xFFB99BC8), fontSize = 19.sp)
        Text(appText("✧"), Modifier.align(Alignment.TopEnd).padding(end = 28.dp, top = 24.dp),
            color = Color(0xFFE6A1B7), fontSize = 23.sp)
        Row(
            Modifier.align(Alignment.Center).padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(Modifier.size(66.dp).background(Color.White.copy(alpha = .82f), RoundedCornerShape(23.dp)),
                contentAlignment = Alignment.Center) { IllustratedCharacter(false) }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(scene.first, fontSize = 42.sp)
                Text(appText("마음의 장면"), color = Color(0xFF9B7894), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.size(66.dp).background(Color.White.copy(alpha = .82f), RoundedCornerShape(23.dp)),
                contentAlignment = Alignment.Center) { IllustratedCharacter(true) }
        }
        Text(scene.third, Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 14.dp), fontSize = 22.sp)
        Column(Modifier.align(Alignment.BottomStart).padding(start = 17.dp, bottom = 13.dp)) {
            Text(appText("SCENE ") + (index.mod(scenes.size) + 1),
                color = Color(0xFFB66F91), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Text(appText(scene.second), color = Color(0xFF62546A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AssessmentScreen(modifier: Modifier = Modifier, connection: SupabaseConnection, onReportReady: (LoveDnaReport) -> Unit = {}, onOpenRelationship: (RelationshipContext, Int) -> Unit = { _, _ -> }) {
    val context = LocalContext.current
    var depth by rememberSaveable { mutableIntStateOf(0) }
    var completedDepth by rememberSaveable { mutableIntStateOf(-1) }
    var started by rememberSaveable { mutableStateOf(false) }
    var showReport by rememberSaveable { mutableStateOf(false) }
    var scenarioMode by rememberSaveable { mutableStateOf(false) }
    var currentQuestionIndex by rememberSaveable { mutableIntStateOf(0) }
    val answers = rememberSaveable(saver = listSaver(
        save = { state -> state.entries.flatMap { listOf(it.key, it.value) } },
        restore = { saved -> mutableStateMapOf<String, Int>().apply {
            saved.chunked(2).forEach { pair ->
                if (pair.size == 2 && pair[0] is String && pair[1] is Int) put(pair[0] as String, pair[1] as Int)
            }
        } }
    )) { mutableStateMapOf<String, Int>() }
    val questionScope = rememberCoroutineScope()
    var selectedQuestionIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var progressRestored by remember { mutableStateOf(false) }
    LaunchedEffect(connection.accessToken) {
        val saved = CoreDnaProgressStore.load(context, connection.accessToken)
        if (saved != null) {
            val validIds = saved.questionIds.filter { id ->
                AssessmentQuestionRotation.allQuestions.any { it.id == id }
            }
            selectedQuestionIds = validIds
            answers.clear()
            answers.putAll(saved.answers.filterKeys { it in validIds })
            depth = saved.depth
            completedDepth = maxOf(completedDepth, saved.completedDepth)
            scenarioMode = saved.scenarioMode
            started = saved.started && validIds.isNotEmpty()
            showReport = saved.showReport && validIds.isNotEmpty() && validIds.all { answers[it] != null }
            currentQuestionIndex = saved.currentQuestionIndex.coerceIn(0, (validIds.size - 1).coerceAtLeast(0))
        }
        runCatching { CloudProfileApi.getMyCoreAssessmentLevel(connection) }
            .onSuccess { serverLevel -> completedDepth = maxOf(completedDepth, serverLevel - 1) }
        progressRestored = true
    }
    LaunchedEffect(progressRestored, selectedQuestionIds, answers.toMap(), depth, completedDepth,
        scenarioMode, started, showReport, currentQuestionIndex) {
        if (progressRestored) {
            CoreDnaProgressStore.save(
                context, connection.accessToken, selectedQuestionIds, answers.toMap(),
                depth, completedDepth, scenarioMode, started, showReport, currentQuestionIndex
            )
        }
    }
    val selectedQuestions = selectedQuestionIds.mapNotNull { id ->
        AssessmentQuestionRotation.allQuestions.firstOrNull { it.id == id }
    }
    var preparingQuestions by remember { mutableStateOf(false) }
    var questionLoadError by remember { mutableStateOf("") }

    fun startAssessment(targetDepth: Int, useScenario: Boolean) {
        questionScope.launch {
            preparingQuestions = true
            questionLoadError = ""
            try {
                val seen = AssessmentQuestionHistory.loadSeen(
                    context, connection, AssessmentQuestionRotation.ASSESSMENT_KEY
                )
                val freshQuestions = AssessmentQuestionRotation.select(targetDepth, seen)
                // Record immediately when issued, not only after completion, so interrupted tests
                // cannot show the same questions again on the next attempt.
                AssessmentQuestionHistory.recordSeen(
                    context, connection, AssessmentQuestionRotation.ASSESSMENT_KEY,
                    freshQuestions.map { it.id }
                )
                depth = targetDepth
                scenarioMode = useScenario
                selectedQuestionIds = freshQuestions.map { it.id }
                answers.clear()
                currentQuestionIndex = 0
                showReport = false
                started = true
            } catch (error: Exception) {
                questionLoadError = error.message ?: "새 질문을 준비하지 못했습니다. 잠시 후 다시 시도해 주세요."
            } finally {
                preparingQuestions = false
            }
        }
    }

    val questions = remember(selectedQuestions, scenarioMode) {
        if (scenarioMode) selectedQuestions.map {
            it.copy(context = "짧은 관계 장면을 떠올려 보세요. 정답은 없어요. 실제 나의 반응과 가장 가까운 쪽을 골라주세요.")
        } else selectedQuestions
    }
    val report = remember(answers.toMap(), depth, questions) {
        LoveDnaEngine.buildReport(
            depth, answers.map { LoveAnswer(it.key, it.value) }, questions
        )
    }
    val standout = report.dimensions.maxByOrNull { kotlin.math.abs(it.rightPercent - 50) }
    val shareScope = rememberCoroutineScope()
    var shareBusy by remember { mutableStateOf(false) }
    var shareStatus by remember { mutableStateOf("") }
    LaunchedEffect(showReport, report, connection.accessToken) {
        if (showReport) {
            onReportReady(report)
            runCatching { CloudProfileApi.qualifyMyReferral(connection) }
        }
    }

    if (Theme2Design.active) {
        var editingAnswers by rememberSaveable { mutableStateOf(false) }
        val answeredCount = questions.count { answers[it.id] != null }
        val index = currentQuestionIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
        val question = questions.getOrNull(index)
        val selected = question?.let { answers[it.id] } ?: 0
        val phase = Theme2CorePhase.resolve(progressRestored, started, showReport, questions.size, answeredCount, editingAnswers)
        Theme2InterceptBack(editingAnswers && phase == Theme2CorePhase.QUESTION) { editingAnswers = false }
        Theme2CoreExperience(
            modifier = modifier, phase = phase, completedDepth = completedDepth, selectedDepth = depth,
            preparing = preparingQuestions, error = questionLoadError,
            question = question?.let { Theme2QuestionUi(index + 1, questions.size, answeredCount, it.prompt, it.context, it.leftChoice, it.rightChoice, selected) },
            report = report,
            onDepth = { depth = it; currentQuestionIndex = 0 },
            onStart = { target, scenario -> editingAnswers = false; startAssessment(target, scenario) },
            onAnswer = { value -> question?.let { answers[it.id] = value } },
            onPrevious = { currentQuestionIndex = (index - 1).coerceAtLeast(0) },
            onNext = {
                if (selected > 0) {
                    if (index < questions.lastIndex) currentQuestionIndex = index + 1
                    else if (editingAnswers) editingAnswers = false
                    else questions.indexOfFirst { answers[it.id] == null }.takeIf { it >= 0 }?.let { currentQuestionIndex = it }
                }
            },
            nextAllowed = selected > 0 && (index < questions.lastIndex || editingAnswers || answeredCount < questions.size),
            nextLabel = if (editingAnswers && index == questions.lastIndex) "검토 완료" else if (index == questions.lastIndex) "미응답 확인" else "다음 문항",
            onReview = { editingAnswers = true; currentQuestionIndex = questions.lastIndex.coerceAtLeast(0) },
            onFinish = {
                if (questions.isNotEmpty() && answeredCount == questions.size) {
                    completedDepth = maxOf(completedDepth, depth)
                    started = false; showReport = true; editingAnswers = false
                    shareScope.launch { runCatching { CloudProfileApi.updateMyCoreAssessmentLevel(connection, depth + 1) } }
                }
            },
            onRetake = { answers.clear(); selectedQuestionIds = emptyList(); currentQuestionIndex = 0; started = false; showReport = false; scenarioMode = false; depth = 0; editingAnswers = false },
            onShare = {
                shareScope.launch {
                    shareBusy = true; shareStatus = "초대 링크를 준비하고 있어요."
                    try {
                        val code = CloudProfileApi.getMyReferralCode(connection)
                        shareLoveDnaResult(context, report, code)
                        shareStatus = "공유할 앱을 선택해 주세요."
                    } catch (error: Exception) {
                        shareStatus = error.message ?: "공유 링크를 준비하지 못했어요. 다시 시도해 주세요."
                    } finally { shareBusy = false }
                }
            },
            shareBusy = shareBusy, shareStatus = shareStatus,
            professionalContent = { ProfessionalReportOverviewCard(ProfessionalReportPublisher.publishCore(report), connection) }
        )
        return
    }

    Box(modifier.fillMaxSize()) {
        ThemeAwareBackdrop(Modifier.matchParentSize())
        Box(
            Modifier.matchParentSize().background(
                if (Theme2Design.active) Color(0xBFFFF5E9)
                else if (WorldThemeState.isEditorialShell) SharedPalette.Canvas
                else Color(0xCCFFF9F4)
            )
        )
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 17.dp, top = 18.dp, end = 17.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!started && !showReport && !Theme2Design.active) item {
            if (WorldThemeState.isEditorialShell) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ThemeScopedCard(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = SharedPalette.Primary)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("DISCOVER YOUR DNA", color = Color.White.copy(alpha = .78f), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                        Text("나를 이해하는\n다섯 가지 관계의 시선", color = Color.White, fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
                        Text("나의 본질부터 사랑·우정·일·가족 안에서의 모습까지 차근차근 살펴봅니다.", color = Color.White.copy(alpha = .88f), fontSize = 13.sp, lineHeight = 20.sp)
                    }
                }
                val theme1Menus = listOf(
                    Triple(null as RelationshipContext?, "CORE DNA", "나의 본질과 기본 성향"),
                    Triple(RelationshipContext.FRIENDSHIP, "FRIEND DNA", "친구와 소통하고 신뢰하는 방식"),
                    Triple(RelationshipContext.WORKPLACE, "WORK DNA", "일과 협업에서 드러나는 모습"),
                    Triple(RelationshipContext.FAMILY, "FAMILY DNA", "가족 안에서 마음을 나누는 방식")
                )
                theme1Menus.chunked(2).forEach { rowMenus ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowMenus.forEach { menu ->
                            ThemeScopedCard(
                                onClick = { if (menu.first == null) startAssessment(0, false) else menu.first?.let { onOpenRelationship(it, 0) } },
                                modifier = Modifier.weight(1f).heightIn(min = 132.dp),
                                shape = RoundedCornerShape(SharedCorners.card),
                                colors = CardDefaults.cardColors(containerColor = SharedPalette.Surface),
                                border = BorderStroke(1.dp, SharedPalette.Border)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(menu.second, color = SharedPalette.Primary, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .7.sp)
                                    Text(menu.third, color = SharedPalette.Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, lineHeight = 19.sp)
                                    Text("검사 시작  →", color = SharedPalette.Primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                ThemeScopedCard(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF302747))) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("✦  YOUR INNER UNIVERSE", color = Color(0xFFFFD6A5), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                        Text(appText("나를 알아가는\n네 개의 별자리"), color = Color.White, fontSize = 23.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold)
                        Text(appText("일상·업무·학습·사회생활에서 반복되는 나의 기본 성향을 먼저 살펴보고, 관계마다 달라지는 모습도 탐험해 보세요."), color = Color(0xFFE1D8EB), fontSize = 13.sp, lineHeight = 20.sp)
                    }
                }
                val discoveryMenus = listOf(
                    Triple(null as RelationshipContext?, "✧  나의 본질 · CORE DNA", "관계와 상황을 넘어, 나의 가장 기본적인 성향과 생각·감정·행동 방식을 알아봐요."),
                    Triple(RelationshipContext.FRIENDSHIP, "✦  우정 속의 나 · FRIEND NBTI", "친구와 가까워지는 방식과 편안한 거리감, 우정을 이어가는 나를 알아봐요."),
                    Triple(RelationshipContext.WORKPLACE, "◇  일하는 나 · WORK NBTI", "업무 소통과 협업, 책임감과 피드백 속에서 드러나는 나를 알아봐요."),
                    Triple(RelationshipContext.FAMILY, "⌂  가족 속의 나 · FAMILY NBTI", "가족에게 마음을 표현하고 서로를 배려하는 나를 알아봐요.")
                )
                discoveryMenus.chunked(2).forEach { rowMenus ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        rowMenus.forEach { menu ->
                            ThemeScopedCard(
                                onClick = { if (menu.first == null) startAssessment(0, false) else menu.first?.let { onOpenRelationship(it, 0) } },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(17.dp),
                                colors = CardDefaults.cardColors(containerColor = if (menu.first == null) LoveUi.RoseTint else Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (menu.first == null) Color(0xFFEBCBD8) else LoveUi.Outline)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(appText(menu.second), color = if (menu.first == null) LoveUi.RoseAccent else Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 18.sp)
                                    Text(appText(menu.third), color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 16.sp)
                                    Text(appText("스테이지 입장하기  →"), color = LoveUi.LavenderAccent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        if (rowMenus.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            }
        }
        if (Theme2Design.active && !started && !showReport) item {
            Theme2ResultHeader("CORE DNA · 나의 본질", "나의 기본 성향과 마음의 패턴을 차근차근 발견해 보세요.", "LEVEL 1–3")
        }
        if (!Theme2Design.active || (!started && !showReport)) item {
            Text(appText("나의 본질 검사 · CORE DNA"), color = Rose, fontWeight = FontWeight.Bold)
            Text(appText("나의 사랑 방식은\n어떤 모습일까요?"), fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
            Text(appText("MBTI를 넘어 관계에서 드러나는 16개 핵심 영역과 128개 세부 요소를 살펴봅니다."),
                color = LoveUi.MutedSoft, lineHeight = 21.sp)
            Text(appText("총 384개 질문 풀에서 이전에 받은 문항은 제외하고, 영역별 균형을 맞춰 새 질문을 출제해요."),
                color = Color(0xFF695A69), fontSize = 13.sp, lineHeight = 20.sp)
        }
        if (!started && !showReport) {
            item {
                ThemeScopedCard(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)
                ) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(appText("💌  연애 장면 속 나를 발견하기"), color = LoveUi.RoseAccent, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text(appText("데이트, 연락, 서운함, 화해처럼 익숙한 순간을 따라가며 나의 관계 방식을 알아봐요."), color = Ink, fontSize = 15.sp, lineHeight = 23.sp)
                        Button(
                            onClick = { startAssessment(0, true) },
                            enabled = !preparingQuestions,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(15.dp)
                        ) { Text(appText("상황극으로 가볍게 시작하기 · 16장면")) }
                    }
                }
                if (questionLoadError.isNotBlank()) Text(appText(questionLoadError), color = LoveUi.RoseAccent, fontSize = 12.sp)
                if (preparingQuestions) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(appText("이전에 출제된 질문을 확인하고 새 문항을 준비하고 있어요."), color = LoveUi.MutedSoft, fontSize = 12.sp)
                    }
                }
                Text(appText("또는 검사 깊이를 선택하세요"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Lv.1 16문항", "Lv.2 48문항", "Lv.3 128문항").forEachIndexed { i, label ->
                        FilterChip(selected = depth == i, enabled = i <= completedDepth + 1,
                            onClick = { depth = i; currentQuestionIndex = 0 }, label = { Text(label) })
                    }
                }
                Text(appText("첫 단계부터 완료하면 다음 단계가 차례로 열립니다. 각 단계에는 새로운 질문만 포함되며, 검사 중 광고는 표시하지 않습니다. 정답은 없으니 평소의 나와 가까운 답을 골라주세요."),
                    color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 22.sp)
                Button(onClick = { startAssessment(depth, false) }, enabled = !preparingQuestions,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    if (preparingQuestions) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text(appText("기본 검사 시작하기"))
                }
            }
        } else if (started && questions.any { answers[it.id] == null }) {
            val index = currentQuestionIndex.coerceIn(0, questions.lastIndex)
            val question = questions[index]
            val selected = answers[question.id] ?: 0
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(appText("문항 ${index + 1} / ${questions.size}"), color = Rose, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text(appText("응답 ${answers.size}개 완료"), color = LoveUi.MutedSoft, fontSize = 12.sp)
                }
                LinearProgressIndicator(
                    progress = { (index + if (selected > 0) 1 else 0).toFloat() / questions.size.toFloat() },
                    modifier = Modifier.fillMaxWidth()
                )
                ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.Surface else Color.White), border = if (WorldThemeState.isEditorialShell) BorderStroke(1.dp, SharedPalette.Border) else null) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        if (Theme2Design.active) {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Theme2Art(R.drawable.theme2_core, Modifier.size(90.dp))
                            }
                        } else QuestionIllustration(index)
                        AssessmentQuestionPrompt(
                            number = index + 1,
                            prompt = question.prompt,
                            context = question.context,
                            section = "CORE DNA · 나를 알아가는 시간"
                        )
                        Text(appText("정답은 없어요. 평소의 나와 더 가까운 모습을 골라주세요."), color = if (WorldThemeState.isEditorialShell) SharedPalette.InkMuted else Color(0xFF65566B), fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium)
                        AssessmentAnswerScale(
                            selected = selected,
                            leftLabel = question.leftChoice,
                            rightLabel = question.rightChoice,
                            onSelect = { answers[question.id] = it }
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { currentQuestionIndex = (index - 1).coerceAtLeast(0) },
                        enabled = index > 0, modifier = Modifier.weight(1f), shape = RoundedCornerShape(15.dp)) { Text(appText("이전")) }
                    Button(onClick = { if (selected > 0 && index < questions.lastIndex) currentQuestionIndex = index + 1 },
                        enabled = selected > 0 && index < questions.lastIndex,
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(15.dp)) { Text(appText("다음 문항")) }
                }
                Text(appText("답변은 검사 중 자동으로 유지됩니다. 마지막 답변을 선택하면 분석 준비 화면으로 이동합니다."),
                    color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 19.sp)
            }
        } else if (started) {
            item {
                ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.Surface else Color.White), border = if (WorldThemeState.isEditorialShell) BorderStroke(1.dp, SharedPalette.Border) else null) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(appText("🌷  잠시, 당신의 마음을 바라보세요"), color = Rose, fontWeight = FontWeight.Bold)
                        Text(appText("모든 답변을 마쳤어요. 이제 당신의 이야기를 천천히 읽어볼 시간입니다."), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 25.sp)
                        Text(appText("검사 결과는 당신을 규정하는 이름표가 아니라, 스스로를 이해하기 위한 작은 거울입니다."), color = LoveUi.MutedSoft, fontSize = 13.sp, lineHeight = 20.sp)
                        OutlinedButton(onClick = {
                            answers.remove(questions.last().id)
                            currentQuestionIndex = questions.lastIndex
                        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(appText("답변 다시 살펴보기")) }
                        Button(onClick = {
                            completedDepth = maxOf(completedDepth, depth)
                            started = false
                            showReport = true
                            shareScope.launch {
                                runCatching { CloudProfileApi.updateMyCoreAssessmentLevel(connection, depth + 1) }
                            }
                        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(appText("나의 이야기 만나기")) }
                    }
                }
            }
        } else {
            if (Theme2Design.active) item {
                Theme2ResultHeader("나의 검사 결과", standout?.tendency ?: "나를 이해하는 새로운 발견", "${report.answeredCount}개 응답 · ${report.dimensions.size}개 관계 영역")
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(appText("나의 LOVE DNA 리포트"), fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Text(appText("나를 이해하는 데서 시작해, 더 다정한 관계로 이어지는 기록"), color = LoveUi.Muted, fontSize = 13.sp, lineHeight = 19.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Surface(color = LoveUi.RoseTint, shape = RoundedCornerShape(50.dp)) {
                            Text(appText("${report.answeredCount}개 응답"), modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = LoveUi.RoseAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(color = Lavender, shape = RoundedCornerShape(50.dp)) {
                            Text(appText("${report.dimensions.size}개 관계 영역"), modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = LoveUi.LavenderAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(appText("이 결과는 자기이해를 돕는 참고 자료이며 심리 진단이나 고정된 성격 판정이 아닙니다."), fontSize = 13.sp, color = LoveUi.MutedStrong, lineHeight = 19.sp)
                }
            }
            item {
                ThemeScopedCard(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(appText("💌  당신에게 보내는 발견의 편지"), color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold)
                        Text(appText("당신은 어떤 한 가지 성향으로 설명될 수 있는 사람이 아니에요."), fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                        if (standout != null) {
                            Text(appText("이번 응답에서는 ‘${standout.dimension.title}’ 영역에서 ‘${standout.tendency}’ 경향이 비교적 두드러졌어요. 이것은 당신의 전부가 아니라, 관계에서 중요하게 여기는 한 가지 단서입니다."), color = Ink, lineHeight = 23.sp)
                        }
                        Text(appText("때로는 나의 방식이 누군가에게 낯설 수 있고, 나 역시 상대의 방식을 이해하기 어려울 수 있어요. 그 차이는 누가 옳고 그른지 가르는 기준이 아니라, 서로에게 마음을 전하는 방법을 찾아가는 출발점입니다."), color = Ink, lineHeight = 23.sp)
                        Text(appText("당신은 고쳐야 할 사람이 아니라, 더 깊이 이해받고 이해할 가치가 있는 사람입니다. 오늘 발견한 작은 단서를 자신을 다정하게 대하는 시작으로 삼아보세요."), color = Color(0xFF8E4F69), fontWeight = FontWeight.SemiBold, lineHeight = 23.sp)
                    }
                }
            }
            if (standout != null) {
                item {
                    ThemeScopedCard(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(appText("✦"), color = Rose, fontSize = 19.sp)
                                Spacer(Modifier.width(7.dp))
                                Text(appText("오늘의 핵심 발견"), color = Rose, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                            Text(appText(standout.dimension.title), color = Ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                            Text(appText("${standout.tendency} 경향이 이번 응답에서 비교적 두드러졌어요."), color = LoveUi.Muted, fontSize = 13.sp)
                            Text(appText(standout.insight), color = Ink, fontSize = 14.sp, lineHeight = 22.sp)
                            Divider(color = LoveUi.SurfaceTint)
                            Text(appText("관계에서 기억할 한 가지"), color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(appText(standout.conversationTip), color = Color(0xFF655B69), fontSize = 13.sp, lineHeight = 21.sp)
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(appText("나의 관계 스펙트럼"), color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Text(appText("각 축은 우열이 아닌 서로 다른 관계 선호를 나타냅니다."), color = LoveUi.MutedSoft, fontSize = 12.sp)
                }
            }
            items(report.dimensions.size) { index ->
                val result = report.dimensions[index]
                ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                    Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(29.dp).background(Lavender, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                                Text(appText("${index + 1}"), color = LoveUi.LavenderAccent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(Modifier.width(9.dp))
                            Text(appText(result.dimension.title), modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Surface(color = LoveUi.RoseTint, shape = RoundedCornerShape(50.dp)) {
                                Text(appText(result.tendency), modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = LoveUi.RoseAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(appText(result.dimension.leftPole), color = LoveUi.MutedSoft, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Text(appText("${result.rightPercent}%"), color = Rose, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            Text(appText(result.dimension.rightPole), color = LoveUi.MutedSoft, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                        }
                        LinearProgressIndicator(
                            progress = { result.rightPercent / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = Rose,
                            trackColor = Color(0xFFF5EAF0)
                        )
                        Text(appText(result.dimension.description), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                        Surface(color = Color(0xFFFFF7F9), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(appText("나를 발견하다"), color = LoveUi.RoseAccent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                Text(appText(result.insight), color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(appText("내 마음에 숨어 있을 수 있는 필요"), color = LoveUi.LavenderAccent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Text(appText(result.possibleNeed), color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(appText("상대에게 이렇게 말해보세요"), color = LoveUi.LavenderAccent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Text(appText(result.conversationTip), color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 21.sp)
                        }
                    }
                }
            }
            item {
                ProfessionalReportOverviewCard(
                    ProfessionalReportPublisher.publishCore(report),
                    connection
                )
            }
            item {
                ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(appText("이 발견을 소중한 사람과 나눠보세요"), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Text(appText("나를 소개하는 카드와 초대 링크를 함께 만들어요. 카카오톡이나 인스타그램 등 원하는 곳에 직접 공유할 수 있고, 공유 여부는 언제든 자유롭게 선택할 수 있어요."),
                            color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 21.sp)
                        Button(
                            onClick = {
                                shareScope.launch {
                                    shareBusy = true
                                    shareStatus = "초대 링크를 준비하고 있어요."
                                    try {
                                        val code = CloudProfileApi.getMyReferralCode(connection)
                                        shareLoveDnaResult(context, report, code)
                                        shareStatus = "공유할 앱을 선택해 주세요."
                                    } catch (error: Exception) {
                                        shareStatus = error.message ?: "초대 링크를 준비하지 못했습니다. 잠시 후 다시 시도해 주세요."
                                    } finally { shareBusy = false }
                                }
                            },
                            enabled = !shareBusy,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            if (shareBusy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Text(appText("✉  결과 공유하고 친구 초대하기"), fontWeight = FontWeight.Bold)
                        }
                        if (shareStatus.isNotBlank()) Text(appText(shareStatus), color = LoveUi.MutedSoft, fontSize = 11.sp)
                    }
                }
            }
            item {
                OutlinedButton(onClick = { answers.clear(); selectedQuestionIds = emptyList(); currentQuestionIndex = 0; started = false; showReport = false; scenarioMode = false; depth = 0 },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Text(appText("다시 검사하기"))
                }
            }
        }
    }
    }
}

@Composable
private fun CompatibilityScreen(
    modifier: Modifier = Modifier,
    connection: SupabaseConnection,
    accessToken: String,
    selfReport: LoveDnaReport? = null,
    seekingRomantic: Boolean = false,
    onPartnerReportReady: (LoveDnaReport?) -> Unit = {},
    onGuessOther: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    initialContext: RelationshipContext = RelationshipContext.ROMANTIC,
    initialNbtiLevel: Int = 0,
    theme2PairMode: Boolean = false,
    onTheme2Core: () -> Unit = {},
    onTheme2Friends: () -> Unit = {}
) {
    val answers = remember { mutableStateMapOf<String, Int>() }
    val responseTiming = remember { mutableStateMapOf<String, ResponseTimingObservation>() }
    val responseStartTimes = remember { mutableStateMapOf<String, Long>() }
    val partnerAnswers = remember { mutableStateMapOf<String, Int>() }
    var partnerDepth by remember { mutableIntStateOf(0) }
    val partnerQuestions = remember(partnerDepth) { LoveDnaEngine.questionsForDepth(partnerDepth) }
    var partnerType by remember { mutableStateOf("") }
    var relationshipContext by remember(initialContext) { mutableStateOf(initialContext) }
    var selectedNbtiQuestions by remember { mutableStateOf<List<MbtiQuestion>>(emptyList()) }
    var nbtiLevel by remember(initialContext, initialNbtiLevel) { mutableIntStateOf(initialNbtiLevel.coerceIn(0, 2)) }
    var nbtiCompletedLevel by remember { mutableIntStateOf(0) }
    var theme2QuestionPage by rememberSaveable(relationshipContext.name, nbtiLevel) { mutableIntStateOf(0) }
    var theme2RelationInQuestion by rememberSaveable(relationshipContext.name) { mutableStateOf(false) }
    var theme2RelationResultSection by rememberSaveable(relationshipContext.name, nbtiLevel) { mutableStateOf("overview") }
    var theme2RelationRetry by remember { mutableIntStateOf(0) }
    var theme2PartnerPage by rememberSaveable(relationshipContext.name, nbtiLevel) { mutableStateOf(false) }
    var theme2PartnerQuestion by rememberSaveable(partnerDepth) { mutableIntStateOf(0) }
    var nbtiPreparing by remember { mutableStateOf(false) }
    var nbtiQuestionError by remember { mutableStateOf("") }
    var showResult by remember { mutableStateOf(false) }
    var integratedPersonalityReport by remember { mutableStateOf<IntegratedPersonalityReport?>(null) }
    var innerMindRevision by remember { mutableIntStateOf(0) }
    var progressLoadedFor by remember { mutableStateOf("") }
    val progressIdentity = "${connection.accessToken}:${relationshipContext.name}:${nbtiLevel}"
    val context = LocalContext.current
    val nbtiScope = rememberCoroutineScope()
    var compatibilityFriends by remember { mutableStateOf<List<NetworkConnection>>(emptyList()) }
    var compatibilityShares by remember { mutableStateOf<List<NetworkShare>>(emptyList()) }
    var selectedFriendConnectionId by rememberSaveable { mutableStateOf("") }
    var showFriendPicker by remember { mutableStateOf(false) }
    var showPairReportPicker by remember { mutableStateOf(false) }
    var selectedPairReportKind by rememberSaveable { mutableStateOf("") }
    var pairReportMessage by remember { mutableStateOf("") }
    var theme2PairLoading by remember { mutableStateOf(true) }
    var theme2PairRetry by remember { mutableIntStateOf(0) }
    LaunchedEffect(connection.accessToken, theme2PairRetry) {
        if (Theme2Design.active && theme2PairMode) { theme2PairLoading = true; pairReportMessage = "" }
        runCatching {
            val all = RelationshipNetworkApi.connections(connection)
            compatibilityFriends = all.filter { item ->
                item.status == "accepted" &&
                    (item.requesterType == "friend" || item.recipientType == "friend")
            }.distinctBy { it.peerId }
            compatibilityShares = RelationshipNetworkApi.shares(connection)
        }.onFailure { pairReportMessage = "친구 및 공유된 검사 결과를 불러오지 못했습니다: ${it.message ?: "잠시 후 다시 시도해 주세요."}" }
        theme2PairLoading = false
    }
    LaunchedEffect(progressIdentity, theme2PairMode, theme2RelationRetry) {
        if (Theme2Design.active && theme2PairMode) return@LaunchedEffect
        progressLoadedFor = ""
        answers.clear()
        responseTiming.clear()
        responseStartTimes.clear()
        showResult = false
        nbtiPreparing = true
        nbtiQuestionError = ""
        try {
            nbtiCompletedLevel = RelationshipNbtiProgressStore.loadCompletedLevel(
                context, accessToken, relationshipContext
            )
            val saved = RelationshipNbtiProgressStore.load(context, accessToken, relationshipContext, nbtiLevel)
            val poolById = RelationshipNbtiQuestionBank.questionsFor(relationshipContext).associateBy { it.id }
            val restoredQuestions = saved?.questionIds.orEmpty().mapNotNull { poolById[it] }
            val restoredIdsAreUnique =
                restoredQuestions.map { it.id }.distinct().size == restoredQuestions.size
            val restoredAnswersAreValid =
                saved?.answers?.keys?.all { id -> restoredQuestions.any { it.id == id } } == true
            if (saved != null &&
                restoredQuestions.size == RelationshipNbtiQuestionBank.questionsForLevel(nbtiLevel) &&
                restoredIdsAreUnique &&
                restoredAnswersAreValid &&
                saved.answers.size <= restoredQuestions.size
            ) {
                selectedNbtiQuestions = restoredQuestions
                answers.putAll(saved.answers)
                nbtiCompletedLevel = maxOf(nbtiCompletedLevel, saved.completedLevel)
                showResult = saved.showResult && answers.size == restoredQuestions.size
            } else {
                val historyKey = "nbti_${relationshipContext.name.lowercase()}"
                val seen = AssessmentQuestionHistory.loadSeen(context, connection, historyKey)
                val fresh = RelationshipNbtiQuestionBank.selectFresh(relationshipContext, nbtiLevel, seen)
                AssessmentQuestionHistory.recordSeen(context, connection, historyKey, fresh.map { it.id })
                selectedNbtiQuestions = fresh
            }
        } catch (error: Exception) {
            selectedNbtiQuestions = emptyList()
            nbtiQuestionError = error.message ?: "새 NBTI 질문을 준비하지 못했어요."
        } finally {
            nbtiPreparing = false
            progressLoadedFor = progressIdentity
        }
    }
    LaunchedEffect(progressLoadedFor, progressIdentity, answers.toMap(), selectedNbtiQuestions, nbtiCompletedLevel, showResult) {
        if ((!Theme2Design.active || !theme2PairMode) && progressLoadedFor == progressIdentity && !nbtiPreparing &&
            selectedNbtiQuestions.size == RelationshipNbtiQuestionBank.questionsForLevel(nbtiLevel)) {
            RelationshipNbtiProgressStore.save(
                context, accessToken, relationshipContext, nbtiLevel,
                selectedNbtiQuestions.map { it.id }, answers.toMap(),
                nbtiCompletedLevel, showResult
            )
        }
    }
    val self = RomanticMbtiEngine.score(answers, selectedNbtiQuestions)
    val nuance = remember(answers.toMap(), selectedNbtiQuestions) {
        MbtiNuanceEngine.analyze(answers, selectedNbtiQuestions)
    }
    val contextInsight = remember(relationshipContext, nuance) {
        RelationshipContextInsightEngine.analyze(relationshipContext, nuance)
    }
    LaunchedEffect(showResult, relationshipContext, nbtiLevel, nbtiCompletedLevel, selectedNbtiQuestions, answers.toMap(), selfReport, accessToken, innerMindRevision) {
        if (!showResult || selfReport == null) {
            integratedPersonalityReport = null
        } else {
            val profiles = mutableListOf<ContextNbtiProfile>()
            RelationshipContext.values().forEach { candidate ->
                val storedCompleted = RelationshipNbtiProgressStore.loadCompletedLevel(context, accessToken, candidate)
                val completedCount = if (candidate == relationshipContext) {
                    maxOf(storedCompleted, nbtiCompletedLevel, nbtiLevel + 1).coerceIn(0, 3)
                } else storedCompleted.coerceIn(0, 3)
                val combinedQuestions = mutableListOf<MbtiQuestion>()
                val combinedAnswers = mutableMapOf<String, Int>()
                val poolById = RelationshipNbtiQuestionBank.questionsFor(candidate).associateBy { it.id }

                for (level in 0 until completedCount) {
                    if (candidate == relationshipContext && level == nbtiLevel) {
                        if (selectedNbtiQuestions.size == RelationshipNbtiQuestionBank.questionsForLevel(level) &&
                            answers.size == selectedNbtiQuestions.size
                        ) {
                            combinedQuestions += selectedNbtiQuestions
                            combinedAnswers.putAll(answers.toMap())
                        }
                    } else {
                        val saved = RelationshipNbtiProgressStore.load(context, accessToken, candidate, level)
                        if (saved?.showResult != true ||
                            saved.questionIds.size != RelationshipNbtiQuestionBank.questionsForLevel(level) ||
                            saved.answers.size != saved.questionIds.size
                        ) continue
                        val restored = saved.questionIds.mapNotNull { poolById[it] }
                        if (restored.size == saved.questionIds.size &&
                            restored.map { it.id }.distinct().size == restored.size &&
                            saved.answers.keys.all { id -> restored.any { it.id == id } }
                        ) {
                            combinedQuestions += restored
                            combinedAnswers.putAll(saved.answers)
                        }
                    }
                }

                val uniqueQuestions = combinedQuestions.distinctBy { it.id }
                if (uniqueQuestions.isNotEmpty() &&
                    uniqueQuestions.size == combinedQuestions.size &&
                    combinedAnswers.size == uniqueQuestions.size
                ) {
                    profiles += ContextNbtiProfile(
                        candidate,
                        MbtiNuanceEngine.analyze(combinedAnswers, uniqueQuestions)
                    )
                }
            }
            val innerMindAnswers = InnerMindProgressStore.loadAll(context, accessToken)
            integratedPersonalityReport = IntegratedPersonalityEngine.analyze(
                selfReport, profiles, innerMindAnswers
            )
        }
    }
    val partner = partnerType.trim().uppercase()
    val validPartner = partner.matches(Regex("[EI][SN][TF][JP]"))
    val analysis = if (validPartner && selectedNbtiQuestions.isNotEmpty() && answers.size == selectedNbtiQuestions.size) runCatching {
        RomanticMbtiEngine.analyzeCompatibility(self.type, partner)
    }.getOrNull() else null
    val partnerLoveReport = remember(partnerDepth, partnerAnswers.toMap()) {
        if (partnerAnswers.size == partnerQuestions.size) {
            LoveDnaEngine.buildReport(partnerDepth, partnerAnswers.map { LoveAnswer(it.key, it.value) })
        } else null
    }
    LaunchedEffect(partnerLoveReport) { onPartnerReportReady(partnerLoveReport) }
    val facetComparison = if (selfReport != null && partnerLoveReport != null) {
        LoveDnaEngine.compareReports(selfReport, partnerLoveReport)
    } else null
    val contextCompatibility = if (selfReport != null && partnerLoveReport != null) {
        RelationshipCompatibilityEngine.analyze(selfReport, partnerLoveReport, relationshipContext)
    } else null
    val coachPlan = if (selfReport != null && partnerLoveReport != null) {
        RelationshipCoachEngine.create(selfReport, partnerLoveReport)
    } else null
    val professionalReport = if (
        contextCompatibility != null && selfReport != null &&
        partnerLoveReport != null && coachPlan != null
    ) {
        ProfessionalReportPublisher.publishPair(
            contextCompatibility, selfReport, partnerLoveReport, coachPlan
        )
    } else null
    val selectedFriend = compatibilityFriends.firstOrNull { it.id == selectedFriendConnectionId }
    val selectedFriendShare = compatibilityShares.firstOrNull {
        !it.iAmOwner && it.status == "accepted" && it.context == "romantic" &&
            it.ownerId == selectedFriend?.peerId &&
            it.summary.optString("report_title") == "LOVE DNA · ROMANTIC"
    }
    val selectedFriendLoveReport = remember(selectedFriendShare?.id, selectedFriendShare?.summary?.toString()) {
        val summary = selectedFriendShare?.summary
        if (summary == null) null else runCatching {
            val dimensionsJson = summary.optJSONArray("dimensions") ?: JSONArray()
            val definitions = LoveDnaEngine.dimensions.associateBy { it.id }
            val parsed = (0 until dimensionsJson.length()).mapNotNull { index ->
                val item = dimensionsJson.optJSONObject(index) ?: return@mapNotNull null
                val definition = definitions[item.optString("id")] ?: return@mapNotNull null
                val facetsJson = item.optJSONArray("facets") ?: JSONArray()
                val facets = (0 until facetsJson.length()).mapNotNull { facetIndex ->
                    val facet = facetsJson.optJSONObject(facetIndex) ?: return@mapNotNull null
                    FacetResult(facet.optString("name"), facet.optInt("percent"),
                        facet.optBoolean("estimated", true))
                }
                DimensionResult(definition, item.optInt("percent"), item.optString("tendency"),
                    "상대방이 공유한 LOVE DNA 응답 요약입니다.", "공유된 자료 범위에서만 해석합니다.",
                    "실제 대화로 서로의 필요를 확인해 보세요.", facets)
            }
            if (parsed.isEmpty()) null else LoveDnaReport(parsed,
                (summary.optInt("completion_percent") * 128 / 100).coerceIn(0, 128), 128)
        }.getOrNull()
    }
    val selectedPairCompatibility = if (selfReport != null && selectedFriendLoveReport != null) {
        RelationshipCompatibilityEngine.analyze(selfReport, selectedFriendLoveReport, RelationshipContext.ROMANTIC)
    } else null
    val selectedPairCoach = if (selfReport != null && selectedFriendLoveReport != null) {
        RelationshipCoachEngine.create(selfReport, selectedFriendLoveReport)
    } else null
    val selectedPairProfessional = if (
        selectedPairCompatibility != null && selfReport != null &&
        selectedFriendLoveReport != null && selectedPairCoach != null
    ) ProfessionalReportPublisher.publishPair(
        selectedPairCompatibility, selfReport, selectedFriendLoveReport, selectedPairCoach
    ) else null

    if (Theme2Design.active && theme2PairMode) {
        Theme2PairExperience(
            modifier = modifier,
            friends = compatibilityFriends.map { Theme2PairFriend(it.id, it.nickname) },
            selectedId = selectedFriendConnectionId, selectedName = selectedFriend?.nickname,
            myCompletion = selfReport?.completionPercent, hasSharedReport = selectedFriendLoveReport != null,
            result = selectedPairCompatibility?.let { Theme2PairResult.from(it) },
            professionalReady = selectedPairProfessional != null, loading = theme2PairLoading, error = pairReportMessage,
            onFriendSelected = { selectedFriendConnectionId = it; selectedPairReportKind = "" },
            onReload = { theme2PairRetry += 1 }, onSelfTest = onTheme2Core, onFriends = onTheme2Friends,
            professionalContent = {
                selectedPairProfessional?.let { ProfessionalReportOverviewCard(it, connection, autoStartUnlock = true) }
            },
            networkContent = { RelationshipNetworkPanel(connection, selfReport, selectedPairCompatibility, relationshipContext) }
        )
        return
    }
    if (Theme2Design.active && !theme2PairMode && !showResult) {
        val complete = !nbtiPreparing && selectedNbtiQuestions.size == RelationshipNbtiQuestionBank.questionsForLevel(nbtiLevel) && answers.size == selectedNbtiQuestions.size
        val question = selectedNbtiQuestions.getOrNull(theme2QuestionPage.coerceIn(0, (selectedNbtiQuestions.size - 1).coerceAtLeast(0)))
        val ready = !nbtiPreparing && progressLoadedFor == progressIdentity && selectedNbtiQuestions.isNotEmpty()
        val inQuestion = theme2RelationInQuestion && ready && question != null
        Theme2InterceptBack(inQuestion) { theme2RelationInQuestion = false }
        if (inQuestion && question != null) {
            val index = theme2QuestionPage.coerceIn(0, selectedNbtiQuestions.lastIndex)
            val selected = answers[question.id] ?: 0
            val questionShownAt = remember(question.id) { SystemClock.elapsedRealtime() }
            SideEffect { if (!responseStartTimes.containsKey(question.id)) responseStartTimes[question.id] = questionShownAt }
            Theme2QuestionPage(
                question = Theme2QuestionUi(index + 1, selectedNbtiQuestions.size, answers.size, question.prompt, "", question.leftLabel, question.rightLabel, selected),
                artwork = theme2RelationshipArt(relationshipContext),
                onAnswer = { value ->
                    val previous = answers[question.id]
                    val first = responseTiming[question.id]
                    if (first == null) responseTiming[question.id] = ResponseTimingObservation(questionId = question.id, category = question.axis,
                        elapsedMillis = (SystemClock.elapsedRealtime() - (responseStartTimes[question.id] ?: questionShownAt)).coerceAtLeast(0L))
                    else if (previous != value) responseTiming[question.id] = first.copy(answerChanged = true)
                    answers[question.id] = value
                },
                onPrevious = { theme2QuestionPage = (index - 1).coerceAtLeast(0) },
                onNext = {
                    if (complete) {
                        nbtiCompletedLevel = maxOf(nbtiCompletedLevel, nbtiLevel + 1)
                        RelationshipNbtiProgressStore.saveCompletedLevel(context, accessToken, relationshipContext, nbtiCompletedLevel)
                        nbtiScope.launch { runCatching { CloudProfileApi.updateRelationshipAssessmentLevel(connection, relationshipContext, nbtiCompletedLevel) } }
                        theme2RelationResultSection = "overview"; theme2PartnerPage = false; showResult = true
                    } else if (selected > 0) {
                        theme2QuestionPage = if (index < selectedNbtiQuestions.lastIndex) index + 1
                            else selectedNbtiQuestions.indexOfFirst { answers[it.id] == null }.coerceAtLeast(0)
                    }
                },
                nextAllowed = complete || selected > 0,
                nextLabel = if (complete) "결과 확인" else if (index == selectedNbtiQuestions.lastIndex) "미응답 확인" else "다음 문항",
                modifier = modifier
            )
        } else {
            Theme2RelationshipLevels(relationshipContext, nbtiLevel, nbtiCompletedLevel, answers.size,
                nbtiPreparing || progressLoadedFor != progressIdentity, nbtiQuestionError, ready,
                onSelect = { level -> nbtiLevel = level; showResult = false; theme2QuestionPage = 0 },
                onStart = { theme2QuestionPage = selectedNbtiQuestions.indexOfFirst { answers[it.id] == null }.coerceAtLeast(0); theme2RelationInQuestion = true },
                onRetry = { theme2RelationRetry += 1 }, modifier = modifier)
        }
        return
    }
    Theme2InterceptBack(Theme2Design.active && !theme2PairMode && showResult && (theme2RelationResultSection != "overview" || theme2PartnerPage)) {
        theme2PartnerPage = false; theme2RelationResultSection = "overview"
    }
    val theme2ResultListState = if (Theme2Design.active) key(theme2RelationResultSection, theme2PartnerPage) {
        androidx.compose.foundation.lazy.rememberLazyListState()
    } else androidx.compose.foundation.lazy.rememberLazyListState()
    Box(modifier.fillMaxSize()) {
        ThemeAwareBackdrop(Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(if (Theme2Design.active) Color(0xBFFFF5E9) else Color(0xB8FFF9F5)))
    LazyColumn(
        Modifier.fillMaxSize(),
        state = theme2ResultListState,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        if (Theme2Design.active && theme2PairMode) item {
            Theme2ResultHeader(if (theme2PairMode) "두 사람의 궁합" else "${relationshipContext.label} 속의 나",
                if (theme2PairMode) "친구와 공유한 실제 검사 결과를 비교해요." else "관계마다 나타나는 나의 성향을 알아봐요.",
                if (theme2PairMode) "검사 결과 기반 분석" else "LEVEL ${nbtiLevel + 1}")
        }
        if (relationshipContext == RelationshipContext.ROMANTIC && (!Theme2Design.active || theme2PairMode)) {
            item {
                ThemeScopedCard(shape = RoundedCornerShape(if (WorldThemeState.isEditorialShell) SharedCorners.feature else 24.dp), colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.PrimaryDeep else Color(0xFF30264D)),
                    border = BorderStroke(1.dp, if (WorldThemeState.isEditorialShell) SharedPalette.Accent else Color(0xFFD8B5E8))) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("✦  ROMANCE CONSTELLATION", color = if (WorldThemeState.isEditorialShell) Color.White.copy(alpha = .78f) else Color(0xFFFFDDA8), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        Text("두 사람의 별자리 궁합", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            ThemeScopedCard(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.Surface else Color(0xFF514267)),
                                shape = RoundedCornerShape(18.dp), border = if (WorldThemeState.isEditorialShell) BorderStroke(1.dp, SharedPalette.Border) else null) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    if (Theme2Design.active) Theme2Art(R.drawable.theme2_core, Modifier.size(62.dp))
                                    else Text("🧑‍🚀", fontSize = 31.sp)
                                    Text("나의 프로필", color = if (WorldThemeState.isEditorialShell) SharedPalette.Ink else Color(0xFFFFEAF3), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(if (selfReport == null) "LOVE DNA 미완료" else "검사 완료 · ${selfReport.completionPercent}%",
                                        color = if (WorldThemeState.isEditorialShell) SharedPalette.InkMuted else Color(0xFFE6D9F0), fontSize = 10.sp)
                                }
                            }
                            ThemeScopedCard(Modifier.weight(1f).clickable { showFriendPicker = true },
                                colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.Surface else Color(0xFF514267)),
                                shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, if (WorldThemeState.isEditorialShell) SharedPalette.Accent else Color(0xFFFFDDA8))) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(if (selectedFriend == null) "＋" else if (Theme2Design.active) "♡" else "🧑‍🚀",
                                        color = if (Theme2Design.active) WorldThemeState.palette.primary else Color(0xFFFFDDA8), fontSize = 31.sp)
                                    Text(selectedFriend?.nickname ?: "친구를 추가하세요", color = if (Theme2Design.active) WorldThemeState.palette.ink else Color(0xFFFFEAF3), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(if (selectedFriend == null) "클릭하여 친구 선택" else "친구 프로필 선택됨",
                                        color = if (Theme2Design.active) WorldThemeState.palette.muted else Color(0xFFE6D9F0), fontSize = 10.sp)
                                }
                            }
                        }
                        if (compatibilityFriends.isEmpty()) {
                            Text("친구로 연결된 상대가 없습니다. 인연 탐색에서 친구 연결을 완료해 주세요.",
                                color = Color(0xFFFFDDE8), fontSize = 12.sp, lineHeight = 18.sp)
                        } else {
                            Text("친구 카드의 빈칸을 눌러 궁합을 볼 상대를 선택하세요.",
                                color = Color(0xFFE6D9F0), fontSize = 11.sp)
                        }
                        Button(onClick = { showPairReportPicker = true },
                            enabled = selfReport != null && selectedFriend != null,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp)) {
                            Text("✦  궁합 보기")
                        }
                        if (selfReport == null) Text("먼저 나의 LOVE DNA 검사를 완료해 주세요.",
                            color = Color(0xFFFFDDA8), fontSize = 11.sp)
                    }
                }
            }
        }
        if (selectedPairReportKind.isNotBlank() && selectedFriend != null) {
            item {
                ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.Surface else Color(0xFFFFF8FC)),
                    border = BorderStroke(1.dp, if (WorldThemeState.isEditorialShell) SharedPalette.Border else Color(0xFFE8C6D8))) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(if (selectedPairReportKind == "professional") "PROFESSIONAL PAIR REPORT" else "LOVE MATCH PAIR REPORT",
                            color = Rose, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        Text("${selectedFriend.nickname}와의 궁합 결과", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        when {
                            selectedFriendLoveReport == null -> {
                                Text("상대방이 연인 LOVE DNA 상세 결과를 공유하고 수락해야 정확한 두 사람 비교 리포트를 만들 수 있습니다. 친구에게 관계망에서 ‘연인 LOVE DNA 상세 결과 공유 요청’을 보내 달라고 안내해 주세요.",
                                    color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                            }
                            selectedPairCompatibility == null -> {
                                Text("두 사람의 응답을 분석하고 있습니다. 잠시 후 다시 확인해 주세요.",
                                    color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                            }
                            selectedPairReportKind == "professional" && selectedPairProfessional != null -> {
                                ProfessionalReportOverviewCard(
                                    report = selectedPairProfessional,
                                    connection = connection,
                                    autoStartUnlock = true
                                )
                            }
                            selectedPairReportKind == "professional" -> {
                                Text("전문 리포트를 준비하지 못했습니다. 두 사람의 공유된 LOVE DNA 응답을 확인해 주세요.",
                                    color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                            }
                            else -> {
                                if (selectedPairCompatibility.strongestAlignment.isEmpty() &&
                                    selectedPairCompatibility.areasToDiscuss.isEmpty()) {
                                    Text("아직 두 사람이 함께 직접 답한 세부 응답이 충분하지 않아 유사도 점수를 산출하지 않았어요.",
                                        color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 20.sp)
                                } else {
                                    Text("두 사람의 성향 유사도", color = LoveUi.Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${selectedPairCompatibility.alignmentIndex}",
                                            color = Rose, fontWeight = FontWeight.ExtraBold, fontSize = 38.sp)
                                        Text(" / 100", color = LoveUi.Muted, fontSize = 13.sp)
                                    }
                                    LinearProgressIndicator(
                                        progress = { selectedPairCompatibility.alignmentIndex / 100f },
                                        modifier = Modifier.fillMaxWidth().height(8.dp),
                                        color = if (WorldThemeState.isEditorialShell) SharedPalette.Primary else Rose,
                                        trackColor = if (WorldThemeState.isEditorialShell) SharedPalette.SurfaceMuted else Color(0xFFF5EAF0)
                                    )
                                }
                                Text(selectedPairCompatibility.summary, color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                                Surface(color = Color(0xFFF8F3FA), shape = RoundedCornerShape(14.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text("분석 신뢰도와 응답 범위", color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("실제 응답 확인 범위 ${selectedPairCompatibility.observedCoveragePercent}% · ${selectedPairCompatibility.confidenceLabel}",
                                            color = LoveUi.MutedStrong, fontSize = 12.sp)
                                        Text("응답이 적은 영역은 결과가 달라질 수 있어요. 두 사람의 검사 범위가 넓어질수록 비교가 더 구체적이 됩니다.",
                                            color = LoveUi.Muted, fontSize = 11.sp, lineHeight = 17.sp)
                                    }
                                }
                                Text("두 사람이 자연스럽게 맞는 부분", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                selectedPairCompatibility.strongestAlignment.forEach { fit ->
                                    ThemeScopedCard(shape = RoundedCornerShape(15.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F8F2))) {
                                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically) {
                                                Text(fit.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("유사도 ${fit.alignmentPercent}%", color = Color(0xFF66866A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text(fit.explanation, color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                                        }
                                    }
                                }
                                Text("서로 이해를 넓힐 대화 주제", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                selectedPairCompatibility.areasToDiscuss.forEach { fit ->
                                    ThemeScopedCard(shape = RoundedCornerShape(15.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5F8))) {
                                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(fit.title, color = Rose, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(fit.explanation, color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                                            Text("함께 이야기해 보기 · ${fit.conversationPrompt}",
                                                color = Ink, fontSize = 12.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                                Text(selectedPairCompatibility.interpretationNote,
                                    color = Color(0xFF8A7885), fontSize = 11.sp, lineHeight = 17.sp)
                            }
                        }
                    }
                }
            }
        }
        if (!Theme2Design.active || theme2PairMode) item { RelationshipNetworkPanel(connection, selfReport, contextCompatibility, relationshipContext) }
        if (!Theme2Design.active || !theme2PairMode) {
        if (!Theme2Design.active) {
        if (relationshipContext == RelationshipContext.ROMANTIC) {
            item {
                ThemeScopedCard(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF30264D)),
                    border = BorderStroke(1.dp, Color(0xFFD8B5E8))
                ) {
                    Box(Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.fillMaxWidth().padding(19.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("✧", color = Color(0xFFFFD98D), fontSize = 25.sp)
                                Spacer(Modifier.width(8.dp))
                                Text("ROMANCE CONSTELLATION", color = Color(0xFFFFDDA8), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
                            }
                            Text("궁합의 별자리", color = Color(0xFFFFF1F7), fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                "두 사람의 별을 이어 마음의 지도를 그려보세요.",
                                color = Color(0xFFE6D9F0), fontSize = 13.sp, lineHeight = 20.sp
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf("💗 애정 표현", "☾ 소통 방식", "✦ 갈등 조율").forEach { label ->
                                    Surface(color = Color(0xFF514267), shape = RoundedCornerShape(50.dp)) {
                                        Text(label, Modifier.padding(horizontal = 9.dp, vertical = 7.dp), color = Color(0xFFFFEAF3), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            Text(
                                if (selfReport == null) "먼저 나의 LOVE DNA를 완성하면 두 사람의 관계를 더 자세히 살펴볼 수 있어요."
                                else if (partnerLoveReport == null) "나의 LOVE DNA가 준비됐어요. 아래에서 상대방의 응답을 입력하면 별자리 궁합 리포트가 열립니다."
                                else "두 사람의 응답을 바탕으로 공통점과 서로 조율할 부분을 별자리처럼 연결해 보여드려요.",
                                color = Color(0xFFE8DFF0), fontSize = 12.sp, lineHeight = 19.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("✧ 서로의 차이는 관계를 배우는 또 하나의 별빛이에요.", color = Color(0xFFFFDDA8), fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
        item {
            LoveScreenHeading(
                "MY RELATIONSHIP NETWORK",
                "나와 주변 사람의 관계를 더 깊이 이해하는 공간",
                "친구, 가족, 직장 동료 등 소중한 관계에서 서로의 모습을 이해하고 실제 생활에서 더 편안하게 소통하는 방법을 찾아보세요."
            )
            ThemeScopedCard(
                onClick = onGuessOther,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F5)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF3D5E1))
            ) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(appText("🔎"), fontSize = 25.sp)
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(appText("상대방 NBTI 추측하기"), color = Ink, fontWeight = FontWeight.Bold)
                        Text(appText("상대가 검사를 하지 않아도, 내가 관찰한 행동으로 가볍게 알아봐요."), color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                    Text(appText("→"), color = Rose, fontWeight = FontWeight.Bold)
                }
            }
            ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Text(appText("어떤 관계를 알아볼까요?"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    val relationshipOptions = listOf(
                        Triple(RelationshipContext.FRIENDSHIP, "✦", "친구"),
                        Triple(RelationshipContext.FAMILY, "⌂", "가족"),
                        Triple(RelationshipContext.WORKPLACE, "◇", "직장 동료"),
                        Triple(RelationshipContext.ROMANTIC, "♡", "연인 관계")
                    )
                    relationshipOptions.chunked(2).forEach { rowOptions ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            rowOptions.forEach { option ->
                                val selected = relationshipContext == option.first
                                ThemeScopedCard(
                                    onClick = { relationshipContext = option.first; nbtiLevel = 0; nbtiCompletedLevel = 0 },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) LoveUi.RoseTint else Color(0xFFF8F5FA)
                                    ),
                                    border = if (selected) androidx.compose.foundation.BorderStroke(1.dp, Rose) else null
                                ) {
                                    Column(
                                        Modifier.fillMaxWidth().padding(vertical = 13.dp, horizontal = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(option.second, color = if (selected) Rose else LoveUi.LavenderAccent, fontSize = 23.sp)
                                        Text(option.third, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(appText(if (selected) "선택됨" else "궁합 알아보기"), color = Color(0xFF8A7D88), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        when (relationshipContext) {
                            RelationshipContext.ROMANTIC -> "애정 표현, 신뢰, 갈등 해결과 미래 가치관을 중심으로 살펴봅니다."
                            RelationshipContext.FRIENDSHIP -> "편안함, 소통, 신뢰와 함께하는 활동에서의 조화를 살펴봅니다."
                            RelationshipContext.WORKPLACE -> "업무 소통, 의사결정, 협업과 피드백 방식을 중심으로 살펴봅니다."
                            RelationshipContext.FAMILY -> "정서적 이해, 생활 속 배려, 역할과 서로의 경계를 살펴봅니다."
                        },
                        color = LoveUi.Muted, fontSize = 12.sp, lineHeight = 18.sp
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Surface(color = LoveUi.RoseTint, shape = RoundedCornerShape(50.dp)) {
                    Text(appText(relationshipContext.label), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = LoveUi.RoseAccent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
                Surface(color = Lavender, shape = RoundedCornerShape(50.dp)) {
                    Text(appText("LEVEL 1–3"), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = LoveUi.LavenderAccent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            ThemeScopedCard(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.Surface else Color.White), border = if (WorldThemeState.isEditorialShell) BorderStroke(1.dp, SharedPalette.Border) else null) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(appText("🫶"), fontSize = 23.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(appText("궁합 점수는 관계의 우열이나 성공 가능성이 아니라, 두 사람의 응답에서 나타난 공통점과 조율할 부분을 이해하기 위한 참고 지표입니다."), color = LoveUi.Muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
            Text(appText("공식 MBTI 검사가 아닌 자기이해용 참고 도구입니다. 상대방의 결과와 리포트는 본인의 동의가 있을 때만 확인하고 공유할 수 있습니다."), color = Color(0xFF9A7183), fontSize = 11.sp, lineHeight = 17.sp)
        }
        if (relationshipContext == RelationshipContext.ROMANTIC && AppFeatureFlags.romanticDiscoveryAvailable) {
            if (seekingRomantic) {
                item { MatchQueueCard(connection) }
                item { MemberDiscoveryCard(connection) }
            } else item {
                ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.SurfaceMuted else Color(0xFFF7F3FC)), border = if (WorldThemeState.isEditorialShell) BorderStroke(1.dp, SharedPalette.Border) else null) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(appText("연인 찾기는 현재 꺼져 있어요"), color = Ink, fontWeight = FontWeight.Bold)
                        Text(appText("연인 추천과 회원 탐색은 중단되어 있지만, 연인 관계 NBTI 검사와 두 사람의 궁합 분석은 계속 이용할 수 있어요."), color = LoveUi.Muted, fontSize = 12.sp, lineHeight = 18.sp)
                        TextButton(onClick = onOpenProfile) { Text(appText("프로필에서 연인 찾기 설정 변경")) }
                    }
                }
            }
        }
        item {
            Text(appText("서로를 더 깊이 알아보기"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text(appText("두 사람의 관계 성향을 비교하고, 잘 맞는 점과 서로 조율하면 좋을 부분을 살펴보세요."), color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 22.sp)
        }
        if (selfReport == null) {
            item {
                ThemeScopedCard(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(appText("먼저 나의 LOVE DNA 검사를 완료해 주세요."), fontWeight = FontWeight.Bold)
                        Text(appText("성향검사 탭에서 16문항 이상 답하고 결과를 열면, 이 화면에서 나와 상대방의 128개 세부 성향을 비교할 수 있습니다."), color = Ink, lineHeight = 21.sp)
                    }
                }
            }
        }
        }
        if (!Theme2Design.active || !showResult) {
        item {
            Text(appText("관계 유형별 NBTI 검사"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
            Text(appText("관계마다 내가 편안하게 소통하는 방식은 조금씩 달라질 수 있어요. 해당 관계를 떠올리며 답해 주세요."),
                color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 21.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                RelationshipContext.values().forEach { contextOption ->
                    FilterChip(
                        selected = relationshipContext == contextOption,
                        onClick = { relationshipContext = contextOption; nbtiLevel = 0; nbtiCompletedLevel = 0 },
                        enabled = !nbtiPreparing,
                        label = { Text(appText(contextOption.label), fontSize = 11.sp) }
                    )
                }
            }
            Text(appText("검사 단계 선택"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("LEVEL 1 · 16문항", "LEVEL 2 · 48문항", "LEVEL 3 · 128문항").forEachIndexed { level, label ->
                    FilterChip(
                        selected = nbtiLevel == level,
                        enabled = level == 0 || level <= nbtiCompletedLevel + 1,
                        onClick = { nbtiLevel = level; showResult = false },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }
            Text(appText("나의 ${relationshipContext.label} NBTI · LEVEL ${nbtiLevel + 1}  ${answers.size} / ${selectedNbtiQuestions.size}"),
                color = Rose, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(
                progress = { if (selectedNbtiQuestions.isEmpty()) 0f else answers.size.toFloat() / selectedNbtiQuestions.size },
                modifier = Modifier.fillMaxWidth()
            )
            if (nbtiPreparing) Text(appText("이전에 받은 질문을 확인하고 새 문항을 준비하고 있어요."), color = LoveUi.MutedStrong, fontSize = 13.sp)
            if (nbtiQuestionError.isNotBlank()) Text(appText(nbtiQuestionError), color = LoveUi.RoseAccent, fontSize = 12.sp)
            Text(appText("각 관계 검사는 3단계로 구성됩니다. LEVEL 1은 기본 성향, LEVEL 2는 관계 패턴, LEVEL 3은 심층 분석을 살펴봅니다. 단계마다 새 문항을 출제하며 이미 받은 질문은 다시 내지 않습니다."),
                color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 20.sp)
        }
        items(if (Theme2Design.active) minOf(1, selectedNbtiQuestions.size) else selectedNbtiQuestions.size,
            key = if (Theme2Design.active) ({ _: Int -> "theme2_question_${relationshipContext.name}_${nbtiLevel}_${theme2QuestionPage}" }) else null) { slot ->
            val index = if (Theme2Design.active) theme2QuestionPage.coerceIn(0, selectedNbtiQuestions.lastIndex) else slot
            val q = selectedNbtiQuestions[index]
            val selected = answers[q.id] ?: 0
            val questionShownAt = remember(q.id) { SystemClock.elapsedRealtime() }
            SideEffect { if (!responseStartTimes.containsKey(q.id)) responseStartTimes[q.id] = questionShownAt }
            ThemeScopedCard(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    AssessmentQuestionPrompt(
                        number = index + 1,
                        prompt = q.prompt,
                        context = "",
                        section = "${relationshipContext.label} NBTI"
                    )
                    AssessmentAnswerScale(
                        selected = selected,
                        leftLabel = q.leftLabel,
                        rightLabel = q.rightLabel,
                        onSelect = {
                            val previous = answers[q.id]
                            val firstResponse = responseTiming[q.id]
                            if (firstResponse == null) {
                                val startedAt = responseStartTimes[q.id] ?: questionShownAt
                                responseTiming[q.id] = ResponseTimingObservation(
                                    questionId = q.id,
                                    category = q.axis,
                                    elapsedMillis = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0L)
                                )
                            } else if (previous != it) {
                                responseTiming[q.id] = firstResponse.copy(answerChanged = true)
                            }
                            answers[q.id] = it
                            showResult = false
                        }
                    )
                    if (Theme2Design.active) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { theme2QuestionPage = (index - 1).coerceAtLeast(0) },
                                enabled = index > 0, modifier = Modifier.weight(1f)) { Text("이전 문항") }
                            Button(onClick = { theme2QuestionPage = (index + 1).coerceAtMost(selectedNbtiQuestions.lastIndex) },
                                enabled = selected > 0 && index < selectedNbtiQuestions.lastIndex,
                                modifier = Modifier.weight(1f)) { Text("다음 문항") }
                        }
                    }
                }
            }
        }
        item {
            Button(onClick = {
                nbtiCompletedLevel = maxOf(nbtiCompletedLevel, nbtiLevel + 1)
                RelationshipNbtiProgressStore.saveCompletedLevel(
                    context, accessToken, relationshipContext, nbtiCompletedLevel
                )
                nbtiScope.launch {
                    runCatching { CloudProfileApi.updateRelationshipAssessmentLevel(connection, relationshipContext, nbtiCompletedLevel) }
                }
                showResult = true
            },
                enabled = !nbtiPreparing && selectedNbtiQuestions.size == RelationshipNbtiQuestionBank.questionsForLevel(nbtiLevel) && answers.size == selectedNbtiQuestions.size,
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Text(appText("LEVEL ${nbtiLevel + 1} 결과 확인"))
            }
        }
        }
        if (showResult) {
            if (!Theme2Design.active || !theme2PartnerPage) {
            if (Theme2Design.active) item {
                Theme2RelationshipResultMenu(relationshipContext, self.type, answers.size, theme2RelationResultSection) { section ->
                    if (section == "manual") theme2PartnerPage = true else theme2RelationResultSection = section
                }
            }
            if (!Theme2Design.active || theme2RelationResultSection == "evidence") item {
                val responseReport = remember(responseTiming.values.toList()) {
                    ResponsePatternAnalyzer.analyze(responseTiming.values.toList())
                }
                ThemeScopedCard(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F2FC))
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("RESPONSE DNA · 응답 패턴", color = LoveUi.RoseAccent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        Text(
                            responseReport.interpretation,
                            color = LoveUi.MutedStrong,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        if (responseReport.personalMedianMillis != null) {
                            Text("나의 평소 응답 중앙값 · ${responseReport.personalMedianMillis / 1000.0}초", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            responseReport.categories.forEach { insight ->
                                val label = when (insight.tempo) {
                                    ResponseTempoPattern.FASTER_THAN_PERSONAL_BASELINE -> "평소보다 빠른 응답"
                                    ResponseTempoPattern.SLOWER_THAN_PERSONAL_BASELINE -> "평소보다 숙고한 응답"
                                    ResponseTempoPattern.TYPICAL_FOR_PERSON -> "평소와 비슷한 응답"
                                    ResponseTempoPattern.INSUFFICIENT_DATA -> "데이터 부족"
                                }
                                Text("${insight.category} · $label · 답변 변경 ${insight.answerChangeRatePercent}%", color = Ink, fontSize = 12.sp)
                            }
                        } else {
                            Text("응답 시간 표본이 부족해 이번 검사에서는 해석하지 않아요.", color = LoveUi.MutedStrong, fontSize = 12.sp)
                        }
                        Text("이 결과는 보조 참고자료이며 NBTI 성향 점수에는 반영되지 않습니다.", color = LoveUi.MutedStrong, fontSize = 11.sp)
                    }
                }
            }
            if (!Theme2Design.active || theme2RelationResultSection == "deep") item {
                AdaptiveFollowUpPanel(
                    accessToken = accessToken,
                    relationshipContext = relationshipContext,
                    nuanceReport = nuance,
                    responseInsights = ResponsePatternAnalyzer.analyze(responseTiming.values.toList()).categories
                )
            }
            if (!Theme2Design.active || theme2RelationResultSection == "deep") item {
                InnerMindPanel(
                    connection = connection,
                    accessToken = accessToken,
                    relationshipContext = relationshipContext,
                    nbtiProfile = ContextNbtiProfile(relationshipContext, nuance),
                    onAnswersSaved = { innerMindRevision += 1 }
                )
            }
            if (Theme2Design.active && theme2RelationResultSection == "overview") item {
                Theme2Panel {
                    Text("나와 가까운 유형", color = Theme2Design.palette.ink, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    RomanticMbtiEngine.topThreeTypes(self).forEach { match ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(match.type, color = Theme2Design.palette.ink, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            Text("근접도 ${match.similarityPercent}%", color = Theme2Design.palette.primary, fontSize = 12.sp)
                        }
                        LinearProgressIndicator(progress = { match.similarityPercent / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp))
                        Text(appText(match.description), color = Theme2Design.palette.muted, fontSize = 12.sp)
                    }
                    Text("근접도는 성격의 정확도나 확률을 의미하지 않아요.", color = Theme2Design.palette.muted, fontSize = 11.sp)
                    self.axes.forEach { axis ->
                        Text("${axis.axis} · ${axis.preference} · ${axis.rightPercent}%", color = Theme2Design.palette.ink, fontSize = 12.sp)
                        LinearProgressIndicator(progress = { axis.rightPercent / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp))
                    }
                }
            }
            if (!Theme2Design.active || theme2RelationResultSection == "overview") item {
                Text(appText("LEVEL ${nbtiLevel + 1} 분석을 완료했어요."), color = Rose, fontWeight = FontWeight.Bold)
                if (nbtiLevel < 2) {
                    Button(
                        onClick = {
                            nbtiCompletedLevel = maxOf(nbtiCompletedLevel, nbtiLevel + 1)
                            RelationshipNbtiProgressStore.saveCompletedLevel(
                                context, accessToken, relationshipContext, nbtiCompletedLevel
                            )
                            nbtiScope.launch {
                                runCatching { CloudProfileApi.updateRelationshipAssessmentLevel(connection, relationshipContext, nbtiCompletedLevel) }
                            }
                            nbtiLevel += 1
                            if (Theme2Design.active) theme2RelationInQuestion = false
                            showResult = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !nbtiPreparing
                    ) { Text(appText("다음 단계로 이어가기")) }
                } else {
                    Text(appText("3단계 심층 검사를 모두 완료했어요. 관계의 변화에 따라 나중에 다시 살펴볼 수 있습니다."), color = LoveUi.MutedStrong, fontSize = 13.sp)
                }
            }
            if (!Theme2Design.active || theme2RelationResultSection == "overview") item {
                OutlinedButton(
                    onClick = {
                        nbtiPreparing = true
                        nbtiQuestionError = ""
                        nbtiScope.launch {
                            try {
                                val historyKey = "nbti_${relationshipContext.name.lowercase()}"
                                val seen = AssessmentQuestionHistory.loadSeen(context, connection, historyKey)
                                val fresh = RelationshipNbtiQuestionBank.selectFresh(relationshipContext, nbtiLevel, seen)
                                AssessmentQuestionHistory.recordSeen(context, connection, historyKey, fresh.map { it.id })
                                answers.clear()
                                selectedNbtiQuestions = fresh
                                if (Theme2Design.active) { theme2QuestionPage = 0; theme2RelationInQuestion = true }
                                showResult = false
                            } catch (error: Exception) {
                                nbtiQuestionError = error.message ?: "새 질문을 준비하지 못했어요."
                            } finally {
                                nbtiPreparing = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !nbtiPreparing
                ) { Text(appText("새로운 질문으로 다시 검사하기")) }
            }
            if (!Theme2Design.active || theme2RelationResultSection == "overview") item {
                ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(appText("나를 소개하는 관계 성향 카드"), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Text(appText("친구·가족·직장·연인 관계에서 내가 발견한 나의 모습을 공유해 보세요. 이 카드는 내 검사 결과만 담고, 상대방의 정보는 포함하지 않아요."), color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 22.sp)
                        Button(
                            onClick = {
                                nbtiScope.launch {
                                    try {
                                        val code = CloudProfileApi.getMyReferralCode(connection)
                                        shareRelationshipSelfResult(context, relationshipContext, self, contextInsight, code)
                                    } catch (error: Exception) {
                                        nbtiQuestionError = error.message ?: "공유 링크를 준비하지 못했어요."
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(15.dp)
                        ) { Text(appText("✉  내 ${relationshipContext.label} 성향 카드 공유하기")) }
                    }
                }
            }
            if (!Theme2Design.active) item {
                ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(appText("이번 응답에서 가까웠던 유형"), color = Rose, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(self.type, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Ink, letterSpacing = 2.sp)
                        Text(appText("이번 응답에서 상대적으로 편안하다고 선택한 방향을 조합한 자기이해용 추정 유형입니다."), color = LoveUi.MutedStrong, lineHeight = 22.sp, fontSize = 14.sp)
                        Divider(color = LoveUi.SurfaceTint)
                        Text(appText("나와 가까운 MBTI 유형 TOP 3"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Text(appText("네 가지 선호 축의 응답 점수와 각 유형의 조합이 얼마나 가까운지 비교했어요. 확률이나 성격의 정확도를 뜻하지는 않습니다."), color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 20.sp)
                        RomanticMbtiEngine.topThreeTypes(self).forEachIndexed { rank, match ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text((rank + 1).toString() + "위  " + match.type, modifier = Modifier.weight(1f), color = if (rank == 0) Rose else Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    Text(appText("근접도 ") + match.similarityPercent + "%", color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                LinearProgressIndicator(progress = { match.similarityPercent / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = if (rank == 0) Rose else Color(0xFFB99BC8), trackColor = Color(0xFFF5EAF0))
                                Text(appText(match.description), color = LoveUi.MutedStrong, fontSize = 11.sp)
                            }
                        }
                        Divider(color = LoveUi.SurfaceTint)
                        Text(appText("나의 관계 선호 네 가지 축"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        self.axes.forEach { axis ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(appText(axis.axis), modifier = Modifier.weight(1f), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(appText("${axis.preference} · ${axis.rightPercent}%"), color = LoveUi.RoseAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(progress = { axis.rightPercent / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Rose, trackColor = Color(0xFFF5EAF0))
                            }
                        }
                    }
                }
            }
            if (!Theme2Design.active || theme2RelationResultSection == "deep") integratedPersonalityReport?.let { integrated ->
                item {
                    ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F5FC))) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(appText("나의 통합 성향 지도"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Text(appText("CORE DNA를 기본 성향의 기준으로 두고, 완료한 관계별 NBTI에서 반복되거나 달라지는 반응을 살펴봅니다. 서로 다른 검사의 점수를 억지로 합산하지 않습니다."), color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                            Text(appText("CORE DNA 근거 수준 · ${integrated.coreEvidence.label}"), color = Rose, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(appText(integrated.coreEvidence.explanation), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                            if (integrated.coreAnchors.isNotEmpty()) {
                                Text(appText("반복 응답으로 관찰된 핵심 단서"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                integrated.coreAnchors.forEach { anchor ->
                                    Text(appText("• ${anchor.title}: ${anchor.tendency} · 관찰 문항 ${anchor.observedItemCount}개"), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                                }
                            }
                            Divider(color = LoveUi.SurfaceTint)
                            integrated.innerMindIndicator?.let { indicator ->
                                Text(appText("심층분석 보조지표"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(appText(indicator.evidenceLevel), color = Rose, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(appText(indicator.summary), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                                indicator.domains.filter { it.answerCount > 0 }.forEach { domain ->
                                    Text(
                                        appText("${domain.domain.title} · ${domain.evidenceLevel} · 응답 ${domain.answerCount}개"),
                                        color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                                    )
                                    Text(appText(domain.interpretationHint), color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 17.sp)
                                }
                                if (integrated.innerMindCrossReferences.isNotEmpty()) {
                                    Text(appText("심층분석과 관계별 결과의 교차 참고"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    integrated.innerMindCrossReferences.forEach { note ->
                                        Text(appText("• $note"), color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 17.sp)
                                    }
                                }
                                Text(appText(indicator.limitations), color = LoveUi.MutedSoft, fontSize = 10.sp, lineHeight = 16.sp)
                                Divider(color = LoveUi.SurfaceTint)
                            }
                            integrated.behavioralPsychology?.let { behavioral ->
                                Divider(color = LoveUi.SurfaceTint)
                                Text(appText(behavioral.headline), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                Text(appText("CORE DNA 기본 관찰"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(appText(behavioral.coreFoundation), color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 17.sp)
                                Text(appText(behavioral.synthesis), color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                                behavioral.findings.forEach { finding ->
                                    Surface(color = LoveUi.RoseTint, shape = RoundedCornerShape(14.dp)) {
                                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(appText(finding.domainTitle), color = LoveUi.RoseAccent, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                            Text(appText("근거 · ${finding.evidenceSummary}"), color = LoveUi.MutedStrong, fontSize = 10.sp, lineHeight = 16.sp)
                                            Text(appText("CORE DNA와 함께 보기 · ${finding.coreDnaContext}"), color = Ink, fontSize = 11.sp, lineHeight = 17.sp)
                                            Text(appText("행동심리 관점 · ${finding.behavioralLens}"), color = Ink, fontSize = 11.sp, lineHeight = 17.sp)
                                            Text(appText("관계별 비교 · ${finding.relationshipContext}"), color = LoveUi.MutedStrong, fontSize = 10.sp, lineHeight = 16.sp)
                                            Text(appText("다른 가능성 · ${finding.alternativeExplanations}"), color = LoveUi.MutedSoft, fontSize = 10.sp, lineHeight = 16.sp)
                                            Text(appText("실천 제안 · ${finding.practicalExperiment}"), color = LoveUi.RoseAccent, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 17.sp)
                                            Text(appText("근거 수준 · ${finding.confidenceLabel}"), color = Rose, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                            Text(appText("근거의 범위 · ${finding.evidenceBoundary}"), color = LoveUi.MutedSoft, fontSize = 10.sp, lineHeight = 16.sp)
                                            Text(appText("추가 확인 기준 · ${finding.verificationTarget}"), color = LoveUi.MutedStrong, fontSize = 10.sp, lineHeight = 16.sp)
                                            Text(appText("해석 수정 조건 · ${finding.interpretationChangeCondition}"), color = LoveUi.MutedSoft, fontSize = 10.sp, lineHeight = 16.sp)
                                        }
                                    }
                                }
                                Text(appText("분석 근거 점검"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                behavioral.evidenceAudit.forEach { item -> Text(appText("• $item"), color = LoveUi.MutedStrong, fontSize = 10.sp, lineHeight = 16.sp) }
                                Text(appText("다음 검토 기준"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                behavioral.nextReviewCriteria.forEach { item -> Text(appText("• $item"), color = LoveUi.MutedStrong, fontSize = 10.sp, lineHeight = 16.sp) }
                                Text(appText(behavioral.limitations), color = LoveUi.MutedSoft, fontSize = 10.sp, lineHeight = 16.sp)
                            }
                            Text(appText("관계에 따라 달라지는 성향"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(appText("완료한 관계 검사 ${integrated.contextCount}/4개"), color = LoveUi.MutedSoft, fontSize = 11.sp)
                            if (integrated.dynamics.isEmpty()) {
                                Text(appText("서로 다른 관계의 결과가 두 가지 이상 쌓이면 상황에 따른 차이를 비교할 수 있어요. 현재는 숨은 성향을 추측해 단정하지 않습니다."), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                            } else {
                                integrated.dynamics.forEach { finding ->
                                    Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
                                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(appText(finding.title), color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                            Text(appText(finding.interpretation), color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                                            Text(appText(finding.evidenceSummary), color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 17.sp)
                                            Text(appText("근거 수준 · ${finding.confidenceLabel}"), color = Rose, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            finding.observations.forEach { observation ->
                                                Text(appText("${observation.context.label}: ${observation.preferredCode} · 응답 ${observation.answeredCount}개 · 일관성 ${observation.consistencyPercent}%"), color = LoveUi.MutedSoft, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                                Text(appText("심리학적 추론 가설"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                integrated.hypotheses.forEach { hypothesis ->
                                    Text(appText("• $hypothesis"), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                                }
                            }
                            Text(appText(integrated.limitations), color = LoveUi.MutedSoft, fontSize = 10.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
            if (!Theme2Design.active || theme2RelationResultSection == "evidence") item {
                ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Text(appText("답변의 결을 함께 살펴볼게요"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text(appText(nuance.overallExplanation), color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                        nuance.axes.forEach { axis ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(axis.axisLabel, modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Surface(color = Color(0xFFF1ECFF), shape = RoundedCornerShape(50.dp)) {
                                        Text(axis.pattern, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = LoveUi.LavenderAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(axis.explanation, color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 21.sp)
                            }
                        }
                        Divider(color = LoveUi.SurfaceTint)
                        Text(nuance.reflectionPrompt, color = Color(0xFF8E4F69), fontSize = 12.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold)
                        nuance.insightLenses.forEach { lens ->
                            Surface(color = Color(0xFFF8F5FC), shape = RoundedCornerShape(15.dp)) {
                                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(lens.field + " · " + lens.title, color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                    Text(lens.explanation, color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                                    Text(appText("작은 실험"), color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(lens.practicalExperiment, color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                                }
                            }
                        }
                        Text(appText("나에게 연결된 관계 지식"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Text(appText("답변 패턴과 연결되는 심리·대화·행동 지식을 골랐어요."), color = LoveUi.MutedSoft, fontSize = 11.sp)
                        nuance.knowledgeCards.forEach { knowledge ->
                            Surface(color = Color(0xFFFFF8F4), shape = RoundedCornerShape(15.dp)) {
                                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(knowledge.domain, color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    Text(appText(knowledge.title), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    Text(knowledge.explanation, color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 21.sp)
                                    Text(appText("오늘의 적용"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(knowledge.practice, color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
                                    if (knowledge.sourceNotes.isNotEmpty()) {
                                        Text(appText("참고한 이론과 자료"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        knowledge.sourceNotes.forEach { source ->
                                            Text(source, color = Color(0xFF8A808D), fontSize = 10.sp, lineHeight = 15.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (!Theme2Design.active || theme2RelationResultSection == "evidence") item {
                ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(contextInsight.contextTitle + "에 맞춘 관계 해석", color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text(contextInsight.overview, color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                        contextInsight.axisInsights.forEach { insight ->
                            Surface(color = Color(0xFFF8F5FC), shape = RoundedCornerShape(15.dp)) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(appText(insight.axisLabel), modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(appText(insight.pattern), color = LoveUi.LavenderAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(appText(insight.tendency), color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
                                    Text(appText("관계에서 도움이 되는 점"), color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    Text(appText(insight.helpfulSide), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                                    Text(appText("살펴볼 점"), color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    Text(appText(insight.watchPoint), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                                    Text(appText(insight.conversationPrompt), color = Color(0xFF8E4F69), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                        }
                        Text(appText("이번 주 관계 연습"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        contextInsight.weeklyPractice.forEachIndexed { index, practice ->
                            Text((index + 1).toString() + ". " + practice, color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
            if (!Theme2Design.active || theme2RelationResultSection == "professional") item {
                ProfessionalReportOverviewCard(
                    ProfessionalReportPublisher.publishRelationship(contextInsight, nuance),
                    connection
                )
            }
            if (Theme2Design.active && theme2RelationResultSection == "network") item { RelationshipNetworkPanel(connection, selfReport, contextCompatibility, relationshipContext) }
            }
            if (Theme2Design.active && theme2PartnerPage) item {
                Theme2Panel {
                    Text(if (theme2PartnerPage) "동의한 상대와 직접 비교" else "두 사람을 더 알아보기",
                        color = Theme2Design.palette.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { theme2PartnerPage = !theme2PartnerPage }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (theme2PartnerPage) "나의 검사 결과로 돌아가기" else "상대 성향과 직접 비교하기")
                    }
                }
            }
            if (!Theme2Design.active || theme2PartnerPage) {
            item {
                Text(appText("상대방 MBTI"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                OutlinedTextField(value = partnerType, onValueChange = { partnerType = it.uppercase().filter { ch -> ch.isLetter() }.take(4) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(appText("예: ENFP")) })
                Text(appText("상대방의 유형을 알고 있다면 입력하세요. 아래 LOVE DNA 검사는 유형을 모르는 경우에도 진행할 수 있습니다."), color = LoveUi.MutedStrong, fontSize = 14.sp)
            }
            if (validPartner && analysis != null) {
                item {
                    ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(appText("${self.type} × ${partner}"), color = Rose, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Text(appText(analysis.summary), color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                            if (analysis.sharedStrengths.isNotEmpty()) {
                                Text(appText("함께 편안할 수 있는 점"), fontWeight = FontWeight.Bold)
                                analysis.sharedStrengths.forEach { Text(appText("• $it"), color = Ink, lineHeight = 20.sp) }
                            }
                            if (analysis.watchPoints.isNotEmpty()) {
                                Text(appText("미리 이해하면 좋은 차이"), fontWeight = FontWeight.Bold)
                                analysis.watchPoints.forEach { Text(appText("• $it"), color = Ink, lineHeight = 20.sp) }
                            }
                            Text(appText("대화 제안"), fontWeight = FontWeight.Bold)
                            analysis.conversationGuide.forEach { Text(appText("• $it"), color = LoveUi.MutedStrong, lineHeight = 20.sp) }
                        }
                    }
                }
            }
            item {
                Divider(color = Color(0xFFEFE5EB))
                Text(appText("상대방 LOVE DNA 검사"), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(appText("상대방도 같은 깊이의 검사를 진행하면 128개 세부 요소를 더 정밀하게 비교할 수 있습니다. 상대방이 내용을 이해하고 동의한 경우에만 답변을 입력해 주세요."), color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 22.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("LEVEL 1 · 16문항", "LEVEL 2 · 48문항", "LEVEL 3 · 128문항").forEachIndexed { index, label ->
                        FilterChip(selected = partnerDepth == index, onClick = { partnerDepth = index; partnerAnswers.clear() }, label = { Text(label, fontSize = 12.sp) })
                    }
                }
                Text(appText("상대방 진행률  ${partnerAnswers.size} / ${partnerQuestions.size}"), color = Rose, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { partnerAnswers.size.toFloat() / partnerQuestions.size }, modifier = Modifier.fillMaxWidth())
            }
            items(if (Theme2Design.active) minOf(1, partnerQuestions.size) else partnerQuestions.size) { slot ->
                val index = if (Theme2Design.active) theme2PartnerQuestion.coerceIn(0, partnerQuestions.lastIndex) else slot
                val q = partnerQuestions[index]
                val selected = partnerAnswers[q.id] ?: 0
                ThemeScopedCard(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssessmentQuestionPrompt(
                            number = index + 1,
                            prompt = q.prompt,
                            context = q.context,
                            section = "상대방 LOVE DNA"
                        )
                        AssessmentAnswerScale(
                            selected = selected,
                            leftLabel = q.leftChoice,
                            rightLabel = q.rightChoice,
                            onSelect = { partnerAnswers[q.id] = it }
                        )
                        if (Theme2Design.active) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { theme2PartnerQuestion = (index - 1).coerceAtLeast(0) },
                                modifier = Modifier.weight(1f), enabled = index > 0) { Text("이전 문항") }
                            Button(onClick = { theme2PartnerQuestion = (index + 1).coerceAtMost(partnerQuestions.lastIndex) },
                                modifier = Modifier.weight(1f), enabled = selected > 0 && index < partnerQuestions.lastIndex) { Text("다음 문항") }
                        }
                    }
                }
            }
            if (facetComparison != null) {
                item {
                    ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F3FC))) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                appText(if (relationshipContext == RelationshipContext.ROMANTIC) "✧ 별자리로 읽는 두 사람의 관계" else "관계 유형별 성향 비교"),
                                color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp
                            )
                            Text(appText("같은 두 사람도 연인·친구·직장·가족 관계에서는 중요하게 보는 성향이 달라질 수 있어요."), color = LoveUi.Muted, fontSize = 13.sp, lineHeight = 21.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                RelationshipContext.values().forEach { context ->
                                    FilterChip(
                                        selected = relationshipContext == context,
                                        onClick = { relationshipContext = context },
                                        label = { Text(context.label, fontSize = 11.sp) }
                                    )
                                }
                            }
                            contextCompatibility?.let { report ->
                                if (report.strongestAlignment.isEmpty() && report.areasToDiscuss.isEmpty()) {
                                    Text(appText("아직 두 사람이 함께 직접 답한 세부 응답이 충분하지 않아 조율 지수를 산출하지 않았어요."),
                                        color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 20.sp)
                                } else {
                                    Text(appText("${report.alignmentIndex}점"), color = Ink, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        appText("두 사람의 관계 성향 조율 지수 · ${report.context.label}"),
                                        color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp
                                    )
                                    LinearProgressIndicator(progress = { report.alignmentIndex / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Color(0xFF9B82C5))
                                }
                                Text(appText("응답 범위 ${report.observedCoveragePercent}% · ${report.confidenceLabel}"), color = LoveUi.MutedStrong, fontSize = 14.sp)
                                Text(appText(report.summary), color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                                Text(appText("비슷한 경향"), color = Ink, fontWeight = FontWeight.Bold)
                                report.strongestAlignment.forEach { fit ->
                                    Text(appText("• ${fit.title} · ${fit.alignmentPercent}%"), color = Ink, fontSize = 12.sp)
                                }
                                Text(appText("대화로 조율할 부분"), color = Ink, fontWeight = FontWeight.Bold)
                                report.areasToDiscuss.forEach { fit ->
                                    Text(appText("• ${fit.title} · ${fit.alignmentPercent}% — ${fit.conversationPrompt}"), color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                                }
                                Text(report.interpretationNote, color = Color(0xFF8A7885), fontSize = 12.sp, lineHeight = 19.sp)
                            }
                        }
                    }
                }
                item {
                    ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(appText("♡"), color = Rose, fontSize = 22.sp)
                                Spacer(Modifier.width(7.dp))
                                Text(appText("두 사람의 LOVE DNA 비교"), color = Rose, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            }
                            Text(appText("${facetComparison.averageSimilarity}%"), fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                            Text(appText("대화 참고 유사도"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            LinearProgressIndicator(progress = { facetComparison.averageSimilarity / 100f }, modifier = Modifier.fillMaxWidth().height(9.dp), color = Rose, trackColor = Color(0xFFF5EAF0))
                            Text(appText(facetComparison.summary), color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                            Surface(color = Color(0xFFF7F3FC), shape = RoundedCornerShape(14.dp)) {
                                Text(appText("이 수치는 대화를 시작하기 위한 참고값이에요. 낮은 유사도는 갈등을 뜻하지 않으며, 서로 다른 강점을 가질 수도 있습니다."), modifier = Modifier.padding(12.dp), color = Color(0xFF6F627B), fontSize = 13.sp, lineHeight = 21.sp)
                            }
                            Divider(color = LoveUi.SurfaceTint)
                            Text(appText("서로 비슷한 부분"), fontWeight = FontWeight.ExtraBold, color = Ink)
                            facetComparison.strongestHarmony.forEach { item ->
                                Text(appText("• ${item.dimensionTitle} · ${item.facetName}  (${item.similarityPercent}%)"), color = Ink, fontSize = 14.sp)
                            }
                            Text(appText("서로 조율하면 좋은 부분"), fontWeight = FontWeight.ExtraBold, color = Ink)
                            facetComparison.biggestDifferences.forEach { item ->
                                Text(appText("• ${item.dimensionTitle} · ${item.facetName}  (차이 ${100 - item.similarityPercent}%)"), color = Ink, fontSize = 14.sp)
                            }
                            Text(appText("각 세부 요소의 수치는 실제로 측정된 답변을 우선 사용합니다. 선택한 깊이에서 직접 묻지 않은 요소는 상위 영역 점수로 추정하며, 결과에서 추정 여부를 구분합니다."), color = Color(0xFF8A7885), fontSize = 13.sp, lineHeight = 21.sp)
                        }
                    }
                }
                if (coachPlan != null) {
                    item {
                        RelationshipCoachCard(coachPlan)
                    }
                }
                if (professionalReport != null) {
                    item {
                        ProfessionalReportOverviewCard(professionalReport, connection)
                    }
                }
            }
            }
        }
        }
    }
    if (showFriendPicker) {
        ThemeScopedAlertDialog(
            onDismissRequest = { showFriendPicker = false },
            title = { Text("궁합을 볼 친구 선택") },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (compatibilityFriends.isEmpty()) {
                        Text("아직 연결된 친구가 없습니다. 인연 탐색에서 친구 연결을 완료해 주세요.")
                    } else {
                        compatibilityFriends.forEach { friend ->
                            ThemeScopedCard(onClick = {
                                selectedFriendConnectionId = friend.id
                                selectedPairReportKind = ""
                                showFriendPicker = false
                                pairReportMessage = ""
                            }, modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor =
                                    if (selectedFriendConnectionId == friend.id) Color(0xFFFFEAF2) else Color(0xFFF7F3FC)),
                                shape = RoundedCornerShape(15.dp)) {
                                Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("🧑‍🚀", fontSize = 27.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(friend.nickname, color = Ink, fontWeight = FontWeight.Bold)
                                        Text("친구 연결 완료", color = LoveUi.Muted, fontSize = 10.sp)
                                    }
                                    if (selectedFriendConnectionId == friend.id) Text("선택됨", color = Rose, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFriendPicker = false }) { Text("닫기") } }
        )
    }
    if (showPairReportPicker) {
        ThemeScopedAlertDialog(
            onDismissRequest = { showPairReportPicker = false },
            title = { Text("궁합 리포트 선택") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${selectedFriend?.nickname ?: "친구"}와의 궁합을 어떤 깊이로 볼까요?")
                    ThemeScopedCard(onClick = {
                        selectedPairReportKind = "normal"
                        showPairReportPicker = false
                    }, colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F1FA))) {
                        Column(Modifier.fillMaxWidth().padding(13.dp)) {
                            Text("✦ 일반 리포트", color = Ink, fontWeight = FontWeight.Bold)
                            Text("궁합 지수, 공통점, 차이점과 대화 주제를 간결하게 확인합니다.", color = LoveUi.MutedStrong, fontSize = 11.sp)
                        }
                    }
                    ThemeScopedCard(onClick = {
                        selectedPairReportKind = "professional"
                        showPairReportPicker = false
                    }, colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F6))) {
                        Column(Modifier.fillMaxWidth().padding(13.dp)) {
                            Text("✧ 전문 리포트", color = Ink, fontWeight = FontWeight.Bold)
                            Text(
                                if (AppFeatureFlags.reportAdsEnabled)
                                    "응답 근거, 영역별 해석, 조율 전략과 실천 계획까지 확인합니다. 선택하면 광고 시청 후 전문 리포트가 열립니다."
                                else
                                    "응답 근거, 영역별 해석, 조율 전략과 실천 계획까지 광고 없이 확인합니다.",
                                color = LoveUi.MutedStrong, fontSize = 11.sp
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPairReportPicker = false }) { Text("취소") } }
        )
    }
}
}

@Composable
private fun RelationshipCoachCard(plan: RelationshipCoachPlan) {
    ThemeScopedCard(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF1ECFF))) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(appText("🧭 두 사람의 관계 개선 코치"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold)
            Text(appText("이번 대화의 핵심: ${plan.focusTitle}"), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text(appText("먼저 이해할 마음"), fontWeight = FontWeight.Bold)
            Text(plan.sharedUnderstanding, color = Ink, lineHeight = 22.sp)
            Divider(color = Color(0xFFDCD2EF))
            Text(appText("첫 번째 사람에게 도움이 될 표현"), fontWeight = FontWeight.Bold)
            Text(plan.firstRequest, color = Ink, lineHeight = 21.sp)
            Text(appText("두 번째 사람에게 도움이 될 표현"), fontWeight = FontWeight.Bold)
            Text(plan.secondRequest, color = Ink, lineHeight = 21.sp)
            Text(appText("다음 대화에서 이렇게 시작해 보세요"), fontWeight = FontWeight.Bold)
            Text(plan.nextConversation, color = Color(0xFF6F579D), fontWeight = FontWeight.SemiBold, lineHeight = 22.sp)
            Divider(color = Color(0xFFDCD2EF))
            Text(appText("💗 이번 주 관계 실험"), fontWeight = FontWeight.Bold)
            plan.weeklyPractice.forEachIndexed { index, action ->
                Text(appText("${index + 1}. $action"), color = Ink, lineHeight = 21.sp)
            }
            Divider(color = Color(0xFFDCD2EF))
            Text(appText("💌 첫 번째 사람에게 보내는 편지"), fontWeight = FontWeight.Bold)
            Text(plan.firstLetter, color = Ink, lineHeight = 22.sp)
            Text(appText("💌 두 번째 사람에게 보내는 편지"), fontWeight = FontWeight.Bold)
            Text(plan.secondLetter, color = Ink, lineHeight = 22.sp)
            Text(appText("이 코칭은 두 사람의 자기보고 응답을 바탕으로 만든 대화 참고 자료입니다. 심리 진단이나 전문 상담을 대신하지 않으며, 실제 상황과 안전을 우선해 조정해 주세요."), color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun ReportInventoryScreen(
    modifier: Modifier = Modifier,
    connection: SupabaseConnection,
    onOpenCore: () -> Unit,
    onOpenRelationship: (RelationshipContext, Int) -> Unit,
    theme2Section: String? = null
) {
    val context = LocalContext.current
    val titleScope = rememberCoroutineScope()
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var reports by remember { mutableStateOf<List<Triple<String, String, () -> Unit>>>(emptyList()) }
    var recordsLoaded by remember { mutableStateOf(false) }
    var completedStageCount by remember { mutableIntStateOf(0) }
    var playerLevel by remember { mutableIntStateOf(1) }
    var claimedTitles by remember { mutableStateOf<Set<String>>(emptySet()) }
    var attributeGrowthCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var claimedAppearances by remember { mutableStateOf<Set<String>>(emptySet()) }
    var equippedAppearance by remember { mutableStateOf("") }
    var equippedSlots by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var pendingAppearance by remember { mutableStateOf<Triple<Int, String, String>?>(null) }
    var celebrationAppearance by remember { mutableStateOf<String?>(null) }
    var pendingTitle by remember { mutableStateOf<String?>(null) }
    var celebrationTitle by remember { mutableStateOf<String?>(null) }
    val titleCelebration = rememberInfiniteTransition(label = "title_celebration")
    val titleSparkle by titleCelebration.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "title_sparkle"
    )

    LaunchedEffect(connection.accessToken) {
        selectedIndex = -1
        val completedCharacterStages = loadCompletedCharacterStages(context, connection.accessToken)
        completedStageCount = completedCharacterStages.size.coerceIn(0, 15)
        val questProgress = CharacterQuestProgressStore.load(context, connection.accessToken)
        val attributeStageKeys = mapOf(
            "evidence" to listOf("core_1", "core_2", "core_3", "romantic_1", "friendship_1"),
            "pattern" to listOf("romantic_1", "romantic_2", "friendship_1", "friendship_2", "workplace_1", "family_1"),
            "trust" to listOf("romantic_2", "friendship_2", "workplace_2", "family_2"),
            "empathy" to listOf("romantic_1", "friendship_1", "family_1", "family_2", "core_2"),
            "boundaries" to listOf("romantic_3", "friendship_3", "workplace_2", "family_3"),
            "insight" to listOf("core_3", "romantic_3", "friendship_3", "workplace_3", "family_3")
        )
        attributeGrowthCounts = attributeStageKeys.mapValues { (key, stages) ->
            stages.count { it in completedCharacterStages } +
                (questProgress.attributePoints[key] ?: 0)
        }
        val totalCharacterXp = completedStageCount * 100 + questProgress.totalXp
        playerLevel = totalCharacterXp / 300 + 1
        val titleKeys = characterTitleStorageKeys(connection.accessToken)
        val titlePrefs = context.profileDataStore.data.first()
        claimedTitles = titleKeys?.let { titlePrefs[it.first] }.orEmpty()
            .split("|").filter { it.isNotBlank() }.toSet()
        claimedAppearances = titlePrefs[ClaimedAppearanceKey].orEmpty().split("|").filter { it.isNotBlank() }.toSet()
        equippedAppearance = titlePrefs[EquippedAppearanceKey].orEmpty()
        equippedSlots = mapOf(
            "outfit" to titlePrefs[EquippedOutfitKey].orEmpty(),
            "hair" to titlePrefs[EquippedHairKey].orEmpty(),
            "hat" to titlePrefs[EquippedHatKey].orEmpty(),
            "accessory" to titlePrefs[EquippedAccessoryKey].orEmpty(),
            "wings" to titlePrefs[EquippedWingsKey].orEmpty(),
            "aura" to titlePrefs[EquippedAuraKey].orEmpty()
        )
        val found = mutableListOf<Triple<String, String, () -> Unit>>()
        val core = CoreDnaProgressStore.load(context, connection.accessToken)
        if (core != null && core.showReport && core.questionIds.isNotEmpty() &&
            core.questionIds.all { core.answers[it] != null }) {
            found += Triple("CORE DNA · 나의 본질", "나의 기본 성향과 생각·감정·행동을 살펴본 핵심 리포트", onOpenCore)
        }
        RelationshipContext.values().forEach { relationship ->
            for (level in 0..2) {
                val saved = RelationshipNbtiProgressStore.load(context, connection.accessToken, relationship, level)
                    ?: continue
                val expected = RelationshipNbtiQuestionBank.questionsForLevel(level)
                if (saved.showResult && saved.questionIds.size == expected && saved.questionIds.all { saved.answers[it] != null }) {
                    found += Triple("${relationship.label} NBTI · LEVEL ${level + 1}",
                        "${relationship.label} 관계에서 발견한 나의 성향 리포트",
                        { onOpenRelationship(relationship, level) })
                }
            }
        }
        reports = found
        recordsLoaded = true
    }

    val selected = reports.getOrNull(selectedIndex)
    Column(
        modifier.fillMaxSize()
            .then(if (Theme2Design.active && theme2Section != null) Modifier else if (WorldThemeState.isEditorialShell) Modifier.background(SharedPalette.Canvas) else Modifier.background(Brush.verticalGradient(listOf(Color(0xFF211D39), Color(0xFF38304F), Color(0xFFEEE4D7)))))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        if (Theme2Design.active && theme2Section != null) {
            when (theme2Section) {
                "reports" -> Theme2RecordsDetail("나의 리포트", "완료한 검사 결과를 다시 읽어보세요.",
                    R.drawable.theme2_scene_archive,
                    reports.map { Theme2RecordEntry(it.first, it.second, "열어보기", it.third) },
                    "아직 저장된 리포트가 없어요. DNA 검사를 마치면 결과가 여기 보관됩니다.", !recordsLoaded)
                "titles" -> Theme2RecordsDetail("나의 칭호", "실제 검사와 성장에 따른 보상을 확인하세요.",
                    R.drawable.theme2_scene_growth,
                    buildList {
                        CharacterTitleRewards.forEach { (required, title) ->
                            val claimed = title in claimedTitles
                            val available = completedStageCount >= required && !claimed
                            add(Theme2RecordEntry(title, "검사 $completedStageCount / $required 단계",
                                if (claimed) "획득 완료" else if (available) "칭호 획득" else "잠김",
                                if (available) ({ pendingTitle = title }) else null))
                        }
                        CharacterLevelTitleRewards.forEach { (required, title) ->
                            val claimed = title in claimedTitles
                            val available = playerLevel >= required && !claimed
                            add(Theme2RecordEntry(title, "성장 레벨 $playerLevel / $required",
                                if (claimed) "획득 완료" else if (available) "칭호 획득" else "잠김",
                                if (available) ({ pendingTitle = title }) else null))
                        }
                        CharacterAttributeTitleRewards.forEach { (attribute, required, title) ->
                            val growth = attributeGrowthCounts[attribute] ?: 0
                            val claimed = title in claimedTitles
                            val available = growth >= required && !claimed
                            add(Theme2RecordEntry(title, "숙련 성장 $growth / $required",
                                if (claimed) "획득 완료" else if (available) "칭호 획득" else "잠김",
                                if (available) ({ pendingTitle = title }) else null))
                        }
                    }, "아직 표시할 칭호가 없어요.", !recordsLoaded)
                "appearance" -> Theme2RecordsDetail("나의 꾸미기", "획득 가능한 장식을 살펴보세요.",
                    R.drawable.theme2_scene_diary,
                    CharacterAppearanceRewards.map { (required, name, icon) ->
                        val claimed = name in claimedAppearances
                        val available = playerLevel >= required && !claimed
                        Theme2RecordEntry(name, "성장 레벨 $playerLevel / $required",
                            if (claimed) "보유 중" else if (available) "획득 및 장착" else "잠김",
                            if (available) ({ pendingAppearance = Triple(required, name, icon) }) else null)
                    }, "아직 보유한 장식이 없어요.", !recordsLoaded)
            }
        } else {
        ThemeScopedCard(
            shape = RoundedCornerShape(23.dp),
            border = BorderStroke(1.dp, if (WorldThemeState.isEditorialShell) SharedPalette.Border else Color(0xFFB99B70)),
            colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.PrimaryDeep else Color(0xFF302747))
        ) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(58.dp).background(Color(0xFF59486F), RoundedCornerShape(18.dp))
                        .border(1.dp, Color(0xFFD0AE78), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) { Text("🎒", fontSize = 32.sp) }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ADVENTURER'S BAG", color = if (WorldThemeState.isEditorialShell) Color.White.copy(alpha = .76f) else Color(0xFFFFD99C), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                    Text("추억의 기록 보관함", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("검사로 발견한 나의 이야기를 수집하세요", color = Color(0xFFD8CEE5), fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("COLLECTION", color = Color(0xFFCFB98F), fontSize=9.sp, fontWeight = FontWeight.Bold)
                    Text("${reports.size}/15", color = Color(0xFFFFE3B5), fontSize = 17.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✦  소중한 두루마리", color = if (WorldThemeState.isEditorialShell) SharedPalette.Ink else Color(0xFFFFE8C8), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("터치하여 선택", color = if (WorldThemeState.isEditorialShell) SharedPalette.InkMuted else Color(0xFFD8CEE5), fontSize = 10.sp)
        }
        if (reports.isEmpty()) {
            ThemeScopedCard(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.Surface else Color(0xFFF8F0E4))
            ) {
                Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Text("🗝️", fontSize = 42.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("아직 발견한 기록이 없어요", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("검사를 완료하면 빛나는 두루마리가 이 가방에 들어옵니다.", color = LoveUi.MutedStrong,
                        fontSize = 12.sp, lineHeight = 19.sp)
                    Spacer(Modifier.height(18.dp))
                    Text("빈 보관 칸  ·  15", color = Color(0xFF9C8265), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                items((reports.size + 1) / 2) { rowIndex ->
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        for (columnIndex in 0..1) {
                            val index = rowIndex * 2 + columnIndex
                            val item = reports.getOrNull(index)
                            if (item == null) {
                                Box(Modifier.weight(1f).height(146.dp).border(
                                    1.dp, Color(0x667E718C), RoundedCornerShape(16.dp)
                                ).background(Color(0x1FFFFFFF), RoundedCornerShape(16.dp)))
                            } else {
                                val isSelected = selectedIndex == index
                                val frame = if (item.first.startsWith("CORE")) Color(0xFFE4C17E)
                                    else if (item.first.contains("LEVEL 3")) Color(0xFFB9A0E8)
                                    else if (item.first.contains("LEVEL 2")) Color(0xFF9CC9D0)
                                    else Color(0xFFCDA77A)
                                ThemeScopedCard(
                                    modifier = Modifier.weight(1f).height(146.dp).clickable {
                                        selectedIndex = if (isSelected) -1 else index
                                    },
                                    shape = RoundedCornerShape(17.dp),
                                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (WorldThemeState.isEditorialShell) SharedPalette.Accent else frame),
                                    colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) { if (isSelected) SharedPalette.AccentSoft else SharedPalette.Surface } else if (isSelected) Color(0xFFFFEAC5) else Color(0xFFF5E9D7)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 3.dp)
                                ) {
                                    Column(Modifier.fillMaxSize().padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically) {
                                            Text(if (item.first.startsWith("CORE")) "LEGEND" else if (item.first.contains("LEVEL 3")) "EPIC" else "RARE",
                                                color = Color(0xFF765A3D), fontSize=9.sp, fontWeight = FontWeight.Black)
                                            Text(if (isSelected) "✦" else "◇", color = Color(0xFF9C744B), fontSize = 13.sp)
                                        }
                                        Box(
                                            Modifier.width(54.dp).height(61.dp)
                                                .background(Brush.verticalGradient(listOf(Color(0xFFE5C58D), Color(0xFFAA794F))),
                                                    RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp, topEnd = 13.dp, bottomEnd = 13.dp))
                                                .border(1.dp, Color(0xFF805837), RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp, topEnd = 13.dp, bottomEnd = 13.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                Text("✧", color = Color(0xFFFFF0C8), fontSize = 18.sp)
                                                Text("📜", fontSize = 23.sp)
                                                Text("✧", color = Color(0xFFFFF0C8), fontSize = 12.sp)
                                            }
                                        }
                                        Text(item.first, color = if (WorldThemeState.isEditorialShell) SharedPalette.Ink else Color(0xFF45364A), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
                                            maxLines = 2, lineHeight = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (selected != null) {
                ThemeScopedCard(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color(0xFFD9B77E)),
                    colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.Surface else Color(0xFFFFF5E6))
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("선택한 기록", color = Color(0xFF987248), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(selected.first, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            Text(selected.second, color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                        Button(onClick = selected.third, shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF51436D))) {
                            Text("펼치기", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        ThemeScopedCard(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFD6B77F)),
            colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.PrimaryDeep else Color(0xFF453954))
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏅  칭호 보상", color = Color(0xFFFFE5B2), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${claimedTitles.intersect(CharacterTitleRewards.map { it.second }.toSet()).size}/${CharacterTitleRewards.size} 수집", color = Color(0xFFD8C9E7), fontSize = 10.sp)
                }
                Text("검사 단계를 달성하면 봉인된 칭호가 나타납니다. 눌러서 획득하세요.", color = Color(0xFFE5D9EA), fontSize = 10.sp)
                CharacterTitleRewards.forEach { (requiredStages, title) ->
                    val isClaimed = title in claimedTitles
                    val isUnlocked = completedStageCount >= requiredStages
                    if (isUnlocked && !isClaimed) {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFEACB)).clickable { pendingTitle = title }.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📜", fontSize = 23.sp)
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(title, color = Color(0xFF49374A), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                Text("검사 ${requiredStages}단계 달성 · 터치하여 획득", color = Color(0xFF8B6A4A), fontSize = 9.sp)
                            }
                            Text("획득 ›", color = Color(0xFF735039), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    } else {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isClaimed) "🏅" else "🔒", fontSize = 17.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(title, color = if (isClaimed) Color(0xFFFFE5B2) else Color(0xFFB9AEC5),
                                modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(if (isClaimed) "도감 등록" else "${requiredStages}단계 필요",
                                color = Color(0xFFCFC2D7), fontSize = 9.sp)
                        }
                    }
                }
            }
        }
        ThemeScopedCard(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFD6B77F)),
            colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.PrimaryDeep else Color(0xFF302747))
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✦  무한 성장 칭호", color = Color(0xFFFFE5B2), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("Lv.$playerLevel", color = Color(0xFFFFD99C), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text("캐릭터 레벨이 오르면 새로운 칭호가 해금됩니다. 획득한 칭호는 프로필의 칭호 도감에서 장착할 수 있어요.", color = Color(0xFFE5D9EA), fontSize = 10.sp)
                CharacterLevelTitleRewards.forEach { (requiredLevel, title) ->
                    val isClaimed = title in claimedTitles
                    val isUnlocked = playerLevel >= requiredLevel
                    Row(
                        Modifier.fillMaxWidth()
                            .then(if (isUnlocked && !isClaimed) Modifier.clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFEACB)).clickable { pendingTitle = title }.padding(10.dp)
                            else Modifier.padding(horizontal = 5.dp, vertical = 5.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isClaimed) "🏅" else if (isUnlocked) "📜" else "🔒", fontSize = 19.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(title, color = if (isClaimed) Color(0xFFFFE5B2) else if (isUnlocked) Color(0xFF49374A) else Color(0xFFB9AEC5),
                            modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(if (isClaimed) "도감 등록" else if (isUnlocked) "획득 ›" else "Lv.$requiredLevel",
                            color = if (isUnlocked && !isClaimed) Color(0xFF735039) else Color(0xFFCFC2D7), fontSize = 9.sp)
                    }
                }
            }
        }
        ThemeScopedCard(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFB9D9B2)),
            colors = CardDefaults.cardColors(containerColor = if (WorldThemeState.isEditorialShell) SharedPalette.Primary else Color(0xFF35443F))
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✦  능력치 숙련 칭호", color = Color(0xFFDDF0C9), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${claimedTitles.intersect(CharacterAttributeTitleRewards.map { it.third }.toSet()).size}/${CharacterAttributeTitleRewards.size} 수집",
                        color = Color(0xFFD8E6D2), fontSize = 10.sp)
                }
                Text("각 능력치의 성장 기록이 이정표에 도달하면 특별 칭호가 해금됩니다.",
                    color = Color(0xFFE0E9DD), fontSize = 10.sp)
                CharacterAttributeTitleRewards.forEach { (attributeKey, requiredGrowth, title) ->
                    val isClaimed = title in claimedTitles
                    val growth = attributeGrowthCounts[attributeKey] ?: 0
                    val isUnlocked = growth >= requiredGrowth
                    Row(
                        Modifier.fillMaxWidth()
                            .then(if (isUnlocked && !isClaimed) Modifier.clip(RoundedCornerShape(11.dp))
                                .background(Color(0xFFE8F0D9)).clickable { pendingTitle = title }.padding(9.dp)
                            else Modifier.padding(horizontal = 5.dp, vertical = 4.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isClaimed) "🏅" else if (isUnlocked) "📜" else "🔒", fontSize = 17.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(title, color = if (isUnlocked && !isClaimed) Color(0xFF40503D) else Color(0xFFE1E9DC),
                            modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(if (isClaimed) "도감 등록" else if (isUnlocked) "획득 ›" else "성장 $growth/$requiredGrowth",
                            color = if (isUnlocked && !isClaimed) Color(0xFF526B45) else Color(0xFFBCCDB8), fontSize = 9.sp)
                    }
                }
            }
        }
        ThemeScopedCard(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFD6B77F)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF302747))
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✧  캐릭터 꾸미기 보상", color = Color(0xFFFFE5B2), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${claimedAppearances.size}/${CharacterAppearanceRewards.size} 수집", color = Color(0xFFD8C9E7), fontSize = 10.sp)
                }
                Text("레벨 달성으로 장식 아이템을 해금하고 획득하세요. 획득한 장식은 캐릭터 프로필에 표시됩니다.", color = Color(0xFFE5D9EA), fontSize = 10.sp)
                CharacterAppearanceRewards.forEach { (requiredLevel, itemName, icon) ->
                    val isClaimed = itemName in claimedAppearances
                    val isUnlocked = playerLevel >= requiredLevel
                    Row(
                        Modifier.fillMaxWidth()
                            .then(if (isUnlocked && !isClaimed) Modifier.clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFEACB)).clickable { pendingAppearance = Triple(requiredLevel, itemName, icon) }.padding(10.dp)
                            else Modifier.padding(horizontal = 5.dp, vertical = 5.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isClaimed) "✓" else if (isUnlocked) icon else "🔒", fontSize = 19.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(itemName, color = if (isClaimed) Color(0xFFFFE5B2) else if (isUnlocked) Color(0xFF49374A) else Color(0xFFB9AEC5),
                            modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(if (isClaimed) "보관 중" else if (isUnlocked) "획득 ›" else "Lv.$requiredLevel",
                            color = if (isUnlocked && !isClaimed) Color(0xFF735039) else Color(0xFFCFC2D7), fontSize = 9.sp)
                    }
                }
            }
        }
        }
        if (pendingAppearance != null) {
            ThemeScopedAlertDialog(
                onDismissRequest = { pendingAppearance = null },
                containerColor = Color(0xFFFFF3DF),
                title = { Text("장식 아이템 획득", color = Ink, fontWeight = FontWeight.ExtraBold) },
                text = { Text("${pendingAppearance?.third}  ${pendingAppearance?.second}을(를) 획득해 캐릭터 프로필에 장착합니다.", color = Ink) },
                confirmButton = {
                    TextButton(onClick = {
                        val reward = pendingAppearance ?: return@TextButton
                        val updated = claimedAppearances + reward.second
                        val slot = appearanceSlot(reward.second)
                        titleScope.launch {
                            runCatching {
                                context.profileDataStore.edit { prefs ->
                                    prefs[ClaimedAppearanceKey] = updated.joinToString("|")
                                    prefs[appearanceSlotKey(slot)] = reward.second
                                    if (slot == "accessory") prefs[EquippedAppearanceKey] = reward.second
                                }
                            }.onSuccess {
                                claimedAppearances = updated
                                equippedSlots = equippedSlots + (slot to reward.second)
                                if (slot == "accessory") equippedAppearance = reward.second
                                celebrationAppearance = reward.second
                            }
                        }
                        pendingAppearance = null
                    }) { Text("획득 및 장착", color = Color(0xFF76523A), fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { pendingAppearance = null }) { Text("나중에") } }
            )
        }
        if (celebrationAppearance != null) {
            ThemeScopedAlertDialog(
                onDismissRequest = { celebrationAppearance = null },
                containerColor = Color(0xFF302747),
                title = { Text("✦  새로운 장식 장착 완료  ✦", color = Color(0xFFFFE5B2), fontWeight = FontWeight.Black) },
                text = { Text("${celebrationAppearance} 아이템이 캐릭터 프로필에 장착되었습니다.", color = Color.White) },
                confirmButton = { TextButton(onClick = { celebrationAppearance = null }) { Text("확인", color = Color(0xFFFFE5B2)) } }
            )
        }
        if (!Theme2Design.active || theme2Section == null) Text("리포트와 칭호·장식은 현재 기기에 저장됩니다.", color = Color(0xFFE0D6E7), fontSize = 9.sp)
        if (pendingTitle != null) {
            ThemeScopedAlertDialog(
                onDismissRequest = { pendingTitle = null },
                containerColor = Color(0xFFFFF3DF),
                title = { Text("칭호를 획득할까요?", color = Ink, fontWeight = FontWeight.ExtraBold) },
                text = { Text("✨  ${pendingTitle} 칭호를 획득합니다. 획득 후 칭호 도감에 보관됩니다.", color = Ink) },
                confirmButton = {
                    TextButton(onClick = {
                        val title = pendingTitle ?: return@TextButton
                        val titleKey = characterTitleStorageKeys(connection.accessToken)?.first
                        if (titleKey != null) {
                            val updated = claimedTitles + title
                            titleScope.launch {
                                runCatching {
                                    context.profileDataStore.edit { prefs ->
                                        prefs[titleKey] = updated.joinToString("|")
                                    }
                                }.onSuccess {
                                    claimedTitles = updated
                                    celebrationTitle = title
                                }
                            }
                        }
                        pendingTitle = null
                    }) { Text("칭호 획득", color = Color(0xFF76523A), fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { pendingTitle = null }) { Text("나중에") } }
            )
        }
        if (celebrationTitle != null) {
            ThemeScopedAlertDialog(
                onDismissRequest = { celebrationTitle = null },
                containerColor = Color(0xFF302747),
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("✦  칭호 획득 성공  ✦", color = Color(0xFFFFE5B2), fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(8.dp))
                        Text("🏅", fontSize = (42f + titleSparkle * 12f).sp)
                    }
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(celebrationTitle.orEmpty(), color = Color(0xFFFFE6A8), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("새로운 모험의 기록이 칭호 도감에 등록되었어요.", color = Color(0xFFE5D9EA), fontSize = 12.sp)
                        Text("프로필에서 이 칭호를 장착할 수 있습니다.", color = Color(0xFFD4C6DF), fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { celebrationTitle = null }) {
                        Text("멋져요!", color = Color(0xFFFFE5B2), fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun PersonalProfileScreen(modifier: Modifier, selfReport: LoveDnaReport?, partnerReport: LoveDnaReport?, connection: SupabaseConnection, seekingRomantic: Boolean, onSeekingRomanticChange: (Boolean) -> Unit, onAccountDeleted: () -> Unit, onTheme2Aux: ((Int) -> Unit)? = null) {
    val theme1 = WorldThemeState.isEditorialShell
    var minimumMatch by rememberSaveable { mutableIntStateOf(80) }
    var receiveMessages by rememberSaveable { mutableStateOf(true) }
    var safetySettingsLoaded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val titleScope = rememberCoroutineScope()
    var characterName by rememberSaveable { mutableStateOf("나의 모험가") }
    var characterAvatar by rememberSaveable { mutableStateOf("female") }
    var characterAvatarStyle by rememberSaveable { mutableIntStateOf(0) }
    var characterPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var claimedCharacterTitles by remember { mutableStateOf<Set<String>>(emptySet()) }
    var equippedCharacterTitle by remember { mutableStateOf("") }
    var equippedAppearance by remember { mutableStateOf("") }
    var equippedSlots by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var claimedAppearances by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showTitlePicker by remember { mutableStateOf(false) }
    var showAppearancePicker by remember { mutableStateOf(false) }
    val totalCharacterTitleCount = (CharacterTitleRewards + CharacterLevelTitleRewards + CharacterAttributeTitleRewards.map { it.second to it.third }).map { it.second }.distinct().size
    var selfKnowledgeLevels by remember(connection.accessToken) { mutableStateOf(SelfKnowledgeLevels()) }
    var theme2KnowledgeConfirmed by remember(connection.accessToken) { mutableStateOf(false) }
    var theme2ProfilePage by rememberSaveable { mutableStateOf("summary") }
    Theme2InterceptBack(Theme2Design.active && theme2ProfilePage != "summary") { theme2ProfilePage = "summary" }
    LaunchedEffect(connection.accessToken) {
        val result = runCatching { CloudProfileApi.getMySelfKnowledgeLevels(connection) }
        selfKnowledgeLevels = result.getOrDefault(SelfKnowledgeLevels())
        theme2KnowledgeConfirmed = result.isSuccess
    }
    LaunchedEffect(connection.accessToken) {
        val saved = context.profileDataStore.data.first()
        val titleKeys = characterTitleStorageKeys(connection.accessToken)
        claimedCharacterTitles = titleKeys?.let { saved[it.first] }.orEmpty()
            .split("|").filter { it.isNotBlank() }.toSet()
        equippedCharacterTitle = titleKeys?.let { saved[it.second] }.orEmpty()
        claimedAppearances = saved[ClaimedAppearanceKey].orEmpty()
            .split("|").filter { it.isNotBlank() }.toSet()
        equippedAppearance = saved[EquippedAppearanceKey].orEmpty()
        equippedSlots = mapOf(
            "outfit" to saved[EquippedOutfitKey].orEmpty(),
            "hair" to saved[EquippedHairKey].orEmpty(),
            "hat" to saved[EquippedHatKey].orEmpty(),
            "accessory" to saved[EquippedAccessoryKey].orEmpty(),
            "wings" to saved[EquippedWingsKey].orEmpty(),
            "aura" to saved[EquippedAuraKey].orEmpty()
        )
    }
    LaunchedEffect(Unit) {
        val profile = context.profileDataStore.data.first()
        characterName = profile[ProfileNameKey].orEmpty().ifBlank { "나의 모험가" }
        characterAvatar = profile[ProfileAvatarGenderKey] ?: "female"
        characterAvatarStyle = profile[ProfileAvatarStyleKey]?.toIntOrNull() ?: 0
        characterPhotoUri = profile[ProfilePhotoUriKey]
    }
    LaunchedEffect(connection.accessToken, Theme2Design.active) {
        if (Theme2Design.active) context.profileDataStore.data.collect { profile ->
            characterName = profile[ProfileNameKey].orEmpty().ifBlank { "나의 프로필" }
            characterAvatar = profile[ProfileAvatarGenderKey] ?: "female"
            characterAvatarStyle = profile[ProfileAvatarStyleKey]?.toIntOrNull() ?: 0
            characterPhotoUri = profile[ProfilePhotoUriKey]
        }
    }
    LaunchedEffect(Unit) {
        val saved = context.profileDataStore.data.first()
        minimumMatch = saved[MinimumMatchKey]?.toIntOrNull()?.coerceIn(60, 100) ?: 80
        receiveMessages = saved[ReceiveMessagesKey] != "false"
        safetySettingsLoaded = true
    }
    LaunchedEffect(safetySettingsLoaded, minimumMatch, receiveMessages) {
        if (safetySettingsLoaded) {
            context.profileDataStore.edit { saved ->
                saved[MinimumMatchKey] = minimumMatch.toString()
                saved[ReceiveMessagesKey] = receiveMessages.toString()
            }
        }
    }
    val coach = if (selfReport != null && partnerReport != null) RelationshipCoachEngine.create(selfReport, partnerReport) else null
    val completed = selfReport?.answeredCount ?: 0
    var completedAssessmentStages by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(connection.accessToken, selfReport?.answeredCount, selfReport?.totalCount) {
        completedAssessmentStages = completedCharacterAssessmentStages(context, connection.accessToken, selfReport)
    }
    val completedStageCount = completedAssessmentStages.size.coerceIn(0, 15)
    var characterQuestProgress by remember(connection.accessToken) {
        mutableStateOf(CharacterQuestProgressStore.load(context, connection.accessToken))
    }
    LaunchedEffect(connection.accessToken, completedAssessmentStages) {
        characterQuestProgress = CharacterQuestProgressStore.load(context, connection.accessToken)
    }
    val totalCharacterXp = characterTotalXp(completedStageCount, characterQuestProgress.totalXp)
    Box(modifier.fillMaxSize()) {
        ThemeAwareBackdrop(Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(if (theme1) Color.Transparent else Color(0xC9232038)))
    val profileListState = if (Theme2Design.active) key(theme2ProfilePage) { androidx.compose.foundation.lazy.rememberLazyListState() }
        else androidx.compose.foundation.lazy.rememberLazyListState()
    LazyColumn(Modifier.fillMaxSize(), state = profileListState, contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (Theme2Design.active && theme2ProfilePage == "summary") item {
            Theme2ProfileHeader(characterName, equippedCharacterTitle, if (theme2KnowledgeConfirmed) selfKnowledgeLevels.total else null, completed) {
                SharedCharacterAvatar(
                    avatarGender = characterAvatar, avatarStyle = characterAvatarStyle, photoUri = characterPhotoUri,
                    equippedAppearance = equippedAppearance,
                    outfit = equippedSlots["outfit"].orEmpty(), hairstyle = equippedSlots["hair"].orEmpty(),
                    hat = equippedSlots["hat"].orEmpty(), accessory = equippedSlots["accessory"].orEmpty(),
                    wings = equippedSlots["wings"].orEmpty(), aura = equippedSlots["aura"].orEmpty(), modifier = Modifier.fillMaxSize()
                )
            }
        } else if (!Theme2Design.active) {
            item { LoveScreenHeading("MY CHARACTER", "나의 캐릭터", "나의 성향과 성장 기록을 게임 캐릭터처럼 한눈에 확인해 보세요.") }
            item { CharacterProfileOverviewCard(characterName, characterAvatar, characterAvatarStyle, characterPhotoUri, completed, selfReport, completedAssessmentStages, equippedCharacterTitle, equippedAppearance, equippedSlots, totalCharacterXp) }
        }
        if ((!Theme2Design.active || theme2ProfilePage == "summary") && (!Theme2Design.active || theme2KnowledgeConfirmed)) item {
            val domains = listOf(
                "CORE DNA" to selfKnowledgeLevels.core,
                "LOVE DNA" to selfKnowledgeLevels.romantic,
                "FRIEND DNA" to selfKnowledgeLevels.friend,
                "WORK DNA" to selfKnowledgeLevels.work,
                "FAMILY DNA" to selfKnowledgeLevels.family,
                "심층분석" to selfKnowledgeLevels.innerMind
            )
            ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (theme1) SharedPalette.Surface else Color(0xFF302747)), border = BorderStroke(1.dp, if (theme1) SharedPalette.Border else Color(0xFFB99B70))) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!Theme2Design.active) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("나를 아는 레벨", color = if (theme1) SharedPalette.Primary else Color(0xFFFFD99C), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Text("6개 DNA 영역 · 각 3단계", color = if (theme1) SharedPalette.InkMuted else Color(0xFFD8CFE5), fontSize = 10.sp)
                        }
                        Text("${selfKnowledgeLevels.total}/18", color = if (theme1) SharedPalette.Primary else Color(0xFFFFE7B2), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    LinearProgressIndicator(progress = { selfKnowledgeLevels.total / 18f }, modifier = Modifier.fillMaxWidth(), color = if (theme1) SharedPalette.Primary else Color(0xFFFFD28D), trackColor = if (theme1) SharedPalette.SurfaceMuted else Color(0xFF574B68))
                    } else Text("영역별 검사 진행도", color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    domains.forEach { (label, level) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = if (theme1) SharedPalette.Ink else Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            repeat(3) { index ->
                                Box(Modifier.padding(start = 4.dp).size(width = 23.dp, height = 7.dp).background(if (index < level) SharedPalette.Primary else if (theme1) SharedPalette.SurfaceMuted else Color(0xFF5A5068), RoundedCornerShape(8.dp)))
                            }
                            Text(" ${level}/3", color = if (theme1) SharedPalette.InkMuted else Color(0xFFD8CFE5), fontSize = 10.sp)
                        }
                    }
                    Text("각 단계의 검사를 완료하면 레벨이 누적돼요.", color = if (theme1) SharedPalette.InkMuted else Color(0xFFD8CFE5), fontSize = 10.sp)
                }
            }
        }
        if (Theme2Design.active && theme2ProfilePage == "summary" && onTheme2Aux != null) item { Theme2ProfileQuickLinks(onTheme2Aux) }
        if (Theme2Design.active) item { Theme2ProfileSections(theme2ProfilePage) { theme2ProfilePage = it } }
        if (!Theme2Design.active || theme2ProfilePage == "appearance") item {
            ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (theme1) SharedPalette.Surface else Color(0xFF302747)),
                border = BorderStroke(1.dp, if (theme1) SharedPalette.Border else Color(0xFFB99B70))) {
                Row(Modifier.fillMaxWidth().clickable { showTitlePicker = true }.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("🏅", fontSize = 27.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("나의 칭호", color = if (theme1) SharedPalette.Primary else Color(0xFFFFD99C), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(equippedCharacterTitle.ifBlank { "장착한 칭호가 없습니다" }, color = if (theme1) SharedPalette.Ink else Color.White,
                            fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Text("칭호 도감 ${claimedCharacterTitles.size.coerceAtMost(totalCharacterTitleCount)}/$totalCharacterTitleCount · 눌러서 변경", color = if (theme1) SharedPalette.InkMuted else Color(0xFFD8CEE5), fontSize = 10.sp)
                    }
                    Text("변경 ›", color = if (theme1) SharedPalette.Primary else Color(0xFFFFD99C), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
        if (!Theme2Design.active || theme2ProfilePage == "appearance") item {
            val appearance = CharacterAppearanceRewards.firstOrNull { it.second == equippedAppearance }
            ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (theme1) SharedPalette.Surface else Color(0xFF302747)),
                border = BorderStroke(1.dp, if (theme1) SharedPalette.Border else Color(0xFFB99B70))) {
                Row(Modifier.fillMaxWidth().clickable { showAppearancePicker = true }.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(appearance?.third ?: "✨", fontSize = 29.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (Theme2Design.active) "나의 꾸미기" else "나의 캐릭터 장비", color = if (theme1) SharedPalette.Primary else Color(0xFFFFD99C), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(appearance?.second ?: "장착한 외형 장식이 없습니다", color = if (theme1) SharedPalette.Ink else Color.White,
                            fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Text("수집한 외형 ${claimedAppearances.size}개 · 눌러서 옷장 열기", color = if (theme1) SharedPalette.InkMuted else Color(0xFFD8CEE5), fontSize = 10.sp)
                    }
                    Text("옷장 ›", color = if (theme1) SharedPalette.Primary else Color(0xFFFFD99C), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
        if (showAppearancePicker) {
            item {
                ThemeScopedAlertDialog(
                    onDismissRequest = { showAppearancePicker = false },
                    containerColor = if (theme1) SharedPalette.Surface else Color(0xFFFFF3DF),
                    title = { Text("✨ 캐릭터 옷장", color = Ink, fontWeight = FontWeight.ExtraBold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("획득한 장식을 다시 선택해 캐릭터 외형을 바꿀 수 있어요.", color = LoveUi.MutedStrong, fontSize = 12.sp)
                            TextButton(onClick = {
                                equippedAppearance = ""
                                showAppearancePicker = false
                                titleScope.launch {
                                    context.profileDataStore.edit { it[EquippedAppearanceKey] = "" }
                                }
                            }) { Text("장식 장착 해제") }
                            AppearanceSlotLabels.forEach { (slot, label) ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(label, color = if (theme1) SharedPalette.InkMuted else Color(0xFF8A617B), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f))
                                    TextButton(
                                        onClick = {
                                            equippedSlots = equippedSlots + (slot to "")
                                            if (slot == "accessory") equippedAppearance = ""
                                            showAppearancePicker = false
                                            titleScope.launch {
                                                context.profileDataStore.edit { prefs ->
                                                    prefs[appearanceSlotKey(slot)] = ""
                                                    if (slot == "accessory") prefs[EquippedAppearanceKey] = ""
                                                }
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) { Text("해제", fontSize = 10.sp, color = if (theme1) SharedPalette.Primary else Color(0xFF9A6471)) }
                                }
                                CharacterAppearanceRewards.filter { claimedAppearances.contains(it.second) && appearanceSlot(it.second) == slot }
                                    .forEach { (_, name, emoji) ->
                                        TextButton(onClick = {
                                            equippedSlots = equippedSlots + (slot to name)
                                            if (slot == "accessory") equippedAppearance = name
                                            showAppearancePicker = false
                                            titleScope.launch {
                                                context.profileDataStore.edit { prefs ->
                                                    prefs[appearanceSlotKey(slot)] = name
                                                    if (slot == "accessory") prefs[EquippedAppearanceKey] = name
                                                }
                                            }
                                        }) {
                                            Text("$emoji  $name" + if (equippedSlots[slot] == name || (slot == "accessory" && equippedAppearance == name)) "  ✓ 장착 중" else "  장착")
                                        }
                                    }
                            }
                            if (claimedAppearances.isEmpty()) {
                                Text("아직 수집한 장식이 없습니다. 가방에서 레벨 보상을 획득해 보세요.",
                                    color = LoveUi.MutedStrong, fontSize = 11.sp)
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { showAppearancePicker = false }) { Text("닫기") } }
                )
            }
        }
        if (showTitlePicker) {
            item {
                ThemeScopedAlertDialog(
                    onDismissRequest = { showTitlePicker = false },
                    containerColor = if (theme1) SharedPalette.Surface else Color(0xFFFFF3DF),
                    title = { Text("칭호 도감", color = Ink, fontWeight = FontWeight.ExtraBold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("프로필에 표시할 칭호를 선택하세요.", color = LoveUi.MutedStrong, fontSize = 12.sp)
                            TextButton(onClick = {
                                equippedCharacterTitle = ""
                                showTitlePicker = false
                                titleScope.launch {
                                    characterTitleStorageKeys(connection.accessToken)?.second?.let { key ->
                                        context.profileDataStore.edit { it[key] = "" }
                                    }
                                }
                            }) { Text("칭호 장착 해제") }
                            claimedCharacterTitles.sortedBy { title -> (CharacterTitleRewards + CharacterLevelTitleRewards + CharacterAttributeTitleRewards.map { it.second to it.third }).indexOfFirst { it.second == title }.let { if (it < 0) Int.MAX_VALUE else it } }
                                .forEach { title ->
                                    TextButton(onClick = {
                                        equippedCharacterTitle = title
                                        showTitlePicker = false
                                        titleScope.launch {
                                            characterTitleStorageKeys(connection.accessToken)?.second?.let { key ->
                                                context.profileDataStore.edit { it[key] = title }
                                            }
                                        }
                                    }) { Text("🏅  $title  장착") }
                                }
                            if (claimedCharacterTitles.isEmpty()) Text("아직 획득한 칭호가 없습니다. 가방에서 칭호를 획득해 보세요.", color = LoveUi.MutedStrong, fontSize = 11.sp)
                        }
                    },
                    confirmButton = { TextButton(onClick = { showTitlePicker = false }) { Text("닫기") } }
                )
            }
        }
        if (Theme2Design.active && theme2ProfilePage == "appearance" && onTheme2Aux != null) item {
            Theme2Panel {
                Theme2GoldButton("획득 가능한 칭호", { onTheme2Aux(Theme2Routes.TITLES) }, Modifier.fillMaxWidth())
                OutlinedButton(onClick = { onTheme2Aux(Theme2Routes.APPEARANCE) }, modifier = Modifier.fillMaxWidth()) { Text("나의 꾸미기 보상") }
            }
        }
        if (!Theme2Design.active || theme2ProfilePage == "growth") item {
            ThemeScopedCard(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = if (theme1) SharedPalette.AccentSoft else Lavender), border = if (theme1) BorderStroke(1.dp, SharedPalette.Border) else null) {
                Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(appText(if (Theme2Design.active) "성장 보상 진행도" else "나의 성장 여정"), color = if (theme1) SharedPalette.Primary else LoveUi.LavenderAccent, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(appText("$completedStageCount / 15단계"), fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, color = if (theme1) SharedPalette.Ink else Ink)
                        Spacer(Modifier.weight(1f))
                        Text(appText(if (completedStageCount == 15) (if (Theme2Design.active) "모든 단계 완료" else "모든 탐험 완료") else "다음 칭호까지 ${nextCharacterTitleRemaining(completedStageCount)}단계"), color = if (theme1) SharedPalette.Primary else LoveUi.LavenderAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(appText("CORE DNA와 연인·친구·직장·가족 NBTI의 각 3단계를 완료할 때마다 성장 기록이 쌓여요."), color = if (theme1) SharedPalette.InkMuted else LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                    LinearProgressIndicator(progress = { completedStageCount / 15f }, modifier = Modifier.fillMaxWidth(), color = if (theme1) SharedPalette.Primary else MaterialTheme.colorScheme.primary, trackColor = if (theme1) SharedPalette.SurfaceMuted else MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }
        if (!Theme2Design.active || theme2ProfilePage == "growth") item { CharacterGrowthStatsPanel(completedAssessmentStages, context, connection.accessToken) }
        if (!Theme2Design.active && AppFeatureFlags.pointsAdsEnabled) item { PointWalletCard(connection) }
        if (!Theme2Design.active || theme2ProfilePage == "analysis") item {
            ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (theme1) SharedPalette.Surface else Color.White), border = if (theme1) BorderStroke(1.dp, SharedPalette.Border) else null) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("나의 LOVE DNA"), color = if (theme1) SharedPalette.Ink else Color.Unspecified, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (selfReport == null) Text(appText("아직 나의 성향검사 결과가 없어요. 검사를 완료하면 이곳에서 나의 성향과 성장 레벨을 확인할 수 있습니다."), color = LoveUi.MutedSoft, lineHeight = 21.sp)
                    else {
                        Text(appText("$completed / ${selfReport.totalCount}문항 완료 · ${selfReport.completionPercent}%"), color = Rose, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(progress = { selfReport.completionPercent / 100f }, modifier = Modifier.fillMaxWidth())
                        selfReport.dimensions.sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }.take(3).forEach { Text(appText("• ${it.dimension.title}: ${it.tendency}"), color = Ink, fontSize = 13.sp); Text(it.possibleNeed, color = LoveUi.MutedStrong, fontSize = 13.sp) }
                    }
                }
            }
        }
        if (!Theme2Design.active || theme2ProfilePage == "analysis") item {
            Text(appText("나의 관계 개선 코칭"), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            if (coach == null) ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (theme1) SharedPalette.Surface else Color.White), border = if (theme1) BorderStroke(1.dp, SharedPalette.Border) else null) { Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) { Text(appText("두 사람의 코칭 리포트를 준비해 보세요."), fontWeight = FontWeight.Bold); Text(appText("나의 LOVE DNA 검사와 궁합 분석 화면에서 상대방 LOVE DNA 검사를 완료하면, 이곳에서도 맞춤 코칭과 서로에게 보내는 편지를 볼 수 있어요."), color = LoveUi.MutedSoft, lineHeight = 21.sp) } }
            else RelationshipCoachCard(coach)
        }
        if (!Theme2Design.active) item { NoteInboxCard(connection) }
        if (!Theme2Design.active || theme2ProfilePage == "edit") item { MemberProfileEditor(minimumMatch, receiveMessages, seekingRomantic, connection, onAccountDeleted, onMinimumMatchChange = { minimumMatch = it }, onReceiveMessagesChange = { receiveMessages = it }, onSeekingRomanticChange = onSeekingRomanticChange) }
        if ((!Theme2Design.active || theme2ProfilePage == "edit") && AppFeatureFlags.romanticDiscoveryAvailable) {
            item { MatchSafetySettingsCard(minimumMatch, { minimumMatch = it }, receiveMessages, { receiveMessages = it }) }
        }
    }
    }
}



@Composable
private fun CharacterGrowthStatsPanel(completedStages: Set<String>, context: Context, accessToken: String) {
    var questProgress by remember(accessToken) {
        mutableStateOf(CharacterQuestProgressStore.load(context, accessToken))
    }
    LaunchedEffect(accessToken, completedStages) {
        questProgress = CharacterQuestProgressStore.load(context, accessToken)
    }
    val stageCount = completedStages.size.coerceIn(0, 15)
    // 검사 단계 보상과 최초 완료 퀘스트 XP를 합산해 캐릭터의 누적 경험치를 계산한다.
    val totalXp = characterTotalXp(stageCount, questProgress.totalXp)
    // 레벨 상한 없이 누적 XP 300마다 다음 레벨로 성장한다.
    val xpPerLevel = 300
    val playerLevel = totalXp / xpPerLevel + 1
    val currentLevelXp = totalXp % xpPerLevel
    val remainingXp = xpPerLevel - currentLevelXp
    val attributes = listOf(
        Triple("근거 판단력", listOf("core_1", "core_2", "core_3", "romantic_1", "friendship_1"), "관찰한 단서와 확인된 근거를 구분하는 힘"),
        Triple("패턴 감지력", listOf("romantic_1", "romantic_2", "friendship_1", "friendship_2", "workplace_1", "family_1"), "반복되는 행동 흐름을 찾는 힘"),
        Triple("신뢰 판단력", listOf("romantic_2", "friendship_2", "workplace_2", "family_2"), "말과 행동의 일관성을 살피는 힘"),
        Triple("공감 이해력", listOf("romantic_1", "friendship_1", "family_1", "family_2", "core_2"), "다른 관점과 감정을 이해하는 힘"),
        Triple("경계 판단력", listOf("romantic_3", "friendship_3", "workplace_2", "family_3"), "서로 존중하는 관계의 선을 이해하는 힘"),
        Triple("관계 통찰력", listOf("core_3", "romantic_3", "friendship_3", "workplace_3", "family_3"), "여러 단서를 종합해 관계를 바라보는 힘")
    )
    val mastery = listOf("가족" to "family", "연인" to "romantic", "친구" to "friendship", "직장" to "workplace")
    ThemeScopedCard(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF263B50)),
        border = BorderStroke(1.dp, Color(0xFFB99B70))) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ADVENTURER STATUS", color = Color(0xFFFFD99C), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text(if (Theme2Design.active) "나의 성장 레벨  Lv.$playerLevel" else "모험가 레벨  Lv.$playerLevel", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("✦ $totalXp XP", color = Color(0xFFFFE2A8), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = { currentLevelXp / 300f }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp)),
                color = Color(0xFFFFD27D), trackColor = Color(0xFF52677A))
            Text("다음 레벨까지 $remainingXp XP · 검사 + 관계 탐험 퀘스트 성장", color = Color(0xFFD5E0E8), fontSize = 10.sp)
            Text("완료 퀘스트 ${questProgress.completedQuestIds.size}개 · 퀘스트 XP ${questProgress.totalXp}", color = Color(0xFFB9D9B2), fontSize = 10.sp)
            Divider(color = Color(0xFF536779))
            Text("전문 능력치", color = Color(0xFFFFE5B5), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            attributes.forEach { (name, keys, description) ->
                val earned = keys.count { it in completedStages }
                val questKey = when(name) { "근거 판단력" -> "evidence"; "패턴 감지력" -> "pattern"; "신뢰 판단력" -> "trust"; "공감 이해력" -> "empathy"; "경계 판단력" -> "boundaries"; else -> "insight" }
                val questPoints = questProgress.attributePoints[questKey] ?: 0
                val growthCount = earned + questPoints
                val level = growthCount + 1
                val masteryTier = when {
                    level < 5 -> "새싹"
                    level < 10 -> "탐험가"
                    level < 20 -> "숙련가"
                    level < 50 -> "전문가"
                    level < 100 -> "달인"
                    else -> "초월 ${((level - 1) / 100) + 1}단계"
                }
                val nextMilestone = ((growthCount / 5) + 1) * 5
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF30485D)).padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("Lv.$level", color = Color(0xFFFFD99C), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(description, color = Color(0xFFC6D4DF), fontSize = 9.sp, modifier = Modifier.weight(1f))
                        Text("✦ $masteryTier", color = Color(0xFFFFD27D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(progress = { (growthCount % 5) / 5f },
                            modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(5.dp)),
                            color = Color(0xFFB9D9B2), trackColor = Color(0xFF52677A))
                        Spacer(Modifier.width(8.dp))
                        Text("다음 등급까지 ${nextMilestone - growthCount}회",
                            color = Color(0xFFBFCED9), fontSize = 9.sp)
                    }
                }
            }
            Divider(color = Color(0xFF536779))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("관계별 숙련도", color = Color(0xFFFFE5B5), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Text("관계 탐험과 시나리오 퀘스트를 통해 쌓이는 숙련 기록 · 5회마다 레벨 상승",
                    color = Color(0xFFBFCED9), fontSize = 9.sp)
            }
            mastery.forEach { (label, key) ->
                val count = (1..3).count { "${key}_${it}" in completedStages } + (questProgress.realmPoints[key] ?: 0)
                val realmLevel = count / 5 + 1
                val realmProgress = (count % 5) / 5f
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF30485D)).padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text((when (key) { "family" -> "🏡"; "romantic" -> "💗"; "friendship" -> "🤝"; else -> "🌿" }) + " " + label,
                        color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(66.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(progress = { realmProgress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)),
                            color = Color(0xFFFFD27D), trackColor = Color(0xFF52677A))
                        Text("성장 기록 ${count}회 · 다음 숙련까지 ${5 - (count % 5)}회",
                            color = Color(0xFFBFCED9), fontSize = 9.sp)
                    }
                    Text("Lv.$realmLevel", color = Color(0xFFFFD99C), fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.width(42.dp))
                }
            }
            Text("검사 완료 단계와 실제 플레이한 시나리오 퀘스트가 성장 수치에 반영됩니다. 능력치는 사람을 평가하는 점수가 아니라 이해·관찰·소통을 연습한 기록입니다.",
                color = Color(0xFFC6D4DF), fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

private suspend fun loadCompletedCharacterStages(context: Context, accessToken: String): Set<String> {
    val earned = mutableSetOf<String>()
    val core = CoreDnaProgressStore.load(context, accessToken)
    if (core != null && core.questionIds.isNotEmpty() && core.questionIds.all { core.answers[it] != null }) {
        val levels = when {
            core.questionIds.size >= 128 -> 3
            core.questionIds.size >= 48 -> 2
            core.questionIds.size >= 16 -> 1
            else -> 0
        }
        (1..levels).forEach { earned += "core_$it" }
    }
    RelationshipContext.values().forEach { relationship ->
        (0..2).forEach { levelIndex ->
            val progress = RelationshipNbtiProgressStore.load(context, accessToken, relationship, levelIndex)
            val fullyAnswered = progress != null && progress.questionIds.isNotEmpty() &&
                progress.answers.size == progress.questionIds.size
            val isComplete = when (levelIndex) {
                0 -> progress != null && (progress.completedLevel >= 1 || (progress.showResult && fullyAnswered))
                1 -> progress != null && (progress.completedLevel >= 2 || (progress.showResult && fullyAnswered))
                else -> progress != null && progress.showResult && fullyAnswered
            }
            if (isComplete) earned += "${relationship.name.lowercase()}_${levelIndex + 1}"
        }
    }
    return earned
}

private suspend fun loadCompletedCharacterStageCount(context: Context, accessToken: String): Int =
    loadCompletedCharacterStages(context, accessToken).size.coerceIn(0, 15)

private fun characterTitleForStages(count: Int): String = when (count) {
    15 -> "마음의 마스터"
    in 13..14 -> "마음의 현자"
    in 10..12 -> "마음의 통찰자"
    in 7..9 -> "마음의 이해자"
    in 4..6 -> "마음의 발견자"
    in 2..3 -> "마음 탐험가"
    1 -> "마음의 새싹"
    else -> "칭호 미획득"
}

private fun nextCharacterTitleRemaining(count: Int): Int = when {
    count >= 15 -> 0
    count < 1 -> 1 - count
    count < 3 -> 3 - count
    count < 6 -> 6 - count
    count < 9 -> 9 - count
    count < 12 -> 12 - count
    count < 14 -> 14 - count
    else -> 15 - count
}

@Composable
private fun CharacterProfileOverviewCard(
    nickname: String, avatarGender: String, avatarStyle: Int, photoUri: String?,
    completedQuestions: Int, report: LoveDnaReport?, completedStages: Set<String>, equippedTitle: String,
    equippedAppearance: String, equippedSlots: Map<String, String>, totalCharacterXp: Int
) {
    val playerLevel = totalCharacterXp / 300 + 1
    val currentLevelXp = totalCharacterXp % 300
    val nextAppearanceReward = CharacterAppearanceRewards.firstOrNull { it.first > playerLevel }
    val nextTitleReward = CharacterLevelTitleRewards.firstOrNull { it.first > playerLevel }
    val avatars = if (avatarGender == "female") listOf("👩🏻", "👩🏼", "👩🏽", "👩🏻‍🦰", "👩🏻‍🦱", "👩🏼‍🦰", "👩🏾", "👩🏿")
        else listOf("👨🏻", "👨🏼", "👨🏽", "👨🏻‍🦱", "👨🏻‍🦰", "👨🏼‍🦰", "👨🏾", "👨🏿")
    val topTraits = report?.dimensions?.sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }?.take(3).orEmpty()
    val stageCount = completedStages.size.coerceIn(0, 15)
    val earnedTitle = characterTitleForStages(stageCount)
    val nextTitle = when {
        stageCount >= 15 -> "모든 칭호를 획득했어요"
        stageCount < 1 -> "첫 검사를 완료해 칭호를 획득해 보세요"
        else -> "다음 칭호: " + characterTitleForStages(when {
            stageCount < 3 -> 3
            stageCount < 6 -> 6
            stageCount < 9 -> 9
            stageCount < 12 -> 12
            stageCount < 14 -> 14
            else -> 15
        })
    }
    val stageGroups = listOf(
        Triple("CORE DNA", "core", "나의 기본 성향"),
        Triple("연인 NBTI", "romantic", "연인 관계"),
        Triple("친구 NBTI", "friendship", "친구 관계"),
        Triple("직장 NBTI", "workplace", "직장 관계"),
        Triple("가족 NBTI", "family", "가족 관계")
    )
    if (WorldThemeState.isEditorialShell) {
        ThemeScopedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(SharedCorners.feature),
            colors = CardDefaults.cardColors(containerColor = SharedPalette.Surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, SharedPalette.Border)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PROFILE OVERVIEW", color = SharedPalette.Primary, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        Modifier.size(76.dp).background(SharedPalette.AccentSoft, RoundedCornerShape(22.dp)).padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SharedCharacterAvatar(
                            avatarGender = avatarGender, avatarStyle = avatarStyle, photoUri = photoUri,
                            equippedAppearance = equippedAppearance,
                            outfit = equippedSlots["outfit"].orEmpty(), hairstyle = equippedSlots["hair"].orEmpty(),
                            hat = equippedSlots["hat"].orEmpty(), accessory = equippedSlots["accessory"].orEmpty(),
                            wings = equippedSlots["wings"].orEmpty(), aura = equippedSlots["aura"].orEmpty(),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(nickname, color = SharedPalette.Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Text(equippedTitle.ifBlank { "칭호 미장착" }, color = SharedPalette.Primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("레벨 $playerLevel · $stageCount / 15단계 완료", color = SharedPalette.InkMuted, fontSize = 11.sp)
                        Text("$currentLevelXp / 300 XP", color = SharedPalette.InkMuted, fontSize = 10.sp)
                    }
                }
                LinearProgressIndicator(
                    progress = { currentLevelXp / 300f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(8.dp)),
                    color = SharedPalette.Primary, trackColor = SharedPalette.SurfaceMuted
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SharedProfileMetric("검사 단계", "$stageCount / 15", Modifier.weight(1f))
                    SharedProfileMetric("누적 응답", "$completedQuestions", Modifier.weight(1f))
                    SharedProfileMetric("발견 성향", "${topTraits.size}", Modifier.weight(1f))
                }
            }
        }
        return
    }
    ThemeScopedCard(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF243B50)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF7896A7))
    ) {
        Column(
            Modifier.background(Brush.verticalGradient(listOf(Color(0xFF405E70), Color(0xFF243B50), Color(0xFF1B3042))))
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✦  CHARACTER STATUS", color = Color(0xFFFFE4A6), fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                Spacer(Modifier.weight(1f))
                Text("LOVE MATCH WORLD", color = Color(0xFFCBDFE8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier.size(82.dp).background(Color(0xFFFFE7B8), RoundedCornerShape(22.dp))
                        .padding(4.dp).background(Color(0xFFFAF0D9), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    SharedCharacterAvatar(
                        avatarGender = avatarGender,
                        avatarStyle = avatarStyle,
                        photoUri = photoUri,
                        equippedAppearance = equippedAppearance,
                        outfit = equippedSlots["outfit"].orEmpty(),
                        hairstyle = equippedSlots["hair"].orEmpty(),
                        hat = equippedSlots["hat"].orEmpty(),
                        accessory = equippedSlots["accessory"].orEmpty(),
                        wings = equippedSlots["wings"].orEmpty(),
                        aura = equippedSlots["aura"].orEmpty(),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(nickname, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text("✦ ${equippedTitle.ifBlank { "칭호 미장착" }}", color = Color(0xFFFFE4A6), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(nextTitle, color = Color(0xFFD4E5ED), fontSize = 10.sp, maxLines = 2)
                    Text("탐험 완료  $stageCount / 15", color = Color(0xFFFFE4A6), fontSize = 13.sp, fontWeight = FontWeight.Black)
                    Text(if (Theme2Design.active) "성장 Lv.$playerLevel · $currentLevelXp / 300 XP" else "모험가 Lv.$playerLevel  ·  $currentLevelXp / 300 XP", color = Color(0xFFBFE0D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("다음 레벨까지 ${300 - currentLevelXp} XP", color = Color(0xFFD4E5ED), fontSize = 9.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("✧", color = Color(0xFFFFE4A6), fontSize = 25.sp)
                    Text("PROFILE", color = Color(0xFFB8CFDA), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (nextAppearanceReward != null || nextTitleReward != null) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    nextAppearanceReward?.let { (requiredLevel, name, icon) ->
                        Text("$icon 다음 외형 보상 · Lv.$requiredLevel  $name",
                            color = Color(0xFFFFE4A6), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    nextTitleReward?.let { (requiredLevel, name) ->
                        Text("🏅 다음 칭호 · Lv.$requiredLevel  $name",
                            color = Color(0xFFD4E5ED), fontSize = 10.sp)
                    }
                }
            }
            LinearProgressIndicator(
                progress = { currentLevelXp / 300f },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(8.dp)),
                color = Color(0xFFB9D9B2), trackColor = Color(0xFF60798A)
            )
            Divider(color = Color(0x667F9AA8))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CharacterStatTile("검사 단계", "$stageCount / 15", "완료", Modifier.weight(1f))
                CharacterStatTile("응답 문항", "$completedQuestions", "누적 응답", Modifier.weight(1f))
                CharacterStatTile("핵심 성향", "${topTraits.size}", "발견 항목", Modifier.weight(1f))
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("나의 성장 진행도", color = Color(0xFFE7F0F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("${stageCount * 100 / 15}%", color = Color(0xFFFFE4A6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { stageCount / 15f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(20.dp)),
                    color = Color(0xFFFFD98C), trackColor = Color(0xFF60798A)
                )
            }
            Text("✦  나의 15단계 탐험 지도", color = Color(0xFFFFE4A6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            stageGroups.forEach { (label, prefix, description) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(description, color = Color(0xFFE7F0F3), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(label, color = Color(0xFFBFD2DB), fontSize = 9.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        (1..3).forEach { stage ->
                            val isComplete = "${prefix}_$stage" in completedStages
                            Row(
                                Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                                    .background(if (isComplete) Color(0xFF8D7447) else Color(0xFF344D60))
                                    .padding(vertical = 7.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(if (isComplete) "✦" else "◇", color = if (isComplete) Color(0xFFFFE6A5) else Color(0xFF9DB2BE), fontSize = 10.sp)
                                Spacer(Modifier.width(4.dp))
                                Text("L$stage", color = if (isComplete) Color.White else Color(0xFFBFD0D8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            if (topTraits.isNotEmpty()) {
                Text("✦  대표 성향", color = Color(0xFFFFE4A6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                topTraits.forEachIndexed { index, trait ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${index + 1}", color = Color(0xFFFFE4A6), fontSize = 11.sp, fontWeight = FontWeight.Black)
                        Text(appText(trait.dimension.title), color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text(appText(trait.tendency), color = Color(0xFFD9E8ED), fontSize = 11.sp, maxLines = 1)
                    }
                }
            } else {
                Text("아직 성향 탐험을 시작하지 않았어요. 기본 검사를 완료하면 나만의 성향 정보가 여기에 표시됩니다.", color = Color(0xFFE1EBEF), fontSize = 12.sp, lineHeight = 18.sp)
            }
            Text("프로필 사진과 닉네임은 아래 ‘나의 회원 프로필’에서 바꿀 수 있어요.", color = Color(0xFFBFD2DB), fontSize = 10.sp)
        }
    }
}

@Composable
private fun CharacterStatTile(label: String, value: String, caption: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Color(0xFF3A5669), RoundedCornerShape(14.dp)).padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = Color(0xFFCFDFE5), fontSize = 9.sp, fontWeight = FontWeight.Medium)
        Text(value, color = Color(0xFFFFE4A6), fontSize = 16.sp, fontWeight = FontWeight.Black)
        Text(caption, color = Color(0xFFB9CED8), fontSize = 9.sp)
    }
}

@Composable
private fun MemberProfileEditor(minimumMatch: Int, receiveMessages: Boolean, seekingRomantic: Boolean, connection: SupabaseConnection, onAccountDeleted: () -> Unit, onMinimumMatchChange: (Int) -> Unit, onReceiveMessagesChange: (Boolean) -> Unit, onSeekingRomanticChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    var displayName by rememberSaveable { mutableStateOf("") }
    var introduction by rememberSaveable { mutableStateOf("") }
    var avatarGender by rememberSaveable { mutableStateOf("female") }
    var avatarStyle by rememberSaveable { mutableIntStateOf(0) }
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var equippedAppearance by rememberSaveable { mutableStateOf("") }
    var equippedSlots by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var profileMemoryBadgeIcon by remember { mutableStateOf("") }
    var profileMemoryBadgeName by remember { mutableStateOf("") }
    var profileEquippedTitle by remember { mutableStateOf("") }
    var showGrowthBadgePublic by rememberSaveable { mutableStateOf(false) }
    var selectedInterests by remember { mutableStateOf(setOf<String>()) }
    var profileVisibility by rememberSaveable { mutableStateOf("매칭 회원만") }
    var profileDiscoveryAllowed by rememberSaveable { mutableStateOf(false) }
    var profileDiscoveryConsentTouched by remember { mutableStateOf(false) }
    var showDeleteProfileDialog by remember { mutableStateOf(false) }
    var showAccountDeletionDialog by remember { mutableStateOf(false) }
    var accountDeletionBusy by remember { mutableStateOf(false) }
    var accountDeletionMessage by remember { mutableStateOf("") }
    var accountDeletionPassword by remember { mutableStateOf("") }
    var romanticPreferenceSaving by remember { mutableStateOf(false) }
    var romanticPreferenceMessage by remember { mutableStateOf("연인 찾기 설정은 변경 즉시 서버에 저장됩니다.") }
    val accountDeletionScope = rememberCoroutineScope()

    var profileLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        context.profileDataStore.data.collect { prefs ->
            equippedAppearance = prefs[EquippedAppearanceKey].orEmpty()
            profileMemoryBadgeIcon = prefs[RomanceMemoryBadgeIconKey].orEmpty()
            profileMemoryBadgeName = prefs[RomanceMemoryBadgeNameKey].orEmpty()
            profileEquippedTitle = characterTitleStorageKeys(connection.accessToken)?.let { prefs[it.second] }.orEmpty()
            equippedSlots = mapOf(
                "outfit" to prefs[EquippedOutfitKey].orEmpty(),
                "hair" to prefs[EquippedHairKey].orEmpty(),
                "hat" to prefs[EquippedHatKey].orEmpty(),
                "accessory" to prefs[EquippedAccessoryKey].orEmpty(),
                "wings" to prefs[EquippedWingsKey].orEmpty(),
                "aura" to prefs[EquippedAuraKey].orEmpty()
            )
        }
    }
    LaunchedEffect(Unit) {
        val saved = context.profileDataStore.data.first()
        displayName = saved[ProfileNameKey].orEmpty()
        introduction = saved[ProfileIntroKey].orEmpty()
        avatarGender = saved[ProfileAvatarGenderKey] ?: "female"
        avatarStyle = saved[ProfileAvatarStyleKey]?.toIntOrNull() ?: 0
        photoUri = saved[ProfilePhotoUriKey]
        equippedAppearance = saved[EquippedAppearanceKey].orEmpty()
        equippedSlots = mapOf(
            "outfit" to saved[EquippedOutfitKey].orEmpty(),
            "hair" to saved[EquippedHairKey].orEmpty(),
            "hat" to saved[EquippedHatKey].orEmpty(),
            "accessory" to saved[EquippedAccessoryKey].orEmpty(),
            "wings" to saved[EquippedWingsKey].orEmpty(),
            "aura" to saved[EquippedAuraKey].orEmpty()
        )
        selectedInterests = saved[ProfileInterestsKey]
            ?.split("|")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
        profileVisibility = saved[ProfileVisibilityKey] ?: "매칭 회원만"
        profileDiscoveryAllowed = saved[ProfileDiscoveryAllowedKey]?.toBooleanStrictOrNull() ?: false
        profileLoaded = true
    }

    LaunchedEffect(profileLoaded, displayName, introduction, avatarGender, avatarStyle, photoUri, selectedInterests, profileVisibility, profileDiscoveryAllowed, seekingRomantic) {
        if (profileLoaded) {
            context.profileDataStore.edit { saved ->
                saved[ProfileNameKey] = displayName
                saved[ProfileIntroKey] = introduction
                saved[ProfileAvatarGenderKey] = avatarGender
                saved[ProfileAvatarStyleKey] = avatarStyle.toString()
                if (photoUri == null) saved.remove(ProfilePhotoUriKey) else saved[ProfilePhotoUriKey] = photoUri!!
                saved[ProfileInterestsKey] = selectedInterests.joinToString("|")
                saved[ProfileVisibilityKey] = profileVisibility
                saved[ProfileDiscoveryAllowedKey] = profileDiscoveryAllowed.toString()
            }
        }
    }
    val interests = listOf("산책", "음악", "여행", "영화", "요리", "운동", "독서", "카페")
    var photoValidationMessage by remember { mutableStateOf("") }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { compressProfilePhoto(context, uri) }
                .onSuccess { compressedUri ->
                    val previousPhoto = photoUri
                    photoUri = compressedUri.toString()
                    if (previousPhoto != photoUri) deleteGeneratedProfilePhoto(context, previousPhoto)
                    val sizeKb = File(compressedUri.path!!).length() / 1024
                    photoValidationMessage = "사진 최적화 완료 · ${sizeKb}KB · 긴 변 최대 720px"
                }
                .onFailure { error ->
                    photoValidationMessage = error.message ?: "사진을 처리하지 못했습니다."
                }
        }
    }
    // Keep the first four entries in their original order so existing saved selections remain valid.
    val avatarOptions = if (avatarGender == "female") listOf(
        "👩🏻" to "맑은 미소", "👩🏼" to "차분한 분위기", "👩🏽" to "따뜻한 미소", "👩🏻‍🦰" to "발랄한 매력",
        "👩🏻‍🦱" to "자유로운 웨이브", "👩🏼‍🦰" to "햇살 같은 느낌", "👩🏾" to "당당한 매력", "👩🏿" to "우아한 분위기"
    ) else listOf(
        "👨🏻" to "부드러운 미소", "👨🏼" to "차분한 분위기", "👨🏽" to "따뜻한 미소", "👨🏻‍🦱" to "자유로운 매력",
        "👨🏻‍🦰" to "활기찬 느낌", "👨🏼‍🦰" to "밝은 에너지", "👨🏾" to "든든한 분위기", "👨🏿" to "세련된 매력"
    )
    ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(appText("나의 회원 프로필"), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text(appText("사진이나 캐릭터로 나를 표현하고, 나의 이야기를 소개해 보세요."), color = LoveUi.MutedSoft, fontSize = 13.sp)
            CloudProfileSyncCard(
                connection = connection,
                nickname = displayName,
                introduction = introduction,
                interests = selectedInterests,
                visibility = profileVisibility,
                allowDiscovery = profileDiscoveryAllowed,
                minimumMatch = minimumMatch,
                allowMessages = receiveMessages,
                seekingRomantic = seekingRomantic,
                photoUri = photoUri,
                avatarGender = avatarGender,
                avatarStyle = avatarStyle,
                growthBadgeIcon = profileMemoryBadgeIcon,
                growthBadgeName = profileMemoryBadgeName,
                equippedCharacterTitle = profileEquippedTitle,
                showGrowthBadgePublic = showGrowthBadgePublic,
                context = context,
                onDiscoveryConsentLoaded = { allowed -> if (!profileDiscoveryConsentTouched) profileDiscoveryAllowed = allowed },
                onLoaded = { name, intro, interests, visibility, threshold, allowMessages, savedSeekingRomantic, savedAllowDiscovery, savedGender, savedStyle, savedShowGrowthBadgePublic ->
                    displayName = name
                    introduction = intro
                    selectedInterests = interests
                    avatarGender = if (savedGender == "male") "male" else "female"
                    avatarStyle = savedStyle.coerceIn(0, 7)
                    showGrowthBadgePublic = savedShowGrowthBadgePublic
                    profileVisibility = visibility
                    profileDiscoveryAllowed = savedAllowDiscovery
                    profileDiscoveryConsentTouched = false
                    onMinimumMatchChange(threshold)
                    onReceiveMessagesChange(allowMessages)
                    onSeekingRomanticChange(savedSeekingRomantic)
                }
            )
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = showGrowthBadgePublic,
                    onCheckedChange = { showGrowthBadgePublic = it }
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("성장 배지와 장착 칭호 공개", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "선택하면 내 프로필을 볼 수 있는 회원에게만 표시돼요. 기본은 비공개이며, 서버에 저장하기를 눌러야 적용됩니다.",
                        fontSize = 10.sp, color = LoveUi.MutedSoft
                    )
                }
            }
            CloudReferralCard(connection)
            if (AppFeatureFlags.romanticDiscoveryAvailable) ThemeScopedCard(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4F7))) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(appText("연인 찾기"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            if (seekingRomantic) "연애 상대 추천과 회원 탐색을 이용할 수 있어요. 프로필 카드 노출은 아래 별도 동의가 필요합니다."
                            else "연애 상대 추천과 회원 탐색을 이용하지 않아요. 관계 분석 기능은 계속 이용할 수 있어요.",
                            color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 20.sp
                        )
                    }
                    Switch(
                        checked = seekingRomantic,
                        enabled = !romanticPreferenceSaving,
                        onCheckedChange = { requested ->
                            romanticPreferenceSaving = true
                            accountDeletionScope.launch {
                                try {
                                    CloudProfileApi.updateSeekingRomantic(connection, requested)
                                    onSeekingRomanticChange(requested)
                                    romanticPreferenceMessage = if (requested)
                                        "연인 찾기가 켜졌어요. 연애 상대 탐색을 이용할 수 있습니다."
                                    else "연인 찾기가 꺼졌어요. 신규 연애 추천과 자동 매칭에서 제외됩니다."
                                } catch (error: Exception) {
                                    romanticPreferenceMessage = error.message ?: "설정을 저장하지 못했습니다. 다시 시도해 주세요."
                                } finally {
                                    romanticPreferenceSaving = false
                                }
                            }
                        }
                    )
                }
                Text(
                    if (romanticPreferenceSaving) "설정을 안전하게 저장하고 있어요..." else romanticPreferenceMessage,
                    modifier = Modifier.padding(start = 15.dp, end = 15.dp, bottom = 13.dp),
                    color = if (romanticPreferenceSaving) LoveUi.Muted else Rose,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
            }
            if (AppFeatureFlags.romanticDiscoveryAvailable) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = profileDiscoveryAllowed,
                    onCheckedChange = { profileDiscoveryConsentTouched = true; profileDiscoveryAllowed = it }
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("인연찾기 프로필 노출 허용", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (profileDiscoveryAllowed)
                            "인연찾기 노출 허용과 연인 찾기를 모두 켜면 카드가 표시될 수 있어요. 친구 연결과 연인 매칭은 별도이며, 연인 매칭은 양쪽이 각각 동의해야 확정됩니다."
                        else
                            "현재 인연찾기에서 비노출 상태입니다. 켜거나 끄는 설정은 서버에 저장해야 적용됩니다.",
                        fontSize = 11.sp, color = LoveUi.MutedSoft
                    )
                }
            }
            Text(appText("일반 프로필 열람 범위"), fontWeight = FontWeight.Bold)
            Text(appText("이 설정은 인연찾기 노출 동의와 별개로, 다른 프로필 화면의 열람 범위를 정합니다. 인연찾기는 위 체크박스로 따로 허용하거나 중단할 수 있습니다."), color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 21.sp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    listOf("전체 공개", "매칭 회원만"),
                    listOf("높은 궁합 회원만", "비공개")
                ).forEach { options ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        options.forEach { option ->
                            FilterChip(
                                selected = profileVisibility == option,
                                enabled = profileVisibility != "비공개" || option == "비공개",
                                onClick = { profileVisibility = option },
                                label = { Text(option, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
            Text(appText("현재 선택: $profileVisibility"), color = Rose, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (profileVisibility == "높은 궁합 회원만") {
                Text(appText("프로필 노출 기준: 궁합 유사도 $minimumMatch% 이상"), color = LoveUi.LavenderAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(appText("매칭 기준을 변경하면 프로필을 볼 수 있는 회원 범위도 함께 달라집니다. 실제 적용 시 서버에서 양쪽의 공개 설정과 차단 여부를 모두 확인해야 합니다."), color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 20.sp)
            }
            }
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(20) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(appText("닉네임 (최대 20자)")) }
            )
            Text(appText("프로필 이미지 선택"), fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = photoUri == null && avatarGender == "female", onClick = { deleteGeneratedProfilePhoto(context, photoUri); photoUri = null; avatarGender = "female"; avatarStyle = 0 }, label = { Text(appText("여성 캐릭터")) })
                FilterChip(selected = photoUri == null && avatarGender == "male", onClick = { deleteGeneratedProfilePhoto(context, photoUri); photoUri = null; avatarGender = "male"; avatarStyle = 0 }, label = { Text(appText("남성 캐릭터")) })
                FilterChip(selected = photoUri != null, onClick = { photoPicker.launch(arrayOf("image/*")) }, label = { Text(appText("실제 사진")) })
            }
            Text(appText("얼굴 식별을 고려한 최적화 · 최대 720px · 최대 300KB · JPG / PNG / WEBP"), color = LoveUi.MutedSoft, fontSize = 11.sp)
            if (photoValidationMessage.isNotBlank()) {
                Text(photoValidationMessage, color = Rose, fontSize = 12.sp)
            }
            if (photoUri != null) {
                SharedCharacterAvatar(
                    avatarGender = avatarGender,
                    avatarStyle = avatarStyle,
                    photoUri = photoUri,
                    equippedAppearance = equippedAppearance,
                    outfit = equippedSlots["outfit"].orEmpty(),
                    hairstyle = equippedSlots["hair"].orEmpty(),
                    hat = equippedSlots["hat"].orEmpty(),
                    accessory = equippedSlots["accessory"].orEmpty(),
                    wings = equippedSlots["wings"].orEmpty(),
                    aura = equippedSlots["aura"].orEmpty(),
                    modifier = Modifier.size(116.dp).align(Alignment.CenterHorizontally),
                    fontSize = 54.sp
                )
                TextButton(onClick = { deleteGeneratedProfilePhoto(context, photoUri); photoUri = null }) { Text(appText("사진 제거하고 캐릭터 사용"), color = Rose) }
            } else {
                ThemeScopedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Lavender)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SharedCharacterAvatar(
                            avatarGender = avatarGender,
                            avatarStyle = avatarStyle,
                            photoUri = null,
                            equippedAppearance = equippedAppearance,
                            outfit = equippedSlots["outfit"].orEmpty(),
                            hairstyle = equippedSlots["hair"].orEmpty(),
                            hat = equippedSlots["hat"].orEmpty(),
                            accessory = equippedSlots["accessory"].orEmpty(),
                            wings = equippedSlots["wings"].orEmpty(),
                            aura = equippedSlots["aura"].orEmpty(),
                            modifier = Modifier.size(76.dp),
                            fontSize = 54.sp
                        )
                        Text(avatarOptions.getOrNull(avatarStyle)?.second ?: avatarOptions.first().second,
                            color = Ink, fontWeight = FontWeight.Bold)
                        Text(appText("선택한 캐릭터가 나의 기본 프로필로 표시됩니다."),
                            color = LoveUi.MutedSoft, fontSize = 11.sp)
                    }
                }
                Text(appText("마음에 드는 캐릭터를 골라보세요"), fontWeight = FontWeight.Bold, color = Ink)
                avatarOptions.chunked(4).forEachIndexed { rowIndex, options ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        options.forEachIndexed { columnIndex, option ->
                            val index = rowIndex * 4 + columnIndex
                            FilterChip(
                                selected = avatarStyle == index,
                                onClick = { avatarStyle = index },
                                modifier = Modifier.weight(1f),
                                label = {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(option.first, fontSize = 25.sp)
                                        Text(option.second, fontSize = 9.sp, maxLines = 1)
                                    }
                                }
                            )
                        }
                        repeat(4 - options.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Text(appText("${avatarOptions.size} character styles available"),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = LoveUi.MutedStrong, fontSize = 13.sp)
            }
            val profileBadgeTier = when (profileMemoryBadgeName) {
                "첫 설렘" -> 1
                "추억 수집가" -> 2
                "마음 기록가" -> 3
                "사랑 이야기 작가" -> 4
                "추억 앨범 마스터" -> 5
                else -> 0
            }
            val profileBadgeColor = when (profileBadgeTier) {
                1 -> Color(0xFF9BCB9E)
                2 -> Color(0xFF91C9D8)
                3 -> Color(0xFFE7A8C8)
                4 -> Color(0xFFE7A96F)
                5 -> Color(0xFFFFD66F)
                else -> Color(0xFFE8D9E8)
            }
            ThemeScopedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8FC)),
                border = BorderStroke(1.dp, profileBadgeColor.copy(alpha = 0.9f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        Modifier.size(48.dp)
                            .background(profileBadgeColor.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                            .border(1.5.dp, profileBadgeColor, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(profileMemoryBadgeIcon.ifBlank { "🌱" }, fontSize = 25.sp)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (Theme2Design.active) "나의 성장 기록" else "나의 모험 성장 기록", color = Color(0xFF76536D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            profileMemoryBadgeName.ifBlank { "첫 추억을 기다리는 중" },
                            color = Color(0xFF443449), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            if (profileEquippedTitle.isNotBlank()) "장착 칭호 · $profileEquippedTitle" else "칭호 도감에서 마음에 드는 칭호를 장착해 보세요.",
                            color = Color(0xFF806D83), fontSize = 10.sp, maxLines = 2
                        )
                    }
                    Text(if (profileBadgeTier > 0) "T$profileBadgeTier" else "NEW", color = Color(0xFF76536D), fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
            Text(appText("나의 자기소개"), fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = introduction,
                onValueChange = { introduction = it.take(500) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 7,
                label = { Text(appText("나의 성격, 관계에서 소중한 것, 좋아하는 데이트 등을 소개해 주세요.")) },
                supportingText = { Text(appText("${introduction.length}/500자")) }
            )
            Text(appText("나의 관심사"), fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                interests.take(4).forEach { interest ->
                    FilterChip(selected = interest in selectedInterests, onClick = {
                        selectedInterests = if (interest in selectedInterests) selectedInterests - interest else selectedInterests + interest
                    }, label = { Text(interest, fontSize = 11.sp) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                interests.drop(4).forEach { interest ->
                    FilterChip(selected = interest in selectedInterests, onClick = {
                        selectedInterests = if (interest in selectedInterests) selectedInterests - interest else selectedInterests + interest
                    }, label = { Text(interest, fontSize = 11.sp) })
                }
            }
            Text(appText("선택한 관심사: ${selectedInterests.joinToString().ifBlank { "없음" }}"), color = LoveUi.MutedStrong, fontSize = 13.sp)

            Divider(color = Color(0xFFF0E7ED))
            Text(appText("계정 및 개인정보"), fontWeight = FontWeight.Bold, color = Ink)
            Text(appText("회원 탈퇴 시 프로필·검사·매칭·회원 간 쪽지 등 일반 데이터는 삭제됩니다. 고객센터 문의·답변은 마지막 갱신일부터 3년간 계정 식별정보와 분리 보관 후 자동 삭제되며, 관리자 감사기록은 식별 참조를 제거해 최대 3년 보관 후 삭제됩니다."), color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 21.sp)
            OutlinedButton(
                onClick = { showAccountDeletionDialog = true },
                enabled = !accountDeletionBusy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB3264B))
            ) { Text(if (accountDeletionBusy) "계정 삭제 처리 중…" else "회원 탈퇴 · 계정 영구 삭제") }
            if (accountDeletionMessage.isNotBlank()) Text(appText(accountDeletionMessage), color = Color(0xFFB3264B), fontSize = 12.sp)
            if (showAccountDeletionDialog) {
                ThemeScopedAlertDialog(
                    onDismissRequest = { if (!accountDeletionBusy) showAccountDeletionDialog = false },
                    title = { Text(appText("정말 탈퇴하시겠어요?")) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(appText("프로필·검사·매칭·회원 간 쪽지 등 일반 데이터는 탈퇴 처리와 함께 삭제됩니다. 고객센터 문의·답변은 마지막 갱신일 기준 3년간 계정 식별정보와 분리 보관 후 자동 삭제됩니다. 관리자 감사기록은 식별 참조를 제거해 최대 3년 보관합니다. 현재 앱에는 유상 결제 원장이 없으며, 향후 법령상 보존 대상 거래 기록이 생기면 별도 보관할 수 있습니다. 탈퇴 후 계정은 복구할 수 없습니다."))
                            OutlinedTextField(
                                value = accountDeletionPassword,
                                onValueChange = { accountDeletionPassword = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                label = { Text(appText("본인 확인을 위해 비밀번호 입력")) },
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            enabled = !accountDeletionBusy && accountDeletionPassword.isNotBlank(),
                            onClick = {
                                accountDeletionBusy = true
                                accountDeletionMessage = ""
                                accountDeletionScope.launch {
                                    try {
                                        val result = CloudProfileApi.deleteMyAccount(connection, accountDeletionPassword)
                                        context.profileDataStore.edit { it.clear() }
                                        accountDeletionPassword = ""
                                        accountDeletionMessage = if (result.optBoolean("cleanup_required")) {
                                            "계정은 삭제됐지만 사진 정리 확인이 필요합니다. 고객센터에 문의해 주세요."
                                        } else "회원 탈퇴가 완료됐습니다."
                                        showAccountDeletionDialog = false
                                        onAccountDeleted()
                                    } catch (error: Exception) {
                                        accountDeletionMessage = error.message ?: "계정 삭제에 실패했습니다."
                                    } finally {
                                        accountDeletionBusy = false
                                    }
                                }
                            }
                        ) { Text(appText("영구 삭제"), color = Color(0xFFB3264B)) }
                    },
                    dismissButton = {
                        TextButton(enabled = !accountDeletionBusy, onClick = { accountDeletionPassword = ""; showAccountDeletionDialog = false }) { Text(appText("취소")) }
                    }
                )
            }

            OutlinedButton(
                onClick = { showDeleteProfileDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LoveUi.RoseAccent)
            ) { Text(appText("이 기기의 프로필 입력 초기화")) }
            if (showDeleteProfileDialog) {
                ThemeScopedAlertDialog(
                    onDismissRequest = { showDeleteProfileDialog = false },
                    title = { Text(appText("프로필 정보를 삭제할까요?")) },
                    text = { Text(appText("이 기기에 저장된 닉네임, 자기소개, 사진 선택, 캐릭터 설정과 관심사를 초기화합니다. 서버에 저장된 회원 프로필과 사진은 삭제되지 않습니다. 서버 정보까지 삭제하려면 별도의 계정 삭제 절차가 필요합니다.")) },
                    confirmButton = {
                        TextButton(onClick = {
                            displayName = ""
                            introduction = ""
                            deleteGeneratedProfilePhoto(context, photoUri)
                            photoUri = null
                            avatarGender = "female"
                            avatarStyle = 0
                            selectedInterests = emptySet()
                            profileVisibility = "매칭 회원만"
                            profileDiscoveryAllowed = false
                            showDeleteProfileDialog = false
                        }) { Text(appText("기기 입력 초기화"), color = LoveUi.RoseAccent) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteProfileDialog = false }) { Text(appText("취소")) }
                    }
                )
            }
            Text(appText("프로필 변경 내용은 위의 서버에 저장하기를 눌러야 다른 회원에게도 반영됩니다. 사진 업로드와 캐릭터 선택은 별도로 저장 상태를 확인해 주세요. 아래 초기화는 이 기기의 입력 내용만 지우며, 서버에 저장된 프로필과 사진 파일을 삭제하지 않습니다."), color = LoveUi.LavenderAccent, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun MatchSafetySettingsCard(
    minimumMatch: Int,
    onMinimumMatchChange: (Int) -> Unit,
    receiveMessages: Boolean,
    onReceiveMessagesChange: (Boolean) -> Unit
) {
    ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(appText("🛡️ 매칭 및 쪽지 안전 설정"), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text(appText("내가 원하는 관계의 기준과 연락받을 범위를 직접 정할 수 있어요."), color = LoveUi.MutedSoft, fontSize = 13.sp)
            Divider(color = Color(0xFFEFE5EB))
            Text(appText("최소 매칭 유사도"), fontWeight = FontWeight.Bold)
            Text(appText("선택한 기준보다 낮은 회원은 추천 및 쪽지 대상에서 제외하는 정책입니다. 변경 후에는 위 프로필의 서버에 저장하기를 눌러 실제 서비스에 반영해 주세요."), color = LoveUi.MutedStrong, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(60, 70, 80, 90, 100).forEach { value ->
                    FilterChip(selected = minimumMatch == value, onClick = { onMinimumMatchChange(value) }, label = { Text(appText("$value%"), fontSize = 11.sp) })
                }
            }
            Text(appText("현재 기준: $minimumMatch% 이상"), color = Rose, fontWeight = FontWeight.Bold)
            Divider(color = Color(0xFFEFE5EB))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(appText("쪽지 수신 허용"), fontWeight = FontWeight.Bold)
                    Text(if (receiveMessages) "매칭 기준을 충족하는 회원의 쪽지를 허용합니다." else "새 쪽지를 받지 않습니다.", color = LoveUi.MutedStrong, fontSize = 13.sp)
                }
                Switch(checked = receiveMessages, onCheckedChange = onReceiveMessagesChange)
            }
            Divider(color = Color(0xFFEFE5EB))
            Text(appText("회원 차단 및 신고"), fontWeight = FontWeight.Bold)
            Text(appText("차단은 쪽지함에서 해당 회원과의 대화를 열고 차단을 누르면 서버에 즉시 적용됩니다. 차단한 회원은 서로의 프로필 탐색과 쪽지 이용이 제한됩니다. 신고도 같은 대화 화면에서 접수할 수 있습니다."), color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 22.sp)
        }
    }
}
@Composable
private fun AttendanceEventScreen(modifier: Modifier = Modifier, connection: SupabaseConnection) {
    var busy by remember { mutableStateOf(false) }
    var claimed by rememberSaveable { mutableStateOf(false) }
    var rewardText by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val transition = rememberInfiniteTransition(label = "forest_event")
    val glow by transition.animateFloat(0.25f, 0.95f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "glow")
    val drift by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2400), RepeatMode.Reverse), label = "drift")
    if (WorldThemeState.isEditorialShell) {
        Column(
            modifier.fillMaxSize()
                .background(SharedPalette.Canvas)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SharedSpacing.md, vertical = SharedSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(SharedSpacing.md)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("DAILY MOMENT", color = SharedPalette.Primary, fontSize = SharedTypeScale.label, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                    Text("오늘의 출석", color = SharedPalette.Ink, fontSize = SharedTypeScale.headline, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.size(44.dp).background(SharedPalette.AccentSoft, CircleShape), contentAlignment = Alignment.Center) {
                    Text("✦", color = SharedPalette.Accent, fontSize = 25.sp)
                }
            }
            Text("매일 한 번, 작은 선물로 하루를 시작해 보세요.", color = SharedPalette.InkMuted, fontSize = SharedTypeScale.body)
            ThemeScopedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SharedCorners.hero),
                colors = CardDefaults.cardColors(containerColor = SharedPalette.PrimaryDeep),
                border = BorderStroke(1.dp, SharedPalette.Primary)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(SharedSpacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(SharedSpacing.md)
                ) {
                    Text("이번 주 출석 여정", color = Color.White, fontSize = SharedTypeScale.title, fontWeight = FontWeight.Bold)
                    Text("꾸준히 방문하고 매일의 보상을 모아보세요.", color = Color.White.copy(alpha = .76f), fontSize = SharedTypeScale.supporting)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..7).forEach { day ->
                            Column(
                                Modifier.weight(1f).background(
                                    if (day == 1) SharedPalette.Accent.copy(alpha = .24f) else Color.White.copy(alpha = .09f),
                                    RoundedCornerShape(SharedCorners.control)
                                ).padding(vertical = 11.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("${day}일", color = Color.White.copy(alpha = .78f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                Text(if (day == 1 && claimed) "✓" else if (day == 1) "✦" else "·",
                                    color = if (day == 1) Color(0xFFFFD9A6) else Color.White.copy(alpha = .45f),
                                    fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Box(Modifier.size(148.dp).background(Color.White.copy(alpha = .08f), CircleShape), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(112.dp).background(SharedPalette.Accent.copy(alpha = .18f), CircleShape), contentAlignment = Alignment.Center) {
                            Text(if (claimed) "✓" else "✦", color = Color(0xFFFFD9A6), fontSize = 62.sp, fontWeight = FontWeight.Light)
                        }
                    }
                    Text(if (claimed) "오늘의 선물을 받았어요" else "오늘의 선물이 기다리고 있어요",
                        color = Color.White, fontSize = SharedTypeScale.title, fontWeight = FontWeight.Bold)
                    Text(if (rewardText.isNotBlank()) rewardText else "아래 버튼을 눌러 출석 보상을 받아보세요.",
                        color = if (rewardText.contains("획득")) Color(0xFFFFD9A6) else Color.White.copy(alpha = .76f),
                        fontSize = SharedTypeScale.supporting,
                        fontWeight = if (rewardText.isNotBlank()) FontWeight.Bold else FontWeight.Normal)
                    Button(
                        onClick = {
                            scope.launch {
                                busy = true
                                try {
                                    val result = CloudAdminApi.markAttendance(connection)
                                    val checked = result.optBoolean("checked_in")
                                    claimed = true
                                    rewardText = if (checked) "+ " + result.optInt("points_awarded") + " P 획득!" else "오늘의 보상은 이미 받았어요"
                                } catch (e: Exception) {
                                    rewardText = e.message ?: "잠시 후 다시 시도해 주세요."
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy && !claimed,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(SharedCorners.control),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SharedPalette.Accent,
                            contentColor = SharedPalette.PrimaryDeep,
                            disabledContainerColor = SharedPalette.SurfaceMuted,
                            disabledContentColor = SharedPalette.InkMuted
                        )
                    ) {
                        Text(if (busy) "보상을 확인하고 있어요…" else if (claimed) "출석 완료" else "오늘의 보상 받기",
                            fontSize = SharedTypeScale.body, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text("내일 다시 방문하면 새로운 출석 보상을 만날 수 있어요.",
                modifier = Modifier.fillMaxWidth(), color = SharedPalette.InkMuted, fontSize = SharedTypeScale.supporting)
        }
    } else {
    Box(modifier.fillMaxSize()) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val fireflies = listOf(
                Offset(size.width*.08f,size.height*(.16f+drift*.035f)), Offset(size.width*.19f,size.height*(.37f-drift*.025f)),
                Offset(size.width*.82f,size.height*(.20f-drift*.04f)), Offset(size.width*.91f,size.height*(.43f+drift*.03f)),
                Offset(size.width*.28f,size.height*(.69f+drift*.02f)), Offset(size.width*.73f,size.height*(.78f-drift*.03f)),
                Offset(size.width*.52f,size.height*(.12f+drift*.02f)), Offset(size.width*.43f,size.height*(.88f-drift*.025f))
            )
            fireflies.forEachIndexed { index, point ->
                val pulse = .35f + glow * .55f
                drawCircle(Color(0xFFFFE7A1).copy(alpha=pulse), radius=(2.2f + glow*2.4f).dp.toPx(), center=point)
                if (index % 2 == 0) drawCircle(Color(0xFFFFF4C8).copy(alpha=pulse*.28f), radius=(7f + glow*5f).dp.toPx(), center=point)
            }
            if (claimed) {
                repeat(28) { index ->
                    val angle = index * (Math.PI * 2.0 / 28.0)
                    val travel = (0.25f + drift * .75f) * (34f + (index % 5) * 12f)
                    val point = Offset(size.width*.5f + kotlin.math.cos(angle).toFloat()*travel.dp.toPx(),
                        size.height*.48f + kotlin.math.sin(angle).toFloat()*travel.dp.toPx())
                    drawCircle(Color(0xFFFFE7A1).copy(alpha=(1f-drift)*.85f), radius=(1.5f+(index%3)).dp.toPx(), center=point)
                }
            }
        }
        Column(Modifier.fillMaxSize().padding(17.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(11.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Text("✦ FOREST FESTIVAL",color=Color(0xFFFFE6A8),fontSize=11.sp,fontWeight=FontWeight.Black,letterSpacing=2.sp)
                Spacer(Modifier.weight(1f))
                Text("DAILY EVENT",color=Color(0xFFD4E5C9),fontSize=10.sp,fontWeight=FontWeight.Bold)
            }
            Text("별빛이 머무는 숲",color=Color(0xFFFFF4D7),fontSize=29.sp,fontWeight=FontWeight.Black)
            Text("오늘도 찾아와 줘서 고마워요",color=Color(0xFFD6E7D0),fontSize=14.sp)
            Box(Modifier.fillMaxWidth().weight(1f).background(Brush.verticalGradient(listOf(Color(0xFF355C49),Color(0xFF17362D))),RoundedCornerShape(30.dp)).padding(14.dp),contentAlignment=Alignment.Center) {
                Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Text("🌙  숲의 보물 지도  🌙",color=Color(0xFFFFE7AE),fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        (1..7).forEach { day ->
                            Column(Modifier.weight(1f).background(if(day==1) Color(0xFFB58A45).copy(alpha=.35f+glow*.18f) else Color(0xFF102B26),RoundedCornerShape(12.dp)).padding(vertical=10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                Text("${day}일",color=Color(0xFFFFE6A8),fontSize=10.sp,fontWeight=FontWeight.Bold)
                                Text(if(day==1 && claimed) "🌟" else if(day==1) "🎁" else "🔒",fontSize=17.sp)
                            }
                        }
                    }
                    Box(Modifier.size(190.dp).background(Color(0xFFFFD98C).copy(alpha=glow*.20f),androidx.compose.foundation.shape.CircleShape),contentAlignment=Alignment.Center) {
                        Box(Modifier.size(154.dp).background(Color(0xFFFFE7AE).copy(alpha=glow*.12f),androidx.compose.foundation.shape.CircleShape),contentAlignment=Alignment.Center) {
                            Text(if(claimed) "🎉✨🎉" else "🎁",fontSize=(88f+glow*12f).sp)
                        }
                    }
                    Text(if(claimed) "✨ 보물상자가 열렸어요! ✨" else "✧ 오늘의 보물상자가 반짝이고 있어요 ✧",color=Color(0xFFFFE7AE),fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
                    if(rewardText.isNotBlank()) Text(rewardText,color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Black) else Text("상자를 눌러 오늘의 선물을 받아보세요",color=Color(0xFFD3E4CF),fontSize=12.sp)
                    Button(onClick={
                        scope.launch {
                            busy=true
                            try {
                                val result=CloudAdminApi.markAttendance(connection)
                                val checked=result.optBoolean("checked_in")
                                claimed=true
                                rewardText=if(checked) "+ " + result.optInt("points_awarded") + " P 획득!" else "오늘의 보물은 이미 받았어요"
                            } catch(e:Exception) { rewardText=e.message ?: "잠시 후 다시 시도해 주세요." }
                            finally { busy=false }
                        }
                    },enabled=!busy && !claimed,modifier=Modifier.fillMaxWidth().height(56.dp),shape=RoundedCornerShape(19.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFFFD98C),contentColor=Color(0xFF30483A),disabledContainerColor=Color(0xFF7B927B))) {
                        Text(if(busy) "✨ 마법이 펼쳐지는 중…" else if(claimed) "✓ 오늘의 보상 획득 완료" else "🎁  보물상자 열기!",fontSize=16.sp,fontWeight=FontWeight.Black)
                    }
                }
            }
            Text("내일 다시 찾아오면 새로운 이야기가 이어져요",color=Color(0xFFFFF3D4),fontSize=12.sp)
        }
    }
    }
}

@Composable
private fun FeatureScreen(modifier: Modifier, title: String, subtitle: String, detail: String) {
    Box(modifier.fillMaxSize()) {
        ThemeAwareBackdrop(Modifier.matchParentSize())
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(appText("LOVE MATCH AI"), color = Color(0xFF365B45), fontWeight = FontWeight.Bold)
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, fontSize = 17.sp)
        ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) { Text(detail, Modifier.padding(20.dp), lineHeight = 25.sp) }
        Text(appText("이 기능은 다음 개발 단계에서 실제 분석·매칭 시스템과 연결됩니다."), color = Color(0xFF526B59), fontSize = 13.sp)
        }
    }

}

@Composable
private fun AssessmentAnswerScale(
    selected: Int,
    leftLabel: String,
    rightLabel: String,
    onSelect: (Int) -> Unit
) {
    if (Theme2Design.active) {
        Theme2AnswerScale(selected, leftLabel, rightLabel, onSelect)
        return
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            (1..5).forEach { value ->
                val isSelected = selected == value
                ThemeScopedCard(
                    onClick = { onSelect(value) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Rose else Color(0xFFFFF7FA)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        if (isSelected) 0.dp else 1.dp,
                        if (isSelected) Rose else Color(0xFFEADCE5)
                    )
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            value.toString(),
                            color = if (isSelected) Color.White else Color(0xFF493B4A),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("① 왼쪽에 가까워요", color = Color(0xFF85506A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("⑤ 오른쪽에 가까워요", color = Color(0xFF65538D), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeScopedCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3F6))
            ) {
                Text(
                    appText(leftLabel),
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    color = Color(0xFF493B4A),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            ThemeScopedCard(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F0FB))
            ) {
                Text(
                    appText(rightLabel),
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    color = Color(0xFF493B4A),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Text(
            appText("1은 왼쪽, 5는 오른쪽 설명에 가까운 답이에요. 3은 두 성향의 중간에 해당해요."),
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF6B5D6D),
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}


@Composable
private fun AssessmentQuestionPrompt(
    number: Int,
    prompt: String,
    context: String,
    section: String
) {
    ThemeScopedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8FB)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0DFEA))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.background(
                        Brush.linearGradient(listOf(Color(0xFFEBDDFB), Color(0xFFFFE2EC))),
                        RoundedCornerShape(50)
                    ).padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(section, color = Color(0xFF684A78), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                Text("Q%02d".format(number), color = Color(0xFF9A6A91), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text(
                appText(prompt),
                color = Color(0xFF302338),
                fontSize = 20.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (context.isNotBlank()) {
                Text(
                    appText(context),
                    color = Color(0xFF66596D),
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("✦", color = Color(0xFFB57CC4), fontSize = 14.sp)
                Text("나를 이해하기 위한 질문이에요", color = Color(0xFF8A718C), fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}



@Composable
private fun WorldSettingsScreen(
    modifier: Modifier = Modifier,
    soundEnabled: Boolean,
    onSoundChange: (Boolean) -> Unit,
    onProfile: () -> Unit,
    onSupport: () -> Unit,
    onPremium: () -> Unit,
    showPremium: Boolean,
    onBack: () -> Unit,
    onSignOut: () -> Unit
) {
    if (WorldThemeState.isEditorialShell) {
        Column(
            modifier.fillMaxSize().background(SharedPalette.Canvas).verticalScroll(rememberScrollState())
                .padding(SharedSpacing.md),
            verticalArrangement = Arrangement.spacedBy(SharedSpacing.md)
        ) {
            TextButton(onClick = onBack) {
                Text("‹ 뒤로", color = SharedPalette.Primary, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("PREFERENCES", color = SharedPalette.Primary, fontSize = SharedTypeScale.label,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                Text("설정", color = SharedPalette.Ink, fontSize = SharedTypeScale.headline, fontWeight = FontWeight.Bold)
                Text("앱 환경과 계정 정보를 편리하게 관리하세요.", color = SharedPalette.InkMuted,
                    fontSize = SharedTypeScale.supporting)
            }
            ThemeScopedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SharedCorners.card),
                colors = CardDefaults.cardColors(containerColor = SharedPalette.Surface),
                border = BorderStroke(1.dp, SharedPalette.Border)
            ) {
                Row(Modifier.fillMaxWidth().padding(SharedSpacing.md), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("게임 효과음", color = SharedPalette.Ink, fontWeight = FontWeight.Bold)
                        Text("메뉴 이동과 게임 효과음 재생 여부", color = SharedPalette.InkMuted,
                            fontSize = SharedTypeScale.supporting)
                    }
                    Switch(checked = soundEnabled, onCheckedChange = onSoundChange)
                }
            }
            @Composable
            fun Theme1SettingsAction(title: String, detail: String, symbol: String, action: () -> Unit) {
                ThemeScopedCard(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = action),
                    shape = RoundedCornerShape(SharedCorners.card),
                    colors = CardDefaults.cardColors(containerColor = SharedPalette.Surface),
                    border = BorderStroke(1.dp, SharedPalette.Border)
                ) {
                    Row(Modifier.fillMaxWidth().padding(SharedSpacing.md), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).background(SharedPalette.AccentSoft, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center) {
                            Text(symbol, color = SharedPalette.Primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f).padding(start = SharedSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(title, color = SharedPalette.Ink, fontWeight = FontWeight.Bold)
                            Text(detail, color = SharedPalette.InkMuted, fontSize = SharedTypeScale.label)
                        }
                        Text("›", color = SharedPalette.Primary, fontSize = 24.sp)
                    }
                }
            }
            Theme1SettingsAction("내 프로필", "닉네임과 캐릭터, 공개 설정 관리", "◎", onProfile)
            Theme1SettingsAction("고객 지원", "문의와 도움말 확인", "?", onSupport)
            if (showPremium) Theme1SettingsAction("프리미엄 공간", "추가 관계 도구 살펴보기", "✦", onPremium)
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(SharedCorners.control),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SharedPalette.Error)
            ) { Text("로그아웃", fontWeight = FontWeight.Bold) }
            Text("계정과 개인정보는 내 프로필 및 고객 지원에서 관리할 수 있어요.",
                color = SharedPalette.InkMuted, fontSize = SharedTypeScale.label)
        }
    } else {
    Column(
        modifier.fillMaxSize().background(Color(0xFF202B38)).verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        TextButton(onClick = onBack) { Text("‹ 월드맵으로", color = Color(0xFFFFDDAA), fontWeight = FontWeight.Bold) }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("⚙ 모험 설정", color = Color(0xFFFFE8B5), fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            Text("편안한 모험을 위해 앱 환경과 계정을 관리해요.", color = Color(0xFFE0D9E8), fontSize = 12.sp)
        }
        ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color(0xFF39354B)),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0xFFD9B879))) {
            Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("게임 효과음", color = Color(0xFFFFE8B5), fontWeight = FontWeight.Bold)
                    Text("월드맵과 메뉴를 이동할 때 효과음을 재생합니다.", color = Color(0xFFE0D9E8), fontSize = 11.sp)
                }
                Switch(checked = soundEnabled, onCheckedChange = onSoundChange)
            }
        }
        @Composable
        fun SettingsAction(icon: String, title: String, detail: String, action: () -> Unit) {
            ThemeScopedCard(modifier = Modifier.fillMaxWidth().clickable(onClick = action),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF343247)),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Color(0xFF756887))) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(icon, fontSize = 24.sp)
                    Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(detail, color = Color(0xFFD8CFE3), fontSize = 10.sp)
                    }
                    Text("›", color = Color(0xFFFFD995), fontSize = 22.sp)
                }
            }
        }
        SettingsAction("🧑‍🚀", "내 프로필", "닉네임과 캐릭터, 공개 설정 관리", onProfile)
        SettingsAction("📜", "고객 지원", "문의와 도움말 확인", onSupport)
        if (showPremium) SettingsAction("✦", "프리미엄 공간", "추가 관계 도구 살펴보기", onPremium)
        Spacer(Modifier.height(4.dp))
        OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFD6D6))) {
            Text("로그아웃")
        }
        Text("계정과 개인정보는 내 프로필 및 고객 지원에서 관리할 수 있어요.",
            color = Color(0xFFBDB4C9), fontSize = 10.sp)
    }
    }
}


@Composable
private fun StarlightThemeHomeScreen(
    modifier: Modifier = Modifier,
    onStart: () -> Unit, onLove: () -> Unit, onFriend: () -> Unit,
    onWork: () -> Unit, onFamily: () -> Unit, onCompatibility: () -> Unit,
    onResults: () -> Unit, onProfile: () -> Unit, onSettings: () -> Unit, onDiscover: () -> Unit
) {
    val cards = listOf(
        Triple("🌟", "나의 본질 · CORE DNA", "진짜 나를 알아가는 첫 번째 별") to onStart,
        Triple("💗", "사랑 속의 나 · LOVE NBTI", "사랑할 때 드러나는 나의 모습") to onLove,
        Triple("🤝", "우정 속의 나 · FRIEND NBTI", "친구와 함께하는 관계 탐험") to onFriend,
        Triple("🏰", "일하는 나 · WORK NBTI", "일과 협업 속의 나") to onWork,
        Triple("🌷", "가족 속의 나 · FAMILY NBTI", "가족 안에서 발견하는 나") to onFamily
    )
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        ThemeScopedCard(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color(0xCC173B9B)),
            border = BorderStroke(1.dp, Color(0xFFFFD98B))) {
            Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✦  LOVE MATCH AI", color = Color(0xFFFFE8B2), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onSettings) { Text("⚙", color = Color.White, fontSize = 20.sp) }
                }
                Text("별빛 아래,\n진짜 나를 만나는 곳", color = Color.White, fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
                Text("다양한 관계 속에서 나를 발견하고\n소중한 인연을 이해해 보세요.", color = Color(0xFFE4E9FF), fontSize = 13.sp, lineHeight = 20.sp)
                Button(onClick = onStart, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD36E), contentColor = Color(0xFF593C75)),
                    shape = RoundedCornerShape(22.dp)) { Text("지금 시작하기  ›", fontWeight = FontWeight.ExtraBold) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("나를 알아가는 별의 길", color = Color(0xFF29264A), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("5개 관계 영역", color = Color(0xFF716B91), fontSize = 10.sp)
        }
        cards.forEachIndexed { index, entry ->
            val card = entry.first
            ThemeScopedCard(modifier = Modifier.fillMaxWidth().clickable { entry.second() }, shape = RoundedCornerShape(21.dp),
                colors = CardDefaults.cardColors(containerColor = if (index % 2 == 0) Color(0xF8FFFFFF) else Color(0xF8F5F0FF)),
                border = BorderStroke(1.dp, Color(0xFFD9D0F5))) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(Color(0xFFEAE5FF), RoundedCornerShape(17.dp)), contentAlignment = Alignment.Center) {
                        Text(card.first, fontSize = 25.sp)
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(card.second, color = Color(0xFF332B59), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        Text(card.third, color = Color(0xFF756C91), fontSize = 10.sp)
                    }
                    Text("›", color = Color(0xFF8661C5), fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            StarlightActionCard("💞", "궁합 분석", "두 사람의 마음", onCompatibility, Modifier.weight(1f))
            StarlightActionCard("🗺️", "인연 탐색", "새로운 만남", onDiscover, Modifier.weight(1f))
            StarlightActionCard("📖", "나의 결과", "검사 기록", onResults, Modifier.weight(1f))
        }
        ThemeScopedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF7FF)),
            border = BorderStroke(1.dp, Color(0xFFE5D4F4))) {
            Row(Modifier.fillMaxWidth().clickable(onClick = onProfile).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("👑", fontSize = 26.sp)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text("내 프로필", color = Color(0xFF332B59), fontWeight = FontWeight.ExtraBold)
                    Text("나의 레벨과 성장 배지를 확인해요", color = Color(0xFF756C91), fontSize = 10.sp)
                }
                Text("›", color = Color(0xFF8661C5), fontSize = 23.sp)
            }
        }
    }
}

@Composable
private fun StarlightActionCard(icon: String, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ThemeScopedCard(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F5FF)),
        border = BorderStroke(1.dp, Color(0xFFD9D0F5))) {
        Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(icon, fontSize = 22.sp)
            Text(title, color = Color(0xFF332B59), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = Color(0xFF756C91), fontSize = 9.sp)
        }
    }
}


@Composable
private fun CelestialThemeHomeScreen(
    modifier: Modifier = Modifier,
    onStart: () -> Unit, onLove: () -> Unit, onFriend: () -> Unit,
    onWork: () -> Unit, onFamily: () -> Unit, onCompatibility: () -> Unit,
    onResults: () -> Unit, onBenefits: () -> Unit, onSettings: () -> Unit, onNotices: () -> Unit
) {
    val cards = listOf(
        Triple("⭐", "나의 본질", "CORE DNA · 나의 기본 성향") to onStart,
        Triple("💗", "사랑 속의 나", "LOVE NBTI · 연애와 사랑") to onLove,
        Triple("🤝", "우정 속의 나", "FRIEND NBTI · 친구와 우정") to onFriend,
        Triple("💼", "일하는 나", "WORK NBTI · 업무와 협업") to onWork,
        Triple("👨‍👩‍👧", "가족 속의 나", "FAMILY NBTI · 가족 관계") to onFamily
    )
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 13.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ThemeScopedCard(shape = RoundedCornerShape(27.dp), colors = CardDefaults.cardColors(containerColor = Color(0xEE182F91)),
            border = BorderStroke(1.5.dp, Color(0xFFFFD889))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💗  LOVE MATCH AI", color = Color(0xFFFFD889), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onNotices) { Text("🔔", fontSize = 19.sp) }
                    TextButton(onClick = onSettings) { Text("⚙", color = Color.White, fontSize = 19.sp) }
                }
                Text("사랑과 인연을 더 특별하게!", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("나를 알기 💗", color = Color(0xFFFFE2F4), fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                        Text("지금, 당신의 진짜 모습을\n발견해보세요!", color = Color.White, fontSize = 13.sp, lineHeight = 19.sp)
                        Button(onClick = onStart, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD36E), contentColor = Color(0xFF302A75)),
                            shape = RoundedCornerShape(22.dp)) { Text("검사 시작하기  ›", fontWeight = FontWeight.ExtraBold) }
                    }
                    Box(Modifier.size(90.dp).background(Color(0xFFFFE8F6), RoundedCornerShape(28.dp)), contentAlignment = Alignment.Center) {
                        Text("🐱", fontSize = 57.sp)
                    }
                }
                ThemeScopedCard(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFCEBFA))) {
                    Row(Modifier.fillMaxWidth().clickable(onClick = onStart).padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐", fontSize = 21.sp)
                        Text("다양한 관계 속에서 빛나는 나의 성향을 확인해보세요!",
                            Modifier.weight(1f).padding(horizontal = 8.dp), color = Color(0xFF42356F), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("➜", color = Color(0xFFE83C9A), fontSize = 20.sp)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("다섯 가지 관계별 검사", color = Color(0xFF252B68), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("5 TYPES", color = Color(0xFF666DA0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        cards.chunked(2).forEachIndexed { rowIndex, rowCards ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowCards.forEachIndexed { colIndex, entry ->
                    val index = rowIndex * 2 + colIndex
                    val card = entry.first
                    val accent = when (index) {
                        0 -> Color(0xFF2585F4); 1 -> Color(0xFFE94E9B); 2 -> Color(0xFF35B96A)
                        3 -> Color(0xFF8651E8); else -> Color(0xFFF29A28)
                    }
                    ThemeScopedCard(Modifier.weight(1f).heightIn(min = 188.dp).clickable { entry.second() },
                        shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFBFF)),
                        border = BorderStroke(1.5.dp, accent.copy(alpha = .75f))) {
                        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Box(Modifier.fillMaxWidth().height(67.dp).background(
                                Brush.verticalGradient(listOf(accent.copy(alpha = .24f), accent.copy(alpha = .08f))), RoundedCornerShape(15.dp)),
                                contentAlignment = Alignment.Center) { Text(card.first, fontSize = 37.sp) }
                            Text(card.second, color = accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Text(card.third, color = Color(0xFF45466F), fontSize = 10.sp, lineHeight = 15.sp, minLines = 2)
                            Spacer(Modifier.weight(1f))
                            Button(onClick = entry.second, modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 7.dp), shape = RoundedCornerShape(18.dp)) {
                                Text("검사 시작  ›", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
                if (rowCards.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CelestialFeatureCard("🏆", "깊이 있는 분석", "정확한 성향 리포트", onResults, Modifier.weight(1f))
            CelestialFeatureCard("💎", "5가지 관계 검사", "다양한 나의 모습", onStart, Modifier.weight(1f))
            CelestialFeatureCard("💌", "관계 맞춤 조언", "행복한 관계 가이드", onCompatibility, Modifier.weight(1f))
        }
        ThemeScopedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EEFF)),
            border = BorderStroke(1.dp, Color(0xFFD8C7FF))) {
            Row(Modifier.fillMaxWidth().clickable(onClick = onBenefits).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🎁", fontSize = 25.sp)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text("혜택 · 이벤트", color = Color(0xFF34316D), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text("나를 알아가는 특별한 보상", color = Color(0xFF6D6B9A), fontSize = 10.sp)
                }
                Text("›", color = Color(0xFF8D55CF), fontSize = 22.sp)
            }
        }
    }
}

@Composable
private fun CelestialFeatureCard(icon: String, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ThemeScopedCard(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F0FF)), border = BorderStroke(1.dp, Color(0xFFD5D8FF))) {
        Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(icon, fontSize = 23.sp)
            Text(title, color = Color(0xFF30336E), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = Color(0xFF6D6B9A), fontSize = 8.sp, lineHeight = 11.sp)
        }
    }
}
