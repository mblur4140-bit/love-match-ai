-- Public invoker RPC wrappers delegate to these private functions.
-- Authorization remains enforced inside each SECURITY DEFINER implementation.
grant execute on function private.admin_set_romantic_discovery_enabled(boolean) to authenticated;
grant execute on function private.admin_update_country_service_settings(text,boolean,boolean,boolean,boolean,boolean,boolean) to authenticated;
grant execute on function private.get_my_match_introductions() to authenticated;
