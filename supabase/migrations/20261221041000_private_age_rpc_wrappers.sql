-- Keep privileged implementations outside the exposed public API schema.
create or replace function private.set_my_birth_date(p_birth_date text)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_user uuid := auth.uid();
  v_birth_date date;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  if p_birth_date is null or p_birth_date !~ '^\d{4}-\d{2}-\d{2}$' then
    raise exception 'birth_date_invalid';
  end if;
  begin
    v_birth_date := p_birth_date::date;
  exception when others then
    raise exception 'birth_date_invalid';
  end;
  if v_birth_date > current_date or v_birth_date < (current_date - interval '120 years')::date then
    raise exception 'birth_date_out_of_range';
  end if;
  insert into private.member_age_verification(user_id,birth_date)
  values (v_user,v_birth_date)
  on conflict (user_id) do nothing;
  if not found then raise exception 'birth_date_already_set_contact_support'; end if;
end;
$$;
revoke all on function private.set_my_birth_date(text) from public;
grant execute on function private.set_my_birth_date(text) to authenticated;

create or replace function public.set_my_birth_date(p_birth_date text)
returns void
language sql
security invoker
set search_path = ''
as $$ select private.set_my_birth_date(p_birth_date); $$;
revoke all on function public.set_my_birth_date(text) from public;
grant execute on function public.set_my_birth_date(text) to authenticated;

create or replace function private.get_my_age_status()
returns jsonb
language plpgsql
stable
security definer
set search_path = ''
as $$
declare v_user uuid := auth.uid();
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  return jsonb_build_object(
    'birth_date_set', exists(select 1 from private.member_age_verification where user_id=v_user),
    'romantic_eligible', private.is_member_18_plus(v_user)
  );
end;
$$;
revoke all on function private.get_my_age_status() from public;
grant execute on function private.get_my_age_status() to authenticated;

create or replace function public.get_my_age_status()
returns jsonb
language sql
stable
security invoker
set search_path = ''
as $$ select private.get_my_age_status(); $$;
revoke all on function public.get_my_age_status() from public;
grant execute on function public.get_my_age_status() to authenticated;

create or replace function private.get_country_service_status(p_country_code text)
returns jsonb
language sql
stable
security definer
set search_path = ''
as $$
  select jsonb_build_object(
    'country_code', s.country_code,
    'enabled', s.enabled,
    'signup_enabled', s.signup_enabled,
    'maintenance_mode', s.maintenance_mode
  )
  from private.country_service_settings s
  where s.country_code = upper(coalesce(p_country_code,''))
    and s.enabled = true
    and s.signup_enabled = true
    and s.maintenance_mode = false
  limit 1;
$$;
revoke all on function private.get_country_service_status(text) from public;
grant execute on function private.get_country_service_status(text) to anon, authenticated;

create or replace function public.get_country_service_status(p_country_code text)
returns jsonb
language sql
stable
security invoker
set search_path = ''
as $$ select private.get_country_service_status(p_country_code); $$;
revoke all on function public.get_country_service_status(text) from public;
grant execute on function public.get_country_service_status(text) to anon, authenticated;

notify pgrst, 'reload schema';
