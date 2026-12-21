package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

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

private object MemberDiscoveryApi {
    suspend fun load(connection: SupabaseConnection, minimumCoreLevel: Int, minimumMatchScore: Int): List<DiscoverableMember> =
        withContext(Dispatchers.IO) {
            val http = (URL(connection.baseUrl.trimEnd('/') +
                "/rest/v1/rpc/get_discoverable_profiles").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("apikey", connection.anonKey)
                setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
                setRequestProperty("Content-Type", "application/json")
            }
            try {
                http.outputStream.use {
                    it.write(JSONObject().put("result_limit", 30).put("minimum_core_level", minimumCoreLevel.coerceIn(1, 3)).put("minimum_match_score", minimumMatchScore.coerceIn(60, 100)).toString().toByteArray(Charsets.UTF_8))
                }
                val status = http.responseCode
                val response = (if (status in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (status !in 200..299) {
                    val hint = if (status == 404 || status == 400)
                        " 회원 탐색 SQL 마이그레이션이 적용되었는지 확인해 주세요." else ""
                    throw IllegalStateException("회원 목록을 불러오지 못했습니다 ($status).$hint")
                }
                val rows = JSONArray(response)
                (0 until rows.length()).mapNotNull { index ->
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
                        selfKnowledgeLevel = row.optInt("core_assessment_level", 0).coerceIn(0, 3)
                    )
                }
            } finally {
                http.disconnect()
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
            .background(MaterialTheme.colorScheme.secondaryContainer),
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

@Composable
fun MemberDiscoveryCard(connection: SupabaseConnection) {
    val visual = WorldVisuals.palette
    val scope = rememberCoroutineScope()
    var members by remember { mutableStateOf<List<DiscoverableMember>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("서버가 공개 범위, 궁합 기준, 양방향 차단 여부를 확인한 회원만 표시합니다.") }
    var selectedMember by remember { mutableStateOf<DiscoverableMember?>(null) }
    var minimumCoreLevel by rememberSaveable { mutableIntStateOf(1) }
    var minimumMatchScore by rememberSaveable { mutableIntStateOf(80) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = LoveUi.SurfaceSoft),
        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Surface(
                    color = LoveUi.RoseDark,
                    contentColor = visual.accentAlt,
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(appText("♡"), Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        color = visual.accentAlt,
                        style = MaterialTheme.typography.headlineSmall)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(appText("마음이 닿을 수 있는 사람들"), style = MaterialTheme.typography.titleLarge, color = LoveUi.Ink, fontWeight = FontWeight.ExtraBold)
                    Text(appText("회원 둘러보기 · 서로의 선택을 존중해요"), style = MaterialTheme.typography.bodySmall, color = LoveUi.Muted)
                }
            }
            Text(appText("내가 원하는 최소 궁합 점수"), style = MaterialTheme.typography.titleSmall)
            Text(appText("선택한 점수 이상으로 분석된 회원을 우선해서 보여드려요."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(60, 70, 80, 90, 95).forEach { score ->
                    FilterChip(selected = minimumMatchScore == score, onClick = { minimumMatchScore = score; loaded = false; members = emptyList() }, label = { Text(appText("${score}점")) })
                }
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(appText("상대방의 자기이해 레벨"), style = MaterialTheme.typography.titleSmall)
            Text(appText("나를 알아가는 검사를 선택한 레벨 이상 완료한 회원을 찾아요. 레벨은 사람의 우열이 아니라 자기탐색의 깊이를 뜻합니다."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                (1..3).forEach { level ->
                    FilterChip(selected = minimumCoreLevel == level, onClick = { minimumCoreLevel = level; loaded = false; members = emptyList() }, label = { Text(appText("LEVEL $level")) })
                }
            }
            Text(appText("LEVEL 1 기본 · LEVEL 2 심화 · LEVEL 3 깊이 있는 자기이해"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Text(appText("공개 범위와 궁합 기준, 차단 설정을 서버에서 확인한 프로필만 안전하게 보여드립니다."),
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
                Text(if (loading) "회원 확인 중..." else if (loaded) "새로고침" else "공개된 회원 만나보기")
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall)
            if (members.isNotEmpty()) {
                Text("🌿 인연의 정원", style = MaterialTheme.typography.titleMedium,
                    color = LoveUi.Ink, fontWeight = FontWeight.ExtraBold)
                Text("공개 설정을 허용한 실제 회원 캐릭터예요. 캐릭터를 누르면 쪽지를 보낼 수 있고, 아래 카드에서 소개와 관심사를 살펴볼 수 있어요.",
                    style = MaterialTheme.typography.bodySmall, color = LoveUi.Muted)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    members.take(12).forEach { member ->
                        val faces = if (member.avatarGender == "male")
                            listOf("👨🏻", "👨🏼", "👨🏽", "👨🏻‍🦱", "👨🏻‍🦰", "👨🏼‍🦰", "👨🏾", "👨🏿")
                        else listOf("👩🏻", "👩🏼", "👩🏽", "👩🏻‍🦰", "👩🏻‍🦱", "👩🏼‍🦰", "👩🏾", "👩🏿")
                        Column(
                            modifier = Modifier.width(82.dp).clickable { selectedMember = member },
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            MemberAvatar(connection, member, faces[member.avatarStyle])
                            Text(member.nickname, style = MaterialTheme.typography.labelMedium,
                                color = LoveUi.Ink, maxLines = 1)
                            Text(if (member.similarity != null) "궁합 참고 ${member.similarity}%" else "새로운 인연",
                                style = MaterialTheme.typography.labelSmall, color = LoveUi.Rose,
                                maxLines = 1)
                        }
                    }
                }
                Divider(color = LoveUi.Outline)
                Text("추천 인연 카드", style = MaterialTheme.typography.titleMedium,
                    color = LoveUi.Ink, fontWeight = FontWeight.ExtraBold)
            }
            members.forEach { member ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                                Text(member.nickname, style = MaterialTheme.typography.titleMedium)
                                Text(appText("자기이해 LEVEL ${member.selfKnowledgeLevel} 완료"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                if (member.assessmentLevel > 0) Text(appText("연인 성향 LEVEL ${member.assessmentLevel} 완료"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(if (member.photoPath != null) "사진 프로필" else "나만의 캐릭터 프로필", style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (member.similarity != null) {
                                Surface(color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50.dp)) {
                                    Text(appText("궁합 참고 ${member.similarity}%"),
                                        Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        if (member.introduction.isNotBlank()) {
                            Text(member.introduction, color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium)
                        }
                        if (member.interests.isNotEmpty()) {
                            Text(member.interests.joinToString("  ·  "),
                                color = MaterialTheme.colorScheme.secondary,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text(if (member.allowMessages) "쪽지 수신 가능" else "쪽지 수신 설정 꺼짐",
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall)
                            if (member.allowMessages) {
                                OutlinedButton(onClick = { selectedMember = member },
                                    shape = MaterialTheme.shapes.small) {
                                    Text(appText("마음 전하기  →"))
                                }
                            }
                        }
                    }
                }
            }
            Text(appText("궁합 수치는 대화의 참고 지표이며 관계의 성공 가능성을 뜻하지 않습니다. 사진과 쪽지는 별도의 권한 확인 후 제공됩니다."),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
    selectedMember?.let { member ->
        NoteComposerDialog(
            connection = connection,
            recipientId = member.id,
            recipientNickname = member.nickname,
            onDismiss = { selectedMember = null }
        )
    }
}


@Composable
internal fun RomanceDiscoveryScreen(
    connection: SupabaseConnection,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val visual = WorldVisuals.palette
    Box(
        modifier = modifier.background(
            androidx.compose.ui.graphics.Brush.verticalGradient(
                listOf(visual.questPanel, visual.questPanelAlt, LoveUi.SurfaceSoft)
            )
        )
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                TextButton(onClick = onBack) {
                    Text("‹ 로맨스 가든", color = visual.questText, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                Text("DESTINY DISCOVERY", color = visual.accentAlt,
                    style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = visual.questPanel),
                border = androidx.compose.foundation.BorderStroke(1.dp, visual.accentAlt)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Text("✦  THE GARDEN OF CONNECTIONS  ✦",
                        color = visual.accentAlt, style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black)
                    Text("인연의 정원", color = visual.questText,
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text("월드처럼 둘러보고, 추천 카드로 천천히 알아가요.",
                        color = visual.questMuted, style = MaterialTheme.typography.bodyMedium)
                    Text("서로의 공개 설정과 차단 여부를 존중하며, 공개를 허용한 프로필만 표시합니다.",
                        color = visual.questMuted, style = MaterialTheme.typography.bodySmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            MemberDiscoveryCard(connection)
            Text("궁합은 대화를 시작하기 위한 참고 정보이며, 사람의 가치나 관계의 성공을 판정하지 않습니다.",
                color = visual.questText, style = MaterialTheme.typography.labelSmall)
        }
    }
}
