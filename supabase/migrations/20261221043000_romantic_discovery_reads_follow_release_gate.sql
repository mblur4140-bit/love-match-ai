-- Direct table reads must obey the same feature switch as RPC discovery.
drop policy if exists "members read own introductions" on public.match_introductions;
create policy "members read own introductions" on public.match_introductions for select to authenticated
using ((select auth.uid()) in (user_a,user_b) and private.is_romantic_discovery_enabled());

drop policy if exists "members read own match preferences" on public.match_preferences;
create policy "members read own match preferences" on public.match_preferences for select to authenticated
using (user_id=(select auth.uid()) and private.is_romantic_discovery_enabled());

drop policy if exists "participants read their matches" on public.matches;
create policy "participants read their matches" on public.matches for select to authenticated
using ((user_a=(select auth.uid()) or user_b=(select auth.uid())) and private.is_romantic_discovery_enabled());

drop policy if exists "thread participants read threads" on public.note_threads;
create policy "thread participants read threads" on public.note_threads for select to authenticated
using (((select auth.uid())=member_one or (select auth.uid())=member_two)
  and private.is_romantic_discovery_enabled()
  and exists (select 1 from public.matches m where m.status='confirmed'
    and ((m.user_a=member_one and m.user_b=member_two) or (m.user_a=member_two and m.user_b=member_one))));
