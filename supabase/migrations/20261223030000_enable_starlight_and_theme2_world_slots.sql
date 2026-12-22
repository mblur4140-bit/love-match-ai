-- Keep the admin catalog, persisted world-theme constraint, and RPC validation aligned.
-- Theme 2 is rendered by the celestial slot; starlight and celestial were visible
-- in AdminCenter but were rejected by the earlier six-slot database migration.

alter table private.app_runtime_settings
    drop constraint if exists app_runtime_settings_world_theme_id_check;

alter table private.app_runtime_settings
    add constraint app_runtime_settings_world_theme_id_check
    check (world_theme_id in (
        'forest', 'garden', 'moon', 'atelier', 'afterglow',
        'pixel', 'starlight', 'celestial', 'theme2'
    ));

create or replace function private.admin_update_world_theme(p_theme_id text)
returns text language plpgsql security definer set search_path=''
as $$
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    if p_theme_id not in (
        'forest', 'garden', 'moon', 'atelier', 'afterglow',
        'pixel', 'starlight', 'celestial', 'theme2'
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

-- The database may still store the original Theme 2 identifier. Resolve it to
-- the current celestial presentation without rewriting the saved selection.
create or replace function private.get_world_theme_render_id(p_theme_id text)
returns text
language sql
stable
security definer
set search_path=''
as $body$
    select coalesce(
        (select source_theme_id
         from private.world_theme_slot_copies
         where target_theme_id = p_theme_id),
        case
            when p_theme_id = 'theme2' then 'celestial'
            when p_theme_id in ('forest','garden','moon','atelier','afterglow','pixel','starlight','celestial')
                then p_theme_id
            else 'forest'
        end
    );
$body$;

revoke all on function private.get_world_theme_render_id(text) from public;
grant execute on function private.get_world_theme_render_id(text) to anon, authenticated;

create or replace function public.get_world_theme_render_id(p_theme_id text)
returns text language sql stable security invoker set search_path=''
as $body$ select private.get_world_theme_render_id(p_theme_id); $body$;

revoke all on function public.get_world_theme_render_id(text) from public;
grant execute on function public.get_world_theme_render_id(text) to anon, authenticated;
