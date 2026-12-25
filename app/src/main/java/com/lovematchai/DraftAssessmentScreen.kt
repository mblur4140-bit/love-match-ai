// App page: 검사 허브·추가 검사 문항 검토·자기이해 리포트
package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Draft banks are visible as preparation topics; only administrators can preview unpublished content. */
@Composable
internal fun DraftAssessmentScreen(test:DraftTest?,isAdmin:Boolean,onBack:()->Unit) {
    val n=NeonAssessmentDesign
    val title=test?.title ?: "경계선 성격 특성 체크"
    val art=test?.art ?: "bpd"
    var index by rememberSaveable(test?.route) { mutableIntStateOf(-1) }
    var context by rememberSaveable(test?.route) { mutableStateOf("") }
    var answers by rememberSaveable(test?.route) { mutableStateOf(List(test?.questions?.size ?: 0){-1}) }
    var finished by rememberSaveable(test?.route) { mutableStateOf(false) }
    var detail by rememberSaveable(test?.route) { mutableStateOf(false) }
    Theme2InterceptBack(index>=0 && !finished) { if(index>0)index-- else index=-1 }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){
        if(test==null || !isAdmin || index<0 && !finished){
            Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
                NeonSymbol(art,Modifier.size(140.dp))
                Text(title,color=n.ink,fontSize=24.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
                Text(if(test==null)"감정과 관계에서 나타나는 반응" else test.instructions,color=n.muted,fontSize=14.sp,textAlign=TextAlign.Center)
            }
            NeonPanel {
                Text(if(test==null)"문항 준비 중" else if(isAdmin)"관리자 검토용 문항 · ${test.questions.size}개" else "검사 준비 중",color=n.cyan,fontWeight=FontWeight.Bold)
                Text(if(test==null)"현재 질문은행에 확정된 문항이 없습니다." else "자체 제작 초안으로 전문가 검토와 타당도 검증 전입니다. 진단, 위험도 판정 또는 검증된 선별검사가 아닙니다.",color=n.muted,fontSize=13.sp,lineHeight=20.sp)
            }
            if(test!=null && isAdmin){
                Text("불편하면 언제든 검토를 중단할 수 있습니다. 즉시 안전이 걱정되는 상황이라면 검사 대신 가까운 사람이나 응급 의료 서비스의 도움을 요청하세요.",color=n.muted,fontSize=12.sp,lineHeight=17.sp)
                if(test.options.isEmpty()){
                    Text("문항 검토 (응답·안전 분기 확정 전)",color=n.ink,fontWeight=FontWeight.Bold)
                    test.questions.forEach { q -> NeonPanel { Text(q.domain,color=n.cyan,fontSize=11.sp);Text(q.prompt,color=n.ink,fontSize=13.sp,lineHeight=19.sp) } }
                } else {
                    if(test.contextOptions.isNotEmpty()){
                        Text(if(test.route==130)"힘들었던 경험의 자세한 내용은 입력하지 마세요. 떠올리기 어렵다면 시작하지 않아도 됩니다." else "기준으로 삼을 상황을 하나 선택해 주세요.",color=n.muted,fontSize=13.sp)
                        test.contextOptions.forEach{ option ->
                            NeonMenuRow(option,"","nbti",if(context==option)"선택됨" else "선택",{context=option})
                        }
                        TextButton(onClick=onBack){Text("해당 없음 / 판단 어려움 / 답하고 싶지 않음",color=n.muted)}
                    }
                    NeonAction("문항 검토 시작", { index=0 },Modifier.fillMaxWidth(),test.contextOptions.isEmpty() || context.isNotEmpty())
                }
            }
            TextButton(onClick=onBack,modifier=Modifier.fillMaxWidth()){Text("검사 목록으로",color=n.cyan)}
        } else if(test!=null && finished){
            val answered=answers.count{it in test.options.indices}
            NeonPanel(accent=n.cyan){
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    NeonCompletionRing(answered,test.questions.size)
                    Column(Modifier.weight(1f)){Text("응답 요약",color=n.ink,fontSize=21.sp,fontWeight=FontWeight.ExtraBold);Text("${answered}개 응답 · ${test.questions.size-answered}개 미응답",color=n.muted,fontSize=12.sp)}
                }
                Text("문항별 응답 기록만 표시합니다. 임상적 의미, 총점, 위험 등급은 산출하지 않습니다.",color=n.muted,fontSize=12.sp)
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                listOf("일반 리포트" to false,"상세 응답" to true).forEach{(label,v)->Text(label,modifier=Modifier.weight(1f).background(if(detail==v)n.surfaceSoft else n.surface,RoundedCornerShape(12.dp)).clickable{detail=v}.padding(12.dp),color=if(detail==v)n.cyan else n.muted,textAlign=TextAlign.Center,fontWeight=FontWeight.Bold)}
            }
            test.questions.indices.groupBy{test.questions[it].domain}.forEach{(domain,indices)->
                NeonPanel{
                    Text(domain,color=n.ink,fontWeight=FontWeight.Bold)
                    val valid=indices.filter{answers[it] in test.options.indices}
                    Text("${valid.size} / ${indices.size}개 응답",color=n.muted,fontSize=12.sp)
                    LinearProgressIndicator(progress=valid.size.toFloat()/indices.size,modifier=Modifier.fillMaxWidth(),color=n.cyan,trackColor=n.outline)
                    if(detail) indices.forEach{ i -> Text(test.questions[i].prompt,color=n.ink,fontSize=12.sp);Text(test.options.getOrNull(answers[i]) ?: "미응답 / 판단 어려움",color=n.muted,fontSize=11.sp) }
                    else test.options.forEachIndexed{ i,option -> val count=valid.count{answers[it]==i};if(count>0)Text("$option · ${count}개",color=n.muted,fontSize=12.sp) }
                }
            }
            NeonAction("검사 목록으로",onBack,Modifier.fillMaxWidth())
        } else if(test!=null){
            val q=test.questions[index]
            Text("${index+1} / ${test.questions.size} · ${q.domain}",color=n.cyan,fontWeight=FontWeight.Bold)
            LinearProgressIndicator(progress=(index+1).toFloat()/test.questions.size,modifier=Modifier.fillMaxWidth(),color=n.cyan,trackColor=n.outline)
            NeonPanel(accent=n.blue){Text(q.prompt,color=n.ink,fontSize=18.sp,lineHeight=26.sp,fontWeight=FontWeight.Bold)}
            (test.options+"해당 없음 / 판단하기 어려움 / 답하지 않음").forEachIndexed{ i,option ->
                NeonMenuRow(option,"","test",if(answers[index]==i)"선택됨" else "선택",{answers=answers.toMutableList().also{it[index]=i}})
            }
            NeonAction(if(index==test.questions.lastIndex)"응답 결과 보기" else "다음 질문",{if(index==test.questions.lastIndex)finished=true else index++},Modifier.fillMaxWidth(),answers[index]>=0)
            TextButton(onClick={index=-1;answers=List(test.questions.size){-1};context=""}){Text("검사 중단",color=n.muted)}
        }
    }
}
