package com.lovematchai

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/**
 * Renders analysis-requested, open-ended follow-ups inside the NBTI result flow.
 * Narrative answers are persisted separately from numeric axis answers and are
 * used only to suppress already-addressed evidence gaps, never to change scores.
 */
@Composable
fun AdaptiveFollowUpPanel(
    accessToken: String,
    relationshipContext: RelationshipContext,
    nuanceReport: MbtiNuanceReport,
    responseInsights: List<ResponseCategoryInsight> = emptyList(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val askedIds = remember { mutableStateListOf<String>() }
    val completedGaps = remember { mutableStateListOf<String>() }
    val responses = remember { mutableStateMapOf<String, String>() }
    var candidates by remember { mutableStateOf<List<AdaptiveQuestionCandidate>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var roundsUsed by remember { mutableStateOf(0) }
    val storageKey = remember(accessToken, relationshipContext) {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(accessToken.toByteArray(Charsets.UTF_8))
            .take(10).joinToString("") { "%02x".format(it) }
        stringPreferencesKey("adaptive_followup_${digest}_${relationshipContext.name.lowercase()}")
    }
    val profile = remember(relationshipContext, nuanceReport) {
        listOf(ContextNbtiProfile(relationshipContext, nuanceReport))
    }

    LaunchedEffect(storageKey) {
        loading = true
        runCatching {
            val raw = context.profileDataStore.data.first()[storageKey]
            if (!raw.isNullOrBlank()) {
                val saved = JSONObject(raw)
                val ids = saved.optJSONArray("askedIds") ?: JSONArray()
                for (i in 0 until ids.length()) askedIds.add(ids.optString(i))
                val gaps = saved.optJSONArray("completedGaps") ?: JSONArray()
                for (i in 0 until gaps.length()) {
                    completedGaps.add(gaps.optString(i))
                }
                val savedResponses = saved.optJSONObject("responses") ?: JSONObject()
                savedResponses.keys().forEach { id -> responses[id] = savedResponses.optString(id) }
                roundsUsed = saved.optInt("roundsUsed", 0)
            }
            val directive = AssessmentIntelligenceCoordinator.nextStep(
                contextProfiles = profile,
                alreadyAskedQuestionIds = askedIds.toSet(),
                followUpRoundsUsed = roundsUsed,
                maxFollowUpRounds = 3,
                remainingQuestionBudget = (6 - askedIds.size).coerceAtLeast(0),
                minimumEvidenceSatisfied = false,
                completedFollowUpGaps = completedGaps.toSet()
            )
            candidates = directive.nextQuestions + ResponsePatternAnalyzer.followUpCandidates(
                responseInsights, askedIds.toSet(), (3 - directive.nextQuestions.size).coerceAtLeast(0)
            )
            if (directive.action == IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS) {
                status = "현재 응답만으로는 추가 확인에 한계가 있어요. 결과는 탐색적 참고자료로 봐주세요."
            }
        }.onFailure {
            status = "추가 질문 기록을 불러오지 못했어요. 기본 검사 결과는 그대로 유지됩니다."
        }
        loading = false
    }

    fun persistAndContinue() {
        if (saving) return
        val answered = candidates.filter { responses[it.id].orEmpty().trim().length >= 12 }
        if (answered.isEmpty()) {
            status = "실제 경험을 확인할 수 있도록 12자 이상으로 조금 더 구체적으로 적어주세요."
            return
        }
        scope.launch {
            saving = true
            status = ""
            runCatching {
                answered.forEach {
                    if (it.id !in askedIds) askedIds.add(it.id)
                    val completedKey = "${it.axisCode}:${it.gap.name}"
                    if (completedKey !in completedGaps) completedGaps.add(completedKey)
                }
                roundsUsed += 1
                val saved = JSONObject().apply {
                    put("askedIds", JSONArray(askedIds.toList()))
                    put("completedGaps", JSONArray(completedGaps.toList()))
                    put("responses", JSONObject().apply {
                        responses.forEach { (id, value) -> put(id, value) }
                    })
                    put("roundsUsed", roundsUsed)
                }
                context.profileDataStore.edit { preferences -> preferences[storageKey] = saved.toString() }

                // First return to analysis after receiving new self-report evidence.
                val reanalysis = AssessmentIntelligenceCoordinator.nextStep(
                    contextProfiles = profile,
                    alreadyAskedQuestionIds = askedIds.toSet(),
                    newEvidenceSinceLastAnalysis = true,
                    followUpRoundsUsed = roundsUsed,
                    maxFollowUpRounds = 3,
                    remainingQuestionBudget = (6 - askedIds.size).coerceAtLeast(0),
                    completedFollowUpGaps = completedGaps.toSet()
                )
                check(reanalysis.action == IntelligenceCycleAction.RUN_ANALYSIS)

                // The updated evidence-quality state then drives the next question plan.
                val next = AssessmentIntelligenceCoordinator.nextStep(
                    contextProfiles = profile,
                    alreadyAskedQuestionIds = askedIds.toSet(),
                    followUpRoundsUsed = roundsUsed,
                    maxFollowUpRounds = 3,
                    remainingQuestionBudget = (6 - askedIds.size).coerceAtLeast(0),
                    completedFollowUpGaps = completedGaps.toSet()
                )
                candidates = next.nextQuestions + ResponsePatternAnalyzer.followUpCandidates(
                    responseInsights, askedIds.toSet(), (3 - next.nextQuestions.size).coerceAtLeast(0)
                )
                status = when (next.action) {
                    IntelligenceCycleAction.ASK_FOLLOW_UP -> "답변을 저장했고, 분석 결과에 따라 다음 확인 질문을 준비했어요."
                    IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS -> "답변을 저장했어요. 추가 질문 한도에 도달해 현재 근거의 한계를 유지합니다."
                    IntelligenceCycleAction.FINALIZE -> "답변을 저장했어요. 현재 확인할 추가 질문은 없습니다."
                    else -> "답변을 저장했어요."
                }
            }.onFailure {
                status = "답변 저장 중 문제가 발생했어요. 다시 시도해 주세요."
            }
            saving = false
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (Theme2Design.active) 25.dp else 20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (Theme2Design.active) Color(0xFFFFFCFF) else LoveUi.RoseTint
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (Theme2Design.active) Color(0xFFE5D8ED) else LoveUi.Outline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (Theme2Design.active) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("분석 기반 추가 질문", color = if (Theme2Design.active) Color(0xFF59466D) else Ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            Text(
                "응답에서 더 확인할 부분을 질문엔진이 골랐어요. 실제 경험과 본인의 설명을 적어주세요. 이 답변은 객관식 NBTI 점수에 합산하지 않고 분석 근거로 별도 보관합니다.",
                color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 19.sp
            )
            if (loading) {
                Text("분석 결과를 바탕으로 추가 질문을 준비하고 있어요.", color = LoveUi.MutedStrong, fontSize = 13.sp)
            } else if (candidates.isEmpty()) {
                Text(
                    status.ifBlank { "현재 확인할 추가 질문이 없거나 질문 한도에 도달했어요. 기존 결과를 참고해 주세요." },
                    color = LoveUi.MutedStrong, fontSize = 13.sp
                )
            } else {
                candidates.forEachIndexed { index, candidate ->
                    if (Theme2Design.active) {
                        Text(
                            "FOLLOW-UP  ${(index + 1).toString().padStart(2, '0')}",
                            color = Color(0xFF9A7DB5),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        "${index + 1}. ${candidate.prompt}",
                        color = if (Theme2Design.active) Color(0xFF40354B) else Ink,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                    OutlinedTextField(
                        value = responses[candidate.id].orEmpty(),
                        onValueChange = { responses[candidate.id] = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("실제 경험이나 생각을 자유롭게 적어주세요.") },
                        minLines = 2,
                        maxLines = 5
                    )
                }
                Button(
                    onClick = { persistAndContinue() },
                    enabled = !saving && !loading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(if (Theme2Design.active) 16.dp else 12.dp),
                    colors = if (Theme2Design.active) ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8D70A5),
                        contentColor = Color.White
                    ) else ButtonDefaults.buttonColors()
                ) {
                    Text(if (saving) "저장하고 분석 중..." else "답변 저장 및 다음 질문 분석")
                }
            }
            if (status.isNotBlank() && candidates.isNotEmpty()) {
                Text(status, color = LoveUi.MutedStrong, fontSize = 13.sp)
            }
            if (askedIds.isNotEmpty()) {
                Text("추가 질문 응답 ${askedIds.size}개 저장됨", color = LoveUi.MutedStrong, fontSize = 13.sp)
            }
        }
    }
}
