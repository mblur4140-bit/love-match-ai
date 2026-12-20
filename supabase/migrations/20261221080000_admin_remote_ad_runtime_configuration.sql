-- Remote ad runtime controls. IDs are public ad-unit identifiers, never secrets.
create table if not exists private.ad_runtime_settings (
  singleton boolean primary key default true check (singleton),
  global_enabled boolean not null default false,
  test_mode boolean not null default true,
  points_enabled boolean not null default true,
  reports_enabled boolean not null default true,
  points_ad_unit_id text not null default 'ca-app-pub-3940256099942544/5224354917',
  report_ad_unit_id text not null default 'ca-app-pub-3940256099942544/5224354917',
  updated_at timestamptz not null default now(),
  updated_by uuid references auth.users(id),
  constraint ad_runtime_points_id_format check (points_ad_unit_id ~ '^ca-app-pub-[0-9]+/[0-9]+$'),
  constraint ad_runtime_report_id_format check (report_ad_unit_id ~ '^ca-app-pub-[0-9]+/[0-9]+$')
);
alter table private.ad_runtime_settings enable row level security;
revoke all on private.ad_runtime_settings from public, anon, authenticated;
insert into private.ad_runtime_settings(singleton,global_enabled,test_mode)
values(true,false,true) on conflict(singleton) do nothing;

create or replace function private.get_ad_runtime_config()
returns jsonb language sql security definer set search_path=''
as $$
 select jsonb_build_object('global_enabled',global_enabled,'test_mode',test_mode,
 'points_enabled',points_enabled,'reports_enabled',reports_enabled,
 'points_ad_unit_id',points_ad_unit_id,'report_ad_unit_id',report_ad_unit_id,'updated_at',updated_at)
 from private.ad_runtime_settings where singleton=true;
$$;
revoke all on function private.get_ad_runtime_config() from public;
grant execute on function private.get_ad_runtime_config() to anon,authenticated;
create or replace function public.get_ad_runtime_config()
returns jsonb language sql security invoker set search_path=''
as $$ select private.get_ad_runtime_config(); $$;
revoke all on function public.get_ad_runtime_config() from public;
grant execute on function public.get_ad_runtime_config() to anon,authenticated;

create or replace function private.admin_get_ad_runtime_config()
returns jsonb language plpgsql security definer set search_path=''
as $$ declare v_role text; begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 return private.get_ad_runtime_config();
end; $$;
revoke all on function private.admin_get_ad_runtime_config() from public,anon;
grant execute on function private.admin_get_ad_runtime_config() to authenticated;
create or replace function public.admin_get_ad_runtime_config()
returns jsonb language sql security invoker set search_path=''
as $$ select private.admin_get_ad_runtime_config(); $$;
revoke all on function public.admin_get_ad_runtime_config() from public,anon;
grant execute on function public.admin_get_ad_runtime_config() to authenticated;

create or replace function private.admin_update_ad_runtime_config(
 p_global_enabled boolean,p_test_mode boolean,p_points_enabled boolean,p_reports_enabled boolean,
 p_points_ad_unit_id text,p_report_ad_unit_id text
) returns jsonb language plpgsql security definer set search_path=''
as $$ declare v_role text; begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 if p_global_enabled is null or p_test_mode is null or p_points_enabled is null or p_reports_enabled is null
 or p_points_ad_unit_id !~ '^ca-app-pub-[0-9]+/[0-9]+$'
 or p_report_ad_unit_id !~ '^ca-app-pub-[0-9]+/[0-9]+$' then
   raise exception 'invalid_ad_runtime_settings';
 end if;
 update private.ad_runtime_settings set global_enabled=p_global_enabled,test_mode=p_test_mode,
 points_enabled=p_points_enabled,reports_enabled=p_reports_enabled,
 points_ad_unit_id=p_points_ad_unit_id,report_ad_unit_id=p_report_ad_unit_id,
 updated_at=now(),updated_by=auth.uid() where singleton=true;
 insert into private.admin_audit_logs(actor_id,action,details) values(auth.uid(),'ad_runtime_settings_updated',
 jsonb_build_object('global_enabled',p_global_enabled,'test_mode',p_test_mode,
 'points_enabled',p_points_enabled,'reports_enabled',p_reports_enabled));
 return private.get_ad_runtime_config();
end; $$;
revoke all on function private.admin_update_ad_runtime_config(boolean,boolean,boolean,boolean,text,text) from public,anon;
grant execute on function private.admin_update_ad_runtime_config(boolean,boolean,boolean,boolean,text,text) to authenticated;
create or replace function public.admin_update_ad_runtime_config(
 p_global_enabled boolean,p_test_mode boolean,p_points_enabled boolean,p_reports_enabled boolean,
 p_points_ad_unit_id text,p_report_ad_unit_id text
) returns jsonb language sql security invoker set search_path=''
as $$ select private.admin_update_ad_runtime_config(p_global_enabled,p_test_mode,p_points_enabled,p_reports_enabled,p_points_ad_unit_id,p_report_ad_unit_id); $$;
revoke all on function public.admin_update_ad_runtime_config(boolean,boolean,boolean,boolean,text,text) from public,anon;
grant execute on function public.admin_update_ad_runtime_config(boolean,boolean,boolean,boolean,text,text) to authenticated;