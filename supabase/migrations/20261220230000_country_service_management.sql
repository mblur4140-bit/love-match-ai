create table if not exists private.country_service_settings (
  country_code text primary key check (country_code ~ '^[A-Z]{2}$'),
  country_name text not null,
  locale_tag text not null,
  enabled boolean not null default false,
  signup_enabled boolean not null default false,
  romantic_discovery_enabled boolean not null default false,
  ads_enabled boolean not null default true,
  paid_services_enabled boolean not null default false,
  maintenance_mode boolean not null default false,
  updated_at timestamptz not null default now(),
  updated_by uuid references auth.users(id)
);
alter table private.country_service_settings enable row level security;
revoke all on private.country_service_settings from public, anon, authenticated;

insert into private.country_service_settings
(country_code,country_name,locale_tag,enabled,signup_enabled,romantic_discovery_enabled,ads_enabled,paid_services_enabled,maintenance_mode)
values
('KR','대한민국','ko-KR',true,true,false,true,false,false),
('JP','일본','ja-JP',false,false,false,true,false,false),
('TW','대만','zh-TW',false,false,false,true,false,false)
on conflict(country_code) do nothing;

create or replace function private.admin_list_country_service_settings()
returns jsonb language plpgsql stable security definer set search_path=''
as $$
begin
  perform private.require_admin(array['super_admin','operations_admin']);
  return coalesce((
    select jsonb_agg(jsonb_build_object(
      'country_code',country_code,'country_name',country_name,'locale_tag',locale_tag,
      'enabled',enabled,'signup_enabled',signup_enabled,
      'romantic_discovery_enabled',romantic_discovery_enabled,
      'ads_enabled',ads_enabled,'paid_services_enabled',paid_services_enabled,
      'maintenance_mode',maintenance_mode,'updated_at',updated_at
    ) order by case country_code when 'KR' then 1 when 'JP' then 2 when 'TW' then 3 else 4 end,country_name)
    from private.country_service_settings
  ),'[]'::jsonb);
end;
$$;
revoke all on function private.admin_list_country_service_settings() from public,anon;
grant execute on function private.admin_list_country_service_settings() to authenticated;

create or replace function private.admin_update_country_service_settings(
  p_country_code text,p_enabled boolean,p_signup_enabled boolean,
  p_romantic_discovery_enabled boolean,p_ads_enabled boolean,
  p_paid_services_enabled boolean,p_maintenance_mode boolean
) returns boolean language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
  v_role := private.require_admin(array['super_admin','operations_admin']);
  if p_country_code is null or p_country_code !~ '^[A-Z]{2}$'
     or p_enabled is null or p_signup_enabled is null
     or p_romantic_discovery_enabled is null or p_ads_enabled is null
     or p_paid_services_enabled is null or p_maintenance_mode is null then
    raise exception 'invalid_country_settings';
  end if;
  update private.country_service_settings
  set enabled=p_enabled,
      signup_enabled=(p_enabled and p_signup_enabled),
      romantic_discovery_enabled=(p_enabled and p_romantic_discovery_enabled),
      ads_enabled=p_ads_enabled,
      paid_services_enabled=(p_enabled and p_paid_services_enabled),
      maintenance_mode=p_maintenance_mode,
      updated_at=now(),updated_by=auth.uid()
  where country_code=p_country_code;
  if not found then raise exception 'country_not_configured'; end if;
  insert into private.admin_audit_logs(actor_id,action,details)
  values(auth.uid(),'country_service_settings_updated',jsonb_build_object(
    'country_code',p_country_code,'enabled',p_enabled,
    'signup_enabled',p_enabled and p_signup_enabled,
    'romantic_discovery_enabled',p_enabled and p_romantic_discovery_enabled,
    'ads_enabled',p_ads_enabled,'paid_services_enabled',p_enabled and p_paid_services_enabled,
    'maintenance_mode',p_maintenance_mode
  ));
  return true;
end;
$$;
revoke all on function private.admin_update_country_service_settings(text,boolean,boolean,boolean,boolean,boolean,boolean) from public,anon;
grant execute on function private.admin_update_country_service_settings(text,boolean,boolean,boolean,boolean,boolean,boolean) to authenticated;

create or replace function public.admin_list_country_service_settings()
returns jsonb language sql security invoker set search_path=''
as $$ select private.admin_list_country_service_settings(); $$;
create or replace function public.admin_update_country_service_settings(
  p_country_code text,p_enabled boolean,p_signup_enabled boolean,
  p_romantic_discovery_enabled boolean,p_ads_enabled boolean,
  p_paid_services_enabled boolean,p_maintenance_mode boolean
) returns boolean language sql security invoker set search_path=''
as $$ select private.admin_update_country_service_settings(
  p_country_code,p_enabled,p_signup_enabled,p_romantic_discovery_enabled,
  p_ads_enabled,p_paid_services_enabled,p_maintenance_mode
); $$;
revoke all on function public.admin_list_country_service_settings() from public,anon;
revoke all on function public.admin_update_country_service_settings(text,boolean,boolean,boolean,boolean,boolean,boolean) from public,anon;
grant execute on function public.admin_list_country_service_settings() to authenticated;
grant execute on function public.admin_update_country_service_settings(text,boolean,boolean,boolean,boolean,boolean,boolean) to authenticated;
