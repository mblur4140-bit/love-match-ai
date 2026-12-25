package com.lovematchai

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.rememberScrollState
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
    val coverage: String,
    val summary: String,
    val conversationPrompts: List<String>
)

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

    fun selectQuestions(context: GuessRelationship, seenIds: Set<String>): List<GuessQuestion> {
        val chosen = (0..3).flatMap { axis ->
            val pool = allQuestions.filter { it.axis == axis }
            val fresh = pool.filterNot { it.id in seenIds }.shuffled()
            (fresh + pool.filter { it.id in seenIds }.shuffled()).take(3)
        }
        return chosen.map { question ->
            val phrase = contextPhrases.getValue(context)[question.id.substringAfter('_').toInt()]
            question.copy(prompt = "$phrase, ${question.prompt}")
        }.shuffled()
    }

    fun infer(answers: Map<String, Int>): GuessNbtiResult {
        require(answers.values.all { it in 0..4 }) { "응답 값이 올바르지 않습니다." }
        val byId = allQuestions.associateBy { it.id }
        require(answers.keys.all { it in byId }) { "질문 데이터가 올바르지 않습니다." }
        val knownAnswers = answers.filterValues { it in 0..3 }
        require(knownAnswers.size >= 8) { "잘 모르겠어요를 제외하고 최소 8개 문항에 답해 주세요." }
        require((0..3).all { axis -> knownAnswers.keys.any { byId.getValue(it).axis == axis } }) {
            "네 가지 성향 축에 적어도 한 문항씩 답해 주세요."
        }
        val unknownCount = answers.size - knownAnswers.size
        val axisResults = axes.mapIndexed { index, axis ->
            val values = knownAnswers.filterKeys { byId.getValue(it).axis == index }.values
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
        val confidence = when {
            knownAnswers.size >= 12 && ambiguous <= 1 && answeredAxes == 4 && unknownCount == 0 -> "관찰 응답이 비교적 충분하지만 실제 유형을 확인한 결과는 아니에요."
            knownAnswers.size >= 10 -> "중간 정도의 관찰 범위 · 일부 축은 더 알아볼 필요가 있어요."
            unknownCount > 0 -> "모르는 항목은 계산에서 제외했어요. 관찰 정보가 제한적이므로 결과를 가볍게 참고해 주세요."
            else -> "초기 추측 · 결과가 쉽게 달라질 수 있어요."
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
            answeredCount = knownAnswers.size,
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
fun GuessOtherNbtiScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val context = LocalContext.current
    var relationship by rememberSaveable { mutableStateOf(GuessRelationship.CRUSH.name) }
    val selectedContext = GuessRelationship.valueOf(relationship)
    var questions by remember { mutableStateOf(emptyList<GuessQuestion>()) }
    val answers = remember { mutableStateMapOf<String, Int>() }
    var current by rememberSaveable { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<GuessNbtiResult?>(null) }
    var started by rememberSaveable { mutableStateOf(false) }
    var sharedActualType by rememberSaveable { mutableStateOf("") }
    val prefs = remember(context) { context.getSharedPreferences("guess_other_nbti", Context.MODE_PRIVATE) }
    fun start() {
        val key = "seen_${selectedContext.name}"
        val seen = prefs.getStringSet(key, emptySet()).orEmpty().toSet()
        questions = GuessOtherNbtiEngine.selectQuestions(selectedContext, seen)
        answers.clear()
        current = 0
        result = null
        sharedActualType = ""
        started = true
    }
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (Theme2Design.active) {
            if (!started) Theme2ServiceHeader("상대방 NBTI 추측하기","실제 관찰한 모습을 바탕으로 상대의 성향을 살펴보세요.","search")
            else if (result != null) Theme2ServiceHeader("관찰 결과","상대가 직접 응시한 검사 결과는 아니에요.","heart")
            else Text("상대 성향 관찰 질문",color=Theme2Design.violetDeep,fontSize=19.sp,fontWeight=FontWeight.ExtraBold)
            Theme2OutlineButton("‹ 돌아가기",onBack,Modifier.fillMaxWidth())
        } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF51436D), contentColor = Color(0xFFFFD6A5)),
                shape = RoundedCornerShape(14.dp)
            ) { Text(appText("← 월드맵")) }
            Spacer(Modifier.weight(1f))
            Surface(color = Color(0xFF51436D), shape = RoundedCornerShape(50.dp)) {
                Text(appText("✦  OBSERVE QUEST"), Modifier.padding(horizontal = 11.dp, vertical = 7.dp), color = Color(0xFFFFD6A5), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Theme2Art(R.drawable.theme2_inner, Modifier.fillMaxWidth().height(132.dp))
        LoveScreenHeading(
            "OBSERVE · UNDERSTAND",
            "상대방 NBTI 추측하기",
            "그 사람을 평가하는 검사가 아니라, 내가 관찰한 모습을 차분히 돌아보는 탐색이에요."
        )
        }
        if (!started) {
            Card(colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Color.White else Color(0xFFFFF4DD)), shape = RoundedCornerShape(22.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879))) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(appText("어떤 관계의 사람을 떠올리나요?"), fontWeight = FontWeight.Bold, color = Color(0xFF443849))
                    GuessRelationship.values().forEach { item ->
                        Surface(
                            color = if (Theme2Design.active) {
                                if (relationship == item.name) Theme2Design.palette.primarySoft else Color.White
                            } else if (relationship == item.name) Color(0xFFFFE8F0) else Color(0xFFF8F5F8),
                            shape = RoundedCornerShape(if (Theme2Design.active) 16.dp else 14.dp),
                            border = if (Theme2Design.active) androidx.compose.foundation.BorderStroke(
                                1.dp,if (relationship == item.name) Theme2Design.palette.primary else Theme2Design.cardOutline) else null,
                            modifier = Modifier.fillMaxWidth().clickable { relationship = item.name }
                        ) {
                            if (Theme2Design.active) Row(Modifier.fillMaxWidth().padding(horizontal=11.dp,vertical=8.dp),
                                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                                val art=when(item) {
                                    GuessRelationship.CRUSH,GuessRelationship.ROMANTIC -> "heart"
                                    GuessRelationship.FRIEND -> "friends"
                                    GuessRelationship.WORKPLACE -> "work"
                                    GuessRelationship.FAMILY -> "home"
                                }
                                Theme2ShowcaseArt(art,Modifier.size(30.dp),rose=item==GuessRelationship.CRUSH)
                                Text(item.label,color=Theme2Design.textPrimary,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
                                RadioButton(selected=relationship==item.name,onClick=null)
                            } else Text(
                                (if (relationship == item.name) "●  " else "○  ") + item.label,
                                modifier = Modifier.padding(13.dp),
                                color = Color(0xFF55495A),
                                fontWeight = if (relationship == item.name) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                    if (Theme2Design.active) Theme2GoldButton("관찰 질문 시작하기",{ start() },Modifier.fillMaxWidth())
                    else Button(onClick = { start() }, modifier = Modifier.fillMaxWidth()) { Text(appText("관찰 질문 시작하기")) }
                }
            }
            Text(appText("질문은 실제로 관찰한 행동을 기준으로 답해 주세요. 확실히 모르는 항목은 억지로 추측하지 말고 ‘잘 모르겠어요’를 선택해 주세요."), color = Color(0xFF887D89), fontSize = 13.sp, lineHeight = 20.sp)
        } else {
            val completed = result
            if (completed == null && questions.isNotEmpty()) {
                if (Theme2Design.active) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCFF)), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE8DCEF))) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("질문 진행도", color = Theme2Design.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                Text("${current + 1} / ${questions.size}", color = Color(0xFF725B83), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(progress = { answers.size / questions.size.toFloat() }, modifier = Modifier.fillMaxWidth().height(6.dp), color = Color(0xFF9A7DBB), trackColor = Color(0xFFF0E8F4))
                            Text("응답 ${answers.size}개 · 관찰한 만큼 천천히 답해 주세요", color = Color(0xFF887B90), fontSize = 10.sp)
                        }
                    }
                } else {
                    LinearProgressIndicator(progress = { answers.size / questions.size.toFloat() }, modifier = Modifier.fillMaxWidth())
                    Text(appText("질문 ${current + 1} / ${questions.size} · 답변 ${answers.size}개"), color = Color(0xFF9A7188), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                val question = questions[current]
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!Theme2Design.active) Text(appText("Q${current + 1}"), color = Color(0xFFCE8DA9), fontWeight = FontWeight.ExtraBold)
                        Text(appText(question.prompt), color = Color(0xFF443849), fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                        question.options.forEachIndexed { index, option ->
                            val selectedOption = answers[question.id] == index
                            Surface(
                                color = if (selectedOption) Color(0xFFF0E5FC) else Color(0xFFFFF8FB),
                                shape = RoundedCornerShape(17.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    answers[question.id] = index
                                    if (current < questions.lastIndex) current++
                                },
                                border = androidx.compose.foundation.BorderStroke(
                                    if (selectedOption) 2.dp else 1.dp,
                                    if (selectedOption) Color(0xFF9B6AC2) else Color(0xFFF0E1EA)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (Theme2Design.active) RadioButton(selected=selectedOption,onClick=null)
                                    else Text(if (selectedOption) "●" else "○", color = Color(0xFF9866B8), fontSize = 16.sp)
                                    Text(option, Modifier.weight(1f), color = Color(0xFF403447), fontSize = 15.sp, lineHeight = 22.sp, fontWeight = if (selectedOption) FontWeight.Bold else FontWeight.Medium)
                                    if (selectedOption && !Theme2Design.active) Text("선택됨", color = Color(0xFF80539D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        val unknownSelected = answers[question.id] == 4
                        Surface(
                            color = if (unknownSelected) Color(0xFFF0EDF3) else Color(0xFFF8F6F9),
                            shape = RoundedCornerShape(17.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                answers[question.id] = 4
                                if (current < questions.lastIndex) current++
                            },
                            border = androidx.compose.foundation.BorderStroke(
                                if (unknownSelected) 2.dp else 1.dp,
                                if (unknownSelected) Color(0xFF8C7B96) else Color(0xFFE8E1EA)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (Theme2Design.active) RadioButton(selected=unknownSelected,onClick=null)
                                else Text(if (unknownSelected) "●" else "○", color = Color(0xFF88768F), fontSize = 16.sp)
                                Text("잘 모르겠어요", Modifier.weight(1f), color = Color(0xFF554A5C), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("점수 계산에서 제외", color = Color(0xFF85788A), fontSize = 10.sp)
                            }
                        }
                    }
                }
                val knownAnswers = answers.filterValues { it in 0..3 }
                val coversAllAxes = (0..3).all { axis ->
                    knownAnswers.keys.any { answerId -> GuessOtherNbtiEngine.allQuestions.firstOrNull { it.id == answerId }?.axis == axis }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { if (current > 0) current-- }) { Text(appText("이전")) }
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = {
                            if (knownAnswers.size >= 8) {
                                result = GuessOtherNbtiEngine.infer(answers.toMap())
                                val key = "seen_${selectedContext.name}"
                                val merged = prefs.getStringSet(key, emptySet()).orEmpty().toMutableSet().apply { addAll(questions.map { it.id }) }
                                prefs.edit().putStringSet(key, merged).apply()
                            }
                        },
                        enabled = knownAnswers.size >= 8 && coversAllAxes
                    ) { Text(appText("결과 보기")) }
                }
                Text(appText("‘잘 모르겠어요’와 미응답은 점수에서 제외돼요. 결과를 보려면 이를 제외한 8개 이상과 네 가지 축별 응답이 필요해요."), color = Color(0xFF756A7A), fontSize = 12.sp, lineHeight = 18.sp)
            } else if (completed != null) {
                Card(colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Color.White else Color(0xFFFFF4DD)), shape = RoundedCornerShape(24.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Color(0xFFDCCAE8) else Color(0xFFD9B879))) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(appText("가장 가까운 관찰 추측"), color = if (Theme2Design.active) Color(0xFF8F70A8) else Color(0xFF9B7188), fontWeight = FontWeight.Bold)
                        Text(completed.likelyType, fontSize = 36.sp, color = if(Theme2Design.active) Theme2Design.violetDeep else Color(0xFF443849), fontWeight = FontWeight.ExtraBold)
                        Text(appText(completed.summary), color = Color(0xFF625765), lineHeight = 21.sp)
                        Text(completed.coverage, color = Color(0xFF8A6A7D), fontSize = 12.sp)
                        completed.axes.forEach { axis ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(appText(axis.label), color = Color(0xFF443849), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                LinearProgressIndicator(progress = { axis.rightPercent / 100f }, modifier = Modifier.fillMaxWidth(),
                                    color=if(Theme2Design.active) Theme2Design.palette.primary else MaterialTheme.colorScheme.primary,
                                    trackColor=if(Theme2Design.active) Theme2Design.palette.primarySoft else MaterialTheme.colorScheme.surfaceVariant)
                                Text(appText("${axis.leftPole} ${100-axis.rightPercent}%  ·  ${axis.rightPole} ${axis.rightPercent}%  |  ${axis.interpretation}"), color = Color(0xFF766B79), fontSize = 11.sp)
                            }
                        }
                        val alternativeTypes = completed.alternatives.joinToString(" · ")
                        if (alternativeTypes.isNotEmpty()) Text(appText("함께 고려할 유형: $alternativeTypes"), color = Color(0xFF725D7B), fontSize = 12.sp)
                        Text(appText("더 알아가기 위한 대화 질문"), fontWeight = FontWeight.Bold, color = Color(0xFF443849))
                        completed.conversationPrompts.forEach { Text(appText("• $it"), color = Color(0xFF625765), fontSize = 12.sp, lineHeight = 18.sp) }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = if (Theme2Design.active) Color.White else Color(0xFFFFF4DD)), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (Theme2Design.active) Theme2Design.cardOutline else Color(0xFFD9B879))) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(appText("서로 동의했다면 실제 결과와 비교해 보기"), color = Color(0xFF443849), fontWeight = FontWeight.Bold)
                        Text(appText("상대가 NBTI 종합심리검사 검사를 직접 완료하고, 결과 코드 공유에 동의한 경우에만 입력해 주세요."), color = Color(0xFF766B79), fontSize = 11.sp, lineHeight = 17.sp)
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
                            Text(appText("관찰 추측과 공유받은 코드가 $matches / 4개 축에서 일치해요."), color = Color(0xFF725D7B), fontWeight = FontWeight.Bold)
                            labels.forEachIndexed { index, label ->
                                val comparisonLabel = if (completed.likelyType[index] == sharedActualType[index]) "일치" else "다름"
                                Text(appText("$label: 추측 ${completed.likelyType[index]} · 공유 결과 ${sharedActualType[index]} · $comparisonLabel"), color = Color(0xFF766B79), fontSize = 12.sp)
                            }
                            Text(appText("이 비교는 입력한 코드와의 문자 일치만 계산합니다. 상대의 성격을 얼마나 정확히 이해했는지 과학적으로 검증하는 점수는 아니에요."), color = Color(0xFF8A707F), fontSize = 10.sp, lineHeight = 16.sp)
                        }
                    }
                }
                Text(appText("중요한 안내: 이 결과는 질문에 답한 사람의 관찰을 바탕으로 한 추측일 뿐, 상대방이 직접 응시한 NBTI 결과가 아닙니다. 실제 유형·성격·속마음을 확정하거나 진단하지 않으며, 상대방의 자기표현과 동의를 우선해 주세요."), color = Color(0xFF8A707F), fontSize = 11.sp, lineHeight = 17.sp)
                OutlinedButton(
                    onClick = {
                        val shareText = "🌷 NBTI 종합심리검사에서 ${selectedContext.label} 관계를 떠올리며 NBTI를 추측해 봤어요.\n관찰 추측: ${completed.likelyType}\n\n이건 실제 검사 결과가 아니라 제 관찰을 바탕으로 한 가설이에요. 직접 검사해 보고 서로의 생각을 비교해 보면 좋겠어요."
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "우리 서로의 성향 알아보기")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(send, "추측 결과 초대하기"))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(appText("💌 상대에게 결과 공유하고 직접 검사 초대하기")) }
                Button(onClick = { started = false; result = null; answers.clear(); sharedActualType = "" }, modifier = Modifier.fillMaxWidth()) { Text(appText("다른 사람 / 다른 관계로 다시 추측하기")) }
            }
        }
    }
}
