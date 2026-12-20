-- Persistent, account-owned unlocks for professional relationship reports.
-- Only verified AdMob SSV callbacks may create rows; members can read only their own unlocks.

create table if not exists public.professional_report_unlocks (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  report_key text not null check (report_key ~ '^[0-9a-f]{64}$'),
  relationship_context text not null check (relationship_context in ('romantic','friendship','workplace','family')),
  report_version integer not null default 1 check (report_version > 0),
  ad_transaction_id text not null unique,
  unlocked_at timestamptz not null default now(),
  unique (user_id, report_key)
);

alter table public.professional_report_unlocks enable row level security;
revoke all on table public.professional_report_unlocks from public, anon;
grant select on table public.professional_report_unlocks to authenticated;

drop policy if exists "members read own professional report unlocks" on public.professional_report_unlocks;
create policy "members read own professional report unlocks"
  on public.professional_report_unlocks
  for select
  to authenticated
  using ((select auth.uid()) = user_id);

create or replace function public.grant_professional_report_unlock(
  p_user_id uuid,
  p_report_key text,
  p_relationship_context text,
  p_report_version integer,
  p_ad_transaction_id text
)
returns boolean
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_existing public.professional_report_unlocks%rowtype;
begin
  if coalesce(current_setting('request.jwt.claim.role', true), '') <> 'service_role' then
    raise exception 'service_role_required';
  end if;
  if p_user_id is null
     or p_report_key is null
     or p_relationship_context is null
     or p_report_key !~ '^[0-9a-f]{64}$'
     or p_relationship_context not in ('romantic','friendship','workplace','family')
     or p_report_version is null or p_report_version < 1
     or length(coalesce(p_ad_transaction_id, '')) < 8 then
    raise exception 'invalid_report_unlock';
  end if;

  perform pg_catalog.pg_advisory_xact_lock(
    pg_catalog.hashtextextended(p_user_id::text || ':' || p_report_key, 0)
  );

  select * into v_existing
    from public.professional_report_unlocks
   where ad_transaction_id = p_ad_transaction_id;
  if found then
    if v_existing.user_id <> p_user_id or v_existing.report_key <> p_report_key then
      raise exception 'ad_transaction_already_used';
    end if;
    return true;
  end if;

  insert into public.professional_report_unlocks(
    user_id, report_key, relationship_context, report_version, ad_transaction_id
  ) values (
    p_user_id, p_report_key, p_relationship_context, p_report_version, p_ad_transaction_id
  )
  on conflict (user_id, report_key) do nothing;

  return true;
end;
$$;

revoke all on function public.grant_professional_report_unlock(uuid, text, text, integer, text)
  from public, anon, authenticated;
grant execute on function public.grant_professional_report_unlock(uuid, text, text, integer, text)
  to service_role;
