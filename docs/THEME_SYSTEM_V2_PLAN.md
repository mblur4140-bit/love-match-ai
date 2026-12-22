# Theme System V2 Architecture

## Goal

Replace the current fixed, code-defined theme selector with a server-managed theme catalog and a single runtime theme configuration. Keep feature navigation, assessment engines, member data, relationship data, and existing business rules independent from presentation.

## Current implementation findings

- The Android client defines nine theme IDs and their palettes in `LoveMatchTheme.kt`.
- Theme 1 has a second, partially duplicated token set in `Theme1DesignSystem.kt`.
- `MainActivity` keeps a local `selectedWorldTheme` state while `WorldThemeState.selectedId` is maintained separately. Both are synchronized manually.
- `AdminCenterScreen` hardcodes nine `WorldThemeOption` cards and can only apply one global theme. It cannot create, edit, or delete themes.
- Supabase stores one global `world_theme_id` in `private.app_runtime_settings`; a database CHECK constraint enumerates the nine IDs.
- The only existing Storage bucket is `profile-photos`. Current world/theme illustrations are bundled in the Android APK under drawable resources, not stored in Supabase Storage. Therefore deleting a current theme cannot physically delete those already-bundled APK assets from the server: they are not server objects.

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
