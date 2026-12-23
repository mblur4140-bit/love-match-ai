<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# LOVE MATCH AI — 관계망 중심 확장형 디자인 설계

작성일: 2026-12-20
상태: 디자인·구조 기준안 (화면 구현 전 기준 문서)

## 1. 제품 원칙

LOVE MATCH AI의 중심은 연인 탐색이 아니라 자기 이해와 건강한 관계 형성이다.
연인찾기는 추후 안전 요건을 모두 충족했을 때 관계망 안에서 선택적으로 제공하는 관계 유형이며, 앱의 브랜드·메인 내비게이션·시각적 위계를 바꾸지 않는다.

핵심 원칙:
- 관계망은 항상 핵심 메뉴로 유지한다.
- 연인찾기 ON/OFF에 따라 하단 메뉴 개수, 순서, 크기 또는 홈의 기본 구조가 바뀌지 않는다.
- 기능이 OFF이면 연인찾기 진입점과 관련 추천·알림·프로필 설정을 노출하지 않는다.
- 기능이 ON이어도 연인찾기가 홈의 가장 큰 배너나 최상위 CTA를 차지하지 않는다.
- 모든 관계 기능은 동일한 디자인 시스템과 존중·안전 중심의 문구를 사용한다.

## 2. 고정 내비게이션

하단 내비게이션은 항상 다음 5개를 같은 순서로 유지한다.

1. 홈 — 오늘의 발견, 최근 활동, 개인화된 다음 행동
2. 관계망 — 나를 중심으로 친구·가족·직장 등 관계를 이해하고 관리
3. 검사 — CORE DNA와 관계 유형별 성향 검사
4. 리포트 — 저장된 결과, 변화 기록, 공유 가능한 자기소개
5. 마이 — 프로필, 개인정보, 설정 및 동의 관리

연인찾기는 별도의 하단 탭을 추가하지 않는다. 관계망 화면의 관계 유형 탐색 영역에 조건부로 추가한다. 따라서 나중에 활성화해도 기존 사용자의 내비게이션 학습과 화면 균형이 깨지지 않는다.

## 3. 관계망 화면 구조

### 기본 상태 — 연인찾기 OFF
- 상단: "나를 이해하면, 관계가 달라져요."와 짧은 설명
- 대표 영역: 나의 캐릭터/프로필을 중심에 둔 관계망 시각화
- 관계 유형: 친구, 가족, 직장, 나의 성장
- 주요 행동: 관계 성향 알아보기, 초대하기, 내 관계 리포트 보기
- 연인찾기 관련 문구·빈 카드·잠금 메뉴·비활성 버튼을 표시하지 않는다.

### 확장 상태 — 연인찾기 ON
기존 화면을 재배치하지 않고 관계 유형 목록에 "연인 관계"를 추가한다.
- 친구·가족·직장과 동일한 카드 크기, 아이콘 스타일, 설명 길이를 사용한다.
- 연인 관계는 기본 선택 상태가 아니며, 별도의 명시적 사용자 행동으로 진입한다.
- 홈에서는 관계망 요약과 기존 자기이해 콘텐츠를 계속 우선한다.
- 연인찾기 관련 프로필 공개, 추천 수신 등은 별도 동의와 설정으로 제어한다.
- 상호 동의가 확인되기 전에는 상대방의 비공개 정보나 관계 분석을 보여주지 않는다.

## 4. ON/OFF 전환 규칙

- 서버의 전역·국가별 기능 플래그와 안전 게이트가 모두 통과한 경우에만 서버가 기능을 제공한다.
- 앱은 서버 설정을 확인하기 전까지 OFF 상태로 렌더링한다(fail closed).
- OFF → ON: 관계망 화면에 연인 관계 카드만 자연스럽게 추가한다. 기존 카드의 위치·스타일·기능은 유지한다.
- ON → OFF: 연인찾기 진입점과 추천을 즉시 숨기고, 기본 관계망 화면으로 돌아간다.
- 기능을 끄더라도 기존의 친구·가족·직장 관계 데이터나 CORE DNA 결과를 삭제·변경하지 않는다.
- 이미 진행 중인 요청과 채팅의 처리 방식은 서버 정책에 따르며, UI에서 단순히 숨기는 것만으로 접근을 차단했다고 간주하지 않는다.
- 안전 게이트 미충족, 성인 확인 불충분, 국가 미허용, 네트워크 오류는 모두 OFF로 처리한다.

## 5. 시각 디자인 가이드

- 브랜드: 파스텔 라벤더·로즈·크림, 별·편지·인연을 연상시키는 절제된 그래픽, 대표 캐릭터.
- 분위기: 따뜻하고 신뢰감 있으며 전문적. 과도한 하트, 강한 빨강, 스와이프 중심의 데이팅 앱 관습은 피한다.
- 관계망 시각화: 사용자의 캐릭터를 중심에 두고 관계 유형을 부드러운 노드와 연결선으로 표현한다. 실제 연결이 없는 관계나 인원수를 임의로 만들어 표시하지 않는다.
- 카드: 동일한 모서리, 간격, 타이포그래피, 아이콘 선 굵기와 상호작용 상태를 공유한다.
- 연인 관계 카드만 별도의 강한 강조색·큰 크기·움직임으로 부각하지 않는다.
- 광고는 콘텐츠와 명확히 구분하고 관계망 그래프·검사 응답·개인 리포트 위에 겹치지 않는다.

## 6. 문구 원칙

권장:
- "나를 이해하면, 관계가 달라져요."
- "서로의 차이를 이해해 보세요."
- "관계 속 나의 모습을 발견해 보세요."

피할 표현:
- 외로움·불안감을 자극하는 문구
- 매칭 수나 인기 순위를 과장하는 문구
- 성향 검사 결과를 운명·진단·확정적 궁합으로 표현하는 문구

## 7. 접근성·다국어

- 모든 탭과 카드에 텍스트 라벨을 제공하고 아이콘만으로 기능을 전달하지 않는다.
- 글자 크기 확대, 충분한 터치 영역, 명도 대비를 점검한다.
- 한국어 문구 길이를 기준으로 화면을 고정하지 않고 영어 등 번역문 길이에 따라 줄바꿈·높이가 자연스럽게 늘어나도록 한다.
- 국가별 기능 제공 여부는 언어 설정과 분리한다. 휴대폰 언어가 영어라고 해서 연인찾기가 자동 활성화되면 안 된다.

## 8. 출시 및 검증 체크리스트

- [ ] 한국 출시 기본 상태에서 연인찾기 OFF, 관계망 메뉴가 항상 표시되는지 확인
- [ ] OFF 상태에서 연인찾기 카드·탭·프로필 옵션·딥링크가 노출되지 않는지 확인
- [ ] 서버 플래그 로딩 전과 오류 시 OFF로 유지되는지 확인
- [ ] 안전 게이트 통과 전 ON 요청이 서버에서 거부되는지 확인
- [ ] ON 시 관계망 화면에 관계 유형 카드만 추가되고 하단 내비게이션은 동일한지 확인
- [ ] OFF로 되돌렸을 때 관계망·검사·리포트 데이터가 손상되지 않는지 확인
- [ ] TalkBack, 글자 확대, 작은 화면, 긴 영어 번역에서 레이아웃 확인
- [ ] 광고가 주요 관계망·검사·리포트 경험을 방해하지 않는지 확인
- [ ] 실제 기기에서 애니메이션, 스크롤, 화면 전환과 로딩 상태 확인

## 9. 구현 시 주의

이 문서는 디자인과 제품 동작의 기준안이다. 실제 UI 코드 변경은 현재 MainActivity의 내비게이션 및 관계망 화면 구조를 별도로 추적하고, 작은 단위로 수정한 뒤 단위 테스트와 실기기 검증을 거쳐야 한다. 이 문서의 작성만으로 UI 구현이나 출시 안전 검증이 완료된 것은 아니다.
