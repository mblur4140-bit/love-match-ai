package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

private data class MatchQueueCandidate(
    val id: String,
    val nickname: String,
    val score: Int,
    val coreLevel: Int,
    val loveLevel: Int
)

private data class MatchIntroduction(
    val id: String,
    val partnerName: String,
    val score: Int,
    val status: String,
    val myResponse: Boolean?,
    val otherResponse: Boolean?
)

private data class MatchQueueSnapshot(
    val introductions: List<MatchIntroduction>,
    val enabled: Boolean,
    val minimumScore: Int,
    val minimumCoreLevel: Int,
    val minimumLoveLevel: Int,
    val eligibleCount: Int,
    val candidates: List<MatchQueueCandidate>
)

private object MatchQueueApi {
    private suspend fun rpc(connection: SupabaseConnection, name: String, payload: JSONObject): String =
        withContext(Dispatchers.IO) {
            val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + name)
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
                http.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val status = http.responseCode
                val response = (if (status in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (status !in 200..299) {
                    val detail = runCatching { JSONObject(response).optString("message") }.getOrNull().orEmpty()
                    throw IllegalStateException(detail.ifBlank { "매칭 대기열을 불러오지 못했습니다. Supabase 마이그레이션을 확인해 주세요." })
                }
                response
            } finally { http.disconnect() }
        }

    suspend fun load(connection: SupabaseConnection): MatchQueueSnapshot {
        val prefRows = JSONArray(rpc(connection, "get_my_match_preferences", JSONObject()))
        val pref = prefRows.optJSONObject(0) ?: JSONObject()
        val rows = JSONArray(rpc(connection, "get_my_match_queue", JSONObject()))
        val introRows = JSONArray(rpc(connection, "get_my_match_introductions", JSONObject()))
        val introductions = (0 until introRows.length()).mapNotNull { index ->
            val row = introRows.optJSONObject(index) ?: return@mapNotNull null
            MatchIntroduction(
                id = row.optString("introduction_id"),
                partnerName = row.optString("partner_nickname").ifBlank { "LOVE MATCH 회원" },
                score = row.optInt("compatibility_score").coerceIn(0, 100),
                status = row.optString("status"),
                myResponse = if (row.isNull("my_response")) null else row.optBoolean("my_response"),
                otherResponse = if (row.isNull("other_response")) null else row.optBoolean("other_response")
            )
        }
        val candidates = (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            MatchQueueCandidate(
                id = row.optString("candidate_id"),
                nickname = row.optString("nickname").ifBlank { "LOVE MATCH 회원" },
                score = row.optInt("compatibility_score").coerceIn(0, 100),
                coreLevel = row.optInt("core_level").coerceIn(0, 3),
                loveLevel = row.optInt("love_level").coerceIn(0, 3)
            )
        }
        return MatchQueueSnapshot(
            introductions = introductions,
            enabled = pref.optBoolean("enabled", false),
            minimumScore = pref.optInt("minimum_score", 80),
            minimumCoreLevel = pref.optInt("minimum_core_level", 1),
            minimumLoveLevel = pref.optInt("minimum_love_level", 1),
            eligibleCount = rows.optJSONObject(0)?.optInt("eligible_count", 0) ?: 0,
            candidates = candidates
        )
    }

    suspend fun respond(connection: SupabaseConnection, introductionId: String, accept: Boolean): String {
        val rows = JSONArray(rpc(connection, "respond_to_match_introduction", JSONObject()
            .put("p_introduction_id", introductionId)
            .put("p_accept", accept)))
        return rows.optJSONObject(0)?.optString("result_status").orEmpty()
    }

    suspend fun save(
        connection: SupabaseConnection,
        enabled: Boolean,
        minimumScore: Int,
        minimumCoreLevel: Int,
        minimumLoveLevel: Int
    ) {
        rpc(connection, "set_my_match_preferences", JSONObject()
            .put("p_enabled", enabled)
            .put("p_minimum_score", minimumScore)
            .put("p_minimum_core_level", minimumCoreLevel)
            .put("p_minimum_love_level", minimumLoveLevel))
    }
}

@Composable
fun MatchQueueCard(connection: SupabaseConnection) {
    val scope = rememberCoroutineScope()
    var enabled by remember { mutableStateOf(false) }
    var minimumScore by remember { mutableIntStateOf(80) }
    var minimumCore by remember { mutableIntStateOf(1) }
    var minimumLove by remember { mutableIntStateOf(1) }
    var eligibleCount by remember { mutableIntStateOf(0) }
    var candidates by remember { mutableStateOf<List<MatchQueueCandidate>>(emptyList()) }
    var introductions by remember { mutableStateOf<List<MatchIntroduction>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("원하는 궁합과 자기이해 레벨을 설정하고 자동 매칭을 켜보세요.") }

    fun refresh() {
        if (loading) return
        loading = true
        scope.launch {
            try {
                val snapshot = MatchQueueApi.load(connection)
                enabled = snapshot.enabled
                minimumScore = snapshot.minimumScore
                minimumCore = snapshot.minimumCoreLevel
                minimumLove = snapshot.minimumLoveLevel
                eligibleCount = snapshot.eligibleCount
                candidates = snapshot.candidates
                introductions = snapshot.introductions
                loaded = true
                status = if (snapshot.enabled) "서로의 조건을 모두 충족하는 후보를 확인했어요." else "자동 매칭이 꺼져 있어요. 설정을 저장하고 켜면 후보를 확인할 수 있어요."
            } catch (error: Exception) {
                status = error.message ?: "매칭 대기열을 확인하지 못했습니다."
            } finally { loading = false }
        }
    }

    LaunchedEffect(connection.baseUrl, connection.accessToken) {
        if (connection.accessToken.isNotBlank()) refresh()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4DD)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD9B879))
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Surface(color = Color(0xFF51436D), contentColor = Color(0xFFFFD6A5), shape = RoundedCornerShape(14.dp)) {
                    Text(appText("✦"), Modifier.padding(horizontal = 13.dp, vertical = 9.dp), style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFFFD6A5))
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(appText("나의 인연 대기실"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color(0xFF29483C))
                    Text(appText("서로의 조건이 맞는 인연을 조심스럽게 찾아요."), style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6E7968))
                }
            }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(appText(if (enabled) "자동 매칭 켜짐" else "자동 매칭 꺼짐"), fontWeight = FontWeight.Bold)
                    Text(appText("언제든지 중지하거나 다시 시작할 수 있어요."), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = enabled, onCheckedChange = { enabled = it; loaded = false })
            }
            Text(appText("최소 궁합 점수"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(60, 70, 80, 90, 95).forEach { score ->
                    FilterChip(selected = minimumScore == score, onClick = { minimumScore = score; loaded = false },
                        label = { Text(appText("${score}점")) })
                }
            }
            Text(appText("상대방의 자기이해 최소 레벨"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..3).forEach { level ->
                    FilterChip(selected = minimumCore == level, onClick = { minimumCore = level; loaded = false },
                        label = { Text(appText("CORE L$level")) })
                }
            }
            Text(appText("상대방의 연인 성향 최소 레벨"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..3).forEach { level ->
                    FilterChip(selected = minimumLove == level, onClick = { minimumLove = level; loaded = false },
                        label = { Text(appText("LOVE L$level")) })
                }
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
                onClick = {
                    loading = true
                    scope.launch {
                        try {
                            MatchQueueApi.save(connection, enabled, minimumScore, minimumCore, minimumLove)
                            val snapshot = MatchQueueApi.load(connection)
                            eligibleCount = snapshot.eligibleCount
                            candidates = snapshot.candidates
                            introductions = snapshot.introductions
                            loaded = true
                            status = if (enabled) "매칭 조건을 저장했어요. 조건에 맞는 후보를 확인합니다." else "자동 매칭을 중지했어요."
                        } catch (error: Exception) {
                            status = when {
                                error.message?.contains("discovery_consent_required") == true ->
                                    "자동 매칭을 켜려면 먼저 프로필 설정에서 인연찾기 노출을 허용하고 서버에 저장해 주세요."
                                else -> error.message ?: "설정을 저장하지 못했습니다."
                            }
                        } finally { loading = false }
                    }
                }
            ) { Text(appText(if (loading) "저장 중..." else "매칭 조건 저장 및 확인")) }
            if (introductions.isNotEmpty()) {
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(appText("나에게 도착한 인연 소개"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                introductions.forEach { intro ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(intro.partnerName, fontWeight = FontWeight.Bold)
                                    Text(appText("서로의 궁합 참고 점수"), style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(appText("${intro.score}점"), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                            }
                            when {
                                intro.status == "confirmed" -> Text(appText("서로 관심을 확인했어요. 쪽지함에서 대화를 시작할 수 있습니다."), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                                intro.status == "declined" -> Text(appText("이번 인연 소개는 종료되었어요."), style = MaterialTheme.typography.bodySmall)
                                intro.myResponse == true -> Text(appText("관심을 전달했어요. 상대방의 답변을 기다리고 있습니다."), style = MaterialTheme.typography.bodySmall)
                                else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(modifier = Modifier.weight(1f), onClick = {
                                        loading = true
                                        scope.launch {
                                            try {
                                                MatchQueueApi.respond(connection, intro.id, false)
                                                introductions = MatchQueueApi.load(connection).introductions
                                                status = "소개를 정리했어요."
                                            } catch (error: Exception) { status = error.message ?: "응답을 저장하지 못했습니다." }
                                            finally { loading = false }
                                        }
                                    }) { Text(appText("이번에는 패스")) }
                                    Button(modifier = Modifier.weight(1f), onClick = {
                                        loading = true
                                        scope.launch {
                                            try {
                                                MatchQueueApi.respond(connection, intro.id, true)
                                                introductions = MatchQueueApi.load(connection).introductions
                                                status = "관심을 전달했어요. 상대방도 동의하면 채팅방이 열립니다."
                                            } catch (error: Exception) { status = error.message ?: "응답을 저장하지 못했습니다." }
                                            finally { loading = false }
                                        }
                                    }) { Text(appText("관심 있어요")) }
                                }
                            }
                        }
                    }
                }
            }
            if (loaded && enabled) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(appText("내 조건에 맞는 후보"), style = MaterialTheme.typography.labelLarge)
                        Text(appText("${eligibleCount}명"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(appText("대기 인원은 현재 조건에 맞는 후보 수이며, 소개 순번이나 만남을 보장하지 않아요."),
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                candidates.forEach { candidate ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(candidate.nickname, fontWeight = FontWeight.Bold)
                            Text(appText("CORE L${candidate.coreLevel} · LOVE L${candidate.loveLevel}"),
                                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50.dp)) {
                            Text(appText("${candidate.score}점"), Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (eligibleCount == 0) {
                    Text(appText("아직 조건에 맞는 후보가 없어요. 조건을 낮추기보다는 검사를 완료하고 회원 풀이 늘어날 때까지 기다릴 수 있어요."),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(appText(status), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(appText("궁합 점수는 상호 검사 결과의 참고 지표이며, 상대방의 비공개 답변이나 정확한 대기 순번은 공개하지 않습니다."),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
