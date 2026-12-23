-- Keep romantic discovery disabled until every release-safety prerequisite is explicitly reviewed.
create table if not exists private.romantic_discovery_release_gate (
  gate_id boolean primary key default true check (gate_id),
  age_assurance_verified boolean not null default false,
  community_standards_published boolean not null default false,
  reporting_moderation_ready boolean not null default false,
  child_safety_contact_configured boolean not null default false,
  play_console_minor_access_configured boolean not null default false,
  legal_review_complete boolean not null default false,
  updated_at timestamptz not null default now(),
  updated_by uuid
);
alter table private.romantic_discovery_release_gate enable row level security;
revoke all on table private.romantic_discovery_release_gate from public, anon, authenticated;
insert into private.romantic_discovery_release_gate(gate_id) values (true) on conflict (gate_id) do nothing;

create or replace function private.is_romantic_discovery_release_ready()
returns boolean language sql stable security definer set search_path = ''
as $$
  select coalesce((select age_assurance_verified and community_standards_published
    and reporting_moderation_ready and child_safety_contact_configured
    and play_console_minor_access_configured and legal_review_complete
    from private.romantic_discovery_release_gate where gate_id=true), false);
$$;
revoke all on function private.is_romantic_discovery_release_ready() from public, anon, authenticated;

create or replace function private.is_romantic_discovery_enabled()
returns boolean language sql stable security definer set search_path = ''
as $$
  select auth.uid() is not null
    and private.is_romantic_discovery_release_ready()
    and private.is_member_18_plus(auth.uid())
    and coalesce((select f.enabled from private.app_feature_settings f where f.feature_key='romantic_discovery'),false)
    and exists (select 1 from public.profiles p
      join private.country_service_settings c on c.country_code=p.country_code
      where p.id=auth.uid() and c.enabled and c.romantic_discovery_enabled and not c.maintenance_mode);
$$;
revoke all on function private.is_romantic_discovery_enabled() from public, anon, authenticated;

create or replace function private.admin_set_romantic_discovery_enabled(p_enabled boolean)
returns boolean language plpgsql security definer set search_path = ''
as $$
begin
  perform private.require_admin(array['super_admin','operations_admin']);
  if p_enabled is null then raise exception 'invalid_feature_setting'; end if;
  if p_enabled and not private.is_romantic_discovery_release_ready() then
    raise exception using errcode='42501', message='romantic_discovery_release_safety_gate_incomplete';
  end if;
  insert into private.app_feature_settings(feature_key,enabled,updated_at,updated_by)
  values('romantic_discovery',p_enabled,now(),auth.uid())
  on conflict(feature_key) do update set enabled=excluded.enabled,updated_at=now(),updated_by=auth.uid();
  insert into private.admin_audit_logs(actor_id,action,details)
  values(auth.uid(),'romantic_discovery_visibility_toggled',
    jsonb_build_object('enabled',p_enabled,'release_safety_ready',private.is_romantic_discovery_release_ready()));
  return p_enabled;
end;
$$;
revoke all on function private.admin_set_romantic_discovery_enabled(boolean) from public, anon, authenticated;

create or replace function private.admin_update_country_service_settings(
  p_country_code text, p_enabled boolean, p_signup_enabled boolean,
  p_romantic_discovery_enabled boolean, p_ads_enabled boolean,
  p_paid_services_enabled boolean, p_maintenance_mode boolean
)
returns boolean language plpgsql security definer set search_path = ''
as $$
begin
  perform private.require_admin(array['super_admin','operations_admin']);
  if p_country_code is null or p_country_code !~ '^[A-Z]{2}$'
     or p_enabled is null or p_signup_enabled is null or p_romantic_discovery_enabled is null
     or p_ads_enabled is null or p_paid_services_enabled is null or p_maintenance_mode is null then
    raise exception 'invalid_country_settings';
  end if;
  if p_romantic_discovery_enabled and not private.is_romantic_discovery_release_ready() then
    raise exception using errcode='42501', message='romantic_discovery_release_safety_gate_incomplete';
  end if;
  update private.country_service_settings
  set enabled=p_enabled, signup_enabled=(p_enabled and p_signup_enabled),
      romantic_discovery_enabled=(p_enabled and p_romantic_discovery_enabled),
      ads_enabled=p_ads_enabled, paid_services_enabled=(p_enabled and p_paid_services_enabled),
      maintenance_mode=p_maintenance_mode, updated_at=now(),updated_by=auth.uid()
  where country_code=p_country_code;
  if not found then raise exception 'country_not_configured'; end if;
  insert into private.admin_audit_logs(actor_id,action,details)
  values(auth.uid(),'country_service_settings_updated',jsonb_build_object(
    'country_code',p_country_code,'enabled',p_enabled,
    'signup_enabled',p_enabled and p_signup_enabled,
    'romantic_discovery_enabled',p_enabled and p_romantic_discovery_enabled,
    'ads_enabled',p_ads_enabled,'paid_services_enabled',p_enabled and p_paid_services_enabled,
    'maintenance_mode',p_maintenance_mode));
  return true;
end;
$$;
revoke all on function private.admin_update_country_service_settings(text,boolean,boolean,boolean,boolean,boolean,boolean) from public, anon, authenticated;

create or replace function private.prevent_underage_romantic_opt_in()
returns trigger language plpgsql security definer set search_path = ''
as $$
begin
  if new.seeking_romantic is true then
    if not private.is_member_18_plus(new.id) then
      raise exception using errcode='42501', message='romantic_feature_requires_age_18';
    end if;
    if not private.is_romantic_discovery_release_ready()
       or not coalesce((select enabled from private.app_feature_settings where feature_key='romantic_discovery'),false)
       or not exists(select 1 from private.country_service_settings c
         where c.country_code=new.country_code and c.enabled and c.romantic_discovery_enabled and not c.maintenance_mode) then
      raise exception using errcode='42501', message='romantic_discovery_disabled';
    end if;
  end if;
  return new;
end;
$$;
revoke all on function private.prevent_underage_romantic_opt_in() from public, anon, authenticated;

create or replace function private.skip_non_adult_match_introduction()
returns trigger language plpgsql security definer set search_path = ''
as $$
begin
  if not private.is_romantic_discovery_release_ready()
     or not coalesce((select enabled from private.app_feature_settings where feature_key='romantic_discovery'),false)
     or not exists(select 1 from public.profiles pa
       join public.profiles pb on pb.id=new.user_b
       join private.country_service_settings ca on ca.country_code=pa.country_code
       join private.country_service_settings cb on cb.country_code=pb.country_code
       where pa.id=new.user_a and pa.country_code=pb.country_code
         and ca.enabled and ca.romantic_discovery_enabled and not ca.maintenance_mode
         and cb.enabled and cb.romantic_discovery_enabled and not cb.maintenance_mode)
     or not private.is_member_18_plus(new.user_a) or not private.is_member_18_plus(new.user_b) then
    return null;
  end if;
  return new;
end;
$$;
revoke all on function private.skip_non_adult_match_introduction() from public, anon, authenticated;

create or replace function private.prevent_non_adult_introduction_acceptance()
returns trigger language plpgsql security definer set search_path = ''
as $$
begin
  if new.user_a_accepted is true or new.user_b_accepted is true or new.status='confirmed' then
    if not private.is_member_18_plus(new.user_a) or not private.is_member_18_plus(new.user_b) then
      raise exception using errcode='42501', message='romantic_feature_requires_age_18';
    end if;
    if not private.is_romantic_discovery_release_ready()
       or not coalesce((select enabled from private.app_feature_settings where feature_key='romantic_discovery'),false)
       or not exists(select 1 from public.profiles pa
         join public.profiles pb on pb.id=new.user_b
         join private.country_service_settings ca on ca.country_code=pa.country_code
         join private.country_service_settings cb on cb.country_code=pb.country_code
         where pa.id=new.user_a and pa.country_code=pb.country_code
           and ca.enabled and ca.romantic_discovery_enabled and not ca.maintenance_mode
           and cb.enabled and cb.romantic_discovery_enabled and not cb.maintenance_mode) then
      raise exception using errcode='42501', message='romantic_discovery_disabled';
    end if;
  end if;
  return new;
end;
$$;
revoke all on function private.prevent_non_adult_introduction_acceptance() from public, anon, authenticated;

create or replace function private.get_my_match_introductions()
returns table(introduction_id uuid,partner_id uuid,partner_nickname text,compatibility_score integer,
  status text,my_response boolean,other_response boolean,introduced_at timestamptz)
language sql stable security definer set search_path = ''
as $$
  select i.id,p.id,p.nickname,i.compatibility_score,i.status,
    case when i.user_a=auth.uid() then i.user_a_accepted else i.user_b_accepted end,
    case when i.user_a=auth.uid() then i.user_b_accepted else i.user_a_accepted end,i.introduced_at
  from public.match_introductions i
  join public.profiles p on p.id=case when i.user_a=auth.uid() then i.user_b else i.user_a end
  where auth.uid() in (i.user_a,i.user_b) and private.is_romantic_discovery_enabled()
  order by i.introduced_at desc limit 20;
$$;
revoke all on function private.get_my_match_introductions() from public, anon, authenticated;
notify pgrst, 'reload schema';
