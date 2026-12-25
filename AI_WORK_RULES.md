<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every newly created file MUST carry the App page header using that file format's valid native comment/header syntax. For formats that do not safely support comments or embedded metadata (for example strict JSON), do not invalidate the file: record the App page association in the nearest governing manifest, metadata file, or WORK_LOG entry. Binary assets and generated binaries must be tracked through their owning manifest/map and WORK_LOG rather than modified to inject text. The header contains only the App page field; do not add large-module or submodule fields to the header.
App page: For every app UI change, identify the actual app page affected; for shared or non-UI work, use N/A with a brief reason.
-->
# AI_WORK_RULES.md — 공통 AI 작업 시작 규칙

이 문서는 LOVE MATCH AI 저장소에서 일하는 모든 AI 에이전트의 공통 진입점이다. 개별 에이전트 안내 파일은 이 문서를 먼저 읽도록 연결한다.

## MANDATORY_AI_CHANGE_LOG_POLICY — 최우선 의무

- 소스 한 글자, 코드, 테스트, 리소스, 설정, workflow, 문서 등 저장소의 모든 변경은 크기와 무관하게 `docs/WORK_LOG.md`에 반드시 기록한다.
- 기록 시각은 KST(UTC+9) 초 단위이며, 작업자, 정확한 파일 경로, 사용자 요청/변경 이유, 변경 요약, 기준 커밋 SHA, 결과 커밋 SHA(또는 정확한 diff), 검증 상태를 포함한다.
- GitHub 또는 로컬 저장소에 변경을 성공적으로 기록한 직후, 사용자에게 수정 사실을 보고하기 전에 작업 로그를 먼저 갱신한다.
- 로그 갱신이 실패하면 실패 사실과 미기록 상태를 명시하고, 작업 전체를 완료했다고 보고하지 않는다.
- 로그는 시간순 append-only다. 과거 항목을 덮어쓰거나 삭제하지 않으며, 후속 수정은 별도 항목으로 기록한다.
- 모든 신규 Markdown 문서는 파일 첫머리에 `MANDATORY_AI_CHANGE_LOG_POLICY` 공통 헤더를 포함한다. 기존 Markdown 문서에도 이 헤더를 적용한다.
- JSON, XML, YAML, 코드 등 주석 삽입이 문법을 깨뜨릴 수 있는 파일에는 임의로 주석을 넣지 않는다. 해당 형식의 신규 파일은 가장 가까운 지원되는 지침 문서/메타데이터에서 이 정책을 참조하고, 생성 절차를 기록한다.
- 이 정책은 이 문서의 다른 일반 기록 규칙보다 우선한다.

## 앱 페이지·모듈 3단계 추적 규칙

모든 앱 화면 관련 작업은 다음 계층으로 식별한다.
1. **앱 페이지**: 실제 앱에서 독립적으로 진입·표시되는 사용자 화면. 단순 탭, 다이얼로그, 카드, 내부 상태는 독립 내비게이션 대상인지 확인하기 전에는 페이지로 세지 않는다.
2. **대형 기능 모듈**: 페이지가 제공하는 주요 기능 영역.
3. **작은 세부 모듈**: 실제 수정·검사한 가장 작은 Composable, 함수, 클래스, 상태, 데이터 정의 또는 리소스 단위.

작업 전 `docs/APP_PAGE_MODULE_MAP.md`에서 기존 연결 관계를 확인하고, 새로 확인한 관계는 근거와 함께 갱신한다. 한 파일이 여러 페이지에 걸치면 영향받는 페이지를 모두 기록하고, 공통 기능이면 공통 모듈로 표시한다. 페이지 수와 이름은 라우팅·진입 경로를 확인하기 전 추정하지 않는다. UI와 무관한 변경은 앱 페이지를 `N/A`로 쓰고 도메인/대형 모듈/작은 단위를 기록한다.
## 신규 파일 헤더 적용

신규 파일은 파일 형식이 허용하는 유효한 기본 헤더/주석 문법으로 `App page` 항목만 포함한다. Kotlin/Java는 `//`, Python은 `#`, JavaScript/TypeScript는 `//`, XML/HTML은 해당 형식의 주석 문법, Markdown은 HTML 주석을 사용한다. 형식별 문법과 충돌하지 않도록 한다.

JSON 등 주석을 허용하지 않는 엄격한 형식은 파일 내용을 변형해 주석을 삽입하지 않는다. 이 경우 가장 가까운 manifest/metadata 또는 `docs/APP_PAGE_MODULE_MAP.md`와 `docs/WORK_LOG.md`에 해당 파일의 앱 페이지 연결을 기록한다. 이미지, APK 등 바이너리/생성 산출물도 바이너리 자체에 텍스트를 삽입하지 않고 소유 manifest/매핑 문서 및 작업 로그에서 추적한다.

헤더에는 앱 페이지명 또는 `N/A`와 간단한 사유만 둔다. 대형 기능 모듈과 작은 세부 모듈을 헤더에 추가하지 않는다.
## 작업 시작 전 필수 확인
1. 이 문서 전체를 읽는다.
2. `PROJECT_RULES.md`, `docs/PROJECT_RULES.md`, `docs/MENU_USAGE_STATUS.md`, `docs/WORK_LOG.md`를 모두 확인한다.
3. 현재 Git 브랜치와 HEAD 커밋, 최근 변경 파일, 미커밋 변경사항을 확인한다.
4. Android 관련 작업이면 APK 빌드 workflow, 최근 Actions 실행, artifact와 해당 빌드의 source SHA를 확인한다.
5. 규칙 문서끼리 기준 브랜치, 원본 APK, 제품 기능 또는 빌드 정책이 충돌하면 임의로 판단하지 말고 수정·빌드 전에 사용자에게 충돌 내용을 보고하고 확인을 요청한다.
6. 현재 저장소에서 확인한 사실과 이전 대화의 기억이 다르면 저장소의 문서·커밋을 근거로 차이를 설명한다.

## 공식 브랜치 확정 — 충돌 없음

사용자는 2026-12-23에 최근 작업이 진행된 `theme2-current`를 공식 작업 브랜치 및 Android APK 빌드 기준으로 확정했다.
- 공식 브랜치: `theme2-current`
- `theme2-isolation`은 공식 기준이 아니며, 사용자 요청 없이 소스 기준으로 사용하거나 병합하지 않는다.
- 루트 `PROJECT_RULES.md`, `docs/PROJECT_RULES.md`, Android APK workflow는 모두 이 결정과 일치해야 한다.
- 규칙 문서에 과거의 충돌 기록이 남아 있더라도 이 확정 결정을 우선하며, 충돌 문구를 발견하면 공식 기준에 맞게 정리한다.

## 변경·검증 원칙
- 사용자가 명시적으로 요청한 변경만 수행한다. 기능을 추측해 추가·삭제하지 않는다.
- 확정된 원본 APK를 임의의 다른 APK나 과거 소스로 대체하지 않는다. APK만으로 전체 원본 소스가 완벽히 복원되었다고 주장하지 않는다.
- 2026-12-25 사용자가 확정한 B안의 다크 네이비·청록·보라 네온 벡터 디자인을 현재 Theme 2의 기준으로 한다. 기존 밝은 라벤더·핑크 시안은 이전 기준이며, 미변경 하위 페이지를 단계적으로 일치시킨다. 동화책·RPG 세계관은 더 이상 기본 디자인으로 사용하지 않는다. 기존 기능을 보존하며 각 페이지의 목적에 맞는 독립적 구성과 통일된 시각 언어를 유지한다. 이미지 생성·편집은 사용자가 명확히 요청하거나 허락하기 전에는 하지 않는다.
- 작업 전후 변경 파일과 이유를 확인하고, 가능한 테스트를 수행한다.
- 2026-12-25 사용자 요청: 중간 작업은 소스 수정 및 코드/단위 테스트만 진행하고, 모든 작업 완료 후 요청에 따라 공식 APK를 수동 빌드한다. 자동 push APK 패키징·업로드는 사용하지 않는다.
- 코드 수정, 단위 테스트, CI 빌드, APK 구조 검사, 실제 기기 UI 테스트를 서로 구분한다. 하지 않은 검증을 완료했다고 말하지 않는다.
- 사용자가 "빌드만"이라고 하면 코드 파일을 변경하지 않는다.
- APK를 최신본으로 전달하기 전, 빌드가 정식 브랜치의 의도한 최신 커밋에서 성공했는지, artifact가 해당 run에 속하는지, APK 파일이 정상인지 확인한다. 커밋 SHA·Actions run ID·artifact 정보를 함께 보고한다.
- 빌드 실패 또는 산출물 검증 실패 시 이전 정상 APK를 최신 성공본으로 유지한다.

## 작업 기록과 종료 보고
- 실제 수행 순서와 KST 시각을 `docs/WORK_LOG.md`에 누적한다.
- 모든 로그 항목에 앱 페이지, 대형 기능 모듈, 작은 세부 모듈, 변경 파일 전체 경로를 기록한다. 해당하지 않는 경우 `N/A`와 사유를 쓴다. 기존 기록을 덮어쓰거나 성공으로 꾸미지 않는다.
- 종료 보고에는 사용한 브랜치, 시작/종료 커밋 SHA, 변경 파일, 테스트·빌드 결과, APK provenance, 미해결 및 미검증 항목을 포함한다.
- 실제로 실행하지 않은 자동화나 테스트를 완료했다고 말하지 않는다.

## 다른 AI 에이전트에 대한 지침
- 이 파일이 공통 기준이다. 에이전트별 파일은 본문 규칙을 복제하지 말고 이 파일과 세부 프로젝트 규칙을 읽도록 안내한다.
- 이 파일 또는 필수 규칙 문서를 읽을 수 없으면 코드 수정·빌드 전에 중단하고 사용자에게 알린다.

## 검사 리포트 공통 서술 원칙

일반·전문 리포트와 모든 검사별 결과 서술에 다음 원칙을 공통 적용한다.

- "경향이 있습니다", "반드시 그런 것은 아닙니다" 같은 완곡 표현과 면책 문장을 습관적으로 반복하지 않는다. 응답에서 실제로 관찰된 행동·경험·선호를 자연스럽고 분명하게 설명한다.
- 동일 척도에서 충분한 응답 근거와 차이가 확인되면 "이런 모습이 나타납니다", "이 방식을 더 편안하게 선택합니다"처럼 근거 수준에 맞춰 직접 서술한다.
- 응답이 서로 엇갈리거나 점수화 가능한 근거가 적은 경우에만 상황 차이·가능성·개인차를 설명한다. 약한 근거를 확정적 특성으로 확대하지 않는다.
- 제목에는 "참고용", "검사 결과", "테스트용" 등 내용과 무관한 꼬리표를 붙이지 않는다. 내부 샘플 미리보기 표시는 실제 일반 사용자 리포트 제목과 분리한다.
- 일반·전문 리포트의 핵심 특징 강조 영역은 기존 영역 문단을 반복하지 않는다. 본문에서 다룬 점수·영역 설명을 다시 말하는 대신, 응답 근거가 뒷받침하는 새로운 맥락·상호작용·생활 조건·활용 방법을 추가한다.
- 마지막 안내는 결과 화면의 공통 안내 위치에서 한 번만 전달하고, 검사마다 필요한 한계만 짧고 자연스럽게 맞춤 서술한다. 진단이 아닌 자기보고 검사라는 사실을 불필요하게 여러 문단·제목에서 반복하지 않는다.
- 검사 특성상 안전 또는 전문 평가 안내가 필요한 경우에는 해당 검사에 필요한 행동 안내를 남긴다. 표현을 간결하게 만들기 위해 안전 안내나 진단 한계를 삭제하지 않는다.

### 서술 패턴 다양성 원칙

- 모든 검사 리포트를 하나의 문단 템플릿으로 생성하지 않는다. 영역마다 첫 문장, 설명 순서, 문장 길이와 해석 관점을 적절히 바꾼다.
- 서술 방식은 무작위로 섞지 않고 검사 주제, 영역의 의미, 측정 지표, 실제 응답 수준, 응답의 일관성·분산, 점수화 가능한 근거량을 기준으로 선택한다.
- 핵심 특징을 정의하는 방식 외에도 생활 장면에서 출발하는 방식, 응답의 차이를 비교하는 방식, 강점이 발휘되는 조건을 찾는 방식, 내적 과정과 행동의 연결을 설명하는 방식 등을 활용한다.
- 같은 리포트 안에서도 모든 영역을 장점·단점·행동 조언의 동일한 순서로 쓰지 않는다. 영역별로 가장 정보량이 높은 관점을 선택한다.
- 일반 리포트는 자연스럽고 흥미롭게 핵심을 전달하고, 전문 리포트는 근거의 일관성·응답 간 차이·영역 간 연결·맥락 해석을 추가한다. 일반 문단을 길게 반복하는 방식으로 전문성을 만들지 않는다.
- 문장 다양화를 위해 응답에 없는 원인·동기·행동을 만들어내지 않는다. 근거가 부족하거나 응답이 엇갈리는 경우에는 그 사실을 설명하되, 모든 영역에 동일한 주의 문장을 붙이지 않는다.
- 강조 특징, 영역별 본문, 종합 해석, 마지막 안내는 서로 다른 정보를 제공해야 한다. 동일한 해석을 표현만 바꾸어 반복하지 않는다.

## 메뉴 사용 상태·작업 범위 — 필수 게이트 (2026-12-25)

- `docs/MENU_USAGE_STATUS.md`가 현재 메뉴 작업 범위의 단일 기준이다. 작업 계획 전에 해당 화면과 라우트의 ACTIVE/RETIRED/HOLD 상태를 확인한다.
- ACTIVE만 일반 디자인·기능·UI 점검 대상이다. RETIRED/HOLD를 무단 수정·재노출·재활성화하지 않으며 미분류는 HOLD로 간주한다. 단, 공통 기능의 컴파일·보안·데이터 무결성을 유지하기 위한 최소한의 교차 영향은 이유와 범위를 기록한다.
- 기존 코드·데이터는 삭제하지 않고, 상태 변경은 사용자가 명시적으로 결정한 뒤 상태표와 로그를 갱신한다. 과거 페이지 지도나 로그는 현재 사용 승인 근거가 아니다.
- 21개 검사 노출 및 대표 4개 선택은 관리자 런타임 설정으로 관리한다. 추가 18개 실제 검사는 일반 사용자에게 공개하며, 가상 샘플 응답 미리보기와 숨김 검사 테스트만 관리자·디버그 전용으로 제한한다.


## 전체 응답 조합 기반 개인화 해석 원칙

- 동일한 질문·선택 답변을 고정 문구에 연결하지 않는다. 해당 답변이 속한 영역의 나머지 응답, 다른 영역의 응답, 질문 맥락 태그, 측정 지표, 응답 일관성·분산을 함께 분석해 해석을 구성한다.
- 같은 영역 안에서도 평균만 사용하지 않는다. 평균이 비슷하더라도 문항별 응답 범위와 방향이 다르면 안정적으로 반복된 모습과 상황별 차이를 구분해 서술한다.
- 다른 영역과 비교할 때는 동일 검사 안에서 비교 가능한 지표만 사용한다. NBTI는 각 축의 선호 방향과 선호 강도를 비교하고, ADHD·사이코패스 등 행동 경험 검사는 동일 척도의 응답 신호를 비교한다. 서로 다른 측정 의미나 단위를 직접 비교하지 않는다.
- 영역 간 차이는 원인·인과관계·진단으로 해석하지 않는다. 응답이 충분하고 차이가 분명할 때만 상대적으로 두드러진 영역과 낮은 영역을 설명하고, 근거가 부족하거나 차이가 작으면 억지로 대비를 만들지 않는다.
- 일반 리포트는 전체 응답 조합에서 드러난 핵심 대비를 이해하기 쉽게 보여준다. 전문 리포트는 문항 간 일관성, 응답 분산, 영역 간 비교와 근거량을 더 깊게 설명하되 일반 리포트의 문장을 반복하지 않는다.
- 개인화 문장은 실제 응답 조합이 달라질 때 해석도 달라져야 한다. 문장 순서나 동의어만 바꾸는 방식은 개인화로 보지 않는다.
