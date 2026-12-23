-- Expand the member-facing premium catalog. Availability is separate from payment readiness.
alter table private.monetization_service_settings
  drop constraint if exists monetization_service_settings_service_key_check;

alter table private.monetization_service_settings
  add constraint monetization_service_settings_service_key_check
  check (service_key in (
    'ad_free_pass','premium_report','premium_profile','advanced_filters','premium_subscription',
    'relationship_coach','conversation_coach','relationship_journal','date_activity_planner'
  ));

alter table private.monetization_service_settings
  add column if not exists sales_ready boolean not null default false;

insert into private.monetization_service_settings(service_key,enabled,price_krw,sales_ready) values
 ('relationship_coach',false,5900,false),
 ('conversation_coach',false,2900,false),
 ('relationship_journal',false,3900,false),
 ('date_activity_planner',false,1900,false)
on conflict(service_key) do nothing;

-- Payment readiness is deliberately not editable by the normal admin catalog toggle.
-- It stays false until Play Billing and server-side purchase lifecycle verification are complete.
update private.monetization_service_settings set sales_ready=false;

create or replace function private.member_get_monetization_catalog()
returns jsonb
language plpgsql
security definer
set search_path=''
as $$
begin
  if auth.uid() is null then
    raise exception 'authentication_required';
  end if;
  return coalesce((
    select jsonb_agg(jsonb_build_object(
      'service_key',service_key,
      'enabled',enabled,
      'price_krw',price_krw,
      'sales_ready',sales_ready
    ) order by case service_key
      when 'premium_report' then 1
      when 'relationship_coach' then 2
      when 'conversation_coach' then 3
      when 'relationship_journal' then 4
      when 'date_activity_planner' then 5
      when 'advanced_filters' then 6
      when 'premium_subscription' then 7
      when 'ad_free_pass' then 8
      when 'premium_profile' then 9
      else 99 end)
    from private.monetization_service_settings
  ),'[]'::jsonb);
end;
$$;
revoke all on function private.member_get_monetization_catalog() from public,anon,authenticated;
grant execute on function private.member_get_monetization_catalog() to authenticated;

create or replace function public.member_get_monetization_catalog()
returns jsonb
language sql
security invoker
set search_path=''
as $$ select private.member_get_monetization_catalog(); $$;
revoke all on function public.member_get_monetization_catalog() from public,anon;
grant execute on function public.member_get_monetization_catalog() to authenticated;
