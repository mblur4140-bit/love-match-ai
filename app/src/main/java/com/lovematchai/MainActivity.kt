package com.lovematchai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Rose = Color(0xFFE8799B)
private val Ink = Color(0xFF352B3A)
private val Lavender = Color(0xFFF0EAFE)
private val Cream = Color(0xFFFFF8F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LoveMatchApp() }
    }
}

@Composable
fun LoveMatchApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Rose, secondary = Color(0xFF9A82C7),
        background = Cream, surface = Color.White, onBackground = Ink, onSurface = Ink
    )) {
        Scaffold(containerColor = Cream, bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(selectedTab == 0, { selectedTab = 0 }, icon = { Icon(Icons.Rounded.Favorite, null) }, label = { Text("홈") })
                NavigationBarItem(selectedTab == 1, { selectedTab = 1 }, icon = { Icon(Icons.Rounded.Insights, null) }, label = { Text("성향검사") })
                NavigationBarItem(selectedTab == 2, { selectedTab = 2 }, icon = { Icon(Icons.Rounded.Forum, null) }, label = { Text("마음번역") })
                NavigationBarItem(selectedTab == 3, { selectedTab = 3 }, icon = { Icon(Icons.Rounded.Person, null) }, label = { Text("내 프로필") })
            }
        }) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(Modifier.padding(padding), onStart = { selectedTab = 1 })
                1 -> AssessmentScreen(Modifier.padding(padding))
                2 -> FeatureScreen(Modifier.padding(padding), "마음 번역기", "내 표현과 상대가 받아들이는 의미의 차이를 이해해요.", "서운했던 대화나 상황을 입력하면 서로의 관점과 대화 방법을 정리해 드려요.")
                else -> FeatureScreen(Modifier.padding(padding), "나의 LOVE DNA", "나만의 관계 성향을 차근차근 발견해 보세요.", "검사를 완료하면 세부 성향, 소통 방식, 관계에서 필요한 배려를 담은 리포트를 확인할 수 있어요.")
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, onStart: () -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("LOVE MATCH AI", color = Rose, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("마음을 이해하면\n관계가 달라져요 ✨", fontSize = 29.sp, lineHeight = 37.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("성격을 넘어, 사랑하는 방식까지 이해하는 시간", color = Color(0xFF807582))
        }
        item {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.fillMaxWidth().height(130.dp).background(Brush.linearGradient(listOf(Lavender, Color(0xFFFFE4EC))), RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                        Text("💌  ♡  ✨  ♡  💗", fontSize = 34.sp)
                    }
                    Text("나를 알아가는 첫 번째 단계", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("MBTI와 128가지 세부 성향으로 나만의 LOVE DNA를 발견해 보세요.", color = Color(0xFF756B78), lineHeight = 22.sp)
                    Button(onClick = onStart, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text("내 연애 성향 알아보기") }
                }
            }
        }
        item { FeatureCard("💞", "궁합 매칭", "서로의 가치관과 소통 방식까지 살펴보는 깊이 있는 궁합") }
        item { FeatureCard("💬", "관계 개선 코치", "상대의 성향을 고려해 마음이 잘 전달되는 표현을 제안") }
        item { FeatureCard("📊", "나만의 분석 리포트", "읽기 쉬운 그래프와 실천 팁으로 관계의 강점 발견") }
        item { Text("우리는 누군가를 평가하기보다 서로를 이해하도록 돕습니다.", color = Color(0xFF8B7D89), fontSize = 12.sp) }
    }
}

@Composable
private fun FeatureCard(emoji: String, title: String, description: String) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 28.sp); Spacer(Modifier.width(14.dp))
            Column { Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text(description, color = Color(0xFF807582), fontSize = 13.sp, lineHeight = 19.sp) }
        }
    }
}

@Composable
private fun AssessmentScreen(modifier: Modifier = Modifier) {
    var depth by remember { mutableIntStateOf(0) }
    var started by remember { mutableStateOf(false) }
    var showReport by remember { mutableStateOf(false) }
    val answers = remember { mutableStateMapOf<String, Int>() }
    val questions = remember(depth, started) { LoveDnaEngine.questionsForDepth(depth) }
    val report = remember(answers.size, depth) {
        LoveDnaEngine.buildReport(depth, answers.map { LoveAnswer(it.key, it.value) })
    }
    val standout = report.dimensions.maxByOrNull { kotlin.math.abs(it.rightPercent - 50) }

    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("LOVE DNA 검사", color = Rose, fontWeight = FontWeight.Bold)
            Text("나의 사랑 방식은\n어떤 모습일까요?", fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
            Text("MBTI를 넘어 관계에서 드러나는 16개 핵심 영역과 128개 세부 요소를 살펴봅니다.",
                color = Color(0xFF807582), lineHeight = 21.sp)
        }
        if (!started && !showReport) {
            item {
                Text("검사 깊이를 선택하세요", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("라이트 16문항", "스탠더드 48문항", "딥 분석 96문항").forEachIndexed { i, label ->
                        FilterChip(selected = depth == i, onClick = { depth = i }, label = { Text(label) })
                    }
                }
                Text("문항이 많을수록 상황별 반응을 더 세밀하게 비교합니다. 정답은 없으니 평소의 나와 가까운 답을 골라주세요.",
                    color = Color(0xFF807582), fontSize = 13.sp, lineHeight = 19.sp)
                Button(onClick = { answers.clear(); showReport = false; started = true }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)) { Text("검사 시작하기") }
            }
        } else if (started && answers.size < questions.size) {
            item {
                Text("진행률  ${answers.size} / ${questions.size}", color = Rose, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(
                    progress = { answers.size.toFloat() / questions.size.toFloat() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            items(questions.size) { index ->
                val question = questions[index]
                val selected = answers[question.id] ?: 0
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${index + 1}. ${question.prompt}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(question.context, color = Color(0xFF807582), fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..5).forEach { value ->
                                val label = when (value) {
                                    1 -> "매우\n왼쪽"
                                    2 -> "왼쪽"
                                    3 -> "중간"
                                    4 -> "오른쪽"
                                    else -> "매우\n오른쪽"
                                }
                                FilterChip(
                                    selected = selected == value,
                                    onClick = { answers[question.id] = value },
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }
                        Text("① ${question.leftChoice}", color = Color(0xFF756B78), fontSize = 12.sp)
                        Text("⑤ ${question.rightChoice}", color = Color(0xFF756B78), fontSize = 12.sp)
                    }
                }
            }
            item {
                Button(
                    onClick = { if (answers.size == questions.size) started = false },
                    enabled = answers.size == questions.size,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) { Text("분석 결과 보기") }
                Text("모든 문항에 답하면 결과를 확인할 수 있어요.", color = Color(0xFF807582), fontSize = 12.sp)
            }
        } else if (started) {
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("🌷  잠시, 당신의 마음을 바라보세요", color = Rose, fontWeight = FontWeight.Bold)
                        Text("모든 답변을 마쳤어요. 이제 당신의 이야기를 천천히 읽어볼 시간입니다.", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 25.sp)
                        Text("검사 결과는 당신을 규정하는 이름표가 아니라, 스스로를 이해하기 위한 작은 거울입니다.", color = Color(0xFF807582), fontSize = 13.sp, lineHeight = 20.sp)
                        Button(onClick = { started = false; showReport = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text("나의 이야기 만나기") }
                    }
                }
            }
        } else {
            item {
                Text("나의 LOVE DNA 리포트", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text("응답 ${report.answeredCount}개를 바탕으로 정리한 관계 성향입니다.",
                    color = Color(0xFF807582))
                Text("이 결과는 자기이해를 돕는 참고 자료이며 심리 진단이나 고정된 성격 판정이 아닙니다.",
                    fontSize = 12.sp, color = Color(0xFF807582))
            }
            item {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEAF0))) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("💌  당신에게 보내는 발견의 편지", color = Color(0xFFB85F80), fontWeight = FontWeight.Bold)
                        Text("당신은 어떤 한 가지 성향으로 설명될 수 있는 사람이 아니에요.", fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                        if (standout != null) {
                            Text("이번 응답에서는 ‘${standout.dimension.title}’ 영역에서 ‘${standout.tendency}’ 경향이 비교적 두드러졌어요. 이것은 당신의 전부가 아니라, 관계에서 중요하게 여기는 한 가지 단서입니다.", color = Ink, lineHeight = 23.sp)
                        }
                        Text("때로는 나의 방식이 누군가에게 낯설 수 있고, 나 역시 상대의 방식을 이해하기 어려울 수 있어요. 그 차이는 누가 옳고 그른지 가르는 기준이 아니라, 서로에게 마음을 전하는 방법을 찾아가는 출발점입니다.", color = Ink, lineHeight = 23.sp)
                        Text("당신은 고쳐야 할 사람이 아니라, 더 깊이 이해받고 이해할 가치가 있는 사람입니다. 오늘 발견한 작은 단서를 자신을 다정하게 대하는 시작으로 삼아보세요.", color = Color(0xFF8E4F69), fontWeight = FontWeight.SemiBold, lineHeight = 23.sp)
                    }
                }
            }
            items(report.dimensions.size) { index ->
                val result = report.dimensions[index]
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(result.dimension.title, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Text(result.tendency, color = Rose, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { result.rightPercent / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("${result.dimension.leftPole}  ←  ${result.rightPercent}%  →  ${result.dimension.rightPole}",
                            color = Color(0xFF807582), fontSize = 11.sp)
                        Text(result.dimension.description, color = Color(0xFF756B78), fontSize = 12.sp)
                        Text("나를 발견하다", color = Color(0xFFB85F80), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(result.insight, color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                        Text("내 마음에 숨어 있을 수 있는 필요", color = Color(0xFFB85F80), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(result.possibleNeed, color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                        Text("상대에게 이렇게 말해보세요", color = Color(0xFFB85F80), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(result.conversationTip, color = Color(0xFF756B78), fontSize = 13.sp, lineHeight = 21.sp)
                    }
                }
            }
            item {
                Button(onClick = { answers.clear(); started = false; showReport = false; depth = 0 },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Text("다시 검사하기")
                }
            }
        }
    }
}

@Composable
private fun FeatureScreen(modifier: Modifier, title: String, subtitle: String, detail: String) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("LOVE MATCH AI", color = Rose, fontWeight = FontWeight.Bold)
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, fontSize = 17.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) { Text(detail, Modifier.padding(20.dp), lineHeight = 25.sp) }
        Text("이 기능은 다음 개발 단계에서 실제 분석·매칭 시스템과 연결됩니다.", color = Color(0xFF807582), fontSize = 12.sp)
    }
}