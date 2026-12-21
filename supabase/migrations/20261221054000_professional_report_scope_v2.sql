-- Clean pre-release report scope contract: distinguish neutral assessment scope
-- from relationship context. No report unlock records are expected before launch.
alter table public.professional_report_unlocks
  rename column relationship_context to report_scope;

alter table public.professional_report_unlocks
  drop constraint if exists professional_report_unlocks_relationship_context_check;

alter table public.professional_report_unlocks
  add constraint professional_report_unlocks_report_scope_check
  check (report_scope in ('core','romantic','friendship','workplace','family'));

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
set search_path to ''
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
      join private.country_service_settings c on c.country_code = p.country_code
     where p.id = p_user_id and c.enabled = true
       and c.ads_enabled = true and c.maintenance_mode = false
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
    if v_existing.user_id <> p_user_id
       or v_existing.report_key <> p_report_key
       or v_existing.report_scope <> p_relationship_context
       or v_existing.report_version <> p_report_version then
      raise exception 'ad_transaction_already_used';
    end if;
    return true;
  end if;

  if exists (
    select 1 from public.rewarded_ad_events
     where ad_transaction_id = p_ad_transaction_id
  ) then
    raise exception 'ad_transaction_already_used';
  end if;

  select count(*)::integer into v_count
    from public.rewarded_ad_events
   where user_id = p_user_id
     and (created_at at time zone 'Asia/Seoul')::date = v_today;
  if v_count >= 10 then raise exception 'daily_ad_limit_reached'; end if;

  insert into public.rewarded_ad_events(user_id, ad_transaction_id, points_awarded)
  values (p_user_id, p_ad_transaction_id, 0);

  insert into public.professional_report_unlocks(
    user_id, report_key, report_scope, report_version, ad_transaction_id
  ) values (
    p_user_id, p_report_key, p_relationship_context, p_report_version, p_ad_transaction_id
  ) on conflict (user_id, report_key) do nothing;

  return true;
end;
$function$;

create or replace function public.grant_rewarded_ad_points(
  p_user_id uuid,
  p_ad_transaction_id text
)
returns integer
language plpgsql
security definer
set search_path to ''
as $function$
declare
  v_today date := (pg_catalog.now() at time zone 'Asia/Seoul')::date;
  v_count integer;
  v_balance integer;
  v_ad_points integer;
  v_daily_limit integer;
  v_existing_user uuid;
  v_existing_points integer;
begin
  if coalesce(auth.jwt() ->> 'role', '') <> 'service_role' then
    raise exception 'service_role_required';
  end if;
  if p_user_id is null or pg_catalog.length(coalesce(p_ad_transaction_id,'')) < 8 then
    raise exception 'invalid_ad_reward';
  end if;

  if not exists (
    select 1 from public.profiles p
    join private.country_service_settings c on c.country_code = p.country_code
    where p.id = p_user_id and c.enabled = true
      and c.ads_enabled = true and c.maintenance_mode = false
  ) then
    raise exception 'country_ads_disabled';
  end if;

  perform pg_catalog.pg_advisory_xact_lock(
    pg_catalog.hashtextextended(p_user_id::text || v_today::text, 0)
  );

  select e.user_id, e.points_awarded into v_existing_user, v_existing_points
    from public.rewarded_ad_events e
   where e.ad_transaction_id = p_ad_transaction_id;

  if found then
    if v_existing_user <> p_user_id or coalesce(v_existing_points,0) <= 0
       or exists(select 1 from public.professional_report_unlocks u
                  where u.ad_transaction_id = p_ad_transaction_id) then
      raise exception 'ad_transaction_already_used';
    end if;
    select w.balance into v_balance
      from public.point_wallets w where w.user_id = p_user_id;
    return coalesce(v_balance, 0);
  end if;

  select s.ad_points, s.ad_daily_limit into v_ad_points, v_daily_limit
    from private.point_policy_settings s where s.singleton = true;
  v_ad_points := coalesce(v_ad_points, 20);
  v_daily_limit := coalesce(v_daily_limit, 10);

  select count(*)::integer into v_count from public.rewarded_ad_events e
   where e.user_id = p_user_id
     and (e.created_at at time zone 'Asia/Seoul')::date = v_today;
  if v_count >= v_daily_limit then raise exception 'daily_ad_limit_reached'; end if;

  insert into public.point_wallets(user_id, balance) values(p_user_id, 0)
  on conflict(user_id) do nothing;
  update public.point_wallets
     set balance = balance + v_ad_points, updated_at = pg_catalog.now()
   where user_id = p_user_id returning balance into v_balance;

  insert into public.rewarded_ad_events(user_id, ad_transaction_id, points_awarded)
  values(p_user_id, p_ad_transaction_id, v_ad_points);
  insert into public.point_transactions(user_id, delta, reason, idempotency_key, metadata)
  values(p_user_id, v_ad_points, 'rewarded_ad', 'ad:' || p_ad_transaction_id,
         pg_catalog.jsonb_build_object('source', 'admob_ssv'));
  return v_balance;
end;
$function$;
