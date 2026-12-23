create table if not exists public.relationship_invite_codes (
  user_id uuid primary key references auth.users(id) on delete cascade,
  invite_code text not null unique,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create table if not exists public.relationship_connections (
  id uuid primary key default gen_random_uuid(),
  requester_id uuid not null references auth.users(id) on delete cascade,
  recipient_id uuid not null references auth.users(id) on delete cascade,
  requester_relationship_type text not null check (requester_relationship_type in ('romantic','friend','family','coworker')),
  recipient_relationship_type text check (recipient_relationship_type in ('romantic','friend','family','coworker')),
  status text not null default 'pending' check (status in ('pending','accepted','declined','revoked')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  check (requester_id <> recipient_id)
);
create unique index if not exists relationship_connections_active_pair
on public.relationship_connections (least(requester_id,recipient_id), greatest(requester_id,recipient_id))
where status in ('pending','accepted');

create table if not exists public.relationship_result_shares (
  id uuid primary key default gen_random_uuid(),
  connection_id uuid not null references public.relationship_connections(id) on delete cascade,
  owner_id uuid not null references auth.users(id) on delete cascade,
  recipient_id uuid not null references auth.users(id) on delete cascade,
  assessment_context text not null check (assessment_context in ('core','romantic','friend','family','coworker')),
  result_summary jsonb not null,
  status text not null default 'pending' check (status in ('pending','accepted','declined','revoked')),
  created_at timestamptz not null default now(),
  responded_at timestamptz,
  check (owner_id <> recipient_id),
  check (octet_length(result_summary::text) <= 12000)
);
create index if not exists relationship_result_shares_connection_idx
on public.relationship_result_shares(connection_id,created_at desc);

create table if not exists public.relationship_growth_entries (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  connection_id uuid references public.relationship_connections(id) on delete set null,
  relationship_context text not null check (relationship_context in ('self','romantic','friend','family','coworker')),
  title text not null check (char_length(title) between 1 and 80),
  body text not null check (char_length(body) between 1 and 2000),
  share_status text not null default 'private' check (share_status in ('private','pending','accepted','declined','revoked')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index if not exists relationship_growth_entries_owner_idx
on public.relationship_growth_entries(owner_id,created_at desc);

alter table public.relationship_invite_codes enable row level security;
alter table public.relationship_connections enable row level security;
alter table public.relationship_result_shares enable row level security;
alter table public.relationship_growth_entries enable row level security;
revoke all on public.relationship_invite_codes,public.relationship_connections,public.relationship_result_shares,public.relationship_growth_entries from anon,authenticated,public;

create or replace function public.get_my_relationship_invite_code()
returns text language plpgsql security definer set search_path=''
as $$
declare v_code text;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 insert into public.relationship_invite_codes(user_id,invite_code)
 values(auth.uid(),upper(substr(replace(gen_random_uuid()::text,'-',''),1,10)))
 on conflict(user_id) do update set updated_at=now()
 returning invite_code into v_code;
 return v_code;
end $$;

create or replace function public.create_relationship_request(p_invite_code text,p_relationship_type text)
returns uuid language plpgsql security definer set search_path=''
as $$
declare v_recipient uuid; v_id uuid;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 if p_relationship_type not in ('romantic','friend','family','coworker') then raise exception 'invalid_relationship_type'; end if;
 select user_id into v_recipient from public.relationship_invite_codes where invite_code=upper(trim(p_invite_code));
 if v_recipient is null then raise exception 'invite_code_not_found'; end if;
 if v_recipient=auth.uid() then raise exception 'cannot_connect_self'; end if;
 if exists(select 1 from public.relationship_connections c
   where least(c.requester_id,c.recipient_id)=least(auth.uid(),v_recipient)
     and greatest(c.requester_id,c.recipient_id)=greatest(auth.uid(),v_recipient)
     and c.status in ('pending','accepted')) then raise exception 'relationship_already_exists'; end if;
 insert into public.relationship_connections(requester_id,recipient_id,requester_relationship_type)
 values(auth.uid(),v_recipient,p_relationship_type) returning id into v_id;
 return v_id;
end $$;

create or replace function public.respond_relationship_request(p_connection_id uuid,p_accept boolean,p_relationship_type text default null)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 if p_accept and (p_relationship_type is null or p_relationship_type not in ('romantic','friend','family','coworker')) then raise exception 'invalid_relationship_type'; end if;
 update public.relationship_connections
 set status=case when p_accept then 'accepted' else 'declined' end,
     recipient_relationship_type=case when p_accept then p_relationship_type else null end,
     updated_at=now()
 where id=p_connection_id and recipient_id=auth.uid() and status='pending';
 if not found then raise exception 'relationship_request_not_found'; end if;
 return true;
end $$;

create or replace function public.list_my_relationship_connections()
returns table(connection_id uuid,peer_id uuid,peer_nickname text,requester_relationship_type text,
 recipient_relationship_type text,status text,i_am_requester boolean,created_at timestamptz)
language sql stable security definer set search_path=''
as $$
 select c.id,case when c.requester_id=auth.uid() then c.recipient_id else c.requester_id end,
        p.nickname,c.requester_relationship_type,c.recipient_relationship_type,c.status,
        c.requester_id=auth.uid(),c.created_at
 from public.relationship_connections c
 join public.profiles p on p.id=case when c.requester_id=auth.uid() then c.recipient_id else c.requester_id end
 where auth.uid() in (c.requester_id,c.recipient_id)
   and c.status in ('pending','accepted')
 order by c.created_at desc limit 100
$$;

create or replace function public.create_relationship_result_share(
 p_connection_id uuid,p_assessment_context text,p_result_summary jsonb)
returns uuid language plpgsql security definer set search_path=''
as $$
declare v_peer uuid; v_id uuid;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 if p_assessment_context not in ('core','romantic','friend','family','coworker') then raise exception 'invalid_assessment_context'; end if;
 if p_result_summary is null or octet_length(p_result_summary::text)>12000 then raise exception 'invalid_result_summary'; end if;
 select case when requester_id=auth.uid() then recipient_id else requester_id end into v_peer
 from public.relationship_connections where id=p_connection_id and auth.uid() in (requester_id,recipient_id) and status='accepted';
 if v_peer is null then raise exception 'accepted_relationship_required'; end if;
 insert into public.relationship_result_shares(connection_id,owner_id,recipient_id,assessment_context,result_summary)
 values(p_connection_id,auth.uid(),v_peer,p_assessment_context,p_result_summary) returning id into v_id;
 return v_id;
end $$;

create or replace function public.respond_relationship_result_share(p_share_id uuid,p_accept boolean)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 update public.relationship_result_shares set status=case when p_accept then 'accepted' else 'declined' end,responded_at=now()
 where id=p_share_id and recipient_id=auth.uid() and status='pending';
 if not found then raise exception 'share_request_not_found'; end if;
 return true;
end $$;

create or replace function public.list_my_relationship_result_shares()
returns table(share_id uuid,connection_id uuid,owner_id uuid,recipient_id uuid,peer_nickname text,
 assessment_context text,result_summary jsonb,status text,created_at timestamptz,i_am_owner boolean)
language sql stable security definer set search_path=''
as $$
 select s.id,s.connection_id,s.owner_id,s.recipient_id,
        p.nickname,s.assessment_context,
        case when s.owner_id=auth.uid() then s.result_summary else s.result_summary end,
        s.status,s.created_at,s.owner_id=auth.uid()
 from public.relationship_result_shares s
 join public.profiles p on p.id=case when s.owner_id=auth.uid() then s.recipient_id else s.owner_id end
 where auth.uid() in (s.owner_id,s.recipient_id)
   and (s.owner_id=auth.uid() or s.status='accepted')
 order by s.created_at desc limit 100
$$;

create or replace function public.create_relationship_growth_entry(
 p_connection_id uuid,p_relationship_context text,p_title text,p_body text,p_share boolean default false)
returns uuid language plpgsql security definer set search_path=''
as $$
declare v_peer uuid; v_id uuid;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 if p_relationship_context not in ('self','romantic','friend','family','coworker') then raise exception 'invalid_relationship_context'; end if;
 if char_length(trim(p_title)) not between 1 and 80 or char_length(trim(p_body)) not between 1 and 2000 then raise exception 'invalid_growth_entry'; end if;
 if p_share then
   if p_connection_id is null then raise exception 'accepted_relationship_required'; end if;
   select case when requester_id=auth.uid() then recipient_id else requester_id end into v_peer
   from public.relationship_connections where id=p_connection_id and auth.uid() in (requester_id,recipient_id) and status='accepted';
   if v_peer is null then raise exception 'accepted_relationship_required'; end if;
 end if;
 insert into public.relationship_growth_entries(owner_id,connection_id,relationship_context,title,body,share_status)
 values(auth.uid(),case when p_share then p_connection_id else null end,p_relationship_context,trim(p_title),trim(p_body),
        case when p_share then 'pending' else 'private' end)
 returning id into v_id;
 return v_id;
end $$;

create or replace function public.respond_relationship_growth_share(p_entry_id uuid,p_accept boolean)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 update public.relationship_growth_entries e set share_status=case when p_accept then 'accepted' else 'declined' end,updated_at=now()
 from public.relationship_connections c
 where e.id=p_entry_id and e.connection_id=c.id and c.status='accepted'
   and ((c.requester_id=auth.uid() and e.owner_id=c.recipient_id) or (c.recipient_id=auth.uid() and e.owner_id=c.requester_id))
   and e.share_status='pending';
 if not found then raise exception 'growth_share_request_not_found'; end if;
 return true;
end $$;

create or replace function public.list_my_relationship_growth_entries()
returns table(entry_id uuid,connection_id uuid,relationship_context text,title text,body text,share_status text,created_at timestamptz,owner_id uuid,i_am_owner boolean)
language sql stable security definer set search_path=''
as $$
 select e.id,e.connection_id,e.relationship_context,e.title,e.body,e.share_status,e.created_at,e.owner_id,e.owner_id=auth.uid()
 from public.relationship_growth_entries e
 where e.owner_id=auth.uid()
    or (e.share_status='accepted' and exists(
      select 1 from public.relationship_connections c where c.id=e.connection_id and c.status='accepted'
       and auth.uid() in (c.requester_id,c.recipient_id)))
 order by e.created_at desc limit 100
$$;

revoke all on function public.get_my_relationship_invite_code() from public,anon;
revoke all on function public.create_relationship_request(text,text) from public,anon;
revoke all on function public.respond_relationship_request(uuid,boolean,text) from public,anon;
revoke all on function public.list_my_relationship_connections() from public,anon;
revoke all on function public.create_relationship_result_share(uuid,text,jsonb) from public,anon;
revoke all on function public.respond_relationship_result_share(uuid,boolean) from public,anon;
revoke all on function public.list_my_relationship_result_shares() from public,anon;
revoke all on function public.create_relationship_growth_entry(uuid,text,text,text,boolean) from public,anon;
revoke all on function public.respond_relationship_growth_share(uuid,boolean) from public,anon;
revoke all on function public.list_my_relationship_growth_entries() from public,anon;
grant execute on function public.get_my_relationship_invite_code() to authenticated;
grant execute on function public.create_relationship_request(text,text) to authenticated;
grant execute on function public.respond_relationship_request(uuid,boolean,text) to authenticated;
grant execute on function public.list_my_relationship_connections() to authenticated;
grant execute on function public.create_relationship_result_share(uuid,text,jsonb) to authenticated;
grant execute on function public.respond_relationship_result_share(uuid,boolean) to authenticated;
grant execute on function public.list_my_relationship_result_shares() to authenticated;
grant execute on function public.create_relationship_growth_entry(uuid,text,text,text,boolean) to authenticated;
grant execute on function public.respond_relationship_growth_share(uuid,boolean) to authenticated;
grant execute on function public.list_my_relationship_growth_entries() to authenticated;
