package com.lovematchai

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

internal object CharacterQuestProgressStore {
    data class Progress(val totalXp:Int, val completedQuestIds:Set<String>, val attributePoints:Map<String,Int>, val realmPoints:Map<String,Int>)
    private fun key(token:String):String? {
        val sub=runCatching {
            val p=token.split(".").getOrNull(1)?:error("JWT")
            JSONObject(String(Base64.decode(p,Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP),Charsets.UTF_8)).optString("sub")
        }.getOrDefault("").takeIf { it.isNotBlank() }?:return null
        return MessageDigest.getInstance("SHA-256").digest(sub.toByteArray()).take(12).joinToString(""){"%02x".format(it)}
            .let { "rpg_progress_$it" }
    }
    fun load(context:Context,token:String):Progress {
        val k=key(token)?:return Progress(0,emptySet(),emptyMap(),emptyMap())
        val raw=context.getSharedPreferences("love_match_rpg",Context.MODE_PRIVATE).getString(k,null)?:return Progress(0,emptySet(),emptyMap(),emptyMap())
        return runCatching {
            val j=JSONObject(raw); val a=j.optJSONArray("quests")?:JSONArray()
            val ids=(0 until a.length()).map { a.getString(it) }.toSet()
            fun map(name:String):Map<String,Int>{ val o=j.optJSONObject(name)?:JSONObject(); val m=mutableMapOf<String,Int>(); val it=o.keys(); while(it.hasNext()){val x=it.next();m[x]=o.optInt(x).coerceAtLeast(0)};return m }
            Progress(j.optInt("xp").coerceAtLeast(0),ids,map("attrs"),map("realms"))
        }.getOrDefault(Progress(0,emptySet(),emptyMap(),emptyMap()))
    }
    fun complete(context:Context,token:String,quest:String,realm:String,attribute:String,bonus:Boolean):Progress {
        val k=key(token)?:return load(context,token); val old=load(context,token)
        if(quest in old.completedQuestIds)return old
        val xp=60+if(bonus)20 else 0
        val attrs=old.attributePoints.toMutableMap().apply { this[attribute]=(this[attribute]?:0)+1 }
        val realms=old.realmPoints.toMutableMap().apply { this[realm]=(this[realm]?:0)+1 }
        fun obj(m:Map<String,Int>)=JSONObject().apply { m.forEach{(x,v)->put(x,v)} }
        val j=JSONObject().put("xp",old.totalXp+xp).put("quests",JSONArray(old.completedQuestIds+quest)).put("attrs",obj(attrs)).put("realms",obj(realms))
        context.getSharedPreferences("love_match_rpg",Context.MODE_PRIVATE).edit().putString(k,j.toString()).apply()
        return Progress(old.totalXp+xp,old.completedQuestIds+quest,attrs,realms)
    }
}

internal data class RelationshipQuest(val id:String,val realm:String,val label:String,val title:String,val scene:String,val options:List<String>,val wisdom:String,val attribute:String,val attributeLabel:String,val thoughtfulOption:Int)
internal object RelationshipQuestBook {
    val quests=listOf(
        RelationshipQuest("rom_01","romantic","연인","답장이 늦어진 저녁","평소보다 답장이 늦어요. 이유를 모르는 상황에서 어떻게 할까요?",listOf("관심이 식었다고 단정한다","상황을 확인하고 내 불안도 차분히 표현한다","일부러 답장을 늦춰 반응을 본다","잘 모르겠어요"),"답장 속도만으로 마음을 단정할 수 없어요. 사실과 내 감정을 나누고 부담 없는 확인 대화를 시도해 보세요.","empathy","공감 이해력",1),
        RelationshipQuest("rom_02","romantic","연인","약속 변경","상대가 당일 약속을 바꾸자고 해요. 사정은 아직 듣지 못했어요.",listOf("무책임한 사람이라고 낙인찍는다","이유를 듣고 내 시간에 미친 영향과 필요한 경계를 말한다","매번 무조건 맞춰준다","잘 모르겠어요"),"상대의 사정과 내 시간의 가치 모두 중요해요. 반복되는 패턴은 확인하되 구체적인 약속과 대안을 함께 정하세요.","boundaries","경계 판단력",1),
        RelationshipQuest("rom_03","romantic","연인","갈등 뒤 침묵","다툰 뒤 두 사람 모두 말이 없어요. 무엇이 도움이 될까요?",listOf("지금 당장 대답하라고 압박한다","잠시 진정할 시간을 합의하고 다시 대화할 시점을 정한다","상대가 먼저 사과할 때까지 무시한다","잘 모르겠어요"),"휴식은 회복을 위한 선택일 수 있어요. 대화를 재개할 시점을 함께 정하면 불확실성을 줄일 수 있어요.","trust","신뢰 판단력",1),
        RelationshipQuest("rom_04","romantic","연인","기쁜 소식 나누기","상대가 성취를 이야기해요. 좋은 반응을 보이고 싶습니다.",listOf("내 경험과 비교해 조언부터 한다","어떤 점이 가장 기뻤는지 묻고 구체적으로 축하한다","대수롭지 않게 넘긴다","잘 모르겠어요"),"먼저 상대의 기쁨을 충분히 듣고 축하해 주세요. 조언은 요청받았을 때 더 도움이 될 수 있어요.","empathy","공감 이해력",1),
        RelationshipQuest("friend_01","friendship","친구","약속을 자주 취소하는 친구","친구가 약속을 여러 번 취소했어요. 이유와 사정을 잘 모릅니다.",listOf("우정을 가볍게 여긴다고 결론낸다","반복된 사실을 말하고 가능한 일정과 내 기대를 조율한다","앞으로 모든 약속을 대신 정한다","잘 모르겠어요"),"한 번의 행동과 반복 패턴은 구분하세요. 비난 대신 사실과 원하는 변화를 말하고 상대의 사정도 들어보세요.","pattern","패턴 감지력",1),
        RelationshipQuest("friend_02","friendship","친구","고민을 털어놓는 친구","친구가 힘든 일을 이야기하지만 해결책을 묻지는 않았어요.",listOf("즉시 해결책을 여러 개 제시한다","먼저 들어주고 조언을 원하는지 확인한다","다른 사람에게 대신 이야기한다","잘 모르겠어요"),"도움을 주기 전에 원하는 지원 방식부터 물어보면 존중과 실질적 도움을 함께 지킬 수 있어요.","empathy","공감 이해력",1),
        RelationshipQuest("friend_03","friendship","친구","비밀을 공유해도 될까","친구의 사적인 이야기를 다른 친구도 궁금해합니다.",listOf("재미있는 이야기라면 공유한다","당사자의 허락 없이는 공유하지 않는다","이름만 빼고 모두에게 말한다","잘 모르겠어요"),"익명화만으로 충분하지 않을 수 있어요. 개인 정보와 신뢰를 지키고 공유가 필요하면 먼저 동의를 구하세요.","boundaries","경계 판단력",1),
        RelationshipQuest("friend_04","friendship","친구","오해가 생긴 메시지","짧은 메시지가 무례하게 느껴졌지만 의도는 알 수 없어요.",listOf("무례한 의도라고 단정하고 공격적으로 답한다","문맥을 확인하고 내가 받은 느낌을 부드럽게 전한다","단체방에 캡처해 평가를 구한다","잘 모르겠어요"),"문자만으로 표정과 의도를 확정하기 어려워요. 직접 확인하고 필요한 경우 오해를 풀어보세요.","evidence","성향 탐지력",1),
        RelationshipQuest("work_01","workplace","직장","업무 요청이 몰릴 때","동료가 급한 일을 부탁했지만 내 업무도 마감이 가까워요.",listOf("무조건 수락하고 혼자 감당한다","현재 업무와 우선순위를 공유하고 가능한 범위를 협의한다","동료가 늘 무리한 사람이라고 단정한다","잘 모르겠어요"),"협력은 무조건 수락이 아니에요. 자원과 마감의 현실을 공유하고 우선순위를 합의하는 것이 건강한 협업입니다.","boundaries","경계 판단력",1),
        RelationshipQuest("work_02","workplace","직장","회의에서 의견이 다를 때","내 제안과 동료의 제안이 달라요. 어느 쪽이 나은지 자료가 부족합니다.",listOf("내 직급이나 경험으로 밀어붙인다","평가 기준을 정하고 필요한 근거를 함께 확인한다","동료 의견을 개인 공격으로 받아들인다","잘 모르겠어요"),"사람이 아니라 제안과 근거를 평가하세요. 기준을 합의하면 관계와 결과 모두에 도움이 됩니다.","evidence","성향 탐지력",1),
        RelationshipQuest("work_03","workplace","직장","피드백을 받았을 때","상사가 결과물에 수정 의견을 줬어요. 일부는 구체적이고 일부는 모호합니다.",listOf("전부 나를 싫어해서라고 생각한다","구체적 항목은 반영하고 모호한 부분은 예시와 기대 수준을 묻는다","아무 질문 없이 전부 다시 만든다","잘 모르겠어요"),"피드백의 사실과 해석을 나눠보세요. 명확한 기준을 확인하면 개선 방향을 더 잘 잡을 수 있어요.","insight","관계 통찰력",1),
        RelationshipQuest("work_04","workplace","직장","성과를 함께 인정하기","팀 성과 발표에서 여러 사람의 기여가 있었습니다.",listOf("내 역할만 강조한다","실제 기여를 구체적으로 인정하고 내 역할도 사실대로 설명한다","다른 사람의 기여를 생략한다","잘 모르겠어요"),"공정한 인정은 신뢰를 쌓아요. 기여를 정확히 말하고 과장이나 축소를 피하세요.","trust","신뢰 판단력",1),
        RelationshipQuest("family_01","family","가족","가족의 조언","가족이 내 선택에 강한 조언을 하지만 나는 다른 생각입니다.",listOf("가족이 나를 이해하지 못한다고 단정한다","걱정의 이유를 듣고 내 선택과 경계를 차분히 설명한다","갈등을 피하려고 내 선택을 포기한다","잘 모르겠어요"),"걱정과 통제는 구분할 필요가 있어요. 상대의 마음을 듣되 자신의 결정권과 경계를 지킬 수 있습니다.","boundaries","경계 판단력",1),
        RelationshipQuest("family_02","family","가족","돌봄 역할이 한쪽에 몰릴 때","가족 돌봄과 집안일이 한 사람에게 집중되고 있어요.",listOf("참고 계속 혼자 맡는다","실제 부담을 나누어 적고 가능한 역할과 지원을 협의한다","누가 더 나쁜 가족인지 따진다","잘 모르겠어요"),"보이지 않는 부담을 구체화하고 역할·시간·지원 자원을 조정해 보세요. 혼자 감당하는 것이 사랑의 증거는 아닙니다.","pattern","패턴 감지력",1),
        RelationshipQuest("family_03","family","가족","감정이 격해진 대화","대화 중 서로 목소리가 커지고 감정이 격해졌어요.",listOf("상대의 말을 이기기 위해 더 강하게 말한다","잠시 멈추고 안전하고 차분할 때 다시 이야기하자고 제안한다","과거의 모든 잘못을 꺼낸다","잘 모르겠어요"),"감정이 격해진 순간에는 잠시 멈추는 것이 대화를 지킬 수 있어요. 위협이나 안전 문제가 있으면 대화보다 안전을 우선하세요.","insight","관계 통찰력",1),
        RelationshipQuest("family_04","family","가족","서로 다른 생활 방식","가족 구성원과 생활 리듬과 선호가 달라 불편함이 생겼어요.",listOf("내 방식이 정답이라고 강요한다","함께 지켜야 할 규칙과 각자의 자유 영역을 구분해 합의한다","차이를 말하지 않고 계속 참는다","잘 모르겠어요"),"공동 규칙과 개인의 선택 영역을 나누면 차이를 존중하면서 필요한 약속을 만들 수 있어요.","insight","관계 통찰력",1)
    )
}
