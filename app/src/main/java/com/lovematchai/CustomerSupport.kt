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

internal object CustomerSupportApi {
    private suspend fun rpc(c: SupabaseConnection, name: String, body: JSONObject = JSONObject()): String {
        val result = c.authorizedRequest { bearerToken ->
            withContext(Dispatchers.IO) {
                val http = (URL(c.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + name).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 15000
                    setRequestProperty("apikey", c.anonKey)
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                    setRequestProperty("Content-Type", "application/json")
                    doOutput = true
                }
                try {
                    http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                    val code = http.responseCode
                    val stream = if (code in 200..299) http.inputStream else http.errorStream
                    val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    SupabaseHttpResponse(code, response)
                } finally { http.disconnect() }
            }
        }
        if (result.statusCode !in 200..299) throw IllegalStateException(
            when {
                result.body.contains("ticket_closed") -> "종료된 문의입니다. 새 문의를 등록해 주세요."
                result.body.contains("ticket_not_found") -> "문의를 찾을 수 없습니다."
                result.statusCode == 401 -> "로그인 인증이 만료되었습니다. 다시 로그인해 주세요."
                else -> "고객센터 서버 오류 (${result.statusCode}): " + result.body.take(180)
            }
        )
        return result.body
    }

    suspend fun create(c: SupabaseConnection, category: String, subject: String, body: String) =
        JSONObject(rpc(c, "support_create_ticket", JSONObject().put("p_category", category).put("p_subject", subject).put("p_body", body)))
    suspend fun unreadCount(c: SupabaseConnection): Int {
        val rows = myTickets(c)
        return (0 until rows.length()).sumOf { rows.optJSONObject(it)?.optInt("unread_count", 0) ?: 0 }
    }
    suspend fun myTickets(c: SupabaseConnection) = JSONArray(rpc(c, "support_list_my_tickets"))
    suspend fun myMessages(c: SupabaseConnection, id: String) =
        JSONArray(rpc(c, "support_get_my_messages", JSONObject().put("p_ticket_id", id)))
    suspend fun send(c: SupabaseConnection, id: String, body: String) {
        rpc(c, "support_send_my_message", JSONObject().put("p_ticket_id", id).put("p_body", body))
        SupportPushDispatcher.notifyLatestMessage(c, id)
    }
}

@Composable
internal fun CustomerSupportScreen(connection: SupabaseConnection, modifier: Modifier = Modifier) {
    val rose = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.primary
    val ink = if (Theme2Design.active) Theme2Design.textPrimary else MaterialTheme.colorScheme.onBackground
    var tickets by remember { mutableStateOf(JSONArray()) }
    var unreadTotal by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<JSONObject?>(null) }
    var messages by remember { mutableStateOf(JSONArray()) }
    var category by remember { mutableStateOf("other") }
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var reply by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("문의 내용을 남겨주시면 운영팀이 확인 후 답변드릴게요.") }
    val scope = rememberCoroutineScope()

    fun loadTickets() {
        scope.launch {
            busy = true
            try {
                tickets = CustomerSupportApi.myTickets(connection)
                unreadTotal = (0 until tickets.length()).sumOf { tickets.optJSONObject(it)?.optInt("unread_count", 0) ?: 0 }
                selected?.let { ticket ->
                    val id = ticket.optString("id")
                    selected = (0 until tickets.length()).mapNotNull { tickets.optJSONObject(it) }.firstOrNull { it.optString("id") == id }
                }
                notice = "문의 내역을 불러왔습니다."
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (e: Exception) { notice = e.message ?: "문의 내역을 불러오지 못했습니다." }
            finally { busy = false }
        }
    }
    fun openTicket(ticket: JSONObject) {
        selected = ticket
        scope.launch {
            busy = true
            try {
                messages = CustomerSupportApi.myMessages(connection, ticket.optString("id"))
                tickets = CustomerSupportApi.myTickets(connection)
                unreadTotal = (0 until tickets.length()).sumOf { tickets.optJSONObject(it)?.optInt("unread_count", 0) ?: 0 }
            }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (e: Exception) { notice = e.message ?: "대화를 불러오지 못했습니다." }
            finally { busy = false }
        }
    }

    LaunchedEffect(connection.accessToken) { loadTickets() }

    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(if(Theme2Design.active) 16.dp else 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            if(Theme2Design.active) {
                if (selected == null) NeonServiceIntro("support", "문의 내용은 담당 관리자만 확인할 수 있어요.")
            } else {
                Theme2Art(R.drawable.theme2_scene_friends, Modifier.fillMaxWidth().height(118.dp))
                LoveScreenHeading("WE LISTEN", "고객센터", "작은 불편도 소중히 듣겠습니다. 문의 내용은 담당 관리자만 확인할 수 있어요.")
            }
            if (unreadTotal > 0) {
                Surface(
                    color = if (Theme2Design.active) NeonAssessmentDesign.surfaceSoft else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(if (Theme2Design.active) 18.dp else 14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) NeonAssessmentDesign.outline else Color.Transparent)
                ) {
                    if(Theme2Design.active) Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                        NeonSymbol("mail", Modifier.size(34.dp))
                        Text("확인하지 않은 관리자 답변 ${unreadTotal}건",color=rose,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
                    } else Text(appText("💌 관리자 답변이 도착했어요 · 확인하지 않은 답변 ${unreadTotal}건"), Modifier.fillMaxWidth().padding(12.dp), color = rose, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Surface(
                color = if (Theme2Design.active) NeonAssessmentDesign.surface else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(if (Theme2Design.active) 18.dp else 14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) NeonAssessmentDesign.outline else Color.Transparent)
            ) {
                Text(notice, Modifier.fillMaxWidth().padding(12.dp), color = ink, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth(), color = rose) }
        if (selected == null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NeonAssessmentDesign.surface),
                    shape = RoundedCornerShape(if (Theme2Design.active) 24.dp else 18.dp),
                    border = androidx.compose.foundation.BorderStroke(if (Theme2Design.active) 1.dp else 0.dp, if (Theme2Design.active) NeonAssessmentDesign.outline else Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (Theme2Design.active) 3.dp else 0.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(if(Theme2Design.active) 16.dp else 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            if (Theme2Design.active) NeonVectorMedallion("book", Modifier.size(44.dp))
                            Text(appText("새 문의 작성"), color = ink, fontWeight = FontWeight.Bold, style=if(Theme2Design.active) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge)
                        }
                        Text(appText("문의 유형"), color = ink.copy(alpha = .7f), style = MaterialTheme.typography.labelMedium)
                        val categories = listOf("other" to "일반", "account" to "계정", "points" to "포인트", "matching" to "매칭", "report" to "신고", "safety" to "안전", "payment" to "결제")
                        if (Theme2Design.active) {
                            // At most three chips per row; all seven existing support categories remain available.
                            listOf(categories.take(3), categories.drop(3).take(2), categories.drop(5)).forEach { group ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    group.forEach { (value, label) ->
                                        FilterChip(selected = category == value, onClick = { category = value },
                                            modifier = Modifier.weight(1f),
                                            label = { Text(label, color = if (category == value) NeonAssessmentDesign.cyan else NeonAssessmentDesign.ink) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = NeonAssessmentDesign.surface, selectedContainerColor = NeonAssessmentDesign.surfaceSoft))
                                    }
                                }
                            }
                        } else {
                            listOf(categories.take(4), categories.drop(4)).forEach { group ->
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    group.forEach { (value, label) ->
                                        FilterChip(selected = category == value, onClick = { category = value }, label = { Text(label) })
                                    }
                                }
                            }
                        }
                        OutlinedTextField(value = subject, onValueChange = { subject = it.take(80) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = if(Theme2Design.active) neonInputColors() else OutlinedTextFieldDefaults.colors(), label = { Text(appText("제목")) }, singleLine = true)
                        OutlinedTextField(value = body, onValueChange = { body = it.take(3000) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = if(Theme2Design.active) neonInputColors() else OutlinedTextFieldDefaults.colors(), label = { Text(appText("문의 내용")) }, minLines = 4)
                        val submitTicket: () -> Unit = {
                            scope.launch {
                                busy = true
                                try {
                                    CustomerSupportApi.create(connection, category, subject.trim(), body.trim())
                                    subject = ""; body = ""
                                    tickets = CustomerSupportApi.myTickets(connection)
                                    unreadTotal = (0 until tickets.length()).sumOf { tickets.optJSONObject(it)?.optInt("unread_count", 0) ?: 0 }
                                    notice = "문의가 접수되었습니다. 답변이 등록되면 이곳에서 확인할 수 있어요."
                                } catch (cancelled: CancellationException) { throw cancelled }
            catch (e: Exception) { notice = e.message ?: "문의를 접수하지 못했습니다." }
                                finally { busy = false }
                            }
                        }
                        val canSubmit = !busy && subject.trim().length >= 2 && body.trim().length >= 5
                        if (Theme2Design.active) NeonAction(if (busy) "접수 중..." else "문의 접수하기", submitTicket, Modifier.fillMaxWidth(), enabled = canSubmit)
                        else Button(onClick=submitTicket,modifier=Modifier.fillMaxWidth(),enabled=canSubmit,shape=RoundedCornerShape(12.dp)) {
                            Text(if (busy) "접수 중..." else "문의 접수하기")
                        }
                    }
                }
            }
            item { Text(appText("내 문의 내역"), color = ink, fontWeight = FontWeight.Bold, style = if(Theme2Design.active) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge) }
            items((0 until tickets.length()).mapNotNull { tickets.optJSONObject(it) }) { ticket ->
                Card(
                    onClick = { openTicket(ticket) },
                    colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active && ticket.optInt("unread_count") > 0) NeonAssessmentDesign.surfaceSoft else NeonAssessmentDesign.surface),
                    shape = RoundedCornerShape(if (Theme2Design.active) 20.dp else 14.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (Theme2Design.active && ticket.optInt("unread_count") > 0) 1.5.dp else if (Theme2Design.active) 0.8.dp else 0.dp,
                        if (Theme2Design.active && ticket.optInt("unread_count") > 0) NeonAssessmentDesign.cyan else NeonAssessmentDesign.outline
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (Theme2Design.active) 2.dp else 0.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(ticket.optString("subject"), color = ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(when(ticket.optString("status")) { "answered" -> "답변 완료"; "closed" -> "종료"; else -> "접수" }, color = rose, style = MaterialTheme.typography.labelMedium)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ticket.optString("last_message_at").replace("T"," ").take(16), color = if (Theme2Design.active) NeonAssessmentDesign.muted else ink.copy(alpha=.55f), style = MaterialTheme.typography.labelMedium)
                            val unreadCount = ticket.optInt("unread_count")
                            if (unreadCount > 0) Text(appText("새 답변 ${unreadCount}개"), color = rose, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            if (tickets.length() == 0) item {
                if(Theme2Design.active) Column(Modifier.fillMaxWidth().padding(vertical=12.dp),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    NeonVectorMedallion("mail", Modifier.size(64.dp))
                    Text(appText("아직 접수한 문의가 없습니다."),color=Theme2Design.textSecondary)
                } else Text(appText("아직 접수한 문의가 없습니다."), color = ink.copy(alpha=.6f))
            }
        } else {
            item {
                if (Theme2Design.active) TextButton(onClick = { selected = null; loadTickets() }, modifier = Modifier.fillMaxWidth()) { Text("‹ 문의 목록", color = rose) }
                else TextButton(onClick = { selected = null; loadTickets() }) { Text(appText("← 문의 목록으로"), color = rose) }
                Text(selected?.optString("subject").orEmpty(), color = ink, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Text(appText("답변은 고객센터에서만 확인되며, 회원 간 쪽지와 별도로 관리됩니다."), color = ink.copy(alpha=.65f), style = MaterialTheme.typography.bodyMedium)
            }
            items((0 until messages.length()).mapNotNull { messages.optJSONObject(it) }) { msg ->
                val isAdmin = msg.optString("sender_role") == "admin"
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active && isAdmin) NeonAssessmentDesign.surfaceSoft else if (isAdmin) NeonAssessmentDesign.surfaceSoft else NeonAssessmentDesign.surface),
                    shape = RoundedCornerShape(if (Theme2Design.active) 20.dp else 14.dp),
                    border = androidx.compose.foundation.BorderStroke(if (Theme2Design.active) 1.dp else 0.dp, if (Theme2Design.active) NeonAssessmentDesign.outline else Color.Transparent)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(if (isAdmin) { if (Theme2Design.active) "고객센터" else "NBTI 종합심리검사 고객센터" } else "나", color = rose, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        Text(msg.optString("body"), color = ink)
                        Text(msg.optString("created_at").replace("T"," ").take(16), color = if (Theme2Design.active) NeonAssessmentDesign.muted else ink.copy(alpha=.5f), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            if (selected?.optString("status") != "closed") {
                item {
                    OutlinedTextField(value = reply, onValueChange = { reply = it.take(3000) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = if(Theme2Design.active) neonInputColors() else OutlinedTextFieldDefaults.colors(), label = { Text(appText("추가 메시지")) }, minLines = 2)
                    val submitReply: () -> Unit = {
                        scope.launch {
                            busy = true
                            try {
                                CustomerSupportApi.send(connection, selected!!.optString("id"), reply.trim())
                                reply = ""
                                messages = CustomerSupportApi.myMessages(connection, selected!!.optString("id"))
                                tickets = CustomerSupportApi.myTickets(connection)
                                unreadTotal = (0 until tickets.length()).sumOf { tickets.optJSONObject(it)?.optInt("unread_count", 0) ?: 0 }
                                notice = "메시지를 보냈습니다."
                            } catch (cancelled: CancellationException) { throw cancelled }
            catch (e: Exception) { notice = e.message ?: "메시지를 보내지 못했습니다." }
                            finally { busy = false }
                        }
                    }
                    val canReply = !busy && reply.trim().isNotEmpty()
                    if (Theme2Design.active) NeonAction("메시지 보내기", submitReply, Modifier.fillMaxWidth(), enabled = canReply)
                    else Button(onClick = submitReply, modifier = Modifier.fillMaxWidth(), enabled = canReply,
                        shape = RoundedCornerShape(12.dp)) { Text(appText("메시지 보내기")) }
                }
            } else item { Text(appText("종료된 문의입니다. 새 문의를 작성해 주세요."), color = ink.copy(alpha=.6f)) }
        }
    }
}
