-- Account deletion retention policy for LOVE MATCH AI.
-- Personal profile, assessments, matches, member notes and device tokens continue to
-- cascade with auth.users. Support-case evidence is copied without account identifiers
-- and retained for three years, then purged by pg_cron.
-- This project currently has no payment/contract ledger; point rewards are not treated
-- as paid transactions and are not copied into this archive.

create table if not exists private.account_deletion_retention_archive (
  id uuid primary key default gen_random_uuid(),
  record_type text not null check (record_type in ('support_case')),
  payload jsonb not null,
  archived_at timestamptz not null default now(),
  retain_until timestamptz not null,
  constraint account_deletion_retention_archive_retention_check
    check (retain_until > archived_at)
);

create index if not exists account_deletion_retention_archive_expiry_idx
  on private.account_deletion_retention_archive(retain_until);

alter table private.account_deletion_retention_archive enable row level security;
revoke all on private.account_deletion_retention_archive from public, anon, authenticated;
revoke all on sequence private.account_deletion_retention_archive_id_seq from public, anon, authenticated;

comment on table private.account_deletion_retention_archive is
  'Restricted, identifier-minimized evidence retained only for applicable legal periods after account deletion.';
comment on column private.account_deletion_retention_archive.retain_until is
  'Scheduled destruction timestamp. Support-case records are retained for three years from ticket creation.';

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
  -- Remove the deleted member UUID from historical admin target references.
  update private.admin_audit_logs
     set target_user_id = null
   where target_user_id = old.id;

  -- Preserve only customer-support correspondence as a minimized legal case file.
  -- No account UUID, email, nickname, avatar, IP address or device token is copied.
  for v_ticket in
    select t.id, t.category, t.subject, t.status, t.created_at, t.updated_at
      from private.support_tickets t
     where t.user_id = old.id
  loop
    v_retention_until := v_ticket.created_at + interval '3 years';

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

      insert into private.account_deletion_retention_archive(
        record_type, payload, retain_until
      )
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

drop trigger if exists archive_support_cases_before_account_delete on auth.users;
create trigger archive_support_cases_before_account_delete
before delete on auth.users
for each row
execute function private.archive_support_cases_before_account_delete();

create or replace function private.purge_expired_account_deletion_records()
returns bigint
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_deleted bigint;
begin
  delete from private.account_deletion_retention_archive
   where retain_until <= now();
  get diagnostics v_deleted = row_count;
  return v_deleted;
end;
$$;

revoke all on function private.purge_expired_account_deletion_records() from public, anon, authenticated;
grant execute on function private.purge_expired_account_deletion_records() to service_role;

-- Supabase supports pg_cron for scheduled database maintenance. Keep exactly one
-- daily job; it deletes only rows whose explicit retain_until timestamp has passed.
create extension if not exists pg_cron with schema pg_catalog;

do $$
begin
  if not exists (
    select 1 from cron.job where jobname = 'love-match-account-retention-purge'
  ) then
    perform cron.schedule(
      'love-match-account-retention-purge',
      '17 3 * * *',
      'select private.purge_expired_account_deletion_records();'
    );
  end if;
end
$$;
