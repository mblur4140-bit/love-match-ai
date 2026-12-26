-- App page: N/A — backend push-token ownership shared by ACTIVE announcement and customer-support notifications.
begin;

-- One FCM registration token represents one app installation. Keep the most
-- recently refreshed account association before enforcing global uniqueness.
delete from private.push_device_tokens older
using private.push_device_tokens newer
where older.token = newer.token
  and (
    older.updated_at < newer.updated_at
    or (older.updated_at = newer.updated_at and older.id < newer.id)
  );

create unique index if not exists push_device_tokens_token_uidx
  on private.push_device_tokens(token);

create or replace function private.register_push_device(p_token text)
returns boolean
language plpgsql
security definer
set search_path=''
as $$
declare
  v_token text := trim(coalesce(p_token, ''));
begin
  if auth.uid() is null then
    raise exception 'authentication_required';
  end if;
  if length(v_token) not between 20 and 4096 then
    raise exception 'invalid_push_token';
  end if;

  -- Transfer the installation token to the currently authenticated account.
  -- This prevents a previous account from continuing to receive its pushes
  -- when best-effort unregister during logout could not reach the server.
  insert into private.push_device_tokens(user_id, token, platform, updated_at)
  values(auth.uid(), v_token, 'android', now())
  on conflict(token) do update
    set user_id = excluded.user_id,
        platform = excluded.platform,
        updated_at = now();

  return true;
end;
$$;

revoke all on function private.register_push_device(text) from public, anon, authenticated;
revoke all on function public.register_push_device(text) from public, anon;
grant execute on function public.register_push_device(text) to authenticated;

commit;
