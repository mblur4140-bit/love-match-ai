package com.lovematchai

import android.content.Context
import android.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class RomanceJournalEntry(val id:String,val date:String,val mood:String,val title:String,val body:String)

private object RomanceJournalStore {
    private fun key(token:String):String {
        val subject=runCatching {
            val payload=token.split(".").getOrNull(1)?:error("JWT")
            val decoded=Base64.decode(payload,Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            JSONObject(String(decoded,Charsets.UTF_8)).optString("sub")
        }.getOrDefault("").ifBlank { "local_guest" }
        val hash=MessageDigest.getInstance("SHA-256").digest(subject.toByteArray()).take(12).joinToString("") { "%02x".format(it) }
        return "romance_journal_$hash"
    }
    fun load(context:Context,token:String):List<RomanceJournalEntry> {
        val raw=context.getSharedPreferences("love_match_romance_journal",Context.MODE_PRIVATE).getString(key(token),"[]")?:"[]"
        return runCatching {
            val a=JSONArray(raw)
            (0 until a.length()).mapNotNull { i ->
                val o=a.optJSONObject(i)?:return@mapNotNull null
                RomanceJournalEntry(o.optString("id"),o.optString("date"),o.optString("mood"),o.optString("title"),o.optString("body"))
            }.sortedByDescending { it.id }
        }.getOrDefault(emptyList())
    }
    fun save(context:Context,token:String,entries:List<RomanceJournalEntry>) {
        val a=JSONArray()
        entries.forEach { e -> a.put(JSONObject().put("id",e.id).put("date",e.date).put("mood",e.mood).put("title",e.title).put("body",e.body)) }
        context.getSharedPreferences("love_match_romance_journal",Context.MODE_PRIVATE).edit().putString(key(token),a.toString()).apply()
    }
}

@Composable
private fun Theme2JournalEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * .31f
        val gold = Color(0xFFD8B979)
        val plum = Color(0xFF9A7AB8)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFFEFF), Color(0xFFECE0F5), Color(0xFFD6C0E8)), c, r * 2.1f), r * 1.75f, c)
        drawCircle(Color.White.copy(alpha = .9f), r * 1.34f, c, style = Stroke(1.4.dp.toPx()))
        drawCircle(gold.copy(alpha = .75f), r * 1.08f, c, style = Stroke(1.dp.toPx()))
        val book = Path().apply {
            moveTo(c.x, c.y - r * .48f)
            cubicTo(c.x - r * .48f, c.y - r * .66f, c.x - r * .72f, c.y - r * .42f, c.x - r * .68f, c.y + r * .42f)
            cubicTo(c.x - r * .38f, c.y + r * .27f, c.x - r * .16f, c.y + r * .38f, c.x, c.y + r * .56f)
            cubicTo(c.x + r * .16f, c.y + r * .38f, c.x + r * .38f, c.y + r * .27f, c.x + r * .68f, c.y + r * .42f)
            cubicTo(c.x + r * .72f, c.y - r * .42f, c.x + r * .48f, c.y - r * .66f, c.x, c.y - r * .48f)
            close()
        }
        drawPath(book, Color(0xFFFFFCF7))
        drawPath(book, plum, style = Stroke(1.8.dp.toPx()))
        drawLine(gold, Offset(c.x, c.y - r * .43f), Offset(c.x, c.y + r * .49f), 1.5.dp.toPx())
        drawLine(plum.copy(alpha = .55f), Offset(c.x - r * .47f, c.y - r * .12f), Offset(c.x - r * .14f, c.y - r * .04f), 1.dp.toPx())
        drawLine(plum.copy(alpha = .55f), Offset(c.x + r * .14f, c.y - r * .04f), Offset(c.x + r * .47f, c.y - r * .12f), 1.dp.toPx())
        drawCircle(gold, r * .075f, Offset(c.x + r * .83f, c.y - r * .77f))
        drawCircle(Color.White, r * .055f, Offset(c.x - r * .91f, c.y + r * .58f))
    }
}
@Composable
internal fun RomanceJournalScreen(accessToken:String,modifier:Modifier=Modifier,onBack:()->Unit,onOpenReports:()->Unit) {
    val context=androidx.compose.ui.platform.LocalContext.current
    var entries by remember(accessToken) { mutableStateOf(RomanceJournalStore.load(context,accessToken)) }
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var mood by rememberSaveable { mutableStateOf("설렘") }
    var deletingId by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf("") }
    val moods=listOf("설렘","행복","고마움","고민","서운함","배움")
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Theme2Design.palette.background, Theme2Design.palette.surfaceSoft, Theme2Design.palette.background)))) {
        LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            item {
                Row(Modifier.fillMaxWidth()) {
                    TextButton(onClick=onBack) { Text("‹ 로맨스 가든",color=Theme2Design.palette.primary,fontWeight=FontWeight.Bold) }
                    Spacer(Modifier.weight(1f))
                    Text("나의 사랑 이야기",Modifier.padding(top=14.dp),color=Theme2Design.palette.secondaryInk,fontSize=11.sp,fontWeight=FontWeight.Black)
                }
                Card(colors=CardDefaults.cardColors(containerColor=if (Theme2Design.active) Color(0xFFFFFCFF) else Theme2Design.palette.surface),border=androidx.compose.foundation.BorderStroke(1.dp,if (Theme2Design.active) Color(0xFFE5D8EF) else Theme2Design.palette.outline),shape=RoundedCornerShape(24.dp),elevation=CardDefaults.cardElevation(defaultElevation=if (Theme2Design.active) 3.dp else 0.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally) {
                        if (Theme2Design.active) {
                            Surface(color=Color(0xFFF5EDF9),shape=RoundedCornerShape(50)) {
                                Text("소중한 기록 모음",Modifier.padding(horizontal=12.dp,vertical=6.dp),color=Theme2Design.palette.secondaryInk,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.1.sp)
                            }
                            Theme2JournalEmblem(Modifier.size(104.dp))
                            Text("사랑의 기록장",color=Theme2Design.palette.ink,fontSize=25.sp,fontWeight=FontWeight.Black)
                            Text("마음에 남은 순간을 모아\n나만의 사랑 이야기를 완성해 보세요.",color=Theme2Design.palette.muted,fontSize=12.sp,lineHeight=18.sp)
                            Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                                Box(Modifier.width(24.dp).height(1.dp).background(Color(0xFFD6BC91)))
                                Text("기록 보관함  ·  " + entries.size + "개",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=.7.sp)
                                Box(Modifier.width(24.dp).height(1.dp).background(Color(0xFFD6BC91)))
                            }
                        } else {
                            Theme2JournalEmblem(Modifier.size(92.dp))
                            Text("사랑의 기록장",color=Theme2Design.palette.ink,fontSize=24.sp,fontWeight=FontWeight.Black)
                            Text("마음에 남은 순간과 나의 성장을 기록해 보세요.",color=Theme2Design.palette.muted,fontSize=11.sp)
                            Text("저장된 기록  " + entries.size + "개",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Bold)
                        }
                    }
                }
            }
            item {
                OutlinedButton(onClick=onOpenReports,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.outlinedButtonColors(containerColor=Theme2Design.palette.surface,contentColor=Theme2Design.palette.primary)) {
                    Text(if (Theme2Design.active) "검사 · 궁합 결과 보관함 열기" else "📚 검사 · 궁합 결과 보관함 열기",color=Theme2Design.palette.primary,fontWeight=FontWeight.Bold)
                }
            }
            item {
                Card(colors=CardDefaults.cardColors(containerColor=if (Theme2Design.active) Color(0xFFFFFCFF) else Color(0xF8FFF9FC)),border=if (Theme2Design.active) androidx.compose.foundation.BorderStroke(1.dp,Color(0xFFE5D8EF)) else null,shape=RoundedCornerShape(if (Theme2Design.active) 24.dp else 20.dp),elevation=CardDefaults.cardElevation(defaultElevation=if (Theme2Design.active) 2.dp else 0.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                        Text(if (Theme2Design.active) "오늘의 마음 기록하기" else "✦ 오늘의 마음 기록하기",color=Theme2Design.palette.primary,fontSize=16.sp,fontWeight=FontWeight.ExtraBold)
                        OutlinedTextField(value=title,onValueChange={title=it.take(50)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("기록 제목")},placeholder={Text("오늘 마음에 남은 순간")},colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Theme2Design.palette.primary,focusedLabelColor=Theme2Design.palette.primary,cursorColor=Theme2Design.palette.primary))
                        Text("오늘의 감정",color=Theme2Design.palette.ink,fontWeight=FontWeight.Bold,fontSize=12.sp)
                        moods.chunked(3).forEach { group ->
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                group.forEach { v -> FilterChip(selected=mood==v,onClick={mood=v},label={Text(v,fontSize=11.sp)},modifier=Modifier.weight(1f),colors=FilterChipDefaults.filterChipColors(containerColor=Theme2Design.palette.surface,labelColor=Theme2Design.palette.primary,selectedContainerColor=Theme2Design.palette.primarySoft,selectedLabelColor=Theme2Design.palette.primary)) }
                            }
                        }
                        OutlinedTextField(value=body,onValueChange={body=it.take(2000)},modifier=Modifier.fillMaxWidth(),minLines=4,maxLines=7,label={Text("나의 이야기")},placeholder={Text("무슨 일이 있었나요? 어떤 감정을 느꼈고, 무엇을 알게 되었나요?")},colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Theme2Design.palette.primary,focusedLabelColor=Theme2Design.palette.primary,cursorColor=Theme2Design.palette.primary))
                        if(message.isNotBlank()) Text(message,color=Color(0xFF9B5475),fontSize=11.sp)
                        Button(onClick={
                            if(body.isBlank()) message="마음에 남은 이야기를 한 줄이라도 적어 주세요."
                            else {
                                val now=System.currentTimeMillis()
                                val date=SimpleDateFormat("yyyy.MM.dd HH:mm",Locale.KOREA).format(Date(now))
                                val entry=RomanceJournalEntry(now.toString(),date,mood,title.trim().ifBlank { mood + "의 기록" },body.trim())
                                entries=(listOf(entry)+entries).take(200)
                                RomanceJournalStore.save(context,accessToken,entries)
                                title="";body="";mood="설렘";message="소중한 기록을 이 기기에 저장했어요."
                            }
                        },modifier=Modifier.fillMaxWidth().height(48.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=Theme2Design.palette.primary)) {
                            Text(if (Theme2Design.active) "기록장에 보관하기" else "✧ 기록장에 보관하기",fontWeight=FontWeight.Bold)
                        }
                    }
                }
            }
            item { Text(if (Theme2Design.active) "나의 이야기 모음" else "🌷  나의 이야기 모음",color=Theme2Design.palette.ink,fontSize=16.sp,fontWeight=FontWeight.ExtraBold) }
            if(entries.isEmpty()) item {
                Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.palette.surface),border=androidx.compose.foundation.BorderStroke(1.dp,Theme2Design.palette.outline),shape=RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally) {
                        if (Theme2Design.active) Theme2JournalEmblem(Modifier.size(66.dp)) else Text("🌱",fontSize=28.sp)
                        Text("아직 기록이 없어요",color=Theme2Design.palette.ink,fontWeight=FontWeight.Bold)
                        Text("첫 번째 마음 기록을 남겨 보세요.",color=Theme2Design.palette.muted,fontSize=11.sp)
                    }
                }
            }
            items(entries,key={it.id}) { e ->
                Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.palette.surface),border=androidx.compose.foundation.BorderStroke(1.dp,Theme2Design.palette.outline),shape=RoundedCornerShape(17.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp),horizontalArrangement=Arrangement.spacedBy(11.dp)) {
                        if (Theme2Design.active) {
                            Box(Modifier.width(3.dp).height(78.dp).background(Brush.verticalGradient(listOf(Color(0xFFD9B9E8),Color(0xFFEBC9D8))),RoundedCornerShape(4.dp)))
                        }
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                            Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                                Surface(color=Theme2Design.palette.primarySoft,shape=RoundedCornerShape(50)) {
                                    Text(e.mood,Modifier.padding(horizontal=9.dp,vertical=4.dp),color=Theme2Design.palette.primary,fontWeight=FontWeight.Bold,fontSize=10.sp)
                                }
                                Spacer(Modifier.weight(1f))
                                Text(e.date,color=Theme2Design.palette.muted,fontSize=10.sp)
                            }
                            Text(e.title,color=Theme2Design.palette.ink,fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                            Text(e.body,color=Theme2Design.palette.ink,fontSize=12.sp,lineHeight=18.sp)
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End) {
                                TextButton(onClick={deletingId=e.id}) { Text("기록 삭제",color=Theme2Design.palette.secondaryInk,fontSize=11.sp) }
                            }
                        }
                    }
                }
            }
            item {
                Text("개인 기록은 현재 이 기기에만 저장됩니다. 앱을 삭제하거나 기기를 변경하면 기록이 사라질 수 있으니 중요한 내용은 별도로 보관해 주세요.",color=Theme2Design.palette.muted,fontSize=11.sp,lineHeight=15.sp)
            }
        }
    }
    val deleting=entries.firstOrNull { it.id==deletingId }
    if(deleting!=null) AlertDialog(onDismissRequest={deletingId=null},title={Text("기록을 삭제할까요?")},text={Text("삭제한 기록은 이 기기에서 복구할 수 없어요.")},confirmButton={
        TextButton(onClick={entries=entries.filterNot{it.id==deleting.id};RomanceJournalStore.save(context,accessToken,entries);deletingId=null}) { Text("삭제",color=Color(0xFFB34F69)) }
    },dismissButton={TextButton(onClick={deletingId=null}){Text("취소")}})
}
