create schema if not exists private;
revoke all on schema private from public, anon;
grant usage on schema private to authenticated;

alter function public.block_member(uuid) set schema private;
alter function public.can_view_profile(uuid) set schema private;
alter function public.get_discoverable_profiles(integer) set schema private;
alter function public.get_my_blocked_members() set schema private;
alter function public.get_my_note_threads() set schema private;
alter function public.get_note_messages(uuid) set schema private;
alter function public.get_point_wallet() set schema private;
alter function public.hide_note_thread(uuid) set schema private;
alter function public.mark_notes_read(uuid) set schema private;
alter function public.report_member(uuid, text, text, uuid) set schema private;
alter function public.send_note(uuid, text, text, text) set schema private;
alter function public.unblock_member(uuid) set schema private;

alter function private.block_member(uuid) set search_path = '';
alter function private.can_view_profile(uuid) set search_path = '';
alter function private.get_discoverable_profiles(integer) set search_path = '';
alter function private.get_my_blocked_members() set search_path = '';
alter function private.get_my_note_threads() set search_path = '';
alter function private.get_note_messages(uuid) set search_path = '';
alter function private.get_point_wallet() set search_path = '';
alter function private.hide_note_thread(uuid) set search_path = '';
alter function private.mark_notes_read(uuid) set search_path = '';
alter function private.report_member(uuid, text, text, uuid) set search_path = '';
alter function private.send_note(uuid, text, text, text) set search_path = '';
alter function private.unblock_member(uuid) set search_path = '';

revoke all on all functions in schema private from public, anon;
grant execute on function private.block_member(uuid) to authenticated;
grant execute on function private.can_view_profile(uuid) to authenticated;
grant execute on function private.get_discoverable_profiles(integer) to authenticated;
grant execute on function private.get_my_blocked_members() to authenticated;
grant execute on function private.get_my_note_threads() to authenticated;
grant execute on function private.get_note_messages(uuid) to authenticated;
grant execute on function private.get_point_wallet() to authenticated;
grant execute on function private.hide_note_thread(uuid) to authenticated;
grant execute on function private.mark_notes_read(uuid) to authenticated;
grant execute on function private.report_member(uuid, text, text, uuid) to authenticated;
grant execute on function private.send_note(uuid, text, text, text) to authenticated;
grant execute on function private.unblock_member(uuid) to authenticated;

create or replace function public.block_member(p_member_id uuid)
returns boolean language sql security invoker set search_path = ''
as $$ select private.block_member(p_member_id); $$;

create or replace function public.can_view_profile(target_profile_id uuid)
returns boolean language sql stable security invoker set search_path = ''
as $$ select private.can_view_profile(target_profile_id); $$;

create or replace function public.get_discoverable_profiles(result_limit integer default 30)
returns table(member_id uuid, nickname text, introduction text, avatar_url text, interests text[], allow_messages boolean, similarity_percent integer)
language sql stable security invoker set search_path = ''
as $$ select * from private.get_discoverable_profiles(result_limit); $$;

create or replace function public.get_my_blocked_members()
returns table(member_id uuid, nickname text, blocked_at timestamptz)
language sql stable security invoker set search_path = ''
as $$ select * from private.get_my_blocked_members(); $$;

create or replace function public.get_my_note_threads()
returns table(thread_id uuid, partner_id uuid, partner_nickname text, last_message_at timestamptz, last_message_preview text, unread_count bigint)
language sql stable security invoker set search_path = ''
as $$ select * from private.get_my_note_threads(); $$;

create or replace function public.get_note_messages(p_thread_id uuid)
returns table(note_id uuid, sender_id uuid, body text, note_type text, created_at timestamptz, read_at timestamptz)
language sql stable security invoker set search_path = ''
as $$ select * from private.get_note_messages(p_thread_id); $$;

create or replace function public.get_point_wallet()
returns table(balance integer, ads_watched_today integer, ads_remaining_today integer)
language sql security invoker set search_path = ''
as $$ select * from private.get_point_wallet(); $$;

create or replace function public.hide_note_thread(p_thread_id uuid)
returns boolean language sql security invoker set search_path = ''
as $$ select private.hide_note_thread(p_thread_id); $$;

create or replace function public.mark_notes_read(p_thread_id uuid)
returns integer language sql security invoker set search_path = ''
as $$ select private.mark_notes_read(p_thread_id); $$;

create or replace function public.report_member(p_member_id uuid, p_reason text, p_details text default '', p_thread_id uuid default null)
returns uuid language sql security invoker set search_path = ''
as $$ select private.report_member(p_member_id, p_reason, p_details, p_thread_id); $$;

create or replace function public.send_note(p_recipient_id uuid, p_body text, p_note_type text default 'standard', p_idempotency_key text default null)
returns table(note_id uuid, thread_id uuid, charged_points integer, wallet_balance integer, free_quota_used boolean)
language sql security invoker set search_path = ''
as $$ select * from private.send_note(p_recipient_id, p_body, p_note_type, p_idempotency_key); $$;

create or replace function public.unblock_member(p_member_id uuid)
returns boolean language sql security invoker set search_path = ''
as $$ select private.unblock_member(p_member_id); $$;

revoke all on function public.block_member(uuid) from public, anon;
revoke all on function public.can_view_profile(uuid) from public, anon;
revoke all on function public.get_discoverable_profiles(integer) from public, anon;
revoke all on function public.get_my_blocked_members() from public, anon;
revoke all on function public.get_my_note_threads() from public, anon;
revoke all on function public.get_note_messages(uuid) from public, anon;
revoke all on function public.get_point_wallet() from public, anon;
revoke all on function public.hide_note_thread(uuid) from public, anon;
revoke all on function public.mark_notes_read(uuid) from public, anon;
revoke all on function public.report_member(uuid, text, text, uuid) from public, anon;
revoke all on function public.send_note(uuid, text, text, text) from public, anon;
revoke all on function public.unblock_member(uuid) from public, anon;

grant execute on function public.block_member(uuid) to authenticated;
grant execute on function public.can_view_profile(uuid) to authenticated;
grant execute on function public.get_discoverable_profiles(integer) to authenticated;
grant execute on function public.get_my_blocked_members() to authenticated;
grant execute on function public.get_my_note_threads() to authenticated;
grant execute on function public.get_note_messages(uuid) to authenticated;
grant execute on function public.get_point_wallet() to authenticated;
grant execute on function public.hide_note_thread(uuid) to authenticated;
grant execute on function public.mark_notes_read(uuid) to authenticated;
grant execute on function public.report_member(uuid, text, text, uuid) to authenticated;
grant execute on function public.send_note(uuid, text, text, text) to authenticated;
grant execute on function public.unblock_member(uuid) to authenticated;
