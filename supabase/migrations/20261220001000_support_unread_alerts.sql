alter table private.support_ticket_messages
  add column if not exists read_at_admin timestamptz,
  add column if not exists read_at_member timestamptz;

create index if not exists support_messages_admin_unread_idx
  on private.support_ticket_messages(ticket_id, created_at)
  where sender_role='member' and read_at_admin is null;
create index if not exists support_messages_member_unread_idx
  on private.support_ticket_messages(ticket_id, created_at)
  where sender_role='admin' and read_at_member is null;

create or replace function private.support_list_my_tickets()
returns jsonb language sql security definer set search_path=''
as $$
 select coalesce(jsonb_agg(to_jsonb(t) order by t.last_message_at desc),'[]'::jsonb)
 from (
   select st.id,st.category,st.subject,st.status,st.created_at,st.updated_at,st.last_message_at,
     (select count(*) from private.support_ticket_messages sm
       where sm.ticket_id=st.id and sm.sender_role='admin' and sm.read_at_member is null) as unread_count
   from private.support_tickets st
   where st.user_id=auth.uid()
   order by st.last_message_at desc limit 100
 ) t
$$;

create or replace function private.support_get_my_messages(p_ticket_id uuid)
returns jsonb language plpgsql security definer set search_path=''
as $$
begin
 if not exists(select 1 from private.support_tickets where id=p_ticket_id and user_id=auth.uid()) then
   raise exception 'ticket_not_found';
 end if;
 update private.support_ticket_messages
   set read_at_member=now()
   where ticket_id=p_ticket_id and sender_role='admin' and read_at_member is null;
 return (
   select coalesce(jsonb_agg(to_jsonb(m) order by m.created_at),'[]'::jsonb)
   from (select id,sender_role,body,created_at from private.support_ticket_messages
         where ticket_id=p_ticket_id order by created_at limit 300) m
 );
end
$$;

create or replace function private.admin_list_support_tickets(p_status text default 'all')
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin','moderator']);
 if p_status not in ('all','open','answered','closed') then raise exception 'invalid_status'; end if;
 return coalesce((select jsonb_agg(to_jsonb(x) order by x.last_message_at desc) from (
  select t.id,t.user_id,t.category,t.subject,t.status,t.created_at,t.updated_at,t.last_message_at,
         coalesce(p.nickname,'') as nickname,coalesce(u.email,'') as email,
         (select count(*) from private.support_ticket_messages sm
           where sm.ticket_id=t.id and sm.sender_role='member' and sm.read_at_admin is null) as unread_count
  from private.support_tickets t
  left join public.profiles p on p.id=t.user_id
  left join auth.users u on u.id=t.user_id
  where p_status='all' or t.status=p_status
  order by t.last_message_at desc limit 200
 ) x),'[]'::jsonb);
end
$$;

create or replace function private.admin_get_support_messages(p_ticket_id uuid)
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin','moderator']);
 if not exists(select 1 from private.support_tickets where id=p_ticket_id) then
   raise exception 'ticket_not_found';
 end if;
 update private.support_ticket_messages
   set read_at_admin=now()
   where ticket_id=p_ticket_id and sender_role='member' and read_at_admin is null;
 return (
   select coalesce(jsonb_agg(to_jsonb(m) order by m.created_at),'[]'::jsonb)
   from (select id,sender_role,body,created_at from private.support_ticket_messages
         where ticket_id=p_ticket_id order by created_at limit 300) m
 );
end
$$;

create or replace function private.support_unread_summary()
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_is_admin boolean;
declare v_unread bigint;
declare v_pending bigint;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 select exists(select 1 from private.admin_roles ar
   where ar.user_id=auth.uid() and ar.role in ('super_admin','operations_admin','moderator'))
   into v_is_admin;
 if v_is_admin then
   select count(*) into v_unread
   from private.support_ticket_messages sm
   where sm.sender_role='member' and sm.read_at_admin is null;
   select count(*) into v_pending
   from private.support_tickets st where st.status='open';
 else
   select count(*) into v_unread
   from private.support_ticket_messages sm
   join private.support_tickets st on st.id=sm.ticket_id
   where st.user_id=auth.uid() and sm.sender_role='admin' and sm.read_at_member is null;
   v_pending:=0;
 end if;
 return jsonb_build_object('is_admin',v_is_admin,'unread_count',v_unread,'pending_count',v_pending);
end
$$;

create or replace function public.support_unread_summary()
returns jsonb language sql security definer set search_path=''
as $$ select private.support_unread_summary() $$;

revoke all on function private.support_unread_summary() from public,anon,authenticated;
revoke all on function public.support_unread_summary() from public,anon;
grant execute on function public.support_unread_summary() to authenticated;