create or replace function private.get_support_push_payload(p_message_id uuid,p_actor_id uuid)
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_message record;
declare v_ticket record;
declare v_is_admin boolean;
declare v_tokens jsonb;
begin
 select id,ticket_id,sender_id,sender_role,body into v_message from private.support_ticket_messages where id=p_message_id;
 if not found or v_message.sender_id<>p_actor_id then raise exception 'message_not_owned'; end if;
 select id,user_id,subject into v_ticket from private.support_tickets where id=v_message.ticket_id;
 if not found then raise exception 'ticket_not_found'; end if;
 select exists(select 1 from private.admin_roles where user_id=p_actor_id and role in ('super_admin','operations_admin','moderator')) into v_is_admin;
 if (v_message.sender_role='admin') <> v_is_admin then raise exception 'sender_role_mismatch'; end if;
 if v_message.sender_role='admin' then
   select coalesce(jsonb_agg(t.token),'[]'::jsonb) into v_tokens from private.push_device_tokens t where t.user_id=v_ticket.user_id;
   return jsonb_build_object('title','고객센터 답변 도착','body',left(v_message.body,120),'ticket_id',v_ticket.id,'tokens',v_tokens);
 else
   select coalesce(jsonb_agg(t.token),'[]'::jsonb) into v_tokens from private.push_device_tokens t join private.admin_roles ar on ar.user_id=t.user_id where ar.role in ('super_admin','operations_admin','moderator');
   return jsonb_build_object('title','새 고객센터 문의','body',left(v_ticket.subject || ': ' || v_message.body,120),'ticket_id',v_ticket.id,'tokens',v_tokens);
 end if;
end $$;
create or replace function public.internal_support_push_payload(p_message_id uuid,p_actor_id uuid)
returns jsonb language sql security definer set search_path='' as $$ select private.get_support_push_payload(p_message_id,p_actor_id) $$;
revoke all on function private.get_support_push_payload(uuid,uuid) from public,anon,authenticated;
revoke all on function public.internal_support_push_payload(uuid,uuid) from public,anon,authenticated;
grant execute on function public.internal_support_push_payload(uuid,uuid) to service_role;