-- Avoid charging another rewarded-ad quota slot when an already-unlocked
-- report receives a delayed or repeated SSV callback.
create or replace function public.grant_professional_report_unlock(
  p_user_id uuid,
  p_report_key text,
  p_relationship_context text,
  p_report_version integer,
  p_ad_transaction_id text
)
returns boolean
language plpgsql
security definer
set search_path = ''
as $function$
declare
  v_existing public.professional_report_unlocks%rowtype;
  v_today date := (pg_catalog.now() at time zone 'Asia/Seoul')::date;
  v_count integer;
begin
  if coalesce(auth.jwt() ->> 'role', '') <> 'service_role' then
    raise exception 'service_role_required';
  end if;

  if p_user_id is null
     or p_report_key is null
     or p_relationship_context is null
     or p_report_key !~ '^[0-9a-f]{64}$'
     or p_relationship_context not in ('core','romantic','friendship','workplace','family')
     or p_report_version is null or p_report_version < 1
     or pg_catalog.length(coalesce(p_ad_transaction_id, '')) < 8 then
    raise exception 'invalid_report_unlock';
  end if;

  if not exists (
    select 1
      from public.profiles p
      join private.country_service_settings c
        on c.country_code = p.country_code
     where p.id = p_user_id
       and c.enabled = true
       and c.ads_enabled = true
       and c.maintenance_mode = false
  ) then
    raise exception 'country_ads_disabled';
  end if;

  perform pg_catalog.pg_advisory_xact_lock(
    pg_catalog.hashtextextended(p_user_id::text || v_today::text, 0)
  );

  select * into v_existing
    from public.professional_report_unlocks
   where ad_transaction_id = p_ad_transaction_id;
  if found then
    if v_existing.user_id <> p_user_id or v_existing.report_key <> p_report_key then
      raise exception 'ad_transaction_already_used';
    end if;
    return true;
  end if;

  -- If this exact report was already unlocked, acknowledge the callback
  -- without consuming another daily ad slot or creating another unlock row.
  select * into v_existing
    from public.professional_report_unlocks
   where user_id = p_user_id
     and report_key = p_report_key;
  if found then
    if v_existing.relationship_context <> p_relationship_context
       or v_existing.report_version <> p_report_version then
      raise exception 'report_unlock_scope_mismatch';
    end if;
    return true;
  end if;

  if exists (
    select 1
      from public.rewarded_ad_events
     where ad_transaction_id = p_ad_transaction_id
  ) then
    raise exception 'ad_transaction_already_used';
  end if;

  select count(*)::integer into v_count
    from public.rewarded_ad_events
   where user_id = p_user_id
     and (created_at at time zone 'Asia/Seoul')::date = v_today;
  if v_count >= 10 then
    raise exception 'daily_ad_limit_reached';
  end if;

  insert into public.rewarded_ad_events(user_id, ad_transaction_id)
  values (p_user_id, p_ad_transaction_id);

  insert into public.professional_report_unlocks(
    user_id, report_key, relationship_context, report_version, ad_transaction_id
  ) values (
    p_user_id, p_report_key, p_relationship_context, p_report_version, p_ad_transaction_id
  )
  on conflict (user_id, report_key) do nothing;

  return true;
end;
$function$;
