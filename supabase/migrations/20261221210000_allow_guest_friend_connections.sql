-- Allow guest accounts to complete friend-only connections using their stable member ID.
-- Other relationship types, result sharing and growth records remain for permanent accounts.

create or replace function public.list_my_relationship_connections()
returns table(
  connection_id uuid,
  peer_id uuid,
  peer_nickname text,
  requester_relationship_type text,
  recipient_relationship_type text,
  status text,
  i_am_requester boolean,
  created_at timestamptz
)
language sql
stable
security definer
set search_path = ''
as $$
  select c.id,
         case when c.requester_id = auth.uid() then c.recipient_id else c.requester_id end,
         p.nickname,
         c.requester_relationship_type,
         c.recipient_relationship_type,
         c.status,
         c.requester_id = auth.uid(),
         c.created_at
  from public.relationship_connections c
  join public.profiles p
    on p.id = case when c.requester_id = auth.uid() then c.recipient_id else c.requester_id end
  where auth.uid() in (c.requester_id, c.recipient_id)
    and c.status in ('pending', 'accepted')
    and (
      coalesce((auth.jwt()->>'is_anonymous')::boolean, false) is false
      or (c.requester_relationship_type = 'friend'
          and coalesce(c.recipient_relationship_type, 'friend') = 'friend')
    )
  order by c.created_at desc
  limit 100
$$;

create or replace function public.respond_relationship_request(
  p_connection_id uuid,
  p_accept boolean,
  p_relationship_type text default null
)
returns boolean
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_is_guest boolean := coalesce((auth.jwt()->>'is_anonymous')::boolean, false);
  v_requester_type text;
begin
  if auth.uid() is null then
    raise exception 'authentication_required';
  end if;

  if p_accept and (p_relationship_type is null or p_relationship_type not in ('romantic','friend','family','coworker')) then
    raise exception 'invalid_relationship_type';
  end if;

  if v_is_guest then
    select c.requester_relationship_type into v_requester_type
    from public.relationship_connections c
    where c.id = p_connection_id and c.recipient_id = auth.uid() and c.status = 'pending';

    if not found then
      raise exception 'relationship_request_not_found';
    end if;

    if v_requester_type <> 'friend' or (p_accept and p_relationship_type <> 'friend') then
      raise exception 'guest_friend_only';
    end if;
  end if;

  update public.relationship_connections
  set status = case when p_accept then 'accepted' else 'declined' end,
      recipient_relationship_type = case when p_accept then p_relationship_type else null end,
      updated_at = now()
  where id = p_connection_id and recipient_id = auth.uid() and status = 'pending';

  if not found then
    raise exception 'relationship_request_not_found';
  end if;

  return true;
end;
$$;

create or replace function public.revoke_my_relationship_connection(p_connection_id uuid)
returns boolean
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_is_guest boolean := coalesce((auth.jwt()->>'is_anonymous')::boolean, false);
  v_requester_type text;
  v_recipient_type text;
begin
  if auth.uid() is null then
    raise exception 'authentication_required';
  end if;

  if v_is_guest then
    select c.requester_relationship_type, c.recipient_relationship_type
      into v_requester_type, v_recipient_type
    from public.relationship_connections c
    where c.id = p_connection_id
      and auth.uid() in (c.requester_id, c.recipient_id)
      and c.status in ('pending','accepted');

    if not found then
      raise exception 'relationship_connection_not_found';
    end if;

    if v_requester_type <> 'friend' or coalesce(v_recipient_type, 'friend') <> 'friend' then
      raise exception 'guest_friend_only';
    end if;
  end if;

  update public.relationship_connections
  set status='revoked', updated_at=now()
  where id=p_connection_id
    and auth.uid() in (requester_id, recipient_id)
    and status in ('pending','accepted');

  if not found then
    raise exception 'relationship_connection_not_found';
  end if;

  update public.relationship_result_shares
  set status='revoked', responded_at=now()
  where connection_id=p_connection_id and status in ('pending','accepted');

  update public.relationship_growth_entries
  set share_status='revoked', updated_at=now()
  where connection_id=p_connection_id and share_status in ('pending','accepted');

  return true;
end;
$$;

notify pgrst, 'reload schema';
