# LOVE MATCH WORLD — Theme 1 Full Redesign Charter

Date: 2026-12-22
Branch: design/theme-1-redesign
Base: main
Status: Theme 1 shell foundation and first home hub implemented; feature-screen redesign and Android build verification remain pending

## Product decision

Theme 1 is a complete visual redesign, not a cosmetic refresh of the existing world-map/game lobby. Rebuild the visual shell and presentation layer from a clean design direction while preserving existing product capabilities, route destinations, business rules, data, and user progress.

The eight existing world-map place menus are not part of Theme 1 navigation. This is a presentation/navigation-surface exclusion only: do not delete their underlying features, data, engines, or stored progress unless a separate explicit product decision is made.

## Non-negotiable constraints

1. Do not add product features or menu destinations.
2. Do not rename existing features or alter their business behavior.
3. Do not delete or migrate user data, progress, profile information, or stored settings.
4. Do not rewrite assessment, relationship, matching, messaging, points, authentication, privacy, or backend engines as part of visual redesign.
5. Major feature destinations receive their own focused screens; do not stack unrelated major features in one long scrolling page.
6. Profile and related account information remain grouped in a coherent profile screen; do not split each profile field into separate screens.
7. Use real photography / high-quality raster imagery as the primary visual medium. Use vector artwork only where a functional UI icon or simple symbol is appropriate.
8. Use one coherent icon family, type scale, spacing system, corner system, color system, and motion language.
9. Preserve accessibility, touch targets, text scaling, loading/error/empty states, and small-screen behavior.
10. No claim of completion until code, build, tests, and navigation regression checks have actually passed.

## Repository baseline discovered

- Native Android app using Kotlin and Jetpack Compose.
- Main UI composition and tab routing are currently concentrated in `app/src/main/java/com/lovematchai/MainActivity.kt`.
- Shared palette, typography, shapes, and reusable UI primitives are in `LoveMatchTheme.kt`.
- Existing top quick-actions include notices, friend requests, notes, inventory, character/profile, sound, and overflow actions.
- Existing bottom navigation varies by legacy theme and exposes Home, assessment, relationship network, help/attendance, reports/profile/benefits depending on theme.
- Existing routes include Home, assessment, compatibility, profile, support, announcements, premium services, admin, guess-other-NBTI, attendance, notes, friend requests, member discovery, settings, romance journal, training tower, romance story, and relationship quest.
- The HomeScreen currently contains world-map/game presentation and must not be treated as the desired Theme 1 visual direction.
- Existing shared data stores, network clients, engines, and feature screens are outside the redesign scope unless a presentation-only adapter is required.

## Theme 1 design direction

Create a premium, editorial, photography-led native app experience:
- Distinctive real-image art direction with consistent lighting, color temperature, subject scale, and crop behavior.
- Sophisticated but restrained palette with strong text contrast.
- Professional, consistent iconography; avoid emoji as primary navigation iconography.
- Clear hierarchy: one primary action per screen, secondary actions grouped.
- Focused feature entry cards on the home screen; each major feature opens its own existing feature screen.
- A single integrated profile screen for avatar, nickname, level, and existing account/profile information.
- Native-feeling bottom navigation and top-level utility access without a horizontal strip of many unrelated actions.
- Purposeful transitions and feedback, reduced-motion support, and polished loading/empty/error states.
- No web landing-page pattern and no long page that lists every major feature vertically.

## Implementation sequence

### Phase A — Audit and foundation
1. Confirm repository baseline and permissions.
2. Inventory current route IDs, menu labels, entry points, and callbacks.
3. Map each existing destination to its new presentation location without changing the destination behavior.
4. Identify all world-map place menu entry points to exclude from Theme 1 UI.
5. Define design tokens: palette, typography, spacing, radii, elevation, icon sizing, motion.
6. Define image sourcing, asset licensing, density, crop, loading, and fallback rules.
7. Define screen classes: home hub, focused feature, integrated profile, utility/inbox, settings.
8. Create navigation and state preservation regression checklist.

### Phase B — New visual shell
9. Implement Theme 1 tokens and components separately from legacy theme styling.
10. Implement new top-level app shell and navigation.
11. Implement new home hub using only existing destinations.
12. Connect existing feature screens through adapters/callbacks.
13. Keep profile information grouped in its existing profile destination.
14. Remove the eight world-map place menus from Theme 1 presentation only.
15. Preserve existing utility actions and route access.
16. Add real-image assets only after source/license and visual consistency checks.

### Phase C — Feature screen presentation
17. Restyle existing feature screens one by one without changing their behavior.
18. Improve information hierarchy, typography, spacing, iconography, and visual feedback.
19. Preserve all existing forms, question flows, result semantics, and actions.
20. Add robust image placeholders and failure handling.

### Phase D — Verification
21. Run unit tests and Android debug build.
22. Verify all existing route destinations and callbacks.
23. Verify profile edits, nickname, avatar, level, preferences, and persisted progress.
24. Verify assessments, reports, relationship flows, messaging, notes, and settings remain functional.
25. Verify Theme 1 contains no world-map place-menu navigation.
26. Verify no new product destination or business rule was introduced.
27. Inspect small-screen layout, text scaling, TalkBack labels, contrast, and touch targets.
28. Record changed files, commit IDs, test results, and known limitations.

## Definition of done

Theme 1 is complete only when the redesigned shell and all in-scope feature presentations are implemented, existing functionality and user data are preserved, the eight world-map place menus are absent from Theme 1 navigation, and the Android build plus regression checks pass. A design mockup or a documentation commit alone is not completion.

## Reporting format

Each progress report must distinguish:
- inspected / planned,
- implemented,
- committed,
- build result,
- test result,
- remaining work.

Never describe planned work as completed work.


## Implementation log — 2026-12-22

### Implemented and committed on `design/theme-1-redesign`
- Added Theme 1 to the administrator theme catalog and the shared theme palette/state.
- Added a server migration allowing the existing theme IDs plus `theme1`; the migration was applied to the connected Supabase project and verified by inspecting the database constraint and function definition.
- Kept the private admin theme-update function restricted from `anon`; the public wrapper remains SECURITY INVOKER and requires authenticated execution.
- Added `Theme1Screens.kt` with a photo-led home hub, consistent Material outlined icon family, compact utility top bar, and five-item bottom navigation.
- Connected Theme 1 home actions and menu entries to existing route IDs; retained legacy home, legacy navigation, and legacy world-map presentation for all other themes.
- Added a focused Theme 1 presentation for ROMANCE GARDEN while preserving its existing discovery, compatibility, and scenario callbacks.
- Changed shared storybook backdrops to a clean Theme 1 surface and restyled the integrated profile overview and supporting profile cards with the signature palette.
- Confirmed the bundled `world_theme1_game_background.jpg` resource exists and is referenced by the new home hero.

- Corrected Theme1ProfileMetric so caller-supplied layout modifiers (including equal-width row sizing) are actually applied.
- Updated the CORE DNA assessment backdrop to use the Theme 1 canvas directly instead of the legacy translucent cream overlay; other themes retain their prior backdrop.

- Added a dedicated Theme 1 CORE DNA entry presentation with four existing relationship-analysis destinations in a balanced card grid; all cards call the original assessment/relationship callbacks and the legacy themes remain unchanged.

- Restyled the Theme 1 CORE DNA question and completion cards to use the dedicated surface and outline tokens, while preserving the original white cards for legacy themes; question wording and answer/report behavior are unchanged.
- Applied Theme 1 palette tokens to the relationship-analysis romantic compatibility hero, profile/friend selection cards, pair-report surface, alignment indicator, and supporting notice cards. Existing friend selection, consent-based report access, scoring, question progress, and callbacks remain unchanged; legacy themes retain their original colors.
- Added a Theme 1 presentation branch to Love Training Tower: warm canvas, forest-green tower hero, coordinated utility/status surfaces, and matching XP progress styling. The four training modes, character selection, XP/affinity progression, quest content, and account-scoped persistence are unchanged; non-Theme 1 keeps the original fantasy palette.
- Improved the Theme 1 profile's contrast on light surfaces: DNA-domain labels, equipped title/appearance text, growth journey card, LOVE DNA summary, and coaching prompt now use readable ink/surface tokens. Profile data, title/appearance selection, growth tracking, and safety settings remain unchanged.
- Corrected Theme 1 border references in the relationship analysis and training tower to use the defined `Theme1Palette.Border` token (the design system does not define an `Outline` token).
- Added a dedicated Theme 1 attendance presentation with the shared canvas, forest-green reward panel, weekly progress row, and restrained accent styling. The existing attendance API call, reward calculation, busy/claimed state, and legacy-theme festival presentation are preserved.
- Added a Theme 1 settings presentation with coordinated preference and account-action cards, accessible text hierarchy, and matching control styling. Sound preference, profile/support/premium callbacks, sign-out action, and the existing legacy settings screen are unchanged.
- Applied the Theme 1 canvas, surface, border, and accent palette to the report inventory, including the collection header, empty state, selectable report cards, selected-report panel, and reward sections. Report discovery, selection, title/appearance claiming, local persistence, and report-opening callbacks are unchanged.

### Still pending
- Restyle the existing feature destinations individually; current feature screens are routed unchanged and have not all received the Theme 1 visual treatment.
- Verify all small-screen, accessibility, loading, empty, and error states.
- Android unit tests and APK build are not yet verified for the current design branch; no successful workflow run was found for the current branch head.
- Do not call Theme 1 complete until those checks pass.


- Applied Theme 1 canvas, surface, muted-surface, accent, and ink tokens to customer support and announcements. Their forms, ticket/message API calls, unread counts, read acknowledgements, and navigation behavior remain unchanged; legacy theme colors remain in place.
