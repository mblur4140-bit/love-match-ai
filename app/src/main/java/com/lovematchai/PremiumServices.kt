package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private data class PremiumCatalogStatus(val enabled: Boolean, val salesReady: Boolean, val priceKrw: Int)

private data class PremiumServiceSpec(
    val key: String,
    val icon: String,
    val title: String,
    val tagline: String,
    val description: String,
    val benefits: List<String>,
    val priceLabel: String,
    val billingLabel: String
)

private val premiumSpecs = listOf(
    PremiumServiceSpec("premium_report","✧","전문 관계 리포트","나와 상대를 더 깊이 이해하는 분석",
        "검사 응답을 바탕으로 관계의 강점과 조율이 필요한 지점을 균형 있게 살펴봅니다.",
        listOf("강점과 주의할 관계 패턴","서로 다른 기대와 소통 방식","실천 가능한 관계 코칭"),
        "900원부터","리포트 1회"),
    PremiumServiceSpec("relationship_coach","🌱","AI 관계 성장 코치","작은 실천으로 관계를 바꾸는 7일·30일 플랜",
        "두 사람의 성향과 목표를 바탕으로 부담스럽지 않은 관계 성장 루틴을 제안합니다.",
        listOf("개인별 7일·30일 성장 계획","매일 실천할 작은 행동 미션","진행 상황에 맞춘 다음 단계 제안"),
        "월 5,900원 예정","월간 이용"),
    PremiumServiceSpec("conversation_coach","💬","AI 대화·갈등 해결 도우미","어려운 대화를 더 다정하고 분명하게",
        "갈등 상황과 원하는 결과를 입력하면 감정을 존중하면서 의사를 전하는 표현을 제안합니다.",
        listOf("상황별 대화 문장 예시","상대가 방어적으로 느낄 표현 점검","화해·경계 설정·요청 대화 가이드"),
        "월 2,900원 예정","월간 이용"),
    PremiumServiceSpec("relationship_journal","📖","관계 성장 기록실","함께 쌓아가는 이해와 변화의 기록",
        "양쪽 모두 동의한 내용만 기록하고, 정기적인 체크인으로 관계의 변화를 돌아봅니다.",
        listOf("서로 동의한 공동 체크인","월별 변화와 대화 주제 요약","함께 세운 목표와 실천 기록"),
        "월 3,900원 예정","월간 이용"),
    PremiumServiceSpec("date_activity_planner","✨","맞춤 데이트·활동 플래너","두 사람의 취향과 예산을 고려한 아이디어",
        "선호 활동, 시간, 지역, 예산을 고려해 함께 즐길 수 있는 활동을 제안합니다.",
        listOf("취향을 반영한 데이트 아이디어","예산·시간대별 활동 제안","실내·실외 및 특별한 날 플랜"),
        "1회 1,900원 예정","플랜 1회"),
    PremiumServiceSpec("advanced_filters","⌕","고급 매칭 필터","원하는 관계 기준을 더 세밀하게",
        "관계 목적과 생활 방식 등 추가 기준으로 탐색 범위를 정리할 수 있도록 준비 중입니다.",
        listOf("관계 목적과 관심사 필터","상호 공개된 성향 정보 활용","기본 매칭 기회와 노출 순위는 동일"),
        "2,900원 예정","옵션 이용"),
    PremiumServiceSpec("premium_subscription","♡","프리미엄 멤버십","관계 성장 도구를 한곳에서",
        "향후 제공될 프리미엄 도구를 묶어 이용하는 선택형 멤버십입니다.",
        listOf("포함 기능과 이용 한도 사전 공개","언제든 확인 가능한 구독 상태","자동 결제·해지 조건 명확히 안내"),
        "월 4,900원 예정","월간 구독"),
    PremiumServiceSpec("ad_free_pass","☼","광고 없는 이용권","집중을 방해받지 않는 앱 이용",
        "앱 내 일반 광고를 줄이거나 숨기는 기간형 이용권입니다. 보상형 광고 선택 기능과는 별도입니다.",
        listOf("이용 기간과 적용 범위 사전 안내","보상형 광고 보상은 별도 유지","만료일과 상태를 쉽게 확인"),
        "1,900원 예정","기간형 이용"),
    PremiumServiceSpec("premium_profile","🎨","프로필 꾸미기","나만의 분위기를 담는 프로필",
        "프로필 테마와 장식 요소로 나의 개성을 표현할 수 있도록 준비 중입니다.",
        listOf("테마·배경·장식 아이템","구매 전 미리보기","기본 프로필 기능은 계속 무료"),
        "1,900원 예정","아이템 1회")
)

private suspend fun loadMemberPremiumCatalog(connection: SupabaseConnection): JSONArray =
    withContext(Dispatchers.IO) {
        val http = (URL(connection.baseUrl.trimEnd('/') + "/rest/v1/rpc/member_get_monetization_catalog")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("apikey", connection.anonKey)
            setRequestProperty("Authorization", "Bearer ${connection.accessToken}")
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        try {
            http.outputStream.use { it.write("{}".toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val stream = if (code in 200..299) http.inputStream else http.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("서비스 정보를 불러오지 못했습니다. ($code)")
            JSONArray(response)
        } finally { http.disconnect() }
    }

internal suspend fun memberPremiumCatalogAvailable(connection: SupabaseConnection): Boolean =
    loadMemberPremiumCatalog(connection).length() > 0

@Composable
internal fun PremiumServicesScreen(connection: SupabaseConnection, modifier: Modifier = Modifier) {
    var catalog by remember { mutableStateOf<Map<String, PremiumCatalogStatus>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun refresh() {
        loading = true
        error = null
        try {
            val rows = loadMemberPremiumCatalog(connection)
            catalog = (0 until rows.length()).mapNotNull { i ->
                val row = rows.optJSONObject(i) ?: return@mapNotNull null
                row.optString("service_key") to PremiumCatalogStatus(row.optBoolean("enabled"), row.optBoolean("sales_ready"), row.optInt("price_krw"))
            }.toMap()
        } catch (e: Exception) {
            error = e.message ?: "서비스 정보를 불러오지 못했습니다."
        } finally { loading = false }
    }
    LaunchedEffect(connection.accessToken) { refresh() }

    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(LoveUi.RoseSoft, LoveUi.Lavender, LoveUi.Canvas)),
                    RoundedCornerShape(28.dp)
                ).padding(21.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("LOVE MATCH AI  ·  PLUS", color = Rose, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Text("관계를 이해하는 데서,\n함께 성장하는 단계로.", color = Ink, fontSize = 25.sp, lineHeight = 33.sp, fontWeight = FontWeight.ExtraBold)
                    Text("필요한 순간에 선택해 이용하는 관계 성장 도구를 준비하고 있어요.", color = Ink.copy(alpha = .72f), fontSize = 13.sp, lineHeight = 20.sp)
                    Surface(color = Color.White.copy(alpha = .8f), shape = RoundedCornerShape(50.dp)) {
                        Text("모든 유료 기능은 선택 사항입니다", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Rose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("무료로 계속 이용할 수 있어요", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("기본 검사와 기본 결과, 기본 궁합 확인 및 매칭 기회는 무료로 유지합니다. 유료 결제가 매칭 순위나 상대의 선택에 영향을 주지 않습니다.", color = Ink.copy(alpha = .7f), fontSize = 12.sp, lineHeight = 19.sp)
                }
            }
        }
        if (loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (error != null) item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(error ?: "", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    TextButton(onClick = { scope.launch { refresh() } }) { Text("다시 불러오기") }
                }
            }
        }
        item { Text("나에게 필요한 관계 도구", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold) }
        items(premiumSpecs.filter { catalog[it.key]?.enabled == true }, key = { it.key }) { spec ->
            val state = catalog[spec.key]
            val enabled = state?.enabled == true
            val salesReady = state?.salesReady == true
            val configuredPrice = state?.priceKrw?.let { String.format("%,d원", it) }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        Box(Modifier.size(43.dp).background(LoveUi.RoseSoft, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Text(spec.icon, fontSize = 21.sp)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(spec.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Text(spec.tagline, color = Ink.copy(alpha = .58f), fontSize = 11.sp)
                        }
                    }
                    Text(spec.description, color = Ink.copy(alpha = .78f), fontSize = 12.sp, lineHeight = 19.sp)
                    spec.benefits.forEach { benefit ->
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.Top) {
                            Text("✓", color = Rose, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(benefit, color = Ink.copy(alpha = .76f), fontSize = 11.sp, lineHeight = 16.sp)
                        }
                    }
                    Divider(color = LoveUi.Outline)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(if (configuredPrice != null) "예정 가격 · $configuredPrice" else spec.priceLabel, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text(spec.billingLabel, color = Ink.copy(alpha = .55f), fontSize = 10.sp)
                        }
                        Surface(
                            color = if (salesReady) LoveUi.RoseSoft else LoveUi.Canvas,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                when { salesReady -> "이용 가능"; enabled -> "출시 준비 중"; else -> "서비스 준비 중" },
                                Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                color = if (salesReady) Rose else Ink.copy(alpha = .65f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (!salesReady) {
                        Text("결제·환불·구매 복원 검증이 끝나기 전에는 결제할 수 없습니다.", color = Ink.copy(alpha = .52f), fontSize = 10.sp, lineHeight = 15.sp)
                    }
                }
            }
        }
        item {
            Text("가격은 출시 전 안내 예정 금액이며 확정 판매가가 아닙니다. 실제 제공 범위·이용 한도·자동 갱신 및 해지 조건은 결제 기능이 검증된 뒤 구매 전에 명확히 안내합니다.", color = Ink.copy(alpha = .52f), fontSize = 10.sp, lineHeight = 16.sp)
        }
    }
}
