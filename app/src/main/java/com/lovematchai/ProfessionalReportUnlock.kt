package com.lovematchai

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewarded.ServerSideVerificationOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

private const val REPORT_UNLOCK_CUSTOM_PREFIX = "love-match-ai-report-v1"

internal fun reportUnlockFingerprint(report: ProfessionalRelationshipReport): String {
    val canonical = buildString {
        append(if (report.unlockScope == "core") "CORE_DNA" else report.context.name).append('|').append(report.headline).append('|').append(report.overview).append('|').append(report.confidence)
        report.sections.forEach { append('|').append(it.title).append('|').append(it.finding).append('|').append(it.evidence).append('|').append(it.practicalGuidance) }
        report.sharedStrengths.forEach { append('|').append(it) }
        report.adjustmentPoints.forEach { append('|').append(it) }
        report.conversationPlan.forEach { append('|').append(it) }
        report.weeklyPractice.forEach { append('|').append(it) }
        append('|').append(report.limitations)
    }
    return MessageDigest.getInstance("SHA-256")
        .digest(canonical.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
}

private fun Context.reportUnlockActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.reportUnlockActivity()
    else -> null
}

private object ProfessionalReportUnlockApi {
    private fun connection(url: String, method: String, session: SupabaseConnection): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("apikey", session.anonKey)
            setRequestProperty("Authorization", "Bearer ${session.accessToken}")
            setRequestProperty("Content-Type", "application/json")
        }

    suspend fun memberId(session: SupabaseConnection): String {
        val http = connection(session.baseUrl.trimEnd('/') + "/auth/v1/user", "GET", session)
        try {
            val status = http.responseCode
            val body = (if (status in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) error("회원 인증을 확인하지 못했습니다.")
            return JSONObject(body).optString("id").takeIf { it.isNotBlank() }
                ?: error("회원 식별 정보를 받지 못했습니다.")
        } finally { http.disconnect() }
    }

    suspend fun isUnlocked(session: SupabaseConnection, reportKey: String, reportScope: String): Boolean {
        val encoded = URLEncoder.encode(reportKey, "UTF-8")
        val url = session.baseUrl.trimEnd('/') +
            "/rest/v1/professional_report_unlocks?select=report_key&report_key=eq.$encoded&relationship_context=eq.$reportScope&report_version=eq.1&limit=1"
        val http = connection(url, "GET", session)
        try {
            val status = http.responseCode
            val body = (if (status in 200..299) http.inputStream else http.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) error("리포트 해제 기록을 확인하지 못했습니다.")
            return JSONArray(body).length() > 0
        } finally { http.disconnect() }
    }
}

@Composable
fun ProfessionalReportOverviewCard(
    report: ProfessionalRelationshipReport,
    connection: SupabaseConnection
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reportKey = remember(report) { reportUnlockFingerprint(report) }
    val customData = "$REPORT_UNLOCK_CUSTOM_PREFIX:${report.unlockScope}:$reportKey"
    val adUnitId = BuildConfig.ADMOB_REPORT_REWARDED_AD_UNIT_ID.takeIf { it.isNotBlank() }
        ?: if (BuildConfig.DEBUG) "ca-app-pub-3940256099942544/5224354917" else ""

    var memberId by remember(connection.accessToken) { mutableStateOf<String?>(null) }
    var rewardedAd by remember(reportKey, connection.accessToken) { mutableStateOf<RewardedAd?>(null) }
    var unlocked by remember(reportKey, connection.accessToken) { mutableStateOf(false) }
    var accessChecked by remember(reportKey, connection.accessToken) { mutableStateOf(false) }
    var loading by remember(reportKey, connection.accessToken) { mutableStateOf(true) }
    var adLoading by remember(reportKey, connection.accessToken) { mutableStateOf(false) }
    var rewardPending by remember(reportKey, connection.accessToken) { mutableStateOf(false) }
    var message by remember(reportKey, connection.accessToken) { mutableStateOf("리포트 이용 권한을 확인하고 있습니다.") }

    LaunchedEffect(reportKey, connection.accessToken) {
        loading = true
        accessChecked = false
        try {
            memberId = ProfessionalReportUnlockApi.memberId(connection)
            unlocked = ProfessionalReportUnlockApi.isUnlocked(connection, reportKey, report.unlockScope)
            accessChecked = true
            message = if (unlocked) "이미 해제한 리포트입니다. 광고 없이 다시 볼 수 있어요."
                else "광고는 선택 사항이며, 해제 후에는 이 리포트를 계속 무료로 다시 볼 수 있어요."
        } catch (error: Exception) {
            message = error.message ?: "리포트 이용 권한을 확인하지 못했습니다."
        } finally { loading = false }
    }

    fun loadReportAd(userId: String) {
        if (!AppFeatureFlags.adsEnabled) { rewardedAd = null; adLoading = false; return }
        if (!AdsConsentManager.canRequestAds(context)) {
            rewardedAd = null
            adLoading = false
            message = "광고 개인정보 동의 상태를 확인할 수 없어 광고를 요청하지 않았어요. 무료 핵심 리포트는 계속 볼 수 있어요."
            return
        }
        if (adLoading || rewardedAd != null || adUnitId.isBlank()) return
        adLoading = true
        RewardedAdsSdk.initialize(context)
        RewardedAd.load(context, adUnitId, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    ad.setServerSideVerificationOptions(
                        ServerSideVerificationOptions.Builder()
                            .setUserId(userId)
                            .setCustomData(customData)
                            .build()
                    )
                    rewardedAd = ad
                    adLoading = false
                    message = "광고를 준비했어요. 원할 때 심층 리포트를 해제할 수 있습니다."
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    adLoading = false
                    message = "광고를 불러오지 못했어요. 무료 핵심 리포트는 계속 이용할 수 있습니다."
                }
            })
    }

    LaunchedEffect(memberId, reportKey, unlocked, accessChecked, AppFeatureFlags.adsEnabled) {
        if (!AppFeatureFlags.adsEnabled) {
            rewardedAd = null
            adLoading = false
        } else if (accessChecked && memberId != null && !unlocked && adUnitId.isNotBlank()) loadReportAd(memberId!!)
    }

    LaunchedEffect(adLoading) {
        if (adLoading) {
            delay(20000)
            if (adLoading) {
                adLoading = false
                message = "광고 준비가 지연되고 있어요. 잠시 후 다시 시도해 주세요."
            }
        }
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = LoveUi.Canvas),
        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(appText(if (report.isObservationBased) "✦ OBSERVATION-BASED REPORT" else "✦ PROFESSIONAL REPORT"), color = Rose, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 1.sp)
            Text(appText(report.headline), color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 26.sp)
            Text(appText("분석 범위 · ${report.confidence}"), color = LoveUi.LavenderAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            if (report.isObservationBased) Text(appText("상대방은 직접 응시하지 않은 관찰 추측입니다. 실제 자기보고 결과와 구분해 해석해 주세요."), color = LoveUi.Muted, fontSize = 11.sp, lineHeight = 17.sp)
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(appText("일반 리포트"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Surface(shape = RoundedCornerShape(50), color = LoveUi.SuccessSoft) {
                            Text(appText("무료"), Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                color = LoveUi.Success, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(appText(report.overview), color = Ink, fontSize = 13.sp, lineHeight = 22.sp)
                }
            }
            if (report.sharedStrengths.isNotEmpty()) {
                Text(appText(when { report.isObservationBased -> "관찰에서 함께 보인 방향"; report.isPairReport -> "함께 살릴 강점"; else -> "나의 강점으로 활용할 점" }), color = Ink, fontWeight = FontWeight.Bold)
                report.sharedStrengths.forEach { Text(appText("• $it"), color = Ink, fontSize = 12.sp, lineHeight = 19.sp) }
            }
            if (report.adjustmentPoints.isNotEmpty()) {
                Text(appText(when { report.isObservationBased -> "직접 대화로 확인할 차이"; report.isPairReport -> "대화로 조율할 부분"; else -> "내가 연습해 볼 부분" }), color = Ink, fontWeight = FontWeight.Bold)
                report.adjustmentPoints.forEach { Text(appText("• $it"), color = Ink, fontSize = 12.sp, lineHeight = 19.sp) }
            }
            Divider(color = LoveUi.Outline)
            Text(appText(if (report.unlockScope == "core") "CORE DNA 전문 리포트 · 선택형 광고 해제" else "관계별 전문 리포트 · 선택형 광고 해제"), color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold)
            if (unlocked) {
                report.sections.forEachIndexed { index, section ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(shape = MaterialTheme.shapes.extraSmall, color = LoveUi.RoseSoft) {
                                    Text("${(index + 1).toString().padStart(2, '0')}", Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        color = LoveUi.RoseDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Text(appText(section.title), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            }
                            Text(appText(section.finding), color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                            Divider(color = LoveUi.Outline)
                            Text(appText("응답 근거"), color = Rose, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(appText(section.evidence), color = Ink, fontSize = 12.sp, lineHeight = 20.sp)
                            Text(appText("실천 제안"), color = Rose, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(appText(section.practicalGuidance), color = Ink, fontSize = 12.sp, lineHeight = 20.sp)
                        }
                    }
                }
                Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = LoveUi.Lavender)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(appText("대화 제안"), color = LoveUi.LavenderInk, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        report.conversationPlan.forEachIndexed { index, item ->
                            Text(appText("${index + 1}. $item"), color = LoveUi.Ink, fontSize = 12.sp, lineHeight = 20.sp)
                        }
                    }
                }
                Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = LoveUi.RoseSoft)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(appText("이번 주 실천"), color = LoveUi.RoseDark, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        report.weeklyPractice.forEach { Text(appText("• $it"), color = LoveUi.Ink, fontSize = 12.sp, lineHeight = 20.sp) }
                    }
                }
                Text(appText("이 리포트는 자기보고 응답을 바탕으로 한 참고 자료이며 진단이나 관계의 성공을 판정하지 않습니다."), color = LoveUi.MutedSoft, fontSize = 11.sp)
            } else {
                Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        report.sections.forEachIndexed { index, section ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                Surface(shape = MaterialTheme.shapes.extraSmall, color = LoveUi.Lavender) {
                                    Text("${(index + 1).toString().padStart(2, '0')}", Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        color = LoveUi.LavenderInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(appText(section.title), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(appText("응답 근거 · 실천 제안 포함"), color = LoveUi.Muted, fontSize = 10.sp)
                                }
                                Text("🔒", fontSize = 12.sp)
                            }
                            if (index != report.sections.lastIndex) Divider(color = LoveUi.Outline)
                        }
                    }
                }
                Text(appText(if (report.isPairReport) "심층 분석에는 두 사람의 응답 근거, 상호작용 차이, 구체적인 대화 제안과 주간 실천 방법이 포함됩니다. 광고 시청 실패 시에도 무료 결과와 답변은 그대로 유지됩니다." else "심층 분석에는 영역별 응답 근거, 성향의 강점과 주의점, 개인에게 맞춘 대화 예시와 주간 실천 방법이 포함됩니다. 광고 시청 실패 시에도 무료 결과와 답변은 그대로 유지됩니다."),
                    color = LoveUi.MutedSoft, fontSize = 11.sp, lineHeight = 17.sp)
                Button(
                    onClick = {
                        if (!accessChecked) {
                            scope.launch {
                                loading = true
                                try {
                                    memberId = ProfessionalReportUnlockApi.memberId(connection)
                                    unlocked = ProfessionalReportUnlockApi.isUnlocked(connection, reportKey, report.unlockScope)
                                    accessChecked = true
                                    message = if (unlocked) "이미 해제한 리포트입니다. 광고 없이 다시 볼 수 있어요."
                                        else "해제 기록이 확인되었습니다. 원할 때 심층 리포트를 열 수 있어요."
                                } catch (error: Exception) {
                                    accessChecked = false
                                    message = error.message ?: "이용 권한 확인에 실패했습니다. 다시 시도해 주세요."
                                } finally { loading = false }
                            }
                        } else {
                        val ad = rewardedAd
                        val userId = memberId
                        if (ad == null || userId == null) {
                            if (userId != null) loadReportAd(userId)
                            message = "광고를 준비하고 있어요. 잠시 후 다시 눌러 주세요."
                        } else {
                            val activity = context.reportUnlockActivity()
                            if (activity == null || activity.isFinishing || activity.isDestroyed) {
                                message = "광고를 표시할 화면을 확인할 수 없습니다."
                            } else {
                                rewardPending = true
                                var earned = false
                                ad.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
                                    override fun onAdDismissedFullScreenContent() {
                                        rewardedAd = null
                                        if (!earned) {
                                            rewardPending = false
                                            message = "광고 시청이 완료되지 않았습니다. 무료 결과는 그대로 이용할 수 있어요."
                                        }
                                        if (!earned) loadReportAd(userId)
                                    }
                                    override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                                        rewardedAd = null
                                        rewardPending = false
                                        message = "광고를 재생하지 못했습니다. 리포트는 잠금 상태로 유지됩니다."
                                        loadReportAd(userId)
                                    }
                                }
                                runCatching {
                                    ad.show(activity) {
                                        earned = true
                                        scope.launch {
                                            message = "광고 완료를 서버에서 검증하고 있어요."
                                            var verified = false
                                            for (attempt in 1..20) {
                                                delay(1500)
                                                runCatching {
                                                    if (ProfessionalReportUnlockApi.isUnlocked(connection, reportKey, report.unlockScope)) {
                                                        verified = true
                                                        unlocked = true
                                                    }
                                                }
                                                if (verified) break
                                            }
                                            rewardPending = false
                                            message = if (verified) "심층 리포트가 해제되었습니다. 다음부터는 광고 없이 다시 볼 수 있어요."
                                                else "광고 시청은 완료됐지만 서버 검증이 아직 진행 중입니다. 잠시 후 화면을 다시 열어 확인해 주세요."
                                        }
                                    }
                                }.onFailure {
                                    rewardedAd = null
                                    rewardPending = false
                                    message = "광고를 열지 못했습니다. 무료 핵심 리포트는 계속 이용할 수 있어요."
                                    loadReportAd(userId)
                                }
                            }
                        }
                        }
                    },
                    enabled = AppFeatureFlags.adsEnabled && AdsConsentManager.canRequestAds(context) && !loading && !rewardPending && (!accessChecked || (!adLoading && memberId != null && adUnitId.isNotBlank())),
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(appText(when {
                        !AppFeatureFlags.countryAdsEnabled -> "현재 국가에서는 광고 미제공"
                        !AppFeatureFlags.adsEnabled -> "관리자 테스트 모드 · 광고 OFF"
                        loading -> "이용 권한 확인 중..."
                        rewardPending -> "해제 확인 중..."
                        adLoading -> "광고 준비 중..."
                        !accessChecked -> "이용 권한 다시 확인"
                        adUnitId.isBlank() -> "광고 설정 준비 중"
                        rewardedAd == null -> "광고 다시 준비하기"
                        else -> "광고 보고 심층 리포트 무료 해제"
                    }))
                }
            }
            if (!AppFeatureFlags.countryAdsEnabled) Text(appText("현재 국가에서는 광고가 제공되지 않습니다."), color = Ink.copy(alpha = .7f), fontSize = 11.sp)
            else if (!AppFeatureFlags.adsEnabled) Text(appText("관리자 테스트 모드에서는 광고가 표시되지 않습니다. 일반 회원에게는 영향을 주지 않습니다."), color = Ink.copy(alpha = .7f), fontSize = 11.sp)
            if (rewardPending) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(appText(message), color = LoveUi.MutedSoft, fontSize = 11.sp, lineHeight = 17.sp)
            Text(appText(report.limitations), color = LoveUi.MutedSoft, fontSize = 10.sp, lineHeight = 16.sp)
        }
    }
}
