package com.lovematchai

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import android.net.Uri
import java.io.ByteArrayOutputStream
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

internal object CloudAdminApi {
    private suspend fun rpc(connection: SupabaseConnection, name: String, body: JSONObject = JSONObject()): String =
        withContext(Dispatchers.IO) {
            val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/" + name).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("apikey", connection.anonKey)
                setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }
            try {
                http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val stream = if (code in 200..299) http.inputStream else http.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException(
                    if (response.contains("admin_permission_denied")) "관리자 권한이 없습니다."
                    else "관리자 서버 응답 오류 ($code): " + response.take(180)
                )
                response
            } finally { http.disconnect() }
        }

    suspend fun markAttendance(c: SupabaseConnection) = JSONObject(rpc(c, "mark_daily_attendance"))
    suspend fun dashboard(c: SupabaseConnection) = JSONObject(rpc(c, "admin_dashboard_stats"))
    suspend fun myAdminRole(c: SupabaseConnection): String =
        rpc(c, "get_my_admin_role").trim().trim('"')
            .takeUnless { it.equals("null", ignoreCase = true) }.orEmpty()
    suspend fun listThemes(c: SupabaseConnection): JSONArray = JSONArray(rpc(c, "admin_list_themes"))
    suspend fun activeWorldTheme(c: SupabaseConnection): JSONObject = JSONObject(rpc(c, "get_active_theme"))
    suspend fun updateWorldTheme(c: SupabaseConnection, themeId: String): String =
        rpc(c, "admin_update_world_theme", JSONObject().put("p_theme_id", themeId)).trim().trim('"')
    suspend fun saveTheme(c: SupabaseConnection, themeId: String, displayName: String, description: String, tokens: JSONObject, publish: Boolean = true): String =
        rpc(c, "admin_save_theme", JSONObject()
            .put("p_theme_id", themeId)
            .put("p_display_name", displayName)
            .put("p_description", description)
            .put("p_design_tokens", tokens)
            .put("p_publish", publish)).trim().trim('"')

    suspend fun deleteTheme(c: SupabaseConnection, themeId: String): JSONObject =
        themeAdmin(c, JSONObject().put("action", "delete_theme").put("theme_id", themeId))

    private suspend fun themeAdmin(c: SupabaseConnection, body: JSONObject): JSONObject =
        withContext(Dispatchers.IO) {
            val http = (URL(c.baseUrl.trimEnd('/') + "/functions/v1/theme-admin").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 60000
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
                if (code !in 200..299) error("테마 서버 요청 실패 ($code): " + response.take(180))
                JSONObject(response)
            } finally { http.disconnect() }
        }

    suspend fun uploadThemeImage(c: SupabaseConnection, context: Context, themeId: String, role: String, uri: Uri): String =
        withContext(Dispatchers.IO) {
            require(role in setOf("thumbnail", "logo", "home_background", "screen_background", "icon", "decoration")) { "지원하지 않는 이미지 위치입니다." }
            val mime = context.contentResolver.getType(uri) ?: error("이미지 형식을 확인할 수 없습니다.")
            require(mime in setOf("image/jpeg", "image/png", "image/webp", "image/avif")) { "JPG, PNG, WebP, AVIF 이미지만 업로드할 수 있습니다." }
            val limit = 15 * 1024 * 1024
            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    total += n
                    require(total <= limit) { "이미지는 15MB 이하여야 합니다." }
                    output.write(buffer, 0, n)
                }
                output.toByteArray()
            } ?: error("이미지를 읽을 수 없습니다.")
            require(bytes.isNotEmpty()) { "빈 이미지는 업로드할 수 없습니다." }
            val ticket = themeAdmin(c, JSONObject()
                .put("action", "create_upload_url").put("theme_id", themeId)
                .put("asset_role", role).put("content_type", mime))
            val path = ticket.getString("path")
            require(path.startsWith("themes/$themeId/$role/") && path.split('/').all { it.matches(Regex("[A-Za-z0-9_.-]+")) && it != "." && it != ".." }) { "잘못된 서버 리소스 경로입니다." }
            val uploadUrl = URL(ticket.getString("signed_url"))
            val base = URL(c.baseUrl)
            require(uploadUrl.protocol == "https" && uploadUrl.host == base.host && uploadUrl.port == base.port &&
                uploadUrl.path == "/storage/v1/object/upload/sign/theme-assets/$path") { "잘못된 업로드 주소입니다." }
            val upload = (uploadUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                instanceFollowRedirects = false
                connectTimeout = 20000
                readTimeout = 60000
                setRequestProperty("apikey", c.anonKey)
                setRequestProperty("Content-Type", mime)
                setRequestProperty("Cache-Control", "max-age=3600")
                setFixedLengthStreamingMode(bytes.size)
                doOutput = true
            }
            try {
                upload.outputStream.use { it.write(bytes) }
                if (upload.responseCode !in 200..299) error("이미지 업로드 실패 (${upload.responseCode})")
            } finally { upload.disconnect() }
            rpc(c, "admin_register_theme_asset", JSONObject().put("p_theme_id", themeId)
                .put("p_storage_path", path).put("p_asset_role", role).put("p_content_type", mime)
                .put("p_byte_size", bytes.size))
            path
        }

    suspend fun pointPolicy(c: SupabaseConnection) = JSONObject(rpc(c, "admin_get_point_policy"))
    suspend fun updatePointPolicy(c: SupabaseConnection, adPoints: Int, adLimit: Int, attendancePoints: Int) {
        rpc(c, "admin_update_point_policy", JSONObject().put("p_ad_points", adPoints)
            .put("p_ad_daily_limit", adLimit).put("p_attendance_points", attendancePoints))
    }
    suspend fun searchMembers(c: SupabaseConnection, query: String): JSONArray =
        JSONArray(rpc(c, "admin_search_members", JSONObject().put("p_query", query).put("p_limit", 50)))
    suspend fun reports(c: SupabaseConnection): JSONArray =
        JSONArray(rpc(c, "admin_list_reports", JSONObject().put("p_status", "pending")))
    suspend fun auditLogs(c: SupabaseConnection): JSONArray =
        JSONArray(rpc(c, "admin_list_audit_logs", JSONObject().put("p_limit", 100)))
    suspend fun supportUnreadSummary(c: SupabaseConnection): JSONObject =
        JSONObject(rpc(c, "support_unread_summary"))
    suspend fun announcements(c: SupabaseConnection): JSONArray = JSONArray(rpc(c, "admin_list_announcements"))
    suspend fun saveAnnouncement(c: SupabaseConnection, id: String?, title: String, body: String, category: String, publish: Boolean, pin: Boolean): String {
        return rpc(c, "admin_save_announcement", JSONObject()
            .put("p_id", id ?: JSONObject.NULL)
            .put("p_title", title).put("p_body", body).put("p_category", category)
            .put("p_publish", publish).put("p_pin", pin)).trim().trim('"')
    }
    suspend fun sendAnnouncementPush(c: SupabaseConnection, announcementId: String): JSONObject =
        withContext(Dispatchers.IO) {
            val http = (URL(c.baseUrl.trimEnd('/') + "/functions/v1/send-announcement-push").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 60000
                setRequestProperty("apikey", c.anonKey)
                setRequestProperty("Authorization", "Bearer ${c.accessToken}")
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }
            try {
                http.outputStream.use { it.write(JSONObject().put("announcement_id", announcementId).toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val stream = if (code in 200..299) http.inputStream else http.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("푸시 발송 요청 실패 ($code): " + response.take(160))
                JSONObject(response)
            } finally { http.disconnect() }
        }
    suspend fun deleteAnnouncement(c: SupabaseConnection, id: String) {
        rpc(c, "admin_delete_announcement", JSONObject().put("p_id", id))
    }
    suspend fun supportTickets(c: SupabaseConnection, status: String = "all"): JSONArray =
        JSONArray(rpc(c, "admin_list_support_tickets", JSONObject().put("p_status", status)))
    suspend fun supportMessages(c: SupabaseConnection, id: String): JSONArray =
        JSONArray(rpc(c, "admin_get_support_messages", JSONObject().put("p_ticket_id", id)))
    suspend fun supportReply(c: SupabaseConnection, id: String, body: String) {
        rpc(c, "admin_reply_support_ticket", JSONObject().put("p_ticket_id", id).put("p_body", body))
        SupportPushDispatcher.notifyLatestMessage(c, id)
    }
    suspend fun supportStatus(c: SupabaseConnection, id: String, status: String) {
        rpc(c, "admin_update_support_ticket", JSONObject().put("p_ticket_id", id).put("p_status", status))
    }
    suspend fun resolveReport(c: SupabaseConnection, id: String, status: String, note: String) =
        rpc(c, "admin_resolve_report", JSONObject().put("p_report_id", id).put("p_status", status).put("p_admin_note", note))
    suspend fun adjustPoints(c: SupabaseConnection, userId: String, delta: Int, reason: String): Int {
        val raw = rpc(c, "admin_adjust_points", JSONObject()
            .put("p_user_id", userId).put("p_delta", delta).put("p_reason", reason)
            .put("p_key", "admin:${UUID.randomUUID()}"))
        return raw.trim().toIntOrNull() ?: throw IllegalStateException("포인트 잔액을 확인하지 못했습니다.")
    }
    suspend fun setMemberStatus(c: SupabaseConnection, userId: String, status: String, reason: String) {
        rpc(c, "admin_set_member_status", JSONObject().put("p_user_id", userId).put("p_status", status).put("p_reason", reason))
    }
    suspend fun setRole(c: SupabaseConnection, email: String, role: String, remove: Boolean) {
        rpc(c, "admin_set_role", JSONObject().put("p_email", email).put("p_role", role).put("p_remove", remove))
    }
    suspend fun updateReferralRewards(c: SupabaseConnection, inviter: Int, invitee: Int) {
        rpc(c, "admin_update_referral_rewards", JSONObject()
            .put("p_referrer", inviter).put("p_referred", invitee))
    }
    suspend fun monetizationServices(c: SupabaseConnection): JSONArray =
        JSONArray(rpc(c, "admin_get_monetization_services"))
    suspend fun updateMonetizationService(c: SupabaseConnection, key: String, enabled: Boolean, price: Int) {
        rpc(c, "admin_update_monetization_service", JSONObject()
            .put("p_service_key", key).put("p_enabled", enabled).put("p_price_krw", price))
    }
    suspend fun setAllMonetization(c: SupabaseConnection, enabled: Boolean) {
        rpc(c, "admin_set_all_monetization", JSONObject().put("p_enabled", enabled))
    }
    suspend fun romanticDiscoveryEnabled(c: SupabaseConnection): Boolean =
        rpc(c, "admin_get_romantic_discovery_enabled").trim().trim('"').toBooleanStrictOrNull() ?: false
    suspend fun authProviderSettings(c: SupabaseConnection): JSONArray =
        JSONArray(rpc(c, "admin_get_auth_provider_settings"))
    suspend fun updateAuthProvider(c: SupabaseConnection, provider: String, enabled: Boolean) {
        rpc(c, "admin_update_auth_provider_setting",
            JSONObject().put("p_provider_key", provider).put("p_enabled", enabled))
    }
    suspend fun setRomanticDiscoveryEnabled(c: SupabaseConnection, enabled: Boolean): Boolean =
        rpc(c, "admin_set_romantic_discovery_enabled", JSONObject().put("p_enabled", enabled)).trim().trim('"').toBooleanStrictOrNull() ?: enabled
    suspend fun countrySettings(c: SupabaseConnection): JSONArray =
        JSONArray(rpc(c, "admin_list_country_service_settings"))
    suspend fun updateCountrySettings(c: SupabaseConnection, row: CountryServiceRow) {
        rpc(c, "admin_update_country_service_settings", JSONObject()
            .put("p_country_code", row.code)
            .put("p_enabled", row.enabled)
            .put("p_signup_enabled", row.signupEnabled)
            .put("p_romantic_discovery_enabled", row.romanticDiscoveryEnabled)
            .put("p_ads_enabled", row.adsEnabled)
            .put("p_paid_services_enabled", row.paidServicesEnabled)
            .put("p_maintenance_mode", row.maintenanceMode))
    }
}

internal data class CountryServiceRow(
    val code: String, val name: String, val locale: String,
    val enabled: Boolean, val signupEnabled: Boolean,
    val romanticDiscoveryEnabled: Boolean, val adsEnabled: Boolean,
    val paidServicesEnabled: Boolean, val maintenanceMode: Boolean
)

private data class MonetizationRow(
    val key: String, val title: String, val description: String,
    val enabled: Boolean, val priceKrw: String
)

private data class AuthProviderRow(val key: String, val title: String, val enabled: Boolean)

@Composable
internal fun AdminCenterScreen(connection: SupabaseConnection, modifier: Modifier = Modifier) {
    var page by remember { mutableStateOf("현황") }
    var stats by remember { mutableStateOf<JSONObject?>(null) }
    var members by remember { mutableStateOf<JSONArray?>(null) }
    var reports by remember { mutableStateOf<JSONArray?>(null) }
    var auditLogs by remember { mutableStateOf<JSONArray?>(null) }
    var supportTickets by remember { mutableStateOf<JSONArray?>(null) }
    var announcements by remember { mutableStateOf<JSONArray?>(null) }
    var announcementId by remember { mutableStateOf<String?>(null) }
    var announcementTitle by remember { mutableStateOf("") }
    var announcementBody by remember { mutableStateOf("") }
    var announcementCategory by remember { mutableStateOf("notice") }
    var announcementPublish by remember { mutableStateOf(false) }
    var announcementPin by remember { mutableStateOf(false) }
    var supportUnread by remember { mutableIntStateOf(0) }
    var supportPending by remember { mutableIntStateOf(0) }
    var selectedSupportTicket by remember { mutableStateOf<JSONObject?>(null) }
    var supportMessages by remember { mutableStateOf<JSONArray?>(null) }
    var supportReply by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var selectedMember by remember { mutableStateOf<JSONObject?>(null) }
    var selectedModerationMember by remember { mutableStateOf<JSONObject?>(null) }
    var moderationStatus by remember { mutableStateOf("warned") }
    var moderationReason by remember { mutableStateOf("") }
    var delta by remember { mutableStateOf("100") }
    var reason by remember { mutableStateOf("") }
    var inviterPoints by remember { mutableStateOf("100") }
    var inviteePoints by remember { mutableStateOf("30") }
    var adPoints by remember { mutableStateOf("20") }
    var adLimit by remember { mutableStateOf("10") }
    var attendancePoints by remember { mutableStateOf("10") }
    var adGlobalEnabled by remember { mutableStateOf(false) }
    var adTestMode by remember { mutableStateOf(true) }
    var pointsAdsEnabled by remember { mutableStateOf(true) }
    var reportAdsEnabled by remember { mutableStateOf(true) }
    var pointsAdUnitId by remember { mutableStateOf("ca-app-pub-3940256099942544/5224354917") }
    var reportAdUnitId by remember { mutableStateOf("ca-app-pub-3940256099942544/5224354917") }
    var monetizationRows by remember { mutableStateOf<List<MonetizationRow>>(emptyList()) }
    var countryRows by remember { mutableStateOf<List<CountryServiceRow>>(emptyList()) }
    var romanticDiscoveryEnabled by remember { mutableStateOf(false) }
    var authProviderRows by remember { mutableStateOf<List<AuthProviderRow>>(emptyList()) }
    var themeRows by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var activeThemeId by remember { mutableStateOf(WorldThemeState.DEFAULT_THEME_ID) }
    var editingThemeId by remember { mutableStateOf<String?>(null) }
    var editingThemeName by remember { mutableStateOf("") }
    var editingThemeDescription by remember { mutableStateOf("") }
    var themeTokenJson by remember { mutableStateOf("") }
    var themeAssetJson by remember { mutableStateOf("{}") }
    var newThemeName by remember { mutableStateOf("") }
    var pendingThemeDelete by remember { mutableStateOf<String?>(null) }
    var themeUploadRole by remember { mutableStateOf("home_background") }
    var themeUploadTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    val themeAssetContext = LocalContext.current
    var adminEmail by remember { mutableStateOf("") }
    var adminRole by remember { mutableStateOf("operations_admin") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("운영 데이터를 불러오는 중입니다.") }
    val scope = rememberCoroutineScope()

    suspend fun loadCountryRows() {
        val rows = CloudAdminApi.countrySettings(connection)
        countryRows = (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            CountryServiceRow(
                code = row.optString("country_code"),
                name = row.optString("country_name"),
                locale = row.optString("locale_tag"),
                enabled = row.optBoolean("enabled"),
                signupEnabled = row.optBoolean("signup_enabled"),
                romanticDiscoveryEnabled = row.optBoolean("romantic_discovery_enabled"),
                adsEnabled = row.optBoolean("ads_enabled", true),
                paidServicesEnabled = row.optBoolean("paid_services_enabled"),
                maintenanceMode = row.optBoolean("maintenance_mode")
            )
        }
    }

    suspend fun saveCountryRow(updated: CountryServiceRow) {
        CloudAdminApi.updateCountrySettings(connection, updated)
        loadCountryRows()
        message = "${updated.name} 국가 운영 설정을 저장했습니다."
    }

    suspend fun loadThemeRows() {
        val rows = CloudAdminApi.listThemes(connection)
        themeRows = (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
        val activeTheme = CloudAdminApi.activeWorldTheme(connection)
        activeThemeId = activeTheme.optString("id", WorldThemeState.DEFAULT_THEME_ID)
            .ifBlank { WorldThemeState.DEFAULT_THEME_ID }
        WorldThemeState.applyServerTheme(activeTheme)
    }

    val themeImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val target = themeUploadTarget
        themeUploadTarget = null
        if (uri != null && target != null) {
            scope.launch {
                busy = true
                try {
                    val (id, role) = target
                    // The server publishes asset registrations immediately; never upload into the active theme here.
                    val current = CloudAdminApi.activeWorldTheme(connection).optString("id")
                    require(id != current) { "활성 테마의 리소스는 직접 변경할 수 없습니다. 독립 초안에서 작업해 주세요." }
                    val path = CloudAdminApi.uploadThemeImage(connection, themeAssetContext, id, role, uri)
                    if (editingThemeId == id) {
                        themeAssetJson = JSONObject(themeAssetJson).put(role, path).toString()
                    }
                    loadThemeRows()
                    message = "테마 전용 이미지 업로드 완료. 미리보기 후 게시하고 전체 적용하세요."
                } catch (e: Exception) { message = e.message ?: "테마 이미지 업로드 실패" }
                finally { busy = false }
            }
        }
    }

    suspend fun loadAuthProviderRows() {
        val labels = mapOf("google" to "Google", "kakao" to "카카오", "naver" to "네이버")
        val rows = CloudAdminApi.authProviderSettings(connection)
        authProviderRows = (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            val key = row.optString("provider_key")
            val title = labels[key] ?: return@mapNotNull null
            AuthProviderRow(key, title, row.optBoolean("enabled"))
        }
    }

    suspend fun loadMonetizationRows() {
        val labels = mapOf(
            "ad_free_pass" to ("광고 제거 이용권" to "일반 광고 제거 · 기간형"),
            "premium_report" to ("전문 관계 리포트" to "광고 또는 직접 구매 방식 · 결제 연동 전"),
            "premium_profile" to ("프로필 꾸미기" to "테마·배경·장식 아이템"),
            "advanced_filters" to ("고급 매칭 필터" to "추가 탐색 기준 · 매칭 우선권은 제공하지 않음"),
            "premium_subscription" to ("프리미엄 멤버십" to "선택형 월간 구독"),
            "relationship_coach" to ("AI 관계 성장 코치" to "7일·30일 개인별 관계 성장 계획"),
            "conversation_coach" to ("AI 대화·갈등 해결 도우미" to "상황별 표현과 갈등 대화 가이드"),
            "relationship_journal" to ("관계 성장 기록실" to "상호 동의 기반 공동 기록과 월간 회고"),
            "date_activity_planner" to ("맞춤 데이트·활동 플래너" to "취향·시간·예산을 반영한 활동 제안")
        )
        val rows = CloudAdminApi.monetizationServices(connection)
        monetizationRows = (0 until rows.length()).mapNotNull { index ->
            val row = rows.optJSONObject(index) ?: return@mapNotNull null
            val label = labels[row.optString("service_key")] ?: return@mapNotNull null
            MonetizationRow(row.optString("service_key"), label.first, label.second,
                row.optBoolean("enabled"), row.optInt("price_krw").toString())
        }
    }

    fun refresh() {
        scope.launch {
            busy = true
            try {
                stats = CloudAdminApi.dashboard(connection)
                CloudAdminApi.supportUnreadSummary(connection).let { summary ->
                    supportUnread = summary.optInt("unread_count")
                    supportPending = summary.optInt("pending_count")
                }
                if (page == "회원") members = CloudAdminApi.searchMembers(connection, search)
                if (page == "신고") reports = CloudAdminApi.reports(connection)
                if (page == "활동 기록") auditLogs = CloudAdminApi.auditLogs(connection)
                if (page == "고객센터") supportTickets = CloudAdminApi.supportTickets(connection)
                if (page == "공지사항") announcements = CloudAdminApi.announcements(connection)
                if (page == "유료서비스") loadMonetizationRows()
                if (page == "국가 관리") loadCountryRows()
                if (page == "테마 관리") loadThemeRows()
                if (page == "서비스 설정") {
                    romanticDiscoveryEnabled = CloudAdminApi.romanticDiscoveryEnabled(connection)
                    AppFeatureFlags.updateRomanticDiscoveryEnabled(romanticDiscoveryEnabled)
                    loadAuthProviderRows()
                }
                message = "운영 데이터가 최신 상태입니다."
            } catch (e: Exception) { message = e.message ?: "데이터를 불러오지 못했습니다." }
            finally { busy = false }
        }
    }
    LaunchedEffect(connection.accessToken) {
        busy = true
        try {
            val loadedStats = CloudAdminApi.dashboard(connection)
            stats = loadedStats
            CloudAdminApi.supportUnreadSummary(connection).let { summary ->
                supportUnread = summary.optInt("unread_count")
                supportPending = summary.optInt("pending_count")
            }
            if (loadedStats.optString("admin_role") in listOf("super_admin", "operations_admin")) {
                val policy = CloudAdminApi.pointPolicy(connection)
                adPoints = policy.optString("ad_points", "20")
                adLimit = policy.optString("ad_daily_limit", "10")
                attendancePoints = policy.optString("attendance_points", "10")
                loadMonetizationRows()
                loadCountryRows()
                loadThemeRows()
                val adConfig = AdRuntimeConfigApi.refresh(connection)
                adGlobalEnabled = adConfig.globalEnabled
                adTestMode = adConfig.testMode
                pointsAdsEnabled = adConfig.pointsEnabled
                reportAdsEnabled = adConfig.reportsEnabled
                pointsAdUnitId = adConfig.pointsAdUnitId
                reportAdUnitId = adConfig.reportAdUnitId
                romanticDiscoveryEnabled = CloudAdminApi.romanticDiscoveryEnabled(connection)
                AppFeatureFlags.updateRomanticDiscoveryEnabled(romanticDiscoveryEnabled)
                loadAuthProviderRows()
            }
            message = "운영 데이터가 최신 상태입니다."
        } catch (e: Exception) { message = e.message ?: "관리자 정보를 불러오지 못했습니다." }
        finally { busy = false }
    }

    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Surface(color = LoveUi.RoseSoft, shape = RoundedCornerShape(24.dp)) {
                Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp), modifier = Modifier.size(54.dp)) {
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center) { Text("🌷", style = MaterialTheme.typography.headlineSmall) }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        LoveScreenHeading("CONTROL CENTER", "운영 대시보드", "회원의 안전과 서비스의 성장을 한눈에 관리하세요.")
                        
                        
                        Surface(color = LoveUi.SuccessSoft, shape = RoundedCornerShape(50.dp)) {
                            Text("●  ${stats?.optString("admin_role") ?: "권한 확인 중"}", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = LoveUi.Success, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("현황", "신고", "고객센터", "활동 기록", "광고 설정").plus(if (stats?.optString("admin_role") in listOf("super_admin", "operations_admin")) listOf("회원", "포인트", "공지사항", "유료서비스", "서비스 설정", "국가 관리", "테마 관리") else emptyList()).plus(if (stats?.optString("admin_role") == "super_admin") listOf("권한") else emptyList()).forEach { navItem ->
                    val selected = page == navItem
                    Surface(onClick = {
                        page = navItem
                        if (navItem == "회원" || navItem == "신고" || navItem == "활동 기록" || navItem == "고객센터" || navItem == "공지사항" || navItem == "유료서비스" || navItem == "서비스 설정" || navItem == "국가 관리" || navItem == "테마 관리") { selectedSupportTicket = null; refresh() }
                    }, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else LoveUi.Outline)) {
                        Text(if (navItem == "고객센터" && supportPending > 0) "✉ $navItem  $supportPending" else navItem,
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else Ink.copy(alpha = .78f), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        item {
            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)) {
                Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = if (busy) LoveUi.WarningSoft else LoveUi.SuccessSoft, shape = RoundedCornerShape(50.dp)) {
                        Text(if (busy) "처리 중" else "정상", modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = if (busy) LoveUi.Warning else LoveUi.Success, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(message, color = Ink.copy(alpha = .72f), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 2)
                    TextButton(onClick = { refresh() }, enabled = !busy) { Text("새로고침") }
                }
            }
        }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }

        when (page) {
            "현황" -> {
                val s = stats
                item { Text("서비스 현황", fontWeight = FontWeight.Bold) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminMetric("전체 가입", s?.optString("total_members", "—") ?: "—", Modifier.weight(1f))
                            AdminMetric("오늘 가입", s?.optString("today_signups", "—") ?: "—", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminMetric("최근 24시간 접속", s?.optString("active_24h", "—") ?: "—", Modifier.weight(1f))
                            AdminMetric("오늘 출석", s?.optString("today_attendance", "—") ?: "—", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminMetric("미처리 신고", s?.optString("pending_reports", "—") ?: "—", Modifier.weight(1f))
                            AdminMetric("전체 포인트", s?.optString("total_points", "—") ?: "—", Modifier.weight(1f))
                        }
                    }
                }
                item {
                    Text("권한: ${s?.optString("admin_role") ?: "확인 중"}", color = Rose, fontWeight = FontWeight.Bold)
                    Text("접속 회원은 최근 24시간 로그인 기록 기준입니다. 출석 통계는 출석 체크 기능과 연결된 기록을 집계합니다.", color = Ink.copy(alpha = .62f), style = MaterialTheme.typography.bodySmall)
                }
            }
            "회원" -> {
                item { Text("회원 검색", fontWeight = FontWeight.Bold) }
                item {
                    OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("닉네임 · 이메일 · 회원 UUID") }, singleLine = true)
                    Button(onClick = { refresh() }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("회원 검색") }
                }
                items((0 until (members?.length() ?: 0)).mapNotNull { members?.optJSONObject(it) }) { member ->
                    ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(member.optString("nickname").ifBlank { "닉네임 없음" }, color = Ink, fontWeight = FontWeight.Bold)
                            Text(member.optString("email"), color = Ink.copy(alpha = .7f), style = MaterialTheme.typography.bodySmall)
                            Text("포인트 ${member.optInt("point_balance")}P · 이메일 인증 ${if (member.optBoolean("email_verified")) "완료" else "미완료"}", color = Rose, style = MaterialTheme.typography.bodySmall)
                            val memberStatus = member.optString("moderation_status", "active")
                            Text("회원 상태: " + when (memberStatus) { "warned" -> "주의 안내"; "suspended" -> "이용 제한"; else -> "정상" }, color = if (memberStatus == "suspended") LoveUi.Error else Ink.copy(alpha = .7f), style = MaterialTheme.typography.bodySmall)
                            Text("가입 ${member.optString("created_at").take(10)} · 최근 접속 ${member.optString("last_sign_in_at").take(10).ifBlank { "기록 없음" }}", color = Ink.copy(alpha = .55f), style = MaterialTheme.typography.labelSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { selectedMember = member }) { Text("포인트 조정") }
                                TextButton(onClick = { selectedModerationMember = member; moderationStatus = memberStatus; moderationReason = "" }) { Text("회원 상태 관리") }
                            }
                        }
                    }
                }
                if (members?.length() == 0) item { Text("검색 결과가 없습니다.", color = Ink.copy(alpha = .6f)) }
            }
            "포인트" -> {
                item {
                    Text("추천 보상 정책", fontWeight = FontWeight.Bold)
                    Text("변경한 값은 이후 보상부터 적용됩니다. 이미 지급된 포인트는 소급 변경되지 않습니다.", color = Ink.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                }
                item { OutlinedTextField(value = inviterPoints, onValueChange = { inviterPoints = it.filter(Char::isDigit).take(5) }, label = { Text("추천인 지급 포인트") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = inviteePoints, onValueChange = { inviteePoints = it.filter(Char::isDigit).take(5) }, label = { Text("신규 회원 지급 포인트") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Button(onClick = {
                        scope.launch {
                            busy = true
                            try {
                                CloudAdminApi.updateReferralRewards(connection, inviterPoints.toInt(), inviteePoints.toInt())
                                message = "추천 보상 설정을 저장했습니다."
                            } catch (e: Exception) { message = e.message ?: "설정 저장 실패" }
                            finally { busy = false }
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !busy && inviterPoints.isNotBlank() && inviteePoints.isNotBlank()) { Text("추천 보상 설정 저장") }
                }
                item {
                    Divider()
                    Text("광고·출석 포인트 정책", fontWeight = FontWeight.Bold)
                    Text("광고와 출석 보상은 저장 즉시 이후 적립부터 적용됩니다.", color = Ink.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                }
                item { OutlinedTextField(value = adPoints, onValueChange = { adPoints = it.filter(Char::isDigit).take(4) }, label = { Text("광고 1회 완료 보상") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = adLimit, onValueChange = { adLimit = it.filter(Char::isDigit).take(3) }, label = { Text("1일 광고 적립 횟수 제한") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = attendancePoints, onValueChange = { attendancePoints = it.filter(Char::isDigit).take(4) }, label = { Text("하루 출석 보상") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Button(onClick = {
                        scope.launch {
                            busy = true
                            try {
                                CloudAdminApi.updatePointPolicy(connection, adPoints.toInt(), adLimit.toInt(), attendancePoints.toInt())
                                message = "광고·출석 포인트 정책을 저장했습니다."
                            } catch (e: Exception) { message = e.message ?: "정책 저장 실패" }
                            finally { busy = false }
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !busy && adPoints.isNotBlank() && adLimit.isNotBlank() && attendancePoints.isNotBlank()) { Text("광고·출석 정책 저장") }
                }
                item { Text("회원별 포인트 지급·회수는 회원 검색에서 해당 회원을 선택해 진행합니다. 모든 변경은 관리자 이력에 기록됩니다.", color = Ink.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall) }
            }
            "광고 설정" -> {
                item {
                    ThemeScopedCard(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("광고 운영 설정", color = Ink, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                            Text("전체 광고를 끄면 회원 화면의 광고 진입 메뉴와 광고 해제 안내도 함께 숨겨집니다. 설정은 서버에 저장되어 앱 업데이트 없이 반영됩니다.", color = Ink.copy(alpha = .72f), style = MaterialTheme.typography.bodySmall, lineHeight = 19.sp)
                            @Composable fun adSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Text(label, color = Ink, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                    Switch(checked = checked, onCheckedChange = onChange, enabled = !busy)
                                }
                            }
                            adSwitch("전체 광고 허용", adGlobalEnabled) { adGlobalEnabled = it }
                            adSwitch("테스트 광고 모드", adTestMode) { adTestMode = it }
                            Divider(color = LoveUi.Outline)
                            adSwitch("포인트 적립 광고", pointsAdsEnabled) { pointsAdsEnabled = it }
                            adSwitch("전문 리포트 해제 광고", reportAdsEnabled) { reportAdsEnabled = it }
                            OutlinedTextField(
                                value = pointsAdUnitId, onValueChange = { pointsAdUnitId = it.trim() },
                                modifier = Modifier.fillMaxWidth(), label = { Text("포인트 광고 단위 ID") },
                                singleLine = true, enabled = !busy && !adTestMode
                            )
                            OutlinedTextField(
                                value = reportAdUnitId, onValueChange = { reportAdUnitId = it.trim() },
                                modifier = Modifier.fillMaxWidth(), label = { Text("전문 리포트 광고 단위 ID") },
                                singleLine = true, enabled = !busy && !adTestMode
                            )
                            Surface(color = LoveUi.WarningSoft, shape = RoundedCornerShape(12.dp)) {
                                Text(
                                    if (adTestMode) "테스트 모드에서는 Google 테스트 광고 ID가 사용됩니다. 전체 광고가 OFF이므로 현재 회원에게 광고가 노출되지 않습니다."
                                    else "실제 광고 모드입니다. 본인 AdMob 계정에서 발급한 광고 단위 ID를 입력하고 저장하세요.",
                                    modifier = Modifier.padding(12.dp), color = LoveUi.Warning, style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Button(onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        val saved = AdRuntimeConfigApi.adminUpdate(
                                            connection,
                                            AdRuntimeConfig(
                                                globalEnabled = adGlobalEnabled,
                                                testMode = adTestMode,
                                                pointsEnabled = pointsAdsEnabled,
                                                reportsEnabled = reportAdsEnabled,
                                                pointsAdUnitId = pointsAdUnitId,
                                                reportAdUnitId = reportAdUnitId
                                            )
                                        )
                                        adGlobalEnabled = saved.globalEnabled
                                        adTestMode = saved.testMode
                                        pointsAdsEnabled = saved.pointsEnabled
                                        reportAdsEnabled = saved.reportsEnabled
                                        pointsAdUnitId = saved.pointsAdUnitId
                                        reportAdUnitId = saved.reportAdUnitId
                                        message = if (saved.globalEnabled) "광고 운영 설정을 저장했습니다. 회원 화면에 설정이 반영됩니다."
                                            else "광고 전체 OFF를 저장했습니다. 회원 화면에서 광고 메뉴와 광고 안내가 숨겨집니다."
                                    } catch (e: Exception) { message = e.message ?: "광고 설정 저장 실패" }
                                    finally { busy = false }
                                }
                            }, modifier = Modifier.fillMaxWidth(), enabled = !busy) {
                                Text(if (busy) "저장 중..." else "광고 설정 저장")
                            }
                            OutlinedButton(onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        val loaded = AdRuntimeConfigApi.refresh(connection)
                                        adGlobalEnabled = loaded.globalEnabled
                                        adTestMode = loaded.testMode
                                        pointsAdsEnabled = loaded.pointsEnabled
                                        reportAdsEnabled = loaded.reportsEnabled
                                        pointsAdUnitId = loaded.pointsAdUnitId
                                        reportAdUnitId = loaded.reportAdUnitId
                                        message = "서버 광고 설정을 다시 불러왔습니다."
                                    } catch (e: Exception) { message = e.message ?: "광고 설정 조회 실패" }
                                    finally { busy = false }
                                }
                            }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("서버 설정 새로고침") }
                        }
                    }
                }
            }
            "국가 관리" -> {
                item {
                    Text("국가별 서비스 운영", fontWeight = FontWeight.Bold)
                    Text("국가별 공개·가입·연인 찾기·광고·유료서비스를 독립적으로 제어합니다. 현재 한국만 운영 가능하며, 미국·캐나다·영국·호주·일본·대만은 현지화와 테스트가 끝날 때까지 비공개로 유지합니다.",
                        color = Ink.copy(alpha = .68f), style = MaterialTheme.typography.bodySmall, lineHeight = 19.sp)
                }
                items(countryRows, key = { it.code }) { country ->
                    var draft by remember(country) { mutableStateOf(country) }
                    ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(country.name, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                                    Text("${country.code} · ${country.locale}", color = Ink.copy(alpha = .6f), style = MaterialTheme.typography.labelSmall)
                                }
                                Surface(color = if (draft.enabled && !draft.maintenanceMode) LoveUi.SuccessSoft else LoveUi.WarningSoft,
                                    shape = RoundedCornerShape(50.dp)) {
                                    Text(if (draft.maintenanceMode) "점검 중" else if (draft.enabled) "운영 공개" else "비공개",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        color = if (draft.enabled && !draft.maintenanceMode) LoveUi.Success else LoveUi.Warning,
                                        style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            Divider(color = LoveUi.Outline)
                            @Composable fun settingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Text(label, color = Ink, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = checked, onCheckedChange = onChange, enabled = !busy)
                                }
                            }
                            settingRow("국가 서비스 공개", draft.enabled) { draft = draft.copy(enabled = it) }
                            settingRow("신규 회원가입 허용", draft.signupEnabled) { draft = draft.copy(signupEnabled = it) }
                            settingRow("연인 찾기 공개", draft.romanticDiscoveryEnabled) { draft = draft.copy(romanticDiscoveryEnabled = it) }
                            settingRow("광고 서비스 허용", draft.adsEnabled) { draft = draft.copy(adsEnabled = it) }
                            settingRow("유료서비스 허용", draft.paidServicesEnabled) { draft = draft.copy(paidServicesEnabled = it) }
                            settingRow("점검 모드", draft.maintenanceMode) { draft = draft.copy(maintenanceMode = it) }
                            Button(onClick = {
                                scope.launch {
                                    busy = true
                                    try { saveCountryRow(draft) }
                                    catch (e: Exception) {
                                        message = if (e.message.orEmpty().contains("romantic_discovery_release_safety_gate_incomplete"))
                                            "연인 찾기는 안전 준비가 모두 끝날 때까지 국가별로도 켤 수 없습니다."
                                        else e.message ?: "국가 설정 저장 실패"
                                    }
                                    finally { busy = false }
                                }
                            }, modifier = Modifier.fillMaxWidth(), enabled = !busy && draft != country) {
                                Text("변경사항 저장")
                            }
                            Text("국가 전체를 비공개로 전환하면 신규 가입과 국가별 기능 공개 설정도 함께 차단됩니다. 점검 모드는 별도 운영 공지와 연결할 수 있습니다.",
                                color = Ink.copy(alpha = .62f), style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                        }
                    }
                }
                if (countryRows.isEmpty() && !busy) item { Text("국가 설정을 불러오지 못했습니다. 새로고침을 눌러 주세요.", color = Ink.copy(alpha = .65f)) }
                item {
                    OutlinedButton(onClick = {
                        scope.launch {
                            busy = true
                            try { loadCountryRows(); message = "국가 설정을 새로 불러왔습니다." }
                            catch (e: Exception) { message = e.message ?: "국가 설정 조회 실패" }
                            finally { busy = false }
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("국가 설정 새로고침") }
                }
            }
            "테마 관리" -> {
                item {
                    Text("전체 사용자 테마", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("여기서 활성 테마를 변경하면 서버에 전역 저장되며, 모든 회원의 앱이 다음 동기화 때 같은 테마로 전환됩니다. 회원 개인 설정으로는 변경되지 않습니다.",
                        color = Ink.copy(alpha = .68f), style = MaterialTheme.typography.bodySmall, lineHeight = 19.sp)
                }
                item {
                    ThemeScopedCard(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("독립 테마 만들기", fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = newThemeName,
                                onValueChange = { newThemeName = it.take(60) },
                                label = { Text("새 테마 이름") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !busy
                            )
                            Button(
                                onClick = {
                                    scope.launch {
                                        busy = true
                                        try {
                                            val name = newThemeName.trim()
                                            require(name.isNotBlank()) { "테마 이름을 입력해 주세요." }
                                            val id = CloudAdminApi.saveTheme(connection, "", name, "", JSONObject(), publish = false)
                                            loadThemeRows()
                                            editingThemeId = id
                                            editingThemeName = name
                                            editingThemeDescription = ""
                                            themeTokenJson = "{}"
                                            themeAssetJson = "{}"
                                            newThemeName = ""
                                            message = "독립 테마 초안을 만들었습니다. 기존 전역 테마에는 영향이 없습니다."
                                        } catch (e: Exception) {
                                            message = e.message ?: "테마 생성 실패"
                                        } finally { busy = false }
                                    }
                                },
                                enabled = !busy && newThemeName.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("초안 생성") }
                        }
                    }
                }
                if (themeRows.isEmpty()) item {
                    Text("테마 카탈로그가 비어 있습니다.", color = Ink.copy(alpha = .65f))
                }
                themeRows.forEach { theme ->
                    item {
                        val themeId = theme.optString("id")
                        val isActive = themeId == activeThemeId
                        ThemeScopedCard(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(18.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isActive) MaterialTheme.colorScheme.primary else LoveUi.Outline)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(theme.optString("display_name", themeId), color = Ink, fontWeight = FontWeight.Bold)
                                        Text(themeId, color = Ink.copy(alpha = .55f), style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (isActive) {
                                        Surface(color = LoveUi.SuccessSoft, shape = RoundedCornerShape(50.dp)) {
                                            Text("전체 적용 중", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                color = LoveUi.Success, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text(theme.optString("description"), color = Ink.copy(alpha = .68f), style = MaterialTheme.typography.bodySmall)
                                OutlinedButton(
                                    onClick = {
                                        editingThemeId = themeId
                                        editingThemeName = theme.optString("display_name", themeId)
                                        editingThemeDescription = theme.optString("description")
                                        themeTokenJson = (theme.optJSONObject("design_tokens") ?: JSONObject()).toString(2)
                                        val assetMap = JSONObject()
                                        val assetRows = theme.optJSONArray("assets") ?: JSONArray()
                                        for (assetIndex in 0 until assetRows.length()) {
                                            val asset = assetRows.optJSONObject(assetIndex) ?: continue
                                            val role = asset.optString("role")
                                            val path = asset.optString("path")
                                            if (role.isNotBlank() && path.isNotBlank()) assetMap.put(role, path)
                                        }
                                        themeAssetJson = assetMap.toString()
                                    },
                                    enabled = !busy && theme.optString("lifecycle_status") in setOf("published", "draft"),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (editingThemeId == themeId) "디자인 편집 중" else "독립 디자인 편집") }
                                Text("상태: ${theme.optString("lifecycle_status")} · 리소스: ${theme.optInt("asset_count")}개",
                                    color = Ink.copy(alpha = .58f), style = MaterialTheme.typography.labelSmall)
                                Button(
                                    onClick = {
                                        scope.launch {
                                            busy = true
                                            try {
                                                CloudAdminApi.updateWorldTheme(connection, themeId)
                                                activeThemeId = themeId
                                                loadThemeRows()
                                                message = "${theme.optString("display_name", themeId)} 테마를 전체 사용자에게 적용했습니다."
                                            } catch (e: Exception) {
                                                message = e.message ?: "전체 테마 변경에 실패했습니다."
                                            } finally { busy = false }
                                        }
                                    },
                                    enabled = !busy && !isActive && theme.optString("lifecycle_status") == "published",
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (isActive) "현재 전체 적용 중" else "이 테마를 전체 사용자에게 적용") }
                                if (!isActive && !theme.optBoolean("is_fallback")) {
                                    OutlinedButton(
                                        onClick = { pendingThemeDelete = themeId },
                                        enabled = !busy,
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text(if (theme.optString("lifecycle_status") == "deleting") "서버 삭제 다시 시도" else "테마와 서버 리소스 삭제", color = MaterialTheme.colorScheme.error) }
                                }
                            }
                        }
                    }
                }
                if (pendingThemeDelete != null) item {
                    ThemeScopedAlertDialog(
                        onDismissRequest = { if (!busy) pendingThemeDelete = null },
                        title = { Text("독립 테마 삭제") },
                        text = { Text("이 테마의 서버 이미지 및 리소스도 함께 삭제합니다. 현재 활성 테마와 기본 복구 테마, 사용자 데이터는 삭제하지 않습니다. 되돌릴 수 없습니다.") },
                        confirmButton = {
                            TextButton(onClick = {
                                val id = pendingThemeDelete ?: return@TextButton
                                scope.launch {
                                    busy = true
                                    try {
                                        CloudAdminApi.deleteTheme(connection, id)
                                        ThemePackageCatalog.unregister(id)
                                        if (editingThemeId == id) editingThemeId = null
                                        loadThemeRows()
                                        message = "선택한 테마 및 서버 리소스 삭제 완료"
                                    } catch (e: Exception) {
                                        message = e.message ?: "테마 삭제 실패. 다시 시도해 주세요."
                                        runCatching { loadThemeRows() }
                                    } finally {
                                        pendingThemeDelete = null
                                        busy = false
                                    }
                                }
                            }, enabled = !busy) { Text("서버에서 삭제", color = MaterialTheme.colorScheme.error) }
                        },
                        dismissButton = { TextButton(onClick = { pendingThemeDelete = null }, enabled = !busy) { Text("취소") } }
                    )
                }
                if (editingThemeId != null) item {
                    ThemeScopedCard(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(18.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("테마 디자인 패키지 편집", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text("$editingThemeName · $editingThemeId", color = Ink.copy(alpha = .6f), style = MaterialTheme.typography.labelSmall)
                            OutlinedTextField(
                                value = editingThemeName, onValueChange = { editingThemeName = it.take(60) },
                                label = { Text("테마 이름") }, singleLine = true, modifier = Modifier.fillMaxWidth(), enabled = !busy
                            )
                            OutlinedTextField(
                                value = editingThemeDescription, onValueChange = { editingThemeDescription = it.take(500) },
                                label = { Text("테마 설명") }, modifier = Modifier.fillMaxWidth(), enabled = !busy
                            )
                            Text("테마 전용 이미지", fontWeight = FontWeight.Bold)
                            val assetLabels = listOf(
                                "home_background" to "홈 배경", "screen_background" to "화면 배경",
                                "logo" to "로고", "thumbnail" to "썸네일",
                                "icon" to "아이콘", "decoration" to "장식"
                            )
                            val ownedAssets = runCatching { JSONObject(themeAssetJson) }.getOrDefault(JSONObject())
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                assetLabels.forEach { (role, label) ->
                                    FilterChip(
                                        selected = themeUploadRole == role,
                                        onClick = { themeUploadRole = role },
                                        label = { Text(label) },
                                        enabled = !busy
                                    )
                                }
                            }
                            val assetPath = ownedAssets.optString(themeUploadRole)
                            if (assetPath.isNotBlank()) {
                                Text("등록된 이미지: " + assetPath.substringAfterLast('/'), style = MaterialTheme.typography.bodySmall)
                                coil.compose.AsyncImage(
                                    model = connection.baseUrl.trimEnd('/') + "/storage/v1/object/public/theme-assets/" + assetPath.split('/').joinToString("/") { Uri.encode(it) },
                                    contentDescription = "테마 이미지 미리보기",
                                    modifier = Modifier.fillMaxWidth().height(130.dp),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val id = editingThemeId ?: return@OutlinedButton
                                    themeUploadTarget = id to themeUploadRole
                                    themeImagePicker.launch(arrayOf("image/jpeg", "image/png", "image/webp", "image/avif"))
                                },
                                enabled = !busy && editingThemeId != activeThemeId && themeUploadTarget == null,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("선택한 위치에 이미지 업로드") }
                            if (editingThemeId == activeThemeId) {
                                Text("활성 테마의 이미지가 즉시 바뀌는 것을 방지하기 위해 이미지 업로드는 비활성 테마 또는 초안에서 진행합니다.", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("화면 구성", fontWeight = FontWeight.Bold)
                            Text("레이아웃 샘플은 현재 JSON의 화면 구조만 변경합니다. 미리보기 후 게시하세요.", style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val tokens = JSONObject(themeTokenJson)
                                            tokens.put("structure", JSONObject()
                                                .put("header", "inline")
                                                .put("navigation", "horizontal")
                                                .put("home_order", JSONArray(listOf("profile", "title", "world", "attendance", "premium")))
                                                .put("home_spacing", 0)
                                                .put("backdrop_effect", "default"))
                                            themeTokenJson = tokens.toString(2)
                                        }.onFailure { message = "먼저 JSON 형식을 확인해 주세요." }
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !busy
                                ) { Text("월드 중심") }
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val tokens = JSONObject(themeTokenJson)
                                            tokens.put("structure", JSONObject()
                                                .put("header", "stacked")
                                                .put("navigation", "grid")
                                                .put("home_order", JSONArray(listOf("title", "attendance", "profile", "world", "premium")))
                                                .put("home_spacing", 6)
                                                .put("home_padding", 8)
                                                .put("backdrop_effect", "none"))
                                            themeTokenJson = tokens.toString(2)
                                        }.onFailure { message = "먼저 JSON 형식을 확인해 주세요." }
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !busy
                                ) { Text("대시보드") }
                            }
                            OutlinedTextField(
                                value = themeTokenJson,
                                onValueChange = { themeTokenJson = it },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 10,
                                maxLines = 18,
                                label = { Text("design_tokens JSON") },
                                supportingText = { Text("structure로 화면 배치·간격·메뉴 형태·배경 효과를, palette/typography/spacing/corners로 디자인을 편집합니다. 최대 32KB.") }
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val tokens = JSONObject(themeTokenJson)
                                            val preview = JSONObject()
                                                .put("id", editingThemeId)
                                                .put("display_name", editingThemeName)
                                                .put("description", editingThemeDescription)
                                                .put("design_tokens", tokens)
                                                .put("assets", JSONObject(themeAssetJson))
                                            require(ThemePackageParser.fromServerJson(preview) != null) {
                                                "테마 패키지 구조, 필수 화면 위치, 참조 또는 리소스 경로를 확인해 주세요."
                                            }
                                            WorldThemeState.applyServerTheme(preview)
                                            message = "관리자 기기에서만 디자인 미리보기를 적용했습니다. 서버에는 저장되지 않았습니다."
                                        }.onFailure { message = "JSON 확인 필요: " + (it.message ?: "형식 오류") }
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !busy
                                ) { Text("기기에서 미리보기") }
                                Button(
                                    onClick = {
                                        scope.launch {
                                            busy = true
                                            try {
                                                val tokens = JSONObject(themeTokenJson)
                                                require(themeTokenJson.toByteArray(Charsets.UTF_8).size <= 32768) { "디자인 JSON은 32KB 이하여야 합니다." }
                                                val validation = JSONObject()
                                                    .put("id", editingThemeId)
                                                    .put("display_name", editingThemeName)
                                                    .put("description", editingThemeDescription)
                                                    .put("design_tokens", tokens)
                                                    .put("assets", JSONObject(themeAssetJson))
                                                require(ThemePackageParser.fromServerJson(validation) != null) {
                                                    "테마 패키지 구조, 필수 화면 위치, 참조 또는 리소스 경로를 확인해 주세요."
                                                }
                                                val wasGloballyActive = editingThemeId == activeThemeId
                                                CloudAdminApi.saveTheme(connection, editingThemeId!!, editingThemeName, editingThemeDescription, tokens)
                                                loadThemeRows()
                                                editingThemeId = null
                                                message = if (wasGloballyActive) {
                                                    "활성 테마 디자인을 게시했습니다. 전체 사용자는 다음 동기화 때 업데이트됩니다."
                                                } else {
                                                    "테마 디자인을 게시했습니다. 전체 사용자에게 적용하려면 이 테마를 전역 활성 테마로 선택해야 합니다."
                                                }
                                            } catch (e: Exception) {
                                                message = e.message ?: "테마 디자인 저장에 실패했습니다."
                                            } finally { busy = false }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !busy
                                ) { Text("전체 게시") }
                            }
                            if (themeRows.any { it.optString("id") == editingThemeId && it.optString("lifecycle_status") == "draft" }) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            busy = true
                                            try {
                                                val id = checkNotNull(editingThemeId)
                                                val tokens = JSONObject(themeTokenJson)
                                                val validation = JSONObject().put("id", id)
                                                    .put("display_name", editingThemeName).put("description", editingThemeDescription)
                                                    .put("design_tokens", tokens).put("assets", JSONObject(themeAssetJson))
                                                require(ThemePackageParser.fromServerJson(validation) != null) { "테마 패키지 구조를 확인해 주세요." }
                                                CloudAdminApi.saveTheme(connection, id, editingThemeName, editingThemeDescription, tokens, publish = false)
                                                loadThemeRows()
                                                message = "독립 테마 초안을 저장했습니다. 전체 적용되지 않았습니다."
                                            } catch (e: Exception) { message = e.message ?: "초안 저장 실패" }
                                            finally { busy = false }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(), enabled = !busy
                                ) { Text("초안만 저장") }
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        editingThemeId = null
                                        busy = true
                                        try { loadThemeRows() }
                                        catch (e: Exception) { message = e.message ?: "서버 테마 복원에 실패했습니다." }
                                        finally { busy = false }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !busy
                            ) { Text("편집 닫기 및 서버 테마 복원") }
                        }
                    }
                }
                item {
                    OutlinedButton(onClick = {
                        scope.launch {
                            busy = true
                            try { loadThemeRows(); message = "전역 테마 설정을 새로 불러왔습니다." }
                            catch (e: Exception) { message = e.message ?: "테마 설정 조회 실패" }
                            finally { busy = false }
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("테마 목록 새로고침") }
                }
            }
            "서비스 설정" -> {
                item {
                    Text("서비스 노출 제어", fontWeight = FontWeight.Bold)
                    Text("한국 출시에서는 OFF로 유지합니다. 다시 공개하려면 성인 연령 확인, 커뮤니티 안전 기준, 신고·모더레이션, 아동 안전 담당자, Play 미성년자 접근 제한, 법무 검토가 모두 완료되어야 하며 서버가 미완료 상태의 ON 전환을 거부합니다.", color = Ink.copy(alpha = .68f), style = MaterialTheme.typography.bodySmall, lineHeight = 19.sp)
                }
                item {
                    ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)) {
                        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("연인 찾기", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                                    Text(if (romanticDiscoveryEnabled) "서비스 공개 중 · 회원별 동의가 있어야 검색 대상이 됩니다."
                                        else "전체 비공개 · 사용자 화면에서 기능이 완전히 숨겨집니다.",
                                        color = if (romanticDiscoveryEnabled) LoveUi.Success else LoveUi.MutedSoft,
                                        style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(checked = romanticDiscoveryEnabled, enabled = !busy, onCheckedChange = { enabled ->
                                    scope.launch {
                                        busy = true
                                        try {
                                            CloudAdminApi.setRomanticDiscoveryEnabled(connection, enabled)
                                            romanticDiscoveryEnabled = enabled
                                            AppFeatureFlags.updateRomanticDiscoveryEnabled(enabled)
                                            message = if (enabled) "연인 찾기를 다시 공개했습니다. 기존 회원의 개별 동의 설정은 그대로 유지됩니다."
                                                else "연인 찾기를 전체 비공개로 전환했습니다. 회원 화면과 서버 탐색·자동 매칭이 차단됩니다."
                                        } catch (e: Exception) {
                                            message = if (e.message.orEmpty().contains("romantic_discovery_release_safety_gate_incomplete"))
                                                "연인 찾기는 아직 다시 공개할 수 없습니다. 연령 확인·안전 기준·신고 대응·담당자·Play 설정·법무 검토를 모두 완료한 뒤 진행해 주세요."
                                            else e.message ?: "서비스 설정을 저장하지 못했습니다."
                                        }
                                        finally { busy = false }
                                    }
                                })
                            }
                            Divider(color = LoveUi.Outline)
                            Text("관리자 OFF는 회원 개인의 동의 기록을 삭제하지 않습니다. 다시 ON으로 바꾸면 이전에 직접 동의한 회원에게만 기능이 다시 표시되며, 동의하지 않은 회원은 계속 검색되지 않습니다.",
                                color = Ink.copy(alpha = .72f), style = MaterialTheme.typography.bodySmall, lineHeight = 19.sp)
                        }
                    }
                }
                item {
                    ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)) {
                        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("소셜 로그인 공개 설정", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Text("각 로그인 제공자를 회원가입 화면에서 독립적으로 켜고 끌 수 있습니다. OFF로 바꾸면 앱에서 해당 로그인 진입을 숨기고, 다시 켜기 전까지 사용하지 않습니다.",
                                color = Ink.copy(alpha = .7f), style = MaterialTheme.typography.bodySmall, lineHeight = 19.sp)
                            authProviderRows.forEach { provider ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(provider.title, color = Ink, fontWeight = FontWeight.Bold)
                                        Text(if (provider.enabled) "회원가입 화면 공개 ON" else "회원가입 화면 공개 OFF",
                                            color = if (provider.enabled) LoveUi.Success else LoveUi.MutedSoft,
                                            style = MaterialTheme.typography.labelSmall)
                                    }
                                    Switch(checked = provider.enabled, enabled = !busy, onCheckedChange = { enabled ->
                                        scope.launch {
                                            busy = true
                                            try {
                                                CloudAdminApi.updateAuthProvider(connection, provider.key, enabled)
                                                loadAuthProviderRows()
                                                message = "${provider.title} 소셜 로그인 공개 설정을 ${if (enabled) "ON" else "OFF"}으로 저장했습니다."
                                            } catch (e: Exception) {
                                                message = e.message ?: "소셜 로그인 설정을 저장하지 못했습니다."
                                            } finally { busy = false }
                                        }
                                    })
                                }
                            }
                            if (authProviderRows.isEmpty()) {
                                Text("소셜 로그인 설정을 불러오지 못했습니다. 새로고침을 눌러 주세요.",
                                    color = LoveUi.Warning, style = MaterialTheme.typography.bodySmall)
                            }
                            Divider(color = LoveUi.Outline)
                            Text("참고: 이 스위치는 LOVE MATCH AI 앱 내부의 로그인 노출 제어입니다. 실제 Google·카카오·네이버 인증 제공자 연결과 서버 측 OAuth 비활성화는 별도 설정이 필요합니다.",
                                color = LoveUi.Warning, style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                        }
                    }
                }
            }
            "유료서비스" -> {
                item {
                    Text("유료서비스 운영 설정", fontWeight = FontWeight.Bold)
                    Text("유료 기능은 미리 준비하되 초기 출시에서는 모두 OFF로 유지합니다. OFF 상태에서는 회원에게 구매 안내를 노출하지 않습니다.", color = Ink.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            scope.launch {
                                busy = true
                                try {
                                    CloudAdminApi.setAllMonetization(connection, false)
                                    loadMonetizationRows()
                                    message = "모든 유료서비스를 OFF로 전환했습니다."
                                } catch (e: Exception) { message = e.message ?: "전체 OFF 실패" }
                                finally { busy = false }
                            }
                        }, modifier = Modifier.weight(1f), enabled = !busy) { Text("전체 OFF") }
                        Button(onClick = {
                            scope.launch {
                                busy = true
                                try {
                                    CloudAdminApi.setAllMonetization(connection, true)
                                    loadMonetizationRows()
                                    message = "전체 ON 설정을 저장했습니다. 실제 결제 연동 전에는 판매를 시작하지 마세요."
                                } catch (e: Exception) { message = e.message ?: "전체 ON 실패" }
                                finally { busy = false }
                            }
                        }, modifier = Modifier.weight(1f), enabled = !busy) { Text("전체 ON") }
                    }
                }
                items(monetizationRows, key = { it.key }) { service ->
                    var priceText by remember(service.key, service.priceKrw) { mutableStateOf(service.priceKrw) }
                    ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(service.title, color = Ink, fontWeight = FontWeight.Bold)
                                    Text(service.description, color = Ink.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(checked = service.enabled, onCheckedChange = { value ->
                                    scope.launch {
                                        busy = true
                                        try {
                                            CloudAdminApi.updateMonetizationService(connection, service.key, value, priceText.toIntOrNull() ?: 0)
                                            loadMonetizationRows()
                                            message = "${service.title} ${if (value) "ON" else "OFF"} 저장 완료"
                                        } catch (e: Exception) { message = e.message ?: "설정 저장 실패" }
                                        finally { busy = false }
                                    }
                                }, enabled = !busy && priceText.toIntOrNull()?.let { it in 0..10000000 } == true)
                            }
                            OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter(Char::isDigit).take(8) },
                                modifier = Modifier.fillMaxWidth(), label = { Text("회원 판매 가격 (원)") },
                                supportingText = { Text("0원은 가격 미설정 상태입니다. 실제 판매 전 Google Play 가격과 동일하게 맞춰 주세요.") },
                                singleLine = true)
                            Text(
                                "회원 화면 표시 미리보기: " + (priceText.toIntOrNull()?.takeIf { it > 0 }?.let { String.format("%,d원", it) } ?: "가격 미설정"),
                                color = LoveUi.RoseDark, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold
                            )
                            OutlinedButton(onClick = {
                                scope.launch {
                                    val parsedPrice = priceText.toIntOrNull()
                                    if (parsedPrice == null || parsedPrice !in 0..10000000) {
                                        message = "가격은 0원부터 10,000,000원 사이의 숫자로 입력해 주세요."
                                        return@launch
                                    }
                                    busy = true
                                    try {
                                        CloudAdminApi.updateMonetizationService(connection, service.key, service.enabled, parsedPrice)
                                        loadMonetizationRows()
                                        message = "${service.title} 판매 가격을 저장했습니다."
                                    } catch (e: Exception) { message = e.message ?: "가격 저장 실패" }
                                    finally { busy = false }
                                }
                            }, enabled = !busy && priceText.toIntOrNull()?.let { it in 0..10000000 } == true) { Text("가격 저장") }
                        }
                    }
                }
                item {
                    Surface(color = LoveUi.WarningSoft, shape = RoundedCornerShape(14.dp)) {
                        Text("중요: 이 설정은 유료상품의 노출·판매 준비 상태와 예정 가격을 관리합니다. Google Play 결제 상품 등록, 구매 토큰 서버 검증, 환불·취소 처리가 완료되기 전에는 실제 결제를 활성화하지 마세요. 기존 광고 보상과 쪽지 포인트 정책은 별도로 유지됩니다.", modifier = Modifier.padding(13.dp), color = LoveUi.Warning, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            "권한" -> {
                item {
                    Text("관리자 권한 관리", fontWeight = FontWeight.Bold)
                    Text("최고관리자만 권한을 부여하거나 회수할 수 있습니다. 이메일은 이미 가입된 계정과 정확히 일치해야 합니다.", color = Ink.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                }
                item { OutlinedTextField(value = adminEmail, onValueChange = { adminEmail = it.trim().take(254) }, label = { Text("가입된 회원 이메일") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("operations_admin" to "운영관리자", "moderator" to "신고담당자", "super_admin" to "최고관리자").forEach { (value,label) ->
                            FilterChip(selected = adminRole == value, onClick = { adminRole = value }, label = { Text(label) })
                        }
                    }
                }
                item {
                    Button(onClick = {
                        scope.launch {
                            busy = true
                            try { CloudAdminApi.setRole(connection, adminEmail, adminRole, false); message = "관리자 권한을 부여했습니다."; adminEmail = "" }
                            catch (e: Exception) { message = e.message ?: "권한 부여 실패" }
                            finally { busy = false }
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !busy && adminEmail.contains("@")) { Text("권한 부여 / 변경") }
                }
                item {
                    OutlinedButton(onClick = {
                        scope.launch {
                            busy = true
                            try { CloudAdminApi.setRole(connection, adminEmail, "", true); message = "관리자 권한을 회수했습니다."; adminEmail = "" }
                            catch (e: Exception) { message = e.message ?: "권한 회수 실패" }
                            finally { busy = false }
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !busy && adminEmail.contains("@")) { Text("관리자 권한 회수") }
                }
            }
            "고객센터" -> {
                if (selectedSupportTicket == null) {
                    item {
                        Text("회원 고객센터 문의", fontWeight = FontWeight.Bold)
                        Text("회원이 고객센터에 접수한 문의만 표시됩니다. 회원 간 사적인 쪽지는 열람하지 않습니다.", color = Ink.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                        Text("미답변 문의 ${supportPending}건 · 확인하지 않은 새 메시지 ${supportUnread}건", color = Rose, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    }
                    items((0 until (supportTickets?.length() ?: 0)).mapNotNull { supportTickets?.optJSONObject(it) }) { ticket ->
                        ThemeScopedCard(onClick = {
                            selectedSupportTicket = ticket
                            scope.launch {
                                busy = true
                                try {
                                    supportMessages = CloudAdminApi.supportMessages(connection, ticket.optString("id"))
                                    supportTickets = CloudAdminApi.supportTickets(connection)
                                    supportUnread = CloudAdminApi.supportUnreadSummary(connection).optInt("unread_count")
                                }
                                catch (e: Exception) { message = e.message ?: "문의 내용을 불러오지 못했습니다." }
                                finally { busy = false }
                            }
                        }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(ticket.optString("subject"), color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(when(ticket.optString("status")) { "answered" -> "답변 완료"; "closed" -> "종료"; else -> "접수" }, color = Rose, style = MaterialTheme.typography.labelSmall)
                                }
                                Text("${ticket.optString("nickname").ifBlank { "회원" }} · ${ticket.optString("email")}", color = Ink.copy(alpha = .7f), style = MaterialTheme.typography.bodySmall)
                                Text("유형: " + when(ticket.optString("category")) { "account" -> "계정"; "points" -> "포인트"; "matching" -> "매칭"; "report" -> "신고"; "safety" -> "안전"; "payment" -> "결제"; else -> "일반" }, color = Ink.copy(alpha=.6f), style = MaterialTheme.typography.labelSmall)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ticket.optString("last_message_at").replace("T"," ").take(16), color = Ink.copy(alpha=.5f), style = MaterialTheme.typography.labelSmall)
                                    if (ticket.optInt("unread_count") > 0) Text("미확인 ${ticket.optInt("unread_count")}건", color = Rose, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    if (supportTickets?.length() == 0) item { Text("접수된 문의가 없습니다.", color = Ink.copy(alpha = .6f)) }
                } else {
                    item {
                        TextButton(onClick = { selectedSupportTicket = null; refresh() }) { Text("← 문의 목록") }
                        Text(selectedSupportTicket?.optString("subject").orEmpty(), color = Ink, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("${selectedSupportTicket?.optString("nickname")} · ${selectedSupportTicket?.optString("email")}", color = Ink.copy(alpha=.65f), style = MaterialTheme.typography.bodySmall)
                    }
                    items((0 until (supportMessages?.length() ?: 0)).mapNotNull { supportMessages?.optJSONObject(it) }) { msg ->
                        val fromAdmin = msg.optString("sender_role") == "admin"
                        ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = if (fromAdmin) LoveUi.RoseSoft else Color.White), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(if (fromAdmin) "관리자 답변" else "회원 문의", color = Rose, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                Text(msg.optString("body"), color = Ink)
                                Text(msg.optString("created_at").replace("T"," ").take(16), color = Ink.copy(alpha=.5f), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    if (selectedSupportTicket?.optString("status") != "closed") {
                        item {
                            OutlinedTextField(value = supportReply, onValueChange = { supportReply = it.take(3000) }, modifier = Modifier.fillMaxWidth(), label = { Text("회원에게 답변") }, minLines = 3)
                            Button(onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        CloudAdminApi.supportReply(connection, selectedSupportTicket!!.optString("id"), supportReply.trim())
                                        supportReply = ""
                                        supportMessages = CloudAdminApi.supportMessages(connection, selectedSupportTicket!!.optString("id"))
                                        supportTickets = CloudAdminApi.supportTickets(connection)
                                        supportUnread = CloudAdminApi.supportUnreadSummary(connection).optInt("unread_count")
                                        message = "답변을 전송했습니다."
                                    } catch (e: Exception) { message = e.message ?: "답변 전송 실패" }
                                    finally { busy = false }
                                }
                            }, modifier = Modifier.fillMaxWidth(), enabled = !busy && supportReply.trim().isNotEmpty()) { Text("답변 보내기") }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        val next = if (selectedSupportTicket?.optString("status") == "closed") "open" else "closed"
                                        CloudAdminApi.supportStatus(connection, selectedSupportTicket!!.optString("id"), next)
                                        supportTickets = CloudAdminApi.supportTickets(connection)
                                        selectedSupportTicket = supportTickets?.let { arr -> (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }.firstOrNull { it.optString("id") == selectedSupportTicket?.optString("id") } }
                                        message = if (next == "closed") "문의를 종료했습니다." else "문의를 다시 열었습니다."
                                    } catch (e: Exception) { message = e.message ?: "상태 변경 실패" }
                                    finally { busy = false }
                                }
                            }, enabled = !busy) { Text(if (selectedSupportTicket?.optString("status") == "closed") "문의 다시 열기" else "문의 종료") }
                            TextButton(onClick = { selectedSupportTicket = null; refresh() }) { Text("목록으로") }
                        }
                    }
                }
            }
            "공지사항" -> {
                item {
                    Text("공지사항 관리", fontWeight = FontWeight.Bold)
                    Text("회원에게 전달할 소식과 점검 안내를 작성하고 게시 상태를 관리합니다.", color = Ink.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                }
                item {
                    OutlinedTextField(value = announcementTitle, onValueChange = { announcementTitle = it.take(100) }, label = { Text("공지 제목 (최대 100자)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
                item {
                    OutlinedTextField(value = announcementBody, onValueChange = { announcementBody = it.take(5000) }, label = { Text("공지 내용") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("notice" to "일반", "update" to "업데이트", "event" to "이벤트", "maintenance" to "점검").forEach { (v, label) ->
                            FilterChip(selected = announcementCategory == v, onClick = { announcementCategory = v }, label = { Text(label) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row { Checkbox(checked = announcementPublish, onCheckedChange = { announcementPublish = it }); Text("즉시 게시", modifier = Modifier.padding(top = 12.dp)) }
                        Row { Checkbox(checked = announcementPin, onCheckedChange = { announcementPin = it }); Text("상단 고정", modifier = Modifier.padding(top = 12.dp)) }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            scope.launch {
                                busy = true
                                try {
                                    val savedId = CloudAdminApi.saveAnnouncement(connection, announcementId, announcementTitle.trim(), announcementBody.trim(), announcementCategory, announcementPublish, announcementPin)
                                    var pushMessage = ""
                                    if (announcementPublish) {
                                        try {
                                            val push = CloudAdminApi.sendAnnouncementPush(connection, savedId)
                                            pushMessage = when {
                                                push.optBoolean("already_dispatched") -> " 푸시 알림은 이미 발송 처리된 공지입니다."
                                                push.optInt("sent") > 0 -> " 회원 기기 ${push.optInt("sent")}대에 푸시 알림을 보냈습니다."
                                                push.optString("reason") == "no_registered_devices" -> " 등록된 알림 기기가 없어 앱 공지로 게시했습니다."
                                                else -> " 푸시 발송 결과: 성공 ${push.optInt("sent")}대, 실패 ${push.optInt("failed")}대."
                                            }
                                        } catch (pushError: Exception) {
                                            pushMessage = " 공지는 저장됐지만 푸시 발송은 실패했습니다. 다시 게시 저장하면 재시도할 수 있습니다."
                                        }
                                    }
                                    announcementId = null; announcementTitle = ""; announcementBody = ""; announcementCategory = "notice"; announcementPublish = false; announcementPin = false
                                    announcements = CloudAdminApi.announcements(connection)
                                    message = "공지사항을 저장했습니다." + pushMessage
                                } catch (e: Exception) { message = e.message ?: "공지 저장 실패" }
                                finally { busy = false }
                            }
                        }, enabled = !busy && announcementTitle.trim().length >= 2 && announcementBody.trim().isNotEmpty()) { Text(if (announcementId == null) "공지 저장" else "공지 수정 저장") }
                        if (announcementId != null) OutlinedButton(onClick = { announcementId = null; announcementTitle = ""; announcementBody = ""; announcementPublish = false; announcementPin = false }) { Text("작성 취소") }
                    }
                }
                item { Text("등록된 공지", fontWeight = FontWeight.Bold) }
                items((0 until (announcements?.length() ?: 0)).mapNotNull { announcements?.optJSONObject(it) }) { notice ->
                    ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(notice.optString("title"), color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(if (notice.optBoolean("is_published")) "게시 중" else "임시저장", color = Rose, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(when(notice.optString("category")) { "update" -> "업데이트"; "event" -> "이벤트"; "maintenance" -> "점검"; else -> "일반 공지" } + if (notice.optBoolean("is_pinned")) " · 상단 고정" else "", color = Ink.copy(alpha = .6f), style = MaterialTheme.typography.labelSmall)
                            Text(notice.optString("body"), color = Ink.copy(alpha = .78f), maxLines = 3, style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    announcementId = notice.optString("id")
                                    announcementTitle = notice.optString("title")
                                    announcementBody = notice.optString("body")
                                    announcementCategory = notice.optString("category", "notice")
                                    announcementPublish = notice.optBoolean("is_published")
                                    announcementPin = notice.optBoolean("is_pinned")
                                }) { Text("수정") }
                                TextButton(onClick = {
                                    scope.launch {
                                        busy = true
                                        try { CloudAdminApi.deleteAnnouncement(connection, notice.optString("id")); announcements = CloudAdminApi.announcements(connection); message = "공지를 삭제했습니다." }
                                        catch (e: Exception) { message = e.message ?: "공지 삭제 실패" }
                                        finally { busy = false }
                                    }
                                }, enabled = !busy) { Text("삭제") }
                            }
                        }
                    }
                }
                if (announcements?.length() == 0) item { Text("등록된 공지가 없습니다.", color = Ink.copy(alpha = .6f)) }
            }
            "활동 기록" -> {
                item {
                    Text("관리자 활동 기록", fontWeight = FontWeight.Bold)
                    Text("포인트 조정과 신고 처리, 권한 변경 등 관리자 작업을 최신순으로 확인합니다.", color = Ink.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                }
                items((0 until (auditLogs?.length() ?: 0)).mapNotNull { auditLogs?.optJSONObject(it) }) { log ->
                    val action = when (log.optString("action")) {
                        "point_adjustment" -> "포인트 조정"
                        "admin_role_assigned" -> "관리자 권한 부여"
                        "admin_role_removed" -> "관리자 권한 회수"
                        "report_resolved" -> "신고 처리"
                        "member_status_changed" -> "회원 상태 변경"
                        "support_ticket_replied" -> "고객센터 답변"
                        "support_ticket_status_changed" -> "고객센터 문의 상태 변경"
                        else -> log.optString("action").ifBlank { "관리자 작업" }
                    }
                    ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(action, color = Rose, fontWeight = FontWeight.Bold)
                            Text("작업자: ${log.optString("actor_label")} · 대상: ${log.optString("target_label").ifBlank { "전체" }}", color = Ink, style = MaterialTheme.typography.bodySmall)
                            Text(log.optJSONObject("details")?.toString()?.take(220) ?: "상세 내용 없음", color = Ink.copy(alpha = .72f), style = MaterialTheme.typography.bodySmall)
                            Text(log.optString("created_at").replace("T", " ").take(19), color = Ink.copy(alpha = .5f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (auditLogs?.length() == 0) item { Text("기록된 관리자 활동이 없습니다.", color = Ink.copy(alpha = .6f)) }
            }
            "신고" -> {
                item { Text("미처리 회원 신고", fontWeight = FontWeight.Bold) }
                items((0 until (reports?.length() ?: 0)).mapNotNull { reports?.optJSONObject(it) }) { report ->
                    ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${report.optString("reason")} · ${report.optString("status")}", color = Rose, fontWeight = FontWeight.Bold)
                            Text("신고자: ${report.optString("reporter_nickname")} / 대상: ${report.optString("reported_nickname")}", color = Ink, style = MaterialTheme.typography.bodySmall)
                            Text(report.optString("details"), color = Ink.copy(alpha = .75f), style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    scope.launch { runCatching { CloudAdminApi.resolveReport(connection, report.optString("id"), "reviewed", "검토 완료"); refresh() }.onFailure { message = it.message ?: "처리 실패" } }
                                }) { Text("검토 완료") }
                                TextButton(onClick = {
                                    scope.launch { runCatching { CloudAdminApi.resolveReport(connection, report.optString("id"), "actioned", "운영 조치 완료"); refresh() }.onFailure { message = it.message ?: "처리 실패" } }
                                }) { Text("조치 완료") }
                                TextButton(onClick = {
                                    scope.launch { runCatching { CloudAdminApi.resolveReport(connection, report.optString("id"), "dismissed", "신고 기각"); refresh() }.onFailure { message = it.message ?: "처리 실패" } }
                                }) { Text("기각") }
                            }
                        }
                    }
                }
                if (reports?.length() == 0) item { Text("현재 미처리 신고가 없습니다.", color = Ink.copy(alpha = .6f)) }
            }
        }
    }

    selectedModerationMember?.let { member ->
        ThemeScopedAlertDialog(
            onDismissRequest = { selectedModerationMember = null },
            title = { Text("회원 상태 관리") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(member.optString("nickname").ifBlank { member.optString("email") })
                    Text("정상: 제한 해제 · 주의 안내: 경고 이력 · 이용 제한: 프로필 비노출 및 쪽지 차단", color = Ink.copy(alpha = .7f), style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("active" to "정상", "warned" to "주의 안내", "suspended" to "이용 제한").forEach { (value,label) ->
                            FilterChip(selected = moderationStatus == value, onClick = { moderationStatus = value }, label = { Text(label) })
                        }
                    }
                    OutlinedTextField(value = moderationReason, onValueChange = { moderationReason = it.take(500) }, label = { Text("처리 사유 (3자 이상)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        busy = true
                        try {
                            CloudAdminApi.setMemberStatus(connection, member.optString("id"), moderationStatus, moderationReason)
                            message = "회원 상태를 변경하고 관리자 기록에 저장했습니다."
                            selectedModerationMember = null
                            members = CloudAdminApi.searchMembers(connection, search)
                        } catch (e: Exception) { message = e.message ?: "회원 상태 변경 실패" }
                        finally { busy = false }
                    }
                }, enabled = !busy && moderationReason.trim().length >= 3) { Text("상태 적용") }
            },
            dismissButton = { TextButton(onClick = { selectedModerationMember = null }) { Text("취소") } }
        )
    }

    selectedMember?.let { member ->
        ThemeScopedAlertDialog(
            onDismissRequest = { selectedMember = null },
            title = { Text("회원 포인트 조정") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(member.optString("nickname").ifBlank { member.optString("email") })
                    OutlinedTextField(value = delta, onValueChange = { delta = it.filter { c -> c.isDigit() || c == '-' }.take(7) }, label = { Text("변경량 (+지급 / -회수)") }, singleLine = true)
                    OutlinedTextField(value = reason, onValueChange = { reason = it.take(300) }, label = { Text("사유") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        busy = true
                        try {
                            val newBalance = CloudAdminApi.adjustPoints(connection, member.optString("id"), delta.toInt(), reason)
                            message = "포인트 조정 완료 · 새 잔액 ${newBalance}P"
                            selectedMember = null
                            members = CloudAdminApi.searchMembers(connection, search)
                        } catch (e: Exception) { message = e.message ?: "포인트 조정 실패" }
                        finally { busy = false }
                    }
                }, enabled = !busy && delta.toIntOrNull() != null && delta.toIntOrNull() != 0 && reason.trim().length >= 3) { Text("적용") }
            },
            dismissButton = { TextButton(onClick = { selectedMember = null }) { Text("취소") } }
        )
    }
}

@Composable
private fun AdminMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, color = Ink.copy(alpha = .62f), style = MaterialTheme.typography.labelSmall)
            Text(value, color = Ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
    }
}
