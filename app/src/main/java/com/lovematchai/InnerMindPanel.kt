package com.lovematchai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

internal object InnerMindProgressStore {
    fun storageKey(accessToken: String, relationshipContext: RelationshipContext) = run {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(accessToken.toByteArray(Charsets.UTF_8))
            .take(10).joinToString("") { "%02x".format(it) }
        stringPreferencesKey("inner_mind_${digest}_${relationshipContext.name.lowercase()}")
    }

    suspend fun loadAll(context: android.content.Context, accessToken: String): List<InnerMindAnswer> {
        val preferences = context.profileDataStore.data.first()
        return RelationshipContext.values().flatMap { relationship ->
            val raw = preferences[storageKey(accessToken, relationship)] ?: return@flatMap emptyList()
            runCatching {
                val saved = JSONObject(raw)
                val rows = saved.optJSONArray("answers") ?: JSONArray()
                (0 until rows.length()).mapNotNull { index ->
                    val item = rows.optJSONObject(index) ?: return@mapNotNull null
                    val id = item.optString("questionId")
                    val answer = item.optString("answer").trim()
                    val question = InnerMindQuestionEngine.questionById(id)
                    val domain = question?.domain ?: runCatching { InnerMindDomain.valueOf(item.optString("domain")) }.getOrNull()
                    if (domain == null || answer.isBlank()) null else InnerMindAnswer(id, domain, answer)
                }
            }.getOrDefault(emptyList())
        }.distinctBy { it.questionId to it.answer }
    }
}

private fun Map<String, String>.toInnerMindAnswers(dynamicDomains: Map<String, InnerMindDomain> = emptyMap()): List<InnerMindAnswer> = mapNotNull { (id, answer) ->
    val domain = InnerMindQuestionEngine.questionById(id)?.domain ?: dynamicDomains[id] ?: return@mapNotNull null
    InnerMindAnswer(id, domain, answer)
}

private const val MAX_INNER_MIND_ROUNDS = 3

@Composable
private fun InnerMindOrnament(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val center = this.center
        val radius = size.minDimension * 0.31f
        drawCircle(Color(0xFFFFF9FF), radius = radius * 1.55f)
        drawCircle(Color(0xFFD9C5ED), radius = radius, style = Stroke(2.dp.toPx()))
        drawCircle(Color(0xFFE9BBD2).copy(alpha = 0.55f), radius = radius * 0.68f, style = Stroke(1.5.dp.toPx()))
        drawCircle(Color(0xFF9B79C8).copy(alpha = 0.16f), radius = radius * 0.38f)
        drawCircle(Color(0xFFD5B16F), radius = radius * 0.09f)
        drawLine(Color(0xFFD5B16F).copy(alpha = 0.7f),
            androidx.compose.ui.geometry.Offset(center.x - radius * 1.2f, center.y),
            androidx.compose.ui.geometry.Offset(center.x + radius * 1.2f, center.y), 1.dp.toPx())
    }
}

/** Six-domain reflective questions, presented with the existing follow-up card style. */
@Composable
fun InnerMindPanel(
    connection: SupabaseConnection,
    accessToken: String,
    relationshipContext: RelationshipContext,
    nbtiProfile: ContextNbtiProfile? = null,
    modifier: Modifier = Modifier,
    onAnswersSaved: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val answers = remember { mutableStateMapOf<String, String>() }
    val askedIds = remember { mutableStateMapOf<String, Boolean>() }
    val dynamicDomains = remember { mutableStateMapOf<String, InnerMindDomain>() }
    val dynamicPrompts = remember { mutableStateMapOf<String, String>() }
    var adaptiveCandidates by remember { mutableStateOf<List<AdaptiveQuestionCandidate>>(emptyList()) }
    var completedAdaptiveGaps by remember { mutableStateOf<Set<String>>(emptySet()) }
    var currentQuestions by remember { mutableStateOf<List<InnerMindQuestion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var roundsUsed by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("") }
    var currentQuestionIndex by remember { mutableStateOf(0) }

    val storageKey = remember(accessToken, relationshipContext) {
        InnerMindProgressStore.storageKey(accessToken, relationshipContext)
    }

    LaunchedEffect(storageKey) {
        loading = true
        runCatching {
            val raw = context.profileDataStore.data.first()[storageKey]
            if (!raw.isNullOrBlank()) {
                val saved = JSONObject(raw)
                roundsUsed = saved.optInt("roundsUsed", 0)
                val savedAnswers = saved.optJSONArray("answers") ?: JSONArray()
                for (i in 0 until savedAnswers.length()) {
                    val item = savedAnswers.optJSONObject(i) ?: continue
                    val id = item.optString("questionId")
                    if (id.isNotBlank()) {
                        answers[id] = item.optString("answer")
                        runCatching { InnerMindDomain.valueOf(item.optString("domain")) }.getOrNull()?.let { dynamicDomains[id] = it }
                        item.optString("prompt").takeIf { it.isNotBlank() }?.let { dynamicPrompts[id] = it }
                    }
                }
                val ids = saved.optJSONArray("askedIds") ?: JSONArray()
                for (i in 0 until ids.length()) {
                    val id = ids.optString(i)
                    if (id.isNotBlank()) askedIds[id] = true
                }
            }
            val allAnswers = answers.toInnerMindAnswers(dynamicDomains)
            currentQuestions = InnerMindCycleEngine.nextPlan(allAnswers, askedIds.keys, roundsUsed).questions
            completedAdaptiveGaps = if (raw.isNullOrBlank()) emptySet() else {
                val gaps = JSONObject(raw).optJSONArray("completedAdaptiveGaps") ?: JSONArray()
                (0 until gaps.length()).map { gaps.optString(it) }.toSet()
            }
            adaptiveCandidates = if (roundsUsed < MAX_INNER_MIND_ROUNDS) {
                nbtiProfile?.let { profile ->
                    IntegratedPersonalityEngine.planFollowUpQuestions(
                        listOf(profile), askedIds.keys, 3, completedAdaptiveGaps
                    ).candidates
                }.orEmpty()
            } else emptyList()
        }.onFailure {
            status = "이전 탐색 기록을 불러오지 못했어요. 새 탐색을 시작합니다."
            currentQuestions = InnerMindQuestionEngine.initialPlan().questions
        }
        loading = false
    }

    fun saveAndContinue() {
        if (saving) return
        val hasSubmittedAnswer = currentQuestions.any { answers[it.id].orEmpty().trim().isNotEmpty() } ||
            adaptiveCandidates.any { answers[it.id].orEmpty().trim().isNotEmpty() }
        if (!hasSubmittedAnswer) {
            status = "답변할 질문에서 가장 가까운 선택지를 골라주세요. 건너뛰어도 괜찮아요."
            return
        }
        scope.launch {
            saving = true
            status = ""
            runCatching {
                currentQuestions.filter { answers[it.id].orEmpty().isNotBlank() }.forEach { askedIds[it.id] = true }
                adaptiveCandidates.filter { answers[it.id].orEmpty().trim().isNotEmpty() }.forEach { candidate ->
                    askedIds[candidate.id] = true
                    dynamicDomains[candidate.id] = when (candidate.axisCode) {
                        "EI" -> InnerMindDomain.ATTACHMENT_SECURITY
                        "SN" -> InnerMindDomain.EMOTIONAL_ROOTS
                        "TF" -> InnerMindDomain.INNER_CONFLICT
                        else -> InnerMindDomain.PROTECTIVE_PATTERNS
                    }
                    dynamicPrompts[candidate.id] = candidate.prompt
                    completedAdaptiveGaps = completedAdaptiveGaps + "${candidate.axisCode}:${candidate.gap.name}"
                }
                roundsUsed += 1
                val saved = JSONObject().apply {
                    put("completedAdaptiveGaps", JSONArray(completedAdaptiveGaps.toList()))
                    put("roundsUsed", roundsUsed)
                    put("askedIds", JSONArray(askedIds.keys.toList()))
                    put("answers", JSONArray().apply {
                        answers.forEach { (id, answer) ->
                            val question = InnerMindQuestionEngine.questionById(id)
                            if (question == null && id !in dynamicDomains) return@forEach
                            put(JSONObject().apply {
                                put("questionId", id)
                                put("domain", (question?.domain ?: dynamicDomains[id])?.name.orEmpty())
                                put("prompt", question?.prompt ?: dynamicPrompts[id].orEmpty())
                                put("answer", answer)
                            })
                        }
                    })
                }
                context.profileDataStore.edit { it[storageKey] = saved.toString() }
                onAnswersSaved()
                val allAnswers = answers.toInnerMindAnswers(dynamicDomains)
                val report = InnerMindAnalysisEngine.analyze(allAnswers)
                val deepLevel = when {
                    report.sufficientlyExploredDomainCount >= 6 -> 3
                    report.sufficientlyExploredDomainCount >= 4 -> 2
                    report.sufficientlyExploredDomainCount >= 2 -> 1
                    else -> 0
                }
                if (deepLevel > 0) {
                    runCatching { CloudProfileApi.updateMyAssessmentLevel(connection, "inner_mind_assessment_level", deepLevel) }
                }
                val plan = InnerMindCycleEngine.nextPlan(
                    answers = allAnswers,
                    alreadyAskedIds = askedIds.keys,
                    roundsUsed = roundsUsed
                )
                currentQuestions = plan.questions
                currentQuestionIndex = 0
                adaptiveCandidates = if (roundsUsed < MAX_INNER_MIND_ROUNDS) {
                    nbtiProfile?.let { profile ->
                        IntegratedPersonalityEngine.planFollowUpQuestions(
                            listOf(profile), askedIds.keys, 3, completedAdaptiveGaps
                        ).candidates
                    }.orEmpty()
                } else emptyList()
                if (plan.shouldFinalize && adaptiveCandidates.isEmpty() && deepLevel > 0) {
                    (1..deepLevel).forEach { stage ->
                        AssessmentSnapshotStore.add(
                            context, accessToken, "INNER_MIND", stage,
                            "INNER MIND · LEVEL $stage",
                            "완료 당시의 내면 탐색 응답과 영역별 분석 기록",
                            JSONObject(saved.toString()).put("relationshipContext", relationshipContext.name)
                                .put("analysisLevel", deepLevel)
                                .put("answeredDomainCount", report.answeredDomainCount)
                                .put("sufficientlyExploredDomainCount", report.sufficientlyExploredDomainCount)
                        )
                    }
                }
                status = if (plan.shouldFinalize && adaptiveCandidates.isEmpty()) {
                    "여섯 영역의 현재 탐색을 마쳤어요. 답변 범위와 한계가 함께 유지됩니다."
                } else {
                    "답변을 저장했어요. ${report.answeredDomainCount}/6개 영역을 살펴봤고, 다음 질문을 준비했어요."
                }
            }.onFailure {
                status = "답변 저장 중 문제가 발생했어요. 다시 시도해 주세요."
            }
            saving = false
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Theme2Design.cardOutline),
        colors = CardDefaults.cardColors(containerColor = Theme2Design.cardSurface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF4F3B70), Color(0xFF80649E), Color(0xFFB98BAF))
                        ),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 17.dp)
            ) {
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Box(
                        modifier = Modifier.size(82.dp)
                            .background(Color.White.copy(alpha = 0.13f), RoundedCornerShape(22.dp)),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) { InnerMindOrnament(Modifier.size(76.dp)) }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("INNER MIND  /  SELF EXPLORATION", color = Color(0xFFFFE8C5), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                        Text("내면 심리 탐색", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
                        Text("여섯 갈래 마음의 지도를 따라가요", color = Color(0xFFF4EAF8), fontSize = 12.sp)
                    }
                }
            }
            Text(
                "여섯 영역을 질문별 선택지로 살펴봅니다. 각 질문에서 현재 나와 가장 가까운 항목 하나를 선택하세요. 정답은 없으며 건너뛰어도 됩니다.",
                color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 19.sp
            )
            InnerMindDomain.values().forEach { domain ->
                val count = answers.keys.count { id ->
                    InnerMindQuestionEngine.questionById(id)?.domain == domain && answers[id].orEmpty().isNotBlank()
                }
                val progressLabel = if (count > 0) "탐색 중" else "대기"
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .border(
                            1.dp,
                            if (count > 0) Theme2Design.palette.primary.copy(alpha = 0.25f) else Color(0xFFECE4F0),
                            RoundedCornerShape(14.dp)
                        )
                        .background(
                            if (count > 0) Color(0xFFF4EEF9) else Color(0xFFFCFAFD),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(7.dp)
                            .background(
                                if (count > 0) Color(0xFFB88ACD) else Color(0xFFD9CFDF),
                                RoundedCornerShape(50)
                            )
                    )
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(start = 8.dp))
                    Text(domain.title, color = Theme2Design.palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                    Text(
                        if (count > 0) "응답 $count" else progressLabel,
                        color = if (count > 0) Theme2Design.palette.primary else Theme2Design.palette.muted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
            val exploredDomains = InnerMindAnalysisEngine.analyze(answers.toInnerMindAnswers(dynamicDomains)).sufficientlyExploredDomainCount
            val displayedLevel = when {
                exploredDomains >= 6 -> 3
                exploredDomains >= 4 -> 2
                exploredDomains >= 2 -> 1
                else -> 0
            }
            Text(
                "나를 아는 레벨 · 심층분석 LEVEL $displayedLevel/3  ·  충분히 살펴본 영역 $exploredDomains/6",
                color = Theme2Design.palette.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            if (loading) {
                Text("이전 탐색 기록을 확인하고 있어요.", color = LoveUi.MutedStrong, fontSize = 13.sp)
            } else {
                val totalQuestions = currentQuestions.size + adaptiveCandidates.size
                if (totalQuestions == 0) {
                    Text(
                        status.ifBlank { "현재 추가 질문이 없어요. 저장된 답변은 결과의 참고 근거로 유지됩니다." },
                        color = LoveUi.MutedStrong, fontSize = 13.sp
                    )
                } else {
                    val questionIndex = currentQuestionIndex.coerceIn(0, totalQuestions - 1)
                    val isAdaptiveQuestion = questionIndex >= currentQuestions.size
                    val baseIndex = questionIndex.coerceAtMost((currentQuestions.size - 1).coerceAtLeast(0))
                    val adaptiveIndex = (questionIndex - currentQuestions.size).coerceAtLeast(0)
                    val activeId: String
                    val activePrompt: String
                    val activeDomain: InnerMindDomain
                    if (isAdaptiveQuestion) {
                        val candidate = adaptiveCandidates[adaptiveIndex]
                        activeId = candidate.id
                        activePrompt = candidate.prompt
                        activeDomain = when (candidate.axisCode) {
                            "EI" -> InnerMindDomain.ATTACHMENT_SECURITY
                            "SN" -> InnerMindDomain.EMOTIONAL_ROOTS
                            "TF" -> InnerMindDomain.INNER_CONFLICT
                            else -> InnerMindDomain.PROTECTIVE_PATTERNS
                        }
                    } else {
                        val question = currentQuestions[baseIndex]
                        activeId = question.id
                        activePrompt = question.prompt
                        activeDomain = question.domain
                    }
                    val selectedAnswer = answers[activeId].orEmpty()
                    val options = InnerMindQuestionEngine.optionsFor(activeDomain)

                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(
                            "질문 ${questionIndex + 1} / $totalQuestions",
                            color = if (Theme2Design.active) Color(0xFF8D70A5) else LoveUi.RoseAccent,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp
                        )
                        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                        Text(
                            "응답 ${answers.values.count { it.isNotBlank() }}개 완료",
                            color = LoveUi.MutedStrong, fontSize = 12.sp
                        )
                    }
                    if (Theme2Design.active) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE9DDF0)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCFF))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Text("INNER JOURNEY", color = Color(0xFF9679AC), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                                    androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                                    Text("${((questionIndex + if (selectedAnswer.isNotBlank()) 1 else 0).toFloat() / totalQuestions.toFloat() * 100).toInt()}%", color = Color(0xFF806391), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                LinearProgressIndicator(
                                    progress = { (questionIndex + if (selectedAnswer.isNotBlank()) 1 else 0).toFloat() / totalQuestions.toFloat() },
                                    modifier = Modifier.fillMaxWidth().height(6.dp),
                                    color = Color(0xFF9B7BB8),
                                    trackColor = Color(0xFFF0E8F4)
                                )
                            }
                        }
                    } else {
                        LinearProgressIndicator(
                            progress = { (questionIndex + if (selectedAnswer.isNotBlank()) 1 else 0).toFloat() / totalQuestions.toFloat() },
                            modifier = Modifier.fillMaxWidth(),
                            color = Theme2Design.palette.primary,
                            trackColor = Theme2Design.palette.primarySoft
                        )
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(23.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE8DCEF)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(112.dp)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFFFFFBFF), Color(0xFFF0E7F6), Color(0xFFE9DDEC))
                                        ),
                                        RoundedCornerShape(18.dp)
                                    ),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                InnerMindOrnament(Modifier.size(104.dp))
                            }
                            Text(
                                if (isAdaptiveQuestion) "NBTI 기반 추가 탐색" else activeDomain.title,
                                color = Theme2Design.palette.secondaryInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                activePrompt,
                                color = Theme2Design.palette.ink,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                lineHeight = 27.sp
                            )
                            Text(
                                "정답은 없어요. 이상적인 모습보다 지금의 나와 가장 가까운 항목을 골라주세요.",
                                color = Color(0xFF65566B),
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.Medium
                            )
                            options.forEach { option ->
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(
                                            if (selectedAnswer == option) Theme2Design.palette.primarySoft else Color(0xFFFBF8FC),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { answers[activeId] = option }
                                        .padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedAnswer == option,
                                        onClick = { answers[activeId] = option },
                                        colors = androidx.compose.material3.RadioButtonDefaults.colors(selectedColor = Theme2Design.palette.primary)
                                    )
                                    Text(option, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
                                }
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { currentQuestionIndex = (questionIndex - 1).coerceAtLeast(0) },
                            enabled = questionIndex > 0,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(15.dp),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                containerColor = Theme2Design.palette.surface,
                                contentColor = Theme2Design.palette.primary
                            )
                        ) { Text("이전") }
                        if (questionIndex < totalQuestions - 1) {
                            Button(
                                onClick = { currentQuestionIndex = questionIndex + 1 },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(15.dp),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Theme2Design.palette.primary)
                            ) { Text("다음 문항") }
                        } else {
                            Button(
                                onClick = { saveAndContinue() },
                                enabled = !saving,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(15.dp),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Theme2Design.palette.primary)
                            ) { Text(if (saving) "저장 중..." else "답변 저장 및 다음 질문") }
                        }
                    }
                    Text(
                        "답변은 자동으로 임시 유지됩니다. 건너뛰어도 괜찮으며, 저장 후 다음 탐색 질문을 이어갈 수 있어요.",
                        color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 18.sp
                    )
                }
            }
            Text(
                "이 탐색은 자기성찰을 돕는 참고자료이며 정신질환·트라우마·무의식 진단이 아닙니다. CORE DNA와 NBTI 점수에는 합산하지 않습니다.",
                color = LoveUi.MutedStrong, fontSize = 12.sp, lineHeight = 16.sp
            )
        }
    }
}
