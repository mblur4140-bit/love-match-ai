revoke all on function private.support_create_ticket(text,text,text) from public,anon,authenticated;
revoke all on function private.support_list_my_tickets() from public,anon,authenticated;
revoke all on function private.support_get_my_messages(uuid) from public,anon,authenticated;
revoke all on function private.support_send_my_message(uuid,text) from public,anon,authenticated;
revoke all on function private.admin_list_support_tickets(text) from public,anon,authenticated;
revoke all on function private.admin_get_support_messages(uuid) from public,anon,authenticated;
revoke all on function private.admin_reply_support_ticket(uuid,text) from public,anon,authenticated;
revoke all on function private.admin_update_support_ticket(uuid,text) from public,anon,authenticated;