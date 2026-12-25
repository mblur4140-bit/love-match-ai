package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

internal data class NoteThreadSummary(
    val id: String,
    val partnerId: String,
    val partnerName: String,
    val preview: String,
    val unread: Int
)

internal data class NoteMessageItem(
    val id: String,
    val senderId: String,
    val body: String,
    val type: String,
    val createdAt: String,
    val readAt: String?
)

internal data class BlockedMemberItem(val id: String, val nickname: String)

internal object NoteInboxApi {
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

    suspend fun unreadCount(session: SupabaseConnection): Int = threads(session).sumOf { it.unread }

    suspend fun threads(session: SupabaseConnection): List<NoteThreadSummary> {
        val rows = JSONArray(rpc(session, "get_my_note_threads", JSONObject()))
        return (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            NoteThreadSummary(
                id = row.optString("thread_id"),
                partnerId = row.optString("partner_id"),
                partnerName = row.optString("partner_nickname").ifBlank { "NBTI 종합심리검사 회원" },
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
private fun Theme2LetterSeal(modifier: Modifier = Modifier, emphasized: Boolean = false) {
    if (Theme2Design.active) {
        Theme2ShowcaseArt("mail",modifier,rose=emphasized)
        return
    }
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * .31f
        val lavender = Color(0xFF9A7DBB)
        val rose = Color(0xFFD9A4BE)
        val gold = Color(0xFFD6B978)
        drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFF1E7F8), Color(0xFFFFF0F5)), c, r*2.2f), r*1.65f, c)
        drawCircle(lavender.copy(alpha=.55f), r*1.25f, c, style=Stroke(1.1.dp.toPx()))
        drawCircle(rose.copy(alpha=.48f), r*.92f, c, style=Stroke(1.dp.toPx()))
        val w=r*.78f
        val h=r*.54f
        val left=c.x-w
        val top=c.y-h*.55f
        drawRoundRect(Color.White.copy(alpha=.94f), Offset(left,top), androidx.compose.ui.geometry.Size(w*2,h*1.55f), androidx.compose.ui.geometry.CornerRadius(r*.12f))
        drawLine(lavender,Offset(left,top),c,1.7.dp.toPx())
        drawLine(rose,Offset(left+w*2,top),c,1.7.dp.toPx())
        drawLine(lavender.copy(alpha=.7f),Offset(left,top+h*1.55f),c,1.2.dp.toPx())
        drawLine(rose.copy(alpha=.7f),Offset(left+w*2,top+h*1.55f),c,1.2.dp.toPx())
        drawCircle(gold, r*.12f, Offset(c.x+r*.98f,c.y-r*.92f))
        if (emphasized) drawCircle(rose, r*.09f, Offset(c.x-r*1.12f,c.y+r*.92f))
    }
}

@Composable
fun NoteInboxCard(connection: SupabaseConnection, standalone: Boolean = false) {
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

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else Color.White),
        border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE7D9EF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(if(Theme2Design.active) 14.dp else 17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!Theme2Design.active || !standalone) Theme2LetterSeal(Modifier.size(48.dp), emphasized = threads.any { it.unread > 0 })
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(appText(if(Theme2Design.active) "쪽지 목록" else "나의 편지함"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Theme2Design.palette.ink)
                    if (!Theme2Design.active) Text(appText("마음이 오간 대화를 한곳에서"), color = Theme2Design.palette.muted, style = MaterialTheme.typography.bodySmall)
                }
                Surface(shape = RoundedCornerShape(50), color = Theme2Design.palette.primarySoft) {
                    Text(appText("${threads.size}개"), modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Theme2Design.palette.primary, style = MaterialTheme.typography.labelLarge)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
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
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)
                ) { Text(if (loading) "확인 중..." else "새로고침") }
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
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)
                ) { Text(if (showBlockedMembers) "차단 목록 닫기" else "차단 회원 관리") }
            }
            Text(message, color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            if (showBlockedMembers) {
                Text(blockedStatus, color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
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
                        }) { Text(appText("차단 해제"), color = MaterialTheme.colorScheme.primary) }
                    }
                }
            }
            if (threads.isEmpty() && loaded && !loading) {
                Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = if(Theme2Design.active) Color(0xFFFFFAFF) else MaterialTheme.colorScheme.surfaceVariant) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Theme2LetterSeal(Modifier.size(76.dp), emphasized = true)
                        Text(appText(if(Theme2Design.active) "아직 받은 쪽지가 없어요" else "아직 도착한 편지가 없어요"), fontWeight = FontWeight.Bold)
                        Text(appText("마음이 통하는 사람에게 먼저 인사를 건네보세요."), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = if (Theme2Design.active && standalone) 600.dp else 420.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(threads, key = { it.id }) { thread ->
                        Card(
                            onClick = { selected = thread },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(if (Theme2Design.active) 19.dp else 14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (Theme2Design.active) {
                                    if (thread.unread > 0) Theme2Design.palette.surfaceSoft else Theme2Design.cardSurface
                                } else if (thread.unread > 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)
                            ),
                            border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(
                                if (thread.unread > 0) 1.3.dp else 0.8.dp,
                                if (thread.unread > 0) Theme2Design.cardOutline else Theme2Design.cardOutline
                            ) else if (thread.unread > 0) CardDefaults.outlinedCardBorder() else null
                        ) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(if (Theme2Design.active) 16.dp else 18.dp),
                                    color = if (Theme2Design.active) Color.Transparent else MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(if (Theme2Design.active) 43.dp else 44.dp)
                                ) {
                                    Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                                        if (Theme2Design.active) {
                                            Theme2LetterSeal(Modifier.fillMaxSize(), emphasized = thread.unread > 0)
                                        } else {
                                            Text(thread.partnerName.take(1), color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                        Text(thread.partnerName, fontWeight = FontWeight.Bold, color = if (Theme2Design.active) Theme2Design.textPrimary else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                        if (thread.unread > 0) Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (Theme2Design.active) Theme2Design.palette.primarySoft else MaterialTheme.colorScheme.primary
                                        ) {
                                            Text(
                                                appText("안 읽음 ${thread.unread}"),
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                color = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.onPrimary,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(thread.preview.ifBlank { "대화를 열어 편지를 확인해 보세요." }, color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(appText("›"), color = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineMedium)
                            }
                        }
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
    var showSafetyMenu by remember { mutableStateOf(false) }
    var showBlockConfirm by remember { mutableStateOf(false) }
    var goldChatTheme by remember { mutableStateOf(false) }
    LaunchedEffect(connection.accessToken) {
        goldChatTheme = runCatching { CloudProfileApi.load(connection).optString("equipped_chat_theme") == "gold_chat" }.getOrDefault(false)
    }
    var idempotencyKey by remember { mutableStateOf(UUID.randomUUID().toString()) }
    val listState = rememberLazyListState()

    suspend fun refresh() {
        NoteInboxApi.markRead(connection, thread.id)
        messages = NoteInboxApi.messages(connection, thread.id)
    }

    LaunchedEffect(thread.id) {
        runCatching { refresh() }
            .onFailure { status = it.message ?: "대화 내용을 불러오지 못했습니다." }
        loading = false
    }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Dialog(
        onDismissRequest = { if (!sending && !safetyBusy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.94f).padding(horizontal = 10.dp, vertical = 8.dp),
            shape = RoundedCornerShape(28.dp),
            color = if (Theme2Design.active) Theme2Design.cardSurface else MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = RoundedCornerShape(17.dp),
                        color = if (Theme2Design.active) Theme2Design.palette.primarySoft else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                            Text(thread.partnerName.take(1), color = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(thread.partnerName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(appText(if (Theme2Design.active) "주고받은 쪽지" else "서로의 마음을 존중하는 대화를 나눠보세요"), style = MaterialTheme.typography.bodySmall, color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onDismiss, enabled = !sending) { Text(appText("닫기")) }
                }
                HorizontalDivider(color = if (Theme2Design.active) Theme2Design.cardOutline else MaterialTheme.colorScheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(appText("대화 안전 관리"), modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Box {
                        TextButton(onClick = { showSafetyMenu = true }, enabled = !safetyBusy) {
                            Text(if (safetyBusy) "처리 중..." else "관리 메뉴  ▾")
                        }
                        DropdownMenu(expanded = showSafetyMenu, onDismissRequest = { showSafetyMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(appText("회원 차단")) },
                                onClick = { showSafetyMenu = false; showBlockConfirm = true }
                            )
                            DropdownMenuItem(
                                text = { Text(appText("회원 신고")) },
                                onClick = { showSafetyMenu = false; showReportDialog = true }
                            )
                            DropdownMenuItem(
                                text = { Text(appText("대화 숨기기")) },
                                onClick = {
                                    showSafetyMenu = false
                                    safetyBusy = true
                                    scope.launch {
                                        try {
                                            NoteInboxApi.hide(connection, thread.id)
                                            onDismiss()
                                        } catch (error: Exception) {
                                            status = error.message ?: "대화를 숨기지 못했습니다."
                                        } finally { safetyBusy = false }
                                    }
                                }
                            )
                        }
                    }
                }
                if (status.isNotBlank()) {
                    Text(status, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp), color = if (Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                }
                if (loading) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        CircularProgressIndicator(color = Theme2Design.palette.primary)
                    }
                } else if (messages.isEmpty()) {
                    Box(Modifier.fillMaxWidth().weight(1f).padding(24.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text(appText("첫 편지를 기다리고 있어요. 따뜻한 한마디로 대화를 이어가 보세요."), color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(messages, key = { it.id }) { note ->
                            val mine = note.senderId.isNotBlank() && note.senderId != thread.partnerId
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(0.86f),
                                    horizontalAlignment = if (mine) androidx.compose.ui.Alignment.End else androidx.compose.ui.Alignment.Start,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(if (mine) "나" else thread.partnerName, style = MaterialTheme.typography.labelSmall, color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant)
                                    Card(
                                        shape = RoundedCornerShape(
                                            topStart = 18.dp, topEnd = 18.dp,
                                            bottomStart = if (mine) 18.dp else 5.dp,
                                            bottomEnd = if (mine) 5.dp else 18.dp
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (goldChatTheme) {
                                                if (mine) Color(0xFFFFE3A3) else Color(0xFFFFF4D8)
                                            } else if (Theme2Design.active) {
                                                if (mine) Theme2Design.palette.primarySoft else Color.White
                                            } else if (mine) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        border = if (goldChatTheme) androidx.compose.foundation.BorderStroke(1.dp,Color(0xFFD5A84E))
                                            else if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp,Theme2Design.cardOutline) else null
                                    ) {
                                        Column(Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(note.body, color = if(goldChatTheme) Color(0xFF4A3820) else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
                                            Text(note.createdAt.replace("T", " ").take(16), color = if(goldChatTheme) Color(0xFF80663D) else if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    Modifier.fillMaxWidth().imePadding().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (insufficient) {
                        Text(appText("답장 내용은 보존되어 있습니다. 포인트를 충전한 뒤 다시 보내세요."), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        OutlinedButton(onClick = { showWallet = !showWallet }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) {
                            Text(if (showWallet) "포인트 충전 접기" else "광고 보고 포인트 충전하기")
                        }
                        if (showWallet) PointWalletCard(connection)
                    }
                    OutlinedTextField(
                        value = reply,
                        onValueChange = { reply = it.take(1000) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 5,
                        label = { Text(appText("마음을 담아 답장하기")) },
                        supportingText = { Text(appText("${reply.length}/1000자")) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Theme2Design.palette.primary, focusedLabelColor = Theme2Design.palette.primary, cursorColor = Theme2Design.palette.primary)
                    )
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(appText("하루 첫 3회 무료 · 이후 1회 10P"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = if (Theme2Design.active) Theme2Design.textPrimary else MaterialTheme.colorScheme.onSurface)
                            Text(appText("답장은 쪽지 종류와 관계없이 동일한 요금이 적용됩니다."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            enabled = !sending && reply.isNotBlank() && !loading,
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
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Theme2Design.palette.primary)
                        ) { Text(if (sending) "전송 중..." else "보내기") }
                    }
                }
            }
        }
    }

    if (showBlockConfirm) {
        AlertDialog(
            onDismissRequest = { if (!safetyBusy) showBlockConfirm = false },
            title = { Text(appText("이 회원을 차단할까요?")) },
            text = { Text(appText("차단하면 서로의 프로필과 쪽지 접근이 제한됩니다. 필요하면 차단 회원 관리에서 해제할 수 있습니다.")) },
            confirmButton = {
                Button(
                    enabled = !safetyBusy,
                    onClick = {
                        safetyBusy = true
                        scope.launch {
                            try {
                                NoteInboxApi.block(connection, thread.partnerId)
                                showBlockConfirm = false
                                onDismiss()
                            } catch (error: Exception) {
                                status = error.message ?: "차단하지 못했습니다."
                            } finally { safetyBusy = false }
                        }
                    }
                ) { Text(appText("차단하기")) }
            },
            dismissButton = { TextButton(onClick = { showBlockConfirm = false }, enabled = !safetyBusy) { Text(appText("취소")) } }
        )
    }
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { if (!safetyBusy) showReportDialog = false },
            title = { Text(appText("회원 신고")) },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("신고 사유를 선택해 주세요. 신고 내용은 운영 검토를 위해 서버에 안전하게 기록됩니다."))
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
                        label = { Text(appText("상세 내용 (선택)")) }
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
            dismissButton = { TextButton(onClick = { showReportDialog = false }, enabled = !safetyBusy) { Text(appText("취소")) } }
        )
    }
}


@Composable
fun NoteInboxScreen(connection: SupabaseConnection, modifier: Modifier = Modifier) {
    if (Theme2Design.active) {
        Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=16.dp,vertical=14.dp),
            verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Theme2ServiceHeader("쪽지함","친구와 주고받은 쪽지를 확인하세요.","mail")
            NoteInboxCard(connection,standalone=true)
        }
        return
    }
    val palette = Theme2Design.palette
    Box(
        modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(palette.background, palette.surfaceSoft, Color(0xFFFFF8FC))
            )
        )
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE8D8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    Modifier.fillMaxWidth().background(
                        Brush.linearGradient(
                            listOf(Color(0xFF59466D), Color(0xFF806181), Color(0xFFB47D9A))
                        )
                    )
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 19.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.14f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    "마음 편지함",
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    color = Color(0xFFFFE7F1),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Text("01  /  편지함", color = Color(0xFFFFE7F1), style = MaterialTheme.typography.labelSmall)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Theme2LetterSeal(Modifier.size(82.dp), emphasized = true)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    appText("마음이 도착하는 곳"),
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    appText("친구와 주고받은 편지와 답장을 확인해 보세요."),
                                    color = Color(0xFFFFEAF2),
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                        Text(
                            "작은 편지로 이어지는 따뜻한 마음",
                            color = Color(0xFFFFDCA9),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 3.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        appText("나의 편지 보관함"),
                        color = palette.ink,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        appText("소중한 대화를 다시 꺼내 읽어보세요."),
                        color = palette.muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = palette.primarySoft) {
                    Text(
                        "나의 공간",
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        color = palette.primary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            NoteInboxCard(connection)
        }
    }
}
