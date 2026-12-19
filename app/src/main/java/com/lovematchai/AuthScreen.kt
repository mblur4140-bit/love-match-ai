package com.lovematchai

import android.content.Context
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Context.authDataStore by preferencesDataStore(name = "love_match_auth")
private val AuthUrlKey = stringPreferencesKey("supabase_url")
private val AuthAnonKey = stringPreferencesKey("supabase_anon_key")
private val AuthAccessKey = stringPreferencesKey("access_token")
private val AuthRefreshKey = stringPreferencesKey("refresh_token")
private val AuthEmailKey = stringPreferencesKey("email")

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

    suspend fun signUp(url: String, key: String, email: String, password: String, nickname: String): JSONObject =
        request(url, key, "signup",
            JSONObject().put("email", email.trim()).put("password", password)
                .put("data", JSONObject().put("nickname", nickname.trim())))

    suspend fun refresh(url: String, key: String, refreshToken: String): AuthSession {
        val json = request(url, key, "token?grant_type=refresh_token", JSONObject().put("refresh_token", refreshToken))
        val access = json.optString("access_token")
        if (access.isBlank()) throw IllegalStateException("세션을 갱신할 수 없습니다.")
        return AuthSession(access, json.optString("refresh_token"), json.optJSONObject("user")?.optString("email").orEmpty())
    }

    suspend fun resetPassword(url: String, key: String, email: String): JSONObject =
        request(url, key, "recover", JSONObject().put("email", email.trim()))
}

@Composable
fun AuthGate(content: @Composable (email: String, connection: SupabaseConnection, onSignOut: () -> Unit) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var baseUrl by remember { mutableStateOf(BuildConfig.SUPABASE_URL) }
    var anonKey by remember { mutableStateOf(BuildConfig.SUPABASE_PUBLISHABLE_KEY) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var accessToken by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("login") }
    var configLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val saved = context.authDataStore.data.first()
        baseUrl = saved[AuthUrlKey].orEmpty().ifBlank { BuildConfig.SUPABASE_URL }
        anonKey = saved[AuthAnonKey].orEmpty().ifBlank { BuildConfig.SUPABASE_PUBLISHABLE_KEY }
        val savedAccess = saved[AuthAccessKey]
        val savedRefresh = saved[AuthRefreshKey]
        email = saved[AuthEmailKey].orEmpty()
        if (!savedAccess.isNullOrBlank() && !savedRefresh.isNullOrBlank() &&
            baseUrl.startsWith("https://") && anonKey.isNotBlank()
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
            } catch (_: Exception) {
                context.authDataStore.edit {
                    it.remove(AuthAccessKey)
                    it.remove(AuthRefreshKey)
                    it.remove(AuthEmailKey)
                }
                accessToken = null
            }
        }
        configLoaded = true
        loading = false
    }

    fun persistConfig() {
        scope.launch {
            context.authDataStore.edit {
                it[AuthUrlKey] = baseUrl.trim().trimEnd('/')
                it[AuthAnonKey] = anonKey.trim()
            }
        }
    }
    fun storeSession(session: AuthSession) {
        scope.launch {
            context.authDataStore.edit {
                it[AuthAccessKey] = session.accessToken
                it[AuthRefreshKey] = session.refreshToken
                it[AuthEmailKey] = session.email
            }
            email = session.email
            accessToken = session.accessToken
            password = ""
            message = "로그인되었습니다."
        }
    }
    fun signOut() {
        scope.launch {
            context.authDataStore.edit {
                it.remove(AuthAccessKey)
                it.remove(AuthRefreshKey)
                it.remove(AuthEmailKey)
            }
            accessToken = null
            message = "로그아웃했습니다."
        }
    }

    if (loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else if (!accessToken.isNullOrBlank()) {
        content(email, SupabaseConnection(baseUrl, anonKey, accessToken.orEmpty()), ::signOut)
    } else {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Text("LOVE MATCH AI", color = Rose, fontWeight = FontWeight.Bold)
            Text("마음을 연결하기 전에\n안전한 계정을 만들어요 💌", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 35.sp)
            Text("실제 회원가입과 로그인은 Supabase 프로젝트 설정 후 사용할 수 있습니다.", color = Ink.copy(alpha = .7f), fontSize = 13.sp)
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Lavender)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("서버 연결 설정", fontWeight = FontWeight.Bold)
                    OutlinedTextField(baseUrl, { baseUrl = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Supabase Project URL") }, placeholder = { Text("https://xxxx.supabase.co") })
                    OutlinedTextField(anonKey, { anonKey = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Supabase anon / publishable key") })
                    OutlinedButton(
                        onClick = {
                            if (baseUrl.startsWith("https://") && anonKey.isNotBlank()) {
                                persistConfig()
                                message = "서버 설정을 이 기기에 저장했습니다."
                            } else message = "https://로 시작하는 프로젝트 URL과 공개 anon key를 입력해 주세요."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("서버 설정 저장") }
                    Text("anon 또는 publishable 공개 키만 입력하세요. service_role 비밀 키는 절대 입력하지 마세요.", color = Ink.copy(alpha = .75f), fontSize = 11.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = mode == "login", onClick = { mode = "login"; message = "" }, label = { Text("로그인") })
                FilterChip(selected = mode == "signup", onClick = { mode = "signup"; message = "" }, label = { Text("회원가입") })
                FilterChip(selected = mode == "reset", onClick = { mode = "reset"; message = "" }, label = { Text("비밀번호 재설정") })
            }
            if (mode == "signup") OutlinedTextField(nickname, { nickname = it.take(20) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("닉네임 (최대 20자)") })
            OutlinedTextField(email, { email = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("이메일") })
            if (mode != "reset") OutlinedTextField(password, { password = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation(), label = { Text("비밀번호 (8자 이상)") })
            Button(
                onClick = {
                    if (!baseUrl.startsWith("https://") || anonKey.isBlank()) {
                        message = "먼저 Supabase 서버 URL과 공개 키를 저장해 주세요."
                    } else if (!email.contains("@")) {
                        message = "올바른 이메일 주소를 입력해 주세요."
                    } else if (mode != "reset" && password.length < 8) {
                        message = "비밀번호는 8자 이상 입력해 주세요."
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
                                        val result = SupabaseAuth.signUp(baseUrl, anonKey, email, password, nickname)
                                        val token = result.optString("access_token")
                                        if (token.isNotBlank()) {
                                            storeSession(AuthSession(token, result.optString("refresh_token"), email))
                                        } else {
                                            message = "가입 요청이 접수됐습니다. 이메일 인증 링크를 확인한 뒤 로그인해 주세요."
                                            mode = "login"
                                        }
                                    }
                                    else -> {
                                        SupabaseAuth.resetPassword(baseUrl, anonKey, email)
                                        message = "비밀번호 재설정 안내 메일을 요청했습니다. 받은편지함을 확인해 주세요."
                                    }
                                }
                            } catch (error: Exception) {
                                message = error.message ?: "요청 중 오류가 발생했습니다."
                            } finally {
                                busy = false
                            }
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text(when (mode) { "login" -> "로그인"; "signup" -> "회원가입"; else -> "재설정 메일 보내기" })
            }
            if (message.isNotBlank()) Text(message, color = Rose, fontSize = 13.sp, lineHeight = 19.sp)
            Text("회원가입은 Supabase Auth 이메일 설정을 따릅니다. 이메일 확인이 켜져 있으면 인증 완료 후 로그인할 수 있습니다.", color = Ink.copy(alpha = .65f), fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}
