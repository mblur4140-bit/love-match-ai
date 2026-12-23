-- Evaluate auth.uid() once per statement rather than once per row.
drop policy if exists "members read own introductions" on public.match_introductions;
create policy "members read own introductions"
on public.match_introductions
for select to authenticated
using ((select auth.uid()) = user_a or (select auth.uid()) = user_b);

drop policy if exists "members read own match preferences" on public.match_preferences;
create policy "members read own match preferences"
on public.match_preferences
for select to authenticated
using (user_id = (select auth.uid()));
