package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal fun theme2RelationshipArt(context: RelationshipContext): Int = when (context) {
    RelationshipContext.ROMANTIC -> R.drawable.theme2_love
    RelationshipContext.FRIENDSHIP -> R.drawable.theme2_friend
    RelationshipContext.WORKPLACE -> R.drawable.theme2_work
    RelationshipContext.FAMILY -> R.drawable.theme2_family
}

@Composable
internal fun Theme2RelationshipLevels(context: RelationshipContext, level: Int, completed: Int,
    answered: Int, loading: Boolean, error: String, ready: Boolean,
    onSelect: (Int) -> Unit, onStart: () -> Unit, onRetry: () -> Unit,
    modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        item {
            Theme2Panel {
                Theme2SceneArt(theme2RelationshipArt(context), Modifier.fillMaxWidth().height(196.dp), "${context.label} 속 동화 장면")
                Text("${context.label} 속의 나", color = Theme2Design.palette.ink,
                    fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                Text("이 관계에서 평소 어떤 모습인지 알아보세요.", color = Theme2Design.palette.muted,
                    fontSize = 13.sp, lineHeight = 19.sp)
                Text("✦  ${context.label} 이야기의 단계  ✦", color = Theme2Design.palette.primary,
                    fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                val stages = listOf("기본 성향", "관계 패턴", "심층 분석")
                stages.forEachIndexed { index, title ->
                    val available = index == 0 || index <= completed + 1
                    OutlinedCard(onClick = { onSelect(index) }, enabled = available && !loading,
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(21.dp),
                        border = BorderStroke(if (index == level) 2.dp else 1.dp,
                            if (index == level) Theme2Design.gold else Theme2Design.palette.outline),
                        colors = CardDefaults.outlinedCardColors(containerColor = if (index == level)
                            Color(0xFFFFE8C2) else Color(0xFFFFF7E8))) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 74.dp).padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(48.dp).clip(CircleShape)
                                .border(1.5.dp, Color(0xFFFFD77A), CircleShape),
                                contentAlignment = Alignment.Center) {
                                Image(painter = painterResource(R.drawable.theme2_nav_point),
                                    contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                Text("Lv.${index + 1}", color = Color.White, fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp, style = androidx.compose.ui.text.TextStyle(
                                        shadow = androidx.compose.ui.graphics.Shadow(Color(0xFF35234F),
                                            androidx.compose.ui.geometry.Offset(1f, 1f), 3f)))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(title, color = Theme2Design.palette.ink, fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp)
                                Text("${RelationshipNbtiQuestionBank.questionsForLevel(index)}문항",
                                    color = Theme2Design.palette.muted, fontSize = 12.sp)
                            }
                            val stateLabel = when { index < completed -> "완료"; !available -> "잠김"; index == level -> "선택됨"; else -> "선택" }
                            Text(stateLabel, color = if (index < completed) Color(0xFF64805C) else Theme2Design.palette.primary,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.background(Color(0xFFFFE8C2), RoundedCornerShape(50.dp))
                                    .padding(horizontal = 9.dp, vertical = 5.dp))
                        }
                    }
                }
                if (loading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("이전 답변과 새 질문을 확인하고 있어요.", color = Theme2Design.palette.muted, fontSize = 12.sp)
                }
                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    OutlinedButton(onClick = onRetry, enabled = !loading, modifier = Modifier.fillMaxWidth()) { Text("다시 불러오기") }
                }
                Theme2GoldButton(if (answered > 0) "검사 이어서 하기" else "검사 시작하기",
                    onStart, Modifier.fillMaxWidth(), enabled = ready && !loading)
                Text("결과는 나를 이해하기 위한 참고이며 공식 성격 판정이 아니에요.",
                    color = Theme2Design.palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
internal fun Theme2RelationshipResultMenu(context: RelationshipContext, type: String, answered: Int,
    section: String, onSection: (String) -> Unit) {
    if (section == "overview") {
        Theme2Panel {
            Theme2SceneArt(theme2RelationshipArt(context), Modifier.fillMaxWidth().height(200.dp), "${context.label} 속 결과 이야기 장면")
            Text("${context.label} 속의 나", Modifier.fillMaxWidth(), color = Theme2Design.palette.primary,
                fontSize = 19.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(type, Modifier.fillMaxWidth(), color = Theme2Design.palette.ink,
                fontSize = 35.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text("${answered}개 응답을 바탕으로 추정한 자기이해 유형", Modifier.fillMaxWidth(),
                color = Theme2Design.palette.muted, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(9.dp))
        Theme2Panel {
            listOf("evidence" to "상세 성향", "deep" to "심층 보조분석",
                "professional" to "전문 리포트", "network" to "관계와 공유",
                "manual" to "상대와 직접 비교").chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { (id, label) ->
                        OutlinedButton(onClick = { onSection(id) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(6.dp)) { Text(label, fontSize = 13.sp) }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    } else {
        val title = when (section) {
            "evidence" -> "상세 성향 분석"
            "deep" -> "심층 보조분석과 통합 해설"
            "professional" -> "전문 리포트"
            "network" -> "관계와 공유"
            else -> "관계별 결과"
        }
        Theme2FeatureHeader(title, context.label, theme2RelationshipArt(context))
        OutlinedButton(onClick = { onSection("overview") }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.cream)) {
            Text("결과 요약으로")
        }
    }
}
