# Theme Engine 2.0 — package boundary

## Purpose
A theme package controls presentation only. It may replace the visual composition of a screen, but it must never own or alter feature routes, question/analysis engines, user data, authorization, persistence, or business callbacks.

## Package surface
Each package is independently versioned and owns:
- design tokens: palette, typography, spacing, shapes, and effects;
- assets: images, icons, illustrations, backgrounds, and fonts;
- layouts: per-screen presentation references;
- components: theme-specific visual component variants;
- motion: transitions, entrance/exit choreography, and loops;
- audio: ambience and interaction sound references (MP3, OGG, WAV, M4A/MP4, AAC);
- scenes: layered world/map compositions that combine layouts, assets, effects, motion, and audio.

The Android runtime parses the administrator-published manifest into a validated package, registers it in a copy-on-write catalog, and exposes typed lookups for assets, layouts, components, motion, audio, and scenes. References are validated against the package's own assets and components. Audio must reference an audio MIME type. The package format is declarative data only; remote executable code and arbitrary scripts are not supported.

The package registry uses immutable copy-on-write snapshots. Replacing or deleting package A cannot mutate package B. Asset paths are constrained to `themes/<theme-id>/...` and reject path traversal. The server asset catalog now permits theme-owned audio media with an explicit audio role and MIME allowlist.

## Runtime ownership
- The administrator-selected server theme remains the only global source of truth.
- Theme 1 remains the initial and missing-package fallback.
- Regular users cannot choose or override a theme.
- Runtime screens resolve theme presentation slots while the existing app owns navigation destinations, state, feature callbacks, and data.
- A missing visual slot falls back to the existing screen implementation rather than removing functionality.

## Rollout sequence
1. Package schema and isolation tests (this phase).
2. Resolve package manifests and assets from the server catalog.
3. Apply tokens and per-screen layouts through the existing renderer boundary.
4. Add preview/draft/publish/rollback workflows to the admin console.
5. Add asset validation, caching, accessibility checks, and package-level visual regression tests.

## Non-goals
No feature/menu relocation, feature deletion, replacement of the unified question/analysis engine, or user-specific theme preference.
