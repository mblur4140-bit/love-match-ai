package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

internal object NoteSendApi {
    suspend fun send(
        connection: SupabaseConnection,
        recipientId: String,
        body: String,
        noteType: String,
        idempotencyKey: String
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/send_note")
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
            val payload = JSONObject()
                .put("p_recipient_id", recipientId)
                .put("p_body", body)
                .put("p_note_type", noteType)
                .put("p_idempotency_key", idempotencyKey)
            http.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val status = http.responseCode
            val response = (if (status in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val detail = runCatching { JSONObject(response).optString("message") }.getOrNull().orEmpty()
                val reason = detail.ifBlank { "쪽지를 보내지 못했습니다. 서버 설정을 확인해 주세요." }
                throw IllegalStateException(reason)
            }
            val row = JSONArray(response).optJSONObject(0) ?: JSONObject()
            row.optInt("charged_points") to row.optInt("wallet_balance")
        } finally {
            http.disconnect()
        }
    }
}

@Composable
fun NoteComposerDialog(
    connection: SupabaseConnection,
    recipientId: String,
    recipientNickname: String,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var body by remember { mutableStateOf("") }
    var noteType by remember { mutableStateOf("standard") }
    var sending by remember { mutableStateOf(false) }
    var insufficient by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var idempotencyKey by remember { mutableStateOf(UUID.randomUUID().toString()) }

    AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        shape = RoundedCornerShape(28.dp),
        containerColor = Theme2Design.palette.surface,
        tonalElevation = 10.dp,
        title = {
            Column(
                Modifier.fillMaxWidth().padding(top = 3.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Theme2Design.palette.primarySoft,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.palette.outline)
                ) {
                    Text(
                        "A PERSONAL LETTER",
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        color = Theme2Design.palette.primary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    appText("마음을 전하는 편지"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Theme2Design.palette.ink,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    appText("${recipientNickname}님에게 · 천천히, 진심을 담아"),
                    style = MaterialTheme.typography.bodySmall,
                    color = Theme2Design.palette.muted
                )
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 540.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    appText("편지의 종류를 선택해 주세요"),
                    color = Theme2Design.palette.ink,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("standard" to "일반 50P", "heart" to "호감 30P", "special" to "특별 100P").forEach { (type, label) ->
                        FilterChip(
                            selected = noteType == type,
                            onClick = { noteType = type },
                            modifier = Modifier.weight(1f),
                            label = { Text(appText(label), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Theme2Design.palette.surface,
                                labelColor = Theme2Design.palette.muted,
                                selectedContainerColor = Theme2Design.palette.primarySoft,
                                selectedLabelColor = Theme2Design.palette.primary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = noteType == type,
                                borderColor = Theme2Design.palette.outline,
                                selectedBorderColor = Theme2Design.palette.primary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(1000) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 7,
                    label = { Text(appText("전하고 싶은 마음")) },
                    supportingText = { Text(appText("${body.length}/1000자")) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Theme2Design.palette.primary,
                        focusedLabelColor = Theme2Design.palette.primary,
                        cursorColor = Theme2Design.palette.primary
                    )
                )
                Text(appText("새 대화와 답장 모두 쪽지 종류에 따라 포인트가 차감됩니다. 일반 50P · 호감 30P · 특별 100P이며, 포인트가 부족하면 광고를 보고 충전할 수 있어요."), style = MaterialTheme.typography.bodyMedium, color = Theme2Design.palette.muted)
                if (insufficient) {
                    HorizontalDivider(color = Lavender)
                    Text(appText("포인트가 부족해요. 작성한 쪽지는 그대로 보관되니 광고를 보고 충전한 뒤 다시 보내세요."),
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    PointWalletCard(connection)
                }
                if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                enabled = !sending && body.isNotBlank(),
                onClick = {
                    sending = true
                    status = ""
                    scope.launch {
                        try {
                            val result = NoteSendApi.send(
                                connection, recipientId, body.trim(), noteType, idempotencyKey
                            )
                            insufficient = false
                            idempotencyKey = UUID.randomUUID().toString()
                            status = "쪽지를 보냈습니다. 차감 포인트: ${result.first}P · 잔액: ${result.second}P"
                            onDismiss()
                        } catch (error: Exception) {
                            val reason = error.message.orEmpty()
                            if (reason.contains("insufficient_points", ignoreCase = true)) {
                                insufficient = true
                                status = "포인트가 부족합니다."
                            } else {
                                status = when {
                                    reason.contains("below_match_threshold") -> "설정한 최소 궁합 기준을 충족하지 않아 쪽지를 보낼 수 없습니다."
                                    reason.contains("recipient_not_accepting_messages") -> "상대방이 쪽지 수신을 허용하지 않습니다."
                                    reason.contains("profile_not_visible") -> "상대방의 프로필 공개 설정으로 쪽지를 보낼 수 없습니다."
                                    reason.contains("member_blocked") -> "차단 관계에서는 쪽지를 보낼 수 없습니다."
                                    else -> reason
                                }
                            }
                        } finally {
                            sending = false
                        }
                    }
                }
                ,colors = ButtonDefaults.buttonColors(containerColor = Theme2Design.palette.primary)
            ) { Text(if (sending) "전송 중..." else "쪽지 보내기") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !sending) { Text(appText("닫기"), color = Theme2Design.palette.primary) }
        }
    )
}
