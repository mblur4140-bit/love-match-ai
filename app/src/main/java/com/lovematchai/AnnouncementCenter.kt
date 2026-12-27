package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal object AnnouncementApi {
    private suspend fun rpc(c: SupabaseConnection, name: String, body: JSONObject = JSONObject()): String =
        withContext(Dispatchers.IO) {
            val http = (URL(c.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + name).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("apikey", c.anonKey)
                setRequestProperty("Authorization", "Bearer ${c.accessToken}")
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }
            try {
                http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val stream = if (code in 200..299) http.inputStream else http.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("공지사항을 불러오지 못했습니다. (오류 $code)")
                response
            } finally { http.disconnect() }
        }

    suspend fun unreadCount(c: SupabaseConnection): Int {
        val rows = list(c)
        return (0 until rows.length()).count { rows.optJSONObject(it)?.isNull("read_at") != false }
    }
    suspend fun list(c: SupabaseConnection) = JSONArray(rpc(c, "list_published_announcements"))
    suspend fun markRead(c: SupabaseConnection, id: String) {
        rpc(c, "mark_announcement_read", JSONObject().put("p_announcement_id", id))
    }
}

@Composable
internal fun AnnouncementScreen(connection: SupabaseConnection, modifier: Modifier = Modifier) {
    // Theme 2 uses the B-design palette; legacy theme behavior stays separate.
    val rose = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFF9A496B)
    val ink = if (Theme2Design.active) Theme2Design.textPrimary else Color(0xFF352B3A)
    var notices by remember { mutableStateOf(JSONArray()) }
    var selected by remember { mutableStateOf<JSONObject?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("새로운 소식을 확인하고 있어요.") }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            busy = true
            try {
                notices = AnnouncementApi.list(connection)
                selected?.let { current ->
                    selected = (0 until notices.length()).mapNotNull { notices.optJSONObject(it) }
                        .firstOrNull { it.optString("id") == current.optString("id") }
                }
                message = if (notices.length() == 0) "아직 등록된 공지가 없습니다." else "NBTI 종합심리검사의 새로운 소식을 전해드려요."
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (e: Exception) { message = e.message ?: "공지사항을 불러오지 못했습니다." }
            finally { busy = false }
        }
    }

    LaunchedEffect(connection.accessToken) { load() }

    val unread = (0 until notices.length()).count { notices.optJSONObject(it)?.isNull("read_at") != false }

    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(if(Theme2Design.active) 16.dp else 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!Theme2Design.active || selected == null) item {
            if (Theme2Design.active) {
                if (selected == null) NeonServiceIntro("notice", "서비스 소식과 중요한 안내를 확인하세요.")
            } else {
                Theme2Art(R.drawable.theme2_scene_chat, Modifier.fillMaxWidth().height(118.dp))
                LoveScreenHeading("LOVE LETTER",if (selected == null) "공지사항" else "소식 자세히 보기",if (selected == null) "서비스 소식과 중요한 안내를 가장 먼저 확인하세요." else "놓치지 않도록 소중한 안내를 이곳에 모았습니다.")
            }
        }
        if (!Theme2Design.active || selected == null) item {
            Surface(
                color = NeonAssessmentDesign.surface,
                shape = RoundedCornerShape(if (Theme2Design.active) 19.dp else 16.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, if (Theme2Design.active) NeonAssessmentDesign.outline else Color.Transparent
                )
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal=13.dp,vertical=if(Theme2Design.active) 5.dp else 13.dp), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                    Text(if (unread > 0) "읽지 않은 공지 ${unread}개" else if(Theme2Design.active) "읽지 않은 공지 없음" else "모든 공지를 확인했어요 ✨", color = ink, fontWeight = FontWeight.Bold,modifier=Modifier.weight(1f))
                    TextButton(onClick = { load() }, enabled = !busy) { Text(appText("새로고침")) }
                }
            }
        }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (selected == null) {
            item {
                if (Theme2Design.active && notices.length()==0 && !busy) {
                    Column(Modifier.fillMaxWidth().padding(vertical=24.dp),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        NeonVectorMedallion("notice", Modifier.size(76.dp))
                        Text(message,color=Theme2Design.textSecondary,style=MaterialTheme.typography.bodyMedium,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                    }
                } else Text(message, color = ink.copy(alpha = .72f), style = MaterialTheme.typography.bodyMedium)
            }
            items((0 until notices.length()).mapNotNull { notices.optJSONObject(it) }, key = { it.optString("id") }) { notice ->
                val isUnread = notice.isNull("read_at")
                Card(
                    onClick = {
                        selected = notice
                        if (isUnread) scope.launch {
                            try {
                                AnnouncementApi.markRead(connection, notice.optString("id"))
                                notices = AnnouncementApi.list(connection)
                                selected = (0 until notices.length()).mapNotNull { notices.optJSONObject(it) }
                                    .firstOrNull { it.optString("id") == notice.optString("id") }
                            } catch (cancelled: CancellationException) { throw cancelled }
            catch (e: Exception) { message = e.message ?: "읽음 처리를 완료하지 못했습니다." }
                        }
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (Theme2Design.active && isUnread) NeonAssessmentDesign.surfaceSoft else NeonAssessmentDesign.surface
                    ),
                    shape = RoundedCornerShape(if (Theme2Design.active) 21.dp else 18.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (Theme2Design.active && isUnread) 1.5.dp else 0.7.dp,
                        if (Theme2Design.active && isUnread) NeonAssessmentDesign.cyan else if (Theme2Design.active) NeonAssessmentDesign.outline else Color.Transparent
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (Theme2Design.active) 2.dp else 0.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            val noticeArt = when(notice.optString("category")) { "update" -> R.drawable.theme2_scene_growth; "event" -> R.drawable.theme2_scene_couple; "maintenance" -> R.drawable.theme2_inner; else -> R.drawable.theme2_scene_chat }
                            if (Theme2Design.active) NeonVectorMedallion(when (notice.optString("category")) {
                                "update" -> "book"; "event" -> "esteem"; "maintenance" -> "settings"; else -> "notice"
                            }, Modifier.size(48.dp))
                            else Theme2Art(noticeArt, Modifier.size(58.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                if (!Theme2Design.active) Text("NBTI 종합심리검사 · NEWS", color = rose.copy(alpha = .78f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                Text(notice.optString("title"), color = ink, fontWeight = FontWeight.Bold, style = if(Theme2Design.active) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text(when(notice.optString("category")) { "update" -> "업데이트"; "event" -> "이벤트"; "maintenance" -> "서비스 점검"; else -> "안내" }, color = rose, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                            if (notice.optBoolean("is_pinned")) Text(appText("중요 공지"), color = if (Theme2Design.active) NeonAssessmentDesign.violet else rose, style = MaterialTheme.typography.labelMedium)
                            if(Theme2Design.active && isUnread) Text("미확인",color=rose,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.labelMedium)
                        }
                        if (!Theme2Design.active) Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Spacer(Modifier.weight(1f))
                            if (isUnread) Surface(
                                color = if (Theme2Design.active) NeonAssessmentDesign.surfaceSoft else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(30.dp)
                            ) {
                                Text(if (Theme2Design.active) "새 소식" else appText("NEW"), Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = rose, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Text(notice.optString("body").replace("\\n", "\n"), color = if (Theme2Design.active) NeonAssessmentDesign.muted else ink.copy(alpha = .72f), maxLines = 2, style = MaterialTheme.typography.bodyMedium)
                        Text(notice.optString("published_at").replace("T", " ").take(16), color = if (Theme2Design.active) NeonAssessmentDesign.muted else ink.copy(alpha = .48f), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        } else {
            item {
                if (Theme2Design.active) TextButton(onClick = { selected = null; load() }, modifier = Modifier.fillMaxWidth()) { Text("‹ 공지 목록", color = rose) }
                else TextButton(onClick = { selected = null; load() }) { Text(appText("← 공지 목록"), color = rose) }
                Card(
                    colors = CardDefaults.cardColors(containerColor = NeonAssessmentDesign.surface),
                    shape = RoundedCornerShape(if (Theme2Design.active) 24.dp else 20.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (Theme2Design.active) 1.dp else 0.dp,
                        if (Theme2Design.active) NeonAssessmentDesign.outline else Color.Transparent
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (Theme2Design.active) 3.dp else 0.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(when(selected?.optString("category")) { "update" -> "업데이트"; "event" -> "이벤트"; "maintenance" -> "서비스 점검"; else -> "안내" }, color = rose, fontWeight = FontWeight.Bold)
                        Text(selected?.optString("title").orEmpty(), color = ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(selected?.optString("published_at").orEmpty().replace("T", " ").take(16), color = if (Theme2Design.active) NeonAssessmentDesign.muted else ink.copy(alpha = .5f), style = MaterialTheme.typography.labelMedium)
                        HorizontalDivider(color = if (Theme2Design.active) NeonAssessmentDesign.outline else LoveUi.SurfaceTint)
                        Text(selected?.optString("body").orEmpty().replace("\\n", "\n"), color = ink, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
