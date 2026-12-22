package com.lovematchai

import android.content.Context
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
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
internal fun RomanceJournalScreen(accessToken:String,modifier:Modifier=Modifier,onBack:()->Unit,onOpenReports:()->Unit) {
    val context=androidx.compose.ui.platform.LocalContext.current
    var entries by remember(accessToken) { mutableStateOf(RomanceJournalStore.load(context,accessToken)) }
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var mood by rememberSaveable { mutableStateOf("설렘") }
    var deletingId by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf("") }
    val moods=listOf("설렘","행복","고마움","고민","서운함","배움")
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF102C73),Color(0xFF1C55A7),Color(0xFF302A70))))) {
        LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            item {
                Row(Modifier.fillMaxWidth()) {
                    TextButton(onClick=onBack) { Text("‹ 로맨스 가든",color=Color(0xFFFFE6A6),fontWeight=FontWeight.Bold) }
                    Spacer(Modifier.weight(1f))
                    Text("✦  MY LOVE STORY  ✦",Modifier.padding(top=14.dp),color=Color(0xFFFFE6A6),fontSize=11.sp,fontWeight=FontWeight.Black,letterSpacing=1.5.sp)
                }
                Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cream),border=BorderStroke(1.dp,Theme2Design.gold),shape=RoundedCornerShape(24.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally) {
                        Theme2SceneArt(R.drawable.theme2_scene_diary,Modifier.fillMaxWidth().height(208.dp),"별빛 정원 속 추억을 기록하는 동화 장면")
                        Text("사랑의 기록장",color=Theme2Design.palette.ink,fontSize=24.sp,fontWeight=FontWeight.Black)
                        Text("마음에 남은 순간과 나의 성장을 기록해 보세요.",color=Theme2Design.palette.muted,fontSize=11.sp)
                        Text("저장된 기록  " + entries.size + "개",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Bold)
                    }
                }
            }
            item {
                OutlinedButton(onClick=onOpenReports,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)) {
                    Text("📚 검사 · 궁합 결과 보관함 열기",color=Color(0xFFFFE6A6),fontWeight=FontWeight.Bold)
                }
            }
            item {
                Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cream),border=BorderStroke(1.dp,Theme2Design.gold),shape=RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                        Theme2SceneArt(R.drawable.theme2_scene_diary,Modifier.fillMaxWidth().height(112.dp),"오늘의 마음을 담는 작은 기록 공간")
                        Text("✦  오늘의 마음 기록하기  ✦",color=Theme2Design.palette.primary,fontSize=16.sp,fontWeight=FontWeight.ExtraBold)
                        OutlinedTextField(value=title,onValueChange={title=it.take(50)},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("기록 제목")},placeholder={Text("오늘 마음에 남은 순간")})
                        Text("오늘의 감정",color=Color(0xFF344B7D),fontWeight=FontWeight.Bold,fontSize=12.sp)
                        moods.chunked(3).forEach { group ->
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                group.forEach { v -> FilterChip(selected=mood==v,onClick={mood=v},label={Text(v,fontSize=11.sp)},modifier=Modifier.weight(1f)) }
                            }
                        }
                        OutlinedTextField(value=body,onValueChange={body=it.take(2000)},modifier=Modifier.fillMaxWidth(),minLines=4,maxLines=7,label={Text("나의 이야기")},placeholder={Text("무슨 일이 있었나요? 어떤 감정을 느꼈고, 무엇을 알게 되었나요?")})
                        if(message.isNotBlank()) Text(message,color=Color(0xFF9A5A42),fontSize=11.sp)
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
                        },modifier=Modifier.fillMaxWidth().height(48.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFFFC94F))) {
                            Text("✧ 기록장에 보관하기",fontWeight=FontWeight.Bold)
                        }
                    }
                }
            }
            item { Text("✦  별빛 서재 · 나의 이야기 모음  ✦",color=Color(0xFFFFE6A6),fontSize=16.sp,fontWeight=FontWeight.ExtraBold) }
            if(entries.isEmpty()) item {
                Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cream),border=BorderStroke(1.dp,Theme2Design.gold),shape=RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally) {
                        Text("🌱",fontSize=28.sp);Text("아직 기록이 없어요",color=Color(0xFF624D63),fontWeight=FontWeight.Bold);Text("첫 번째 마음 기록을 남겨 보세요.",color=Color(0xFF6A6480),fontSize=11.sp)
                    }
                }
            }
            items(entries,key={it.id}) { e ->
                Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cream),border=BorderStroke(1.dp,Theme2Design.palette.outline),shape=RoundedCornerShape(17.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Row {
                            Text(e.mood,color=Color(0xFF8A5A30),fontWeight=FontWeight.Bold,fontSize=11.sp)
                            Spacer(Modifier.weight(1f));Text(e.date,color=Color(0xFF7D7790),fontSize=11.sp)
                        }
                        Text(e.title,color=Color(0xFF273D70),fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                        Text(e.body,color=Color(0xFF514D68),fontSize=12.sp,lineHeight=18.sp)
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End) {
                            TextButton(onClick={deletingId=e.id}) { Text("기록 삭제",color=Color(0xFF9A6A36),fontSize=11.sp) }
                        }
                    }
                }
            }
            item {
                Text("개인 기록은 현재 이 기기에만 저장됩니다. 앱을 삭제하거나 기기를 변경하면 기록이 사라질 수 있으니 중요한 내용은 별도로 보관해 주세요.",color=Color(0xFFFFE8C2),fontSize=11.sp,lineHeight=15.sp)
            }
        }
    }
    val deleting=entries.firstOrNull { it.id==deletingId }
    if(deleting!=null) AlertDialog(onDismissRequest={deletingId=null},title={Text("기록을 삭제할까요?")},text={Text("삭제한 기록은 이 기기에서 복구할 수 없어요.")},confirmButton={
        TextButton(onClick={entries=entries.filterNot{it.id==deleting.id};RomanceJournalStore.save(context,accessToken,entries);deletingId=null}) { Text("삭제",color=Color(0xFFB34F69)) }
    },dismissButton={TextButton(onClick={deletingId=null}){Text("취소")}})
}
