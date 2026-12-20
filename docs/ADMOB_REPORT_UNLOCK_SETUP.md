# Professional report rewarded-ad setup

The professional report unlock uses a separate AdMob rewarded-ad unit from the LOVE Points wallet. Do not reuse the points ad unit: the SSV callback validates the reward item, amount, and ad-unit ID independently.

## AdMob configuration

Create a rewarded ad unit dedicated to professional report unlocks and configure:
- Reward item: LOVE_REPORT_UNLOCK
- Reward amount: 1
- Server-side verification callback URL: https://PROJECT_REF.supabase.co/functions/v1/admob-reward-ssv

Keep the existing points ad unit configured as:
- Reward item: LOVE_POINTS
- Reward amount: 20

## Supabase secrets

Keep the existing secrets SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY, and ADMOB_REWARDED_AD_UNIT_ID.

Add this secret with the exact production report ad-unit ID:
- ADMOB_REPORT_REWARDED_AD_UNIT_ID

The SSV function rejects report callbacks unless the signed callback's ad-unit ID matches this secret.

## Android release build properties

Set these Gradle properties in the release build environment:
- ADMOB_APP_ID
- ADMOB_REWARDED_AD_UNIT_ID (points)
- ADMOB_REPORT_REWARDED_AD_UNIT_ID (professional reports)

The release build task validates all three values. Debug builds use Google's sample rewarded-ad unit and are not proof of a production SSV unlock; end-to-end reward verification requires the real AdMob ad unit and Supabase secret.

## Unlock and privacy behavior

- A report key is a SHA-256 fingerprint of the rendered report content; raw answers are not sent to the unlock table.
- A verified SSV callback creates an unlock for the authenticated account, report scope, and report fingerprint. Supported scopes are `core` (CORE DNA), `romantic`, `friendship`, `workplace`, and `family` (the four relationship NBTI reports and their context-specific compatibility reports).
- The ad transaction ID and (user_id, report_key) are unique, preventing duplicate grants.
- RLS lets a member read only their own unlock records. Client-side insert/update/delete privileges are revoked.
- Once unlocked, the same report can be reopened without another ad. A changed report fingerprint is a different report and requires its own unlock.
- The current compatibility screen accepts manually entered partner answers; this unlock record does not imply that the other person has a linked account or has consented to share a private assessment.