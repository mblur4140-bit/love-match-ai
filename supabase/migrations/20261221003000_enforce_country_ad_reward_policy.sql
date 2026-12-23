create or replace function public.grant_rewarded_ad_points(p_user_id uuid, p_ad_transaction_id text)
returns integer
language plpgsql
security definer
set search_path to 'public', 'auth', 'private'
as $function$
declare
 v_today date := (now() at time zone 'Asia/Seoul')::date;
 v_count integer;
 v_balance integer;
 v_ad_points integer;
 v_daily_limit integer;
begin
 if coalesce(auth.role(),'') <> 'service_role' then raise exception 'service_role_required'; end if;
 if p_user_id is null or length(coalesce(p_ad_transaction_id,'')) < 8 then raise exception 'invalid_ad_reward'; end if;
 if not exists (
   select 1 from public.profiles p
   join private.country_service_settings c on c.country_code = p.country_code
   where p.id = p_user_id and c.enabled = true and c.ads_enabled = true and c.maintenance_mode = false
 ) then raise exception 'country_ads_disabled'; end if;
 perform pg_advisory_xact_lock(hashtextextended(p_user_id::text || v_today::text, 0));
 if exists(select 1 from public.rewarded_ad_events where ad_transaction_id = p_ad_transaction_id) then
   select balance into v_balance from public.point_wallets where user_id = p_user_id;
   return coalesce(v_balance, 0);
 end if;
 select ad_points, ad_daily_limit into v_ad_points, v_daily_limit from private.point_policy_settings where singleton = true;
 v_ad_points := coalesce(v_ad_points, 20);
 v_daily_limit := coalesce(v_daily_limit, 10);
 select count(*)::integer into v_count from public.rewarded_ad_events
 where user_id = p_user_id and (created_at at time zone 'Asia/Seoul')::date = v_today;
 if v_count >= v_daily_limit then raise exception 'daily_ad_limit_reached'; end if;
 insert into public.point_wallets(user_id, balance) values(p_user_id, 0) on conflict(user_id) do nothing;
 update public.point_wallets set balance = balance + v_ad_points, updated_at = now()
 where user_id = p_user_id returning balance into v_balance;
 insert into public.rewarded_ad_events(user_id, ad_transaction_id, points_awarded)
 values(p_user_id, p_ad_transaction_id, v_ad_points);
 insert into public.point_transactions(user_id, delta, reason, idempotency_key, metadata)
 values(p_user_id, v_ad_points, 'rewarded_ad', 'ad:' || p_ad_transaction_id, jsonb_build_object('source', 'admob_ssv'));
 return v_balance;
end;
$function$;
