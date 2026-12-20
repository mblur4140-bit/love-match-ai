package com.lovematchai

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import java.text.SimpleDateFormat


private val supportedCountryOptions = listOf(
    "KR" to "South Korea · 한국어",
    "US" to "United States · English",
    "CA" to "Canada · English",
    "GB" to "United Kingdom · English",
    "AU" to "Australia · English",
    "JP" to "日本 · 日本語",
    "TW" to "台灣 · 繁體中文"
)

private fun defaultCountryCode(): String = "KR"

private fun birthDateIso(utcMillis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}.format(Date(utcMillis))

private fun localeTagForCountry(countryCode: String): String = when (countryCode.uppercase()) {
    "US" -> "en-US"
    "CA" -> "en-CA"
    "GB" -> "en-GB"
    "AU" -> "en-AU"
    "JP" -> "ja-JP"
    "TW" -> "zh-TW"
    else -> "ko-KR"
}

private fun countryDisplayName(countryCode: String): String {
    val names = when (AppLanguage.language) {
        "en" -> mapOf(
            "KR" to "South Korea · Korean", "US" to "United States · English",
            "CA" to "Canada · English", "GB" to "United Kingdom · English",
            "AU" to "Australia · English", "JP" to "Japan · Japanese",
            "TW" to "Taiwan · Traditional Chinese"
        )
        "ja" -> mapOf(
            "KR" to "韓国 · 韓国語", "US" to "アメリカ · 英語",
            "CA" to "カナダ · 英語", "GB" to "イギリス · 英語",
            "AU" to "オーストラリア · 英語", "JP" to "日本 · 日本語",
            "TW" to "台湾 · 繁體中文"
        )
        "zh" -> mapOf(
            "KR" to "韓國 · 韓語", "US" to "美國 · 英語",
            "CA" to "加拿大 · 英語", "GB" to "英國 · 英語",
            "AU" to "澳洲 · 英語", "JP" to "日本 · 日語",
            "TW" to "台灣 · 繁體中文"
        )
        else -> supportedCountryOptions.toMap()
    }
    return names[countryCode] ?: "Select country"
}

internal val Context.authDataStore by preferencesDataStore(name = "love_match_auth")
internal val AuthUrlKey = stringPreferencesKey("supabase_url")
internal val AuthAnonKey = stringPreferencesKey("supabase_anon_key")
internal val AuthAccessKey = stringPreferencesKey("access_token")
private val AuthRefreshKey = stringPreferencesKey("refresh_token")
internal val AuthEmailKey = stringPreferencesKey("email")
internal val AuthPendingUpgradeEmailKey = stringPreferencesKey("pending_upgrade_email")
internal val AuthPendingUpgradeUserIdKey = stringPreferencesKey("pending_upgrade_user_id")

private data class AuthSession(val accessToken: String, val refreshToken: String, val email: String)

data class SupabaseConnection(val baseUrl: String, val anonKey: String, val accessToken: String)

private object SupabaseAuth {
    suspend fun request(baseUrl: String, anonKey: String, path: String, body: JSONObject): JSONObject =
        withContext(Dispatchers.IO) {
            val url = URL(baseUrl.trimEnd('/') + "/auth/v1/" + path)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("apikey", anonKey)
            }
            try {
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                val json = if (response.isBlank()) JSONObject() else JSONObject(response)
                if (code !in 200..299) {
                    val message = json.optString("msg").ifBlank {
                        json.optString("message").ifBlank {
                            json.optString("error_description").ifBlank { json.optString("error").ifBlank { "요청을 처리하지 못했습니다. 설정과 입력을 확인해 주세요." } }
                        }
                    }
                    throw IllegalStateException(message)
                }
                json
            } finally {
                connection.disconnect()
            }
        }

    fun userIdFromToken(accessToken: String): String = runCatching {
        val payload = accessToken.split(".").getOrNull(1) ?: return@runCatching ""
        val decoded = android.util.Base64.decode(
            payload,
            android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP
        )
        JSONObject(String(decoded, Charsets.UTF_8)).optString("sub")
    }.getOrDefault("")

    fun isAnonymousUser(accessToken: String): Boolean = runCatching {
        val payload = accessToken.split(".").getOrNull(1) ?: return@runCatching false
        val decoded = android.util.Base64.decode(
            payload,
            android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP
        )
        JSONObject(String(decoded, Charsets.UTF_8)).optBoolean("is_anonymous", false)
    }.getOrDefault(false)

    private suspend fun updateCurrentUser(connection: SupabaseConnection, body: JSONObject): JSONObject =
        withContext(Dispatchers.IO) {
            val http = (URL(connection.baseUrl.trimEnd('/') + "/auth/v1/user").openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("apikey", connection.anonKey)
                setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            }
            try {
                http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val response = (if (code in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                val json = if (response.isBlank()) JSONObject() else JSONObject(response)
                if (code !in 200..299) {
                    val detail = json.optString("msg").ifBlank {
                        json.optString("message").ifBlank {
                            json.optString("error_description").ifBlank { json.optString("error") }
                        }
                    }
                    val errorCode = json.optString("code")
                    val normalizedDetail = detail.lowercase(Locale.ROOT)
                    if (code == 422 && (
                            errorCode.equals("email_exists", ignoreCase = true) ||
                                normalizedDetail.contains("email_exists") ||
                                normalizedDetail.contains("already registered") ||
                                normalizedDetail.contains("already been registered")
                        )
                    ) {
                        throw IllegalStateException(
                            "이미 가입된 이메일이에요. 기존 회원 계정으로 로그인해 주세요. 게스트 기록을 기존 계정에 합치는 기능은 아직 제공하지 않으므로, 로그아웃하거나 새 계정을 만들지 말고 현재 게스트 계정을 유지해 주세요."
                        )
                    }
                    throw IllegalStateException(detail.ifBlank { "계정 정보를 변경하지 못했습니다. 입력과 인증 설정을 확인해 주세요." })
                }
                json
            } finally {
                http.disconnect()
            }
        }

    /**
     * Supabase requires an anonymous user to link and verify email first.
     * The account UUID stays unchanged, preserving all records tied to auth.uid().
     */
    suspend fun linkAnonymousEmail(connection: SupabaseConnection, email: String): JSONObject =
        updateCurrentUser(connection, JSONObject().put("email", email.trim()))

    /** Password can be added only after the linked email has been verified. */
    suspend fun setPasswordForLinkedEmail(connection: SupabaseConnection, password: String): JSONObject =
        updateCurrentUser(connection, JSONObject().put("password", password))

    suspend fun signIn(url: String, key: String, email: String, password: String): AuthSession {
        val json = request(url, key, "token?grant_type=password",
            JSONObject().put("email", email.trim()).put("password", password))
        val access = json.optString("access_token")
        if (access.isBlank()) throw IllegalStateException("로그인 세션을 받지 못했습니다. 이메일 인증 여부를 확인해 주세요.")
        return AuthSession(access, json.optString("refresh_token"), json.optJSONObject("user")?.optString("email") ?: email)
    }

    suspend fun signInAnonymously(url: String, key: String, birthDate: String): AuthSession {
        // The account trigger requires a valid DOB and creates the private age record + profile.
        // No email, phone, or password is collected. Enable Anonymous Sign-Ins in Supabase first.
        val json = request(url, key, "signup", JSONObject()
            .put("data", JSONObject()
                .put("nickname", "게스트")
                .put("display_name", "게스트")
                .put("country_code", "KR")
                .put("locale_tag", "ko-KR")
                .put("birth_date", birthDate)))
        val access = json.optString("access_token")
        if (access.isBlank()) {
            throw IllegalStateException("게스트로 시작하지 못했습니다. 잠시 후 다시 시도해 주세요.")
        }
        return AuthSession(access, json.optString("refresh_token"), "게스트")
    }

    suspend fun countryServiceStatus(url: String, key: String, countryCode: String): JSONObject =
        withContext(Dispatchers.IO) {
            val http = (URL(url.trimEnd('/') + "/rest/v1/rpc/get_country_service_status").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12000
                readTimeout = 12000
                doOutput = true
                setRequestProperty("apikey", key)
                setRequestProperty("Authorization", "Bearer $key")
                setRequestProperty("Content-Type", "application/json")
            }
            try {
                http.outputStream.use {
                    it.write(JSONObject().put("p_country_code", countryCode.uppercase()).toString().toByteArray(Charsets.UTF_8))
                }
                val code = http.responseCode
                val response = (if (code in 200..299) http.inputStream else http.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("국가별 서비스 상태를 확인하지 못했습니다. ($code)")
                JSONObject(response)
            } finally { http.disconnect() }
        }

    suspend fun signUp(url: String, key: String, email: String, password: String, nickname: String,
                       referralCode: String, countryCode: String, localeTag: String, birthDate: String): JSONObject =
        request(url, key, "signup",
            JSONObject().put("email", email.trim()).put("password", password)
                .put("data", JSONObject().put("nickname", nickname.trim())
                    .put("referral_code", referralCode.uppercase().takeIf { it.matches(Regex("[A-Z0-9]{8,16}")) } ?: "")
                    .put("country_code", countryCode.uppercase())
                    .put("locale_tag", localeTag)
                    .put("birth_date", birthDate)))

    suspend fun refresh(url: String, key: String, refreshToken: String): AuthSession {
        val json = request(url, key, "token?grant_type=refresh_token", JSONObject().put("refresh_token", refreshToken))
        val access = json.optString("access_token")
        if (access.isBlank()) throw IllegalStateException("세션을 갱신할 수 없습니다.")
        return AuthSession(access, json.optString("refresh_token"), json.optJSONObject("user")?.optString("email").orEmpty())
    }

    suspend fun resetPassword(url: String, key: String, email: String): JSONObject =
        request(url, key, "recover", JSONObject().put("email", email.trim()))

    suspend fun ageStatus(connection: SupabaseConnection): JSONObject = withContext(Dispatchers.IO) {
        val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/get_my_age_status").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 12000; readTimeout = 12000; doOutput = true
            setRequestProperty("apikey", connection.anonKey)
            setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            http.outputStream.use { it.write("{}".toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val body = (if (code in 200..299) http.inputStream else http.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("연령 정보를 확인하지 못했습니다. ($code)")
            JSONObject(body)
        } finally { http.disconnect() }
    }

    suspend fun setBirthDate(connection: SupabaseConnection, birthDate: String) = withContext(Dispatchers.IO) {
        val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/set_my_birth_date").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 12000; readTimeout = 12000; doOutput = true
            setRequestProperty("apikey", connection.anonKey)
            setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            http.outputStream.use { it.write(JSONObject().put("p_birth_date", birthDate).toString().toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            if (code !in 200..299) {
                val body = http.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException(if (body.contains("birth_date_already_set")) "생년월일이 이미 등록되어 있습니다. 변경이 필요하면 고객센터에 문의해 주세요." else "생년월일을 저장하지 못했습니다. 입력을 확인해 주세요.")
            }
        } finally { http.disconnect() }
    }

    suspend fun revokeSession(url: String, key: String, accessToken: String) =
        withContext(Dispatchers.IO) {
            val http = (URL(url.trimEnd('/') + "/auth/v1/logout").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("apikey", key)
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            try {
                val code = http.responseCode
                if (code !in 200..299) {
                    val response = http.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    throw IllegalStateException("서버 세션 폐기에 실패했습니다. ($code) " + response.take(160))
                }
            } finally {
                http.disconnect()
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthGate(content: @Composable (email: String, connection: SupabaseConnection, onSignOut: () -> Unit) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val scope = rememberCoroutineScope()
    val baseUrl = BuildConfig.SUPABASE_URL
    val anonKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf(defaultCountryCode()) }
    var availableSignupCountryCodes by remember { mutableStateOf(emptySet<String>()) }
    var countryAvailabilityLoaded by remember { mutableStateOf(false) }
    var countryMenuExpanded by remember { mutableStateOf(false) }
    var birthDateMillis by remember { mutableStateOf<Long?>(null) }
    var birthDatePickerOpen by remember { mutableStateOf(false) }
    val birthDatePickerState = rememberDatePickerState(yearRange = 1900..Calendar.getInstance().get(Calendar.YEAR))
    var guestBirthDatePickerOpen by remember { mutableStateOf(false) }
    val guestBirthDatePickerState = rememberDatePickerState(yearRange = 1900..Calendar.getInstance().get(Calendar.YEAR))
    var needsBirthDate by remember { mutableStateOf(false) }
    var ageGateDateMillis by remember { mutableStateOf<Long?>(null) }
    var ageGatePickerOpen by remember { mutableStateOf(false) }
    val ageGatePickerState = rememberDatePickerState(yearRange = 1900..Calendar.getInstance().get(Calendar.YEAR))
    LaunchedEffect(baseUrl, anonKey) {
        // Only countries explicitly opened by an administrator are discoverable.
        // With Korea as the sole active market, no country selector is shown.
        val enabledCountries = runCatching {
            coroutineScope {
                supportedCountryOptions.map { (code, _) ->
                    async(Dispatchers.IO) {
                        val status = runCatching {
                            SupabaseAuth.countryServiceStatus(baseUrl, anonKey, code)
                        }.getOrNull()
                        code to (status?.optBoolean("enabled", false) == true &&
                            status.optBoolean("signup_enabled", false) &&
                            !status.optBoolean("maintenance_mode", false))
                    }
                }.awaitAll().filter { it.second }.map { it.first }.toSet()
            }
        }.getOrDefault(emptySet())
        availableSignupCountryCodes = enabledCountries
        countryAvailabilityLoaded = true
        countryCode = if ("KR" in enabledCountries) "KR"
            else supportedCountryOptions.firstOrNull { it.first in enabledCountries }?.first ?: "KR"
        AppLanguage.setCountry(countryCode)
    }
    var accessToken by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("login") }
    var countryServiceLoaded by remember { mutableStateOf(false) }
    var countryServiceAvailable by remember { mutableStateOf(false) }
    var upgradeDialogOpen by remember { mutableStateOf(false) }
    var upgradeEmail by remember { mutableStateOf("") }
    var upgradePassword by remember { mutableStateOf("") }
    var pendingUpgradeEmail by remember { mutableStateOf("") }
    var pendingUpgradeUserId by remember { mutableStateOf("") }
    var guestUpgradeCompleted by remember { mutableStateOf(false) }
    var signOutConfirmationOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        runCatching { ReferralInstallTracker.captureFromPlayInstall(context) }
        referralCode = ReferralInstallTracker.pendingCode(context)
        val saved = context.authDataStore.data.first()
        val savedProjectUrl = saved[AuthUrlKey].orEmpty()
        val savedPublicKey = saved[AuthAnonKey].orEmpty()
        val savedAccess = saved[AuthAccessKey]
        val savedRefresh = saved[AuthRefreshKey]
        email = saved[AuthEmailKey].orEmpty()
        pendingUpgradeEmail = saved[AuthPendingUpgradeEmailKey].orEmpty()
        pendingUpgradeUserId = saved[AuthPendingUpgradeUserIdKey].orEmpty()
        if (savedProjectUrl != BuildConfig.SUPABASE_URL || savedPublicKey != BuildConfig.SUPABASE_PUBLISHABLE_KEY) {
            context.authDataStore.edit {
                it[AuthUrlKey] = BuildConfig.SUPABASE_URL
                it[AuthAnonKey] = BuildConfig.SUPABASE_PUBLISHABLE_KEY
                it.remove(AuthAccessKey)
                it.remove(AuthRefreshKey)
                it.remove(AuthEmailKey)
            }
        }
        if (!savedAccess.isNullOrBlank() && !savedRefresh.isNullOrBlank() &&
            savedProjectUrl == BuildConfig.SUPABASE_URL && savedPublicKey == BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            try {
                val refreshed = SupabaseAuth.refresh(baseUrl, anonKey, savedRefresh)
                context.authDataStore.edit {
                    it[AuthAccessKey] = refreshed.accessToken
                    it[AuthRefreshKey] = refreshed.refreshToken
                    if (refreshed.email.isNotBlank()) it[AuthEmailKey] = refreshed.email
                }
                accessToken = refreshed.accessToken
                if (refreshed.email.isNotBlank()) email = refreshed.email
                if (pendingUpgradeUserId.isNotBlank() &&
                    pendingUpgradeUserId != SupabaseAuth.userIdFromToken(refreshed.accessToken)
                ) {
                    context.authDataStore.edit { prefs ->
                        prefs.remove(AuthPendingUpgradeEmailKey)
                        prefs.remove(AuthPendingUpgradeUserIdKey)
                    }
                    pendingUpgradeEmail = ""
                    pendingUpgradeUserId = ""
                }
            } catch (_: Exception) {
                context.authDataStore.edit {
                    it.remove(AuthAccessKey)
                    it.remove(AuthRefreshKey)
                    it.remove(AuthEmailKey)
                }
                accessToken = null
            }
        }
        loading = false
    }

    fun storeSession(session: AuthSession) {
        scope.launch {
            val nextUserId = SupabaseAuth.userIdFromToken(session.accessToken)
            var pendingUpgradeBelongsToAnotherUser = false
            context.authDataStore.edit {
                val pendingUserId = it[AuthPendingUpgradeUserIdKey].orEmpty()
                if (pendingUserId.isNotBlank() && pendingUserId != nextUserId) {
                    it.remove(AuthPendingUpgradeEmailKey)
                    it.remove(AuthPendingUpgradeUserIdKey)
                    pendingUpgradeBelongsToAnotherUser = true
                }
                it[AuthUrlKey] = baseUrl
                it[AuthAnonKey] = anonKey
                it[AuthAccessKey] = session.accessToken
                it[AuthRefreshKey] = session.refreshToken
                it[AuthEmailKey] = session.email
            }
            if (pendingUpgradeBelongsToAnotherUser) {
                pendingUpgradeEmail = ""
                pendingUpgradeUserId = ""
                upgradeEmail = ""
                upgradePassword = ""
                upgradeDialogOpen = false
            }
            guestUpgradeCompleted = false
            email = session.email
            accessToken = session.accessToken
            password = ""
            message = appText("로그인되었습니다.")
        }
    }
    LaunchedEffect(accessToken) {
        val activeToken = accessToken
        countryServiceLoaded = false
        if (!activeToken.isNullOrBlank()) {
            val connection = SupabaseConnection(baseUrl, anonKey, activeToken)
            val countrySettings = runCatching { CloudProfileApi.countryServiceSettings(connection) }.getOrNull()
            val ageStatus = runCatching { SupabaseAuth.ageStatus(connection) }.getOrNull()
            needsBirthDate = ageStatus != null && !ageStatus.optBoolean("birth_date_set", false)
            val romanticAgeEligible = ageStatus?.optBoolean("romantic_eligible", false) == true
            countryServiceAvailable = countrySettings?.let {
                it.optBoolean("enabled", false) && !it.optBoolean("maintenance_mode", false)
            } == true
            AppFeatureFlags.updateCountryAdsEnabled(
                countryServiceAvailable && countrySettings?.optBoolean("ads_enabled", false) == true
            )
            AppFeatureFlags.updateCountryRomanticDiscoveryEnabled(
                countryServiceAvailable && countrySettings?.optBoolean("romantic_discovery_enabled", false) == true && romanticAgeEligible
            )
            AppFeatureFlags.updateCountryPaidServicesEnabled(
                countryServiceAvailable && countrySettings?.optBoolean("paid_services_enabled", false) == true
            )
            countryServiceLoaded = true
            runCatching { PushTokenManager.sync(context, connection) }
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            countryServiceAvailable = false
            AppFeatureFlags.updateCountryAdsEnabled(false)
            AppFeatureFlags.updateCountryRomanticDiscoveryEnabled(false)
            AppFeatureFlags.updateCountryPaidServicesEnabled(false)
            countryServiceLoaded = false
        }
    }

    fun signOut() {
        scope.launch {
            val activeToken = accessToken
            if (!activeToken.isNullOrBlank()) runCatching { PushTokenManager.unregister(context, SupabaseConnection(baseUrl, anonKey, activeToken)) }
            val revoked = if (!activeToken.isNullOrBlank()) {
                runCatching { SupabaseAuth.revokeSession(baseUrl, anonKey, activeToken) }.isSuccess
            } else true
            context.authDataStore.edit {
                it.remove(AuthAccessKey)
                it.remove(AuthRefreshKey)
                it.remove(AuthEmailKey)
                it.remove(AuthPendingUpgradeEmailKey)
                it.remove(AuthPendingUpgradeUserIdKey)
            }
            pendingUpgradeEmail = ""
            pendingUpgradeUserId = ""
            upgradeEmail = ""
            upgradePassword = ""
            upgradeDialogOpen = false
            guestUpgradeCompleted = false
            accessToken = null
            countryServiceLoaded = false
            countryServiceAvailable = false
            AppFeatureFlags.updateCountryAdsEnabled(false)
            AppFeatureFlags.updateCountryRomanticDiscoveryEnabled(false)
            AppFeatureFlags.updateCountryPaidServicesEnabled(false)
            message = if (revoked) "로그아웃했고 서버 세션도 폐기했습니다."
                else "기기에서 로그아웃했습니다. 서버 연결이 되지 않아 원격 세션 폐기는 확인하지 못했습니다."
        }
    }

    if (loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else if (!accessToken.isNullOrBlank()) {
        val connection = SupabaseConnection(baseUrl, anonKey, accessToken.orEmpty())
        val isAnonymousSession = SupabaseAuth.isAnonymousUser(connection.accessToken)
        val showGuestUpgrade = isAnonymousSession && !guestUpgradeCompleted
        val pendingBelongsToCurrentUser = pendingUpgradeUserId.isNotBlank() && pendingUpgradeUserId == SupabaseAuth.userIdFromToken(connection.accessToken)
        val showPasswordSetup = !isAnonymousSession && pendingUpgradeEmail.isNotBlank() && pendingBelongsToCurrentUser && !guestUpgradeCompleted
        val showUpgradeCard = showGuestUpgrade || showPasswordSetup
        Box(Modifier.fillMaxSize()) {
            content(email, connection) { signOutConfirmationOpen = true }
            if (signOutConfirmationOpen) {
                AlertDialog(
                    onDismissRequest = { if (!busy) signOutConfirmationOpen = false },
                    title = { Text(if (isAnonymousSession) "게스트 로그아웃" else "로그아웃") },
                    text = {
                        Text(
                            if (isAnonymousSession) {
                                "현재 게스트 계정의 검사 기록은 이 세션에 연결되어 있어요. 로그아웃하면 다시 접근하지 못할 수 있습니다. 기록을 보존하려면 취소한 뒤 이메일 연결을 완료해 주세요."
                            } else {
                                "이 기기에서 로그아웃할까요?"
                            }
                        )
                    },
                    confirmButton = {
                        TextButton(enabled = !busy, onClick = {
                            signOutConfirmationOpen = false
                            signOut()
                        }) { Text("로그아웃") }
                    },
                    dismissButton = {
                        TextButton(onClick = { signOutConfirmationOpen = false }) { Text("취소") }
                    }
                )
            }
            if (showUpgradeCard) {
                Card(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (showGuestUpgrade) "검사 기록을 안전하게 이어가세요" else "이메일 인증이 확인됐어요",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            if (showGuestUpgrade) "게스트 계정에 이메일을 연결하면 기존 검사 기록이 그대로 유지돼요."
                            else "${pendingUpgradeEmail} 계정에 로그인 비밀번호를 설정해 주세요.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        if (message.isNotBlank()) {
                            Text(message, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                if (showGuestUpgrade && pendingUpgradeEmail.isNotBlank() && pendingBelongsToCurrentUser) {
                                    upgradeEmail = pendingUpgradeEmail
                                }
                                upgradeDialogOpen = true
                            }) {
                                Text(
                                    when {
                                        showPasswordSetup -> "비밀번호 설정"
                                        pendingUpgradeEmail.isNotBlank() -> "이메일 다시 연결"
                                        else -> "이메일 연결"
                                    }
                                )
                            }
                            if (showGuestUpgrade && pendingUpgradeEmail.isNotBlank()) {
                                OutlinedButton(enabled = !busy, onClick = {
                                    busy = true
                                    scope.launch {
                                        try {
                                            val stored = context.authDataStore.data.first()
                                            val refreshToken = stored[AuthRefreshKey].orEmpty()
                                            if (refreshToken.isBlank()) throw IllegalStateException("세션을 새로 확인할 수 없습니다. 앱을 다시 실행해 주세요.")
                                            val refreshed = SupabaseAuth.refresh(baseUrl, anonKey, refreshToken)
                                            context.authDataStore.edit { prefs ->
                                                prefs[AuthAccessKey] = refreshed.accessToken
                                                prefs[AuthRefreshKey] = refreshed.refreshToken
                                                if (refreshed.email.isNotBlank()) prefs[AuthEmailKey] = refreshed.email
                                            }
                                            accessToken = refreshed.accessToken
                                            if (refreshed.email.isNotBlank()) email = refreshed.email
                                            if (SupabaseAuth.isAnonymousUser(refreshed.accessToken)) {
                                                message = "아직 이메일 인증이 확인되지 않았어요. 메일의 인증 링크를 누른 뒤 다시 확인해 주세요."
                                            } else {
                                                message = "이메일 인증을 확인했어요. 이제 비밀번호를 설정해 주세요."
                                            }
                                        } catch (error: Exception) {
                                            message = error.message ?: "인증 상태를 확인하지 못했어요."
                                        } finally { busy = false }
                                    }
                                }) { Text("인증 완료 확인") }
                            }
                        }
                    }
                }
            }
            if (upgradeDialogOpen) {
                AlertDialog(
                    onDismissRequest = { if (!busy) upgradeDialogOpen = false },
                    title = { Text(if (showGuestUpgrade) "게스트에 이메일 연결" else "회원 비밀번호 설정") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (showGuestUpgrade) {
                                Text("새 계정을 만들지 않고 현재 게스트 계정에 이메일을 연결합니다. 사용자 ID가 유지되므로 검사 기록과 진행 상황도 그대로 이어집니다. 이미 가입된 이메일은 연결할 수 없으며, 그 경우 현재 게스트 계정을 유지해 주세요.")
                                OutlinedTextField(
                                    value = upgradeEmail,
                                    onValueChange = { upgradeEmail = it.trim().take(254) },
                                    label = { Text("이메일") },
                                    singleLine = true,
                                    enabled = !busy
                                )
                                Text("이메일 인증이 켜져 있으면 메일 링크를 누른 뒤 인증 상태를 확인해 주세요. 인증이 꺼져 있으면 바로 다음 단계로 진행할 수 있어요.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Text("인증된 이메일 주소: ${pendingUpgradeEmail}")
                                OutlinedTextField(
                                    value = upgradePassword,
                                    onValueChange = { upgradePassword = it.take(128) },
                                    label = { Text("비밀번호 (8자 이상)") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    enabled = !busy
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            enabled = !busy && (if (showGuestUpgrade) upgradeEmail.contains("@") else upgradePassword.length >= 8),
                            onClick = {
                                busy = true
                                scope.launch {
                                    try {
                                        if (showGuestUpgrade) {
                                            // Validate the stable account identity before changing any server-side auth data.
                                            val currentUserId = SupabaseAuth.userIdFromToken(connection.accessToken)
                                            if (currentUserId.isBlank()) throw IllegalStateException("현재 게스트 계정을 확인할 수 없어 이메일을 연결하지 않았어요.")
                                            // Persist the recovery checkpoint before the network request.
                                            // If Android closes the app after Supabase accepts the link,
                                            // the verified-email/password-setup step can still be resumed.
                                            context.authDataStore.edit { prefs ->
                                                prefs[AuthPendingUpgradeEmailKey] = upgradeEmail.trim()
                                                prefs[AuthPendingUpgradeUserIdKey] = currentUserId
                                            }
                                            pendingUpgradeEmail = upgradeEmail.trim()
                                            pendingUpgradeUserId = currentUserId
                                            SupabaseAuth.linkAnonymousEmail(connection, upgradeEmail)
                                            upgradeDialogOpen = false
                                            upgradeEmail = ""
                                            message = "인증 메일을 보냈어요. 메일의 인증 링크를 누른 뒤 앱에서 ‘인증 완료 확인’을 눌러 주세요."
                                        } else {
                                            SupabaseAuth.setPasswordForLinkedEmail(connection, upgradePassword)
                                            context.authDataStore.edit { prefs ->
                                                prefs.remove(AuthPendingUpgradeEmailKey)
                                                prefs.remove(AuthPendingUpgradeUserIdKey)
                                                if (pendingUpgradeEmail.isNotBlank()) prefs[AuthEmailKey] = pendingUpgradeEmail
                                            }
                                            email = pendingUpgradeEmail
                                            pendingUpgradeEmail = ""
                                            pendingUpgradeUserId = ""
                                            guestUpgradeCompleted = true
                                            upgradeDialogOpen = false
                                            upgradePassword = ""
                                            message = "회원 전환이 완료됐어요. 기존 검사 기록과 계정 정보가 유지됩니다."
                                        }
                                    } catch (error: Exception) {
                                        message = error.message ?: "회원 전환을 완료하지 못했어요."
                                    } finally {
                                        busy = false
                                    }
                                }
                            }
                        ) { Text(if (busy) "처리 중…" else if (showGuestUpgrade) "인증 메일 보내기" else "비밀번호 저장") }
                    },
                    dismissButton = {
                        TextButton(enabled = !busy, onClick = { upgradeDialogOpen = false }) { Text("나중에") }
                    }
                )
            }
            if (needsBirthDate) {
                AlertDialog(
                    onDismissRequest = { },
                    title = { Text(appText("생년월일을 등록해 주세요")) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(appText("안전한 연령별 서비스 제공을 위해 생년월일이 필요합니다. 생년월일은 공개 프로필에 표시되지 않습니다."))
                            OutlinedButton(onClick = { ageGatePickerOpen = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(ageGateDateMillis?.let { birthDateIso(it) } ?: appText("생년월일 선택"))
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(enabled = ageGateDateMillis != null && !busy, onClick = {
                            val selected = ageGateDateMillis ?: return@TextButton
                            busy = true
                            scope.launch {
                                try {
                                    SupabaseAuth.setBirthDate(connection, birthDateIso(selected))
                                    val updated = SupabaseAuth.ageStatus(connection)
                                    needsBirthDate = !updated.optBoolean("birth_date_set", false)
                                    AppFeatureFlags.updateCountryRomanticDiscoveryEnabled(
                                        countryServiceAvailable && updated.optBoolean("romantic_eligible", false)
                                    )
                                } catch (error: Exception) {
                                    message = error.message ?: appText("생년월일을 저장하지 못했습니다.")
                                } finally { busy = false }
                            }
                        }) { Text(appText("저장하고 계속하기")) }
                    }
                )
            }
            if (ageGatePickerOpen) {
                DatePickerDialog(
                    onDismissRequest = { ageGatePickerOpen = false },
                    confirmButton = { TextButton(onClick = { ageGateDateMillis = ageGatePickerState.selectedDateMillis; ageGatePickerOpen = false }) { Text(appText("확인")) } },
                    dismissButton = { TextButton(onClick = { ageGatePickerOpen = false }) { Text(appText("취소")) } }
                ) { DatePicker(state = ageGatePickerState, showModeToggle = false) }
            }
        }
    } else {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("✦   ♡   ✦", color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.headlineMedium)
                    Text(appText("LOVE MATCH AI"),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp,
                        style = MaterialTheme.typography.titleMedium)
                    Text(appText("당신의 마음을\n다정하게 이해하는 곳"),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(appText("나를 이해하는 작은 발견부터, 소중한 관계를 가꾸는 일까지 함께해요."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(appText("마음을 잇는 작은 편지 ✉"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Card(shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Row(Modifier.fillMaxWidth().padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(appText("✦"), color = MaterialTheme.colorScheme.onSecondaryContainer,
                        style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(appText("안전한 연결"), fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(appText("가입 부담 없이 게스트로 시작하거나, 이메일 계정을 만들어 이용할 수 있어요."),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Button(
                onClick = {
                    guestBirthDatePickerState.selectedDateMillis = null
                    guestBirthDatePickerOpen = true
                    message = ""
                },
                enabled = !busy && countryAvailabilityLoaded && "KR" in availableSignupCountryCodes,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            ) {
                Text(appText("게스트로 시작하기"), fontWeight = FontWeight.Bold)
            }
            Text(
                appText("게스트 이용을 위해 생년월일을 확인합니다. 검사 기록은 현재 게스트 계정과 기기에 저장됩니다. 기록을 계속 보존하려면 로그아웃하기 전에 이메일을 연결해 일반회원으로 전환해 주세요. 로그아웃·새 게스트 시작·앱 삭제·데이터 초기화·기기 변경 후에는 게스트 기록을 복구하지 못할 수 있습니다. 이메일이 이미 가입된 주소라면 현재 게스트 계정을 유지하고 로그아웃하지 마세요."),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
            if (guestBirthDatePickerOpen) {
                DatePickerDialog(
                    onDismissRequest = { guestBirthDatePickerOpen = false },
                    confirmButton = {
                        TextButton(
                            enabled = guestBirthDatePickerState.selectedDateMillis != null && !busy,
                            onClick = {
                                val selected = guestBirthDatePickerState.selectedDateMillis ?: return@TextButton
                                guestBirthDatePickerOpen = false
                                busy = true
                                scope.launch {
                                    try {
                                        storeSession(SupabaseAuth.signInAnonymously(baseUrl, anonKey, birthDateIso(selected)))
                                    } catch (error: Exception) {
                                        message = appText(error.message ?: "게스트로 시작하지 못했습니다.")
                                    } finally {
                                        busy = false
                                    }
                                }
                            }
                        ) { Text(appText("확인하고 시작하기")) }
                    },
                    dismissButton = {
                        TextButton(onClick = { guestBirthDatePickerOpen = false }) { Text(appText("취소")) }
                    }
                ) {
                    DatePicker(state = guestBirthDatePickerState, showModeToggle = false)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = mode == "login", onClick = { mode = "login"; message = "" }, label = { Text(appText("로그인")) })
                FilterChip(selected = mode == "signup", onClick = { mode = "signup"; message = "" }, label = { Text(appText("회원가입")) })
                FilterChip(selected = mode == "reset", onClick = { mode = "reset"; message = "" }, label = { Text(appText("비밀번호 재설정")) })
            }
            if (mode == "signup") OutlinedTextField(nickname, { nickname = it.take(20) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(appText("닉네임 (최대 20자)")) })
            if (mode == "signup") {
                OutlinedButton(onClick = { birthDatePickerOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(birthDateMillis?.let { birthDateIso(it) } ?: appText("생년월일 선택"))
                }
                Text(appText("생년월일은 공개되지 않습니다. 만 18세 미만 회원은 연인 찾기 기능을 이용할 수 없으며, 다른 관계·자기이해 기능은 이용할 수 있습니다."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (mode == "signup" && countryAvailabilityLoaded && availableSignupCountryCodes.any { it != "KR" }) {
                Text(appText("서비스 이용 국가"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Box {
                    OutlinedButton(onClick = { countryMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(countryDisplayName(countryCode))
                    }
                    DropdownMenu(expanded = countryMenuExpanded, onDismissRequest = { countryMenuExpanded = false }) {
                        supportedCountryOptions.filter { it.first in availableSignupCountryCodes }.forEach { (code, _) ->
                            DropdownMenuItem(
                                text = { Text(countryDisplayName(code)) },
                                onClick = { countryCode = code; AppLanguage.setCountry(code); countryMenuExpanded = false }
                            )
                        }
                    }
                }
            }
            if (mode == "signup") {
                OutlinedTextField(
                    value = referralCode,
                    onValueChange = { referralCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(16) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(appText("초대 코드 (선택)")) },
                    supportingText = { Text(if (referralCode.isBlank()) "초대 링크로 설치했다면 자동으로 입력됩니다." else "초대 코드가 가입 정보에 함께 등록됩니다.") }
                )
            }
            OutlinedTextField(email, { email = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text(appText("이메일")) })
            if (mode != "reset") OutlinedTextField(password, { password = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation(), label = { Text(appText("비밀번호 (8자 이상)")) })
            if (birthDatePickerOpen) {
                DatePickerDialog(
                    onDismissRequest = { birthDatePickerOpen = false },
                    confirmButton = { TextButton(onClick = { birthDateMillis = birthDatePickerState.selectedDateMillis; birthDatePickerOpen = false }) { Text(appText("확인")) } },
                    dismissButton = { TextButton(onClick = { birthDatePickerOpen = false }) { Text(appText("취소")) } }
                ) { DatePicker(state = birthDatePickerState, showModeToggle = false) }
            }
            Button(
                onClick = {
                    if (!email.contains("@")) {
                        message = "올바른 이메일 주소를 입력해 주세요."
                    } else if (mode != "reset" && password.length < 8) {
                        message = "비밀번호는 8자 이상 입력해 주세요."
                    } else if (mode == "signup" && birthDateMillis == null) {
                        message = appText("회원가입을 위해 생년월일을 선택해 주세요.")
                    } else if (mode == "signup" && nickname.isBlank()) {
                        message = "사용할 닉네임을 입력해 주세요."
                    } else {
                        busy = true
                        message = ""
                        scope.launch {
                            try {
                                when (mode) {
                                    "login" -> storeSession(SupabaseAuth.signIn(baseUrl, anonKey, email, password))
                                    "signup" -> {
                                        val countryStatus = SupabaseAuth.countryServiceStatus(baseUrl, anonKey, countryCode)
                                        if (!countryStatus.optBoolean("enabled", false) ||
                                            !countryStatus.optBoolean("signup_enabled", false) ||
                                            countryStatus.optBoolean("maintenance_mode", false)) {
                                            throw IllegalStateException(appText("선택한 국가에서는 아직 회원가입을 시작할 수 없습니다. 서비스 준비가 끝나면 국가별로 공개할 예정입니다."))
                                        }
                                        val selectedLocale = countryStatus.optString("locale_tag").ifBlank { localeTagForCountry(countryCode) }
                                        val result = SupabaseAuth.signUp(baseUrl, anonKey, email, password, nickname,
                                            referralCode, countryCode, selectedLocale, birthDateIso(birthDateMillis!!))
                                        ReferralInstallTracker.clearPendingCode(context)
                                        val token = result.optString("access_token")
                                        if (token.isNotBlank()) {
                                            storeSession(AuthSession(token, result.optString("refresh_token"), email))
                                        } else {
                                            message = appText("가입 요청이 접수됐습니다. 이메일 인증 링크를 확인한 뒤 로그인해 주세요.")
                                            mode = "login"
                                        }
                                    }
                                    else -> {
                                        SupabaseAuth.resetPassword(baseUrl, anonKey, email)
                                        message = appText("비밀번호 재설정 안내 메일을 요청했습니다. 받은편지함을 확인해 주세요.")
                                    }
                                }
                            } catch (error: Exception) {
                                message = appText(error.message ?: "요청 중 오류가 발생했습니다.")
                            } finally {
                                busy = false
                            }
                        }
                    }
                },
                enabled = !busy && (mode != "signup" || (countryAvailabilityLoaded && availableSignupCountryCodes.isNotEmpty() && countryCode in availableSignupCountryCodes)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text(appText(when (mode) { "login" -> "로그인"; "signup" -> "회원가입"; else -> "재설정 메일 보내기" }))
            }
            if (message.isNotBlank()) Text(appText(message), color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall)
            Text(appText("회원가입은 이메일 인증 설정을 따릅니다. 인증이 필요한 경우 받은편지함에서 확인을 마친 뒤 로그인해 주세요."),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall)
        }
    }
}
