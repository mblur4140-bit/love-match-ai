package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.window.Dialog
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
internal fun Theme2Backdrop(modifier: Modifier = Modifier, tab: Int) {
    val artwork = if (tab == 0) R.drawable.theme2_home else theme2HeaderArt(themeScreenKey(tab))
    // Keep every Theme 2 backdrop fully opaque; do not wash out the artwork
    // with per-screen alpha or translucent overlay gradients.
    Box(
        modifier = modifier.fillMaxSize().background(Theme2Design.midnight)
    ) {
        Image(
            painter = painterResource(artwork),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 1f
        )
    }
}

@Composable
internal fun Theme2Title(text: String, subtitle: String = "") {
    if (text.isBlank() && subtitle.isBlank()) return
    // Use the existing illustrated title plaque instead of leaving headings
    // floating over the scene or rebuilding the plaque from gradient shapes.
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, Color(0xFFFFD77A), RoundedCornerShape(18.dp))
    ) {
        Theme2Texture(R.drawable.theme2_header_bar, Modifier.matchParentSize())
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (text.isNotBlank()) Text(
                text, color = titleGold, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center, style = TextStyle(shadow = titleShadow)
            )
            if (subtitle.isNotBlank()) Text(
                subtitle, color = Color.White, textAlign = TextAlign.Center,
                fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
                style = TextStyle(shadow = titleShadow)
            )
        }
    }
}

@Composable
internal fun Theme2GoldButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(modifier.heightIn(min = 56.dp).clip(RoundedCornerShape(28.dp))
        .border(2.dp, Color(0xFFFFE9A0), RoundedCornerShape(28.dp))) {
        Theme2Texture(R.drawable.theme2_button, Modifier.matchParentSize())
        Box(Modifier.fillMaxWidth().height(18.dp).align(Alignment.TopCenter)
            .background(Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color.Transparent))))
        Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent,
                contentColor = Color(0xFF63351E), disabledContainerColor = Color.Transparent,
                disabledContentColor = Color(0xFF83735E)),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)) {
            Text("✦  $text  ✦", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun Theme2Texture(resource: Int, modifier: Modifier = Modifier) {
    Image(painterResource(resource), null, modifier = modifier, contentScale = ContentScale.FillBounds)
}

@Composable
internal fun Theme2Art(resource: Int, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Image(painter = painterResource(resource), contentDescription = contentDescription,
        contentScale = ContentScale.Crop, modifier = modifier.clip(CircleShape).border(2.dp, Theme2Design.gold, CircleShape))
}

@Composable
internal fun Theme2SceneArt(resource: Int, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Box(modifier.clip(RoundedCornerShape(24.dp))
        .background(Brush.verticalGradient(listOf(Color(0xFFFFE8BE), Color(0xFFE9DDF8))))
        .border(1.dp, Theme2Design.gold, RoundedCornerShape(24.dp)).padding(4.dp)) {
        Image(painter = painterResource(resource), contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
            contentScale = ContentScale.Crop)
    }
}

@Composable
internal fun Theme2TopBar(tab: Int, sound: Boolean, isAdmin: Boolean, notificationCount: Int = 0,
    onBack: () -> Unit, onHome: () -> Unit, onSound: () -> Unit,
    onSettings: () -> Unit, onMore: () -> Unit, onAdmin: () -> Unit, onProfile: () -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        Theme2Texture(R.drawable.theme2_header_bar, Modifier.matchParentSize())
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            if (tab == 0) Theme2RoundAction(if (sound) "♪" else "×", "효과음", onSound)
            else Theme2RoundAction("‹", "뒤로", onBack)
            if (tab == 0) Spacer(Modifier.weight(1f))
            else Text(Theme2Routes.title(tab), modifier = Modifier.weight(1f),
                color = titleGold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center, maxLines = 1)
            if (isAdmin) Theme2RoundAction("♔", "관리자", onAdmin)
            if (tab == 0) {
                Theme2RoundAction("", "프로필", onProfile, R.drawable.theme2_nav_profile)
                Theme2RoundAction("", "설정", onSettings, R.drawable.theme2_nav_settings)
                Theme2RoundAction("⋯", "메뉴", onMore, badge = notificationCount)
            } else {
                Theme2RoundAction("", "홈", onHome, R.drawable.theme2_nav_home)
                Theme2RoundAction("⋯", "메뉴", onMore, badge = notificationCount)
            }
        }
    }
}

@Composable
private fun Theme2RoundAction(symbol: String, label: String, action: () -> Unit, artwork: Int? = null, badge: Int = 0) {
    Column(Modifier.width(48.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp))
        .clickable(role = Role.Button, onClick = action).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(34.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFF405A9B), Color(0xFF111F4F))), CircleShape)
            .border(1.5.dp, Theme2Design.gold, CircleShape), contentAlignment = Alignment.Center) {
            if (artwork != null) Image(painterResource(artwork), null,
                Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
            else Text(symbol, color = titleGold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            if (badge > 0) Text(if (badge > 99) "99+" else badge.toString(),
                modifier = Modifier.align(Alignment.TopEnd).background(Color(0xFFAD436E), RoundedCornerShape(8.dp)).padding(horizontal = 3.dp),
                color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Text(label, color = Color.White, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
internal fun Theme2BottomBar(selectedTab: Int, selectedRoot: Int = Theme2Routes.bottomSelected(selectedTab), onSelect: (Int) -> Unit) {
    val tabs = listOf(
        Triple(0, R.drawable.theme2_nav_home, "홈"),
        Triple(Theme2Routes.SELF, R.drawable.theme2_nav_dna, "DNA"),
        Triple(Theme2Routes.ROMANCE, R.drawable.theme2_nav_garden, "가든"),
        Triple(Theme2Routes.RECORDS, R.drawable.theme2_nav_book, "기록"),
        Triple(Theme2Routes.TRAINING, R.drawable.theme2_nav_train, "훈련")
    )
    Box(Modifier.fillMaxWidth()) {
        Theme2Texture(R.drawable.theme2_nav_bar, Modifier.matchParentSize())
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEach { (tab, artwork, label) ->
                val selected = selectedRoot == tab
                Column(Modifier.weight(1f).heightIn(min = 61.dp).clip(RoundedCornerShape(15.dp))
                    .background(if (selected) Brush.radialGradient(listOf(Color(0x99F2C45D), Color(0x224C3990), Color.Transparent))
                        else Brush.radialGradient(listOf(Color.Transparent, Color.Transparent)))
                    .then(if (selected) Modifier.border(1.dp, Theme2Design.gold, RoundedCornerShape(15.dp)) else Modifier)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab) }).padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Image(painterResource(artwork), null, Modifier.size(36.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop, alpha = if (selected) 1f else .83f)
                    Text(label, color = if (selected) titleGold else Color.White, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold, maxLines = 1,
                        style = TextStyle(shadow = if (selected) Shadow(Color(0xFFF4B151), Offset.Zero, 7f) else null))
                }
            }
        }
    }
}

@Composable
internal fun Theme2HomeScreen(onStart: () -> Unit) {
    // The full-bleed home illustration already contains the heroine, cat,
    // castle and starry sky. Keep that original scene unobstructed.
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(26.dp))
        Text("LOVE MATCH AI", color = Color(0xFFFFF3DA), fontFamily = FontFamily.Serif,
            fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, maxLines = 1,
            style = TextStyle(shadow = Shadow(Color(0xFF7956B5), Offset(1f, 2f), 14f)))
        Text("당신의 마음이\n더 빛나는 세상", color = Color.White, fontWeight = FontWeight.Bold,
            fontSize = 17.sp, lineHeight = 24.sp, textAlign = TextAlign.Center,
            style = TextStyle(shadow = titleShadow), modifier = Modifier.padding(top = 7.dp))
        Spacer(Modifier.weight(1f))
        Theme2GoldButton("지금 시작하기  ›", onStart, Modifier.fillMaxWidth(.86f))
        Spacer(Modifier.height(14.dp))
    }
}

private data class DiscoveryTile(val title: String, val subtitle: String, val artwork: Int, val color: Color, val action: () -> Unit)

@Composable
private fun Theme2BubbleTile(title: String, subtitle: String, artwork: Int, accent: Color,
    modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(142.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(Color(0xFFFFF9FF), accent.copy(alpha = .72f), Color(0xFF4B3B8C)),
                    radius = 260f), CircleShape)
                .border(3.dp, Color(0xFFFFD66F), CircleShape).padding(5.dp)) {
                Image(painter = painterResource(artwork), contentDescription = title,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                        .border(1.dp, Color(0xCCFFFFFF), CircleShape),
                    contentScale = ContentScale.Crop)
            }
            Text("✦", Modifier.align(Alignment.TopEnd).padding(4.dp),
                color = Color(0xFFFFE17A), fontSize = 25.sp,
                style = TextStyle(shadow = Shadow(Color(0xFFFFC85A), Offset.Zero, 9f)))
            Text("✧", Modifier.align(Alignment.BottomStart).padding(7.dp),
                color = Color.White, fontSize = 20.sp)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(Brush.horizontalGradient(listOf(accent, Color(0xFF39266E), accent)))
            .border(1.6.dp, Color(0xFFFFD66F), RoundedCornerShape(50.dp))
            .padding(horizontal = 7.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center) {
            Text("★", color = Color(0xFFFFE18A), fontSize = 14.sp)
            Spacer(Modifier.width(5.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center, maxLines = 1)
                Text(subtitle, color = Color(0xFFFFEAC0), fontSize = 10.sp, lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2)
            }
            Spacer(Modifier.width(5.dp))
            Text("✦", color = Color(0xFFFFE18A), fontSize = 12.sp)
        }
    }
}

@Composable
internal fun Theme2SelfScreen(onCore: () -> Unit, onRelation: (RelationshipContext) -> Unit, onInner: () -> Unit) {
    val tiles = listOf(
        DiscoveryTile("나의 본질", "CORE DNA · 진짜 나를 찾아서", R.drawable.theme2_core, Color(0xFF7652B7), onCore),
        DiscoveryTile("사랑 속의 나", "LOVE NBTI · 사랑이 만드는 나", R.drawable.theme2_love, Color(0xFFB8478D)) { onRelation(RelationshipContext.ROMANTIC) },
        DiscoveryTile("우정 속의 나", "FRIEND NBTI · 친구와 함께하는 나", R.drawable.theme2_friend, Color(0xFF168E9C)) { onRelation(RelationshipContext.FRIENDSHIP) },
        DiscoveryTile("일하는 나", "WORK NBTI · 일 속의 나", R.drawable.theme2_work, Color(0xFF315FB2)) { onRelation(RelationshipContext.WORKPLACE) },
        DiscoveryTile("가족 속의 나", "FAMILY NBTI · 가족이 만드는 나", R.drawable.theme2_family, Color(0xFFB97825)) { onRelation(RelationshipContext.FAMILY) },
        DiscoveryTile("마음 깊은 곳", "심층 분석 · 내면의 별빛", R.drawable.theme2_inner, Color(0xFF7753A8), onInner)
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Theme2Title("", "다양한 관계 속, 진짜 나를 만나보세요.")
        tiles.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.Top) {
                row.forEach { tile ->
                    Theme2BubbleTile(tile.title, tile.subtitle, tile.artwork, tile.color,
                        Modifier.weight(1f), tile.action)
                }
            }
        }
    }
}
@Composable
internal fun Theme2Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(containerColor = Theme2Design.cream, contentColor = ink),
        border = BorderStroke(1.dp, Theme2Design.gold), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        // The solid cream base remains opaque even where the decorative WebP texture
        // contains transparent pixels or is scaled to different panel dimensions.
        Box(Modifier.fillMaxWidth().background(Theme2Design.cream)) {
            Theme2Texture(R.drawable.theme2_panel, Modifier.matchParentSize())
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 19.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }
    }
}

private data class Theme2FeatureTile(val title: String, val description: String, val art: Int, val action: () -> Unit)

@Composable
private fun Theme2SectionGrid(subtitle: String, entries: List<Theme2FeatureTile>) {
    val accents = listOf(Color(0xFF7652B7), Color(0xFFB8478D), Color(0xFF168E9C), Color(0xFF315FB2))
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 13.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Theme2Title("", subtitle)
        entries.chunked(2).forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.Top) {
                row.forEachIndexed { index, entry ->
                    Theme2BubbleTile(entry.title, entry.description, entry.art,
                        accents[(rowIndex * 2 + index) % accents.size],
                        Modifier.weight(1f), entry.action)
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
@Composable
internal fun Theme2RomanceLanding(onPair: () -> Unit, onFriends: () -> Unit, onExplore: (() -> Unit)?,
    onGuess: () -> Unit, onRelation: () -> Unit) {
    Theme2SectionGrid("사랑과 인연, 서로의 마음을 알아가는 곳",
        buildList {
            add(Theme2FeatureTile("궁합의 별자리", "친구와 마음 비교", R.drawable.theme2_scene_couple, onPair))
            add(Theme2FeatureTile("친구", "친구 연결과 요청", R.drawable.theme2_scene_friends, onFriends))
            if (onExplore != null) add(Theme2FeatureTile("인연 탐색", "새로운 인연 알아보기", R.drawable.theme2_love, onExplore))
            add(Theme2FeatureTile("상대 성향", "상대 NBTI 알아보기", R.drawable.theme2_scene_couple, onGuess))
            add(Theme2FeatureTile("관계별 성향", "관계에 따른 나의 성향", R.drawable.theme2_scene_friends, onRelation))
        })
}

@Composable
internal fun Theme2RecordsLanding(onReports: () -> Unit, onTitles: () -> Unit, onAppearance: () -> Unit) {
    Theme2SectionGrid("나를 알아가며 쌓아 온 소중한 기록",
        listOf(
            Theme2FeatureTile("나의 리포트", "저장된 검사 결과", R.drawable.theme2_scene_archive, onReports),
            Theme2FeatureTile("나의 칭호", "실제 획득한 성장 보상", R.drawable.theme2_scene_growth, onTitles),
            Theme2FeatureTile("나의 꾸미기", "보유 장식과 보상", R.drawable.theme2_scene_diary, onAppearance)
        ))
}

@Composable
internal fun Theme2TrainingLanding(onOpen: (Int) -> Unit) {
    Theme2SectionGrid("대화하고 이해하며 관계를 가꾸어 보세요.",
        listOf(
            Theme2FeatureTile("관계 대화 훈련", "NBTI별 대화 연습", R.drawable.theme2_scene_talk) { onOpen(Theme2Routes.TALK) },
            Theme2FeatureTile("LOVE TALK", "메시지 대화 연습", R.drawable.theme2_scene_chat) { onOpen(Theme2Routes.CHAT) },
            Theme2FeatureTile("관계 상황극", "다양한 관계 장면", R.drawable.theme2_scene_story) { onOpen(Theme2Routes.STORY) },
            Theme2FeatureTile("능력 성장실", "나의 실제 성장 기록", R.drawable.theme2_scene_growth) { onOpen(Theme2Routes.GROWTH) }
        ))
}

@Composable
internal fun Theme2PairScreen(onPair: () -> Unit, onSelf: () -> Unit, onFriends: () -> Unit, onExplore: (() -> Unit)?, checking: Boolean = false) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Theme2Title("", "두 사람의 마음은 어떻게 이어질까요?")
        Theme2Art(R.drawable.theme2_scene_couple, Modifier.size(194.dp))
        Theme2Panel {
            Text("두 사람을 이해하는 시간", color = ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text("나와 친구의 실제 검사 결과를 바탕으로 서로의 강점과 조율할 점을 알아보세요.", color = ink, lineHeight = 22.sp)
            Theme2GoldButton(if (checking) "친구 확인 중…" else "친구와 궁합 분석", onPair, Modifier.fillMaxWidth(), enabled = !checking)
            OutlinedButton(onClick = onFriends, modifier = Modifier.fillMaxWidth()) { Text("친구 연결 및 요청 확인") }
            OutlinedButton(onClick = onSelf, modifier = Modifier.fillMaxWidth()) { Text("나의 검사부터 시작하기") }
            if (onExplore != null) OutlinedButton(onClick = onExplore, modifier = Modifier.fillMaxWidth()) { Text("인연 탐색") }
        }
    }
}

@Composable
internal fun Theme2PointsScreen(connection: SupabaseConnection, showPremium: Boolean, onAttendance: () -> Unit, onPremium: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Theme2Title("", "보유 포인트와 적립 혜택을 확인하세요.")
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
        Theme2Title("", "관계별 통합 리포트에 참고되는 보조지표예요.")
        Theme2Panel {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFF0D8), Color(0xFFF0E5FA))))
                    .border(1.dp, Color(0xFFE5C58A), RoundedCornerShape(26.dp))
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(104.dp).background(Color(0xFFFFE2A5), CircleShape)
                        .border(2.dp, Color(0xFFD7B46C), CircleShape).padding(5.dp)) {
                        Theme2Art(R.drawable.theme2_inner, Modifier.fillMaxSize().clip(CircleShape))
                    }
                    Text("마음 깊은 곳", color = Color(0xFF49346F),
                        fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                    Text("어떤 관계에서의 나를 살펴볼까요?",
                        color = Color(0xFF685879), fontSize = 12.sp)
                }
            }
            Text("분석할 관계 선택", color = ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            RelationshipContext.values().toList().chunked(2).forEach { group ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    group.forEach { item ->
                        FilterChip(relationship == item, { relationship = item },
                            { Text(item.label, fontWeight = if (relationship == item) FontWeight.Bold else FontWeight.Medium) },
                            modifier = Modifier.weight(1f))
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

private fun theme2MenuArtwork(label: String): Int = when (label) {
    "내 프로필" -> R.drawable.theme2_nav_profile
    "포인트" -> R.drawable.theme2_nav_point
    "쪽지함" -> R.drawable.theme2_scene_diary
    "친구" -> R.drawable.theme2_scene_friends
    "공지사항" -> R.drawable.theme2_scene_archive
    "고객센터" -> R.drawable.theme2_scene_story
    "프리미엄" -> R.drawable.theme2_nav_point
    "설정" -> R.drawable.theme2_nav_settings
    "관리자" -> R.drawable.theme2_scene_growth
    "효과음" -> R.drawable.theme2_nav_settings
    else -> R.drawable.theme2_nav_book
}

@Composable
internal fun Theme2MoreScreen(items: List<Theme2MenuItem>) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Theme2Title("", "필요한 기능을 작은 이야기처럼 만나보세요.")
        items.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top) {
                row.forEach { item ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(24.dp))
                            .background(Brush.verticalGradient(
                                listOf(Color(0xFF142D70), Color(0xFF24529B), Color(0xFF3D367E))
                            ))
                            .border(1.dp, Theme2Design.gold, RoundedCornerShape(24.dp))
                            .clickable(role = Role.Button, onClick = item.action)
                            .padding(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(Modifier.fillMaxWidth().height(136.dp).clip(RoundedCornerShape(18.dp))) {
                            Image(painter = painterResource(theme2MenuArtwork(item.label)),
                                contentDescription = item.label, modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop)
                            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xCC101B4A))
                            )))
                            Text(item.label, Modifier.align(Alignment.BottomStart).padding(9.dp),
                                color = Color.White, fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp, maxLines = 1)
                        }
                        Text(item.description, Modifier.fillMaxWidth().padding(horizontal = 5.dp),
                            color = Color(0xFFECE6FF), fontSize = 10.sp, lineHeight = 14.sp,
                            textAlign = TextAlign.Start, maxLines = 2)
                        Text("열어보기  ›", Modifier.fillMaxWidth().padding(horizontal = 5.dp),
                            color = Color(0xFFFFE3A0), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End)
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Theme2Title("", "나만의 마음 공간을 편안하게 관리해요.")
        Theme2Panel {
            Theme2SceneArt(R.drawable.theme2_scene_growth, Modifier.fillMaxWidth().height(190.dp), "별빛 왕국의 작은 설정 성")
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFFFF5D9), Color(0xFFFFE6B8), Color(0xFFF4E6FF)))).border(1.5.dp, Theme2Design.gold, RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Theme2Art(theme2MenuArtwork("효과음"), Modifier.size(48.dp))
                Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("효과음", fontWeight = FontWeight.ExtraBold, color = ink)
                    Text("화면의 작은 소리를 켜거나 끌 수 있어요.", color = Color(0xFF665777), fontSize = 11.sp)
                }
                Switch(checked = sound, onCheckedChange = onSound)
            }
            val rows = buildList {
                add(Theme2MenuItem("♙", "내 프로필", "계정·공개 설정", onProfile))
                add(Theme2MenuItem("✦", "공지사항", "새로운 소식", onNotice))
                add(Theme2MenuItem("?", "고객센터", "문의·개인정보", onSupport))
                if (onPremium != null) add(Theme2MenuItem("★", "프리미엄", "이용 가능한 서비스", onPremium))
            }
            rows.forEach { item ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFFF8E9), Color(0xFFFFEBCB), Color(0xFFF8F0FC))))
                    .border(1.5.dp, Theme2Design.gold, RoundedCornerShape(20.dp))
                    .clickable(role = Role.Button, onClick = item.action)
                    .padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).background(Color(0xFFFFE8BE), CircleShape).border(1.dp, Theme2Design.gold, CircleShape), contentAlignment = Alignment.Center) {
                        Theme2Art(theme2MenuArtwork(item.label), Modifier.size(52.dp))
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(item.label, color = ink, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Text(item.description, color = Color(0xFF665777), fontSize = 11.sp)
                    }
                    Text("›", color = Color(0xFF7953AF), fontSize = 25.sp)
                }
            }
        }
        Button(onClick = onSignOut, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Theme2Design.gold, contentColor = Color(0xFF62411C)), shape = RoundedCornerShape(20.dp)) {
            Text("로그아웃", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
internal fun Theme2ProfileHeader(nickname: String, title: String, selfKnowledge: Int?, completedQuestions: Int,
    avatar: @Composable () -> Unit) {
    Theme2Panel {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.size(126.dp).background(Theme2Design.cream, CircleShape)
                .border(3.dp, Theme2Design.gold, CircleShape).padding(4.dp).clip(CircleShape)) { avatar() }
        }
        Text(nickname, modifier = Modifier.fillMaxWidth(), color = ink, fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        if (title.isNotBlank()) Text(title, modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF7953AF), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        if (selfKnowledge != null) {
            Text("나를 아는 레벨  $selfKnowledge / 18", color = ink, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { (selfKnowledge / 18f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF875DC2), trackColor = Color(0xFFE7D7F4))
        } else Text("검사 레벨을 확인하지 못했어요. 연결 상태를 확인해 주세요.", color = ink, fontSize = 12.sp)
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

/** Only rendering is theme-specific; entries are supplied by the existing stores. */
internal data class Theme2RecordEntry(val title: String, val description: String, val state: String = "",
    val onOpen: (() -> Unit)? = null)

@Composable
internal fun Theme2RecordsDetail(title: String, subtitle: String, art: Int, entries: List<Theme2RecordEntry>,
    empty: String, loading: Boolean = false) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item {
            Theme2Panel {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Theme2Art(art, Modifier.size(102.dp))
                }
                Text(title, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = ink,
                    fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Text(subtitle, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = ink, fontSize = 13.sp)
            }
        }
        if (loading) item {
            Theme2Panel {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("기록을 불러오는 중이에요.", color = ink)
            }
        } else if (entries.isEmpty()) item {
            Theme2Panel {
                Text(empty, color = ink, fontSize = 15.sp, lineHeight = 21.sp)
            }
        } else items(entries) { entry ->
            Theme2Panel {
                Row(Modifier.fillMaxWidth().then(if (entry.onOpen != null)
                    Modifier.clickable(role = Role.Button, onClick = entry.onOpen) else Modifier),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    Image(painterResource(if (art == R.drawable.theme2_scene_archive) R.drawable.theme2_nav_book else R.drawable.theme2_nav_point),
                        null, Modifier.size(44.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(entry.title, color = ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        if (entry.description.isNotBlank()) Text(entry.description, color = ink, fontSize = 12.sp, lineHeight = 17.sp)
                        if (entry.state.isNotBlank()) Text(entry.state, color = Color(0xFF7953AF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    if (entry.onOpen != null) Text("›", color = Color(0xFF7953AF), fontSize = 30.sp)
                }
            }
        }
        item { Theme2Panel { Text("기록과 획득한 보상은 기존 저장 정책에 따라 보관됩니다.", color = ink, fontSize = 11.sp) } }
    }
}

/**
 * Theme-owned modal chrome. The host supplies the original callbacks, labels,
 * and content. Theme 1 is forwarded to Material3 without changing its arguments.
 * Android system dialogs and ad SDK screens are not intercepted.
 */
@Composable
internal fun ThemeScopedAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    containerColor: Color = AlertDialogDefaults.containerColor
) {
    if (!Theme2Design.active) {
        AlertDialog(onDismissRequest = onDismissRequest, confirmButton = confirmButton,
            dismissButton = dismissButton, title = title, text = text, containerColor = containerColor)
    } else {
        val dark = containerColor != Color.Unspecified && containerColor.luminance() < .32f
        Dialog(onDismissRequest = onDismissRequest) {
            Surface(shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Theme2Design.gold),
                color = if (dark) Theme2Design.midnight else Theme2Design.cream) {
                Box(Modifier.fillMaxWidth()) {
                    Theme2Texture(if (dark) R.drawable.theme2_nav_bar else R.drawable.theme2_panel, Modifier.matchParentSize())
                    CompositionLocalProvider(LocalContentColor provides if (dark) titleGold else ink) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(13.dp)) {
                            if (title != null) ProvideTextStyle(MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) { title() }
                            if (text != null) Box(Modifier.fillMaxWidth().heightIn(max = 350.dp).verticalScroll(rememberScrollState())) {
                                ProvideTextStyle(MaterialTheme.typography.bodyMedium) { text() }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically) {
                                if (dismissButton != null) dismissButton()
                                confirmButton()
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Visual mapping for feature-specific page headers, without any business logic. */
internal fun theme2HeaderArt(screen: String): Int = when (screen) {
    "support", "notes", "announcement", "announcements" -> R.drawable.theme2_scene_chat
    "friends", "discovery", "relationship_quest" -> R.drawable.theme2_scene_friends
    "points", "attendance", "premium", "admin" -> R.drawable.theme2_scene_growth
    "reports", "record_titles", "record_appearance" -> R.drawable.theme2_scene_archive
    "compatibility", "romance_garden", "romance_landing", "pair_landing" -> R.drawable.theme2_scene_couple
    "training", "training_landing", "training_talk" -> R.drawable.theme2_scene_talk
    "training_chat" -> R.drawable.theme2_scene_chat
    "training_story" -> R.drawable.theme2_scene_story
    "training_growth" -> R.drawable.theme2_scene_growth
    "guess_other", "inner_mind" -> R.drawable.theme2_inner
    else -> R.drawable.theme2_core
}

@Composable
internal fun Theme2FeatureHeader(title: String, description: String? = null,
    artwork: Int = theme2HeaderArt(LocalThemeScreenKey.current), modifier: Modifier = Modifier) {
    Theme2Panel(modifier) {
        Box(Modifier.fillMaxWidth().heightIn(min = 154.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF26366F), Color(0xFF171F50))))
            .border(2.dp, Theme2Design.gold, RoundedCornerShape(22.dp))
            .padding(4.dp)) {
            Box(Modifier.fillMaxWidth().heightIn(min = 146.dp)
                .clip(RoundedCornerShape(18.dp))) {
                Image(painter = painterResource(artwork), contentDescription = title,
                    modifier = Modifier.fillMaxWidth().height(178.dp), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxWidth().height(178.dp)
                    .background(Brush.verticalGradient(listOf(
                        Color(0x18101D50), Color(0x33101D50), Color(0xE6101D50)
                    ))))
                Box(Modifier.align(Alignment.TopCenter).padding(top = 9.dp)
                    .size(width = 112.dp, height = 24.dp)
                    .background(Brush.radialGradient(listOf(Color(0x66FFE9AE), Color.Transparent)),
                        RoundedCornerShape(50))) {
                    Text("✦  STORY  ✦", Modifier.align(Alignment.Center),
                        color = Color(0xFFFFE8B2), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                        style = TextStyle(shadow = Shadow(Color(0xFFFFD36A), Offset.Zero, 5f)))
                }
                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .border(1.5.dp, Color(0xFFFFD77A), RoundedCornerShape(15.dp))) {
                    Theme2Texture(R.drawable.theme2_header_bar, Modifier.matchParentSize())
                    Column(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(title, color = Color(0xFFFFE8B2), fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                            style = TextStyle(shadow = Shadow(Color(0xFF090F32), Offset(1f, 2f), 5f)))
                        if (!description.isNullOrBlank()) Text(description, color = Color(0xFFFFF4DF),
                            fontSize = 12.sp, lineHeight = 16.sp, maxLines = 3,
                            textAlign = TextAlign.Center)
                    }
                }
                Box(Modifier.align(Alignment.TopEnd).padding(9.dp).size(27.dp)
                    .background(Brush.radialGradient(listOf(Color(0xAAFFE8B0), Color(0x22FFE8B0), Color.Transparent)),
                        CircleShape).border(1.dp, Color(0xCCFFE6A0), CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text("✦", color = Color(0xFFFFF0C6), fontSize = 15.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.Theme2CardBody(colors: CardColors, content: @Composable ColumnScope.() -> Unit) {
    // Only neutral surfaces get the artwork. Explicit selection/error/status colors
    // must stay visible, so they keep their original color and state semantics.
    if (colors.containerColor == Color.White || colors.containerColor == MaterialTheme.colorScheme.surface ||
        colors.containerColor == Theme2Design.cream) {
        Box(Modifier.fillMaxWidth()) {
            Theme2Texture(R.drawable.theme2_panel, Modifier.matchParentSize())
            Column(Modifier.fillMaxWidth(), content = content)
        }
    } else content()
}

@Composable
internal fun ThemeScopedCard(
    modifier: Modifier = Modifier, shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(), elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null, content: @Composable ColumnScope.() -> Unit
) {
    if (!Theme2Design.active) Card(modifier = modifier, shape = shape, colors = colors,
        elevation = elevation, border = border, content = content)
    else Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = colors, elevation = elevation,
        border = border ?: BorderStroke(1.dp, Theme2Design.gold)) { Theme2CardBody(colors, content) }
}

@Composable
internal fun ThemeScopedCard(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    shape: Shape = CardDefaults.shape, colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(), border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!Theme2Design.active) Card(onClick = onClick, modifier = modifier, enabled = enabled,
        shape = shape, colors = colors, elevation = elevation, border = border, content = content)
    else Card(onClick = onClick, modifier = modifier, enabled = enabled,
        shape = RoundedCornerShape(20.dp), colors = colors, elevation = elevation,
        border = border ?: BorderStroke(1.dp, Theme2Design.gold)) { Theme2CardBody(colors, content) }
}

@Composable
internal fun Theme2ProfileQuickLinks(onOpen: (Int) -> Unit) {
    Theme2Panel {
        val links = listOf(
            Triple(Theme2Routes.POINTS, R.drawable.theme2_nav_point, "포인트"),
            Triple(14, R.drawable.theme2_scene_friends, "친구"),
            Triple(10, R.drawable.theme2_scene_chat, "쪽지"),
            Triple(16, R.drawable.theme2_nav_settings, "설정")
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            links.forEach { (tab, art, label) ->
                Column(Modifier.weight(1f).heightIn(min = 88.dp).clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFF7E5), Color(0xFFF2E8FA))))
                    .border(1.2.dp, Theme2Design.gold, RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button) { onOpen(tab) }.padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Theme2Art(art, Modifier.size(53.dp))
                    Text(label, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun Theme2ProfileSections(page: String, onPage: (String) -> Unit) {
    if (page == "summary") {
        Theme2Panel {
            val sections = listOf(
                Triple("edit", "프로필 편집", R.drawable.theme2_nav_profile),
                Triple("growth", "성장 기록", R.drawable.theme2_scene_growth),
                Triple("appearance", "칭호·꾸미기", R.drawable.theme2_scene_diary),
                Triple("analysis", "나의 분석", R.drawable.theme2_scene_archive)
            )
            sections.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (id, label, art) ->
                        Row(Modifier.weight(1f).heightIn(min = 76.dp).clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFF7E5), Color(0xFFF2E8FA))))
                            .border(1.2.dp, Theme2Design.gold, RoundedCornerShape(16.dp))
                            .clickable(role = Role.Button) { onPage(id) }.padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Theme2Art(art, Modifier.size(52.dp))
                            Text(label, color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    } else {
        Theme2FeatureHeader(when(page) {
            "edit" -> "프로필 편집"
            "growth" -> "성장 기록"
            "appearance" -> "칭호·꾸미기"
            else -> "나의 분석"
        }, artwork = when (page) {
            "edit" -> R.drawable.theme2_nav_profile
            "growth" -> R.drawable.theme2_scene_growth
            "appearance" -> R.drawable.theme2_scene_diary
            else -> R.drawable.theme2_scene_archive
        })
        OutlinedButton(onClick = { onPage("summary") }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.cream)) { Text("내 프로필로 돌아가기") }
    }
}
