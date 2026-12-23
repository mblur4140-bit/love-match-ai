-- Private customer-support inbox. Member-to-member private messages are not exposed.
create table if not exists private.support_tickets (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  category text not null check (category in ('account','points','matching','report','safety','payment','other')),
  subject text not null check (char_length(subject) between 2 and 80),
  status text not null default 'open' check (status in ('open','answered','closed')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  last_message_at timestamptz not null default now()
);
create table if not exists private.support_ticket_messages (
  id uuid primary key default gen_random_uuid(),
  ticket_id uuid not null references private.support_tickets(id) on delete cascade,
  sender_id uuid not null references auth.users(id) on delete cascade,
  sender_role text not null check (sender_role in ('member','admin')),
  body text not null check (char_length(body) between 1 and 3000),
  created_at timestamptz not null default now()
);
create index if not exists support_tickets_user_updated_idx on private.support_tickets(user_id,updated_at desc);
create index if not exists support_tickets_status_updated_idx on private.support_tickets(status,updated_at desc);
create index if not exists support_messages_ticket_created_idx on private.support_ticket_messages(ticket_id,created_at);
alter table private.support_tickets enable row level security;
alter table private.support_ticket_messages enable row level security;
revoke all on private.support_tickets, private.support_ticket_messages from public,anon,authenticated;

create or replace function private.support_create_ticket(p_category text,p_subject text,p_body text)
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_id uuid;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 if p_category not in ('account','points','matching','report','safety','payment','other') then raise exception 'invalid_category'; end if;
 if length(trim(coalesce(p_subject,''))) not between 2 and 80 then raise exception 'invalid_subject'; end if;
 if length(trim(coalesce(p_body,''))) not between 5 and 3000 then raise exception 'invalid_message'; end if;
 insert into private.support_tickets(user_id,category,subject) values(auth.uid(),p_category,trim(p_subject)) returning id into v_id;
 insert into private.support_ticket_messages(ticket_id,sender_id,sender_role,body) values(v_id,auth.uid(),'member',trim(p_body));
 return jsonb_build_object('ticket_id',v_id,'status','open');
end $$;

create or replace function private.support_list_my_tickets()
returns jsonb language sql security definer set search_path=''
as $$
 select coalesce(jsonb_agg(to_jsonb(t) order by t.last_message_at desc),'[]'::jsonb)
 from (select id,category,subject,status,created_at,updated_at,last_message_at from private.support_tickets where user_id=auth.uid() order by last_message_at desc limit 100) t
$$;

create or replace function private.support_get_my_messages(p_ticket_id uuid)
returns jsonb language plpgsql security definer set search_path=''
as $$
begin
 if not exists(select 1 from private.support_tickets where id=p_ticket_id and user_id=auth.uid()) then raise exception 'ticket_not_found'; end if;
 return (select coalesce(jsonb_agg(to_jsonb(m) order by m.created_at),'[]'::jsonb)
 from (select id,sender_role,body,created_at from private.support_ticket_messages where ticket_id=p_ticket_id order by created_at limit 300) m);
end $$;

create or replace function private.support_send_my_message(p_ticket_id uuid,p_body text)
returns boolean language plpgsql security definer set search_path=''
as $$
declare v_status text;
begin
 if length(trim(coalesce(p_body,''))) not between 1 and 3000 then raise exception 'invalid_message'; end if;
 select status into v_status from private.support_tickets where id=p_ticket_id and user_id=auth.uid() for update;
 if not found then raise exception 'ticket_not_found'; end if;
 if v_status='closed' then raise exception 'ticket_closed'; end if;
 insert into private.support_ticket_messages(ticket_id,sender_id,sender_role,body) values(p_ticket_id,auth.uid(),'member',trim(p_body));
 update private.support_tickets set status='open',updated_at=now(),last_message_at=now() where id=p_ticket_id;
 return true;
end $$;

create or replace function private.admin_list_support_tickets(p_status text default 'all')
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin','moderator']);
 if p_status not in ('all','open','answered','closed') then raise exception 'invalid_status'; end if;
 return coalesce((select jsonb_agg(to_jsonb(x) order by x.last_message_at desc) from (
  select t.id,t.user_id,t.category,t.subject,t.status,t.created_at,t.updated_at,t.last_message_at,
         coalesce(p.nickname,'') as nickname,coalesce(u.email,'') as email
  from private.support_tickets t left join public.profiles p on p.id=t.user_id left join auth.users u on u.id=t.user_id
  where p_status='all' or t.status=p_status order by t.last_message_at desc limit 200
 ) x),'[]'::jsonb);
end $$;

create or replace function private.admin_get_support_messages(p_ticket_id uuid)
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin','moderator']);
 if not exists(select 1 from private.support_tickets where id=p_ticket_id) then raise exception 'ticket_not_found'; end if;
 return (select coalesce(jsonb_agg(to_jsonb(m) order by m.created_at),'[]'::jsonb)
 from (select id,sender_role,body,created_at from private.support_ticket_messages where ticket_id=p_ticket_id order by created_at limit 300) m);
end $$;

create or replace function private.admin_reply_support_ticket(p_ticket_id uuid,p_body text)
returns boolean language plpgsql security definer set search_path=''
as $$
declare v_role text; v_user_id uuid; v_status text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin','moderator']);
 if length(trim(coalesce(p_body,''))) not between 1 and 3000 then raise exception 'invalid_message'; end if;
 select user_id,status into v_user_id,v_status from private.support_tickets where id=p_ticket_id for update;
 if not found then raise exception 'ticket_not_found'; end if;
 if v_status='closed' then raise exception 'ticket_closed'; end if;
 insert into private.support_ticket_messages(ticket_id,sender_id,sender_role,body) values(p_ticket_id,auth.uid(),'admin',trim(p_body));
 update private.support_tickets set status='answered',updated_at=now(),last_message_at=now() where id=p_ticket_id;
 insert into private.admin_audit_logs(actor_id,action,target_user_id,details) values(auth.uid(),'support_ticket_replied',v_user_id,jsonb_build_object('ticket_id',p_ticket_id));
 return true;
end $$;

create or replace function private.admin_update_support_ticket(p_ticket_id uuid,p_status text)
returns boolean language plpgsql security definer set search_path=''
as $$
declare v_role text; v_user_id uuid;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin','moderator']);
 if p_status not in ('open','answered','closed') then raise exception 'invalid_status'; end if;
 update private.support_tickets set status=p_status,updated_at=now() where id=p_ticket_id returning user_id into v_user_id;
 if not found then raise exception 'ticket_not_found'; end if;
 insert into private.admin_audit_logs(actor_id,action,target_user_id,details) values(auth.uid(),'support_ticket_status_changed',v_user_id,jsonb_build_object('ticket_id',p_ticket_id,'status',p_status));
 return true;
end $$;

create or replace function public.support_create_ticket(p_category text,p_subject text,p_body text) returns jsonb language sql security definer set search_path='' as $$ select private.support_create_ticket(p_category,p_subject,p_body) $$;
create or replace function public.support_list_my_tickets() returns jsonb language sql security definer set search_path='' as $$ select private.support_list_my_tickets() $$;
create or replace function public.support_get_my_messages(p_ticket_id uuid) returns jsonb language sql security definer set search_path='' as $$ select private.support_get_my_messages(p_ticket_id) $$;
create or replace function public.support_send_my_message(p_ticket_id uuid,p_body text) returns boolean language sql security definer set search_path='' as $$ select private.support_send_my_message(p_ticket_id,p_body) $$;
create or replace function public.admin_list_support_tickets(p_status text default 'all') returns jsonb language sql security definer set search_path='' as $$ select private.admin_list_support_tickets(p_status) $$;
create or replace function public.admin_get_support_messages(p_ticket_id uuid) returns jsonb language sql security definer set search_path='' as $$ select private.admin_get_support_messages(p_ticket_id) $$;
create or replace function public.admin_reply_support_ticket(p_ticket_id uuid,p_body text) returns boolean language sql security definer set search_path='' as $$ select private.admin_reply_support_ticket(p_ticket_id,p_body) $$;
create or replace function public.admin_update_support_ticket(p_ticket_id uuid,p_status text) returns boolean language sql security definer set search_path='' as $$ select private.admin_update_support_ticket(p_ticket_id,p_status) $$;

revoke all on function public.support_create_ticket(text,text,text) from public,anon;
revoke all on function public.support_list_my_tickets() from public,anon;
revoke all on function public.support_get_my_messages(uuid) from public,anon;
revoke all on function public.support_send_my_message(uuid,text) from public,anon;
revoke all on function public.admin_list_support_tickets(text) from public,anon;
revoke all on function public.admin_get_support_messages(uuid) from public,anon;
revoke all on function public.admin_reply_support_ticket(uuid,text) from public,anon;
revoke all on function public.admin_update_support_ticket(uuid,text) from public,anon;
grant execute on function public.support_create_ticket(text,text,text) to authenticated;
grant execute on function public.support_list_my_tickets() to authenticated;
grant execute on function public.support_get_my_messages(uuid) to authenticated;
grant execute on function public.support_send_my_message(uuid,text) to authenticated;
grant execute on function public.admin_list_support_tickets(text) to authenticated;
grant execute on function public.admin_get_support_messages(uuid) to authenticated;
grant execute on function public.admin_reply_support_ticket(uuid,text) to authenticated;
grant execute on function public.admin_update_support_ticket(uuid,text) to authenticated;
