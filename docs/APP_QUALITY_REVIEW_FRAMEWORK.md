<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# LOVE MATCH AI — 5인 심사위원 품질 기준

작성일: 2026-12-20
적용 범위: 대한민국 첫 출시 빌드
목표: 보기 좋은 데모가 아니라 실제 사용·보안·정책 검증을 통과하는 제품

## 심사 원칙

각 심사위원은 독립적으로 100점 만점으로 평가한다. 점수는 화면 수나 기능 수가 아니라 실제 사용자 가치와 검증 가능한 증거에 부여한다. 출시 차단 항목은 평균 점수로 상쇄할 수 없다.

| 심사위원 | 배점 | 핵심 평가 |
|---|---:|---|
| 디자인 디렉터 | 25 | 브랜드 일관성, 시각적 위계, 캐릭터 완성도, 타이포그래피, 간격, 모션, 작은 화면 |
| UX·접근성 전문가 | 20 | 첫 실행, 가입/게스트, 탐색, 검사 진행, 결과 이해, 오류 복구, 글자 확대·스크린리더 |
| 심리·콘텐츠 전문가 | 20 | 문항의 명료성, 해석의 균형, 불확실성 표현, 실천 가능한 제안, 낙인·진단 표현 방지 |
| 기술·보안 전문가 | 20 | 인증, 권한, 데이터 저장·복구, RLS/RPC, 광고 실패 처리, 안정성, 개인정보 최소화 |
| 사업·성장 전략가 | 15 | 차별성, 재방문 동기, 자발적 공유, 광고 경험, 운영 가능성, 확장성 |

## 1. 디자인 디렉터 — 25점

- 5점: 첫 화면에서 브랜드 목적과 다음 행동이 즉시 이해된다.
- 5점: 홈·관계망·검사·리포트·마이의 시각 언어가 일관된다.
- 5점: 캐릭터·별·편지 모티프가 장식에 그치지 않고 브랜드 정체성을 만든다.
- 5점: 제목·본문·보조문구·버튼의 위계와 대비가 명확하다.
- 5점: 로딩·빈 상태·오류·완료 상태까지 완성도가 유지되고, 광고가 콘텐츠를 침범하지 않는다.

실격에 가까운 감점: 화면마다 다른 색·모서리·간격, 과도한 카드 중첩, 작은 글자, 의미 없는 장식, 핵심 CTA 경쟁.

## 2. UX·접근성 전문가 — 20점

- 4점: 첫 실행 후 가입 또는 게스트 시작까지 막힘이 없다.
- 4점: 초보 사용자도 메뉴 이름과 이동 결과를 예측할 수 있다.
- 4점: 검사는 진행률·저장 상태·중단 후 복귀가 분명하다.
- 4점: 결과에서 의미·한계·다음 행동이 쉽게 이해된다.
- 4점: 글자 확대, TalkBack, 터치 영역, 키보드, 네트워크 오류를 실제 기기에서 검증한다.

필수 테스트 여정: 신규 설치 → 게스트/이메일 가입 → CORE DNA LEVEL 1 → 결과 확인 → 관계망 탐색 → 리포트 공유 → 앱 재실행 후 저장 확인.

## 3. 심리·콘텐츠 전문가 — 20점

- 4점: 질문은 한 번에 한 가지를 묻고 모호한 표현을 피한다.
- 4점: 결과는 가능성·경향으로 표현하며 성격이나 관계를 단정하지 않는다.
- 4점: 근거·응답 범위·해석 한계를 사용자에게 설명한다.
- 4점: 강점과 살펴볼 점을 균형 있게 제시하고 낙인·불안 유발 표현을 피한다.
- 4점: 결과마다 작고 실행 가능한 대화·성찰 행동을 제공한다.

필수 문구 원칙: 성향 결과는 의학적·임상적 진단, 과학적으로 확정된 성격 판정, 관계의 운명 또는 성공 확률로 표현하지 않는다.

## 4. 기술·보안 전문가 — 20점

- 4점: 인증·세션·게스트 권한이 명확하고 권한 상승이 차단된다.
- 4점: 사용자 데이터는 본인 소유권과 동의 범위에 따라 접근된다.
- 4점: 저장·동기화·탈퇴·삭제·복구 흐름이 일관되고 실패를 숨기지 않는다.
- 4점: 광고 SDK/SSV 오류가 검사·답변 저장·기본 결과 열람을 막지 않는다.
- 4점: 크래시·네트워크·작은 화면·백그라운드 복귀를 자동 및 실기기 테스트한다.

출시 차단: 타인 데이터 노출, 권한 우회, 잘못된 결제/포인트 지급, 결과 유실, 계정 삭제 실패, 광고 실패로 핵심 기능이 막히는 문제.

## 5. 사업·성장 전략가 — 15점

- 3점: 자기이해와 관계 성장이라는 차별성이 첫 사용에서 드러난다.
- 3점: 공유는 사용자가 선택하며 민감한 답변·상대방 정보가 기본 공개되지 않는다.
- 3점: 광고는 보상형 선택 경험으로 제공되고 핵심 기능을 강제로 막지 않는다.
- 3점: 재방문 이유가 성장 기록·새로운 관점·관계 개선 행동으로 연결된다.
- 3점: 고객 문의·정책·광고 운영·데이터 처리의 실제 운영 체계가 준비된다.

## 공통 출시 게이트

다음은 점수와 무관하게 모두 통과해야 한다.

- [ ] 대한민국 출시 기본값에서 연인찾기 기능과 관련 진입점이 비활성화되어 있다.
- [ ] 유료 서비스·구독·서버 백업은 실제 결제 검증 전 노출·이용되지 않는다.
- [ ] 광고 실패가 검사 진행, 답변 저장, 무료 LEVEL 1 결과 확인을 막지 않는다.
- [ ] 게스트 권한으로 관계망의 회원 전용 기능이나 타인 정보를 이용할 수 없다.
- [ ] 개인정보 처리방침·탈퇴 URL·Play Console Data Safety 답변이 실제 구현과 일치한다.
- [ ] 심각한 보안 취약점, 데이터 손실, 크래시가 남아 있지 않다.
- [ ] 서명된 AAB와 실제 광고 ID를 사용한 내부 테스트가 완료된다.
- [ ] 작은 화면, 글자 확대, TalkBack, 네트워크 불안정 환경의 실기기 테스트가 완료된다.

## 점수 해석

- 95–100: 글로벌 수상작 수준을 목표로 한 내부 우수 기준. 외부 수상이나 심사 결과를 보장하지 않는다.
- 90–94: 출시 권고 가능. 단, 공통 출시 게이트 전부 통과가 전제다.
- 85–89: 핵심 개선 후 재심사.
- 75–84: 주요 사용자 여정과 품질 결함 수정.
- 75 미만: 출시 보류.

## 심사 기록 템플릿

각 발견 사항은 다음 형식으로 남긴다.

- 심사 분야 / 화면 또는 기능:
- 실제 재현 절차:
- 사용자에게 미치는 영향:
- 심각도: 차단 / 높음 / 보통 / 낮음
- 수정 방향:
- 수정 커밋 또는 테스트 증거:
- 재검증 결과:

## 제품의 최종 질문

앱을 닫은 뒤에도 사용자가 자신과 주변 사람을 조금 더 이해하고, 실제 관계에서 작은 행동 하나를 바꿀 수 있는가?
