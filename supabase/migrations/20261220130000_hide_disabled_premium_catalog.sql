-- Members only receive premium catalog entries that the admin has explicitly enabled.
-- When the global switch is OFF, admin_set_all_monetization(false) disables every row,
-- so this RPC returns an empty array and the member app hides all premium entry points.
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
    where enabled = true
  ),'[]'::jsonb);
end;
$$;
