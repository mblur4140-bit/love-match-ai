package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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

private fun premiumCategory(key: String): String = when (key) {
    "premium_report", "advanced_filters" -> "분석"
    "relationship_coach", "premium_subscription" -> "성장"
    "conversation_coach" -> "소통"
    "relationship_journal", "date_activity_planner" -> "함께하는 경험"
    else -> "나만의 공간"
}

@Composable
internal fun PremiumServicesScreen(connection: SupabaseConnection, modifier: Modifier = Modifier) {
    var catalog by remember { mutableStateOf<Map<String, PremiumCatalogStatus>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf("전체") }
    var expandedKey by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun refresh() {
        loading = true
        error = null
        try {
            val rows = loadMemberPremiumCatalog(connection)
            catalog = (0 until rows.length()).mapNotNull { i ->
                val row = rows.optJSONObject(i) ?: return@mapNotNull null
                row.optString("service_key") to PremiumCatalogStatus(
                    row.optBoolean("enabled"),
                    row.optBoolean("sales_ready"),
                    row.optInt("price_krw")
                )
            }.toMap()
        } catch (e: Exception) {
            error = e.message ?: "서비스 정보를 불러오지 못했습니다."
        } finally {
            loading = false
        }
    }
    LaunchedEffect(connection.accessToken) { refresh() }

    val activeSpecs = premiumSpecs.filter { catalog[it.key]?.enabled == true }
    val categories = listOf("전체", "분석", "성장", "소통", "함께하는 경험", "나만의 공간")
    val visibleSpecs = activeSpecs.filter {
        selectedCategory == "전체" || premiumCategory(it.key) == selectedCategory
    }

    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 34.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            if (Theme2Design.active) Theme2FeatureHeader("프리미엄 서비스", "현재 이용 가능한 선택형 혜택만 확인하세요. 기본 기능은 계속 무료입니다.", R.drawable.theme2_scene_growth)
            else Box(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFFFFE7EF), Color(0xFFECE7FA), Color(0xFFFFF3E9))),
                    RoundedCornerShape(30.dp)
                ).padding(22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Surface(color = Color.White.copy(alpha = .82f), shape = RoundedCornerShape(50.dp)) {
                        Text(appText("✦  LOVE MATCH AI  PLUS"),
                            Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            color = LoveUi.RoseDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(appText("관계를 이해한 다음,\n함께 성장하는 경험으로."),
                        color = LoveUi.Ink,
                        fontSize = 26.sp,
                        lineHeight = 35.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(appText("필요한 순간에 필요한 도구만 선택하세요.\n나와 소중한 사람을 더 잘 이해하도록 돕습니다."),
                        color = LoveUi.Ink.copy(alpha = .72f),
                        fontSize = 13.sp,
                        lineHeight = 21.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color.White.copy(alpha = .88f), shape = RoundedCornerShape(50.dp)) {
                            Text(appText("선택형 서비스"), Modifier.padding(horizontal = 10.dp, vertical = 7.dp), color = LoveUi.LavenderInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(color = Color.White.copy(alpha = .88f), shape = RoundedCornerShape(50.dp)) {
                            Text(appText("기본 기능은 계속 무료"), Modifier.padding(horizontal = 10.dp, vertical = 7.dp), color = LoveUi.RoseDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            ThemeScopedCard(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
            ) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(appText("🌷"), fontSize = 20.sp)
                        Text(appText("무료로 지켜지는 것"), color = LoveUi.Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                    Text(appText("기본 검사와 기본 결과, 기본 궁합 확인, 매칭 기회는 계속 무료입니다. 유료 이용 여부가 매칭 순위나 다른 사람의 선택에 영향을 주지 않습니다."),
                        color = LoveUi.Muted,
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
        if (loading) item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = LoveUi.Rose)
                Text(appText("이용 가능한 도구를 확인하고 있어요."), color = LoveUi.Muted, fontSize = 12.sp)
            }
        }
        if (error != null) item {
            ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(error ?: "", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    TextButton(onClick = { scope.launch { refresh() } }) { Text(appText("다시 불러오기")) }
                }
            }
        }
        if (!loading && error == null && activeSpecs.isEmpty()) item {
            ThemeScopedCard(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(appText("새로운 도구를 준비하고 있어요"), color = LoveUi.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(appText("지금 이용 중인 기본 검사와 관계 기능은 그대로 사용할 수 있습니다."), color = LoveUi.Muted, fontSize = 12.sp, lineHeight = 19.sp)
                }
            }
        }
        if (activeSpecs.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(appText("나에게 필요한 관계 도구"), color = LoveUi.Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Text(appText("기능을 살펴보고 필요한 항목을 선택해 보세요."), color = LoveUi.Muted, fontSize = 12.sp)
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category, fontSize = 12.sp) },
                            shape = RoundedCornerShape(50.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LoveUi.RoseSoft,
                                selectedLabelColor = LoveUi.RoseDark
                            )
                        )
                    }
                }
            }
            items(visibleSpecs, key = { it.key }) { spec ->
                val state = catalog[spec.key]
                val salesReady = state?.salesReady == true
                val expanded = expandedKey == spec.key
                val category = premiumCategory(spec.key)
                val price = state?.priceKrw?.takeIf { it > 0 }?.let { String.format("%,d원", it) }
                val accent = when (category) {
                    "분석" -> Color(0xFFF8E8EF)
                    "성장" -> Color(0xFFE9F3E9)
                    "소통" -> Color(0xFFE9EFFB)
                    "함께하는 경험" -> Color(0xFFFFF0E2)
                    else -> Color(0xFFF0EAF8)
                }
                ThemeScopedCard(
                    modifier = Modifier.fillMaxWidth().clickable {
                        expandedKey = if (expanded) null else spec.key
                    },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(23.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 3.dp else 1.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                            Box(
                                Modifier.size(49.dp).background(accent, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) { Text(spec.icon, fontSize = 23.sp) }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(spec.title, color = LoveUi.Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                Text(spec.tagline, color = LoveUi.Muted, fontSize = 12.sp, lineHeight = 16.sp)
                            }
                            Text(if (expanded) "접기" else "자세히", color = LoveUi.RoseDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(spec.description, color = LoveUi.Ink.copy(alpha = .78f), fontSize = 12.sp, lineHeight = 19.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Surface(color = accent, shape = RoundedCornerShape(50.dp)) {
                                Text(category, Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = LoveUi.Ink.copy(alpha = .78f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Surface(
                                color = if (salesReady) LoveUi.SuccessSoft else LoveUi.WarningSoft,
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Text(
                                    if (salesReady) "이용 준비 완료" else "출시 준비 중",
                                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    color = if (salesReady) LoveUi.Success else LoveUi.Warning,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (expanded) {
                            Divider(color = LoveUi.Outline)
                            Text(if (salesReady) "포함 기능" else "제공 예정 기능", color = LoveUi.Ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            spec.benefits.forEach { benefit ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                    Text(appText("✓"), color = LoveUi.Rose, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    Text(benefit, color = LoveUi.Muted, fontSize = 12.sp, lineHeight = 17.sp)
                                }
                            }
                            if (salesReady && spec.key == "conversation_coach") OfflineConversationCoachPanel()
                            if (salesReady && spec.key == "relationship_coach") OfflineRelationshipGrowthPanel()
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        if (salesReady && price != null) price else "출시 시 가격 안내",
                                        color = LoveUi.Ink,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        "현재 앱 내 결제 기능은 연결 전입니다. 구매는 아직 진행할 수 없습니다.",
                                        color = LoveUi.Muted,
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                                Text(appText("결제 연결 전"), color = LoveUi.Warning, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text(appText("유료 기능은 기본 경험을 제한하기 위한 것이 아니라, 더 깊은 분석과 관계 성장을 원하는 분을 위한 선택 도구입니다. 실제 판매 전에는 제공 범위, 이용 한도, 결제·환불·구독 해지 조건을 구매 화면에서 명확히 안내합니다."),
                color = LoveUi.Muted,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}
