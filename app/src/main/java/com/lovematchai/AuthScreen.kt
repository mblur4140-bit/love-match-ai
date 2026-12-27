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
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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

private data class AuthSession(val accessToken: String, val refreshToken: String, val email: String)

internal data class SupabaseHttpResponse(val statusCode: Int, val body: String)

class SupabaseConnection(
    val baseUrl: String,
    val anonKey: String,
    accessToken: String,
    private val refreshSession: (suspend () -> Pair<String, String>)? = null
) {
    @Volatile
    var accessToken: String = accessToken
        private set

    private val refreshMutex = Mutex()

    internal suspend fun authorizedRequest(
        request: suspend (bearerToken: String) -> SupabaseHttpResponse
    ): SupabaseHttpResponse {
        val rejectedToken = accessToken
        var result = request(rejectedToken)
        if (result.statusCode != 401 || refreshSession == null) return result

        val retryToken = refreshMutex.withLock {
            if (accessToken != rejectedToken) {
                accessToken
            } else {
                val refreshed = refreshSession.invoke()
                require(refreshed.first.isNotBlank()) { "로그인 세션을 갱신하지 못했습니다. 다시 로그인해 주세요." }
                accessToken = refreshed.first
                refreshed.first
            }
        }
        if (retryToken != rejectedToken) result = request(retryToken)
        return result
    }
}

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

    suspend fun signInAnonymously(url: String, key: String): AuthSession {
        // Guest accounts do not collect a date of birth. Age-restricted features remain locked
        // until the guest voluntarily verifies age later. Enable Anonymous Sign-Ins in Supabase.
        val json = request(url, key, "signup", JSONObject()
            .put("data", JSONObject()
                .put("nickname", "게스트")
                .put("display_name", "게스트")
                .put("country_code", "KR")
                .put("locale_tag", "ko-KR")))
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
        request(url, key, "signup?redirect_to=https%3A%2F%2Fmblur4140-bit.github.io%2Flove-match-ai%2F",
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
        request(url, key, "recover?redirect_to=https%3A%2F%2Fmblur4140-bit.github.io%2Flove-match-ai%2F", JSONObject().put("email", email.trim()))

    suspend fun resendSignupConfirmation(url: String, key: String, email: String): JSONObject =
        request(url, key, "resend?redirect_to=https%3A%2F%2Fmblur4140-bit.github.io%2Flove-match-ai%2F", JSONObject().put("type", "signup").put("email", email.trim()))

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
    var needsBirthDate by remember { mutableStateOf(false) }
    var ageGateDateMillis by remember { mutableStateOf<Long?>(null) }
    var ageGatePickerOpen by remember { mutableStateOf(false) }
    val ageGatePickerState = rememberDatePickerState(yearRange = 1900..Calendar.getInstance().get(Calendar.YEAR))
    LaunchedEffect(baseUrl, anonKey) {
        // Only countries explicitly opened by an administrator are discoverable.
        // With Korea as the sole active market, no country selector is shown.
        val enabledCountries = try {
            coroutineScope {
                supportedCountryOptions.map { (code, _) ->
                    async(Dispatchers.IO) {
                        val status = try {
                            SupabaseAuth.countryServiceStatus(baseUrl, anonKey, code)
                        } catch (cancelled: kotlinx.coroutines.CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            null
                        }
                        code to (status?.optBoolean("enabled", false) == true &&
                            status.optBoolean("signup_enabled", false) &&
                            !status.optBoolean("maintenance_mode", false))
                    }
                }.awaitAll().filter { it.second }.map { it.first }.toSet()
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            emptySet()
        }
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
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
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
            val countrySettings = try {
                CloudProfileApi.countryServiceSettings(connection)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
            val ageStatus = try {
                SupabaseAuth.ageStatus(connection)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
            needsBirthDate = ageStatus != null && !ageStatus.optBoolean("birth_date_set", false) && email != "게스트"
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
            try {
                PushTokenManager.sync(context, connection)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Push registration is best-effort; keep authentication usable when push is unavailable.
            }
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
            if (!activeToken.isNullOrBlank()) {
                runBestEffortPreservingCancellation {
                    PushTokenManager.unregister(context, SupabaseConnection(baseUrl, anonKey, activeToken))
                }
            }
            val revoked = if (!activeToken.isNullOrBlank()) {
                runBestEffortPreservingCancellation {
                    SupabaseAuth.revokeSession(baseUrl, anonKey, activeToken)
                }.isSuccess
            } else true
            context.authDataStore.edit {
                it.remove(AuthAccessKey)
                it.remove(AuthRefreshKey)
                it.remove(AuthEmailKey)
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
        Box(Modifier.fillMaxSize()) {
            NeonBackdrop()
            Column(Modifier.align(Alignment.Center).statusBarsPadding().navigationBarsPadding().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                NeonBrand()
                CircularProgressIndicator(color = NeonAssessmentDesign.cyan)
                Text(appText("로그인 상태 확인 중"), color = NeonAssessmentDesign.muted, fontSize = 13.sp)
            }
        }
    } else if (!accessToken.isNullOrBlank()) {
        val connection = remember(baseUrl, anonKey, accessToken) {
            SupabaseConnection(baseUrl, anonKey, accessToken.orEmpty()) {
                val refreshToken = context.authDataStore.data.first()[AuthRefreshKey].orEmpty()
                if (refreshToken.isBlank()) {
                    throw IllegalStateException("로그인 세션이 만료되었습니다. 다시 로그인해 주세요.")
                }
                val refreshed = SupabaseAuth.refresh(baseUrl, anonKey, refreshToken)
                context.authDataStore.edit { prefs ->
                    prefs[AuthAccessKey] = refreshed.accessToken
                    prefs[AuthRefreshKey] = refreshed.refreshToken
                    if (refreshed.email.isNotBlank()) prefs[AuthEmailKey] = refreshed.email
                }
                refreshed.accessToken to refreshed.refreshToken
            }
        }
        LoveMatchTheme { Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            content(email, connection, ::signOut)
            if (needsBirthDate) {
                AlertDialog(
                    onDismissRequest = { },
                    title = { Text(appText("생년월일을 등록해 주세요")) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(appText("안전한 연령별 서비스 제공을 위해 생년월일이 필요합니다. 생년월일은 공개 프로필에 표시되지 않습니다."))
                            OutlinedButton(onClick = { ageGatePickerOpen = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) {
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
                                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                                    throw cancelled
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
        } }
    } else {
        val n = NeonAssessmentDesign
        MaterialTheme(colorScheme=darkColorScheme(
            primary=n.cyan,onPrimary=n.background,secondary=n.violet,onSecondary=n.background,
            surface=n.surface,onSurface=n.ink,surfaceVariant=n.surfaceSoft,onSurfaceVariant=n.muted,
            background=n.background,onBackground=n.ink,outline=n.outline
        )) {
        Box(Modifier.fillMaxSize()) {
        NeonBackdrop()
        Column(
            Modifier.fillMaxSize()
                .statusBarsPadding().navigationBarsPadding().imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            NeonBrand(modifier = Modifier.fillMaxWidth())
            Text(
                appText("성격과 마음을 이해하는 시작"),
                color = n.muted,
                style = MaterialTheme.typography.bodyMedium
            )

            Card(
                modifier = Modifier.widthIn(max=480.dp).fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = n.surface.copy(alpha=.97f)),
                border = BorderStroke(1.dp,Brush.linearGradient(listOf(n.cyan.copy(alpha=.65f),n.outline,n.violet.copy(alpha=.52f))))
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Text(
                        appText(when (mode) {
                            "login" -> "다시 만나서 반가워요"
                            "signup" -> "새 계정 만들기"
                            else -> "비밀번호 찾기"
                        }),
                        color = n.ink,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        appText(when (mode) {
                            "login" -> "이메일로 간편하게 로그인해 주세요."
                            "signup" -> "필요한 정보만 입력해 주세요."
                            else -> "가입한 이메일로 재설정 안내를 보내드려요."
                        }),
                        color = n.muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    val modes = listOf("login", "signup", "reset")
                    NeonReportTabs(
                        listOf(appText("로그인"), appText("회원가입"), appText("비밀번호 찾기")),
                        modes.indexOf(mode),
                        { index -> mode = modes[index]; message = "" }
                    )
                    if (mode == "signup") {
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it.take(20) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp), colors = neonInputColors(),
                            label = { Text(appText("닉네임")) }
                        )
                        OutlinedButton(
                            onClick = { birthDatePickerOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = n.surface,
                                contentColor = n.cyan
                            )
                        ) {
                            Text(birthDateMillis?.let { birthDateIso(it) } ?: appText("생년월일 선택"))
                        }
                        Text(
                            appText("생년월일은 공개되지 않으며, 만 18세 미만은 연인 찾기 기능이 제한됩니다."),
                            style = MaterialTheme.typography.bodySmall,
                            color = n.muted
                        )
                        if (countryAvailabilityLoaded && availableSignupCountryCodes.any { it != "KR" }) {
                            Text(appText("서비스 이용 국가"), style = MaterialTheme.typography.labelLarge)
                            Box {
                                OutlinedButton(
                                    onClick = { countryMenuExpanded = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(countryDisplayName(countryCode)) }
                                DropdownMenu(
                                    expanded = countryMenuExpanded,
                                    onDismissRequest = { countryMenuExpanded = false }
                                ) {
                                    supportedCountryOptions.filter { it.first in availableSignupCountryCodes }.forEach { (code, _) ->
                                        DropdownMenuItem(
                                            text = { Text(countryDisplayName(code)) },
                                            onClick = {
                                                countryCode = code
                                                AppLanguage.setCountry(code)
                                                countryMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = referralCode,
                            onValueChange = { referralCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(16) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp), colors = neonInputColors(),
                            label = { Text(appText("초대 코드 (선택)")) },
                            supportingText = {
                                Text(if (referralCode.isBlank()) appText("초대 링크로 설치했다면 자동 입력됩니다.") else appText("가입 정보에 함께 등록됩니다."))
                            }
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp), colors = neonInputColors(),
                            label = { Text(appText("이메일")) }
                    )
                    if (mode != "reset") {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(14.dp), colors = neonInputColors(),
                            label = { Text(appText("비밀번호 (8자 이상)")) }
                        )
                    }
                    if (birthDatePickerOpen) {
                        DatePickerDialog(
                            onDismissRequest = { birthDatePickerOpen = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    birthDateMillis = birthDatePickerState.selectedDateMillis
                                    birthDatePickerOpen = false
                                }) { Text(appText("확인")) }
                            },
                            dismissButton = {
                                TextButton(onClick = { birthDatePickerOpen = false }) { Text(appText("취소")) }
                            }
                        ) { DatePicker(state = birthDatePickerState, showModeToggle = false) }
                    }
                    val canSubmit = !busy && (mode != "signup" ||
                        (countryAvailabilityLoaded && availableSignupCountryCodes.isNotEmpty() &&
                            countryCode in availableSignupCountryCodes))
                    val submitShape = RoundedCornerShape(26.dp)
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
                                                    throw IllegalStateException(appText("선택한 국가에서는 아직 회원가입을 시작할 수 없습니다."))
                                                }
                                                val selectedLocale = countryStatus.optString("locale_tag").ifBlank { localeTagForCountry(countryCode) }
                                                val result = SupabaseAuth.signUp(
                                                    baseUrl, anonKey, email, password, nickname, referralCode,
                                                    countryCode, selectedLocale, birthDateIso(birthDateMillis!!)
                                                )
                                                ReferralInstallTracker.clearPendingCode(context)
                                                val token = result.optString("access_token")
                                                if (token.isNotBlank()) {
                                                    storeSession(AuthSession(token, result.optString("refresh_token"), email))
                                                } else {
                                                    message = appText("가입 요청이 접수됐습니다. 이메일 인증을 완료한 뒤 로그인해 주세요.")
                                                    mode = "login"
                                                }
                                            }
                                            else -> {
                                                SupabaseAuth.resetPassword(baseUrl, anonKey, email)
                                                message = appText("비밀번호 재설정 안내 메일을 요청했습니다. 받은편지함을 확인해 주세요.")
                                            }
                                        }
                                    } catch (cancelled: kotlinx.coroutines.CancellationException) {
                                        throw cancelled
                                    } catch (error: Exception) {
                                        val detail = error.message ?: "요청 중 오류가 발생했습니다."
                                        message = if (mode == "login" &&
                                            (detail.contains("Email not confirmed", ignoreCase = true) ||
                                             detail.contains("email_not_confirmed", ignoreCase = true))) {
                                            appText("이메일 인증이 필요합니다. 인증 메일을 확인하거나 다시 보내 주세요.")
                                        } else appText(detail)
                                    } finally {
                                        busy = false
                                    }
                                }
                            }
                        },
                        enabled = canSubmit,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).background(
                            if (canSubmit) n.action else Brush.horizontalGradient(listOf(n.surfaceSoft, n.surface)),
                            submitShape
                        ),
                        shape = submitShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = n.background,
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = n.muted
                        )
                    ) {
                        if (busy) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = n.cyan, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(appText("처리 중…"), color = n.muted)
                        }
                        else Text(
                            appText(when (mode) {
                                "login" -> "로그인"
                                "signup" -> "회원가입"
                                else -> "재설정 메일 보내기"
                            }),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (mode == "login" && email.contains("@")) {
                        TextButton(
                            enabled = !busy,
                            onClick = {
                                busy = true
                                message = ""
                                scope.launch {
                                    try {
                                        SupabaseAuth.resendSignupConfirmation(baseUrl, anonKey, email)
                                        message = appText("인증 메일을 다시 요청했습니다. 받은편지함과 스팸함을 확인해 주세요.")
                                    } catch (cancelled: kotlinx.coroutines.CancellationException) {
                                        throw cancelled
                                    } catch (error: Exception) {
                                        message = appText(error.message ?: "인증 메일을 다시 보내지 못했습니다.")
                                    } finally {
                                        busy = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(appText("인증 메일 다시 보내기")) }
                    }
                    if (message.isNotBlank()) {
                        NeonServiceIntro("notice",appText(message))
                    }
                    if (mode == "login") {
                        Text(
                            appText("처음 방문하셨나요? 게스트로 먼저 둘러볼 수 있어요."),
                            color = n.muted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    message = ""
                    busy = true
                    scope.launch {
                        try {
                            storeSession(SupabaseAuth.signInAnonymously(baseUrl, anonKey))
                        } catch (cancelled: kotlinx.coroutines.CancellationException) {
                            throw cancelled
                        } catch (error: Exception) {
                            message = appText(error.message ?: "게스트로 시작하지 못했습니다.")
                        } finally {
                            busy = false
                        }
                    }
                },
                enabled = !busy && countryAvailabilityLoaded && "KR" in availableSignupCountryCodes,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = n.cyan
                ),
                border = BorderStroke(1.dp, n.outline)
            ) {
                Text(appText(if (busy) "시작하는 중…" else "게스트로 시작하기"), fontWeight = FontWeight.SemiBold)
            }
            Text(
                appText("게스트 기록은 현재 기기에 연결되며, 앱 삭제·데이터 초기화·기기 변경 시 다시 접근하지 못할 수 있습니다."),
                color = n.muted,
                style = MaterialTheme.typography.labelSmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        }
        }
    }
}

