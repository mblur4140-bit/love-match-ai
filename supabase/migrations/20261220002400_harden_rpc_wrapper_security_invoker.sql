-- Public PostgREST RPC wrappers should run as the caller. The private
-- implementation functions remain SECURITY DEFINER and enforce their own
-- auth.uid()/require_admin checks. Authenticated users receive only the
-- EXECUTE grants needed for these wrappers; anon/public receive none.

revoke all on function private.admin_delete_announcement(uuid) from public, anon, authenticated;
revoke all on function private.admin_get_support_messages(uuid) from public, anon, authenticated;
revoke all on function private.admin_list_announcements() from public, anon, authenticated;
revoke all on function private.admin_list_audit_logs(integer) from public, anon, authenticated;
revoke all on function private.admin_list_support_tickets(text) from public, anon, authenticated;
revoke all on function private.admin_reply_support_ticket(uuid,text) from public, anon, authenticated;
revoke all on function private.admin_save_announcement(uuid,text,text,text,boolean,boolean) from public, anon, authenticated;
revoke all on function private.admin_search_members(text,integer) from public, anon, authenticated;
revoke all on function private.admin_set_member_status(uuid,text,text) from public, anon, authenticated;
revoke all on function private.admin_update_support_ticket(uuid,text) from public, anon, authenticated;
revoke all on function private.list_published_announcements() from public, anon, authenticated;
revoke all on function private.mark_announcement_read(uuid) from public, anon, authenticated;
revoke all on function private.register_push_device(text) from public, anon, authenticated;
revoke all on function private.support_create_ticket(text,text,text) from public, anon, authenticated;
revoke all on function private.support_get_my_messages(uuid) from public, anon, authenticated;
revoke all on function private.support_latest_message_id(uuid) from public, anon, authenticated;
revoke all on function private.support_list_my_tickets() from public, anon, authenticated;
revoke all on function private.support_send_my_message(uuid,text) from public, anon, authenticated;
revoke all on function private.support_unread_summary() from public, anon, authenticated;
revoke all on function private.unregister_push_device(text) from public, anon, authenticated;

grant execute on function private.admin_delete_announcement(uuid) to authenticated;
grant execute on function private.admin_get_support_messages(uuid) to authenticated;
grant execute on function private.admin_list_announcements() to authenticated;
grant execute on function private.admin_list_audit_logs(integer) to authenticated;
grant execute on function private.admin_list_support_tickets(text) to authenticated;
grant execute on function private.admin_reply_support_ticket(uuid,text) to authenticated;
grant execute on function private.admin_save_announcement(uuid,text,text,text,boolean,boolean) to authenticated;
grant execute on function private.admin_search_members(text,integer) to authenticated;
grant execute on function private.admin_set_member_status(uuid,text,text) to authenticated;
grant execute on function private.admin_update_support_ticket(uuid,text) to authenticated;
grant execute on function private.list_published_announcements() to authenticated;
grant execute on function private.mark_announcement_read(uuid) to authenticated;
grant execute on function private.register_push_device(text) to authenticated;
grant execute on function private.support_create_ticket(text,text,text) to authenticated;
grant execute on function private.support_get_my_messages(uuid) to authenticated;
grant execute on function private.support_latest_message_id(uuid) to authenticated;
grant execute on function private.support_list_my_tickets() to authenticated;
grant execute on function private.support_send_my_message(uuid,text) to authenticated;
grant execute on function private.support_unread_summary() to authenticated;
grant execute on function private.unregister_push_device(text) to authenticated;

alter function public.admin_delete_announcement(uuid) security invoker;
alter function public.admin_get_support_messages(uuid) security invoker;
alter function public.admin_list_announcements() security invoker;
alter function public.admin_list_audit_logs(integer) security invoker;
alter function public.admin_list_support_tickets(text) security invoker;
alter function public.admin_reply_support_ticket(uuid,text) security invoker;
alter function public.admin_save_announcement(uuid,text,text,text,boolean,boolean) security invoker;
alter function public.admin_search_members(text,integer) security invoker;
alter function public.admin_set_member_status(uuid,text,text) security invoker;
alter function public.admin_update_support_ticket(uuid,text) security invoker;
alter function public.list_published_announcements() security invoker;
alter function public.mark_announcement_read(uuid) security invoker;
alter function public.register_push_device(text) security invoker;
alter function public.support_create_ticket(text,text,text) security invoker;
alter function public.support_get_my_messages(uuid) security invoker;
alter function public.support_latest_message_id(uuid) security invoker;
alter function public.support_list_my_tickets() security invoker;
alter function public.support_send_my_message(uuid,text) security invoker;
alter function public.support_unread_summary() security invoker;
alter function public.unregister_push_device(text) security invoker;
