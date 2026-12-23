<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# 관계별 MBTI 성격 발견 콘텐츠 명세

## 1. 콘텐츠의 목적

이 기능의 목적은 대화 기술의 정답을 가르치거나 사용자의 성격을 판정하는 것이 아니다. 우정·연인·직장·가족이라는 서로 다른 관계 맥락에서 MBTI 유형의 성향이 어떤 선택과 행동으로 드러날 수 있는지 질문을 통해 스스로 발견하게 하는 것이다.

질문은 사용자가 자연스럽게 선택할 법한 행동을 제시하고, 선택별 피드백은 그 선택에서 드러날 수 있는 가치 우선순위·강점·과잉 발휘 가능성·오해받기 쉬운 면을 설명한다. 정답/오답이나 유형의 우열을 만들지 않는다.

MBTI는 자기이해를 위한 참고 프레임이다. 유형만으로 개인의 행동, 능력, 감정, 가치관을 단정하지 않으며 실제 개인차와 상황의 영향을 함께 설명한다.

## 2. 최종 수량과 구성

- 관계 메뉴: 우정 대화(friendship), 연인 대화(romance), 직장 대화(workplace), 가족 대화(family)
- MBTI: ISTJ, ISFJ, INFJ, INTJ, ISTP, ISFP, INFP, INTP, ESTP, ESFP, ENFP, ENTP, ESTJ, ESFJ, ENFJ, ENTJ
- 관계 메뉴마다 유형별 3문항
- 총 4개 관계 × 16개 유형 × 3문항 = **192문항**
- 모든 신규 질문은 우선 LEVEL 1에 배치한다.
- LEVEL 2와 LEVEL 3은 메뉴와 설명을 먼저 제공하되 질문 콘텐츠는 후속 제작 단계까지 비워 둔다.

| 관계 메뉴 | 유형 수 | 유형별 질문 | 합계 |
|---|---:|---:|---:|
| 우정 대화 | 16 | 3 | 48 |
| 연인 대화 | 16 | 3 | 48 |
| 직장 대화 | 16 | 3 | 48 |
| 가족 대화 | 16 | 3 | 48 |
| **전체** | **16 × 4** | **3** | **192** |

## 3. 레벨 메뉴와 설명

세 레벨은 모두 클릭 가능한 메뉴다. 사용자가 레벨 카드를 누르면 해당 레벨의 설명 화면으로 진입한다. 잠금 처리로 클릭 자체를 막지 않는다.

### LEVEL 1 — 성격 발견

설명: 이 관계에서 내가 무엇을 중요하게 여기고, 어떤 방식으로 반응하는지 발견한다. 대표적인 성향과 강점, 강점이 지나치게 발휘되는 순간, 약점 또는 오해받기 쉬운 행동을 살펴본다.

현재 질문 콘텐츠가 제공되는 유일한 레벨이다. 레벨 설명을 읽은 뒤 MBTI 유형을 선택하고 질문을 시작한다.

### LEVEL 2 — 관계 패턴 이해

설명: 내 성향이 상대의 성향과 만날 때 반복되는 관계 패턴, 오해, 갈등의 원인을 살펴본다. 같은 행동이 관계와 상황에 따라 어떻게 다르게 받아들여지는지 이해한다.

메뉴와 설명은 노출한다. 질문 콘텐츠는 추후 제작한다.

### LEVEL 3 — 심층 성격 이해

설명: 서로 충돌하는 욕구와 가치, 강점과 약점의 양면성, 관계마다 다르게 나타나는 내면의 패턴을 깊이 살펴본다. 단순한 유형 설명을 넘어 자기이해의 폭을 넓힌다.

메뉴와 설명은 노출한다. 질문 콘텐츠는 추후 제작한다.

## 4. LEVEL 1 유형별 3문항 설계

각 MBTI 유형과 관계 메뉴 조합에 다음 세 관점을 한 문항씩 배정한다. 문항은 각 유형과 관계 맥락에 맞게 별도로 작성하며 유형 이름만 바꾸어 재사용하지 않는다.

1. **대표 성향과 강점**: 해당 관계에서 무엇을 우선으로 보고 어떤 방식으로 판단하거나 행동하는 경향이 나타날 수 있는지 발견한다.
2. **강점의 과잉 발휘**: 책임감·배려·독립성·논리성·즉흥성·이상 추구 등 강점이 지나치게 작동할 때 어떤 부담이나 갈등이 생길 수 있는지 살펴본다.
3. **약점과 오해받기 쉬운 행동**: 침묵·직설·거리 두기·결정 지연·감정 표현 방식 등 약점으로 나타나거나 타인에게 다르게 해석될 수 있는 행동을 살펴본다.

세 문항 모두 복수의 타당한 선택지를 제공한다. 선택지는 유형의 특징을 노골적으로 정답처럼 드러내지 않고, 실제 상황에서 선택할 법한 서로 다른 반응으로 구성한다.

## 5. 관계별 상황 설계 원칙

- **우정 대화**: 친밀감과 거리, 신뢰, 소속감, 상호성, 친구 사이의 책임과 자율성.
- **연인 대화**: 애정 표현, 친밀감과 독립성, 기대와 불안, 갈등 속 가치 우선순위, 미래와 헌신.
- **직장 대화**: 업무 판단, 협업 방식, 책임과 권한, 피드백, 효율과 관계의 균형.
- **가족 대화**: 가족의 기대, 자율성과 의무, 세대 차이, 돌봄과 책임, 오래된 역할과 경계.

같은 유형이라도 네 관계 메뉴의 시나리오와 선택지는 복제하지 않는다. 관계의 역할과 이해관계가 실제로 달라야 한다.

## 6. 질문과 피드백 작성 원칙

1. 실제로 일어날 법한 구체적 상황을 제시한다.
2. 질문은 "가장 올바른 대답은 무엇인가"가 아니라 "나는 어떤 반응을 먼저 선택하는가"를 발견하도록 설계한다.
3. 선택지 3개는 모두 현실적으로 선택 가능한 반응이어야 하며 노골적인 오답을 만들지 않는다.
4. 선택지별 피드백은 해당 선택에서 드러날 수 있는 성향과 가치 우선순위, 강점, 과잉 발휘 위험 또는 오해 가능성을 구체적으로 설명한다.
5. 전문가 해설은 아래 4개 필드를 유지한다.
   - `strength`: 해당 상황에서 드러날 수 있는 성격적 강점
   - `blindSpot`: 강점의 과잉, 약점 또는 놓치기 쉬운 관점
   - `betterPhrase`: 자신의 성향을 더 정확하고 균형 있게 표현하는 예시 문장
   - `practiceTip`: 해당 관계에서 성향을 관찰하고 균형을 잡기 위한 실천·성찰 팁
6. 유형의 장점이나 약점을 고정된 사실로 표현하지 않는다. "그럴 수 있다", "이 상황에서는 이런 경향이 드러날 수 있다"처럼 가능성으로 설명한다.
7. 정신건강 진단, 성격 병리화, 관계 폭력·괴롭힘을 단순한 소통 문제로 축소하지 않는다.

## 7. 데이터 구조

파일 경로:
`app/src/main/assets/question-bank/{menuId}/{MBTI}.json`

최상위 필드:
- `schemaVersion`
- `menuId`: friendship / romance / workplace / family
- `mbtiType`: 16개 유형 중 하나
- `batch`: start=1, end=3, status=draft_for_review, difficulty=level_1
- `questions`: 정확히 3개

문항 필드:
- `id`: `{menuId}_{MBTI}_001` 형식의 고유 ID
- `level`: 1
- `focus`: signature_strength / overextended_strength / misunderstood_weakness
- `category`: 관계 메뉴에 맞는 구체적 주제 ID
- `scenario`: 상황 설명
- `question`: 사용자가 선택할 질문
- `options`: 정확히 3개
  - `id`: a / b / c
  - `text`: 사용자가 선택할 반응
  - `feedback`: 선택에 따른 성향 해석과 균형점
- `expertFeedback`: strength / blindSpot / betterPhrase / practiceTip

## 8. 앱 진입 및 화면 흐름

관계 메뉴(우정·연인·직장·가족) 선택 → LEVEL 선택 화면 → 선택한 레벨의 설명 화면 → LEVEL 1은 MBTI 유형 선택 → 질문 한 개씩 표시 → 선택 → 해당 선택의 성격 해설 및 전문가 피드백 → 다음 질문 → 결과 요약.

- 세 레벨은 모두 클릭할 수 있고 각각 독립적인 설명을 제공한다.
- LEVEL 2·3은 설명 화면까지만 진입하며 질문 시작 기능은 "추후 제공" 상태로 표시한다.
- LEVEL 1은 선택한 관계 메뉴와 MBTI 유형에 해당하는 JSON 세 문항을 불러온다.
- 기존 질문 한 개씩 표시하는 UX를 유지한다. 모든 문항을 한 화면에 나열하지 않는다.
- 질문 선택 결과는 성격의 참고 해석으로 제공하며 MBTI 진단이나 절대적 판정으로 표시하지 않는다.

## 9. 검수 기준

- 메뉴별 16개 유형 파일이 존재하는지 확인한다.
- 각 파일의 문항이 정확히 3개인지 확인한다.
- 세 focus 값이 각각 한 번씩 있는지 확인한다.
- ID 고유성, JSON 파싱, 선택지 3개, 선택지별 비어 있지 않은 피드백을 확인한다.
- 전문가 해설 4개 필드가 모두 비어 있지 않은지 확인한다.
- 유형 간 문항 복제, 관계 메뉴 간 상황 복제, 선택지 문구의 기계적 재사용을 검사한다.
- 특정 유형을 우월하거나 열등하게 묘사하는 표현, 성별·세대·직급 고정관념을 검사한다.
- 콘텐츠 검수와 앱 로딩·화면·진행·선택·피드백 UI 검증을 별도로 수행한다.
- 콘텐츠 전체 완성 및 앱 연결 검증 전에는 기능이 완성됐다고 표시하지 않는다.
