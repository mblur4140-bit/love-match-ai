-- Keep the automatic match queue synchronized with the member's discovery consent.
CREATE OR REPLACE FUNCTION private.get_my_match_preferences()
 RETURNS TABLE(enabled boolean, minimum_score integer, minimum_core_level integer, minimum_love_level integer)
 LANGUAGE sql
 STABLE SECURITY DEFINER
 SET search_path TO ''
AS $function$
  select coalesce(mp.enabled,false) and private.is_romantic_discovery_enabled()
      and coalesce(p.seeking_romantic,false) and coalesce(p.allow_discovery,false),
    coalesce(mp.minimum_score,80),
    coalesce(mp.minimum_core_level,1),
    coalesce(mp.minimum_love_level,1)
  from (select auth.uid() user_id) me
  left join public.profiles p on p.id=me.user_id
  left join public.match_preferences mp on mp.user_id=me.user_id
  where me.user_id is not null;
$function$
;

CREATE OR REPLACE FUNCTION private.set_my_match_preferences(p_enabled boolean, p_minimum_score integer DEFAULT 80, p_minimum_core_level integer DEFAULT 1, p_minimum_love_level integer DEFAULT 1)
 RETURNS void
 LANGUAGE plpgsql
 SECURITY DEFINER
 SET search_path TO ''
AS $function$
declare
  v_user uuid := auth.uid();
  v_seeking boolean := false;
  v_allow_discovery boolean := false;
  v_country_discovery_enabled boolean := false;
begin
  if v_user is null then raise exception 'authentication_required'; end if;

  select coalesce(p.seeking_romantic,false), coalesce(p.allow_discovery,false)
    into v_seeking, v_allow_discovery
  from public.profiles p where p.id=v_user;

  if coalesce(p_enabled,false) and not v_allow_discovery then
    raise exception 'discovery_consent_required';
  end if;

  v_country_discovery_enabled := private.is_romantic_discovery_enabled();

  insert into public.match_preferences(user_id, enabled, minimum_score, minimum_core_level, minimum_love_level)
  values (v_user, coalesce(p_enabled,false) and v_seeking and v_allow_discovery and v_country_discovery_enabled,
    greatest(60,least(coalesce(p_minimum_score,80),100)),
    greatest(1,least(coalesce(p_minimum_core_level,1),3)),
    greatest(1,least(coalesce(p_minimum_love_level,1),3)))
  on conflict(user_id) do update set
    enabled = excluded.enabled,
    minimum_score = excluded.minimum_score,
    minimum_core_level = excluded.minimum_core_level,
    minimum_love_level = excluded.minimum_love_level,
    updated_at = now();
end;
$function$
;

create or replace function private.disable_romantic_queue_when_discovery_opted_out()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if new.allow_discovery is false then
    update public.match_preferences
      set enabled = false, updated_at = now()
      where user_id = new.id and enabled is true;
  end if;
  return new;
end;
$$;

revoke all on function private.disable_romantic_queue_when_discovery_opted_out() from public, anon;
drop trigger if exists profiles_disable_romantic_queue_on_discovery_opt_out on public.profiles;
create trigger profiles_disable_romantic_queue_on_discovery_opt_out
after update of allow_discovery on public.profiles
for each row
when (old.allow_discovery is distinct from new.allow_discovery and new.allow_discovery is false)
execute function private.disable_romantic_queue_when_discovery_opted_out();

notify pgrst, 'reload schema';
