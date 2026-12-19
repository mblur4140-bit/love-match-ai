-- LOVE MATCH AI: authentication and private profile-storage hardening
-- Apply after backend/supabase/schema.sql in Supabase SQL Editor.
-- Keep the service-role key on trusted server infrastructure only.

-- 1) Create a profile automatically whenever Supabase Auth creates a member.
create or replace function public.handle_new_auth_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  insert into public.profiles (id, nickname)
  values (
    new.id,
    left(coalesce(
      nullif(new.raw_user_meta_data ->> 'nickname', ''),
      nullif(new.raw_user_meta_data ->> 'display_name', ''),
      ''
    ), 20)
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created_profile on auth.users;
create trigger on_auth_user_created_profile
after insert on auth.users
for each row execute procedure public.handle_new_auth_user();

-- 2) Maintain updated_at on profile changes.
create or replace function public.set_profile_updated_at()
returns trigger
language plpgsql
set search_path = public
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

drop trigger if exists profiles_set_updated_at on public.profiles;
create trigger profiles_set_updated_at
before update on public.profiles
for each row execute procedure public.set_profile_updated_at();

-- 3) Allow a member to delete only their own profile row.
drop policy if exists "members delete own profile" on public.profiles;
create policy "members delete own profile"
on public.profiles for delete to authenticated
using (id = auth.uid());

-- 4) Private photo bucket. Objects are not publicly readable.
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('profile-photos', 'profile-photos', false, 2097152,
        array['image/jpeg', 'image/png', 'image/webp'])
on conflict (id) do update
set public = false,
    file_size_limit = excluded.file_size_limit,
    allowed_mime_types = excluded.allowed_mime_types;

drop policy if exists "members upload own profile photos" on storage.objects;
create policy "members upload own profile photos"
on storage.objects for insert to authenticated
with check (
  bucket_id = 'profile-photos'
  and (storage.foldername(name))[1] = auth.uid()::text
);

drop policy if exists "members read own profile photos" on storage.objects;
create policy "members read own profile photos"
on storage.objects for select to authenticated
using (
  bucket_id = 'profile-photos'
  and (storage.foldername(name))[1] = auth.uid()::text
);

drop policy if exists "members update own profile photos" on storage.objects;
create policy "members update own profile photos"
on storage.objects for update to authenticated
using (
  bucket_id = 'profile-photos'
  and (storage.foldername(name))[1] = auth.uid()::text
)
with check (
  bucket_id = 'profile-photos'
  and (storage.foldername(name))[1] = auth.uid()::text
);

drop policy if exists "members delete own profile photos" on storage.objects;
create policy "members delete own profile photos"
on storage.objects for delete to authenticated
using (
  bucket_id = 'profile-photos'
  and (storage.foldername(name))[1] = auth.uid()::text
);

-- Photos belonging to other members must be delivered through trusted server code:
-- first call can_view_profile(member_id), then create a short-lived signed URL.
-- Do not make this bucket public and do not store signed URLs as permanent avatar URLs.

-- 5) Safe discovery RPC. It returns only presentation fields, never email or auth metadata.
-- RLS visibility, bilateral blocks, and the target member's threshold are checked
-- by can_view_profile() on the server for every returned row.
create or replace function public.get_discoverable_profiles(result_limit integer default 30)
returns table (
  member_id uuid,
  nickname text,
  introduction text,
  avatar_url text,
  interests text[],
  allow_messages boolean,
  similarity_percent integer
)
language sql
stable
security definer
set search_path = public, auth
as $$
  select
    p.id,
    p.nickname,
    p.introduction,
    p.avatar_url,
    p.interests,
    p.allow_messages,
    s.similarity_percent
  from public.profiles p
  left join public.compatibility_scores s
    on s.viewer_id = auth.uid()
   and s.profile_id = p.id
  where auth.uid() is not null
    and p.id <> auth.uid()
    and public.can_view_profile(p.id)
  order by s.similarity_percent desc nulls last, p.updated_at desc
  limit greatest(1, least(coalesce(result_limit, 30), 50));
$$;

revoke all on function public.get_discoverable_profiles(integer) from public;
grant execute on function public.get_discoverable_profiles(integer) to authenticated;

-- 6) Explicitly keep score/match writes unavailable to ordinary clients.
-- Trusted Edge Functions may write these using server credentials after validation.
drop policy if exists "members write compatibility scores" on public.compatibility_scores;
drop policy if exists "members write matches" on public.matches;

