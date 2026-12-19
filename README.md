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

Supabase SQL Editor에서 스키마를 적용한 뒤, Android 앱에 Supabase Auth/Database/Storage 연결을 별도로 구현해야 합니다. 현재 앱에는 프로젝트 URL·공개 anon key 설정이나 로그인 화면이 없으므로 실제 계정/클라우드 데이터 연결은 아직 활성화되지 않았습니다.

**보안 원칙:** 클라이언트가 궁합 점수나 매칭 확정 상태를 임의로 기록하지 못하도록 서버 측 Edge Function 또는 신뢰할 수 있는 백엔드에서 계산·기록해야 합니다. 서비스 역할 키(service role key)는 Android 앱에 절대 포함하지 않습니다. 프로필 사진 저장소도 인증된 사용자만 업로드·삭제하도록 별도 Storage 정책이 필요합니다.
