package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
    val allowMessages: Boolean,
    val similarity: Int?
)

private object MemberDiscoveryApi {
    suspend fun load(connection: SupabaseConnection): List<DiscoverableMember> =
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
                    it.write(JSONObject().put("result_limit", 30).toString().toByteArray(Charsets.UTF_8))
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
                        allowMessages = row.optBoolean("allow_messages", true),
                        similarity = score
                    )
                }
            } finally {
                http.disconnect()
            }
        }
}

@Composable
fun MemberDiscoveryCard(connection: SupabaseConnection) {
    val scope = rememberCoroutineScope()
    var members by remember { mutableStateOf<List<DiscoverableMember>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("서버가 공개 범위, 궁합 기준, 양방향 차단 여부를 확인한 회원만 표시합니다.") }
    var selectedMember by remember { mutableStateOf<DiscoverableMember?>(null) }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            Modifier.fillMaxWidth().padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("💞 회원 둘러보기", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(
                "상대방의 공개 설정을 존중하는 안전한 회원 탐색입니다. 서버가 허용한 프로필 정보만 받아옵니다.",
                style = MaterialTheme.typography.bodySmall,
                color = Ink.copy(alpha = .72f)
            )
            Button(
                enabled = !loading,
                onClick = {
                    loading = true
                    scope.launch {
                        try {
                            members = MemberDiscoveryApi.load(connection)
                            loaded = true
                            message = if (members.isEmpty())
                                "현재 공개된 회원이 없어요. 새로운 인연이 등록되면 이곳에서 만날 수 있습니다."
                            else "${members.size}명의 공개 프로필을 불러왔습니다."
                        } catch (e: Exception) {
                            message = e.message ?: "회원 목록을 불러오지 못했습니다."
                        } finally {
                            loading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (loading) "회원 확인 중..." else if (loaded) "회원 목록 새로고침" else "공개된 회원 찾아보기") }

            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(message, color = Ink.copy(alpha = .78f), style = MaterialTheme.typography.bodySmall)

            members.forEach { member ->
                HorizontalDivider(color = Lavender)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(member.nickname, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (member.similarity != null) {
                            Text("궁합 참고 ${member.similarity}%", color = Rose, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (member.introduction.isNotBlank()) {
                        Text(member.introduction, color = Ink.copy(alpha = .82f), style = MaterialTheme.typography.bodyMedium)
                    }
                    if (member.interests.isNotEmpty()) {
                        Text(member.interests.joinToString(" · "), color = Ink.copy(alpha = .62f), style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        if (member.allowMessages) "쪽지 수신 허용 회원" else "쪽지 수신을 받지 않는 회원",
                        color = if (member.allowMessages) Rose else Ink.copy(alpha = .55f),
                        style = MaterialTheme.typography.labelSmall
                    )
                    if (member.allowMessages) {
                        OutlinedButton(
                            onClick = { selectedMember = member },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("💌 쪽지 보내기") }
                    }
                }
            }
            Text(
                "궁합 수치는 대화 참고 지표이며 관계의 성공 가능성을 뜻하지 않습니다. 사진 열람과 쪽지 전송은 별도의 권한 검증이 필요합니다.",
                color = Ink.copy(alpha = .58f),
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
