create table if not exists private.push_device_tokens (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  token text not null,
  platform text not null default 'android' check (platform in ('android')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique(user_id,token)
);
create index if not exists push_device_tokens_user_idx on private.push_device_tokens(user_id);
alter table private.push_device_tokens enable row level security;
revoke all on private.push_device_tokens from public,anon,authenticated;

create or replace function private.register_push_device(p_token text)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 if length(trim(coalesce(p_token,''))) not between 20 and 4096 then raise exception 'invalid_push_token'; end if;
 insert into private.push_device_tokens(user_id,token,platform,updated_at)
 values(auth.uid(),trim(p_token),'android',now())
 on conflict(user_id,token) do update set updated_at=now();
 return true;
end $$;

create or replace function private.unregister_push_device(p_token text)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 delete from private.push_device_tokens where user_id=auth.uid() and token=trim(coalesce(p_token,''));
 return true;
end $$;

create or replace function public.register_push_device(p_token text)
returns boolean language sql security definer set search_path=''
as $$ select private.register_push_device(p_token) $$;
create or replace function public.unregister_push_device(p_token text)
returns boolean language sql security definer set search_path=''
as $$ select private.unregister_push_device(p_token) $$;

revoke all on function private.register_push_device(text) from public,anon,authenticated;
revoke all on function private.unregister_push_device(text) from public,anon,authenticated;
revoke all on function public.register_push_device(text) from public,anon;
revoke all on function public.unregister_push_device(text) from public,anon;
grant execute on function public.register_push_device(text) to authenticated;
grant execute on function public.unregister_push_device(text) to authenticated;