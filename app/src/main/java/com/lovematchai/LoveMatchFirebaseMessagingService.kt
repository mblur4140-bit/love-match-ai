package com.lovematchai

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume


internal suspend fun <T> runBestEffortPreservingCancellation(operation: suspend () -> T): Result<T> =
    try {
        Result.success(operation())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }

internal object PushTokenOperationGate {
    private val mutex = Mutex()

    suspend fun <T> run(operation: suspend () -> T): T = mutex.withLock { operation() }
}

internal object PushTokenManager {
    suspend fun sync(context: Context, connection: SupabaseConnection, token: String? = null) =
        PushTokenOperationGate.run {
            val fcmToken = token ?: com.google.firebase.messaging.FirebaseMessaging.getInstance().token.awaitToken()
            register(context, connection.baseUrl, connection.anonKey, connection.accessToken, fcmToken)
        }

    suspend fun unregister(context: Context, connection: SupabaseConnection) =
        PushTokenOperationGate.run {
            val token = runBestEffortPreservingCancellation {
                com.google.firebase.messaging.FirebaseMessaging.getInstance().token.awaitToken()
            }.getOrNull() ?: return@run
            callRpc(connection.baseUrl, connection.anonKey, connection.accessToken, "unregister_push_device", JSONObject().put("p_token", token))
        }

    suspend fun registerFromSavedSession(context: Context, token: String) =
        PushTokenOperationGate.run {
            val saved = context.authDataStore.data.first()
            val url = saved[AuthUrlKey].orEmpty()
            val key = saved[AuthAnonKey].orEmpty()
            val access = saved[AuthAccessKey].orEmpty()
            if (url.isNotBlank() && key.isNotBlank() && access.isNotBlank()) {
                runBestEffortPreservingCancellation { register(context, url, key, access, token) }
            }
        }

    private suspend fun register(context: Context, url: String, key: String, access: String, token: String) {
        callRpc(url, key, access, "register_push_device", JSONObject().put("p_token", token))
    }

    private suspend fun callRpc(url: String, key: String, access: String, rpc: String, body: JSONObject) = withContext(Dispatchers.IO) {
        val http = (URL(url.trimEnd('/') + "/rest/v1/rpc/" + rpc).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("apikey", key)
            setRequestProperty("Authorization", "Bearer $access")
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        try {
            http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            if (code !in 200..299) {
                val error = http.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("푸시 토큰 등록 실패 ($code): ${error.take(160)}")
            }
        } finally { http.disconnect() }
    }
}

private suspend fun com.google.android.gms.tasks.Task<String>.awaitToken(): String =
    kotlinx.coroutines.suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { if (continuation.isActive) continuation.resume(it) }
        addOnFailureListener { if (continuation.isActive) continuation.resumeWith(Result.failure(it)) }
        addOnCanceledListener { continuation.cancel() }
    }

internal fun pushNotificationOpenTab(type: String?): Int =
    if (type == "announcement") 5 else 4

internal fun pushNotificationRequestCode(type: String?): Int =
    if (type == "announcement") 4105 else 4104

class LoveMatchFirebaseMessagingService : FirebaseMessagingService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        serviceScope.launch { PushTokenManager.registerFromSavedSession(applicationContext, token) }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "NBTI 종합심리검사 고객센터"
        val body = message.notification?.body ?: message.data["body"] ?: "새로운 고객센터 메시지가 도착했습니다."
        val isAnnouncement = message.data["type"] == "announcement"
        val channelId = if (isAnnouncement) "announcements" else "support_messages"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(NotificationChannel(
                channelId,
                if (isAnnouncement) "공지사항 알림" else "고객센터 알림",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = if (isAnnouncement) "서비스 공지와 중요한 소식" else "고객센터 문의와 답변 알림"
            })
        }
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", pushNotificationOpenTab(message.data["type"]))
        }
        val pending = PendingIntent.getActivity(this, pushNotificationRequestCode(message.data["type"]), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(applicationInfo.icon)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        runCatching { NotificationManagerCompat.from(this).notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification) }
    }
}
