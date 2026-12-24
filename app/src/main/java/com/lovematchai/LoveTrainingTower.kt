package com.lovematchai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.datastore.preferences.core.edit
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import android.util.Base64
import java.security.MessageDigest

@Composable
private fun Theme2StorySceneMark(variant:Int, modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val c=Offset(size.width/2f,size.height/2f)
        val u=size.minDimension
        val violet=Color(0xFF9A78B8)
        val rose=Color(0xFFD7A4C1)
        val gold=Color(0xFFD0B477)
        drawCircle(Brush.linearGradient(listOf(Color(0xFFF0E7FA),Color(0xFFFFEDF3))),u*.48f,c)
        drawCircle(Color(0xFFDCCBEA),u*.39f,c,style=Stroke(u*.015f))
        when(variant%5) {
            0 -> {
                drawCircle(violet,u*.15f,Offset(c.x-u*.13f,c.y-u*.03f),style=Stroke(u*.025f))
                drawCircle(rose,u*.15f,Offset(c.x+u*.13f,c.y+u*.03f),style=Stroke(u*.025f))
                drawLine(gold,Offset(c.x-u*.2f,c.y+u*.22f),Offset(c.x+u*.2f,c.y+u*.22f),u*.025f)
            }
            1 -> {
                val path=Path().apply { moveTo(c.x-u*.26f,c.y-u*.12f); quadraticTo(c.x,c.y-u*.32f,c.x+u*.26f,c.y-u*.12f); lineTo(c.x+u*.2f,c.y+u*.2f); lineTo(c.x-u*.2f,c.y+u*.2f); close() }
                drawPath(path,violet,style=Stroke(u*.025f))
                drawCircle(gold,u*.045f,Offset(c.x,c.y-u*.18f))
            }
            2 -> {
                drawCircle(violet,u*.2f,c,style=Stroke(u*.025f))
                drawCircle(rose,u*.11f,c)
                drawLine(gold,Offset(c.x-u*.28f,c.y+u*.28f),Offset(c.x+u*.28f,c.y+u*.28f),u*.025f)
            }
            3 -> {
                drawLine(violet,Offset(c.x-u*.23f,c.y-u*.2f),Offset(c.x+u*.23f,c.y+u*.2f),u*.035f)
                drawLine(rose,Offset(c.x+u*.23f,c.y-u*.2f),Offset(c.x-u*.23f,c.y+u*.2f),u*.035f)
                drawCircle(gold,u*.08f,c)
            }
            else -> {
                drawCircle(violet,u*.12f,Offset(c.x-u*.18f,c.y))
                drawCircle(rose,u*.12f,Offset(c.x+u*.18f,c.y))
                drawCircle(gold,u*.045f,Offset(c.x,c.y-u*.22f))
                drawLine(gold,Offset(c.x-u*.22f,c.y+u*.2f),Offset(c.x+u*.22f,c.y+u*.2f),u*.025f)
            }
        }
    }
}

@Composable
private fun Theme2StoryCrest(modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val c=Offset(size.width/2f,size.height/2f)
        val r=size.minDimension*.44f
        drawCircle(Brush.linearGradient(listOf(Color(0xFFE9DDF8),Color(0xFFFFE6F0))),r,c)
        drawCircle(Color(0xFFD0B477),r*.78f,c,style=Stroke(1.2.dp.toPx()))
        drawCircle(Color(0xFF9A78B8),r*.48f,c,style=Stroke(1.6.dp.toPx()))
        drawCircle(Color(0xFFD7A4C1),r*.12f,Offset(c.x-r*.16f,c.y))
        drawCircle(Color(0xFF9A78B8),r*.12f,Offset(c.x+r*.16f,c.y))
        drawLine(Color(0xFFD0B477),Offset(c.x-r*.23f,c.y+r*.22f),Offset(c.x+r*.23f,c.y+r*.22f),1.8.dp.toPx())
    }
}

@Composable
private fun Theme2GrowthMark(kind:String, modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val c=Offset(size.width/2f,size.height/2f)
        val u=size.minDimension
        val purple=Color(0xFF9878B8)
        val pink=Color(0xFFD6A4C2)
        val gold=Color(0xFFD0B477)
        drawCircle(Color(0xFFF1EAF7),u*.48f,c)
        drawCircle(Color(0xFFDCCCEB),u*.39f,c,style=Stroke(u*.018f))
        when(kind) {
            "empathy" -> {
                drawCircle(purple,u*.12f,Offset(c.x-u*.15f,c.y))
                drawCircle(pink,u*.12f,Offset(c.x+u*.15f,c.y))
                drawLine(gold,Offset(c.x-u*.21f,c.y+u*.06f),Offset(c.x,c.y+u*.25f),u*.035f)
                drawLine(gold,Offset(c.x,c.y+u*.25f),Offset(c.x+u*.21f,c.y+u*.06f),u*.035f)
            }
            "boundaries" -> {
                val path=Path().apply { moveTo(c.x,c.y-u*.28f); lineTo(c.x+u*.23f,c.y-u*.16f); lineTo(c.x+u*.19f,c.y+u*.12f); lineTo(c.x,c.y+u*.29f); lineTo(c.x-u*.19f,c.y+u*.12f); lineTo(c.x-u*.23f,c.y-u*.16f); close() }
                drawPath(path,purple,style=Stroke(u*.035f))
                drawLine(gold,Offset(c.x-u*.11f,c.y),Offset(c.x-u*.02f,c.y+u*.09f),u*.035f)
                drawLine(gold,Offset(c.x-u*.02f,c.y+u*.09f),Offset(c.x+u*.13f,c.y-u*.09f),u*.035f)
            }
            "trust" -> {
                drawCircle(purple,u*.13f,Offset(c.x-u*.14f,c.y-u*.06f),style=Stroke(u*.035f))
                drawCircle(pink,u*.13f,Offset(c.x+u*.14f,c.y-u*.06f),style=Stroke(u*.035f))
                drawLine(gold,Offset(c.x-u*.22f,c.y+u*.13f),Offset(c.x+u*.22f,c.y+u*.13f),u*.045f)
                drawLine(gold,Offset(c.x-u*.12f,c.y+u*.13f),Offset(c.x,c.y+u*.24f),u*.045f)
                drawLine(gold,Offset(c.x,c.y+u*.24f),Offset(c.x+u*.12f,c.y+u*.13f),u*.045f)
            }
            "insight" -> {
                drawCircle(purple,u*.19f,c,style=Stroke(u*.035f))
                drawCircle(gold,u*.08f,c)
                drawLine(pink,Offset(c.x-u*.27f,c.y-u*.27f),Offset(c.x-u*.17f,c.y-u*.17f),u*.035f)
                drawLine(pink,Offset(c.x+u*.27f,c.y+u*.27f),Offset(c.x+u*.17f,c.y+u*.17f),u*.035f)
            }
            "pattern" -> {
                val r=u*.16f
                drawCircle(purple,r,Offset(c.x-r*.8f,c.y-r*.8f),style=Stroke(u*.035f))
                drawCircle(pink,r,Offset(c.x+r*.8f,c.y+r*.8f),style=Stroke(u*.035f))
                drawLine(gold,Offset(c.x-u*.2f,c.y+u*.2f),Offset(c.x+u*.2f,c.y-u*.2f),u*.04f)
            }
            else -> {
                drawLine(purple,Offset(c.x,c.y-u*.25f),Offset(c.x,c.y+u*.25f),u*.035f)
                drawLine(gold,Offset(c.x-u*.24f,c.y-u*.12f),Offset(c.x+u*.24f,c.y-u*.12f),u*.035f)
                drawLine(pink,Offset(c.x-u*.19f,c.y+u*.17f),Offset(c.x+u*.19f,c.y+u*.17f),u*.035f)
                drawCircle(purple,u*.045f,c)
            }
        }
    }
}

@Composable
private fun Theme2GrowthCrest(modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val c=Offset(size.width/2f,size.height/2f)
        val r=size.minDimension*.43f
        drawCircle(Brush.linearGradient(listOf(Color(0xFFE8D9FF),Color(0xFFFFE4F0))),r,c)
        drawCircle(Color(0xFFD2B777),r*.78f,c,style=Stroke(1.2.dp.toPx()))
        drawCircle(Color(0xFF9B78BC),r*.48f,c,style=Stroke(1.5.dp.toPx()))
        drawLine(Color(0xFFD2B777),Offset(c.x-r*.22f,c.y),Offset(c.x,c.y+r*.22f),2.dp.toPx())
        drawLine(Color(0xFFD2B777),Offset(c.x,c.y+r*.22f),Offset(c.x+r*.25f,c.y-r*.22f),2.dp.toPx())
        drawCircle(Color(0xFFD2B777),r*.055f,Offset(c.x,c.y-r*.98f))
    }
}

@Composable
private fun Theme2TrainingModeArtwork(mode: String, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val lavender = Color(0xFFB18ACD)
        val pink = Color(0xFFD9A5C2)
        val gold = Color(0xFFD5B98D)
        drawCircle(Color(0xFFEDE2F7), radius = size.minDimension * .48f, center = center)
        drawCircle(Color(0xFFDCC9EB), radius = size.minDimension * .38f, center = center,
            style = Stroke(1.2.dp.toPx()))
        when (mode) {
            "talk" -> {
                drawCircle(lavender, radius = size.minDimension * .22f, center = center, style = Stroke(2.5.dp.toPx()))
                drawCircle(gold, radius = size.minDimension * .08f, center = center)
                drawCircle(pink, radius = size.minDimension * .055f,
                    center = Offset(center.x - size.width * .25f, center.y + size.height * .19f))
                drawCircle(lavender, radius = size.minDimension * .055f,
                    center = Offset(center.x + size.width * .25f, center.y - size.height * .19f))
            }
            "chat" -> {
                drawRoundRect(lavender, topLeft = Offset(size.width * .19f, size.height * .25f),
                    size = androidx.compose.ui.geometry.Size(size.width * .56f, size.height * .34f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()))
                drawRoundRect(Color(0xFFFFF9FD), topLeft = Offset(size.width * .29f, size.height * .43f),
                    size = androidx.compose.ui.geometry.Size(size.width * .54f, size.height * .32f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                    style = Stroke(2.dp.toPx()))
                repeat(3) { index ->
                    drawCircle(if (index == 1) gold else pink, radius = 2.2.dp.toPx(),
                        center = Offset(size.width * (.42f + index * .1f), size.height * .37f))
                }
            }
            "story" -> {
                val path = Path().apply {
                    moveTo(center.x, size.height * .2f)
                    cubicTo(size.width * .12f, size.height * .48f, size.width * .27f, size.height * .77f, center.x, size.height * .82f)
                    cubicTo(size.width * .73f, size.height * .77f, size.width * .88f, size.height * .48f, center.x, size.height * .2f)
                }
                drawPath(path, Color(0xFFF4E3F0), style = Stroke(2.5.dp.toPx()))
                drawCircle(pink, radius = 5.dp.toPx(), center = Offset(center.x, center.y - 3.dp.toPx()))
                drawLine(gold, Offset(center.x - 13.dp.toPx(), center.y + 13.dp.toPx()),
                    Offset(center.x + 13.dp.toPx(), center.y + 13.dp.toPx()), 2.dp.toPx())
            }
            else -> {
                val heights = listOf(.28f, .48f, .68f, .86f)
                heights.forEachIndexed { index, height ->
                    drawRoundRect(if (index == 3) gold else lavender,
                        topLeft = Offset(size.width * (.2f + index * .17f), size.height * (1f - height) * .72f),
                        size = androidx.compose.ui.geometry.Size(size.width * .1f, size.height * height * .72f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
                }
                drawLine(pink, Offset(size.width * .18f, size.height * .82f),
                    Offset(size.width * .84f, size.height * .82f), 1.5.dp.toPx())
            }
        }
    }
}

private data class LoveTrainingMode(
    val id:String,
    val title:String,
    val subtitle:String,
    val symbol:String,
    val questIds:List<String>
)

internal val loveTrainingTalkQuestIds=listOf("rom_09","rom_10","rom_01","rom_02","rom_03","rom_04","rom_05","rom_06","rom_07")
internal val loveTrainingChatQuestIds=listOf("rom_chat_01","rom_chat_02","rom_chat_03","rom_chat_04","rom_chat_05","rom_chat_06")
internal val loveTrainingStoryQuestIds=listOf("rom_11","rom_12","rom_13","rom_14","rom_15","rom_16","rom_08")

/** Stable per-account storage identity; access tokens rotate, Supabase user IDs do not. */
internal fun loveTrainingAccountStorageId(accessToken:String):String {
    val userId=runCatching {
        val payload=accessToken.split(".").getOrNull(1) ?: error("Missing JWT payload")
        org.json.JSONObject(String(Base64.decode(payload,Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP),Charsets.UTF_8))
            .optString("sub").takeIf { it.isNotBlank() } ?: error("Missing JWT subject")
    }.getOrElse {
        // Invalid/non-JWT sessions must not share a common account key.
        "session:" + accessToken
    }
    return MessageDigest.getInstance("SHA-256").digest(userId.toByteArray(Charsets.UTF_8))
        .take(12).joinToString("") { "%02x".format(it) }
}

/** Preserve relationship memories created by older builds that keyed them to token.hashCode(). */
internal fun migrateLoveTrainingStorageKeys(
    prefs:android.content.SharedPreferences,
    accessToken:String,
    stableAccountId:String
) {
    val legacySuffix="_"+accessToken.hashCode()+"_"
    val editor=prefs.edit()
    var changed=false
    prefs.all.keys.filter { it.contains(legacySuffix) }.forEach { oldKey ->
        val newKey=oldKey.replace(legacySuffix,"_"+stableAccountId+"_")
        if (!prefs.contains(newKey)) {
            when (val value=prefs.all[oldKey]) {
                is String -> editor.putString(newKey,value)
                is Int -> editor.putInt(newKey,value)
                is Long -> editor.putLong(newKey,value)
                is Boolean -> editor.putBoolean(newKey,value)
                is Float -> editor.putFloat(newKey,value)
                else -> Unit
            }
            changed=true
        }
    }
    if(changed) editor.apply()
}

internal fun loveTrainingNextAffinity(current:Int,gain:Int):Int =
    (current.coerceIn(0,10)+gain.coerceAtLeast(0)).coerceIn(0,10)

internal fun loveTrainingUnlockedEpisodeCount(affinity:Int):Int = when {
    affinity>=10 -> 4
    affinity>=6 -> 3
    affinity>=2 -> 2
    else -> 1
}

internal fun loveTrainingQuestSequence(ids:List<String>):List<RelationshipQuest> =
    ids.mapNotNull { id -> RelationshipQuestBook.allQuests.firstOrNull { it.id==id && it.realm=="romantic" } }

internal fun loveTrainingChatOptionIndices(quest:RelationshipQuest):List<Int> =
    quest.options.indices.filter { !quest.options[it].contains("잘 모르겠어요") }.take(3)
internal fun loveTrainingChatOptions(quest:RelationshipQuest):List<String> =
    loveTrainingChatOptionIndices(quest).map { quest.options[it] }

internal data class LoveTalkScenario(val title:String,val description:String,val opener:String)
internal val loveTalkScenarios=listOf(
    LoveTalkScenario("첫 연락","처음 매칭된 상대와 자연스럽게 인사하기","안녕하세요! 프로필에서 공통 관심사를 봤어요. 반가워요 😊"),
    LoveTalkScenario("답장 간격","답장이 늦어진 상황에서 부담 없이 대화하기","오늘 정신이 없어서 이제야 답장해요. 기다리게 했죠?"),
    LoveTalkScenario("대화 이어가기","짧은 답장 뒤에 공통 관심사 찾기","ㅎㅎ 맞아요. 요즘은 퇴근하고 쉬는 시간이 제일 좋아요."),
    LoveTalkScenario("호감 표현","서로의 호감을 확인하고 마음 전하기","요즘 당신과 이야기하는 시간이 기다려져요."),
    LoveTalkScenario("첫 데이트 신청","상대의 일정과 취향을 존중하며 약속 제안하기","이번 주말에 시간 괜찮으면 같이 커피 마실래요?"),
    LoveTalkScenario("데이트 거절","거절 의사를 존중하고 관계 이어가기","이번 주말은 개인 일정이 있어서 만나기 어려울 것 같아요."),
    LoveTalkScenario("질투와 불안","불편한 감정을 비난 없이 표현하기","어제 모임에서 있었던 일이 조금 마음에 남았어요."),
    LoveTalkScenario("오해 풀기","의도와 다르게 전달된 말을 차분히 확인하기","아까 그 말이 조금 서운하게 들렸어요. 어떤 뜻이었는지 궁금해요."),
    LoveTalkScenario("사과와 화해","상처를 인정하고 회복 방법 찾기","어제는 내가 너무 예민하게 말한 것 같아. 미안해요."),
    LoveTalkScenario("연락 빈도","서로 편안한 연락 방식 조율하기","나는 연락을 자주 하는 편은 아닌데, 당신은 어떤 편이에요?"),
    LoveTalkScenario("경계 존중","상대의 불편함과 개인 공간 존중하기","오늘은 혼자 생각할 시간이 조금 필요해요."),
    LoveTalkScenario("미래 이야기","관계의 속도와 앞으로의 기대 나누기","앞으로 어떤 관계를 만들어가고 싶은지 문득 궁금해졌어요.")
)

internal data class LoveStoryScenario(val title:String,val description:String,val illustration:Int)
internal val loveStoryScenarios=listOf(
    LoveStoryScenario("첫 만남과 설렘","처음 마주친 두 사람이 서로를 알아가는 이야기",R.drawable.theme2_scene_story),
    LoveStoryScenario("두근거리는 데이트","함께할 장소와 시간을 정하며 가까워지는 이야기",R.drawable.theme2_scene_couple),
    LoveStoryScenario("서로 다른 취향","다른 생각과 생활 방식을 이해하는 이야기",R.drawable.theme2_scene_talk),
    LoveStoryScenario("질투와 오해","서운함을 확인하고 오해를 풀어가는 이야기",R.drawable.theme2_scene_story),
    LoveStoryScenario("다툼과 화해","감정을 가라앉히고 진심으로 사과하는 이야기",R.drawable.theme2_scene_couple),
    LoveStoryScenario("마음 고백","서로의 마음을 조심스럽게 확인하는 이야기",R.drawable.theme2_scene_talk),
    LoveStoryScenario("함께하는 약속","작은 약속을 지키며 신뢰를 쌓는 이야기",R.drawable.theme2_scene_friends),
    LoveStoryScenario("우리의 미래","앞으로의 관계와 바라는 모습을 나누는 이야기",R.drawable.theme2_scene_story)
)
internal fun loveTrainingStoryQuestPool(scenarioTitle:String,baseIds:List<String>,branchMemory:String=""):List<RelationshipQuest> {
    val scenario=loveStoryScenarios.firstOrNull { it.title==scenarioTitle } ?: loveStoryScenarios.first()
    return loveTrainingQuestSequence(baseIds).mapIndexed { index,quest ->
        val branchNote=if(index>0 && branchMemory.isNotBlank()) "앞선 선택의 여운: "+branchMemory+"\n\n" else ""
        quest.copy(
            title=if(index==0) scenario.title+" · "+quest.title else quest.title,
            scene=scenario.description+"\n\n"+branchNote+quest.scene
        )
    }
}

internal fun loveTrainingChatIncomingMessage(quest:RelationshipQuest,scenarioTitle:String,isOpening:Boolean):String {
    if(isOpening) return loveTalkScenarios.firstOrNull { it.title==scenarioTitle }?.opener
        ?: loveTrainingChatIncomingMessage(quest)
    return when(quest.id.substringBefore("_scenario_")) {
        "rom_chat_01" -> "그런 이야기를 나눌 수 있어서 좋아요. 당신은 어떻게 생각해요?"
        "rom_chat_02" -> "답장이 늦어져서 미안해요. 서로 편한 연락 방식이 있을까요?"
        "rom_chat_03" -> "그 이야기 더 듣고 싶어요. 요즘 가장 즐거웠던 일은 뭐예요?"
        "rom_chat_04" -> "당신과 함께라면 좋겠어요. 어떤 장소가 편할까요?"
        "rom_chat_05" -> "내 마음도 조금 복잡했어요. 서로 오해한 부분이 있는지 이야기해 볼까요?"
        "rom_chat_06" -> "오늘 대화 고마웠어요. 다음에도 편하게 이야기 나눠요 😊"
        else -> quest.scene
    }
}

internal fun loveTrainingChatIncomingMessage(quest:RelationshipQuest):String = when(quest.id) {
    "rom_chat_01" -> "매칭되어 반가워요! 프로필에서 공통 관심사를 봤어요 😊"
    "rom_chat_02" -> "오늘은 일이 많아서 이제야 메시지를 확인했어요. 기다렸죠?"
    "rom_chat_03" -> "ㅎㅎ 그러게요! 요즘은 퇴근하고 쉬는 게 제일 좋더라고요."
    "rom_chat_04" -> "요즘 대화 즐거워요. 이번 주말에 시간 괜찮아요?"
    "rom_chat_05" -> "응, 그렇구나."
    "rom_chat_06" -> "오늘 이야기 즐거웠어요. 이제 슬슬 쉬어야겠네요 😊"
    else -> quest.scene
}
private val loveTrainingNbtiFocus = mapOf(
"ENFP" to "새로운 가능성과 감정의 활기를 나누되 상대의 선택지를 열어 둡니다.",
"ENFJ" to "상대의 감정과 관계의 조화를 살피고 필요한 지원을 확인합니다.",
"ENTP" to "서로 다른 관점을 호기심 있게 탐색하고 성급히 결론 내리지 않습니다.",
"ENTJ" to "방향과 실행 단계를 분명히 하되 상대의 동의와 속도를 확인합니다.",
"ESFP" to "함께 느끼는 즐거움과 실제 경험을 소중히 여깁니다.",
"ESFJ" to "일상의 약속과 배려를 구체적으로 표현합니다.",
"ESTP" to "현재 상황에서 실행할 방법을 찾고 먼저 상대의 의사를 확인합니다.",
"ESTJ" to "역할과 기준을 명확히 하면서 현실적인 조정을 합니다.",
"INFP" to "개인의 가치와 진심을 존중하고 마음을 표현할 여유를 만듭니다.",
"INFJ" to "말 뒤의 의미와 관계의 흐름을 살피되 추측은 질문으로 확인합니다.",
"INTP" to "문제의 구조와 생각을 차분히 탐색하고 감정적 필요도 살핍니다.",
"INTJ" to "장기적인 방향과 일관성을 살피면서 예상 밖의 감정도 수용합니다.",
"ISFP" to "현재의 감정과 취향을 존중하고 행동으로 전해지는 배려도 살핍니다.",
"ISFJ" to "작은 약속과 안정감을 중시하고 돌봄이 한쪽에 치우치지 않게 합니다.",
"ISTP" to "압박 없이 사실과 행동을 확인하고 각자의 공간을 존중합니다.",
"ISTJ" to "확인된 사실과 약속의 일관성으로 신뢰를 쌓고 변경 사항을 공유합니다."
)

private val loveTrainingNbtiSituations = listOf(
"첫 연락" to "처음 메시지를 주고받는 사이예요. 상대가 짧게 답했지만 대화를 이어갈 여지는 있어 보여요.",
"답장 간격" to "평소보다 답장이 늦어졌어요. 이유를 모르는 상태에서 관계를 단정하지 않아야 해요.",
"호감 표현" to "상대가 나와 함께 있으면 즐겁다고 말했어요. 부담스럽지 않게 마음을 표현할 수 있어요.",
"첫 데이트" to "첫 데이트 장소를 정해야 해요. 서로의 취향과 이동 여건이 조금 달라요.",
"데이트 변경" to "상대가 약속 장소를 바꾸자고 해요. 변경 이유와 가능한 범위를 함께 조율해야 해요.",
"기념일 기대" to "다가오는 기념일에 서로 기대하는 방식이 다를 수 있다는 걸 알게 됐어요.",
"선물 취향" to "상대가 선물을 준비하고 싶다며 원하는 것이 있는지 물어봐요.",
"칭찬 받기" to "상대가 내 장점을 구체적으로 칭찬했어요. 진심을 나누며 대화를 이어갈 수 있어요.",
"칭찬 전하기" to "상대의 작은 노력이 눈에 띄었어요. 어떤 점을 알아봐 주면 좋을지 생각해 봐요.",
"혼자만의 시간" to "상대가 오늘은 혼자 쉬고 싶다고 말했어요. 애정과 개인 시간의 균형을 맞춰야 해요.",
"친구 모임" to "상대가 친구들과 함께하는 자리에 초대했어요. 낯선 사람들과 어울리는 방식이 다를 수 있어요.",
"질투와 불안" to "상대가 다른 사람과 가까이 대화하는 모습을 보고 마음이 불편해졌어요.",
"오해 풀기" to "내 말이 의도와 다르게 전달되어 상대가 서운해하고 있어요.",
"사과 받기" to "상대가 자신의 실수를 인정하며 사과했어요. 다시 신뢰를 쌓으려면 무엇이 필요할까요?",
"사과하기" to "내 행동으로 상대가 상처받았다는 걸 알게 됐어요. 변명보다 책임 있는 대화가 필요해요.",
"의견 충돌" to "데이트 비용을 어떻게 나눌지 의견이 달라졌어요. 공정함과 각자의 형편을 함께 고려해야 해요.",
"고민 듣기" to "상대가 직장이나 학업 문제로 지쳤다며 이야기를 꺼냈어요.",
"조언 요청" to "상대가 중요한 선택을 앞두고 내 의견을 물었어요. 대신 결정하지 않고 도울 방법을 찾아야 해요.",
"감정 표현 차이" to "나는 대화를 통해 마음을 확인하고 싶지만 상대는 감정을 말로 표현하는 데 시간이 걸려요.",
"연락 빈도" to "서로 편안하게 느끼는 연락 빈도가 달라 조율이 필요해졌어요.",
"경계 존중" to "상대가 불편한 행동을 분명히 알려왔어요. 그 경계를 존중하면서 관계를 이어가야 해요.",
"약속 지키기" to "중요한 약속이 지켜지지 않았어요. 한 번의 실수인지 반복되는 패턴인지 살펴야 해요.",
"미래 계획" to "앞으로의 생활 방식에 대한 생각이 서로 달라졌어요. 지금 당장 결론을 내릴 필요는 없어요.",
"돈과 소비" to "함께 여행이나 큰 지출을 계획하는데 예산에 대한 기준이 달라요.",
"집안일 분담" to "함께 보내는 시간이 늘면서 정리와 집안일을 나누는 문제가 생겼어요."
)

private val loveTrainingNbtiAngles = listOf(
"상대의 말을 처음 들었을 때 어떤 점을 먼저 확인하고 어떤 질문으로 대화를 시작할까요?",
"내 생각과 감정을 전한다면 어떤 표현을 선택하고 상대가 답할 여지를 어떻게 남길까요?",
"서로 원하는 방식이 다르다는 걸 알게 됐을 때 무엇을 조율하고 어떤 경계를 존중할까요?",
"대화를 마친 뒤 신뢰를 쌓기 위해 어떤 작고 구체적인 행동을 이어갈까요?"
)

internal fun loveTrainingNbtiQuestionPool(type:String, baseIds:List<String>):List<RelationshipQuest> {
    require(type in loveTrainingNbtiFocus) { "Unknown NBTI type: $type" }
    val base=loveTrainingQuestSequence(baseIds)
    require(base.isNotEmpty()) { "NBTI base scenarios are unavailable" }
    val focus=loveTrainingNbtiFocus.getValue(type)
    val partnerName=loveTrainingCharacter(type).name
    val questions=loveTrainingNbtiSituations.flatMapIndexed { situationIndex, situation ->
        loveTrainingNbtiAngles.mapIndexed { angleIndex, angle ->
            val source=base[(situationIndex*4+angleIndex)%base.size]
            source.copy(
                id="nbti_"+type.lowercase()+"_"+(situationIndex*4+angleIndex+1),
                title=situation.first+" · "+listOf("상황 이해","마음 표현","서로 조율","관계 실천")[angleIndex],
                scene=partnerName+": "+situation.second+"\n\n연습 초점: "+focus+"\n\n"+angle
            )
        }
    }
    check(questions.size==100)
    check(questions.map { it.id }.distinct().size==100)
    check(questions.map { it.scene }.distinct().size==100)
    return questions
}

internal fun loveTrainingMissingQuestIds(ids:List<String>):List<String> =
    ids.filter { id -> RelationshipQuestBook.allQuests.none { it.id==id && it.realm=="romantic" } }

private data class LoveTrainingCharacter(
    val name:String,
    val title:String,
    val avatar:String,
    val voice:String,
    val pace:String
)

internal data class LoveTrainingGrowthSnapshot(
    val level:Int,
    val progress:Float,
    val pointsToNextLevel:Int
)

internal data class LoveCharacterLevelSnapshot(
    val level:Int,
    val progress:Float,
    val xpIntoLevel:Int,
    val xpToNextLevel:Int
)

/** One unlimited level is shared by the three scored training modes.
 * Every level requires the same 300 XP, so progression stays predictable. */
internal fun loveCharacterLevelSnapshot(totalXp:Int):LoveCharacterLevelSnapshot {
    val safeXp=totalXp.coerceAtLeast(0).toLong()
    fun threshold(level:Long):Long =
        (level-1L).coerceAtLeast(0L)*300L
    var low=1L
    var high=100_000L
    var currentLevel=1L
    while(low<=high) {
        val middle=(low+high)/2L
        if(threshold(middle)<=safeXp) {
            currentLevel=middle
            low=middle+1L
        } else {
            high=middle-1L
        }
    }
    val levelStart=threshold(currentLevel)
    val nextLevelStart=threshold(currentLevel+1L)
    val intoLevel=(safeXp-levelStart).coerceAtLeast(0L)
    val required=(nextLevelStart-levelStart).coerceAtLeast(1L)
    return LoveCharacterLevelSnapshot(
        level=currentLevel.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        progress=(intoLevel.toFloat()/required.toFloat()).coerceIn(0f,1f),
        xpIntoLevel=intoLevel.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        xpToNextLevel=(required-intoLevel).coerceAtLeast(0L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    )
}

internal fun loveTrainingGrowthSnapshot(points:Int):LoveTrainingGrowthSnapshot {
    val safePoints=points.coerceAtLeast(0)
    val withinLevel=safePoints%10
    return LoveTrainingGrowthSnapshot(
        level=safePoints/10+1,
        progress=withinLevel/10f,
        pointsToNextLevel=10-withinLevel
    )
}

internal fun loveTrainingGrowthScore(thoughtful:Boolean, unsure:Boolean):Boolean =
    thoughtful && !unsure

internal fun loveTrainingGrowthStatus(totalPoints:Int, completedCount:Int):String = when {
    totalPoints > 0 -> "성찰을 담은 선택으로 관계 역량 기록이 쌓이고 있어요. 실제 성격 판정이 아닌 연습 과정의 기록이에요."
    completedCount > 0 -> "훈련 기록은 있어요. 성찰을 담은 선택을 처음 완료하면 해당 역량의 성장 점수가 쌓여요."
    else -> "아직 훈련 기록이 없어요. 첫 장면을 완료하면 나의 관계 역량 기록이 시작돼요."
}

internal fun loveTrainingGrowthTip(attributeKey:String):String = when(attributeKey) {
    "empathy" -> "상대의 말을 먼저 요약하고, 어떤 감정인지 확인한 뒤 조언을 건네 보세요."
    "boundaries" -> "상대의 선택권과 나의 한계를 함께 말하고, 서로 동의할 수 있는 범위를 정해 보세요."
    "trust" -> "작은 약속부터 지키고, 말과 행동이 일치하는지 시간을 두고 확인해 보세요."
    "insight" -> "사실과 해석을 구분하고, 감정이 생긴 이유와 상황의 맥락을 차분히 살펴보세요."
    "pattern" -> "한 번의 실수와 반복되는 행동을 구분하고, 변화가 이어지는지 관찰해 보세요."
    "evidence" -> "추측만으로 결론 내리지 말고, 확인된 정보와 필요한 질문을 바탕으로 판단해 보세요."
    else -> "서로의 생각과 감정을 확인하고, 편안한 대화 속도를 찾아보세요."
}

internal fun loveTrainingPartnerGender(playerGender: String): String =
    if (playerGender.equals("female", ignoreCase = true)) "male" else "female"

internal fun loveTrainingPartnerAvatar(playerGender: String): String =
    if (loveTrainingPartnerGender(playerGender) == "male") "👨🏻" else "👩🏻"

internal fun loveTrainingPartnerName(type: String, playerGender: String): String {
    val maleNames = mapOf(
        "ENFP" to "하준", "ENFJ" to "서준", "ENTP" to "도윤", "ENTJ" to "시온",
        "ESFP" to "민호", "ESFJ" to "지민", "ESTP" to "태오", "ESTJ" to "준호",
        "INFP" to "도현", "INFJ" to "이안", "INTP" to "은우", "INTJ" to "현우",
        "ISFP" to "지후", "ISFJ" to "수호", "ISTP" to "건우", "ISTJ" to "민재"
    )
    val femaleNames = mapOf(
        "ENFP" to "하린", "ENFJ" to "서윤", "ENTP" to "다은", "ENTJ" to "시아",
        "ESFP" to "유나", "ESFJ" to "지민", "ESTP" to "수빈", "ESTJ" to "예린",
        "INFP" to "나린", "INFJ" to "이안", "INTP" to "은비", "INTJ" to "서현",
        "ISFP" to "채원", "ISFJ" to "수아", "ISTP" to "지우", "ISTJ" to "수민"
    )
    return if (loveTrainingPartnerGender(playerGender) == "male") {
        maleNames[type] ?: "민재"
    } else {
        femaleNames[type] ?: "수민"
    }
}

internal fun loveTrainingPartnerExpression(playerGender: String, mood: String): String {
    val face = when (mood) {
        "happy" -> "😊"
        "warm" -> "🥰"
        "thinking" -> "🤔"
        "gentle" -> "🙂"
        else -> "😊"
    }
    return face + " " + loveTrainingPartnerAvatar(playerGender)
}

internal fun loveTrainingPartnerMoodCaption(mood: String): String = when (mood) {
    "happy" -> "기분이 좋아요"
    "warm" -> "마음이 따뜻해요"
    "thinking" -> "조금 더 생각 중"
    else -> "편안하게 듣고 있어요"
}

internal fun loveTrainingShowsCompanionPanels(mode:String):Boolean = mode!="growth"

internal fun loveTrainingCompanionPanelInitiallyExpanded(mode:String):Boolean = mode=="talk"

internal fun loveTrainingFeedbackReview(mode:String):Pair<String,String> = when(mode) {
    "talk" -> Pair("NBTI 대화 되돌아보기","상대의 성향을 단정하지 말고, 들은 말과 확인한 감정을 바탕으로 다음 질문을 골라보세요.")
    "chat" -> Pair("LOVE TALK 메시지 점검","상대가 답할 여유를 남겼는지, 내 의도가 짧고 분명하게 전달됐는지 돌아보세요.")
    "growth" -> Pair("관계 역량 성장 기록","이번 선택에서 잘한 점 하나와 다음에 다르게 시도할 점 하나를 정리해 보세요. 점수는 성격 판정이 아닌 연습 기록이에요.")
    else -> Pair("상황극 되돌아보기","한 번의 선택으로 관계가 결정되지는 않아요. 다음 장면에서 대화와 행동으로 조율할 수 있어요.")
}

internal fun loveTrainingPartnerFollowUp(mood:String, mode:String, partnerName:String):String {
    val response=when {
        mood=="warm" && mode=="chat" -> "그렇게 마음을 전해줘서 고마워요. 부담 없이 이어갈 수 있도록 천천히 답할게요."
        mood=="warm" && mode=="story" -> "당신의 배려가 느껴져요. 다음 장면에서도 서로의 마음을 확인하며 함께하고 싶어요."
        mood=="warm" -> "제 마음을 살펴줘서 고마워요. 저도 당신의 이야기를 더 듣고 싶어요."
        mood=="thinking" && mode=="chat" -> "조금 생각할 시간이 필요해요. 서두르지 않고 편할 때 이야기해도 괜찮을까요?"
        mood=="thinking" && mode=="story" -> "아직 마음을 정리하는 중이에요. 서로에게 괜찮은 선택인지 한 번 더 이야기해 봐요."
        mood=="thinking" -> "다른 관점도 생각해 보고 싶어요. 제가 놓친 부분이 있는지 조금 더 들려주세요."
        else -> "괜찮아요. 모르는 부분은 억지로 정하지 말고 함께 알아가요."
    }
    return "$partnerName: $response"
}
internal fun loveTrainingEpisodeReply(type:String, stage:String, choiceIndex:Int, partnerName:String):String {
    val style=when(type) {
        "ENFP","ESFP" -> if(choiceIndex==0) "좋아요! 그 이야기만으로도 벌써 즐거워요. 서로의 설렘을 나눠봐요." else "멋진 생각이에요! 새로운 추억을 하나씩 만들어 가요."
        "ENFJ","ESFJ","ISFJ" -> if(choiceIndex==0) "제 마음을 세심하게 살펴줘서 고마워요. 당신의 마음도 소중히 듣고 싶어요." else "서로 편안한지 확인하면서 따뜻하게 맞춰가요."
        "ENTP","INTP" -> if(choiceIndex==0) "흥미로운 관점이네요. 왜 그렇게 생각했는지 더 듣고 싶어요." else "그 생각을 조금 더 함께 탐구해 보면 재미있겠어요."
        "ENTJ","ESTJ","INTJ","ISTJ" -> if(choiceIndex==0) "좋아요. 서로 지킬 수 있는 기준을 분명히 정하면 믿음이 생기겠어요." else "현실적인 계획이네요. 가능한 방법을 차근차근 맞춰봐요."
        "ESTP","ISTP" -> if(choiceIndex==0) "말로만 정하기보다 직접 함께 경험해 보면 좋겠어요." else "좋아요. 부담 없이 해보고 서로 느낌을 나눠봐요."
        "INFP","INFJ","ISFP" -> if(choiceIndex==0) "그 마음이 참 다정하게 느껴져요. 서두르지 않고 진심을 나누고 싶어요." else "조용히 마음을 나눌 수 있어서 좋아요. 당신의 속도도 존중할게요."
        else -> if(choiceIndex==0) "좋아요. 서로의 생각을 존중하며 천천히 알아가요." else "고마워요. 편안한 대화를 이어가 봐요."
    }
    val stageLine=when(stage) {
        "promise" -> " 우리에게 의미 있는 약속으로 기억해 둘게요."
        "understanding" -> " 서로 다른 점을 이해하는 시간이 되었어요."
        "spark" -> " 오늘의 작은 설렘을 소중히 간직할게요."
        else -> " 이렇게 인사하게 되어 반가워요."
    }
    val nextQuestion=when(stage) {
        "promise" -> if(choiceIndex==0) " 당신에게 꼭 지키고 싶은 작은 약속은 무엇인가요?" else " 서로 부담 없이 실천할 수 있는 방법은 무엇일까요?"
        "understanding" -> if(choiceIndex==0) " 그 이유를 조금 더 들려줄 수 있나요?" else " 우리 둘 다 편안해지려면 무엇을 조율하면 좋을까요?"
        "spark" -> if(choiceIndex==0) " 요즘 당신을 웃게 만드는 작은 즐거움은 무엇인가요?" else " 다음에는 어떤 편안한 시간을 함께 나누고 싶나요?"
        else -> if(choiceIndex==0) " 요즘 가장 관심이 가는 일은 무엇인가요?" else " 편하게 이야기 나누기 좋은 주제는 무엇일까요?"
    }
    return "$partnerName: $style$stageLine\n$nextQuestion"
}

internal fun loveTrainingCharacterOpeningLine(type:String, stage:String, partnerName:String):String {
    val letter=when(type) {
        "ENFP" -> "오늘 재미있는 가게를 발견했어요. 다음에 같이 가보면 좋겠다는 생각이 들었어요!"
        "ENFJ" -> "오늘 하루는 어땠어요? 기쁜 일도 힘든 일도 편한 만큼 이야기해 줘요."
        "ENTP" -> "재미있는 질문이 떠올랐어요. 취향이 다른 두 사람이 가까워지는 좋은 방법은 뭘까요?"
        "ENTJ" -> "서로의 시간을 존중하면서 좋은 관계를 만들어가고 싶어요. 같이 해보고 싶은 일이 있어요?"
        "ESFP" -> "오늘 정말 예쁜 노을을 봤어요! 오늘 당신에게도 작은 즐거움이 있었나요?"
        "ESFJ" -> "전에 나눴던 이야기가 생각나서요. 요즘 잘 지내고 있죠?"
        "ESTP" -> "이번 주에 새로운 거 하나 해볼래요? 직접 경험하면서 알아가는 것도 좋잖아요."
        "ESTJ" -> "우리 서로 편한 연락 방식이 어떤 건지 천천히 알아가면 좋겠어요."
        "INFP" -> "오늘 마음에 남는 문장을 읽었어요. 요즘 당신 마음에는 어떤 생각이 머물러 있어요?"
        "INFJ" -> "지난번 당신이 했던 말이 문득 생각났어요. 그 이야기를 조금 더 나눠보고 싶어요."
        "INTP" -> "사람마다 편안한 대화 방식이 다르잖아요. 당신은 어떤 대화가 가장 자연스러워요?"
        "INTJ" -> "좋은 관계에서 가장 중요한 가치는 뭐라고 생각해요? 저는 솔직함과 일관성이라고 생각해요."
        "ISFP" -> "오늘 예쁜 풍경을 봤어요. 말없이 함께 바라봐도 편안한 사람이 떠올랐어요."
        "ISFJ" -> "요즘 잘 지내요? 답은 편할 때 해도 괜찮아요. 오늘도 응원할게요."
        "ISTP" -> "요즘 새로 관심 가는 게 생겼어요. 쉬는 날에는 주로 뭐 하면서 보내요?"
        else -> "서로 한 말과 약속을 소중히 여기고 싶어요. 당신은 관계에서 무엇을 중요하게 생각해요?"
    }
    val stageLine=when(stage) {
        "promise" -> " 우리 사이에 쌓인 신뢰를 바탕으로 함께 지킬 작은 약속도 만들어 보고 싶어요."
        "understanding" -> " 서로 다른 점도 편견 없이 이해할 수 있으면 좋겠어요."
        "spark" -> " 당신과 나눈 작은 대화가 오늘도 기분 좋은 여운으로 남았어요."
        else -> " 아직은 서로 알아가는 중이지만, 편안한 첫 인사를 건네고 싶었어요."
    }
    return "$partnerName: $letter$stageLine"
}

private enum class LoveChatIntent {
    APOLOGY, REFUSAL, BOUNDARY, AFFECTION, INVITATION, GRATITUDE,
    DISTRESS, QUESTION, AGREEMENT, DISAGREEMENT, SCHEDULING,
    REASSURANCE, SELF_DISCLOSURE, CASUAL, UNCLEAR
}

private fun loveChatHasAny(text:String, words:List<String>):Boolean =
    words.any { text.contains(it) }

private fun loveChatIntent(message:String):LoveChatIntent {
    val m=message.lowercase()
        .replace(Regex("[^가-힣a-z0-9?!？ㅋㅎㅠㅜ\\s]")," ")
        .replace(Regex("\\s+")," ").trim()
    if(m.isBlank()) return LoveChatIntent.UNCLEAR

    // Score several meanings instead of stopping at the first matching word.
    // This reduces false positives such as "좋아하는 음식" being treated as agreement.
    val scores=LoveChatIntent.values().associateWith { 0 }.toMutableMap()
    fun add(intent:LoveChatIntent, words:List<String>, weight:Int=2) {
        words.forEach { word -> if(m.contains(word)) scores[intent]=(scores[intent] ?: 0)+weight }
    }
    add(LoveChatIntent.BOUNDARY,listOf("연락하지 마","그만해","그만했으면","혼자 있고 싶","시간이 필요해","불편해","부담스러워","선 넘","존중해 줘","만나고 싶지 않아","싫다고 했잖"),5)
    add(LoveChatIntent.APOLOGY,listOf("미안","죄송","사과할게","내가 잘못","내 실수","상처 줬","상처를 줬"),4)
    add(LoveChatIntent.REFUSAL,listOf("못 가","못 갈","갈 수 없어","갈 수 없을","어려울 것 같","이번엔 힘들","안 될 것 같","하고 싶지 않아","참석 못","취소해야","오늘은 안 돼"),4)
    add(LoveChatIntent.AFFECTION,listOf("보고 싶","좋아해","사랑해","그리웠","설레","두근","너와 함께","소중해","매력 있어","예쁘다","멋지다"),4)
    add(LoveChatIntent.INVITATION,listOf("만날래","만나자","데이트","같이 가","함께 가","밥 먹","커피 마시","영화 보","놀러 가","시간 돼"),3)
    add(LoveChatIntent.GRATITUDE,listOf("고마워","감사해","덕분에","챙겨줘서","도와줘서"),3)
    add(LoveChatIntent.DISTRESS,listOf("힘들","속상","우울","불안","걱정돼","외로","서운","화가 나","지쳤","답답","속상했"),3)
    add(LoveChatIntent.REASSURANCE,listOf("괜찮아","천천히 해","기다릴게","부담 갖지","편할 때","네 편","이해해","걱정하지 마"),3)
    add(LoveChatIntent.DISAGREEMENT,listOf("동의하기 어려","그건 아닌","다르게 생각","반대야","그렇지는 않","나는 그렇게 생각하지"),4)
    add(LoveChatIntent.SCHEDULING,listOf("몇 시","시간을 정","일정","주말","평일","다음 주","내일","모레","늦을 것","바쁜 날","가능한 시간"),3)
    add(LoveChatIntent.QUESTION,listOf("언제","어디","무엇","뭐가","어떻게","왜 ","어때","궁금","생각해?","좋아해?","?", "？"),2)
    add(LoveChatIntent.AGREEMENT,listOf("동의해","그렇게 하자","나도 찬성","완전 좋아","좋아,","좋아!","맞아","그래,","그렇지"),2)
    add(LoveChatIntent.SELF_DISCLOSURE,listOf("내 취미","요즘 나는","내가 좋아하는","나는 보통","저는 보통","내 생각에는","내 경험상","나는 ","저는 "),1)
    add(LoveChatIntent.CASUAL,listOf("ㅋㅋ","ㅎㅎ","ㅠㅠ","ㅜㅜ","안녕","잘 자","굿모닝","굿나잇"),2)

    // A clear refusal/boundary must override positive words in the same sentence.
    val boundary=scores[LoveChatIntent.BOUNDARY] ?: 0
    val refusal=scores[LoveChatIntent.REFUSAL] ?: 0
    if(boundary>0 && (boundary>=refusal || boundary>=4)) return LoveChatIntent.BOUNDARY
    if(refusal>=4) return LoveChatIntent.REFUSAL

    // Negated affection/agreement is not positive intent.
    val negatesPositive=Regex("(안|못|별로|그렇게는)\\s*(좋아|괜찮|원해|동의)").containsMatchIn(m)
    if(negatesPositive) {
        scores[LoveChatIntent.DISAGREEMENT]=(scores[LoveChatIntent.DISAGREEMENT] ?: 0)+4
        scores[LoveChatIntent.AFFECTION]=0
        scores[LoveChatIntent.AGREEMENT]=0
    }
    val best=scores.entries.filter { it.value>0 }.sortedWith(
        compareByDescending<Map.Entry<LoveChatIntent,Int>> { it.value }
            .thenBy { it.key.ordinal }
    ).firstOrNull()
    if(best==null) return if(m.length<7) LoveChatIntent.CASUAL else LoveChatIntent.UNCLEAR
    // A tie between unrelated meanings is safer to clarify than to guess.
    val tied=scores.values.count { it>0 && it==best.value }
    if(tied>1 && best.value<5) return LoveChatIntent.UNCLEAR
    return best.key
}

internal fun loveTrainingChatPracticeReply(
    partnerName:String,
    message:String,
    scene:String,
    type:String
):String {
    val m=message.trim()
    if(m.isBlank()) return "$partnerName: 어떤 말을 전하고 싶은지 편하게 적어줘요."
    val intent=loveChatIntent(m)
    val sceneText=scene.lowercase()
    val typeCode=type.uppercase()
    val isExpressive=typeCode in listOf("ENFP","ESFP","ENTP","ESTP")
    val isReserved=typeCode in listOf("INTJ","ISTJ","ISTP","INTP")
    val isWarm=typeCode in listOf("ENFJ","ESFJ","ISFJ","INFJ","INFP","ISFP")
    val response=when(intent) {
        LoveChatIntent.BOUNDARY ->
            "알겠어요. 불편하다고 말해줘서 고마워요. 당신이 정한 선을 존중할게요. 지금은 어떤 방식이 가장 편한지 알려줄 수 있을까요?"
        LoveChatIntent.APOLOGY ->
            "이야기해 줘서 고마워요. 사과하는 마음은 전해졌어요. 무슨 일이 있었는지 서로 차분히 짚어보고, 다음에는 어떻게 하면 좋을지 같이 생각해 봐요."
        LoveChatIntent.REFUSAL ->
            "괜찮아요. 솔직하게 말해줘서 오히려 고마워요. 억지로 맞출 필요는 없어요. 다른 날을 생각해 볼까요, 아니면 이번에는 쉬는 게 좋을까요?"
        LoveChatIntent.AFFECTION ->
            if(isReserved) "그 말 들으니 조금 쑥스럽네요. 마음을 표현해 줘서 고마워요. 나도 우리 사이가 천천히 가까워지는 게 좋아요."
            else "그렇게 말해 주니까 저도 기분이 좋아지네요. 나도 당신과 함께하는 시간이 좋아요. 요즘 특히 기억에 남는 순간이 있어요?"
        LoveChatIntent.INVITATION ->
            if(loveChatHasAny(m.lowercase(),listOf("못","안 돼","어려"))) "마음 써줘서 고마워요. 이번에는 어렵지만 다른 날은 어떨까요? 서로 가능한 시간을 맞춰봐요."
            else "좋아요, 같이하면 즐거울 것 같아요. 어떤 분위기의 장소나 활동을 생각하고 있어요? 시간도 서로 편한 때로 정해봐요."
        LoveChatIntent.GRATITUDE ->
            if(isWarm) "별말씀을요. 그렇게 느껴줬다니 저도 기뻐요. 저 역시 당신이 마음 써준 게 고마웠어요."
            else "고맙다고 말해줘서 고마워요. 나도 기꺼이 한 일이에요. 다음에는 내가 당신에게 도움이 될 수 있는 일이 있을까요?"
        LoveChatIntent.DISTRESS ->
            "그랬군요. 그런 일이 있었다면 마음이 무거웠겠어요. 바로 해결책을 말하기보다 먼저 제대로 듣고 싶어요. 지금은 이야기를 들어주는 게 좋을까요, 같이 방법을 찾아보는 게 좋을까요?"
        LoveChatIntent.QUESTION -> {
            val topic=when {
                loveChatHasAny(m.lowercase(),listOf("취미","쉬는 날","주말","좋아하는")) -> "저는 좋아하는 걸 부담 없이 즐기고, 그 경험을 누군가와 나누는 걸 좋아해요."
                loveChatHasAny(m.lowercase(),listOf("기분","마음","생각","괜찮")) -> "지금은 차분하게 이야기 나눌 수 있어서 좋아요. 물어봐 줘서 고마워요."
                loveChatHasAny(m.lowercase(),listOf("우리","관계","사이")) -> "서로의 마음을 추측하기보다 솔직하게 묻고 답할 수 있는 관계면 좋겠어요."
                else -> "음, 좋은 질문이네요. 제 생각은 이래요. 서로 입장이 다를 수도 있으니 당신 생각도 듣고 싶어요."
            }
            "$topic 질문해 준 이유도 궁금해요. 당신은 어떻게 생각해요?"
        }
        LoveChatIntent.AGREEMENT ->
            if(isExpressive) "좋아요! 같은 생각이라니 반갑네요. 그럼 우리 그 방향으로 한번 해봐요. 당신은 어떤 부분부터 시작하고 싶어요?"
            else "의견이 같아서 다행이에요. 그럼 서로 기대하는 부분을 한번 맞춰보고, 편한 방식으로 진행해 봐요."
        LoveChatIntent.DISAGREEMENT ->
            "다르게 생각할 수 있죠. 솔직하게 말해줘서 고마워요. 제가 놓친 부분이 있을 수도 있으니 어떤 점에서 생각이 다른지 듣고 싶어요."
        LoveChatIntent.SCHEDULING ->
            "일정을 알려줘서 고마워요. 무리하지 않는 게 좋죠. 가능한 시간대를 두세 개 정도 알려주면 서로 맞춰볼게요."
        LoveChatIntent.REASSURANCE ->
            "그렇게 배려해 주니 마음이 놓여요. 고마워요. 저도 서두르지 않고 서로 편한 속도로 이야기하고 싶어요."
        LoveChatIntent.SELF_DISCLOSURE ->
            if(isReserved) "그런 이야기를 들으니 당신을 조금 더 알게 된 것 같아요. 그걸 좋아하게 된 계기가 있었어요?"
            else "오, 그런 면이 있군요! 이야기해 줘서 고마워요. 그중에서도 요즘 가장 즐겁게 느끼는 순간은 언제예요?"
        LoveChatIntent.CASUAL ->
            if(m.contains("ㅋㅋ") || m.contains("ㅎㅎ")) "하하, 그러게요. 덕분에 저도 웃었어요. 오늘은 어떻게 보내고 있어요?"
            else "응, 편하게 이야기해요. 오늘은 어떤 하루였어요?"
        LoveChatIntent.UNCLEAR ->
            when {
                m.length<15 -> "그 말에 어떤 마음을 담았는지 궁금해요. 조금만 더 설명해 줄래요?"
                isWarm -> "무슨 뜻인지 더 잘 이해하고 싶어요. 특히 당신에게 중요한 부분이 어디인지 조금 더 들려줘요."
                isExpressive -> "오, 그렇게 생각했군요! 그 이야기를 조금 더 듣고 싶어요. 어떤 계기로 그런 생각이 들었어요?"
                else -> "이야기해 줘서 고마워요. 제가 제대로 이해했는지 확인하고 싶어요. 당신이 가장 전하고 싶었던 핵심은 무엇인가요?"
            }
    }
    val sceneFollowUp=when {
        loveChatHasAny(sceneText,listOf("오해","서운","다툼","갈등")) && intent !in listOf(LoveChatIntent.APOLOGY,LoveChatIntent.BOUNDARY,LoveChatIntent.DISTRESS) ->
            " 그때 서로 어떤 부분을 다르게 받아들였는지도 차분히 확인해 보면 좋겠어요."
        loveChatHasAny(sceneText,listOf("연락","답장","읽씹","늦게")) && intent !in listOf(LoveChatIntent.BOUNDARY,LoveChatIntent.SCHEDULING) ->
            " 연락 빈도보다 서로 편안하게 느끼는 방식이 무엇인지 맞춰보고 싶어요."
        loveChatHasAny(sceneText,listOf("약속","데이트","만남","시간")) && intent==LoveChatIntent.INVITATION ->
            " 장소와 시간은 둘 다 부담 없는 쪽으로 정해요."
        loveChatHasAny(sceneText,listOf("고백","호감","마음")) && intent==LoveChatIntent.AFFECTION ->
            " 서로 같은 속도인지도 천천히 확인해 가면 좋겠어요."
        else -> ""
    }
    val personaTone=when {
        isExpressive -> ""
        isReserved && intent in listOf(LoveChatIntent.AFFECTION,LoveChatIntent.CASUAL) -> ""
        else -> ""
    }
    return "$partnerName: $response$sceneFollowUp$personaTone"
}
internal fun loveTrainingLetterReply(type:String, choiceIndex:Int, partnerName:String):String {
    val response=when(type) {
        "ENFP" -> listOf("와, 답장을 기다렸어요! 다음엔 서로의 취향을 하나씩 공유해요.","좋아요! 부담 없이 즐거운 이야기를 계속 만들어가요.","당신의 이야기도 듣고 싶어요. 편한 만큼 들려주세요.","물론이죠. 답장은 천천히 해도 괜찮아요.")[choiceIndex.coerceIn(0,3)]
        "ENFJ" -> listOf("마음을 나눠줘서 고마워요. 당신의 생각도 세심하게 듣고 싶어요.","서로 편안한 속도를 확인하며 따뜻하게 이어가요.","당신의 이야기를 존중하며 귀 기울일게요.","괜찮아요. 당신의 마음과 시간이 먼저예요.")[choiceIndex.coerceIn(0,3)]
        "ENTP" -> listOf("흥미로운 답장이네요! 그 생각의 이유도 더 들어보고 싶어요.","좋아요. 서로 다른 관점을 나누면 더 재미있겠어요.","당신만의 관점을 들려주세요. 반론도 환영이에요!","좋아요, 답할 준비가 될 때 새로운 질문을 가져올게요.")[choiceIndex.coerceIn(0,3)]
        "ENTJ" -> listOf("솔직하게 말해줘서 고마워요. 서로의 기대를 명확히 알아가요.","좋아요. 가능한 속도와 방식을 함께 조율해 봐요.","당신의 생각을 먼저 듣고 존중하겠어요.","알겠어요. 서두르지 않고 기다릴게요.")[choiceIndex.coerceIn(0,3)]
        "ESFP" -> listOf("답장만으로도 기분이 좋아졌어요! 다음엔 즐거운 이야기도 나눠요.","좋아요! 작은 즐거움을 함께 찾아봐요.","당신의 하루에서 재미있었던 일도 들려주세요.","괜찮아요! 편해질 때 이야기해요.")[choiceIndex.coerceIn(0,3)]
        "ESFJ" -> listOf("답장해줘서 고마워요. 서로의 하루를 자주 살펴봐요.","좋아요. 작은 배려를 주고받으며 가까워져요.","당신의 이야기도 소중히 듣고 기억할게요.","물론이에요. 편안할 때 답해줘도 충분해요.")[choiceIndex.coerceIn(0,3)]
        "ESTP" -> listOf("좋아요! 다음엔 가볍게 함께 해볼 만한 걸 찾아봐요.","말보다 경험으로 천천히 알아가도 좋겠어요.","당신이 좋아하는 활동부터 알려주세요.","알겠어요. 준비되면 편하게 이야기해요.")[choiceIndex.coerceIn(0,3)]
        "ESTJ" -> listOf("고마워요. 서로 지킬 수 있는 약속부터 차근차근 정해봐요.","좋아요. 부담 없는 연락 방식부터 맞춰가요.","당신의 기준도 분명히 듣고 싶어요.","괜찮아요. 정해진 속도보다 서로의 동의가 중요하죠.")[choiceIndex.coerceIn(0,3)]
        "INFP" -> listOf("진심을 나눠줘서 고마워요. 그 마음을 소중히 간직할게요.","천천히 마음을 열어가도 좋아요. 당신의 속도를 존중해요.","당신의 이야기를 판단하지 않고 듣고 싶어요.","괜찮아요. 마음이 준비될 때까지 기다릴게요.")[choiceIndex.coerceIn(0,3)]
        "INFJ" -> listOf("당신의 생각을 조금 더 깊이 이해할 수 있어 기뻐요.","서로의 가치와 속도를 존중하며 이어가요.","말하지 않은 마음까지 단정하지 않고 물어볼게요.","물론이에요. 침묵도 존중받아야 하니까요.")[choiceIndex.coerceIn(0,3)]
        "INTP" -> listOf("좋은 관점이에요. 그 생각을 더 탐구해 보고 싶네요.","서로 질문하고 답하면서 자연스럽게 알아가요.","당신의 생각을 논리와 감정 모두 열린 마음으로 들을게요.","좋아요. 답이 떠오를 때 편하게 이야기해요.")[choiceIndex.coerceIn(0,3)]
        "INTJ" -> listOf("명확하고 솔직한 답변 고마워요. 신뢰를 차근차근 쌓아가요.","좋아요. 서로 중요하게 여기는 기준을 존중해요.","당신의 가치관을 충분히 이해하고 싶어요.","알겠어요. 개인의 시간과 경계를 존중할게요.")[choiceIndex.coerceIn(0,3)]
        "ISFP" -> listOf("따뜻한 답장이네요. 작은 순간을 함께 소중히 여겨요.","좋아요. 부담 없이 자연스럽게 가까워져요.","당신이 편한 방식으로 마음을 표현해 주세요.","괜찮아요. 편안해질 때까지 기다릴게요.")[choiceIndex.coerceIn(0,3)]
        "ISFJ" -> listOf("답장해줘서 고마워요. 당신의 마음을 세심히 살필게요.","서로에게 무리가 되지 않는 꾸준함을 만들어가요.","당신의 하루와 작은 이야기도 소중히 듣고 싶어요.","물론이죠. 답장에 부담을 느끼지 않았으면 해요.")[choiceIndex.coerceIn(0,3)]
        "ISTP" -> listOf("좋아요. 부담 없이 편하게 이야기하다가 함께 경험도 나눠요.","각자의 공간을 지키면서 자연스럽게 알아가요.","당신이 좋아하는 것을 직접 보여줘도 좋아요.","알겠어요. 필요할 때 편하게 연락해요.")[choiceIndex.coerceIn(0,3)]
        else -> listOf("솔직한 답변 고마워요. 서로의 약속을 소중히 여겨요.","좋아요. 차근차근 신뢰를 쌓아가요.","당신의 생각도 충분히 듣고 싶어요.","괜찮아요. 준비될 때까지 기다릴게요.")[choiceIndex.coerceIn(0,3)]
    }
    return "$partnerName: $response"
}

internal fun loveTrainingDialogueReply(type:String, thoughtful:Boolean, unsure:Boolean, partnerName:String):String {
    val normalized=type.uppercase()
    val thoughtfulReplies=mapOf(
        "ENFP" to "그렇게 말해주니 마음이 환해져요. 이 이야기를 계기로 새로운 즐거움도 함께 찾아보고 싶어요!",
        "ENFJ" to "제 마음을 세심하게 살펴줘서 고마워요. 당신이 느끼는 점도 충분히 듣고 싶어요.",
        "ENTP" to "흥미로운 접근이에요. 그 생각이 나온 이유를 서로 질문하면서 더 알아가 봐요.",
        "ENTJ" to "핵심을 분명하게 짚어줘서 고마워요. 서로 지킬 수 있는 방법을 구체적으로 정해봐요.",
        "ESFP" to "그 말 들으니 같이 웃을 수 있는 장면이 떠올라요. 작은 경험부터 함께 만들어 봐요!",
        "ESFJ" to "제 상황까지 생각해줘서 고마워요. 저도 당신의 하루를 세심하게 살피고 싶어요.",
        "ESTP" to "좋아요. 부담 없는 선에서 직접 해보고, 서로 어땠는지 솔직하게 나눠봐요.",
        "ESTJ" to "서로의 기준을 확인하니 한결 명확해졌어요. 약속할 수 있는 부분부터 정리해요.",
        "INFP" to "그 말이 오래 마음에 남을 것 같아요. 서두르지 않고 진심을 조금씩 나누고 싶어요.",
        "INFJ" to "말에 담긴 의미를 함께 살펴줘서 고마워요. 서로의 가치와 마음을 더 깊이 이해해 봐요.",
        "INTP" to "생각해 볼 만한 관점이네요. 결론을 서두르지 말고 여러 가능성을 차분히 살펴봐요.",
        "INTJ" to "일관된 태도와 솔직한 설명이 신뢰를 만든다고 생각해요. 말한 내용을 행동으로 이어가 봐요.",
        "ISFP" to "편안하게 마음을 나눌 수 있어 좋았어요. 오늘의 작은 순간도 소중히 간직할게요.",
        "ISFJ" to "제 부담까지 헤아려줘서 고마워요. 서로 무리하지 않는 꾸준한 배려를 이어가요.",
        "ISTP" to "복잡하게 만들지 않고 현실적으로 생각해줘서 좋네요. 가능한 방법을 하나씩 시도해 봐요.",
        "ISTJ" to "차분하게 확인해줘서 고마워요. 서로 합의한 내용은 책임 있게 지켜가면 좋겠어요."
    )
    val otherReplies=mapOf(
        "ENFP" to "그 생각도 재미있네요! 다른 방법도 떠올려 보면서 편하게 이야기해요.",
        "ENFJ" to "그렇게 느낄 수도 있겠어요. 제가 놓친 부분이 있는지 조금 더 듣고 싶어요.",
        "ENTP" to "저와 관점이 다르군요. 어느 지점에서 생각이 갈리는지 비교해 보면 좋겠어요.",
        "ENTJ" to "의견 차이를 확인했으니 기준과 현실적인 대안을 함께 살펴보죠.",
        "ESFP" to "아, 그런 느낌이었군요. 서로 편한 방법을 찾아서 즐겁게 이어가요.",
        "ESFJ" to "그 마음도 이해해 보려고 해요. 서로에게 필요한 배려가 무엇인지 이야기해요.",
        "ESTP" to "생각이 다를 수 있죠. 가능한 선택지를 놓고 직접 비교해 봐요.",
        "ESTJ" to "서로의 이유를 확인하고 실행할 수 있는 기준을 정하면 좋겠어요.",
        "INFP" to "다르게 느낀 이유도 소중해요. 판단하지 않고 천천히 더 들어보고 싶어요.",
        "INFJ" to "표현 뒤에 어떤 경험이 있었는지 궁금해요. 의미를 확인하며 대화해요.",
        "INTP" to "아직 정보가 더 필요할 수도 있겠네요. 질문을 나누며 판단을 보류해도 좋아요.",
        "INTJ" to "다른 관점을 확인했으니 근거와 전제를 차분히 비교해 봐요.",
        "ISFP" to "서로 다르게 느낄 수 있어요. 편안한 방식으로 조금 더 이야기해 봐요.",
        "ISFJ" to "그렇게 생각한 이유도 듣고 싶어요. 서로의 입장을 놓치지 않도록 해요.",
        "ISTP" to "그럴 수도 있겠네요. 말로 단정하기보다 상황을 더 확인해 봐요.",
        "ISTJ" to "사실을 조금 더 확인한 뒤 판단해도 늦지 않아요. 차근차근 살펴봐요."
    )
    val response=when {
        unsure -> "괜찮아요. 아직 모르는 건 자연스러운 일이에요. 추측하지 않아도 되고, 궁금한 점을 확인하면서 천천히 알아가요."
        thoughtful -> thoughtfulReplies[normalized] ?: "제 마음을 존중해줘서 고마워요. 서로의 생각을 차분히 나눠봐요."
        else -> otherReplies[normalized] ?: "서로의 생각이 다를 수 있어요. 이유를 확인하며 편안하게 이야기해요."
    }
    return "$partnerName: $response"
}

private fun loveTrainingCharacter(type:String):LoveTrainingCharacter {
    val profile=when(type) {
        "ENFP" -> listOf("하린","반짝이는 아이디어 메이커","🌷","밝고 다정하게 이야기를 넓혀 가요.","새로운 경험을 함께하며 가까워져요.")
        "ENFJ" -> listOf("서윤","마음을 살피는 리더","🌸","따뜻하게 질문하고 상대의 마음을 확인해요.","서로의 마음을 나누며 천천히 가까워져요.")
        "ENTP" -> listOf("도윤","재치 있는 토론가","🦊","재미있는 질문과 재치 있는 농담을 좋아해요.","호기심을 나누며 자연스럽게 가까워져요.")
        "ENTJ" -> listOf("시온","당당한 목표 지향가","🦅","분명하고 솔직한 대화를 선호해요.","서로의 목표와 시간을 존중하며 가까워져요.")
        "ESFP" -> listOf("유나","오늘을 즐기는 분위기 메이커","🦋","생생한 경험과 즐거운 반응을 나눠요.","함께하는 즐거운 순간을 통해 가까워져요.")
        "ESFJ" -> listOf("지민","세심한 다정이","🐰","작은 안부와 구체적인 배려를 소중히 여겨요.","꾸준한 관심과 약속으로 신뢰를 쌓아요.")
        "ESTP" -> listOf("태오","솔직한 행동파","🐯","간결하고 직접적인 대화를 편하게 느껴요.","함께 활동하며 서로를 알아가요.")
        "ESTJ" -> listOf("준호","믿음직한 계획가","🐻","명확한 약속과 책임감 있는 태도를 중요하게 여겨요.","일관된 행동으로 안정감을 쌓아요.")
        "INFP" -> listOf("나린","감성적인 이야기 수집가","🧸","진심이 담긴 말과 섬세한 감정 표현을 좋아해요.","안전하고 편안한 분위기에서 마음을 열어요.")
        "INFJ" -> listOf("이안","깊은 마음의 관찰자","🦢","말의 의미와 진정성 있는 대화를 소중히 여겨요.","서로의 가치관을 이해하며 깊어져요.")
        "INTP" -> listOf("은우","호기심 많은 사색가","🐱","흥미로운 주제와 생각을 나누는 대화를 좋아해요.","서로의 생각을 존중하며 천천히 가까워져요.")
        "INTJ" -> listOf("현우","차분한 전략가","🐺","논리적이고 목적이 분명한 대화를 편하게 느껴요.","신뢰와 일관성을 바탕으로 관계를 쌓아요.")
        "ISFP" -> listOf("채원","조용한 감성 예술가","🦌","부드럽고 부담 없는 표현에 마음을 열어요.","작은 순간을 함께하며 자연스럽게 가까워져요.")
        "ISFJ" -> listOf("수아","따뜻한 배려가","🐣","세심한 관심과 안정적인 태도를 소중히 여겨요.","꾸준한 배려와 신뢰로 마음을 나눠요.")
        "ISTP" -> listOf("건우","담백한 문제 해결사","🐼","간결하고 실용적인 대화를 선호해요.","각자의 공간을 존중하며 경험을 나눠요.")
        else -> listOf("민재","차분한 원칙주의자","🦉","구체적이고 솔직한 대화를 편하게 느껴요.","약속을 지키며 천천히 신뢰를 쌓아요.")
    }
    return LoveTrainingCharacter(profile[0],profile[1],profile[2],profile[3],profile[4])
}

@Composable
internal fun LoveTrainingTowerExperienceScreen(
    accessToken:String,
    modifier:Modifier=Modifier,
    onBack:()->Unit,
    initialMode:String="talk",
    coreReport:LoveDnaReport?=null
) {
    val context= LocalContext.current
    val scope = rememberCoroutineScope()
    var playerAppearance by remember { mutableStateOf(SharedCharacterAppearance()) }
    LaunchedEffect(accessToken) {
        context.profileDataStore.data.collect { prefs ->
            playerAppearance = SharedCharacterAppearance(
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
    val modes=listOf(
        LoveTrainingMode("talk","NBTI 관계 대화","성향별 상대와 대화 연습","💗",loveTrainingTalkQuestIds),
        LoveTrainingMode("chat","카톡 연애 · LOVE TALK","메시지와 답장 연습","💬",loveTrainingChatQuestIds),
        LoveTrainingMode("story","연애 상황극","데이트·갈등·화해 장면 연습","🌹",loveTrainingStoryQuestIds),
        LoveTrainingMode("growth","연애 능력 성장","6가지 관계 역량 확인","✨",emptyList())
    )
    val nbtiTypes=listOf("ENFP","ENFJ","ENTP","ENTJ","ESFP","ESFJ","ESTP","ESTJ","INFP","INFJ","INTP","INTJ","ISFP","ISFJ","ISTP","ISTJ")
    var selectedType by rememberSaveable { mutableStateOf("INFP") }
    var selectedChatScenario by rememberSaveable { mutableStateOf("첫 연락") }
    var selectedChatDifficulty by rememberSaveable { mutableStateOf("보통") }
    var chatStarted by rememberSaveable { mutableStateOf(false) }
    var selectedStoryScenario by rememberSaveable { mutableStateOf("첫 만남과 설렘") }
    var storyStarted by rememberSaveable { mutableStateOf(false) }
    var storyBranchMemory by rememberSaveable { mutableStateOf("") }
    var selectedMode by rememberSaveable(initialMode) { mutableStateOf(initialMode) }
    val storyAnswers = remember(selectedMode,selectedType,selectedStoryScenario) { mutableStateMapOf<String,Int>() }
    val storyCompletedQuestIds = remember(selectedMode,selectedType,selectedStoryScenario) { mutableStateListOf<String>() }
    var questionIndex by rememberSaveable(selectedMode,selectedType,selectedChatScenario,selectedStoryScenario) { mutableIntStateOf(0) }
    var selectedAnswer by rememberSaveable(selectedMode,selectedType,selectedChatScenario,selectedStoryScenario) { mutableIntStateOf(-1) }
    var showFeedback by rememberSaveable(selectedMode,selectedType,selectedChatScenario,selectedStoryScenario) { mutableStateOf(false) }
    var loveTalkMessages by rememberSaveable(selectedType,selectedChatScenario) { mutableStateOf(emptyList<String>()) }
    val loveTalkScrollState=rememberScrollState()
    var completedCount by rememberSaveable { mutableIntStateOf(0) }
    var progress by remember(accessToken) { mutableStateOf(CharacterQuestProgressStore.load(context,accessToken)) }
    val totalCharacterXp=progress.totalXp.coerceAtLeast(0)
    var rewardMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var rewardXp by rememberSaveable { mutableIntStateOf(0) }
    var rewardAffinity by rememberSaveable { mutableIntStateOf(0) }
    // Re-entering a training route always starts a fresh one-question session.
    // Saveable state may otherwise restore a previous route's terminal question index.
    LaunchedEffect(initialMode) {
        selectedMode=initialMode
        questionIndex=0
        selectedAnswer=-1
        showFeedback=false
        chatStarted=false
        storyStarted=false
        storyBranchMemory=""
        loveTalkMessages=emptyList()
        rewardMessage=null
        completedCount=0
    }
    val affinityPrefs=context.getSharedPreferences("love_training_relationships",android.content.Context.MODE_PRIVATE)
    val storageId=remember(accessToken) { loveTrainingAccountStorageId(accessToken).also { migrateLoveTrainingStorageKeys(affinityPrefs,accessToken,it) } }
    val affinityKey="affinity_"+storageId+"_"+selectedType
    var sessionAffinity by remember(selectedType,accessToken) { mutableIntStateOf(affinityPrefs.getInt(affinityKey,0).coerceIn(0,10)) }
    val character=loveTrainingCharacter(selectedType).copy(name=loveTrainingPartnerName(selectedType,playerAppearance.avatarGender))
    val encounterKey="encounters_"+storageId+"_"+selectedType
    val encounterDateKey="last_encounter_"+storageId+"_"+selectedType
    val todayKey=java.text.SimpleDateFormat("yyyyMMdd",java.util.Locale.US).format(java.util.Date())
    var encounterCount by remember(selectedType,accessToken) { mutableIntStateOf(affinityPrefs.getInt(encounterKey,0)) }
    var lastEncounterDate by remember(selectedType,accessToken) { mutableStateOf(affinityPrefs.getString(encounterDateKey,"").orEmpty()) }
    var encounterMessage by rememberSaveable(selectedType) { mutableStateOf<String?>(null) }
    var selectedDatePlace by rememberSaveable(selectedType) { mutableStateOf<String?>(null) }
    var dateStoryResult by rememberSaveable(selectedType) { mutableStateOf<String?>(null) }
    val memoryKey="date_memories_"+storageId+"_"+selectedType
    var showAllMemories by rememberSaveable(selectedType) { mutableStateOf(false) }
    var showCompanionPanels by rememberSaveable(selectedMode) { mutableStateOf(loveTrainingCompanionPanelInitiallyExpanded(selectedMode)) }
    var dateMemories by remember(selectedType,accessToken) {
        mutableStateOf(runCatching {
            val saved=affinityPrefs.getString(memoryKey,"[]") ?: "[]"
            val array=org.json.JSONArray(saved)
            (0 until array.length()).map { array.getString(it) }
        }.getOrDefault(emptyList()))
    }
    val hasMetToday=lastEncounterDate==todayKey
    val encounterScenes=listOf(
        "첫 만남의 인사" to "${character.name}: 오늘은 서로의 취향을 하나씩 알아가 볼까요? 좋아하는 작은 행복이 무엇인지 궁금해요.",
        "두 번째 만남" to "${character.name}: 지난번 나눈 이야기가 생각났어요. 요즘 새롭게 관심이 생긴 일이 있나요?",
        "함께하는 산책" to "${character.name}: 날씨 좋은 날 천천히 산책하며 이야기하면 좋겠어요. 걷는 속도도 서로 맞춰봐요.",
        "마음을 나누는 데이트" to "${character.name}: 오늘은 서로에게 편안한 데이트를 상상해봐요. 무엇을 하든 서로의 의견이 중요하니까요."
    )
    val avatarScale by animateFloatAsState(
        targetValue=if(showFeedback) 1.12f else 1f,
        animationSpec=spring(dampingRatio=0.48f,stiffness=360f),
        label="training-character-reaction"
    )
    val unlockedEpisodes=listOf("첫 번째 설렘","마음이 통하는 순간","서로의 다름 이해하기","함께 만드는 약속")
        .take(loveTrainingUnlockedEpisodeCount(sessionAffinity))
    val relationshipStage = when {
        sessionAffinity >= 10 -> "마음이 통하는 사이"
        sessionAffinity >= 6 -> "서로 알아가는 사이"
        sessionAffinity >= 2 -> "호감이 싹트는 사이"
        else -> "첫 만남"
    }
    val mode=modes.first { it.id==selectedMode }
    val questPool=remember(selectedMode,selectedType,selectedChatScenario,selectedStoryScenario,storyBranchMemory) {
        if(selectedMode=="talk") loveTrainingNbtiQuestionPool(selectedType,mode.questIds)
        else if(selectedMode=="chat") {
            val scenarioIndex=loveTalkScenarios.indexOfFirst { it.title==selectedChatScenario }.coerceAtLeast(0)+1
            loveTrainingQuestSequence(mode.questIds).mapIndexed { index, source ->
                source.copy(
                    id=source.id+"_scenario_"+scenarioIndex,
                    title=if(index==0) selectedChatScenario else source.title
                )
            }
        } else if(selectedMode=="story") loveTrainingStoryQuestPool(selectedStoryScenario,mode.questIds,storyBranchMemory)
        else loveTrainingQuestSequence(mode.questIds)
    }
    val missingQuestIds=remember(selectedMode) {
        if(selectedMode=="talk") emptyList() else loveTrainingMissingQuestIds(mode.questIds)
    }
    val quest=questPool.getOrNull(questionIndex)
    // Guard against a restored index that no longer belongs to this mode/scenario.
    LaunchedEffect(selectedMode,selectedType,selectedChatScenario,selectedStoryScenario,chatStarted,storyStarted,questPool.size) {
        if(questionIndex<0 || questionIndex>questPool.size) {
            questionIndex=0
            selectedAnswer=-1
            showFeedback=false
        }
    }
    val selectedQuestAnswerIndex=if(selectedMode=="chat" && quest!=null) loveTrainingChatOptionIndices(quest).getOrNull(selectedAnswer) ?: -1 else selectedAnswer
    LaunchedEffect(selectedMode,selectedType,quest?.id,chatStarted,selectedChatScenario) {
        if(selectedMode=="chat" && chatStarted && quest!=null && !loveTalkMessages.contains("#"+quest.id)) {
            loveTalkMessages=loveTalkMessages + listOf("#"+quest.id,"P|"+loveTrainingChatIncomingMessage(quest,selectedChatScenario,questionIndex==0))
        }
    }
    LaunchedEffect(selectedMode,loveTalkMessages.size) {
        if(selectedMode=="chat") loveTalkScrollState.animateScrollTo(loveTalkScrollState.maxValue)
    }
    val reaction=when {
        !showFeedback -> "😊"
        selectedQuestAnswerIndex==quest?.thoughtfulOption -> "🥰"
        quest?.let { selectedQuestAnswerIndex==it.unsureOption || it.options.getOrNull(selectedQuestAnswerIndex).orEmpty().contains("잘 모르겠어요") }==true -> "🙂"
        else -> "🤔"
    }
    val partnerMood = when {
        !showFeedback -> "gentle"
        selectedQuestAnswerIndex==quest?.thoughtfulOption -> "warm"
        quest?.let { selectedQuestAnswerIndex==it.unsureOption || it.options.getOrNull(selectedQuestAnswerIndex).orEmpty().contains("잘 모르겠어요") }==true -> "gentle"
        else -> "thinking"
    }
    val partnerExpression = loveTrainingPartnerExpression(playerAppearance.avatarGender, partnerMood)
    var episodeChoice by rememberSaveable(selectedType, sessionAffinity >= 10, sessionAffinity >= 6, sessionAffinity >= 2) { mutableStateOf<String?>(null) }
    var episodeReply by rememberSaveable(selectedType, sessionAffinity >= 10, sessionAffinity >= 6, sessionAffinity >= 2) { mutableStateOf<String?>(null) }
    var showCharacterInitiatedEvent by rememberSaveable(selectedType) { mutableStateOf(false) }
    var selectedEventReply by rememberSaveable(selectedType) { mutableStateOf<String?>(null) }
    var selectedEventReplyText by rememberSaveable(selectedType) { mutableStateOf<String?>(null) }
    val letterStage=when {
        sessionAffinity>=10 -> "promise"
        sessionAffinity>=6 -> "understanding"
        sessionAffinity>=2 -> "spark"
        else -> "first_meet"
    }
    val specialEventText=loveTrainingCharacterOpeningLine(selectedType,letterStage,character.name)
    val totalCompleted=progress.completedQuestIds.count { it.startsWith("tower_") }
    val attributeLabels=listOf(
        "empathy" to "공감 능력",
        "boundaries" to "경계 존중",
        "trust" to "신뢰 형성",
        "insight" to "관계 통찰",
        "pattern" to "패턴 이해",
        "evidence" to "상황 판단"
    )

    val characterLevel=loveCharacterLevelSnapshot(totalCharacterXp)
    val growthValues=attributeLabels.map { (key,label) -> Triple(key,label,progress.attributePoints[key] ?: 0) }
    val totalGrowthPoints=growthValues.sumOf { it.third }
    val growthSnapshot=loveTrainingGrowthSnapshot(totalGrowthPoints)
    val weakestGrowth=growthValues.minByOrNull { it.third } ?: Triple("empathy","공감 능력",0)
    val strongestGrowth=growthValues.maxByOrNull { it.third } ?: Triple("empathy","공감 능력",0)
    fun switchMode(id:String) {
        if(selectedMode==id) return
        selectedMode=id
        questionIndex=0
        if(id=="chat") { loveTalkMessages=emptyList(); chatStarted=false }
        if(id=="story") { storyStarted=false; storyBranchMemory="" }
        selectedAnswer=-1
        showFeedback=false
        completedCount=0
        rewardMessage=null
        episodeChoice=null
        episodeReply=null
        showCharacterInitiatedEvent=false
        selectedEventReply=null
        selectedEventReplyText=null
        selectedDatePlace=null
        dateStoryResult=null
    }
    fun finishAnswer() {
        val current=quest ?: return
        val originalAnswerIndex=if(selectedMode=="chat") loveTrainingChatOptionIndices(current).getOrNull(selectedAnswer) ?: return else selectedAnswer
        if(originalAnswerIndex !in current.options.indices) return
        if(selectedMode=="story") {
            val chosen=current.options[originalAnswerIndex]
            storyBranchMemory=when {
                chosen.contains("공감") || chosen.contains("마음") || chosen.contains("감정") -> "상대의 감정을 먼저 살피는 선택을 했어요. 다음 장면에서는 서로 마음을 조금 더 솔직하게 나눠요."
                chosen.contains("시간") || chosen.contains("기다") || chosen.contains("존중") -> "상대에게 생각할 여유와 선택권을 주었어요. 다음 장면에서는 편안한 속도로 관계를 이어가요."
                chosen.contains("솔직") || chosen.contains("직접") || chosen.contains("분명") -> "내 마음을 분명하게 표현했어요. 다음 장면에서는 서로의 생각을 확인해요."
                current.thoughtfulOption>=0 && current.thoughtfulOption==originalAnswerIndex -> "서로의 입장을 함께 고려했어요. 다음 장면에서는 신뢰가 쌓이는 계기를 만들어 봐요."
                else -> "조금 다른 방식으로 마음을 전했어요. 다음 장면에서 상대의 반응을 살펴보고 다시 조율해요."
            }
        }
        val unsure=originalAnswerIndex==current.unsureOption || current.options[originalAnswerIndex].contains("잘 모르겠어요")
        val thoughtful=current.thoughtfulOption>=0 && originalAnswerIndex==current.thoughtfulOption
        if(selectedMode=="chat") {
            val chosenMessage=current.options[originalAnswerIndex]
            loveTalkMessages=loveTalkMessages + listOf(
                "M|"+chosenMessage,
                "P|"+loveTrainingChatPracticeReply(character.name,chosenMessage,current.title,selectedType).substringAfter(": ")
            )
        }
        val questId="tower_"+selectedMode+"_"+current.id
        val wasCompleted=questId in progress.completedQuestIds
        val previousXp=progress.totalXp
        val previousAffinity=progress.romanceAffinity
        progress=CharacterQuestProgressStore.complete(
            context=context,
            token=accessToken,
            quest=questId,
            realm="romantic",
            attribute=current.attribute,
            bonus=thoughtful,
            score=loveTrainingGrowthScore(thoughtful,unsure),
            selectedAnswer=originalAnswerIndex,
            healthDamage=0,
            affinityGain=if(thoughtful) 2 else 0
        )
        rewardXp=(progress.totalXp-previousXp).coerceAtLeast(0)
        rewardAffinity=(progress.romanceAffinity-previousAffinity).coerceAtLeast(0)
        completedCount+=if(wasCompleted) 0 else 1
        if (!wasCompleted && thoughtful) {
            sessionAffinity = loveTrainingNextAffinity(sessionAffinity,2)
            affinityPrefs.edit().putInt(affinityKey,sessionAffinity).apply()
            // Save a meaningful training moment to the same illustrated memory album as dates.
            val sceneDate=java.text.SimpleDateFormat("yyyy.MM.dd",java.util.Locale.KOREA).format(java.util.Date())
            val sceneMemory="$sceneDate · 마음이 통하는 순간\n$selectedType 상대와의 대화 훈련: ${current.title}\n나의 선택: ${current.options[originalAnswerIndex]}\n${character.name}: 서로의 마음을 존중하며 한 걸음 가까워졌어요."
            dateMemories=(dateMemories+sceneMemory).takeLast(20)
            val savedScenes=org.json.JSONArray()
            dateMemories.forEach { savedScenes.put(it) }
            affinityPrefs.edit().putString(memoryKey,savedScenes.toString()).apply()
        }
        showFeedback=true
        rewardMessage=if(wasCompleted) "이번 상황은 이미 훈련한 기록이 있어. 다시 연습하며 대화법을 익혀보자." else if(unsure) "모르는 것을 인정한 것도 좋은 선택이야. 정답 점수 대신 경험을 쌓았어." else if(thoughtful) "상대의 마음과 선택권을 함께 고려했어. 기본 보상 60 XP와 성찰 보너스 20 XP를 획득했어!" else "선택의 결과를 살펴보고 다음에는 다른 접근도 연습해 보자. 기본 경험치 60 XP를 획득했어."
    }
    fun finishStoryAnswer(current:RelationshipQuest,answerIndex:Int) {
        if(answerIndex !in current.options.indices) return
        val questId="tower_story_"+current.id
        if(questId in storyCompletedQuestIds) return
        val chosen=current.options[answerIndex]
        storyBranchMemory=when {
            chosen.contains("공감") || chosen.contains("마음") || chosen.contains("감정") -> "상대의 감정을 먼저 살피는 선택을 했어요. 다음 장면에서는 서로 마음을 조금 더 솔직하게 나눠요."
            chosen.contains("시간") || chosen.contains("기다") || chosen.contains("존중") -> "상대에게 생각할 여유와 선택권을 주었어요. 다음 장면에서는 편안한 속도로 관계를 이어가요."
            chosen.contains("솔직") || chosen.contains("직접") || chosen.contains("분명") -> "내 마음을 분명하게 표현했어요. 다음 장면에서는 서로의 생각을 확인해요."
            current.thoughtfulOption>=0 && current.thoughtfulOption==answerIndex -> "서로의 입장을 함께 고려했어요. 다음 장면에서는 신뢰가 쌓이는 계기를 만들어 봐요."
            else -> "조금 다른 방식으로 마음을 전했어요. 다음 장면에서 상대의 반응을 살펴보고 다시 조율해요."
        }
        val unsure=answerIndex==current.unsureOption || current.options[answerIndex].contains("잘 모르겠어요")
        val thoughtful=current.thoughtfulOption>=0 && current.thoughtfulOption==answerIndex
        val wasCompleted=questId in progress.completedQuestIds
        val previousXp=progress.totalXp
        val previousAffinity=progress.romanceAffinity
        progress=CharacterQuestProgressStore.complete(
            context=context,token=accessToken,quest=questId,realm="romantic",
            attribute=current.attribute,bonus=thoughtful,
            score=loveTrainingGrowthScore(thoughtful,unsure),selectedAnswer=answerIndex,
            healthDamage=0,affinityGain=if(thoughtful) 2 else 0
        )
        rewardXp=(progress.totalXp-previousXp).coerceAtLeast(0)
        rewardAffinity=(progress.romanceAffinity-previousAffinity).coerceAtLeast(0)
        if(!wasCompleted && thoughtful) {
            sessionAffinity=loveTrainingNextAffinity(sessionAffinity,2)
            affinityPrefs.edit().putInt(affinityKey,sessionAffinity).apply()
            val sceneDate=java.text.SimpleDateFormat("yyyy.MM.dd",java.util.Locale.KOREA).format(java.util.Date())
            val sceneMemory="$sceneDate · 마음이 통하는 순간\n$selectedType 상대와의 연애 상황극: ${current.title}\n나의 선택: ${current.options[answerIndex]}\n${character.name}: 서로의 마음을 존중하며 한 걸음 가까워졌어요."
            dateMemories=(dateMemories+sceneMemory).takeLast(20)
            val savedScenes=org.json.JSONArray()
            dateMemories.forEach { savedScenes.put(it) }
            affinityPrefs.edit().putString(memoryKey,savedScenes.toString()).apply()
        }
        if(!wasCompleted) completedCount+=1
        storyCompletedQuestIds.add(questId)
        questionIndex=(questionIndex+1).coerceAtMost(questPool.size)
        rewardMessage=if(wasCompleted) "이미 훈련한 장면이에요. 다시 선택을 살펴봤어요."
            else if(unsure) "모르는 것을 인정한 것도 좋은 선택이에요. 경험을 쌓았어요."
            else if(thoughtful) "상대의 마음과 선택권을 함께 고려했어요!"
            else "선택의 결과를 살펴보고 다른 접근도 생각해 보세요."
    }
    val showQuestionProgress = selectedMode!="growth" &&
        !(selectedMode=="story" && !storyStarted) &&
        !(selectedMode=="chat" && !chatStarted) &&
        missingQuestIds.isEmpty() && questPool.isNotEmpty()
    val currentQuestionNumber=(questionIndex+1).coerceIn(1,questPool.size.coerceAtLeast(1))
    val storyProgressCount=storyCompletedQuestIds.size.coerceIn(0,questPool.size)
    val questionProgress=if(selectedMode=="story") storyProgressCount.toFloat()/questPool.size.coerceAtLeast(1).toFloat()
        else currentQuestionNumber.toFloat()/questPool.size.coerceAtLeast(1).toFloat()
    Box(modifier.fillMaxSize()) {
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0xFFE9DFFF),Color(0xFFF6EDFF),Color(0xFFFFEEF6)))))
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal=16.dp,vertical=12.dp)
                .padding(top=if(showQuestionProgress) 58.dp else 0.dp),
            verticalArrangement=Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Surface(color=Color(0xCCFFFAFF),shape=RoundedCornerShape(50),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                    TextButton(onClick=onBack,contentPadding=PaddingValues(horizontal=12.dp,vertical=3.dp)) {
                        Text("‹ 월드맵",color=Theme2Design.palette.primary,fontWeight=FontWeight.Bold,fontSize=11.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Surface(color=Color(0xCCFFFAFF),shape=RoundedCornerShape(50),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                    Text("✦ LOVE TRAINING TOWER ✦",Modifier.padding(horizontal=11.dp,vertical=7.dp),color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Black)
                }
            }
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFF7F0FC), Color(0xFFFFF1F6), Color(0xFFFFFAF1))))
                .border(1.dp, Color(0xFFE9DCEF), RoundedCornerShape(23.dp)).padding(17.dp)) {
                Column(Modifier.fillMaxWidth(), verticalArrangement=Arrangement.spacedBy(13.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                        Text("LOVE TRAINING  ·  ${when(selectedMode) { "talk" -> "PERSONALITY TALK"; "chat" -> "MESSAGE STUDIO"; "story" -> "STORY JOURNEY"; else -> "GROWTH ATELIER" }}",
                            color=Color(0xFF9674BB), fontSize=9.sp, fontWeight=FontWeight.ExtraBold, letterSpacing=1.15.sp)
                        Spacer(Modifier.weight(1f))
                        Box(Modifier.background(Color(0xFFEFE5F6), RoundedCornerShape(30.dp)).padding(horizontal=9.dp, vertical=5.dp)) {
                            Text("연습 모드", color=Color(0xFF8060A7), fontSize=9.sp, fontWeight=FontWeight.Bold)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically,
                        horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                        Theme2TrainingModeArtwork(selectedMode, Modifier.size(88.dp))
                        Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                            Text(mode.title, color=Color(0xFF30284F), fontSize=18.sp, fontWeight=FontWeight.ExtraBold)
                            Text(mode.subtitle, color=Color(0xFF635A76), fontSize=11.sp, lineHeight=16.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth().background(Color(0xAAFFFFFF), RoundedCornerShape(13.dp))
                        .padding(horizontal=11.dp, vertical=9.dp), verticalAlignment=Alignment.CenterVertically,
                        horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(7.dp).background(Color(0xFFB18ACD), RoundedCornerShape(4.dp)))
                        Text("실제 메시지를 전송하지 않는 안전한 연습 공간이에요.",
                            color=Color(0xFF756982), fontSize=10.sp, lineHeight=15.sp)
                    }
                }
            }
            if(loveTrainingShowsCompanionPanels(selectedMode) && selectedMode!="chat" && showCompanionPanels && !(selectedMode=="story" && !storyStarted)) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Theme2TrainingModeArtwork(selectedMode, Modifier.size(58.dp))
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    Text(if(selectedMode=="talk") "연습할 상대 NBTI 선택" else "모험할 상대 선택",color=Theme2Design.palette.ink,fontSize=14.sp,fontWeight=FontWeight.ExtraBold)
                    Text(if(selectedMode=="talk") "16가지 유형 중 선택하세요. 선택한 유형의 말투와 반응으로 대화가 진행돼요." else "상대 유형 선택 · 참고용 성향 정보예요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp)
                }
                Text("16 TYPES",color=Color(0xFF9674BB),fontSize=10.sp,fontWeight=FontWeight.Black)
            }
            Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                nbtiTypes.chunked(4).forEach { typeRow ->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        typeRow.forEach { type ->
                            val chosen = selectedType == type
                            Surface(
                                Modifier.weight(1f).height(42.dp).clickable {
                                    if(!chosen) {
                                        selectedType=type
                                        questionIndex=0
                                        selectedAnswer=-1
                                        showFeedback=false
                                        rewardMessage=null
                                        completedCount=0
                                    }
                                },
                                color=if(chosen) Color(0xFFEDE2F7) else Color(0xFFFFFCFF),
                                shape=RoundedCornerShape(12.dp),
                                border=BorderStroke(if(chosen) 1.7.dp else 1.dp,
                                    if(chosen) Color(0xFF9C79BC) else Color(0xFFE9DCEF))
                            ) {
                                Row(Modifier.fillMaxSize().padding(horizontal=5.dp),
                                    verticalAlignment=Alignment.CenterVertically,
                                    horizontalArrangement=Arrangement.Center) {
                                    if(chosen) {
                                        Box(Modifier.size(5.dp).background(Color(0xFFB18ACD), RoundedCornerShape(3.dp)))
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(type,color=if(chosen) Color(0xFF7653A8) else Color(0xFF756982),
                                        fontSize=10.sp,fontWeight=if(chosen) FontWeight.ExtraBold else FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
            Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),border=BorderStroke(1.dp,Theme2Design.cardOutline),shape=RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(13.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color=Color(0xFFEDE3FF),
                            shape=RoundedCornerShape(19.dp),
                            border=BorderStroke(1.dp,Theme2Design.cardOutline)
                        ) {
                            Box(Modifier.size(62.dp),contentAlignment=Alignment.Center) {
                                Text(partnerExpression,fontSize=35.sp,modifier=Modifier.graphicsLayer { scaleX=avatarScale; scaleY=avatarScale })
                            }
                        }
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            Text("오늘의 훈련 상대 · "+selectedType,color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                            Text(character.name+" · "+character.title,color=Theme2Design.palette.ink,fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                            Text(character.voice,color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=15.sp)
                            Text(character.pace,color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=15.sp)
                        }
                        Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(2.dp)) {
                            Text(reaction,fontSize=25.sp)
                            Text(
                                loveTrainingPartnerMoodCaption(partnerMood),
                                color=Theme2Design.palette.muted,fontSize=10.sp
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                        Text("♥  "+relationshipStage,color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                        Text("호감도 $sessionAffinity / 10",color=Theme2Design.palette.secondaryInk,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress={(sessionAffinity.coerceIn(0,10)/10f)},
                        modifier=Modifier.fillMaxWidth().height(7.dp),
                        color=Theme2Design.palette.primary,
                        trackColor=Color(0xFFEDE4F5)
                    )
                    Text(
                        when {
                            sessionAffinity>=10 -> "모든 관계 에피소드가 열렸어요. 함께 만든 이야기를 다시 살펴보세요."
                            sessionAffinity>=6 -> "서로의 다름을 이해하는 단계예요. 마지막 약속 에피소드까지 이어가 보세요."
                            sessionAffinity>=2 -> "마음이 조금씩 가까워지고 있어요. 대화를 이어 다음 에피소드를 열어보세요."
                            else -> "첫 대화를 시작해 보세요. 작은 배려가 관계의 첫 장면을 열어요."
                        },
                        color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp
                    )
                }
            }
            Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                        Text("관계 에피소드",color=Theme2Design.palette.primary,fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                        Text("♥ $sessionAffinity / 10",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                    val episodeNames=listOf("첫 번째 설렘","마음이 통하는 순간","서로의 다름 이해하기","함께 만드는 약속")
                    val episodeThresholds=listOf(0,2,6,10)
                    episodeNames.forEachIndexed { index,episode ->
                        val isUnlocked=index<unlockedEpisodes.size
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if(isUnlocked) Color(0xFFEDE3FF) else Color(0xFFF7F2FA),RoundedCornerShape(10.dp))
                                .padding(horizontal=9.dp,vertical=8.dp),
                            verticalAlignment=Alignment.CenterVertically,
                            horizontalArrangement=Arrangement.spacedBy(8.dp)
                        ) {
                            Text(if(isUnlocked) "✦" else "🔒",color=if(isUnlocked) Color(0xFFFFD995) else Color(0xFFB7AFC0),fontSize=13.sp)
                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                                Text("EP.${index+1}  $episode",color=Theme2Design.palette.ink,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                Text(if(isUnlocked) "이용 가능" else "호감도 ${episodeThresholds[index]} 필요",color=Theme2Design.palette.muted,fontSize=10.sp)
                            }
                            Text(if(isUnlocked) "OPEN" else "LOCKED",color=if(isUnlocked) Theme2Design.palette.primary else Theme2Design.palette.muted,fontSize=10.sp,fontWeight=FontWeight.Black)
                        }
                    }
                    val nextIndex=episodeThresholds.indexOfFirst { sessionAffinity<it }
                    if(nextIndex>=0) {
                        val nextThreshold=episodeThresholds[nextIndex]
                        Text("다음 에피소드 · ${episodeNames[nextIndex]}  (+${(nextThreshold-sessionAffinity).coerceAtLeast(0)})",color=Theme2Design.palette.muted,fontSize=10.sp)
                        LinearProgressIndicator(progress={sessionAffinity.toFloat()/nextThreshold.toFloat()},modifier=Modifier.fillMaxWidth().height(6.dp),color=Theme2Design.palette.primary,trackColor=Color(0xFFEDE4F5))
                    } else {
                        Text("모든 에피소드를 열었어요! 두 사람의 이야기가 완성됐어요.",color=Color(0xFF80639C),fontSize=10.sp,fontWeight=FontWeight.Bold)
                    }
                }
            }
            Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("📚 관계 스토리 에피소드  ·  OPEN ${unlockedEpisodes.size}/4",color=Theme2Design.palette.primary,fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                    val episodeSceneTitle=when {
                        sessionAffinity >= 10 -> "별빛 아래, 우리만의 약속"
                        sessionAffinity >= 6 -> "달빛 정원에서 나누는 진심"
                        sessionAffinity >= 2 -> "카페 창가의 작은 설렘"
                        else -> "처음 마주한 별빛 광장"
                    }
                    val episodeSceneEmoji=when {
                        sessionAffinity >= 10 -> "🌌  ✨  🌙"
                        sessionAffinity >= 6 -> "🌿  🌸  🦋"
                        sessionAffinity >= 2 -> "☕  🌷  ✨"
                        else -> "⭐  🌠  ⭐"
                    }
                    val episodeSceneSky=when {
                        sessionAffinity >= 10 -> listOf(Color(0xFF342B63),Color(0xFF51416F),Color(0xFF283D58))
                        sessionAffinity >= 6 -> listOf(Color(0xFF315A59),Color(0xFF456B68),Color(0xFF30465A))
                        sessionAffinity >= 2 -> listOf(Color(0xFF75506C),Color(0xFF66516F),Color(0xFF35485C))
                        else -> listOf(Color(0xFF394B78),Color(0xFF4C5D83),Color(0xFF30465C))
                    }
                    val episodeSceneAtmosphere=when {
                        sessionAffinity >= 10 -> "별빛이 머무는 약속의 밤"
                        sessionAffinity >= 6 -> "꽃잎이 흐르는 달빛 정원"
                        sessionAffinity >= 2 -> "노을빛 카페의 오후"
                        else -> "반짝이는 별빛 광장의 저녁"
                    }
                    Surface(color=Theme2Design.cardSurface,shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                        Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                            Text(episodeSceneTitle,color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.ExtraBold)
                            Box(Modifier.fillMaxWidth().height(112.dp).background(Brush.linearGradient(listOf(Color(0xFFEDE3FF),Color(0xFFFFEAF2),Color(0xFFE6E2FA))),RoundedCornerShape(12.dp))) {
                                Column(Modifier.align(Alignment.TopCenter).padding(top=6.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(1.dp)) {
                                    Text(episodeSceneEmoji,fontSize=17.sp)
                                    Text(episodeSceneAtmosphere,color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                }
                                Row(Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal=24.dp),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically) {
                                    Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(2.dp)) {
                                        Box(Modifier.size(54.dp).background(Color(0xFFEDE3FF),RoundedCornerShape(27.dp)).border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(27.dp))) {
                                            SharedCharacterAvatar(avatarGender=playerAppearance.avatarGender,avatarStyle=playerAppearance.avatarStyle,photoUri=playerAppearance.photoUri,equippedAppearance=playerAppearance.equippedAppearance,outfit=playerAppearance.outfit,hairstyle=playerAppearance.hairstyle,hat=playerAppearance.hat,accessory=playerAppearance.accessory,wings=playerAppearance.wings,aura=playerAppearance.aura,modifier=Modifier.fillMaxSize().padding(2.dp),fontSize=33.sp)
                                        }
                                        Text("나",color=Theme2Design.palette.ink,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                    }
                                    Text("♥",color=Theme2Design.palette.primary,fontSize=21.sp)
                                    Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(2.dp)) {
                                        Box(Modifier.size(54.dp).background(Color(0xFFEDE3FF),RoundedCornerShape(27.dp)).border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(27.dp)),contentAlignment=Alignment.Center) {
                                            Text(loveTrainingPartnerAvatar(playerAppearance.avatarGender),fontSize=34.sp)
                                        }
                                        Text(character.name,color=Theme2Design.palette.ink,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                    }
                                }
                                Text("LOVE STORY · "+relationshipStage,Modifier.align(Alignment.BottomCenter).padding(bottom=5.dp),color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Black)
                            }
                        }
                    }
                    Text(when {
                        sessionAffinity >= 10 -> character.name+"와 함께 작은 약속을 정하는 장면이에요. 서로의 바람을 나누며 둘만의 속도를 찾아가요."
                        sessionAffinity >= 6 -> character.name+"와 서로의 차이를 알아가는 장면이에요. 판단하기보다 이유를 물으며 이해의 폭을 넓혀요."
                        sessionAffinity >= 2 -> character.name+"와 조금 더 가까워지는 장면이에요. 부담스럽지 않은 관심을 표현하고 반응을 존중해요."
                        else -> character.name+"와 처음 인사를 나누는 장면이에요. 편안한 질문으로 서로를 알아가기 시작해요."
                    },color=Theme2Design.palette.ink,fontSize=10.sp,lineHeight=16.sp)
                    Text("이 장면에서 어떻게 이야기할까요?",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                    val episodeChoices = when {
                        sessionAffinity >= 10 -> listOf("서로 지킬 수 있는 작은 약속부터 정해봐요.","각자의 바람을 듣고 함께 계획해요.")
                        sessionAffinity >= 6 -> listOf("다른 생각을 하게 된 이유를 먼저 물어볼게요.","제 생각도 차분히 설명하고 공통점을 찾아볼게요.")
                        sessionAffinity >= 2 -> listOf("요즘 즐거웠던 일을 하나씩 나눠볼까요?","편한 주제로 천천히 이야기해도 좋아요.")
                        else -> listOf("안녕하세요, 요즘 가장 좋아하는 일이 뭐예요?","반가워요. 편하게 서로 소개해 볼까요?")
                    }
                    episodeChoices.forEachIndexed { index, choice ->
                        OutlinedButton(onClick={
                            episodeChoice=choice
                            val replyStage=when {
                                sessionAffinity >= 10 -> "promise"
                                sessionAffinity >= 6 -> "understanding"
                                sessionAffinity >= 2 -> "spark"
                                else -> "first_meet"
                            }
                            val reply=loveTrainingEpisodeReply(selectedType,replyStage,index,character.name)
                            episodeReply=reply
                            val episodeStageId=when {
                                sessionAffinity>=10 -> "promise"
                                sessionAffinity>=6 -> "understanding"
                                sessionAffinity>=2 -> "spark"
                                else -> "first_meet"
                            }
                            val episodeRewardKey="episode_reward_"+storageId+"_"+selectedType+"_"+episodeStageId
                            val firstClear=!affinityPrefs.getBoolean(episodeRewardKey,false)
                            if(firstClear) {
                                sessionAffinity=loveTrainingNextAffinity(sessionAffinity,1)
                                affinityPrefs.edit().putInt(affinityKey,sessionAffinity).putBoolean(episodeRewardKey,true).apply()
                            }
                            val episodeMemoryKey="episode_memory_"+storageId+"_"+selectedType+"_"+episodeStageId
                            if(!affinityPrefs.getBoolean(episodeMemoryKey,false)) {
                                val date=java.text.SimpleDateFormat("yyyy.MM.dd",java.util.Locale.KOREA).format(java.util.Date())
                                val stageTitle=when(episodeStageId) {
                                    "promise" -> "별빛 아래 우리만의 약속"
                                    "understanding" -> "달빛 정원의 진심"
                                    "spark" -> "카페 창가의 작은 설렘"
                                    else -> "처음 마주한 별빛 광장"
                                }
                                val rewardLine=if(firstClear) "\n관계 성장 보너스: 호감도 +1" else ""
                                val memory=date+" · 관계 스토리\n"+stageTitle+"\n나의 선택: "+choice+"\n"+reply+rewardLine
                                val updatedMemories=(dateMemories+memory).takeLast(20)
                                dateMemories=updatedMemories
                                val album=org.json.JSONArray()
                                updatedMemories.forEach { album.put(it) }
                                affinityPrefs.edit().putString(memoryKey,album.toString()).putBoolean(episodeMemoryKey,true).apply()
                            }
                        },modifier=Modifier.fillMaxWidth(),
                            border=BorderStroke(if (episodeChoice==choice) 1.7.dp else 1.dp,
                                if (episodeChoice==choice) Theme2Design.palette.primary else Theme2Design.palette.outline),
                            colors=ButtonDefaults.outlinedButtonColors(
                                containerColor=if (episodeChoice==choice) Theme2Design.palette.primarySoft else Theme2Design.palette.surface,
                                contentColor=Theme2Design.palette.ink
                            )) {
                            Text(choice,color=Theme2Design.palette.ink,fontSize=10.sp,
                                fontWeight=if (episodeChoice==choice) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                    if(episodeReply!=null) {
                        Surface(color=Color(0xFFF0E8F8),shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                            Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                Text("나의 선택 · "+episodeChoice.orEmpty(),color=Theme2Design.palette.primary,fontSize=10.sp)
                                Text(episodeReply.orEmpty(),color=Theme2Design.palette.ink,fontSize=10.sp,lineHeight=16.sp)
                                Text("이야기의 순간을 추억 앨범에 기록했어요.",color=Theme2Design.palette.muted,fontSize=10.sp)
                            }
                        }
                    }
                    Text("✨ 상대가 먼저 말을 건 순간",color=Theme2Design.palette.primary,fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                    if(showCharacterInitiatedEvent) {
                        Text(specialEventText,color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                        if(selectedEventReply==null) {
                            Text("어떻게 대화를 이어갈까요?",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                            listOf("저도 더 알아가고 싶어요. 편하게 이야기해요.","좋아요! 서로의 생각을 천천히 나눠봐요.","고마워요. 먼저 제 이야기도 들려드릴게요.","오늘은 천천히 답하고 싶어요.").forEachIndexed { choice,reply ->
                                OutlinedButton(onClick={
                                    val stageKey="event_reply_"+storageId+"_"+selectedType+"_"+relationshipStage
                                    if(choice!=3 && !affinityPrefs.getBoolean(stageKey,false)) {
                                        sessionAffinity=loveTrainingNextAffinity(sessionAffinity,1)
                                        affinityPrefs.edit().putInt(affinityKey,sessionAffinity).putBoolean(stageKey,true).apply()
                                    }
                                    selectedEventReplyText=reply
                                    selectedEventReply=loveTrainingLetterReply(selectedType,choice,character.name)
                                },modifier=Modifier.fillMaxWidth(),
                                    border=BorderStroke(if (selectedEventReplyText==reply) 1.7.dp else 1.dp,
                                        if (selectedEventReplyText==reply) Theme2Design.palette.primary else Theme2Design.palette.outline),
                                    colors=ButtonDefaults.outlinedButtonColors(
                                        containerColor=if (selectedEventReplyText==reply) Theme2Design.palette.primarySoft else Theme2Design.palette.surface,
                                        contentColor=Theme2Design.palette.ink
                                    )) {
                                    Text(reply,color=Theme2Design.palette.ink,fontSize=10.sp,
                                        fontWeight=if (selectedEventReplyText==reply) FontWeight.Bold else FontWeight.Medium)
                                }
                            }
                        } else {
                            Surface(color=Color(0xFFF0E8F8),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                                Column(Modifier.fillMaxWidth().padding(11.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                    Text("나의 답장",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                    Text(selectedEventReplyText.orEmpty(),color=Theme2Design.palette.ink,fontSize=10.sp,lineHeight=16.sp)
                                    Text(selectedEventReply.orEmpty(),color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                                }
                            }
                            Text("답장으로 관계를 한 걸음 더 연습했어요. 이 에피소드의 관계 보너스는 단계별 최초 1회만 반영돼요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp)
                        }
                        Text("이 대화는 연습용 에피소드예요. 실제 상대의 마음을 단정하지 않고, 서로의 의사를 존중하는 방식으로 이어가요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp)
                        OutlinedButton(onClick={showCharacterInitiatedEvent=false},modifier=Modifier.fillMaxWidth()) { Text("관계 스토리로 돌아가기") }
                    } else {
                        Text(character.name+"가 먼저 다가와 말을 건네요. 관계 단계에 맞는 대화 장면을 열어보세요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=15.sp)
                        Button(onClick={showCharacterInitiatedEvent=true},modifier=Modifier.fillMaxWidth()) { Text("대화 장면 시작하기") }
                    }
                }
            }
            Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("🌙 오늘의 만남",color=Theme2Design.palette.primary,fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                    Text("만남 기록 ${encounterCount}일 · ${if(sessionAffinity>=6) "데이트 에피소드가 열렸어요" else "서로 알아가는 중이에요"}",color=Theme2Design.palette.muted,fontSize=10.sp)
                    if(encounterMessage!=null) {
                        Text(encounterMessage.orEmpty(),color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                    } else {
                        Text(if(hasMetToday) "오늘의 만남을 완료했어요. 내일 새로운 이야기가 기다려요." else "하루에 한 번, 새로운 대화 에피소드를 이어갈 수 있어요.",color=Theme2Design.palette.muted,fontSize=10.sp)
                    }
                    Button(onClick={
                        if(!hasMetToday) {
                            val nextCount=encounterCount+1
                            encounterCount=nextCount
                            lastEncounterDate=todayKey
                            val scene=encounterScenes[(nextCount-1)%encounterScenes.size]
                            encounterMessage="${scene.first}\n${scene.second}"
                            sessionAffinity=loveTrainingNextAffinity(sessionAffinity,1)
                            affinityPrefs.edit().putInt(encounterKey,nextCount).putString(encounterDateKey,todayKey).putInt(affinityKey,sessionAffinity).apply()
                        }
                    },enabled=!hasMetToday,modifier=Modifier.fillMaxWidth()) {
                        Text(if(hasMetToday) "오늘의 만남 완료" else "오늘의 만남 시작하기")
                    }
                    if(dateMemories.isNotEmpty()) {
                        Divider(color=Color(0x668F789D))
                        Text("📖 우리들의 추억 앨범 · ${dateMemories.size}",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Bold)
                        Text("함께한 순간을 추억으로 저장해요.",color=Theme2Design.palette.muted,fontSize=10.sp)
                        Text("${dateMemories.size}/20 추억 수집 · ${when { dateMemories.size >= 20 -> "앨범 완성"; dateMemories.size >= 10 -> "소중한 순간이 쌓이고 있어요"; dateMemories.size >= 3 -> "추억 수집가"; else -> "첫 추억을 모으는 중" }}",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                        val memoryMilestones = listOf(
                            Triple(1, "첫 설렘", "🌱"),
                            Triple(3, "추억 수집가", "📖"),
                            Triple(5, "마음 기록가", "💌"),
                            Triple(10, "사랑 이야기 작가", "🌹"),
                            Triple(20, "추억 앨범 마스터", "👑")
                        )
                        val earnedMemoryBadges = memoryMilestones.filter { dateMemories.size >= it.first }
                        val nextMemoryBadge = memoryMilestones.firstOrNull { dateMemories.size < it.first }
                        Surface(color=Color(0xFFF4EDFA),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                            Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                                Text("🏅 추억 수집 배지 · ${earnedMemoryBadges.size}/5",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.ExtraBold)
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                                    memoryMilestones.forEach { milestone ->
                                        val earned = dateMemories.size >= milestone.first
                                        Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                            Box(Modifier.fillMaxWidth().height(42.dp).background(if(earned) Color(0xFFE8DDF8) else Color(0xFFF9F5FC),RoundedCornerShape(10.dp)).border(1.dp,if(earned) Theme2Design.palette.primary else Theme2Design.cardOutline,RoundedCornerShape(10.dp)),contentAlignment=Alignment.Center) {
                                                Text(if(earned) milestone.third else "🔒",fontSize=19.sp)
                                            }
                                            Text("${milestone.first}개",color=if(earned) Theme2Design.palette.primary else Theme2Design.palette.muted,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        }
                                    }
                                }
                                Text(
                                    if(nextMemoryBadge != null) "다음 보상: ${nextMemoryBadge.third} ${nextMemoryBadge.second} · 추억 ${nextMemoryBadge.first}개까지 ${nextMemoryBadge.first-dateMemories.size}개 남았어요."
                                    else "모든 배지를 모았어요! 추억 앨범 마스터 칭호를 획득했어요.",
                                    color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp
                                )
                                if(earnedMemoryBadges.isNotEmpty()) {
                                    Text("획득 칭호: ${earnedMemoryBadges.joinToString(" · ") { it.second }}",color=Theme2Design.palette.ink,fontSize=10.sp,lineHeight=14.sp)
                                }
                            }
                        }
                        if(dateMemories.size > 3) {
                            TextButton(onClick={showAllMemories=!showAllMemories},modifier=Modifier.align(Alignment.End)) {
                                Text(if(showAllMemories) "최근 추억만 보기" else "모든 추억 보기 (${dateMemories.size})",color=Theme2Design.palette.primary,fontSize=10.sp)
                            }
                        }
                        dateMemories.takeLast(if(showAllMemories) 20 else 3).asReversed().forEachIndexed { index,memory ->
                            val memoryLines = memory.lines()
                            val memoryHeading = memoryLines.firstOrNull().orEmpty()
                            val memoryDetail = memoryLines.drop(1).joinToString("\n")
                            Surface(
                                modifier=Modifier.fillMaxWidth(),
                                color=Theme2Design.cardSurface,
                                shape=RoundedCornerShape(14.dp),
                                border=BorderStroke(1.dp,Theme2Design.cardOutline)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                                        Text("✦ MEMORY ${dateMemories.size-index}",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Black)
                                        Text(memoryHeading,color=Theme2Design.palette.ink,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                    }
                                    Box(
                                        Modifier.fillMaxWidth().height(112.dp)
                                            .background(Brush.linearGradient(listOf(Color(0xFFE8DDF8),Color(0xFFF8E8F3),Color(0xFFE5E0FA))),RoundedCornerShape(11.dp))
                                            .border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(11.dp)),
                                        contentAlignment=Alignment.Center
                                    ) {
                                        Text(
                                            when {
                                                memoryHeading.contains("카페") -> "☕"
                                                memoryHeading.contains("정원") -> "🌙  🌸"
                                                memoryHeading.contains("공방") -> "🎨"
                                                else -> "✨"
                                            },
                                            Modifier.align(Alignment.TopStart).padding(9.dp),
                                            color=Theme2Design.palette.primary,fontSize=19.sp
                                        )
                                        Row(Modifier.fillMaxWidth().padding(horizontal=18.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceEvenly) {
                                            Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                                Box(Modifier.size(58.dp).background(Color(0xFFEDE3FF),RoundedCornerShape(29.dp)).border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(29.dp))) {
                                                    SharedCharacterAvatar(
                                                        avatarGender=playerAppearance.avatarGender,avatarStyle=playerAppearance.avatarStyle,
                                                        photoUri=playerAppearance.photoUri,equippedAppearance=playerAppearance.equippedAppearance,
                                                        outfit=playerAppearance.outfit,hairstyle=playerAppearance.hairstyle,hat=playerAppearance.hat,
                                                        accessory=playerAppearance.accessory,wings=playerAppearance.wings,aura=playerAppearance.aura,
                                                        modifier=Modifier.fillMaxSize().padding(2.dp),fontSize=36.sp
                                                    )
                                                }
                                                Text("나",color=Theme2Design.palette.ink,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                            }
                                            Text("♥",color=Theme2Design.palette.primary,fontSize=20.sp)
                                            Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                                Box(Modifier.size(58.dp).background(Color(0xFFEDE3FF),RoundedCornerShape(29.dp)).border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(29.dp)),contentAlignment=Alignment.Center) {
                                                    Text(loveTrainingPartnerAvatar(playerAppearance.avatarGender),fontSize=37.sp)
                                                }
                                                Text(character.name,color=Theme2Design.palette.ink,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                            }
                                        }
                                        Text("✧",Modifier.align(Alignment.TopEnd).padding(8.dp),color=Theme2Design.palette.primary,fontSize=18.sp)
                                        Text("OUR LITTLE MOMENT",Modifier.align(Alignment.BottomCenter).padding(bottom=5.dp),color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Black)
                                    }
                                    Text(memoryDetail,color=Theme2Design.palette.ink,fontSize=10.sp,lineHeight=14.sp)
                                }
                            }
                        }
                    }
                    if(sessionAffinity>=6) {
                        Text("💐 데이트 스테이지",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Bold)
                        Text("장소를 고르고 데이트를 진행해요.",color=Theme2Design.palette.muted,fontSize=10.sp)
                        val datePlaces=listOf(
                            Triple("☕ 별빛 카페","조용한 음악과 따뜻한 음료가 있는 아늑한 공간","창가 자리에 앉아 서로 좋아하는 음악과 소소한 일상을 이야기해요."),
                            Triple("🌳 달빛 정원","은은한 조명과 꽃길이 이어지는 산책 정원","천천히 걸으며 각자 편안한 속도로 이야기를 나눠요."),
                            Triple("🎨 추억 공방","작은 소품을 함께 만들 수 있는 아기자기한 공방","서로의 취향을 담은 작은 기념품을 만들어 봐요.")
                        )
                        datePlaces.forEach { place ->
                            Surface(
                                Modifier.fillMaxWidth().clickable { selectedDatePlace=place.first; dateStoryResult=null },
                                color=if(selectedDatePlace==place.first) Color(0xFFEDE3FF) else Theme2Design.cardSurface,
                                shape=RoundedCornerShape(12.dp),
                                border=BorderStroke(if(selectedDatePlace==place.first)2.dp else 1.dp,if(selectedDatePlace==place.first)Theme2Design.palette.primary else Theme2Design.cardOutline)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                    Text(place.first,color=Theme2Design.palette.ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
                                    Text(place.second,color=Theme2Design.palette.muted,fontSize=10.sp)
                                }
                            }
                        }
                        val chosenPlace=datePlaces.firstOrNull { it.first==selectedDatePlace }
                        if(chosenPlace!=null) {
                            Text(chosenPlace.third,color=Theme2Design.palette.ink,fontSize=10.sp,lineHeight=16.sp)
                            Text("어떤 방식으로 시간을 보내고 싶나요?",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                            listOf(
                                "상대가 편한지 먼저 물어보고 함께 정할래요.",
                                "제가 좋아하는 것도 솔직하게 소개할래요.",
                                "조금 어색해도 천천히 대화를 이어갈래요."
                            ).forEachIndexed { index,choice ->
                                OutlinedButton(onClick={
                                    dateStoryResult=when(index) {
                                        0 -> "${character.name}: 배려해줘서 고마워요. 저도 원하는 걸 이야기할게요. 우리 둘 다 편안한 계획으로 맞춰봐요."
                                        1 -> "${character.name}: 당신이 좋아하는 걸 알게 되어 기뻐요. 제 취향도 나눠볼게요!"
                                        else -> "${character.name}: 괜찮아요. 어색함도 자연스러운 과정이죠. 서두르지 말고 천천히 이야기해요."
                                    }
                                    val memory="${java.text.SimpleDateFormat("yyyy.MM.dd",java.util.Locale.KOREA).format(java.util.Date())} · ${chosenPlace.first}\n나의 선택: $choice\n${dateStoryResult.orEmpty()}"
                                    dateMemories=(dateMemories+memory).takeLast(20)
                                    val savedMemories=org.json.JSONArray()
                                    dateMemories.forEach { savedMemories.put(it) }
                                    affinityPrefs.edit().putString(memoryKey,savedMemories.toString()).apply()
                                    val memoryTitleRewards = listOf(
                                        1 to "첫 설렘", 3 to "추억 수집가", 5 to "마음 기록가",
                                        10 to "사랑 이야기 작가", 20 to "추억 앨범 마스터"
                                    )
                                    val titleKey = characterTitleStorageKeys(accessToken)?.first
                                    if (titleKey != null) {
                                        val earnedTitles = memoryTitleRewards.filter { dateMemories.size >= it.first }.map { it.second }
                                        val highestBadge = listOf(
                                            Triple(1, "첫 설렘", "🌱"), Triple(3, "추억 수집가", "📖"),
                                            Triple(5, "마음 기록가", "💌"), Triple(10, "사랑 이야기 작가", "🌹"),
                                            Triple(20, "추억 앨범 마스터", "👑")
                                        ).lastOrNull { dateMemories.size >= it.first }
                                        scope.launch {
                                            context.profileDataStore.edit { prefs ->
                                                val current = prefs[titleKey].orEmpty().split("|").filter { it.isNotBlank() }.toSet()
                                                prefs[titleKey] = (current + earnedTitles).joinToString("|")
                                                if (highestBadge != null) {
                                                    prefs[RomanceMemoryBadgeIconKey] = highestBadge.third
                                                    prefs[RomanceMemoryBadgeNameKey] = highestBadge.second
                                                }
                                            }
                                        }
                                    }
                                },modifier=Modifier.fillMaxWidth()) { Text(choice,color=Theme2Design.palette.ink,fontSize=10.sp) }
                            }
                            if(dateStoryResult!=null) {
                                Surface(color=Theme2Design.cardSurface,shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                                    Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                        Text("💞 우리 둘의 데이트 장면",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        Box(
                                            Modifier.fillMaxWidth().height(138.dp)
                                                .background(Brush.linearGradient(listOf(Color(0xFFEDE3FF),Color(0xFFFFEAF2),Color(0xFFE5E0FA))),RoundedCornerShape(13.dp))
                                                .border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(13.dp)),
                                            contentAlignment=Alignment.Center
                                        ) {
                                            Text(
                                                when {
                                                    chosenPlace.first.contains("카페") -> "☕"
                                                    chosenPlace.first.contains("정원") -> "🌙  🌸"
                                                    chosenPlace.first.contains("공방") -> "🎨"
                                                    else -> "✨"
                                                },
                                                Modifier.align(Alignment.TopStart).padding(10.dp),
                                                color=Theme2Design.palette.primary,fontSize=22.sp
                                            )
                                            Row(Modifier.fillMaxWidth().padding(horizontal=20.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceEvenly) {
                                                Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                                    Box(Modifier.size(66.dp).background(Color(0xFFEDE3FF),RoundedCornerShape(33.dp)).border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(33.dp))) {
                                                        SharedCharacterAvatar(
                                                            avatarGender=playerAppearance.avatarGender,avatarStyle=playerAppearance.avatarStyle,
                                                            photoUri=playerAppearance.photoUri,equippedAppearance=playerAppearance.equippedAppearance,
                                                            outfit=playerAppearance.outfit,hairstyle=playerAppearance.hairstyle,hat=playerAppearance.hat,
                                                            accessory=playerAppearance.accessory,wings=playerAppearance.wings,aura=playerAppearance.aura,
                                                            modifier=Modifier.fillMaxSize().padding(2.dp),fontSize=42.sp
                                                        )
                                                    }
                                                    Text("나",color=Theme2Design.palette.ink,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                                }
                                                Text("♥",color=Theme2Design.palette.primary,fontSize=23.sp)
                                                Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                                    Box(Modifier.size(66.dp).background(Color(0xFFEDE3FF),RoundedCornerShape(33.dp)).border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(33.dp)),contentAlignment=Alignment.Center) {
                                                        Text(loveTrainingPartnerAvatar(playerAppearance.avatarGender),fontSize=42.sp)
                                                    }
                                                    Text(character.name,color=Theme2Design.palette.ink,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                                }
                                            }
                                            Text("✧",Modifier.align(Alignment.TopEnd).padding(9.dp),color=Theme2Design.palette.primary,fontSize=20.sp)
                                        }
                                        Text("선택한 장소 · ${chosenPlace.first}",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        Text(dateStoryResult.orEmpty(),color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if(loveTrainingShowsCompanionPanels(selectedMode)) {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp))
                    .clickable { showCompanionPanels=!showCompanionPanels }) {
                    Theme2Texture(R.drawable.theme2_nav_bar,Modifier.matchParentSize())
                    Row(Modifier.fillMaxWidth().border(1.dp,Color(0x99D8B8F2),RoundedCornerShape(13.dp))
                        .padding(horizontal=12.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text(if(showCompanionPanels) "−" else "+",color=Color(0xFFFFE3A2),fontSize=16.sp,fontWeight=FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text(if(showCompanionPanels) "상대 프로필과 관계 스토리 접기" else "상대 프로필과 관계 스토리 보기",color=Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold)
                    }
                }
            }
            if(selectedMode=="growth") {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Theme2GrowthCrest(Modifier.size(76.dp))
                    Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text("관계 능력 성장",color=Theme2Design.palette.ink,fontSize=16.sp,fontWeight=FontWeight.ExtraBold)
                        Text("6가지 역량의 성장 기록이에요.",color=Theme2Design.palette.muted,fontSize=10.sp)
                    }
                }
                Surface(color=Theme2Design.cardSurface,shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                            Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                Text("세 가지 훈련으로 함께 성장해요",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                Text("LEVEL ${characterLevel.level}",color=Theme2Design.palette.ink,fontSize=27.sp,fontWeight=FontWeight.Black)
                                Text("NBTI 대화 · 연애 상황극 · LOVE TALK",color=Theme2Design.palette.muted,fontSize=9.sp)
                            }
                            Column(horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                Text("$totalCharacterXp XP",color=Theme2Design.palette.primary,fontSize=20.sp,fontWeight=FontWeight.Black)
                                Text("연애 성장 경험치",color=Theme2Design.palette.muted,fontSize=10.sp)
                                Text("${totalCompleted}회 훈련 완료",color=Theme2Design.palette.muted,fontSize=9.sp)
                            }
                        }
                        LinearProgressIndicator(progress={characterLevel.progress},modifier=Modifier.fillMaxWidth().height(8.dp),color=Color(0xFFB58BD2),trackColor=Color(0xFFECE3F3))
                        Text("다음 레벨까지 ${characterLevel.xpToNextLevel} XP · ${characterLevel.xpIntoLevel}/${characterLevel.xpIntoLevel+characterLevel.xpToNextLevel} XP",color=Theme2Design.palette.muted,fontSize=10.sp)
                        Text("레벨이 오를수록 다음 단계에 필요한 경험치가 조금씩 늘어나요. 레벨 상한은 없어요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp)
                    }
                }
                Surface(color=Color(0xFFFFF8FD),shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                        Text((if(totalGrowthPoints==0) "첫 성장 목표 · " else "다음 성장 목표 · ")+weakestGrowth.second,color=Theme2Design.palette.primary,fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                        Text(loveTrainingGrowthTip(weakestGrowth.first),color=Theme2Design.palette.ink,fontSize=10.sp,lineHeight=14.sp)
                        Text("현재 가장 높은 역량 · ${strongestGrowth.second}",color=Color(0xFF80639C),fontSize=10.sp,fontWeight=FontWeight.Bold)
                        Text("6가지 역량 점수는 세 가지 훈련의 선택 결과로만 누적돼요.",color=Theme2Design.palette.muted,fontSize=9.sp)
                    }
                }
                Text("관계 능력 도감",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Black)
                growthValues.forEach { (key,label,value) ->
                    val skill=loveTrainingGrowthSnapshot(value)
                    Surface(
                        color=Color(0xFFFFFAFF),
                        shape=RoundedCornerShape(15.dp),
                        border=BorderStroke(1.dp,Theme2Design.cardOutline)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(11.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                            Theme2GrowthMark(key,Modifier.size(42.dp))
                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                                    Text(label,color=Theme2Design.palette.ink,fontSize=11.sp,fontWeight=FontWeight.Bold)
                                    Text("LV.${skill.level}  ·  $value 점",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                }
                                LinearProgressIndicator(progress={skill.progress},modifier=Modifier.fillMaxWidth().height(7.dp),color=Theme2Design.palette.primary,trackColor=Color(0xFFEDE4F5))
                                Text("다음 레벨까지 ${skill.pointsToNextLevel}점",color=Theme2Design.palette.muted,fontSize=10.sp)
                            }
                        }
                    }
                }
                Text("역량 점수는 첫 완료 때 반영돼요. '잘 모르겠어요'는 제외돼요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp)
                Text("성격 판정이 아닌 훈련 기록이에요.",color=Theme2Design.palette.muted,fontSize=10.sp)

            } else if(selectedMode=="story" && !storyStarted) {
                Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),border=BorderStroke(1.dp,Theme2Design.cardOutline),shape=RoundedCornerShape(24.dp)) {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))) {
                        
                        Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                Theme2StoryCrest(Modifier.size(84.dp))
                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                    Text("우리의 연애 이야기 만들기",color=Theme2Design.palette.ink,fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
                                    Text("상대의 NBTI와 이야기 주제를 고르면 장면별 선택으로 스토리가 이어져요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=15.sp)
                                }
                            }
                            Divider(color=Theme2Design.cardOutline)
                            Text("STEP 1 · 이야기 속 상대 NBTI",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Black)
                            Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                nbtiTypes.chunked(4).forEach { rowTypes ->
                                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                        rowTypes.forEach { type ->
                                            FilterChip(modifier=Modifier.weight(1f),selected=selectedType==type,
                                                onClick={selectedType=type;questionIndex=0;selectedAnswer=-1;showFeedback=false},
                                                label={Text(type,fontSize=9.sp)},
                                                colors=FilterChipDefaults.filterChipColors(containerColor=Theme2Design.palette.surface,labelColor=Theme2Design.palette.primary,selectedContainerColor=Theme2Design.palette.primarySoft,selectedLabelColor=Theme2Design.palette.primary))
                                        }
                                    }
                                }
                            }
                            Surface(color=Color(0xFFFFFAFF),shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                                Row(Modifier.fillMaxWidth().padding(11.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                                    Theme2StoryCrest(Modifier.size(48.dp))
                                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                        Text("이야기 속 상대",color=Color(0xFF96718C),fontSize=9.sp,fontWeight=FontWeight.Bold)
                                        Text(character.name+" · "+selectedType,color=Theme2Design.palette.ink,fontSize=14.sp,fontWeight=FontWeight.ExtraBold)
                                        Text(character.title,color=Theme2Design.palette.muted,fontSize=10.sp)
                                    }
                                    Text(partnerExpression,fontSize=28.sp)
                                }
                            }
                            Divider(color=Color(0xFFDCC7B8))
                            Text("STEP 2 · 연애 상황 선택",color=Color(0xFF765078),fontSize=11.sp,fontWeight=FontWeight.Black)
                            Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                                loveStoryScenarios.forEachIndexed { scenarioIndex, scenario ->
                                    val chosen=selectedStoryScenario==scenario.title
                                    Surface(
                                        Modifier.fillMaxWidth().clickable { selectedStoryScenario=scenario.title;questionIndex=0;selectedAnswer=-1;showFeedback=false;storyBranchMemory="" },
                                        color=if(chosen) Color(0xFFF0E6FF) else Color(0xFFFFFAFF),
                                        shape=RoundedCornerShape(15.dp),
                                        border=BorderStroke(if(chosen)2.dp else 1.dp,if(chosen)Theme2Design.palette.primary else Theme2Design.cardOutline)
                                    ) {
                                        Row(Modifier.fillMaxWidth().padding(10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                            Theme2StorySceneMark(scenarioIndex,Modifier.size(width=76.dp,height=66.dp))
                                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                                Text((if(chosen)"✦ " else "")+scenario.title,color=Theme2Design.palette.ink,fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                                                Text(scenario.description,color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp)
                                            }
                                        }
                                    }
                                }
                            }
                            Button(onClick={questionIndex=0;selectedAnswer=-1;showFeedback=false;rewardMessage=null;completedCount=0;storyBranchMemory="";storyAnswers.clear();storyCompletedQuestIds.clear();storyStarted=true},
                                modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Theme2Design.palette.primary,contentColor=Color.White),
                                shape=RoundedCornerShape(15.dp)) { Text("이 설정으로 연애상황극 시작하기",fontWeight=FontWeight.ExtraBold) }
                            Text("기존 훈련 기록과 XP·호감도 보상은 그대로 유지돼요.",color=Theme2Design.palette.muted,fontSize=9.sp)
                        }
                    }
                }
            } else if(selectedMode=="chat" && !chatStarted) {
                Card(
                    colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),
                    border=BorderStroke(1.dp,Theme2Design.cardOutline),
                    shape=RoundedCornerShape(24.dp)
                ) {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))) {
                        
                        Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                Theme2StoryCrest(Modifier.size(84.dp))
                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                    Text("우리의 대화 장면 만들기",color=Theme2Design.palette.ink,fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
                                    Text("상대의 성향과 오늘의 상황을 고르면 대화 연습이 시작돼요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=15.sp)
                                }
                            }
                            Divider(color=Color(0xFFDCC7B8))
                            Text("STEP 1 · 상대 NBTI 선택",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Black)
                            Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                nbtiTypes.chunked(4).forEach { rowTypes ->
                                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                        rowTypes.forEach { type ->
                                            FilterChip(
                                                modifier=Modifier.weight(1f),
                                                selected=selectedType==type,
                                                onClick={selectedType=type;questionIndex=0;selectedAnswer=-1;showFeedback=false;loveTalkMessages=emptyList()},
                                                label={Text(type,fontSize=9.sp)},
                                                colors=FilterChipDefaults.filterChipColors(containerColor=Theme2Design.palette.surface,labelColor=Theme2Design.palette.primary,selectedContainerColor=Theme2Design.palette.primarySoft,selectedLabelColor=Theme2Design.palette.primary)
                                            )
                                        }
                                    }
                                }
                            }
                            Surface(color=Color(0xFFFFFAFF),shape=RoundedCornerShape(17.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                                Row(Modifier.fillMaxWidth().padding(11.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                                    Theme2StoryCrest(Modifier.size(48.dp))
                                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                        Text("선택한 상대",color=Theme2Design.palette.muted,fontSize=9.sp,fontWeight=FontWeight.Bold)
                                        Text(character.name+" · "+selectedType,color=Theme2Design.palette.ink,fontSize=14.sp,fontWeight=FontWeight.ExtraBold)
                                        Text(character.title,color=Theme2Design.palette.muted,fontSize=10.sp)
                                    }
                                    Text(partnerExpression,fontSize=28.sp)
                                }
                            }
                            Divider(color=Color(0xFFDCC7B8))
                            Text("STEP 2 · 대화 상황 선택",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Black)
                            Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                                loveTalkScenarios.forEachIndexed { scenarioIndex, scenario ->
                                    val chosen=selectedChatScenario==scenario.title
                                    Surface(
                                        Modifier.fillMaxWidth().clickable { selectedChatScenario=scenario.title },
                                        color=if(chosen) Theme2Design.palette.primarySoft else Theme2Design.cardSurface,
                                        shape=RoundedCornerShape(13.dp),
                                        border=BorderStroke(if(chosen)2.dp else 1.dp,if(chosen)Theme2Design.palette.primary else Theme2Design.cardOutline)
                                    ) {
                                        Row(Modifier.fillMaxWidth().padding(10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)) {
                                            Theme2StorySceneMark(scenarioIndex,Modifier.size(width=58.dp,height=54.dp))
                                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                                Text(scenario.title,color=Theme2Design.palette.ink,fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                                                Text(scenario.description,color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp)
                                            }
                                            if(chosen) Canvas(Modifier.size(16.dp)) { drawCircle(Color(0xFF9878B8),size.minDimension*.36f,center); drawCircle(Color.White,size.minDimension*.13f,center) }
                                        }
                                    }
                                }
                            }
                            Divider(color=Color(0xFFDCC7B8))
                            Text("STEP 3 · 연습 난이도",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Black)
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                listOf("쉬움","보통","도전").forEachIndexed { levelIndex, level ->
                                    val active=selectedChatDifficulty==level
                                    Surface(
                                        Modifier.weight(1f).clickable { selectedChatDifficulty=level },
                                        color=if(active) Color(0xFFF0E7FA) else Color(0xFFFFFAFD),
                                        shape=RoundedCornerShape(15.dp),
                                        border=BorderStroke(if(active)1.7.dp else 1.dp,if(active) Color(0xFF9A78B8) else Theme2Design.cardOutline)
                                    ) {
                                        Column(Modifier.padding(vertical=11.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                            Canvas(Modifier.size(24.dp)) {
                                                val radius=size.minDimension*.34f
                                                drawCircle(if(active) Color(0xFF9A78B8) else Color(0xFFD8C8E5),radius,center,style=Stroke(2.dp.toPx()))
                                                if(active) drawCircle(Color(0xFFD0B477),radius*.48f,center)
                                                else drawCircle(Color(0xFFD8C8E5),radius*.18f,center)
                                            }
                                            Text(level,color=if(active) Color(0xFF6F508D) else Theme2Design.palette.muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
                                            Text(listOf("편안하게","균형 있게","깊이 있게")[levelIndex],color=Color(0xFF9A8BA5),fontSize=8.sp)
                                        }
                                    }
                                }
                            }
                            Text("선택한 상황: "+loveTalkScenarios.firstOrNull { it.title==selectedChatScenario }?.description.orEmpty(),color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=15.sp)
                            Button(
                                onClick={questionIndex=0;selectedAnswer=-1;showFeedback=false;rewardMessage=null;completedCount=0;loveTalkMessages=emptyList();chatStarted=true},
                                modifier=Modifier.fillMaxWidth(),
                                colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFB66F91),contentColor=Color.White),
                                shape=RoundedCornerShape(15.dp)
                            ) { Text("이 설정으로 LOVE TALK 시작하기",fontWeight=FontWeight.ExtraBold) }
                            Text("기존 훈련 기록과 보상은 유지돼요. 실제 메시지는 전송되지 않아요.",color=Theme2Design.palette.muted,fontSize=9.sp)
                        }
                    }
                }
            } else if(missingQuestIds.isNotEmpty() || questPool.isEmpty()) {
                Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),border=BorderStroke(1.dp,Theme2Design.cardOutline),shape=RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text("훈련 장면을 불러오지 못했어요",color=Theme2Design.palette.primary,fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                        Text("문제 데이터가 모두 연결되지 않아 훈련을 잠시 멈췄어요. 완료된 훈련 기록과 보상은 그대로 보존돼요.",color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                        Button(onClick=onBack,modifier=Modifier.fillMaxWidth()) { Text("훈련 메뉴로 돌아가기") }
                    }
                }
            } else if(quest==null && selectedMode!="story") {
                Card(colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),shape=RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text("훈련 완료!",color=Theme2Design.palette.primary,fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                        Text("다른 훈련도 이어서 경험해 보세요.",color=Theme2Design.palette.ink,fontSize=10.sp)
                        Button(onClick={switchMode("talk")},modifier=Modifier.fillMaxWidth()) { Text("대화 훈련으로 돌아가기") }
                    }
                }
            } else if(selectedMode=="story") {
                Column(verticalArrangement=Arrangement.spacedBy(14.dp)) {
                    Surface(color=Theme2Design.cardSurface,shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                            Theme2StoryCrest(Modifier.size(64.dp))
                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                Text("OUR STORY · $selectedStoryScenario",color=Color(0xFF9876B5),fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=.7.sp)
                                Text("우리의 이야기",color=Color(0xFF49354C),fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                                Text("상대 NBTI · $selectedType",color=Color(0xFF796878),fontSize=10.sp)
                                Text("한 장면씩 선택하며 관계의 흐름을 만들어가요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=14.sp)
                            }
                        }
                    }
                    questPool.drop(questionIndex.coerceIn(0,questPool.size)).take(1).forEachIndexed { offset, storyQuest ->
                        val index=questionIndex+offset
                        val answer=storyAnswers[storyQuest.id] ?: -1
                        val completed="tower_story_"+storyQuest.id in storyCompletedQuestIds
                        val storyOptions=storyQuest.options
                        Card(
                            colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),
                            border=BorderStroke(1.dp,Theme2Design.cardOutline),
                            shape=RoundedCornerShape(20.dp)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                                    Text("EPISODE ${index+1}",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Black)
                                    if(completed) Text("완료 ✓",color=Color(0xFF80639C),fontSize=10.sp,fontWeight=FontWeight.Bold)
                                }
                                Text(storyQuest.title,color=Theme2Design.palette.ink,fontSize=16.sp,fontWeight=FontWeight.ExtraBold)
                                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Color(0xFFEDE3FF),Color(0xFFFFEAF2))))) {
                                    Row(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(13.dp)) {
                                        Theme2StorySceneMark(index,Modifier.size(width=66.dp,height=58.dp))
                                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                            Text("CHAPTER ${index+1}",color=Color(0xFF9A78B6),fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
                                            Text("마음이 이어지는 순간",color=Color(0xFF624B78),fontSize=13.sp,fontWeight=FontWeight.ExtraBold)
                                            Text("EPISODE ${index+1} / ${questPool.size}",color=Color(0xFF9B8AA5),fontSize=8.sp,fontWeight=FontWeight.Bold)
                                        }
                                    }
                                }
                                Surface(color=Color(0xFFF5EEFC),shape=RoundedCornerShape(14.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                        Text(storyQuest.chapter,color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        Text(storyQuest.scene,color=Theme2Design.palette.ink,fontSize=12.sp,lineHeight=19.sp)
                                    }
                                }
                                Text("어떤 선택을 할까요?",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Bold)
                                storyOptions.forEachIndexed { optionIndex,option ->
                                    val chosen=answer==optionIndex
                                    Surface(
                                        Modifier.fillMaxWidth().clickable(enabled=!completed){storyAnswers[storyQuest.id]=optionIndex},
                                        color=if(chosen) Color(0xFFF0E6FF) else Color(0xFFFFFAFF),
                                        shape=RoundedCornerShape(13.dp),
                                        border=BorderStroke(if(chosen)2.dp else 1.dp,if(chosen)Theme2Design.palette.primary else Theme2Design.cardOutline)
                                    ) {
                                        Row(Modifier.fillMaxWidth().padding(horizontal=11.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                                            Text(if(chosen) "✓" else "${optionIndex+1}",color=if(chosen) Theme2Design.palette.primary else Theme2Design.palette.muted,fontSize=11.sp,fontWeight=FontWeight.Black)
                                            Text(option,Modifier.weight(1f),color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=16.sp)
                                        }
                                    }
                                }
                                if(completed) {
                                    val chosenIndex=answer.coerceAtLeast(0)
                                    val thoughtful=storyQuest.thoughtfulOption>=0 && chosenIndex==storyQuest.thoughtfulOption
                                    Surface(color=Color(0xFFF4EDF9),shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,Color(0xFFDCC9E8))) {
                                        Row(Modifier.fillMaxWidth().padding(11.dp),verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                                            Theme2StoryCrest(Modifier.size(34.dp))
                                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                                Text(if(thoughtful)"마음을 함께 살핀 선택이에요" else "이 장면에서 발견한 점",color=Color(0xFF77558F),fontSize=11.sp,fontWeight=FontWeight.ExtraBold)
                                                Text(storyQuest.wisdom,color=Theme2Design.palette.ink,fontSize=10.sp,lineHeight=16.sp)
                                            }
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick={finishStoryAnswer(storyQuest,answer)},
                                        enabled=answer>=0,
                                        modifier=Modifier.fillMaxWidth(),
                                        colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFB66F91),contentColor=Color.White)
                                    ) { Text("이 장면 선택 완료") }
                                }
                            }
                        }
                    }
                    if(storyCompletedQuestIds.size==questPool.size) {
                        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFFFFFCFF)),border=BorderStroke(1.dp,Color(0xFFDCC9E8)),shape=RoundedCornerShape(22.dp)) {
                            Column(Modifier.fillMaxWidth().padding(17.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(9.dp)) {
                                Theme2StoryCrest(Modifier.size(76.dp))
                                Text("OUR STORY · COMPLETE",color=Color(0xFF9876B5),fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
                                Text("연애 이야기 완성!",color=Color(0xFF624B78),fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
                                Text("모든 장면을 함께 지나왔어요. 선택의 기록을 돌아보고 새로운 이야기를 시작해 보세요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=16.sp)
                                Button(onClick={storyStarted=false;storyAnswers.clear();storyCompletedQuestIds.clear();questionIndex=0;storyBranchMemory=""},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF8F70AC),contentColor=Color.White),shape=RoundedCornerShape(15.dp)) { Text("다른 이야기 선택하기") }
                            }
                        }
                    }
                }
            } else {
                val activeQuest = requireNotNull(quest)
                val questPanelColors=when(selectedMode) {
                    "chat" -> Pair(Theme2Design.cardSurface,Theme2Design.cardOutline)
                    "story" -> Pair(Theme2Design.cardSurface,Theme2Design.cardOutline)
                    else -> Pair(Theme2Design.cardSurface,Theme2Design.cardOutline)
                }
                Card(colors=CardDefaults.cardColors(containerColor=questPanelColors.first),border=BorderStroke(1.dp,questPanelColors.second),shape=RoundedCornerShape(22.dp)) {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))) {
                        Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Text(when(selectedMode) { "chat" -> "QUEST · LOVE TALK 메시지 연습"; "story" -> "QUEST · STORY EPISODE"; else -> "QUEST · NBTI 관계 대화" },color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Black)
                        if(selectedMode=="chat") {
                            Surface(color=Color(0xFFF8F2FB),shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,Color(0xFFE9DCEF))) {
                                Row(Modifier.fillMaxWidth().padding(horizontal=13.dp,vertical=11.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                                    Theme2StoryCrest(Modifier.size(42.dp))
                                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                        Text(character.name+" · "+selectedType,color=Theme2Design.palette.ink,fontSize=14.sp,fontWeight=FontWeight.ExtraBold)
                                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                            Canvas(Modifier.size(6.dp)) { drawCircle(Color(0xFF8DBA9B),size.minDimension/2) }
                                            Text("LOVE TALK · 대화 중",color=Theme2Design.palette.muted,fontSize=9.sp)
                                        }
                                    }
                                    Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                        repeat(3) { Box(Modifier.size(4.dp).background(Color(0xFFB18ACD),RoundedCornerShape(3.dp))) }
                                    }
                                }
                            }
                            Column(
                                Modifier.fillMaxWidth().heightIn(min=250.dp,max=370.dp)
                                    .background(Color(0xFFF7F2FA),RoundedCornerShape(15.dp))
                                    .verticalScroll(loveTalkScrollState).padding(11.dp),
                                verticalArrangement=Arrangement.spacedBy(9.dp)
                            ) {
                                Surface(color=Color(0xFFEDE5F4),shape=RoundedCornerShape(20.dp)) {
                                    Text("오늘의 대화",Modifier.padding(horizontal=12.dp,vertical=5.dp).align(Alignment.CenterHorizontally),color=Color(0xFF8B7599),fontSize=9.sp,fontWeight=FontWeight.Bold)
                                }
                                loveTalkMessages.filterNot { it.startsWith("#") }.forEach { message ->
                                    val isMe=message.startsWith("M|")
                                    val body=message.substringAfter("|")
                                    Row(Modifier.fillMaxWidth(),horizontalArrangement=if(isMe) Arrangement.End else Arrangement.Start,verticalAlignment=Alignment.Top) {
                                        if(!isMe) {
                                            Theme2StoryCrest(Modifier.size(30.dp))
                                            Spacer(Modifier.width(5.dp))
                                        }
                                        Column(Modifier.widthIn(max=270.dp),verticalArrangement=Arrangement.spacedBy(2.dp),horizontalAlignment=if(isMe) Alignment.End else Alignment.Start) {
                                            if(!isMe) Text(character.name+" ("+selectedType+")",color=Theme2Design.palette.muted,fontSize=9.sp,fontWeight=FontWeight.Bold)
                                            Surface(color=if(isMe) Color(0xFFECE1F6) else Color(0xFFFFFCFF),shape=RoundedCornerShape(
                                                topStart=if(isMe) 13.dp else 4.dp,topEnd=13.dp,bottomEnd=13.dp,bottomStart=13.dp
                                            )) {
                                                Text(body,Modifier.padding(horizontal=11.dp,vertical=9.dp),color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                                            }
                                        }
                                    }
                                }
                                if(showFeedback) Text("읽음  ·  방금",Modifier.align(Alignment.End),color=Theme2Design.palette.muted,fontSize=8.sp)
                            }
                            Text(activeQuest.title,color=Theme2Design.palette.ink,fontSize=11.sp,fontWeight=FontWeight.Bold)
                            Surface(color=Color(0xFFF8F2FB),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                                Row(Modifier.fillMaxWidth().padding(horizontal=11.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                    Canvas(Modifier.size(17.dp)) {
                                        drawCircle(Color(0xFFD9C6E9),size.minDimension*.46f,center,style=Stroke(1.5.dp.toPx()))
                                        drawLine(Color(0xFF9878B8),Offset(size.width*.5f,size.height*.24f),Offset(size.width*.5f,size.height*.55f),2.dp.toPx())
                                        drawCircle(Color(0xFF9878B8),1.2.dp.toPx(),Offset(size.width*.5f,size.height*.73f))
                                    }
                                    Text("상대의 메시지를 읽고, 가장 전하고 싶은 답장을 골라보세요.",color=Theme2Design.palette.muted,fontSize=9.sp,lineHeight=14.sp)
                                }
                            }
                        } else {
                            Row(Modifier.fillMaxWidth().background(Color(0xFFF8F2FB),RoundedCornerShape(14.dp))
                                .padding(horizontal=12.dp,vertical=10.dp),
                                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                                Theme2TrainingModeArtwork(selectedMode, Modifier.size(39.dp))
                                Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                    Text(character.name+" · "+selectedType,color=Color(0xFF8060A7),fontSize=11.sp,fontWeight=FontWeight.ExtraBold)
                                    Text(character.title,color=Theme2Design.palette.muted,fontSize=10.sp)
                                }
                                Box(Modifier.background(Color(0xFFEDE2F7),RoundedCornerShape(20.dp)).padding(horizontal=9.dp,vertical=5.dp)) {
                                    Text("상대 프로필",color=Color(0xFF8060A7),fontSize=9.sp,fontWeight=FontWeight.Bold)
                                }
                            }
                            Text(if(selectedMode=="story") "이번 장면의 선택" else "오늘의 관계 대화",
                                color=Color(0xFF9674BB),fontSize=10.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=.5.sp)
                            Text(activeQuest.title,color=Theme2Design.palette.ink,fontSize=19.sp,lineHeight=27.sp,fontWeight=FontWeight.ExtraBold)
                        }
                        if(selectedMode=="story") {
                            Box(Modifier.fillMaxWidth().height(76.dp).background(Brush.linearGradient(listOf(Color(0xFFEDE3FF),Color(0xFFFFEAF2))),RoundedCornerShape(16.dp)),contentAlignment=Alignment.Center) { Text("✧  우리의 이야기  ✧",color=Theme2Design.palette.primary,fontSize=18.sp,fontWeight=FontWeight.SemiBold) }
                            Surface(color=Color(0xFFF5EEFC),shape=RoundedCornerShape(16.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                                Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                                        Box(Modifier.size(44.dp).background(Color(0xFFEDE3FF),RoundedCornerShape(22.dp)),contentAlignment=Alignment.Center) { Text("♡",color=Theme2Design.palette.primary,fontSize=22.sp) }
                                        Column(Modifier.weight(1f)) {
                                            Text("🌹 STORY EPISODE · EPISODE ${questionIndex+1}",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Black)
                                            Text(activeQuest.chapter,color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        }
                                        Text(partnerExpression,fontSize=25.sp)
                                    }
                                    Text(activeQuest.scene,color=Theme2Design.palette.ink,fontSize=13.sp,lineHeight=21.sp)
                                    Text("장면 난이도  " + "★".repeat(activeQuest.difficulty),color=Color(0xFF9A6840),fontSize=10.sp,fontWeight=FontWeight.Bold)
                                }
                            }
                            Text("이 장면에서 어떤 선택을 할까요?",color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Bold)
                        } else if(selectedMode!="chat") {
                            Surface(color=Color(0xFFFAF6FC),shape=RoundedCornerShape(15.dp),
                                border=BorderStroke(1.dp,Color(0xFFEDE4F2))) {
                                Column(Modifier.fillMaxWidth().padding(13.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                    Text("THE MOMENT",color=Color(0xFF9674BB),fontSize=9.sp,
                                        fontWeight=FontWeight.ExtraBold,letterSpacing=1.sp)
                                    Text(activeQuest.scene,color=Theme2Design.palette.ink,fontSize=13.sp,lineHeight=21.sp)
                                    if(selectedMode=="talk") {
                                        Text("상대 성향 단서",color=Color(0xFF9674BB),fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        Text("${character.voice} ${character.pace}",
                                            color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=16.sp)
                                    }
                                }
                            }
                        }
                        val visibleOptions=if(selectedMode=="chat") loveTrainingChatOptions(activeQuest) else activeQuest.options
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                                Text(when(selectedMode) {
                                    "chat" -> "YOUR REPLY"
                                    "story" -> "YOUR NEXT CHAPTER"
                                    else -> "YOUR RESPONSE"
                                },color=Color(0xFF9674BB),fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.sp)
                                Text(when(selectedMode) {
                                    "chat" -> "어떤 답장을 건넬까요?"
                                    "story" -> "이야기를 어떻게 이어갈까요?"
                                    else -> "어떤 방식으로 마음을 전할까요?"
                                },color=Theme2Design.palette.ink,fontSize=13.sp,fontWeight=FontWeight.ExtraBold)
                            }
                            Text("${visibleOptions.size}가지 선택",color=Theme2Design.palette.muted,fontSize=9.sp)
                        }
                        visibleOptions.forEachIndexed { index,option ->
                            val chosen=selectedAnswer==index
                            Surface(
                                Modifier.fillMaxWidth().clickable(enabled=!showFeedback){selectedAnswer=index},
                                color=if(chosen) Color(0xFFF0E6F8) else Color(0xFFFFFCFF),
                                shape=RoundedCornerShape(15.dp),
                                border=BorderStroke(if(chosen)1.7.dp else 1.dp,
                                    if(chosen) Color(0xFF9C79BC) else Color(0xFFECE3F1)),
                                shadowElevation=if(chosen) 2.dp else 0.dp
                            ) {
                                Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=13.dp),
                                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)) {
                                    Box(Modifier.size(29.dp).background(
                                        if(chosen) Color(0xFF8D6AAF) else Color(0xFFF2EAF7),RoundedCornerShape(10.dp)),
                                        contentAlignment=Alignment.Center) {
                                        Text(if(chosen)"✓" else "${index+1}",
                                            color=if(chosen) Color.White else Color(0xFF9674BB),
                                            fontSize=10.sp,fontWeight=FontWeight.ExtraBold)
                                    }
                                    Text(option,Modifier.weight(1f),color=Theme2Design.palette.ink,
                                        fontSize=12.sp,lineHeight=19.sp,fontWeight=if(chosen) FontWeight.SemiBold else FontWeight.Normal)
                                    if(chosen) {
                                        Box(Modifier.size(19.dp).background(Color(0xFFE4D6F0),RoundedCornerShape(10.dp)),
                                            contentAlignment=Alignment.Center) {
                                            Text("✓",color=Color(0xFF7653A8),fontSize=10.sp,fontWeight=FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                        if(showFeedback) {
                            val unsure=selectedQuestAnswerIndex==activeQuest.unsureOption || activeQuest.options.getOrNull(selectedQuestAnswerIndex).orEmpty().contains("잘 모르겠어요")
                            val thoughtful=selectedQuestAnswerIndex==activeQuest.thoughtfulOption
                            val counterpartReply = loveTrainingDialogueReply(selectedType,thoughtful,unsure,character.name)
                            val personaLine = character.voice + " " + character.pace
                            val relationshipStageLine = "현재 관계 단계: $relationshipStage · 누적 호감도 $sessionAffinity"
                            val nextPrompt = when {
                                selectedMode=="chat" && unsure -> "다음 메시지: 모르는 부분은 추측하지 말고, 상대가 편할 때 답할 수 있도록 여유를 주세요."
                                selectedMode=="chat" && selectedChatDifficulty=="쉬움" -> "쉬움 단계: 상대의 감정을 한 번 확인하고 짧고 따뜻한 답장을 건네보세요."
                                selectedMode=="chat" && selectedChatDifficulty=="도전" -> "도전 단계: 말의 의도뿐 아니라 상대의 경계와 숨은 감정까지 확인하는 질문을 남겨보세요."
                                selectedMode=="chat" -> "보통 단계: 상대가 답하기 쉬운 열린 질문이나 공통 관심사를 하나 남겨보세요."
                                selectedMode=="story" -> "다음 장면: 상대의 감정과 나의 경계를 함께 살피며 선택을 이어가 보세요."
                                unsure -> "다음 대화: 상대에게 부담을 주지 않으면서 궁금한 점을 한 가지 질문해 보세요."
                                selectedType.startsWith("E") -> "다음 대화: 상대의 이야기를 들은 뒤, 당신의 경험도 짧게 나눠보세요."
                                else -> "다음 대화: 충분히 생각한 뒤, 상대가 편하게 답할 수 있는 질문을 건네보세요."
                            }
                            val typeTip=when {
                                selectedType.startsWith("E") -> "대화를 먼저 제안하되 상대가 말할 여유도 남겨 보세요."
                                else -> "상대가 생각할 시간과 편안한 대화 속도를 존중해 보세요."
                            }+" "+when(selectedType.getOrNull(1)) {
                                'N' -> "가능성을 이야기하되 구체적인 상황도 확인해요."
                                else -> "실제 있었던 일과 구체적인 질문을 바탕으로 대화해요."
                            }+" "+when(selectedType.getOrNull(2)) {
                                'T' -> "이유와 해결 방법을 함께 정리해 보세요."
                                else -> "감정이 어떻게 느껴졌는지 먼저 살펴보세요."
                            }+" "+when(selectedType.getOrNull(3)) {
                                'J' -> "약속과 기대를 분명히 확인하면 안정감을 느낄 수 있어요."
                                else -> "선택지를 열어두고 자연스럽게 조율하면 편안할 수 있어요."
                            }
                            Surface(color=Color(0xFFF8F2FB),shape=RoundedCornerShape(18.dp),
                                border=BorderStroke(1.dp,Color(0xFFE8DCEF))) {
                                Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                    Text("YOUR REFLECTION",color=Color(0xFF9674BB),fontSize=9.sp,
                                        fontWeight=FontWeight.ExtraBold,letterSpacing=1.15.sp)
                                    Text(if(unsure)"모르는 점을 인정했어요" else if(thoughtful)"좋은 관계를 위한 선택이에요" else "다른 관점도 살펴봐요",
                                        color=Color(0xFF7653A8),fontSize=15.sp,fontWeight=FontWeight.ExtraBold)
                                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE9DDEF)))
                                    Text(activeQuest.wisdom,color=Theme2Design.palette.ink,fontSize=12.sp,lineHeight=19.sp)
                                    if(selectedMode!="chat") {
                                        Text("상대의 반응",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        Text(personaLine,color=Theme2Design.palette.muted,fontSize=11.sp,lineHeight=17.sp)
                                        Text(loveTrainingPartnerFollowUp(partnerMood,selectedMode,character.name),color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                            Text(reaction,fontSize=19.sp)
                                            Text(character.name+": "+counterpartReply.substringAfter("상대: "),color=Theme2Design.palette.ink,fontSize=12.sp,lineHeight=18.sp)
                                        }
                                    } else {
                                        Text("선택한 답장에 대한 상대의 실제 대화 반응은 위 채팅 기록에 이어져 있어요.",color=Theme2Design.palette.muted,fontSize=10.sp,lineHeight=15.sp)
                                    }
                                    Text(relationshipStageLine,color=Theme2Design.palette.primary,fontSize=11.sp,fontWeight=FontWeight.Bold)
                                    Text(nextPrompt,color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                                    if(selectedMode=="talk") {
                                        Text("NBTI 대화 팁 · $selectedType",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        Text(typeTip,color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                                    } else {
                                        val review=loveTrainingFeedbackReview(selectedMode)
                                        Text(review.first,color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                        Text(review.second,color=Theme2Design.palette.ink,fontSize=11.sp,lineHeight=17.sp)
                                    }
                                    Surface(
                                        color=if(rewardXp>0) Color(0xFFF0E8FA) else Color(0xFFF8F3FB),
                                        shape=RoundedCornerShape(12.dp),
                                        border=BorderStroke(1.dp,Theme2Design.cardOutline)
                                    ) {
                                        Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                            Text(if(rewardXp>0) "✦ QUEST CLEAR · 보상 획득" else "✧ TRAINING LOG · 연습 기록",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Black)
                                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                                Surface(Modifier.weight(1f),color=Color(0xFFEAE0F6),shape=RoundedCornerShape(9.dp)) {
                                                    Column(Modifier.padding(8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                                        Text("+$rewardXp XP",color=Theme2Design.palette.ink,fontSize=15.sp,fontWeight=FontWeight.Black)
                                                        Text("이번 훈련 경험치",color=Theme2Design.palette.muted,fontSize=10.sp)
                                                    }
                                                }
                                                Surface(Modifier.weight(1f),color=Color(0xFFF0E8F7),shape=RoundedCornerShape(9.dp)) {
                                                    Column(Modifier.padding(8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                                                        Text("+$rewardAffinity ♥",color=Theme2Design.palette.ink,fontSize=15.sp,fontWeight=FontWeight.Black)
                                                        Text("관계 호감도",color=Theme2Design.palette.muted,fontSize=10.sp)
                                                    }
                                                }
                                            }
                                            Text(rewardMessage.orEmpty(),color=Theme2Design.palette.ink,fontSize=10.sp,fontWeight=FontWeight.Bold,lineHeight=15.sp)
                                        }
                                    }
                                }
                            }
                            Button(onClick={
                                questionIndex+=1
                                selectedAnswer=-1
                                showFeedback=false
                                progress=CharacterQuestProgressStore.load(context,accessToken)
                            },modifier=Modifier.fillMaxWidth()) {
                                Text(if(questionIndex+1>=questPool.size)"훈련 마치기" else "다음 상황으로")
                            }
                        } else {
                            Button(onClick={finishAnswer()},enabled=selectedAnswer>=0,modifier=Modifier.fillMaxWidth()) {
                                Text("선택하고 상대 반응 보기")
                            }
                        }
                        }
                    }
                }
            }
            Text("보상은 최초 완료 시 지급돼요. 상대 유형은 참고 정보예요.",Modifier.fillMaxWidth().padding(bottom=16.dp),color=Color(0xFFD8C9DF),fontSize=9.sp,lineHeight=13.sp)
        }
        if(showQuestionProgress) {
            Box(
                modifier=Modifier.fillMaxSize(),
                contentAlignment=Alignment.TopCenter
            ) {
                Surface(
                    Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=6.dp),
                    color=Theme2Design.cardSurface,
                    shape=RoundedCornerShape(14.dp),
                    border=BorderStroke(1.dp,Theme2Design.cardOutline)
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal=13.dp,vertical=9.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                            Text("질문 진행",color=Theme2Design.palette.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)
                            Text(if(selectedMode=="story") "완료 $storyProgressCount / ${questPool.size}" else "$currentQuestionNumber / ${questPool.size}",color=Theme2Design.palette.ink,fontSize=11.sp,fontWeight=FontWeight.ExtraBold)
                        }
                        LinearProgressIndicator(
                            progress={questionProgress},
                            modifier=Modifier.fillMaxWidth().height(8.dp),
                            color=Theme2Design.palette.primary,
                            trackColor=Color(0xFFE8DDF2)
                        )
                    }
                }
            }
        }
    }
    if(rewardMessage!=null && showFeedback) {
        // Feedback is shown in the training card; no blocking dialog is needed.
    }
}
}
