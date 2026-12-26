<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# LOVE MATCH AI

사람을 이해하고 마음을 연결하는 AI 연애 궁합 플랫폼.

## 핵심 시스템
- LOVE DNA 성향 분석
- MBTI 기반 관계 이해
- AI 마음 번역기
- 관계 개선 코치
- 연애 궁합 매칭
- 시각화된 성향 분석 리포트

## 회원 프로필 저장 및 공개 권한

- Android 프로필 닉네임, 자기소개, 아바타, 사진 URI, 관심사, 공개 범위는 Preferences DataStore를 사용해 기기에 저장합니다.
- 최소 궁합 기준, 쪽지 수신 허용, 차단 목록도 기기에 저장됩니다.
- 기기 내 저장은 계정 동기화나 실제 회원 검색 기능이 아닙니다.

### Supabase 백엔드 준비

`backend/supabase/schema.sql`에는 다음 기반 스키마가 있습니다.

- 회원 프로필과 공개 범위
- 차단 관계
- 상호 확인된 매칭 상태
- 서버가 계산한 궁합 점수
- RLS(Row Level Security)와 `can_view_profile` 정책 함수

Android 앱에는 Supabase Auth 계정 화면과 Database/Storage REST 연동이 구현되어 있습니다. 실제 계정·클라우드 데이터 사용에는 Supabase 프로젝트 설정, 이메일/익명 Auth provider 활성화, 아래 기준 스키마와 후속 마이그레이션 적용이 필요합니다.

**보안 원칙:** 클라이언트가 궁합 점수나 매칭 확정 상태를 임의로 기록하지 못하도록 서버 측 Edge Function 또는 신뢰할 수 있는 백엔드에서 계산·기록해야 합니다. 서비스 역할 키(service role key)는 Android 앱에 절대 포함하지 않습니다. 프로필 사진 저장소도 인증된 사용자만 업로드·삭제하도록 별도 Storage 정책이 필요합니다.


### 인증·사진 저장 보안 마이그레이션

스키마를 적용한 뒤 다음 SQL을 Supabase SQL Editor에서 순서대로 실행합니다.

1. `backend/supabase/schema.sql`
2. `backend/supabase/migrations/20261220_auth_profile_hardening.sql`
3. `backend/supabase/migrations/20261220_profile_photo_300kb.sql`
4. `backend/supabase/migrations/20261220_discovery_thresholds.sql`


**현재 Android 앱용 DB 적용 주의:** 위 네 파일은 초기 기반 스키마/기능의 기준 단계이며, 최신 앱에서 요구하는 전체 DB 구성을 완료하지 않습니다. 반드시 `backend/supabase/migrations/20261220_auth_profile_hardening.sql`로 `auth.users` AFTER INSERT 프로필 생성 trigger를 먼저 설치한 뒤, 저장소의 `supabase/migrations/` 아래 후속 SQL도 파일명(타임스탬프) 순서와 각 파일의 선행조건에 따라 적용해야 합니다. 예를 들어 `seeking_romantic`, `country_code`, `locale_tag`, `allow_discovery`, 성장 뱃지 및 꾸미기 필드는 후속 migration에서 추가됩니다. `supabase/migrations/20261221090000_allow_guest_signup_without_birth_date.sql`은 trigger 함수를 교체하지만 trigger 자체를 생성하지 않으므로, backend auth hardening migration을 건너뛰면 신규 가입자의 profiles 자동 생성이 보장되지 않습니다.

저장소에는 현재 `supabase/config.toml` 또는 DB migration 자동 배포 workflow가 확인되지 않았습니다. 따라서 GitHub에 SQL 파일이 있다는 사실만으로 원격 Supabase DB에 적용되었다고 판단하지 말고, 실제 프로젝트의 migration 적용 내역을 별도로 확인해야 합니다.

추가되는 기능:
- Supabase Auth 회원 생성 시 프로필 행 자동 생성
- 프로필 수정 시 `updated_at` 자동 갱신
- 본인 프로필 삭제 정책
- 비공개 `profile-photos` Storage 버킷 및 본인 폴더 업로드/수정/삭제 정책
- 차단·공개 범위·상대방의 최소 궁합 기준과 내 최소 궁합 기준을 모두 서버에서 재검사하는 프로필 탐색 RPC

사진 버킷은 비공개이며 300KB 제한입니다. 다른 회원의 사진은 앱에서 영구 URL로 직접 열지 말고, 서버가 `can_view_profile` 권한을 확인한 뒤 짧은 만료시간의 서명 URL을 발급하는 흐름으로 연결해야 합니다.

현재 이 저장소에는 Supabase 프로젝트 URL과 anon key가 설정되어 있지 않으며 Android 로그인 화면/클라이언트 연결도 아직 완료되지 않았습니다. 실제 운영 연결에는 Supabase 프로젝트 생성, 이메일 인증 설정, Android의 안전한 공개 anon key 설정, 로그인·회원가입 UI, 사진 서명 URL 발급 Edge Function이 추가로 필요합니다. service-role key는 절대 앱에 넣지 않습니다.


### 프로필 사진 안전 전달 함수

`backend/supabase/functions/profile-photo-url/index.ts`는 로그인된 요청자의 JWT로 `can_view_profile`을 먼저 호출합니다. 허용된 경우에만 비공개 Storage 객체의 60초 서명 URL을 반환합니다.

배포 예시:
```bash
supabase functions deploy profile-photo-url
supabase secrets set SUPABASE_URL=... SUPABASE_ANON_KEY=... SUPABASE_SERVICE_ROLE_KEY=...
```

이 함수는 서버 코드이며 Android 앱에서 service-role key를 사용하지 않습니다. Android 앱은 로그인 세션의 access token과 대상 회원의 UUID를 함수에 전달해야 합니다. 사진 업로드 시 객체 경로는 `<회원 UUID>/<파일명>` 형식으로 저장하고, `profiles.avatar_url`에는 전체 공개 URL이 아닌 객체 경로를 기록해야 합니다.


### Android 이메일 계정 화면

Android 앱 시작 시 계정 화면을 먼저 표시합니다.

- Supabase Project URL과 공개 anon/publishable key를 앱 화면에서 입력하고 기기에 저장
- 이메일·비밀번호 회원가입 (닉네임을 Auth user metadata로 전달)
- 이메일·비밀번호 로그인
- 비밀번호 재설정 메일 요청
- 앱 실행 시 refresh token으로 세션 갱신
- 로그인한 사용자 이메일 표시 및 로그아웃

설정 방법:
1. Supabase 대시보드에서 프로젝트를 생성합니다.
2. Project Settings → API에서 Project URL과 anon/publishable key를 확인합니다.
3. 앱의 로그인 화면에서 두 값을 입력해 저장합니다. service_role 키는 절대 사용하지 않습니다.
4. Authentication → Providers → Email에서 이메일 가입을 활성화하고, 이메일 확인 설정 및 Site URL/Redirect URL을 실제 서비스 도메인에 맞게 설정합니다.
5. 앞서 안내한 SQL 스키마와 마이그레이션을 SQL Editor에서 적용합니다.

현재 계정 화면은 Supabase Auth REST API에 연결되어 있습니다. 닉네임·자기소개·관심사·공개 범위·최소 궁합 기준·쪽지 수신 설정의 클라우드 동기화와 비공개 사진 업로드, 회원 탐색 RPC 화면이 구현되어 있습니다. 실제 Supabase 프로젝트에서 SQL 마이그레이션을 적용하고 Edge Function을 배포해야 운영 데이터가 연결됩니다. Supabase 프로젝트가 생성되지 않았거나 이메일 provider가 비활성화된 경우 로그인은 작동하지 않습니다.


### 프로필 사진 자동 최적화

- 사진 선택 즉시 앱 내부에서 이미지 형식을 확인합니다. JPG, PNG, WEBP만 허용합니다.
- EXIF 회전 정보를 반영해 휴대폰 사진의 방향을 바로잡고, 긴 변을 최대 720px로 축소합니다. JPEG 품질 86부터 시작해 4단계씩 조정하고, 필요하면 해상도를 단계적으로 줄여 280KB 이하를 목표로 압축합니다. 얼굴 식별에 필요한 윤곽과 표정이 가능한 한 유지되도록 용량과 화질을 균형 있게 조정합니다.
- 최종 파일은 300KB를 넘지 않도록 검사하며, 원본 파일 대신 최적화된 사본을 앱 내부 저장소에 보관합니다.
- Supabase Storage 비공개 버킷에도 300KB 업로드 제한이 설정됩니다. 기존 설치 DB에는 `20261220_profile_photo_300kb.sql` 마이그레이션을 추가 적용해야 합니다.
- 현재 자동 최적화, 기기 저장, 로그인 사용자의 비공개 Supabase Storage 업로드, profiles.avatar_url 객체 경로 저장까지 앱 코드에 구현되어 있습니다. 회원 탐색 화면은 서버 RPC를 호출하도록 연결되어 있으며, 타 회원 사진의 서명 URL 표시와 실제 쪽지 전송은 후속 연결이 필요합니다.


### 300KB 프로필 사진 클라우드 업로드

- 프로필 편집 화면에서 최적화된 사진을 선택한 뒤 **300KB 사진을 서버에 업로드**를 누르면 로그인한 회원의 UUID 폴더에 JPEG 파일이 업로드됩니다.
- 앱은 로그인 access token과 공개 anon key만 사용합니다. service-role key는 Android에 포함하지 않습니다.
- 업로드 성공 후 profiles.avatar_url에는 공개 URL이 아니라 회원 UUID/파일명.jpg 객체 경로를 저장합니다.
- 기존 Supabase 프로젝트에는 다음 SQL을 추가 실행해야 합니다: backend/supabase/migrations/20261220_profile_photo_300kb.sql.
- 타 회원의 사진은 profile-photo-url Edge Function을 배포한 뒤 공개 범위·차단·궁합 권한 확인을 통과한 경우에만 서명 URL을 발급하는 방식으로 제공해야 합니다. 앱의 회원 탐색/사진 표시 화면은 후속 단계입니다.


### 서버 기반 회원 탐색과 궁합 필터

`MemberDiscovery.kt`는 로그인 세션으로 `get_discoverable_profiles` RPC를 호출합니다. 서버는 다음 조건을 확인한 프로필만 목록에 반환하도록 설계되어 있습니다.

- 상대 회원의 공개 범위 설정과 양방향 차단 여부
- 상대 회원이 '높은 궁합 회원만'을 선택한 경우 상대방이 설정한 기준
- 내가 설정한 최소 궁합 기준 이상인지 여부 (궁합 점수가 아직 없으면 목록에서 제외)
- 이메일·Auth 메타데이터 등 비공개 계정 정보는 반환하지 않음

운영 전제: 위 RPC는 `20261220_auth_profile_hardening.sql` 및 `20261220_discovery_thresholds.sql` 적용 후 사용할 수 있습니다. 현재 GitHub에 SQL과 Android 코드는 저장되어 있지만, 실제 Supabase 프로젝트에 적용·배포되었다고 간주하지 않습니다.

### 포인트 지갑과 쪽지 과금 정책

`backend/supabase/migrations/20261220_points_and_notes.sql`를 앞선 마이그레이션 다음에 적용합니다.

- 포인트 잔액과 거래 내역은 서버에서만 변경하며 앱에서 임의로 잔액을 올릴 수 없습니다.
- 신규 대화 시작: 하루 첫 3회 무료, 이후 일반 50P / 호감 30P / 특별 인연 100P.
- 기존 대화 답장: 하루 첫 3회 무료, 이후 답장 1회당 10P.
- 쪽지 수신과 읽기는 무료입니다.
- 쪽지 발송은 send_note RPC가 한 트랜잭션 안에서 차단, 프로필 공개 권한, 수신 허용, 궁합 기준, 무료 횟수와 잔액을 검사하고 기록합니다.
- 중복 네트워크 요청은 idempotency key로 중복 발송과 이중 차감을 방지합니다.
- 무료 횟수와 광고 적립 한도는 한국 시간(Asia/Seoul) 기준으로 계산합니다.

### 보상형 광고 포인트 충전

현재 Android에는 Google 테스트 광고 단위로 보상형 광고 충전 화면이 연결되어 있습니다.

- 광고 1회 완료: 20P
- 하루 최대 10회, 하루 최대 200P
- 광고를 닫거나 완료하지 않으면 적립하지 않습니다.
- 포인트 지급은 AdMob 서버 측 검증(SSV) 콜백이 Google 서명을 검증한 뒤 Supabase 서버 함수로 처리합니다.
- 중복 transaction_id는 데이터베이스에서 중복 적립되지 않습니다.

Supabase SQL Editor 적용 순서:
1. `backend/supabase/schema.sql`
2. `backend/supabase/migrations/20261220_auth_profile_hardening.sql`
3. `backend/supabase/migrations/20261220_profile_photo_300kb.sql`
4. `backend/supabase/migrations/20261220_discovery_thresholds.sql`
5. `backend/supabase/migrations/20261220_points_and_notes.sql`
6. `backend/supabase/migrations/20261220_rewarded_ads_10_optional.sql`
7. `backend/supabase/migrations/20261220_note_safety_controls.sql`
8. `backend/supabase/migrations/20261220_server_security_performance_tuning.sql`

Edge Function 배포:
```bash
supabase functions deploy admob-reward-ssv
supabase secrets set SUPABASE_URL=... SUPABASE_SERVICE_ROLE_KEY=... ADMOB_REWARDED_AD_UNIT_ID=...
```

AdMob 대시보드에서 보상형 광고 단위를 다음과 같이 설정해야 합니다: 보상 금액 20, 보상 항목 LOVE_POINTS, Server-side verification callback URL은 아래 주소.
`https://<SUPABASE_PROJECT_REF>.supabase.co/functions/v1/admob-reward-ssv`

Android 앱에는 Google의 테스트 App ID와 테스트 보상형 광고 단위 ID가 들어 있습니다. 실제 출시 전 반드시 AdMob에서 LOVE MATCH AI 전용 App ID / Rewarded Ad Unit ID를 발급받아 교체하고, AdMob SSV 콜백 URL을 등록한 뒤 실기기 테스트를 해야 합니다. 테스트 광고는 실제 수익을 발생시키지 않습니다.

현재 포인트 지갑과 광고 충전 UI는 앱 프로필 화면에 연결되어 있습니다. 회원 탐색에서 쪽지 작성 창을 열 수 있으며, 포인트가 부족하면 작성 중인 내용을 보존한 채 광고 충전 UI를 표시합니다. 실제 운영 포인트 충전은 위 SQL 및 Edge Function을 Supabase에 적용·배포하고 AdMob SSV를 설정한 이후 활성화됩니다. 쪽지함에서 기존 대화 기록을 읽고 답장하는 화면은 다음 개발 단계입니다.


### 자발적 광고 시청 원칙

- 광고는 사용자가 포인트 지갑이나 쪽지 작성 중 포인트가 부족한 상황에서 직접 선택할 때만 시청합니다. 자동 재생, 강제 시청, 핵심 기능 이용을 위한 광고 시청 조건은 두지 않습니다.
- 광고 1회 완료 시 20P, 한국 시간 기준 하루 최대 10회(최대 200P) 적립합니다.
- 앱 화면과 Supabase 서버 함수가 모두 일일 10회 한도를 검사하며, AdMob 서버 측 검증(SSV)과 transaction_id 중복 방지를 유지합니다.

### 유료 결제 비활성화 및 출시 전환 정책

현재 앱은 **무료 서비스 + 보상형 광고**를 우선 운영하는 방향입니다.

- 앱 코드의 `AppFeatureFlags.kt`에서 `paidPointPurchasesEnabled = false`, `paidSubscriptionsEnabled = false`로 고정해 현 단계에서 현금 결제와 구독을 활성화하지 않습니다.
- 무료 포인트 적립과 쪽지 사용 기능은 유지합니다. 보상형 광고는 사용자가 원할 때 직접 선택하며, 1회 완료 시 20P, 하루 최대 10회(200P)입니다.
- 현재 광고 단위 ID는 Google 테스트 ID입니다. 실제 출시 전 LOVE MATCH AI 전용 AdMob App ID와 광고 단위 ID로 교체하고 SSV 검증을 실기기에서 확인해야 합니다.
- 유료 결제 기능은 한국 사업자등록 및 통신판매 관련 요건, Google Play 판매자 결제 프로필과 관련 등록을 준비한 뒤 별도 검토·테스트를 거쳐 활성화합니다.
- 이 저장소에 있는 SQL과 Edge Function은 소스 코드입니다. 실제 Supabase 프로젝트에 적용·배포되었다고 간주하지 않습니다.

유료 결제 기능을 켜려면 기능 플래그만 변경하는 것으로 끝내지 말고, Google Play Billing 연동, 서버 영수증 검증, 환불·취소 처리, 상품/가격 표시, 약관·개인정보·청약철회 안내까지 함께 검증해야 합니다.


### 쪽지 차단·신고·대화 숨기기

`backend/supabase/migrations/20261220_note_safety_controls.sql`를 적용하면 쪽지 대화창에서 다음 안전 기능을 사용할 수 있습니다.

- **차단 해제:** 쪽지함의 '차단 회원 관리'에서 내가 차단한 회원을 확인하고 언제든 해제할 수 있습니다.
- **차단:** 서버의 `user_blocks`에 차단 관계를 기록합니다. 차단 관계가 생기면 양쪽 회원의 탐색 목록과 쪽지함에서 서로를 제외하고, 기존 대화 내용 조회와 읽음 처리도 제한합니다. 새 쪽지 발송은 기존 `send_note` RPC의 양방향 차단 검사에서 거절됩니다.
- **신고:** 사유와 선택적 상세 내용을 `member_reports`에 비공개로 저장합니다. 회원 계정에는 신고 목록 조회 권한을 주지 않으며, 운영자 검토용 데이터로만 보관합니다. 같은 회원에 대한 10분 이내 반복 신고는 제한합니다.
- **대화 숨기기:** 현재 로그인한 회원의 쪽지함에서만 해당 대화를 숨깁니다. 상대방의 기록은 삭제하지 않습니다.
- 모든 변경은 인증된 사용자 ID를 기준으로 서버에서 검증하며, Android 앱에 관리자 키를 넣지 않습니다.

기존 Supabase 프로젝트에 적용할 때는 위 순서의 7번 SQL을 마지막으로 실행해야 합니다. 현재 GitHub에 추가된 마이그레이션은 소스 코드이며, 연결된 Supabase 프로젝트가 확인되지 않아 원격 데이터베이스에 적용되었다고 간주하지 않습니다.


### 연결된 Supabase 개발 프로젝트

- 프로젝트명: `love-match-ai`
- 리전: `ap-northeast-2` (Seoul)
- Project URL: `https://isnltruaultbsvljhxsv.supabase.co`
- Android 앱에는 공개 가능한 publishable key만 BuildConfig로 포함합니다. `service_role`/secret 키는 앱에 넣지 않습니다.
- 기본 스키마와 7개 기능 마이그레이션, 보안·성능 튜닝 마이그레이션은 새 프로젝트에 적용하고 테이블/RPC/비공개 사진 버킷을 검증했습니다.
- 새 Android 빌드는 이 설정을 자동 사용하므로 첫 실행 때 서버 URL과 키를 수동 입력하지 않아도 됩니다.

### 보안 마이그레이션

- `20261219203105_move_security_definer_rpc_implementations_to_private_schema.sql` — moves privileged RPC implementations into the non-exposed `private` schema; public RPCs are `SECURITY INVOKER` wrappers with authenticated-only execution.

### 배포된 Edge Functions

- `profile-photo-url`: 로그인 토큰과 `can_view_profile` 권한을 확인한 뒤 비공개 프로필 사진의 60초 서명 URL을 반환합니다. JWT 검증 활성화.
- `admob-reward-ssv`: AdMob SSV 서명을 검증하고 서버에서만 포인트를 적립합니다. SSV 콜백이므로 JWT 검증은 비활성화되어 있으며 Google 서명 검증을 자체 수행합니다.
- 현재 Android 앱은 Google 테스트 보상형 광고 단위 ID를 사용합니다. 정식 출시 전에는 AdMob 실제 광고 단위 ID를 발급하고 Supabase Edge Function secret `ADMOB_REWARDED_AD_UNIT_ID`에 등록해야 합니다. 테스트 ID를 운영에 사용하지 않습니다.
- 광고 보상은 Google SSV 콜백이 검증되어야만 지급됩니다. 앱에서 광고 완료 콜백만으로 포인트를 직접 올릴 수 없습니다.

