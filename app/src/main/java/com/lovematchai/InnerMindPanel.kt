package com.lovematchai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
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
                    if (question == null || answer.isBlank()) null
                    else InnerMindAnswer(id, question.domain, answer)
                }
            }.getOrDefault(emptyList())
        }.distinctBy { it.questionId to it.answer }
    }
}

private fun Map<String, String>.toInnerMindAnswers(): List<InnerMindAnswer> = mapNotNull { (id, answer) ->
    val question = InnerMindQuestionEngine.questionById(id) ?: return@mapNotNull null
    InnerMindAnswer(id, question.domain, answer)
}

/** Six-domain reflective questions, presented with the existing follow-up card style. */
@Composable
fun InnerMindPanel(
    accessToken: String,
    relationshipContext: RelationshipContext,
    modifier: Modifier = Modifier,
    onAnswersSaved: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val answers = remember { mutableStateMapOf<String, String>() }
    val askedIds = remember { mutableStateMapOf<String, Boolean>() }
    var currentQuestions by remember { mutableStateOf<List<InnerMindQuestion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var roundsUsed by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("") }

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
                    if (id.isNotBlank()) answers[id] = item.optString("answer")
                }
                val ids = saved.optJSONArray("askedIds") ?: JSONArray()
                for (i in 0 until ids.length()) {
                    val id = ids.optString(i)
                    if (id.isNotBlank()) askedIds[id] = true
                }
            }
            currentQuestions = InnerMindCycleEngine.nextPlan(
                answers = answers.toInnerMindAnswers(),
                alreadyAskedIds = askedIds.keys,
                roundsUsed = roundsUsed
            ).questions
        }.onFailure {
            status = "이전 탐색 기록을 불러오지 못했어요. 새 탐색을 시작합니다."
            currentQuestions = InnerMindQuestionEngine.initialPlan().questions
        }
        loading = false
    }

    fun saveAndContinue() {
        if (saving) return
        val submitted = currentQuestions.filter { answers[it.id].orEmpty().trim().isNotEmpty() }
        if (submitted.isEmpty()) {
            status = "답변하고 싶은 질문에 실제 경험이나 생각을 적어주세요. 건너뛰어도 괜찮아요."
            return
        }
        scope.launch {
            saving = true
            status = ""
            runCatching {
                currentQuestions.forEach { askedIds[it.id] = true }
                roundsUsed += 1
                val saved = JSONObject().apply {
                    put("roundsUsed", roundsUsed)
                    put("askedIds", JSONArray(askedIds.keys.toList()))
                    put("answers", JSONArray().apply {
                        answers.forEach { (id, answer) ->
                            val question = InnerMindQuestionEngine.questionById(id) ?: return@forEach
                            put(JSONObject().apply {
                                put("questionId", id)
                                put("domain", question.domain.code)
                                put("answer", answer)
                            })
                        }
                    })
                }
                context.profileDataStore.edit { it[storageKey] = saved.toString() }
                onAnswersSaved()
                val report = InnerMindAnalysisEngine.analyze(answers.toInnerMindAnswers())
                val plan = InnerMindCycleEngine.nextPlan(
                    answers = answers.toInnerMindAnswers(),
                    alreadyAskedIds = askedIds.keys,
                    roundsUsed = roundsUsed
                )
                currentQuestions = plan.questions
                status = if (plan.shouldFinalize) {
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
        colors = CardDefaults.cardColors(containerColor = LoveUi.RoseTint)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("INNER MIND · 내면 심리 탐색", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            Text(
                "감정의 뿌리 · 애착과 불안 · 반복되는 관계 · 사랑의 욕구 · 방어와 회피 · 내면의 갈등을 여섯 영역으로 살펴봅니다. 정답은 없고, 답하고 싶지 않은 질문은 건너뛰어도 됩니다.",
                color = LoveUi.MutedStrong, fontSize = 13.sp, lineHeight = 19.sp
            )
            InnerMindDomain.values().forEach { domain ->
                val count = answers.keys.count { id ->
                    InnerMindQuestionEngine.questionById(id)?.domain == domain && answers[id].orEmpty().isNotBlank()
                }
                val progressLabel = if (count > 0) "탐색 중" else "대기"
                Text(
                    "${domain.title} · $progressLabel",
                    color = if (count > 0) LoveUi.RoseAccent else LoveUi.MutedStrong,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
            if (loading) {
                Text("이전 탐색 기록을 확인하고 있어요.", color = LoveUi.MutedStrong, fontSize = 13.sp)
            } else if (currentQuestions.isEmpty()) {
                Text(
                    status.ifBlank { "현재 추가 질문이 없어요. 저장된 답변은 결과의 참고 근거로 유지됩니다." },
                    color = LoveUi.MutedStrong, fontSize = 13.sp
                )
            } else {
                currentQuestions.forEachIndexed { index, question ->
                    Text(
                        "${index + 1}. ${question.prompt}",
                        color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp
                    )
                    OutlinedTextField(
                        value = answers[question.id].orEmpty(),
                        onValueChange = { answers[question.id] = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("실제 경험이나 생각을 편하게 적어주세요.") },
                        minLines = 2,
                        maxLines = 5
                    )
                }
                Button(
                    onClick = { saveAndContinue() },
                    enabled = !saving && !loading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (saving) "저장하고 다음 질문 준비 중..." else "답변 저장 및 다음 질문")
                }
            }
            if (status.isNotBlank() && currentQuestions.isNotEmpty()) {
                Text(status, color = LoveUi.MutedStrong, fontSize = 12.sp)
            }
            Text(
                "이 탐색은 자기성찰을 돕는 참고자료이며 정신질환·트라우마·무의식 진단이 아닙니다. CORE DNA와 NBTI 점수에는 합산하지 않습니다.",
                color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 16.sp
            )
        }
    }
}
