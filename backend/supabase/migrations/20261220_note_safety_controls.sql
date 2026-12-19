-- LOVE MATCH AI: server-enforced note safety, reports, and per-member conversation hiding.
-- Apply after 20261220_points_and_notes.sql.

create table if not exists public.member_reports (
  id uuid primary key default gen_random_uuid(),
  reporter_id uuid not null references auth.users(id) on delete cascade,
  reported_member_id uuid not null references auth.users(id) on delete cascade,
  thread_id uuid references public.note_threads(id) on delete set null,
  reason text not null check (reason in ('harassment', 'spam', 'fake_profile', 'inappropriate_content', 'other')),
  details text not null default '' check (char_length(details) <= 1000),
  created_at timestamptz not null default now(),
  status text not null default 'pending' check (status in ('pending', 'reviewing', 'resolved', 'dismissed')),
  check (reporter_id <> reported_member_id)
);

create index if not exists member_reports_pending_recent
  on public.member_reports(status, created_at desc);
create index if not exists member_reports_target_recent
  on public.member_reports(reported_member_id, created_at desc);

alter table public.member_reports enable row level security;
-- Reports are intentionally not readable by members and cannot be written directly by clients.
revoke all on public.member_reports from anon, authenticated;

create table if not exists public.note_thread_hides (
  user_id uuid not null references auth.users(id) on delete cascade,
  thread_id uuid not null references public.note_threads(id) on delete cascade,
  hidden_at timestamptz not null default now(),
  primary key (user_id, thread_id)
);
alter table public.note_thread_hides enable row level security;
revoke all on public.note_thread_hides from anon, authenticated;

create or replace function public.block_member(p_member_id uuid)
returns boolean
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_user uuid := auth.uid();
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  if p_member_id is null or p_member_id = v_user then raise exception 'invalid_member'; end if;
  if not exists (select 1 from auth.users u where u.id = p_member_id) then
    raise exception 'member_not_found';
  end if;
  insert into public.user_blocks(blocker_id, blocked_id)
    values (v_user, p_member_id) on conflict do nothing;
  return true;
end;
$$;

create or replace function public.unblock_member(p_member_id uuid)
returns boolean
language plpgsql
security definer
set search_path = public, auth
as $$
begin
  if auth.uid() is null then raise exception 'authentication_required'; end if;
  delete from public.user_blocks
   where blocker_id = auth.uid() and blocked_id = p_member_id;
  return true;
end;
$$;

create or replace function public.get_my_blocked_members()
returns table(member_id uuid, nickname text, blocked_at timestamptz)
language sql
stable
security definer
set search_path = public, auth
as $$
  select b.blocked_id, coalesce(p.nickname, '탈퇴한 회원'), b.created_at
    from public.user_blocks b
    left join public.profiles p on p.id = b.blocked_id
   where b.blocker_id = auth.uid()
   order by b.created_at desc
   limit 200;
$$;

create or replace function public.report_member(
  p_member_id uuid,
  p_reason text,
  p_details text default '',
  p_thread_id uuid default null
)
returns uuid
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_user uuid := auth.uid();
  v_report_id uuid;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  if p_member_id is null or p_member_id = v_user then raise exception 'invalid_member'; end if;
  if p_reason not in ('harassment', 'spam', 'fake_profile', 'inappropriate_content', 'other') then
    raise exception 'invalid_report_reason';
  end if;
  if char_length(coalesce(p_details, '')) > 1000 then raise exception 'report_details_too_long'; end if;
  if p_thread_id is not null and not exists (
    select 1 from public.note_threads t
     where t.id = p_thread_id
       and v_user in (t.member_one, t.member_two)
       and p_member_id in (t.member_one, t.member_two)
  ) then raise exception 'thread_not_found'; end if;

  -- Avoid repeated reports against the same member being submitted in a short burst.
  if exists (
    select 1 from public.member_reports r
     where r.reporter_id = v_user
       and r.reported_member_id = p_member_id
       and r.created_at > now() - interval '10 minutes'
  ) then raise exception 'duplicate_report_recently_submitted'; end if;

  insert into public.member_reports(reporter_id, reported_member_id, thread_id, reason, details)
  values (v_user, p_member_id, p_thread_id, p_reason, left(coalesce(p_details, ''), 1000))
  returning id into v_report_id;
  return v_report_id;
end;
$$;

create or replace function public.hide_note_thread(p_thread_id uuid)
returns boolean
language plpgsql
security definer
set search_path = public, auth
as $$
begin
  if auth.uid() is null then raise exception 'authentication_required'; end if;
  if not exists (
    select 1 from public.note_threads t
     where t.id = p_thread_id and auth.uid() in (t.member_one, t.member_two)
  ) then raise exception 'thread_not_found'; end if;
  insert into public.note_thread_hides(user_id, thread_id)
    values (auth.uid(), p_thread_id)
  on conflict (user_id, thread_id) do update set hidden_at = now();
  return true;
end;
$$;

-- A blocked relationship is excluded from both members' inbox lists.
create or replace function public.get_my_note_threads()
returns table(
  thread_id uuid,
  partner_id uuid,
  partner_nickname text,
  last_message_at timestamptz,
  last_message_preview text,
  unread_count bigint
)
language sql
stable
security definer
set search_path = public, auth
as $$
  select
    t.id,
    case when t.member_one = auth.uid() then t.member_two else t.member_one end,
    coalesce(p.nickname, 'LOVE MATCH 회원'),
    latest.created_at,
    left(latest.body, 120),
    (select count(*) from public.notes unread
      where unread.thread_id = t.id
        and unread.sender_id <> auth.uid()
        and unread.read_at is null)
  from public.note_threads t
  join public.profiles p
    on p.id = case when t.member_one = auth.uid() then t.member_two else t.member_one end
  join lateral (
    select n.created_at, n.body
      from public.notes n
     where n.thread_id = t.id
     order by n.created_at desc
     limit 1
  ) latest on true
  where auth.uid() in (t.member_one, t.member_two)
    and not exists (
      select 1 from public.user_blocks b
       where (b.blocker_id = t.member_one and b.blocked_id = t.member_two)
          or (b.blocker_id = t.member_two and b.blocked_id = t.member_one)
    )
    and not exists (
      select 1 from public.note_thread_hides h
       where h.user_id = auth.uid() and h.thread_id = t.id
    )
  order by latest.created_at desc
  limit 100;
$$;

create or replace function public.get_note_messages(p_thread_id uuid)
returns table(
  note_id uuid,
  sender_id uuid,
  body text,
  note_type text,
  created_at timestamptz,
  read_at timestamptz
)
language sql
stable
security definer
set search_path = public, auth
as $$
  select n.id, n.sender_id, n.body, n.note_type, n.created_at, n.read_at
    from public.notes n
    join public.note_threads t on t.id = n.thread_id
   where t.id = p_thread_id
     and auth.uid() in (t.member_one, t.member_two)
     and not exists (
       select 1 from public.user_blocks b
        where (b.blocker_id = t.member_one and b.blocked_id = t.member_two)
           or (b.blocker_id = t.member_two and b.blocked_id = t.member_one)
     )
     and not exists (
       select 1 from public.note_thread_hides h
        where h.user_id = auth.uid() and h.thread_id = t.id
     )
   order by n.created_at asc
   limit 300;
$$;

create or replace function public.mark_notes_read(p_thread_id uuid)
returns integer
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_updated integer;
begin
  if auth.uid() is null then raise exception 'authentication_required'; end if;
  if not exists (
    select 1 from public.note_threads t
     where t.id = p_thread_id
       and auth.uid() in (t.member_one, t.member_two)
       and not exists (
         select 1 from public.user_blocks b
          where (b.blocker_id = t.member_one and b.blocked_id = t.member_two)
             or (b.blocker_id = t.member_two and b.blocked_id = t.member_one)
       )
       and not exists (
         select 1 from public.note_thread_hides h
          where h.user_id = auth.uid() and h.thread_id = t.id
       )
  ) then raise exception 'thread_not_found'; end if;

  update public.notes n
     set read_at = now()
    from public.note_threads t
   where n.thread_id = t.id
     and t.id = p_thread_id
     and auth.uid() in (t.member_one, t.member_two)
     and n.sender_id <> auth.uid()
     and n.read_at is null;
  get diagnostics v_updated = row_count;
  return v_updated;
end;
$$;

revoke all on function public.block_member(uuid) from public, anon;
revoke all on function public.unblock_member(uuid) from public, anon;
revoke all on function public.get_my_blocked_members() from public, anon;
revoke all on function public.report_member(uuid, text, text, uuid) from public, anon;
revoke all on function public.hide_note_thread(uuid) from public, anon;
grant execute on function public.block_member(uuid) to authenticated;
grant execute on function public.unblock_member(uuid) to authenticated;
grant execute on function public.get_my_blocked_members() to authenticated;
grant execute on function public.report_member(uuid, text, text, uuid) to authenticated;
grant execute on function public.hide_note_thread(uuid) to authenticated;
grant execute on function public.get_my_note_threads() to authenticated;
grant execute on function public.get_note_messages(uuid) to authenticated;
grant execute on function public.mark_notes_read(uuid) to authenticated;
