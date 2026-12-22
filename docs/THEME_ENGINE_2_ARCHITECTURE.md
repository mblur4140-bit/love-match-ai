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


## Phase 2 — declarative screen composition (Android)

The administrator can set `design_tokens.structure` in a package. Existing packages without this object continue using the original layout. The following two visual layouts use exactly the same host-owned action slots and callbacks:

```json
{
  "structure": {
    "header": "stacked",
    "navigation": "grid",
    "home_order": ["title", "attendance", "profile", "world", "premium"],
    "home_spacing": 6,
    "home_padding": 8,
    "backdrop_effect": "none"
  }
}
```

- `header`: `inline` or `stacked`. Brand, shortcuts, sound control and menu remain reachable. Optional `header_title`, `header_subtitle`, and `header_symbol` change the theme identity; use a package logo for an image.
- `navigation`: `horizontal` or `grid`. All five existing navigation destinations retain their IDs and original logical order.
- `home_order`: a permutation of `profile`, `title`, `world`, `attendance`, `premium`. The world remains interactive, and premium is still conditional on the existing feature gate.
- `home_spacing`: 0–16dp; `home_padding`: 0–24dp.
- `backdrop_effect`: `default` (built-in fireflies for Theme 1 only), `none`, or `fireflies`. Looping `motion.backdrop_drift` and `motion.backdrop_shimmer` can supply durations.
- `assets.logo`, `assets.home_background`, `assets.screen_background`, and scene/layout background image references are rendered from the current package's own storage namespace. An absent background uses the active palette, except for the bundled Theme 1 startup fallback.

On shorter displays, the header and navigation use compact single-row fallbacks. Scene/layout background keys can target the stable host screen keys (`assessment`, `compatibility`, `profile`, `training`, etc.) as well as `home`.

The admin editor offers world and dashboard layout presets, plus direct JSON editing. A malformed structure or unsafe asset reference is rejected before preview/publication in the Android editor. An invalid catalog response cannot partially replace the user's last valid theme. Global theme selection and existing permission checks are unchanged.

This is a host-slot composition surface, not arbitrary executable UI. Assessment, reports, relationship screens, and other internal feature layouts still require additional host-slot integration. Audio references are validated but not yet played by the package runtime. The server accepts the existing declarative JSON field; server-side schema validation and a visual drag-and-drop builder are follow-up work. New structure fields require clients with this Android renderer.


## Administrator theme lifecycle
The editor supports creating a new server draft, saving or publishing it, and activating only published themes. Images can be uploaded into a non-active theme using the server's scoped signed upload endpoint, with a 15 MiB cap and image MIME allowlist. The currently active/fallback theme cannot be deleted; deletion of another theme uses the server's two-phase storage cleanup endpoint and requires explicit confirmation. Image uploads are disabled for the active theme because asset registration is immediately visible to catalog readers. Individual asset deletion and arbitrary named asset roles still require separate server-side lifecycle work.
