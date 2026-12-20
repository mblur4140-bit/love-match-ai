-- Expose only the minimum information required by the unauthenticated signup
-- screen. Disabled markets and internal ad/paid/romantic switches stay private.
create or replace function public.get_country_service_status(p_country_code text)
returns jsonb
language sql
stable
security definer
set search_path = ''
as $$
  select jsonb_build_object(
    'country_code', s.country_code,
    'enabled', s.enabled,
    'signup_enabled', s.signup_enabled,
    'maintenance_mode', s.maintenance_mode
  )
  from private.country_service_settings s
  where s.country_code = upper(coalesce(p_country_code, ''))
    and s.enabled = true
    and s.signup_enabled = true
    and s.maintenance_mode = false
  limit 1;
$$;

revoke all on function public.get_country_service_status(text) from public;
grant execute on function public.get_country_service_status(text) to anon, authenticated;
