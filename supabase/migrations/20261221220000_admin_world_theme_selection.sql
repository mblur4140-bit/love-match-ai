create table if not exists private.app_runtime_settings (
    singleton boolean primary key default true check (singleton),
    world_theme_id text not null default 'forest' check (world_theme_id in ('forest','garden','moon')),
    updated_at timestamptz not null default now(),
    updated_by uuid references auth.users(id)
);
alter table private.app_runtime_settings enable row level security;
revoke all on private.app_runtime_settings from public, anon, authenticated;
insert into private.app_runtime_settings(singleton, world_theme_id)
values (true, 'forest') on conflict (singleton) do nothing;

create or replace function private.get_world_theme()
returns text language sql stable security definer set search_path=''
as $$ select coalesce((select world_theme_id from private.app_runtime_settings where singleton=true), 'forest'); $$;
revoke all on function private.get_world_theme() from public;
grant execute on function private.get_world_theme() to anon, authenticated;

create or replace function private.admin_update_world_theme(p_theme_id text)
returns text language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
    v_role := private.require_admin(array['super_admin','operations_admin']);
    if p_theme_id not in ('forest','garden','moon') then raise exception 'invalid_world_theme'; end if;
    insert into private.app_runtime_settings(singleton, world_theme_id, updated_at, updated_by)
    values (true, p_theme_id, now(), auth.uid())
    on conflict (singleton) do update
      set world_theme_id=excluded.world_theme_id, updated_at=now(), updated_by=auth.uid();
    insert into private.admin_audit_logs(actor_id, action, details)
    values (auth.uid(), 'world_theme_updated', jsonb_build_object('theme_id', p_theme_id));
    return p_theme_id;
end;
$$;
revoke all on function private.admin_update_world_theme(text) from public, anon;
grant execute on function private.admin_update_world_theme(text) to authenticated;

create or replace function public.get_world_theme()
returns text language sql stable security invoker set search_path=''
as $$ select private.get_world_theme(); $$;
create or replace function public.admin_update_world_theme(p_theme_id text)
returns text language sql security invoker set search_path=''
as $$ select private.admin_update_world_theme(p_theme_id); $$;
revoke all on function public.get_world_theme() from public;
revoke all on function public.admin_update_world_theme(text) from public, anon;
grant execute on function public.get_world_theme() to anon, authenticated;
grant execute on function public.admin_update_world_theme(text) to authenticated;
