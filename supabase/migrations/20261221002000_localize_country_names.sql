update private.country_service_settings
set country_name = case country_code
  when 'JP' then '日本'
  when 'TW' then '台灣'
  when 'KR' then '대한민국'
  else country_name
end
where country_code in ('KR','JP','TW');
