package com.lovematchai

import android.os.Bundle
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
import coil.compose.rememberAsyncImagePainter
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.coroutineScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner

internal val Rose = LoveUi.Rose
internal val Ink = LoveUi.Ink
internal val Lavender = LoveUi.Lavender
private val Cream = LoveUi.Canvas

internal val Context.profileDataStore by preferencesDataStore(name = "member_profile")
private val ProfileNameKey = stringPreferencesKey("display_name")
private val ProfileIntroKey = stringPreferencesKey("introduction")
internal val ProfileAvatarGenderKey = stringPreferencesKey("avatar_gender")
internal val ProfileAvatarStyleKey = stringPreferencesKey("avatar_style")
internal val ProfilePhotoUriKey = stringPreferencesKey("photo_uri")
private val ProfileInterestsKey = stringPreferencesKey("interests")
private val ProfileVisibilityKey = stringPreferencesKey("visibility")
private val MinimumMatchKey = stringPreferencesKey("minimum_match")
private val ReceiveMessagesKey = stringPreferencesKey("receive_messages")
private fun characterTitleStorageKeys(accessToken: String): Pair<androidx.datastore.preferences.core.Preferences.Key<String>, androidx.datastore.preferences.core.Preferences.Key<String>>? {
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
    15 to "마음의 마스터"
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

    // Subtle star accents echo the in-app fantasy world without obscuring the shared result.
    paint.color = android.graphics.Color.argb(110, 224, 174, 197)
    canvas.drawCircle(925f, 150f, 12f, paint)
    canvas.drawCircle(880f, 215f, 6f, paint)
    canvas.drawCircle(155f, 250f, 7f, paint)
    text("✦", 900f, 245f, 42f, android.graphics.Color.rgb(219, 171, 197), true)
    text("LOVE MATCH AI", 112f, 150f, 36f, android.graphics.Color.rgb(205, 112, 147), true)
    text(appText("MY RELATIONSHIP STORY  ·  SELF DISCOVERY"), 112f, 205f, 23f, android.graphics.Color.rgb(153, 120, 165))
    paint.color = android.graphics.Color.rgb(247, 232, 241)
    canvas.drawRoundRect(RectF(112f, 250f, 455f, 300f), 25f, 25f, paint)
    text(appText("✧  ${relationship.label} 관계 탐험 기록"), 137f, 284f, 21f, android.graphics.Color.rgb(153, 94, 133), true)
    text(appText("관계 속 나를 발견하다"), 112f, 385f, 58f, android.graphics.Color.rgb(53, 43, 58), true)
    text(appText("나를 이해하는 작은 단서들을 모았어요."), 112f, 435f, 25f, android.graphics.Color.rgb(130, 108, 139))
    paint.shader = android.graphics.LinearGradient(
        100f, 470f, 980f, 760f,
        intArrayOf(android.graphics.Color.rgb(255, 239, 247), android.graphics.Color.rgb(242, 237, 255)),
        null, android.graphics.Shader.TileMode.CLAMP
    )
    canvas.drawRoundRect(RectF(100f, 475f, 980f, 765f), 34f, 34f, paint)
    paint.shader = null
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 2f
    paint.color = android.graphics.Color.rgb(235, 216, 231)
    canvas.drawRoundRect(RectF(100f, 475f, 980f, 765f), 34f, 34f, paint)
    paint.style = Paint.Style.FILL
    text(appText("이번 응답에서 가까웠던 유형"), 145f, 545f, 26f, android.graphics.Color.rgb(145, 110, 137), true)
    text(result.type, 140f, 665f, 104f, android.graphics.Color.rgb(65, 49, 78), true)
    text(appText(relationship.label) + "  ·  NBTI", 148f, 710f, 25f, android.graphics.Color.rgb(181, 104, 145), true)
    text(appText("응답 ${result.answeredCount}개 · 자기이해를 위한 참고 결과"), 145f, 745f, 20f, android.graphics.Color.rgb(130, 108, 139))
    text(appText("이 관계에서 나타난 나의 모습"), 112f, 845f, 30f, android.graphics.Color.rgb(53, 43, 58), true)
    val overviewEnd = wrapped(appText(insight.overview), 112f, 895f, 850f, 25f, android.graphics.Color.rgb(100, 88, 108), 4)
    paint.color = android.graphics.Color.rgb(239, 229, 239)
    canvas.drawRoundRect(RectF(112f, 1010f, 968f, 1015f), 3f, 3f, paint)
    text(if (AppLanguage.language == "ko") "초대 코드  $referralCode" else "Invite code  $referralCode", 112f, 1070f, 25f, android.graphics.Color.rgb(181, 104, 145), true)
    text(appText("성향은 나를 가두는 이름이 아니라,"), 112f, 1120f, 24f, android.graphics.Color.rgb(130, 108, 139))
    text(appText("서로를 이해하는 대화의 시작입니다."), 112f, 1160f, 24f, android.graphics.Color.rgb(130, 108, 139))
    text(appText("당신의 관계 성향도 발견해 보세요  ✦"), 112f, 1225f, 24f, android.graphics.Color.rgb(205, 112, 147), true)
    text(appText("LOVE MATCH AI · 마음을 이해하는 관계의 시작"), 112f, 1270f, 19f, android.graphics.Color.rgb(160, 139, 164))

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
    val visual = WorldVisuals.palette
    Column(Modifier.width(34.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Box {
            Text(symbol, fontSize = 23.sp, color = if (selected) visual.accentAlt else Color.White)
            if (!badge.isNullOrBlank()) Surface(Modifier.align(Alignment.TopEnd).offset(x = 5.dp, y = (-3).dp),
                shape = RoundedCornerShape(50), color = visual.heart) {
                Text(badge, Modifier.padding(horizontal = 4.dp, vertical = 1.dp), color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
        }
        Text(appText(label), color = visual.title, fontSize = 7.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium, maxLines = 1)
    }
}

@Composable
fun LoveMatchApp(initialTab: Int = 0) {
    val visual = WorldVisuals.palette
    AuthGate { signedInEmail, connection, onSignOut ->
        var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 10)) }
        var showWorldMenu by rememberSaveable { mutableStateOf(false) }
        var gameSoundEnabled by rememberSaveable { mutableStateOf(true) }
        val playGameSound: () -> Unit = { LoveGameAudio.play(gameSoundEnabled) }
        var isAdmin by remember { mutableStateOf(false) }
        var unreadNoteCount by remember { mutableIntStateOf(0) }
        var unreadAnnouncementCount by remember { mutableIntStateOf(0) }
        var unreadSupportCount by remember { mutableIntStateOf(0) }
        var selectedWorldTheme by remember { mutableStateOf("forest") }
        var premiumAvailable by remember { mutableStateOf(false) }
        var seekingRomantic by rememberSaveable { mutableStateOf(false) }
        var selectedRelationshipContextName by rememberSaveable { mutableStateOf(RelationshipContext.ROMANTIC.name) }
        var selectedRelationshipNbtiLevel by rememberSaveable { mutableIntStateOf(0) }
        var latestLoveReport by remember { mutableStateOf<LoveDnaReport?>(null) }
        var latestPartnerReport by remember { mutableStateOf<LoveDnaReport?>(null) }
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
            }
            AppFeatureFlags.beginSession()
            selectedWorldTheme = runCatching { CloudAdminApi.worldTheme(connection) }.getOrDefault("forest")
            WorldThemeState.update(selectedWorldTheme)
            runCatching { AdRuntimeConfigApi.refresh(connection) }
            isAdmin = runCatching { CloudAdminApi.dashboard(connection); true }.getOrDefault(false)
            AppFeatureFlags.setAdminSession(isAdmin)
            if (!isAdmin && selectedTab == 7) selectedTab = 0
        }
        LaunchedEffect(connection.accessToken, selectedTab) {
            if (connection.accessToken.isNotBlank()) {
                if (selectedTab == 10) unreadNoteCount = runCatching { NoteInboxApi.unreadCount(connection) }.getOrDefault(0)
                if (selectedTab == 5) unreadAnnouncementCount = runCatching { AnnouncementApi.unreadCount(connection) }.getOrDefault(0)
                if (selectedTab == 4) unreadSupportCount = runCatching { CustomerSupportApi.unreadCount(connection) }.getOrDefault(0)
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
        LoveMatchTheme(selectedWorldTheme) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().background(Color.Transparent)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(38.dp).background(LoveUi.RoseDark, RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) { Text("✦", color = visual.accentAlt, fontSize = 23.sp) }
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("LOVE MATCH WORLD", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .8.sp)
                        Text("별빛을 따라 나와 관계를 탐험해요", color = visual.questMuted, fontSize = 10.sp, maxLines = 1)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        WorldQuickIcon("📜", "공지", selectedTab == 5, { playGameSound(); selectedTab = 5 }, if (unreadAnnouncementCount > 0) "NEW" else null)
                        WorldQuickIcon("✉️", "쪽지", selectedTab == 10, { playGameSound(); selectedTab = 10 }, if (unreadNoteCount > 0) if (unreadNoteCount > 99) "99+" else unreadNoteCount.toString() else null)
                        WorldQuickIcon("🎒", "가방", selectedTab == 11, { playGameSound(); selectedTab = 11 })
                        WorldQuickIcon("🧑‍🚀", "캐릭터", selectedTab == 3, { playGameSound(); selectedTab = 3 })
                    }
                    TextButton(onClick = { gameSoundEnabled = !gameSoundEnabled; if (gameSoundEnabled) LoveGameAudio.play(true) }) {
                        Text(if (gameSoundEnabled) "🔊" else "🔇", color = visual.accentAlt, fontSize = 17.sp)
                    }
                    Box {
                        TextButton(onClick = { showWorldMenu = true }) { Text("⋯", color = visual.accentAlt, fontSize = 23.sp) }
                        DropdownMenu(expanded = showWorldMenu, onDismissRequest = { showWorldMenu = false }) {
                            DropdownMenuItem(text = { Text(appText("고객 지원")) }, onClick = { showWorldMenu = false; selectedTab = 4 })
                            if (premiumAvailable) DropdownMenuItem(text = { Text(appText("프리미엄 공간")) }, onClick = { showWorldMenu = false; selectedTab = 6 })
                            if (isAdmin) DropdownMenuItem(text = { Text(appText("관리자 메뉴")) }, onClick = { showWorldMenu = false; selectedTab = 7 })
                            DropdownMenuItem(text = { Text(appText("로그아웃")) }, onClick = { showWorldMenu = false; playGameSound(); onSignOut() })
                        }
                    }
                }
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = Cream,
                    bottomBar = {
                        Surface(
                            color = visual.questPanel,
                            tonalElevation = 8.dp,
                            shadowElevation = 12.dp
                        ) {
                            Row(
                                Modifier.fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 7.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val destinations = listOf(
                                    Triple(0, "⌂", "홈"),
                                    Triple(1, "✦", "탐험"),
                                    Triple(2, "♡", "관계망"),
                                    Triple(4, "☏", "도움말"),
                                    Triple(9, "🎁", "출석")
                                )
                                destinations.forEach { (tab, symbol, label) ->
                                    val selected = selectedTab == tab
                                    Column(
                                        Modifier.width(62.dp)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(if (selected) LoveUi.RoseDark else Color.Transparent)
                                            .clickable { playGameSound(); selectedTab = tab }
                                            .padding(vertical = 5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Box(
                                            Modifier.size(30.dp)
                                                .background(
                                                    if (selected) visual.accentAlt else visual.questOption,
                                                    RoundedCornerShape(11.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(symbol, color = if (selected) visual.questText else visual.questMuted, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text(
                                            appText(label),
                                            color = if (selected) visual.accentAlt else visual.questMuted,
                                            fontSize = 9.sp,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { padding ->
                    Box(Modifier.padding(padding).fillMaxSize()) {
                        FantasyStorybookBackdrop(Modifier.matchParentSize())
                        when (selectedTab) {
                            0 -> HomeScreen(Modifier.fillMaxSize(), connection, onStart = { playGameSound(); selectedTab = 1 }, onFindPartner = { playGameSound(); selectedTab = 13 }, onPremium = { selectedTab = 6 }, showPremium = premiumAvailable, seekingRomantic = seekingRomantic, onGuessOther = { selectedTab = 12 }, onInventory = { selectedTab = 11 })
                            1 -> AssessmentScreen(Modifier.fillMaxSize(), connection, onReportReady = { latestLoveReport = it }, onOpenRelationship = { context, level -> playGameSound(); selectedRelationshipContextName = context.name; selectedRelationshipNbtiLevel = level; selectedTab = 2 })
                            2 -> CompatibilityScreen(Modifier.fillMaxSize(), connection, connection.accessToken, latestLoveReport, seekingRomantic = seekingRomantic, initialContext = runCatching { RelationshipContext.valueOf(selectedRelationshipContextName) }.getOrDefault(RelationshipContext.ROMANTIC), initialNbtiLevel = selectedRelationshipNbtiLevel, onPartnerReportReady = { latestPartnerReport = it }, onGuessOther = { selectedTab = 8 }, onOpenProfile = { selectedTab = 3 })
                            3 -> PersonalProfileScreen(Modifier.fillMaxSize(), latestLoveReport, latestPartnerReport, connection, seekingRomantic, onSeekingRomanticChange = { seekingRomantic = it }, onAccountDeleted = onSignOut)
                            4 -> CustomerSupportScreen(connection, Modifier.fillMaxSize())
                            5 -> AnnouncementScreen(connection, Modifier.fillMaxSize())
                            6 -> if (premiumAvailable) PremiumServicesScreen(connection, Modifier.fillMaxSize()) else HomeScreen(Modifier.fillMaxSize(), connection, onStart = { selectedTab = 1 }, onFindPartner = { selectedTab = 13 }, onPremium = { selectedTab = 6 }, showPremium = false, seekingRomantic = seekingRomantic, onGuessOther = { selectedTab = 12 }, onInventory = { selectedTab = 11 })
                            7 -> if (isAdmin) AdminCenterScreen(connection, Modifier.fillMaxSize(), onThemeChanged = { selectedWorldTheme = it; WorldThemeState.update(it) }) else CustomerSupportScreen(connection, Modifier.fillMaxSize())
                            8 -> GuessOtherNbtiScreen(Modifier.fillMaxSize()) { selectedTab = 0 }
                            14 -> RomanceDiscoveryScreen(connection, Modifier.fillMaxSize(), onBack = { selectedTab = 13 })
                            9 -> AttendanceEventScreen(Modifier.fillMaxSize(), connection)
                            10 -> NoteInboxScreen(connection, Modifier.fillMaxSize())
                            12 -> RelationshipQuestScreen(connection.accessToken, Modifier.fillMaxSize(), onBack = { selectedTab = 0 }, onGuessOther = { selectedTab = 8 })
                            13 -> RomanceGardenScreen(
                                Modifier.fillMaxSize(),
                                onLoveNbti = { selectedRelationshipContextName = RelationshipContext.ROMANTIC.name; selectedRelationshipNbtiLevel = 0; selectedTab = 2 },
                                onDiscover = { selectedTab = 14 },
                                onCompatibility = { selectedRelationshipContextName = RelationshipContext.ROMANTIC.name; selectedRelationshipNbtiLevel = 0; selectedTab = 2 },
                                onStory = { selectedTab = 12 },
                                onBack = { selectedTab = 0 }
                            )
                            11 -> ReportInventoryScreen(
                                Modifier.fillMaxSize(), connection,
                                onOpenCore = { playGameSound(); selectedTab = 1 },
                                onOpenRelationship = { relationship, level ->
                                    playGameSound(); selectedRelationshipContextName = relationship.name; selectedRelationshipNbtiLevel = level; selectedTab = 2
                                }
                            )
                            else -> PersonalProfileScreen(Modifier.fillMaxSize(), latestLoveReport, latestPartnerReport, connection, seekingRomantic, onSeekingRomanticChange = { seekingRomantic = it }, onAccountDeleted = onSignOut)
                        }
                        FriendPresenceMonitor(connection, appForeground, Modifier.align(Alignment.TopCenter))
                    }
                }
            }
        }
    }
}

@Composable
private fun FantasyStorybookBackdrop(modifier: Modifier = Modifier) {
    val themeId = WorldThemeState.selectedId
    val visual = WorldVisuals.palette
    val motion = rememberInfiniteTransition(label = "storybook_world")
    val drift by motion.animateFloat(0f, 1f, infiniteRepeatable(tween(5200), RepeatMode.Reverse), label = "world_drift")
    val shimmer by motion.animateFloat(0.25f, 0.85f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "world_shimmer")
    ComposeCanvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(visual.skyTop, visual.skyMid, visual.horizon, visual.nearLand)))
        drawCircle(
            brush = Brush.radialGradient(listOf(visual.glowA.copy(alpha = .48f + shimmer * .18f), Color.Transparent)),
            radius = w * .32f, center = Offset(w * .78f, h * .20f)
        )
        val far = Path().apply {
            moveTo(0f, h * .52f)
            cubicTo(w * .18f, h * .34f, w * .36f, h * .43f, w * .52f, h * .49f)
            cubicTo(w * .72f, h * .34f, w * .86f, h * .40f, w, h * .48f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(far, visual.farLand.copy(alpha = .78f))
        val near = Path().apply {
            moveTo(0f, h * .68f)
            cubicTo(w * .20f, h * .50f, w * .40f, h * .62f, w * .58f, h * .60f)
            cubicTo(w * .78f, h * .49f, w * .90f, h * .57f, w, h * .64f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(near, visual.nearLand.copy(alpha = .88f))

        when (themeId) {
            "moon" -> {
                // Crystal city: translucent towers and luminous connecting bridges.
                val towers = listOf(
                    Triple(.12f, .37f, .17f), Triple(.28f, .29f, .24f),
                    Triple(.49f, .40f, .15f), Triple(.69f, .25f, .28f), Triple(.87f, .36f, .19f)
                )
                towers.forEachIndexed { index, tower ->
                    val x = w * tower.first
                    val top = h * tower.second
                    val width = w * .075f
                    val height = h * tower.third
                    drawRoundRect(visual.canopy.copy(alpha = .70f), Offset(x, top), androidx.compose.ui.geometry.Size(width, height), androidx.compose.ui.geometry.CornerRadius(width * .25f))
                    drawLine(visual.accentAlt.copy(alpha = .75f), Offset(x + width * .5f, top - height * .18f), Offset(x + width * .5f, top + height), 1.5.dp.toPx())
                    if (index % 2 == 0) drawCircle(visual.glowB.copy(alpha = shimmer), 3.dp.toPx(), Offset(x + width * .5f, top + height * .24f))
                }
                for (i in 0..8) {
                    val x = w * (i + 1) / 10f
                    val y = h * (.14f + (i % 3) * .08f)
                    drawCircle(visual.accentAlt.copy(alpha = shimmer * .8f), 1.7.dp.toPx(), Offset(x, y))
                }
            }
            "atelier" -> {
                // Architectural atelier: clean blocks, arches and restrained accent lines.
                val blocks = listOf(Triple(.06f, .43f, .18f), Triple(.31f, .34f, .22f), Triple(.62f, .40f, .16f), Triple(.81f, .30f, .25f))
                blocks.forEachIndexed { index, block ->
                    val x = w * block.first
                    val top = h * block.second
                    val width = w * .13f
                    val height = h * block.third
                    drawRect(visual.canopy.copy(alpha = .78f), Offset(x, top), androidx.compose.ui.geometry.Size(width, height))
                    drawLine(visual.accent.copy(alpha = .8f), Offset(x, top), Offset(x + width, top), 2.dp.toPx())
                    if (index % 2 == 0) drawRect(visual.glowA.copy(alpha = .22f), Offset(x + width * .25f, top + height * .2f), androidx.compose.ui.geometry.Size(width * .5f, height * .52f))
                }
            }
            else -> {
                // Forest, garden and afterglow: layered trees with drifting light.
                val treeSpots = listOf(
                    Triple(w * .04f, h * .59f, w * .14f), Triple(w * .96f, h * .57f, w * .16f),
                    Triple(w * .16f, h * .72f, w * .10f), Triple(w * .88f, h * .71f, w * .12f)
                )
                treeSpots.forEachIndexed { index, tree ->
                    val x = tree.first
                    val y = tree.second
                    val radius = tree.third
                    drawRoundRect(visual.trail.copy(alpha = .42f), Offset(x - radius * .10f, y), androidx.compose.ui.geometry.Size(radius * .20f, h * .34f), androidx.compose.ui.geometry.CornerRadius(radius * .08f))
                    drawCircle(visual.canopy.copy(alpha = .82f), radius, Offset(x, y - radius * .12f))
                    drawCircle(visual.canopyDeep.copy(alpha = .78f), radius * .68f, Offset(x + radius * .38f, y - radius * .45f))
                    if (themeId == "garden") {
                        drawCircle(visual.glowB.copy(alpha = .88f), 3.dp.toPx(), Offset(x - radius * .25f, y - radius * .54f))
                        drawCircle(visual.accentAlt.copy(alpha = .9f), 2.dp.toPx(), Offset(x + radius * .35f, y - radius * .32f))
                    } else if (themeId == "afterglow" && index % 2 == 0) {
                        drawCircle(visual.glowB.copy(alpha = .78f), 2.5.dp.toPx(), Offset(x + radius * .28f, y - radius * .36f))
                    }
                }
                val lights = listOf(
                    Offset(w * .18f, h * (.22f + drift * .035f)), Offset(w * .31f, h * (.43f - drift * .025f)),
                    Offset(w * .70f, h * (.29f + drift * .03f)), Offset(w * .84f, h * (.42f - drift * .02f)),
                    Offset(w * .55f, h * (.72f + drift * .02f))
                )
                lights.forEachIndexed { index, point ->
                    val alpha = shimmer * if (index % 2 == 0) .8f else .55f
                    drawCircle(visual.glowA.copy(alpha = alpha * .22f), 13.dp.toPx(), point)
                    drawCircle((if (themeId == "garden") visual.glowB else visual.accentAlt).copy(alpha = alpha), 2.2.dp.toPx(), point)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier = Modifier, connection: SupabaseConnection, onStart: () -> Unit,
    onFindPartner: () -> Unit, onPremium: () -> Unit, showPremium: Boolean,
    seekingRomantic: Boolean, onGuessOther: () -> Unit, onInventory: () -> Unit
) {
    val context = LocalContext.current
    val visual = WorldVisuals.palette
    var selectedWorldPlace by remember { mutableStateOf<String?>(null) }
    var playerX by remember { mutableFloatStateOf(0f) }
    var playerY by remember { mutableFloatStateOf(0f) }
    var playerFacing by remember { mutableStateOf("↓") }
    var playerStep by remember { mutableIntStateOf(0) }
    var playerMoving by remember { mutableStateOf(false) }
    var realtimeSession by remember { mutableStateOf<WorldLobbyRealtimeSession?>(null) }
    var lobbyStatus by remember { mutableStateOf("월드 연결 중") }
    var lobbyCapacity by remember { mutableIntStateOf(WorldLobbyContract.MAX_PLAYERS_PER_LOBBY) }
    var profileReady by remember { mutableStateOf(false) }
    var worldInForeground by remember { mutableStateOf(true) }
    DisposableEffect(Unit) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> worldInForeground = true
                Lifecycle.Event.ON_STOP -> worldInForeground = false
                else -> Unit
            }
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(observer)
        onDispose { ProcessLifecycleOwner.get().lifecycle.removeObserver(observer) }
    }
    val remotePlayers by remember(realtimeSession) {
        realtimeSession?.remotePlayers ?: kotlinx.coroutines.flow.MutableStateFlow(emptyList())
    }.collectAsState()
    val worldNetworkScope = rememberCoroutineScope()
    var lastProximityPlace by remember { mutableStateOf<String?>(null) }
    val walkTransition = rememberInfiniteTransition(label = "world_player_walk")
    val walkBounce by walkTransition.animateFloat(
        initialValue = -2.5f, targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(180), RepeatMode.Reverse),
        label = "world_player_step"
    )
    fun movePlayer(dx: Float, dy: Float, direction: String) {
        val nextX = (playerX + dx).coerceIn(-105f, 105f)
        val nextY = (playerY + dy).coerceIn(-120f, 145f)
        playerX = nextX
        playerY = nextY
        playerFacing = direction
        playerStep = 1 - playerStep
        worldNetworkScope.launch {
            realtimeSession?.sendMovement(nextX + 120f, nextY + 140f, direction)
        }

        // Approximate landmark coordinates in the walkable world-map area.
        val landmarks = listOf(
            Triple("cave", -88f, 0f),
            Triple("romance", 0f, -88f),
            Triple("lab", 88f, 0f),
            Triple("treasure", 0f, 112f)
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
    var worldNickname by remember { mutableStateOf("나의 모험가") }
    var worldLevel by remember(connection.accessToken) { mutableIntStateOf(1) }
    var sharedAppearance by remember { mutableStateOf(SharedCharacterAppearance()) }
    LaunchedEffect(connection.accessToken) {
        val completedStages = loadCompletedCharacterStageCount(context, connection.accessToken)
        val questProgress = CharacterQuestProgressStore.load(context, connection.accessToken)
        worldLevel = WorldLobbyContract.levelFor(completedStages * 100 + questProgress.totalXp)
    }
    LaunchedEffect(Unit) {
        context.profileDataStore.data.collect { prefs ->
            worldNickname = prefs[ProfileNameKey].orEmpty().trim().ifBlank { "나의 모험가" }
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
            profileReady = true
        }
    }
    LaunchedEffect(connection.accessToken, profileReady, worldInForeground) {
        if (!profileReady) return@LaunchedEffect
        if (!worldInForeground) {
            lobbyStatus = "오프라인"
            return@LaunchedEffect
        }
        var assignment: WorldLobbyAssignment? = null
        var connected: WorldLobbyRealtimeSession? = null
        try {
            lobbyStatus = "월드 입장 중"
            assignment = WorldLobbyApi.allocate(connection)
            lobbyCapacity = assignment.capacity
            connected = WorldLobbyRealtimeSession.connect(
                connection = connection,
                assignment = assignment,
                x = playerX + 120f,
                y = playerY + 140f,
                facing = playerFacing
            )
            realtimeSession = connected
            lobbyStatus = "온라인"
            while (isActive) {
                delay(25_000L)
                if (!WorldLobbyApi.heartbeat(connection, assignment.sessionId)) {
                    throw IllegalStateException("월드 접속 시간이 만료되었습니다.")
                }
            }
        } catch (error: Exception) {
            lobbyStatus = error.message?.take(48) ?: "월드 연결을 확인해 주세요"
            realtimeSession = null
        } finally {
            realtimeSession = null
            runCatching { connected?.close() }
            assignment?.let { runCatching { WorldLobbyApi.release(connection, it.sessionId) } }
        }
    }
    var attendanceMessage by remember { mutableStateOf("오늘의 출석 보물이 기다리고 있어요.") }
    var attendanceBusy by remember { mutableStateOf(false) }
    var attendanceRewardOpened by rememberSaveable { mutableStateOf(false) }
    val attendanceScope = rememberCoroutineScope()

    Box(modifier.fillMaxSize()) {
        // The lobby is a continuous fantasy world, not a menu of cards.
        ComposeCanvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(Brush.verticalGradient(listOf(visual.skyTop, visual.skyMid, visual.horizon, visual.nearLand)))
            drawCircle(Brush.radialGradient(listOf(visual.glowA.copy(alpha=.78f), Color.Transparent)), w*.20f, Offset(w*.78f,h*.24f))
            val far = Path().apply {
                moveTo(0f,h*.48f); cubicTo(w*.16f,h*.24f,w*.30f,h*.36f,w*.45f,h*.43f)
                cubicTo(w*.63f,h*.20f,w*.78f,h*.31f,w,h*.43f); lineTo(w,h); lineTo(0f,h); close()
            }
            drawPath(far,visual.farLand)
            val near = Path().apply {
                moveTo(0f,h*.63f); cubicTo(w*.18f,h*.48f,w*.33f,h*.58f,w*.48f,h*.62f)
                cubicTo(w*.67f,h*.48f,w*.83f,h*.55f,w,h*.61f); lineTo(w,h); lineTo(0f,h); close()
            }
            drawPath(near,visual.nearLand)
            // Winding trail leading toward the portals.
            val trail = Path().apply {
                moveTo(w*.48f,h); cubicTo(w*.55f,h*.83f,w*.36f,h*.78f,w*.49f,h*.68f)
                cubicTo(w*.63f,h*.59f,w*.53f,h*.54f,w*.64f,h*.46f)
            }
            drawPath(trail,visual.trail.copy(alpha=.78f),style=androidx.compose.ui.graphics.drawscope.Stroke(width=w*.075f,cap=androidx.compose.ui.graphics.StrokeCap.Round))
            // Forest silhouettes along both edges.
            for (i in 0..5) {
                val xL=w*(.04f+i*.075f); val xR=w*(.96f-i*.075f)
                val y=h*(.57f+(i%2)*.045f)
                drawCircle(visual.canopy,w*.065f,Offset(xL,y))
                drawCircle(visual.canopyDeep,w*.058f,Offset(xR,y-.025f*h))
            }
            // Cave mouth and two magical gateways.
            drawRoundRect(visual.cave,Offset(w*.075f,h*.39f),androidx.compose.ui.geometry.Size(w*.25f,h*.20f),androidx.compose.ui.geometry.CornerRadius(w*.12f))
            drawArc(visual.caveRim,180f,180f,false,Offset(w*.075f,h*.34f),androidx.compose.ui.geometry.Size(w*.25f,h*.20f),style=androidx.compose.ui.graphics.drawscope.Stroke(width=w*.018f))
            drawCircle(visual.glowA.copy(alpha=.22f),w*.12f,Offset(w*.78f,h*.49f))
            drawCircle(visual.glowB.copy(alpha=.20f),w*.12f,Offset(w*.50f,h*.38f))
        }

        Column(Modifier.fillMaxSize().padding(horizontal=12.dp, vertical=10.dp)) {
            // MMORPG-style player HUD.
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.Top) {
                Surface(color=visual.hudPanel, shape=RoundedCornerShape(16.dp), border=BorderStroke(1.dp,visual.hudBorder.copy(alpha=.8f)), shadowElevation=8.dp) {
                    Row(Modifier.padding(8.dp),verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(58.dp).background(visual.nearLand,RoundedCornerShape(13.dp)).border(1.dp,visual.hudBorder,RoundedCornerShape(13.dp)),contentAlignment=Alignment.Center) {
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
                            Text("$worldNickname  ·  Lv.$worldLevel",color=visual.title,fontSize=11.sp,fontWeight=FontWeight.Black, maxLines=1)
                            Box(Modifier.fillMaxWidth().height(8.dp).background(visual.hpTrack,RoundedCornerShape(8.dp))) {
                                Box(Modifier.fillMaxWidth().fillMaxHeight().background(visual.hpFill,RoundedCornerShape(8.dp)))
                            }
                            Text("HP  100 / 100",color=visual.title,fontSize=8.sp,fontWeight=FontWeight.Bold)
                            Box(Modifier.fillMaxWidth().height(6.dp).background(visual.xpTrack,RoundedCornerShape(8.dp))) {
                                Box(Modifier.fillMaxWidth().fillMaxHeight().background(visual.xpFill,RoundedCornerShape(8.dp)))
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Column(verticalArrangement=Arrangement.spacedBy(7.dp),horizontalAlignment=Alignment.End) {
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        WorldHudIcon("✉","쪽지함") { selectedWorldPlace="mail" }
                        WorldHudIcon("📜","공지·이벤트") { selectedWorldPlace="notice" }
                    }
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        WorldHudIcon("🎒","가방") { onInventory() }
                        WorldHudIcon("⚙","설정") { selectedWorldPlace="settings" }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Column {
                    Text("✦ LOVE MATCH WORLD",color=visual.title,fontSize=14.sp,fontWeight=FontWeight.Black,letterSpacing=1.1.sp)
                    Text("마음의 숲 · 탐험 지역",color=visual.body,fontSize=10.sp)
                }
                Spacer(Modifier.weight(1f))
                Surface(color=visual.hudPanelAlt,shape=RoundedCornerShape(50.dp),border=BorderStroke(1.dp,visual.hudBorder.copy(alpha=.6f))) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("${if (lobbyStatus == "온라인") "🟢" else "🟡"} ${remotePlayers.size + if (lobbyStatus == "온라인") 1 else 0}/$lobbyCapacity",Modifier.padding(start=9.dp,top=6.dp,bottom=6.dp),color=visual.title,fontSize=9.sp,fontWeight=FontWeight.Bold)
                        Text("🧭 월드맵",Modifier.padding(horizontal=10.dp,vertical=6.dp),color=visual.title,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                }
            }

            // Full-scene landmarks are placed directly in the world.
            Box(Modifier.weight(1f).fillMaxWidth()) {
                WorldPortal("🕯️","마음의 동굴","상대의 성향과 숨은 마음을 살펴보는 탐험",Modifier.align(Alignment.CenterStart).padding(start=2.dp,top=20.dp),visual.portalCave) { selectedWorldPlace="cave" }
                WorldPortal("🌹","로맨스 가든","나의 연애 성향과 두 사람의 궁합을 알아봐요",Modifier.align(Alignment.TopCenter).padding(top=52.dp),visual.portalRomance,special=true) { selectedWorldPlace="romance" }
                WorldPortal("🔮","마음의 연구소","CORE DNA 검사로 나의 성격과 마음을 발견해요",Modifier.align(Alignment.CenterEnd).padding(end=2.dp,bottom=5.dp),visual.portalLab) { selectedWorldPlace="lab" }
                WorldPortal("🏛️","기억의 보물창고","저장한 검사 결과와 모험의 기록을 다시 확인해요",Modifier.align(Alignment.BottomCenter).padding(bottom=20.dp),visual.portalArchive) { selectedWorldPlace="treasure" }
                // Other real members in this authenticated 30-seat lobby.
                remotePlayers.forEach { remote ->
                    WorldRemoteCharacter(
                        player = remote,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                // Player avatar is independently movable over the world scene.
                Box(Modifier.align(Alignment.Center).offset(x=playerX.dp,y=playerY.dp),contentAlignment=Alignment.Center) {
                    Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(0.dp)) {
                        Text(playerFacing,color=visual.title,fontSize=15.sp,fontWeight=FontWeight.Black)
                        Box(Modifier.size(48.dp).offset(y=if(playerMoving) walkBounce.dp else 0.dp)
                            .background(visual.hudPanelAlt,RoundedCornerShape(24.dp))
                            .border(2.dp,visual.hudBorder,RoundedCornerShape(24.dp)),contentAlignment=Alignment.Center) {
                            SharedCharacterAvatar(
                                avatarGender=sharedAppearance.avatarGender, avatarStyle=sharedAppearance.avatarStyle,
                                photoUri=sharedAppearance.photoUri, equippedAppearance=sharedAppearance.equippedAppearance,
                                outfit=sharedAppearance.outfit, hairstyle=sharedAppearance.hairstyle, hat=sharedAppearance.hat,
                                accessory=sharedAppearance.accessory, wings=sharedAppearance.wings, aura=sharedAppearance.aura,
                                modifier=Modifier.fillMaxSize().padding(1.dp), fontSize=34.sp
                            )
                        }
                        Surface(color=visual.hudPanel,shape=RoundedCornerShape(8.dp)) {
                            androidx.compose.foundation.layout.Row(
                                Modifier.padding(horizontal=6.dp, vertical=2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Lv.$worldLevel", color=visual.accent, fontSize=8.sp, fontWeight=FontWeight.Black)
                                Text(worldNickname, color=visual.title, fontSize=8.sp, fontWeight=FontWeight.Bold, maxLines=1)
                            }
                        }
                    }
                }
                // Four-way touch controller; each press advances the avatar along that direction.
                Surface(
                    Modifier.align(Alignment.BottomEnd).padding(end=4.dp,bottom=48.dp),
                    color=visual.hudPanel,shape=RoundedCornerShape(17.dp),
                    border=BorderStroke(1.dp,visual.hudBorder.copy(alpha=.72f)),shadowElevation=7.dp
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
                Surface(Modifier.align(Alignment.BottomStart).padding(bottom=4.dp),color=visual.hudPanel,shape=RoundedCornerShape(12.dp)) {
                    Text("길을 따라 포털과 동굴을 찾아보세요",Modifier.padding(horizontal=10.dp,vertical=7.dp),color=visual.title,fontSize=9.sp)
                }
            }

            // Compact game event / quest strip.
            Surface(color=visual.hudPanel,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,visual.hudBorder.copy(alpha=.55f))) {
                Row(Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text("🎁",fontSize=22.sp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                        Text(if(attendanceRewardOpened) "오늘의 출석 보물 획득 완료" else "숲의 출석 보물",color=visual.title,fontSize=10.sp,fontWeight=FontWeight.Bold)
                        Text(attendanceMessage,color=visual.body,fontSize=8.sp,maxLines=1)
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
                        Text(if(attendanceBusy) "수령 중" else if(attendanceRewardOpened) "완료 ✓" else "보상 받기",color=visual.hudBorder,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                }
            }
            if(showPremium) TextButton(onClick=onPremium,modifier=Modifier.align(Alignment.End)) { Text("✦ 프리미엄",color=visual.accent,fontSize=9.sp) }
        }

        val placeTitle = when(selectedWorldPlace) {
            "lab" -> "🔮 마음의 연구소"
            "romance" -> "🌹 로맨스 가든"
            "cave" -> "🕯️ 마음의 동굴"
            "treasure" -> "🏛️ 기억의 보물창고"
            "mail" -> "✉ 쪽지함"
            "notice" -> "📜 공지와 이벤트"
            "settings" -> "⚙ 설정"
            else -> ""
        }
        val placeDescription = when(selectedWorldPlace) {
            "lab" -> "고대의 연구소에서 나만의 CORE DNA를 발견해요. 나의 성향과 마음의 패턴을 알아보는 탐험입니다."
            "romance" -> "별빛과 장미가 피어나는 정원에서 사랑할 때의 나를 발견하고, 상대의 마음과 두 사람의 인연을 살펴봐요."
            "cave" -> "동굴의 등불을 따라 상대의 성향을 탐험해요. 모르는 내용은 억지로 추측하지 않고 '잘 모르겠어요'라고 선택할 수 있어요."
            "treasure" -> "지금까지 모은 검사 결과와 리포트를 보관하는 기록의 방이에요."
            "mail" -> "받은 쪽지와 대화를 확인하는 곳입니다."
            "notice" -> "새로운 소식과 이벤트, 모험의 공지를 확인해요."
            "settings" -> "게임의 환경과 계정 설정을 관리합니다."
            else -> ""
        }
        if(selectedWorldPlace != null && selectedWorldPlace in listOf("lab","romance","cave","treasure")) {
            AlertDialog(
                onDismissRequest={selectedWorldPlace=null},containerColor=visual.questPanel,
                title={Text(placeTitle,color=visual.title,fontWeight=FontWeight.Black)},
                text={Text(placeDescription,color=visual.questText,fontSize=13.sp,lineHeight=20.sp)},
                confirmButton={
                    TextButton(onClick={
                        val destination=selectedWorldPlace
                        selectedWorldPlace=null
                        when(destination) {
                            "lab" -> onStart()
                            "romance" -> onFindPartner()
                            "cave" -> onGuessOther()
                            "treasure" -> onInventory()
                        }
                    }) { Text("탐험 시작하기  ›",color=visual.hudBorder,fontWeight=FontWeight.Bold) }
                },
                dismissButton={TextButton(onClick={selectedWorldPlace=null}) { Text("돌아가기",color=visual.questMuted) }}
            )
        } else if(selectedWorldPlace != null) {
            AlertDialog(onDismissRequest={selectedWorldPlace=null},containerColor=visual.questPanel,
                title={Text(placeTitle,color=visual.title,fontWeight=FontWeight.Black)},
                text={Text(placeDescription,color=visual.questText,fontSize=13.sp)},
                confirmButton={TextButton(onClick={selectedWorldPlace=null}) { Text("확인",color=visual.hudBorder) }})
        }
    }
}

@Composable
private fun WorldHudIcon(symbol:String,label:String,onClick:()->Unit) {
    val visual = WorldVisuals.palette
    Surface(Modifier.size(43.dp).clickable(onClick=onClick),color=visual.hudPanel,
        shape=RoundedCornerShape(13.dp),border=BorderStroke(1.dp,visual.hudBorder.copy(alpha=.7f)),shadowElevation=5.dp) {
        Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            Text(symbol,fontSize=17.sp)
            Text(label,color=visual.title,fontSize=7.sp,fontWeight=FontWeight.Bold,maxLines=1)
        }
    }
}

@Composable
private fun WorldMoveButton(symbol:String,onMovingChange:(Boolean)->Unit = {},onClick:()->Unit) {
    val visual = WorldVisuals.palette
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
        color=visual.hudPanelAlt,shape=RoundedCornerShape(11.dp),
        border=BorderStroke(1.dp,visual.hudBorder.copy(alpha=.8f)),shadowElevation=4.dp
    ) {
        Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
            Text(symbol,color=visual.title,fontSize=15.sp,fontWeight=FontWeight.Black)
        }
    }
}

@Composable
private fun WorldPortal(symbol:String,title:String,subtitle:String,modifier:Modifier=Modifier,tint:Color,special:Boolean=false,onClick:()->Unit) {
    val visual = WorldVisuals.palette
    Column(modifier.widthIn(min=132.dp,max=154.dp).clickable(onClick=onClick),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(if(special) 76.dp else 66.dp).background(Brush.radialGradient(listOf(tint.copy(alpha=.48f),visual.hudPanel,Color.Transparent)),androidx.compose.foundation.shape.CircleShape).border(1.dp,tint.copy(alpha=.85f),androidx.compose.foundation.shape.CircleShape),contentAlignment=Alignment.Center) {
            Box(Modifier.size(if(special) 55.dp else 47.dp).background(visual.hudPanelAlt,RoundedCornerShape(24.dp)).border(2.dp,tint.copy(alpha=.95f),RoundedCornerShape(24.dp)),contentAlignment=Alignment.Center) {
                Text(symbol,fontSize=if(special) 31.sp else 26.sp)
            }
        }
        // Always-visible speech-bubble description: no tap required to understand the destination.
        Surface(
            color=if(special) visual.portalRomance else visual.hudPanel,
            shape=RoundedCornerShape(topStart=12.dp,topEnd=12.dp,bottomStart=12.dp,bottomEnd=12.dp),
            border=BorderStroke(1.dp,tint.copy(alpha=.9f)),
            shadowElevation=7.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal=9.dp,vertical=7.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                Text(title,color=visual.title,fontSize=10.sp,fontWeight=FontWeight.Black,maxLines=1)
                Text(subtitle,color=visual.questText,fontSize=8.sp,lineHeight=11.sp,textAlign=TextAlign.Center,maxLines=3)
                Text("탭하여 자세히 보기  ›",color=tint,fontSize=7.sp,fontWeight=FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RomanceGardenScreen(
    modifier: Modifier = Modifier,
    onLoveNbti: () -> Unit,
    onDiscover: () -> Unit,
    onCompatibility: () -> Unit,
    onStory: () -> Unit,
    onBack: () -> Unit
) {
    val visual = WorldVisuals.palette
    val transition = rememberInfiniteTransition(label = "romance_garden_menu")
    val glow by transition.animateFloat(
        initialValue = 0.35f, targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "garden_glow"
    )
    Box(modifier.fillMaxSize()) {
        FantasyStorybookBackdrop(Modifier.matchParentSize())
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("‹ 로비", color = visual.romanceText, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.weight(1f))
                Text("SPECIAL WORLD", color = visual.romanceMuted, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = visual.romancePanel),
                border = BorderStroke(1.dp, visual.romanceBorder.copy(alpha = glow))
            ) {
                Box(Modifier.fillMaxWidth().padding(vertical = 23.dp, horizontal = 20.dp)) {
                    Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("✦  ROMANCE GARDEN  ✦", color = visual.romanceText, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Box(
                            Modifier.size(116.dp)
                                .background(visual.romanceBorder.copy(alpha = 0.10f + glow * 0.10f), RoundedCornerShape(60.dp))
                                .border(1.dp, visual.romanceBorder.copy(alpha = glow), RoundedCornerShape(60.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🌹", fontSize = 58.sp)
                        }
                        Text("로맨스 가든", color = visual.romanceText, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("사랑을 발견하고, 마음을 이해하고, 인연을 가꾸는 곳", color = visual.romanceMuted, fontSize = 12.sp)
                        Text("YOUR LOVE STORY BEGINS HERE", color = visual.romanceMuted, fontSize = 9.sp, letterSpacing = 1.2.sp)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("🌸  정원에서 시작하기", color = visual.romanceText, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.weight(1f))
                Text("4개의 스테이지", color = visual.romanceMuted, fontSize = 10.sp)
            }
            RomanceGardenStage(
                number = "01", symbol = "💗", title = "LOVE NBTI",
                subtitle = "사랑할 때 드러나는 나의 모습 발견하기",
                detail = "나의 연애 성향 알아보기", tint = visual.accent, onClick = onLoveNbti
            )
            RomanceGardenStage(
                number = "02", symbol = "🔎", title = "인연 탐색",
                subtitle = "상대의 마음과 성향을 조심스럽게 살펴보기",
                detail = "상대 성향 탐색", tint = visual.portalLab, onClick = onDiscover
            )
            RomanceGardenStage(
                number = "03", symbol = "💞", title = "궁합의 별자리",
                subtitle = "서로 다른 마음이 만나는 지점 알아보기",
                detail = "연인 궁합 분석", tint = visual.portalRomance, onClick = onCompatibility
            )
            RomanceGardenStage(
                number = "04", symbol = "📜", title = "연인 시나리오",
                subtitle = "선택에 따라 이어지는 관계 이야기와 퀘스트",
                detail = "이야기 시작하기", tint = visual.portalArchive, onClick = onStory
            )
            Text(
                "서로를 점수로 판단하기보다, 마음을 이해하는 모험을 시작해 보세요.",
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                color = visual.romanceText, fontSize = 11.sp, lineHeight = 17.sp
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
    val visual = WorldVisuals.palette
    Card(
        modifier = Modifier.fillMaxWidth().heightIn(min = 94.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, visual.romanceBorder),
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
                Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 15.sp)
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
    val visual = WorldVisuals.palette
    Surface(
        modifier = modifier.height(76.dp).clickable(onClick=onClick),
        color = if(special) visual.portalRomance else visual.hudPanel,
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
                Text(title, color=visual.title, fontSize=11.sp, fontWeight=FontWeight.ExtraBold, maxLines=1)
                Text(subtitle, color=visual.questMuted, fontSize=8.sp, lineHeight=10.sp, maxLines=2)
                Text("탐험 정보 보기  ›", color=tint, fontSize=8.sp, fontWeight=FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorldAdventureMenu(symbol:String,title:String,subtitle:String,tint:Color,onClick:()->Unit,modifier:Modifier=Modifier,special:Boolean=false) {
    val visual = WorldVisuals.palette
    val visual = WorldVisuals.palette
    Surface(
        modifier=modifier.height(62.dp).clickable(onClick=onClick),
        color=if(special) visual.portalRomance else visual.hudPanel,
        shape=RoundedCornerShape(13.dp),
        border=BorderStroke(if(special) 1.5.dp else 1.dp,if(special) visual.portalRomance else visual.hudBorder.copy(alpha=.72f)),
        shadowElevation=4.dp
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal=9.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).fillMaxHeight().background(tint, RoundedCornerShape(3.dp)))
            Spacer(Modifier.width(8.dp))
            Text(symbol,fontSize=22.sp)
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                Text(title,color=visual.title,fontSize=11.sp,fontWeight=FontWeight.ExtraBold,maxLines=1)
                Text(subtitle,color=visual.questMuted,fontSize=8.sp,lineHeight=10.sp,maxLines=2)
            }
            if(special) Text("SPECIAL",color=visual.accentAlt,fontSize=7.sp,fontWeight=FontWeight.Black,letterSpacing=.6.sp)
            Text("›",color=if(special) visual.accentAlt else visual.hudBorder,fontSize=18.sp,fontWeight=FontWeight.Black)
        }
    }
}

@Composable
private fun FeatureCard(emoji: String, title: String, description: String, tint: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
    val visual = WorldVisuals.palette
    ComposeCanvas(Modifier.size(66.dp)) {
        val cx = size.width / 2f
        val faceY = size.height * .37f
        val skin = if (isSecond) Color(0xFFFFD8C7) else Color(0xFFFFE0CF)
        val hair = if (isSecond) visual.accentAlt else visual.questPanel
        val clothes = if (isSecond) visual.portalLab else visual.portalRomance
        drawRoundRect(color = clothes, topLeft = Offset(cx - size.width * .31f, size.height * .57f), size = Size(size.width * .62f, size.height * .48f), cornerRadius = CornerRadius(size.width * .2f))
        drawCircle(skin, radius = size.width * .27f, center = Offset(cx, faceY))
        drawArc(color = hair, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - size.width * .28f, faceY - size.width * .29f), size = Size(size.width * .56f, size.width * .56f))
        drawCircle(visual.questPanel, radius = size.width * .025f, center = Offset(cx - size.width * .09f, faceY + size.width * .025f))
        drawCircle(visual.questPanel, radius = size.width * .025f, center = Offset(cx + size.width * .09f, faceY + size.width * .025f))
        drawCircle(Color(0xFFF1A0A5), radius = size.width * .035f, center = Offset(cx - size.width * .15f, faceY + size.width * .12f))
        drawCircle(Color(0xFFF1A0A5), radius = size.width * .035f, center = Offset(cx + size.width * .15f, faceY + size.width * .12f))
        val smile = Path().apply { moveTo(cx - size.width * .07f, faceY + size.width * .13f); quadraticTo(cx, faceY + size.width * .21f, cx + size.width * .07f, faceY + size.width * .13f) }
        drawPath(smile, Color(0xFF9A5D68), style = Stroke(width = size.width * .025f))
    }
}
@Composable
private fun QuestionIllustration(index: Int, answered: Boolean = false) {
    val visual = WorldVisuals.palette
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
                Brush.linearGradient(listOf(visual.romanceCard, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.background)),
                RoundedCornerShape(22.dp)
            )
    ) {
        Text(appText("✦"), Modifier.align(Alignment.TopStart).padding(start = 22.dp, top = 15.dp),
            color = visual.accentAlt, fontSize = 19.sp)
        Text(appText("✧"), Modifier.align(Alignment.TopEnd).padding(end = 28.dp, top = 24.dp),
            color = visual.portalRomance, fontSize = 23.sp)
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
                Text(appText("마음의 장면"), color = visual.accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.size(66.dp).background(Color.White.copy(alpha = .82f), RoundedCornerShape(23.dp)),
                contentAlignment = Alignment.Center) { IllustratedCharacter(true) }
        }
        if (answered) {
            Text(
                "✦  ✧  ✦",
                Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
                color = visual.accent,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(scene.third, Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 14.dp), fontSize = 22.sp)
        Column(Modifier.align(Alignment.BottomStart).padding(start = 17.dp, bottom = 13.dp)) {
            Text(appText("SCENE ") + (index.mod(scenes.size) + 1),
                color = visual.accent, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Text(appText(scene.second), color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AssessmentScreen(modifier: Modifier = Modifier, connection: SupabaseConnection, onReportReady: (LoveDnaReport) -> Unit = {}, onOpenRelationship: (RelationshipContext, Int) -> Unit = { _, _ -> }) {
    val visual = WorldVisuals.palette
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
        runCatching { CloudProfileApi.getMyLoveAssessmentLevel(connection) }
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

    Box(
        modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(LoveUi.SurfaceSoft, LoveUi.RoseSoft, LoveUi.Canvas))
        )
    ) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 17.dp, top = 18.dp, end = 17.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!started && !showReport) item {
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Card(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = visual.questPanel)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("✦  YOUR INNER UNIVERSE", color = visual.accentAlt, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                        Text(appText("나를 알아가는\n네 개의 별자리"), color = LoveUi.Surface, fontSize = 23.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold)
                        Text(appText("나의 본질부터 우정·일·가족 안의 모습까지, 각 스테이지를 탐험해 보세요."), color = visual.questMuted, fontSize = 13.sp, lineHeight = 20.sp)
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
                            Card(
                                onClick = { if (menu.first == null) startAssessment(0, false) else menu.first?.let { onOpenRelationship(it, 0) } },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(17.dp),
                                colors = CardDefaults.cardColors(containerColor = if (menu.first == null) LoveUi.RoseTint else LoveUi.Surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (menu.first == null) LoveUi.Outline else LoveUi.Outline)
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
        item {
            Text(appText("나의 본질 검사 · CORE DNA"), color = Rose, fontWeight = FontWeight.Bold)
            Text(appText("나의 사랑 방식은\n어떤 모습일까요?"), fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
            Text(appText("MBTI를 넘어 관계에서 드러나는 16개 핵심 영역과 128개 세부 요소를 살펴봅니다."),
                color = LoveUi.MutedSoft, lineHeight = 21.sp)
            Text(appText("총 384개 질문 풀에서 이전에 받은 문항은 제외하고, 영역별 균형을 맞춰 새 질문을 출제해요."),
                color = LoveUi.Muted, fontSize = 13.sp, lineHeight = 20.sp)
        }
        if (!started && !showReport) {
            item {
                Card(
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
                Card(
                    shape = RoundedCornerShape(23.dp),
                    colors = CardDefaults.cardColors(containerColor = visual.questPanel),
                    border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✦", color = visual.accent, fontSize = 19.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(appText("마음 탐험 스테이지"), color = LoveUi.Surface, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.weight(1f))
                            Text(appText("별 ${completedDepth + 1} / 3"), color = visual.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        listOf(
                            Triple("01", "첫 번째 별 · 나의 기본 성향", "16문항 · 핵심 성향 발견"),
                            Triple("02", "두 번째 별 · 관계 패턴", "48문항 · 더 깊은 나 탐험"),
                            Triple("03", "세 번째 별 · 마음의 심층", "128문항 · 세밀한 성향 분석")
                        ).forEachIndexed { i, stage ->
                            val unlocked = i <= completedDepth + 1
                            val selectedStage = depth == i
                            Card(
                                onClick = { if (unlocked) { depth = i; currentQuestionIndex = 0 } },
                                enabled = unlocked,
                                shape = RoundedCornerShape(17.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        selectedStage -> visual.questOptionSelected
                                        unlocked -> visual.questOption
                                        else -> visual.questPanel
                                    },
                                    disabledContainerColor = visual.questPanel
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    if (selectedStage) 2.dp else 1.dp,
                                    if (selectedStage) visual.accent else visual.questMuted
                                )
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        Modifier.size(42.dp).background(
                                            if (i <= completedDepth) visual.accentAlt else visual.questMuted,
                                            RoundedCornerShape(14.dp)
                                        ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            if (i <= completedDepth) "★" else if (unlocked) "✧" else "🔒",
                                            color = visual.accent, fontSize = 17.sp
                                        )
                                    }
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(appText(stage.second), color = LoveUi.Surface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(appText(stage.third), color = visual.questMuted, fontSize = 11.sp)
                                    }
                                    if (selectedStage) Text(appText("선택됨"), color = visual.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    else if (i <= completedDepth) Text(appText("완료"), color = visual.success, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    else if (!unlocked) Text(appText("잠김"), color = visual.questMuted, fontSize = 10.sp)
                                }
                            }
                        }
                        Text(
                            appText("첫 단계부터 차례로 탐험해요. 검사는 광고 없이 진행되며, 모든 답변은 자동으로 저장됩니다."),
                            color = visual.questMuted, fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                }
                Button(
                    onClick = { startAssessment(depth, false) },
                    enabled = !preparingQuestions,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = visual.accent)
                ) {
                    if (preparingQuestions) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = LoveUi.Surface)
                    else Text(appText("✦  선택한 스테이지 입장하기"), fontWeight = FontWeight.ExtraBold)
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
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        QuestionIllustration(index, answered = selected > 0)
                        AssessmentQuestionPrompt(
                            number = index + 1,
                            prompt = question.prompt,
                            context = question.context,
                            section = "CORE DNA · 나를 알아가는 시간"
                        )
                        Text(appText("정답은 없어요. 평소의 나와 더 가까운 모습을 골라주세요."), color = LoveUi.Muted, fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium)
                        AssessmentAnswerScale(
                            selected = selected,
                            leftLabel = question.leftChoice,
                            rightLabel = question.rightChoice,
                            onSelect = { answers[question.id] = it }
                        )
                        Surface(
                            color = if (selected > 0) LoveUi.RoseSoft else LoveUi.SurfaceSoft,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(if (selected > 0) "🌟" else "💗", fontSize = 17.sp)
                                Text(
                                    appText(
                                        if (selected > 0) "좋아요. 나의 마음을 한 조각 더 발견했어요!"
                                        else "답을 선택하면 캐릭터와 함께 마음의 별이 반짝여요."
                                    ),
                                    color = LoveUi.Rose,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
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
                Card(
                    shape = RoundedCornerShape(25.dp),
                    colors = CardDefaults.cardColors(containerColor = visual.questPanel),
                    border = androidx.compose.foundation.BorderStroke(1.dp, visual.accent)
                ) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.fillMaxWidth().height(92.dp).background(
                                Brush.horizontalGradient(listOf(visual.questPanelAlt, visual.questPanel, visual.questPanelAlt)),
                                RoundedCornerShape(18.dp)
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("✦   ★   ✦", color = visual.accent, fontSize = 22.sp)
                                Text(appText("QUEST CLEAR"), color = LoveUi.Surface, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                            }
                        }
                        Text(appText("🌷  마음 탐험을 완료했어요!"), color = visual.accent, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text(appText("모든 답변을 마쳤어요. 이제 당신의 이야기를 천천히 읽어볼 시간입니다."), color = LoveUi.Surface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = visual.questPanelAlt,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder.copy(alpha = .4f))
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(appText("이번 탐험의 기록"), color = visual.accentAlt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.weight(1f))
                                    Text(appText("LEVEL ${depth + 1}"), color = visual.accent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "${report.answeredCount}개 답변 완료" to "✦",
                                        "${report.dimensions.size}개 마음 영역" to "♡"
                                    ).forEach { (label, symbol) ->
                                        Surface(color = visual.questPanelAlt, shape = RoundedCornerShape(11.dp)) {
                                            Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(symbol, color = visual.accent, fontSize = 12.sp)
                                                Spacer(Modifier.width(5.dp))
                                                Text(appText(label), color = LoveUi.Surface, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                                Text(appText("한 문항씩 쌓아 온 답변이 나만의 관계 이야기가 되었어요."), color = visual.questMuted, fontSize = 11.sp, lineHeight = 17.sp)
                            }
                        }
                        Text(appText("검사 결과는 당신을 규정하는 이름표가 아니라, 스스로를 이해하기 위한 작은 거울입니다."), color = visual.questMuted, fontSize = 12.sp, lineHeight = 19.sp)
                        OutlinedButton(onClick = {
                            answers.remove(questions.last().id)
                            currentQuestionIndex = questions.lastIndex
                        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(appText("답변 다시 살펴보기")) }
                        Button(
                            onClick = {
                                completedDepth = maxOf(completedDepth, depth)
                                started = false
                                showReport = true
                                shareScope.launch {
                                    runCatching { CloudProfileApi.updateMyLoveAssessmentLevel(connection, depth + 1) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(17.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = visual.accent)
                        ) { Text(appText("✧  나의 발견 보상 열기"), fontWeight = FontWeight.ExtraBold) }
                    }
                }
            }
        } else {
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
                val discoveryHighlights = report.dimensions
                    .sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }
                    .take(3)
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = visual.questPanelAlt),
                    border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder)
                ) {
                    Box(
                        Modifier.fillMaxWidth().background(
                            Brush.linearGradient(listOf(visual.questPanelAlt, visual.questPanelAlt, visual.questPanel))
                        )
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text("✦  MY DISCOVERY BOOK", color = visual.accentAlt, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                                    Text(appText("나의 마음 발견 도감"), color = LoveUi.Surface, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(appText("이번 응답에서 조금 더 선명하게 드러난 세 가지 단서예요."), color = visual.questMuted, fontSize = 12.sp, lineHeight = 18.sp)
                                }
                                Box(
                                    Modifier.size(82.dp).background(LoveUi.RoseSoft, RoundedCornerShape(25.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IllustratedCharacter(false)
                                }
                            }
                            Surface(
                                color = visual.questBorder.copy(alpha = .4f),
                                shape = RoundedCornerShape(50.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder.copy(alpha = .4f))
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text("✦", color = visual.accentAlt, fontSize = 11.sp)
                                    Text(
                                        appText("응답 기반 자기이해 리포트 · ${report.dimensions.size}개 영역"),
                                        color = visual.questText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            discoveryHighlights.forEachIndexed { index, highlight ->
                                Surface(
                                    color = visual.questPanelAlt,
                                    shape = RoundedCornerShape(15.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder.copy(alpha = .35f))
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            Modifier.size(30.dp).background(visual.accentAlt, RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("${index + 1}", color = LoveUi.Ink, fontSize = 13.sp, fontWeight = FontWeight.Black)
                                        }
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(appText(highlight.dimension.title), color = LoveUi.Surface, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                            Text(appText(highlight.tendency), color = visual.accentAlt, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text("✧", color = visual.accentAlt, fontSize = 18.sp)
                                    }
                                }
                            }
                            Text(
                                appText("이 도감은 이번 검사 응답을 바탕으로 만든 참고 기록이에요. 시간이 지나 다른 모습이 발견되어도 괜찮아요."),
                                color = visual.questMuted,
                                fontSize = 11.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(appText("💌  당신에게 보내는 발견의 편지"), color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold)
                        Text(appText("당신은 어떤 한 가지 성향으로 설명될 수 있는 사람이 아니에요."), fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                        if (standout != null) {
                            Text(appText("이번 응답에서는 ‘${standout.dimension.title}’ 영역에서 ‘${standout.tendency}’ 경향이 비교적 두드러졌어요. 이것은 당신의 전부가 아니라, 관계에서 중요하게 여기는 한 가지 단서입니다."), color = Ink, lineHeight = 23.sp)
                        }
                        Text(appText("때로는 나의 방식이 누군가에게 낯설 수 있고, 나 역시 상대의 방식을 이해하기 어려울 수 있어요. 그 차이는 누가 옳고 그른지 가르는 기준이 아니라, 서로에게 마음을 전하는 방법을 찾아가는 출발점입니다."), color = Ink, lineHeight = 23.sp)
                        Text(appText("당신은 고쳐야 할 사람이 아니라, 더 깊이 이해받고 이해할 가치가 있는 사람입니다. 오늘 발견한 작은 단서를 자신을 다정하게 대하는 시작으로 삼아보세요."), color = LoveUi.Rose, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp)
                    }
                }
            }
            if (standout != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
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
                            Text(appText(standout.conversationTip), color = LoveUi.Muted, fontSize = 13.sp, lineHeight = 21.sp)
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
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                ) {
                    Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(38.dp).background(
                                    Brush.linearGradient(listOf(LoveUi.RoseSoft, LoveUi.SurfaceSoft)),
                                    RoundedCornerShape(13.dp)
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✧", color = LoveUi.RoseAccent, fontSize = 21.sp, fontWeight = FontWeight.Black)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(appText("DISCOVERY ${if (index + 1 < 10) "0" else ""}${index + 1}"), color = LoveUi.LavenderAccent, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                Text(appText(result.dimension.title), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                            Surface(color = LoveUi.RoseTint, shape = RoundedCornerShape(50.dp)) {
                                Text(appText(result.tendency), modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = LoveUi.RoseAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(appText(result.dimension.leftPole), color = LoveUi.MutedSoft, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(appText("${result.rightPercent}%"), color = Rose, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            Text(appText(result.dimension.rightPole), color = LoveUi.MutedSoft, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                        }
                        LinearProgressIndicator(
                            progress = { result.rightPercent.coerceIn(0, 100) / 100f },
                            modifier = Modifier.fillMaxWidth().height(9.dp),
                            color = Rose,
                            trackColor = LoveUi.Outline
                        )
                        Text(appText(result.dimension.description), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                        Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(14.dp)) {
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
                    ProfessionalAssessmentReportEngine.createCore(report),
                    connection
                )
            }
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) {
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
    initialNbtiLevel: Int = 0
) {
    val visual = WorldVisuals.palette
    val visual = WorldVisuals.palette
    val answers = remember { mutableStateMapOf<String, Int>() }
    val partnerAnswers = remember { mutableStateMapOf<String, Int>() }
    var partnerDepth by remember { mutableIntStateOf(0) }
    val partnerQuestions = remember(partnerDepth) { LoveDnaEngine.questionsForDepth(partnerDepth) }
    var partnerType by remember { mutableStateOf("") }
    var relationshipContext by remember(initialContext) { mutableStateOf(initialContext) }
    var selectedNbtiQuestions by remember { mutableStateOf<List<MbtiQuestion>>(emptyList()) }
    var nbtiLevel by remember(initialContext, initialNbtiLevel) { mutableIntStateOf(initialNbtiLevel.coerceIn(0, 2)) }
    var nbtiCompletedLevel by remember { mutableIntStateOf(0) }
    var nbtiPreparing by remember { mutableStateOf(false) }
    var nbtiQuestionError by remember { mutableStateOf("") }
    var showResult by remember { mutableStateOf(false) }
    var progressLoadedFor by remember { mutableStateOf("") }
    val progressIdentity = "${connection.accessToken}:${relationshipContext.name}:${nbtiLevel}"
    var nbtiCurrentQuestionIndex by remember(progressIdentity) { mutableIntStateOf(0) }
    val context = LocalContext.current
    val nbtiScope = rememberCoroutineScope()
    LaunchedEffect(progressIdentity) {
        nbtiCurrentQuestionIndex = 0
        progressLoadedFor = ""
        answers.clear()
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
        if (progressLoadedFor == progressIdentity && !nbtiPreparing &&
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
        ProfessionalRelationshipReportEngine.create(
            contextCompatibility, selfReport, partnerLoveReport, coachPlan
        )
    } else null

    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item { RelationshipNetworkPanel(connection, selfReport, contextCompatibility, relationshipContext) }
        item {
            LoveScreenHeading(
                "MY RELATIONSHIP NETWORK",
                "나와 주변 사람의 관계를 더 깊이 이해하는 공간",
                "친구, 가족, 직장 동료 등 소중한 관계에서 서로의 모습을 이해하고 실제 생활에서 더 편안하게 소통하는 방법을 찾아보세요."
            )
            Card(
                onClick = onGuessOther,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = LoveUi.RoseSoft),
                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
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
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) {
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
                                Card(
                                    onClick = { relationshipContext = option.first; nbtiLevel = 0; nbtiCompletedLevel = 0 },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) LoveUi.RoseTint else LoveUi.SurfaceSoft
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
                                        Text(appText(if (selected) "선택됨" else "궁합 알아보기"), color = LoveUi.Muted, fontSize = 10.sp)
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
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(appText("🫶"), fontSize = 23.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(appText("궁합 점수는 관계의 우열이나 성공 가능성이 아니라, 두 사람의 응답에서 나타난 공통점과 조율할 부분을 이해하기 위한 참고 지표입니다."), color = LoveUi.Muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
            Text(appText("공식 MBTI 검사가 아닌 자기이해용 참고 도구입니다. 상대방의 결과와 리포트는 본인의 동의가 있을 때만 확인하고 공유할 수 있습니다."), color = LoveUi.Muted, fontSize = 11.sp, lineHeight = 17.sp)
        }
        if (relationshipContext == RelationshipContext.ROMANTIC && AppFeatureFlags.romanticDiscoveryAvailable) {
            if (seekingRomantic) {
                item { MatchQueueCard(connection) }
                item { MemberDiscoveryCard(connection) }
            } else item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.SurfaceSoft)) {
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
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(appText("먼저 나의 LOVE DNA 검사를 완료해 주세요."), fontWeight = FontWeight.Bold)
                        Text(appText("성향검사 탭에서 16문항 이상 답하고 결과를 열면, 이 화면에서 나와 상대방의 128개 세부 성향을 비교할 수 있습니다."), color = Ink, lineHeight = 21.sp)
                    }
                }
            }
        }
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
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = visual.questPanel),
                border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder)
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✦", color = visual.accent, fontSize = 18.sp)
                        Spacer(Modifier.width(7.dp))
                        Text(appText("관계 탐험 스테이지"), color = LoveUi.Surface, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Spacer(Modifier.weight(1f))
                        Text(appText("별 ${nbtiCompletedLevel.coerceAtMost(3)} / 3"), color = visual.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    listOf(
                        Triple("01", "첫 번째 별 · 관계의 시작", "16문항 · 기본 소통 성향"),
                        Triple("02", "두 번째 별 · 관계의 흐름", "48문항 · 반복되는 관계 패턴"),
                        Triple("03", "세 번째 별 · 마음의 깊이", "128문항 · 심층 관계 분석")
                    ).forEachIndexed { level, stage ->
                        val unlocked = level == 0 || level <= nbtiCompletedLevel
                        val selectedStage = nbtiLevel == level
                        Card(
                            onClick = { if (unlocked && !nbtiPreparing) { nbtiLevel = level; showResult = false } },
                            enabled = unlocked && !nbtiPreparing,
                            shape = RoundedCornerShape(15.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedStage) visual.questOptionSelected else visual.questOption,
                                disabledContainerColor = visual.questPanel
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                if (selectedStage) 2.dp else 1.dp,
                                if (selectedStage) visual.accent else visual.questMuted
                            )
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Text(
                                    if (level < nbtiCompletedLevel) "★" else if (unlocked) "✧" else "🔒",
                                    color = visual.accent, fontSize = 17.sp
                                )
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(appText(stage.second), color = LoveUi.Surface, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(appText(stage.third), color = visual.questMuted, fontSize = 10.sp)
                                }
                                if (selectedStage) Text(appText("선택됨"), color = visual.accent, fontSize = 10.sp)
                                else if (!unlocked) Text(appText("잠김"), color = visual.questMuted, fontSize = 10.sp)
                            }
                        }
                    }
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
        if (selectedNbtiQuestions.isNotEmpty()) {
            item {
                val index = nbtiCurrentQuestionIndex.coerceIn(0, selectedNbtiQuestions.lastIndex)
                val q = selectedNbtiQuestions[index]
                val selected = answers[q.id] ?: 0
                val allAnswered = selectedNbtiQuestions.all { answers.containsKey(it.id) }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(appText("✦ 마음 탐험 진행"), color = LoveUi.Rose, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(Modifier.weight(1f))
                                Text(
                                    appText("${index + 1} / ${selectedNbtiQuestions.size}"),
                                    color = visual.accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (index + 1).toFloat() / selectedNbtiQuestions.size },
                                modifier = Modifier.fillMaxWidth(),
                                color = visual.accentAlt,
                                trackColor = LoveUi.Outline
                            )
                            Text(
                                appText(if (selected > 0) "이 문항의 답변을 저장했어요." else "천천히 생각하고 가장 가까운 답을 골라보세요."),
                                color = LoveUi.MutedStrong, fontSize = 12.sp
                            )
                        }
                    }
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) {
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
                                onSelect = { answers[q.id] = it; showResult = false }
                            )
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { nbtiCurrentQuestionIndex = (index - 1).coerceAtLeast(0) },
                            enabled = index > 0 && !nbtiPreparing,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(15.dp)
                        ) { Text(appText("← 이전")) }
                        if (index < selectedNbtiQuestions.lastIndex) {
                            Button(
                                onClick = { nbtiCurrentQuestionIndex = (index + 1).coerceAtMost(selectedNbtiQuestions.lastIndex) },
                                enabled = !nbtiPreparing,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(15.dp)
                            ) { Text(appText("다음 질문 →")) }
                        } else {
                            Button(
                                onClick = {
                                    nbtiCompletedLevel = maxOf(nbtiCompletedLevel, nbtiLevel + 1)
                                    RelationshipNbtiProgressStore.saveCompletedLevel(
                                        context, accessToken, relationshipContext, nbtiCompletedLevel
                                    )
                                    showResult = true
                                },
                                enabled = !nbtiPreparing && allAnswered &&
                                    selectedNbtiQuestions.size == RelationshipNbtiQuestionBank.questionsForLevel(nbtiLevel),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(15.dp)
                            ) { Text(appText("결과 확인 ✦")) }
                        }
                    }
                    if (!allAnswered && index == selectedNbtiQuestions.lastIndex) {
                        Text(
                            appText("아직 답하지 않은 문항이 있어요. 이전 질문으로 돌아가 답변을 완료해 주세요."),
                            color = LoveUi.RoseAccent, fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                }
            }
        }
        if (showResult) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = visual.questPanel),
                    border = androidx.compose.foundation.BorderStroke(1.dp, visual.accent)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("✦   ★   ✦", color = visual.accent, fontSize = 23.sp)
                        Text(appText("RELATION QUEST CLEAR"), color = LoveUi.Surface, fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text(appText("LEVEL ${nbtiLevel + 1} 탐험을 완료했어요!"), color = visual.accent, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Text(appText("이번 관계에서 발견한 나의 모습을 확인해 보세요."), color = visual.questMuted, fontSize = 12.sp)
                    }
                }
                if (nbtiLevel < 2) {
                    Button(
                        onClick = {
                            nbtiCompletedLevel = maxOf(nbtiCompletedLevel, nbtiLevel + 1)
                            RelationshipNbtiProgressStore.saveCompletedLevel(
                                context, accessToken, relationshipContext, nbtiCompletedLevel
                            )
                            nbtiLevel += 1
                            showResult = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !nbtiPreparing
                    ) { Text(appText("다음 단계로 이어가기")) }
                } else {
                    Text(appText("3단계 심층 검사를 모두 완료했어요. 관계의 변화에 따라 나중에 다시 살펴볼 수 있습니다."), color = LoveUi.MutedStrong, fontSize = 13.sp)
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = visual.questPanelAlt),
                    border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder)
                ) {
                    Column(
                        Modifier.fillMaxWidth().background(
                            Brush.linearGradient(listOf(visual.questPanelAlt, visual.questPanelAlt, visual.questPanel))
                        ).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("✦  MY RELATIONSHIP DISCOVERY", color = visual.accentAlt, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                                Text(appText("${relationshipContext.label} 마음 발견 도감"), color = LoveUi.Surface, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                Text(appText("이번 응답을 바탕으로 살펴본 나의 관계 성향이에요."), color = visual.questMuted, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                            Box(
                                Modifier.size(82.dp).background(LoveUi.RoseSoft, RoundedCornerShape(25.dp)),
                                contentAlignment = Alignment.Center
                            ) { IllustratedCharacter(false) }
                        }
                        Surface(color = visual.questPanelAlt, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder.copy(alpha = .4f))) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(appText("이번 응답에서 가까웠던 유형"), modifier = Modifier.weight(1f), color = visual.accentAlt, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(appText("응답 ${self.answeredCount}개"), color = visual.questMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text(self.type, color = LoveUi.Surface, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                                Text(appText("확정된 성격 판정이 아닌, 현재 응답을 바탕으로 한 자기이해용 추정이에요."), color = visual.questMuted, fontSize = 11.sp, lineHeight = 17.sp)
                            }
                            Surface(
                                color = visual.questBorder.copy(alpha = .4f),
                                shape = RoundedCornerShape(50.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder.copy(alpha = .4f))
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text("✦", color = visual.accentAlt, fontSize = 11.sp)
                                    Text(
                                        appText("응답 기반 자기이해 리포트 · ${self.answeredCount}개 응답"),
                                        color = visual.questText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                ) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(appText("나의 관계 리포트 읽는 순서"), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf("유형 발견", "응답 패턴", "관계 해석", "실천 제안").forEachIndexed { index, label ->
                                if (index > 0) Text("›", color = LoveUi.MutedSoft, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = if (index == 0) LoveUi.RoseSoft else LoveUi.Surface,
                                    shape = RoundedCornerShape(9.dp)
                                ) {
                                    Text(appText(label), modifier = Modifier.padding(horizontal = 3.dp, vertical = 8.dp), color = if (index == 0) LoveUi.RoseAccent else LoveUi.MutedStrong, fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) {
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
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(appText("이번 응답에서 가까웠던 유형"), color = Rose, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(self.type, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Ink, letterSpacing = 2.sp)
                        Text(appText("이번 응답에서 상대적으로 편안하다고 선택한 방향을 조합한 자기이해용 추정 유형입니다."), color = LoveUi.MutedStrong, lineHeight = 22.sp, fontSize = 14.sp)
                        Divider(color = LoveUi.SurfaceTint)
                        Text(appText("나와 가까운 MBTI 유형 TOP 3"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Text(appText("네 가지 선호 축의 응답 점수와 각 유형의 조합이 얼마나 가까운지 비교했어요. 확률이나 성격의 정확도를 뜻하지는 않습니다."), color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 20.sp)
                        RomanticMbtiEngine.topThreeTypes(self).forEachIndexed { rank, match ->
                            Surface(
                                color = if (rank == 0) LoveUi.RoseSoft else LoveUi.SurfaceSoft,
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (rank == 0) LoveUi.Outline else LoveUi.SurfaceSoft
                                )
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = if (rank == 0) LoveUi.RoseSoft else LoveUi.SurfaceSoft,
                                            shape = RoundedCornerShape(9.dp)
                                        ) {
                                            Text(
                                                appText("${rank + 1}위"),
                                                Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                color = if (rank == 0) Rose else LoveUi.LavenderAccent,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(match.type, modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                        Text(appText("근접도 ${match.similarityPercent}%"), color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                    LinearProgressIndicator(
                                        progress = { match.similarityPercent.coerceIn(0, 100) / 100f },
                                        modifier = Modifier.fillMaxWidth().height(7.dp),
                                        color = if (rank == 0) Rose else visual.accentAlt,
                                        trackColor = LoveUi.Outline
                                    )
                                    Text(appText(match.description), color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 17.sp)
                                }
                            }
                        }
                        Divider(color = LoveUi.SurfaceTint)
                        Text(appText("나의 관계 선호 네 가지 축"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        self.axes.forEachIndexed { index, axis ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier.size(32.dp).background(
                                                Brush.linearGradient(listOf(LoveUi.RoseSoft, LoveUi.SurfaceSoft)),
                                                RoundedCornerShape(11.dp)
                                            ),
                                            contentAlignment = Alignment.Center
                                        ) { Text("✧", color = LoveUi.RoseAccent, fontSize = 18.sp, fontWeight = FontWeight.Black) }
                                        Spacer(Modifier.width(9.dp))
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(appText("DISCOVERY ${if (index + 1 < 10) "0" else ""}${index + 1}"), color = LoveUi.LavenderAccent, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                            Text(appText(axis.axis), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Surface(color = LoveUi.RoseTint, shape = RoundedCornerShape(50.dp)) {
                                            Text(appText(axis.preference.toString()), Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = LoveUi.RoseAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(appText("반대 방향"), Modifier.weight(1f), color = LoveUi.MutedSoft, fontSize = 10.sp)
                                        Text(appText("${axis.rightPercent}%"), color = Rose, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { axis.rightPercent.coerceIn(0, 100) / 100f },
                                        modifier = Modifier.fillMaxWidth().height(8.dp),
                                        color = Rose,
                                        trackColor = LoveUi.Outline
                                    )
                                    val nuanceAxis = nuance.axes.getOrNull(index)
                                    if (nuanceAxis != null) {
                                        Surface(
                                            color = LoveUi.SurfaceSoft,
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Column(
                                                Modifier.fillMaxWidth().padding(11.dp),
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(
                                                    appText("응답에서 보인 패턴 · ${nuanceAxis.pattern}"),
                                                    color = LoveUi.LavenderAccent,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    appText(nuanceAxis.explanation),
                                                    color = LoveUi.MutedStrong,
                                                    fontSize = 12.sp,
                                                    lineHeight = 19.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(50.dp)) {
                            Text(
                                appText("✦  PATTERN INSIGHT"),
                                Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = LoveUi.LavenderAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(appText("답변의 결을 함께 살펴볼게요"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text(appText(nuance.overallExplanation), color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                        nuance.axes.forEach { axis ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(axis.axisLabel, modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(50.dp)) {
                                        Text(axis.pattern, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = LoveUi.LavenderAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(axis.explanation, color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 21.sp)
                            }
                        }
                        Divider(color = LoveUi.SurfaceTint)
                        Text(nuance.reflectionPrompt, color = LoveUi.Rose, fontSize = 12.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold)
                        nuance.insightLenses.forEach { lens ->
                            Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(15.dp)) {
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
                            Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(15.dp)) {
                                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(knowledge.domain, color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    Text(appText(knowledge.title), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    Text(knowledge.explanation, color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 21.sp)
                                    Text(appText("오늘의 적용"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(knowledge.practice, color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
                                    if (knowledge.sourceNotes.isNotEmpty()) {
                                        Text(appText("참고한 이론과 자료"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        knowledge.sourceNotes.forEach { source ->
                                            Text(source, color = LoveUi.Muted, fontSize = 10.sp, lineHeight = 15.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(50.dp)) {
                            Text(
                                appText("✧  RELATIONSHIP GUIDE"),
                                Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = LoveUi.LavenderAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(contextInsight.contextTitle + "에 맞춘 관계 해석", color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text(appText("검사 답변에서 드러난 경향을 실제 관계에서 활용할 수 있도록 정리했어요."), color = LoveUi.MutedSoft, fontSize = 12.sp, lineHeight = 19.sp)
                        Text(contextInsight.overview, color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                        contextInsight.axisInsights.forEachIndexed { index, insight ->
                            Surface(
                                color = LoveUi.SurfaceSoft,
                                shape = RoundedCornerShape(18.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(10.dp)) {
                                            Text("0" + (index + 1), modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = LoveUi.LavenderAccent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Spacer(Modifier.width(9.dp))
                                        Text(appText(insight.axisLabel), modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Surface(color = LoveUi.Surface, shape = RoundedCornerShape(50.dp)) {
                                            Text(appText(insight.pattern), modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = LoveUi.LavenderAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(appText(insight.tendency), color = Ink, fontSize = 13.sp, lineHeight = 20.sp)
                                    Divider(color = LoveUi.Outline)
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text(appText("관계에서 발휘되는 강점"), color = LoveUi.RoseAccent, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                        Text(appText(insight.helpfulSide), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                                    }
                                    Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(12.dp)) {
                                        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(appText("조금 더 살펴보면 좋은 부분"), color = LoveUi.RoseAccent, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                            Text(appText(insight.watchPoint), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                                        }
                                    }
                                    Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(12.dp)) {
                                        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(appText("바로 써볼 대화 제안"), color = visual.success, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                            Text(appText(insight.conversationPrompt), color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                                        }
                                    }
                                }
                            }
                        }
                        if (contextInsight.weeklyPractice.isNotEmpty()) {
                            Surface(
                                color = LoveUi.SurfaceSoft,
                                shape = RoundedCornerShape(18.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = LoveUi.RoseSoft, shape = RoundedCornerShape(10.dp)) {
                                            Text("♡", Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = visual.accentAlt, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(Modifier.width(9.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(appText("이번 주 관계 연습"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                            Text(appText("작은 행동 하나부터 편안하게 시도해 보세요."), color = LoveUi.MutedSoft, fontSize = 11.sp)
                                        }
                                    }
                                    contextInsight.weeklyPractice.forEachIndexed { index, practice ->
                                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                            Surface(color = LoveUi.Surface, shape = RoundedCornerShape(9.dp)) {
                                                Text((index + 1).toString(), modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = LoveUi.RoseAccent, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                            }
                                            Text(appText(practice), modifier = Modifier.weight(1f), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 19.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                ProfessionalReportOverviewCard(
                    ProfessionalAssessmentReportEngine.createContext(contextInsight, nuance),
                    connection
                )
            }
            item {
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
                                nbtiCurrentQuestionIndex = 0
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
                ) { Text(appText("다른 질문으로 다시 탐험하기")) }
            }
            item {
                Text(appText("상대방 MBTI"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                OutlinedTextField(value = partnerType, onValueChange = { partnerType = it.uppercase().filter { ch -> ch.isLetter() }.take(4) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(appText("예: ENFP")) })
                Text(appText("상대방의 유형을 알고 있다면 입력하세요. 아래 LOVE DNA 검사는 유형을 모르는 경우에도 진행할 수 있습니다."), color = LoveUi.MutedStrong, fontSize = 14.sp)
            }
            if (validPartner && analysis != null) {
                item {
                    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) {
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
                Divider(color = LoveUi.Outline)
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
            items(partnerQuestions.size) { index ->
                val q = partnerQuestions[index]
                val selected = partnerAnswers[q.id] ?: 0
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) {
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
                    }
                }
            }
            if (facetComparison != null) {
                item {
                    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.SurfaceSoft)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(appText("관계 유형별 성향 비교"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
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
                                Text(appText("${report.alignmentIndex}점"), color = Ink, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                                Text(appText("관계 성향 조율 지수 · ${report.context.label}"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                LinearProgressIndicator(progress = { report.alignmentIndex / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = visual.accent)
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
                                Text(report.interpretationNote, color = LoveUi.Muted, fontSize = 12.sp, lineHeight = 19.sp)
                            }
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(appText("♡"), color = Rose, fontSize = 22.sp)
                                Spacer(Modifier.width(7.dp))
                                Text(appText("두 사람의 LOVE DNA 비교"), color = Rose, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            }
                            Text(appText("${facetComparison.averageSimilarity}%"), fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                            Text(appText("대화 참고 유사도"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            LinearProgressIndicator(progress = { facetComparison.averageSimilarity / 100f }, modifier = Modifier.fillMaxWidth().height(9.dp), color = Rose, trackColor = LoveUi.Outline)
                            Text(appText(facetComparison.summary), color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                            Surface(color = LoveUi.SurfaceSoft, shape = RoundedCornerShape(14.dp)) {
                                Text(appText("이 수치는 대화를 시작하기 위한 참고값이에요. 낮은 유사도는 갈등을 뜻하지 않으며, 서로 다른 강점을 가질 수도 있습니다."), modifier = Modifier.padding(12.dp), color = LoveUi.Muted, fontSize = 13.sp, lineHeight = 21.sp)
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
                            Text(appText("각 세부 요소의 수치는 실제로 측정된 답변을 우선 사용합니다. 선택한 깊이에서 직접 묻지 않은 요소는 상위 영역 점수로 추정하며, 결과에서 추정 여부를 구분합니다."), color = LoveUi.Muted, fontSize = 13.sp, lineHeight = 21.sp)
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

@Composable
private fun RelationshipCoachCard(plan: RelationshipCoachPlan) {
    val visual = WorldVisuals.palette
    val visual = WorldVisuals.palette
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.SurfaceSoft)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(appText("🧭 두 사람의 관계 개선 코치"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold)
            Text(appText("이번 대화의 핵심: ${plan.focusTitle}"), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text(appText("먼저 이해할 마음"), fontWeight = FontWeight.Bold)
            Text(plan.sharedUnderstanding, color = Ink, lineHeight = 22.sp)
            Divider(color = LoveUi.Outline)
            Text(appText("첫 번째 사람에게 도움이 될 표현"), fontWeight = FontWeight.Bold)
            Text(plan.firstRequest, color = Ink, lineHeight = 21.sp)
            Text(appText("두 번째 사람에게 도움이 될 표현"), fontWeight = FontWeight.Bold)
            Text(plan.secondRequest, color = Ink, lineHeight = 21.sp)
            Text(appText("다음 대화에서 이렇게 시작해 보세요"), fontWeight = FontWeight.Bold)
            Text(plan.nextConversation, color = LoveUi.Rose, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp)
            Divider(color = LoveUi.Outline)
            Text(appText("💗 이번 주 관계 실험"), fontWeight = FontWeight.Bold)
            plan.weeklyPractice.forEachIndexed { index, action ->
                Text(appText("${index + 1}. $action"), color = Ink, lineHeight = 21.sp)
            }
            Divider(color = LoveUi.Outline)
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
    onOpenRelationship: (RelationshipContext, Int) -> Unit
) {
    val visual = WorldVisuals.palette
    val context = LocalContext.current
    val titleScope = rememberCoroutineScope()
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var reports by remember { mutableStateOf<List<Triple<String, String, () -> Unit>>>(emptyList()) }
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
    }

    val selected = reports.getOrNull(selectedIndex)
    Column(
        modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(visual.skyTop, visual.questPanelAlt, LoveUi.Canvas)))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Card(
            shape = RoundedCornerShape(23.dp),
            border = BorderStroke(1.dp, visual.questBorder),
            colors = CardDefaults.cardColors(containerColor = visual.questPanel)
        ) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(58.dp).background(visual.questPanelAlt, RoundedCornerShape(18.dp))
                        .border(1.dp, visual.questBorder, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) { Text("🎒", fontSize = 32.sp) }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ADVENTURER'S BAG", color = visual.accent, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                    Text("추억의 기록 보관함", color = LoveUi.Surface, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("검사로 발견한 나의 이야기를 수집하세요", color = visual.questMuted, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("COLLECTION", color = visual.accentAlt, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text("${reports.size}/15", color = visual.accentAlt, fontSize = 17.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✦  소중한 두루마리", color = visual.accentAlt, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("터치하여 선택", color = visual.questMuted, fontSize = 10.sp)
        }
        if (reports.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = LoveUi.SurfaceSoft)
            ) {
                Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Text("🗝️", fontSize = 42.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("아직 발견한 기록이 없어요", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("검사를 완료하면 빛나는 두루마리가 이 가방에 들어옵니다.", color = LoveUi.MutedStrong,
                        fontSize = 12.sp, lineHeight = 19.sp)
                    Spacer(Modifier.height(18.dp))
                    Text("빈 보관 칸  ·  15", color = LoveUi.Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                                    1.dp, visual.questBorder.copy(alpha = .4f), RoundedCornerShape(16.dp)
                                ).background(LoveUi.Surface.copy(alpha = .12f), RoundedCornerShape(16.dp)))
                            } else {
                                val isSelected = selectedIndex == index
                                val frame = if (item.first.startsWith("CORE")) visual.accent
                                    else if (item.first.contains("LEVEL 3")) visual.accentAlt
                                    else if (item.first.contains("LEVEL 2")) visual.portalLab
                                    else visual.portalArchive
                                Card(
                                    modifier = Modifier.weight(1f).height(146.dp).clickable {
                                        selectedIndex = if (isSelected) -1 else index
                                    },
                                    shape = RoundedCornerShape(17.dp),
                                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, frame),
                                    colors = CardDefaults.cardColors(containerColor = if (isSelected) LoveUi.RoseSoft else LoveUi.SurfaceSoft),
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 3.dp)
                                ) {
                                    Column(Modifier.fillMaxSize().padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically) {
                                            Text(if (item.first.startsWith("CORE")) "LEGEND" else if (item.first.contains("LEVEL 3")) "EPIC" else "RARE",
                                                color = LoveUi.Rose, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                            Text(if (isSelected) "✦" else "◇", color = visual.accent, fontSize = 13.sp)
                                        }
                                        Box(
                                            Modifier.width(54.dp).height(61.dp)
                                                .background(Brush.verticalGradient(listOf(visual.accentAlt, visual.accent)),
                                                    RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp, topEnd = 13.dp, bottomEnd = 13.dp))
                                                .border(1.dp, visual.questBorder, RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp, topEnd = 13.dp, bottomEnd = 13.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                Text("✧", color = visual.accentAlt, fontSize = 18.sp)
                                                Text("📜", fontSize = 23.sp)
                                                Text("✧", color = visual.accentAlt, fontSize = 12.sp)
                                            }
                                        }
                                        Text(item.first, color = LoveUi.Ink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
                                            maxLines = 2, lineHeight = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (selected != null) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, visual.questBorder),
                    colors = CardDefaults.cardColors(containerColor = LoveUi.SurfaceSoft)
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("선택한 기록", color = visual.accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(selected.first, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            Text(selected.second, color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                        Button(onClick = selected.third, shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = visual.accent)) {
                            Text("펼치기", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, visual.questBorder),
            colors = CardDefaults.cardColors(containerColor = visual.questPanelAlt)
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏅  칭호 보상", color = visual.accentAlt, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${claimedTitles.intersect(CharacterTitleRewards.map { it.second }.toSet()).size}/${CharacterTitleRewards.size} 수집", color = visual.questMuted, fontSize = 10.sp)
                }
                Text("검사 단계를 달성하면 봉인된 칭호가 나타납니다. 눌러서 획득하세요.", color = visual.questMuted, fontSize = 10.sp)
                CharacterTitleRewards.forEach { (requiredStages, title) ->
                    val isClaimed = title in claimedTitles
                    val isUnlocked = completedStageCount >= requiredStages
                    if (isUnlocked && !isClaimed) {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(LoveUi.RoseSoft).clickable { pendingTitle = title }.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📜", fontSize = 23.sp)
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(title, color = LoveUi.Ink, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                Text("검사 ${requiredStages}단계 달성 · 터치하여 획득", color = LoveUi.Muted, fontSize = 9.sp)
                            }
                            Text("획득 ›", color = LoveUi.Rose, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    } else {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isClaimed) "🏅" else "🔒", fontSize = 17.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(title, color = if (isClaimed) visual.accentAlt else visual.questMuted,
                                modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(if (isClaimed) "도감 등록" else "${requiredStages}단계 필요",
                                color = visual.questMuted, fontSize = 9.sp)
                        }
                    }
                }
            }
        }
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, visual.questBorder),
            colors = CardDefaults.cardColors(containerColor = visual.questPanel)
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✦  무한 성장 칭호", color = visual.accentAlt, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("Lv.$playerLevel", color = visual.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text("캐릭터 레벨이 오르면 새로운 칭호가 해금됩니다. 획득한 칭호는 프로필의 칭호 도감에서 장착할 수 있어요.", color = visual.questMuted, fontSize = 10.sp)
                CharacterLevelTitleRewards.forEach { (requiredLevel, title) ->
                    val isClaimed = title in claimedTitles
                    val isUnlocked = playerLevel >= requiredLevel
                    Row(
                        Modifier.fillMaxWidth()
                            .then(if (isUnlocked && !isClaimed) Modifier.clip(RoundedCornerShape(12.dp))
                                .background(LoveUi.RoseSoft).clickable { pendingTitle = title }.padding(10.dp)
                            else Modifier.padding(horizontal = 5.dp, vertical = 5.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isClaimed) "🏅" else if (isUnlocked) "📜" else "🔒", fontSize = 19.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(title, color = if (isClaimed) visual.accentAlt else if (isUnlocked) LoveUi.Ink else visual.questMuted,
                            modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(if (isClaimed) "도감 등록" else if (isUnlocked) "획득 ›" else "Lv.$requiredLevel",
                            color = if (isUnlocked && !isClaimed) LoveUi.Rose else visual.questMuted, fontSize = 9.sp)
                    }
                }
            }
        }
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, visual.success),
            colors = CardDefaults.cardColors(containerColor = visual.questPanelAlt)
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✦  능력치 숙련 칭호", color = visual.success, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${claimedTitles.intersect(CharacterAttributeTitleRewards.map { it.third }.toSet()).size}/${CharacterAttributeTitleRewards.size} 수집",
                        color = visual.questMuted, fontSize = 10.sp)
                }
                Text("각 능력치의 성장 기록이 이정표에 도달하면 특별 칭호가 해금됩니다.",
                    color = visual.questMuted, fontSize = 10.sp)
                CharacterAttributeTitleRewards.forEach { (attributeKey, requiredGrowth, title) ->
                    val isClaimed = title in claimedTitles
                    val growth = attributeGrowthCounts[attributeKey] ?: 0
                    val isUnlocked = growth >= requiredGrowth
                    Row(
                        Modifier.fillMaxWidth()
                            .then(if (isUnlocked && !isClaimed) Modifier.clip(RoundedCornerShape(11.dp))
                                .background(LoveUi.SurfaceSoft).clickable { pendingTitle = title }.padding(9.dp)
                            else Modifier.padding(horizontal = 5.dp, vertical = 4.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isClaimed) "🏅" else if (isUnlocked) "📜" else "🔒", fontSize = 17.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(title, color = if (isUnlocked && !isClaimed) LoveUi.Ink else visual.questMuted,
                            modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(if (isClaimed) "도감 등록" else if (isUnlocked) "획득 ›" else "성장 $growth/$requiredGrowth",
                            color = if (isUnlocked && !isClaimed) visual.success else visual.questMuted, fontSize = 9.sp)
                    }
                }
            }
        }
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, visual.questBorder),
            colors = CardDefaults.cardColors(containerColor = visual.questPanel)
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✧  캐릭터 꾸미기 보상", color = visual.accentAlt, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${claimedAppearances.size}/${CharacterAppearanceRewards.size} 수집", color = visual.questMuted, fontSize = 10.sp)
                }
                Text("레벨 달성으로 장식 아이템을 해금하고 획득하세요. 획득한 장식은 캐릭터 프로필에 표시됩니다.", color = visual.questMuted, fontSize = 10.sp)
                CharacterAppearanceRewards.forEach { (requiredLevel, itemName, icon) ->
                    val isClaimed = itemName in claimedAppearances
                    val isUnlocked = playerLevel >= requiredLevel
                    Row(
                        Modifier.fillMaxWidth()
                            .then(if (isUnlocked && !isClaimed) Modifier.clip(RoundedCornerShape(12.dp))
                                .background(LoveUi.RoseSoft).clickable { pendingAppearance = Triple(requiredLevel, itemName, icon) }.padding(10.dp)
                            else Modifier.padding(horizontal = 5.dp, vertical = 5.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isClaimed) "✓" else if (isUnlocked) icon else "🔒", fontSize = 19.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(itemName, color = if (isClaimed) visual.accentAlt else if (isUnlocked) LoveUi.Ink else visual.questMuted,
                            modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(if (isClaimed) "보관 중" else if (isUnlocked) "획득 ›" else "Lv.$requiredLevel",
                            color = if (isUnlocked && !isClaimed) LoveUi.Rose else visual.questMuted, fontSize = 9.sp)
                    }
                }
            }
        }
        if (pendingAppearance != null) {
            AlertDialog(
                onDismissRequest = { pendingAppearance = null },
                containerColor = LoveUi.SurfaceSoft,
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
                    }) { Text("획득 및 장착", color = LoveUi.Rose, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { pendingAppearance = null }) { Text("나중에") } }
            )
        }
        if (celebrationAppearance != null) {
            AlertDialog(
                onDismissRequest = { celebrationAppearance = null },
                containerColor = visual.questPanel,
                title = { Text("✦  새로운 장식 장착 완료  ✦", color = visual.accentAlt, fontWeight = FontWeight.Black) },
                text = { Text("${celebrationAppearance} 아이템이 캐릭터 프로필에 장착되었습니다.", color = LoveUi.Surface) },
                confirmButton = { TextButton(onClick = { celebrationAppearance = null }) { Text("확인", color = visual.accentAlt) } }
            )
        }
        Text("리포트와 칭호·장식은 현재 기기에 저장됩니다.", color = visual.questMuted, fontSize = 9.sp)
        if (pendingTitle != null) {
            AlertDialog(
                onDismissRequest = { pendingTitle = null },
                containerColor = LoveUi.SurfaceSoft,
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
                    }) { Text("칭호 획득", color = LoveUi.Rose, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { pendingTitle = null }) { Text("나중에") } }
            )
        }
        if (celebrationTitle != null) {
            AlertDialog(
                onDismissRequest = { celebrationTitle = null },
                containerColor = visual.questPanel,
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("✦  칭호 획득 성공  ✦", color = visual.accentAlt, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(8.dp))
                        Text("🏅", fontSize = (42f + titleSparkle * 12f).sp)
                    }
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(celebrationTitle.orEmpty(), color = visual.accentAlt, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("새로운 모험의 기록이 칭호 도감에 등록되었어요.", color = visual.questMuted, fontSize = 12.sp)
                        Text("프로필에서 이 칭호를 장착할 수 있습니다.", color = visual.questMuted, fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { celebrationTitle = null }) {
                        Text("멋져요!", color = visual.accentAlt, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun PersonalProfileScreen(modifier: Modifier, selfReport: LoveDnaReport?, partnerReport: LoveDnaReport?, connection: SupabaseConnection, seekingRomantic: Boolean, onSeekingRomanticChange: (Boolean) -> Unit, onAccountDeleted: () -> Unit) {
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
        val earned = mutableSetOf<String>()
        val core = selfReport
        if (core != null && core.answeredCount == core.totalCount && core.totalCount > 0) {
            val coreLevels = when {
                core.totalCount >= 128 -> 3
                core.totalCount >= 48 -> 2
                core.totalCount >= 16 -> 1
                else -> 0
            }
            (1..coreLevels).forEach { earned += "core_$it" }
        }
        RelationshipContext.values().forEach { relationship ->
            (0..2).forEach { levelIndex ->
                val progress = RelationshipNbtiProgressStore.load(context, connection.accessToken, relationship, levelIndex)
                val fullyAnswered = progress != null && progress.questionIds.isNotEmpty() &&
                    progress.questionIds.all { progress.answers[it] != null }
                val isComplete = when (levelIndex) {
                    0 -> progress != null && (progress.completedLevel >= 1 || (progress.showResult && fullyAnswered))
                    1 -> progress != null && (progress.completedLevel >= 2 || (progress.showResult && fullyAnswered))
                    else -> progress != null && progress.showResult && fullyAnswered
                }
                if (isComplete) earned += "${relationship.name.lowercase()}_${levelIndex + 1}"
            }
        }
        completedAssessmentStages = earned
    }
    val completedStageCount = completedAssessmentStages.size.coerceIn(0, 15)
    var characterQuestProgress by remember(connection.accessToken) {
        mutableStateOf(CharacterQuestProgressStore.load(context, connection.accessToken))
    }
    LaunchedEffect(connection.accessToken, completedAssessmentStages) {
        characterQuestProgress = CharacterQuestProgressStore.load(context, connection.accessToken)
    }
    val totalCharacterXp = completedStageCount * 100 + characterQuestProgress.totalXp
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { LoveScreenHeading("MY CHARACTER", "나의 캐릭터", "나의 성향과 성장 기록을 게임 캐릭터처럼 한눈에 확인해 보세요.") }
        item { CharacterProfileOverviewCard(characterName, characterAvatar, characterAvatarStyle, characterPhotoUri, completed, selfReport, completedAssessmentStages, equippedCharacterTitle, equippedAppearance, equippedSlots, totalCharacterXp) }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = visual.questPanel),
                border = BorderStroke(1.dp, visual.questBorder)) {
                Row(Modifier.fillMaxWidth().clickable { showTitlePicker = true }.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("🏅", fontSize = 27.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("나의 칭호", color = visual.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(equippedCharacterTitle.ifBlank { "장착한 칭호가 없습니다" }, color = LoveUi.Surface,
                            fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Text("칭호 도감 ${claimedCharacterTitles.size.coerceAtMost(totalCharacterTitleCount)}/$totalCharacterTitleCount · 눌러서 변경", color = visual.questMuted, fontSize = 10.sp)
                    }
                    Text("변경 ›", color = visual.accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
        item {
            val appearance = CharacterAppearanceRewards.firstOrNull { it.second == equippedAppearance }
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = visual.questPanel),
                border = BorderStroke(1.dp, visual.questBorder)) {
                Row(Modifier.fillMaxWidth().clickable { showAppearancePicker = true }.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(appearance?.third ?: "✨", fontSize = 29.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("나의 캐릭터 장비", color = visual.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(appearance?.second ?: "장착한 외형 장식이 없습니다", color = LoveUi.Surface,
                            fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Text("수집한 외형 ${claimedAppearances.size}개 · 눌러서 옷장 열기", color = visual.questMuted, fontSize = 10.sp)
                    }
                    Text("옷장 ›", color = visual.accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
        if (showAppearancePicker) {
            item {
                AlertDialog(
                    onDismissRequest = { showAppearancePicker = false },
                    containerColor = LoveUi.SurfaceSoft,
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
                                Text(label, color = LoveUi.Rose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                AlertDialog(
                    onDismissRequest = { showTitlePicker = false },
                    containerColor = LoveUi.SurfaceSoft,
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
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Lavender)) {
                Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(appText("나의 성장 여정"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(appText("$completedStageCount / 15단계"), fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Spacer(Modifier.weight(1f))
                        Text(appText(if (completedStageCount == 15) "모든 탐험 완료" else "다음 칭호까지 ${nextCharacterTitleRemaining(completedStageCount)}단계"), color = LoveUi.LavenderAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(appText("CORE DNA와 연인·친구·직장·가족 NBTI의 각 3단계를 완료할 때마다 성장 기록이 쌓여요."), color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp)
                    LinearProgressIndicator(progress = { completedStageCount / 15f }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        item { CharacterGrowthStatsPanel(completedAssessmentStages, context, connection.accessToken) }
        if (AppFeatureFlags.pointsAdsEnabled) item { PointWalletCard(connection) }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("나의 LOVE DNA"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (selfReport == null) Text(appText("아직 나의 성향검사 결과가 없어요. 검사를 완료하면 이곳에서 나의 성향과 성장 레벨을 확인할 수 있습니다."), color = LoveUi.MutedSoft, lineHeight = 21.sp)
                    else {
                        Text(appText("$completed / ${selfReport.totalCount}문항 완료 · ${selfReport.completionPercent}%"), color = Rose, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(progress = { selfReport.completionPercent / 100f }, modifier = Modifier.fillMaxWidth())
                        selfReport.dimensions.sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }.take(3).forEach { Text(appText("• ${it.dimension.title}: ${it.tendency}"), color = Ink, fontSize = 13.sp); Text(it.possibleNeed, color = LoveUi.MutedStrong, fontSize = 13.sp) }
                    }
                }
            }
        }
        item {
            Text(appText("나의 관계 개선 코칭"), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            if (coach == null) Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.Surface)) { Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) { Text(appText("두 사람의 코칭 리포트를 준비해 보세요."), fontWeight = FontWeight.Bold); Text(appText("나의 LOVE DNA 검사와 궁합 분석 화면에서 상대방 LOVE DNA 검사를 완료하면, 이곳에서도 맞춤 코칭과 서로에게 보내는 편지를 볼 수 있어요."), color = LoveUi.MutedSoft, lineHeight = 21.sp) } }
            else RelationshipCoachCard(coach)
        }
        item { NoteInboxCard(connection) }
        item { MemberProfileEditor(minimumMatch, receiveMessages, seekingRomantic, connection, onAccountDeleted, onMinimumMatchChange = { minimumMatch = it }, onReceiveMessagesChange = { receiveMessages = it }, onSeekingRomanticChange = onSeekingRomanticChange) }
        if (AppFeatureFlags.romanticDiscoveryAvailable) {
            item { MatchSafetySettingsCard(minimumMatch, { minimumMatch = it }, receiveMessages, { receiveMessages = it }) }
        }
    }
}



@Composable
private fun CharacterGrowthStatsPanel(completedStages: Set<String>, context: Context, accessToken: String) {
    val visual = WorldVisuals.palette
    var questProgress by remember(accessToken) {
        mutableStateOf(CharacterQuestProgressStore.load(context, accessToken))
    }
    LaunchedEffect(accessToken, completedStages) {
        questProgress = CharacterQuestProgressStore.load(context, accessToken)
    }
    val stageCount = completedStages.size.coerceIn(0, 15)
    // 검사 단계 보상과 최초 완료 퀘스트 XP를 합산해 캐릭터의 누적 경험치를 계산한다.
    val totalXp = stageCount * 100 + questProgress.totalXp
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
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = visual.questPanel),
        border = BorderStroke(1.dp, visual.questBorder)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ADVENTURER STATUS", color = visual.accent, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("모험가 레벨  Lv.$playerLevel", color = visual.questText, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("✦ $totalXp XP", color = visual.accentAlt, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = { currentLevelXp / 300f }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp)),
                color = visual.accent, trackColor = visual.xpTrack)
            Text("다음 레벨까지 $remainingXp XP · 검사 + 관계 탐험 퀘스트 성장", color = visual.questMuted, fontSize = 10.sp)
            Text("완료 퀘스트 ${questProgress.completedQuestIds.size}개 · 퀘스트 XP ${questProgress.totalXp}", color = visual.success, fontSize = 10.sp)
            Divider(color = visual.questBorder)
            Text("전문 능력치", color = visual.accentAlt, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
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
                    .background(visual.questPanelAlt).padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(name, color = visual.questText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("Lv.$level", color = visual.accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(description, color = visual.questMuted, fontSize = 9.sp, modifier = Modifier.weight(1f))
                        Text("✦ $masteryTier", color = visual.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(progress = { (growthCount % 5) / 5f },
                            modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(5.dp)),
                            color = visual.success, trackColor = visual.xpTrack)
                        Spacer(Modifier.width(8.dp))
                        Text("다음 등급까지 ${nextMilestone - growthCount}회",
                            color = visual.questMuted, fontSize = 9.sp)
                    }
                }
            }
            Divider(color = visual.questBorder)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("관계별 숙련도", color = visual.accentAlt, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Text("관계 탐험과 시나리오 퀘스트를 통해 쌓이는 숙련 기록 · 5회마다 레벨 상승",
                    color = visual.questMuted, fontSize = 9.sp)
            }
            mastery.forEach { (label, key) ->
                val count = (1..3).count { "${key}_${it}" in completedStages } + (questProgress.realmPoints[key] ?: 0)
                val realmLevel = count / 5 + 1
                val realmProgress = (count % 5) / 5f
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(visual.questPanelAlt).padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text((when (key) { "family" -> "🏡"; "romantic" -> "💗"; "friendship" -> "🤝"; else -> "🌿" }) + " " + label,
                        color = visual.questText, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(66.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(progress = { realmProgress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)),
                            color = visual.accent, trackColor = visual.xpTrack)
                        Text("성장 기록 ${count}회 · 다음 숙련까지 ${5 - (count % 5)}회",
                            color = visual.questMuted, fontSize = 9.sp)
                    }
                    Text("Lv.$realmLevel", color = visual.accent, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.width(42.dp))
                }
            }
            Text("검사 완료 단계와 실제 플레이한 시나리오 퀘스트가 성장 수치에 반영됩니다. 능력치는 사람을 평가하는 점수가 아니라 이해·관찰·소통을 연습한 기록입니다.",
                color = visual.questMuted, fontSize = 10.sp, lineHeight = 15.sp)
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
    val visual = WorldVisuals.palette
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
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = visual.questPanel),
        border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder)
    ) {
        Column(
            Modifier.background(Brush.verticalGradient(listOf(visual.questPanelAlt, visual.questPanel, visual.questPanel)))
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✦  CHARACTER STATUS", color = visual.accentAlt, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                Spacer(Modifier.weight(1f))
                Text("LOVE MATCH WORLD", color = visual.questMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier.size(82.dp).background(visual.accentAlt, RoundedCornerShape(22.dp))
                        .padding(4.dp).background(LoveUi.SurfaceSoft, RoundedCornerShape(18.dp)),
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
                    Text(nickname, color = visual.questText, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text("✦ ${equippedTitle.ifBlank { "칭호 미장착" }}", color = visual.accentAlt, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(nextTitle, color = visual.questMuted, fontSize = 10.sp, maxLines = 2)
                    Text("탐험 완료  $stageCount / 15", color = visual.accentAlt, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    Text("모험가 Lv.$playerLevel  ·  $currentLevelXp / 300 XP", color = visual.success, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("다음 레벨까지 ${300 - currentLevelXp} XP", color = visual.questMuted, fontSize = 9.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("✧", color = visual.accentAlt, fontSize = 25.sp)
                    Text("PROFILE", color = visual.questMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (nextAppearanceReward != null || nextTitleReward != null) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    nextAppearanceReward?.let { (requiredLevel, name, icon) ->
                        Text("$icon 다음 외형 보상 · Lv.$requiredLevel  $name",
                            color = visual.accentAlt, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    nextTitleReward?.let { (requiredLevel, name) ->
                        Text("🏅 다음 칭호 · Lv.$requiredLevel  $name",
                            color = visual.questMuted, fontSize = 10.sp)
                    }
                }
            }
            LinearProgressIndicator(
                progress = { currentLevelXp / 300f },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(8.dp)),
                color = visual.success, trackColor = visual.xpTrack
            )
            Divider(color = visual.questBorder.copy(alpha = .4f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CharacterStatTile("검사 단계", "$stageCount / 15", "완료", Modifier.weight(1f))
                CharacterStatTile("응답 문항", "$completedQuestions", "누적 응답", Modifier.weight(1f))
                CharacterStatTile("핵심 성향", "${topTraits.size}", "발견 항목", Modifier.weight(1f))
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("나의 성장 진행도", color = visual.questText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("${stageCount * 100 / 15}%", color = visual.accentAlt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { stageCount / 15f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(20.dp)),
                    color = visual.accent, trackColor = visual.xpTrack
                )
            }
            Text("✦  나의 15단계 탐험 지도", color = visual.accentAlt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            stageGroups.forEach { (label, prefix, description) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(description, color = visual.questText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(label, color = visual.questMuted, fontSize = 9.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        (1..3).forEach { stage ->
                            val isComplete = "${prefix}_$stage" in completedStages
                            Row(
                                Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                                    .background(if (isComplete) visual.accent else visual.questOption)
                                    .padding(vertical = 7.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(if (isComplete) "✦" else "◇", color = if (isComplete) visual.accentAlt else visual.questMuted, fontSize = 10.sp)
                                Spacer(Modifier.width(4.dp))
                                Text("L$stage", color = if (isComplete) visual.questText else visual.questMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            if (topTraits.isNotEmpty()) {
                Text("✦  대표 성향", color = visual.accentAlt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                topTraits.forEachIndexed { index, trait ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${index + 1}", color = visual.accentAlt, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        Text(appText(trait.dimension.title), color = visual.questText, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text(appText(trait.tendency), color = visual.questMuted, fontSize = 11.sp, maxLines = 1)
                    }
                }
            } else {
                Text("아직 성향 탐험을 시작하지 않았어요. 기본 검사를 완료하면 나만의 성향 정보가 여기에 표시됩니다.", color = visual.questMuted, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Text("프로필 사진과 닉네임은 아래 ‘나의 회원 프로필’에서 바꿀 수 있어요.", color = visual.questMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun CharacterStatTile(label: String, value: String, caption: String, modifier: Modifier = Modifier) {
    Column(modifier.background(WorldVisuals.palette.questPanelAlt, RoundedCornerShape(14.dp)).padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = WorldVisuals.palette.questMuted, fontSize = 9.sp, fontWeight = FontWeight.Medium)
        Text(value, color = visual.accentAlt, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Text(caption, color = WorldVisuals.palette.questMuted, fontSize = 9.sp)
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
    var selectedInterests by remember { mutableStateOf(setOf<String>()) }
    var profileVisibility by rememberSaveable { mutableStateOf("매칭 회원만") }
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
        profileLoaded = true
    }

    LaunchedEffect(profileLoaded, displayName, introduction, avatarGender, avatarStyle, photoUri, selectedInterests, profileVisibility, seekingRomantic) {
        if (profileLoaded) {
            context.profileDataStore.edit { saved ->
                saved[ProfileNameKey] = displayName
                saved[ProfileIntroKey] = introduction
                saved[ProfileAvatarGenderKey] = avatarGender
                saved[ProfileAvatarStyleKey] = avatarStyle.toString()
                if (photoUri == null) saved.remove(ProfilePhotoUriKey) else saved[ProfilePhotoUriKey] = photoUri!!
                saved[ProfileInterestsKey] = selectedInterests.joinToString("|")
                saved[ProfileVisibilityKey] = profileVisibility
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
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(appText("나의 회원 프로필"), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text(appText("사진이나 캐릭터로 나를 표현하고, 나의 이야기를 소개해 보세요."), color = LoveUi.MutedSoft, fontSize = 13.sp)
            CloudProfileSyncCard(
                connection = connection,
                nickname = displayName,
                introduction = introduction,
                interests = selectedInterests,
                visibility = profileVisibility,
                minimumMatch = minimumMatch,
                allowMessages = receiveMessages,
                seekingRomantic = seekingRomantic,
                photoUri = photoUri,
                avatarGender = avatarGender,
                avatarStyle = avatarStyle,
                context = context,
                onLoaded = { name, intro, interests, visibility, threshold, allowMessages, savedSeekingRomantic, savedGender, savedStyle ->
                    displayName = name
                    introduction = intro
                    selectedInterests = interests
                    avatarGender = if (savedGender == "male") "male" else "female"
                    avatarStyle = savedStyle.coerceIn(0, 7)
                    profileVisibility = visibility
                    onMinimumMatchChange(threshold)
                    onReceiveMessagesChange(allowMessages)
                    onSeekingRomanticChange(savedSeekingRomantic)
                }
            )
            CloudReferralCard(connection)
            if (AppFeatureFlags.romanticDiscoveryAvailable) Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = LoveUi.RoseSoft)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(appText("연인 찾기"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            if (seekingRomantic) "연애 상대 추천과 회원 탐색에 프로필이 노출될 수 있어요."
                            else "연애 상대 추천과 회원 탐색에 노출되지 않아요. 관계 분석 기능은 계속 이용할 수 있어요.",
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
            Text(appText("프로필 공개 범위"), fontWeight = FontWeight.Bold)
            Text(appText("공개 대상을 직접 선택하세요. 높은 궁합 회원만 선택하면 아래에서 설정한 최소 유사도 기준을 충족하는 회원에게만 프로필을 노출하는 방식입니다."), color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 21.sp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    listOf("전체 공개", "매칭 회원만"),
                    listOf("높은 궁합 회원만", "비공개")
                ).forEach { options ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        options.forEach { option ->
                            FilterChip(
                                selected = profileVisibility == option,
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
                Card(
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

            Divider(color = LoveUi.Outline)
            Text(appText("계정 및 개인정보"), fontWeight = FontWeight.Bold, color = Ink)
            Text(appText("회원 탈퇴 시 프로필·검사·매칭·회원 간 쪽지 등 일반 데이터는 삭제됩니다. 고객센터 문의·답변은 마지막 갱신일부터 3년간 계정 식별정보와 분리 보관 후 자동 삭제되며, 관리자 감사기록은 식별 참조를 제거해 최대 3년 보관 후 삭제됩니다."), color = LoveUi.MutedStrong, fontSize = 14.sp, lineHeight = 21.sp)
            OutlinedButton(
                onClick = { showAccountDeletionDialog = true },
                enabled = !accountDeletionBusy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LoveUi.Error)
            ) { Text(if (accountDeletionBusy) "계정 삭제 처리 중…" else "회원 탈퇴 · 계정 영구 삭제") }
            if (accountDeletionMessage.isNotBlank()) Text(appText(accountDeletionMessage), color = LoveUi.Error, fontSize = 12.sp)
            if (showAccountDeletionDialog) {
                AlertDialog(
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
                        ) { Text(appText("영구 삭제"), color = LoveUi.Error) }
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
                AlertDialog(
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
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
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
    val visual = WorldVisuals.palette
    var busy by remember { mutableStateOf(false) }
    var claimed by rememberSaveable { mutableStateOf(false) }
    var rewardText by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val transition = rememberInfiniteTransition(label = "forest_event")
    val glow by transition.animateFloat(0.25f, 0.95f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "glow")
    val drift by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2400), RepeatMode.Reverse), label = "drift")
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
                drawCircle(visual.accentAlt.copy(alpha=pulse), radius=(2.2f + glow*2.4f).dp.toPx(), center=point)
                if (index % 2 == 0) drawCircle(visual.accentAlt.copy(alpha=pulse*.28f), radius=(7f + glow*5f).dp.toPx(), center=point)
            }
            if (claimed) {
                repeat(28) { index ->
                    val angle = index * (Math.PI * 2.0 / 28.0)
                    val travel = (0.25f + drift * .75f) * (34f + (index % 5) * 12f)
                    val point = Offset(size.width*.5f + kotlin.math.cos(angle).toFloat()*travel.dp.toPx(),
                        size.height*.48f + kotlin.math.sin(angle).toFloat()*travel.dp.toPx())
                    drawCircle(visual.accentAlt.copy(alpha=(1f-drift)*.85f), radius=(1.5f+(index%3)).dp.toPx(), center=point)
                }
            }
        }
        Column(Modifier.fillMaxSize().padding(17.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(11.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Text("✦ FOREST FESTIVAL",color=visual.accent,fontSize=11.sp,fontWeight=FontWeight.Black,letterSpacing=2.sp)
                Spacer(Modifier.weight(1f))
                Text("DAILY EVENT",color=visual.questMuted,fontSize=10.sp,fontWeight=FontWeight.Bold)
            }
            Text("별빛이 머무는 숲",color=visual.title,fontSize=29.sp,fontWeight=FontWeight.Black)
            Text("오늘도 찾아와 줘서 고마워요",color=visual.questMuted,fontSize=14.sp)
            Box(Modifier.fillMaxWidth().weight(1f).background(Brush.verticalGradient(listOf(visual.canopy,visual.canopyDeep)),RoundedCornerShape(30.dp)).padding(14.dp),contentAlignment=Alignment.Center) {
                Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Text("🌙  숲의 보물 지도  🌙",color=visual.accentAlt,fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        (1..7).forEach { day ->
                            Column(Modifier.weight(1f).background(if(day==1) visual.accent.copy(alpha=.35f+glow*.18f) else visual.questPanel,RoundedCornerShape(12.dp)).padding(vertical=10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                Text("${day}일",color=visual.accent,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                Text(if(day==1 && claimed) "🌟" else if(day==1) "🎁" else "🔒",fontSize=17.sp)
                            }
                        }
                    }
                    Box(Modifier.size(190.dp).background(visual.accent.copy(alpha=glow*.20f),androidx.compose.foundation.shape.CircleShape),contentAlignment=Alignment.Center) {
                        Box(Modifier.size(154.dp).background(visual.accentAlt.copy(alpha=glow*.12f),androidx.compose.foundation.shape.CircleShape),contentAlignment=Alignment.Center) {
                            Text(if(claimed) "🎉✨🎉" else "🎁",fontSize=(88f+glow*12f).sp)
                        }
                    }
                    Text(if(claimed) "✨ 보물상자가 열렸어요! ✨" else "✧ 오늘의 보물상자가 반짝이고 있어요 ✧",color=visual.accentAlt,fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
                    if(rewardText.isNotBlank()) Text(rewardText,color=visual.title,fontSize=19.sp,fontWeight=FontWeight.Black) else Text("상자를 눌러 오늘의 선물을 받아보세요",color=visual.questMuted,fontSize=12.sp)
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
                    },enabled=!busy && !claimed,modifier=Modifier.fillMaxWidth().height(56.dp),shape=RoundedCornerShape(19.dp),colors=ButtonDefaults.buttonColors(containerColor=visual.accent,contentColor=visual.questText,disabledContainerColor=visual.success)) {
                        Text(if(busy) "✨ 마법이 펼쳐지는 중…" else if(claimed) "✓ 오늘의 보상 획득 완료" else "🎁  보물상자 열기!",fontSize=16.sp,fontWeight=FontWeight.Black)
                    }
                }
            }
            Text("내일 다시 찾아오면 새로운 이야기가 이어져요",color=visual.title,fontSize=12.sp)
        }
    }
}

@Composable
private fun FeatureScreen(modifier: Modifier, title: String, subtitle: String, detail: String) {
    Box(modifier.fillMaxSize()) {
        FantasyStorybookBackdrop(Modifier.matchParentSize())
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(appText("LOVE MATCH AI"), color = LoveUi.Rose, fontWeight = FontWeight.Bold)
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, fontSize = 17.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) { Text(detail, Modifier.padding(20.dp), lineHeight = 25.sp) }
        Text(appText("이 기능은 다음 개발 단계에서 실제 분석·매칭 시스템과 연결됩니다."), color = LoveUi.Muted, fontSize = 13.sp)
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
    val visual = WorldVisuals.palette
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            (1..5).forEach { value ->
                val isSelected = selected == value
                val gemColor = when (value) {
                    1 -> visual.portalRomance
                    2 -> visual.accentAlt
                    3 -> visual.portalLab
                    4 -> visual.portalCave
                    else -> visual.portalArchive
                }
                Card(
                    onClick = { onSelect(value) },
                    modifier = Modifier.weight(1f).height(58.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) visual.questPanel else LoveUi.Surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) visual.accent else LoveUi.Outline
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 5.dp else 1.dp)
                ) {
                    Column(
                        Modifier.fillMaxSize().padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            if (isSelected) "✦" else "◆",
                            color = if (isSelected) visual.accent else gemColor,
                            fontSize = if (isSelected) 14.sp else 11.sp
                        )
                        Text(
                            value.toString(),
                            color = if (isSelected) visual.questText else LoveUi.Ink,
                            fontSize = 17.sp,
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
            Text("① 왼쪽에 가까워요", color = visual.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("⑤ 오른쪽에 가까워요", color = visual.accentAlt, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = LoveUi.RoseSoft),
                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
            ) {
                Text(
                    appText(leftLabel),
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    color = LoveUi.Ink,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = LoveUi.SurfaceSoft),
                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
            ) {
                Text(
                    appText(rightLabel),
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    color = LoveUi.Ink,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Surface(
            color = LoveUi.SurfaceSoft,
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text("✧", color = visual.accentAlt, fontSize = 16.sp)
                Text(
                    appText("1은 왼쪽, 5는 오른쪽에 가까워요. 3은 두 성향의 중간이에요."),
                    color = LoveUi.Muted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}


@Composable
private fun AssessmentQuestionPrompt(
    number: Int,
    prompt: String,
    context: String,
    section: String
) {
    val visual = WorldVisuals.palette
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = visual.questPanel),
        border = androidx.compose.foundation.BorderStroke(1.dp, visual.questBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().background(
                Brush.verticalGradient(
                    listOf(visual.questPanelAlt, visual.questPanel, visual.questPanel)
                )
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = visual.questOptionSelected,
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("✦", color = visual.accent, fontSize = 12.sp)
                            Text(
                                appText(section),
                                color = visual.accentAlt,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "QUEST  %02d".format(number),
                        color = visual.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("✧", color = visual.accent, fontSize = 19.sp)
                    Text(
                        appText("마음의 조각을 발견하는 중"),
                        color = visual.questMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    appText(prompt),
                    color = Color.White,
                    fontSize = 20.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (context.isNotBlank()) {
                    Text(
                        appText(context),
                        color = visual.questMuted,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
                Divider(color = visual.questBorder.copy(alpha = .35f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text("♡", color = visual.accentAlt, fontSize = 15.sp)
                    Text(
                        appText("정답은 없어요. 나에게 가장 가까운 선택을 해주세요."),
                        color = visual.questBorder,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}