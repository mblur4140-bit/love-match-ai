-- Track foreground presence only for accepted friend connections.
create table if not exists private.friend_presence (
  user_id uuid primary key references auth.users(id) on delete cascade,
  last_seen_at timestamptz not null default now()
);
alter table private.friend_presence enable row level security;
revoke all on private.friend_presence from public, anon, authenticated;

create or replace function public.set_my_presence(p_online boolean)
returns void
language plpgsql
security definer
set search_path = ''
as $$
begin
  if auth.uid() is null then
    raise exception 'authentication_required';
  end if;

  if coalesce(p_online, false) then
    insert into private.friend_presence(user_id, last_seen_at)
    values (auth.uid(), now())
    on conflict (user_id) do update set last_seen_at = excluded.last_seen_at;
  else
    delete from private.friend_presence where user_id = auth.uid();
  end if;
end;
$$;

create or replace function public.list_my_friend_presence()
returns table(peer_id uuid, peer_nickname text, is_online boolean)
language sql
stable
security definer
set search_path = ''
as $$
  select
    case when c.requester_id = auth.uid() then c.recipient_id else c.requester_id end,
    p.nickname,
    coalesce(fp.last_seen_at >= now() - interval '90 seconds', false)
  from public.relationship_connections c
  join public.profiles p
    on p.id = case when c.requester_id = auth.uid() then c.recipient_id else c.requester_id end
  left join private.friend_presence fp
    on fp.user_id = case when c.requester_id = auth.uid() then c.recipient_id else c.requester_id end
  where auth.uid() in (c.requester_id, c.recipient_id)
    and c.status = 'accepted'
    and c.requester_relationship_type = 'friend'
    and c.recipient_relationship_type = 'friend'
  order by p.nickname
  limit 100;
$$;

revoke all on function public.set_my_presence(boolean) from public, anon;
revoke all on function public.list_my_friend_presence() from public, anon;
grant execute on function public.set_my_presence(boolean) to authenticated;
grant execute on function public.list_my_friend_presence() to authenticated;
