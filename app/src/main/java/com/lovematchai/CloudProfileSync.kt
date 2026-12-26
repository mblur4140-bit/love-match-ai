package com.lovematchai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import java.util.UUID
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal data class SelfKnowledgeLevels(
    val core: Int = 0, val romantic: Int = 0, val friend: Int = 0,
    val work: Int = 0, val family: Int = 0, val innerMind: Int = 0
) { val total: Int get() = core + romantic + friend + work + family + innerMind }

/** A missing local selection means keep the existing server photo, not delete it. */
internal fun shouldClearRemoteProfilePhoto(
    photoUri: String?,
    explicitRemovalRequested: Boolean = false
): Boolean = explicitRemovalRequested && photoUri.isNullOrBlank()

internal object CloudProfileApi {
    private suspend fun request(connection: SupabaseConnection, method: String, path: String, body: JSONObject? = null): String {
        val result = connection.authorizedRequest { bearerToken ->
            withContext(Dispatchers.IO) {
                val http = (URL(connection.baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
                    requestMethod = method
                    connectTimeout = 15000
                    readTimeout = 15000
                    setRequestProperty("apikey", connection.anonKey)
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                    setRequestProperty("Content-Type", "application/json")
                    if (method == "POST" && !path.contains("/rpc/")) {
                        setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
                    }
                    if (body != null) doOutput = true
                }
                try {
                    if (body != null) http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                    val code = http.responseCode
                    val stream = if (code in 200..299) http.inputStream else http.errorStream
                    val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    SupabaseHttpResponse(code, response)
                } finally { http.disconnect() }
            }
        }
        if (result.statusCode !in 200..299) throw IllegalStateException(
            if (result.statusCode == 401) "로그인 인증이 만료되었습니다. 다시 로그인해 주세요."
            else "서버 응답 오류 (${result.statusCode}): " + result.body.take(220)
        )
        return result.body
    }

    suspend fun load(connection: SupabaseConnection): JSONObject {
        val user = JSONObject(request(connection, "GET", "/auth/v1/user"))
        val id = user.optString("id")
        if (id.isBlank()) throw IllegalStateException("로그인 회원 정보를 확인할 수 없습니다.")
        val rows = JSONArray(request(connection, "GET", "/rest/v1/profiles?select=nickname,introduction,interests,visibility,allow_discovery,minimum_match_percent,allow_messages,seeking_romantic,avatar_url,avatar_gender,avatar_style,country_code,locale_tag,romance_badge_icon,romance_badge_name,equipped_character_title,show_growth_badge_public,equipped_profile_frame,equipped_chat_theme,equipped_profile_badge,equipped_avatar_decor&id=eq.$id"))
        if (rows.length() == 0) throw IllegalStateException("회원 프로필이 아직 생성되지 않았습니다. Supabase SQL 마이그레이션 적용 여부를 확인해 주세요.")
        return rows.getJSONObject(0)
    }

    suspend fun countryServiceSettings(connection: SupabaseConnection): JSONObject {
        val profile = load(connection)
        val countryCode = profile.optString("country_code", "KR").uppercase()
        AppLanguage.updateLocaleTag(profile.optString("locale_tag").ifBlank { null })
        val raw = request(connection, "POST", "/rest/v1/rpc/get_country_service_status",
            JSONObject().put("p_country_code", countryCode))
        val status = JSONObject(raw)
        AppLanguage.updateLocaleTag(status.optString("locale_tag").ifBlank { profile.optString("locale_tag").ifBlank { null } })
        return status
    }

    suspend fun updateSeekingRomantic(connection: SupabaseConnection, enabled: Boolean) {
        val id = currentUserId(connection)
        request(
            connection,
            "PATCH",
            "/rest/v1/profiles?id=eq.$id",
            JSONObject().put("seeking_romantic", enabled)
        )
        val rows = JSONArray(request(
            connection,
            "GET",
            "/rest/v1/profiles?select=seeking_romantic&id=eq.$id"
        ))
        require(rows.length() > 0 && rows.getJSONObject(0).optBoolean("seeking_romantic", false) == enabled) {
            "회원 프로필에 연인 찾기 설정을 저장하지 못했습니다. 프로필 동기화를 먼저 진행해 주세요."
        }
    }

    suspend fun updateMyCoreAssessmentLevel(connection: SupabaseConnection, level: Int) {
        updateMyAssessmentLevel(connection, "core_assessment_level", level)
    }

    suspend fun updateMyAssessmentLevel(connection: SupabaseConnection, field: String, level: Int) {
        val allowed = setOf("core_assessment_level", "romantic_assessment_level", "friend_assessment_level", "work_assessment_level", "family_assessment_level", "inner_mind_assessment_level")
        require(field in allowed) { "지원하지 않는 자기이해 영역입니다." }
        val id = currentUserId(connection)
        val rows = JSONArray(request(connection, "GET", "/rest/v1/profiles?select=$field&id=eq.$id"))
        val previous = if (rows.length() > 0) rows.getJSONObject(0).optInt(field, 0) else 0
        request(connection, "PATCH", "/rest/v1/profiles?id=eq.$id", JSONObject().put(field, maxOf(previous, level.coerceIn(1, 3))))
    }

    suspend fun updateRelationshipAssessmentLevel(connection: SupabaseConnection, relationship: RelationshipContext, level: Int) {
        val field = when (relationship) {
            RelationshipContext.ROMANTIC -> "romantic_assessment_level"
            RelationshipContext.FRIENDSHIP -> "friend_assessment_level"
            RelationshipContext.WORKPLACE -> "work_assessment_level"
            RelationshipContext.FAMILY -> "family_assessment_level"
        }
        updateMyAssessmentLevel(connection, field, level)
        if (relationship == RelationshipContext.ROMANTIC) {
            val id = currentUserId(connection)
            request(connection, "PATCH", "/rest/v1/profiles?id=eq.$id", JSONObject().put("love_assessment_level", level.coerceIn(1, 3)))
        }
    }

    suspend fun getMyCoreAssessmentLevel(connection: SupabaseConnection): Int {
        val id = currentUserId(connection)
        val rows = JSONArray(request(connection, "GET", "/rest/v1/profiles?select=core_assessment_level&id=eq.$id"))
        return rows.optJSONObject(0)?.optInt("core_assessment_level", 0)?.coerceIn(0, 3) ?: 0
    }

    suspend fun getMySelfKnowledgeLevels(connection: SupabaseConnection): SelfKnowledgeLevels {
        val id = currentUserId(connection)
        val fields = "core_assessment_level,romantic_assessment_level,friend_assessment_level,work_assessment_level,family_assessment_level,inner_mind_assessment_level"
        val row = JSONArray(request(connection, "GET", "/rest/v1/profiles?select=$fields&id=eq.$id")).optJSONObject(0) ?: return SelfKnowledgeLevels()
        return SelfKnowledgeLevels(
            row.optInt("core_assessment_level", 0).coerceIn(0, 3),
            row.optInt("romantic_assessment_level", 0).coerceIn(0, 3),
            row.optInt("friend_assessment_level", 0).coerceIn(0, 3),
            row.optInt("work_assessment_level", 0).coerceIn(0, 3),
            row.optInt("family_assessment_level", 0).coerceIn(0, 3),
            row.optInt("inner_mind_assessment_level", 0).coerceIn(0, 3)
        )
    }

    suspend fun getMyReferralCode(connection: SupabaseConnection): String {
        val raw = request(connection, "POST", "/rest/v1/rpc/get_my_referral_code", JSONObject())
        val code = runCatching { org.json.JSONTokener(raw).nextValue() as? String }.getOrNull().orEmpty()
        return code.takeIf { it.matches(Regex("[A-Z0-9]{8,16}")) }
            ?: throw IllegalStateException("초대 코드를 만들지 못했습니다.")
    }

    suspend fun qualifyMyReferral(connection: SupabaseConnection): Boolean {
        val raw = request(connection, "POST", "/rest/v1/rpc/qualify_my_referral", JSONObject())
        return runCatching { org.json.JSONTokener(raw).nextValue() as? Boolean }.getOrNull() ?: false
    }

    suspend fun getMyReferralSummary(connection: SupabaseConnection): JSONObject {
        val raw = request(connection, "POST", "/rest/v1/rpc/get_my_referral_summary", JSONObject())
        return JSONObject(raw)
    }

    suspend fun deleteMyAccount(connection: SupabaseConnection, password: String): JSONObject = withContext(Dispatchers.IO) {
        val http = (URL(connection.baseUrl.trimEnd('/') + "/functions/v1/delete-account").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 45000
            doOutput = true
            setRequestProperty("apikey", connection.anonKey)
            setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            http.outputStream.use { it.write(JSONObject().put("password", password).toString().toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val response = (if (code in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            val result = runCatching { JSONObject(response) }.getOrElse {
                throw IllegalStateException("계정 삭제 서버 응답을 확인하지 못했습니다. ($code)")
            }
            if (code !in 200..299 || result.optBoolean("account_deleted") != true) {
                throw IllegalStateException(result.optString("detail").ifBlank {
                    "계정을 삭제하지 못했습니다. 잠시 후 다시 시도하거나 고객센터에 문의해 주세요."
                })
            }
            result
        } finally { http.disconnect() }
    }

    suspend fun currentUserId(connection: SupabaseConnection): String {
        val user = JSONObject(request(connection, "GET", "/auth/v1/user"))
        return user.optString("id").takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("로그인 회원 정보를 확인할 수 없습니다.")
    }

    suspend fun clearOwnPhoto(connection: SupabaseConnection): Boolean {
        val id = currentUserId(connection)
        val rows = JSONArray(request(connection, "GET", "/rest/v1/profiles?select=avatar_url&id=eq.$id"))
        if (rows.length() == 0) return true
        val objectPath = rows.getJSONObject(0).optString("avatar_url")
        if (objectPath.isBlank()) return true
        require(objectPath.startsWith("$id/") && !objectPath.contains("..")) {
            "내 계정에 속한 사진만 삭제할 수 있습니다."
        }
        // Remove the profile reference first. A later Storage cleanup failure must
        // not leave the profile pointing at an object that has already been deleted.
        request(
            connection,
            "PATCH",
            "/rest/v1/profiles?id=eq.$id",
            JSONObject().put("avatar_url", JSONObject.NULL)
        )
        return try {
            request(connection, "DELETE", "/storage/v1/object/profile-photos/$objectPath")
            true
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
    }

    suspend fun signedPhotoUrl(connection: SupabaseConnection, profileId: String): String =
        withContext(Dispatchers.IO) {
            val http = (URL(connection.baseUrl.trimEnd('/') + "/functions/v1/profile-photo-url")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("apikey", connection.anonKey)
                setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
                setRequestProperty("Content-Type", "application/json")
            }
            try {
                val body = JSONObject().put("profile_id", profileId)
                http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val response = (if (code in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("사진 열람 권한을 확인하지 못했습니다.")
                JSONObject(response).optString("signed_url").takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("사진 주소를 받지 못했습니다.")
            } finally { http.disconnect() }
        }

    private fun compressProfilePhoto(context: Context, uri: Uri): ByteArray {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: throw IllegalStateException("사진 파일을 읽을 수 없습니다.")
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "지원하는 이미지 파일을 선택해 주세요." }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1600) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 }
        val decoded = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IllegalStateException("사진을 이미지로 변환하지 못했습니다.")
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.setRotate(270f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
        }
        var bitmap = if (orientation == ExifInterface.ORIENTATION_NORMAL || orientation == ExifInterface.ORIENTATION_UNDEFINED) decoded else Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also { if (it !== decoded) decoded.recycle() }
        repeat(12) {
            for (quality in listOf(88, 82, 76, 70, 64, 58, 52)) {
                val output = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
                val bytes = output.toByteArray()
                if (bytes.size <= 300 * 1024) { bitmap.recycle(); return bytes }
            }
            if (maxOf(bitmap.width, bitmap.height) <= 640) { bitmap.recycle(); throw IllegalStateException("사진을 300KB 이하로 줄이지 못했습니다. 다른 사진을 선택해 주세요.") }
            val smaller = Bitmap.createScaledBitmap(bitmap, (bitmap.width * 0.82f).toInt().coerceAtLeast(1), (bitmap.height * 0.82f).toInt().coerceAtLeast(1), true)
            bitmap.recycle()
            bitmap = smaller
        }
        bitmap.recycle()
        throw IllegalStateException("사진 용량을 줄이지 못했습니다. 다른 사진을 선택해 주세요.")
    }
    suspend fun uploadPhoto(connection: SupabaseConnection, context: Context, photoUri: String): String {
        val user = JSONObject(request(connection, "GET", "/auth/v1/user"))
        val id = user.optString("id")
        require(id.isNotBlank()) { "로그인 회원 정보를 확인할 수 없습니다." }
        val previousRows = JSONArray(request(connection, "GET", "/rest/v1/profiles?select=avatar_url&id=eq.$id"))
        val previousObjectPath = if (previousRows.length() > 0) {
            previousRows.getJSONObject(0).optString("avatar_url").takeIf { it.startsWith("$id/") && !it.contains("..") }
        } else null

        val uri = Uri.parse(photoUri)
        val photoBytes = withContext(Dispatchers.IO) { compressProfilePhoto(context, uri) }
        require(photoBytes.isNotEmpty() && photoBytes.size <= 300 * 1024) {
            "프로필 사진을 300KB 이하로 변환하지 못했습니다."
        }

        val objectPath = "$id/${UUID.randomUUID()}.jpg"
        withContext(Dispatchers.IO) {
            val http = (URL(connection.baseUrl.trimEnd('/') +
                "/storage/v1/object/profile-photos/$objectPath").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 20000
                doOutput = true
                setRequestProperty("apikey", connection.anonKey)
                setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
                setRequestProperty("Content-Type", "image/jpeg")
                setRequestProperty("x-upsert", "false")
            }
            try {
                http.outputStream.use { it.write(photoBytes) }
                val code = http.responseCode
                val response = (if (code in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    throw IllegalStateException("사진 업로드 실패 ($code): " + response.take(180))
                }
            } finally { http.disconnect() }
        }

        val patch = JSONObject().put("avatar_url", objectPath)
        withContext(Dispatchers.IO) {
            val http = (URL(connection.baseUrl.trimEnd('/') +
                "/rest/v1/profiles?id=eq.$id").openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("apikey", connection.anonKey)
                setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=minimal")
            }
            try {
                http.outputStream.use { it.write(patch.toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val response = (if (code in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    throw IllegalStateException("사진 경로 저장 실패 ($code): " + response.take(180))
                }
            } catch (error: Exception) {
                // Avoid leaving an unreferenced private object when profile metadata cannot be updated.
                runBestEffortPreservingCancellation {
                    request(connection, "DELETE", "/storage/v1/object/profile-photos/$objectPath")
                }
                throw error
            } finally { http.disconnect() }
        }
        if (!previousObjectPath.isNullOrBlank() && previousObjectPath != objectPath) {
            // The new photo is now referenced by the profile; remove the previous private object.
            runBestEffortPreservingCancellation {
                request(connection, "DELETE", "/storage/v1/object/profile-photos/$previousObjectPath")
            }
        }
        return objectPath
    }

    suspend fun save(
        connection: SupabaseConnection,
        nickname: String,
        introduction: String,
        interests: Set<String>,
        visibility: String,
        allowDiscovery: Boolean,
        minimumMatch: Int,
        allowMessages: Boolean,
        seekingRomantic: Boolean,
        avatarGender: String,
        avatarStyle: Int,
        romanceBadgeIcon: String = "",
        romanceBadgeName: String = "",
        equippedCharacterTitle: String = "",
        showGrowthBadgePublic: Boolean = false
    ) {
        val user = JSONObject(request(connection, "GET", "/auth/v1/user"))
        val id = user.optString("id")
        if (id.isBlank()) throw IllegalStateException("로그인 회원 정보를 확인할 수 없습니다.")
        val visibilityValue = when (visibility) {
            "전체 공개" -> "all_members"
            "높은 궁합 회원만" -> "high_compatibility_only"
            "비공개" -> "private"
            else -> "matched_only"
        }
        val body = JSONObject()
            .put("id", id)
            .put("nickname", nickname.take(20))
            .put("introduction", introduction.take(500))
            .put("interests", JSONArray(interests.toList()))
            .put("visibility", visibilityValue)
            .put("allow_discovery", allowDiscovery)
            .put("minimum_match_percent", minimumMatch.coerceIn(60, 100))
            .put("allow_messages", allowMessages)
            .put("seeking_romantic", seekingRomantic)
            .put("avatar_gender", if (avatarGender == "male") "male" else "female")
            .put("avatar_style", avatarStyle.coerceIn(0, 7))
            .put("romance_badge_icon", romanceBadgeIcon.take(12))
            .put("romance_badge_name", romanceBadgeName.take(40))
            .put("equipped_character_title", equippedCharacterTitle.take(40))
            .put("show_growth_badge_public", showGrowthBadgePublic)
        request(connection, "POST", "/rest/v1/profiles?on_conflict=id", body)
    }
}

@Composable
fun CloudProfileSyncCard(
    connection: SupabaseConnection,
    nickname: String,
    introduction: String,
    interests: Set<String>,
    visibility: String,
    allowDiscovery: Boolean,
    minimumMatch: Int,
    allowMessages: Boolean,
    seekingRomantic: Boolean,
    photoUri: String?,
    avatarGender: String,
    avatarStyle: Int,
    growthBadgeIcon: String = "",
    growthBadgeName: String = "",
    equippedCharacterTitle: String = "",
    showGrowthBadgePublic: Boolean = false,
    explicitPhotoRemovalRequested: Boolean = false,
    context: Context,
    onDiscoveryConsentLoaded: (Boolean) -> Unit,
    onPhotoRemovalCompleted: () -> Unit,
    onLoaded: (String, String, Set<String>, String, Int, Boolean, Boolean, Boolean, String, Int, Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("프로필 정보를 이 계정의 Supabase 서버에 동기화할 수 있습니다.") }
    var signedPhotoUrl by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(connection.baseUrl, connection.accessToken) {
        if (connection.accessToken.isNotBlank()) {
            runBestEffortPreservingCancellation {
                CloudProfileApi.load(connection).optBoolean("allow_discovery", false)
            }.onSuccess(onDiscoveryConsentLoaded)
        }
    }
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else Lavender), border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else null) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(appText("☁️ 내 프로필 클라우드 동기화"), color = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.onSurface, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(appText("닉네임·자기소개·관심사·인연찾기 노출 동의·일반 공개 범위·최소 궁합 기준을 계정에 저장합니다. 선택한 300KB 이하 사진은 비공개 Storage에 별도로 업로드하며, 열람 권한 확인 후 표시됩니다."), color = if (Theme2Design.active) Theme2Design.textSecondary else Ink.copy(alpha = .75f), style = MaterialTheme.typography.bodySmall)
            signedPhotoUrl?.let { photoUrl ->
                AsyncImage(model = photoUrl, contentDescription = "내 프로필 사진", modifier = Modifier.fillMaxWidth().height(170.dp), contentScale = ContentScale.Crop)
            }
            OutlinedButton(
                enabled = !busy && !photoUri.isNullOrBlank(),
                onClick = {
                    busy = true
                    scope.launch {
                        try {
                            CloudProfileApi.uploadPhoto(connection, context, photoUri!!)
                            signedPhotoUrl = CloudProfileApi.signedPhotoUrl(connection, CloudProfileApi.currentUserId(connection))
                            message = "프로필 사진을 비공개 서버에 저장하고 안전하게 불러왔습니다."
                        } catch (cancelled: kotlinx.coroutines.CancellationException) {
                            throw cancelled
                        } catch (e: Exception) {
                            message = e.message ?: "사진 업로드에 실패했습니다."
                        } finally { busy = false }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.primary),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else MaterialTheme.colorScheme.primary)
            ) { Text(appText(if (photoUri.isNullOrBlank()) "사진을 선택하면 서버 업로드 가능" else "300KB 사진을 서버에 업로드")) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    enabled = !busy,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.primary),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else MaterialTheme.colorScheme.primary),
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                val row = CloudProfileApi.load(connection)
                                val values = row.optJSONArray("interests") ?: JSONArray()
                                signedPhotoUrl = if (row.optString("avatar_url").isNotBlank()) CloudProfileApi.signedPhotoUrl(connection, CloudProfileApi.currentUserId(connection)) else null
                                val loadedInterests = (0 until values.length()).map { values.optString(it) }.filter { it.isNotBlank() }.toSet()
                                val visibilityText = when (row.optString("visibility")) {
                                    "all_members" -> "전체 공개"
                                    "high_compatibility_only" -> "높은 궁합 회원만"
                                    "private" -> "비공개"
                                    else -> "매칭 회원만"
                                }
                                onLoaded(
                                    row.optString("nickname"),
                                    row.optString("introduction"),
                                    loadedInterests,
                                    visibilityText,
                                    row.optInt("minimum_match_percent", 80).coerceIn(60, 100),
                                    row.optBoolean("allow_messages", true),
                                    row.optBoolean("seeking_romantic", false),
                                    row.optBoolean("allow_discovery", false),
                                    row.optString("avatar_gender", "female"),
                                    row.optInt("avatar_style", 0).coerceIn(0, 7),
                                    row.optBoolean("show_growth_badge_public", false)
                                )
                                message = "서버 프로필을 불러왔습니다."
                            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                                throw cancelled
                            } catch (e: Exception) { message = e.message ?: "불러오기에 실패했습니다." }
                            finally { busy = false }
                        }
                    }
                ) { Text(appText("서버에서 불러오기")) }
                Button(
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.primary, contentColor = if (Theme2Design.active) Theme2Design.cardSurface else MaterialTheme.colorScheme.onPrimary),
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                CloudProfileApi.save(connection, nickname, introduction, interests, visibility, allowDiscovery, minimumMatch, allowMessages, seekingRomantic, avatarGender, avatarStyle, growthBadgeIcon, growthBadgeName, equippedCharacterTitle, showGrowthBadgePublic)
                                val photoCleanupComplete = if (shouldClearRemoteProfilePhoto(photoUri, explicitPhotoRemovalRequested)) {
                                    val cleaned = CloudProfileApi.clearOwnPhoto(connection)
                                    signedPhotoUrl = null
                                    onPhotoRemovalCompleted()
                                    cleaned
                                } else true
                                message = if (photoCleanupComplete) {
                                    "프로필과 인연찾기 노출 동의를 저장했습니다. 친구 연결은 요청 수락 후, 연인 매칭은 양쪽의 별도 동의 후 확정됩니다."
                                } else {
                                    "프로필 사진은 제거했지만 저장소 파일 정리가 완료되지 않았습니다. 고객센터에 문의해 주세요."
                                }
                            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                                throw cancelled
                            } catch (e: Exception) { message = e.message ?: "저장에 실패했습니다." }
                            finally { busy = false }
                        }
                    }
                ) { Text(appText("서버에 저장하기")) }
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.primary)
            Text(message, color = if (Theme2Design.active) Theme2Design.textSecondary else Ink.copy(alpha = .8f), style = MaterialTheme.typography.bodySmall)
        }
    }
}
