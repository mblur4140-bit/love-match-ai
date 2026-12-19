-- Enforce the current LOVE MATCH AI profile-photo limit.
-- Run this migration after 20261220_auth_profile_hardening.sql.
update storage.buckets
set file_size_limit = 307200,
    allowed_mime_types = array['image/jpeg', 'image/png', 'image/webp'],
    public = false
where id = 'profile-photos';

-- Fail visibly if the private bucket has not been created by the prior migration.
do $$
begin
  if not exists (select 1 from storage.buckets where id = 'profile-photos') then
    raise exception 'profile-photos bucket is missing; apply auth profile hardening migration first';
  end if;
end $$;
