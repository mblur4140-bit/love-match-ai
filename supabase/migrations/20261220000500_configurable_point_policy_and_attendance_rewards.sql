create table if not exists private.point_policy_settings (
 singleton boolean primary key default true check(singleton),
 ad_points integer not null default 20 check(ad_points between 0 and 1000),
 ad_daily_limit integer not null default 10 check(ad_daily_limit between 0 and 100),
 attendance_points integer not null default 10 check(attendance_points between 0 and 1000),
 updated_at timestamptz not null default now()
);
insert into private.point_policy_settings(singleton,ad_points,ad_daily_limit,attendance_points)
values(true,20,10,10) on conflict(singleton) do nothing;
alter table private.point_policy_settings enable row level security;
revoke all on private.point_policy_settings from public,anon,authenticated;

create or replace function private.mark_daily_attendance()
returns jsonb language plpgsql security definer set search_path=''
as $$
declare
 v_user uuid:=auth.uid();
 v_date date:=(now() at time zone 'Asia/Seoul')::date;
 v_inserted integer;
 v_reward integer;
 v_balance integer;
begin
 if v_user is null then raise exception 'authentication_required'; end if;
 insert into public.daily_attendance(user_id,attendance_date) values(v_user,v_date) on conflict do nothing;
 get diagnostics v_inserted=row_count;
 if v_inserted=1 then
  select attendance_points into v_reward from private.point_policy_settings where singleton=true;
  v_reward:=coalesce(v_reward,10);
  if v_reward>0 then
   insert into public.point_wallets(user_id,balance) values(v_user,0) on conflict(user_id) do nothing;
   update public.point_wallets set balance=balance+v_reward,updated_at=now() where user_id=v_user returning balance into v_balance;
   insert into public.point_transactions(user_id,delta,reason,idempotency_key,metadata)
   values(v_user,v_reward,'daily_attendance','attendance:'||v_date::text,jsonb_build_object('attendance_date',v_date));
  else
   select balance into v_balance from public.point_wallets where user_id=v_user;
  end if;
 else
  select balance into v_balance from public.point_wallets where user_id=v_user;
  v_reward:=0;
 end if;
 return jsonb_build_object('checked_in',v_inserted=1,'attendance_date',v_date,'points_awarded',case when v_inserted=1 then coalesce(v_reward,0) else 0 end,'balance',coalesce(v_balance,0));
end;
$$;
revoke all on function private.mark_daily_attendance() from public,anon;
grant execute on function private.mark_daily_attendance() to authenticated;

create or replace function private.get_point_wallet()
returns table(balance integer,ads_watched_today integer,ads_remaining_today integer)
language plpgsql security definer set search_path=''
as $$
declare v_user uuid:=auth.uid(); v_today date:=(now() at time zone 'Asia/Seoul')::date; v_ads integer; v_limit integer;
begin
 if v_user is null then raise exception 'authentication_required'; end if;
 insert into public.point_wallets(user_id) values(v_user) on conflict do nothing;
 select count(*)::integer into v_ads from public.rewarded_ad_events where user_id=v_user and (created_at at time zone 'Asia/Seoul')::date=v_today;
 select ad_daily_limit into v_limit from private.point_policy_settings where singleton=true;
 return query select w.balance,v_ads,greatest(0,coalesce(v_limit,10)-v_ads) from public.point_wallets w where w.user_id=v_user;
end;
$$;
revoke all on function private.get_point_wallet() from public,anon;
grant execute on function private.get_point_wallet() to authenticated;

create or replace function public.grant_rewarded_ad_points(p_user_id uuid,p_ad_transaction_id text)
returns integer language plpgsql security definer set search_path='public','auth','private'
as $$
declare
 v_today date:=(now() at time zone 'Asia/Seoul')::date;
 v_count integer;
 v_balance integer;
 v_ad_points integer;
 v_daily_limit integer;
begin
 if coalesce(auth.role(),'')<>'service_role' then raise exception 'service_role_required'; end if;
 if p_user_id is null or length(coalesce(p_ad_transaction_id,''))<8 then raise exception 'invalid_ad_reward'; end if;
 perform pg_advisory_xact_lock(hashtextextended(p_user_id::text||v_today::text,0));
 if exists(select 1 from public.rewarded_ad_events where ad_transaction_id=p_ad_transaction_id) then
  select balance into v_balance from public.point_wallets where user_id=p_user_id;
  return coalesce(v_balance,0);
 end if;
 select ad_points,ad_daily_limit into v_ad_points,v_daily_limit from private.point_policy_settings where singleton=true;
 v_ad_points:=coalesce(v_ad_points,20); v_daily_limit:=coalesce(v_daily_limit,10);
 select count(*)::integer into v_count from public.rewarded_ad_events where user_id=p_user_id and (created_at at time zone 'Asia/Seoul')::date=v_today;
 if v_count>=v_daily_limit then raise exception 'daily_ad_limit_reached'; end if;
 insert into public.point_wallets(user_id,balance) values(p_user_id,0) on conflict(user_id) do nothing;
 update public.point_wallets set balance=balance+v_ad_points,updated_at=now() where user_id=p_user_id returning balance into v_balance;
 insert into public.rewarded_ad_events(user_id,ad_transaction_id,points_awarded) values(p_user_id,p_ad_transaction_id,v_ad_points);
 insert into public.point_transactions(user_id,delta,reason,idempotency_key,metadata)
 values(p_user_id,v_ad_points,'rewarded_ad','ad:'||p_ad_transaction_id,jsonb_build_object('source','admob_ssv'));
 return v_balance;
end;
$$;
revoke all on function public.grant_rewarded_ad_points(uuid,text) from public,anon,authenticated;
grant execute on function public.grant_rewarded_ad_points(uuid,text) to service_role;

create or replace function private.admin_get_point_policy()
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 return (select to_jsonb(s)-'singleton' from private.point_policy_settings s where singleton=true);
end;
$$;
revoke all on function private.admin_get_point_policy() from public,anon;
grant execute on function private.admin_get_point_policy() to authenticated;

create or replace function private.admin_update_point_policy(p_ad_points integer,p_ad_daily_limit integer,p_attendance_points integer)
returns boolean language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 if p_ad_points not between 0 and 1000 or p_ad_daily_limit not between 0 and 100 or p_attendance_points not between 0 and 1000 then
  raise exception 'invalid_point_policy';
 end if;
 update private.point_policy_settings set ad_points=p_ad_points,ad_daily_limit=p_ad_daily_limit,attendance_points=p_attendance_points,updated_at=now() where singleton=true;
 insert into private.admin_audit_logs(actor_id,action,details) values(auth.uid(),'point_policy_updated',jsonb_build_object('ad_points',p_ad_points,'ad_daily_limit',p_ad_daily_limit,'attendance_points',p_attendance_points));
 return true;
end;
$$;
revoke all on function private.admin_update_point_policy(integer,integer,integer) from public,anon;
grant execute on function private.admin_update_point_policy(integer,integer,integer) to authenticated;

create or replace function public.admin_get_point_policy()
returns jsonb language sql security invoker set search_path='' as $$ select private.admin_get_point_policy(); $$;
create or replace function public.admin_update_point_policy(p_ad_points integer,p_ad_daily_limit integer,p_attendance_points integer)
returns boolean language sql security invoker set search_path='' as $$ select private.admin_update_point_policy(p_ad_points,p_ad_daily_limit,p_attendance_points); $$;
revoke all on function public.admin_get_point_policy() from public,anon;
revoke all on function public.admin_update_point_policy(integer,integer,integer) from public,anon;
grant execute on function public.admin_get_point_policy() to authenticated;
grant execute on function public.admin_update_point_policy(integer,integer,integer) to authenticated;