-- Keep all paid products hidden for members until their country has explicitly
-- enabled paid services. This is independent from rewarded-ad availability.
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

  if not exists (
    select 1
      from public.profiles p
      join private.country_service_settings c
        on c.country_code = p.country_code
     where p.id = auth.uid()
       and c.enabled = true
       and c.paid_services_enabled = true
       and c.maintenance_mode = false
  ) then
    return '[]'::jsonb;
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
    where enabled = true
  ),'[]'::jsonb);
end;
$$;
