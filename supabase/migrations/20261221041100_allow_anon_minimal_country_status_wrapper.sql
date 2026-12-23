-- The anonymous signup status wrapper calls one narrowly granted private function.
-- The private schema is not exposed through the Data API; no table privileges are granted.
grant usage on schema private to anon;
grant execute on function private.get_country_service_status(text) to anon;
notify pgrst, 'reload schema';
