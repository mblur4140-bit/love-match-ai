-- Pre-release report scope contract shared with the application and AdMob SSV v2.
alter table public.professional_report_unlocks
  rename column relationship_context to report_scope;

alter table public.professional_report_unlocks
  drop constraint if exists professional_report_unlocks_relationship_context_check;

alter table public.professional_report_unlocks
  add constraint professional_report_unlocks_report_scope_check
  check (report_scope in ('core','romantic','friendship','workplace','family'));

alter table public.professional_report_unlocks
  drop constraint if exists professional_report_unlocks_report_scope_check;

alter table public.professional_report_unlocks
  add constraint professional_report_unlocks_report_scope_check
  check (report_scope in ('core','romantic','friendship','workplace','family'));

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
  v_today date := (now() at time zone 'Asia/Seoul')::date;
  v_count integer;
begin
  if coalesce(auth.jwt() ->> 'role', '') <> 'service_role' then
    raise exception 'service_role_required';
  end if;
  if p_user_id is null
     or p_report_key is null
     or p_relationship_context is null
     or p_report_key !~ '^[0-9a-f]{64}$'
     or p_relationship_context not in ('core','romantic','friendship','workplace','family')
     or p_report_version is null or p_report_version < 1
     or length(coalesce(p_ad_transaction_id, '')) < 8 then
    raise exception 'invalid_report_unlock';
  end if;

  perform pg_catalog.pg_advisory_xact_lock(
    pg_catalog.hashtextextended(p_user_id::text || v_today::text, 0)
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

  if exists (select 1 from public.rewarded_ad_events where ad_transaction_id = p_ad_transaction_id) then
    raise exception 'ad_transaction_already_used';
  end if;

  select count(*)::integer into v_count
    from public.rewarded_ad_events
   where user_id = p_user_id
     and (created_at at time zone 'Asia/Seoul')::date = v_today;
  if v_count >= 10 then
    raise exception 'daily_ad_limit_reached';
  end if;

  -- Counts toward the shared daily rewarded-ad quota without crediting wallet points.
  insert into public.rewarded_ad_events(user_id, ad_transaction_id)
    values (p_user_id, p_ad_transaction_id);

  insert into public.professional_report_unlocks(
    user_id, report_key, report_scope, report_version, ad_transaction_id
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