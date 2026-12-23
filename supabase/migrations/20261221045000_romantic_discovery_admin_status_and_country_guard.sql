-- Keep romantic opt-in guarded when a profile changes its country, too.
drop trigger if exists profiles_require_adult_for_romantic_opt_in on public.profiles;
create trigger profiles_require_adult_for_romantic_opt_in
before insert or update of seeking_romantic, country_code on public.profiles
for each row execute function private.prevent_underage_romantic_opt_in();

-- Admin screens need the global switch, not the current administrator's member eligibility.
create or replace function private.admin_get_romantic_discovery_enabled()
returns boolean language plpgsql stable security definer set search_path = ''
as $$
begin
  perform private.require_admin(array['super_admin','operations_admin']);
  return coalesce((select enabled from private.app_feature_settings where feature_key='romantic_discovery'),false);
end;
$$;
revoke all on function private.admin_get_romantic_discovery_enabled() from public, anon, authenticated;
grant execute on function private.admin_get_romantic_discovery_enabled() to authenticated;

create or replace function public.admin_get_romantic_discovery_enabled()
returns boolean language sql stable set search_path = ''
as $$ select private.admin_get_romantic_discovery_enabled(); $$;
revoke all on function public.admin_get_romantic_discovery_enabled() from public, anon;
grant execute on function public.admin_get_romantic_discovery_enabled() to authenticated;

notify pgrst, 'reload schema';
