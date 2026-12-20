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
import androidx.compose.material3.Divider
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
    val interpretation: String
)

data class GuessNbtiResult(
    val likelyType: String,
    val alternatives: List<String>,
    val axes: List<GuessAxisResult>,
    val answeredCount: Int,
    val unknownCount: Int,
    val coverage: String,
    val summary: String,
    val conversationPrompts: List<String>
)

data class ObservedNbtiMatch(
    val relationship: GuessRelationship,
    val result: GuessNbtiResult
)

object GuessAssessmentProgressPolicy {
    fun questionsPerAxis(level: Int): Int = when (level) {
        1 -> 3
        2 -> 4
        3 -> 5
        else -> throw IllegalArgumentException("지원하지 않는 추측 검사 레벨입니다: $level")
    }

    fun isUnlocked(level: Int, completedLevel: Int): Boolean =
        level in 1..3 && level <= completedLevel + 1

    fun nextLevel(completedLevel: Int): Int? =
        (completedLevel + 1).takeIf { it in 1..3 }
}

object GuessOtherNbtiEngine {
    private val axes = listOf(
        Triple("에너지 충전", "E", "I"),
        Triple("정보를 받아들이는 방식", "S", "N"),
        Triple("판단의 기준", "T", "F"),
        Triple("일과 생활의 리듬", "J", "P")
    )
    private val templates = listOf(
        listOf(
            "사람들과 시간을 보낸 뒤 보통 어떻게 보이나요?",
            "모임에서 자연스럽게 보이는 모습은 어떤가요?",
            "새로운 사람을 만났을 때 먼저 보이는 반응은?",
            "즐거운 일을 겪은 뒤 그 사람은 어떻게 하나요?",
            "혼자만의 시간이 생기면 어떤 모습인가요?"
        ),
        listOf(
            "새로운 일을 접했을 때 무엇부터 살피나요?",
            "설명을 들을 때 더 관심을 보이는 부분은?",
            "여행이나 외출을 준비할 때 무엇을 먼저 이야기하나요?",
            "문제를 설명할 때 어떤 방식이 익숙해 보이나요?",
            "흥미로운 주제를 이야기할 때 어디에 집중하나요?"
        ),
        listOf(
            "의견이 다를 때 무엇을 가장 중요하게 보나요?",
            "누군가 고민을 털어놓으면 먼저 어떤 반응을 하나요?",
            "결정을 내려야 할 때 어떤 기준을 자주 말하나요?",
            "실수를 지적해야 할 때 어떤 방식을 택하나요?",
            "갈등이 생겼을 때 무엇부터 해결하려 하나요?"
        ),
        listOf(
            "약속이나 일정을 정할 때 어떤 모습인가요?",
            "계획이 갑자기 바뀌면 어떻게 반응하나요?",
            "해야 할 일이 있을 때 어떤 방식으로 진행하나요?",
            "여행이나 모임에서 일정은 어떻게 다루나요?",
            "선택지가 여러 개일 때 어떻게 결정하나요?"
        )
    )
    private val contextPhrases = mapOf(
        GuessRelationship.CRUSH to listOf("함께 있을 때", "대화할 때", "데이트나 약속을 정할 때", "연락을 주고받을 때", "각자 시간을 보낼 때"),
        GuessRelationship.ROMANTIC to listOf("둘이 함께 있을 때", "일상 대화에서", "데이트를 계획할 때", "서로 연락할 때", "각자의 시간을 보낼 때"),
        GuessRelationship.FRIEND to listOf("친구들과 함께 있을 때", "일상 대화에서", "여행이나 약속을 정할 때", "모임을 준비할 때", "혼자 쉬는 시간에"),
        GuessRelationship.WORKPLACE to listOf("팀원들과 함께 있을 때", "업무 대화에서", "업무 일정을 정할 때", "협업을 진행할 때", "업무가 끝난 뒤"),
        GuessRelationship.FAMILY to listOf("가족과 함께 있을 때", "가족 대화에서", "가족 일정을 정할 때", "집안일을 나눌 때", "혼자 쉬는 시간에")
    )
    private val options = listOf(
        listOf("먼저 말을 걸고 함께하며 에너지를 얻는 편", "대화에 참여하며 분위기를 살피는 편", "익숙해지면 적극적으로 어울리는 편", "조용히 관찰하고 혼자 정리하는 편"),
        listOf("구체적인 사실과 확인된 경험을 먼저 살핌", "실제 사례와 가능성을 함께 살핌", "큰 흐름과 의미를 먼저 생각함", "새로운 가능성과 숨은 연결을 먼저 떠올림"),
        listOf("기준과 논리를 분명히 따지는 편", "사실과 사람의 입장을 함께 고려함", "상대의 감정과 관계의 영향을 중요하게 봄", "공감과 배려를 먼저 표현하는 편"),
        listOf("미리 정하고 순서대로 진행하는 편", "큰 틀을 정하고 조정하는 편", "상황을 보며 유연하게 정하는 편", "가능성을 열어두고 즉흥적으로 움직이는 편")
    )
    val allQuestions: List<GuessQuestion> = buildList {
        for (axis in 0..3) for (index in 0..4) {
            add(GuessQuestion("g${axis}_${index}", axis, templates[axis][index], options[axis]))
        }
    }

    fun selectQuestions(context: GuessRelationship, seenIds: Set<String>, level: Int = 1): List<GuessQuestion> {
        val perAxis = GuessAssessmentProgressPolicy.questionsPerAxis(level)
        val chosen = (0..3).flatMap { axis ->
            val pool = allQuestions.filter { it.axis == axis }
            val fresh = pool.filterNot { it.id in seenIds }.shuffled()
            (fresh + pool.filter { it.id in seenIds }.shuffled()).take(perAxis)
        }
        return chosen.map { question ->
            val phrase = contextPhrases.getValue(context)[question.id.substringAfter('_').toInt()]
            question.copy(prompt = "$phrase, ${question.prompt}")
        }.shuffled()
    }

    fun infer(answers: Map<String, Int>, unknownCount: Int = 0): GuessNbtiResult {
        require(unknownCount >= 0)
        require(answers.size >= 8) { "최소 8개 문항에 답해야 추측 결과를 볼 수 있어요." }
        require(answers.values.all { it in 0..3 }) { "응답 값이 올바르지 않습니다." }
        val byId = allQuestions.associateBy { it.id }
        require(answers.keys.all { it in byId }) { "질문 데이터가 올바르지 않습니다." }
        require((0..3).all { axis -> answers.keys.any { byId.getValue(it).axis == axis } }) {
            "네 가지 성향 축에 적어도 한 문항씩 답해 주세요."
        }
        val axisResults = axes.mapIndexed { index, axis ->
            val values = answers.filterKeys { byId.getValue(it).axis == index }.values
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
                }
            )
        }
        val type = axisResults.mapIndexed { index, result ->
            when {
                result.rightPercent >= 60 -> axes[index].third
                result.rightPercent <= 40 -> axes[index].second
                else -> if (result.rightPercent >= 50) axes[index].third else axes[index].second
            }
        }.joinToString("")
        val ambiguous = axisResults.count { it.rightPercent in 41..59 }
        val answeredAxes = axisResults.count { result -> answers.keys.any { byId.getValue(it).let { q -> axes[q.axis].first == result.label } } }
        val axisAnswerCounts = (0..3).map { axis ->
            answers.keys.count { byId.getValue(it).axis == axis }
        }
        val minAxisAnswers = axisAnswerCounts.minOrNull() ?: 0
        val unknownRatio = unknownCount.toFloat() / (answers.size + unknownCount).coerceAtLeast(1)
        val confidence = when {
            minAxisAnswers == 1 || unknownRatio >= 0.40f ->
                "관찰 근거가 제한적이에요 · 모르는 항목이 많거나 일부 축의 답변이 적어 결과가 쉽게 달라질 수 있어요."
            minAxisAnswers >= 3 && ambiguous <= 1 && unknownRatio < 0.20f ->
                "네 가지 축을 고르게 관찰했어요 · 그래도 실제 유형을 확인한 결과는 아니에요."
            else ->
                "중간 정도의 관찰 범위 · 답변이 적은 축이나 모르는 항목은 추가 대화로 확인해 주세요."
        }
        val alternatives = listOf(type) + axisResults.mapIndexed { index, result ->
            if (result.rightPercent in 41..59) {
                val chars = type.toCharArray()
                chars[index] = if (chars[index] == axes[index].second.first()) axes[index].third.first() else axes[index].second.first()
                String(chars)
            } else type
        }.filter { it != type }.distinct().take(2)
        val summary = if (ambiguous >= 2) {
            "관찰한 모습에서 여러 성향이 함께 보여요. 지금은 하나의 유형보다 상황에 따라 달라지는 모습을 살펴보는 편이 더 정확해요."
        } else {
            "현재 관찰에서는 ${type}에 가까운 단서가 상대적으로 많았어요. 다만 이 코드는 확정 결과가 아니라 대화를 위한 임시 가설이에요."
        }
        return GuessNbtiResult(
            likelyType = type,
            alternatives = alternatives,
            axes = axisResults,
            answeredCount = answers.size,
            unknownCount = unknownCount,
            coverage = confidence,
            summary = summary,
            conversationPrompts = listOf(
                "혼자 쉬는 시간과 사람들과 보내는 시간 중 요즘 더 필요한 건 어느 쪽이야?",
                "무언가를 결정할 때 가장 중요하게 생각하는 기준은 뭐야?",
                "계획이 바뀌면 어떤 점이 가장 불편하거나 오히려 즐거워?"
            )
        )
    }
}

@Composable
fun GuessOtherNbtiScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onViewCompatibility: (ObservedNbtiMatch) -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("guess_other_nbti", Context.MODE_PRIVATE) }
    var relationship by rememberSaveable { mutableStateOf(GuessRelationship.CRUSH.name) }
    val selectedContext = GuessRelationship.valueOf(relationship)
    var selectedLevel by rememberSaveable { mutableIntStateOf(1) }
    var completedLevel by rememberSaveable { mutableIntStateOf(prefs.getInt("completed_level_${relationship}", 0)) }
    var questions by remember { mutableStateOf(emptyList<GuessQuestion>()) }
    val answers = remember { mutableStateMapOf<String, Int>() }
    val unknownAnswers = remember { mutableStateMapOf<String, Boolean>() }
    var current by rememberSaveable { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<GuessNbtiResult?>(null) }
    var started by rememberSaveable { mutableStateOf(false) }
    var sharedActualType by rememberSaveable { mutableStateOf("") }
    fun start(level: Int = selectedLevel) {
        if (!GuessAssessmentProgressPolicy.isUnlocked(level, completedLevel)) return
        val key = "seen_${selectedContext.name}"
        val seen = prefs.getStringSet(key, emptySet()).orEmpty().toSet()
        questions = GuessOtherNbtiEngine.selectQuestions(selectedContext, seen, level)
        answers.clear()
        unknownAnswers.clear()
        current = 0
        result = null
        sharedActualType = ""
        started = true
    }
    Column(
        modifier.fillMaxSize().background(LoveUi.Canvas).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack) { Text(appText("← 홈")) }
            Spacer(Modifier.weight(1f))
            Text(appText("OBSERVE · UNDERSTAND"), color = LoveUi.RoseAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        LoveScreenHeading(
            eyebrow = appText("관계 탐색"),
            title = appText("상대방 NBTI 추측하기"),
            description = appText("그 사람을 평가하는 검사가 아니라, 내가 관찰한 모습을 돌아보는 가벼운 탐색이에요.")
        )
        if (!started) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = MaterialTheme.shapes.large) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(appText("어떤 관계의 사람을 떠올리나요?"), fontWeight = FontWeight.Bold, color = LoveUi.Ink)
                    GuessRelationship.values().forEach { item ->
                        Surface(
                            color = if (relationship == item.name) LoveUi.RoseSoft else LoveUi.SurfaceSoft,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth().clickable {
                                relationship = item.name
                                completedLevel = prefs.getInt("completed_level_${item.name}", 0)
                                selectedLevel = 1
                            }
                        ) {
                            Text(
                                (if (relationship == item.name) "●  " else "○  ") + item.label,
                                modifier = Modifier.padding(13.dp),
                                color = LoveUi.Ink,
                                fontWeight = if (relationship == item.name) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                    Text(appText("검사 단계 선택"), color = LoveUi.Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..3).forEach { level ->
                            FilterChip(
                                selected = selectedLevel == level,
                                enabled = GuessAssessmentProgressPolicy.isUnlocked(level, completedLevel),
                                onClick = { selectedLevel = level },
                                label = { Text(appText("LEVEL $level"), fontSize = 11.sp) }
                            )
                        }
                    }
                    Text(
                        appText("LEVEL 1은 기본 관찰(12문항), LEVEL 2는 관계 패턴(16문항), LEVEL 3은 심층 관찰(20문항)입니다. 이전 단계를 완료해야 다음 단계가 열립니다."),
                        color = LoveUi.Muted, fontSize = 11.sp, lineHeight = 17.sp
                    )
                    Button(onClick = { start(selectedLevel) }, modifier = Modifier.fillMaxWidth()) { Text(appText("LEVEL $selectedLevel 관찰 시작하기")) }
                }
            }
            Text(appText("질문은 실제로 관찰한 행동을 기준으로 답해 주세요. 모르는 항목은 ‘잘 모르겠어요’를 선택해도 괜찮아요."), color = LoveUi.Muted, fontSize = 11.sp, lineHeight = 17.sp)
        } else {
            val completed = result
            if (completed == null && questions.isNotEmpty()) {
                LinearProgressIndicator(progress = { (answers.size + unknownAnswers.size) / questions.size.toFloat() }, modifier = Modifier.fillMaxWidth())
                Text(appText("질문 ${current + 1} / ${questions.size} · 완료 ${answers.size + unknownAnswers.size}개 · 유효 답변 ${answers.size}개"), color = LoveUi.Rose, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val question = questions[current]
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = MaterialTheme.shapes.large) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(appText("Q${current + 1}"), color = LoveUi.RoseAccent, fontWeight = FontWeight.ExtraBold)
                        Text(appText(question.prompt), color = LoveUi.Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                        question.options.forEachIndexed { index, option ->
                            Surface(
                                color = if (answers[question.id] == index) LoveUi.RoseSoft else LoveUi.SurfaceSoft,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    answers[question.id] = index
                                    unknownAnswers.remove(question.id)
                                    if (current < questions.lastIndex) current++
                                }
                            ) {
                                Text(option, Modifier.padding(13.dp), color = LoveUi.Ink, fontSize = 13.sp, lineHeight = 19.sp)
                            }
                        }
                        Surface(
                            color = if (unknownAnswers[question.id] == true) LoveUi.Lavender else LoveUi.SurfaceSoft,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth().clickable {
                                answers.remove(question.id)
                                unknownAnswers[question.id] = true
                                if (current < questions.lastIndex) current++
                            }
                        ) {
                            Text(
                                appText("잘 모르겠어요 · 추측하지 않을게요"),
                                Modifier.padding(13.dp),
                                color = LoveUi.LavenderInk,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
                val coversAllAxes = (0..3).all { axis ->
                    answers.keys.any { answerId -> GuessOtherNbtiEngine.allQuestions.firstOrNull { it.id == answerId }?.axis == axis }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { if (current > 0) current-- }) { Text(appText("이전")) }
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = {
                            if (answers.size >= 8) {
                                result = GuessOtherNbtiEngine.infer(answers.toMap(), unknownAnswers.size)
                                completedLevel = maxOf(completedLevel, selectedLevel)
                                prefs.edit().putInt("completed_level_${selectedContext.name}", completedLevel).apply()
                                val key = "seen_${selectedContext.name}"
                                val merged = prefs.getStringSet(key, emptySet()).orEmpty().toMutableSet().apply { addAll(questions.map { it.id }) }
                                prefs.edit().putStringSet(key, merged).apply()
                            }
                        },
                        enabled = answers.size >= 8 && coversAllAxes
                    ) { Text(appText("결과 보기")) }
                }
                Text(appText("잘 모르겠어요는 점수에서 제외됩니다. 최소 8개 답변과 네 가지 축별 1개 이상의 응답이 필요해요."), color = LoveUi.Muted, fontSize = 11.sp)
            } else if (completed != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                    shape = MaterialTheme.shapes.large,
                    border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                ) {
                    Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = LoveUi.RoseSoft, shape = RoundedCornerShape(50)) {
                                Text(appText("관찰 기반 · 임시 가설"), Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    color = LoveUi.RoseDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.weight(1f))
                            Text(appText(selectedContext.label), color = LoveUi.Muted, fontSize = 11.sp)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(appText("가장 가까운 관찰 추측"), color = LoveUi.RoseAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(completed.likelyType, fontSize = 38.sp, color = LoveUi.Ink, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                            Text(appText(completed.summary), color = LoveUi.Ink, lineHeight = 22.sp, fontSize = 13.sp)
                        }
                        Divider(color = LoveUi.Outline)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = LoveUi.SurfaceSoft, shape = MaterialTheme.shapes.small) {
                                Column(Modifier.weight(1f).padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(appText("유효 답변"), color = LoveUi.Muted, fontSize = 10.sp)
                                    Text("${completed.answeredCount}", color = LoveUi.Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Surface(color = LoveUi.Lavender, shape = MaterialTheme.shapes.small) {
                                Column(Modifier.weight(1f).padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(appText("모르는 항목"), color = LoveUi.LavenderInk, fontSize = 10.sp)
                                    Text("${completed.unknownCount}", color = LoveUi.LavenderInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        Text(appText(completed.coverage), color = LoveUi.Muted, fontSize = 11.sp, lineHeight = 17.sp)
                        Text(appText("네 가지 관찰 축"), color = LoveUi.Ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        completed.axes.forEachIndexed { index, axis ->
                            Surface(color = if (index % 2 == 0) LoveUi.SurfaceSoft else LoveUi.RoseSoft, shape = MaterialTheme.shapes.small) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text(appText(axis.label), color = LoveUi.Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(appText(axis.leftPole), color = LoveUi.Muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                        Text("${axis.rightPercent}%", color = LoveUi.RoseDark, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(appText(axis.rightPole), color = LoveUi.Muted, fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                                    }
                                    LinearProgressIndicator(progress = { axis.rightPercent / 100f }, modifier = Modifier.fillMaxWidth(),
                                        color = LoveUi.RoseAccent, trackColor = LoveUi.Outline)
                                    Text(appText(axis.interpretation), color = LoveUi.MutedStrong, fontSize = 11.sp, lineHeight = 17.sp)
                                }
                            }
                        }
                        val alternativeTypes = completed.alternatives.joinToString(" · ")
                        if (alternativeTypes.isNotEmpty()) {
                            Text(appText("함께 살펴볼 수 있는 유형  ·  $alternativeTypes"), color = LoveUi.LavenderInk, fontSize = 11.sp)
                        }
                        Surface(color = LoveUi.Lavender, shape = MaterialTheme.shapes.small) {
                            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(appText("더 알아가기 위한 대화 질문"), fontWeight = FontWeight.ExtraBold, color = LoveUi.LavenderInk, fontSize = 13.sp)
                                completed.conversationPrompts.forEachIndexed { index, prompt ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                        Text("${index + 1}.", color = LoveUi.LavenderAccent, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                        Text(appText(prompt), modifier = Modifier.weight(1f), color = LoveUi.Ink, fontSize = 12.sp, lineHeight = 19.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = LoveUi.Surface),
                    shape = MaterialTheme.shapes.large,
                    border = androidx.compose.foundation.BorderStroke(1.dp, LoveUi.Outline)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✦", color = LoveUi.LavenderAccent, fontSize = 17.sp)
                            Text(appText("서로 동의했다면 실제 결과와 비교"), color = LoveUi.Ink, fontWeight = FontWeight.ExtraBold)
                        }
                        Text(appText("상대가 LOVE MATCH AI 검사를 직접 완료하고, 결과 코드 공유에 동의한 경우에만 입력해 주세요."), color = LoveUi.Muted, fontSize = 11.sp, lineHeight = 17.sp)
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
                            val matches = (0..3).count { completed.likelyType[it] == sharedActualType[it] }
                            Text(appText("관찰 추측과 공유받은 코드가 $matches / 4개 축에서 일치해요."), color = LoveUi.LavenderInk, fontWeight = FontWeight.Bold)
                            labels.forEachIndexed { index, label ->
                                val comparisonLabel = if (completed.likelyType[index] == sharedActualType[index]) "일치" else "다름"
                                Text(appText("$label: 추측 ${completed.likelyType[index]} · 공유 결과 ${sharedActualType[index]} · $comparisonLabel"), color = LoveUi.Muted, fontSize = 12.sp)
                            }
                            Text(appText("이 비교는 입력한 코드와의 문자 일치만 계산합니다. 상대의 성격을 얼마나 정확히 이해했는지 과학적으로 검증하는 점수는 아니에요."), color = LoveUi.Muted, fontSize = 10.sp, lineHeight = 16.sp)
                        }
                    }
                }
                Text(appText("중요한 안내: 이 결과는 질문에 답한 사람의 관찰을 바탕으로 한 추측일 뿐, 상대방이 직접 응시한 NBTI 결과가 아닙니다. 실제 유형·성격·속마음을 확정하거나 진단하지 않으며, 상대방의 자기표현과 동의를 우선해 주세요."), color = LoveUi.Muted, fontSize = 11.sp, lineHeight = 17.sp)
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
                Button(onClick = { onViewCompatibility(ObservedNbtiMatch(selectedContext, completed)) }, modifier = Modifier.fillMaxWidth()) { Text(appText("내 성향과 관계별 궁합 리포트 보기")) }
                GuessAssessmentProgressPolicy.nextLevel(completedLevel)?.takeIf { it > selectedLevel }?.let { nextLevel ->
                    Button(onClick = {
                        selectedLevel = nextLevel
                        start(nextLevel)
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(appText("LEVEL $nextLevel 이어서 진행하기"))
                    }
                }
                OutlinedButton(onClick = { started = false; result = null; answers.clear(); unknownAnswers.clear(); sharedActualType = "" }, modifier = Modifier.fillMaxWidth()) { Text(appText("다른 사람 / 다른 관계로 다시 추측하기")) }
            }
        }
    }
}
