-- Cloud backup is a paid entitlement, independent from catalog visibility.
create table if not exists private.member_entitlements (
    user_id uuid not null references auth.users(id) on delete cascade,
    entitlement_key text not null,
    status text not null check (status in ('active','expired','revoked')),
    expires_at timestamptz,
    source text not null default 'google_play',
    updated_at timestamptz not null default now(),
    created_at timestamptz not null default now(),
    primary key (user_id, entitlement_key)
);

alter table private.member_entitlements enable row level security;
revoke all on private.member_entitlements from anon, authenticated;
grant all on private.member_entitlements to service_role;

create or replace function private.has_active_cloud_backup_entitlement()
returns boolean
language sql
stable
security definer
set search_path = pg_catalog
as $$
    select auth.uid() is not null
       and exists (
           select 1
           from private.member_entitlements e
           where e.user_id = auth.uid()
             and e.entitlement_key = 'cloud_backup'
             and e.status = 'active'
             and e.expires_at is not null
             and e.expires_at > now()
       );
$$;

revoke all on function private.has_active_cloud_backup_entitlement() from public, anon;
grant usage on schema private to authenticated;
grant execute on function private.has_active_cloud_backup_entitlement() to authenticated;

create table if not exists public.relationship_coaching_records (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    record_type text not null check (record_type in ('conversation_coach','relationship_growth')),
    title text not null default '',
    payload jsonb not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint coaching_record_title_length check (char_length(title) <= 120),
    constraint coaching_record_payload_size check (pg_column_size(payload) <= 65536)
);

create index if not exists relationship_coaching_records_owner_updated_idx
    on public.relationship_coaching_records(user_id, updated_at desc);

alter table public.relationship_coaching_records enable row level security;
revoke all on public.relationship_coaching_records from anon;
grant select, insert, update, delete on public.relationship_coaching_records to authenticated;

drop policy if exists "Paid members read own coaching backups" on public.relationship_coaching_records;
create policy "Paid members read own coaching backups"
on public.relationship_coaching_records for select to authenticated
using ((select auth.uid()) = user_id and (select private.has_active_cloud_backup_entitlement()));

drop policy if exists "Paid members create own coaching backups" on public.relationship_coaching_records;
create policy "Paid members create own coaching backups"
on public.relationship_coaching_records for insert to authenticated
with check ((select auth.uid()) = user_id and (select private.has_active_cloud_backup_entitlement()));

drop policy if exists "Paid members update own coaching backups" on public.relationship_coaching_records;
create policy "Paid members update own coaching backups"
on public.relationship_coaching_records for update to authenticated
using ((select auth.uid()) = user_id and (select private.has_active_cloud_backup_entitlement()))
with check ((select auth.uid()) = user_id and (select private.has_active_cloud_backup_entitlement()));

drop policy if exists "Paid members delete own coaching backups" on public.relationship_coaching_records;
create policy "Paid members delete own coaching backups"
on public.relationship_coaching_records for delete to authenticated
using ((select auth.uid()) = user_id and (select private.has_active_cloud_backup_entitlement()));

create or replace function private.enforce_coaching_backup_quota()
returns trigger
language plpgsql
set search_path = pg_catalog
as $$
declare
    current_count integer;
    current_bytes bigint;
begin
    if new.payload is null or pg_column_size(new.payload) > 65536 then
        raise exception '각 백업 기록은 64KB 이하여야 합니다.';
    end if;

    perform pg_advisory_xact_lock(hashtextextended(new.user_id::text, 781204));

    select count(*), coalesce(sum(pg_column_size(payload)), 0)
      into current_count, current_bytes
      from public.relationship_coaching_records
     where user_id = new.user_id
       and (tg_op <> 'UPDATE' or id <> new.id);

    if current_count >= 200 then
        raise exception '클라우드 백업은 계정당 최대 200개까지 보관할 수 있습니다.';
    end if;
    if current_bytes + pg_column_size(new.payload) > 5242880 then
        raise exception '클라우드 백업 용량 한도(5MB)에 도달했습니다.';
    end if;

    new.updated_at := now();
    return new;
end;
$$;

drop trigger if exists enforce_coaching_backup_quota on public.relationship_coaching_records;
create trigger enforce_coaching_backup_quota
before insert or update of payload, user_id on public.relationship_coaching_records
for each row execute function private.enforce_coaching_backup_quota();

revoke all on function private.enforce_coaching_backup_quota() from public, anon, authenticated;
