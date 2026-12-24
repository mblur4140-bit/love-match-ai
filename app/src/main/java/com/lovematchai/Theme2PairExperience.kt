package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Presentation-only data. Null score means there is not enough observed evidence. */
internal data class Theme2PairFriend(val id: String, val name: String)
internal data class Theme2PairFinding(val title: String, val explanation: String, val extra: String)
internal data class Theme2PairResult(val score: Int?, val summary: String, val coverage: Int,
    val confidence: String, val aligned: List<Theme2PairFinding>, val discuss: List<Theme2PairFinding>, val note: String) {
    companion object {
        fun from(report: RelationshipCompatibilityReport): Theme2PairResult = Theme2PairResult(
            score = report.alignmentIndex.takeIf { report.strongestAlignment.isNotEmpty() || report.areasToDiscuss.isNotEmpty() },
            summary = report.summary, coverage = report.observedCoveragePercent, confidence = report.confidenceLabel,
            aligned = report.strongestAlignment.map { Theme2PairFinding(it.title, it.explanation, "유사도 ${it.alignmentPercent}%") },
            discuss = report.areasToDiscuss.map { Theme2PairFinding(it.title, it.explanation, "함께 이야기해 보기 · ${it.conversationPrompt}") },
            note = report.interpretationNote
        )
    }
}

@Composable
private fun Theme2PairOrbit(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c=center
        val r=size.minDimension*.29f
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFFBFF),Color(0xFFEADCF6),Color(0xFFD7C2EA)),c,r*1.9f),r*1.65f,c)
        drawCircle(Color(0x88A987C7),r*1.2f,c,style=Stroke(1.2.dp.toPx()))
        drawCircle(Color(0x77D2B777),r*1.65f,c,style=Stroke(1.dp.toPx()))
        drawCircle(Color(0x99FFFFFF),r*.72f,c,style=Stroke(2.dp.toPx()))
        drawCircle(Theme2Design.palette.primary,r*.22f,Offset(c.x-r*.83f,c.y+r*.18f))
        drawCircle(Color(0xFFE0B6CE),r*.22f,Offset(c.x+r*.83f,c.y-r*.18f))
        drawLine(Color(0xFFB99BCF),Offset(c.x-r*.62f,c.y+r*.12f),Offset(c.x+r*.62f,c.y-r*.12f),1.5.dp.toPx())
        drawCircle(Color(0xFFD8B978),r*.075f,Offset(c.x,c.y-r*1.52f))
    }
}

@Composable
private fun Theme2FriendBondMark(modifier: Modifier = Modifier, selected: Boolean = false) {
    Canvas(modifier) {
        val c = center
        val unit = size.minDimension
        val a = Offset(c.x-unit*.22f,c.y-unit*.08f)
        val b = Offset(c.x+unit*.22f,c.y-unit*.08f)
        val halo = if (selected) Color(0xFFE9DDF7) else Color(0xFFF4EDF8)
        drawCircle(Brush.radialGradient(listOf(Theme2Design.cardSurface,halo,Color(0xFFFFEFF5)),c,unit*.52f),unit*.49f,c)
        drawCircle(Color(0x559B79BE),unit*.34f,c,style=Stroke(1.dp.toPx()))
        drawLine(Color(0xFFD1B77D),Offset(a.x+unit*.08f,a.y),Offset(b.x-unit*.08f,b.y),2.dp.toPx())
        drawCircle(Color(0xFF9878BB),unit*.145f,a)
        drawCircle(Color(0xFFE0AFC8),unit*.145f,b)
        drawCircle(Theme2Design.cardSurface,unit*.055f,a)
        drawCircle(Theme2Design.cardSurface,unit*.055f,b)
        drawCircle(Color(0xFFD6B879),unit*.07f,Offset(c.x,c.y+unit*.27f))
        drawCircle(Color(0x669B79BE),unit*.045f,Offset(c.x-unit*.37f,c.y+unit*.25f))
        drawCircle(Color(0x66D99AB8),unit*.045f,Offset(c.x+unit*.37f,c.y+unit*.25f))
    }
}

@Composable
internal fun Theme2PairExperience(
    modifier: Modifier, friends: List<Theme2PairFriend>, selectedId: String, selectedName: String?,
    myCompletion: Int?, hasSharedReport: Boolean, result: Theme2PairResult?,
    professionalReady: Boolean, loading: Boolean, error: String,
    onFriendSelected: (String) -> Unit, onReload: () -> Unit, onSelfTest: () -> Unit,
    onFriends: () -> Unit, professionalContent: @Composable () -> Unit,
    networkContent: @Composable () -> Unit
) {
    var page by rememberSaveable { mutableStateOf("selection") }
    var reportKind by rememberSaveable { mutableStateOf("normal") }
    fun back() {
        page = when(page) {
            "findings" -> "result"
            "result" -> "choices"
            else -> "selection"
        }
    }
    Theme2InterceptBack(page != "selection") { back() }
    // A revoked/missing friend cannot be used for a new or cached report.
    val friendAvailable = selectedName != null && friends.any { it.id == selectedId }
    LaunchedEffect(loading, friendAvailable, error) {
        if (!loading && error.isBlank() && !friendAvailable && page in setOf("choices", "result", "findings")) page = "selection"
    }
    key(page) {
        LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when(page) {
                "selection" -> item {
                    Surface(color=Theme2Design.cardSurface,shape=RoundedCornerShape(28.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(9.dp)) {
                            Theme2PairOrbit(Modifier.fillMaxWidth().height(142.dp))
                            Text("TWO HEARTS · ONE CONNECTION",color=Theme2Design.palette.primary,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.25.sp)
                            Text("두 사람의 마음은 어떻게 이어질까요?",Modifier.fillMaxWidth(),
                                color=Theme2Design.palette.ink,fontSize=20.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
                            Text("서로의 실제 응답을 바탕으로 닮은 점과 대화할 지점을 발견해요.",Modifier.fillMaxWidth(),
                                color=Theme2Design.palette.muted,fontSize=12.sp,lineHeight=18.sp,textAlign=TextAlign.Center)
                        }
                    }
                    Theme2Panel {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            OutlinedCard(modifier = Modifier.weight(1f), shape = RoundedCornerShape(17.dp),
                                border = BorderStroke(1.dp, Theme2Design.cardOutline), colors = CardDefaults.outlinedCardColors(containerColor = Theme2Design.cardSurface)) {
                                Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Theme2VectorBadge(R.drawable.theme2_core, 65.dp)
                                    Text("나", color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold)
                                    Text(myCompletion?.let { "검사 ${it}%" } ?: "검사 필요", color = Theme2Design.palette.muted, fontSize = 12.sp)
                                }
                            }
                            OutlinedCard(onClick = { page = "friends" }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(17.dp),
                                border = BorderStroke(1.dp, if (selectedName != null) Theme2Design.palette.primary else Theme2Design.cardOutline),
                                colors = CardDefaults.outlinedCardColors(containerColor = if (selectedName != null)
                                    Theme2Design.palette.primarySoft else Theme2Design.cardSurface)) {
                                Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Theme2FriendBondMark(Modifier.size(65.dp), selected = selectedName != null)
                                    Text(selectedName ?: "친구 선택 ＋", color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold, maxLines = 2)
                                    Text(if (selectedName == null) "눌러서 선택" else if (hasSharedReport) "공유 결과 있음" else "공유 결과 필요",
                                        color = Theme2Design.palette.muted, fontSize = 12.sp)
                                }
                            }
                        }
                        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft)
                        if (error.isNotBlank()) {
                            Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                            OutlinedButton(onClick = onReload, enabled = !loading, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("다시 불러오기") }
                        }
                        Theme2GoldButton("궁합 분석", { page = "choices" }, Modifier.fillMaxWidth(),
                            enabled = myCompletion != null && friendAvailable && !loading && error.isBlank())
                        if (myCompletion == null) OutlinedButton(onClick = onSelfTest, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("나의 DNA 검사하기") }
                        OutlinedButton(onClick = { page = "network" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("검사 결과 공유·관계 관리") }
                    }
                }
                "friends" -> {
                    item { Theme2FeatureHeader("친구 선택", "연결된 실제 친구만 선택할 수 있어요.", R.drawable.theme2_scene_friends) }
                    if (loading) item { Theme2Panel { LinearProgressIndicator(Modifier.fillMaxWidth(), color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft); Text("친구를 불러오는 중이에요.") } }
                    if (error.isNotBlank()) item { Theme2Panel { Text(error, color = MaterialTheme.colorScheme.error); OutlinedButton(onClick = onReload, colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("다시 불러오기") } } }
                    if (!loading && friends.isEmpty()) item {
                        Theme2Panel {
                            Text("아직 연결된 친구가 없어요.", color = Theme2Design.palette.ink)
                            Theme2GoldButton("친구 메뉴로", onFriends, Modifier.fillMaxWidth())
                        }
                    }
                    items(friends, key = { it.id }) { friend ->
                        Theme2Panel {
                            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable {
                                onFriendSelected(friend.id); page = "selection"
                            }, horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Theme2FriendBondMark(Modifier.size(48.dp), selected = friend.id == selectedId)
                                Text(friend.name, color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(if (friend.id == selectedId) "선택됨" else "선택 ›", color = Theme2Design.palette.primary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                "choices" -> item {
                    Theme2Panel {
                        Text("${selectedName.orEmpty()}와의 궁합", color = Theme2Design.palette.ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        Text("리포트 종류를 선택하세요.", color = Theme2Design.palette.muted, fontSize = 13.sp)
                        if (!hasSharedReport) Text("상대방이 동의하여 공유한 상세 검사 결과가 있어야 실제 분석이 가능해요.", color = Theme2Design.palette.muted, fontSize = 12.sp)
                        Theme2GoldButton("일반 리포트", { reportKind = "normal"; page = "result" }, Modifier.fillMaxWidth(), enabled = friendAvailable)
                        Text("성향 유사도와 공통점, 대화할 부분", color = Theme2Design.palette.muted, fontSize = 12.sp)
                        OutlinedButton(onClick = { reportKind = "professional"; page = "result" },
                            enabled = friendAvailable, modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("전문 리포트") }
                        Text("응답 근거와 관계 개선 전략", color = Theme2Design.palette.muted, fontSize = 12.sp)
                    }
                }
                "result" -> {
                    if (loading || error.isNotBlank()) item {
                        Theme2Panel {
                            if (loading) { LinearProgressIndicator(Modifier.fillMaxWidth(), color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft); Text("공유 권한을 다시 확인하고 있어요.") }
                            else { Text(error, color = MaterialTheme.colorScheme.error); OutlinedButton(onClick = onReload, colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("다시 확인하기") } }
                        }
                    } else if (!friendAvailable || !hasSharedReport || result == null) item {
                        Theme2Panel {
                            Text("비교할 응답이 아직 충분하지 않아요.", color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold)
                            Text("두 사람의 상세 검사 결과가 동의하에 공유되어야 리포트를 만들 수 있어요.",
                                color = Theme2Design.palette.muted, fontSize = 13.sp, lineHeight = 20.sp)
                            Theme2GoldButton("검사 결과 공유 관리", { page = "network" }, Modifier.fillMaxWidth())
                        }
                    } else if (reportKind == "professional") {
                        item {
                            Theme2FeatureHeader("전문 궁합 리포트", selectedName, R.drawable.theme2_scene_couple)
                            if (professionalReady) professionalContent()
                            else Theme2Panel { Text("전문 리포트를 준비하지 못했어요. 공유된 응답을 다시 확인해 주세요.") }
                        }
                    } else item {
                        Surface(color=Theme2Design.cardSurface,shape=RoundedCornerShape(28.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                            Column(Modifier.fillMaxWidth().padding(19.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                                Theme2PairOrbit(Modifier.fillMaxWidth().height(118.dp))
                                Text("RELATIONSHIP ALIGNMENT",Modifier.fillMaxWidth(),color=Theme2Design.palette.primary,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.2.sp,textAlign=TextAlign.Center)
                                Text("${selectedName.orEmpty()}와의 궁합 결과",Modifier.fillMaxWidth(),color=Theme2Design.palette.ink,fontSize=20.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
                                Text(result.score?.let { "${it}" } ?: "산출 보류",Modifier.fillMaxWidth(),color=Theme2Design.palette.primary,fontSize=38.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
                                if(result.score!=null) {
                                    Text("ALIGNMENT INDEX  /  100",Modifier.fillMaxWidth(),color=Theme2Design.palette.muted,fontSize=9.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
                                    LinearProgressIndicator(progress={(result.score/100f).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().height(9.dp),color=Theme2Design.palette.primary,trackColor=Theme2Design.palette.primarySoft)
                                }
                                Box(Modifier.fillMaxWidth().height(1.dp).background(Theme2Design.cardOutline))
                                Text(result.summary,color=Theme2Design.palette.ink,fontSize=14.sp,lineHeight=22.sp)
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                    Surface(Modifier.weight(1f),color=Theme2Design.palette.surfaceSoft,shape=RoundedCornerShape(14.dp)) {
                                        Column(Modifier.padding(11.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                            Text("응답 확인 범위",color=Theme2Design.palette.primary,fontSize=9.sp,fontWeight=FontWeight.Bold)
                                            Text("${result.coverage}%",color=Theme2Design.palette.ink,fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
                                        }
                                    }
                                    Surface(Modifier.weight(1f),color=Theme2Design.pinkSoft,shape=RoundedCornerShape(14.dp)) {
                                        Column(Modifier.padding(11.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                            Text("분석 신뢰도",color=Theme2Design.palette.secondaryInk,fontSize=9.sp,fontWeight=FontWeight.Bold)
                                            Text(result.confidence,color=Theme2Design.palette.ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
                                        }
                                    }
                                }
                                Text(result.note,color=Theme2Design.palette.muted,fontSize=11.sp,lineHeight=17.sp)
                                Theme2GoldButton("상세 분석 보기",{page="findings"},Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
                "findings" -> {
                    if (result != null && friendAvailable && !loading && error.isBlank()) {
                        item { Theme2FeatureHeader("서로를 이해하는 방법", "두 사람의 실제 응답 기반", R.drawable.theme2_scene_couple) }
                        item { Theme2Panel { Text("자연스럽게 맞는 부분", color = Theme2Design.palette.ink, fontWeight = FontWeight.ExtraBold) } }
                        items(result.aligned) { finding -> Theme2PairFindingPanel(finding) }
                        item { Theme2Panel { Text("서로 이해를 넓힐 대화 주제", color = Theme2Design.palette.ink, fontWeight = FontWeight.ExtraBold) } }
                        items(result.discuss) { finding -> Theme2PairFindingPanel(finding) }
                        if (result.aligned.isEmpty() && result.discuss.isEmpty()) item { Theme2Panel { Text("분석할 실제 세부 응답이 충분하지 않아요.") } }
                    } else item { Theme2Panel { Text("공유 결과와 권한을 확인한 후 다시 열어 주세요."); OutlinedButton(onClick = onReload, enabled = !loading, colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("다시 확인하기") } } }
                }
                "network" -> item {
                    Theme2FeatureHeader("검사 결과 공유와 관계 관리", "상대의 동의가 있는 자료만 비교할 수 있어요.", R.drawable.theme2_scene_friends)
                    networkContent()
                    OutlinedButton(onClick = onReload, enabled = !loading, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("공유 결과 새로고침") }
                }
            }
            if (page != "selection") item {
                OutlinedButton(onClick = { back() }, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("이전 화면") }
            }
        }
    }
}
@Composable
private fun Theme2PairFindingPanel(finding: Theme2PairFinding) {
    Surface(color=Theme2Design.cardSurface,shape=RoundedCornerShape(21.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(7.dp).background(Theme2Design.palette.secondary,CircleShape))
                Text(finding.title,color=Theme2Design.palette.primary,fontWeight=FontWeight.ExtraBold,fontSize=15.sp)
            }
            Text(finding.explanation,color=Theme2Design.palette.ink,fontSize=13.sp,lineHeight=21.sp)
            if(finding.extra.isNotBlank()) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(Theme2Design.cardOutline))
                Text(finding.extra,color=Theme2Design.palette.muted,fontSize=11.sp,lineHeight=18.sp,fontWeight=FontWeight.Medium)
            }
        }
    }
}
