<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Every successful modification MUST be recorded in docs/WORK_LOG.md with KST timestamp, exact paths, base/resulting commit, and verification status. Append only.
App page: N/A — shared CORE DNA/NBTI facet audit register, not a UI page.
-->
# CORE DNA 128 facet × NBTI 교차 심사 대장

- 버전: 0.1 — 초기 검토 대장
- 기준 브랜치: `theme2-current`
- 기준 HEAD: `061a418550c0b24afc9856b10dec439003eb586e`
- 상태: 전수 심사 대장 생성. 아래 NBTI 축은 **현행 코드의 잠정 연결을 그대로 옮긴 것**이며, 적합성 승인이나 새 설계 배정이 아니다.

## 심사 규칙

- 심사 단위는 128개 facet이다. 각 facet은 세 맥락 질문 ID를 모두 포함하므로 대장 1행이 3개 질문에 대응한다.
- 현행 축은 `CoreDnaNbtiIntegration`의 상위 영역 단위 연결을 표시한 참조값이다.
- 각 facet은 CORE DNA 적합성, NBTI 축 적합성, 양극단 변별력, 선택지별 이중 점수, 맥락 일관성, 편향을 독립 심사한다.
- 현행 축을 그대로 승인하지 않는다. 변경이 필요하면 근거와 함께 새 주 축을 지정한다.
- 심사 상태: 미심사 → 검토 중 → 수정 필요/분리/보류 → 문구 검토 통과. 문구 검토 통과는 통계적 타당화를 의미하지 않는다.
- 각 facet의 세 맥락은 동일한 핵심 행동 구성개념을 유지하되 맥락 표현이 실제 생활에 자연스러운지 각각 확인한다.

## 현행 코드의 축별 영역 묶음(참조 전용)

- EI: emotion, social, stress, intimacy (32 facets)
- SN: romance, play, future, trust (32 facets)
- TF: communication, care, conflict, values (32 facets)
- JP: decision, independence, repair, affection (32 facets)

## 128개 facet 및 384개 질문 ID 대장

| 영역 ID | Facet 번호 | Facet | 현행 잠정축 | 일상 / 일·학습 / 친구·모임 질문 ID | 심사 상태 |
|---|---:|---|---|---|---|
| emotion | 0 | 감정 인식 | EI | corev2_emotion_0_0 · corev2_emotion_0_1 · corev2_emotion_0_2 | REVISE — 1차 검토 |
| emotion | 1 | 감정 언어화 | EI | corev2_emotion_1_0 · corev2_emotion_1_1 · corev2_emotion_1_2 | REVISE — 1차 검토 |
| emotion | 2 | 표현의 직접성 | EI | corev2_emotion_2_0 · corev2_emotion_2_1 · corev2_emotion_2_2 | REVISE — 1차 검토 |
| emotion | 3 | 감정 공유 | EI | corev2_emotion_3_0 · corev2_emotion_3_1 · corev2_emotion_3_2 | REVISE — 1차 검토 |
| emotion | 4 | 긍정 감정 표현 | EI | corev2_emotion_4_0 · corev2_emotion_4_1 · corev2_emotion_4_2 | REVISE — 1차 검토 |
| emotion | 5 | 불편감 표현 | EI | corev2_emotion_5_0 · corev2_emotion_5_1 · corev2_emotion_5_2 | REVISE — 1차 검토 |
| emotion | 6 | 정서 개방성 | EI | corev2_emotion_6_0 · corev2_emotion_6_1 · corev2_emotion_6_2 | REVISE — 1차 검토 |
| emotion | 7 | 표현 조절 | EI | corev2_emotion_7_0 · corev2_emotion_7_1 · corev2_emotion_7_2 | REVISE — 1차 검토 |
| conflict | 0 | 문제 직면 | TF | corev2_conflict_0_0 · corev2_conflict_0_1 · corev2_conflict_0_2 | REVISE — 2차 검토 |
| conflict | 1 | 진정 시간 | TF | corev2_conflict_1_0 · corev2_conflict_1_1 · corev2_conflict_1_2 | REVISE — 2차 검토 |
| conflict | 2 | 논점 유지 | TF | corev2_conflict_2_0 · corev2_conflict_2_1 · corev2_conflict_2_2 | REVISE — 2차 검토 |
| conflict | 3 | 대안 탐색 | TF | corev2_conflict_3_0 · corev2_conflict_3_1 · corev2_conflict_3_2 | REVISE — 2차 검토 |
| conflict | 4 | 타협 유연성 | TF | corev2_conflict_4_0 · corev2_conflict_4_1 · corev2_conflict_4_2 | REVISE — 2차 검토 |
| conflict | 5 | 책임 인정 | TF | corev2_conflict_5_0 · corev2_conflict_5_1 · corev2_conflict_5_2 | REVISE — 2차 검토 |
| conflict | 6 | 재발 예방 | TF | corev2_conflict_6_0 · corev2_conflict_6_1 · corev2_conflict_6_2 | REVISE — 2차 검토 |
| conflict | 7 | 감정 조절 | TF | corev2_conflict_7_0 · corev2_conflict_7_1 · corev2_conflict_7_2 | REVISE — 2차 검토 |
| affection | 0 | 자기 확신 | JP | corev2_affection_0_0 · corev2_affection_0_1 · corev2_affection_0_2 | 미심사 |
| affection | 1 | 피드백 민감도 | JP | corev2_affection_1_0 · corev2_affection_1_1 · corev2_affection_1_2 | 미심사 |
| affection | 2 | 칭찬 수용 | JP | corev2_affection_2_0 · corev2_affection_2_1 · corev2_affection_2_2 | 미심사 |
| affection | 3 | 성취 인정 | JP | corev2_affection_3_0 · corev2_affection_3_1 · corev2_affection_3_2 | 미심사 |
| affection | 4 | 일관성 욕구 | JP | corev2_affection_4_0 · corev2_affection_4_1 · corev2_affection_4_2 | 미심사 |
| affection | 5 | 확인 요청 | JP | corev2_affection_5_0 · corev2_affection_5_1 · corev2_affection_5_2 | 미심사 |
| affection | 6 | 평가 영향 | JP | corev2_affection_6_0 · corev2_affection_6_1 · corev2_affection_6_2 | 미심사 |
| affection | 7 | 자기 격려 | JP | corev2_affection_7_0 · corev2_affection_7_1 · corev2_affection_7_2 | 미심사 |
| independence | 0 | 독립적 판단 | JP | corev2_independence_0_0 · corev2_independence_0_1 · corev2_independence_0_2 | 미심사 |
| independence | 1 | 개인 시간 | JP | corev2_independence_1_0 · corev2_independence_1_1 · corev2_independence_1_2 | 미심사 |
| independence | 2 | 경계 설정 | JP | corev2_independence_2_0 · corev2_independence_2_1 · corev2_independence_2_2 | 미심사 |
| independence | 3 | 도움 요청 | JP | corev2_independence_3_0 · corev2_independence_3_1 · corev2_independence_3_2 | 미심사 |
| independence | 4 | 역할 분담 | JP | corev2_independence_4_0 · corev2_independence_4_1 · corev2_independence_4_2 | 미심사 |
| independence | 5 | 의견 조율 | JP | corev2_independence_5_0 · corev2_independence_5_1 · corev2_independence_5_2 | 미심사 |
| independence | 6 | 자기 주도 | JP | corev2_independence_6_0 · corev2_independence_6_1 · corev2_independence_6_2 | 미심사 |
| independence | 7 | 상호 의존 | JP | corev2_independence_7_0 · corev2_independence_7_1 · corev2_independence_7_2 | 미심사 |
| communication | 0 | 경청 | TF | corev2_communication_0_0 · corev2_communication_0_1 · corev2_communication_0_2 | 미심사 |
| communication | 1 | 직접성 | TF | corev2_communication_1_0 · corev2_communication_1_1 · corev2_communication_1_2 | 미심사 |
| communication | 2 | 공감 우선 | TF | corev2_communication_2_0 · corev2_communication_2_1 · corev2_communication_2_2 | 미심사 |
| communication | 3 | 해결책 제시 | TF | corev2_communication_3_0 · corev2_communication_3_1 · corev2_communication_3_2 | 미심사 |
| communication | 4 | 질문 방식 | TF | corev2_communication_4_0 · corev2_communication_4_1 · corev2_communication_4_2 | 미심사 |
| communication | 5 | 맥락 파악 | TF | corev2_communication_5_0 · corev2_communication_5_1 · corev2_communication_5_2 | 미심사 |
| communication | 6 | 대화 속도 | TF | corev2_communication_6_0 · corev2_communication_6_1 · corev2_communication_6_2 | 미심사 |
| communication | 7 | 피드백 수용 | TF | corev2_communication_7_0 · corev2_communication_7_1 · corev2_communication_7_2 | 미심사 |
| trust | 0 | 약속 이행 | SN | corev2_trust_0_0 · corev2_trust_0_1 · corev2_trust_0_2 | 미심사 |
| trust | 1 | 투명성 | SN | corev2_trust_1_0 · corev2_trust_1_1 · corev2_trust_1_2 | 미심사 |
| trust | 2 | 일관성 | SN | corev2_trust_2_0 · corev2_trust_2_1 · corev2_trust_2_2 | 미심사 |
| trust | 3 | 경계 존중 | SN | corev2_trust_3_0 · corev2_trust_3_1 · corev2_trust_3_2 | 미심사 |
| trust | 4 | 위험 판단 | SN | corev2_trust_4_0 · corev2_trust_4_1 · corev2_trust_4_2 | 미심사 |
| trust | 5 | 확인 욕구 | SN | corev2_trust_5_0 · corev2_trust_5_1 · corev2_trust_5_2 | 미심사 |
| trust | 6 | 책임감 | SN | corev2_trust_6_0 · corev2_trust_6_1 · corev2_trust_6_2 | 미심사 |
| trust | 7 | 신뢰 회복 | SN | corev2_trust_7_0 · corev2_trust_7_1 · corev2_trust_7_2 | 미심사 |
| romance | 0 | 새로운 시도 | SN | corev2_romance_0_0 · corev2_romance_0_1 · corev2_romance_0_2 | 미심사 |
| romance | 1 | 변화 수용 | SN | corev2_romance_1_0 · corev2_romance_1_1 · corev2_romance_1_2 | 미심사 |
| romance | 2 | 탐험 성향 | SN | corev2_romance_2_0 · corev2_romance_2_1 · corev2_romance_2_2 | 미심사 |
| romance | 3 | 일상 만족 | SN | corev2_romance_3_0 · corev2_romance_3_1 · corev2_romance_3_2 | 미심사 |
| romance | 4 | 계획된 경험 | SN | corev2_romance_4_0 · corev2_romance_4_1 · corev2_romance_4_2 | 미심사 |
| romance | 5 | 즉흥성 | SN | corev2_romance_5_0 · corev2_romance_5_1 · corev2_romance_5_2 | 미심사 |
| romance | 6 | 호기심 | SN | corev2_romance_6_0 · corev2_romance_6_1 · corev2_romance_6_2 | 미심사 |
| romance | 7 | 경험 확장 | SN | corev2_romance_7_0 · corev2_romance_7_1 · corev2_romance_7_2 | 미심사 |
| decision | 0 | 결정 속도 | JP | corev2_decision_0_0 · corev2_decision_0_1 · corev2_decision_0_2 | 미심사 |
| decision | 1 | 정보 수집 | JP | corev2_decision_1_0 · corev2_decision_1_1 · corev2_decision_1_2 | 미심사 |
| decision | 2 | 의견 조율 | JP | corev2_decision_2_0 · corev2_decision_2_1 · corev2_decision_2_2 | 미심사 |
| decision | 3 | 주도성 | JP | corev2_decision_3_0 · corev2_decision_3_1 · corev2_decision_3_2 | 미심사 |
| decision | 4 | 위험 감수 | JP | corev2_decision_4_0 · corev2_decision_4_1 · corev2_decision_4_2 | 미심사 |
| decision | 5 | 계획 수정 | JP | corev2_decision_5_0 · corev2_decision_5_1 · corev2_decision_5_2 | 미심사 |
| decision | 6 | 우선순위 | JP | corev2_decision_6_0 · corev2_decision_6_1 · corev2_decision_6_2 | 미심사 |
| decision | 7 | 결과 책임 | JP | corev2_decision_7_0 · corev2_decision_7_1 · corev2_decision_7_2 | 미심사 |
| future | 0 | 목표 설정 | SN | corev2_future_0_0 · corev2_future_0_1 · corev2_future_0_2 | 미심사 |
| future | 1 | 장기 계획 | SN | corev2_future_1_0 · corev2_future_1_1 · corev2_future_1_2 | 미심사 |
| future | 2 | 재정 계획 | SN | corev2_future_2_0 · corev2_future_2_1 · corev2_future_2_2 | 미심사 |
| future | 3 | 시간 관리 | SN | corev2_future_3_0 · corev2_future_3_1 · corev2_future_3_2 | 미심사 |
| future | 4 | 커리어 방향 | SN | corev2_future_4_0 · corev2_future_4_1 · corev2_future_4_2 | 미심사 |
| future | 5 | 변화 수용 | SN | corev2_future_5_0 · corev2_future_5_1 · corev2_future_5_2 | 미심사 |
| future | 6 | 진행 점검 | SN | corev2_future_6_0 · corev2_future_6_1 · corev2_future_6_2 | 미심사 |
| future | 7 | 우선순위 조정 | SN | corev2_future_7_0 · corev2_future_7_1 · corev2_future_7_2 | 미심사 |
| social | 0 | 새로운 만남 | EI | corev2_social_0_0 · corev2_social_0_1 · corev2_social_0_2 | 미심사 |
| social | 1 | 모임 선호 | EI | corev2_social_1_0 · corev2_social_1_1 · corev2_social_1_2 | 미심사 |
| social | 2 | 소수 교류 | EI | corev2_social_2_0 · corev2_social_2_1 · corev2_social_2_2 | 미심사 |
| social | 3 | 집단 참여 | EI | corev2_social_3_0 · corev2_social_3_1 · corev2_social_3_2 | 미심사 |
| social | 4 | 관계 확장 | EI | corev2_social_4_0 · corev2_social_4_1 · corev2_social_4_2 | 미심사 |
| social | 5 | 혼자 회복 | EI | corev2_social_5_0 · corev2_social_5_1 · corev2_social_5_2 | 미심사 |
| social | 6 | 사회적 주도 | EI | corev2_social_6_0 · corev2_social_6_1 · corev2_social_6_2 | 미심사 |
| social | 7 | 상황 적응 | EI | corev2_social_7_0 · corev2_social_7_1 · corev2_social_7_2 | 미심사 |
| care | 0 | 정서적 지지 | TF | corev2_care_0_0 · corev2_care_0_1 · corev2_care_0_2 | 미심사 |
| care | 1 | 실질적 도움 | TF | corev2_care_1_0 · corev2_care_1_1 · corev2_care_1_2 | 미심사 |
| care | 2 | 협력 행동 | TF | corev2_care_2_0 · corev2_care_2_1 · corev2_care_2_2 | 미심사 |
| care | 3 | 도움 요청 | TF | corev2_care_3_0 · corev2_care_3_1 · corev2_care_3_2 | 미심사 |
| care | 4 | 공정한 분담 | TF | corev2_care_4_0 · corev2_care_4_1 · corev2_care_4_2 | 미심사 |
| care | 5 | 경계 유지 | TF | corev2_care_5_0 · corev2_care_5_1 · corev2_care_5_2 | 미심사 |
| care | 6 | 상호성 | TF | corev2_care_6_0 · corev2_care_6_1 · corev2_care_6_2 | 미심사 |
| care | 7 | 필요 파악 | TF | corev2_care_7_0 · corev2_care_7_1 · corev2_care_7_2 | 미심사 |
| stress | 0 | 감정 공유 | EI | corev2_stress_0_0 · corev2_stress_0_1 · corev2_stress_0_2 | 미심사 |
| stress | 1 | 거리 두기 | EI | corev2_stress_1_0 · corev2_stress_1_1 · corev2_stress_1_2 | 미심사 |
| stress | 2 | 휴식 선호 | EI | corev2_stress_2_0 · corev2_stress_2_1 · corev2_stress_2_2 | 미심사 |
| stress | 3 | 조언 수용 | EI | corev2_stress_3_0 · corev2_stress_3_1 · corev2_stress_3_2 | 미심사 |
| stress | 4 | 문제 분해 | EI | corev2_stress_4_0 · corev2_stress_4_1 · corev2_stress_4_2 | 미심사 |
| stress | 5 | 감정 조절 | EI | corev2_stress_5_0 · corev2_stress_5_1 · corev2_stress_5_2 | 미심사 |
| stress | 6 | 회복 속도 | EI | corev2_stress_6_0 · corev2_stress_6_1 · corev2_stress_6_2 | 미심사 |
| stress | 7 | 도움 활용 | EI | corev2_stress_7_0 · corev2_stress_7_1 · corev2_stress_7_2 | 미심사 |
| intimacy | 0 | 자기 공개 | EI | corev2_intimacy_0_0 · corev2_intimacy_0_1 · corev2_intimacy_0_2 | 미심사 |
| intimacy | 1 | 취약함 공유 | EI | corev2_intimacy_1_0 · corev2_intimacy_1_1 · corev2_intimacy_1_2 | 미심사 |
| intimacy | 2 | 신뢰 속도 | EI | corev2_intimacy_2_0 · corev2_intimacy_2_1 · corev2_intimacy_2_2 | 미심사 |
| intimacy | 3 | 개인 경계 | EI | corev2_intimacy_3_0 · corev2_intimacy_3_1 · corev2_intimacy_3_2 | 미심사 |
| intimacy | 4 | 도움 수용 | EI | corev2_intimacy_4_0 · corev2_intimacy_4_1 · corev2_intimacy_4_2 | 미심사 |
| intimacy | 5 | 의견 표현 | EI | corev2_intimacy_5_0 · corev2_intimacy_5_1 · corev2_intimacy_5_2 | 미심사 |
| intimacy | 6 | 관계 형성 | EI | corev2_intimacy_6_0 · corev2_intimacy_6_1 · corev2_intimacy_6_2 | 미심사 |
| intimacy | 7 | 거리 조절 | EI | corev2_intimacy_7_0 · corev2_intimacy_7_1 · corev2_intimacy_7_2 | 미심사 |
| values | 0 | 정직 | TF | corev2_values_0_0 · corev2_values_0_1 · corev2_values_0_2 | 미심사 |
| values | 1 | 성장 | TF | corev2_values_1_0 · corev2_values_1_1 · corev2_values_1_2 | 미심사 |
| values | 2 | 안정 | TF | corev2_values_2_0 · corev2_values_2_1 · corev2_values_2_2 | 미심사 |
| values | 3 | 자유 | TF | corev2_values_3_0 · corev2_values_3_1 · corev2_values_3_2 | 미심사 |
| values | 4 | 책임 | TF | corev2_values_4_0 · corev2_values_4_1 · corev2_values_4_2 | 미심사 |
| values | 5 | 성취 | TF | corev2_values_5_0 · corev2_values_5_1 · corev2_values_5_2 | 미심사 |
| values | 6 | 공정함 | TF | corev2_values_6_0 · corev2_values_6_1 · corev2_values_6_2 | 미심사 |
| values | 7 | 헌신 | TF | corev2_values_7_0 · corev2_values_7_1 · corev2_values_7_2 | 미심사 |
| repair | 0 | 실수 인정 | JP | corev2_repair_0_0 · corev2_repair_0_1 · corev2_repair_0_2 | 미심사 |
| repair | 1 | 피드백 반영 | JP | corev2_repair_1_0 · corev2_repair_1_1 · corev2_repair_1_2 | 미심사 |
| repair | 2 | 행동 변화 | JP | corev2_repair_2_0 · corev2_repair_2_1 · corev2_repair_2_2 | 미심사 |
| repair | 3 | 재시도 | JP | corev2_repair_3_0 · corev2_repair_3_1 · corev2_repair_3_2 | 미심사 |
| repair | 4 | 감정 정리 | JP | corev2_repair_4_0 · corev2_repair_4_1 · corev2_repair_4_2 | 미심사 |
| repair | 5 | 재발 예방 | JP | corev2_repair_5_0 · corev2_repair_5_1 · corev2_repair_5_2 | 미심사 |
| repair | 6 | 책임 수용 | JP | corev2_repair_6_0 · corev2_repair_6_1 · corev2_repair_6_2 | 미심사 |
| repair | 7 | 학습 지속 | JP | corev2_repair_7_0 · corev2_repair_7_1 · corev2_repair_7_2 | 미심사 |
| play | 0 | 유머 | SN | corev2_play_0_0 · corev2_play_0_1 · corev2_play_0_2 | 미심사 |
| play | 1 | 즉흥 활동 | SN | corev2_play_1_0 · corev2_play_1_1 · corev2_play_1_2 | 미심사 |
| play | 2 | 새로운 도전 | SN | corev2_play_2_0 · corev2_play_2_1 · corev2_play_2_2 | 미심사 |
| play | 3 | 여가 선호 | SN | corev2_play_3_0 · corev2_play_3_1 · corev2_play_3_2 | 미심사 |
| play | 4 | 놀이 참여 | SN | corev2_play_4_0 · corev2_play_4_1 · corev2_play_4_2 | 미심사 |
| play | 5 | 일상 활력 | SN | corev2_play_5_0 · corev2_play_5_1 · corev2_play_5_2 | 미심사 |
| play | 6 | 경쟁 선호 | SN | corev2_play_6_0 · corev2_play_6_1 · corev2_play_6_2 | 미심사 |
| play | 7 | 함께 즐기기 | SN | corev2_play_7_0 · corev2_play_7_1 · corev2_play_7_2 | 미심사 |

## 최종 승인 전 확인

1. 위 128개 facet이 실제 `LoveDnaEngine.dimensions` 정의와 일치하는지 자동 검사한다.
2. 각 행의 3개 question ID가 실제 `CoreDnaQuestionBank.allQuestions`에 존재하는지 검사한다.
3. NBTI 주 축은 해당 facet 질문과 다섯 선택지를 함께 읽고 재판정한다.
4. 심사 완료된 주 축 분포가 전체 128 facet에서 EI/SN/TF/JP 각각 32개인지 확인한다. 단, 숫자를 맞추기 위한 근거 없는 축 배정은 금지한다.
5. 기본 16개, 관계 48개 누적, 심층 128개 누적 단계의 선택 조합이 각 축 4/12/32개 목표를 동시에 만족하는지 제약 출제 시뮬레이션으로 검증한다.
6. 어떤 단계에서도 유효 문항 부족을 다른 축의 문항으로 대체해 통과 처리하지 않는다.
7. 문항별 심사·수정 근거와 변경 버전을 남기고, 미검증 상태를 숨기지 않는다.
