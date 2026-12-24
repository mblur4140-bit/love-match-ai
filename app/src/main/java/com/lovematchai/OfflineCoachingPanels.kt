package com.lovematchai

import android.content.Context
import org.json.JSONObject
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

@Composable
internal fun OfflineConversationCoachPanel() {
    var context by remember { mutableStateOf(RelationshipContext.ROMANTIC) }
    var goal by remember { mutableStateOf(ConversationGoal.UNDERSTAND) }
    var tone by remember { mutableStateOf(ConversationTone.WARM) }
    var situation by remember { mutableStateOf("") }
    var desired by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ConversationCoachResult?>(null) }
    val appContext = LocalContext.current
    val localPrefs = remember(appContext) { appContext.getSharedPreferences("love_match_local_records", Context.MODE_PRIVATE) }
    LaunchedEffect(Unit) {
        val saved = localPrefs.getString("conversation_coach_input", null)
        if (!saved.isNullOrBlank()) runCatching {
            val data = JSONObject(saved)
            context = RelationshipContext.valueOf(data.optString("context"))
            goal = ConversationGoal.valueOf(data.optString("goal"))
            tone = ConversationTone.valueOf(data.optString("tone"))
            situation = data.optString("situation")
            desired = data.optString("desired")
            result = RelationshipConversationEngine.analyze(ConversationCoachInput(context, situation, desired, goal, tone))
        }
    }
    Column(
        Modifier.fillMaxWidth()
            .background(
                if (Theme2Design.active) Color(0xFFFFFCFF) else Color(0xFFFFF7FA),
                RoundedCornerShape(if (Theme2Design.active) 24.dp else 18.dp)
            )
            .padding(if (Theme2Design.active) 18.dp else 13.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(appText("오프라인 대화 코치"), fontSize = if (Theme2Design.active) 18.sp else 14.sp, fontWeight = FontWeight.ExtraBold, color = if (Theme2Design.active) Color(0xFF59466D) else MaterialTheme.colorScheme.onSurface)
        Text(appText("입력 내용과 결과는 현재 이 기기에 저장되며 서버로 전송되지 않습니다. 상대를 알아볼 수 있는 개인정보는 입력하지 마세요."), fontSize = 12.sp, lineHeight = 15.sp)
        Text(appText("관계 유형"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            RelationshipContext.values().forEach { item ->
                FilterChip(selected = context == item, onClick = { context = item; result = null }, label = { Text(appText(item.label), fontSize = 12.sp) })
            }
        }
        Text(appText("대화 목표"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        ConversationGoal.values().asList().chunked(2).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                group.forEach { item ->
                    FilterChip(selected = goal == item, onClick = { goal = item; result = null }, label = { Text(appText(item.label), fontSize = 12.sp) })
                }
            }
        }
        Text(appText("표현 방식"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            ConversationTone.values().forEach { item ->
                FilterChip(selected = tone == item, onClick = { tone = item; result = null }, label = { Text(appText(item.label), fontSize = 12.sp) })
            }
        }
        OutlinedTextField(value = situation, onValueChange = { situation = it.take(1200); result = null },
            modifier = Modifier.fillMaxWidth(), label = { Text(appText("어떤 일이 있었나요?")) }, minLines = 3, maxLines = 5)
        OutlinedTextField(value = desired, onValueChange = { desired = it.take(300); result = null },
            modifier = Modifier.fillMaxWidth(), label = { Text(appText("바라는 변화 (선택)")) }, minLines = 2, maxLines = 3)
        Button(onClick = {
            localPrefs.edit().putString("conversation_coach_input", JSONObject()
                .put("context", context.name).put("goal", goal.name).put("tone", tone.name)
                .put("situation", situation).put("desired", desired).toString()).apply()
            result = RelationshipConversationEngine.analyze(ConversationCoachInput(context, situation, desired, goal, tone))
        }, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(if (Theme2Design.active) 16.dp else 12.dp),
            colors = if (Theme2Design.active) ButtonDefaults.buttonColors(containerColor = Color(0xFF8D70A5)) else ButtonDefaults.buttonColors()
        ) { Text(appText("내 상황에 맞는 대화 가이드 만들기")) }
        result?.let { report ->
            HorizontalDivider()
            Text(appText(report.headline), fontWeight = FontWeight.ExtraBold, color = Color(0xFFB66F91))
            Text(appText(report.contextLens), fontSize = 12.sp)
            report.observedSignals.forEach { Text(appText("• ") + appText(it), fontSize = 12.sp) }
            Text(appText("추천 대화 문장"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(appText(report.suggestedMessage), fontSize = 12.sp, lineHeight = 19.sp)
            Text(appText("다른 표현"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(appText(report.alternativeMessage), fontSize = 12.sp)
            Text(appText("피하면 좋은 표현"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            report.avoidExpressions.forEach { Text(appText("• ") + appText(it), fontSize = 12.sp) }
            Text(appText("다음 단계"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            report.nextSteps.forEachIndexed { index, step -> Text((index + 1).toString() + ". " + step, fontSize = 12.sp) }
            Text(appText(report.safetyNote), color = Color(0xFF9B6B35), fontSize = 12.sp)
            Text(appText(report.methodNote), fontSize = 12.sp)
        }
    }
}

@Composable
internal fun OfflineRelationshipGrowthPanel() {
    var context by remember { mutableStateOf(RelationshipContext.ROMANTIC) }
    var focus by remember { mutableStateOf(GrowthFocus.LISTENING) }
    var duration by remember { mutableIntStateOf(7) }
    var minutes by remember { mutableIntStateOf(10) }
    var goal by remember { mutableStateOf("") }
    var plan by remember { mutableStateOf<RelationshipGrowthPlan?>(null) }
    val appContext = LocalContext.current
    val localPrefs = remember(appContext) { appContext.getSharedPreferences("love_match_local_records", Context.MODE_PRIVATE) }
    LaunchedEffect(Unit) {
        val saved = localPrefs.getString("relationship_growth_input", null)
        if (!saved.isNullOrBlank()) runCatching {
            val data = JSONObject(saved)
            context = RelationshipContext.valueOf(data.optString("context"))
            focus = GrowthFocus.valueOf(data.optString("focus"))
            duration = data.optInt("duration", 7)
            minutes = data.optInt("minutes", 10)
            goal = data.optString("goal")
            plan = RelationshipGrowthEngine.create(GrowthPlanInput(context, focus, duration, minutes, goal))
        }
    }
    Column(
        Modifier.fillMaxWidth()
            .background(
                if (Theme2Design.active) Color(0xFFFFFCFF) else Color(0xFFF5FAF4),
                RoundedCornerShape(if (Theme2Design.active) 24.dp else 18.dp)
            )
            .padding(if (Theme2Design.active) 18.dp else 13.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(appText("오프라인 관계 성장 플래너"), fontSize = if (Theme2Design.active) 18.sp else 14.sp, fontWeight = FontWeight.ExtraBold, color = if (Theme2Design.active) Color(0xFF59466D) else MaterialTheme.colorScheme.onSurface)
        Text(appText("관계 유형과 성장 목표에 따라 7일 또는 30일 실천 계획을 기기 안에서 생성하고 저장합니다. 서버로 전송하지 않으며, 상대 개인정보는 입력하지 마세요."), fontSize = 12.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            RelationshipContext.values().forEach { item ->
                FilterChip(selected = context == item, onClick = { context = item; plan = null }, label = { Text(appText(item.label), fontSize = 12.sp) })
            }
        }
        GrowthFocus.values().asList().chunked(2).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                group.forEach { item ->
                    FilterChip(selected = focus == item, onClick = { focus = item; plan = null }, label = { Text(appText(item.label), fontSize = 12.sp) })
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(appText("기간"), fontSize = 12.sp)
            FilterChip(selected = duration == 7, onClick = { duration = 7; plan = null }, label = { Text(appText("7일")) })
            FilterChip(selected = duration == 30, onClick = { duration = 30; plan = null }, label = { Text(appText("30일")) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(appText("하루 시간"), fontSize = 12.sp)
            listOf(5, 10, 15, 20).forEach { value ->
                FilterChip(selected = minutes == value, onClick = { minutes = value; plan = null }, label = { Text(value.toString() + "분") })
            }
        }
        OutlinedTextField(value = goal, onValueChange = { goal = it.take(120); plan = null },
            modifier = Modifier.fillMaxWidth(), label = { Text(appText("나의 성장 목표 (선택)")) }, minLines = 2, maxLines = 3)
        Button(onClick = {
            localPrefs.edit().putString("relationship_growth_input", JSONObject()
                .put("context", context.name).put("focus", focus.name).put("duration", duration)
                .put("minutes", minutes).put("goal", goal).toString()).apply()
            plan = RelationshipGrowthEngine.create(GrowthPlanInput(context, focus, duration, minutes, goal))
        }, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(if (Theme2Design.active) 16.dp else 12.dp),
            colors = if (Theme2Design.active) ButtonDefaults.buttonColors(containerColor = Color(0xFF8D70A5)) else ButtonDefaults.buttonColors()
        ) { Text(appText("나만의 성장 계획 만들기")) }
        plan?.let { generated ->
            HorizontalDivider()
            Text(appText(generated.title), fontWeight = FontWeight.ExtraBold, color = Color(0xFFB66F91))
            Text(appText(generated.introduction), fontSize = 12.sp)
            generated.weeklyMilestones.forEach { Text(appText("• ") + appText(it), fontSize = 12.sp) }
            generated.tasks.forEach { task ->
                Column(Modifier.fillMaxWidth().background(if (Theme2Design.active) Color(0xFFF7F1FA) else Color.White, RoundedCornerShape(if (Theme2Design.active) 16.dp else 12.dp)).padding(if (Theme2Design.active) 14.dp else 10.dp)) {
                    Text(appText("DAY ") + task.day + " · " + task.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(appText(task.action), fontSize = 12.sp)
                    Text(appText("돌아보기: ") + task.reflection, fontSize = 12.sp)
                }
            }
            Text(appText(generated.progressGuidance), fontSize = 12.sp)
            Text(appText(generated.limitation), fontSize = 12.sp, color = Color(0xFF9B6B35))
        }
    }
}
