create table if not exists private.admin_roles (
    user_id uuid primary key references auth.users(id) on delete cascade,
    role text not null check (role in ('super_admin','operations_admin','moderator')),
    created_at timestamptz not null default now(),
    created_by uuid references auth.users(id)
);
create table if not exists private.admin_audit_logs (
    id uuid primary key default gen_random_uuid(),
    actor_id uuid not null references auth.users(id),
    action text not null,
    target_user_id uuid,
    details jsonb not null default '{}'::jsonb,
    created_at timestamptz not null default now()
);
create table if not exists public.daily_attendance (
    user_id uuid not null references auth.users(id) on delete cascade,
    attendance_date date not null default ((now() at time zone 'Asia/Seoul')::date),
    created_at timestamptz not null default now(),
    primary key(user_id, attendance_date)
);
alter table private.admin_roles enable row level security;
alter table private.admin_audit_logs enable row level security;
alter table public.daily_attendance enable row level security;
revoke all on private.admin_roles, private.admin_audit_logs from public, anon, authenticated;
revoke all on public.daily_attendance from anon, authenticated;
create policy "members can read own attendance" on public.daily_attendance for select to authenticated using (user_id = (select auth.uid()));
create or replace function private.current_admin_role() returns text language sql stable security definer set search_path='' as $$ select r.role from private.admin_roles r where r.user_id=(select auth.uid()) limit 1; $$;
revoke all on function private.current_admin_role() from public, anon;
grant execute on function private.current_admin_role() to authenticated;
create or replace function private.require_admin(p_roles text[] default array['super_admin','operations_admin','moderator']) returns text language plpgsql stable security definer set search_path='' as $$
declare v_role text;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 select r.role into v_role from private.admin_roles r where r.user_id=auth.uid();
 if v_role is null or not (v_role = any(p_roles)) then raise exception 'admin_permission_denied'; end if;
 return v_role;
end; $$;
revoke all on function private.require_admin(text[]) from public, anon;
grant execute on function private.require_admin(text[]) to authenticated;
create or replace function private.mark_daily_attendance() returns jsonb language plpgsql security definer set search_path='' as $$
declare v_date date := (now() at time zone 'Asia/Seoul')::date; v_inserted integer;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 insert into public.daily_attendance(user_id,attendance_date) values(auth.uid(),v_date) on conflict do nothing;
 get diagnostics v_inserted = row_count;
 return jsonb_build_object('checked_in',v_inserted=1,'attendance_date',v_date);
end; $$;
revoke all on function private.mark_daily_attendance() from public, anon;
grant execute on function private.mark_daily_attendance() to authenticated;
create or replace function private.admin_dashboard_stats() returns jsonb language plpgsql security definer set search_path='' as $$
declare v_role text; v_today date := (now() at time zone 'Asia/Seoul')::date;
begin
 v_role := private.require_admin();
 return jsonb_build_object('total_members',(select count(*) from auth.users),'today_signups',(select count(*) from auth.users where (created_at at time zone 'Asia/Seoul')::date=v_today),'active_24h',(select count(*) from auth.users where last_sign_in_at >= now()-interval '24 hours'),'today_attendance',(select count(*) from public.daily_attendance where attendance_date=v_today),'pending_reports',(select count(*) from public.member_reports where status='pending'),'total_points',(select coalesce(sum(balance),0) from public.point_wallets),'admin_role',v_role);
end; $$;
revoke all on function private.admin_dashboard_stats() from public, anon;
grant execute on function private.admin_dashboard_stats() to authenticated;
create or replace function private.admin_search_members(p_query text default '', p_limit integer default 50) returns jsonb language plpgsql security definer set search_path='' as $$
declare v_role text;
begin
 v_role := private.require_admin(array['super_admin','operations_admin']);
 return coalesce((select jsonb_agg(to_jsonb(x) order by x.created_at desc) from (
  select u.id,u.email,u.created_at,u.last_sign_in_at,coalesce(p.nickname,'') nickname,coalesce(w.balance,0) point_balance,u.email_confirmed_at is not null email_verified
  from auth.users u left join public.profiles p on p.id=u.id left join public.point_wallets w on w.user_id=u.id
  where coalesce(p.nickname,'') ilike '%'||left(coalesce(p_query,''),80)||'%' or coalesce(u.email,'') ilike '%'||left(coalesce(p_query,''),80)||'%' or u.id::text=p_query
  order by u.created_at desc limit greatest(1,least(coalesce(p_limit,50),100))
 ) x),'[]'::jsonb);
end; $$;
revoke all on function private.admin_search_members(text,integer) from public, anon;
grant execute on function private.admin_search_members(text,integer) to authenticated;
create or replace function private.admin_list_reports(p_status text default 'pending') returns jsonb language plpgsql security definer set search_path='' as $$
declare v_role text;
begin
 v_role := private.require_admin(array['super_admin','moderator']);
 return coalesce((select jsonb_agg(to_jsonb(x) order by x.created_at desc) from (
  select r.id,r.reporter_id,r.reported_member_id,r.thread_id,r.reason,r.details,r.status,r.created_at,coalesce(pr.nickname,'') reporter_nickname,coalesce(pt.nickname,'') reported_nickname
  from public.member_reports r left join public.profiles pr on pr.id=r.reporter_id left join public.profiles pt on pt.id=r.reported_member_id
  where p_status='all' or r.status=p_status order by r.created_at desc limit 200
 ) x),'[]'::jsonb);
end; $$;
revoke all on function private.admin_list_reports(text) from public, anon;
grant execute on function private.admin_list_reports(text) to authenticated;
create or replace function private.admin_resolve_report(p_report_id uuid,p_status text,p_admin_note text default '') returns boolean language plpgsql security definer set search_path='' as $$
declare v_role text; v_count integer;
begin
 v_role := private.require_admin(array['super_admin','moderator']);
 if p_status not in ('reviewed','dismissed','actioned') then raise exception 'invalid_report_status'; end if;
 update public.member_reports set status=p_status where id=p_report_id and status='pending';
 get diagnostics v_count=row_count;
 if v_count=1 then insert into private.admin_audit_logs(actor_id,action,details) values(auth.uid(),'report_resolved',jsonb_build_object('report_id',p_report_id,'status',p_status,'note',left(coalesce(p_admin_note,''),1000))); end if;
 return v_count=1;
end; $$;
revoke all on function private.admin_resolve_report(uuid,text,text) from public, anon;
grant execute on function private.admin_resolve_report(uuid,text,text) to authenticated;
create or replace function private.admin_adjust_points(p_user_id uuid,p_delta integer,p_reason text,p_key text) returns integer language plpgsql security definer set search_path='' as $$
declare v_role text; v_balance integer; v_inserted integer;
begin
 v_role := private.require_admin(array['super_admin','operations_admin']);
 if p_user_id is null or p_delta=0 or abs(p_delta)>100000 or length(trim(coalesce(p_reason,'')))<3 or length(coalesce(p_key,''))<12 then raise exception 'invalid_point_adjustment'; end if;
 insert into public.point_wallets(user_id,balance) values(p_user_id,0) on conflict(user_id) do nothing;
 select balance into v_balance from public.point_wallets where user_id=p_user_id for update;
 if v_balance+p_delta<0 then raise exception 'insufficient_points_for_deduction'; end if;
 insert into public.point_transactions(user_id,delta,reason,idempotency_key,metadata) values(p_user_id,p_delta,'admin_adjustment',p_key,jsonb_build_object('note',left(p_reason,300),'admin_id',auth.uid())) on conflict(user_id,idempotency_key) do nothing;
 get diagnostics v_inserted=row_count;
 if v_inserted=0 then return v_balance; end if;
 update public.point_wallets set balance=balance+p_delta,updated_at=now() where user_id=p_user_id returning balance into v_balance;
 insert into private.admin_audit_logs(actor_id,action,target_user_id,details) values(auth.uid(),'point_adjustment',p_user_id,jsonb_build_object('delta',p_delta,'reason',left(p_reason,300),'balance',v_balance,'key',p_key));
 return v_balance;
end; $$;
revoke all on function private.admin_adjust_points(uuid,integer,text,text) from public, anon;
grant execute on function private.admin_adjust_points(uuid,integer,text,text) to authenticated;
create or replace function private.admin_update_referral_rewards(p_referrer integer,p_referred integer) returns boolean language plpgsql security definer set search_path='' as $$
declare v_role text;
begin
 v_role := private.require_admin(array['super_admin','operations_admin']);
 if p_referrer not between 0 and 10000 or p_referred not between 0 and 10000 then raise exception 'invalid_reward_values'; end if;
 update private.referral_reward_settings set referrer_points=p_referrer,referred_points=p_referred,updated_at=now() where singleton=true;
 insert into private.admin_audit_logs(actor_id,action,details) values(auth.uid(),'referral_reward_settings_updated',jsonb_build_object('referrer_points',p_referrer,'referred_points',p_referred));
 return true;
end; $$;
revoke all on function private.admin_update_referral_rewards(integer,integer) from public, anon;
grant execute on function private.admin_update_referral_rewards(integer,integer) to authenticated;
create or replace function public.mark_daily_attendance() returns jsonb language sql security invoker set search_path='' as $$ select private.mark_daily_attendance(); $$;
create or replace function public.admin_dashboard_stats() returns jsonb language sql security invoker set search_path='' as $$ select private.admin_dashboard_stats(); $$;
create or replace function public.admin_search_members(p_query text default '',p_limit integer default 50) returns jsonb language sql security invoker set search_path='' as $$ select private.admin_search_members(p_query,p_limit); $$;
create or replace function public.admin_list_reports(p_status text default 'pending') returns jsonb language sql security invoker set search_path='' as $$ select private.admin_list_reports(p_status); $$;
create or replace function public.admin_resolve_report(p_report_id uuid,p_status text,p_admin_note text default '') returns boolean language sql security invoker set search_path='' as $$ select private.admin_resolve_report(p_report_id,p_status,p_admin_note); $$;
create or replace function public.admin_adjust_points(p_user_id uuid,p_delta integer,p_reason text,p_key text) returns integer language sql security invoker set search_path='' as $$ select private.admin_adjust_points(p_user_id,p_delta,p_reason,p_key); $$;
create or replace function public.admin_update_referral_rewards(p_referrer integer,p_referred integer) returns boolean language sql security invoker set search_path='' as $$ select private.admin_update_referral_rewards(p_referrer,p_referred); $$;
revoke all on function public.mark_daily_attendance() from public,anon;
revoke all on function public.admin_dashboard_stats() from public,anon;
revoke all on function public.admin_search_members(text,integer) from public,anon;
revoke all on function public.admin_list_reports(text) from public,anon;
revoke all on function public.admin_resolve_report(uuid,text,text) from public,anon;
revoke all on function public.admin_adjust_points(uuid,integer,text,text) from public,anon;
revoke all on function public.admin_update_referral_rewards(integer,integer) from public,anon;
grant execute on function public.mark_daily_attendance() to authenticated;
grant execute on function public.admin_dashboard_stats() to authenticated;
grant execute on function public.admin_search_members(text,integer) to authenticated;
grant execute on function public.admin_list_reports(text) to authenticated;
grant execute on function public.admin_resolve_report(uuid,text,text) to authenticated;
grant execute on function public.admin_adjust_points(uuid,integer,text,text) to authenticated;
grant execute on function public.admin_update_referral_rewards(integer,integer) to authenticated;