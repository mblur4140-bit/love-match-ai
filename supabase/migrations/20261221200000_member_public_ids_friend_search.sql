-- Stable public member IDs and exact-ID friend discovery.
-- Existing invitation codes remain available as a compatibility path.

alter table public.profiles
  add column if not exists public_id text;

update public.profiles
set public_id = 'LOVE-' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 8))
where public_id is null;

alter table public.profiles
  alter column public_id set default ('LOVE-' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 8))),
  alter column public_id set not null;

create unique index if not exists profiles_public_id_uidx
  on public.profiles (public_id);

alter table public.profiles
  drop constraint if exists profiles_public_id_format_check;
alter table public.profiles
  add constraint profiles_public_id_format_check
  check (public_id ~ '^LOVE-[A-F0-9]{8}$');

create or replace function public.get_my_member_id()
returns text
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_id text;
begin
  if auth.uid() is null then
    raise exception 'authentication_required';
  end if;
  select p.public_id into v_id
  from public.profiles p
  where p.id = auth.uid();
  if v_id is null then
    raise exception 'member_id_not_found';
  end if;
  return v_id;
end;
$$;

revoke all on function public.get_my_member_id() from public, anon;
grant execute on function public.get_my_member_id() to authenticated;

create or replace function public.search_member_by_public_id(p_public_id text)
returns table(user_id uuid, nickname text, public_id text)
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_lookup text := upper(trim(coalesce(p_public_id, '')));
begin
  if auth.uid() is null then
    raise exception 'authentication_required';
  end if;
  if v_lookup !~ '^LOVE-[A-F0-9]{8}$' then
    raise exception 'invalid_member_id_format';
  end if;
  return query
  select p.id, coalesce(nullif(p.nickname, ''), 'LOVE MATCH AI 회원'), p.public_id
  from public.profiles p
  where p.public_id = v_lookup
    and p.id <> auth.uid()
  limit 1;
end;
$$;

revoke all on function public.search_member_by_public_id(text) from public, anon;
grant execute on function public.search_member_by_public_id(text) to authenticated;

create or replace function public.create_relationship_request_by_public_id(
  p_public_id text,
  p_relationship_type text
)
returns uuid
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_recipient uuid;
  v_id uuid;
  v_is_guest boolean := coalesce((auth.jwt()->>'is_anonymous')::boolean, false);
  v_lookup text := upper(trim(coalesce(p_public_id, '')));
begin
  if auth.uid() is null then
    raise exception 'authentication_required';
  end if;
  if p_relationship_type not in ('romantic','friend','family','coworker') then
    raise exception 'invalid_relationship_type';
  end if;
  if v_is_guest and p_relationship_type <> 'friend' then
    raise exception 'guest_friend_only';
  end if;
  if v_lookup !~ '^LOVE-[A-F0-9]{8}$' then
    raise exception 'invalid_member_id_format';
  end if;
  select p.id into v_recipient
  from public.profiles p
  where p.public_id = v_lookup;
  if v_recipient is null then
    raise exception 'member_id_not_found';
  end if;
  if v_recipient = auth.uid() then
    raise exception 'cannot_connect_self';
  end if;
  if exists (
    select 1 from public.relationship_connections c
    where least(c.requester_id, c.recipient_id) = least(auth.uid(), v_recipient)
      and greatest(c.requester_id, c.recipient_id) = greatest(auth.uid(), v_recipient)
      and c.status in ('pending','accepted')
  ) then
    raise exception 'relationship_already_exists';
  end if;
  insert into public.relationship_connections(requester_id, recipient_id, requester_relationship_type)
  values(auth.uid(), v_recipient, p_relationship_type)
  returning id into v_id;
  return v_id;
end;
$$;

revoke all on function public.create_relationship_request_by_public_id(text, text) from public, anon;
grant execute on function public.create_relationship_request_by_public_id(text, text) to authenticated;

notify pgrst, 'reload schema';
