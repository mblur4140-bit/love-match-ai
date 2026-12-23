-- LOVE MATCH AI: reciprocal match queue, opt-in introductions, and mutual consent.
-- Apply after the discovery and points/notes migrations.
-- This migration creates server-side primitives; a scheduled trusted worker must call
-- generate_match_introductions() to deliver introductions automatically.

create table if not exists public.match_preferences (
  user_id uuid primary key references auth.users(id) on delete cascade,
  enabled boolean not null default false,
  minimum_score integer not null default 80 check (minimum_score between 60 and 100),
  minimum_core_level integer not null default 1 check (minimum_core_level between 1 and 3),
  minimum_love_level integer not null default 1 check (minimum_love_level between 1 and 3),
  daily_introduction_limit integer not null default 2 check (daily_introduction_limit between 1 and 5),
  updated_at timestamptz not null default now()
);

create table if not exists public.match_introductions (
  id uuid primary key default gen_random_uuid(),
  user_a uuid not null references auth.users(id) on delete cascade,
  user_b uuid not null references auth.users(id) on delete cascade,
  compatibility_score integer not null check (compatibility_score between 0 and 100),
  status text not null default 'pending' check (status in ('pending','confirmed','declined','expired')),
  user_a_accepted boolean,
  user_b_accepted boolean,
  introduced_at timestamptz not null default now(),
  responded_at timestamptz,
  check (user_a < user_b),
  unique(user_a, user_b)
);

create index if not exists match_introductions_user_a_recent on public.match_introductions(user_a, introduced_at desc);
create index if not exists match_introductions_user_b_recent on public.match_introductions(user_b, introduced_at desc);

alter table public.match_preferences enable row level security;
alter table public.match_introductions enable row level security;

drop policy if exists "members read own match preferences" on public.match_preferences;
create policy "members read own match preferences" on public.match_preferences
  for select to authenticated using (user_id = auth.uid());

drop policy if exists "members read own introductions" on public.match_introductions;
create policy "members read own introductions" on public.match_introductions
  for select to authenticated using (auth.uid() in (user_a, user_b));

-- Writes to preferences and introductions are available only through validated RPCs.
revoke all on public.match_preferences from anon, authenticated;
grant select on public.match_preferences to authenticated;
revoke all on public.match_introductions from anon, authenticated;
grant select on public.match_introductions to authenticated;

create or replace function public.set_my_match_preferences(
  p_enabled boolean,
  p_minimum_score integer default 80,
  p_minimum_core_level integer default 1,
  p_minimum_love_level integer default 1
)
returns void
language plpgsql
security definer
set search_path = public, auth
as $$
declare v_user uuid := auth.uid();
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  insert into public.match_preferences(user_id, enabled, minimum_score, minimum_core_level, minimum_love_level)
  values (v_user, coalesce(p_enabled,false),
    greatest(60,least(coalesce(p_minimum_score,80),100)),
    greatest(1,least(coalesce(p_minimum_core_level,1),3)),
    greatest(1,least(coalesce(p_minimum_love_level,1),3)))
  on conflict(user_id) do update set
    enabled = excluded.enabled,
    minimum_score = excluded.minimum_score,
    minimum_core_level = excluded.minimum_core_level,
    minimum_love_level = excluded.minimum_love_level,
    updated_at = now();
end;
$$;


create or replace function public.get_my_match_preferences()
returns table(enabled boolean, minimum_score integer, minimum_core_level integer, minimum_love_level integer)
language sql
stable
security definer
set search_path = public, auth
as $$
  select coalesce(mp.enabled,false), coalesce(mp.minimum_score,80),
    coalesce(mp.minimum_core_level,1), coalesce(mp.minimum_love_level,1)
  from (select auth.uid() user_id) me
  left join public.match_preferences mp on mp.user_id=me.user_id
  where me.user_id is not null;
$$;

revoke all on function public.get_my_match_preferences() from public,anon;
grant execute on function public.get_my_match_preferences() to authenticated;

create or replace function public.get_my_match_queue()
returns table(
  eligible_count bigint,
  candidate_id uuid,
  nickname text,
  avatar_gender text,
  avatar_style integer,
  compatibility_score integer,
  core_level integer,
  love_level integer
)
language sql
stable
security definer
set search_path = public, auth
as $$
  with mine as (
    select p.id, coalesce(mp.enabled,false) enabled,
      coalesce(mp.minimum_score,p.minimum_match_percent,80) minimum_score,
      coalesce(mp.minimum_core_level,1) minimum_core_level,
      coalesce(mp.minimum_love_level,1) minimum_love_level
    from public.profiles p
    left join public.match_preferences mp on mp.user_id=p.id
    where p.id=auth.uid()
  ), eligible as (
    select p.id, p.nickname, p.avatar_gender, p.avatar_style,
      least(own_score.similarity_percent, reverse_score.similarity_percent)::integer score,
      p.core_assessment_level core_level, p.love_assessment_level love_level
    from mine m
    join public.match_preferences their_pref on their_pref.user_id<>m.id and their_pref.enabled
    join public.profiles p on p.id=their_pref.user_id
    join public.compatibility_scores own_score
      on own_score.viewer_id=m.id and own_score.profile_id=p.id
    join public.compatibility_scores reverse_score
      on reverse_score.viewer_id=p.id and reverse_score.profile_id=m.id
    join public.match_preferences my_pref on my_pref.user_id=m.id and my_pref.enabled
    where m.enabled
      and p.id<>m.id
      and own_score.similarity_percent >= greatest(m.minimum_score,my_pref.minimum_score,their_pref.minimum_score)
      and reverse_score.similarity_percent >= greatest(my_pref.minimum_score,their_pref.minimum_score)
      and p.core_assessment_level >= my_pref.minimum_core_level
      and p.core_assessment_level >= their_pref.minimum_core_level
      and p.love_assessment_level >= my_pref.minimum_love_level
      and p.love_assessment_level >= their_pref.minimum_love_level
      and p.allow_messages
      and public.can_view_profile(p.id)
      and (p.visibility='all_members' or
        (p.visibility='high_compatibility_only' and reverse_score.similarity_percent >= their_pref.minimum_score))
      and not exists(select 1 from public.user_blocks b
        where (b.blocker_id=m.id and b.blocked_id=p.id)
           or (b.blocker_id=p.id and b.blocked_id=m.id))
      and not exists(select 1 from public.match_introductions i
        where i.user_a=least(m.id,p.id) and i.user_b=greatest(m.id,p.id))
      and not exists(select 1 from public.matches mt
        where mt.status in ('pending','confirmed') and
          ((mt.user_a=m.id and mt.user_b=p.id) or (mt.user_b=m.id and mt.user_a=p.id)))
  )
  select count(*) over(), e.id, e.nickname, e.avatar_gender, e.avatar_style,
    e.score, e.core_level, e.love_level
  from eligible e
  order by e.score desc, e.core_level desc, e.love_level desc
  limit 5;
$$;

-- Trusted worker calls this periodically. It creates at most two new introductions
-- per member per Korea-local day, respects reciprocal thresholds, blocks and opt-in.
create or replace function public.generate_match_introductions()
returns integer
language plpgsql
security definer
set search_path = public, auth
as $$
declare v_created integer := 0;
begin
  if coalesce(auth.role(),'') <> 'service_role' then raise exception 'service_role_required'; end if;

  with base as (
    select a.user_id user_a, b.user_id user_b,
      least(sa.similarity_percent,sb.similarity_percent)::integer score
    from public.match_preferences a
    join public.match_preferences b on a.user_id < b.user_id
    join public.profiles pa on pa.id=a.user_id
    join public.profiles pb on pb.id=b.user_id
    join public.compatibility_scores sa on sa.viewer_id=a.user_id and sa.profile_id=b.user_id
    join public.compatibility_scores sb on sb.viewer_id=b.user_id and sb.profile_id=a.user_id
    where a.enabled and b.enabled
      and sa.similarity_percent >= greatest(a.minimum_score,b.minimum_score)
      and sb.similarity_percent >= greatest(a.minimum_score,b.minimum_score)
      and pa.core_assessment_level >= greatest(a.minimum_core_level,b.minimum_core_level)
      and pb.core_assessment_level >= greatest(a.minimum_core_level,b.minimum_core_level)
      and pa.love_assessment_level >= greatest(a.minimum_love_level,b.minimum_love_level)
      and pb.love_assessment_level >= greatest(a.minimum_love_level,b.minimum_love_level)
      and pa.allow_messages and pb.allow_messages
      and (pa.visibility='all_members' or (pa.visibility='high_compatibility_only' and sb.similarity_percent >= a.minimum_score))
      and (pb.visibility='all_members' or (pb.visibility='high_compatibility_only' and sa.similarity_percent >= b.minimum_score))
      and not exists(select 1 from public.user_blocks x where
        (x.blocker_id=a.user_id and x.blocked_id=b.user_id) or
        (x.blocker_id=b.user_id and x.blocked_id=a.user_id))
      and not exists(select 1 from public.match_introductions i where i.user_a=a.user_id and i.user_b=b.user_id)
      and not exists(select 1 from public.matches mt where mt.status in ('pending','confirmed')
        and mt.user_a=a.user_id and mt.user_b=b.user_id)
  ), ranked as (
    select base.*,
      row_number() over(partition by user_a order by score desc, user_b) rank_a,
      row_number() over(partition by user_b order by score desc, user_a) rank_b,
      (select count(*)::integer from public.match_introductions i
        where (i.user_a=base.user_a or i.user_b=base.user_a)
          and (i.introduced_at at time zone 'Asia/Seoul')::date=(now() at time zone 'Asia/Seoul')::date) used_a,
      (select count(*)::integer from public.match_introductions i
        where (i.user_a=base.user_b or i.user_b=base.user_b)
          and (i.introduced_at at time zone 'Asia/Seoul')::date=(now() at time zone 'Asia/Seoul')::date) used_b
    from base
  ), inserted as (
    insert into public.match_introductions(user_a,user_b,compatibility_score)
    select user_a,user_b,score from ranked
    where rank_a <= greatest(0,2-used_a) and rank_b <= greatest(0,2-used_b)
    order by score desc
    on conflict(user_a,user_b) do nothing
    returning id
  )
  select count(*)::integer into v_created from inserted;
  return v_created;
end;
$$;


create or replace function public.get_my_match_introductions()
returns table(introduction_id uuid, partner_id uuid, partner_nickname text, compatibility_score integer,
  status text, my_response boolean, other_response boolean, introduced_at timestamptz)
language sql
stable
security definer
set search_path = public, auth
as $$
  select i.id, p.id, p.nickname, i.compatibility_score, i.status,
    case when i.user_a=auth.uid() then i.user_a_accepted else i.user_b_accepted end,
    case when i.user_a=auth.uid() then i.user_b_accepted else i.user_a_accepted end,
    i.introduced_at
  from public.match_introductions i
  join public.profiles p on p.id=case when i.user_a=auth.uid() then i.user_b else i.user_a end
  where auth.uid() in (i.user_a,i.user_b)
  order by i.introduced_at desc
  limit 20;
$$;

revoke all on function public.get_my_match_introductions() from public,anon;
grant execute on function public.get_my_match_introductions() to authenticated;

create or replace function public.respond_to_match_introduction(
  p_introduction_id uuid,
  p_accept boolean
)
returns table(result_status text, thread_id uuid)
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_user uuid := auth.uid();
  v_intro public.match_introductions%rowtype;
  v_thread uuid;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  select * into v_intro from public.match_introductions
   where id=p_introduction_id and v_user in (user_a,user_b)
   for update;
  if not found then raise exception 'introduction_not_found'; end if;
  if v_intro.status <> 'pending' then
    return query select v_intro.status, null::uuid; return;
  end if;

  if p_accept then
    update public.match_introductions
      set user_a_accepted=case when user_a=v_user then true else user_a_accepted end,
          user_b_accepted=case when user_b=v_user then true else user_b_accepted end
      where id=p_introduction_id returning * into v_intro;
  else
    update public.match_introductions set status='declined',
      user_a_accepted=case when user_a=v_user then false else user_a_accepted end,
      user_b_accepted=case when user_b=v_user then false else user_b_accepted end,
      responded_at=now()
      where id=p_introduction_id returning * into v_intro;
    return query select 'declined'::text, null::uuid; return;
  end if;

  if v_intro.user_a_accepted is true and v_intro.user_b_accepted is true then
    update public.match_introductions set status='confirmed', responded_at=now()
      where id=p_introduction_id;
    insert into public.matches(user_a,user_b,status)
      values(v_intro.user_a,v_intro.user_b,'confirmed')
      on conflict(user_a,user_b) do update set status='confirmed';
    insert into public.note_threads(member_one,member_two)
      values(v_intro.user_a,v_intro.user_b)
      on conflict(member_one,member_two) do update set last_message_at=public.note_threads.last_message_at
      returning id into v_thread;
    return query select 'confirmed'::text, v_thread; return;
  end if;

  return query select 'waiting_for_other_member'::text, null::uuid;
end;
$$;

revoke all on function public.set_my_match_preferences(boolean,integer,integer,integer) from public,anon;
grant execute on function public.set_my_match_preferences(boolean,integer,integer,integer) to authenticated;
revoke all on function public.get_my_match_queue() from public,anon;
grant execute on function public.get_my_match_queue() to authenticated;
revoke all on function public.generate_match_introductions() from public,anon,authenticated;
grant execute on function public.generate_match_introductions() to service_role;
revoke all on function public.respond_to_match_introduction(uuid,boolean) from public,anon;
grant execute on function public.respond_to_match_introduction(uuid,boolean) to authenticated;
