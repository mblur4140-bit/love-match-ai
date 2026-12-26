<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
App page: N/A — 현재 작업 묶음의 재개 상태 기록
-->

# CURRENT_WORK_STATE — 현재 작업 묶음 및 재개 지점

> 이 문서는 마스터 계획이 아니라, 지금 진행 중인 작업 묶음의 구체적인 맥락과 바로 이어서 할 일을 보존한다. 매 작업 재개 시 이 문서를 먼저 읽고, 실제 HEAD·WORK_LOG·관련 파일과 대조한다.

## 1. 현재 작업 묶음

- 작업 묶음 ID: `2026-12-27-profile-lifecycle-01`
- 공식 저장소/브랜치: `mblur4140-bit/love-match-ai` / `theme2-current`
- 마지막 확인 기준 HEAD(이번 상태 문서 갱신 직전): `8d6843d438340bc940188ffc075a962d2fddc4e5`
- 마지막 확인 시각: 2026-12-27 06:44 KST (이 상태 문서의 운영 규칙 연결 작업 종료 시점)
- 작업 상태: **진행 중 — 조사 범위와 재개 지점 확정, 핵심 가입 생성 흐름 감사는 미착수**
- 작업 목적: 회원가입부터 본인 프로필 생성·조회·수정·복원까지 실제 흐름을 확인하고, 프로필 데이터와 친구/관계 연결 기능의 경계를 검증한다. 코드에 API가 존재하는 사실과 실제 화면 노출·운영 DB 상태를 혼동하지 않는다.

## 2. 이번 묶음의 범위

포함:
1. AuthGate의 이메일/소셜/게스트 가입 및 기존 게스트 계정의 영구 계정 전환 흐름.
2. Supabase Auth 사용자 생성 직후 `public.profiles` row가 생성되는 앱 코드·DB trigger·migration·seed/schema 경로.
3. 최초 로그인 시 `CloudProfileApi.load()`의 본인 프로필 조회와 row 누락 처리.
4. 프로필 생성/수정 저장, 앱 재시작·다른 기기에서의 복원, 계정 삭제 후처리.
5. profiles 테이블 RLS/정책, trigger 함수의 권한 및 신규 계정 생성 시 데이터 무결성.
6. 프로필 정보와 친구/관계 연결 레코드·RPC의 분리, 연결 없는 신규 회원의 기본 프로필 상태.
7. 재현 가능한 결함이 확인될 때만 최소 수정과 회귀 테스트.

제외/주의:
- 운영 Supabase DB에 직접 접근하지 않은 상태에서 실제 회원의 프로필 row 존재 여부나 migration 적용 여부를 단정하지 않는다.
- 메뉴 상태 기준에 따라 RETIRED 인연 탐색(15), HOLD 내 프로필 독립 페이지(3) 및 HOLD 친구 관련 페이지/라우트는 사용자 승인 없이 UI 재노출·확장·수정하지 않는다. 공통 인증/데이터 무결성/보안에 필요한 최소한의 교차 영향만 검토하고 이유를 기록한다.
- 중간 APK 빌드는 하지 않는다.

## 3. 현재까지 확인된 사실

- `CloudProfileApi.load(connection)`은 인증된 사용자 ID를 얻은 뒤 `profiles`에서 해당 ID의 row를 조회한다. row가 없으면 “회원 프로필이 아직 생성되지 않았습니다” 오류를 던지는 것으로 이전 코드 확인에서 파악됐다.
- 프로필 필드에는 닉네임, 소개, 관심사, 공개 범위, 검색 동의, 매칭 기준, 메시지 허용, 연인 탐색 설정, avatar URL, 국가/언어 및 꾸미기 정보 등이 포함된다.
- `MemberDiscoveryApi.load()`의 타 회원 검색과 `DiscoveryFriendApi.connectionStates()`의 관계 연결 상태 조회는 별도 API/RPC 경로다.
- `relationship_connections` 기반 연결 레코드와 `profiles` row는 별개 개념이다. 따라서 관계 연결이 없어도 본인 프로필은 별도로 생성될 수 있는 구조다.
- `ProfileVisibilityPolicy`에는 차단 우선 처리 및 `ALL_MEMBERS`, `MATCHED_MEMBERS`, `HIGH_COMPATIBILITY_ONLY`, `PRIVATE` 공개 범위 분기가 있다. 로맨틱 탐색 동의는 별도 조건이다.
- `20261222057000_default_discovery_consent_for_new_profiles.sql`은 신규 profile row의 검색 동의 기본값을 다루지만, migration이 운영 DB에 실제 적용됐는지는 확인하지 않았다.
- 코드/API 존재는 실제 사용자 화면의 진입 가능성 또는 운영 서버 반영을 증명하지 않는다.

## 4. 완료·진행·미착수

| 항목 | 상태 | 근거/남은 일 |
|---|---|---|
| 현재 공식 브랜치 HEAD 확인 | 완료 | `17ed50c287e740409de5810c4568fd08195b330e` |
| 기준 HEAD의 push CI 확인 | 완료 | run `52012275284`, status `completed`, conclusion `success` |
| 프로필 row와 관계 연결의 개념/API 분리 | 1차 확인 완료 | 이전 코드 조사; 이번 묶음에서 실제 생성 경로까지 추적 필요 |
| AuthGate 회원가입/게스트 전환 추적 | 미착수 | 호출 함수와 요청 payload, 사용자 ID 처리 추적 |
| profiles 테이블 최초 생성·trigger·RLS 전체 조사 | 미착수 | migration뿐 아니라 schema/seed/함수/정책 파일 전체 검색 |
| 신규 가입 직후 profile row 생성 보장 여부 | 미착수 | 코드·DB 정의 근거로 결론 |
| 프로필 저장·복원·부분 실패 흐름 통합 감사 | 진행 예정 | CloudProfileSync 및 AuthScreen/MainActivity 경로 대조 |
| 회귀 테스트/최소 수정 | 미착수 | 재현 가능한 결함 확인 시에만 수행 |
| 운영 DB 및 실기기 검증 | 미검증 | 접근/실행 권한과 실제 테스트 필요 |

## 5. 다음 재개 시 바로 실행할 순서

1. 이 문서, `AI_WORK_RULES.md`, `PROJECT_RULES.md`, `docs/PROJECT_RULES.md`, `docs/MENU_USAGE_STATUS.md`, `docs/MASTER_WORK_PLAN.md`, `docs/WORK_LOG.md` 최신 항목을 다시 읽는다.
2. `theme2-current`의 현재 HEAD가 위 SHA와 같은지 확인한다. 다르면 현재 HEAD의 변경 및 로그를 기준으로 상태를 갱신한다.
3. 최신 HEAD의 Actions run을 해당 HEAD SHA로 조회한다. 과거 CI 성공을 새 HEAD 성공으로 간주하지 않는다.
4. 저장소 트리 전체에서 다음 키워드를 검색한다: `create table profiles`, `auth.users`, `handle_new_user`, `on_auth_user_created`, `trigger`, `profiles insert`, `grant`, `row level security`, `create policy`.
5. `AuthScreen.kt`의 가입/게스트/계정 전환 요청에서 Supabase Auth 생성 호출, metadata, 후속 profile insert 여부를 추적한다.
6. `CloudProfileSync.kt`의 load/save 및 `MainActivity.kt`의 호출·상태 복원과 대조한다.
7. migration/schema/RLS와 앱 동작이 일치하는지 확인하고, 신규 계정 profile row 생성이 보장되는지 근거 기반으로 결론 낸다.
8. 독립적인 감사 항목을 가능한 큰 묶음으로 진행한다(기본 5~8개, 의존성·위험에 따라 조정). CI 대기만을 이유로 독립 작업을 멈추지 않는다.
9. 실제 결함에만 최소 수정과 테스트를 적용한다. 각 저장 직후 WORK_LOG에 append-only 기록하고, 묶음 종료 시 이 문서의 완료/진행/보류/미착수 및 다음 재개 지점을 갱신한다.

## 6. 재개 보고 기준

다음 세션에서 이 문서를 읽은 뒤 사용자에게 다시 작업을 설명해 달라고 묻지 않는다. 저장소의 현재 사실을 확인한 후 바로 5절의 다음 작업부터 진행한다. 불일치·위험·권한 부족·사용자 결정이 필요한 변경만 즉시 보고한다. 확인하지 않은 DB 적용, 테스트, CI, 실기기 동작은 완료라고 표시하지 않는다.


## 7. 이번 세션의 상태 문서 도입 이력

- `docs/CURRENT_WORK_STATE.md` 신규 생성: `e231cc788371932cfa8e3d22878f57bd829d292f`
- 세션 재개 규칙 연결: `AI_WORK_RULES.md` → `b70960fde2362f639a916adda8331159bf153892`
- 루트 프로젝트 규칙 연결: `PROJECT_RULES.md` → `07669c6a674c97de7c85843282af85cdb6864f97`
- Theme 2 프로젝트 규칙 연결: `docs/PROJECT_RULES.md` → `9640e683a507c3c586f2111c5b68a33725454ca7`
- 마스터 계획 연결: `docs/MASTER_WORK_PLAN.md` → `e4b29ca7d7792446a610196b3f1e0aa92a8177f5`
- 각 쓰기 직후 `docs/WORK_LOG.md`에 별도 append-only 기록을 추가했다. 마지막 기록 커밋은 `8d6843d438340bc940188ffc075a962d2fddc4e5`.
- 위 SHA는 순차 변경 이력이며, 재접속 시 이 문서의 SHA를 현재 HEAD로 간주하지 말고 live branch를 다시 조회한다.
