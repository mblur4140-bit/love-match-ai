-- The date of birth is stored in the private age table, not retained in
-- auth.users user_metadata (which is included in the user's JWT claims).
create or replace function private.strip_signup_birth_date_metadata()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  update auth.users
  set raw_user_meta_data = coalesce(raw_user_meta_data, '{}'::jsonb) - 'birth_date'
  where id = new.id
    and raw_user_meta_data ? 'birth_date';
  return new;
end;
$$;
revoke all on function private.strip_signup_birth_date_metadata() from public, anon, authenticated;

drop trigger if exists zz_strip_signup_birth_date_metadata on auth.users;
create trigger zz_strip_signup_birth_date_metadata
after insert on auth.users
for each row execute function private.strip_signup_birth_date_metadata();
