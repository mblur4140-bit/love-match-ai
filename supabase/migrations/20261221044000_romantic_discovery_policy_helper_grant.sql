-- Permit policy evaluation to call the private, non-API feature guard.
-- The private schema is not exposed through PostgREST; this grants no table access.
grant usage on schema private to authenticated;
grant execute on function private.is_romantic_discovery_enabled() to authenticated;
