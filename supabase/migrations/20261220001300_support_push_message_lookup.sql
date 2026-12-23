create or replace function private.support_latest_message_id(p_ticket_id uuid)
returns uuid language plpgsql security definer set search_path=''
as $$
declare v_is_admin boolean; v_message_id uuid;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 select exists(select 1 from private.admin_roles where user_id=auth.uid() and role in ('super_admin','operations_admin','moderator')) into v_is_admin;
 if v_is_admin then
   select id into v_message_id from private.support_ticket_messages where ticket_id=p_ticket_id and sender_id=auth.uid() and sender_role='admin' order by created_at desc limit 1;
 else
   if not exists(select 1 from private.support_tickets where id=p_ticket_id and user_id=auth.uid()) then raise exception 'ticket_not_found'; end if;
   select id into v_message_id from private.support_ticket_messages where ticket_id=p_ticket_id and sender_id=auth.uid() and sender_role='member' order by created_at desc limit 1;
 end if;
 if v_message_id is null then raise exception 'message_not_found'; end if;
 return v_message_id;
end $$;
create or replace function public.support_latest_message_id(p_ticket_id uuid)
returns uuid language sql security definer set search_path='' as $$ select private.support_latest_message_id(p_ticket_id) $$;
revoke all on function private.support_latest_message_id(uuid) from public,anon,authenticated;
revoke all on function public.support_latest_message_id(uuid) from public,anon;
grant execute on function public.support_latest_message_id(uuid) to authenticated;