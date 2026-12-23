alter table public.profiles
  add column if not exists country_code text not null default 'KR',
  add column if not exists locale_tag text not null default 'ko-KR';

alter table public.profiles
  drop constraint if exists profiles_country_code_format_check;
alter table public.profiles
  add constraint profiles_country_code_format_check
  check (country_code ~ '^[A-Z]{2}$');

create or replace function public.get_country_service_status(p_country_code text)
returns jsonb
language sql
stable
security definer
set search_path = ''
as $$
  select jsonb_build_object(
    'country_code', s.country_code,
    'locale_tag', s.locale_tag,
    'enabled', s.enabled,
    'signup_enabled', s.signup_enabled,
    'romantic_discovery_enabled', s.romantic_discovery_enabled,
    'ads_enabled', s.ads_enabled,
    'paid_services_enabled', s.paid_services_enabled,
    'maintenance_mode', s.maintenance_mode
  )
  from private.country_service_settings s
  where s.country_code = upper(coalesce(p_country_code, ''))
  limit 1;
$$;

revoke all on function public.get_country_service_status(text) from public;
grant execute on function public.get_country_service_status(text) to anon, authenticated;

create or replace function public.handle_new_auth_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  selected_country_code text := upper(coalesce(nullif(new.raw_user_meta_data ->> 'country_code', ''), 'KR'));
  selected_locale_tag text;
  country_enabled boolean;
  signup_enabled boolean;
  maintenance_mode boolean;
begin
  select s.locale_tag, s.enabled, s.signup_enabled, s.maintenance_mode
    into selected_locale_tag, country_enabled, signup_enabled, maintenance_mode
  from private.country_service_settings s
  where s.country_code = selected_country_code;

  if not found
     or coalesce(country_enabled, false) is not true
     or coalesce(signup_enabled, false) is not true
     or coalesce(maintenance_mode, false) is true then
    raise exception using
      errcode = 'P0001',
      message = 'country_signup_disabled';
  end if;

  insert into public.profiles (id, nickname, country_code, locale_tag)
  values (
    new.id,
    left(coalesce(
      nullif(new.raw_user_meta_data ->> 'nickname', ''),
      nullif(new.raw_user_meta_data ->> 'display_name', ''),
      ''
    ), 20),
    selected_country_code,
    coalesce(nullif(new.raw_user_meta_data ->> 'locale_tag', ''), selected_locale_tag, 'ko-KR')
  )
  on conflict (id) do nothing;

  return new;
end;
$$;

create or replace function private.prevent_member_country_change()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if new.country_code is distinct from old.country_code
     and auth.uid() = old.id then
    raise exception using
      errcode = '42501',
      message = 'country_change_requires_support';
  end if;
  return new;
end;
$$;

drop trigger if exists profiles_prevent_member_country_change on public.profiles;
create trigger profiles_prevent_member_country_change
before update of country_code on public.profiles
for each row execute function private.prevent_member_country_change();
