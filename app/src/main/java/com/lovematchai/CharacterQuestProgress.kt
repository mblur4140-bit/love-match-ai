package com.lovematchai

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

internal object CharacterQuestProgressStore {
    data class Progress(val totalXp:Int, val completedQuestIds:Set<String>, val attributePoints:Map<String,Int>, val realmPoints:Map<String,Int>, val selectedAnswers:Map<String,Int> = emptyMap(), val hp:Int = 3, val hpRecoveryRemainingMs:Long = 30L*60L*1000L, val romanceAffinity:Int = 0, val romanceMilestones:Set<Int> = emptySet())
    private fun key(token:String):String? {
        val sub=runCatching {
            val p=token.split(".").getOrNull(1)?:error("JWT")
            JSONObject(String(Base64.decode(p,Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP),Charsets.UTF_8)).optString("sub")
        }.getOrDefault("").takeIf { it.isNotBlank() }?:return null
        return MessageDigest.getInstance("SHA-256").digest(sub.toByteArray()).take(12).joinToString(""){"%02x".format(it)}
            .let { "rpg_progress_$it" }
    }
    private const val HP_RECOVERY_INTERVAL_MS = 30L * 60L * 1000L
    private const val HP_RECOVERY_KEY = "hpRecoveryAt"

    @Synchronized
    fun load(context:Context,token:String):Progress {
        val k=key(token)?:return Progress(0,emptySet(),emptyMap(),emptyMap())
        val prefs=context.getSharedPreferences("love_match_rpg",Context.MODE_PRIVATE)
        val raw=prefs.getString(k,null)?:return Progress(0,emptySet(),emptyMap(),emptyMap())
        return runCatching {
            val j=JSONObject(raw); val a=j.optJSONArray("quests")?:JSONArray()
            val ids=(0 until a.length()).map { a.getString(it) }.toSet()
            fun map(name:String):Map<String,Int>{ val o=j.optJSONObject(name)?:JSONObject(); val m=mutableMapOf<String,Int>(); val it=o.keys(); while(it.hasNext()){val x=it.next();m[x]=o.optInt(x).coerceAtLeast(0)};return m }
            val now=System.currentTimeMillis()
            val oldHp=j.optInt("hp",3).coerceIn(0,3)
            var recoveryAt=j.optLong(HP_RECOVERY_KEY,now).takeIf{it>0}?:now
            var hp=oldHp
            if(hp>=3){hp=3;recoveryAt=now}
            else {
                val elapsed=(now-recoveryAt).coerceAtLeast(0L)
                val recovered=(elapsed/HP_RECOVERY_INTERVAL_MS).toInt()
                if(recovered>0){
                    hp=(hp+recovered).coerceAtMost(3)
                    recoveryAt=if(hp==3) now else recoveryAt+recovered*HP_RECOVERY_INTERVAL_MS
                }
            }
            val remaining=if(hp>=3)HP_RECOVERY_INTERVAL_MS else (HP_RECOVERY_INTERVAL_MS-(now-recoveryAt).coerceAtLeast(0L)%HP_RECOVERY_INTERVAL_MS)
            if(hp!=oldHp || !j.has(HP_RECOVERY_KEY) || j.optLong(HP_RECOVERY_KEY)!=recoveryAt){
                j.put("hp",hp).put(HP_RECOVERY_KEY,recoveryAt)
                prefs.edit().putString(k,j.toString()).apply()
            }
            Progress(j.optInt("xp").coerceAtLeast(0),ids,map("attrs"),map("realms"),map("answers"),hp,remaining,j.optInt("romanceAffinity").coerceIn(0,100),(0 until (j.optJSONArray("romanceMilestones")?.length() ?: 0)).mapNotNull { i -> j.optJSONArray("romanceMilestones")?.optInt(i) }.toSet())
        }.getOrDefault(Progress(0,emptySet(),emptyMap(),emptyMap()))
    }
    // Serialize read-modify-write so rapid or concurrent completion callbacks cannot award twice.
    @Synchronized
    fun complete(context:Context,token:String,quest:String,realm:String,attribute:String,bonus:Boolean,score:Boolean=true,selectedAnswer:Int=-1,healthDamage:Int=0,storyBonusXp:Int=0,affinityGain:Int=0):Progress {
        val k=key(token)?:return load(context,token); val old=load(context,token)
        if(quest in old.completedQuestIds)return old
        val xp=60+(if(bonus)20 else 0)+storyBonusXp.coerceAtLeast(0)
        val attrs=old.attributePoints.toMutableMap().apply { if(score)this[attribute]=(this[attribute]?:0)+1 }
        val realms=old.realmPoints.toMutableMap().apply { if(score)this[realm]=(this[realm]?:0)+1 }
        val answers=old.selectedAnswers.toMutableMap().apply { if(selectedAnswer>=0)this[quest]=selectedAnswer }; val hp=(old.hp-healthDamage.coerceAtLeast(0)).coerceIn(0,3)
        fun obj(m:Map<String,Int>)=JSONObject().apply { m.forEach{(x,v)->put(x,v)} }
        val affinity=(old.romanceAffinity+affinityGain.coerceAtLeast(0)).coerceIn(0,100); val milestones=(old.romanceMilestones+listOf(20,40,60,80).filter { it !in old.romanceMilestones && old.romanceAffinity<it && affinity>=it }).toSet(); val milestoneBonus=milestones.minus(old.romanceMilestones).size*30; val totalXp=xp+milestoneBonus; val now=System.currentTimeMillis(); val recoveryAt=if(hp>=3 || healthDamage>0)now else now-(HP_RECOVERY_INTERVAL_MS-old.hpRecoveryRemainingMs).coerceIn(0L,HP_RECOVERY_INTERVAL_MS); val j=JSONObject().put("xp",old.totalXp+totalXp).put("quests",JSONArray(old.completedQuestIds+quest)).put("attrs",obj(attrs)).put("realms",obj(realms)).put("answers",obj(answers)).put("hp",hp).put("romanceAffinity",affinity).put("romanceMilestones",JSONArray(milestones.toList())).put(HP_RECOVERY_KEY,recoveryAt)
        context.getSharedPreferences("love_match_rpg",Context.MODE_PRIVATE).edit().putString(k,j.toString()).apply()
        return Progress(old.totalXp+totalXp,old.completedQuestIds+quest,attrs,realms,answers,hp,if(hp>=3)HP_RECOVERY_INTERVAL_MS else if(healthDamage>0)HP_RECOVERY_INTERVAL_MS else old.hpRecoveryRemainingMs,affinity,milestones)
    }
}

/** Assessment stages grant 100 XP each; completed training quests add their saved XP. */
internal fun characterTotalXp(completedAssessmentStageCount:Int, questXp:Int):Int =
    completedAssessmentStageCount.coerceIn(0,15)*100 + questXp.coerceAtLeast(0)

/**
 * Counts only assessment stages that are actually complete. The same calculation
 * is shared by the world map, character profile and Love Training HUD.
 */
internal fun completedCharacterAssessmentStages(
    context:Context,
    accessToken:String,
    coreReport:LoveDnaReport? = null
):Set<String> {
    val earned=mutableSetOf<String>()
    val core=coreReport
    if(core!=null && core.answeredCount==core.totalCount && core.totalCount>0) {
        val levels=when {
            core.totalCount>=128 -> 3
            core.totalCount>=48 -> 2
            core.totalCount>=16 -> 1
            else -> 0
        }
        (1..levels).forEach { earned += "core_$it" }
    } else if(core==null) {
        val saved=CoreDnaProgressStore.load(context,accessToken)
        if(saved!=null && saved.showReport && saved.questionIds.isNotEmpty() &&
            saved.questionIds.all { saved.answers[it]!=null }) {
            val levels=when(saved.questionIds.size) {
                in 128..Int.MAX_VALUE -> 3
                in 48..127 -> 2
                in 16..47 -> 1
                else -> 0
            }
            (1..levels).forEach { earned += "core_$it" }
        }
    }
    RelationshipContext.values().forEach { relationship ->
        (0..2).forEach { levelIndex ->
            val saved=RelationshipNbtiProgressStore.load(context,accessToken,relationship,levelIndex)
            val fullyAnswered=saved!=null && saved.questionIds.isNotEmpty() &&
                saved.questionIds.all { saved.answers[it]!=null }
            val complete=when(levelIndex) {
                0 -> saved!=null && (saved.completedLevel>=1 || (saved.showResult && fullyAnswered))
                1 -> saved!=null && (saved.completedLevel>=2 || (saved.showResult && fullyAnswered))
                else -> saved!=null && saved.showResult && fullyAnswered
            }
            if(complete) earned += "${relationship.name.lowercase()}_${levelIndex+1}"
        }
    }
    return earned
}

internal data class RelationshipQuest(val id:String,val realm:String,val label:String,val title:String,val scene:String,val options:List<String>,val wisdom:String,val attribute:String,val attributeLabel:String,val thoughtfulOption:Int,val unsureOption:Int=3,val choiceReflections:List<String> = emptyList(),val practicalSteps:List<String> = emptyList(),val learningFocus:String = "",val chapter:String = "마음의 관찰",val difficulty:Int = 1,val chapterOrder:Int = 1,val healthRiskOptions:Set<Int> = emptySet())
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

        ,RelationshipQuest("rom_05","romantic","연인","혼자만의 시간이 필요할 때","상대가 오늘은 혼자 쉬고 싶다고 말했어요.",listOf("나를 사랑하지 않는다고 단정한다","필요한 시간을 존중하고 다시 만날 시간을 정한다","계속 이유를 캐묻는다","잘 모르겠어요"),"혼자만의 시간은 관계 거절과 같지 않아요. 서로의 회복 방식과 연결의 필요를 함께 조율하세요.","boundaries","경계 판단력",1)
        ,RelationshipQuest("rom_06","romantic","연인","질투가 생겼을 때","상대가 다른 사람과 즐겁게 대화하는 모습을 보고 불편함을 느꼈어요.",listOf("상대의 행동을 통제한다","내 감정의 이유를 살피고 구체적인 상황을 차분히 이야기한다","상대를 시험하려고 일부러 질투를 유발한다","잘 모르겠어요"),"질투는 감정이지 상대를 통제할 권리는 아니에요. 사실과 두려움을 구분해 대화해 보세요.","insight","관계 통찰력",1)
        ,RelationshipQuest("rom_07","romantic","연인","사과를 받았을 때","상대가 사과했지만 같은 일이 반복될까 걱정돼요.",listOf("사과했으니 즉시 모두 잊는다","사과의 말과 이후 행동의 변화를 함께 살핀다","다시는 믿지 않겠다고 선언한다","잘 모르겠어요"),"사과는 출발점이에요. 신뢰는 책임 있는 행동과 시간이 쌓이며 회복될 수 있어요.","pattern","패턴 감지력",1)
        ,RelationshipQuest("rom_08","romantic","연인","중요한 결정을 앞두고","함께 살거나 큰 지출을 하는 결정을 앞두고 의견이 달라요.",listOf("더 강하게 주장하는 사람이 결정한다","각자의 우려와 조건을 적고 충분히 검토할 시간을 갖는다","갈등을 피하려고 중요한 문제를 미룬다","잘 모르겠어요"),"큰 결정은 속도보다 충분한 정보와 자발적인 동의가 중요해요. 필요하면 결정을 보류할 수 있어요.","evidence","근거 판단력",1)

        ,RelationshipQuest("rom_09","romantic","첫 만남","우연히 마주친 첫인사","작은 카페에서 눈이 마주쳤어요. 먼저 인사를 건네고 싶지만 상대가 불편할 수도 있어요.",listOf("상대의 반응을 살피며 가볍게 인사하고 선택권을 존중한다","상대가 반드시 대답해야 한다고 생각한다","부담을 주지 않도록 아무 말 없이 따라간다","잘 모르겠어요"),"첫 만남에서는 가벼운 인사와 상대의 반응을 살피는 태도가 좋아요. 관심은 표현하되 거절할 자유도 존중하세요.","boundaries","경계 존중",1),
        RelationshipQuest("rom_10","romantic","첫 만남","대화의 공통점","짧은 대화에서 취미가 비슷하다는 걸 알게 됐어요. 대화를 더 이어가고 싶습니다.",listOf("내 이야기만 길게 이어간다","상대에게도 질문하며 서로 말할 기회를 나눈다","빠르게 사적인 정보를 묻는다","잘 모르겠어요"),"좋은 대화는 서로의 속도를 맞추는 과정이에요. 열린 질문과 경청으로 편안함을 만들어 보세요.","empathy","공감 이해력",1),
        RelationshipQuest("rom_11","romantic","데이트","첫 데이트 장소 정하기","첫 데이트를 앞두고 장소와 비용에 대한 생각이 달라요.",listOf("내가 원하는 장소로 일방적으로 정한다","취향·예산·이동 편의를 함께 확인해 정한다","비용을 상대에게 모두 맡긴다","잘 모르겠어요"),"데이트는 한 사람의 계획을 따르는 일이 아니에요. 예산과 편의, 취향을 함께 고려해 합의하세요.","trust","상호 배려",1),
        RelationshipQuest("rom_12","romantic","데이트","데이트 중 생긴 작은 실수","예약이 누락되어 기다리게 됐어요. 상대도 조금 실망한 것 같습니다.",listOf("상대 탓으로 돌린다","실수를 인정하고 대안을 함께 찾아본다","아무 일도 아닌 듯 무시한다","잘 모르겠어요"),"실수를 인정하고 함께 대안을 찾는 태도는 완벽한 계획보다 더 큰 신뢰를 줄 수 있어요.","trust","신뢰 판단력",1),
        RelationshipQuest("rom_13","romantic","기념일","기대가 달랐던 기념일","나는 특별한 이벤트를 기대했지만 상대는 평소처럼 보내자고 해요.",listOf("사랑이 부족하다고 단정한다","서로 기대했던 방식과 가능한 범위를 이야기한다","상대가 눈치채도록 서운함만 표현한다","잘 모르겠어요"),"기념일의 의미는 사람마다 달라요. 기대를 미리 나누고 두 사람 모두 편안한 방식을 찾아보세요.","empathy","기대 조율",1),
        RelationshipQuest("rom_14","romantic","기념일","선물의 의미","상대가 준비한 선물이 내 취향과 조금 달라요.",listOf("성의가 없다고 평가한다","고마움을 전하고 선호를 부드럽게 나눈다","다른 사람의 선물과 비교한다","잘 모르겠어요"),"선물의 마음과 취향은 다를 수 있어요. 감사와 솔직한 표현을 함께 전할 수 있습니다.","empathy","공감 이해력",1),
        RelationshipQuest("rom_15","romantic","갈등과 화해","서로 상처가 된 말","감정이 격해져 서로에게 상처가 되는 말을 했어요.",listOf("누가 더 심하게 말했는지 따진다","상처 준 표현을 구체적으로 인정하고 서로의 감정을 듣는다","아무 일 없던 것처럼 덮는다","잘 모르겠어요"),"화해는 상처를 축소하는 일이 아니에요. 책임을 인정하고 재발을 줄일 방법을 함께 정해 보세요.","trust","회복 신뢰",1),
        RelationshipQuest("rom_16","romantic","갈등과 화해","다시 쌓는 신뢰","사과 이후에도 마음이 쉽게 풀리지 않아요.",listOf("즉시 예전처럼 행동하라고 요구한다","시간을 두고 작은 약속과 행동으로 신뢰를 확인한다","계속 벌을 주듯 과거 일을 꺼낸다","잘 모르겠어요"),"신뢰 회복에는 시간이 필요할 수 있어요. 말뿐 아니라 지속적인 행동과 서로의 경계를 살피세요.","pattern","관계 회복력",1)

        ,RelationshipQuest("rom_chat_01","romantic","LOVE TALK","첫 메시지 보내기","서로 매칭된 뒤 처음 메시지를 보내려 해요. 부담스럽지 않으면서 대화를 시작하고 싶습니다.",listOf("프로필에서 본 공통 관심사를 언급하고 편하게 답할 질문을 건넨다","안녕이라고만 보내고 상대가 대화를 모두 이끌기를 기다린다","왜 먼저 연락하지 않았냐고 따진다","잘 모르겠어요"),"첫 메시지는 짧고 구체적인 공통 관심사와 열린 질문을 담으면 답하기 쉬워요. 상대가 답할 여유도 남겨 주세요.","empathy","대화 시작",0)
        ,RelationshipQuest("rom_chat_02","romantic","LOVE TALK","답장이 늦어졌을 때","메시지를 보낸 뒤 한동안 답장이 없어요. 아직 상대의 상황은 알지 못합니다.",listOf("연속으로 메시지를 보내며 답을 재촉한다","상대의 시간을 존중하고 편할 때 답해도 괜찮다는 여지를 둔다","일부러 더 늦게 답해 보복한다","잘 모르겠어요"),"메시지 응답 속도만으로 관심을 단정하지 마세요. 재촉보다 여유를 주고 서로 편한 연락 리듬을 알아가면 좋아요.","boundaries","연락 속도 존중",1)
        ,RelationshipQuest("rom_chat_03","romantic","LOVE TALK","대화가 끊겼을 때","몇 차례 메시지를 주고받은 뒤 대화가 잠시 멈췄어요. 자연스럽게 다시 이어가고 싶습니다.",listOf("상대가 답할 때까지 같은 질문을 반복한다","앞서 나눈 관심사와 연결되는 가벼운 질문이나 내 경험을 하나 나눈다","대화가 재미없다고 상대를 평가한다","잘 모르겠어요"),"대화를 억지로 이어갈 필요는 없어요. 공통 관심사나 새로운 경험을 가볍게 나누고 상대의 반응을 살펴보세요.","insight","대화 이어가기",1)
        ,RelationshipQuest("rom_chat_04","romantic","LOVE TALK","데이트를 제안하는 메시지","대화가 잘 이어져 함께 만나보고 싶어요. 상대가 부담을 느끼지 않도록 제안하고 싶습니다.",listOf("구체적인 활동과 가능한 시간을 제안하되 거절하거나 다른 날을 고를 여지를 준다","오늘 당장 만나야 한다고 요구한다","장소와 시간을 모두 정한 뒤 통보한다","잘 모르겠어요"),"좋은 제안은 구체적이면서도 선택권을 남겨요. 일정과 장소를 함께 조율하고 거절도 편하게 말할 수 있어야 합니다.","boundaries","만남 제안",0)
        ,RelationshipQuest("rom_chat_05","romantic","LOVE TALK","짧은 답장을 받았을 때","상대가 평소보다 짧게 답했어요. 바쁜 것인지 대화를 원하지 않는지는 알 수 없습니다.",listOf("기분이 나쁘다고 바로 따진다","상황을 단정하지 않고 가볍게 확인하거나 대화를 잠시 마무리한다","더 많은 메시지를 보내 반응을 시험한다","잘 모르겠어요"),"짧은 답장 하나만으로 감정을 확정하지 마세요. 확인할 수 있는 질문을 하거나 상대가 여유를 찾을 때까지 기다릴 수 있어요.","evidence","메시지 해석",1)
        ,RelationshipQuest("rom_chat_06","romantic","LOVE TALK","대화를 기분 좋게 마무리하기","즐겁게 대화를 나눴고 이제 쉬어야 해요. 다음 대화의 여지를 남기며 마무리하고 싶습니다.",listOf("오늘 나눈 이야기 중 좋았던 점을 전하고 다음에 이야기할 주제를 가볍게 남긴다","상대가 붙잡을 때까지 작별 인사를 하지 않는다","답장을 더 받으려고 서운함을 표현한다","잘 모르겠어요"),"좋은 마무리는 상대의 시간을 존중하면서도 대화의 즐거움을 표현해요. 다음 연락을 약속처럼 강요하지 않아도 됩니다.","trust","대화 마무리",0)
        ,RelationshipQuest("friend_05","friendship","친구","친구의 부탁을 거절할 때","친구가 무리한 부탁을 했지만 거절하면 서운해할까 걱정돼요.",listOf("싫어도 무조건 들어준다","어려운 이유와 가능한 대안을 솔직하고 간결하게 말한다","답을 피하며 연락을 끊는다","잘 모르겠어요"),"건강한 우정에는 거절할 자유도 있어요. 가능한 범위를 명확히 말하면 오해를 줄일 수 있습니다.","boundaries","경계 판단력",1)
        ,RelationshipQuest("friend_06","friendship","친구","새로운 친구와 가까워질 때","새로 알게 된 사람이 빠르게 개인적인 이야기를 많이 나누자고 해요.",listOf("친해지려면 모든 것을 바로 공개한다","내가 편안한 속도와 공개 범위를 스스로 정한다","상대의 의도를 나쁘게 단정한다","잘 모르겠어요"),"친밀감에는 각자의 속도가 있어요. 개인 정보와 신뢰는 시간을 두고 나누어도 괜찮아요.","trust","신뢰 판단력",1)
        ,RelationshipQuest("friend_07","friendship","친구","친구 사이의 비교","친구의 성취를 듣고 축하하면서도 내 마음 한편이 복잡해요.",listOf("비교하며 친구의 성취를 깎아내린다","축하를 전하고 내 감정과 목표도 따로 돌아본다","질투를 감추려고 연락을 피한다","잘 모르겠어요"),"복합적인 감정은 자연스러울 수 있어요. 친구를 축하하면서 나의 바람도 돌볼 수 있습니다.","empathy","공감 이해력",1)
        ,RelationshipQuest("friend_08","friendship","친구","갈등을 중재해 달라는 부탁","두 친구가 다투고 각자 내 편을 들어 달라고 해요.",listOf("한쪽 이야기만 듣고 판정한다","양쪽의 동의를 확인하고 중립적인 범위에서 듣는다","동의 없이 대화 내용을 전달한다","잘 모르겠어요"),"중재는 당사자 모두의 동의와 공정한 경계가 필요해요. 혼자 해결해야 할 의무는 없습니다.","evidence","근거 판단력",1)
        ,RelationshipQuest("work_05","workplace","직장","공로가 누락되었을 때","보고서에서 내가 맡은 업무가 빠진 것을 발견했어요.",listOf("회의에서 동료를 공개적으로 비난한다","기록과 사실을 정리해 담당자에게 정중히 수정 요청한다","다음부터 협조를 거부한다","잘 모르겠어요"),"기여를 정확히 기록하는 것은 정당한 일이에요. 감정적 비난보다 확인 가능한 자료와 구체적 요청이 효과적입니다.","evidence","근거 판단력",1)
        ,RelationshipQuest("work_06","workplace","직장","업무 실수를 발견했을 때","내가 제출한 자료에 중요한 오류가 있음을 뒤늦게 알았어요.",listOf("들키지 않도록 숨긴다","영향 범위를 확인하고 신속히 공유하며 수정안을 제시한다","다른 사람의 책임으로 돌린다","잘 모르겠어요"),"실수를 빨리 알리고 바로잡는 태도는 피해를 줄이고 신뢰를 지키는 데 도움이 됩니다.","trust","신뢰 판단력",1)
        ,RelationshipQuest("work_07","workplace","직장","경계 없는 연락","퇴근 후에도 업무 메시지가 반복해서 도착해 쉬기 어려워요.",listOf("불만을 참으며 항상 즉시 답한다","긴급 기준과 응답 가능 시간을 팀과 합의한다","상대에게 감정적으로 대응한다","잘 모르겠어요"),"업무상 긴급성과 개인의 휴식권을 함께 고려해 응답 기준을 명확히 합의하세요.","boundaries","경계 판단력",1)
        ,RelationshipQuest("work_08","workplace","직장","소문을 들었을 때","동료에 관한 부정적인 이야기를 들었지만 사실 여부는 확인되지 않았어요.",listOf("다른 사람에게 전달해 확인한다","확인되지 않은 이야기를 퍼뜨리지 않고 업무상 필요한 사실만 확인한다","소문을 근거로 동료를 대한다","잘 모르겠어요"),"확인되지 않은 정보는 평판에 피해를 줄 수 있어요. 업무에 필요한 사실과 사적인 추측을 구분하세요.","evidence","근거 판단력",1)
        ,RelationshipQuest("family_05","family","가족","세대 차이로 생긴 오해","가족과 생활 방식이나 가치관이 달라 대화가 자주 어긋나요.",listOf("상대가 시대에 뒤떨어졌다고 말한다","서로의 경험을 묻고 합의 가능한 주제부터 이야기한다","아예 대화를 포기한다","잘 모르겠어요"),"차이를 없애려 하기보다 서로의 배경을 이해하고 함께 지킬 규칙을 찾아보세요.","empathy","공감 이해력",1)
        ,RelationshipQuest("family_06","family","가족","가족의 사생활 존중","가족 구성원이 개인적인 일정과 대화를 자세히 알려주지 않아요.",listOf("가족이니 모두 공유해야 한다고 요구한다","안전과 공동 책임에 필요한 범위를 제외하고 사생활을 존중한다","몰래 휴대전화를 확인한다","잘 모르겠어요"),"가족이라는 이유만으로 사생활 동의가 사라지지 않아요. 필요한 정보의 범위를 대화로 정하세요.","boundaries","경계 판단력",1)
        ,RelationshipQuest("family_07","family","가족","도움을 요청하기 어려울 때","혼자 감당하기 벅찬 일이 있지만 가족에게 말하기 망설여져요.",listOf("아무 말 없이 계속 버틴다","필요한 도움을 구체적으로 설명하고 가능한 지원을 요청한다","가족이 알아서 눈치채길 기다린다","잘 모르겠어요"),"도움을 요청하는 것은 약함이 아니에요. 필요한 일과 원하는 지원을 구체적으로 표현해 보세요.","insight","관계 통찰력",1)
        ,RelationshipQuest("family_08","family","가족","오래된 갈등을 다시 다룰 때","예전 갈등이 반복해서 떠올라 가족과 대화하기가 어려워요.",listOf("과거의 잘못을 한꺼번에 따진다","지금 다룰 한 가지 주제를 정하고 감당 가능한 범위에서 대화한다","불편한 감정을 무조건 억누른다","잘 모르겠어요"),"모든 문제를 한 번에 해결할 필요는 없어요. 안전한 범위와 대화 목표를 정하고 필요하면 도움을 요청하세요.","insight","관계 통찰력",1)

    )

    private val ungroupedQuests: List<RelationshipQuest> = quests + ExplorationScenarioBank.scenarios.map { scenario ->
        RelationshipQuest(
            id = "expert_" + scenario.id,
            realm = scenario.realmId,
            label = scenario.realmName,
            title = scenario.title,
            scene = scenario.situation + "\n" + scenario.question,
            options = scenario.choices.map { it.label },
            wisdom = "학습 주제: " + scenario.learningFocus,
            attribute = scenario.attributeKey,
            attributeLabel = when (scenario.attributeKey) {
                "evidence" -> "근거 판단력"
                "pattern" -> "패턴 감지력"
                "trust" -> "신뢰 판단력"
                "empathy" -> "공감 이해력"
                "boundaries" -> "경계 판단력"
                else -> "관계 통찰력"
            },
            thoughtfulOption = -1,
            unsureOption = scenario.choices.indexOfFirst { it.isUnsure },
            choiceReflections = scenario.choices.map { it.reflection },
            practicalSteps = scenario.choices.map { it.practicalStep },
            learningFocus = scenario.learningFocus
        )
    }

    private val legacyHealthRisks = mapOf(
        "rom_01" to setOf(2), "rom_03" to setOf(0,2), "rom_06" to setOf(0,2),
        "friend_03" to setOf(0,2), "friend_04" to setOf(0,2),
        "work_06" to setOf(0,2), "work_08" to setOf(0,2),
        "family_03" to setOf(0,2), "family_06" to setOf(0,2)
    )

    // Chapter and difficulty are based on story order within each world, never character level.
    val allQuests: List<RelationshipQuest> = run {
        val counters = mutableMapOf<String, Int>()
        ungroupedQuests.map { quest ->
            val order = (counters[quest.realm] ?: 0) + 1
            counters[quest.realm] = order
            val chapter = when (order) {
                in 1..3 -> "마음의 관찰"
                in 4..7 -> "대화와 경계"
                else -> "신뢰와 회복"
            }
            val difficulty = when (order) {
                in 1..3 -> 1
                in 4..7 -> 2
                else -> 3
            }
            quest.copy(chapter = chapter, difficulty = difficulty, chapterOrder = order, healthRiskOptions = quest.healthRiskOptions.ifEmpty { legacyHealthRisks[quest.id] ?: emptySet() })
        }
    }
}
