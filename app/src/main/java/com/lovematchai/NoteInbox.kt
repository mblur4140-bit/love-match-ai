package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import java.util.UUID

private data class NoteThreadSummary(
    val id: String,
    val partnerId: String,
    val partnerName: String,
    val preview: String,
    val unread: Int
)

private data class NoteMessageItem(
    val id: String,
    val senderId: String,
    val body: String,
    val type: String,
    val createdAt: String,
    val readAt: String?
)

private data class BlockedMemberItem(val id: String, val nickname: String)

private object NoteInboxApi {
    private suspend fun rpc(session: SupabaseConnection, name: String, payload: JSONObject): String =
        withContext(Dispatchers.IO) {
            val http = (URL(session.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + name)
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("apikey", session.anonKey)
                setRequestProperty("Authorization", "Bearer ${session.accessToken}")
                setRequestProperty("Content-Type", "application/json")
            }
            try {
                http.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val status = http.responseCode
                val response = (if (status in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (status !in 200..299) throw IllegalStateException("쪽지함 요청에 실패했습니다. SQL 마이그레이션을 확인해 주세요.")
                response
            } finally { http.disconnect() }
        }

    suspend fun threads(session: SupabaseConnection): List<NoteThreadSummary> {
        val rows = JSONArray(rpc(session, "get_my_note_threads", JSONObject()))
        return (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            NoteThreadSummary(
                id = row.optString("thread_id"),
                partnerId = row.optString("partner_id"),
                partnerName = row.optString("partner_nickname").ifBlank { "LOVE MATCH 회원" },
                preview = row.optString("last_message_preview"),
                unread = row.optInt("unread_count")
            )
        }
    }

    suspend fun messages(session: SupabaseConnection, threadId: String): List<NoteMessageItem> {
        val rows = JSONArray(rpc(session, "get_note_messages", JSONObject().put("p_thread_id", threadId)))
        return (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            NoteMessageItem(
                id = row.optString("note_id"),
                senderId = row.optString("sender_id"),
                body = row.optString("body"),
                type = row.optString("note_type"),
                createdAt = row.optString("created_at"),
                readAt = if (row.isNull("read_at")) null else row.optString("read_at")
            )
        }
    }

    suspend fun markRead(session: SupabaseConnection, threadId: String) {
        rpc(session, "mark_notes_read", JSONObject().put("p_thread_id", threadId))
    }

    suspend fun block(session: SupabaseConnection, memberId: String) {
        rpc(session, "block_member", JSONObject().put("p_member_id", memberId))
    }

    suspend fun report(session: SupabaseConnection, memberId: String, threadId: String, reason: String, details: String) {
        rpc(session, "report_member", JSONObject()
            .put("p_member_id", memberId)
            .put("p_thread_id", threadId)
            .put("p_reason", reason)
            .put("p_details", details))
    }

    suspend fun hide(session: SupabaseConnection, threadId: String) {
        rpc(session, "hide_note_thread", JSONObject().put("p_thread_id", threadId))
    }

    suspend fun blockedMembers(session: SupabaseConnection): List<BlockedMemberItem> {
        val rows = JSONArray(rpc(session, "get_my_blocked_members", JSONObject()))
        return (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            BlockedMemberItem(row.optString("member_id"), row.optString("nickname"))
        }
    }

    suspend fun unblock(session: SupabaseConnection, memberId: String) {
        rpc(session, "unblock_member", JSONObject().put("p_member_id", memberId))
    }
}

@Composable
fun NoteInboxCard(connection: SupabaseConnection) {
    val scope = rememberCoroutineScope()
    var threads by remember { mutableStateOf<List<NoteThreadSummary>>(emptyList()) }
    var selected by remember { mutableStateOf<NoteThreadSummary?>(null) }
    var loading by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("상대방과 주고받은 편지를 이곳에서 확인할 수 있습니다.") }
    var blockedMembers by remember { mutableStateOf<List<BlockedMemberItem>>(emptyList()) }
    var showBlockedMembers by remember { mutableStateOf(false) }
    var blockedStatus by remember { mutableStateOf("") }

    // Load the inbox as soon as the signed-in member opens the home screen.
    // The explicit refresh button remains available for subsequent updates.
    LaunchedEffect(connection.baseUrl, connection.accessToken) {
        if (connection.accessToken.isNotBlank()) {
            loading = true
            try {
                threads = NoteInboxApi.threads(connection)
                loaded = true
                message = if (threads.isEmpty()) "아직 주고받은 쪽지가 없습니다." else "${threads.size}개의 대화가 있습니다."
            } catch (error: Exception) {
                message = error.message ?: "쪽지함을 불러오지 못했습니다."
            } finally {
                loading = false
            }
        }
    }

    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("💌 나의 쪽지함", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("실시간 채팅이 아니라, 편지를 차곡차곡 주고받는 대화 기록입니다.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(
                enabled = !loading,
                onClick = {
                    loading = true
                    scope.launch {
                        try {
                            threads = NoteInboxApi.threads(connection)
                            loaded = true
                            message = if (threads.isEmpty()) "아직 주고받은 쪽지가 없습니다." else "${threads.size}개의 대화가 있습니다."
                        } catch (error: Exception) {
                            message = error.message ?: "쪽지함을 불러오지 못했습니다."
                        } finally { loading = false }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (loading) "쪽지함 확인 중..." else if (loaded) "쪽지함 새로고침" else "쪽지함 열기") }
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(
                onClick = {
                    showBlockedMembers = !showBlockedMembers
                    if (showBlockedMembers) scope.launch {
                        try {
                            blockedMembers = NoteInboxApi.blockedMembers(connection)
                            blockedStatus = if (blockedMembers.isEmpty()) "차단한 회원이 없습니다." else "차단 회원 ${blockedMembers.size}명"
                        } catch (error: Exception) {
                            blockedStatus = error.message ?: "차단 목록을 불러오지 못했습니다."
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (showBlockedMembers) "차단 목록 닫기" else "차단 회원 관리") }
            if (showBlockedMembers) {
                Text(blockedStatus, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                blockedMembers.forEach { blocked ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(blocked.nickname, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        TextButton(onClick = {
                            scope.launch {
                                try {
                                    NoteInboxApi.unblock(connection, blocked.id)
                                    blockedMembers = NoteInboxApi.blockedMembers(connection)
                                    blockedStatus = "차단을 해제했습니다."
                                } catch (error: Exception) {
                                    blockedStatus = error.message ?: "차단을 해제하지 못했습니다."
                                }
                            }
                        }) { Text("차단 해제", color = MaterialTheme.colorScheme.primary) }
                    }
                }
            }
            threads.forEach { thread ->
                HorizontalDivider(color = Lavender)
                TextButton(onClick = { selected = thread }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row {
                            Text(thread.partnerName, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                            if (thread.unread > 0) Text("${thread.unread}개 안 읽음", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Text(thread.preview, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                }
            }
        }
    }
    selected?.let { thread ->
        NoteThreadDialog(connection, thread, onDismiss = {
            selected = null
            scope.launch { runCatching { threads = NoteInboxApi.threads(connection) } }
        })
    }
}

@Composable
private fun NoteThreadDialog(
    connection: SupabaseConnection,
    thread: NoteThreadSummary,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var messages by remember(thread.id) { mutableStateOf<List<NoteMessageItem>>(emptyList()) }
    var reply by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var sending by remember { mutableStateOf(false) }
    var insufficient by remember { mutableStateOf(false) }
    var showWallet by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("harassment") }
    var reportDetails by remember { mutableStateOf("") }
    var safetyBusy by remember { mutableStateOf(false) }
    var idempotencyKey by remember { mutableStateOf(UUID.randomUUID().toString()) }

    suspend fun refresh() {
        NoteInboxApi.markRead(connection, thread.id)
        messages = NoteInboxApi.messages(connection, thread.id)
    }

    LaunchedEffect(thread.id) {
        runCatching { refresh() }
            .onFailure { status = it.message ?: "대화 내용을 불러오지 못했습니다." }
        loading = false
    }

    AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        title = { Text("💌 ${thread.partnerName}님과의 편지") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (loading) CircularProgressIndicator()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        enabled = !safetyBusy,
                        onClick = {
                            safetyBusy = true
                            scope.launch {
                                try {
                                    NoteInboxApi.block(connection, thread.partnerId)
                                    status = "회원을 차단했습니다. 서로의 프로필과 쪽지 접근이 제한됩니다."
                                    onDismiss()
                                } catch (error: Exception) {
                                    status = error.message ?: "차단하지 못했습니다."
                                } finally { safetyBusy = false }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("차단") }
                    OutlinedButton(
                        enabled = !safetyBusy,
                        onClick = { showReportDialog = true },
                        modifier = Modifier.weight(1f)
                    ) { Text("신고") }
                }
                OutlinedButton(
                    enabled = !safetyBusy,
                    onClick = {
                        safetyBusy = true
                        scope.launch {
                            try {
                                NoteInboxApi.hide(connection, thread.id)
                                onDismiss()
                            } catch (error: Exception) {
                                status = error.message ?: "대화를 숨기지 못했습니다."
                            } finally { safetyBusy = false }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("이 대화를 쪽지함에서 숨기기") }
                messages.forEach { note ->
                    val mine = note.senderId.isNotBlank() && note.senderId != thread.partnerId
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = if (mine) Lavender else MaterialTheme.colorScheme.surfaceVariant),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (mine) "나" else thread.partnerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            Text(note.body, color = MaterialTheme.colorScheme.onSurface)
                            Text(note.createdAt.replace("T", " ").take(16), color = Ink.copy(alpha = .55f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                OutlinedTextField(
                    value = reply,
                    onValueChange = { reply = it.take(1000) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 6,
                    label = { Text("답장 작성") },
                    supportingText = { Text("${reply.length}/1000자") }
                )
                Text(
                    "답장 요금 · 하루 첫 3회 무료 · 이후 1회당 10P",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (insufficient) {
                    Text(
                        "답장 내용은 보존되어 있습니다. 포인트를 충전한 뒤 다시 보내세요.",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { showWallet = !showWallet },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (showWallet) "포인트 충전 접기" else "광고 보고 포인트 충전하기") }
                    if (showWallet) PointWalletCard(connection)
                }
                if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                enabled = !sending && reply.isNotBlank(),
                onClick = {
                    sending = true
                    status = ""
                    scope.launch {
                        try {
                            NoteSendApi.send(connection, thread.partnerId, reply.trim(), "standard", idempotencyKey)
                            reply = ""
                            idempotencyKey = UUID.randomUUID().toString()
                            insufficient = false
                            showWallet = false
                            refresh()
                            status = "답장을 보냈습니다."
                        } catch (error: Exception) {
                            val reason = error.message.orEmpty()
                            if (reason.contains("insufficient_points", ignoreCase = true)) {
                                insufficient = true
                                status = "포인트가 부족합니다."
                            } else status = reason
                        } finally { sending = false }
                    }
                }
            ) { Text(if (sending) "전송 중..." else "답장 보내기") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !sending) { Text("닫기") } }
    )
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { if (!safetyBusy) showReportDialog = false },
            title = { Text("회원 신고") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("신고 사유를 선택해 주세요. 신고 내용은 운영 검토를 위해 서버에 안전하게 기록됩니다.")
                    listOf(
                        "harassment" to "괴롭힘·불쾌한 연락",
                        "spam" to "광고·스팸",
                        "fake_profile" to "허위 프로필",
                        "inappropriate_content" to "부적절한 콘텐츠",
                        "other" to "기타"
                    ).forEach { (value, label) ->
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            RadioButton(selected = reportReason == value, onClick = { reportReason = value })
                            Text(label)
                        }
                    }
                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it.take(1000) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        label = { Text("상세 내용 (선택)") }
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !safetyBusy,
                    onClick = {
                        safetyBusy = true
                        scope.launch {
                            try {
                                NoteInboxApi.report(connection, thread.partnerId, thread.id, reportReason, reportDetails)
                                showReportDialog = false
                                status = "신고가 접수되었습니다. 검토하겠습니다."
                            } catch (error: Exception) {
                                status = error.message ?: "신고를 접수하지 못했습니다."
                            } finally { safetyBusy = false }
                        }
                    }
                ) { Text(if (safetyBusy) "접수 중..." else "신고 접수") }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }, enabled = !safetyBusy) { Text("취소") }
            }
        )
    }
}
