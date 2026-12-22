-- Keep the admin catalog, persisted world-theme constraint, and RPC validation aligned.
-- Theme 2 is rendered by the celestial slot; starlight and celestial were visible
-- in AdminCenter but were rejected by the earlier six-slot database migration.

alter table private.app_runtime_settings
    drop constraint if exists app_runtime_settings_world_theme_id_check;

alter table private.app_runtime_settings
    add constraint app_runtime_settings_world_theme_id_check
    check (world_theme_id in (
        'forest', 'garden', 'moon', 'atelier', 'afterglow',
        'pixel', 'starlight', 'celestial'
    ));

create or replace function private.admin_update_world_theme(p_theme_id text)
returns text language plpgsql security definer set search_path=''
as $$
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    if p_theme_id not in (
        'forest', 'garden', 'moon', 'atelier', 'afterglow',
        'pixel', 'starlight', 'celestial'
    ) then
        raise exception 'invalid_world_theme';
    end if;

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

create or replace function public.admin_update_world_theme(p_theme_id text)
returns text language sql security invoker set search_path=''
as $$ select private.admin_update_world_theme(p_theme_id); $$;

revoke all on function public.admin_update_world_theme(text) from public, anon;
grant execute on function public.admin_update_world_theme(text) to authenticated;
