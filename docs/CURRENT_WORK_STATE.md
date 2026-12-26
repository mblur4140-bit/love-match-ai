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
| AuthGate 회원가입/게스트 전환 추적 | 1차 완료 | 이메일 가입과 게스트 signup 요청/metadata, 세션 저장 호출 확인. 계정 영구 전환 경로는 추가 조사 필요 |
| profiles 테이블 최초 생성·trigger·RLS 전체 조사 | 부분 완료 | backend schema의 profiles FK/RLS/본인 insert·update 정책 및 backend trigger migration 확인. top-level migration 경로와 운영 적용 여부는 미확인 |
| 신규 가입 직후 profile row 생성 보장 여부 | 조건부 보장 구조 확인 | backend auth hardening migration 적용 시 auth.users AFTER INSERT trigger가 row 생성. 실제 프로젝트 적용 여부와 top-level migration만 적용한 환경은 미검증 |
| 프로필 저장·복원·부분 실패 흐름 통합 감사 | 부분 완료 | load 본인 row 조회/누락 오류, save upsert, MainActivity 로그인 토큰 변경 시 설정 일부 load 확인. 전체 저장 복원/부분 실패 경로 추가 조사 필요 |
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


## 8. 2026-12-27 재개 후 프로필 생명주기 감사 진행 기록

- 기준 브랜치 HEAD(조사 기준): `5f51820f845de98e828ff0bee64a047988acfdab`
- AuthScreen: 이메일 가입은 Supabase Auth `signup`에 nickname/referral_code/country_code/locale_tag/birth_date metadata를 전달한다. 응답 access_token이 있으면 `storeSession`으로 세션 저장을 요청하고, 이메일 인증이 필요한 경우 로그인 화면으로 전환한다. 게스트 시작은 `signup`에 nickname/display_name/country_code/locale_tag를 전달하고 세션 저장을 요청한다.
- DB 자동 생성: `backend/supabase/migrations/20261220_auth_profile_hardening.sql`에 `auth.users` AFTER INSERT trigger `on_auth_user_created_profile` 및 `public.handle_new_auth_user()`가 존재한다. `supabase/migrations/20261221090000_allow_guest_signup_without_birth_date.sql`는 같은 함수를 교체하고 국가 가입 가능 여부/게스트 여부/생년월일 검증 후 profiles insert를 수행하지만, 해당 파일 자체에는 trigger 생성문이 없다.
- 문서상 적용 절차: README.md는 `backend/supabase/schema.sql` 다음 `backend/supabase/migrations/20261220_auth_profile_hardening.sql` 등을 Supabase SQL Editor에서 실행하도록 안내한다. 따라서 이 문서의 수동 적용 경로에서는 trigger 생성 SQL이 포함된다. 실제 운영 DB 반영 여부는 미확인.
- RLS: backend schema는 profiles RLS를 켜고 본인 row insert/update 정책을 정의한다. backend hardening migration은 본인 row delete 정책도 추가한다.
- 앱 동작: `CloudProfileApi.load()`는 `/auth/v1/user`에서 본인 ID를 가져와 profiles row를 조회하며 row가 없으면 오류를 반환한다. `CloudProfileApi.save()`는 `POST /rest/v1/profiles?on_conflict=id` upsert를 사용한다. MainActivity는 access token 변경 시 seeking_romantic을 load하되 실패는 false 기본값으로 처리한다.
- 미해결 핵심: top-level `supabase/migrations` 경로의 실제 배포 기준 및 backend 수동 SQL 경로와의 관계, trigger가 누락된 환경의 자동 복구 여부, 운영 DB 적용 상태. top-level guest migration에 trigger 생성문이 없다는 사실만으로 실제 trigger가 없다고 단정하지 않는다.
- 변경 판단: 현재 확인된 코드상 backend migration + schema 적용 경로에서는 신규 Auth user의 profiles row 자동 생성 구조가 있다. 운영 적용 여부를 알 수 없고 배포 경로가 둘로 나뉘어 있어 앱 코드 임의 수정은 보류하고 배포 기준/마이그레이션 정합성 조사를 계속한다.
- 다음 행동: README의 수동 적용 SQL 목록과 top-level migration 순서/의존성, CI·배포 자동화 유무를 확인하고 계정 전환 및 profile 복원 경로를 추가 추적한다.


## 9. DB 적용 안내 정합성 수정

- README.md의 오래된 “로그인 화면/클라우드 연결 미구현” 문구를 현재 Android Auth/REST 코드 상태에 맞게 수정했다.
- README에 초기 backend schema/migration 4개만으로 최신 앱 DB가 완성되지 않음을 명시했다. 최신 앱이 사용하는 프로필 컬럼들은 top-level `supabase/migrations/` 후속 SQL에서 추가된다.
- 신규 Auth user trigger 생성은 `backend/supabase/migrations/20261220_auth_profile_hardening.sql`에서 수행된다. `supabase/migrations/20261221090000_allow_guest_signup_without_birth_date.sql`은 trigger 함수 교체만 하므로, 선행 trigger 설치를 건너뛰지 않도록 README에 경고를 추가했다.
- 저장소 트리에서 `supabase/config.toml` 및 DB migration 자동 배포 workflow는 찾지 못했다. 운영 DB 적용 내역은 별도 확인이 필요하다.
- 변경 커밋: README 수정 `403cffd26e10321fca2c67f18e147f99554d0ef9`; WORK_LOG 기록은 후속 커밋으로 관리.
- 다음 단계: profile 관련 top-level migrations의 선행조건/적용 순서를 더 검토하고, 계정 전환 및 프로필 복원 경로를 추적한다. 운영 DB가 실제로 최신 스키마인지 확인하기 전까지 런타임 성공을 단정하지 않는다.

## 10. 공통 AI 운영 규약 적용 및 다음 행동

- 사용자 승인: 다른 AI 에이전트도 동일하게 이해하고 따를 수 있도록 작업 속도·재개·기록·CI 운영 규칙을 저장소의 공통 기준에 반영한다.
- 공통 기준: `AI_WORK_RULES.md`의 “표준 AI 작업 운영 프로토콜”이 단일 실행 기준이다. PROJECT_RULES 계열과 MASTER_WORK_PLAN은 해당 규약을 참조하며 중복 절차를 만들지 않는다.
- 문서 역할: RESUME=빠른 진입 인덱스, CURRENT_WORK_STATE=현재 묶음 상세 상태, WORK_LOG=실제 변경의 append-only 감사 원장, MASTER_WORK_PLAN=장기 로드맵.
- 조사만으로 WORK_LOG를 늘리지 않는다. 실제 변경은 논리적으로 응집된 단위로 커밋하고, 각 변경 커밋을 사용자 보고 전에 WORK_LOG에 정확히 기록한다. 같은 사실을 여러 문서에 반복하지 않는다.
- 작업은 보통 5~8개의 독립 항목을 묶되 고정 할당량으로 강제하지 않는다. CI 대기 중 독립 작업을 계속하고, 위험·실패·권한·사용자 결정이 필요한 경우만 즉시 중단한다.
- 이 운영 규칙 반영은 프로필 생명주기 감사와 별개의 문서 운영 작업이다. 프로필 감사의 다음 실행은 기존 미해결 항목인 top-level migration 적용 경로·계정 전환·프로필 복원 흐름 추적이다.
- 다음 행동: 규칙 문서 반영 커밋 및 로그를 확인한 후, RESUME의 live 포인터를 갱신하고 프로필 생명주기 감사의 기존 NEXT ACTION으로 복귀한다.