-- Allow anonymous guest accounts to start without collecting a date of birth.
-- Permanent email signups continue to require a valid date; guests remain ineligible
-- for romantic discovery until they explicitly register age through set_my_birth_date.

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
  birth_date_text text := new.raw_user_meta_data ->> 'birth_date';
  selected_birth_date date;
  is_guest boolean := coalesce(new.is_anonymous, false);
begin
  select s.locale_tag, s.enabled, s.signup_enabled, s.maintenance_mode
    into selected_locale_tag, country_enabled, signup_enabled, maintenance_mode
  from private.country_service_settings s
  where s.country_code = selected_country_code;

  if not found or coalesce(country_enabled,false) is not true
     or coalesce(signup_enabled,false) is not true
     or coalesce(maintenance_mode,false) is true then
    raise exception using errcode='P0001', message='country_signup_disabled';
  end if;

  if not is_guest then
    if birth_date_text is null or birth_date_text !~ '^\d{4}-\d{2}-\d{2}$' then
      raise exception using errcode='P0001', message='birth_date_required';
    end if;
    begin
      selected_birth_date := birth_date_text::date;
    exception when others then
      raise exception using errcode='P0001', message='birth_date_invalid';
    end;
    if selected_birth_date > current_date
       or selected_birth_date < (current_date - interval '120 years')::date then
      raise exception using errcode='P0001', message='birth_date_out_of_range';
    end if;

    insert into private.member_age_verification(user_id,birth_date)
    values(new.id,selected_birth_date)
    on conflict(user_id) do nothing;
  end if;

  insert into public.profiles (id, nickname, country_code, locale_tag)
  values (
    new.id,
    left(coalesce(nullif(new.raw_user_meta_data ->> 'nickname',''),
                  nullif(new.raw_user_meta_data ->> 'display_name',''),''),20),
    selected_country_code,
    coalesce(nullif(new.raw_user_meta_data ->> 'locale_tag',''),selected_locale_tag,'ko-KR')
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

notify pgrst, 'reload schema';
