-- LOVE MATCH AI: tighten public function exposure and query plans.
-- The authenticated SECURITY DEFINER RPCs below are intentional app endpoints;
-- each validates auth.uid() and performs participant/ownership checks.

revoke all on function public.handle_new_auth_user() from public, anon, authenticated;
revoke all on function public.can_view_profile(uuid) from public, anon;
grant execute on function public.can_view_profile(uuid) to authenticated;
revoke all on function public.get_discoverable_profiles(integer) from public, anon;
grant execute on function public.get_discoverable_profiles(integer) to authenticated;

drop policy if exists "deny direct member report access" on public.member_reports;
create policy "deny direct member report access"
on public.member_reports for all to authenticated using (false) with check (false);
drop policy if exists "deny direct thread hide access" on public.note_thread_hides;
create policy "deny direct thread hide access"
on public.note_thread_hides for all to authenticated using (false) with check (false);

revoke all on function public.block_member(uuid) from anon, public;
revoke all on function public.unblock_member(uuid) from anon, public;
revoke all on function public.get_my_blocked_members() from anon, public;
revoke all on function public.report_member(uuid, text, text, uuid) from anon, public;
revoke all on function public.hide_note_thread(uuid) from anon, public;
revoke all on function public.get_my_note_threads() from anon, public;
revoke all on function public.get_note_messages(uuid) from anon, public;
revoke all on function public.mark_notes_read(uuid) from anon, public;
revoke all on function public.get_point_wallet() from anon, public;
revoke all on function public.send_note(uuid, text, text, text) from anon, public;
grant execute on function public.block_member(uuid) to authenticated;
grant execute on function public.unblock_member(uuid) to authenticated;
grant execute on function public.get_my_blocked_members() to authenticated;
grant execute on function public.report_member(uuid, text, text, uuid) to authenticated;
grant execute on function public.hide_note_thread(uuid) to authenticated;
grant execute on function public.get_my_note_threads() to authenticated;
grant execute on function public.get_note_messages(uuid) to authenticated;
grant execute on function public.mark_notes_read(uuid) to authenticated;
grant execute on function public.get_point_wallet() to authenticated;
grant execute on function public.send_note(uuid, text, text, text) to authenticated;

create index if not exists compatibility_scores_profile_id_idx on public.compatibility_scores(profile_id);
create index if not exists matches_user_b_idx on public.matches(user_b);
create index if not exists member_reports_reporter_recent_idx on public.member_reports(reporter_id, created_at desc);
create index if not exists member_reports_thread_id_idx on public.member_reports(thread_id);
create index if not exists note_thread_hides_thread_id_idx on public.note_thread_hides(thread_id);
create index if not exists rewarded_ad_events_user_recent_idx on public.rewarded_ad_events(user_id, created_at desc);
create index if not exists user_blocks_blocked_id_idx on public.user_blocks(blocked_id, blocker_id);

drop policy if exists "members create own profile" on public.profiles;
create policy "members create own profile" on public.profiles for insert to authenticated
with check (id = (select auth.uid()));
drop policy if exists "members update own profile" on public.profiles;
create policy "members update own profile" on public.profiles for update to authenticated
using (id = (select auth.uid())) with check (id = (select auth.uid()));
drop policy if exists "members delete own profile" on public.profiles;
create policy "members delete own profile" on public.profiles for delete to authenticated
using (id = (select auth.uid()));
drop policy if exists "members manage own blocks" on public.user_blocks;
create policy "members manage own blocks" on public.user_blocks for all to authenticated
using (blocker_id = (select auth.uid())) with check (blocker_id = (select auth.uid()));
drop policy if exists "participants read their matches" on public.matches;
create policy "participants read their matches" on public.matches for select to authenticated
using (user_a = (select auth.uid()) or user_b = (select auth.uid()));
drop policy if exists "members read own compatibility scores" on public.compatibility_scores;
create policy "members read own compatibility scores" on public.compatibility_scores for select to authenticated
using (viewer_id = (select auth.uid()));
drop policy if exists "members read own point wallet" on public.point_wallets;
create policy "members read own point wallet" on public.point_wallets for select to authenticated
using (user_id = (select auth.uid()));
drop policy if exists "members read own point transactions" on public.point_transactions;
create policy "members read own point transactions" on public.point_transactions for select to authenticated
using (user_id = (select auth.uid()));
drop policy if exists "members read own rewarded ad events" on public.rewarded_ad_events;
create policy "members read own rewarded ad events" on public.rewarded_ad_events for select to authenticated
using (user_id = (select auth.uid()));
drop policy if exists "thread participants read threads" on public.note_threads;
create policy "thread participants read threads" on public.note_threads for select to authenticated
using ((select auth.uid()) in (member_one, member_two));
drop policy if exists "thread participants read notes" on public.notes;
create policy "thread participants read notes" on public.notes for select to authenticated
using (exists (select 1 from public.note_threads t where t.id = thread_id and (select auth.uid()) in (t.member_one, t.member_two)));
drop policy if exists "members read own daily note usage" on public.daily_note_usage;
create policy "members read own daily note usage" on public.daily_note_usage for select to authenticated
using (user_id = (select auth.uid()));
