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
private val AuthPendingUpgradeEmailKey = stringPreferencesKey("pending_upgrade_email")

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


    suspend fun updateAnonymousEmail(url: String, key: String, accessToken: String, email: String): JSONObject =
        updateAuthenticatedUser(url, key, accessToken, JSONObject().put("email", email.trim()))

    suspend fun setAnonymousPassword(url: String, key: String, accessToken: String, password: String): JSONObject =
        updateAuthenticatedUser(url, key, accessToken, JSONObject().put("password", password))

    private suspend fun updateAuthenticatedUser(url: String, key: String, accessToken: String, body: JSONObject): JSONObject =
        withContext(Dispatchers.IO) {
            val http = (URL(url.trimEnd('/') + "/auth/v1/user").openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("apikey", key)
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            try {
                http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = http.responseCode
                val response = (if (code in 200..299) http.inputStream else http.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
                val json = if (response.isBlank()) JSONObject() else JSONObject(response)
                if (code !in 200..299) {
                    val detail = json.optString("msg").ifBlank { json.optString("message").ifBlank { json.optString("error_description").ifBlank { json.optString("error") } } }
                    val lower = detail.lowercase()
                    val safeMessage = when {
                        "already registered" in lower || "already been registered" in lower ||
                            "user already exists" in lower || "email_exists" in lower ->
                            "이 이메일은 이미 다른 계정에서 사용 중입니다. 기존 계정에 로그인해 주세요. 두 계정의 기록은 자동으로 합쳐지지 않습니다."
                        "invalid email" in lower || ("email address" in lower && "invalid" in lower) ->
                            "올바른 이메일 주소를 입력해 주세요."
                        else -> detail.ifBlank { "계정 전환을 완료하지 못했습니다. 입력과 인증 상태를 확인해 주세요." }
                    }
                    throw IllegalStateException(safeMessage)
                }
                json
            } finally { http.disconnect() }
        }

    suspend fun isEmailConfirmed(url: String, key: String, accessToken: String, expectedEmail: String): Boolean =
        withContext(Dispatchers.IO) {
            val http = (URL(url.trimEnd('/') + "/auth/v1/user").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12000
                readTimeout = 12000
                setRequestProperty("apikey", key)
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            try {
                val code = http.responseCode
                val response = (if (code in 200..299) http.inputStream else http.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("이메일 인증 상태를 확인하지 못했습니다. ($code)")
                val user = JSONObject(response)
                user.optString("email_confirmed_at").isNotBlank() && user.optString("email").equals(expectedEmail.trim(), ignoreCase = true)
            } finally { http.disconnect() }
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
fun AuthGate(content: @Composable (email: String, connection: SupabaseConnection, onSignOut: () -> Unit, onUpgrade: () -> Unit) -> Unit) {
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
    var showUpgradeDialog by remember { mutableStateOf(false) }
    var upgradeEmail by remember { mutableStateOf("") }
    var upgradePassword by remember { mutableStateOf("") }
    var upgradeEmailConfirmed by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("login") }
    var countryServiceLoaded by remember { mutableStateOf(false) }
    var countryServiceAvailable by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        runCatching { ReferralInstallTracker.captureFromPlayInstall(context) }
        referralCode = ReferralInstallTracker.pendingCode(context)
        val saved = context.authDataStore.data.first()
        val savedProjectUrl = saved[AuthUrlKey].orEmpty()
        val savedPublicKey = saved[AuthAnonKey].orEmpty()
        val savedAccess = saved[AuthAccessKey]
        val savedRefresh = saved[AuthRefreshKey]
        email = saved[AuthEmailKey].orEmpty()
        if (savedProjectUrl != BuildConfig.SUPABASE_URL || savedPublicKey != BuildConfig.SUPABASE_PUBLISHABLE_KEY) {
            context.authDataStore.edit {
                it[AuthUrlKey] = BuildConfig.SUPABASE_URL
                it[AuthAnonKey] = BuildConfig.SUPABASE_PUBLISHABLE_KEY
                it.remove(AuthAccessKey)
                it.remove(AuthRefreshKey)
                it.remove(AuthEmailKey)
                it.remove(AuthPendingUpgradeEmailKey)
            }
        }
        if (!savedAccess.isNullOrBlank() && !savedRefresh.isNullOrBlank() &&
            savedProjectUrl == BuildConfig.SUPABASE_URL && savedPublicKey == BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            try {
                val refreshed = SupabaseAuth.refresh(baseUrl, anonKey, savedRefresh)
                val pendingUpgradeEmail = saved[AuthPendingUpgradeEmailKey].orEmpty()
                val emailUpgradeStillPending = pendingUpgradeEmail.isNotBlank() &&
                    refreshed.email.equals(pendingUpgradeEmail, ignoreCase = true)
                context.authDataStore.edit {
                    it[AuthAccessKey] = refreshed.accessToken
                    it[AuthRefreshKey] = refreshed.refreshToken
                    // Keep the guest entry point visible until the password step is completed.
                    // Otherwise a verified email could hide the upgrade flow after an app restart.
                    if (refreshed.email.isNotBlank() && !emailUpgradeStillPending) {
                        it[AuthEmailKey] = refreshed.email
                    }
                }
                accessToken = refreshed.accessToken
                if (refreshed.email.isNotBlank() && !emailUpgradeStillPending) email = refreshed.email
            } catch (_: Exception) {
                context.authDataStore.edit {
                    it.remove(AuthAccessKey)
                    it.remove(AuthRefreshKey)
                    it.remove(AuthEmailKey)
                    it.remove(AuthPendingUpgradeEmailKey)
                }
                accessToken = null
            }
        }
        loading = false
    }

    fun storeSession(session: AuthSession) {
        scope.launch {
            context.authDataStore.edit {
                it[AuthUrlKey] = baseUrl
                it[AuthAnonKey] = anonKey
                it[AuthAccessKey] = session.accessToken
                it[AuthRefreshKey] = session.refreshToken
                it[AuthEmailKey] = session.email
            }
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
            }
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
        Box(Modifier.fillMaxSize()) {
            content(email, connection, ::signOut) { upgradePassword = ""; upgradeEmailConfirmed = false; scope.launch { upgradeEmail = context.authDataStore.data.first()[AuthPendingUpgradeEmailKey].orEmpty(); showUpgradeDialog = true } }
            if (showUpgradeDialog) {
                AlertDialog(
                    onDismissRequest = { if (!busy) showUpgradeDialog = false },
                    title = { Text(appText("게스트 계정을 일반회원으로 전환")) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Text(appText("기존 게스트 계정의 ID를 유지합니다. 이메일 인증을 먼저 마친 뒤 비밀번호를 설정하면 검사 기록과 진행 중인 데이터가 이어집니다."))
                            OutlinedTextField(
                                value = upgradeEmail,
                                onValueChange = { if (!upgradeEmailConfirmed) upgradeEmail = it.take(254) },
                                label = { Text(appText("이메일")) },
                                singleLine = true,
                                enabled = !upgradeEmailConfirmed,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (upgradeEmailConfirmed) {
                                OutlinedTextField(
                                    value = upgradePassword,
                                    onValueChange = { upgradePassword = it.take(128) },
                                    label = { Text(appText("새 비밀번호 (8자 이상)")) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Text(appText("1단계: 인증 메일의 링크를 누른 뒤 앱으로 돌아와 이메일 인증을 확인해 주세요. 인증이 확인되면 비밀번호 설정이 열립니다."), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            enabled = !busy && (if (upgradeEmailConfirmed) upgradePassword.length >= 8 else upgradeEmail.contains("@")),
                            onClick = {
                                busy = true
                                scope.launch {
                                    try {
                                        val active = accessToken ?: throw IllegalStateException("로그인 세션이 만료되었습니다.")
                                        if (!upgradeEmailConfirmed) {
                                            // Persist the recovery marker first. If the app is closed while
                                            // the network request is running, the guest can resume safely.
                                            context.authDataStore.edit { it[AuthPendingUpgradeEmailKey] = upgradeEmail.trim() }
                                            SupabaseAuth.updateAnonymousEmail(baseUrl, anonKey, active, upgradeEmail)
                                            message = appText("인증 메일을 요청했습니다. 메일의 인증 링크를 누른 뒤 앱으로 돌아와 이메일 인증을 확인해 주세요.")
                                        } else {
                                            SupabaseAuth.setAnonymousPassword(baseUrl, anonKey, active, upgradePassword)
                                            // Do not clear the recovery marker or relabel the account until
                                            // the server confirms the verified email on the same session.
                                            val confirmed = SupabaseAuth.isEmailConfirmed(baseUrl, anonKey, active, upgradeEmail)
                                            if (!confirmed) throw IllegalStateException("비밀번호는 저장했지만 계정 인증 상태를 아직 확인하지 못했습니다. 다시 확인해 주세요.")
                                            context.authDataStore.edit {
                                                it[AuthEmailKey] = upgradeEmail.trim()
                                                it.remove(AuthPendingUpgradeEmailKey)
                                            }
                                            email = upgradeEmail.trim()
                                            upgradePassword = ""
                                            showUpgradeDialog = false
                                            message = appText("기존 계정을 유지한 채 일반회원 전환을 완료했습니다.")
                                        }
                                    } catch (error: Exception) {
                                        message = appText(error.message ?: "회원 전환을 완료하지 못했습니다.")
                                    } finally { busy = false }
                                }
                            }
                        ) { Text(appText(if (upgradeEmailConfirmed) "비밀번호 설정하고 전환 완료" else "인증 메일 보내기")) }
                        if (!upgradeEmailConfirmed && upgradeEmail.isNotBlank()) {
                            TextButton(enabled = !busy, onClick = {
                                busy = true
                                scope.launch {
                                    try {
                                        val active = accessToken ?: throw IllegalStateException("로그인 세션이 만료되었습니다.")
                                        upgradeEmailConfirmed = SupabaseAuth.isEmailConfirmed(baseUrl, anonKey, active, upgradeEmail)
                                        message = appText(if (upgradeEmailConfirmed) "이메일 인증이 확인되었습니다. 이제 비밀번호를 설정해 주세요." else "아직 이메일 인증이 확인되지 않았습니다. 메일의 링크를 먼저 눌러 주세요.")
                                    } catch (error: Exception) {
                                        message = appText(error.message ?: "이메일 인증 상태를 확인하지 못했습니다.")
                                    } finally { busy = false }
                                }
                            }) { Text(appText("이메일 인증 확인")) }
                        }
                    },
                    dismissButton = {
                        TextButton(enabled = !busy, onClick = { showUpgradeDialog = false }) { Text(appText("나중에")) }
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
                appText("게스트 이용을 위해 생년월일을 확인합니다. 게스트 기록은 현재 기기에 연결되며, 앱 삭제·데이터 초기화·기기 변경 시 다시 접근하지 못할 수 있습니다. 계정 전환 기능은 아직 준비 중입니다."),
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
