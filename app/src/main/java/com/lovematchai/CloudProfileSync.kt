package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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

private object CloudProfileApi {
    private suspend fun request(connection: SupabaseConnection, method: String, path: String, body: JSONObject? = null): String =
        withContext(Dispatchers.IO) {
            val http = (URL(connection.baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("apikey", connection.anonKey)
                setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
                setRequestProperty("Content-Type", "application/json")
                if (method == "POST") setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
                if (body != null) doOutput = true
            }
            try {
                if (body != null) http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val stream = if (code in 200..299) http.inputStream else http.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("서버 응답 오류 ($code): " + response.take(220))
                response
            } finally { http.disconnect() }
        }

    suspend fun load(connection: SupabaseConnection): JSONObject {
        val user = JSONObject(request(connection, "GET", "/auth/v1/user"))
        val id = user.optString("id")
        if (id.isBlank()) throw IllegalStateException("로그인 회원 정보를 확인할 수 없습니다.")
        val rows = JSONArray(request(connection, "GET", "/rest/v1/profiles?select=nickname,introduction,interests,visibility,minimum_match_percent,allow_messages&id=eq.$id"))
        if (rows.length() == 0) throw IllegalStateException("회원 프로필이 아직 생성되지 않았습니다. Supabase SQL 마이그레이션 적용 여부를 확인해 주세요.")
        return rows.getJSONObject(0)
    }

    suspend fun save(
        connection: SupabaseConnection,
        nickname: String,
        introduction: String,
        interests: Set<String>,
        visibility: String,
        minimumMatch: Int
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
            .put("minimum_match_percent", minimumMatch.coerceIn(60, 100))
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
    minimumMatch: Int,
    onLoaded: (String, String, Set<String>, String, Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("프로필 정보를 이 계정의 Supabase 서버에 동기화할 수 있습니다.") }
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Lavender)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("☁️ 내 프로필 클라우드 동기화", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text("닉네임·자기소개·관심사·공개 범위·최소 궁합 기준을 계정에 저장합니다. 사진 파일과 차단 목록은 아직 별도 연결 단계입니다.", color = Ink.copy(alpha = .75f), style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                val row = CloudProfileApi.load(connection)
                                val values = row.optJSONArray("interests") ?: JSONArray()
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
                                    row.optInt("minimum_match_percent", 80).coerceIn(60, 100)
                                )
                                message = "서버 프로필을 불러왔습니다."
                            } catch (e: Exception) { message = e.message ?: "불러오기에 실패했습니다." }
                            finally { busy = false }
                        }
                    }
                ) { Text("서버에서 불러오기") }
                Button(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                CloudProfileApi.save(connection, nickname, introduction, interests, visibility, minimumMatch)
                                message = "프로필을 서버에 저장했습니다."
                            } catch (e: Exception) { message = e.message ?: "저장에 실패했습니다." }
                            finally { busy = false }
                        }
                    }
                ) { Text("서버에 저장하기") }
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(message, color = Ink.copy(alpha = .8f), style = MaterialTheme.typography.bodySmall)
        }
    }
}
