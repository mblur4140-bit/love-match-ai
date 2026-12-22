# Theme System V2 Architecture

## Goal

Replace the current fixed, code-defined theme selector with a server-managed theme catalog and a single runtime theme configuration. Keep feature navigation, assessment engines, member data, relationship data, and existing business rules independent from presentation.

## Current implementation findings

- Android now has an immutable `ThemeVisualRegistry` that stores a theme's palette, design tokens, shape style, navigation style, and shell policy as one definition.
- The app's local built-in default is `theme1`. `LoveMatchTheme(themeId)` resolves the requested ID to its own visual definition; unknown or removed IDs fall back to Theme 1.
- Theme 1 has its own signature palette and its own typography, spacing, and corner-token instance. The legacy forest definition remains a separate compatibility entry.
- `MainActivity` uses the Theme 1 editorial-shell branch, Theme 1 brand label, and a theme-aware backdrop boundary. Theme 1 uses the bundled `world_theme1_game_background.jpg`; the non-Theme-1 fallback uses a separate legacy canvas.
- `ThemeLayoutRegistry` remains a separate immutable registry for top bar, bottom navigation, and backdrop renderers. Theme-specific custom renderers are not yet registered; existing fallback slots continue to render the current shell.
- Theme 1 presentation is only partially migrated. Several existing destinations have Theme 1 branches, but not every feature destination has received its final visual treatment. The current branch does not contain a separate `Theme1Screens.kt`; some Theme 1 presentation branches remain inline in `MainActivity.kt`.
- The Supabase catalog still contains nine published themes. The live project has been switched to `theme1` as both the active theme and the protected fallback. The other eight catalog entries remain present and have not been deleted.
- The `theme-assets` bucket currently has no objects and all catalog asset counts are zero. Theme 1's current background is bundled in the Android APK, so server-side theme deletion does not remove that bundled resource.
- Server deletion is scoped to `themes/{themeId}/` and blocks deletion of the active or fallback theme. Theme 1 is now protected by both checks; no deletion operation has been run.
- The Android client currently defaults locally to Theme 1; it does not yet fetch and apply the server-selected theme package dynamically at runtime.

## Theme isolation contract (implemented baseline)

Every theme is a self-contained design package. The runtime contract is represented by
`ThemeDefinition` and is immutable after parsing:

- identity and revision: `id`, `version`, and schema version at the server boundary
- palette: primary/secondary, text, background, surfaces, outlines, semantic states
- presentation: shell family, shape language, motion policy, navigation treatment
- typography: display, headline, title, body, supporting, and label scales
- spacing: base unit, screen inset, section rhythm, and card inset
- corners: control, card, feature, and hero radii
- assets: role-to-object map scoped to `themes/{themeId}/...`

The client parses and validates the complete package before publishing it through a
single state assignment. It must never mutate individual theme fields in place. A
theme switch therefore cannot expose a mixed frame containing one theme's colors and
another theme's assets or shape values.

Isolation rules:
1. A theme may only reference assets inside its own `themes/{id}/` namespace.
2. Editing a theme writes only that theme's catalog row and asset namespace.
3. Deleting a theme removes only its catalog metadata and its own Storage objects.
4. The active runtime uses a snapshot; admin editing buffers are separate from it until
   the server accepts and returns the updated package.
5. Screens depend on semantic design tokens and shared components, never on a theme ID.
6. Unknown token values are clamped or ignored and fall back to safe defaults; malformed
   theme data must not crash the app or partially replace the active snapshot.
7. Feature routes, relationship/assessment logic, member records, and progression are
   outside the theme package and are never modified by theme operations.

Typography now supports per-theme system font families (`sans`, `serif`, `monospace`, `cursive`) in addition to per-scale sizes. Material typography and shape tokens are generated from the active package; shape radii use the theme's control/card/feature/hero values unless a deliberately pixel or square shape language is selected.

Screen asset roles currently consumed by the app include `home_background` and `screen_background`. The home feature card and relationship/romance story surfaces resolve these from the active theme's own Storage namespace. A custom theme with no uploaded artwork does not inherit another theme's bundled artwork.

The full token contract is extensible by schema version. New fields must be optional with
safe defaults until all clients understand them. Asset replacement should use immutable
versioned object paths so cached images from an earlier revision cannot bleed into a new
theme revision. Theme previews must render in an isolated preview composition rather
than temporarily mutating the app's active theme state.

## V2 architecture

### 1. One theme source of truth

Use one validated `ThemeSpec` / `ThemeTokens` model as the runtime input. The active theme is loaded from the server catalog and selected by the existing global runtime setting. Compose screens read the same immutable theme snapshot; no leaf composable reads a second global theme ID.

Theme identity is a stable server-generated ID. Display name, description, palette, typography scale, shape scale, surface treatments, background treatment, and asset manifest are configuration data, not hardcoded admin-card definitions.

### 2. Server-managed catalog

Create a private theme catalog with:
- stable theme ID and unique slug
- display name and description
- version and schema version
- validated JSONB design tokens
- lifecycle state (draft, published, deleting)
- built-in marker and audit timestamps

Create a theme asset manifest linked to the theme ID:
- stable asset ID
- role (home background, screen background, logo, icon, decorative layer, thumbnail)
- Storage object path
- content type, size, dimensions, checksum, and creation timestamp

Seed the current nine themes so the current global selection remains valid during migration. Existing theme IDs and their visual definitions are retained as migration seeds, not silently discarded.

### 3. Theme assets in Supabase Storage

Create a dedicated public-read `theme-assets` bucket for app presentation assets. Upload and delete operations are performed only by an authenticated server-side Edge Function after verifying the caller's admin role. The Android client never receives a service-role key.

Existing bundled drawable assets remain in the APK until a later release removes their references. New and replacement theme assets are uploaded to the dedicated bucket and referenced by manifest paths.

### 4. Safe deletion lifecycle

Deletion is a server workflow, not a client-side hide operation:
1. Admin selects Delete; UI displays the theme name and asset count and requires an explicit confirmation.
2. Server rejects deletion of the active theme and any protected fallback theme.
3. Server marks the theme as `deleting`, preventing selection or new uploads.
4. Server enumerates only that theme's manifest paths and deletes those objects through the Storage API. It never deletes objects by broad prefix alone and never deletes an asset referenced by another theme.
5. Server removes the asset manifest and catalog row, writes an admin audit record, and returns the deletion result.
6. If Storage deletion fails, the theme remains in a retryable `deleting` state; the catalog row is not falsely reported as deleted.

Before deleting an active theme, the admin must apply another published theme. Existing member data and progression are never part of the theme deletion cascade.

### 5. Admin console

Replace the hardcoded theme card list with a catalog-driven manager:
- list/search themes and show draft/published/deleting status
- create and edit a theme's metadata and design tokens
- upload, preview, replace, and remove individual theme assets
- preview the theme before global publication
- publish/apply a selected theme globally
- delete with a confirmation summary and server-side result
- refresh from the server after every mutation

### 6. Compatibility and rollout

- Keep the current global theme behavior until the catalog-backed runtime is ready.
- Seed the current nine themes and preserve the current selected ID.
- Add a compatibility adapter for legacy theme IDs while screens migrate to shared tokens.
- Remove duplicated Theme 1 palette values by sourcing them from the same theme token model.
- Migrate theme-specific hardcoded colors and backgrounds in stages; do not alter feature routes or business logic.
- Keep a safe published fallback theme that cannot be deleted.
- Do not remove bundled drawable files until all references are migrated and an APK build verifies they are unused.

## Acceptance checks

- Every published theme has a valid token document and required assets.
- Unknown, missing, draft, or deleting theme IDs resolve safely to the published fallback.
- All screens in one composition use the same theme snapshot.
- Admin create/edit/publish/delete operations persist on the server and are reloaded from the catalog.
- Deleting a theme removes its own Storage objects and metadata, but leaves shared assets and all non-theme data untouched.
- The active and fallback themes cannot be deleted.
- Existing global theme synchronization still works across signed-in clients.
- Android unit tests and a fresh debug APK build pass before release.
