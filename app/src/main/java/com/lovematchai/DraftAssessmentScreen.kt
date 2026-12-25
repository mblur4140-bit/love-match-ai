// App page: 검사 허브·추가 검사 문항 검토·자기이해 리포트
package com.lovematchai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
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
internal fun DraftAssessmentScreen(test:DraftTest?,isAdmin:Boolean,connection:SupabaseConnection,
    archive: AssessmentArchiveSession,onBack:()->Unit) {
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
    var sample by rememberSaveable(test?.route) { mutableStateOf(false) }
    var showProgress by rememberSaveable(test?.route) { mutableStateOf(false) }
    var attemptAuthorized by rememberSaveable(test?.route) { mutableStateOf(false) }
    val pageScroll = rememberScrollState()
    val questionScroll = rememberScrollState()
    LaunchedEffect(test?.route, index, finished) {
        pageScroll.scrollTo(0)
        questionScroll.scrollTo(0)
    }
    LaunchedEffect(showProgress) {
        if (showProgress) pageScroll.scrollTo(0)
    }
    fun reset(){
        index=-1;context="";answers=List(test?.questions?.size ?: 0){-1};finished=false;sample=false;showProgress=false
    }
    Theme2InterceptBack(index>=0 && !finished) { if(showProgress)showProgress=false else if(index>0)index-- else reset() }
    val questionPhase=test!=null && canPreview && index>=0 && !finished && !showProgress
    Column(Modifier.fillMaxSize().then(if(questionPhase)Modifier else Modifier.verticalScroll(pageScroll)).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){
        if(test==null || !canPreview || index<0 && !finished){
            if(test != null) AssessmentIntroShowcase(test.route) else NeonAssessmentIntro(title, "", art)
            AssessmentIntroDetails(
                if(test==null || !canPreview) "검사 준비 중" else "${test.questions.size}개 문항",
                if(test==null) "현재 질문은행에 문항이 없습니다." else if(mock) "임시 질문 또는 미확정 선택지 · A~E 가상 응답"
                else test.instructions,
                if(test==null) "" else if(mock) "화면 테스트용이며 실제 성향이나 건강 상태를 판정하지 않습니다."
                else "자체 제작 초안으로 전문가 검토·타당도 검증 전이며 진단이나 위험도 판정에 쓰지 않습니다.",
                accent)

            if(test!=null && canPreview){
                Text("실제 경험을 입력할 필요 없이 가상의 응답을 선택할 수 있어요. 불편하면 언제든 테스트를 중단하세요.",color=n.muted,fontSize=12.sp,lineHeight=17.sp)
                if(test.contextOptions.isNotEmpty()){
                    Text("테스트 상황을 선택해 주세요. 실제 개인 경험을 제공할 필요는 없습니다.",color=n.muted,fontSize=13.sp)
                    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        (listOf("테스트용 가상 상황") + test.contextOptions).forEachIndexed { optionIndex, option ->
                            NeonQuestionChoice((optionIndex + 1).toString(), option, context == option, accent) { context = option }
                        }
                    }
                }
                val completedBefore = assessmentHasCompletedBefore(archive.records, test.route)
                AssessmentStartOrRetakeAction(connection,
                    needsRetakeGate = assessmentRetakeNeedsGate(completedBefore, attemptAuthorized),
                    preview = true, firstLabel = "검사 시작하기", introStyle = true,
                    enabled = !archive.loading && (test.contextOptions.isEmpty() || context.isNotEmpty()),
                    onStart = { attemptAuthorized = true; index = 0; sample = false })
                OutlinedButton(onClick={
                    answers=test.questions.indices.map{it % options.size}
                    attemptAuthorized=false;sample=true;finished=true
                },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.outlinedButtonColors(contentColor=n.cyan)){
                    Text("샘플 응답으로 리포트 미리보기")
                }
            }
            TextButton(onClick=onBack,modifier=Modifier.fillMaxWidth()){Text("검사 목록으로",color=n.cyan)}
        } else if(test!=null && finished){
            val id = rememberSaveable(test.route) { java.util.UUID.randomUUID().toString() }
            val createdAt = rememberSaveable(test.route) { System.currentTimeMillis() }
            val record = remember(id, answers, sample) {
                val validIndexes = DraftAssessmentBank.answeredIndexes(test, answers).toSet()
                val answered = validIndexes.size
                val summary = "총 ${test.questions.size}개 문항 중 ${answered}개에 선택 응답이 기록되었습니다. 이 결과는 분석 화면의 동작을 확인하기 위한 임시 기록이며 개인의 실제 성향이나 건강 상태를 해석하지 않습니다."
                ArchivedAssessmentReport(
                    id = id, route = test.route, title = title, art = art, createdAt = createdAt,
                    answered = answered, total = test.questions.size, preview = true, sample = sample,
                    generalHeading = "테스트 결과 요약", generalText = summary,
                    professionalHeading = "응답 기록 활용 안내", professionalText = summary,
                    sections = test.questions.indices.groupBy { test.questions[it].domain }.map { (domain, indices) ->
                        val valid = indices.filter { it in validIndexes }
                        ArchivedReportSection(domain, valid.size, indices.size,
                            generalLines = options.mapIndexedNotNull { i, option ->
                                val count = valid.count { answers.getOrNull(it) == i }
                                if (count > 0) "$option · ${count}개" else null
                            },
                            professionalLines = indices.map { i ->
                                val question = test.questions[i]
                                val answerIndex = answers.getOrNull(i) ?: -1
                                val questionTags = AssessmentEvidenceTagger.forDraft(test, question)
                                val answerTags = AssessmentEvidenceTagger.forDraftChoice(test, answerIndex)
                                val contextLabels = questionTags.contextTags.filter { it != "self_report" }.joinToString("·")
                                val responsePosition = answerTags.scalePosition?.let { "단계 ${it + 1}" } ?: "미응답"
                                "문항 ${i + 1} · ${question.prompt}\n" +
                                    (options.getOrNull(answerIndex) ?: "미응답 / 판단 어려움") +
                                    "\n근거 태그: ${questionTags.facetLabel} · ${contextLabels.ifBlank { "일반 경험" }}" +
                                    "\n응답 태그: ${answerTags.metric} · ${responsePosition} · 채점 방향 미확정"
                            }
                        )
                    }, disclaimer = "테스트 전용 기록입니다. 임상 진단이나 개인 성향의 검증된 분석 결과가 아닙니다."
                )
            }
            LaunchedEffect(record.id) { archive.add(record) }
            NeonReportOverview(title, art, record.answered, record.total, sample, previewOnly = true)
            val detail = AssessmentReportTabs(connection, record.id, preview = true, accent = accent)
            AssessmentReportContent(record, detail)
            Text("테스트 기록은 이번 로그인 세션에서만 보관됩니다.", color = n.muted, fontSize = 12.sp)
            AssessmentStartOrRetakeAction(connection, needsRetakeGate = true, preview = true,
                firstLabel = "검사 시작", retakeLabel = "검사 다시 하기",
                onStart = {
                    archive.add(record)
                    reset()
                    attemptAuthorized = true
                    if (test.contextOptions.isEmpty()) index = 0
                })
            NeonAction("검사 목록으로",onBack,Modifier.fillMaxWidth())
        } else if(test!=null && showProgress){
            NeonProgressPage(title, art, answers.count { it >= 0 }, test.questions.size,
                onResume = { showProgress = false }, includesSkipped = true)
        } else if(test!=null){
            val q=test.questions.getOrNull(index)
            if(q==null){
                Text("문항을 다시 시작해 주세요.",color=n.ink)
                NeonAction("처음으로",{reset()},Modifier.fillMaxWidth())
            }else{
                NeonQuestionProgress(q.domain,index,answers.count{it>=0},test.questions.size,accent){showProgress=true}
                Column(Modifier.weight(1f).verticalScroll(questionScroll),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    if(mock) Text("UI 테스트 전용 선택값",color=n.muted,fontSize=12.sp)
                    NeonQuestionPrompt(q.prompt, accent)
                    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        (options+skipLabel).forEachIndexed{ i,option ->
                            NeonQuestionChoice(if(i==options.size)"–" else ('A'+i).toString(),option,answers.getOrNull(index)==i,accent){
                                answers=answers.toMutableList().also{if(index in it.indices)it[index]=i}
                            }
                        }
                    }
                }
                NeonQuestionNav(index>0,(answers.getOrNull(index) ?: -1)>=0,if(index==test.questions.lastIndex)"리포트 확인하기" else "다음 질문",
                    {if(index>0)index--},{if(index==test.questions.lastIndex){attemptAuthorized=false;finished=true}else index++})
                TextButton(onClick={reset()}){Text("검사 중단",color=n.muted)}
            }
        }
    }
}
