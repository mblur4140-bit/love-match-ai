-- LOVE MATCH AI: secure points, daily rewarded-ad credits, and letter-style notes.
-- Apply after 20261220_discovery_thresholds.sql. All balances and quotas are server-owned.

create table if not exists public.point_wallets (
  user_id uuid primary key references auth.users(id) on delete cascade,
  balance integer not null default 0 check (balance >= 0),
  updated_at timestamptz not null default now()
);

create table if not exists public.point_transactions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  delta integer not null check (delta <> 0),
  reason text not null,
  idempotency_key text not null,
  metadata jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now(),
  unique (user_id, idempotency_key)
);

create table if not exists public.rewarded_ad_events (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  ad_transaction_id text not null unique,
  points_awarded integer not null default 20 check (points_awarded = 20),
  created_at timestamptz not null default now()
);

create table if not exists public.note_threads (
  id uuid primary key default gen_random_uuid(),
  member_one uuid not null references auth.users(id) on delete cascade,
  member_two uuid not null references auth.users(id) on delete cascade,
  created_at timestamptz not null default now(),
  last_message_at timestamptz not null default now(),
  check (member_one < member_two),
  unique (member_one, member_two)
);

create table if not exists public.notes (
  id uuid primary key default gen_random_uuid(),
  thread_id uuid not null references public.note_threads(id) on delete cascade,
  sender_id uuid not null references auth.users(id) on delete cascade,
  body text not null check (char_length(btrim(body)) between 1 and 1000),
  note_type text not null default 'standard' check (note_type in ('standard', 'heart', 'special')),
  idempotency_key text not null,
  created_at timestamptz not null default now(),
  read_at timestamptz,
  unique (sender_id, idempotency_key)
);

create table if not exists public.daily_note_usage (
  user_id uuid not null references auth.users(id) on delete cascade,
  usage_date date not null,
  new_threads_free_used integer not null default 0 check (new_threads_free_used >= 0),
  replies_free_used integer not null default 0 check (replies_free_used >= 0),
  primary key (user_id, usage_date)
);

create index if not exists note_threads_member_one_recent on public.note_threads(member_one, last_message_at desc);
create index if not exists note_threads_member_two_recent on public.note_threads(member_two, last_message_at desc);
create index if not exists notes_thread_recent on public.notes(thread_id, created_at desc);
create index if not exists point_transactions_user_recent on public.point_transactions(user_id, created_at desc);

alter table public.point_wallets enable row level security;
alter table public.point_transactions enable row level security;
alter table public.rewarded_ad_events enable row level security;
alter table public.note_threads enable row level security;
alter table public.notes enable row level security;
alter table public.daily_note_usage enable row level security;

drop policy if exists "members read own point wallet" on public.point_wallets;
create policy "members read own point wallet" on public.point_wallets for select to authenticated using (user_id = auth.uid());
drop policy if exists "members read own point transactions" on public.point_transactions;
create policy "members read own point transactions" on public.point_transactions for select to authenticated using (user_id = auth.uid());
drop policy if exists "members read own rewarded ad events" on public.rewarded_ad_events;
create policy "members read own rewarded ad events" on public.rewarded_ad_events for select to authenticated using (user_id = auth.uid());
drop policy if exists "thread participants read threads" on public.note_threads;
create policy "thread participants read threads" on public.note_threads for select to authenticated using (auth.uid() in (member_one, member_two));
drop policy if exists "thread participants read notes" on public.notes;
create policy "thread participants read notes" on public.notes for select to authenticated using (
  exists (select 1 from public.note_threads t where t.id = thread_id and auth.uid() in (t.member_one, t.member_two))
);
drop policy if exists "members read own daily note usage" on public.daily_note_usage;
create policy "members read own daily note usage" on public.daily_note_usage for select to authenticated using (user_id = auth.uid());

-- No client-side INSERT/UPDATE/DELETE policies: wallets, quotas, threads and notes
-- are changed only through the transactional send_note RPC or trusted server functions.

create or replace function public.get_point_wallet()
returns table(balance integer, ads_watched_today integer, ads_remaining_today integer)
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_user uuid := auth.uid();
  v_today date := (now() at time zone 'Asia/Seoul')::date;
  v_ads integer;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  insert into public.point_wallets(user_id) values (v_user) on conflict do nothing;
  select count(*)::integer into v_ads
    from public.rewarded_ad_events
   where user_id = v_user and (created_at at time zone 'Asia/Seoul')::date = v_today;
  return query
    select w.balance, v_ads, greatest(0, 10 - v_ads)
      from public.point_wallets w where w.user_id = v_user;
end;
$$;

create or replace function public.grant_rewarded_ad_points(p_user_id uuid, p_ad_transaction_id text)
returns integer
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_today date := (now() at time zone 'Asia/Seoul')::date;
  v_count integer;
  v_balance integer;
begin
  if coalesce(auth.role(), '') <> 'service_role' then
    raise exception 'service_role_required';
  end if;
  if p_user_id is null or length(coalesce(p_ad_transaction_id, '')) < 8 then
    raise exception 'invalid_ad_reward';
  end if;

  perform pg_advisory_xact_lock(hashtextextended(p_user_id::text || v_today::text, 0));
  if exists (select 1 from public.rewarded_ad_events where ad_transaction_id = p_ad_transaction_id) then
    select balance into v_balance from public.point_wallets where user_id = p_user_id;
    return coalesce(v_balance, 0);
  end if;

  select count(*)::integer into v_count from public.rewarded_ad_events
   where user_id = p_user_id and (created_at at time zone 'Asia/Seoul')::date = v_today;
  if v_count >= 10 then raise exception 'daily_ad_limit_reached'; end if;

  insert into public.point_wallets(user_id, balance) values (p_user_id, 0)
    on conflict (user_id) do nothing;
  update public.point_wallets set balance = balance + 20, updated_at = now()
    where user_id = p_user_id returning balance into v_balance;
  insert into public.rewarded_ad_events(user_id, ad_transaction_id)
    values (p_user_id, p_ad_transaction_id);
  insert into public.point_transactions(user_id, delta, reason, idempotency_key, metadata)
    values (p_user_id, 20, 'rewarded_ad', 'ad:' || p_ad_transaction_id,
            jsonb_build_object('source', 'admob_ssv'));
  return v_balance;
end;
$$;

revoke all on function public.grant_rewarded_ad_points(uuid, text) from public, anon, authenticated;
grant execute on function public.grant_rewarded_ad_points(uuid, text) to service_role;
revoke all on function public.get_point_wallet() from public, anon;
grant execute on function public.get_point_wallet() to authenticated;

create or replace function public.send_note(
  p_recipient_id uuid,
  p_body text,
  p_note_type text default 'standard',
  p_idempotency_key text default null
)
returns table(note_id uuid, thread_id uuid, charged_points integer, wallet_balance integer, free_quota_used boolean)
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_sender uuid := auth.uid();
  v_a uuid;
  v_b uuid;
  v_thread uuid;
  v_existing boolean;
  v_today date := (now() at time zone 'Asia/Seoul')::date;
  v_new_used integer;
  v_reply_used integer;
  v_charge integer := 0;
  v_balance integer;
  v_free boolean := false;
  v_note_id uuid;
  v_key text := nullif(btrim(p_idempotency_key), '');
begin
  if v_sender is null then raise exception 'authentication_required'; end if;
  if p_recipient_id is null or p_recipient_id = v_sender then raise exception 'invalid_recipient'; end if;
  if length(btrim(coalesce(p_body, ''))) not between 1 and 1000 then raise exception 'invalid_note_body'; end if;
  if coalesce(p_note_type, 'standard') not in ('standard', 'heart', 'special') then raise exception 'invalid_note_type'; end if;
  if v_key is null or length(v_key) < 8 then raise exception 'idempotency_key_required'; end if;

  -- A repeated network request returns the original note without charging again.
  select n.id, n.thread_id into v_note_id, v_thread
    from public.notes n where n.sender_id = v_sender and n.idempotency_key = v_key;
  if v_note_id is not null then
    -- A retry after a lost network response must report the original charge,
    -- not a misleading zero-point send. The original transaction is never repeated.
    select balance into v_balance from public.point_wallets where user_id = v_sender;
    select coalesce(-delta, 0)::integer into v_charge
      from public.point_transactions
     where user_id = v_sender and idempotency_key = 'note:' || v_key;
    return query select v_note_id, v_thread, greatest(0, coalesce(v_charge, 0)),
                        coalesce(v_balance, 0), false;
    return;
  end if;

  if exists (select 1 from public.user_blocks b
      where (b.blocker_id = v_sender and b.blocked_id = p_recipient_id)
         or (b.blocker_id = p_recipient_id and b.blocked_id = v_sender)) then
    raise exception 'member_blocked';
  end if;

  if not public.can_view_profile(p_recipient_id) then raise exception 'profile_not_visible'; end if;
  if not exists (select 1 from public.profiles p where p.id = p_recipient_id and p.allow_messages) then
    raise exception 'recipient_not_accepting_messages';
  end if;

  v_a := least(v_sender, p_recipient_id);
  v_b := greatest(v_sender, p_recipient_id);
  -- Serialize simultaneous first messages between the same two members.
  perform pg_advisory_xact_lock(hashtextextended(v_a::text || ':' || v_b::text, 1));
  -- Apply the sender's own minimum compatibility threshold at send time as well.
  if not exists (
    select 1
      from public.profiles viewer
      join public.compatibility_scores score
        on score.viewer_id = viewer.id and score.profile_id = p_recipient_id
     where viewer.id = v_sender
       and score.similarity_percent >= viewer.minimum_match_percent
  ) then
    raise exception 'below_match_threshold';
  end if;
  select t.id into v_thread from public.note_threads t
    where t.member_one = v_a and t.member_two = v_b for update;
  v_existing := v_thread is not null;

  insert into public.daily_note_usage(user_id, usage_date)
    values (v_sender, v_today) on conflict do nothing;
  perform 1 from public.daily_note_usage
    where user_id = v_sender and usage_date = v_today for update;
  select new_threads_free_used, replies_free_used into v_new_used, v_reply_used
    from public.daily_note_usage where user_id = v_sender and usage_date = v_today;

  if v_existing then
    if v_reply_used < 3 then
      update public.daily_note_usage set replies_free_used = replies_free_used + 1
       where user_id = v_sender and usage_date = v_today;
      v_free := true;
    else
      v_charge := 10;
    end if;
  else
    if v_new_used < 3 then
      update public.daily_note_usage set new_threads_free_used = new_threads_free_used + 1
       where user_id = v_sender and usage_date = v_today;
      v_free := true;
    else
      v_charge := case coalesce(p_note_type, 'standard')
        when 'heart' then 30 when 'special' then 100 else 50 end;
    end if;
    insert into public.note_threads(member_one, member_two)
      values (v_a, v_b) returning id into v_thread;
  end if;

  insert into public.point_wallets(user_id, balance) values (v_sender, 0)
    on conflict (user_id) do nothing;
  select balance into v_balance from public.point_wallets where user_id = v_sender for update;
  if v_balance < v_charge then raise exception 'insufficient_points'; end if;
  if v_charge > 0 then
    update public.point_wallets set balance = balance - v_charge, updated_at = now()
      where user_id = v_sender returning balance into v_balance;
    insert into public.point_transactions(user_id, delta, reason, idempotency_key, metadata)
      values (v_sender, -v_charge, case when v_existing then 'note_reply' else 'new_note' end,
        'note:' || v_key, jsonb_build_object('recipient_id', p_recipient_id, 'note_type', p_note_type));
  end if;

  insert into public.notes(thread_id, sender_id, body, note_type, idempotency_key)
    values (v_thread, v_sender, btrim(p_body), coalesce(p_note_type, 'standard'), v_key)
    returning id into v_note_id;
  update public.note_threads set last_message_at = now() where id = v_thread;
  return query select v_note_id, v_thread, v_charge, coalesce(v_balance, 0), v_free;
end;
$$;

revoke all on function public.send_note(uuid, text, text, text) from public, anon;
grant execute on function public.send_note(uuid, text, text, text) to authenticated;

-- Authenticated clients may read only their own balance and history; all writes remain server-side.

 
-- Inbox reads are exposed through membership-checked RPCs; clients cannot update read_at directly.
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
     where t.id = p_thread_id and auth.uid() in (t.member_one, t.member_two)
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

revoke all on function public.get_my_note_threads() from public, anon;
revoke all on function public.get_note_messages(uuid) from public, anon;
revoke all on function public.mark_notes_read(uuid) from public, anon;
grant execute on function public.get_my_note_threads() to authenticated;
grant execute on function public.get_note_messages(uuid) to authenticated;
grant execute on function public.mark_notes_read(uuid) to authenticated;
