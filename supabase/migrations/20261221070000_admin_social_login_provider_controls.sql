create table if not exists private.auth_provider_settings (
  provider_key text primary key check (provider_key in ('google','kakao','naver')),
  enabled boolean not null default false,
  updated_at timestamptz not null default now(),
  updated_by uuid references auth.users(id)
);
alter table private.auth_provider_settings enable row level security;
revoke all on private.auth_provider_settings from public, anon, authenticated;
insert into private.auth_provider_settings(provider_key,enabled) values
 ('google',false),('kakao',false),('naver',false)
on conflict(provider_key) do nothing;

create or replace function private.admin_get_auth_provider_settings()
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 return coalesce((select jsonb_agg(jsonb_build_object(
   'provider_key',provider_key,'enabled',enabled,'updated_at',updated_at
 ) order by case provider_key when 'google' then 1 when 'kakao' then 2 else 3 end)
 from private.auth_provider_settings),'[]'::jsonb);
end;
$$;
revoke all on function private.admin_get_auth_provider_settings() from public,anon;
grant execute on function private.admin_get_auth_provider_settings() to authenticated;

create or replace function private.admin_update_auth_provider_setting(p_provider_key text,p_enabled boolean)
returns boolean language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 if p_provider_key not in ('google','kakao','naver') or p_enabled is null then
   raise exception 'invalid_auth_provider_setting';
 end if;
 update private.auth_provider_settings
 set enabled=p_enabled,updated_at=now(),updated_by=auth.uid()
 where provider_key=p_provider_key;
 if not found then raise exception 'auth_provider_not_found'; end if;
 insert into private.admin_audit_logs(actor_id,action,details)
 values(auth.uid(),'auth_provider_visibility_toggled',
 jsonb_build_object('provider',p_provider_key,'enabled',p_enabled));
 return p_enabled;
end;
$$;
revoke all on function private.admin_update_auth_provider_setting(text,boolean) from public,anon;
grant execute on function private.admin_update_auth_provider_setting(text,boolean) to authenticated;

create or replace function private.get_enabled_auth_providers()
returns jsonb language sql stable security definer set search_path=''
as $$
 select coalesce(jsonb_object_agg(provider_key,enabled),'{}'::jsonb)
 from private.auth_provider_settings;
$$;
revoke all on function private.get_enabled_auth_providers() from public;
grant execute on function private.get_enabled_auth_providers() to anon,authenticated;

create or replace function public.admin_get_auth_provider_settings()
returns jsonb language sql security invoker set search_path=''
as $$ select private.admin_get_auth_provider_settings(); $$;
create or replace function public.admin_update_auth_provider_setting(p_provider_key text,p_enabled boolean)
returns boolean language sql security invoker set search_path=''
as $$ select private.admin_update_auth_provider_setting(p_provider_key,p_enabled); $$;
create or replace function public.get_enabled_auth_providers()
returns jsonb language sql security invoker set search_path=''
as $$ select private.get_enabled_auth_providers(); $$;

revoke all on function public.admin_get_auth_provider_settings() from public,anon;
revoke all on function public.admin_update_auth_provider_setting(text,boolean) from public,anon;
revoke all on function public.get_enabled_auth_providers() from public;
grant execute on function public.admin_get_auth_provider_settings() to authenticated;
grant execute on function public.admin_update_auth_provider_setting(text,boolean) to authenticated;
grant execute on function public.get_enabled_auth_providers() to anon,authenticated;
