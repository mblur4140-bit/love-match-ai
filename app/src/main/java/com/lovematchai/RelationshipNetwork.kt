package com.lovematchai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class NetworkConnection(
    val id: String, val peerId: String, val nickname: String,
    val requesterType: String, val recipientType: String,
    val status: String, val iAmRequester: Boolean
)
internal data class MemberIdSearchResult(
    val userId: String, val nickname: String, val publicId: String,
    val growthBadgeIcon: String = "", val growthBadgeName: String = "", val equippedTitle: String = ""
)
internal data class WorldMapVisitor(
    val userId: String, val nickname: String, val badgeIcon: String,
    val badgeName: String, val equippedTitle: String, val avatarGender: String, val avatarStyle: Int,
    val shopFrame: String = "", val shopBadge: String = "", val shopAvatarDecor: String = ""
)
internal data class NetworkShare(
    val id: String, val nickname: String, val context: String,
    val summary: JSONObject, val status: String, val iAmOwner: Boolean,
    val connectionId: String = "", val ownerId: String = "", val recipientId: String = ""
)
internal data class NetworkGrowthEntry(
    val id: String, val title: String, val body: String,
    val context: String, val status: String, val iAmOwner: Boolean
)
internal data class NetworkSnapshot(
    val id: String, val score: Int, val coverage: Int,
    val dimensions: JSONArray, val createdAt: String
)

internal object RelationshipNetworkApi {
    private suspend fun rpc(c: SupabaseConnection, name: String, body: JSONObject = JSONObject()): String {
        val result = c.authorizedRequest { bearerToken ->
            withContext(Dispatchers.IO) {
                val http = (URL(c.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + name).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 15000
                    doOutput = true
                    setRequestProperty("apikey", c.anonKey)
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                    setRequestProperty("Content-Type", "application/json")
                }
                try {
                    http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                    val code = http.responseCode
                    val response = (if (code in 200..299) http.inputStream else http.errorStream)
                        ?.bufferedReader()?.use { it.readText() }.orEmpty()
                    SupabaseHttpResponse(code, response)
                } finally { http.disconnect() }
            }
        }
        if (result.statusCode !in 200..299) {
            throw IllegalStateException("관계망 서버 오류 (${result.statusCode}): " + result.body.take(180))
        }
        return result.body
    }

    private fun scalar(raw: String): String =
        runCatching { org.json.JSONTokener(raw).nextValue()?.toString().orEmpty() }.getOrDefault(raw.trim().trim('"'))

    suspend fun inviteCode(c: SupabaseConnection): String = scalar(rpc(c, "get_my_relationship_invite_code"))
    suspend fun myMemberId(c: SupabaseConnection): String = scalar(rpc(c, "get_my_member_id"))
    suspend fun searchMember(c: SupabaseConnection, publicId: String): MemberIdSearchResult? {
        val rows = JSONArray(rpc(c, "search_member_by_public_id", JSONObject().put("p_public_id", publicId)))
        val row = rows.optJSONObject(0) ?: return null
        val userId = row.optString("user_id")
        val badgeRows = runCatching {
            JSONArray(rpc(c, "get_visible_member_growth_badge", JSONObject().put("p_member_id", userId)))
        }.getOrDefault(JSONArray())
        val badge = badgeRows.optJSONObject(0) ?: JSONObject()
        return MemberIdSearchResult(
            userId, row.optString("nickname"), row.optString("public_id"),
            badge.optString("romance_badge_icon"), badge.optString("romance_badge_name"),
            badge.optString("equipped_character_title")
        )
    }
    suspend fun worldMapVisitors(c: SupabaseConnection): List<WorldMapVisitor> {
        return connections(c)
            .filter { it.status == "accepted" }
            .distinctBy { it.peerId }
            .take(8)
            .mapNotNull { peer ->
                runCatching {
                    val rows = JSONArray(rpc(c, "get_visible_member_growth_badge", JSONObject().put("p_member_id", peer.peerId)))
                    val row = rows.optJSONObject(0) ?: return@runCatching null
                    // Every accepted connection can appear as a world-map character.
                    // Badges and titles are optional decorations, not visibility requirements.
                    WorldMapVisitor(
                        peer.peerId, peer.nickname,
                        row.optString("romance_badge_icon"), row.optString("romance_badge_name"),
                        row.optString("equipped_character_title"),
                        row.optString("avatar_gender", "female"),
                        row.optInt("avatar_style", 0).coerceIn(0, 7),
                        row.optString("equipped_profile_frame"), row.optString("equipped_profile_badge"),
                        row.optString("equipped_avatar_decor")
                    )
                }.getOrNull()
            }
    }

    suspend fun requestByMemberId(c: SupabaseConnection, publicId: String, type: String) {
        rpc(c, "create_relationship_request_by_public_id",
            JSONObject().put("p_public_id", publicId).put("p_relationship_type", type))
    }
    suspend fun request(c: SupabaseConnection, code: String, type: String) {
        rpc(c, "create_relationship_request", JSONObject().put("p_invite_code", code).put("p_relationship_type", type))
    }
    suspend fun respondConnection(c: SupabaseConnection, id: String, accept: Boolean, type: String = "friend") {
        rpc(c, "respond_relationship_request", JSONObject().put("p_connection_id", id)
            .put("p_accept", accept).put("p_relationship_type", type))
    }
    suspend fun pendingIncomingCount(c: SupabaseConnection): Int =
        connections(c).count { it.status == "pending" && !it.iAmRequester }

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
    suspend fun shareLoveDnaResult(c: SupabaseConnection, connectionId: String, report: LoveDnaReport) {
        val dimensions = JSONArray()
        report.dimensions.forEach { d ->
            val facets = JSONArray()
            d.facets.forEach { facet ->
                facets.put(JSONObject().put("name", facet.name)
                    .put("percent", facet.rightPercent).put("estimated", facet.isEstimated))
            }
            dimensions.put(JSONObject().put("id", d.dimension.id)
                .put("dimension", d.dimension.title).put("tendency", d.tendency)
                .put("percent", d.rightPercent).put("facets", facets))
        }
        val summary = JSONObject().put("report_title", "LOVE DNA · ROMANTIC")
            .put("completion_percent", report.completionPercent)
            .put("dimensions", dimensions)
            .put("notice", "본인이 직접 작성한 연인 관계 LOVE DNA 결과이며, 비교 참고용입니다.")
        rpc(c, "create_relationship_result_share", JSONObject()
            .put("p_connection_id", connectionId)
            .put("p_assessment_context", "romantic")
            .put("p_result_summary", summary))
    }

    suspend fun shares(c: SupabaseConnection): List<NetworkShare> {
        val rows = JSONArray(rpc(c, "list_my_relationship_result_shares"))
        return (0 until rows.length()).mapNotNull { i -> rows.optJSONObject(i)?.let { o ->
            NetworkShare(o.optString("share_id"), o.optString("peer_nickname"), o.optString("assessment_context"),
                o.optJSONObject("result_summary") ?: JSONObject(), o.optString("status"), o.optBoolean("i_am_owner"),
                o.optString("connection_id"), o.optString("owner_id"), o.optString("recipient_id"))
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

private fun relationshipLabel(type: String): String = appText(when (type) {
    "romantic" -> "연인"
    "friend" -> "친구"
    "family" -> "가족"
    "coworker" -> "직장 동료"
    "self" -> "나 자신"
    else -> "관계"
})

@Composable
private fun FriendConnectionVectorArt(modifier: Modifier = Modifier) {
    // Original Theme 2 vector artwork: two people connected by a flowing ribbon.
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)
        val center = androidx.compose.ui.geometry.Offset(w * .5f, h * .5f)
        val lavender = Color(0xFFEDE3FF)
        val plum = Color(0xFF7650B8)
        val deep = Color(0xFF513779)
        val rose = Color(0xFFD99ABF)
        val gold = Color(0xFFD9C5ED)

        drawCircle(lavender, unit * .48f, center)
        drawCircle(gold.copy(alpha = .9f), unit * .435f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(unit * .018f))
        drawCircle(rose.copy(alpha = .48f), unit * .365f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(unit * .012f))

        drawCircle(rose, unit * .105f, androidx.compose.ui.geometry.Offset(w * .365f, h * .365f))
        drawCircle(plum.copy(alpha = .88f), unit * .105f, androidx.compose.ui.geometry.Offset(w * .635f, h * .365f))

        val leftShoulder = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * .16f, h * .76f)
            cubicTo(w * .17f, h * .58f, w * .29f, h * .51f, w * .40f, h * .57f)
            cubicTo(w * .47f, h * .61f, w * .48f, h * .69f, w * .49f, h * .78f)
            close()
        }
        val rightShoulder = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * .51f, h * .78f)
            cubicTo(w * .52f, h * .69f, w * .53f, h * .61f, w * .60f, h * .57f)
            cubicTo(w * .71f, h * .51f, w * .83f, h * .58f, w * .84f, h * .76f)
            close()
        }
        drawPath(leftShoulder, rose.copy(alpha = .94f))
        drawPath(rightShoulder, deep.copy(alpha = .9f))

        val ribbon = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * .31f, h * .57f)
            cubicTo(w * .40f, h * .48f, w * .44f, h * .69f, w * .50f, h * .63f)
            cubicTo(w * .56f, h * .57f, w * .60f, h * .48f, w * .69f, h * .57f)
        }
        drawPath(ribbon, gold, style = androidx.compose.ui.graphics.drawscope.Stroke(unit * .035f, cap = androidx.compose.ui.graphics.StrokeCap.Round))

        val heart = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * .50f, h * .50f)
            cubicTo(w * .40f, h * .40f, w * .38f, h * .54f, w * .50f, h * .62f)
            cubicTo(w * .62f, h * .54f, w * .60f, h * .40f, w * .50f, h * .50f)
            close()
        }
        drawPath(heart, rose)
        drawCircle(Color.White.copy(alpha = .9f), unit * .018f, androidx.compose.ui.geometry.Offset(w * .22f, h * .24f))
        drawCircle(Color.White.copy(alpha = .75f), unit * .013f, androidx.compose.ui.geometry.Offset(w * .79f, h * .25f))
        drawCircle(gold, unit * .022f, androidx.compose.ui.geometry.Offset(w * .79f, h * .77f))
    }
}

@Composable
private fun FriendPortraitVectorArt(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val unit = minOf(size.width, size.height)
        val center = androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .5f)
        drawCircle(Color(0xFFF0E7FA), unit * .48f, center)
        drawCircle(Color(0xFFD8C5EA), unit * .42f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(unit * .018f))
        drawCircle(Color(0xFFD99ABF), unit * .15f, androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .39f))
        val shoulders = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * .19f, size.height * .83f)
            cubicTo(size.width * .20f, size.height * .59f, size.width * .37f, size.height * .55f, size.width * .5f, size.height * .61f)
            cubicTo(size.width * .63f, size.height * .55f, size.width * .80f, size.height * .59f, size.width * .81f, size.height * .83f)
            close()
        }
        drawPath(shoulders, Color(0xFF7650A5))
        drawCircle(Color.White.copy(alpha = .85f), unit * .025f, androidx.compose.ui.geometry.Offset(size.width * .23f, size.height * .25f))
        drawCircle(Color(0xFFD9C5ED), unit * .02f, androidx.compose.ui.geometry.Offset(size.width * .78f, size.height * .72f))
    }
}

@Composable
private fun FriendMessageVectorArt(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)
        drawCircle(Color(0xFFF0E7FA), unit * .48f, androidx.compose.ui.geometry.Offset(w * .5f, h * .5f))
        drawCircle(Color(0xFFD8C5EA), unit * .42f, androidx.compose.ui.geometry.Offset(w * .5f, h * .5f), style = androidx.compose.ui.graphics.drawscope.Stroke(unit * .018f))
        val left = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * .16f, h * .30f)
            quadraticTo(w * .16f, h * .22f, w * .26f, h * .22f)
            lineTo(w * .67f, h * .22f)
            quadraticTo(w * .77f, h * .22f, w * .77f, h * .32f)
            lineTo(w * .77f, h * .55f)
            quadraticTo(w * .77f, h * .65f, w * .67f, h * .65f)
            lineTo(w * .39f, h * .65f)
            lineTo(w * .25f, h * .77f)
            lineTo(w * .28f, h * .65f)
            quadraticTo(w * .16f, h * .65f, w * .16f, h * .55f)
            close()
        }
        drawPath(left, Color(0xFF7650A5))
        val right = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * .39f, h * .43f)
            quadraticTo(w * .39f, h * .37f, w * .47f, h * .37f)
            lineTo(w * .79f, h * .37f)
            quadraticTo(w * .87f, h * .37f, w * .87f, h * .45f)
            lineTo(w * .87f, h * .63f)
            quadraticTo(w * .87f, h * .71f, w * .79f, h * .71f)
            lineTo(w * .57f, h * .71f)
            lineTo(w * .47f, h * .80f)
            lineTo(w * .49f, h * .71f)
            quadraticTo(w * .39f, h * .71f, w * .39f, h * .63f)
            close()
        }
        drawPath(right, Color(0xFFD99ABF))
        val dotY = h * .51f
        listOf(w * .52f, w * .63f, w * .74f).forEach { x ->
            drawCircle(Color.White, unit * .018f, androidx.compose.ui.geometry.Offset(x, dotY))
        }
        drawCircle(Color(0xFFD9C5ED), unit * .022f, androidx.compose.ui.geometry.Offset(w * .20f, h * .78f))
    }
}

@Composable
internal fun RelationshipNetworkPanel(
    connection: SupabaseConnection,
    selfReport: LoveDnaReport?,
    compatibilityReport: RelationshipCompatibilityReport? = null,
    relationshipContext: RelationshipContext = RelationshipContext.ROMANTIC
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inviteCode by remember { mutableStateOf("") }
    var isGuestAccount by remember { mutableStateOf(false) }
    var myMemberId by remember { mutableStateOf("") }
    var memberIdQuery by remember { mutableStateOf("") }
    var memberSearchResult by remember { mutableStateOf<MemberIdSearchResult?>(null) }
    var showLegacyInvite by remember { mutableStateOf(false) }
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
        isGuestAccount = runCatching {
            val payload = connection.accessToken.split(".").getOrNull(1) ?: error("JWT payload missing")
            val decoded = android.util.Base64.decode(
                payload,
                android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP
            )
            JSONObject(String(decoded, Charsets.UTF_8)).optBoolean("is_anonymous", false)
        }.getOrDefault(false)
        myMemberId = RelationshipNetworkApi.myMemberId(connection)
        // Guest accounts use the stable member ID; legacy invite codes are permanent-account only.
        inviteCode = if (isGuestAccount) "" else
            runCatching { RelationshipNetworkApi.inviteCode(connection) }.getOrDefault("")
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
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFF302747)),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879))
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    FriendConnectionVectorArt( Modifier.size(62.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("친구 연결", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Theme2Design.textPrimary)
                        Text("친구를 초대하고 서로의 일상을 나눠 보세요.", fontSize = 12.sp, color = Theme2Design.textSecondary)
                    }
                }
                Box(
                    Modifier.fillMaxWidth().height(1.dp)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, Theme2Design.orbitLavender, Theme2Design.orbitGold, Color.Transparent)))
                )
                Text(appText("친구에게 내 아이디를 알려주거나, 친구의 아이디를 입력해 찾아보세요."),
                    fontSize = 12.sp, lineHeight = 18.sp, color = if (Theme2Design.active) Theme2Design.textPrimary else Color(0xFFF1E8D7))
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFF4A644F)), border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else null) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(appText("나의 친구 아이디"), fontSize = 12.sp, color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFD9E7D1))
                            Text(myMemberId.ifBlank { appText("아이디를 불러오는 중…") }, fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold, color = if (Theme2Design.active) Theme2Design.textPrimary else Color(0xFFFFE7AE))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                if (myMemberId.isNotBlank()) {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("NBTI 종합심리검사 친구 아이디", myMemberId))
                                    message = "친구 아이디를 복사했어요. 친구에게 알려주세요."
                                }
                            }, enabled = myMemberId.isNotBlank()) { Text(appText("복사")) }

                        }
                    }
                }
                Button(
                    onClick = {
                        if (myMemberId.isNotBlank()) {
                            val invitation = "NBTI 종합심리검사에서 친구로 연결해요!\\n친구 추가 화면에서 아래 아이디를 검색해 주세요.\\n\\n내 친구 아이디: $myMemberId"
                            runCatching {
                                context.startActivity(Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, invitation)
                                    },
                                    appText("친구 초대하기")
                                ))
                                message = "초대할 앱을 선택해 주세요."
                            }.onFailure {
                                message = "초대 창을 열지 못했어요. 아이디 복사로 친구에게 전달해 주세요."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = myMemberId.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD995),
                        contentColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFF302747)
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(appText("✉  친구 초대하기"), fontWeight = FontWeight.ExtraBold)
                }
                OutlinedTextField(
                    value = memberIdQuery,
                    onValueChange = { memberIdQuery = it.uppercase().filter { ch -> ch.isLetterOrDigit() || ch == '-' }.take(13); memberSearchResult = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(appText("친구 아이디")) },
                    placeholder = { Text("LOVE-A3F91C2D", color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFBDB3C8)) },
                    supportingText = { Text(appText("친구에게 받은 LOVE-로 시작하는 아이디를 입력하세요."), color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFD8CFE3)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (Theme2Design.active) Theme2Design.textPrimary else Color.White,
                        unfocusedTextColor = if (Theme2Design.active) Theme2Design.textPrimary else Color.White,
                        focusedContainerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFF403454),
                        unfocusedContainerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFF403454),
                        focusedBorderColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD6A5),
                        unfocusedBorderColor = if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFF827596),
                        focusedLabelColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD6A5),
                        unfocusedLabelColor = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFD8CFE3),
                        cursorColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD6A5)
                    )
                )
                Button(onClick = {
                    scope.launch {
                        busy = true
                        memberSearchResult = null
                        try {
                            memberSearchResult = RelationshipNetworkApi.searchMember(connection, memberIdQuery)
                            message = if (memberSearchResult == null) "해당 아이디의 회원을 찾지 못했어요. 아이디를 다시 확인해 주세요." else "친구를 찾았어요. 닉네임을 확인해 주세요."
                        } catch (e: Exception) { message = e.message ?: "친구를 찾지 못했어요." }
                        finally { busy = false }
                    }
                }, modifier = Modifier.fillMaxWidth(), enabled = !busy && memberIdQuery.matches(Regex("LOVE-[A-F0-9]{8}")),
                    colors = ButtonDefaults.buttonColors(containerColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFF6F9478), contentColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFFFFF8E8)),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(appText(if (busy) "확인 중…" else "친구 찾기"), fontWeight = FontWeight.ExtraBold)
                }
                if (memberSearchResult != null) {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else androidx.compose.ui.graphics.Color.White), border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else null) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(appText(if (Theme2Design.active) "회원을 찾았어요." else "모험 동료를 찾았어요!"), fontWeight = FontWeight.Bold, color = if (Theme2Design.active) Theme2Design.palette.primary else androidx.compose.ui.graphics.Color(0xFF8D62B2))
                            Text(memberSearchResult!!.nickname, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Text(memberSearchResult!!.publicId, fontSize = 12.sp, color = if (Theme2Design.active) Theme2Design.textSecondary else androidx.compose.ui.graphics.Color(0xFF777080))
                            if (memberSearchResult!!.growthBadgeName.isNotBlank() || memberSearchResult!!.equippedTitle.isNotBlank()) {
                                Surface(
                                    color = Color(0xFFFFF4E7),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE7CDA8))
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(memberSearchResult!!.growthBadgeIcon.ifBlank { "🌱" }, fontSize = 22.sp)
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            if (memberSearchResult!!.growthBadgeName.isNotBlank()) {
                                                Text(memberSearchResult!!.growthBadgeName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF76536D))
                                            }
                                            if (memberSearchResult!!.equippedTitle.isNotBlank()) {
                                                Text("장착 칭호 · " + memberSearchResult!!.equippedTitle, fontSize = 12.sp, color = Color(0xFF806D83))
                                            }
                                        }
                                    }
                                }
                            }
                            Text(appText("어떤 관계로 연결할까요?"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                listOf("friend" to "친구", "family" to "가족", "coworker" to "직장 동료", "romantic" to "연인").forEach { (key,label) ->
                                    FilterChip(selected = requestType == key, onClick = { requestType = key }, label = { Text(appText(label), fontSize = 12.sp) })
                                }
                            }
                            Button(onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        RelationshipNetworkApi.requestByMemberId(connection, memberSearchResult!!.publicId, requestType)
                                        memberSearchResult = null
                                        memberIdQuery = ""
                                        refresh()
                                        message = "친구 신청 편지를 보냈어요. 상대방이 수락하면 친구가 됩니다."
                                    } catch (e: Exception) {
                                        message = when {
                                            e.message?.contains("guest_friend_only") == true -> "게스트 계정은 친구 연결부터 이용할 수 있어요. 다른 관계 연결은 정식 회원가입 후 이용해 주세요."
                                            e.message?.contains("relationship_already_exists") == true -> "이미 연결 요청을 보냈거나 친구로 연결되어 있어요."
                                            else -> e.message ?: "친구 신청을 보내지 못했어요."
                                        }
                                    } finally { busy = false }
                                }
                            }, modifier = Modifier.fillMaxWidth(), enabled = !busy) {
                                Text(appText("친구 신청 보내기"))
                            }
                        }
                    }
                }
                TextButton(onClick = { showLegacyInvite = !showLegacyInvite }) {
                    Text(appText(if (showLegacyInvite) "기존 초대 코드 닫기" else "기존 초대 코드로 연결하기"))
                }
                if (showLegacyInvite) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(appText("내 기존 초대 코드"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(inviteCode.ifBlank { if (isGuestAccount) "정식 계정에서 이용 가능" else "불러오는 중" }, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                            color = if (Theme2Design.active) Theme2Design.palette.primary else androidx.compose.ui.graphics.Color(0xFF9B6BB0))
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = {
                            if (inviteCode.isNotBlank()) {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("NBTI 종합심리검사 초대 코드", inviteCode))
                                message = "초대 코드를 복사했어요."
                            }
                        }, enabled = inviteCode.isNotBlank()) { Text(appText("복사")) }
                    }
                    OutlinedTextField(value = inputCode, onValueChange = { inputCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(10) },
                        modifier = Modifier.fillMaxWidth(), label = { Text(appText("상대방 초대 코드")) }, singleLine = true)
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
                    }, modifier = Modifier.fillMaxWidth(), enabled = !busy && inputCode.length >= 8) {
                        Text(appText("초대 코드로 연결 신청"))
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else androidx.compose.ui.graphics.Color.White), border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else null) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(appText("연결된 사람"), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { scope.launch { runCatching { refresh() }.onFailure { message = it.message ?: "새로고침 실패" } } }) { Text(appText("새로고침")) }
                }
                if (connections.isEmpty()) Text(appText("아직 연결된 사람이 없어요. 믿을 수 있는 사람과 초대 코드를 나누어 첫 연결을 시작해 보세요."), fontSize = 12.sp)
                connections.forEach { item ->
                    val incoming = item.status == "pending" && !item.iAmRequester
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(appText(item.nickname.ifBlank { "회원" }), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(if (item.status == "accepted") relationshipLabel(if (item.iAmRequester) item.requesterType else item.recipientType)
                                else if (incoming) appText("연결 요청을 보냈어요") else appText("상대방의 수락을 기다리고 있어요"),
                                fontSize = 12.sp, color = if (Theme2Design.active) Theme2Design.textSecondary else androidx.compose.ui.graphics.Color(0xFF8B8291))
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
                        } else if (item.status == "pending" && item.iAmRequester) {
                            TextButton(onClick = {
                                scope.launch {
                                    busy = true
                                    try { RelationshipNetworkApi.revokeConnection(connection, item.id); refresh(); message = "보낸 친구 요청을 취소했어요." }
                                    catch (e: Exception) { message = e.message ?: "요청을 취소하지 못했어요." }
                                    finally { busy = false }
                                }
                            }, enabled = !busy) { Text(appText("요청 취소"), fontSize = 12.sp) }
                        } else if (item.status == "accepted") {
                            TextButton(onClick = {
                                scope.launch {
                                    busy = true
                                    try { RelationshipNetworkApi.revokeConnection(connection, item.id); refresh(); message = "관계 연결을 해제했어요." }
                                    catch (e: Exception) { message = e.message ?: "연결을 해제하지 못했어요." }
                                    finally { busy = false }
                                }
                            }, enabled = !busy) { Text(appText("연결 해제"), fontSize = 12.sp) }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }

        if (compatibilityReport != null) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else androidx.compose.ui.graphics.Color(0xFFF0F7FF)), border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else null) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(appText("관계 변화 추적"), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(appText("분석 결과를 실제 관계 상대와 연결해 비공개로 기록할 수 있어요. 저장할 상대를 직접 선택해 주세요."), fontSize = 12.sp)
                    connections.filter { it.status == "accepted" }.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedConnection == item.id, onClick = { selectedConnection = item.id })
                            Text(item.nickname + " · " + relationshipLabel(if (item.iAmRequester) item.requesterType else item.recipientType), fontSize = 12.sp)
                        }
                    }
                    if (connections.none { it.status == "accepted" }) Text(appText("먼저 상대방과 관계 연결을 완료해 주세요."), fontSize = 12.sp)
                    Text(appText("현재 ${relationshipContext.label}의 응답 유사도는 ${compatibilityReport.alignmentIndex}점이에요. 저장하면 다음 검사와 비교할 수 있어요."),
                        fontSize = 12.sp, lineHeight = 17.sp)
                    Text(appText("검사 응답 범위 ${compatibilityReport.observedCoveragePercent}% · ${compatibilityReport.confidenceLabel}"),
                        fontSize = 12.sp, color = if (Theme2Design.active) Theme2Design.textSecondary else androidx.compose.ui.graphics.Color(0xFF777080))
                    Text(appText(compatibilityReport.summary), fontSize = 12.sp, lineHeight = 15.sp)
                    compatibilityReport.strongestAlignment.firstOrNull()?.let { fit ->
                        Text(appText("자연스러운 공감대"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(appText("${fit.title} · ${fit.alignmentPercent}점"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(appText(fit.explanation), fontSize = 12.sp, lineHeight = 15.sp)
                    }
                    compatibilityReport.areasToDiscuss.firstOrNull()?.let { fit ->
                        Text(appText("함께 이야기해 볼 주제"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(appText(fit.title) + " · " + appText(fit.conversationPrompt), fontSize = 12.sp, lineHeight = 15.sp)
                        TextButton(onClick = {
                            growthContext = snapshotContext
                            growthTitle = "${relationshipContext.label} · ${fit.title} 대화"
                            growthAction = fit.conversationPrompt
                            message = "대화 질문을 성장 기록에 담았어요. 서로 편안한 때에 나눠보세요."
                        }) { Text(appText("이 질문으로 성장 기록 시작"), fontSize = 12.sp) }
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
                    if (snapshots.isEmpty()) Text(appText("첫 기록이에요. 다음 검사 결과가 쌓이면 변화 흐름을 비교해 드릴게요."), fontSize = 12.sp)
                    else {
                        snapshots.take(6).forEachIndexed { index, snap ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(if (index == 0) "최근 기록" else "이전 기록 ${index}", fontSize = 12.sp, color = if (Theme2Design.active) Theme2Design.textSecondary else androidx.compose.ui.graphics.Color(0xFF777080))
                                    Text(snap.createdAt.take(10) + " · ${snap.coverage}% 응답 범위", fontSize = 12.sp)
                                }
                                Text(appText("${snap.score}점"), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        if (snapshots.size >= 2) {
                            val change = snapshots[0].score - snapshots[1].score
                            val changeText = when { change > 0 -> "이전 기록보다 ${change}점 높아졌어요."; change < 0 -> "이전 기록보다 ${-change}점 낮아졌어요."; else -> "이전 기록과 같은 점수예요." }
                            Text(changeText, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                color = if (Theme2Design.active) Theme2Design.palette.primary else androidx.compose.ui.graphics.Color(0xFF6C6590))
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
                                Text(appText("변화가 큰 분석 영역"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                dimensionChanges.forEach { (name, delta, current) ->
                                    val direction = when { delta > 0 -> "유사도 상승"; delta < 0 -> "유사도 하락"; else -> "변화 없음" }
                                    Text(appText("$name · ${if (delta > 0) "+" else ""}${delta} points · $direction · current ${current}"), fontSize = 12.sp)
                                }
                            }
                            val latestFocus = snapshots[0].dimensions.optJSONObject(
                                (0 until snapshots[0].dimensions.length()).minByOrNull { snapshots[0].dimensions.optJSONObject(it)?.optInt("alignment") ?: 100 } ?: -1)
                            if (latestFocus != null) {
                                Text(appText("이번 기록에서 이어갈 대화"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(appText(latestFocus.optString("explanation")),  fontSize = 12.sp, lineHeight = 15.sp)
                                Text(appText("함께 나눠볼 질문: ") + latestFocus.optString("conversation_prompt"), fontSize = 12.sp, lineHeight = 15.sp)
                            }
                            Text(appText("점수 변화는 응답 경향의 차이일 뿐, 관계의 좋고 나쁨이나 성공 가능성을 뜻하지 않아요."),
                                fontSize = 12.sp, lineHeight = 15.sp, color = if (Theme2Design.active) Theme2Design.textSecondary else androidx.compose.ui.graphics.Color(0xFF777080))
                        }
                    }
                }
            }
        }

        if (selfReport != null) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else androidx.compose.ui.graphics.Color(0xFFFFF5F8)), border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else null) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("검사 결과 함께 보기"), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(appText("내 CORE DNA 요약을 선택한 상대에게 공유 요청할 수 있어요. 상대가 수락하기 전에는 결과 내용이 공개되지 않아요."),
                        fontSize = 12.sp, lineHeight = 17.sp)
                    val accepted = connections.filter { it.status == "accepted" }
                    if (accepted.isEmpty()) Text(appText("먼저 서로 관계 연결을 완료해 주세요."), fontSize = 12.sp)
                    else {
                        accepted.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedConnection == item.id, onClick = { selectedConnection = item.id })
                                Text(item.nickname + " · " + relationshipLabel(if (item.iAmRequester) item.requesterType else item.recipientType), fontSize = 12.sp)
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
                        Button(onClick = {
                            scope.launch {
                                busy = true
                                try {
                                    RelationshipNetworkApi.shareLoveDnaResult(connection, selectedConnection, selfReport)
                                    refresh()
                                    message = "연인 LOVE DNA 상세 결과 공유 요청을 보냈어요. 상대방이 수락하면 궁합 분석에 사용할 수 있습니다."
                                } catch (e: Exception) { message = e.message ?: "LOVE DNA 공유 요청을 보내지 못했어요." }
                                finally { busy = false }
                            }
                        }, enabled = !busy && selectedConnection.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                            Text(appText("연인 LOVE DNA 상세 결과 공유 요청"))
                        }
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else androidx.compose.ui.graphics.Color.White), border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else null) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(appText("관계 성장 기록"), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text(appText("작은 변화와 대화의 순간을 기록해 보세요. 기본은 나만 볼 수 있는 비공개 기록입니다."),
                    fontSize = 12.sp, lineHeight = 17.sp)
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
                    Text(appText("연결된 상대에게 공유 요청하기"), fontSize = 12.sp)
                }
                if (shareGrowth) {
                    Text(appText("공유 대상: ") + (connections.firstOrNull { it.id == selectedConnection }?.nickname ?: "위에서 연결된 상대를 선택하세요."),
                        fontSize = 12.sp)
                    Text(appText("공유는 상대방이 수락해야 공개됩니다."), fontSize = 12.sp)
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("friend" to "친구", "family" to "가족", "coworker" to "직장 동료", "romantic" to "연인", "self" to "나 자신").forEach { (key, label) ->
                        FilterChip(selected = growthContext == key, onClick = { growthContext = key }, label = { Text(label, fontSize = 12.sp) })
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
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else androidx.compose.ui.graphics.Color.White), border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else null) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("검사 결과 공유 내역"), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    shares.forEach { item ->
                        Text(item.nickname + " · " + item.context.uppercase() + " · " + when(item.status) {
                            "pending" -> if (item.iAmOwner) "상대 수락 대기" else "공유 요청 도착"
                            "accepted" -> "서로 동의함"
                            else -> item.status
                        }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        if (!item.iAmOwner && item.status == "pending") {
                            Row {
                                TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.respondShare(connection,item.id,true); refresh() }.onFailure { message = it.message ?: "처리 실패" } } }) { Text(appText("결과 보기 동의")) }
                                TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.respondShare(connection,item.id,false); refresh() }.onFailure { message = it.message ?: "처리 실패" } } }) { Text(appText("거절")) }
                            }
                        } else if (item.status == "accepted") {
                            val dimensions = item.summary.optJSONArray("dimensions") ?: JSONArray()
                            Text(appText("공유된 요약 · ") + dimensions.length() + "개 분석 영역", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            for (index in 0 until dimensions.length()) {
                                val dimension = dimensions.optJSONObject(index) ?: continue
                                Text(dimension.optString("dimension") + " · " + dimension.optString("tendency") +
                                    " (" + dimension.optInt("percent") + "%)", fontSize = 12.sp)
                            }
                        }
                        if (item.iAmOwner && item.status in listOf("pending", "accepted")) {
                            TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.revokeResultShare(connection,item.id); refresh() }.onFailure { message = it.message ?: "공유 해제 실패" } } }) { Text(appText("공유 철회"), fontSize = 12.sp) }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }

        if (growthEntries.isNotEmpty()) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else androidx.compose.ui.graphics.Color.White), border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline) else null) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("성장 기록 타임라인"), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    growthEntries.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(relationshipLabel(item.context), fontSize = 9.sp, color = if (Theme2Design.active) Theme2Design.textSecondary else androidx.compose.ui.graphics.Color(0xFF8B8291))
                        }
                        Text(appText(if (item.body.isBlank()) "상대방의 공유 수락을 기다리는 중입니다." else item.body), fontSize = 12.sp, lineHeight = 16.sp)
                        Text(appText(when(item.status) { "private" -> "나만 보기"; "pending" -> if (item.iAmOwner) "공유 수락 대기" else "공유 요청 도착"; "accepted" -> "함께 보는 기록"; else -> item.status }),
                            fontSize = 12.sp, color = if (Theme2Design.active) Theme2Design.textSecondary else androidx.compose.ui.graphics.Color(0xFF8B8291))
                        if (!item.iAmOwner && item.status == "pending") {
                            Row {
                                TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.respondGrowth(connection,item.id,true); refresh() }.onFailure { message = it.message ?: "처리 실패" } } }) { Text(appText("공유 수락")) }
                                TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.respondGrowth(connection,item.id,false); refresh() }.onFailure { message = it.message ?: "처리 실패" } } }) { Text(appText("거절")) }
                            }
                        } else if (item.iAmOwner && item.status in listOf("pending", "accepted")) {
                            TextButton(onClick = { scope.launch { runCatching { RelationshipNetworkApi.revokeGrowthShare(connection,item.id); refresh() }.onFailure { message = it.message ?: "공유 철회 실패" } } }) { Text(appText("공유 철회"), fontSize = 12.sp) }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
        Text(message, color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}


@Composable
private fun FriendInboxSection(
    title: String,
    emptyMessage: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFF302747)),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(title, color = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFE7AE), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            if (emptyMessage != null) {
                Text(emptyMessage, color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFF1E8D7), fontSize = 13.sp, lineHeight = 19.sp)
            }
            content()
        }
    }
}

private fun createFriendInboxInviteCard(context: Context, publicId: String): Uri {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val source = BitmapFactory.decodeResource(context.resources, R.drawable.theme2_scene_friends)
    val scale = maxOf(width.toFloat() / source.width, height.toFloat() / source.height)
    val scaledWidth = source.width * scale
    val scaledHeight = source.height * scale
    canvas.drawBitmap(source, null, RectF(
        (width - scaledWidth) / 2f, (height - scaledHeight) / 2f,
        (width + scaledWidth) / 2f, (height + scaledHeight) / 2f
    ), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    source.recycle()
    val overlay = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(145, 39, 31, 55) }
    canvas.drawRoundRect(RectF(58f, 58f, 1022f, 1292f), 48f, 48f, overlay)
    val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 226, 169)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    }
    title.textSize = 72f
    canvas.drawText("작은 초대장을 보냅니다", 540f, 350f, title)
    title.textSize = 58f
    canvas.drawText("나를 알아가는 새로운 방법", 540f, 485f, title)
    body.textSize = 42f
    listOf("성향을 알아보고, 다양한 상황에서", "대화도 연습할 수 있는", "NBTI 종합심리검사를 소개합니다.", "편하게 둘러보고 마음에 들면", "함께 이야기 나눠요.").forEachIndexed { index, line ->
        canvas.drawText(line, 540f, 640f + index * 68f, body)
    }
    title.textSize = 48f
    canvas.drawText("내 친구 아이디", 540f, 1080f, title)
    body.textSize = 46f
    canvas.drawText(publicId.ifBlank { "앱에서 친구 아이디를 확인해 주세요" }, 540f, 1160f, body)
    val directory = File(context.cacheDir, "shared").apply { mkdirs() }
    val imageFile = File(directory, "theme2_friend_inbox_invite.png")
    FileOutputStream(imageFile).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    bitmap.recycle()
    return FileProvider.getUriForFile(context, context.packageName + ".fileprovider", imageFile)
}

@Composable
internal fun FriendRequestsInboxScreen(
    connection: SupabaseConnection,
    modifier: Modifier = Modifier,
    onPendingCountChanged: (Int) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showInviteCard by remember { mutableStateOf(false) }
    var theme2FriendTab by remember { mutableStateOf(0) }
    var theme2ShowAdd by remember { mutableStateOf(false) }
    var myMemberId by remember { mutableStateOf("") }
    var memberIdQuery by remember { mutableStateOf("") }
    var memberSearchResult by remember { mutableStateOf<MemberIdSearchResult?>(null) }
    var memberSearchBusy by remember { mutableStateOf(false) }
    var rows by remember { mutableStateOf<List<NetworkConnection>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("친구 요청을 확인하고 소중한 인연을 연결해 보세요.") }

    suspend fun refresh() {
        val updatedRows = RelationshipNetworkApi.connections(connection)
        rows = updatedRows
        onPendingCountChanged(updatedRows.count { it.status == "pending" && !it.iAmRequester })
    }

    LaunchedEffect(connection.accessToken) {
        busy = true
        try {
            refresh()
            myMemberId = runCatching { RelationshipNetworkApi.myMemberId(connection) }.getOrDefault("")
            message = "친구 요청을 확인하고 소중한 인연을 연결해 보세요."
        } catch (e: Exception) {
            message = e.message ?: "친구 요청을 불러오지 못했어요."
        } finally {
            busy = false
        }
    }

    val incoming = rows.filter { it.status == "pending" && !it.iAmRequester }
    val outgoing = rows.filter { it.status == "pending" && it.iAmRequester }
    val friends = rows.filter { it.status == "accepted" && it.requesterType == "friend" }
    val refreshRequests: () -> Unit = {
        scope.launch {
            busy = true
            try {
                refresh()
                message = "친구 요청함을 새로 확인했어요."
            } catch (e: Exception) {
                message = e.message ?: "새로고침에 실패했어요."
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier.fillMaxSize().background(if (Theme2Design.active) Color.Transparent else Color(0xFF241F33))
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (Theme2Design.active) {
            val labels = listOf("친구 목록 ${friends.size}", "받은 요청 ${incoming.size}", "보낸 요청 ${outgoing.size}")
            Row(
                Modifier.fillMaxWidth().background(Theme2Design.cardSurface, RoundedCornerShape(24.dp)).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                labels.forEachIndexed { index, label ->
                    val selected = theme2FriendTab == index
                    Surface(
                        onClick = { theme2FriendTab = index; theme2ShowAdd = false },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent
                    ) {
                        Box(Modifier.fillMaxSize().background(
                            if(selected) Brush.verticalGradient(listOf(Color(0xFFAF79FC),Color(0xFF7136D1)))
                            else Brush.verticalGradient(listOf(Color(0xFFFFFBFF),Color(0xFFF9F1FA))),RoundedCornerShape(20.dp))
                            .padding(horizontal=3.dp,vertical=9.dp),contentAlignment=Alignment.Center) {
                            Text(label, color = if (selected) Color.White else Theme2Design.textPrimary,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
            }
            if (theme2FriendTab != 0 || friends.isNotEmpty() || busy || theme2ShowAdd) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = refreshRequests, enabled = !busy) {
                    Text(if (busy) "확인 중…" else "새로고침")
                }
                Spacer(Modifier.weight(1f))
                if (theme2ShowAdd || theme2FriendTab != 0 || friends.isNotEmpty()) OutlinedButton(onClick = { theme2ShowAdd = !theme2ShowAdd },
                    shape = RoundedCornerShape(Theme2Design.buttonCornerRadius.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline)) {
                    Text(if (theme2ShowAdd) "친구 추가 닫기" else "친구 추가 +")
                }
            }
            if (message != "친구 요청을 확인하고 소중한 인연을 연결해 보세요.") {
                Text(message, color = Theme2Design.textSecondary, fontSize = 13.sp, lineHeight = 19.sp)
            }
        } else Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFF302747)),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879))
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FriendConnectionVectorArt( Modifier.size(54.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("친구 요청 우편함", color = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFE7AE), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Text("서로의 마음이 닿으면 친구가 될 수 있어요.", color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFD8CFE3), fontSize = 12.sp)
                    }
                }
                Text(message, color = if (Theme2Design.active) Theme2Design.textPrimary else Color(0xFFF1E8D7), fontSize = 12.sp, lineHeight = 18.sp)
                OutlinedButton(
                    onClick = refreshRequests,
                    enabled = !busy,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFE7AE)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879))
                ) {
                    Text(if (busy) "확인 중…" else "새로고침", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!Theme2Design.active || theme2ShowAdd) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFF403653)),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879))
        ) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FriendConnectionVectorArt( Modifier.size(62.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("친구 초대 카드", color = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFE7AE), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("가까운 사람에게 앱을 가볍게 소개해 보세요.", color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFD8CFE3), fontSize = 12.sp)
                    }
                }
                Button(
                    onClick = { showInviteCard = true },
                    enabled = myMemberId.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD995), contentColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFF302747)),
                    shape = RoundedCornerShape(15.dp)
                ) { Text("카카오톡 · 문자 · SNS로 카드 보내기", fontWeight = FontWeight.ExtraBold) }
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFF302747)),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879))
        ) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("친구 아이디로 연결하기", color = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFE7AE), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(
                    value = memberIdQuery,
                    onValueChange = {
                        memberIdQuery = it.uppercase().filter { ch -> ch.isLetterOrDigit() || ch == '-' }.take(16)
                        memberSearchResult = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("친구 아이디") },
                    placeholder = { Text("LOVE-XXXXXXXX") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (Theme2Design.active) Theme2Design.textPrimary else Color.White, unfocusedTextColor = if (Theme2Design.active) Theme2Design.textPrimary else Color.White,
                        focusedContainerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFF403653), unfocusedContainerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFF403653),
                        focusedBorderColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD6A5), unfocusedBorderColor = if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFF827596),
                        focusedLabelColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD6A5), unfocusedLabelColor = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFD8CFE3),
                        cursorColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD6A5)
                    )
                )
                Button(
                    onClick = {
                        scope.launch {
                            memberSearchBusy = true
                            memberSearchResult = null
                            try {
                                memberSearchResult = RelationshipNetworkApi.searchMember(connection, memberIdQuery)
                                message = if (memberSearchResult == null) "해당 아이디의 회원을 찾지 못했어요." else "친구를 찾았어요. 요청을 보낼 수 있습니다."
                            } catch (e: Exception) {
                                message = e.message ?: "친구를 찾지 못했어요."
                            } finally { memberSearchBusy = false }
                        }
                    },
                    enabled = memberIdQuery.isNotBlank() && !memberSearchBusy,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD995), contentColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFF302747)),
                    shape = RoundedCornerShape(14.dp)
                ) { Text(if (memberSearchBusy) "찾는 중…" else "친구 찾기", fontWeight = FontWeight.ExtraBold) }
                memberSearchResult?.let { member ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FriendPortraitVectorArt( Modifier.size(44.dp))
                        Column(Modifier.weight(1f)) {
                            Text(member.nickname.ifBlank { if (Theme2Design.active) "새로운 회원" else "새로운 모험가" }, color = if (Theme2Design.active) Theme2Design.textPrimary else Color.White, fontWeight = FontWeight.Bold)
                            Text(member.publicId, color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFD8CFE3), fontSize = 11.sp)
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    memberSearchBusy = true
                                    try {
                                        RelationshipNetworkApi.requestByMemberId(connection, member.publicId, "friend")
                                        memberSearchResult = null
                                        memberIdQuery = ""
                                        refresh()
                                        message = "친구 요청을 보냈어요."
                                    } catch (e: Exception) {
                                        message = e.message ?: "친구 요청을 보내지 못했어요."
                                    } finally { memberSearchBusy = false }
                                }
                            },
                            enabled = !memberSearchBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD995), contentColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFF302747))
                        ) { Text("친구 요청 보내기") }
                    }
                }
            }
        }

        }
        if (!Theme2Design.active || theme2FriendTab == 1) FriendInboxSection(
            title = "받은 친구 요청  ${incoming.size}",
            emptyMessage = if (incoming.isEmpty()) "아직 도착한 친구 요청이 없어요. 새로운 인연을 천천히 기다려 보세요." else null
        ) {
            incoming.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFF403653)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        FriendPortraitVectorArt( Modifier.size(48.dp))
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(item.nickname.ifBlank { if (Theme2Design.active) "새로운 회원" else "새로운 모험가" }, color = if (Theme2Design.active) Theme2Design.textPrimary else Color.White, fontWeight = FontWeight.Bold)
                            Text("친구가 되고 싶다는 요청을 보냈어요.", color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFD8CFE3), fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TextButton(enabled = !busy, onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        RelationshipNetworkApi.respondConnection(connection, item.id, true, "friend")
                                        refresh()
                                        message = "${item.nickname}님과 친구가 되었어요!"
                                    } catch (e: Exception) {
                                        message = e.message ?: "요청을 수락하지 못했어요."
                                    } finally { busy = false }
                                }
                            }) { Text("수락", color = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD995), fontWeight = FontWeight.Bold) }
                            TextButton(enabled = !busy, onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        RelationshipNetworkApi.respondConnection(connection, item.id, false)
                                        refresh()
                                        message = "친구 요청을 정중히 거절했어요."
                                    } catch (e: Exception) {
                                        message = e.message ?: "요청을 처리하지 못했어요."
                                    } finally { busy = false }
                                }
                            }) { Text("거절", color = if (Theme2Design.active) Theme2Design.textSecondary else Color(0xFFD8CFE3)) }
                        }
                    }
                }
            }
        }

        if (!Theme2Design.active || theme2FriendTab == 2) FriendInboxSection(
            title = "보낸 친구 요청  ${outgoing.size}",
            emptyMessage = if (outgoing.isEmpty()) "보낸 친구 요청이 없습니다." else null
        ) {
            outgoing.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFF403653)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        FriendMessageVectorArt( Modifier.size(42.dp))
                        Text(item.nickname.ifBlank { if (Theme2Design.active) "회원" else "모험가" }, Modifier.weight(1f).padding(start = 10.dp),
                            color = if (Theme2Design.active) Theme2Design.textPrimary else Color.White, fontWeight = FontWeight.SemiBold)
                        TextButton(enabled = !busy, onClick = {
                            scope.launch {
                                busy = true
                                try {
                                    RelationshipNetworkApi.revokeConnection(connection, item.id)
                                    refresh()
                                    message = "보낸 친구 요청을 취소했어요."
                                } catch (e: Exception) {
                                    message = e.message ?: "요청을 취소하지 못했어요."
                                } finally { busy = false }
                            }
                        }) { Text("요청 취소", color = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD995)) }
                    }
                }
            }
        }

        if (Theme2Design.active && theme2FriendTab == 0 && friends.isEmpty() && !busy && !theme2ShowAdd) {
            Column(Modifier.fillMaxWidth().padding(top=38.dp,bottom=16.dp,start=12.dp,end=12.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(13.dp)) {
                Theme2ShowcaseArt("friends",Modifier.fillMaxWidth().height(158.dp),orbit=true)
                Theme2Title("아직 친구가 없어요","함께하는 친구를 추가하고\n함께 NBTI 종합심리검사를 경험해 보세요!")
                Theme2GoldButton("친구 추가하기 +",{theme2ShowAdd=true},Modifier.fillMaxWidth())
                TextButton(onClick=refreshRequests){Text("새로고침",color=Theme2Design.textSecondary)}
            }
        } else if (!Theme2Design.active || (theme2FriendTab == 0 && friends.isNotEmpty())) FriendInboxSection(
            title = "내 친구  ${friends.size}",
            emptyMessage = if (friends.isEmpty()) "아직 친구가 없어요. 인연 탐색에서 첫 친구를 만나 보세요." else null
        ) {
            friends.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.palette.surfaceSoft else Color(0xFF403653)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        FriendConnectionVectorArt( Modifier.size(42.dp))
                        Text(item.nickname.ifBlank { "친구" }, Modifier.weight(1f).padding(start = 10.dp),
                            color = if (Theme2Design.active) Theme2Design.textPrimary else Color.White, fontWeight = FontWeight.SemiBold)
                        Text("친구", color = if (Theme2Design.active) Theme2Design.palette.secondaryInk else Color(0xFFD6E8C9), fontSize = 12.sp)
                    }
                }
            }
        }
        if (busy) {
            LinearProgressIndicator(
                Modifier.fillMaxWidth(),
                color = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFFFFD995),
                trackColor = if (Theme2Design.active) Theme2Design.palette.primarySoft else Color(0xFF51436D)
            )
        }
    }
    if (showInviteCard) {
        AlertDialog(
            onDismissRequest = { showInviteCard = false },
            containerColor = if (Theme2Design.active) Theme2Design.cardSurface else Color(0xFFFFF3DF),
            title = { Text("친구 초대 카드", color = if (Theme2Design.active) Theme2Design.textPrimary else Color(0xFF302747), fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FriendConnectionVectorArt( Modifier.fillMaxWidth().height(138.dp))
                    Text("나를 알아가는 새로운 방법", color = if (Theme2Design.active) Theme2Design.palette.primary else Color(0xFF70445F), fontWeight = FontWeight.Bold)
                    Text("성향을 알아보고 다양한 상황에서 대화도 연습할 수 있는 NBTI 종합심리검사를 소개합니다. 부담 없이 둘러보세요.")
                    Text("내 친구 아이디: ${myMemberId.ifBlank { "불러오는 중" }}", color = if (Theme2Design.active) Theme2Design.textPrimary else Color(0xFF70445F), fontWeight = FontWeight.Bold)
                    Text("공유 메뉴에서 카카오톡, 문자, 원하는 소셜 앱을 선택할 수 있어요.", color = if (Theme2Design.active) Theme2Design.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(onClick = {
                    runCatching {
                        val uri = createFriendInboxInviteCard(context, myMemberId)
                        val invitation = "나를 알아가는 새로운 방법, NBTI 종합심리검사를 소개합니다.\n내 친구 아이디: $myMemberId\n친구 화면에서 아이디를 검색해 연결해 주세요."
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_SUBJECT, "NBTI 종합심리검사 친구 초대")
                            putExtra(Intent.EXTRA_TEXT, invitation)
                            clipData = ClipData.newUri(context.contentResolver, "NBTI 종합심리검사 친구 초대 카드", uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(send, "친구 초대 카드를 보낼 앱 선택"))
                        message = "초대 카드를 보낼 앱을 선택해 주세요."
                    }.onFailure {
                        message = it.message ?: "초대 카드를 만들지 못했어요."
                    }
                    showInviteCard = false
                }) { Text("카드 보내기") }
            },
            dismissButton = { TextButton(onClick = { showInviteCard = false }) { Text("닫기") } }
        )
    }
}
