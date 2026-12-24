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

private const val REPORT_UNLOCK_CUSTOM_PREFIX = "love-match-ai-report-v2"

internal fun reportUnlockFingerprint(report: ProfessionalRelationshipReport): String {
    val canonical = buildString {
        append("professional-report-v2").append('|')
        append(report.kind.name).append('|')
        append(report.unlockScope).append('|')
        append(report.context?.name.orEmpty()).append('|')
        append(report.isPairReport).append('|')
        append(report.headline).append('|').append(report.overview).append('|').append(report.confidence)
        report.sections.forEach {
            append('|').append(it.title).append('|').append(it.finding)
                .append('|').append(it.evidence).append('|').append(it.practicalGuidance)
        }
        report.sharedStrengths.forEach { append('|').append(it) }
        report.adjustmentPoints.forEach { append('|').append(it) }
        report.firstPersonStrengths.forEach { append("|first-strength|").append(it) }
        report.firstPersonGrowthAreas.forEach { append("|first-growth|").append(it) }
        report.secondPersonStrengths.forEach { append("|second-strength|").append(it) }
        report.secondPersonGrowthAreas.forEach { append("|second-growth|").append(it) }
        report.mutualDynamics.forEach { append("|mutual|").append(it) }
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
            "/rest/v1/professional_report_unlocks?select=report_key&report_key=eq.$encoded&report_scope=eq.$reportScope&report_version=eq.2&limit=1"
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
    connection: SupabaseConnection,
    autoStartUnlock: Boolean = false,
    showGeneralOverview: Boolean = true
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reportKey = remember(report) { reportUnlockFingerprint(report) }
    val customData = "$REPORT_UNLOCK_CUSTOM_PREFIX:${report.unlockScope}:$reportKey"
    val adUnitId = AppFeatureFlags.reportAdUnitId

    var memberId by remember(connection.accessToken) { mutableStateOf<String?>(null) }
    var rewardedAd by remember(reportKey, connection.accessToken) { mutableStateOf<RewardedAd?>(null) }
    var unlocked by remember(reportKey, connection.accessToken) { mutableStateOf(false) }
    var accessChecked by remember(reportKey, connection.accessToken) { mutableStateOf(false) }
    var loading by remember(reportKey, connection.accessToken) { mutableStateOf(true) }
    var adLoading by remember(reportKey, connection.accessToken) { mutableStateOf(false) }
    var rewardPending by remember(reportKey, connection.accessToken) { mutableStateOf(false) }
    var autoUnlockStarted by remember(reportKey, connection.accessToken) { mutableStateOf(false) }
    var message by remember(reportKey, connection.accessToken) { mutableStateOf("리포트 이용 권한을 확인하고 있습니다.") }
    // 광고가 비활성화된 관리 설정에서는 회원 인증 결과와 무관하게 전문 리포트를 표시한다.
    val professionalReportAvailable = unlocked || !AppFeatureFlags.reportAdsEnabled

    LaunchedEffect(reportKey, connection.accessToken, AppFeatureFlags.reportAdsEnabled) {
        loading = true
        accessChecked = false
        autoUnlockStarted = false
        try {
            memberId = ProfessionalReportUnlockApi.memberId(connection)
            unlocked = !AppFeatureFlags.reportAdsEnabled ||
                ProfessionalReportUnlockApi.isUnlocked(connection, reportKey, report.unlockScope)
            accessChecked = true
            message = when {
                unlocked && AppFeatureFlags.reportAdsEnabled -> "이미 해제한 리포트입니다. 광고 없이 다시 볼 수 있어요."
                unlocked -> "관리자 설정에 따라 전문 리포트를 광고 없이 제공합니다."
                else -> "전문 리포트를 열기 위해 선택한 광고를 준비하고 있습니다."
            }
        } catch (error: Exception) {
            message = if (!AppFeatureFlags.reportAdsEnabled) "관리자 설정에 따라 전문 리포트를 광고 없이 제공합니다."
                else error.message ?: "리포트 이용 권한을 확인하지 못했습니다."
        } finally { loading = false }
    }

    fun loadReportAd(userId: String) {
        if (!AppFeatureFlags.reportAdsEnabled) { rewardedAd = null; adLoading = false; return }
        if (adLoading || rewardedAd != null || adUnitId.isBlank()) return
        adLoading = true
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

    LaunchedEffect(memberId, reportKey, unlocked, accessChecked, AppFeatureFlags.reportAdsEnabled) {
        if (!AppFeatureFlags.reportAdsEnabled) {
            rewardedAd = null
            adLoading = false
            if (!unlocked) message = "무료 핵심 리포트를 계속 이용할 수 있습니다."
        } else if (accessChecked && memberId != null && !unlocked && adUnitId.isNotBlank()) loadReportAd(memberId!!)
    }

    fun startRewardedUnlock() {
        if (!accessChecked) {
            scope.launch {
                loading = true
                try {
                    memberId = ProfessionalReportUnlockApi.memberId(connection)
                    unlocked = !AppFeatureFlags.reportAdsEnabled ||
                        ProfessionalReportUnlockApi.isUnlocked(connection, reportKey, report.unlockScope)
                    accessChecked = true
                    message = if (unlocked) "전문 리포트를 광고 없이 이용할 수 있습니다."
                        else "이용 권한을 확인했습니다. 광고를 준비하고 있습니다."
                } catch (error: Exception) {
                    accessChecked = false
                    message = error.message ?: "이용 권한 확인에 실패했습니다. 다시 시도해 주세요."
                } finally { loading = false }
            }
            return
        }
        val ad = rewardedAd
        val userId = memberId
        if (ad == null || userId == null) {
            if (userId != null) loadReportAd(userId)
            message = "광고를 준비하고 있어요. 잠시 후 다시 시도해 주세요."
            return
        }
        val activity = context.reportUnlockActivity()
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            message = "광고를 표시할 화면을 확인할 수 없습니다."
            return
        }
        autoUnlockStarted = true
        rewardPending = true
        var earned = false
        ad.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                if (!earned) {
                    rewardPending = false
                    message = "광고 시청이 완료되지 않았습니다. 무료 결과는 그대로 이용할 수 있어요."
                    loadReportAd(userId)
                }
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
                        else "광고 시청은 완료됐지만 서버 검증이 아직 진행 중입니다. 잠시 후 다시 확인해 주세요."
                }
            }
        }.onFailure {
            rewardedAd = null
            rewardPending = false
            message = "광고를 열지 못했습니다. 무료 핵심 리포트는 계속 이용할 수 있어요."
            loadReportAd(userId)
        }
    }

    LaunchedEffect(autoStartUnlock, rewardedAd, memberId, accessChecked, unlocked,
        AppFeatureFlags.reportAdsEnabled, rewardPending, autoUnlockStarted) {
        if (autoStartUnlock && AppFeatureFlags.reportAdsEnabled && accessChecked &&
            !unlocked && rewardedAd != null && memberId != null &&
            !rewardPending && !autoUnlockStarted
        ) startRewardedUnlock()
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
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Theme2Design.cardSurface else androidx.compose.ui.graphics.Color(0xFFFFF8FB)),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else androidx.compose.ui.graphics.Color(0xFFF0DDE7))
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            if (Theme2Design.active) {
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                    Theme2ShowcaseArt("book",Modifier.size(44.dp))
                    Text(appText("심층 전문 리포트"),color=Theme2Design.palette.ink,fontWeight=FontWeight.ExtraBold,fontSize=18.sp)
                }
            } else Text(appText("✦ 심층 전문 리포트 ✦"), color = if(Theme2Design.active) Theme2Design.palette.primary else Rose, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, letterSpacing = .35.sp)
            Text(appText(report.headline), color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 26.sp)
            Text(appText("분석 범위 · ${report.confidence}"), color = androidx.compose.ui.graphics.Color(0xFF8066B0), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            if (showGeneralOverview) {
                Text(appText("일반 리포트 · 무료"), color = Ink, fontWeight = FontWeight.ExtraBold)
                Text(appText(report.overview), color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                if (report.sharedStrengths.isNotEmpty()) {
                    Text(appText(if (report.isPairReport) "함께 살릴 강점" else "나의 강점으로 활용할 점"), color = Ink, fontWeight = FontWeight.Bold)
                    report.sharedStrengths.forEach { Text(appText(it), color = Ink, fontSize = 13.sp, lineHeight = 22.sp) }
                }
                if (report.adjustmentPoints.isNotEmpty()) {
                    Text(appText(if (report.isPairReport) "대화로 조율할 부분" else "내가 연습해 볼 부분"), color = Ink, fontWeight = FontWeight.Bold)
                    report.adjustmentPoints.forEach { Text(appText(it), color = Ink, fontSize = 13.sp, lineHeight = 22.sp) }
                }
            }
            Divider(color = if(Theme2Design.active) Theme2Design.cardOutline else androidx.compose.ui.graphics.Color(0xFFF0DDE7))
            Text(appText(if (professionalReportAvailable) "심층 리포트 · 해제 완료" else if (report.unlockScope == "core") "CORE DNA 전문 리포트 · 선택형 광고 해제" else "관계별 전문 리포트 · 선택형 광고 해제"),
                    color = androidx.compose.ui.graphics.Color(0xFF8066B0), fontWeight = FontWeight.ExtraBold)
            if (professionalReportAvailable) {
                if (report.kind == ProfessionalReportKind.CORE_DNA) {
                    Text(appText(report.overview), color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                    report.sections.singleOrNull()?.finding?.takeIf { it.isNotBlank() }?.let {
                        Text(appText(it), color = Ink, fontSize = 13.sp, lineHeight = 24.sp)
                    }
                    Text(appText(report.limitations), color = androidx.compose.ui.graphics.Color(0xFF807582),
                        fontSize = 11.sp, lineHeight = 17.sp)
                } else {
                if (report.isPairReport) {
                    Divider(color = if(Theme2Design.active) Theme2Design.cardOutline else androidx.compose.ui.graphics.Color(0xFFF0DDE7))
                    Text(appText("나의 강점으로 활용할 수 있는 성향"), color = if(Theme2Design.active) Theme2Design.palette.primary else Rose, fontWeight = FontWeight.ExtraBold)
                    if (report.firstPersonStrengths.isEmpty()) {
                        Text(appText("직접 측정된 세부 응답이 아직 충분하지 않아 강점 후보를 단정하지 않았습니다. 검사를 더 완료하면 근거가 보강됩니다."),
                            color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    } else report.firstPersonStrengths.forEach {
                        Text(appText("• $it"), color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    }
                    Text(appText("나의 관계 보완 과제"), color = if(Theme2Design.active) Theme2Design.palette.primary else Rose, fontWeight = FontWeight.ExtraBold)
                    if (report.firstPersonGrowthAreas.isEmpty()) {
                        Text(appText("현재 직접 측정된 응답에서는 뚜렷한 조율 과제를 특정하지 않았습니다. 이는 모든 상황에서 차이가 없다는 뜻은 아닙니다."),
                            color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    } else report.firstPersonGrowthAreas.forEach {
                        Text(appText("• $it"), color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    }
                    Text(appText("상대방의 강점으로 활용할 수 있는 성향"), color = if(Theme2Design.active) Theme2Design.palette.primary else Rose, fontWeight = FontWeight.ExtraBold)
                    if (report.secondPersonStrengths.isEmpty()) {
                        Text(appText("상대방의 직접 측정 세부 응답이 충분하지 않아 강점 후보를 단정하지 않았습니다."),
                            color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    } else report.secondPersonStrengths.forEach {
                        Text(appText("• $it"), color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    }
                    Text(appText("상대방의 관계 보완 과제"), color = if(Theme2Design.active) Theme2Design.palette.primary else Rose, fontWeight = FontWeight.ExtraBold)
                    if (report.secondPersonGrowthAreas.isEmpty()) {
                        Text(appText("현재 직접 측정된 응답에서는 상대방의 조율 과제를 특정하지 않았습니다."),
                            color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    } else report.secondPersonGrowthAreas.forEach {
                        Text(appText("• $it"), color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    }
                    Text(appText("두 사람의 상호작용 패턴"), color = if(Theme2Design.active) Theme2Design.palette.primary else Rose, fontWeight = FontWeight.ExtraBold)
                    report.mutualDynamics.forEach {
                        Text(appText("• $it"), color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    }
                }
                report.sections.forEach { section ->
                    if(Theme2Design.active) Divider(color=Theme2Design.cardOutline)
                    Text(appText(section.title), color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(appText(section.finding), color = Ink, fontSize = 14.sp, lineHeight = 24.sp)
                    Text(appText("응답 근거"), color = if(Theme2Design.active) Theme2Design.palette.primary else Rose, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(appText(section.evidence), color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    Text(appText("실천 제안"), color = if(Theme2Design.active) Theme2Design.palette.primary else Rose, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(appText(section.practicalGuidance), color = Ink, fontSize = 13.sp, lineHeight = 22.sp)
                }
                Text(appText("대화 제안"), color = Ink, fontWeight = FontWeight.Bold)
                report.conversationPlan.forEachIndexed { index, item -> Text(appText("${index + 1}. $item"), color = Ink, fontSize = 12.sp, lineHeight = 19.sp) }
                Text(appText("이번 주 실천"), color = Ink, fontWeight = FontWeight.Bold)
                report.weeklyPractice.forEach { Text(appText("• $it"), color = Ink, fontSize = 12.sp, lineHeight = 19.sp) }
                Text(appText("이 리포트는 자기보고 응답을 바탕으로 한 참고 자료이며 진단이나 관계의 성공을 판정하지 않습니다."), color = androidx.compose.ui.graphics.Color(0xFF807582), fontSize = 11.sp)
                }
            } else if (AppFeatureFlags.reportAdsEnabled) {
                report.sections.forEach { section ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        if(Theme2Design.active) Theme2ShowcaseArt("shield",Modifier.size(25.dp))
                        else Text(appText("🔒"), fontSize = 12.sp)
                        Text(appText(section.title), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(appText(if (report.isPairReport) "심층 분석에는 두 사람의 응답 근거, 상호작용 차이, 구체적인 대화 제안과 주간 실천 방법이 포함됩니다. 광고 시청 실패 시에도 무료 결과와 답변은 그대로 유지됩니다." else "심층 분석에는 영역별 응답 근거, 성향의 강점과 주의점, 개인에게 맞춘 대화 예시와 주간 실천 방법이 포함됩니다. 광고 시청 실패 시에도 무료 결과와 답변은 그대로 유지됩니다."),
                    color = androidx.compose.ui.graphics.Color(0xFF807582), fontSize = 11.sp, lineHeight = 17.sp)
                if (!autoStartUnlock) {
                    Button(
                        onClick = { startRewardedUnlock() },
                        enabled = AppFeatureFlags.reportAdsEnabled && !loading && !rewardPending &&
                            (!accessChecked || (!adLoading && memberId != null && adUnitId.isNotBlank())),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(if(Theme2Design.active) 28.dp else 15.dp)
                    ) {
                        Text(appText(when {
                            !AppFeatureFlags.countryAdsEnabled -> "현재 국가에서는 광고 미제공"
                            !AppFeatureFlags.reportAdsEnabled -> "관리자 설정 · 광고 OFF"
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
            }
            if (rewardPending) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(appText(message), color = androidx.compose.ui.graphics.Color(0xFF807582), fontSize = 11.sp, lineHeight = 17.sp)
            Text(appText(report.limitations), color = androidx.compose.ui.graphics.Color(0xFF988A94), fontSize = 10.sp, lineHeight = 16.sp)
        }
    }
}
