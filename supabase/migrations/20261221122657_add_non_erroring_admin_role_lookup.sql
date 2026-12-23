-- Read only the caller's own admin role so clients can gate the admin menu
-- without invoking privileged dashboard APIs and generating expected denials.
create or replace function public.get_my_admin_role()
returns text
language sql
stable
security definer
set search_path = ''
as $function$
  select r.role
  from private.admin_roles r
  where auth.uid() is not null
    and r.user_id = auth.uid()
  limit 1;
$function$;

revoke all on function public.get_my_admin_role() from public, anon;
grant execute on function public.get_my_admin_role() to authenticated;
