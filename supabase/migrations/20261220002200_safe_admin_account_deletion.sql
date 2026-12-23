-- Ensure deleting an administrator does not get blocked by authored notices,
-- and preserve the last-super-admin safety invariant during Auth deletion.
alter table public.announcements alter column created_by drop not null;

alter table public.announcements
  drop constraint if exists announcements_created_by_fkey;
alter table public.announcements
  add constraint announcements_created_by_fkey
  foreign key (created_by) references auth.users(id) on delete set null;

create or replace function private.guard_last_super_admin_account_deletion()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_role text;
  v_remaining integer;
begin
  select role into v_role
    from private.admin_roles
   where user_id = old.id;

  if v_role = 'super_admin' then
    select count(*) into v_remaining
      from private.admin_roles
     where role = 'super_admin'
       and user_id <> old.id;

    if v_remaining = 0 then
      raise exception 'last_super_admin_cannot_delete_account'
        using errcode = '23514';
    end if;
  end if;

  return old;
end;
$$;

revoke all on function private.guard_last_super_admin_account_deletion() from public, anon, authenticated;

drop trigger if exists guard_last_super_admin_account_deletion on auth.users;
create trigger guard_last_super_admin_account_deletion
before delete on auth.users
for each row
execute function private.guard_last_super_admin_account_deletion();
