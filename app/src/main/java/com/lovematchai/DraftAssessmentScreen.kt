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

/** Preview screens are available to administrators and in debug APKs, never a validated diagnosis. */
@Composable
internal fun DraftAssessmentScreen(test:DraftTest?,isAdmin:Boolean,onBack:()->Unit) {
    val n=NeonAssessmentDesign
    val canPreview=DraftAssessmentBank.canPreview(isAdmin,BuildConfig.DEBUG)
    val title=test?.title ?: "검사 준비 중"
    val art=test?.let{assessmentArt(it.route)} ?: "nbti"
    val accent=n.accent(art)
    val options=test?.let(DraftAssessmentBank::previewOptions).orEmpty()
    val mock=test?.let(DraftAssessmentBank::usesMockOptions) ?: false
    val skipLabel="해당 없음 / 판단하기 어려움 / 답하지 않음"
    var index by rememberSaveable(test?.route) { mutableIntStateOf(-1) }
    var context by rememberSaveable(test?.route) { mutableStateOf("") }
    var answers by rememberSaveable(test?.route) { mutableStateOf(List(test?.questions?.size ?: 0){-1}) }
    var finished by rememberSaveable(test?.route) { mutableStateOf(false) }
    var detail by rememberSaveable(test?.route) { mutableStateOf(false) }
    var sample by rememberSaveable(test?.route) { mutableStateOf(false) }
    var showProgress by rememberSaveable(test?.route) { mutableStateOf(false) }
    val scroll=rememberScrollState()
    LaunchedEffect(index,finished) { scroll.scrollTo(0) }
    fun reset(){
        index=-1;context="";answers=List(test?.questions?.size ?: 0){-1};finished=false;detail=false;sample=false;showProgress=false
    }
    Theme2InterceptBack(index>=0 && !finished) { if(showProgress)showProgress=false else if(index>0)index-- else reset() }
    val questionPhase=test!=null && canPreview && index>=0 && !finished && !showProgress
    Column(Modifier.fillMaxSize().then(if(questionPhase)Modifier else Modifier.verticalScroll(scroll)).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){
        if(test==null || !canPreview || index<0 && !finished){
            Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
                NeonSymbol(art,Modifier.size(140.dp))
                Text(title,color=n.ink,fontSize=24.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
                Text(test?.instructions.orEmpty(),color=n.muted,fontSize=14.sp,textAlign=TextAlign.Center)
            }
            NeonPanel {
                Text(if(test==null || !canPreview)"검사 준비 중" else "테스트용 문항 · ${test.questions.size}개",color=n.cyan,fontWeight=FontWeight.Bold)
                Text(if(test==null)"현재 질문은행에 문항이 없습니다." else if(mock)"임시 질문 또는 미확정 선택지를 사용하는 화면 테스트입니다. A~E는 가상 선택값이며 실제 성향·건강 상태를 판정하지 않습니다." else "자체 제작 초안으로 전문가 검토와 타당도 검증 전입니다. 진단, 위험도 판정 또는 검증된 선별검사가 아닙니다.",color=n.muted,fontSize=13.sp,lineHeight=20.sp)
            }
            if(test!=null && canPreview){
                Text("실제 경험을 입력할 필요 없이 가상의 응답을 선택할 수 있어요. 불편하면 언제든 테스트를 중단하세요.",color=n.muted,fontSize=12.sp,lineHeight=17.sp)
                if(test.contextOptions.isNotEmpty()){
                    Text("테스트 상황을 선택해 주세요. 실제 개인 경험을 제공할 필요는 없습니다.",color=n.muted,fontSize=13.sp)
                    (listOf("테스트용 가상 상황")+test.contextOptions).forEach{ option ->
                        NeonMenuRow(option,"","nbti",if(context==option)"선택됨" else "선택",{context=option})
                    }
                }
                NeonAction("질문 테스트 시작", { index=0;sample=false },Modifier.fillMaxWidth(),test.contextOptions.isEmpty() || context.isNotEmpty())
                OutlinedButton(onClick={
                    answers=test.questions.indices.map{it % options.size}
                    sample=true;finished=true;detail=false
                },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.outlinedButtonColors(contentColor=n.cyan)){
                    Text("샘플 응답으로 리포트 미리보기")
                }
            }
            TextButton(onClick=onBack,modifier=Modifier.fillMaxWidth()){Text("검사 목록으로",color=n.cyan)}
        } else if(test!=null && finished){
            val validIndexes=DraftAssessmentBank.answeredIndexes(test,answers).toSet()
            val answered=validIndexes.size
            Text("분석 리포트 · 테스트",color=n.ink,fontSize=25.sp,fontWeight=FontWeight.ExtraBold)
            NeonPanel(accent=n.accent(art)){
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    NeonCompletionRing(answered,test.questions.size)
                    Column(Modifier.weight(1f)){
                        Text(title,color=n.ink,fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
                        Text("${answered}개 응답 · ${test.questions.size-answered}개 미응답",color=n.muted,fontSize=12.sp)
                        if(sample) Text("가상 샘플 응답",color=n.cyan,fontSize=12.sp,fontWeight=FontWeight.Bold)
                    }
                }
                Text("응답 완료율과 선택 내역만 표시합니다. 점수, 증상 수준, 위험 등급 및 진단은 산출하지 않습니다.",color=n.muted,fontSize=12.sp)
            }
            NeonReportTabs(listOf("일반 리포트","전문 리포트"),if(detail)1 else 0,{detail=it==1},accent)
            Text(if(detail)"응답 근거 · 질문별 선택" else "영역별 응답 요약",color=n.ink,fontSize=17.sp,fontWeight=FontWeight.Bold)
            test.questions.indices.groupBy{test.questions[it].domain}.forEach{(domain,indices)->
                NeonPanel{
                    Text(domain,color=n.ink,fontWeight=FontWeight.Bold)
                    val valid=indices.filter{it in validIndexes}
                    Text("${valid.size} / ${indices.size}개 응답",color=n.muted,fontSize=12.sp)
                    LinearProgressIndicator(progress=valid.size.toFloat()/indices.size,modifier=Modifier.fillMaxWidth(),color=n.cyan,trackColor=n.outline)
                    if(detail) indices.forEach{ i -> Text(test.questions[i].prompt,color=n.ink,fontSize=12.sp);Text(options.getOrNull(answers.getOrNull(i) ?: -1) ?: "미응답 / 판단 어려움",color=n.muted,fontSize=11.sp) }
                    else options.forEachIndexed{ i,option -> val count=valid.count{answers.getOrNull(it)==i};if(count>0)Text("$option · ${count}개",color=n.muted,fontSize=12.sp) }
                }
            }
            NeonPanel(accent=n.accent(art)){
                Text(if(detail)"응답 기록 활용 안내" else "테스트 결과 요약",color=n.ink,fontSize=16.sp,fontWeight=FontWeight.ExtraBold)
                Text("총 ${test.questions.size}개 문항 중 ${answered}개에 선택 응답이 기록되었습니다. 이 결과는 분석 화면의 동작을 확인하기 위한 임시 기록이며 개인의 실제 성향이나 건강 상태를 해석하지 않습니다.",color=n.muted,fontSize=13.sp,lineHeight=20.sp)
            }
            OutlinedButton(onClick={reset()},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.outlinedButtonColors(contentColor=n.cyan)){Text("다시 테스트하기")}
            NeonAction("검사 목록으로",onBack,Modifier.fillMaxWidth())
        } else if(test!=null && showProgress){
            NeonProgressPage(title,art,answers.count{it>=0},test.questions.size){showProgress=false}
        } else if(test!=null){
            val q=test.questions.getOrNull(index)
            if(q==null){
                Text("문항을 다시 시작해 주세요.",color=n.ink)
                NeonAction("처음으로",{reset()},Modifier.fillMaxWidth())
            }else{
                NeonQuestionProgress(q.domain,index,answers.count{it>=0},test.questions.size,accent){showProgress=true}
                Column(Modifier.weight(1f).verticalScroll(scroll),verticalArrangement=Arrangement.spacedBy(9.dp)){
                    if(mock) Text("UI 테스트 전용 선택값",color=n.muted,fontSize=12.sp)
                    NeonPanel(accent=accent){Text(q.prompt,color=n.ink,fontSize=19.sp,lineHeight=28.sp,fontWeight=FontWeight.Bold)}
                    (options+skipLabel).forEachIndexed{ i,option ->
                        NeonQuestionChoice(if(i==options.size)"–" else ('A'+i).toString(),option,answers.getOrNull(index)==i,accent){
                            answers=answers.toMutableList().also{if(index in it.indices)it[index]=i}
                        }
                    }
                }
                NeonQuestionNav(index>0,(answers.getOrNull(index) ?: -1)>=0,if(index==test.questions.lastIndex)"리포트 확인하기" else "다음 질문",
                    {if(index>0)index--},{if(index==test.questions.lastIndex){finished=true;detail=false}else index++})
                TextButton(onClick={reset()}){Text("검사 중단",color=n.muted)}
            }
        }
    }
}
