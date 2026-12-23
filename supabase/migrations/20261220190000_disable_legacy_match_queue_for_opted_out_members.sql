update public.match_preferences mp
set enabled = false, updated_at = now()
from public.profiles p
where p.id = mp.user_id
  and coalesce(p.seeking_romantic, false) = false
  and mp.enabled = true;

comment on column public.profiles.seeking_romantic is
  'Explicit member opt-in for romantic discovery. False excludes the member from romantic discovery and disables automatic match queue preferences.';