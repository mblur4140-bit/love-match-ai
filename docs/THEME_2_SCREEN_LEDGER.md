# Theme 2 screen coverage ledger

Baseline plan: THEME_2_COMPLETION_PLAN.md (68 checks). Status here is **implementation mapping**, not device or pixel verification. All visual and functional acceptance states remain pending until exercised. Additional screens discovered in supporting components must be added.

| ID | Destination | Presentation | Connected behavior / current review |
|---:|---|---|---|
| 0 | Home | Theme2HomeScreen, image chrome | start DNA, profile, settings, menu |
| 1 | CORE DNA | AssessmentScreen with Theme2 art/answer/results | existing question rotation/stores, report/share |
| 2 | Relationship analysis and pair | CompatibilityScreen, separated pair/own/manual result flows | actual contexts, client/peer shares, unlock, assessment, response timing, deep indicators |
| 3 | Profile | Theme2ProfileHeader + existing profile body | settings, avatar, actual level, account management; remaining body visual audit |
| 4 | Support | existing CustomerSupportScreen | existing request/reply paths; Theme2-specific rendering audit pending |
| 5 | Announcements | existing AnnouncementScreen | unread/list/details; visual audit pending |
| 6 | Premium | existing PremiumServicesScreen, feature-flag gated | actual catalog; visual audit pending |
| 7 | Admin | existing AdminCenterScreen, admin role gate | operations and themes; visual audit pending |
| 8 | Guess other | existing GuessOtherNbtiScreen | existing questions, result; visual audit pending |
| 9 | Attendance | existing AttendanceEventScreen | real points/attendance; visual audit pending |
| 10 | Notes | existing NoteInboxScreen | message, limits, points, block/report; visual audit pending |
| 11 | Reports | Theme2RecordsDetail, existing store | reports only; record to actual assessment |
| 12 | Retired legacy RPG relation quest | no Theme2 entry; route redirected to romance | preserve source for other themes; current relationship analysis in DNA |
| 13 | Romance legacy route | Theme2RomanceLanding under Theme2 | direct same landing as tab 25 |
| 14 | Friends | existing FriendRequestsInboxScreen | requests/accepted friends; visual audit pending |
| 15 | Discovery | existing MemberDiscoveryScreen, runtime feature flag | existing members/filter; hidden if disabled |
| 16 | Settings | Theme2SettingsScreen, image panel | sound/profile/notice/support/premium/logout |
| 17 | Legacy journal | no new Theme2 entry | retired per latest product direction; keep source for other themes |
| 18 | Training legacy route | Theme2TrainingLanding | direct same landing as tab 27 |
| 19 | Legacy romance story | no new Theme2 entry | retired per latest product direction; existing training Story remains separate |
| 20 | DNA selection | 6 illustrated cards | actual CORE and context/deep test routes |
| 21 | Points | Theme2PointsScreen + wallet | real wallet, attendance, gated premium |
| 22 | Supplementary analysis | Theme2InnerScreen + InnerMindPanel | existing auxiliary analysis per relationship |
| 23 | Pair selection | Theme2PairScreen | existing friend gate, pair report |
| 24 | Auxiliary directory | Theme2MoreScreen | only auxiliary functions; primary tabs not repeated |
| 25 | Romance | Theme2RomanceLanding | pair, friends, optional discovery, guess, DNA relationship tests |
| 26 | Records | Theme2RecordsLanding | reports, titles, appearance |
| 27 | Training | Theme2TrainingLanding | four modes |
| 28–31 | Training detail | isolated mode route, image hero, practice/companion pages | original modes talk/chat/story/growth |
| 32 | Titles | Theme2RecordsDetail | actual earned/unlockable titles, existing reward callback |
| 33 | Appearance | Theme2RecordsDetail | actual unlockable appearance, existing equip callback |

Shared `ThemeScopedAlertDialog` is applied to MainActivity, discovery, notes, point wallet, auth and admin modal call sites. Theme 2 image header and scoped cards are wired into support, announcements, friend and note screens, discovery, guess-other, deep analysis, points, premium and professional report. This is code-level coverage; pixel and actual function verification is pending. Theme 1 is forwarded to Material3 with original arguments. Other component dialogs and system/SDK screens need separate audit. Auth rendering has Theme2 art when the current server-selected theme is known; a fresh pre-auth startup still uses safe default Theme1 until authenticated global settings are read. No access-control change. Top home/profile/settings use image icons; remaining utility actions use native labels/symbols pending a dedicated art audit.

## Required state matrix per route

- normal, empty, loading, error/retry, offline, permission/flag-disabled, locked/unlocked, saved/restored, success/failure, long labels, system back.
- Visual snapshots at small/normal/large screens, accessibility font size, actual Android installation, and Theme 1 baseline comparison.
- Automated unit tests only verify route/registry and existing engine behavior. Passing compile/CI is not a device or complete design verification.

## Simplified layout gate

The home title and primary CTA appear only once; the auxiliary directory is reached through the header. Core and feature selection pages show their title in the header, not twice. Image tile sizes use the available vertical space with readable minimums and scroll fallback. Profile shows the actual user avatar once. Top utility controls have 48dp layout width and height minimum. Image manifest verification is part of CI. Device font scaling and small-screen execution still need verification.

## Independent assessment renderer pass

- CORE uses Theme2CoreExperience: loading, separate level selector, single-question page with persistent navigation, review, summary, spectrum, individual axis detail, professional report. Engine state and actual callbacks remain in the existing assessment host. Answer review no longer removes a saved answer merely to reopen a question in Theme 2.
- Four relationship assessments now use a dedicated level selector and single-question layout; actual question bank, response timing, persistence, level update and contextual analysis remain in the host. Result sections separate summary, detailed evidence, auxiliary/deep analysis, professional report, relationship/share and manual comparison. Existing specialized report content is still shared inside those sections; not an assertion of complete renderer isolation.
- Added theme-local history cycle prevention, nested back callbacks, current unread count on header menu, stale asynchronous friend gate check. Training focused mode no longer uses QUEST label in practice.
- Unit tests exercise phase resolution and navigation history/back registration. Real Android visual, loading, edge-case, ad SDK and regression screenshots remain required.

- Profile: main summary retains actual avatar, profile/knowledge level and quick links; edit, growth, equip/reward management and analysis are separately selectable sections. Unconfirmed remote level is not displayed as a confirmed zero. Theme 2 observes local profile edits without requiring reentry. Existing data and account callbacks remain unchanged.

- Pair: Theme2PairExperience owns the illustrated selection, actual connected-friend list, report choice, summary, findings and share management pages. Shared report consent and existing professional ad-unlock callbacks remain required; the presentation maps incomplete evidence to no score. Theme 1 continues to use the original compatibility renderer.
