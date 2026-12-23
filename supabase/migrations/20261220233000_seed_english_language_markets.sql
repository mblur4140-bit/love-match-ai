insert into private.country_service_settings
(country_code, country_name, locale_tag, enabled, signup_enabled, romantic_discovery_enabled, ads_enabled, paid_services_enabled, maintenance_mode)
values
('US','미국','en-US',false,false,false,true,false,false),
('CA','캐나다','en-CA',false,false,false,true,false,false),
('GB','영국','en-GB',false,false,false,true,false,false),
('AU','호주','en-AU',false,false,false,true,false,false)
on conflict (country_code) do update
set country_name = excluded.country_name,
    locale_tag = excluded.locale_tag;
