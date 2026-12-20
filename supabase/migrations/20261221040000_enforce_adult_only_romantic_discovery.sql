-- Store date of birth in a private schema and enforce 18+ for romantic discovery.
create table if not exists private.member_age_verification (
  user_id uuid primary key references auth.users(id) on delete cascade,
  birth_date date not null,
  created_at timestamptz not null default now(),
  constraint member_age_birth_date_not_future check (birth_date <= current_date)
);
alter table private.member_age_verification enable row level security;
revoke all on table private.member_age_verification from public, anon, authenticated;

create or replace function private.is_member_18_plus(p_member_id uuid)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (
    select 1
    from private.member_age_verification v
    where v.user_id = p_member_id
      and v.birth_date <= ((current_date - interval '18 years')::date)
  );
$$;
revoke all on function private.is_member_18_plus(uuid) from public, anon, authenticated;

create or replace function private.is_romantic_discovery_enabled()
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select auth.uid() is not null
    and private.is_member_18_plus(auth.uid())
    and coalesce((
      select f.enabled
      from private.app_feature_settings f
      where f.feature_key = 'romantic_discovery'
    ), false)
    and exists (
      select 1
      from public.profiles p
      join private.country_service_settings c on c.country_code = p.country_code
      where p.id = auth.uid()
        and c.enabled
        and c.romantic_discovery_enabled
        and not c.maintenance_mode
    );
$$;
revoke all on function private.is_romantic_discovery_enabled() from public, anon, authenticated;

create or replace function private.prevent_underage_romantic_opt_in()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if new.seeking_romantic is true and not private.is_member_18_plus(new.id) then
    raise exception using errcode = '42501', message = 'romantic_feature_requires_age_18';
  end if;
  return new;
end;
$$;
revoke all on function private.prevent_underage_romantic_opt_in() from public, anon, authenticated;
drop trigger if exists profiles_require_adult_for_romantic_opt_in on public.profiles;
create trigger profiles_require_adult_for_romantic_opt_in
before insert or update of seeking_romantic on public.profiles
for each row execute function private.prevent_underage_romantic_opt_in();

-- Existing accounts can register their date once; the exact date is never exposed by a public profile API.
create or replace function public.set_my_birth_date(p_birth_date text)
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
  insert into private.member_age_verification(user_id, birth_date)
  values (v_user, v_birth_date)
  on conflict (user_id) do nothing;
  if not found then raise exception 'birth_date_already_set_contact_support'; end if;
end;
$$;
revoke all on function public.set_my_birth_date(text) from public;
grant execute on function public.set_my_birth_date(text) to authenticated;

create or replace function public.get_my_age_status()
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
revoke all on function public.get_my_age_status() from public;
grant execute on function public.get_my_age_status() to authenticated;

-- New signups must provide a real calendar date. Under-18 members may use
-- non-romantic parts of the app, but cannot opt into romantic discovery.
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

-- Both sides must be adults before a profile can enter romantic discovery.
create or replace function private.get_discoverable_profiles(result_limit integer default 30)
returns table(member_id uuid, nickname text, introduction text, avatar_url text, avatar_gender text, avatar_style integer, interests text[], allow_messages boolean, similarity_percent integer)
language sql stable security definer set search_path = ''
as $$
  select p.id,p.nickname,p.introduction,p.avatar_url,p.avatar_gender,p.avatar_style,
    p.interests,p.allow_messages,s.similarity_percent
  from public.profiles p
  join public.compatibility_scores s on s.viewer_id=auth.uid() and s.profile_id=p.id
  join public.profiles viewer on viewer.id=auth.uid()
  where auth.uid() is not null
    and private.is_romantic_discovery_enabled()
    and private.is_member_18_plus(p.id)
    and viewer.seeking_romantic is true
    and p.seeking_romantic is true
    and p.country_code=viewer.country_code
    and p.id<>auth.uid()
    and public.can_view_profile(p.id)
    and s.similarity_percent>=viewer.minimum_match_percent
  order by s.similarity_percent desc,p.updated_at desc
  limit greatest(1,least(coalesce(result_limit,30),50));
$$;

create or replace function private.get_discoverable_profiles(
  result_limit integer default 30,
  minimum_core_level integer default 1,
  minimum_match_score integer default 80
)
returns table(member_id uuid,nickname text,introduction text,avatar_gender text,avatar_style integer,avatar_url text,interests text[],allow_messages boolean,similarity_percent integer,love_assessment_level integer,core_assessment_level integer)
language sql stable security definer set search_path = ''
as $$
  select p.id,p.nickname,p.introduction,p.avatar_gender,p.avatar_style,p.avatar_url,
    p.interests,p.allow_messages,s.similarity_percent,p.love_assessment_level,p.core_assessment_level
  from public.profiles p
  join public.compatibility_scores s on s.viewer_id=auth.uid() and s.profile_id=p.id
  join public.profiles viewer on viewer.id=auth.uid()
  where auth.uid() is not null
    and private.is_romantic_discovery_enabled()
    and private.is_member_18_plus(p.id)
    and p.id<>auth.uid()
    and p.country_code=viewer.country_code
    and p.seeking_romantic is true
    and viewer.seeking_romantic is true
    and public.can_view_profile(p.id)
    and p.core_assessment_level>=greatest(1,least(coalesce(minimum_core_level,1),3))
    and s.similarity_percent>=greatest(greatest(60,least(coalesce(minimum_match_score,80),100)),coalesce(viewer.minimum_match_percent,80))
  order by s.similarity_percent desc,p.updated_at desc
  limit greatest(1,least(coalesce(result_limit,30),50));
$$;

create or replace function private.get_my_match_queue()
returns table(eligible_count bigint,candidate_id uuid,nickname text,avatar_gender text,avatar_style integer,compatibility_score integer,core_level integer,love_level integer)
language sql stable security definer set search_path = ''
as $$
  with mine as (
    select p.id,p.core_assessment_level core_level,p.love_assessment_level love_level,
      p.visibility,p.seeking_romantic,coalesce(mp.enabled,false) enabled,
      coalesce(mp.minimum_score,p.minimum_match_percent,80) minimum_score,
      coalesce(mp.minimum_core_level,1) minimum_core_level,
      coalesce(mp.minimum_love_level,1) minimum_love_level
    from public.profiles p left join public.match_preferences mp on mp.user_id=p.id
    where p.id=auth.uid() and private.is_romantic_discovery_enabled()
  ), eligible as (
    select p.id,p.nickname,p.avatar_gender,p.avatar_style,
      least(own_score.similarity_percent,reverse_score.similarity_percent)::integer score,
      p.core_assessment_level core_level,p.love_assessment_level love_level
    from mine m
    join public.match_preferences their_pref on their_pref.user_id<>m.id and their_pref.enabled
    join public.profiles p on p.id=their_pref.user_id
    join public.compatibility_scores own_score on own_score.viewer_id=m.id and own_score.profile_id=p.id
    join public.compatibility_scores reverse_score on reverse_score.viewer_id=p.id and reverse_score.profile_id=m.id
    join public.match_preferences my_pref on my_pref.user_id=m.id and my_pref.enabled
    where m.enabled and m.seeking_romantic and p.seeking_romantic is true
      and private.is_member_18_plus(p.id)
      and p.id<>m.id
      and own_score.similarity_percent>=greatest(m.minimum_score,my_pref.minimum_score,their_pref.minimum_score)
      and reverse_score.similarity_percent>=greatest(my_pref.minimum_score,their_pref.minimum_score)
      and p.core_assessment_level>=my_pref.minimum_core_level
      and p.core_assessment_level>=their_pref.minimum_core_level
      and p.love_assessment_level>=my_pref.minimum_love_level
      and p.love_assessment_level>=their_pref.minimum_love_level
      and m.core_level>=their_pref.minimum_core_level
      and m.love_level>=their_pref.minimum_love_level
      and p.allow_messages and public.can_view_profile(p.id)
      and (m.visibility='all_members' or (m.visibility='high_compatibility_only' and reverse_score.similarity_percent>=their_pref.minimum_score))
      and (p.visibility='all_members' or (p.visibility='high_compatibility_only' and reverse_score.similarity_percent>=their_pref.minimum_score))
      and not exists(select 1 from public.user_blocks b where
        (b.blocker_id=m.id and b.blocked_id=p.id) or (b.blocker_id=p.id and b.blocked_id=m.id))
      and not exists(select 1 from public.match_introductions i where i.user_a=least(m.id,p.id) and i.user_b=greatest(m.id,p.id))
      and not exists(select 1 from public.matches mt where mt.status in ('pending','confirmed') and
        ((mt.user_a=m.id and mt.user_b=p.id) or (mt.user_b=m.id and mt.user_a=p.id)))
  )
  select count(*) over(),e.id,e.nickname,e.avatar_gender,e.avatar_style,e.score,e.core_level,e.love_level
  from eligible e order by e.score desc,e.core_level desc,e.love_level desc limit 5;
$$;

-- Prevent scheduled introduction generation from creating a pair unless both members are 18+.
create or replace function private.skip_non_adult_match_introduction()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if not private.is_member_18_plus(new.user_a)
     or not private.is_member_18_plus(new.user_b) then
    return null;
  end if;
  return new;
end;
$$;
revoke all on function private.skip_non_adult_match_introduction() from public, anon, authenticated;
drop trigger if exists match_introductions_require_adult_members on public.match_introductions;
create trigger match_introductions_require_adult_members
before insert on public.match_introductions
for each row execute function private.skip_non_adult_match_introduction();

create or replace function private.prevent_non_adult_introduction_acceptance()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if (new.user_a_accepted is true or new.user_b_accepted is true or new.status='confirmed')
     and (not private.is_member_18_plus(new.user_a) or not private.is_member_18_plus(new.user_b)) then
    raise exception using errcode='42501', message='romantic_feature_requires_age_18';
  end if;
  return new;
end;
$$;
revoke all on function private.prevent_non_adult_introduction_acceptance() from public, anon, authenticated;
drop trigger if exists match_introductions_acceptance_requires_adults on public.match_introductions;
create trigger match_introductions_acceptance_requires_adults
before update of user_a_accepted,user_b_accepted,status on public.match_introductions
for each row execute function private.prevent_non_adult_introduction_acceptance();

notify pgrst, 'reload schema';
