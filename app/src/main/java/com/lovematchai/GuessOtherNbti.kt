package com.lovematchai

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class GuessRelationship(val label: String) {
    CRUSH("호감 있는 사람"), ROMANTIC("연인"), FRIEND("친구"), WORKPLACE("직장 동료"), FAMILY("가족")
}

data class GuessQuestion(
    val id: String,
    val axis: Int,
    val prompt: String,
    val options: List<String>
)

data class GuessAxisResult(
    val label: String,
    val leftPole: String,
    val rightPole: String,
    val rightPercent: Int,
    val interpretation: String,
    val observedCount: Int
)

data class GuessNbtiResult(
    val relationship: GuessRelationship,
    val likelyType: String,
    val alternatives: List<String>,
    val axes: List<GuessAxisResult>,
    val answeredCount: Int,
    val coverage: String,
    val summary: String,
    val conversationPrompts: List<String>
)

object GuessOtherNbtiEngine {
    const val UNKNOWN_ANSWER = -1
    // Keep pole order identical to RelationshipNbtiQuestionBank's leftLabel/rightLabel.
    private val axes = listOf(
        Triple("에너지 충전", "I", "E"),
        Triple("정보를 받아들이는 방식", "S", "N"),
        Triple("판단의 기준", "T", "F"),
        Triple("일과 생활의 리듬", "J", "P")
    )
    private val sourceContext = mapOf(
        GuessRelationship.CRUSH to RelationshipContext.ROMANTIC,
        GuessRelationship.ROMANTIC to RelationshipContext.ROMANTIC,
        GuessRelationship.FRIEND to RelationshipContext.FRIENDSHIP,
        GuessRelationship.WORKPLACE to RelationshipContext.WORKPLACE,
        GuessRelationship.FAMILY to RelationshipContext.FAMILY
    )

    private fun observerPrompt(context: GuessRelationship, source: String): String {
        // Keep the source situation intact. Only repair the few stems that explicitly
        // refer to the test-taker in first person; broad noun substitution corrupts perspective.
        val prompt = when (context) {
            GuessRelationship.CRUSH, GuessRelationship.ROMANTIC -> source
                .replace("새로운 사람들과 함께하는 커플 모임에서 나는 어떤 역할을 하나요?",
                    "새로운 사람들과 함께하는 커플 모임에서 그 사람은 어떤 역할을 하나요?")
                .replace("기념일을 보낸 뒤 여운을 즐기는 나의 방식은 무엇인가요?",
                    "기념일을 보낸 뒤 그 사람은 어떤 방식으로 여운을 즐기나요?")
            GuessRelationship.FRIEND -> source
                .replace("오랜만에 친구를 만나면 근황을 듣는 편인가요, 내 이야기를 먼저 나누나요?",
                    "오랜만에 친구를 만나면 그 사람은 상대의 근황을 듣나요, 자신의 이야기를 먼저 나누나요?")
                .replace("친구가 약속을 취소하면 이유와 내게 미친 영향 중 무엇을 더 중요하게 보나요?",
                    "친구가 약속을 취소하면 그 사람은 취소 이유와 자신에게 미친 영향 중 무엇을 더 중요하게 보나요?")
                .replace("친구가 어려운 부탁을 하면 내 상황과 친구의 필요를 어떤 순서로 판단하나요?",
                    "그 사람이 친구에게 어려운 부탁을 받으면 자신의 상황과 부탁한 친구의 필요를 어떤 순서로 살피나요?")
                .replace("친구에게 어려운 부탁을 거절해야 할 때 내 사정을 분명히 설명하는 것과 상대의 실망을 줄이는 것 중 무엇을 먼저 생각하나요?",
                    "그 사람이 친구의 어려운 부탁을 거절해야 할 때 자신의 사정을 분명히 설명하는 것과 상대의 실망을 줄이는 것 중 무엇을 먼저 고려하나요?")
            GuessRelationship.WORKPLACE -> source
            GuessRelationship.FAMILY -> source
                .replace("가족의 의견을 들을 때 대화를 주고받으며 내 생각도 정리되나요?",
                    "가족의 의견을 들을 때 그 사람은 대화를 주고받으며 자신의 생각도 정리하나요?")
                .replace("가족의 부탁이 내 계획과 충돌하면 약속의 원칙과 가족의 사정을 어떻게 비교하나요?",
                    "가족의 부탁이 그 사람의 계획과 충돌하면 약속의 원칙과 가족의 사정을 어떻게 비교하나요?")
        }
        return "아래 상황에서 그 사람이 실제로 보이는 반응을 떠올려 보세요. $prompt"
    }

    private fun toGuessQuestion(context: GuessRelationship, question: MbtiQuestion): GuessQuestion {
        val axis = listOf("EI", "SN", "TF", "JP").indexOf(question.axis)
        require(axis >= 0) { "알 수 없는 NBTI 성향 축: ${question.axis}" }
        return GuessQuestion(
            id = "guess_${sourceContext.getValue(context).name.lowercase()}_${question.id}",
            axis = axis,
            prompt = observerPrompt(context, question.prompt),
            options = listOf(
                "관찰한 말·행동이 ‘${question.leftLabel}’ 쪽에 매우 가까워요",
                "관찰한 말·행동이 ‘${question.leftLabel}’ 쪽에 조금 가까워요",
                "관찰한 말·행동이 ‘${question.rightLabel}’ 쪽에 조금 가까워요",
                "관찰한 말·행동이 ‘${question.rightLabel}’ 쪽에 매우 가까워요"
            )
        )
    }

    private val questionsByRelationship: Map<GuessRelationship, List<GuessQuestion>> by lazy {
        GuessRelationship.values().associateWith { relationship ->
            val source = RelationshipNbtiQuestionBank.questionsFor(sourceContext.getValue(relationship))
            source.map { toGuessQuestion(relationship, it) }.also { questions ->
                check(questions.size == 96) { "${relationship.label}: 관찰 질문은 96개여야 합니다." }
                check(questions.map { it.id }.distinct().size == questions.size) { "${relationship.label}: 질문 ID가 중복됩니다." }
                check(questions.map { it.prompt.trim() }.distinct().size == questions.size) { "${relationship.label}: 질문 문구가 중복됩니다." }
                (0..3).forEach { axis ->
                    check(questions.count { it.axis == axis } == 24) {
                        "${relationship.label}: 성향 축별 질문은 24개여야 합니다."
                    }
                }
            }
        }
    }

    val allQuestions: List<GuessQuestion> by lazy {
        questionsByRelationship.values.flatten().distinctBy { it.id }
    }

    fun questionsFor(context: GuessRelationship): List<GuessQuestion> =
        questionsByRelationship.getValue(context)

    fun questionsForLevel(level: Int): Int = when (level) {
        0 -> 16
        1 -> 32
        2 -> 48
        else -> throw IllegalArgumentException("상대방 NBTI 단계는 0, 1, 2만 선택할 수 있습니다.")
    }

    fun historyScope(context: GuessRelationship): String =
        sourceContext.getValue(context).name

    fun selectQuestions(
        context: GuessRelationship,
        level: Int,
        seenIds: Set<String>,
        random: kotlin.random.Random = kotlin.random.Random.Default
    ): List<GuessQuestion> {
        val perAxis = questionsForLevel(level) / 4
        val pool = questionsFor(context)
        val selected = (0..3).flatMap { axis ->
            val axisPool = pool.filter { it.axis == axis }
            val unseen = axisPool.filterNot { it.id in seenIds }.shuffled(random)
            val previouslySeen = axisPool.filter { it.id in seenIds }.shuffled(random)
            (unseen + previouslySeen).take(perAxis)
        }
        check(selected.size == questionsForLevel(level)) {
            "${context.label}의 질문 풀이 부족해 단계별 검사를 준비할 수 없습니다."
        }
        return selected.shuffled(random)
    }

    fun infer(answers: Map<String, Int>, relationship: GuessRelationship = GuessRelationship.CRUSH): GuessNbtiResult {
        require(answers.values.all { it == UNKNOWN_ANSWER || it in 0..3 }) { "응답 값이 올바르지 않습니다." }
        // Only accept answers from the selected relationship's own question pool.
        // The same ID from another relationship must never influence this result.
        val byId = questionsFor(relationship).associateBy { it.id }
        require(answers.keys.all { it in byId }) {
            "선택한 관계 유형과 다른 질문이 포함되어 있어 결과를 계산할 수 없습니다."
        }
        val observedAnswers = answers.filterValues { it in 0..3 }
        require(observedAnswers.size >= 8) { "잘 모르겠어요를 제외하고 최소 8개 문항에 답해야 추측 결과를 볼 수 있어요." }
        // A single observation must not determine an entire personality axis.
        // Require at least two independently answered items on every axis.
        require((0..3).all { axis -> observedAnswers.keys.count { byId.getValue(it).axis == axis } >= 2 }) {
            "네 가지 성향 축마다 관찰 가능한 답변이 두 개 이상 필요해요. 근거가 부족한 항목은 억지로 추측하지 않아도 됩니다."
        }
        val axisResults = axes.mapIndexed { index, axis ->
            val values = observedAnswers.filterKeys { byId.getValue(it).axis == index }.values
            val average = values.average()
            val right = (average / 3.0 * 100).toInt().coerceIn(0, 100)
            GuessAxisResult(
                label = axis.first,
                leftPole = axis.second,
                rightPole = axis.third,
                rightPercent = right,
                interpretation = when {
                    right >= 60 -> "${axis.third} 쪽 응답이 상대적으로 많았어요."
                    right <= 40 -> "${axis.second} 쪽 응답이 상대적으로 많았어요."
                    else -> "두 방향이 섞여 있어 한쪽으로 단정하기 어려워요."
                },
                observedCount = values.size
            )
        }
        // Do not force a binary letter when observed behavior is balanced.
        // '?' means the observer has not provided enough directional evidence for that axis.
        val type = axisResults.mapIndexed { index, result ->
            when {
                result.rightPercent >= 60 -> axes[index].third
                result.rightPercent <= 40 -> axes[index].second
                else -> "?"
            }
        }.joinToString("")
        val ambiguous = axisResults.count { it.rightPercent in 41..59 }
        val answeredAxes = axisResults.count { result -> observedAnswers.keys.any { byId.getValue(it).let { q -> axes[q.axis].first == result.label } } }
        val unknownCount = answers.size - observedAnswers.size
        val confidence = when {
            observedAnswers.size >= 12 && ambiguous <= 1 && answeredAxes == 4 && unknownCount <= 2 ->
                "관찰 응답이 비교적 충분하지만 실제 유형을 확인한 결과는 아니에요."
            observedAnswers.size >= 10 && answeredAxes == 4 ->
                "중간 정도의 관찰 범위 · 일부 축은 더 알아볼 필요가 있어요."
            else -> "초기 추측 · 관찰 정보가 제한적이므로 결과가 쉽게 달라질 수 있어요."
        }
        var alternatives = listOf(type)
        axisResults.forEachIndexed { index, result ->
            if (result.rightPercent in 41..59) {
                alternatives = alternatives.flatMap { candidate ->
                    listOf(axes[index].second, axes[index].third).map { pole ->
                        candidate.replaceRange(index, index + 1, pole)
                    }
                }.distinct()
            }
        }
        alternatives = alternatives.filter { it != type }.distinct().take(3)
        val contextSummary = when (relationship) {
            GuessRelationship.CRUSH -> "호감 있는 사람과의 관계에서는 연락 빈도나 표현 방식 하나만으로 마음을 단정하지 말고, 서로 편안한 속도를 직접 확인해 보세요."
            GuessRelationship.ROMANTIC -> "연인 관계에서는 애정 표현과 갈등을 푸는 방식이 상황에 따라 달라질 수 있어요. 서로 원하는 방식을 대화로 확인해 보세요."
            GuessRelationship.FRIEND -> "친구 관계에서는 함께하는 시간뿐 아니라 각자의 생활 리듬과 연락 방식도 존중하는 것이 중요해요."
            GuessRelationship.WORKPLACE -> "직장 관계에서는 성향 추측보다 업무 역할, 합의된 기준, 명확한 의사소통을 우선해 해석해 주세요."
            GuessRelationship.FAMILY -> "가족 관계에서는 오래된 역할이나 기대가 현재의 모습과 다를 수 있어요. 추측보다 당사자의 현재 필요를 물어보는 것이 좋아요."
        }
        val summary = (if (ambiguous >= 2) {
            "관찰한 모습에서 여러 성향이 함께 보여요. 지금은 하나의 유형보다 상황에 따라 달라지는 모습을 살펴보는 편이 더 정확해요."
        } else {
            "현재 관찰에서는 ${type}에 가까운 단서가 상대적으로 많았어요. 다만 이 코드는 확정 결과가 아니라 대화를 위한 임시 가설이에요."
        }) + " " + contextSummary
        val prompts = when (relationship) {
            GuessRelationship.CRUSH, GuessRelationship.ROMANTIC -> listOf(
                "서로 애정을 표현받는다고 느끼는 방식은 어떤 거야?",
                "연락이나 함께 보내는 시간은 어느 정도가 서로 편안해?",
                "서운한 일이 생기면 바로 이야기하는 편이 좋아, 시간을 두는 편이 좋아?"
            )
            GuessRelationship.FRIEND -> listOf(
                "친구 사이에서 연락과 만남은 어느 정도가 편안해?",
                "힘든 일이 있을 때 조언과 공감 중 무엇이 더 도움이 돼?",
                "서로 바쁜 시기에는 우정을 어떻게 이어가면 좋을까?"
            )
            GuessRelationship.WORKPLACE -> listOf(
                "업무 요청을 받을 때 원하는 정보와 마감 기준은 무엇이야?",
                "의견이 다를 때 어떤 방식으로 논의하면 가장 효율적일까?",
                "집중을 위해 서로 존중해야 할 업무 시간이나 방식이 있을까?"
            )
            GuessRelationship.FAMILY -> listOf(
                "가족에게 도움을 받을 때 어떤 방식이 가장 편안해?",
                "개인 시간과 가족이 함께하는 시간의 균형은 어떻게 생각해?",
                "가족 안에서 서로 지켜주었으면 하는 경계나 약속이 있을까?"
            )
        }
        return GuessNbtiResult(
            relationship = relationship,
            likelyType = type,
            alternatives = alternatives,
            axes = axisResults,
            answeredCount = observedAnswers.size,
            coverage = confidence,
            summary = summary,
            conversationPrompts = prompts
        )
    }
}

@Composable
fun GuessOtherNbtiScreen(connection: SupabaseConnection, modifier: Modifier = Modifier, onBack: () -> Unit) {
    val context = LocalContext.current
    var relationship by rememberSaveable { mutableStateOf(GuessRelationship.CRUSH.name) }
    val selectedContext = GuessRelationship.valueOf(relationship)
    var questions by remember { mutableStateOf(emptyList<GuessQuestion>()) }
    var selectedLevel by rememberSaveable { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<String, Int>() }
    var current by rememberSaveable { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<GuessNbtiResult?>(null) }
    var started by rememberSaveable { mutableStateOf(false) }
    var sharedActualType by rememberSaveable { mutableStateOf("") }
    val prefs = remember(context) { context.getSharedPreferences("guess_other_nbti", Context.MODE_PRIVATE) }
    fun start() {
        val key = "seen_${GuessOtherNbtiEngine.historyScope(selectedContext)}"
        val seen = prefs.getStringSet(key, emptySet()).orEmpty().toSet()
        questions = GuessOtherNbtiEngine.selectQuestions(selectedContext, selectedLevel, seen)
        answers.clear()
        current = 0
        result = null
        sharedActualType = ""
        started = true
    }
    Column(
        modifier.fillMaxSize().background(Color(0xFFFFF9FB)).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack) { Text(appText("← 홈")) }
            Spacer(Modifier.weight(1f))
            Text(appText("OBSERVE · UNDERSTAND"), color = Color(0xFFB47796), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Text(appText("상대방 NBTI 추측하기"), style = MaterialTheme.typography.headlineMedium, color = Color(0xFF443849), fontWeight = FontWeight.ExtraBold)
        Text(appText("그 사람을 평가하는 검사가 아니라, 내가 관찰한 모습을 돌아보는 가벼운 탐색이에요."), color = Color(0xFF766B79), fontSize = 13.sp, lineHeight = 20.sp)
        if (!started) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(appText("어떤 관계의 사람을 떠올리나요?"), fontWeight = FontWeight.Bold, color = Color(0xFF443849))
                    GuessRelationship.values().forEach { item ->
                        Surface(
                            color = if (relationship == item.name) Color(0xFFFFE8F0) else Color(0xFFF8F5F8),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clickable { relationship = item.name }
                        ) {
                            Text(
                                (if (relationship == item.name) "●  " else "○  ") + item.label,
                                modifier = Modifier.padding(13.dp),
                                color = Color(0xFF55495A),
                                fontWeight = if (relationship == item.name) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                    Text(appText("검사 단계"), color = Color(0xFF443849), fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("LEVEL 1 · 16문항", "LEVEL 2 · 32문항", "LEVEL 3 · 48문항").forEachIndexed { index, label ->
                            FilterChip(
                                selected = selectedLevel == index,
                                onClick = { selectedLevel = index },
                                label = { Text(appText(label), fontSize = 10.sp) }
                            )
                        }
                    }
                    Text(appText("단계별 문항은 해당 관계의 관찰 질문 풀에서 새 질문을 우선 선택합니다. 이미 출제한 질문이 모두 소진되면 다시 출제될 수 있어요."),
                        color = Color(0xFF887D89), fontSize = 11.sp, lineHeight = 17.sp)
                    Button(onClick = { start() }, modifier = Modifier.fillMaxWidth()) { Text(appText("LEVEL ${selectedLevel + 1} 관찰 질문 시작하기")) }
                }
            }
            Text(appText("상대의 행동을 실제로 관찰한 경험만 답해 주세요. 모르는 항목은 반드시 ‘잘 모르겠어요’를 선택해도 괜찮아요. 모르는 답은 성향 계산에서 제외됩니다."), color = Color(0xFF887D89), fontSize = 11.sp, lineHeight = 17.sp)
        } else {
            val completed = result
            if (completed == null && questions.isNotEmpty()) {
                Text(appText("LEVEL ${selectedLevel + 1} · ${questions.size}문항"), color = Color(0xFF9A7188), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { answers.size / questions.size.toFloat() }, modifier = Modifier.fillMaxWidth())
                Text(appText("질문 ${current + 1} / ${questions.size} · 관찰 답변 ${answers.values.count { it in 0..3 }}개 · 모름 ${answers.values.count { it == GuessOtherNbtiEngine.UNKNOWN_ANSWER }}개"), color = Color(0xFF9A7188), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val question = questions[current]
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(appText("Q${current + 1}"), color = Color(0xFFCE8DA9), fontWeight = FontWeight.ExtraBold)
                        Text(appText(question.prompt), color = Color(0xFF443849), fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                        Text(
                            appText("상대가 직접 말하지 않은 생각·감정·선호는 추측하지 마세요. 반복해서 직접 본 말이나 행동으로 판단하기 어렵다면 ‘잘 모르겠어요’를 선택해 주세요."),
                            color = Color(0xFF8A707F), fontSize = 11.sp, lineHeight = 16.sp
                        )
                        question.options.forEachIndexed { index, option ->
                            Surface(
                                color = if (answers[question.id] == index) Color(0xFFFFE7EF) else Color(0xFFF8F5F8),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    answers[question.id] = index
                                    if (current < questions.lastIndex) current++
                                }
                            ) {
                                Text(option, Modifier.padding(13.dp), color = Color(0xFF574B5B), fontSize = 13.sp, lineHeight = 19.sp)
                            }
                        }
                        Surface(
                            color = if (answers[question.id] == GuessOtherNbtiEngine.UNKNOWN_ANSWER) Color(0xFFEDE8F2) else Color(0xFFF8F5F8),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                answers[question.id] = GuessOtherNbtiEngine.UNKNOWN_ANSWER
                                if (current < questions.lastIndex) current++
                            }
                        ) {
                            Text(appText("잘 모르겠어요"), Modifier.padding(13.dp), color = Color(0xFF574B5B), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                val coversAllAxes = (0..3).all { axis ->
                    answers.count { (answerId, value) ->
                        value in 0..3 && GuessOtherNbtiEngine.questionsFor(selectedContext).firstOrNull { it.id == answerId }?.axis == axis
                    } >= 2
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { if (current > 0) current-- }) { Text(appText("이전")) }
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = {
                            if (answers.size == questions.size && answers.values.count { it in 0..3 } >= 8 && coversAllAxes) {
                                result = GuessOtherNbtiEngine.infer(answers.toMap(), selectedContext)
                                val key = "seen_${GuessOtherNbtiEngine.historyScope(selectedContext)}"
                                val presentedIds = questions.map { it.id }
                                val merged = prefs.getStringSet(key, emptySet()).orEmpty().toMutableSet().apply { addAll(presentedIds) }
                                prefs.edit().putStringSet(key, merged).apply()
                            }
                        },
                        enabled = answers.size == questions.size && answers.values.count { it in 0..3 } >= 8 && coversAllAxes
                    ) { Text(appText("결과 보기")) }
                }
                Text(appText("모든 문항에 답하거나 ‘잘 모르겠어요’를 선택해 주세요. 결과에는 관찰 가능한 답변이 최소 8개 필요하며, 한 가지 답만으로 성향을 단정하지 않도록 네 가지 축마다 관찰 답변이 두 개 이상 있어야 해요. ‘잘 모르겠어요’는 점수에서 제외됩니다."), color = Color(0xFF887D89), fontSize = 11.sp)
            } else if (completed != null) {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(appText("${completed.relationship.label} · 관찰 기반 추정"), color = Color(0xFF9B7188), fontWeight = FontWeight.Bold)
                        Text(completed.likelyType, fontSize = 36.sp, color = Color(0xFF443849), fontWeight = FontWeight.ExtraBold)
                        if ('?' in completed.likelyType) {
                            Text(appText("‘?’는 관찰한 모습이 양쪽으로 섞여 있어 해당 성향을 한쪽으로 추정하지 않았다는 뜻이에요."),
                                color = Color(0xFF8A6A7D), fontSize = 11.sp, lineHeight = 16.sp)
                        }
                        Text(appText(completed.summary), color = Color(0xFF625765), lineHeight = 21.sp)
                        Text(completed.coverage, color = Color(0xFF8A6A7D), fontSize = 12.sp)
                        completed.axes.forEach { axis ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(appText(axis.label + " · 관찰 ${axis.observedCount}개"), color = Color(0xFF443849), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                LinearProgressIndicator(progress = { axis.rightPercent / 100f }, modifier = Modifier.fillMaxWidth())
                                Text(appText("${axis.leftPole} ${100-axis.rightPercent}%  ·  ${axis.rightPole} ${axis.rightPercent}%  |  ${axis.interpretation}"), color = Color(0xFF766B79), fontSize = 11.sp)
                            }
                        }
                        val alternativeTypes = completed.alternatives.joinToString(" · ")
                        if (alternativeTypes.isNotEmpty()) Text(appText("함께 고려할 유형: $alternativeTypes"), color = Color(0xFF725D7B), fontSize = 12.sp)
                        Text(appText("더 알아가기 위한 대화 질문"), fontWeight = FontWeight.Bold, color = Color(0xFF443849))
                        completed.conversationPrompts.forEach { Text(appText("• $it"), color = Color(0xFF625765), fontSize = 12.sp, lineHeight = 18.sp) }
                    }
                }
                ProfessionalReportOverviewCard(ProfessionalAssessmentReportEngine.createObservedGuess(completed), connection)
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(appText("서로 동의했다면 실제 결과와 비교해 보기"), color = Color(0xFF443849), fontWeight = FontWeight.Bold)
                        Text(appText("상대가 LOVE MATCH AI 검사를 직접 완료하고, 결과 코드 공유에 동의한 경우에만 입력해 주세요."), color = Color(0xFF766B79), fontSize = 11.sp, lineHeight = 17.sp)
                        OutlinedTextField(
                            value = sharedActualType,
                            onValueChange = { sharedActualType = it.uppercase().filter { ch -> ch in "EISNTFJP" }.take(4) },
                            label = { Text(appText("상대가 직접 공유한 NBTI 코드")) },
                            placeholder = { Text(appText("예: INFP")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val validShared = sharedActualType.matches(Regex("[EI][SN][TF][JP]"))
                        if (validShared) {
                            val labels = listOf("에너지", "정보", "판단", "생활 리듬")
                            val comparableAxes = (0..3).filter { completed.likelyType[it] != '?' }
                            val matches = comparableAxes.count { completed.likelyType[it] == sharedActualType[it] }
                            Text(appText("비교 가능한 ${comparableAxes.size}개 축 중 ${matches}개가 일치해요."), color = Color(0xFF725D7B), fontWeight = FontWeight.Bold)
                            labels.forEachIndexed { index, label ->
                                val guessLetter = completed.likelyType[index]
                                val comparisonLabel = when {
                                    guessLetter == '?' -> "관찰 근거 혼합 · 비교 보류"
                                    guessLetter == sharedActualType[index] -> "일치"
                                    else -> "다름"
                                }
                                Text(appText("$label: 추측 $guessLetter · 공유 결과 ${sharedActualType[index]} · $comparisonLabel"), color = Color(0xFF766B79), fontSize = 12.sp)
                            }
                            Text(appText("이 비교는 입력한 코드와의 문자 일치만 계산합니다. 상대의 성격을 얼마나 정확히 이해했는지 과학적으로 검증하는 점수는 아니에요."), color = Color(0xFF8A707F), fontSize = 10.sp, lineHeight = 16.sp)
                        }
                    }
                }
                Text(appText("중요한 안내: 이 결과는 질문에 답한 사람의 관찰을 바탕으로 한 추측일 뿐, 상대방이 직접 응시한 NBTI 결과가 아닙니다. 실제 유형·성격·속마음을 확정하거나 진단하지 않으며, 상대방의 자기표현과 동의를 우선해 주세요."), color = Color(0xFF8A707F), fontSize = 11.sp, lineHeight = 17.sp)
                OutlinedButton(
                    onClick = {
                        val shareText = "🌷 LOVE MATCH AI에서 ${selectedContext.label} 관계를 떠올리며 NBTI를 추측해 봤어요.\n관찰 추측: ${completed.likelyType}\n\n이건 실제 검사 결과가 아니라 제 관찰을 바탕으로 한 가설이에요. 직접 검사해 보고 서로의 생각을 비교해 보면 좋겠어요."
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "우리 서로의 성향 알아보기")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(send, "추측 결과 초대하기"))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(appText("💌 상대에게 결과 공유하고 직접 검사 초대하기")) }
                if (selectedLevel < 2) {
                    Button(onClick = {
                        selectedLevel += 1
                        started = false
                        result = null
                        answers.clear()
                        sharedActualType = ""
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(appText("다음 단계 LEVEL ${selectedLevel + 1} 진행하기"))
                    }
                }
                OutlinedButton(onClick = { started = false; result = null; answers.clear(); sharedActualType = "" }, modifier = Modifier.fillMaxWidth()) {
                    Text(appText("다른 사람 / 다른 관계로 다시 추측하기"))
                }
            }
        }
    }
}
