package com.lovematchai

import android.content.Context
import android.content.ContextWrapper
import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewarded.ServerSideVerificationOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

private fun configuredRewardedAdUnitId(): String =
    BuildConfig.ADMOB_REWARDED_AD_UNIT_ID.takeIf { it.isNotBlank() }
        ?: if (BuildConfig.DEBUG) TEST_REWARDED_AD_UNIT_ID else ""

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private data class PointWallet(
    val balance: Int,
    val adsWatchedToday: Int,
    val adsRemainingToday: Int
)

private object PointWalletApi {
    private fun connection(url: String, method: String, session: SupabaseConnection): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("apikey", session.anonKey)
            setRequestProperty("Authorization", "Bearer ${session.accessToken}")
            setRequestProperty("Content-Type", "application/json")
        }

    suspend fun memberId(session: SupabaseConnection): String = withContext(Dispatchers.IO) {
        val http = connection(session.baseUrl.trimEnd('/') + "/auth/v1/user", "GET", session)
        try {
            val status = http.responseCode
            val body = (if (status in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw IllegalStateException("회원 인증 정보를 확인하지 못했습니다.")
            JSONObject(body).optString("id").takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("회원 식별 정보를 받지 못했습니다.")
        } finally { http.disconnect() }
    }

    suspend fun load(session: SupabaseConnection): PointWallet = withContext(Dispatchers.IO) {
        val http = connection(session.baseUrl.trimEnd('/') + "/rest/v1/rpc/get_point_wallet", "POST", session)
        http.doOutput = true
        try {
            http.outputStream.use { it.write("{}".toByteArray(Charsets.UTF_8)) }
            val status = http.responseCode
            val body = (if (status in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                throw IllegalStateException("포인트 서버를 확인할 수 없습니다. 포인트 SQL 마이그레이션 적용이 필요합니다.")
            }
            val row = JSONArray(body).optJSONObject(0) ?: JSONObject()
            PointWallet(
                balance = row.optInt("balance", 0),
                adsWatchedToday = row.optInt("ads_watched_today", 0),
                adsRemainingToday = row.optInt("ads_remaining_today", AppFeatureFlags.maxRewardedAdsPerDay)
            )
        } finally { http.disconnect() }
    }
}

@Composable
fun PointWalletCard(connection: SupabaseConnection) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var memberId by remember { mutableStateOf<String?>(null) }
    var wallet by remember { mutableStateOf<PointWallet?>(null) }
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }
    var loading by remember { mutableStateOf(true) }
    var adLoading by remember { mutableStateOf(false) }
    var rewardPending by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("서버 포인트를 확인하고 있습니다.") }

    fun loadAd(userId: String) {
        val adUnitId = configuredRewardedAdUnitId()
        if (adUnitId.isBlank()) {
            rewardedAd = null
            adLoading = false
            message = "광고 서비스가 아직 출시 설정되지 않았습니다."
            return
        }
        adLoading = true
        RewardedAd.load(
            context,
            adUnitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    val options = ServerSideVerificationOptions.Builder()
                        .setUserId(userId)
                        .setCustomData("love-match-ai-points-v1")
                        .build()
                    ad.setServerSideVerificationOptions(options)
                    rewardedAd = ad
                    adLoading = false
                    if (message.startsWith("광고를 불러오지")) message = "광고를 시청하면 ${AppFeatureFlags.pointsPerRewardedAd}P가 적립됩니다."
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    adLoading = false
                    message = "광고를 불러오지 못했어요. 잠시 후 다시 시도해 주세요."
                }
            }
        )
    }

    suspend fun refreshWallet() {
        wallet = PointWalletApi.load(connection)
    }

    LaunchedEffect(connection.accessToken) {
        loading = true
        try {
            memberId = PointWalletApi.memberId(connection)
            refreshWallet()
            message = "광고를 완료하면 서버 검증 후 ${AppFeatureFlags.pointsPerRewardedAd}P가 적립됩니다."
            MobileAds.initialize(context as Context)
            loadAd(memberId!!)
        } catch (error: Exception) {
            message = error.message ?: "포인트 정보를 불러오지 못했습니다."
        } finally {
            loading = false
        }
    }

    Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            Modifier.fillMaxWidth().padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("💎 LOVE 포인트 지갑", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
                Text("${wallet?.balance ?: 0}", fontSize = 31.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(5.dp))
                Text("P", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.weight(1f))
                Text("오늘 광고 ${wallet?.adsWatchedToday ?: 0}/${AppFeatureFlags.maxRewardedAdsPerDay}회", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
            LinearProgressIndicator(
                progress = { ((wallet?.adsWatchedToday ?: 0) / AppFeatureFlags.maxRewardedAdsPerDay.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val ad = rewardedAd
                    val userId = memberId
                    if (ad == null || userId == null) {
                        if (userId != null && !adLoading) loadAd(userId)
                        message = "광고를 준비하고 있어요. 잠시 후 다시 눌러 주세요."
                    } else if ((wallet?.adsRemainingToday ?: 0) <= 0) {
                        message = "오늘의 광고 포인트 적립 한도 10회를 모두 사용했어요."
                    } else {
                        rewardPending = true
                        message = "광고 시청을 완료해 주세요. 보상은 구글 서버 검증 후 지급됩니다."
                        var earnedReward = false
                        ad.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                rewardedAd = null
                                loadAd(userId)
                                if (!earnedReward) {
                                    rewardPending = false
                                    message = "광고 시청이 완료되지 않아 포인트가 적립되지 않았습니다."
                                }
                            }
                            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                                rewardedAd = null
                                rewardPending = false
                                message = "광고를 재생하지 못했습니다. 다시 시도해 주세요."
                                loadAd(userId)
                            }
                        }
                        val adsBefore = wallet?.adsWatchedToday ?: 0
                        val activity = context.findActivity()
                        if (activity == null) {
                            rewardPending = false
                            message = "광고를 표시할 화면을 확인할 수 없습니다. 다시 시도해 주세요."
                        } else ad.show(activity) {
                            earnedReward = true
                            scope.launch {
                                message = "광고 완료 확인 중... 포인트 지급을 서버에서 확인하고 있습니다."
                                var confirmed = false
                                for (attempt in 1..8) {
                                    delay(1500)
                                    runCatching { refreshWallet() }
                                    if ((wallet?.adsWatchedToday ?: 0) > adsBefore) {
                                        confirmed = true
                                        break
                                    }
                                }
                                rewardPending = false
                                message = if (confirmed) "서버에서 광고 보상을 확인했습니다. 포인트를 갱신했어요."
                                    else "광고 시청은 완료됐어요. 보상 검증이 진행 중입니다. 잠시 후 새로고침해 주세요."
                            }
                        }
                    }
                },
                enabled = AppFeatureFlags.rewardedAdsEnabled && (BuildConfig.DEBUG || BuildConfig.ADMOB_REWARDED_AD_UNIT_ID.isNotBlank()) && !loading && !adLoading && !rewardPending && (wallet?.adsRemainingToday ?: 0) > 0,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp)
            ) {
                Text(
                    when {
                        loading -> "포인트 확인 중..."
                        rewardPending -> "보상 확인 중..."
                        adLoading -> "광고 준비 중..."
                        (wallet?.adsRemainingToday ?: 0) <= 0 -> "오늘 광고 적립 완료"
                        rewardedAd == null -> "광고 준비하기"
                        else -> "광고 보고 ${AppFeatureFlags.pointsPerRewardedAd}P 적립하기"
                    }
                )
            }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        loading = true
                        runCatching { refreshWallet() }
                            .onSuccess { message = "포인트 잔액을 새로고침했습니다." }
                            .onFailure { message = it.message ?: "새로고침에 실패했습니다." }
                        loading = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("포인트 잔액 새로고침") }
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            Text("포인트가 필요할 때 직접 선택해 광고를 시청할 수 있어요. 광고 1회 완료 시 ${AppFeatureFlags.pointsPerRewardedAd}P · 하루 최대 ${AppFeatureFlags.maxRewardedAdsPerDay}회 · 한국 시간 자정 초기화. 광고를 보지 않아도 기본 기능은 이용할 수 있습니다.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        }
    }
}
