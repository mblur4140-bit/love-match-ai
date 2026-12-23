-- Paid-service catalog is prepared in advance but disabled by default.
-- This controls availability/pricing metadata only; it does NOT process payments.
create table if not exists private.monetization_service_settings (
  service_key text primary key check (service_key in (
    'ad_free_pass','premium_report','premium_profile','advanced_filters','premium_subscription'
  )),
  enabled boolean not null default false,
  price_krw integer not null default 0 check (price_krw between 0 and 10000000),
  updated_at timestamptz not null default now(),
  updated_by uuid references auth.users(id)
);
alter table private.monetization_service_settings enable row level security;
revoke all on private.monetization_service_settings from public, anon, authenticated;

insert into private.monetization_service_settings(service_key,enabled,price_krw) values
 ('ad_free_pass',false,1900),
 ('premium_report',false,900),
 ('premium_profile',false,1900),
 ('advanced_filters',false,2900),
 ('premium_subscription',false,4900)
on conflict(service_key) do nothing;

create or replace function private.admin_get_monetization_services()
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 return coalesce((
   select jsonb_agg(jsonb_build_object(
     'service_key',service_key,'enabled',enabled,'price_krw',price_krw,'updated_at',updated_at
   ) order by service_key)
   from private.monetization_service_settings
 ),'[]'::jsonb);
end;
$$;
revoke all on function private.admin_get_monetization_services() from public,anon;
grant execute on function private.admin_get_monetization_services() to authenticated;

create or replace function private.admin_update_monetization_service(
 p_service_key text,p_enabled boolean,p_price_krw integer
) returns boolean language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 if p_service_key not in ('ad_free_pass','premium_report','premium_profile','advanced_filters','premium_subscription')
    or p_enabled is null or p_price_krw not between 0 and 10000000 then
   raise exception 'invalid_monetization_setting';
 end if;
 update private.monetization_service_settings
 set enabled=p_enabled,price_krw=p_price_krw,updated_at=now(),updated_by=auth.uid()
 where service_key=p_service_key;
 if not found then raise exception 'monetization_service_not_found'; end if;
 insert into private.admin_audit_logs(actor_id,action,details)
 values(auth.uid(),'monetization_service_updated',jsonb_build_object(
   'service_key',p_service_key,'enabled',p_enabled,'price_krw',p_price_krw
 ));
 return true;
end;
$$;
revoke all on function private.admin_update_monetization_service(text,boolean,integer) from public,anon;
grant execute on function private.admin_update_monetization_service(text,boolean,integer) to authenticated;

create or replace function private.admin_set_all_monetization(p_enabled boolean)
returns integer language plpgsql security definer set search_path=''
as $$
declare v_role text; v_count integer;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 if p_enabled is null then raise exception 'invalid_monetization_setting'; end if;
 update private.monetization_service_settings
 set enabled=p_enabled,updated_at=now(),updated_by=auth.uid();
 get diagnostics v_count=row_count;
 insert into private.admin_audit_logs(actor_id,action,details)
 values(auth.uid(),'monetization_all_toggled',jsonb_build_object('enabled',p_enabled,'updated_count',v_count));
 return v_count;
end;
$$;
revoke all on function private.admin_set_all_monetization(boolean) from public,anon;
grant execute on function private.admin_set_all_monetization(boolean) to authenticated;

create or replace function public.admin_get_monetization_services()
returns jsonb language sql security invoker set search_path=''
as $$ select private.admin_get_monetization_services(); $$;
create or replace function public.admin_update_monetization_service(p_service_key text,p_enabled boolean,p_price_krw integer)
returns boolean language sql security invoker set search_path=''
as $$ select private.admin_update_monetization_service(p_service_key,p_enabled,p_price_krw); $$;
create or replace function public.admin_set_all_monetization(p_enabled boolean)
returns integer language sql security invoker set search_path=''
as $$ select private.admin_set_all_monetization(p_enabled); $$;
revoke all on function public.admin_get_monetization_services() from public,anon;
revoke all on function public.admin_update_monetization_service(text,boolean,integer) from public,anon;
revoke all on function public.admin_set_all_monetization(boolean) from public,anon;
grant execute on function public.admin_get_monetization_services() to authenticated;
grant execute on function public.admin_update_monetization_service(text,boolean,integer) to authenticated;
grant execute on function public.admin_set_all_monetization(boolean) to authenticated;
