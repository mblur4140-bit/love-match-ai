package com.lovematchai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class NetworkConnection(
    val id: String, val peerId: String, val nickname: String,
    val requesterType: String, val recipientType: String,
    val status: String, val iAmRequester: Boolean
)
private data class NetworkShare(
    val id: String, val nickname: String, val context: String,
    val summary: JSONObject, val status: String, val iAmOwner: Boolean
)
private data class NetworkGrowthEntry(
    val id: String, val title: String, val body: String,
    val context: String, val status: String, val iAmOwner: Boolean
)
private data class NetworkSnapshot(
    val id: String, val score: Int, val coverage: Int,
    val dimensions: JSONArray, val createdAt: String
)

private object RelationshipNetworkApi {
    private suspend fun rpc(c: SupabaseConnection, name: String, body: JSONObject = JSONObject()): String =
        withContext(Dispatchers.IO) {
            val http = (URL(c.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + name).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("apikey", c.anonKey)
                setRequestProperty("Authorization", "Bearer ${c.accessToken}")
                setRequestProperty("Content-Type", "application/json")
            }
            try {
                http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val response = (if (code in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("관계망 서버 오류 ($code): " + response.take(180))
                response
            } finally { http.disconnect() }
        }

    private fun scalar(raw: String): String =
        runCatching { org.json.JSONTokener(raw).nextValue()?.toString().orEmpty() }.getOrDefault(raw.trim().trim('"'))

    suspend fun inviteCode(c: SupabaseConnection): String = scalar(rpc(c, "get_my_relationship_invite_code"))
    suspend fun request(c: SupabaseConnection, code: String, type: String) {
        rpc(c, "create_relationship_request", JSONObject().put("p_invite_code", code).put("p_relationship_type", type))
    }
    suspend fun respondConnection(c: SupabaseConnection, id: String, accept: Boolean, type: String = "friend") {
        rpc(c, "respond_relationship_request", JSONObject().put("p_connection_id", id)
            .put("p_accept", accept).put("p_relationship_type", type))
    }
    suspend fun connections(c: SupabaseConnection): List<NetworkConnection> {
        val rows = JSONArray(rpc(c, "list_my_relationship_connections"))
        return (0 until rows.length()).mapNotNull { i ->
            rows.optJSONObject(i)?.let { o ->
                NetworkConnection(o.optString("connection_id"), o.optString("peer_id"), o.optString("peer_nickname"),
                    o.optString("requester_relationship_type"), o.optString("recipient_relationship_type"),
                    o.optString("status"), o.optBoolean("i_am_requester"))
            }
        }
    }
    suspend fun shareResult(c: SupabaseConnection, connectionId: String, report: LoveDnaReport) {
        val dimensions = JSONArray()
        report.dimensions.forEach { d ->
            dimensions.put(JSONObject().put("dimension", d.dimension.title)
                .put("tendency", d.tendency).put("percent", d.rightPercent).put("insight", d.insight.take(350)))
        }
        val summary = JSONObject().put("report_title", "CORE DNA")
            .put("completion_percent", report.completionPercent)
            .put("dimensions", dimensions)
            .put("notice", "사용자가 직접 공유한 검사 요약입니다. 진단이나 고정된 성격 판정이 아닙니다.")
        rpc(c, "create_relationship_result_share", JSONObject().put("p_connection_id", connectionId)
            .put("p_assessment_context", "core").put("p_result_summary", summary))
    }
    suspend fun shareNbtiResult(c: SupabaseConnection, connectionId: String, context: String, type: String, level: Int, answers: List<SharedNbtiAnswer>) {
        require(type.matches(Regex("[EI][SN][TF][JP]"))) { "유효한 NBTI 결과가 아니에요." }
        require(context in listOf("romantic", "friend", "family", "coworker")) { "관계 유형을 확인해 주세요." }
        require(answers.isNotEmpty() && answers.size <= 20 && answers.all { it.value in 1..5 }) { "완료한 실제 답안이 필요해요." }
        val answerData = JSONArray().apply {
            answers.forEach { a ->
                put(JSONObject().put("question_id", a.id).put("axis", a.axis)
                    .put("prompt", a.prompt.take(300)).put("left_label", a.leftLabel.take(100))
                    .put("right_label", a.rightLabel.take(100)).put("value", a.value))
            }
        }
        val summary = JSONObject()
            .put("result_kind", "relationship_nbti_answers")
            .put("report_title", "관계별 NBTI 실제 답안")
            .put("nbti_type", type)
            .put("level", level.coerceIn(1, 3))
            .put("answers", answerData)
            .put("answer_count", answers.size)
            .put("notice", "본인이 직접 응시하고 답안 공유에 동의한 문항과 선택 응답입니다. 진단이나 고정된 성격 판정이 아닙니다.")
        rpc(c, "create_relationship_result_share", JSONObject()
            .put("p_connection_id", connectionId)
            .put("p_assessment_context", context)
            .put("p_result_summary", summary))
    }

    suspend fun shares(c: SupabaseConnection): List<NetworkShare> {
        val rows = JSONArray(rpc(c, "list_my_relationship_result_shares"))
        return (0 until rows.length()).mapNotNull { i -> rows.optJSONObject(i)?.let { o ->
            NetworkShare(o.optString("share_id"), o.optString("peer_nickname"), o.optString("assessment_context"),
                o.optJSONObject("result_summary") ?: JSONObject(), o.optString("status"), o.optBoolean("i_am_owner"))
        } }
    }
    suspend fun respondShare(c: SupabaseConnection, id: String, accept: Boolean) {
        rpc(c, "respond_relationship_result_share", JSONObject().put("p_share_id", id).put("p_accept", accept))
    }
    suspend fun addGrowth(c: SupabaseConnection, connectionId: String?, context: String, title: String, body: String, share: Boolean) {
        rpc(c, "create_relationship_growth_entry", JSONObject()
            .put("p_connection_id", connectionId ?: JSONObject.NULL)
            .put("p_relationship_context", context).put("p_title", title).put("p_body", body)
            .put("p_share", share))
    }
    suspend fun growth(c: SupabaseConnection): List<NetworkGrowthEntry> {
        val rows = JSONArray(rpc(c, "list_my_relationship_growth_entries"))
        return (0 until rows.length()).mapNotNull { i -> rows.optJSONObject(i)?.let { o ->
            NetworkGrowthEntry(o.optString("entry_id"), o.optString("title"), o.optString("body"),
                o.optString("relationship_context"), o.optString("share_status"), o.optBoolean("i_am_owner"))
        } }
    }
    suspend fun respondGrowth(c: SupabaseConnection, id: String, accept: Boolean) {
        rpc(c, "respond_relationship_growth_share", JSONObject().put("p_entry_id", id).put("p_accept", accept))
    }
    suspend fun revokeConnection(c: SupabaseConnection, id: String) {
        rpc(c, "revoke_my_relationship_connection", JSONObject().put("p_connection_id", id))
    }
    suspend fun revokeResultShare(c: SupabaseConnection, id: String) {
        rpc(c, "revoke_my_relationship_result_share", JSONObject().put("p_share_id", id))
    }
    suspend fun revokeGrowthShare(c: SupabaseConnection, id: String) {
        rpc(c, "revoke_my_relationship_growth_share", JSONObject().put("p_entry_id", id))
    }
    suspend fun saveSnapshot(c: SupabaseConnection, connectionId: String, context: String, report: RelationshipCompatibilityReport) {
        val dimensions = JSONArray()
        report.dimensions.forEach { d ->
            dimensions.put(JSONObject().put("dimension", d.title).put("alignment", d.alignmentPercent)
                .put("observed", d.observedFacetCount).put("total", d.totalFacetCount)
                .put("explanation", d.explanation).put("conversation_prompt", d.conversationPrompt))
        }
        rpc(c, "save_relationship_assessment_snapshot", JSONObject()
            .put("p_connection_id", connectionId).put("p_relationship_context", context)
            .put("p_alignment_index", report.alignmentIndex)
            .put("p_observed_coverage_percent", report.observedCoveragePercent)
            .put("p_dimension_summary", dimensions))
    }
    suspend fun snapshots(c: SupabaseConnection, connectionId: String, context: String): List<NetworkSnapshot> {
        val rows = JSONArray(rpc(c, "list_my_relationship_assessment_snapshots",
            JSONObject().put("p_connection_id", connectionId).put("p_relationship_context", context)))
        return (0 until rows.length()).mapNotNull { i -> rows.optJSONObject(i)?.let { o ->
            NetworkSnapshot(o.optString("snapshot_id"), o.optInt("alignment_index"),
                o.optInt("observed_coverage_percent"), o.optJSONArray("dimension_summary") ?: JSONArray(),
                o.optString("created_at"))
        } }
    }
}

private fun buildJointNbtiReport(
    context: RelationshipContext,
    firstAnswers: List<SharedNbtiAnswer>,
    secondAnswers: JSONArray,
    level: Int
): ProfessionalRelationshipReport {
    val insight = PairAnswerAnalysisEngine.analyze(context, firstAnswers, secondAnswers)
    return ProfessionalRelationshipReport(
        context = context,
        headline = "두 사람의 ${context.label} 실제 답안 공동 분석",
        overview = insight.summary,
        confidence = "양쪽 직접 응답 · 실제 문항 및 선택 답변 비교 · 분석 깊이 LEVEL $level (응답 정보 기준)",
        sections = insight.sections,
        sharedStrengths = insight.sharedStrengths,
        adjustmentPoints = insight.adjustmentPoints,
        conversationPlan = insight.conversationPlan,
        weeklyPractice = insight.weeklyPractice,
        limitations = "이 리포트는 두 사람이 직접 선택하고 공유에 동의한 답안만 분석합니다. 질문 상황과 선택은 자기보고 자료이며 실제 행동이나 숨은 의도, 관계의 성공 여부를 확정하지 않습니다. 서로 다른 문항의 응답은 같은 상황에 대한 직접 대답처럼 단정하지 않고 성향 축별 경향으로 비교합니다.",
        unlockScope = "pair_${context.name.lowercase()}_level_$level",
        isPairReport = true
    )
}

private fun relationshipLabel(type: String): String = appText(when (type) {
    "romantic" -> "연인"
    "friend" -> "친구"
    "family" -> "가족"
    "coworker" -> "직장 동료"
    "self" -> "나 자신"
    else -> "관계"
})

@Composable
internal fun RelationshipNetworkPanel(
    connection: SupabaseConnection,
    selfReport: LoveDnaReport?,
    compatibilityReport: RelationshipCompatibilityReport? = null,
    relationshipContext: RelationshipContext = RelationshipContext.ROMANTIC,
    relationshipNbtiType: String? = null,
    relationshipNbtiLevel: Int = 1,
    relationshipNbtiAnswers: List<SharedNbtiAnswer> = emptyList()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inviteCode by remember { mutableStateOf("") }
    var inputCode by remember { mutableStateOf("") }
    var requestType by remember { mutableStateOf("friend") }
    var connections by remember { mutableStateOf<List<NetworkConnection>>(emptyList()) }
    var shares by remember { mutableStateOf<List<NetworkShare>>(emptyList()) }
    var growthEntries by remember { mutableStateOf<List<NetworkGrowthEntry>>(emptyList()) }
    var snapshots by remember { mutableStateOf<List<NetworkSnapshot>>(emptyList()) }
    var selectedConnection by remember { mutableStateOf("") }
    var growthContext by remember { mutableStateOf("friend") }
    var growthTitle by remember { mutableStateOf("") }
    var growthBody by remember { mutableStateOf("") }
    var growthInsight by remember { mutableStateOf("") }
    var growthAction by remember { mutableStateOf("") }
    var shareGrowth by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("소중한 사람과 연결하고, 서로 허락한 내용만 함께 살펴보세요.") }

    suspend fun refresh() {
        inviteCode = RelationshipNetworkApi.inviteCode(connection)
        connections = RelationshipNetworkApi.connections(connection)
        shares = RelationshipNetworkApi.shares(connection)
        growthEntries = RelationshipNetworkApi.growth(connection)
        if (selectedConnection !in connections.filter { it.status == "accepted" }.map { it.id }) {
            selectedConnection = ""
        }
    }
    val snapshotContext = when (relationshipContext) {
        RelationshipContext.ROMANTIC -> "romantic"
        RelationshipContext.FRIENDSHIP -> "friend"
        RelationshipContext.FAMILY -> "family"
        RelationshipContext.WORKPLACE -> "coworker"
    }
    LaunchedEffect(selectedConnection, snapshotContext) {
        snapshots = if (selectedConnection.isBlank()) emptyList() else
            runCatching { RelationshipNetworkApi.snapshots(connection, selectedConnection, snapshotContext) }.getOrDefault(emptyList())
    }
    LaunchedEffect(connection.accessToken) {
        busy = true
        try { refresh() } catch (e: Exception) { message = e.message ?: "관계망을 불러오지 못했어요." }
        finally { busy = false }
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LoveScreenHeading(
            eyebrow = appText("RELATIONSHIPS"),
            title = appText("나의 관계망"),
            description = appText("서로 동의한 연결과 관계의 성장 기록을 안전하게 관리해요.")
        )
        Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = LoveUi.Lavender)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(appText("친구·가족·직장 동료와 연결하고, 서로 동의한 검사 결과와 성장 기록을 안전하게 나눠요."),
                    fontSize = 11.sp, lineHeight = 17.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(appText("내 초대 코드"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.width(9.dp))
                    Text(appText(inviteCode.ifBlank { "불러오는 중" }), fontWeight = FontWeight.ExtraBold, fontSize = 17.sp,
                        color = LoveUi.LavenderAccent)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = {
                        if (inviteCode.isNotBlank()) {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("LOVE MATCH AI 초대 코드", inviteCode))
                            message = "초대 코드를 복사했어요."
                        }
                    }, enabled = inviteCode.isNotBlank()) { Text(appText("복사")) }
                }
                OutlinedTextField(value = inputCode, onValueChange = { inputCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(10) },
                    modifier = Modifier.fillMaxWidth(), label = { Text(appText("상대방 초대 코드")) }, singleLine = true)
                Text(appText("어떤 관계인가요?"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("friend" to "친구", "family" to "가족", "coworker" to "직장 동료", "romantic" to "연인").forEach { (key,label) ->
                        FilterChip(selected = requestType == key, onClick = { requestType = key }, label = { Text(appText(label), fontSize = 10.sp) })
                    }
                }
                Button(onClick = {
                    scope.launch {
                        busy = true
                        try {
                            RelationshipNetworkApi.request(connection, inputCode, requestType)
                            inputCode = ""
                            refresh()
                            message = "연결 요청을 보냈어요. 상대방이 수락하면 관계망에 연결됩니다."
                        } catch (e: Exception) { message = e.message ?: "연결 요청을 보내지 못했어요." }
                        finally { busy = false }
                    }
                }, modifier = Modifier.fillMaxWidth(), enabled = !busy && inputCode.length >= 8) { Text(appText("관계 연결 요청 보내기")) }
            }

        Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(appText("연결된 사람"), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { scope.launch { runCatching { refresh() }.onFailure { message = it.message ?: "새로고침 실패" } } }) { Text(appText("새로고침")) }
                }
                if (connections.isEmpty()) Text(appText("아직 연결된 사람이 없어요. 믿을 수 있는 사람과 초대 코드를 나누어 첫 연결을 시작해 보세요."), fontSize = 11.sp)
                connections.forEach { item ->
                    val incoming = item.status == "pending" && !item.iAmRequester
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(appText(item.nickname.ifBlank { "회원" }), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(if (item.status == "accepted") relationshipLabel(if (item.iAmRequester) item.requesterType else item.recipientType)
                                else if (incoming) appText("연결 요청을 보냈어요") else appText("상대방의 수락을 기다리고 있어요"),
                                fontSize = 10.sp, color = LoveUi.Muted)
                        }
                        if (incoming) {
                            TextButton(onClick = {
                                scope.launch {
                                    busy = true
                                    try { RelationshipNetworkApi.respondConnection(connection, item.id, true, item.requesterType); refresh(); message = "관계 연결이 완료됐어요." }
                                    catch (e: Exception) { message = e.message ?: "요청을 수락하지 못했어요." }
                                    finally { busy = false }
                                }
                            }, enabled = !busy) { Text(appText("수락")) }
                            TextButton(onClick = {
                                scope.launch {
                                    busy = true
                                    try { RelationshipNetworkApi.respondConnection(connection, item.id, false); refresh(); message = "요청을 거절했어요." }
                                    catch (e: Exception) { message = e.message ?: "요청을 처리하지 못했어요." }
                                    finally { busy = false }
                                }
                            }, enabled = !busy) { Text(appText("거절")) }
                        } else if (item.status == "accepted") {
                            TextButton(onClick = {
                                scope.launch {
                                    busy = true
                                    try { RelationshipNetworkApi.revokeConnection(connection, item.id); refresh(); message = "관계 연결을 해제했어요." }
                                    catch (e: Exception) { message = e.message ?: "연결을 해제하지 못했어요." }
                                    finally { busy = false }
                                }
                            }, enabled = !busy) { Text(appText("연결 해제"), fontSize = 10.sp) }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }

        if (compatibilityReport != null) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Box(Modifier.size(34.dp).background(LoveUi.Lavender, MaterialTheme.shapes.extraSmall), contentAlignment = Alignment.Center) {
                            Text("↗", color = LoveUi.LavenderAccent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(appText("RELATIONSHIP JOURNAL"), color = LoveUi.LavenderAccent, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                            Text(appText("관계 변화 추적"), color = LoveUi.Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                    }
                    Text(appText("분석 결과를 실제 관계 상대와 연결해 비공개로 기록할 수 있어요. 저장할 상대를 직접 선택해 주세요."), color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 18.sp)
                    connections.filter { it.status == "accepted" }.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedConnection == item.id, onClick = { selectedConnection = item.id })
                            Text(item.nickname + " · " + relationshipLabel(if (item.iAmRequester) item.requesterType else item.recipientType), fontSize = 11.sp)
                        }
                    }
                    if (connections.none { it.status == "accepted" }) Text(appText("먼저 상대방과 관계 연결을 완료해 주세요."), fontSize = 11.sp)
                    Surface(color = LoveUi.RoseSoft, shape = MaterialTheme.shapes.small) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(appText("${relationshipContext.label} 관계 응답 유사도"), color = LoveUi.RoseDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${compatibilityReport.alignmentIndex}", color = LoveUi.RoseDark, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                                Text(appText("점 · 다음 검사와 변화 흐름 비교"), color = LoveUi.MutedStrong, fontSize = 10.sp)
                            }
                            Text(appText("응답 범위 ${compatibilityReport.observedCoveragePercent}% · ${compatibilityReport.confidenceLabel}"),
                                fontSize = 10.sp, color = LoveUi.MutedStrong)
                        }
                    }
                    Text(appText(compatibilityReport.summary), color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 18.sp)
                    compatibilityReport.strongestAlignment.firstOrNull()?.let { fit ->
                        Text(appText("자연스러운 공감대"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(appText("${fit.title} · ${fit.alignmentPercent}점"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(appText(fit.explanation), fontSize = 10.sp, lineHeight = 15.sp)
                    }
                    compatibilityReport.areasToDiscuss.firstOrNull()?.let { fit ->
                        Text(appText("함께 이야기해 볼 주제"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(appText(fit.title) + " · " + appText(fit.conversationPrompt), fontSize = 10.sp, lineHeight = 15.sp)
                        TextButton(onClick = {
                            growthContext = snapshotContext
                            growthTitle = "${relationshipContext.label} · ${fit.title} 대화"
                            growthAction = fit.conversationPrompt
                            message = "대화 질문을 성장 기록에 담았어요. 서로 편안한 때에 나눠보세요."
                        }) { Text(appText("이 질문으로 성장 기록 시작"), fontSize = 10.sp) }
                    }
                    Button(onClick = {
                        scope.launch {
                            busy = true
                            try {
                                RelationshipNetworkApi.saveSnapshot(connection, selectedConnection, snapshotContext, compatibilityReport)
                                snapshots = RelationshipNetworkApi.snapshots(connection, selectedConnection, snapshotContext)
                                message = "이번 관계 분석을 비공개 기록으로 저장했어요."
                            } catch (e: Exception) { message = e.message ?: "관계 분석 기록을 저장하지 못했어요." }
                            finally { busy = false }
                        }
                    }, enabled = !busy && selectedConnection.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(appText("이번 분석을 비공개로 기록하기")) }
                    if (snapshots.isEmpty()) Text(appText("첫 기록이에요. 다음 검사 결과가 쌓이면 변화 흐름을 비교해 드릴게요."), fontSize = 11.sp)
                    else {
                        snapshots.take(6).forEachIndexed { index, snap ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(if (index == 0) "최근 기록" else "이전 기록 ${index}", fontSize = 10.sp, color = LoveUi.Muted)
                                    Text(snap.createdAt.take(10) + " · ${snap.coverage}% 응답 범위", fontSize = 10.sp)
                                }
                                Text(appText("${snap.score}점"), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        if (snapshots.size >= 2) {
                            val change = snapshots[0].score - snapshots[1].score
                            val changeText = when { change > 0 -> "이전 기록보다 ${change}점 높아졌어요."; change < 0 -> "이전 기록보다 ${-change}점 낮아졌어요."; else -> "이전 기록과 같은 점수예요." }
                            Text(changeText, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                color = LoveUi.LavenderInk)
                            val previousByName = (0 until snapshots[1].dimensions.length()).mapNotNull { i ->
                                snapshots[1].dimensions.optJSONObject(i)?.let { it.optString("dimension") to it.optInt("alignment") }
                            }.toMap()
                            val dimensionChanges = (0 until snapshots[0].dimensions.length()).mapNotNull { i ->
                                snapshots[0].dimensions.optJSONObject(i)?.let { current ->
                                    val name = current.optString("dimension")
                                    val previous = previousByName[name] ?: return@let null
                                    Triple(name, current.optInt("alignment") - previous, current.optInt("alignment"))
                                }
                            }.sortedByDescending { kotlin.math.abs(it.second) }.take(3)
                            if (dimensionChanges.isNotEmpty()) {
                                Text(appText("변화가 큰 분석 영역"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                dimensionChanges.forEach { (name, delta, current) ->
                                    val direction = when { delta > 0 -> "유사도 상승"; delta < 0 -> "유사도 하락"; else -> "변화 없음" }
                                    Text(appText("$name · ${if (delta > 0) "+" else ""}${delta} points · $direction · current ${current}"), fontSize = 10.sp)
                                }
                            }
                            val latestFocus = snapshots[0].dimensions.optJSONObject(
                                (0 until snapshots[0].dimensions.length()).minByOrNull { snapshots[0].dimensions.optJSONObject(it)?.optInt("alignment") ?: 100 } ?: -1)
                            if (latestFocus != null) {
                                Text(appText("이번 기록에서 이어갈 대화"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(appText(latestFocus.optString("explanation")),  fontSize = 10.sp, lineHeight = 15.sp)
                                Text(appText("함께 나눠볼 질문: ") + latestFocus.optString("conversation_prompt"), fontSize = 10.sp, lineHeight = 15.sp)
                            }
                            Text(appText("점수 변화는 응답 경향의 차이일 뿐, 관계의 좋고 나쁨이나 성공 가능성을 뜻하지 않아요."),
                                fontSize = 10.sp, lineHeight = 15.sp, color = LoveUi.Muted)
                        }
                    }
                }
            }
        }

        if (selfReport != null) {
            Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = LoveUi.RoseSoft)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("검사 결과 함께 보기"), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(appText("내 CORE DNA 요약을 선택한 상대에게 공유 요청할 수 있어요. 상대가 수락하기 전에는 결과 내용이 공개되지 않아요."),
                        fontSize = 11.sp, lineHeight = 17.sp)
                    val accepted = connections.filter { it.status == "accepted" }
                    if (accepted.isEmpty()) Text(appText("먼저 서로 관계 연결을 완료해 주세요."), fontSize = 11.sp)
                    else {
                        accepted.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedConnection == item.id, onClick = { selectedConnection = item.id })
                                Text(item.nickname + " · " + relationshipLabel(if (item.iAmRequester) item.requesterType else item.recipientType), fontSize = 11.sp)
                            }
                        }
                        Button(onClick = {
                            scope.launch {
                                busy = true
                                try { RelationshipNetworkApi.shareResult(connection, selectedConnection, selfReport); refresh(); message = "검사 결과 공유 요청을 보냈어요." }
                                catch (e: Exception) { message = e.message ?: "검사 결과를 공유하지 못했어요." }
                                finally { busy = false }
                            }
                        }, enabled = !busy && selectedConnection.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(appText("CORE DNA 결과 공유 요청")) }
                    }
                }
            }
        }

        Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = LoveUi.Lavender)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("관계별 NBTI 결과 함께 보기"), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(appText("공유하면 검사 유형뿐 아니라 내가 답한 문항과 선택한 답변(최대 20문항)이 상대에게 전달됩니다. 상대가 수락하기 전에는 공개되지 않으며, 나중에 공유를 철회할 수 있어요. 실제 답안 비교 공동 리포트를 위해 필요한 정보이니 확인 후 동의해 주세요."), fontSize = 11.sp, lineHeight = 17.sp)
                    val hasOwnNbtiResult = !relationshipNbtiType.isNullOrBlank() &&
                        relationshipNbtiType.matches(Regex("[EI][SN][TF][JP]")) && relationshipNbtiAnswers.isNotEmpty()
                    if (!hasOwnNbtiResult) {
                        Text(appText("아직 이 관계 유형의 검사를 완료하지 않았어요. 먼저 검사를 완료하면 내 실제 답안을 공유할 수 있어요."),
                            fontSize = 11.sp, color = LoveUi.Muted, lineHeight = 16.sp)
                    }
                    val shareTargets = connections.filter { it.status == "accepted" }
                    if (shareTargets.isEmpty()) {
                        Text(appText("먼저 상대방과 관계 연결을 완료해 주세요."), fontSize = 11.sp)
                    } else {
                        shareTargets.forEach { target ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedConnection == target.id, onClick = { selectedConnection = target.id })
                                Text(target.nickname + " · " + relationshipLabel(if (target.iAmRequester) target.requesterType else target.recipientType), fontSize = 11.sp)
                            }
                        }
                    }
                    Button(onClick = {
                        scope.launch {
                            busy = true
                            try {
                                RelationshipNetworkApi.shareNbtiResult(connection, selectedConnection, snapshotContext, relationshipNbtiType.orEmpty(), relationshipNbtiLevel, relationshipNbtiAnswers)
                                refresh()
                                message = "관계별 NBTI 결과 공유 요청을 보냈어요. 상대방이 수락하면 요약이 공개됩니다."
                            } catch (e: Exception) { message = e.message ?: "NBTI 결과를 공유하지 못했어요." }
                            finally { busy = false }
                        }
                    }, enabled = !busy && hasOwnNbtiResult && selectedConnection.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                        Text(appText("내 문항·선택 답변 공유 요청"))
                    }
                    val selectedNickname = connections.firstOrNull { it.id == selectedConnection }?.nickname
                    val selectedPeerShares = shares.filter {
                        it.context == snapshotContext && it.nickname == selectedNickname && !it.iAmOwner
                    }
                    val selectedOwnShares = shares.filter {
                        it.context == snapshotContext && it.nickname == selectedNickname && it.iAmOwner
                    }
                    if (hasOwnNbtiResult && selectedConnection.isNotBlank()) {
                        val statusText = when {
                            selectedPeerShares.any { it.status == "accepted" } ->
                                "상대방도 이 관계 검사 결과 공유에 동의했어요. 내 답안 공유 상태도 확인해 공동 분석을 진행할 수 있어요."
                            selectedPeerShares.any { it.status == "pending" } ->
                                "상대방의 검사 결과 공유 요청이 도착했어요. 아래 공유 내역에서 수락해야 상대 답안을 볼 수 있어요."
                            selectedOwnShares.any { it.status == "pending" } ->
                                "내 답안 공유 요청을 보냈어요. 상대방이 수락하면 공동 분석에 필요한 답안을 확인할 수 있어요."
                            else ->
                                "상대방의 이 관계 검사 결과는 아직 공유되지 않았어요. 상대방이 검사를 완료하고 공유 요청을 보내면, 수락 후 공동 분석할 수 있어요."
                        }
                        Text(appText(statusText), fontSize = 10.sp, color = LoveUi.Muted, lineHeight = 15.sp)
                    }
                }
            }
        }

        Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(appText("관계 성장 기록"), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text(appText("작은 변화와 대화의 순간을 기록해 보세요. 기본은 나만 볼 수 있는 비공개 기록입니다."),
                    fontSize = 11.sp, lineHeight = 17.sp)
                OutlinedTextField(value = growthTitle, onValueChange = { growthTitle = it.take(80) },
                    modifier = Modifier.fillMaxWidth(), label = { Text(appText("기록 제목")) }, singleLine = true)
                OutlinedTextField(value = growthInsight, onValueChange = { growthInsight = it.take(700) },
                    modifier = Modifier.fillMaxWidth(), label = { Text(appText("오늘 새롭게 이해한 점")) },
                    placeholder = { Text(appText("상대방의 방식과 내 방식에서 새롭게 알게 된 점은?")) }, minLines = 2, maxLines = 4)
                OutlinedTextField(value = growthAction, onValueChange = { growthAction = it.take(700) },
                    modifier = Modifier.fillMaxWidth(), label = { Text(appText("다음 대화에서 시도할 작은 행동")) },
                    placeholder = { Text(appText("예: 바로 조언하기보다 먼저 마음을 물어보기")) }, minLines = 2, maxLines = 4)
                OutlinedTextField(value = growthBody, onValueChange = { growthBody = it.take(500) },
                    modifier = Modifier.fillMaxWidth(), label = { Text(appText("추가 메모 (선택)")) }, minLines = 2, maxLines = 3)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = shareGrowth, onCheckedChange = { shareGrowth = it })
                    Text(appText("연결된 상대에게 공유 요청하기"), fontSize = 11.sp)
                }
                if (shareGrowth) {
                    Text(appText("공유 대상: ") + (connections.firstOrNull { it.id == selectedConnection }?.nickname ?: "위에서 연결된 상대를 선택하세요."),
                        fontSize = 10.sp)
                    Text(appText("공유는 상대방이 수락해야 공개됩니다."), fontSize = 10.sp)
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("friend" to "친구", "family" to "가족", "coworker" to "직장 동료", "romantic" to "연인", "self" to "나 자신").forEach { (key, label) ->
                        FilterChip(selected = growthContext == key, onClick = { growthContext = key }, label = { Text(label, fontSize = 10.sp) })
                    }
                }
                Button(onClick = {
                    scope.launch {
                        busy = true
                        val requestedShare = shareGrowth
                        try {
                            val reflection = buildString {
                                if (growthInsight.isNotBlank()) append("새롭게 이해한 점: ").append(growthInsight.trim()).append("\n")
                                if (growthAction.isNotBlank()) append("다음에 시도할 행동: ").append(growthAction.trim()).append("\n")
                                if (growthBody.isNotBlank()) append("추가 메모: ").append(growthBody.trim())
                            }.trim().take(2000)
                            RelationshipNetworkApi.addGrowth(connection, if (requestedShare) selectedConnection.takeIf { it.isNotBlank() } else null,
                                growthContext, growthTitle, reflection, requestedShare)
                            growthTitle = ""; growthBody = ""; growthInsight = ""; growthAction = ""; shareGrowth = false
                            refresh(); message = if (requestedShare) "성장 기록 공유 요청을 보냈어요." else "비공개 성장 기록을 저장했어요."
                        } catch (e: Exception) { message = e.message ?: "성장 기록을 저장하지 못했어요." }
                        finally { busy = false }
                    }
                }, modifier = Modifier.fillMaxWidth(), enabled = !busy && growthTitle.isNotBlank() &&
                    (growthInsight.isNotBlank() || growthAction.isNotBlank() || growthBody.isNotBlank()) &&
                    (!shareGrowth || selectedConnection.isNotBlank())) { Text(if (shareGrowth) "기록 저장 및 공유 요청" else "나만의 성장 기록 저장") }
            }
        }

        if (shares.isNotEmpty()) {
            Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("검사 결과 공유 내역"), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    shares.forEach { item ->
                        Text(item.nickname + " · " + item.context.uppercase() + " · " + when(item.status) {
                            "pending" -> if (item.iAmOwner) "상대 수락 대기" else "공유 요청 도착"
                            "accepted" -> "서로 동의함"
                            else -> item.status
                        }, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (!item.iAmOwner && item.status == "pending") {
                            Row {
                                TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.respondShare(connection,item.id,true); refresh() }.onFailure { message = it.message ?: "처리 실패" } } }) { Text(appText("결과 보기 동의")) }
                                TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.respondShare(connection,item.id,false); refresh() }.onFailure { message = it.message ?: "처리 실패" } } }) { Text(appText("거절")) }
                            }
                        } else if (item.status == "accepted") {
                            val sharedType = item.summary.optString("nbti_type")
                            val sharedAnswers = item.summary.optJSONArray("answers")
                            if (sharedType.matches(Regex("[EI][SN][TF][JP]")) && sharedAnswers != null) {
                                Text(appText((if (item.iAmOwner) "내가 공유한 실제 답안 · " else "상대방이 직접 공유한 실제 답안 · ") + sharedType + " · " + sharedAnswers.length() + "문항"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                val ownType = relationshipNbtiType.orEmpty()
                                val myShareAccepted = shares.any { share ->
                                    share.iAmOwner && share.status == "accepted" && share.context == item.context &&
                                        share.summary.optJSONArray("answers") != null
                                }
                                if (!item.iAmOwner && ownType.matches(Regex("[EI][SN][TF][JP]")) &&
                                    relationshipNbtiAnswers.isNotEmpty() && item.context == snapshotContext && myShareAccepted &&
                                    sharedAnswers.length() > 0) {
                                    val jointReport = runCatching {
                                        buildJointNbtiReport(
                                            context = when (item.context) {
                                                "romantic" -> RelationshipContext.ROMANTIC
                                                "friend" -> RelationshipContext.FRIENDSHIP
                                                "family" -> RelationshipContext.FAMILY
                                                else -> RelationshipContext.WORKPLACE
                                            },
                                            firstAnswers = relationshipNbtiAnswers,
                                            secondAnswers = sharedAnswers,
                                            level = minOf(relationshipNbtiLevel, item.summary.optInt("level", 1)).coerceIn(1, 3)
                                        )
                                    }.getOrNull()
                                    if (jointReport != null) {
                                        Text(appText("두 사람의 실제 답안 공동 분석"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                        ProfessionalReportOverviewCard(report = jointReport, connection = connection)
                                        Text(appText("문항과 각자의 선택 응답을 바탕으로 분석했어요. 검사 레벨이 달라도 공동 분석은 가능하지만, 분석의 정확도와 깊이는 응답 정보에 따라 달라질 수 있어요."), color = LoveUi.Muted, fontSize = 10.sp)
                                    }
                                } else if (item.iAmOwner && item.status == "accepted") {
                                    Text(appText("내 답안 공유는 수락됐어요. 상대방도 직접 답안 공유에 동의하면 공동 분석이 열립니다."), fontSize = 10.sp, color = LoveUi.Muted)
                                } else if (!myShareAccepted) {
                                    Text(appText("상대방의 답안은 확인됐어요. 내 실제 답안이 아직 공유되지 않았거나 상대방의 동의를 기다리고 있어요. 내 검사도 완료한 뒤 답안을 공유해 주세요."), fontSize = 10.sp, color = LoveUi.Muted)
                                } else if (item.context != snapshotContext) {
                                    Text(appText("검사 관계 유형이 서로 달라요. 같은 관계 유형(연인·친구·가족·직장 동료)의 답안을 공유해야 공동 분석할 수 있어요."), fontSize = 10.sp, color = LoveUi.Muted)
                                } else {
                                    Text(appText("내 답안 공유는 확인됐지만, 상대방의 해당 검사 답안 공유는 아직 확인되지 않았어요. 상대방이 검사를 완료하고 답안 공유에 동의하면 공동 분석을 볼 수 있어요."), fontSize = 10.sp, color = LoveUi.Muted)
                                }
                            } else if (sharedType.matches(Regex("[EI][SN][TF][JP]"))) {
                                Text(appText("이전 형식의 NBTI 유형 요약만 공유되어 있어 실제 답안 공동 분석은 제공되지 않습니다. 답안을 다시 공유해 주세요."), fontSize = 10.sp, color = LoveUi.Muted)
                            } else {
                                val dimensions = item.summary.optJSONArray("dimensions") ?: JSONArray()
                                Text(appText("공유된 요약 · ") + dimensions.length() + "개 분석 영역", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                for (index in 0 until dimensions.length()) {
                                    val dimension = dimensions.optJSONObject(index) ?: continue
                                    Text(dimension.optString("dimension") + " · " + dimension.optString("tendency") +
                                        " (" + dimension.optInt("percent") + "%)", fontSize = 10.sp)
                                }
                            }
                        }
                        if (item.iAmOwner && item.status in listOf("pending", "accepted")) {
                            TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.revokeResultShare(connection,item.id); refresh() }.onFailure { message = it.message ?: "공유 해제 실패" } } }) { Text(appText("공유 철회"), fontSize = 10.sp) }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }

        if (growthEntries.isNotEmpty()) {
            Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("성장 기록 타임라인"), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    growthEntries.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(relationshipLabel(item.context), fontSize = 9.sp, color = LoveUi.Muted)
                        }
                        Text(appText(if (item.body.isBlank()) "상대방의 공유 수락을 기다리는 중입니다." else item.body), fontSize = 11.sp, lineHeight = 16.sp)
                        Text(appText(when(item.status) { "private" -> "나만 보기"; "pending" -> if (item.iAmOwner) "공유 수락 대기" else "공유 요청 도착"; "accepted" -> "함께 보는 기록"; else -> item.status }),
                            fontSize = 10.sp, color = LoveUi.Muted)
                        if (!item.iAmOwner && item.status == "pending") {
                            Row {
                                TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.respondGrowth(connection,item.id,true); refresh() }.onFailure { message = it.message ?: "처리 실패" } } }) { Text(appText("공유 수락")) }
                                TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.respondGrowth(connection,item.id,false); refresh() }.onFailure { message = it.message ?: "처리 실패" } } }) { Text(appText("거절")) }
                            }
                        } else if (item.iAmOwner && item.status in listOf("pending", "accepted")) {
                            TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.revokeGrowthShare(connection,item.id); refresh() }.onFailure { message = it.message ?: "공유 철회 실패" } } }) { Text(appText("공유 철회"), fontSize = 10.sp) }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
        Text(message, color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}
