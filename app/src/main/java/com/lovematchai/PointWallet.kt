package com.lovematchai

import android.content.Context
import android.content.ContextWrapper
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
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
import java.util.UUID

private const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

private object RewardedAdsSdk {
    @Volatile private var initialized = false

    @Synchronized
    fun initialize(context: Context) {
        if (!initialized) {
            MobileAds.initialize(context.applicationContext)
            initialized = true
        }
    }
}

private fun configuredRewardedAdUnitId(): String = AppFeatureFlags.pointsAdUnitId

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
    var showAdHelp by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("서버 포인트를 확인하고 있습니다.") }

    fun loadAd(userId: String) {
        if (!AppFeatureFlags.pointsAdsEnabled) { rewardedAd = null; adLoading = false; return }
        if (adLoading || rewardedAd != null) return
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

    LaunchedEffect(connection.accessToken, AppFeatureFlags.pointsAdsEnabled) {
        loading = true
        try {
            memberId = PointWalletApi.memberId(connection)
            refreshWallet()
            message = when {
                !AppFeatureFlags.countryAdsEnabled -> "현재 국가에서는 광고가 제공되지 않습니다."
                !AppFeatureFlags.pointsAdsEnabled -> "관리자 테스트 모드: 광고가 꺼져 있습니다. 일반 회원에게는 영향을 주지 않습니다."
                else -> "광고는 선택 사항입니다. 시청 완료 후 서버 검증을 거쳐 포인트가 적립됩니다."
            }
            if (AppFeatureFlags.pointsAdsEnabled) {
                MobileAds.initialize(context.applicationContext)
                loadAd(memberId!!)
            } else {
                rewardedAd = null
                adLoading = false
            }
        } catch (error: Exception) {
            message = error.message ?: "포인트 정보를 불러오지 못했습니다."
        } finally {
            loading = false
        }
    }

    // A failed SDK callback must not leave the button permanently stuck in a loading state.
    LaunchedEffect(adLoading) {
        if (adLoading) {
            delay(20_000)
            if (adLoading) {
                adLoading = false
                message = "광고 준비가 지연되고 있어요. 인터넷 연결을 확인한 뒤 다시 시도해 주세요."
            }
        }
    }

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Theme2Design.palette.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.palette.outline)) {
        Column(
            Modifier.fillMaxWidth().padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (Theme2Design.active) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Theme2ShowcaseArt("coin",Modifier.size(58.dp))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text("보유 포인트",color=Theme2Design.palette.muted,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
                        Text(wallet?.balance?.let { "$it P" } ?: "—",color=Theme2Design.palette.primary,
                            fontSize=32.sp,fontWeight=FontWeight.ExtraBold)
                    }
                }
                Text(appText("오늘 광고 ${wallet?.adsWatchedToday?.toString() ?: "—"}/${AppFeatureFlags.maxRewardedAdsPerDay}회"),
                    color=Theme2Design.palette.muted,fontSize=12.sp)
                if(wallet != null && AppFeatureFlags.maxRewardedAdsPerDay > 0) LinearProgressIndicator(
                    progress={ ((wallet?.adsWatchedToday ?: 0) / AppFeatureFlags.maxRewardedAdsPerDay.toFloat()).coerceIn(0f,1f) },
                    modifier=Modifier.fillMaxWidth().height(7.dp),color=Theme2Design.palette.primary,
                    trackColor=Theme2Design.palette.primarySoft)
            } else {
                Text(appText("💎 LOVE 포인트 지갑"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Theme2Design.palette.ink)
                Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
                    Text(appText("${wallet?.balance ?: 0}"), fontSize = 31.sp, fontWeight = FontWeight.ExtraBold, color = Theme2Design.palette.primary)
                    Spacer(Modifier.width(5.dp))
                    Text(appText("P"), fontWeight = FontWeight.Bold, color = Theme2Design.palette.ink)
                    Spacer(Modifier.weight(1f))
                    Text(appText("오늘 광고 ${wallet?.adsWatchedToday ?: 0}/${AppFeatureFlags.maxRewardedAdsPerDay}회"), color = Theme2Design.palette.muted, style = MaterialTheme.typography.labelMedium)
                }
                LinearProgressIndicator(
                    progress = { ((wallet?.adsWatchedToday ?: 0) / AppFeatureFlags.maxRewardedAdsPerDay.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(), color = Theme2Design.palette.primary,
                    trackColor = Theme2Design.palette.primarySoft
                )
            }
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
                            override fun onAdShowedFullScreenContent() {
                                message = "광고가 재생 중입니다. 광고 화면의 닫기 버튼이 나타날 때까지 잠시 기다려 주세요."
                            }

                            override fun onAdDismissedFullScreenContent() {
                                rewardedAd = null
                                if (!earnedReward) {
                                    rewardPending = false
                                    message = "광고 시청이 완료되지 않아 포인트가 적립되지 않았습니다. 원하시면 다시 시도할 수 있어요."
                                } else {
                                    // Keep the send/reward button locked until the SSV credit is checked below.
                                    message = "광고 시청 완료를 확인했습니다. 서버 포인트를 확인하고 있어요."
                                }
                                loadAd(userId)
                            }
                            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                                rewardedAd = null
                                rewardPending = false
                                message = "광고 재생을 시작하지 못했습니다. 포인트는 차감되지 않았습니다. 다시 시도해 주세요."
                                loadAd(userId)
                            }
                        }
                        val adsBefore = wallet?.adsWatchedToday ?: 0
                        val activity = context.findActivity()
                        if (activity == null || activity.isFinishing || activity.isDestroyed) {
                            rewardPending = false
                            message = "광고를 표시할 화면을 확인할 수 없습니다. 화면으로 돌아온 뒤 다시 시도해 주세요."
                        } else {
                            runCatching {
                                ad.show(activity) {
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
                            }.onFailure {
                                rewardedAd = null
                                rewardPending = false
                                message = "광고를 열지 못했습니다. 앱을 다시 열거나 잠시 후 다시 시도해 주세요."
                                loadAd(userId)
                            }
                        }
                    }
                },
                enabled = AppFeatureFlags.pointsAdsEnabled && AppFeatureFlags.rewardedAdsEnabled && (BuildConfig.DEBUG || BuildConfig.ADMOB_REWARDED_AD_UNIT_ID.isNotBlank()) && !loading && !adLoading && !rewardPending && (wallet?.adsRemainingToday ?: 0) > 0,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(if (Theme2Design.active) 28.dp else 15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Theme2Design.palette.primary)
            ) {
                Text(
                    when {
                        !AppFeatureFlags.countryAdsEnabled -> "현재 국가에서는 광고 미제공"
                        !AppFeatureFlags.pointsAdsEnabled -> "관리자 테스트 모드 · 광고 OFF"
                        loading -> "포인트 확인 중..."
                        rewardPending -> "보상 확인 중..."
                        adLoading -> "광고 준비 중..."
                        Theme2Design.active && wallet == null -> "포인트 확인 필요"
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
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)
            ) { Text(appText("포인트 잔액 새로고침")) }
            if (rewardPending) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft)
                Text(appText("보상은 광고 시청 완료만으로 즉시 확정되지 않을 수 있습니다. 구글 서버 검증이 끝나면 잔액에 반영됩니다."),
                    color = Theme2Design.palette.muted, style = MaterialTheme.typography.labelSmall)
            }
            if (!AppFeatureFlags.countryAdsEnabled) Text(appText("현재 국가에서는 광고가 제공되지 않습니다."), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            else if (!AppFeatureFlags.pointsAdsEnabled) Text(appText("관리자 테스트 모드에서만 광고가 숨겨져 있습니다. 광고 설정을 켜면 다시 표시됩니다."), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            Text(appText(message), color = Theme2Design.palette.ink, style = MaterialTheme.typography.bodySmall)
            TextButton(
                onClick = { showAdHelp = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text(appText("광고가 닫히지 않거나 보상이 안 들어왔나요?")) }
            Text(appText("광고는 회원이 원할 때만 시청합니다. 1회 완료 시 ${AppFeatureFlags.pointsPerRewardedAd}P · 하루 최대 ${AppFeatureFlags.maxRewardedAdsPerDay}회 · 한국 시간 자정 초기화. 광고를 보지 않아도 기본 기능은 이용할 수 있습니다."),
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        }
    }

    if (showAdHelp) {
        AlertDialog(
            onDismissRequest = { showAdHelp = false },
            title = { Text(appText("광고 화면·포인트 문제 해결")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(appText("광고 화면이 닫히지 않을 때"))
                    Text(appText("1. 광고에 표시되는 X 또는 닫기 버튼이 활성화될 때까지 기다려 주세요."))
                    Text(appText("2. 닫기 버튼이 없다면 휴대전화의 뒤로가기를 한 번 눌러 보세요."))
                    Text(appText("3. 화면이 멈춘 경우 앱을 다시 열어 주세요. 광고 자체의 닫기 기능은 Google 광고 화면이 제어하므로 앱이 강제로 닫을 수는 없습니다."))
                    HorizontalDivider()
                    Text(appText("광고를 끝까지 봤는데 포인트가 안 들어왔을 때"))
                    Text(appText("1. 잠시 기다린 뒤 포인트 잔액 새로고침을 눌러 주세요."))
                    Text(appText("2. 서버 검증이 늦어질 수 있으니 같은 광고를 연속으로 누르지 마세요."))
                    Text(appText("3. 시청 완료 전에 나간 광고는 보상이 지급되지 않을 수 있습니다."))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showAdHelp = false
                    scope.launch {
                        runCatching { refreshWallet() }
                            .onSuccess { message = "서버 포인트 잔액을 다시 확인했습니다." }
                            .onFailure { message = it.message ?: "포인트 확인에 실패했습니다." }
                    }
                }) { Text(appText("확인하고 잔액 새로고침")) }
            },
            dismissButton = { TextButton(onClick = { showAdHelp = false }) { Text(appText("닫기")) } }
        )
    }
}


internal data class PointShopProduct(val key:String,val title:String,val description:String,val icon:String,val price:Int,val owned:Boolean)

internal object PointsShopSettingsApi {
    private suspend fun rpc(connection: SupabaseConnection, name:String, body:JSONObject=JSONObject()):String = withContext(Dispatchers.IO) {
        val http=(URL(connection.baseUrl.trimEnd('/')+"/rest/v1/rpc/"+name).openConnection() as HttpURLConnection).apply {
            requestMethod="POST"; connectTimeout=15000; readTimeout=15000
            setRequestProperty("apikey",connection.anonKey)
            setRequestProperty("Authorization","Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type","application/json"); doOutput=true
        }
        try {
            http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code=http.responseCode
            val response=(if(code in 200..299) http.inputStream else http.errorStream)?.bufferedReader()?.use{it.readText()}.orEmpty()
            if(code !in 200..299) throw IllegalStateException(when {
                response.contains("insufficient_points")->"포인트가 부족합니다."
                response.contains("shop_product_already_owned")->"이미 보유한 상품입니다."
                response.contains("shop_product_unavailable")->"판매가 종료된 상품입니다."
                else -> "상점 요청 오류 ($code): "+response.take(140)
            })
            response
        } finally { http.disconnect() }
    }
    suspend fun catalog(connection:SupabaseConnection):List<PointShopProduct> {
        val rows=JSONArray(rpc(connection,"get_point_shop_catalog"))
        return (0 until rows.length()).mapNotNull { i -> rows.optJSONObject(i)?.let { PointShopProduct(
            it.optString("product_key"),it.optString("title"),it.optString("description"),
            it.optString("icon","✦"),it.optInt("price_points"),it.optBoolean("owned")
        ) } }
    }
    suspend fun buy(connection:SupabaseConnection,key:String):JSONObject =
        JSONObject(rpc(connection,"buy_point_shop_product",JSONObject()
            .put("p_product_key",key).put("p_idempotency_key",UUID.randomUUID().toString())))
    suspend fun inventory(connection:SupabaseConnection):List<JSONObject> {
        val rows=JSONArray(rpc(connection,"get_my_point_shop_inventory"))
        return (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
    }
    suspend fun equip(connection:SupabaseConnection,key:String,equipped:Boolean):JSONObject =
        JSONObject(rpc(connection,"equip_point_shop_product",JSONObject().put("p_product_key",key).put("p_equipped",equipped)))
    suspend fun useCoreDnaReset(connection:SupabaseConnection,purchaseId:String):JSONObject =
        JSONObject(rpc(connection,"use_core_dna_reset",JSONObject().put("p_purchase_id",purchaseId)))
    suspend fun enabled(connection: SupabaseConnection): Boolean = withContext(Dispatchers.IO) {
        val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/get_points_shop_enabled").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12000
            readTimeout = 12000
            setRequestProperty("apikey", connection.anonKey)
            setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        try {
            http.outputStream.use { it.write("{}".toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val body = (if (code in 200..299) http.inputStream else http.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("상점 설정을 불러오지 못했습니다.")
            body.trim().trim('"').toBooleanStrictOrNull() ?: true
        } finally { http.disconnect() }
    }
}

@Composable
private fun Theme2PointToken(modifier: Modifier = Modifier, large: Boolean = false) {
    Canvas(modifier) {
        val c=center
        val r=size.minDimension*.34f
        val gold=Color(0xFFD4B36F)
        val lavender=Color(0xFF9B7ABB)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFFDF5),Color(0xFFF7EACB),Color(0xFFE4C98D)),c,r*1.8f),r*1.55f,c)
        drawCircle(gold,r*1.22f,c,style=Stroke(2.dp.toPx()))
        drawCircle(Color.White.copy(alpha=.8f),r*.92f,c,style=Stroke(1.dp.toPx()))
        drawCircle(lavender.copy(alpha=.16f),r*.68f,c)
        val p=Path().apply {
            moveTo(c.x,c.y-r*.52f)
            cubicTo(c.x+r*.1f,c.y-r*.22f,c.x+r*.52f,c.y-r*.16f,c.x+r*.45f,c.y+r*.18f)
            cubicTo(c.x+r*.35f,c.y+r*.55f,c.x-r*.35f,c.y+r*.55f,c.x-r*.45f,c.y+r*.18f)
            cubicTo(c.x-r*.52f,c.y-r*.16f,c.x-r*.1f,c.y-r*.22f,c.x,c.y-r*.52f)
            close()
        }
        drawPath(p,Brush.linearGradient(listOf(Color(0xFFFFF8E6),gold)))
        drawCircle(Color.White.copy(alpha=.85f),r*.07f,Offset(c.x-r*.64f,c.y-r*.62f))
        drawCircle(Color.White.copy(alpha=.75f),r*.05f,Offset(c.x+r*.68f,c.y+r*.48f))
    }
}

@Composable
private fun Theme2ShopItemMark(modifier: Modifier = Modifier, index: Int = 0) {
    Canvas(modifier) {
        val c=center
        val r=size.minDimension*.29f
        val colors=listOf(Color(0xFF9B7ABB),Color(0xFFD99AB8),Color(0xFFD1B477),Color(0xFF9E9BCB))
        val main=colors[index.mod(colors.size)]
        drawCircle(Brush.radialGradient(listOf(Color.White,main.copy(alpha=.2f),Color(0xFFF8F0FA)),c,r*2.1f),r*1.8f,c)
        drawCircle(main.copy(alpha=.55f),r*1.3f,c,style=Stroke(1.2.dp.toPx()))
        when(index.mod(4)) {
            0 -> {
                drawCircle(main,r*.48f,c,style=Stroke(2.dp.toPx()))
                drawCircle(Color.White,r*.2f,c)
            }
            1 -> {
                val p=Path().apply { moveTo(c.x,c.y-r*.62f); cubicTo(c.x-r*.8f,c.y-r*.05f,c.x-r*.45f,c.y+r*.62f,c.x,c.y+r*.48f); cubicTo(c.x+r*.45f,c.y+r*.62f,c.x+r*.8f,c.y-r*.05f,c.x,c.y-r*.62f); close() }
                drawPath(p,main)
            }
            2 -> {
                drawCircle(main,r*.42f,c)
                drawCircle(Color(0xFFFFF7E5),r*.2f,c)
            }
            else -> {
                drawLine(main,Offset(c.x-r*.5f,c.y),Offset(c.x+r*.5f,c.y),2.dp.toPx())
                drawLine(main,Offset(c.x,c.y-r*.5f),Offset(c.x,c.y+r*.5f),2.dp.toPx())
                drawCircle(main,r*.18f,c)
            }
        }
        drawCircle(Color(0xFFD6B879),r*.09f,Offset(c.x+r*.95f,c.y-r*.82f))
    }
}

@Composable
internal fun PointsShopScreen(connection: SupabaseConnection, modifier: Modifier = Modifier, onBack: () -> Unit = {}, onCoreDnaResetApplied: () -> Unit = {}, onCosmeticsChanged: (JSONObject) -> Unit = {}) {
    val scope=rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    var products by remember { mutableStateOf<List<PointShopProduct>>(emptyList()) }
    var inventory by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var wallet by remember { mutableStateOf<PointWallet?>(null) }
    var pendingResetPurchaseId by remember { mutableStateOf<String?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var buying by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("상점 상품을 불러오는 중입니다.") }
    suspend fun refresh() {
        products=PointsShopSettingsApi.catalog(connection)
        inventory=PointsShopSettingsApi.inventory(connection)
        wallet=PointWalletApi.load(connection)
    }
    LaunchedEffect(connection.accessToken) {
        loading=true
        try { refresh(); message="포인트로 꾸밀 수 있는 아이템입니다." }
        catch(e:Exception) { message=e.message ?: "상점 정보를 불러오지 못했습니다." }
        finally { loading=false }
    }
    Column(
        modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Theme2Design.palette.background, Theme2Design.palette.surfaceSoft, Theme2Design.palette.background)))
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
            TextButton(onClick=onBack) { Text("‹ 돌아가기",color=Theme2Design.palette.primary) }
            Spacer(Modifier.weight(1f))
            if (Theme2Design.active) {
                Text("LOVE POINT SHOP",color=Theme2Design.palette.primary,fontWeight=FontWeight.ExtraBold,fontSize=11.sp,letterSpacing=1.1.sp)
                Theme2PointToken(Modifier.size(48.dp))
            } else {
                Theme2VectorBadge(R.drawable.theme2_scene_growth, 62.dp)
                Text("LOVE POINT SHOP",color=Theme2Design.palette.ink,fontWeight=FontWeight.ExtraBold,fontSize=16.sp)
            }
        }
        Card(shape=RoundedCornerShape(if (Theme2Design.active) 28.dp else 24.dp),
            colors=CardDefaults.cardColors(containerColor=if (Theme2Design.active) Color(0xFFFFFCFF) else Theme2Design.palette.surface),
            border=androidx.compose.foundation.BorderStroke(1.dp,if (Theme2Design.active) Color(0xFFE5D6EF) else Theme2Design.palette.outline),
            elevation=CardDefaults.cardElevation(defaultElevation=if (Theme2Design.active) 3.dp else 0.dp)) {
            Column(Modifier.fillMaxWidth().padding(if (Theme2Design.active) 19.dp else 18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                if (Theme2Design.active) {
                    Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        Theme2PointToken(Modifier.size(76.dp),large=true)
                        Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            Text("마음을 모아 특별한 순간을 열어보세요",color=Theme2Design.palette.ink,fontWeight=FontWeight.Bold,fontSize=17.sp)
                            Text("POINT WALLET · 나의 보유 포인트",color=Theme2Design.palette.muted,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=.7.sp)
                        }
                    }
                } else {
                    Text("마음을 모아 특별한 순간을 열어보세요",color=Theme2Design.palette.ink,fontWeight=FontWeight.Bold,fontSize=18.sp)
                }
                Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                    Text("내 포인트",color=Theme2Design.palette.muted)
                    Spacer(Modifier.weight(1f))
                    Text("${wallet?.balance ?: 0} P",color=if (Theme2Design.active) Color(0xFF8865AC) else Theme2Design.palette.primary,fontWeight=FontWeight.ExtraBold,fontSize=if (Theme2Design.active) 27.sp else 23.sp)
                }
                Text("포인트로 프로필과 대화 공간을 꾸밀 수 있어요.",color=Theme2Design.palette.muted,fontSize=13.sp)
            }
        }
        Text("추천 아이템",color=Theme2Design.palette.ink,fontWeight=FontWeight.ExtraBold,fontSize=18.sp)
        if(loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft)
        val unusedCoreResetItems = inventory.filter { it.optString("product_key") == "core_dna_reset" && it.isNull("consumed_at") }
        products.forEach { product ->
            Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=Theme2Design.palette.surface),
                border=androidx.compose.foundation.BorderStroke(1.dp,Theme2Design.palette.outline)) {
                Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    if (Theme2Design.active) {
                        Theme2ShopItemMark(Modifier.size(58.dp), index = products.indexOf(product))
                    } else {
                        Surface(shape=RoundedCornerShape(15.dp),color=Theme2Design.palette.primarySoft,modifier=Modifier.size(54.dp)) {
                            Box(contentAlignment=androidx.compose.ui.Alignment.Center) { Text(product.icon,fontSize=27.sp) }
                        }
                    }
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text(product.title,color=Theme2Design.palette.ink,fontWeight=FontWeight.Bold)
                        Text(product.description,color=Theme2Design.palette.muted,fontSize=12.sp)
                        Text("${product.price} P",color=Theme2Design.palette.primary,fontWeight=FontWeight.ExtraBold)
                    }
                    if(product.key == "core_dna_reset") {
                        Column(horizontalAlignment=androidx.compose.ui.Alignment.End, verticalArrangement=Arrangement.spacedBy(5.dp)) {
                            Text("보유 ${unusedCoreResetItems.size}개",color=Theme2Design.palette.primary,fontWeight=FontWeight.Bold,fontSize=11.sp)
                            Button(onClick={
                                scope.launch {
                                    buying=product.key
                                    try {
                                        PointsShopSettingsApi.buy(connection,product.key)
                                        refresh()
                                        message="코어 DNA 검사 초기화권을 구매했어요. 보유 수량에서 사용할 수 있습니다."
                                    } catch(e:Exception) { message=e.message ?: "구매에 실패했습니다." }
                                    finally { buying=null }
                                }
                            },enabled=buying==null && !loading,colors=ButtonDefaults.buttonColors(containerColor=Theme2Design.palette.primary),
                                contentPadding=PaddingValues(horizontal=12.dp,vertical=7.dp)) {
                                Text(if(buying==product.key) "구매 중" else "구매",color=Color.White,fontWeight=FontWeight.Bold)
                            }
                            if(unusedCoreResetItems.isNotEmpty()) {
                                OutlinedButton(onClick={
                                    pendingResetPurchaseId=unusedCoreResetItems.first().optString("id")
                                    showResetConfirm=true
                                },enabled=buying==null && !loading,colors=ButtonDefaults.outlinedButtonColors(containerColor=Theme2Design.palette.surface,contentColor=Theme2Design.palette.primary),contentPadding=PaddingValues(horizontal=10.dp,vertical=6.dp)) {
                                    Text("초기화권 사용",color=Theme2Design.palette.primary,fontSize=11.sp)
                                }
                            }
                        }
                    } else if(product.owned) {
                        val ownedItem=inventory.firstOrNull { it.optString("product_key")==product.key && it.isNull("consumed_at") }
                        val equipped=ownedItem?.optBoolean("equipped",false)==true
                        Column(horizontalAlignment=androidx.compose.ui.Alignment.End,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            Text(if(equipped) "장착 중" else "보유 중",color=Theme2Design.palette.primary,fontWeight=FontWeight.Bold,fontSize=11.sp)
                            if(product.key in setOf("rose_frame","gold_chat","star_badge","garden_avatar")) {
                                OutlinedButton(onClick={ scope.launch {
                                    buying=product.key
                                    try { PointsShopSettingsApi.equip(connection,product.key,!equipped); refresh(); onCosmeticsChanged(CloudProfileApi.load(connection)); message=if(equipped) "장착을 해제했어요." else "장착했어요. 프로필과 편지 화면에 적용됩니다." }
                                    catch(e:Exception) { message=e.message ?: "장착에 실패했습니다." }
                                    finally { buying=null }
                                } },enabled=buying==null && !loading,colors=ButtonDefaults.outlinedButtonColors(containerColor=Theme2Design.palette.surface,contentColor=Theme2Design.palette.primary),contentPadding=PaddingValues(horizontal=10.dp,vertical=6.dp)) {
                                    Text(if(buying==product.key) "적용 중" else if(equipped) "해제" else "장착",color=Theme2Design.palette.primary,fontSize=11.sp)
                                }
                            }
                        }
                    } else {
                        Button(onClick={
                            scope.launch {
                                buying=product.key
                                try {
                                    PointsShopSettingsApi.buy(connection,product.key)
                                    refresh()
                                    message="${product.title} 아이템을 구매했어요. 내 보관함에 추가되었습니다."
                                } catch(e:Exception) { message=e.message ?: "구매에 실패했습니다." }
                                finally { buying=null }
                            }
                        },enabled=buying==null && !loading,colors=ButtonDefaults.buttonColors(containerColor=Theme2Design.palette.primary),
                            contentPadding=PaddingValues(horizontal=12.dp,vertical=8.dp)) {
                            Text(if(buying==product.key) "구매 중" else "구매",color=Color.White,fontWeight=FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if(!loading && products.isEmpty()) Text("현재 판매 중인 상품이 없습니다.",color=Theme2Design.palette.muted)
        Text(message,color=Theme2Design.palette.ink,fontSize=12.sp)
        OutlinedButton(onClick={scope.launch {
            loading=true
            try { refresh(); message="상점과 포인트 잔액을 새로고침했습니다." }
            catch(e:Exception) { message=e.message ?: "새로고침 실패" }
            finally { loading=false }
        }},modifier=Modifier.fillMaxWidth(),enabled=!loading && buying==null,colors=ButtonDefaults.outlinedButtonColors(containerColor=Theme2Design.palette.surface,contentColor=Theme2Design.palette.primary)) {
            Text("상점 새로고침",color=Theme2Design.palette.primary)
        }
    }
    if(showResetConfirm) {
        AlertDialog(
            onDismissRequest={ showResetConfirm=false; pendingResetPurchaseId=null },
            title={ Text("코어 DNA 검사 초기화") },
            text={ Text("기존 코어 DNA 검사 진행 상황과 완료 단계, 질문 기록을 초기화하고 처음부터 다시 검사할 수 있게 됩니다. 초기화권 1개를 사용합니다. 계속할까요?") },
            confirmButton={
                TextButton(onClick={
                    val purchaseId=pendingResetPurchaseId
                    if(purchaseId!=null) scope.launch {
                        buying="core_dna_reset"
                        try {
                            PointsShopSettingsApi.useCoreDnaReset(connection,purchaseId)
                            CoreDnaProgressStore.clear(context,connection.accessToken)
                            AssessmentQuestionHistory.clearLocal(context,connection,AssessmentQuestionRotation.ASSESSMENT_KEY)
                            refresh()
                            message="코어 DNA 검사가 초기화되었습니다. 첫 단계부터 다시 시작할 수 있어요."
                            onCoreDnaResetApplied()
                        } catch(e:Exception) { message=e.message ?: "초기화에 실패했습니다." }
                        finally { buying=null; showResetConfirm=false; pendingResetPurchaseId=null }
                    } else showResetConfirm=false
                },enabled=buying==null) { Text("초기화권 사용") }
            },
            dismissButton={ TextButton(onClick={ showResetConfirm=false; pendingResetPurchaseId=null }) { Text("취소") } }
        )
    }
}
