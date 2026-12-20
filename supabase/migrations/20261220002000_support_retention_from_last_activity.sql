-- Keep a support case for three years after its most recent update,
-- not merely three years after the original ticket was opened.
create or replace function private.archive_support_cases_before_account_delete()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_ticket record;
  v_messages jsonb;
  v_retention_until timestamptz;
begin
  update private.admin_audit_logs
     set target_user_id = null
   where target_user_id = old.id;

  for v_ticket in
    select t.id, t.category, t.subject, t.status, t.created_at, t.updated_at
      from private.support_tickets t
     where t.user_id = old.id
  loop
    v_retention_until := greatest(v_ticket.created_at, v_ticket.updated_at) + interval '3 years';

    if v_retention_until > now() then
      select coalesce(
        jsonb_agg(
          jsonb_build_object(
            'sender_role', m.sender_role,
            'body', m.body,
            'created_at', m.created_at
          ) order by m.created_at
        ),
        '[]'::jsonb
      )
      into v_messages
      from private.support_ticket_messages m
      where m.ticket_id = v_ticket.id;

      insert into private.account_deletion_retention_archive(record_type, payload, retain_until)
      values (
        'support_case',
        jsonb_build_object(
          'category', v_ticket.category,
          'subject', v_ticket.subject,
          'status_at_deletion', v_ticket.status,
          'ticket_created_at', v_ticket.created_at,
          'ticket_updated_at', v_ticket.updated_at,
          'messages', v_messages
        ),
        v_retention_until
      );
    end if;
  end loop;

  return old;
end;
$$;

revoke all on function private.archive_support_cases_before_account_delete() from public, anon, authenticated;
