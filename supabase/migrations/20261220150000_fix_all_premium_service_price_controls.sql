-- Keep admin-adjustable pricing available for all nine premium products.
-- Admin visibility switches never grant purchase entitlements or mark a product sales-ready.
create or replace function private.admin_update_monetization_service(
 p_service_key text,p_enabled boolean,p_price_krw integer
) returns boolean
language plpgsql
security definer
set search_path=''
as $$
declare
 v_role text;
 v_old_enabled boolean;
 v_old_price integer;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);

 if p_service_key is null
    or p_service_key not in (
      'ad_free_pass','premium_report','premium_profile','advanced_filters','premium_subscription',
      'relationship_coach','conversation_coach','relationship_journal','date_activity_planner'
    )
    or p_enabled is null
    or p_price_krw is null
    or p_price_krw not between 0 and 10000000 then
   raise exception 'invalid_monetization_setting';
 end if;

 select enabled,price_krw
   into v_old_enabled,v_old_price
   from private.monetization_service_settings
  where service_key=p_service_key
  for update;

 if not found then
   raise exception 'monetization_service_not_found';
 end if;

 update private.monetization_service_settings
    set enabled=p_enabled,
        price_krw=p_price_krw,
        updated_at=now(),
        updated_by=auth.uid()
  where service_key=p_service_key;

 insert into private.admin_audit_logs(actor_id,action,details)
 values(auth.uid(),'monetization_service_updated',jsonb_build_object(
   'service_key',p_service_key,
   'enabled_before',v_old_enabled,
   'enabled_after',p_enabled,
   'price_krw_before',v_old_price,
   'price_krw_after',p_price_krw
 ));

 return true;
end;
$$;

revoke all on function private.admin_update_monetization_service(text,boolean,integer) from public,anon;
grant execute on function private.admin_update_monetization_service(text,boolean,integer) to authenticated;

create or replace function public.admin_update_monetization_service(
 p_service_key text,p_enabled boolean,p_price_krw integer
) returns boolean
language sql
security invoker
set search_path=''
as $$ select private.admin_update_monetization_service(p_service_key,p_enabled,p_price_krw); $$;

revoke all on function public.admin_update_monetization_service(text,boolean,integer) from public,anon;
grant execute on function public.admin_update_monetization_service(text,boolean,integer) to authenticated;
