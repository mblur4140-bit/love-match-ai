-- LOVE MATCH AI: raise voluntary rewarded-ad point credits to 10 per Korean day.
-- Apply after 20261220_points_and_notes.sql. The Android UI is not the authority:
-- this migration updates the server-enforced quota as well.

create or replace function public.get_point_wallet()
returns table(balance integer, ads_watched_today integer, ads_remaining_today integer)
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_user uuid := auth.uid();
  v_today date := (now() at time zone 'Asia/Seoul')::date;
  v_ads integer;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  insert into public.point_wallets(user_id) values (v_user) on conflict do nothing;
  select count(*)::integer into v_ads
    from public.rewarded_ad_events
   where user_id = v_user and (created_at at time zone 'Asia/Seoul')::date = v_today;
  return query
    select w.balance, v_ads, greatest(0, 10 - v_ads)
      from public.point_wallets w where w.user_id = v_user;
end;
$$;

create or replace function public.grant_rewarded_ad_points(p_user_id uuid, p_ad_transaction_id text)
returns integer
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_today date := (now() at time zone 'Asia/Seoul')::date;
  v_count integer;
  v_balance integer;
begin
  if coalesce(auth.role(), '') <> 'service_role' then
    raise exception 'service_role_required';
  end if;
  if p_user_id is null or length(coalesce(p_ad_transaction_id, '')) < 8 then
    raise exception 'invalid_ad_reward';
  end if;

  perform pg_advisory_xact_lock(hashtextextended(p_user_id::text || v_today::text, 0));
  if exists (select 1 from public.rewarded_ad_events where ad_transaction_id = p_ad_transaction_id) then
    select balance into v_balance from public.point_wallets where user_id = p_user_id;
    return coalesce(v_balance, 0);
  end if;

  select count(*)::integer into v_count from public.rewarded_ad_events
   where user_id = p_user_id and (created_at at time zone 'Asia/Seoul')::date = v_today;
  if v_count >= 10 then raise exception 'daily_ad_limit_reached'; end if;

  insert into public.point_wallets(user_id, balance) values (p_user_id, 0)
    on conflict (user_id) do nothing;
  update public.point_wallets set balance = balance + 20, updated_at = now()
    where user_id = p_user_id returning balance into v_balance;
  insert into public.rewarded_ad_events(user_id, ad_transaction_id)
    values (p_user_id, p_ad_transaction_id);
  insert into public.point_transactions(user_id, delta, reason, idempotency_key, metadata)
    values (p_user_id, 20, 'rewarded_ad', 'ad:' || p_ad_transaction_id,
            jsonb_build_object('source', 'admob_ssv'));
  return v_balance;
end;
$$;

revoke all on function public.grant_rewarded_ad_points(uuid, text) from public, anon, authenticated;
grant execute on function public.grant_rewarded_ad_points(uuid, text) to service_role;
revoke all on function public.get_point_wallet() from public, anon;
grant execute on function public.get_point_wallet() to authenticated;
