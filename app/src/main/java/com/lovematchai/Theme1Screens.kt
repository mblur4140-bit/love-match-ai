package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun Theme1TopBar(
    onProfile: () -> Unit,
    onMessages: () -> Unit,
    premiumAvailable: Boolean,
    isAdmin: Boolean,
    soundEnabled: Boolean,
    onSoundToggle: () -> Unit,
    onMenuAction: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Surface(color = Theme1Palette.Surface, shadowElevation = 2.dp) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Theme1Spacing.screen, vertical = Theme1Spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(38.dp).clip(RoundedCornerShape(Theme1Corners.control)).background(Theme1Palette.Primary),
                contentAlignment = Alignment.Center
            ) { Text("L", color = Color.White, fontSize = Theme1TypeScale.title, fontWeight = FontWeight.ExtraBold) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("LOVE MATCH", color = Theme1Palette.Ink, fontSize = Theme1TypeScale.supporting, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                Text("관계를 이해하는 새로운 방식", color = Theme1Palette.InkMuted, fontSize = Theme1TypeScale.label)
            }
            IconButton(onClick = onProfile) {
                Icon(Icons.Outlined.PersonOutline, contentDescription = "프로필", tint = Theme1Palette.Primary)
            }
            IconButton(onClick = onMessages) {
                Icon(Icons.Outlined.MailOutline, contentDescription = "쪽지", tint = Theme1Palette.Primary)
            }
            IconButton(onClick = onSoundToggle) {
                Icon(if (soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                    contentDescription = "소리 설정", tint = Theme1Palette.Primary)
            }
            Box {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Outlined.MoreHoriz, contentDescription = "더 보기", tint = Theme1Palette.Ink)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    (listOf("공지사항", "친구", "가방", "출석", "상대 NBTI", "관계 퀘스트", "회원 탐색", "러브 스토리", "고객 지원", "러브 트레이닝", "관계 기록", "설정") +
                        (if (premiumAvailable) listOf("프리미엄 공간") else emptyList()) +
                        (if (isAdmin) listOf("관리자 메뉴") else emptyList()) + listOf("로그아웃")).forEach { label ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = { expanded = false; onMenuAction(label) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun Theme1BottomNav(
    selectedTab: Int,
    onSelect: (Int) -> Unit
) {
    val navigationStyle = WorldThemeState.navigationStyle
    val navHorizontalInset = when (navigationStyle) { "compact" -> Theme1Spacing.xs; "floating" -> Theme1Spacing.md; else -> Theme1Spacing.sm }
    val navVerticalInset = if (navigationStyle == "compact") Theme1Spacing.xxs else Theme1Spacing.xs
    val navItemShape = when (navigationStyle) {
        "compact" -> RoundedCornerShape(Theme1Corners.control)
        "floating" -> RoundedCornerShape(Theme1Corners.hero)
        else -> RoundedCornerShape(Theme1Corners.card)
    }
    val items = listOf(
        Triple(0, Icons.Outlined.Home, "홈"),
        Triple(1, Icons.Outlined.Psychology, "자기이해"),
        Triple(2, Icons.Outlined.FavoriteBorder, "관계분석"),
        Triple(13, Icons.Outlined.Explore, "인연찾기"),
        Triple(3, Icons.Outlined.PersonOutline, "프로필")
    )
    Surface(
        color = Theme1Palette.Surface,
        shape = if (navigationStyle == "floating") RoundedCornerShape(Theme1Corners.hero) else RoundedCornerShape(0.dp),
        shadowElevation = 10.dp,
        tonalElevation = 2.dp
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = navHorizontalInset, vertical = navVerticalInset),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, icon, label) ->
                val selected = selectedTab == tab
                Column(
                    Modifier.weight(1f).clip(navItemShape)
                        .background(if (selected) Theme1Palette.AccentSoft else Color.Transparent)
                        .clickable { onSelect(tab) }
                        .padding(vertical = navVerticalInset),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(icon, contentDescription = label, tint = if (selected) Theme1Palette.Primary else Theme1Palette.InkMuted, modifier = Modifier.size(21.dp))
                    Text(label, color = if (selected) Theme1Palette.Primary else Theme1Palette.InkMuted, fontSize = Theme1TypeScale.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
internal fun Theme1HomeScreen(
    modifier: Modifier = Modifier,
    onStart: () -> Unit,
    onCompatibility: () -> Unit,
    onFindPartner: () -> Unit,
    onLoveTraining: () -> Unit,
    onJournal: () -> Unit,
    onNotice: () -> Unit,
    onMessages: () -> Unit,
    onInventory: () -> Unit,
    onSettings: () -> Unit
) {
    LazyColumn(
        modifier.fillMaxSize().background(Theme1Palette.Canvas),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = Theme1Spacing.lg, vertical = Theme1Spacing.lg
        ),
        verticalArrangement = Arrangement.spacedBy(Theme1Spacing.lg)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Theme1Spacing.xs)) {
                Text("WELCOME TO LOVE MATCH", color = Theme1Palette.Primary, fontSize = Theme1TypeScale.label, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                Text("나를 이해하고,\n관계를 더 깊이 알아가다", color = Theme1Palette.Ink, fontSize = Theme1TypeScale.headline, lineHeight = (Theme1TypeScale.headline.value * 1.25f).sp, fontWeight = FontWeight.ExtraBold)
                Text("당신의 생각과 마음을 발견하는 여정을 시작해 보세요.", color = Theme1Palette.InkMuted, fontSize = Theme1TypeScale.supporting)
            }
        }
        item {
            Theme1PhotoFeatureCard(
                imageModel = WorldThemeState.asset("home_background")
                    ?: if (WorldThemeState.selectedId == "theme1") R.drawable.world_theme1_game_background else null,
                eyebrow = "YOUR STORY STARTS HERE",
                title = "나를 알아가는 시간",
                description = "CORE DNA부터 나의 관계 성향까지",
                height = 224.dp,
                onClick = onStart
            )
        }
        item {
            Theme1SectionHeading("주요 기능", "각 기능은 독립된 화면에서 이어집니다.")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Theme1Spacing.md)) {
                Theme1FeatureTile("관계 분석", "서로의 성향과 궁합 이해하기", Icons.Outlined.FavoriteBorder, Modifier.weight(1f), onCompatibility)
                Theme1FeatureTile("인연 찾기", "새로운 관계와 연결 탐색", Icons.Outlined.Explore, Modifier.weight(1f), onFindPartner)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Theme1Spacing.md)) {
                Theme1FeatureTile("러브 트레이닝", "대화와 관계 역량 성장", Icons.Outlined.AutoAwesome, Modifier.weight(1f), onLoveTraining)
                Theme1FeatureTile("관계 기록", "소중한 순간과 변화 돌아보기", Icons.Outlined.MenuBook, Modifier.weight(1f), onJournal)
            }
        }
        item {
            Theme1SectionHeading("빠른 메뉴")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Theme1Spacing.sm)) {
                Theme1QuickAction("공지사항", Icons.Outlined.Campaign, Modifier.weight(1f), onNotice)
                Theme1QuickAction("쪽지", Icons.Outlined.MailOutline, Modifier.weight(1f), onMessages)
                Theme1QuickAction("가방", Icons.Outlined.Inventory2, Modifier.weight(1f), onInventory)
                Theme1QuickAction("설정", Icons.Outlined.Settings, Modifier.weight(1f), onSettings)
            }
        }
        item {
            Text("LOVE MATCH · 나와 관계를 이해하는 여정", color = Theme1Palette.InkMuted, fontSize = Theme1TypeScale.supporting, modifier = Modifier.padding(top = Theme1Spacing.xxs))
        }
    }
}

@Composable
private fun Theme1FeatureTile(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(142.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(Theme1Corners.card),
        colors = CardDefaults.cardColors(containerColor = Theme1Palette.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier.fillMaxSize().padding(Theme1Spacing.card),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                Modifier.size(35.dp).clip(CircleShape).background(Theme1Palette.AccentSoft),
                contentAlignment = Alignment.Center
            ) { Icon(icon, contentDescription = title, tint = Theme1Palette.Primary, modifier = Modifier.size(21.dp)) }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Theme1Palette.Ink, fontSize = Theme1TypeScale.body, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(description, color = Theme1Palette.InkMuted, fontSize = Theme1TypeScale.supporting, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun Theme1QuickAction(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier.clip(RoundedCornerShape(Theme1Corners.card)).background(Theme1Palette.Surface)
            .clickable(onClick = onClick).padding(vertical = Theme1Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Theme1Spacing.xs)
    ) {
        Icon(icon, contentDescription = title, tint = Theme1Palette.Primary, modifier = Modifier.size(20.dp))
        Text(title, color = Theme1Palette.Ink, fontSize = Theme1TypeScale.label, fontWeight = FontWeight.SemiBold)
    }
}


@Composable
internal fun Theme1RomanceGardenScreen(
    modifier: Modifier = Modifier,
    onDiscover: () -> Unit,
    onCompatibility: () -> Unit,
    onRomanceScenario: () -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier.fillMaxSize().background(Theme1Palette.Canvas),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = Theme1Spacing.lg, vertical = Theme1Spacing.lg
        ),
        verticalArrangement = Arrangement.spacedBy(Theme1Spacing.lg)
    ) {
        item {
            TextButton(onClick = onBack) {
                Text("‹ 홈으로", color = Theme1Palette.Primary, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ROMANCE GARDEN", color = Theme1Palette.Primary, fontSize = Theme1TypeScale.label, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                Text("관계를 이어가는 공간", color = Theme1Palette.Ink, fontSize = Theme1TypeScale.headline, fontWeight = FontWeight.ExtraBold)
                Text("새로운 인연을 발견하고 서로를 더 깊이 이해해 보세요.", color = Theme1Palette.InkMuted, fontSize = Theme1TypeScale.supporting)
            }
        }
        item {
            Theme1SectionHeading("기존 관계 기능")
        }
        item {
            Theme1FeatureTile("회원 탐색", "새로운 사람과 관계 연결", Icons.Outlined.Explore, Modifier.fillMaxWidth(), onDiscover)
        }
        item {
            Theme1FeatureTile("관계 궁합", "성향과 관계의 조화 알아보기", Icons.Outlined.FavoriteBorder, Modifier.fillMaxWidth(), onCompatibility)
        }
        item {
            Theme1FeatureTile("연애 상황극", "기존 상황별 대화 경험 이어가기", Icons.Outlined.AutoAwesome, Modifier.fillMaxWidth(), onRomanceScenario)
        }
    }
}


@Composable
internal fun Theme1ProfileMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(Theme1Corners.control))
            .background(Theme1Palette.SurfaceMuted).padding(horizontal = Theme1Spacing.sm, vertical = Theme1Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(label, color = Theme1Palette.InkMuted, fontSize = Theme1TypeScale.label)
        Text(value, color = Theme1Palette.Ink, fontSize = Theme1TypeScale.supporting, fontWeight = FontWeight.ExtraBold)
    }
}
