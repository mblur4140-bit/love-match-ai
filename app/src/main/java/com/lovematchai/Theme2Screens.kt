package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val titleShadow = Shadow(Color(0xFF18224C), Offset(1f, 2f), 7f)
private val titleGold = Color(0xFFFFE3A2)
private val ink = Color(0xFF30284F)

@Composable
internal fun Theme2Title(text: String, subtitle: String = "") {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(text, color = titleGold, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center, style = TextStyle(shadow = titleShadow))
        if (subtitle.isNotBlank()) Text(subtitle, color = Color.White, textAlign = TextAlign.Center,
            fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
            style = TextStyle(shadow = titleShadow))
    }
}

@Composable
private fun Theme2GoldButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 54.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = Theme2Design.gold, contentColor = Color(0xFF603B29)),
        border = BorderStroke(2.dp, Color(0xFFFFF2BB)),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)) {
        Text(text, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
    }
}

@Composable
internal fun Theme2Art(resource: Int, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Image(painter = painterResource(resource), contentDescription = contentDescription,
        contentScale = ContentScale.Crop, modifier = modifier.clip(CircleShape).border(2.dp, Theme2Design.gold, CircleShape))
}

@Composable
internal fun Theme2TopBar(tab: Int, sound: Boolean, isAdmin: Boolean,
    onBack: () -> Unit, onHome: () -> Unit, onSound: () -> Unit,
    onSettings: () -> Unit, onMore: () -> Unit, onAdmin: () -> Unit) {
    Row(Modifier.fillMaxWidth()
        .background(Brush.horizontalGradient(listOf(Color(0xFF163478), Color(0xFF343170), Color(0xFF263B85))))
        .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        if (tab == 0) Theme2RoundAction(if (sound) "♪" else "×", "효과음", onSound)
        else Theme2RoundAction("‹", "뒤로", onBack)
        Text(Theme2Routes.title(tab).ifBlank { "LOVE MATCH" }, modifier = Modifier.weight(1f),
            color = titleGold, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center, maxLines = 1)
        if (isAdmin) Theme2RoundAction("♔", "관리자", onAdmin)
        if (tab == 0) {
            Theme2RoundAction("⚙", "설정", onSettings)
            Theme2RoundAction("⋯", "메뉴", onMore)
        } else {
            Theme2RoundAction("⌂", "홈", onHome)
        }
    }
}

@Composable
private fun Theme2RoundAction(symbol: String, label: String, action: () -> Unit) {
    Column(Modifier.width(48.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp))
        .clickable(onClick = action).padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(29.dp).background(Color(0xFF11265E), CircleShape)
            .border(1.dp, Color(0xFF8DABEE), CircleShape), contentAlignment = Alignment.Center) {
            Text(symbol, color = titleGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Text(label, color = Color.White, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
internal fun Theme2BottomBar(selectedTab: Int, onSelect: (Int) -> Unit) {
    val tabs = listOf(
        Triple(0, "⌂", "홈"), Triple(Theme2Routes.SELF, "✦", "나를 알기"),
        Triple(Theme2Routes.PAIR, "♡", "궁합"), Triple(Theme2Routes.POINTS, "★", "포인트"),
        Triple(3, "♙", "프로필")
    )
    Row(Modifier.fillMaxWidth()
        .background(Brush.verticalGradient(listOf(Color(0xFF423A8C), Color(0xFF182550))))
        .border(1.dp, Color(0xFF8E80C5), RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
        .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        tabs.forEach { (tab, icon, label) ->
            val selected = Theme2Routes.bottomSelected(selectedTab) == tab
            Column(Modifier.weight(1f).heightIn(min = 54.dp).clip(RoundedCornerShape(14.dp))
                .background(if (selected) Color(0xFF6857B4) else Color.Transparent)
                .clickable { onSelect(tab) }.padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(icon, color = if (selected) titleGold else Color(0xFFE6D9FF), fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold, style = TextStyle(shadow = if (selected) Shadow(Color(0xFFF4B151), Offset.Zero, 7f) else null))
                Text(label, color = if (selected) titleGold else Color.White, fontSize = 10.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
internal fun Theme2HomeScreen(onStart: () -> Unit, onMore: () -> Unit) {
    // Artwork is rendered by the shell. Real controls remain accessible above it.
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(12.dp))
        Text("LOVE\nMATCH AI", color = Color(0xFFFFF3DA), fontFamily = FontFamily.Serif,
            fontSize = 40.sp, lineHeight = 46.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, style = TextStyle(shadow = Shadow(Color(0xFF7956B5), Offset(1f, 2f), 12f)))
        Text("당신의 마음이\n더 빛나는 세상", color = Color.White, fontWeight = FontWeight.Bold,
            fontSize = 17.sp, lineHeight = 24.sp, textAlign = TextAlign.Center,
            style = TextStyle(shadow = titleShadow), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.weight(1f))
        Theme2GoldButton("지금 시작하기  ›", onStart, Modifier.fillMaxWidth(.86f))
        TextButton(onClick = onMore, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) {
            Text("전체 기능 보기", fontWeight = FontWeight.Bold, style = TextStyle(shadow = titleShadow))
        }
    }
}

private data class DiscoveryTile(val title: String, val subtitle: String, val artwork: Int, val color: Color, val action: () -> Unit)

@Composable
internal fun Theme2SelfScreen(onCore: () -> Unit, onRelation: (RelationshipContext) -> Unit, onInner: () -> Unit) {
    val tiles = listOf(
        DiscoveryTile("나의 본질", "CORE DNA", R.drawable.theme2_core, Color(0xFF7554B1), onCore),
        DiscoveryTile("사랑 속의 나", "LOVE DNA", R.drawable.theme2_love, Color(0xFFB94D91)) { onRelation(RelationshipContext.ROMANTIC) },
        DiscoveryTile("우정 속의 나", "FRIEND DNA", R.drawable.theme2_friend, Color(0xFF2479A4)) { onRelation(RelationshipContext.FRIENDSHIP) },
        DiscoveryTile("일하는 나", "WORK DNA", R.drawable.theme2_work, Color(0xFF4B68B3)) { onRelation(RelationshipContext.WORKPLACE) },
        DiscoveryTile("가족 속의 나", "FAMILY DNA", R.drawable.theme2_family, Color(0xFFA67530)) { onRelation(RelationshipContext.FAMILY) },
        DiscoveryTile("마음 깊은 곳", "심층분석", R.drawable.theme2_inner, Color(0xFF8660AC), onInner)
    )
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val portrait = (maxHeight / 5.7f).coerceIn(74.dp, 113.dp)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Theme2Title("나를 알기", "다양한 관계 속, 진짜 나를 만나보세요.")
            tiles.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { tile ->
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(24.dp)).clickable(onClick = tile.action)
                            .padding(3.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Theme2Art(tile.artwork, Modifier.size(portrait))
                            Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(tile.color, Theme2Design.midnight)),
                                RoundedCornerShape(22.dp)).border(1.5.dp, Theme2Design.gold, RoundedCornerShape(22.dp))
                                .padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(tile.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(tile.subtitle, color = titleGold, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Theme2Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Theme2Design.cream.copy(alpha = .97f), contentColor = ink),
        border = BorderStroke(1.dp, Theme2Design.gold), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
internal fun Theme2PairScreen(onPair: () -> Unit, onSelf: () -> Unit, onFriends: () -> Unit, onExplore: (() -> Unit)?) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Theme2Title("궁합 분석", "두 사람의 마음은 어떻게 이어질까요?")
        Theme2Art(R.drawable.theme2_love, Modifier.size(194.dp))
        Theme2Panel {
            Text("두 사람을 이해하는 시간", color = ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text("나와 친구의 실제 검사 결과를 바탕으로 서로의 강점과 조율할 점을 알아보세요.", color = ink, lineHeight = 22.sp)
            Theme2GoldButton("친구와 궁합 분석", onPair, Modifier.fillMaxWidth())
            OutlinedButton(onClick = onFriends, modifier = Modifier.fillMaxWidth()) { Text("친구 연결 및 요청 확인") }
            OutlinedButton(onClick = onSelf, modifier = Modifier.fillMaxWidth()) { Text("나의 검사부터 시작하기") }
            if (onExplore != null) OutlinedButton(onClick = onExplore, modifier = Modifier.fillMaxWidth()) { Text("인연 탐색") }
        }
    }
}

@Composable
internal fun Theme2PointsScreen(connection: SupabaseConnection, showPremium: Boolean, onAttendance: () -> Unit, onPremium: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Theme2Title("포인트", "보유 포인트와 적립 혜택을 확인하세요.")
        PointWalletCard(connection)
        Theme2Panel {
            Text("포인트 혜택", color = ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Theme2GoldButton("오늘 출석 보상", onAttendance, Modifier.fillMaxWidth())
            if (showPremium) OutlinedButton(onClick = onPremium, modifier = Modifier.fillMaxWidth()) { Text("프리미엄 서비스") }
            Text("보유 포인트는 기존 앱의 포인트 지갑과 연동됩니다.", color = ink, fontSize = 12.sp)
        }
    }
}

@Composable
internal fun Theme2InnerScreen(connection: SupabaseConnection) {
    var relationship by remember { mutableStateOf(RelationshipContext.ROMANTIC) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Theme2Title("심층분석", "관계별 통합 리포트에 참고되는 보조지표예요.")
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Theme2Art(R.drawable.theme2_inner, Modifier.size(112.dp))
        }
        Theme2Panel {
            RelationshipContext.values().toList().chunked(2).forEach { group ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    group.forEach { item ->
                        FilterChip(relationship == item, { relationship = item }, { Text(item.label) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        key(relationship) {
            InnerMindPanel(connection = connection, accessToken = connection.accessToken, relationshipContext = relationship)
        }
    }
}

internal data class Theme2MenuItem(val symbol: String, val label: String, val description: String, val action: () -> Unit)

@Composable
internal fun Theme2MoreScreen(items: List<Theme2MenuItem>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Theme2Title("전체 메뉴")
        items.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                row.forEach { item ->
                    Card(onClick = item.action, modifier = Modifier.weight(1f).heightIn(min = 103.dp),
                        shape = RoundedCornerShape(21.dp), colors = CardDefaults.cardColors(containerColor = Theme2Design.cream),
                        border = BorderStroke(1.dp, Theme2Design.gold)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(item.symbol, fontSize = 24.sp, color = Color(0xFF7953AF))
                            Text(item.label, color = ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(item.description, color = Color(0xFF665777), fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun Theme2SettingsScreen(sound: Boolean, onSound: (Boolean) -> Unit,
    onProfile: () -> Unit, onNotice: () -> Unit, onSupport: () -> Unit,
    onPremium: (() -> Unit)?, onSignOut: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Theme2Title("설정", "편안한 마음으로 이용할 수 있도록")
        Spacer(Modifier.height(34.dp))
        Theme2Panel {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("♪", color = Color(0xFF7953AF), fontSize = 24.sp)
                Text("게임 효과음", modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                    fontWeight = FontWeight.Bold, color = ink)
                Switch(checked = sound, onCheckedChange = onSound)
            }
            val rows = buildList {
                add(Theme2MenuItem("♙", "내 프로필", "계정·공개 설정", onProfile))
                add(Theme2MenuItem("✦", "공지사항", "새로운 소식", onNotice))
                add(Theme2MenuItem("?", "고객센터", "문의·개인정보", onSupport))
                if (onPremium != null) add(Theme2MenuItem("★", "프리미엄", "이용 가능한 서비스", onPremium))
            }
            rows.forEach { item ->
                HorizontalDivider(color = Color(0xFFE8D3AA))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = item.action)
                    .padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(item.symbol, color = Color(0xFF7953AF), fontSize = 23.sp)
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text(item.label, color = ink, fontWeight = FontWeight.Bold)
                        Text(item.description, color = Color(0xFF665777), fontSize = 11.sp)
                    }
                    Text("›", color = Color(0xFF7953AF), fontSize = 24.sp)
                }
            }
        }
        Button(onClick = onSignOut, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7657B0)), shape = RoundedCornerShape(50)) {
            Text("로그아웃", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun Theme2ProfileHeader(nickname: String, title: String, selfKnowledge: Int, completedQuestions: Int,
    avatar: @Composable () -> Unit) {
    Theme2Panel {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Theme2Art(R.drawable.theme2_core, Modifier.size(116.dp))
            Box(Modifier.padding(start = 8.dp).size(62.dp).clip(CircleShape).border(1.dp, Theme2Design.gold, CircleShape)) { avatar() }
        }
        Text(nickname, modifier = Modifier.fillMaxWidth(), color = ink, fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        if (title.isNotBlank()) Text(title, modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF7953AF), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("나를 아는 레벨  $selfKnowledge / 18", color = ink, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { (selfKnowledge / 18f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF875DC2), trackColor = Color(0xFFE7D7F4))
        Text("현재 CORE DNA 응답  $completedQuestions 문항", fontSize = 12.sp, color = ink)
    }
}

@Composable
internal fun Theme2ResultHeader(title: String, subtitle: String, count: String) {
    Theme2Panel {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Theme2Art(R.drawable.theme2_inner, Modifier.size(145.dp)) }
        Text(title, modifier = Modifier.fillMaxWidth(), color = Color(0xFF7653AA), fontWeight = FontWeight.ExtraBold,
            fontSize = 23.sp, textAlign = TextAlign.Center)
        Text(subtitle, modifier = Modifier.fillMaxWidth(), color = ink, textAlign = TextAlign.Center, lineHeight = 20.sp)
        Text(count, color = ink, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

/** A vertical five-choice control preserves the original scoring scale exactly. */
@Composable
internal fun Theme2AnswerScale(selected: Int, left: String, right: String, onSelect: (Int) -> Unit) {
    val choices = listOf(left, "왼쪽에 조금 더 가까워요", "두 가지 모두 비슷해요", "오른쪽에 조금 더 가까워요", right)
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        choices.forEachIndexed { i, answer ->
            val chosen = selected == i + 1
            Card(onClick = { onSelect(i + 1) }, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(23.dp),
                colors = CardDefaults.cardColors(containerColor = if (chosen) Color(0xFF7959B8) else Theme2Design.cream),
                border = BorderStroke(1.dp, if (chosen) Theme2Design.gold else Color(0xFFE9CDAA))) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (chosen) "♥" else "♡", color = if (chosen) titleGold else Color(0xFF8E69BE), fontSize = 20.sp)
                    Text(appText(answer), color = if (chosen) Color.White else ink, modifier = Modifier.weight(1f).padding(start = 11.dp),
                        fontSize = 14.sp, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}
