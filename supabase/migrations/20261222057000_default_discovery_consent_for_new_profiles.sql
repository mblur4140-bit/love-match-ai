-- New profile rows start with discovery consent enabled as requested.
-- Existing members remain opted out; only future inserts use the new default.
alter table public.profiles
  alter column allow_discovery set default true;

comment on column public.profiles.allow_discovery is
  'Explicit opt-in for romantic discovery. Existing accounts stay opted out unless they enable it; new accounts default to enabled.';

