package com.lovematchai

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.Path as AndroidPath
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import coil.compose.AsyncImage
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL


/** Original vector artwork shared by the invite-card preview and exported card. */
@Composable
private fun FriendInviteVectorPreview(modifier: Modifier = Modifier) {
    ComposeCanvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(brush = androidx.compose.ui.graphics.Brush.linearGradient(
            listOf(Color(0xFFF8EAF3), Color(0xFFE9DDF4), Color(0xFFFFF5E9))
        ))
        drawCircle(Color(0xFFD8B77B).copy(alpha = .75f), size.minDimension * .34f,
            androidx.compose.ui.geometry.Offset(w * .5f, h * .49f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(size.minDimension * .012f))
        drawCircle(Color(0xFFD98EAF), size.minDimension * .09f,
            androidx.compose.ui.geometry.Offset(w * .37f, h * .39f))
        drawCircle(Color(0xFF79589E), size.minDimension * .09f,
            androidx.compose.ui.geometry.Offset(w * .63f, h * .39f))
        val left = androidx.compose.ui.graphics.Path().apply {
            moveTo(w*.17f,h*.91f); cubicTo(w*.17f,h*.62f,w*.27f,h*.55f,w*.39f,h*.57f)
            cubicTo(w*.47f,h*.58f,w*.49f,h*.72f,w*.49f,h*.91f); close()
        }
        val right = androidx.compose.ui.graphics.Path().apply {
            moveTo(w*.51f,h*.91f); cubicTo(w*.51f,h*.72f,w*.53f,h*.58f,w*.61f,h*.57f)
            cubicTo(w*.73f,h*.55f,w*.83f,h*.62f,w*.83f,h*.91f); close()
        }
        drawPath(left, Color(0xFFE7B9D1)); drawPath(right, Color(0xFFCAB8E4))
        drawLine(Color(0xFFD0AD70), androidx.compose.ui.geometry.Offset(w*.42f,h*.68f),
            androidx.compose.ui.geometry.Offset(w*.58f,h*.68f), size.minDimension*.018f)
        drawCircle(Color.White, size.minDimension*.022f, androidx.compose.ui.geometry.Offset(w*.5f,h*.68f))
    }
}

private fun drawFriendInviteVector(canvas: Canvas, width: Float, height: Float) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val scale = minOf(width, height)
    paint.shader = android.graphics.LinearGradient(0f, 0f, width, height,
        intArrayOf(android.graphics.Color.rgb(248,234,243), android.graphics.Color.rgb(233,221,244), android.graphics.Color.rgb(255,245,233)),
        null, android.graphics.Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, width, height, paint)
    paint.shader = null
    paint.color = android.graphics.Color.rgb(216,183,123)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = scale * .012f
    canvas.drawCircle(width*.5f, height*.49f, scale*.34f, paint)
    paint.style = Paint.Style.FILL
    paint.color = android.graphics.Color.rgb(217,142,175)
    canvas.drawCircle(width*.37f,height*.39f,scale*.09f,paint)
    paint.color = android.graphics.Color.rgb(121,88,158)
    canvas.drawCircle(width*.63f,height*.39f,scale*.09f,paint)
    val left = AndroidPath().apply {
        moveTo(width*.17f,height*.91f); cubicTo(width*.17f,height*.62f,width*.27f,height*.55f,width*.39f,height*.57f)
        cubicTo(width*.47f,height*.58f,width*.49f,height*.72f,width*.49f,height*.91f); close()
    }
    val right = AndroidPath().apply {
        moveTo(width*.51f,height*.91f); cubicTo(width*.51f,height*.72f,width*.53f,height*.58f,width*.61f,height*.57f)
        cubicTo(width*.73f,height*.55f,width*.83f,height*.62f,width*.83f,height*.91f); close()
    }
    paint.color = android.graphics.Color.rgb(231,185,209); canvas.drawPath(left,paint)
    paint.color = android.graphics.Color.rgb(202,184,228); canvas.drawPath(right,paint)
    paint.color = android.graphics.Color.rgb(208,173,112); paint.strokeWidth = scale*.018f
    canvas.drawLine(width*.42f,height*.68f,width*.58f,height*.68f,paint)
    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(width*.5f,height*.68f,scale*.022f,paint)
}

private data class DiscoverableMember(
    val id: String,
    val nickname: String,
    val introduction: String,
    val interests: List<String>,
    val avatarGender: String,
    val avatarStyle: Int,
    val photoPath: String?,
    val allowMessages: Boolean,
    val similarity: Int?,
    val assessmentLevel: Int,
    val selfKnowledgeLevel: Int
)


private object DiscoveryFriendApi {
    private suspend fun rpc(connection: SupabaseConnection, name: String, body: JSONObject = JSONObject()): String {
        val result = connection.authorizedRequest { bearerToken ->
            withContext(Dispatchers.IO) {
                val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + name).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 15000
                    doOutput = true
                    setRequestProperty("apikey", connection.anonKey)
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                    setRequestProperty("Content-Type", "application/json")
                }
                try {
                    http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                    val status = http.responseCode
                    val response = (if (status in 200..299) http.inputStream else http.errorStream)
                        ?.bufferedReader()?.use { it.readText() }.orEmpty()
                    SupabaseHttpResponse(status, response)
                } finally {
                    http.disconnect()
                }
            }
        }
        if (result.statusCode !in 200..299) {
            val detail = runCatching { JSONObject(result.body).optString("message") }.getOrNull().orEmpty()
            throw IllegalStateException(detail.ifBlank {
                if (result.statusCode == 401) "로그인 인증이 만료되었습니다. 다시 로그인해 주세요."
                else "친구 요청을 보내지 못했습니다. (${result.statusCode})"
            })
        }
        return result.body
    }

    suspend fun sendRequest(
        connection: SupabaseConnection,
        memberId: String,
        minimumCoreLevel: Int,
        minimumMatchScore: Int
    ) {
        rpc(connection, "create_friend_request_from_discovery",
            JSONObject()
                .put("p_recipient_id", memberId)
                .put("p_minimum_core_level", minimumCoreLevel)
                .put("p_minimum_match_score", minimumMatchScore))
    }

    suspend fun connectionStates(connection: SupabaseConnection): Map<String, Pair<String, Boolean>> {
        val rows = JSONArray(rpc(connection, "list_my_relationship_connections"))
        return buildMap {
            for (index in 0 until rows.length()) {
                val row = rows.optJSONObject(index) ?: continue
                val peerId = row.optString("peer_id")
                if (peerId.isNotBlank()) {
                    put(peerId, row.optString("status") to row.optBoolean("i_am_requester"))
                }
            }
        }
    }
}

private object MemberDiscoveryApi {
    suspend fun load(connection: SupabaseConnection, minimumCoreLevel: Int, minimumMatchScore: Int): List<DiscoverableMember> {
        val result = connection.authorizedRequest { bearerToken ->
            withContext(Dispatchers.IO) {
                val http = (URL(connection.baseUrl.trimEnd('/') +
                    "/rest/v1/rpc/get_discoverable_profiles").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 15000
                    doOutput = true
                    setRequestProperty("apikey", connection.anonKey)
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                    setRequestProperty("Content-Type", "application/json")
                }
                try {
                    http.outputStream.use {
                        it.write(JSONObject().put("result_limit", 30)
                            .put("minimum_core_level", minimumCoreLevel.coerceIn(1, 18))
                            .put("minimum_match_score", minimumMatchScore.coerceIn(60, 100))
                            .toString().toByteArray(Charsets.UTF_8))
                    }
                    val status = http.responseCode
                    val response = (if (status in 200..299) http.inputStream else http.errorStream)
                        ?.bufferedReader()?.use { it.readText() }.orEmpty()
                    SupabaseHttpResponse(status, response)
                } finally {
                    http.disconnect()
                }
            }
        }
        if (result.statusCode !in 200..299) {
            val hint = if (result.statusCode == 404 || result.statusCode == 400)
                " 회원 탐색 SQL 마이그레이션이 적용되었는지 확인해 주세요." else ""
            throw IllegalStateException(
                if (result.statusCode == 401) "로그인 인증이 만료되었습니다. 다시 로그인해 주세요."
                else "회원 목록을 불러오지 못했습니다 (${result.statusCode}).$hint"
            )
        }
        val rows = JSONArray(result.body)
        return (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            val interests = row.optJSONArray("interests") ?: JSONArray()
            val score = if (row.isNull("similarity_percent")) null
                else row.optInt("similarity_percent").coerceIn(0, 100)
            DiscoverableMember(
                id = row.optString("member_id"),
                nickname = row.optString("nickname").ifBlank { "이름 없는 회원" },
                introduction = row.optString("introduction"),
                interests = (0 until interests.length()).map { interests.optString(it) }
                    .filter { it.isNotBlank() }.take(8),
                avatarGender = if (row.optString("avatar_gender") == "male") "male" else "female",
                avatarStyle = row.optInt("avatar_style", 0).coerceIn(0, 7),
                photoPath = row.optString("avatar_url").takeIf { it.isNotBlank() },
                allowMessages = row.optBoolean("allow_messages", true),
                similarity = score,
                assessmentLevel = row.optInt("love_assessment_level", 0).coerceIn(0, 3),
                selfKnowledgeLevel = row.optInt("core_assessment_level", 0).coerceIn(0, 18)
            )
        }
    }
}

@Composable
private fun MemberAvatar(connection: SupabaseConnection, member: DiscoverableMember, fallback: String) {
    var signedUrl by remember(member.id, member.photoPath) { mutableStateOf<String?>(null) }
    LaunchedEffect(connection.accessToken, member.id, member.photoPath) {
        signedUrl = if (member.photoPath == null) null else
            runCatching { CloudProfileApi.signedPhotoUrl(connection, member.id) }.getOrNull()
    }
    Box(
        Modifier.size(60.dp).clip(RoundedCornerShape(18.dp))
            .background(if (Theme2Design.active) Theme2Design.palette.surfaceSoft else MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        if (signedUrl != null) {
            AsyncImage(
                model = signedUrl,
                contentDescription = "${member.nickname}님의 프로필 사진",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(fallback, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun MemberDiscoveryCard(connection: SupabaseConnection) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showInviteCard by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf<List<DiscoverableMember>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("인연찾기 노출에 동의하고, 연인 찾기가 켜져 있으며, 궁합·연령·차단 조건을 통과한 회원만 표시합니다.") }
    var selectedMember by remember { mutableStateOf<DiscoverableMember?>(null) }
    var selectedFriendForNote by remember { mutableStateOf<DiscoverableMember?>(null) }
    var requestBusy by remember { mutableStateOf(false) }
    var connectionStates by remember { mutableStateOf<Map<String, Pair<String, Boolean>>>(emptyMap()) }
    var minimumCoreLevel by rememberSaveable { mutableIntStateOf(1) }
    var minimumMatchScore by rememberSaveable { mutableIntStateOf(80) }
    var sortMode by rememberSaveable { mutableStateOf("compatibility") }
    var visibleMemberCount by rememberSaveable { mutableIntStateOf(6) }
    val displayMembers = remember(members, sortMode) {
        when (sortMode) {
            "self" -> members.sortedWith(compareByDescending<DiscoverableMember> { it.selfKnowledgeLevel }.thenByDescending { it.similarity ?: -1 })
            "profile" -> members.sortedBy { it.nickname.lowercase() }
            else -> members.sortedWith(compareByDescending<DiscoverableMember> { it.similarity ?: -1 }.thenByDescending { it.selfKnowledgeLevel })
        }
    }

    val visibleMembers = displayMembers.take(visibleMemberCount)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (Theme2Design.active) 26.dp else 20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (Theme2Design.active) Color.Transparent else Color(0xFFFFF4DD)
        ),
        border = if (Theme2Design.active) null else androidx.compose.foundation.BorderStroke(1.dp,Color(0xFFD9B879)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (Theme2Design.active) 0.dp else 3.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(if (Theme2Design.active) 2.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(if (Theme2Design.active) 12.dp else 14.dp)
        ) {
            if (!Theme2Design.active) Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Surface(
                    color = Color(0xFF51436D),
                    contentColor = Color(0xFFFFD6A5),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(appText("♡"), Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(appText("나와 맞는 인연 찾기"), style = MaterialTheme.typography.titleLarge, color = if (Theme2Design.active) Theme2Design.textPrimary else Color(0xFF29483C), fontWeight = FontWeight.ExtraBold)
                    Text(appText("✦ 새로운 인연을 만나는 곳 ✦"), style = MaterialTheme.typography.bodySmall, color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFF6E7968))
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFFFFEAF1),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFEBC7D8))
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        if(Theme2Design.active) Theme2ShowcaseArt("mail",Modifier.size(36.dp),rose=true)
                        Text("친구 초대 카드", color = if (Theme2Design.active) Theme2Design.textPrimary else Color(0xFF70445F), fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium)
                    }
                    Text("친구에게 NBTI 종합심리검사를 소개하고 함께 인연을 찾아보세요. 문자나 카카오톡, 다른 소셜 앱으로 보낼 수 있어요.",
                        color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFF765F6D), style = MaterialTheme.typography.bodySmall)
                    if (Theme2Design.active) Theme2OutlineButton("초대 카드 보내기",{showInviteCard=true},Modifier.fillMaxWidth())
                    else Button(
                        onClick = { showInviteCard = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Text("카카오톡 · 문자 · 소셜로 카드 보내기")
                    }
                }
            }
            Text(appText("궁합 기준"), style = MaterialTheme.typography.titleSmall, color = if (Theme2Design.active) Theme2Design.textPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)
            Text(appText("선택한 점수 이상으로 분석된 회원을 우선해서 보여드려요."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(60, 70, 80, 90, 95).forEach { score ->
                    FilterChip(selected = minimumMatchScore == score, onClick = { minimumMatchScore = score; loaded = false; members = emptyList(); visibleMemberCount = 6 }, label = { Text(appText("${score}점")) })
                }
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(appText("자기이해 기준"), style = MaterialTheme.typography.titleSmall, color = if (Theme2Design.active) Theme2Design.textPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)
            Text(appText("CORE와 관계별 성향 분석, 심층분석의 완료 단계를 합산한 자기이해 진행도입니다. 선택한 단계 이상인 회원을 살펴봅니다. 사람의 우열이 아닌 자기탐색의 누적 깊이를 뜻합니다."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            (1..18).toList().chunked(6).forEach { levels ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    levels.forEach { level ->
                        FilterChip(
                            modifier = Modifier.weight(1f),
                            selected = minimumCoreLevel == level,
                            onClick = { minimumCoreLevel = level; loaded = false; members = emptyList(); visibleMemberCount = 6 },
                            label = { Text(appText("$level")) }
                        )
                    }
                }
            }
            if (!Theme2Design.active) Text(appText("자기이해 누적 단계 1~18 · 프로필의 전체 진행도를 기준으로 살펴봅니다."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            if (!Theme2Design.active) Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFFFFEAF1),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFEBC7D8))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("인연을 살펴보는 순서", color = if (Theme2Design.active) Theme2Design.textPrimary else Color(0xFF70445F), fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
                    Text("궁합과 자기이해 기준을 정한 뒤 추천 프로필을 살펴보세요. 마음이 가는 사람에게는 부담 없이 인사를 건넬 수 있어요.", color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFF765F6D), style = MaterialTheme.typography.bodySmall)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        listOf("① 기준 설정", "② 회원 발견", "③ 마음 전하기").forEach { label ->
                            Surface(color = Color.White.copy(alpha = 0.8f), shape = RoundedCornerShape(10.dp)) {
                                Text(label, Modifier.padding(horizontal = 7.dp, vertical = 6.dp), color = if (Theme2Design.active) Theme2Design.palette.secondaryInk else Color(0xFF80566E), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Text(appText("인연찾기 노출 동의와 연인 찾기 설정, 궁합·연령·차단 조건을 서버에서 다시 확인한 프로필만 보여드립니다."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                enabled = !loading,
                onClick = {
                    loading = true
                    scope.launch {
                        try {
                            members = MemberDiscoveryApi.load(connection, minimumCoreLevel, minimumMatchScore)
                            visibleMemberCount = 6
                            connectionStates = runCatching { DiscoveryFriendApi.connectionStates(connection) }
                                .getOrDefault(emptyMap())
                            loaded = true
                            message = if (members.isEmpty())
                                "현재 추천 가능한 회원이 없습니다. 공개 설정과 성향검사 결과의 서버 매칭 분석이 준비된 회원부터 이곳에 표시됩니다."
                            else "${members.size}명의 공개 프로필을 불러왔습니다."
                        } catch (e: Exception) {
                            message = e.message ?: "회원 목록을 불러오지 못했습니다."
                        } finally {
                            loading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(vertical = 13.dp)
            ) {
                Text(if (loading) "회원 확인 중..." else if (loaded) "회원 목록 새로고침" else "친구 찾기 · 친구 요청 보내기")
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (members.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(if (Theme2Design.active) "검색 결과 정렬" else "나에게 맞는 방식으로 살펴보기", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(selected = sortMode == "compatibility", onClick = { sortMode = "compatibility"; visibleMemberCount = 6 }, label = { Text("궁합 우선") })
                        FilterChip(selected = sortMode == "self", onClick = { sortMode = "self"; visibleMemberCount = 6 }, label = { Text("자기이해 우선") })
                        FilterChip(selected = sortMode == "profile", onClick = { sortMode = "profile"; visibleMemberCount = 6 }, label = { Text("이름순") })
                    }
                    Text("발견한 인연 ${visibleMembers.size} / ${displayMembers.size}명 · 정렬 기준은 언제든 바꿀 수 있어요.", color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(message, color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall)
            visibleMembers.forEach { member ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(if (Theme2Design.active) 22.dp else 16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFFFFF9EF)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFE7D8BC)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            val faces = if (member.avatarGender == "male")
                                listOf("👨🏻", "👨🏼", "👨🏽", "👨🏻‍🦱", "👨🏻‍🦰", "👨🏼‍🦰", "👨🏾", "👨🏿")
                            else listOf("👩🏻", "👩🏼", "👩🏽", "👩🏻‍🦰", "👩🏻‍🦱", "👩🏼‍🦰", "👩🏾", "👩🏿")
                            MemberAvatar(connection, member, faces[member.avatarStyle])
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(member.nickname, style = MaterialTheme.typography.titleMedium, color = if (Theme2Design.active) Theme2Design.textPrimary else MaterialTheme.colorScheme.onSurface)
                                Surface(color = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFFECE4F8), shape = RoundedCornerShape(50.dp)) {
                                    Text(appText(if(Theme2Design.active) "자기이해 ${member.selfKnowledgeLevel}/18단계" else "✦ 자기이해 ${member.selfKnowledgeLevel}/18단계"),
                                        Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall, color = if (Theme2Design.active) Theme2Design.palette.secondaryInk else Color(0xFF594477),
                                        fontWeight = FontWeight.Bold)
                                }
                                if (member.assessmentLevel > 0) Text(appText("연인 성향 ${member.assessmentLevel}단계 완료"), style = MaterialTheme.typography.labelSmall, color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(if (member.photoPath != null) "사진 프로필" else "나만의 캐릭터 프로필", style = MaterialTheme.typography.labelSmall,
                                    color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (member.similarity != null) {
                                Surface(color = if (Theme2Design.active) Theme2Design.pinkSoft else MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50.dp)) {
                                    if (Theme2Design.active) Row(Modifier.padding(horizontal=9.dp,vertical=6.dp),
                                        verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                                        Theme2ShowcaseArt("heart",Modifier.size(18.dp),rose=true)
                                        Text("${member.similarity}%",color=Theme2Design.violetDeep,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelLarge)
                                    } else Text(appText("💗 ${member.similarity}%"),
                                        Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        if (member.introduction.isNotBlank()) {
                            Text(member.introduction, color = if (Theme2Design.active) Theme2Design.textPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium)
                        }
                        if (member.interests.isNotEmpty()) {
                            Text(member.interests.joinToString("  ·  "),
                                color = if (Theme2Design.active) Theme2Design.palette.secondaryInk else MaterialTheme.colorScheme.secondary,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        val connectionState = connectionStates[member.id]
                        val connectionStatus = connectionState?.first
                        val iAmRequester = connectionState?.second == true
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                when {
                                    connectionStatus == "accepted" -> "✦ 친구로 연결된 사이예요"
                                    connectionStatus == "pending" && iAmRequester -> "친구 연결 요청을 보냈어요 · 수락 대기 중"
                                    connectionStatus == "pending" -> "친구 연결 요청이 도착했어요 · 받은 요청에서 응답할 수 있어요"
                                    else -> "마음에 드는 방식으로 먼저 인사를 건네보세요."
                                },
                                color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                when {
                                    connectionStatus == "accepted" -> {
                                        OutlinedButton(
                                            onClick = {},
                                            enabled = false,
                                            modifier = Modifier.weight(1f),
                                            shape = MaterialTheme.shapes.small
                                        ) { Text(appText("✓ 친구 연결됨")) }
                                    }
                                    connectionStatus == "pending" -> {
                                        OutlinedButton(
                                            onClick = {},
                                            enabled = false,
                                            modifier = Modifier.weight(1f),
                                            shape = MaterialTheme.shapes.small
                                        ) { Text(appText(if (iAmRequester) "요청 보냄" else "요청 도착")) }
                                    }
                                    else -> {
                                        Button(
                                            onClick = { selectedMember = member },
                                            modifier = Modifier.weight(1f),
                                            shape = MaterialTheme.shapes.small
                                        ) { Text(appText("친구 연결 요청")) }
                                    }
                                }
                                if (member.allowMessages) {
                                    OutlinedButton(
                                        onClick = { selectedFriendForNote = member },
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.small
                                    ) { Text(appText("쪽지 보내기  ✉")) }
                                } else {
                                    OutlinedButton(
                                        onClick = {},
                                        enabled = false,
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.small
                                    ) { Text(appText("쪽지 수신 제한")) }
                                }
                            }
                        }
                    }
                }
            }
            if (visibleMemberCount < displayMembers.size) {
                OutlinedButton(
                    onClick = { visibleMemberCount = (visibleMemberCount + 6).coerceAtMost(displayMembers.size) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text("다음 프로필 6명 더 보기  (${displayMembers.size - visibleMemberCount}명 남음)")
                }
            } else if (displayMembers.size > 6) {
                TextButton(onClick = { visibleMemberCount = 6 }, modifier = Modifier.fillMaxWidth()) {
                    Text("처음 6명으로 돌아가기")
                }
            }
            Text(appText("궁합 수치는 대화의 참고 지표이며 관계의 성공 가능성을 뜻하지 않습니다. 사진과 쪽지는 별도의 권한 확인 후 제공됩니다."),
                color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
    if (showInviteCard) {
        AlertDialog(
            onDismissRequest = { showInviteCard = false },
            title = { Text("친구 초대 카드", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FriendInviteVectorPreview(Modifier.fillMaxWidth().height(150.dp))
                    Text("나를 알아가는 새로운 방법", style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF9B557C), fontWeight = FontWeight.ExtraBold)
                    Text("성향을 알아보고, 다양한 상황에서 대화도 연습할 수 있는 NBTI 종합심리검사를 소개합니다. 가볍게 둘러보고 새로운 기능을 경험해 보세요!",
                        style = MaterialTheme.typography.bodyMedium)
                    Text("카카오톡이나 문자, 다른 앱의 공유 메뉴에서 보낼 곳을 선택할 수 있어요.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(onClick = {
                    runCatching {
                        val width = 1080
                        val height = 1350
                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bitmap)
                        drawFriendInviteVector(canvas, width.toFloat(), height.toFloat())
                        val shade = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(145, 255, 246, 238) }
                        canvas.drawRoundRect(RectF(76f, 260f, 1004f, 1090f), 48f, 48f, shade)
                        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = android.graphics.Color.rgb(164, 94, 131)
                            textSize = 68f
                            typeface = Typeface.create("sans-serif", Typeface.BOLD)
                            textAlign = Paint.Align.CENTER
                        }
                        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = android.graphics.Color.rgb(112, 94, 104)
                            textSize = 43f
                            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
                            textAlign = Paint.Align.CENTER
                        }
                        canvas.drawText("작은 초대장을 보냅니다", 540f, 420f, titlePaint)
                        canvas.drawText("나를 알아가는 새로운 방법", 540f, 560f, titlePaint)
                        val lines = listOf("성향을 알아보고, 다양한 상황에서", "대화도 연습할 수 있는", "NBTI 종합심리검사를 소개합니다.", "가볍게 둘러보고 새로운 기능을", "경험해 보세요!")
                        lines.forEachIndexed { index, line -> canvas.drawText(line, 540f, 700f + index * 72f, bodyPaint) }
                        titlePaint.textSize = 58f
                        canvas.drawText("NBTI 종합심리검사", 540f, 1010f, titlePaint)
                        val directory = File(context.cacheDir, "shared").apply { mkdirs() }
                        val imageFile = File(directory, "love_match_friend_invite.png")
                        FileOutputStream(imageFile).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                        bitmap.recycle()
                        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", imageFile)
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_SUBJECT, "NBTI 종합심리검사 초대")
                            putExtra(Intent.EXTRA_TEXT, "나를 알아가는 새로운 방법, NBTI 종합심리검사를 소개합니다!")
                            clipData = android.content.ClipData.newUri(context.contentResolver, "NBTI 종합심리검사 초대 카드", uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(send, "초대 카드 보낼 앱 선택"))
                    }
                    showInviteCard = false
                }) { Text("카드 보내기") }
            },
            dismissButton = {
                TextButton(onClick = { showInviteCard = false }) { Text("닫기") }
            }
        )
    }
    selectedMember?.let { member ->
        AlertDialog(
            onDismissRequest = { if (!requestBusy) selectedMember = null },
            title = { Text(appText("친구 요청을 보낼까요?"), fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("${member.nickname}님에게 친구 요청을 보냅니다. 상대방이 수락하면 친구 목록에 추가돼요."))
                    Text(appText("친구 연결 요청은 무료이며 상대방의 수락이 필요합니다. 쪽지는 친구 수락 전에도 별도로 보낼 수 있고, 기존 쪽지 포인트 정책과 상대방의 수신 설정이 적용됩니다."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    enabled = !requestBusy,
                    onClick = {
                        requestBusy = true
                        scope.launch {
                            try {
                                DiscoveryFriendApi.sendRequest(connection, member.id, minimumCoreLevel, minimumMatchScore)
                                connectionStates = DiscoveryFriendApi.connectionStates(connection)
                                message = "${member.nickname}님에게 친구 요청을 보냈어요. 수락을 기다려 주세요."
                                selectedMember = null
                            } catch (e: Exception) {
                                message = when {
                                    e.message?.contains("relationship_already_exists") == true -> "이미 친구 요청을 보냈거나 친구로 연결되어 있어요."
                                    e.message?.contains("friend_request_cooldown") == true -> "최근 거절된 요청이에요. 7일 후 다시 요청할 수 있어요."
                                    e.message?.contains("member_blocked") == true -> "차단 관계에서는 친구 요청을 보낼 수 없어요."
                                    e.message?.contains("profile_not_discoverable") == true -> "상대방의 공개 설정이나 궁합 조건이 변경되어 요청할 수 없어요. 회원 목록을 새로고침해 주세요."
                                    else -> e.message ?: "친구 요청을 보내지 못했어요."
                                }
                            } finally {
                                requestBusy = false
                            }
                        }
                    }
                ) { Text(appText(if (requestBusy) "요청 보내는 중…" else "친구 요청 보내기")) }
            },
            dismissButton = {
                TextButton(onClick = { selectedMember = null }, enabled = !requestBusy) {
                    Text(appText("취소"))
                }
            }
        )
    }
    selectedFriendForNote?.let { member ->
        NoteComposerDialog(
            connection = connection,
            recipientId = member.id,
            recipientNickname = member.nickname,
            onDismiss = { selectedFriendForNote = null }
        )
    }
}


@Composable
internal fun MemberDiscoveryScreen(
    connection: SupabaseConnection,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val theme2 = Theme2Design.active
    val pageBackground = if (theme2) {
        androidx.compose.ui.graphics.Brush.verticalGradient(
            listOf(Color(0xFFF4EDF8), Theme2Design.palette.background, Color(0xFFF9EFF4))
        )
    } else androidx.compose.ui.graphics.Brush.verticalGradient(
        listOf(Color(0xFF202B38), Color(0xFF29364A))
    )
    val titleColor = if (theme2) Theme2Design.palette.ink else Color(0xFFFFE8C5)
    val secondaryColor = if (theme2) Theme2Design.palette.muted else Color(0xFFD8CFE3)

    Box(modifier.fillMaxSize().then(if (theme2) Modifier else Modifier.background(pageBackground))) {
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (theme2) {
                Theme2ServiceHeader("인연 탐색","궁합과 자기이해 기준에 맞는 공개 프로필을 살펴보세요.","search")
                Theme2OutlineButton("‹ 로맨스 가든",onBack,Modifier.fillMaxWidth())
            } else {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("‹ 사랑과 인연", color = titleColor, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                Text("인연 탐색", color = titleColor, fontWeight = FontWeight.ExtraBold)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(25.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (theme2) Color(0xFFFDF9FF) else Color(0xFF29364A)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, if (theme2) Color(0xFFDCCCEB) else Color(0xFF526176)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 19.dp, vertical = 17.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("✦", color = if (theme2) Color(0xFFD0B477) else Color(0xFFFFD9A8),
                            style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(8.dp))
                        Text("새로운 인연을 천천히 만나보세요",
                            color = titleColor, style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Text(
                        "나와 잘 맞는 사람을 살펴보고, 서로의 속도에 맞춰 마음을 전해 보세요.",
                        color = secondaryColor,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(3) { index ->
                            Text("✧", color = if (theme2) Color(0xFFC9A9D9) else Color(0xFFFFD9A8),
                                style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            }

            MemberDiscoveryCard(connection)
            Spacer(Modifier.height(20.dp))
        }
    }
}
