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
    var depth by remember { mutableIntStateOf(1) }
    var choice by remember { mutableIntStateOf(-1) }
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("LOVE DNA 검사", color = Rose, fontWeight = FontWeight.Bold)
        Text("나의 사랑 방식은\n어떤 모습일까요?", fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
        Text("검사 깊이를 선택하면 질문 수와 분석의 세밀함이 달라져요.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("라이트", "스탠더드", "딥 분석").forEachIndexed { i, label ->
                FilterChip(selected = depth == i, onClick = { depth = i }, label = { Text(label) })
            }
        }
        LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth())
        Text("검사 시작 전 미리보기 · 질문 수: " + listOf(16, 48, 96)[depth], color = Rose, fontWeight = FontWeight.Bold)
        Text("마음이 복잡할 때 나는 보통 어떻게 하나요?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        listOf("혼자 생각을 정리한 뒤 이야기해요.", "믿을 만한 사람과 바로 나눠요.", "상황에 따라 다르게 행동해요.", "감정을 먼저 표현하고 나중에 정리해요.").forEachIndexed { i, label ->
            Card(onClick = { choice = i }, colors = CardDefaults.cardColors(containerColor = if (choice == i) Lavender else Color.White)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = choice == i, onClick = { choice = i }); Text(label)
                }
            }
        }
        Text("실제 검사에서는 답변 패턴을 종합해 세부 성향과 관계 조언을 분석합니다.", color = Color(0xFF807582), fontSize = 12.sp)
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