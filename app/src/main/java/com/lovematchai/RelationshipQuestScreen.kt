package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.delay

@Composable
private fun RelationshipQuestThemeMark(index: Int, unlocked: Boolean, completed: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * .34f
        val gold = Color(0xFFD8B979)
        val plum = if (!unlocked) Color(0xFFC9C1D0) else if (completed) Color(0xFFC99A69) else Color(0xFF9D7AB5)
        drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFF2E9F8), Color(0xFFE5D4EF)), c, r * 2.1f), r * 1.65f, c)
        drawCircle(plum.copy(alpha = .20f), r * 1.25f, c)
        drawCircle(plum, r * 1.03f, c, style = Stroke(1.5.dp.toPx()))
        drawCircle(gold.copy(alpha = .9f), r * .78f, c, style = Stroke(1.dp.toPx()))
        for (i in 0..3) {
            val angle = (i * 90f + 45f) * Math.PI.toFloat() / 180f
            drawCircle(gold.copy(alpha = .85f), r * .09f,
                androidx.compose.ui.geometry.Offset(c.x + kotlin.math.cos(angle) * r * 1.38f, c.y + kotlin.math.sin(angle) * r * 1.38f))
        }
        drawCircle(plum, r * if (completed) .25f else .19f, c)
        if (completed) {
            drawLine(Color.White, androidx.compose.ui.geometry.Offset(c.x-r*.12f,c.y), androidx.compose.ui.geometry.Offset(c.x-r*.02f,c.y+r*.11f), 1.5.dp.toPx())
            drawLine(Color.White, androidx.compose.ui.geometry.Offset(c.x-r*.02f,c.y+r*.11f), androidx.compose.ui.geometry.Offset(c.x+r*.17f,c.y-r*.13f), 1.5.dp.toPx())
        } else {
            drawLine(gold, androidx.compose.ui.geometry.Offset(c.x-r*.12f,c.y-r*.12f), androidx.compose.ui.geometry.Offset(c.x+r*.12f,c.y+r*.12f), 1.3.dp.toPx())
            drawLine(gold, androidx.compose.ui.geometry.Offset(c.x+r*.12f,c.y-r*.12f), androidx.compose.ui.geometry.Offset(c.x-r*.12f,c.y+r*.12f), 1.3.dp.toPx())
        }
    }
}

@Composable
private fun RelationshipQuestCrest(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * 0.34f
        drawCircle(Color(0xFFFBF6FF).copy(alpha = 0.12f), radius = r * 1.5f)
        drawCircle(Color(0xFFE8D4F5), radius = r, style = Stroke(2.dp.toPx()))
        drawCircle(Color(0xFFE8C9DE).copy(alpha = 0.8f), radius = r * 0.68f, style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFFFFD99C).copy(alpha = 0.9f), radius = r * 0.12f)
        drawLine(Color(0xFFFFD99C).copy(alpha = 0.75f),
            androidx.compose.ui.geometry.Offset(c.x - r * 1.2f, c.y),
            androidx.compose.ui.geometry.Offset(c.x + r * 1.2f, c.y), 1.dp.toPx())
        drawLine(Color(0xFFD9C5ED).copy(alpha = 0.7f),
            androidx.compose.ui.geometry.Offset(c.x, c.y - r * 1.2f),
            androidx.compose.ui.geometry.Offset(c.x, c.y + r * 1.2f), 1.dp.toPx())
    }
}

@Composable
internal fun RelationshipQuestScreen(accessToken:String,modifier:Modifier=Modifier,onBack:()->Unit,onGuessOther:()->Unit,initialRealm:String="all") {
    val context=LocalContext.current
    val theme2Romance = Theme2Design.active && initialRealm == "romantic"
    val panelSurface = if (theme2Romance) Color(0xFFFFFCFF) else Color(0xFF403A59)
    val panelInk = if (theme2Romance) Theme2Design.palette.ink else Color(0xFFFFF9FF)
    val panelMuted = if (theme2Romance) Theme2Design.palette.muted else Color(0xFFE8DDF0)
    var realm by rememberSaveable { mutableStateOf(initialRealm) }
    var activeId by rememberSaveable { mutableStateOf("") }
    var answer by rememberSaveable { mutableIntStateOf(-1) }
    var followUpAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var selectedEpisode by rememberSaveable { mutableIntStateOf(if(initialRealm=="romantic") 0 else -1) }
    var selectedDatePlace by rememberSaveable { mutableStateOf("별빛 카페") }
    var progress by remember(accessToken) { mutableStateOf(CharacterQuestProgressStore.load(context,accessToken)) }
    var sharedAppearance by remember(accessToken) { mutableStateOf(SharedCharacterAppearance()) }
    LaunchedEffect(accessToken) {
        context.profileDataStore.data.collect { prefs ->
            sharedAppearance = SharedCharacterAppearance(
                avatarGender = prefs[ProfileAvatarGenderKey] ?: "female",
                avatarStyle = prefs[ProfileAvatarStyleKey]?.toIntOrNull() ?: 0,
                photoUri = prefs[ProfilePhotoUriKey],
                equippedAppearance = prefs[EquippedAppearanceKey].orEmpty(),
                outfit = prefs[EquippedOutfitKey].orEmpty(),
                hairstyle = prefs[EquippedHairKey].orEmpty(),
                hat = prefs[EquippedHatKey].orEmpty(),
                accessory = prefs[EquippedAccessoryKey].orEmpty(),
                wings = prefs[EquippedWingsKey].orEmpty(),
                aura = prefs[EquippedAuraKey].orEmpty()
            )
        }
    }
    LaunchedEffect(accessToken) { while(true) { delay(30_000L); progress=CharacterQuestProgressStore.load(context,accessToken) } }
    var rewardNotice by rememberSaveable { mutableStateOf<String?>(null) }
    val tabs=if(initialRealm=="romantic") listOf("romantic" to "연인의 성") else listOf("all" to "모든 세계","romantic" to "연인의 성","friendship" to "우정의 숲","workplace" to "일의 탑","family" to "가족의 정원")
    val romanceEpisodes = listOf(
        Triple("EPISODE 1 · 설레는 첫 만남","첫인사와 서로 알아가기", listOf("rom_09","rom_10")),
        Triple("EPISODE 2 · 두근두근 첫 데이트","함께 정하는 약속과 작은 배려", listOf("rom_11","rom_12")),
        Triple("EPISODE 3 · 우리만의 기념일","기대와 마음을 나누는 시간", listOf("rom_13","rom_14")),
        Triple("EPISODE 4 · 갈등을 넘어 화해로","상처를 돌보고 신뢰를 다시 쌓기", listOf("rom_15","rom_16"))
    )
    val allQuests=remember { RelationshipQuestBook.allQuests }
    val q=allQuests.firstOrNull{it.id==activeId}
    if(rewardNotice!=null) AlertDialog(
        onDismissRequest={rewardNotice=null},
        containerColor=if (theme2Romance) Color(0xFFFFFCFF) else Color(0xFF2B3F51),
        title={Text("✨ 모험 보상 획득!",color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFFFD99C),fontWeight=FontWeight.ExtraBold)},
        text={Text(rewardNotice.orEmpty(),color=if (theme2Romance) Theme2Design.palette.ink else Color.White,lineHeight=23.sp)},
        confirmButton={TextButton(onClick={rewardNotice=null}){Text("계속 모험하기",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontWeight=FontWeight.Bold)}}
    )
    Box(
        modifier.fillMaxSize().background(
            Brush.verticalGradient(if (theme2Romance) listOf(Theme2Design.palette.background, Theme2Design.palette.surfaceSoft, Theme2Design.palette.background) else listOf(Color(0xFF182B3C), Color(0xFF263B4A), Color(0xFF354B4A), Color(0xFF263747)))
        )
    ) {
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item {
            Row(
                (if (theme2Romance) Modifier.fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFFF2E8F8), Color(0xFFFFF5F8))),
                        RoundedCornerShape(22.dp)
                    ).padding(horizontal = 12.dp, vertical = 10.dp)
                else Modifier.fillMaxWidth()),
                verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(10.dp)
            ){
                Surface(shape=RoundedCornerShape(50),color=if (theme2Romance) Color(0xFFE9DDF2) else Color(0xFF806A8C),border=BorderStroke(2.dp,if (theme2Romance) Color(0xFFD2B7E2) else Color(0xFFFFD99C)),modifier=Modifier.size(58.dp)){
                    SharedCharacterAvatar(
                        avatarGender = sharedAppearance.avatarGender,
                        avatarStyle = sharedAppearance.avatarStyle,
                        photoUri = sharedAppearance.photoUri,
                        equippedAppearance = sharedAppearance.equippedAppearance,
                        outfit = sharedAppearance.outfit, hairstyle = sharedAppearance.hairstyle,
                        hat = sharedAppearance.hat, accessory = sharedAppearance.accessory,
                        wings = sharedAppearance.wings, aura = sharedAppearance.aura,
                        modifier = Modifier.fillMaxSize().padding(3.dp),
                        fontSize = 29.sp
                    )
                }
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
                    Text("모험가 · Lv.${progress.totalXp/300+1}",color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)){
                        Text("HP",color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFFFD99C),fontSize=11.sp,fontWeight=FontWeight.Black)
                        Row(horizontalArrangement=Arrangement.spacedBy(2.dp)){
                            repeat(3){index->Text(if(index<progress.hp)"♥" else "♡",color=if(index<progress.hp)Color(0xFFFF6B78)else Color(0xFF82909A),fontSize=15.sp,fontWeight=FontWeight.ExtraBold)}
                        }
                        Text("${progress.hp}/3",color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFFFE4B0),fontSize=11.sp,fontWeight=FontWeight.Bold)
                    }
                    if(progress.hp<3) { val mins=(progress.hpRecoveryRemainingMs/60000L).toInt(); val secs=((progress.hpRecoveryRemainingMs%60000L)/1000L).toInt(); Text("다음 HP 회복까지 %02d:%02d".format(mins,secs),color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFFFC0C6),fontSize=11.sp,fontWeight=FontWeight.Medium) } else Text("생명력 충만",color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFBFE3C0),fontSize=11.sp)
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                        Text("XP",color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFFFD99C),fontSize=11.sp,fontWeight=FontWeight.Black)
                        Box(Modifier.weight(1f).height(6.dp).padding(end=2.dp)){
                            Surface(Modifier.fillMaxSize(),color=if (theme2Romance) Color(0xFFE8DDED) else Color(0xFF526575),shape=RoundedCornerShape(8.dp)){} 
                            Surface(Modifier.fillMaxWidth((progress.totalXp%300)/300f).fillMaxHeight(),color=if (theme2Romance) Color(0xFFD4B5DC) else Color(0xFFFFD16D),shape=RoundedCornerShape(8.dp)){} 
                        }
                        Text("${progress.totalXp%300}/300",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD5E0E8),fontSize=11.sp)
                    }
                }
                Column(horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(3.dp)){
                    TextButton(onClick=onBack,contentPadding=PaddingValues(horizontal=7.dp,vertical=2.dp)){Text("‹ 로비",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFE4B0),fontSize=11.sp)}
                    Text("✦ ${progress.totalXp} XP",color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFFFE4B0),fontSize=11.sp,fontWeight=FontWeight.Bold)
                    Text("${progress.completedQuestIds.size}/${allQuests.size} 완료",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD5E0E8),fontSize=11.sp)
                }
            }
            Card(
                colors=CardDefaults.cardColors(containerColor=if (theme2Romance) Color(0xFFFFFCFF) else panelSurface),
                border=BorderStroke(if (theme2Romance) 1.2.dp else 1.dp,if (theme2Romance) Color(0xFFE5D7EF) else Color(0xFFD9C5ED)),
                shape=RoundedCornerShape(26.dp),
                elevation=CardDefaults.cardElevation(defaultElevation=if (theme2Romance) 4.dp else 0.dp)
            ){Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(13.dp)){RelationshipQuestCrest(Modifier.size(78.dp));Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){Text(if(initialRealm=="romantic") "ROMANCE STORY · SEASON 1" else "RELATIONSHIP ADVENTURE",color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFFFD99C),fontSize=10.sp,fontWeight=FontWeight.Black);Text(if(initialRealm=="romantic") "연인 시나리오" else "관계 탐험 RPG",color=panelInk,fontSize=22.sp,fontWeight=FontWeight.ExtraBold);Text("마음과 선택이 이어지는 작은 모험",color=panelMuted,fontSize=12.sp)}};Text(if(initialRealm=="romantic") "첫 만남부터 서운함과 화해까지, 선택을 통해 서로의 마음을 이해하는 이야기를 경험해요." else "사실을 살피고 마음을 이해하며 서로의 경계를 존중하는 선택을 연습해요.",color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFF0EAF5),fontSize=12.sp,lineHeight=19.sp);Surface(color=if (theme2Romance) Theme2Design.palette.primarySoft else Color(0xFF554B70),shape=RoundedCornerShape(12.dp)){Text("최초 완료 60 XP  ·  성찰적인 선택 +20 XP  ·  반복 보상 없음",Modifier.padding(horizontal=11.dp,vertical=8.dp),color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFE5B5),fontSize=10.sp,fontWeight=FontWeight.SemiBold)}}}
            if(progress.hp==0) Text("생명력이 모두 소진됐어요. 30분마다 HP가 자동 회복되니 잠시 기다려 주세요.",color=if (theme2Romance) Color(0xFFAD5874) else Color(0xFFFFB8BE),fontSize=11.sp,fontWeight=FontWeight.Bold)
        }
        item {Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)){tabs.forEach{(id,label)->FilterChip(selected=realm==id,onClick={realm=id;activeId="";answer=-1;followUpAnswer=-1;selectedEpisode=if(id=="romantic") 0 else -1},label={Text(label,fontSize=11.sp)})}}}
        if(initialRealm=="romantic" && realm=="romantic") item {
            Card(colors=CardDefaults.cardColors(containerColor=if (theme2Romance) Color(0xFFFFFCFF) else Color(0xFF342F4D)),border=BorderStroke(1.dp,if (theme2Romance) Theme2Design.palette.outline else Color(0xFFFFD99C)),shape=RoundedCornerShape(20.dp),elevation=CardDefaults.cardElevation(defaultElevation=if (theme2Romance) 2.dp else 0.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    Text(if (theme2Romance) "OUR STORY · 함께 걷는 두 사람" else "💞 OUR STORY · 함께 걷는 두 사람",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFE5B5),fontSize=13.sp,fontWeight=FontWeight.ExtraBold)
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        Surface(shape=RoundedCornerShape(50),color=if (theme2Romance) Color(0xFFF0E7F8) else Color(0xFF806A8C),border=BorderStroke(1.dp,if (theme2Romance) Color(0xFFD8C3E8) else Color(0xFFFFD99C)),modifier=Modifier.size(54.dp)) {
                            SharedCharacterAvatar(
                                avatarGender=sharedAppearance.avatarGender,
                                avatarStyle=sharedAppearance.avatarStyle,
                                photoUri=sharedAppearance.photoUri,
                                equippedAppearance=sharedAppearance.equippedAppearance,
                                outfit=sharedAppearance.outfit, hairstyle=sharedAppearance.hairstyle,
                                hat=sharedAppearance.hat, accessory=sharedAppearance.accessory,
                                wings=sharedAppearance.wings, aura=sharedAppearance.aura,
                                modifier=Modifier.fillMaxSize().padding(2.dp), fontSize=29.sp
                            )
                        }
                        Text("♥",color=Color(0xFFFF8EA5),fontSize=18.sp)
                        Surface(shape=RoundedCornerShape(50),color=if (theme2Romance) Color(0xFFF0E7F8) else Color(0xFF806A8C),border=BorderStroke(1.dp,if (theme2Romance) Color(0xFFD8C3E8) else Color(0xFFFFD99C)),modifier=Modifier.size(54.dp)) { Box(contentAlignment=Alignment.Center){Text("👩‍🚀",fontSize=29.sp)} }
                        Column(Modifier.weight(1f)) {
                            Text("우리의 관계 여정",color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontWeight=FontWeight.Bold,fontSize=12.sp)
                            Text("서로를 알아가며 함께 성장해요",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD5E0E8),fontSize=11.sp)
                        }
                    }
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("마음의 온도",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFE5B5),fontSize=11.sp,fontWeight=FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        LinearProgressIndicator(progress={progress.romanceAffinity.coerceIn(0,100)/100f},modifier=Modifier.weight(1f).height(6.dp),color=if (theme2Romance) Color(0xFFD68BAE) else Color(0xFFFF91AD),trackColor=if (theme2Romance) Color(0xFFE8DDED) else Color(0xFF596174))
                        Text(" ${progress.romanceAffinity}/100",color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold)
                    }
                    Text("오늘의 데이트 장소를 골라보세요",color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold)
                    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                        listOf("별빛 카페","장미 정원","바닷가 산책","작은 서점").forEach { place ->
                            FilterChip(selected=selectedDatePlace==place,onClick={selectedDatePlace=place},label={Text(place,fontSize=11.sp)})
                        }
                    }
                    Text(when(selectedDatePlace) {
                        "별빛 카페" -> "은은한 조명 아래 따뜻한 차를 마시며 천천히 대화를 나눠요."
                        "장미 정원" -> "꽃길을 함께 걸으며 서로 좋아하는 풍경을 이야기해요."
                        "바닷가 산책" -> "파도 소리를 들으며 서두르지 않고 마음을 나눠요."
                        else -> "책장을 함께 둘러보며 취향과 관심사를 발견해요."
                    },color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD5E0E8),fontSize=11.sp,lineHeight=16.sp)
                }
            }
        }
        if(initialRealm=="romantic" && realm=="romantic" && activeId.isBlank()) item {
            Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Text(if (theme2Romance) "LOVE STORY · 시즌 1" else "💗 LOVE STORY · 시즌 1",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                Text("이야기를 완료하면 다음 에피소드가 열려요.",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD5E0E8),fontSize=11.sp)
                romanceEpisodes.forEachIndexed { index, episode ->
                    val doneCount=episode.third.count { it in progress.completedQuestIds }
                    val unlocked=index==0 || romanceEpisodes[index-1].third.all { it in progress.completedQuestIds }
                    Surface(
                        Modifier.fillMaxWidth().clickable(enabled=unlocked) { selectedEpisode=index },
                        color=if (theme2Romance) { if (selectedEpisode==index) Color(0xFFF0E5F7) else Color(0xFFFFFCFF) } else if(selectedEpisode==index)Color(0xFF66516D) else Color(0xFF2B3F51),
                        shape=RoundedCornerShape(if (theme2Romance) 21.dp else 15.dp),
                        border=BorderStroke(1.dp,if (theme2Romance) { if (!unlocked) Color(0xFFD8D0DD) else if (selectedEpisode==index) Theme2Design.palette.primary else Color(0xFFE6D9ED) } else if(!unlocked)Color(0xFF66727A) else if(selectedEpisode==index)Color(0xFFFFD99C) else Color(0xFF9C8298))
                    ) {
                        Column(Modifier.padding(13.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                if (theme2Romance) RelationshipQuestThemeMark(index, unlocked, doneCount==2, Modifier.size(42.dp))
                                else Text(if(!unlocked)"🔒" else if(doneCount==2)"🏆" else "🌸",fontSize=17.sp)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(episode.first,color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontSize=11.sp,fontWeight=FontWeight.ExtraBold)
                                    Text(episode.second,color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD5E0E8),fontSize=11.sp)
                                }
                                Text(if(!unlocked)"잠김" else "$doneCount/2",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontSize=11.sp,fontWeight=FontWeight.Bold)
                            }
                            if(unlocked) {
                                LinearProgressIndicator(progress={doneCount/2f},modifier=Modifier.fillMaxWidth().height(4.dp),color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD16D),trackColor=if (theme2Romance) Color(0xFFE8DDED) else Color(0xFF526575))
                                if(selectedEpisode==index) Text("선택한 에피소드 · 아래 이야기에서 모험을 시작하세요.",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFE5B5),fontSize=11.sp)
                            } else Text("이전 에피소드를 모두 완료하면 열립니다.",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFADB9C0),fontSize=11.sp)
                        }
                    }
                }
                Divider(color=if (theme2Romance) Theme2Design.palette.outline else Color(0xFF766783))
                Text(if (theme2Romance) "AFFINITY MOMENTS · 호감도 특별 장면" else "✨ 호감도 특별 장면",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFE5B5),fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                listOf(20 to "첫 번째 마음의 약속",40 to "둘만의 비밀 장소",60 to "별빛 아래 특별한 고백",80 to "영원히 기억할 기념일").forEach { (required,title) ->
                    val opened=progress.romanceAffinity>=required
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        if (theme2Romance) RelationshipQuestThemeMark(required/20, opened, opened, Modifier.size(34.dp)) else Text(if(opened)"🌟" else "🔒",fontSize=15.sp)
                        Column(Modifier.weight(1f)) {
                            Text(title,color=if (theme2Romance) Theme2Design.palette.ink else if(opened)Color(0xFFFFE5B5) else Color(0xFFADB9C0),fontSize=11.sp,fontWeight=FontWeight.Bold)
                            Text("호감도 " + required + " 달성 · " + if(opened) "해금 완료" else "현재 " + progress.romanceAffinity + "/" + required,color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD5E0E8),fontSize=11.sp)
                            if(opened) Text(when(required) {
                                20 -> "두 사람은 서로의 작은 취향을 기억하기로 약속했어요."
                                40 -> "둘만 아는 아지트가 생겼어요. 다음 만남이 기다려집니다."
                                60 -> "별빛 아래 진심을 나누며 한층 가까워졌어요."
                                else -> "함께한 시간을 돌아보며 특별한 기념일을 만들었어요."
                            },color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFFFE5B5),fontSize=11.sp,lineHeight=14.sp)
                        }
                        if(opened) Text("+30 XP 획득",color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFBFE3C0),fontSize=11.sp,fontWeight=FontWeight.Bold)
                    }
                }
                Text("특별 장면은 호감도 기준을 처음 달성할 때 열리고, 보너스 경험치는 한 번만 지급돼요.",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD5E0E8),fontSize=11.sp)
            }
        }
        if(q!=null)item {
            Card(colors=CardDefaults.cardColors(containerColor=if (theme2Romance) Color(0xFFFFFCFF) else Color(0xFF354C5C)),border=BorderStroke(1.dp,if (theme2Romance) Theme2Design.palette.outline else Color(0xFFFFD99C)),shape=RoundedCornerShape(if (theme2Romance) 25.dp else 20.dp),elevation=CardDefaults.cardElevation(defaultElevation=if (theme2Romance) 3.dp else 0.dp)){Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text("${q.label} · ${q.title}",color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFFFE5B5),fontSize=17.sp,fontWeight=FontWeight.ExtraBold);Text("CHAPTER ${q.chapterOrder} · ${q.chapter}   ${"★".repeat(q.difficulty)}",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontSize=11.sp,fontWeight=FontWeight.Bold);Text(q.scene,color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontSize=14.sp)
                val alreadyDone=q.id in progress.completedQuestIds
                q.options.forEachIndexed{i,opt->Surface(Modifier.fillMaxWidth().clickable{if(!alreadyDone){answer=i;followUpAnswer=-1}},color=if (theme2Romance) { if(answer==i) Color(0xFFF0E5F7) else Color(0xFFFFFEFF) } else if(answer==i)Color(0xFF84684C)else Color(0xFF263A49),shape=RoundedCornerShape(if (theme2Romance) 16.dp else 12.dp),border=BorderStroke(1.dp,if (theme2Romance && answer==i) Theme2Design.palette.primary else if (theme2Romance) Theme2Design.palette.outline else Color(0xFF7891A1))){Text(opt,Modifier.padding(12.dp),color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontSize=12.sp)}}
                if(alreadyDone){Divider();Text("이미 완료한 이야기예요 · ${q.attributeLabel} 기록 반영 완료",color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFBFE3C0),fontWeight=FontWeight.Bold,fontSize=11.sp);if(answer>=0){q.choiceReflections.getOrNull(answer)?.let{Text("선택 해설",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontWeight=FontWeight.Bold,fontSize=12.sp);Text(it,color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFE0E9DE),fontSize=12.sp)};q.practicalSteps.getOrNull(answer)?.let{Text("생활 속 실천",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontWeight=FontWeight.Bold,fontSize=12.sp);Text(it,color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFE0E9DE),fontSize=12.sp)}};Text(q.wisdom,color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFE0E9DE),fontSize=12.sp)}
                else if(answer>=0){Divider();Text(if(answer==q.unsureOption)"모르는 상황은 성향 점수에서 제외돼요." else "첫 선택에 따라 다음 장면이 달라집니다.",color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFFFD99C),fontWeight=FontWeight.Bold,fontSize=11.sp)
                    val branchTitle = when(answer) {
                        0 -> "상대의 반응이 조심스러워요"
                        1 -> "상대가 마음을 열기 시작해요"
                        2 -> "대화에 작은 긴장이 생겼어요"
                        else -> "아직 마음을 정하지 못했어요"
                    }
                    val placeMood = when(selectedDatePlace) {
                        "별빛 카페" -> "따뜻한 차가 놓인 별빛 카페에서 "
                        "장미 정원" -> "장미가 핀 정원 길에서 "
                        "바닷가 산책" -> "파도 소리가 들리는 바닷가에서 "
                        else -> "조용한 서점에서 "
                    }
                    val branchScene = placeMood + when(answer) {
                        0 -> "상대는 당신의 말에서 의도를 확인하려 합니다. 지금은 판단보다 서로의 생각을 확인할 기회예요."
                        1 -> "상대가 자신의 사정을 조금씩 이야기합니다. 서로의 입장을 듣고 다음 약속을 함께 정할 수 있어요."
                        2 -> "상대도 부담을 느낀 듯 잠시 말을 멈춥니다. 속도를 늦추고 안전한 대화의 조건을 다시 살펴보세요."
                        else -> "상대도 서두르지 않아도 된다고 말합니다. 정보가 더 모일 때까지 선택을 미뤄도 괜찮아요."
                    }
                    Text("✦ NEXT SCENE · $branchTitle",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontSize=13.sp,fontWeight=FontWeight.ExtraBold)
                    Text(branchScene,color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFE0E9DE),fontSize=12.sp,lineHeight=19.sp)
                    Text("다음 장면에서 어떻게 이어갈까요?",color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold)
                    val followUps = listOf("상대의 이야기를 먼저 듣는다","내 마음과 바라는 점을 차분히 전한다","잠시 생각할 시간을 갖고 다시 이야기한다")
                    followUps.forEachIndexed { index, label ->
                        Surface(Modifier.fillMaxWidth().clickable { followUpAnswer=index },color=if (theme2Romance) { if(followUpAnswer==index) Color(0xFFF0E5F7) else Color(0xFFFFFEFF) } else if(followUpAnswer==index)Color(0xFF84684C)else Color(0xFF263A49),shape=RoundedCornerShape(if (theme2Romance) 15.dp else 11.dp),border=BorderStroke(1.dp,if (theme2Romance && followUpAnswer==index) Theme2Design.palette.primary else if (theme2Romance) Theme2Design.palette.outline else if(followUpAnswer==index)Color(0xFFFFD99C)else Color(0xFF7891A1))) {
                            Text(label,Modifier.padding(11.dp),color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontSize=11.sp)
                        }
                    }
                    if(followUpAnswer>=0) Text(
                        when(followUpAnswer) {
                            0 -> "상대의 관점을 충분히 듣고 이해한 뒤 내 생각을 나누면 대화가 더 안전해질 수 있어요."
                            1 -> "비난보다 구체적인 상황과 감정을 중심으로 말하면 서로의 필요를 확인하기 좋아요."
                            else -> "휴식이 필요하다면 다시 이야기할 시점도 함께 정해 불확실성을 줄여 보세요."
                        },color=if (theme2Romance) Theme2Design.palette.secondaryInk else Color(0xFFFFE5B5),fontSize=11.sp,lineHeight=17.sp
                    )
                    Button(onClick={
                    val before=progress
                    val affinityGain=if(q.realm=="romantic" && answer!=q.unsureOption) if(q.thoughtfulOption>=0 && answer==q.thoughtfulOption) 8 else 2 else 0
                    val storyBonusXp=if(affinityGain>0) affinityGain*2 else 0
                    val gainedXp=60+(if(q.thoughtfulOption>=0 && answer==q.thoughtfulOption)20 else 0)+storyBonusXp
                    val oldCharacterLevel=before.totalXp/300+1
                    val oldAttributeLevel=(before.attributePoints[q.attribute]?:0)+1
                    val healthDamage=if(answer in q.healthRiskOptions && answer!=q.unsureOption)1 else 0
                    progress=CharacterQuestProgressStore.complete(context,accessToken,q.id,q.realm,q.attribute,q.thoughtfulOption>=0 && answer==q.thoughtfulOption,answer!=q.unsureOption,answer,healthDamage,storyBonusXp,affinityGain)
                    val actualGainedXp=progress.totalXp-before.totalXp
                    val milestoneReward=actualGainedXp-gainedXp
                    val newCharacterLevel=progress.totalXp/300+1
                    val newAttributeLevel=(progress.attributePoints[q.attribute]?:0)+1
                    rewardNotice=buildString {
                        append("퀘스트 보상 +$gainedXp XP")
                        if(milestoneReward>0) append("\n🌟 호감도 특별 장면 해금 보너스 +$milestoneReward XP")
                        if(affinityGain>0) append("\n💗 스토리 호감도 +$affinityGain · 성장 보너스 +$storyBonusXp XP")
                        if(healthDamage>0) append("\\n💔 위험한 선택으로 HP 1 감소 · 현재 ${progress.hp}/3")
                        else append("\\n♥ HP 피해 없음")
                        if(newCharacterLevel>oldCharacterLevel) append("\n✨ 모험가 레벨 업! Lv.$oldCharacterLevel → Lv.$newCharacterLevel")
                        if(answer!=q.unsureOption) {
                            append("\n⭐ ${q.attributeLabel} +1")
                            if(newAttributeLevel>oldAttributeLevel) append("\n능력치 레벨 업! Lv.$oldAttributeLevel → Lv.$newAttributeLevel")
                        } else append("\n‘잘 모르겠어요’ 응답은 능력치 숙련 기록에 반영하지 않았어요.")
                    }
                },modifier=Modifier.fillMaxWidth(),enabled=progress.hp>0 && followUpAnswer>=0){Text("이야기 마무리 · 모험 기록 저장")};Text("선택을 확정하기 전에는 경험치와 능력치가 변경되지 않아요.",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFBFCFD8),fontSize=11.sp);q.choiceReflections.getOrNull(answer)?.let{Text("선택 해설",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontWeight=FontWeight.Bold,fontSize=12.sp);Text(it,color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFE0E9DE),fontSize=12.sp)};q.practicalSteps.getOrNull(answer)?.let{Text("생활 속 실천",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontWeight=FontWeight.Bold,fontSize=12.sp);Text(it,color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFE0E9DE),fontSize=12.sp)};Text(q.wisdom,color=if (theme2Romance) Theme2Design.palette.ink else Color(0xFFE0E9DE),fontSize=12.sp)}
                if(progress.hp==0) Text("HP가 0이면 자동 회복될 때까지 새로운 선택을 확정할 수 없어요.",color=if (theme2Romance) MaterialTheme.colorScheme.error else Color(0xFFFFB8BE),fontSize=11.sp,fontWeight=FontWeight.Bold)
                Text("모든 상황에 정답 하나가 있는 것은 아니에요. 맥락·안전·동의가 중요합니다. ‘잘 모르겠어요’는 HP를 잃지 않아요.",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFBFCFD8),fontSize=11.sp)
                TextButton(onClick={activeId="";answer=-1;followUpAnswer=-1}){Text("퀘스트 목록으로",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFE4B0))}
            }}
        } else items(allQuests.filter{quest -> (realm=="all"||quest.realm==realm) && (initialRealm!="romantic" || realm!="romantic" || selectedEpisode<0 || quest.id in romanceEpisodes[selectedEpisode].third)}){quest->
            val done=quest.id in progress.completedQuestIds
            Surface(Modifier.fillMaxWidth().clickable{activeId=quest.id;answer=progress.selectedAnswers[quest.id] ?: -1},color=if (theme2Romance) Color(0xFFFFFCFF) else Color(0xFF2B3F51),shape=RoundedCornerShape(if (theme2Romance) 19.dp else 16.dp),border=BorderStroke(1.dp,if (theme2Romance) Theme2Design.palette.outline else if(done)Color(0xFF8BBF8D)else Color(0xFFB99B70))){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){if (theme2Romance) RelationshipQuestThemeMark(quest.chapterOrder, true, done, Modifier.size(38.dp)) else Text(if (done) "📜" else "✨",fontSize=23.sp);Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text("${quest.label} · ${quest.title}",color=if (theme2Romance) Theme2Design.palette.ink else Color.White,fontSize=13.sp,fontWeight=FontWeight.Bold);Text("${quest.chapter} · 난이도 ${quest.difficulty}/3 · ${quest.attributeLabel}",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD4E2D7),fontSize=11.sp);Text("${if (done) "완료" else "새 이야기"} · CHAPTER ${quest.chapterOrder}",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontSize=11.sp)};Text(if (done) "완료 ✓" else "탐험 ›",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C),fontSize=11.sp)}}
        }
        item{
            Card(
                modifier=Modifier.fillMaxWidth(),
                colors=CardDefaults.cardColors(containerColor=if (theme2Romance) Color(0xFFFFFCFF) else Color(0xFF344C5C)),
                border=BorderStroke(1.dp,if (theme2Romance) Theme2Design.palette.outline else Color(0xFFFFD99C)),
                shape=RoundedCornerShape(if (theme2Romance) 22.dp else 18.dp),
                elevation=CardDefaults.cardElevation(defaultElevation=if (theme2Romance) 2.dp else 0.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(13.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Text(if (theme2Romance) "REFLECTION NOTE · 관계 탐험가의 관찰 노트" else "🔭 관계 탐험가의 관찰 노트",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFE5B5),fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                    Text("상대에 대해 확신이 없을 땐 추측을 멈춰도 괜찮아요. ‘잘 모르겠어요’는 성향 판단에서 제외됩니다.",color=if (theme2Romance) Theme2Design.palette.muted else Color(0xFFD5E0E8),fontSize=11.sp,lineHeight=16.sp)
                    OutlinedButton(onClick=onGuessOther,modifier=Modifier.fillMaxWidth(),border=BorderStroke(1.dp,if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFD99C))) {
                        Text("다른 사람의 NBTI 추측 검사",color=if (theme2Romance) Theme2Design.palette.primary else Color(0xFFFFE4B0))
                    }
                }
            }
        }
    }
    }
}
