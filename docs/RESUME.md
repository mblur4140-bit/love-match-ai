<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
App page: N/A — 빠른 세션 재개 인덱스
-->

# RESUME — 빠른 작업 재개

> 새 세션은 이 파일을 먼저 읽고 live GitHub 상태와 대조한다. 이 문서는 인덱스이며, 상세 상태의 기준은 CURRENT_WORK_STATE다.

## 계정·대화가 바뀌어도 통하는 재개 명령

새 계정이나 새 대화에서는 저장된 대화 기억이 없을 수 있으므로, “문서 하나 읽어봐” 같은 일반 표현만으로는 이 저장소를 식별할 수 없다. 따라서 외부 맥락 없이도 저장소를 특정할 수 있는 아래 문장을 공식 재개 명령으로 사용한다.

**공식 단축 명령:** `mblur4140-bit/love-match-ai theme2-current 재개`

이 명령을 받으면 사용자가 별도 설명하지 않아도 다음을 수행한다.
1. GitHub 저장소 `mblur4140-bit/love-match-ai`의 `theme2-current` 브랜치에서 `docs/RESUME.md`를 읽는다.
2. live HEAD와 그 SHA의 push CI를 확인한다.
3. `AI_WORK_RULES.md` 및 `docs/CURRENT_WORK_STATE.md`를 확인한다.
4. 관련 최신 WORK_LOG와 필요한 코드·설정·마이그레이션만 선택적으로 확인한다.
5. 저장된 NEXT ACTION부터 기존 승인 범위 안에서 큰 독립 작업 묶음으로 이어서 진행한다. 위험·실패·권한 부족·사용자 결정이 필요한 경우만 중단해 보고한다.

“문서 하나 읽어봐”, “재개 문서 읽어봐”는 현재 대화에서 이 저장소를 이미 알고 있을 때 사용하는 편의 별칭일 뿐, 새 계정·새 대화에서 보장되는 독립 명령은 아니다. 사용자가 다른 저장소나 특정 파일 경로를 명시하면 그 요청을 우선한다.

## 저장소 포인터
- Repository: `mblur4140-bit/love-match-ai`
- Branch: `theme2-current`
- 마지막 확인 live HEAD(프로필 감사 종료 기록): `148b8cc1f31481774683048efd468194a3a6c9a7`
- 해당 HEAD push CI: 감사 문서 갱신 커밋이므로 별도 SHA별 조회 필요
- 현재 작업 묶음: `2026-12-27-profile-lifecycle-01` — 감사 완료
- 상세 상태: `docs/CURRENT_WORK_STATE.md`
- 변경 원장: `docs/WORK_LOG.md` (append-only)
- 장기 계획: `docs/MASTER_WORK_PLAN.md`

## 마지막 작업 주제
회원가입 → Supabase Auth 사용자 생성 → `public.profiles` row 생성 → 최초 프로필 조회 → 저장·복원 생명주기 감사. 프로필과 친구/관계 연결 데이터는 별도 개념이며 혼동하지 않는다.

## 확인된 코드·DB 근거
1. `backend/supabase/schema.sql`은 `public.profiles.id`를 `auth.users(id)`에 FK로 연결하고 RLS를 활성화한다. 인증 회원의 본인 프로필 insert/update 정책도 정의한다.
2. `backend/supabase/migrations/20261220_auth_profile_hardening.sql`은 `auth.users` AFTER INSERT trigger `on_auth_user_created_profile`와 `public.handle_new_auth_user()`를 정의한다.
3. `supabase/migrations/20261221090000_allow_guest_signup_without_birth_date.sql`도 `handle_new_auth_user()`를 교체하고 `public.profiles` insert를 수행한다.
4. 두 경로가 존재하므로 실제 배포·마이그레이션 적용 기준과 trigger 보장 여부를 확인해야 한다. 운영 Supabase DB에 적용됐다고 단정하지 않는다.
5. 앱의 `CloudProfileApi.load()`는 인증 사용자 ID로 본인 `profiles` row를 조회하고, `save()`는 upsert 경로를 사용한다. 가입 직후 호출·오류 복구·복원 연결은 추가 추적 대상이다.

## 다음 실행 순서

1. live branch HEAD와 그 SHA의 push CI를 확인한다.
2. 프로필 생명주기 감사는 완료 상태다. 상세 근거와 한계는 `docs/CURRENT_WORK_STATE.md` 11절을 확인한다.
3. 사용자가 요청한 다음 단계는 리포트 다듬기다. 앱의 검사 결과 리포트인지 감사/작업 리포트인지 범위를 확인한 뒤, 해당 영역만 진행한다.
4. 운영 Supabase DB 적용 여부, 실제 계정별 profiles row, 게스트 계정 삭제·승격 가능 여부는 운영 프로젝트 접근 또는 실기기 검증 없이는 확정하지 않는다.
5. Supabase CLI migration tracking 도입 전에는 top-level migrations의 중복 version 접두사(20261221050000, 20261221051000, 20261221052000)를 먼저 해소한다.

## 최신 감사 추가 사항

- README 적용 안내를 보완했다: 초기 backend SQL 목록만으로 최신 앱 DB가 완성되지 않으며 후속 `supabase/migrations/` 적용이 필요하다. Auth trigger 생성은 backend auth hardening migration에 있고, top-level guest migration은 함수 교체만 한다.
- README 변경 커밋: `403cffd26e10321fca2c67f18e147f99554d0ef9`. 상세 근거/다음 단계는 CURRENT_WORK_STATE 8~9절.
- 현재 코드 수정은 하지 않았다. 운영 DB의 실제 migration 적용 여부는 미확인.

## 빠른 재개 규칙
- 먼저 이 파일과 live HEAD/CI를 확인하고, 그 다음 CURRENT_WORK_STATE와 필요한 코드·마이그레이션만 선택적으로 읽는다.
- WORK_LOG 전체를 반복해서 읽지 말고 최신 관련 기록만 확인한다.
- CI 대기 중에도 독립 작업은 계속한다. 실패·위험·권한 부족·사용자 결정이 필요한 경우만 중단 보고한다.
- 확인하지 않은 운영 DB 적용, 테스트, CI, 실기기 결과는 완료로 표시하지 않는다.


## 최근 감사 진행 상황
- 이메일/게스트 Auth signup 요청과 metadata 전달을 확인했다.
- 자동 profiles 생성 trigger는 `backend/supabase/migrations/20261220_auth_profile_hardening.sql`에 있다. README의 수동 적용 순서도 이 backend migration을 실행하도록 안내한다.
- `supabase/migrations/20261221090000_allow_guest_signup_without_birth_date.sql`는 trigger 함수를 교체하지만 trigger 자체를 만들지는 않는다.
- `CloudProfileApi.load()`는 본인 profiles row가 없으면 오류를 반환하고, `save()`는 본인 ID 기준 upsert를 사용한다. MainActivity는 로그인 토큰 변경 시 프로필의 seeking_romantic 값을 조회하되 실패하면 false로 기본 처리한다.
- 운영 DB 적용 여부와 top-level migration 경로의 배포 방식은 미확인. 현재 근거만으로 실제 계정의 프로필 생성 여부를 단정하지 않는다.
- 상세 조사 결과와 다음 행동: `docs/CURRENT_WORK_STATE.md`의 8절.

## 공통 AI 작업 규약

- 다른 AI/에이전트도 `AI_WORK_RULES.md`의 “표준 AI 작업 운영 프로토콜”을 공통 기준으로 따른다. 개별 대화의 기억이나 프롬프트가 저장소 규칙을 대체하지 않는다.
- 재개 순서: 이 파일 → live `theme2-current` HEAD 및 해당 SHA CI → `docs/CURRENT_WORK_STATE.md` → 관련 코드/규칙만 선택 조회.
- 기록은 RESUME(진입), CURRENT_WORK_STATE(현재 묶음), WORK_LOG(실제 변경), MASTER_WORK_PLAN(장기 로드맵)으로 분리한다. 조사만으로 WORK_LOG를 늘리지 않으며 같은 사실을 반복하지 않는다.
- 독립 작업은 보통 5~8개를 묶고, CI 대기 중에도 독립 작업을 진행한다. 중간 보고는 차단·위험·권한·사용자 결정 상황으로 제한한다.
- 현재 포인터는 마지막 확인 스냅샷이다. 실제 작업 전 live 브랜치/CI를 반드시 다시 조회한다.

## 프로필 생명주기 감사 종료 요약

- 이메일 가입은 Auth signup metadata 전달 후 access token이 있으면 세션을 저장하고, 이메일 인증이 필요하면 로그인 단계로 전환한다. 게스트는 anonymous Auth user를 별도로 생성한다.
- 기존 게스트 계정을 영구 이메일 계정으로 승격하거나 데이터를 이전하는 흐름은 AuthGate에서 확인되지 않았다. 게스트 안내문은 기록이 현재 기기에 연결되며 앱 삭제·데이터 초기화·기기 변경 시 접근을 잃을 수 있다고 알린다.
- profiles 자동 생성 trigger는 `backend/supabase/migrations/20261220_auth_profile_hardening.sql`가 설치한다. top-level guest migration은 trigger function만 교체한다. trigger 설치 전에 후속 함수 migration만 적용하면 신규 profile 생성이 보장되지 않는다.
- CloudProfileApi는 현재 user ID 기준으로 profiles를 load하고 id conflict upsert로 저장한다. MainActivity의 자동 profile restore는 seeking_romantic 한 필드뿐이며, 전체 profile load는 CloudProfileSyncCard의 명시적 동작이다.
- 계정 삭제는 이메일/비밀번호 재인증을 요구하는 Edge Function을 사용한다. Auth user 삭제 후 FK cascade로 profiles가 삭제되고 사진 정리 실패는 별도 cleanup_required로 반환한다. anonymous guest는 현재 재인증 방식으로 삭제할 수 없다.
- README가 안내하는 DB 적용 방식은 수동 SQL Editor 절차다. Supabase config와 DB deploy workflow는 확인되지 않았고 운영 DB 적용 여부는 미확인이다.
- top-level SQL migration 97개 중 3개 version prefix가 각각 중복된다(20261221050000, 20261221051000, 20261221052000). 현재 수동 적용 경로와 구분하되 CLI 도입 전 해결 필요.
- 최신 감사 기준 HEAD `22e9bce4440785e0e1449b3f8ba1844252542880`의 push CI run `52016779102`는 completed/success. 이 감사에서 앱/SQL 소스는 수정하지 않았고, 운영 DB·실기기 테스트도 수행하지 않았다.
- 상세 상태: `docs/CURRENT_WORK_STATE.md` 11절. 감사 종료 문서 기록 커밋: `0b319dd639ae8fa67a45fa804ba50efbfe91b1d4`; WORK_LOG 기록 커밋: `148b8cc1f31481774683048efd468194a3a6c9a7`.
