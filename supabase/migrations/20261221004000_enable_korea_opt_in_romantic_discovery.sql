-- Keep romantic discovery available in the Korea-first launch.
-- Members still control their own participation through seeking_romantic.
-- The global admin feature switch and country-level admin switch remain authoritative.
update private.country_service_settings
set romantic_discovery_enabled = true,
    updated_at = now()
where country_code = 'KR'
  and enabled = true;
