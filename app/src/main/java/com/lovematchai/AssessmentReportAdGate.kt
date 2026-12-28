// App page: 21개 자체 검사 일반·전문 리포트 및 관리자 광고 설정 연결
package com.lovematchai

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private const val ASSESSMENT_TEST_REWARDED_UNIT = "ca-app-pub-3940256099942544/5224354917"

/** Only an uninterrupted professional-report visit is authorized; stored report history is not a grant. */
internal fun assessmentReportCanOpen(requested: Boolean, visitRewardEarned: Boolean, policyConfirmed: Boolean, adsRequired: Boolean, testAccess: Boolean = false): Boolean =
    requested && (testAccess || visitRewardEarned || (policyConfirmed && !adsRequired))

/** Never generate live impressions from draft, sample or debug report testing. */
internal fun assessmentReportAdUnitId(preview: Boolean, debug: Boolean, configured: String): String =
    if (preview || debug) ASSESSMENT_TEST_REWARDED_UNIT else configured

private fun Context.assessmentAdActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.assessmentAdActivity()
    else -> null
}

private object AssessmentAdsSdk {
    private var initialized = false
    private var activeOwner: Any? = null
    @Synchronized fun claim(owner: Any): Boolean {
        if (activeOwner != null) return false
        activeOwner = owner
        return true
    }
    @Synchronized fun release(owner: Any) {
        if (activeOwner === owner) activeOwner = null
    }
    @Synchronized fun initialize(context: Context) {
        if (!initialized) {
            MobileAds.initialize(context.applicationContext)
            initialized = true
        }
    }
}

/**
 * Shows the two report tabs and, only on an explicit user request, the rewarded-ad unlock.
 * The caller must render professional-only content exclusively when this returns true.
 * No assessment identifiers, answers, scores, or custom SSV data are sent to the ad request.
 */
@Composable
internal fun AssessmentReportTabs(
    connection: SupabaseConnection,
    resultId: String,
    preview: Boolean,
    accent: Color = NeonAssessmentDesign.cyan,
    initialProfessional: Boolean = false,
    showTabs: Boolean = true,
    testAccess: Boolean = false
): Boolean {
    val context = LocalContext.current
    val n = NeonAssessmentDesign
    var requested by rememberSaveable(resultId) { mutableStateOf(initialProfessional) }
    // A fresh composition or new tab visit never inherits a previous reward, even from disk.
    var visitRewardEarned by remember(resultId) { mutableStateOf(false) }
    var policyConfirmed by remember(resultId, connection.accessToken) { mutableStateOf(false) }
    var policyChecking by remember(resultId, connection.accessToken) { mutableStateOf(initialProfessional) }
    var policyError by remember(resultId, connection.accessToken) { mutableStateOf(false) }
    var refreshRequest by remember(resultId) { mutableIntStateOf(0) }
    var loadingAd by remember(resultId) { mutableStateOf(false) }
    var showingAd by remember(resultId) { mutableStateOf(false) }
    var attempt by remember(resultId) { mutableIntStateOf(0) }
    var message by remember(resultId) { mutableStateOf("") }
    var active by remember(resultId) { mutableStateOf(true) }
    val adOwner = remember(resultId) { Any() }

    DisposableEffect(resultId) {
        active = true
        onDispose { active = false; AssessmentAdsSdk.release(adOwner) }
    }

    val adsRequired = AppFeatureFlags.reportAdsEnabled
    val professional = assessmentReportCanOpen(requested, visitRewardEarned, policyConfirmed, adsRequired, testAccess)

    fun refreshPolicy() {
        policyConfirmed = false
        policyChecking = true
        policyError = false
        message = ""
        refreshRequest++
    }

    // Confirm the remote setting at the point of access, not from an uninitialized default.
    LaunchedEffect(connection.accessToken, connection.baseUrl, resultId, requested, refreshRequest, visitRewardEarned, testAccess) {
        if (!requested || visitRewardEarned) return@LaunchedEffect
        if (testAccess) {
            policyConfirmed = true
            policyChecking = false
            policyError = false
            return@LaunchedEffect
        }
        policyChecking = true
        policyConfirmed = false
        policyError = false
        try {
            AdRuntimeConfigApi.refresh(connection)
            policyConfirmed = true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            policyError = true
        } finally {
            policyChecking = false
        }
    }

    // An abandoned or stalled load must not consume the result or block the free report.
    LaunchedEffect(attempt, loadingAd) {
        if (loadingAd) {
            delay(20_000)
            if (loadingAd) {
                attempt++
                loadingAd = false
                AssessmentAdsSdk.release(adOwner)
                message = "광고 준비가 지연되었습니다. 잠시 후 다시 시도해 주세요."
            }
        }
    }

    fun startAd() {
        if (!active || testAccess || !requested || visitRewardEarned || !policyConfirmed ||
            !AppFeatureFlags.reportAdsEnabled || policyChecking || loadingAd || showingAd) return
        val unit = assessmentReportAdUnitId(preview, BuildConfig.DEBUG, AppFeatureFlags.reportAdUnitId)
        if (unit.isBlank()) {
            message = "광고를 준비 중입니다. 일반 리포트를 계속 이용할 수 있어요."
            return
        }
        val activity = context.assessmentAdActivity()
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            message = "광고를 표시할 화면을 확인할 수 없습니다. 다시 시도해 주세요."
            return
        }
        if (!AssessmentAdsSdk.claim(adOwner)) {
            message = "다른 광고를 처리 중입니다. 잠시 후 다시 시도해 주세요."
            return
        }
        attempt++
        val id = attempt
        loadingAd = true
        message = ""
        fun failed(text: String) {
            if (!active || attempt != id) return
            attempt++
            loadingAd = false
            showingAd = false
            AssessmentAdsSdk.release(adOwner)
            message = text
        }
        runCatching {
            AssessmentAdsSdk.initialize(context)
            RewardedAd.load(context.applicationContext, unit, AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        if (!active || attempt != id || !requested) return
                        loadingAd = false
                        if (!policyConfirmed || !AppFeatureFlags.reportAdsEnabled) {
                            AssessmentAdsSdk.release(adOwner)
                            return
                        }
                        if (unit != assessmentReportAdUnitId(preview, BuildConfig.DEBUG, AppFeatureFlags.reportAdUnitId)) {
                            failed("광고 설정이 변경되었습니다. 다시 시도해 주세요.")
                            return
                        }
                        if (activity.isFinishing || activity.isDestroyed) {
                            failed("광고를 표시할 화면을 확인할 수 없습니다. 다시 시도해 주세요.")
                            return
                        }
                        showingAd = true
                        var earned = false
                        var dismissed = false
                        fun grantCurrentVisit() {
                            if (active && attempt == id && requested && earned && dismissed) {
                                visitRewardEarned = true
                                message = ""
                            }
                        }
                        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                if (!active || attempt != id) return
                                dismissed = true
                                showingAd = false
                                AssessmentAdsSdk.release(adOwner)
                                if (!earned) message = "광고 시청이 완료되지 않았습니다. 다시 시도해 주세요."
                                grantCurrentVisit()
                            }
                            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                                failed("광고를 재생하지 못했습니다. 다시 시도해 주세요.")
                            }
                        }
                        runCatching {
                            ad.show(activity) {
                                // A late SDK callback cannot grant a different visit.
                                if (active && attempt == id && requested) {
                                    earned = true
                                    grantCurrentVisit()
                                }
                            }
                        }.onFailure { failed("광고를 열지 못했습니다. 다시 시도해 주세요.") }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        failed("광고를 불러오지 못했습니다. 일반 리포트를 계속 이용하거나 다시 시도해 주세요.")
                    }
                })
        }.onFailure { failed("광고를 준비하지 못했습니다. 다시 시도해 주세요.") }
    }

    if (showTabs) NeonReportTabs(listOf("일반 리포트", "전문 리포트"), if (professional) 1 else 0, { selected ->
        if (showingAd) return@NeonReportTabs
        if (selected == 0) {
            requested = false
            visitRewardEarned = false
            policyConfirmed = false
            policyError = false
            // Invalidate all callbacks, including a late reward after dismissal.
            attempt++
            if (loadingAd) {
                loadingAd = false
                AssessmentAdsSdk.release(adOwner)
            }
        } else if (!requested) {
            visitRewardEarned = false
            requested = true
            refreshPolicy()
        } else if (policyError) refreshPolicy()
    }, accent)

    if (requested && !professional) {
        NeonPanel(accent = accent) {
            NeonGateHeading("전문 리포트 열기","lock",accent)
            when {
                policyChecking -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = accent, strokeWidth = 2.dp)
                        Text("광고 이용 설정을 확인 중입니다.", color = n.muted, fontSize = 13.sp)
                    }
                }
                policyError || !policyConfirmed -> {
                    Text("광고 설정을 확인하지 못했습니다. 일반 리포트는 계속 이용할 수 있어요.", color = n.muted, fontSize = 13.sp)
                    OutlinedButton(onClick = { refreshPolicy() }, modifier = Modifier.fillMaxWidth()) {
                        Text("다시 확인")
                    }
                }
                else -> {
                    Text("전문 리포트는 열 때마다 보상형 광고 시청이 필요합니다. 일반 리포트는 광고 없이 볼 수 있어요.",
                        color = n.muted, fontSize = 13.sp, lineHeight = 20.sp)
                    NeonAction(
                        when {
                            loadingAd -> "광고 준비 중…"
                            showingAd -> "광고 시청 중…"
                            else -> "광고 보고 전문 리포트 열기"
                        },
                        { startAd() }, Modifier.fillMaxWidth(), enabled = !loadingAd && !showingAd
                    )
                    if (message.isNotBlank()) Text(message, color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
    }
    return professional
}


/** Completed actual tests count as prior attempts; mock/sample reports never make a first real test paid. */
internal fun assessmentHasCompletedBefore(records: List<ArchivedAssessmentReport>, route: Int): Boolean =
    records.any { record ->
        record.route == route && !record.sample &&
            (assessmentArchiveCanPersist(record) ||
                (route in Theme2Routes.draftRoutes && record.preview && record.total > 0))
    }

internal fun assessmentRetakeNeedsGate(completedBefore: Boolean, attemptAuthorized: Boolean): Boolean =
    completedBefore && !attemptAuthorized

/** One rewarded authorization starts one new attempt. Professional report access is untouched. */
@Composable
internal fun AssessmentStartOrRetakeAction(
    connection: SupabaseConnection,
    needsRetakeGate: Boolean,
    preview: Boolean,
    firstLabel: String,
    enabled: Boolean = true,
    retakeLabel: String = "검사 다시 하기",
    introStyle: Boolean = false,
    onStart: () -> Unit
) {
    val n = NeonAssessmentDesign
    val context = LocalContext.current
    val start by rememberUpdatedState(onStart)
    val canStart by rememberUpdatedState(enabled)
    var requested by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var policyReady by remember { mutableStateOf(false) }
    var policyError by remember { mutableStateOf(false) }
    var request by remember { mutableIntStateOf(0) }
    var attempt by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var showing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var active by remember { mutableStateOf(true) }
    val adOwner = remember { Any() }

    DisposableEffect(Unit) {
        active = true
        onDispose { active = false; AssessmentAdsSdk.release(adOwner) }
    }

    fun verifyPolicy() {
        requested = true
        checking = true
        policyReady = false
        policyError = false
        message = ""
        request++
    }

    fun cancelRequest() {
        if (showing) return
        attempt++
        loading = false
        AssessmentAdsSdk.release(adOwner)
        requested = false
    }

    LaunchedEffect(connection.accessToken, connection.baseUrl, requested, request) {
        if (!requested) return@LaunchedEffect
        checking = true
        policyReady = false
        policyError = false
        try {
            AdRuntimeConfigApi.refresh(connection)
            policyReady = true
            if (active && requested && canStart && !AppFeatureFlags.adsEnabled) {
                requested = false
                start()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            policyError = true
        } finally {
            checking = false
        }
    }

    LaunchedEffect(attempt, loading) {
        if (loading) {
            delay(20_000)
            if (loading) {
                attempt++
                loading = false
                AssessmentAdsSdk.release(adOwner)
                message = "광고 준비가 지연되었습니다. 다시 시도해 주세요."
            }
        }
    }

    fun startRewardedRetake() {
        if (!active || !requested || !canStart || !policyReady || checking || loading || showing) return
        if (!AppFeatureFlags.adsEnabled) {
            requested = false
            start()
            return
        }
        val unit = assessmentReportAdUnitId(preview, BuildConfig.DEBUG, AppFeatureFlags.reportAdUnitId)
        if (unit.isBlank()) {
            message = "재검사 광고를 준비 중입니다. 잠시 후 다시 시도해 주세요."
            return
        }
        val activity = context.assessmentAdActivity()
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            message = "광고를 표시할 화면을 확인할 수 없습니다."
            return
        }
        if (!AssessmentAdsSdk.claim(adOwner)) {
            message = "다른 광고를 처리 중입니다. 잠시 후 다시 시도해 주세요."
            return
        }
        attempt++
        val id = attempt
        loading = true
        message = ""
        fun fail(text: String) {
            if (!active || attempt != id) return
            attempt++
            loading = false
            showing = false
            AssessmentAdsSdk.release(adOwner)
            message = text
        }
        runCatching {
            AssessmentAdsSdk.initialize(context)
            RewardedAd.load(context.applicationContext, unit, AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        if (!active || attempt != id || !requested) return
                        loading = false
                        if (!canStart) {
                            fail("검사 시작 조건을 다시 확인해 주세요.")
                            return
                        }
                        if (!AppFeatureFlags.adsEnabled) {
                            AssessmentAdsSdk.release(adOwner)
                            requested = false
                            start()
                            return
                        }
                        if (unit != assessmentReportAdUnitId(preview, BuildConfig.DEBUG, AppFeatureFlags.reportAdUnitId)) {
                            fail("광고 설정이 변경되었습니다. 다시 시도해 주세요.")
                            return
                        }
                        if (activity.isFinishing || activity.isDestroyed) {
                            fail("광고를 표시할 화면을 확인할 수 없습니다.")
                            return
                        }
                        showing = true
                        var earned = false
                        var dismissed = false
                        var granted = false
                        fun maybeStart() {
                            if (active && attempt == id && requested && canStart && earned && dismissed && !granted) {
                                granted = true
                                attempt++
                                showing = false
                                requested = false
                                start()
                            }
                        }
                        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                if (!active || attempt != id) return
                                dismissed = true
                                showing = false
                                AssessmentAdsSdk.release(adOwner)
                                if (!earned) message = "광고 시청을 완료하지 않아 재검사를 시작하지 않았습니다."
                                maybeStart()
                            }
                            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                                fail("광고를 재생하지 못했습니다. 다시 시도해 주세요.")
                            }
                        }
                        runCatching {
                            ad.show(activity) {
                                if (active && attempt == id) {
                                    earned = true
                                    maybeStart()
                                }
                            }
                        }.onFailure { fail("광고를 열지 못했습니다. 다시 시도해 주세요.") }
                    }
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        fail("광고를 불러오지 못했습니다. 기존 검사 결과는 그대로 보관됩니다.")
                    }
                })
        }.onFailure { fail("광고를 준비하지 못했습니다. 다시 시도해 주세요.") }
    }

    if (!needsRetakeGate) {
        if (introStyle) AssessmentIntroStartButton(firstLabel, enabled) { if (canStart) start() }
        else NeonAction(firstLabel, { if (canStart) start() }, Modifier.fillMaxWidth(), enabled = enabled)
        return
    }

    if (introStyle) AssessmentIntroStartButton(retakeLabel, enabled && !requested) { verifyPolicy() }
    else NeonAction(retakeLabel, { verifyPolicy() }, Modifier.fillMaxWidth(), enabled = enabled && !requested)
    if (requested) {
        NeonPanel(accent=n.violet) {
            NeonGateHeading("재검사 준비","lock",n.violet)
            when {
                checking -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = n.cyan, strokeWidth = 2.dp)
                        Text("재검사 광고 설정을 확인하는 중입니다.", color = n.muted, fontSize = 13.sp)
                    }
                }
                policyError || !policyReady -> {
                    Text("광고 설정을 확인하지 못했습니다. 다시 시도해 주세요.", color = n.muted, fontSize = 13.sp)
                    OutlinedButton(onClick = { verifyPolicy() }, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text("다시 확인") }
                }
                else -> {
                    Text("광고 시청 완료 후 새 검사를 시작합니다. 이전 리포트는 보관함에 그대로 남습니다.",
                        color = n.muted, fontSize = 13.sp, lineHeight = 19.sp)
                    NeonAction(
                        when {
                            loading -> "광고 준비 중…"
                            showing -> "광고 시청 중…"
                            !AppFeatureFlags.adsEnabled -> "광고 없이 다시 하기"
                            else -> "광고 보고 다시 하기"
                        }, { startRewardedRetake() }, Modifier.fillMaxWidth(),
                        enabled = enabled && !loading && !showing
                    )
                    if (message.isNotBlank()) Text(message, color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
            if (!showing) TextButton(onClick = { cancelRequest() }, modifier = Modifier.fillMaxWidth()) { Text("취소") }
        }
    }
}
