-- Preserve the real numbered theme slots as well as the named legacy themes.
-- Theme 2 is the persisted "theme2" slot; Theme 3 can copy that presentation.
alter table private.app_runtime_settings
    drop constraint if exists app_runtime_settings_world_theme_id_check;

alter table private.app_runtime_settings
    add constraint app_runtime_settings_world_theme_id_check
    check (world_theme_id in (
        'theme1', 'theme2', 'theme3',
        'forest', 'garden', 'moon', 'atelier', 'afterglow',
        'pixel', 'starlight', 'celestial'
    ));

alter table private.world_theme_slot_copies
    drop constraint if exists world_theme_slot_copies_target_theme_id_check;
alter table private.world_theme_slot_copies
    drop constraint if exists world_theme_slot_copies_source_theme_id_check;

alter table private.world_theme_slot_copies
    add constraint world_theme_slot_copies_target_theme_id_check
    check (target_theme_id in (
        'theme1', 'theme2', 'theme3',
        'forest', 'garden', 'moon', 'atelier', 'afterglow',
        'pixel', 'starlight', 'celestial'
    ));
alter table private.world_theme_slot_copies
    add constraint world_theme_slot_copies_source_theme_id_check
    check (source_theme_id in (
        'theme1', 'theme2', 'theme3',
        'forest', 'garden', 'moon', 'atelier', 'afterglow',
        'pixel', 'starlight', 'celestial'
    ));

create or replace function private.admin_update_world_theme(p_theme_id text)
returns text language plpgsql security definer set search_path=''
as $$
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    if p_theme_id not in (
        'theme1', 'theme2', 'theme3',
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

create or replace function private.admin_copy_world_theme_slot(
    p_source_theme_id text,
    p_target_theme_id text
) returns jsonb
language plpgsql
security definer
set search_path=''
as $body$
declare
    v_effective_source text;
begin
    perform private.require_admin(array['super_admin','operations_admin']);

    if p_source_theme_id not in (
        'theme1', 'theme2', 'theme3',
        'forest', 'garden', 'moon', 'atelier', 'afterglow',
        'pixel', 'starlight', 'celestial'
    ) or p_target_theme_id not in (
        'theme1', 'theme2', 'theme3',
        'forest', 'garden', 'moon', 'atelier', 'afterglow',
        'pixel', 'starlight', 'celestial'
    ) then
        raise exception 'invalid_world_theme_slot';
    end if;
    if p_source_theme_id = p_target_theme_id then
        raise exception 'world_theme_source_target_must_differ';
    end if;

    select coalesce(
        (select source_theme_id
         from private.world_theme_slot_copies
         where target_theme_id = p_source_theme_id),
        p_source_theme_id
    ) into v_effective_source;

    insert into private.world_theme_slot_copies(target_theme_id, source_theme_id, updated_at, updated_by)
    values (p_target_theme_id, v_effective_source, now(), auth.uid())
    on conflict (target_theme_id) do update
        set source_theme_id = excluded.source_theme_id,
            updated_at = now(),
            updated_by = auth.uid();

    insert into private.admin_audit_logs(actor_id, action, details)
    values (auth.uid(), 'world_theme_slot_copied',
        jsonb_build_object('source_theme_id', p_source_theme_id, 'effective_source_theme_id', v_effective_source, 'target_theme_id', p_target_theme_id));

    return jsonb_build_object(
        'source_theme_id', v_effective_source,
        'target_theme_id', p_target_theme_id
    );
end;
$body$;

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
        case when p_theme_id in (
            'theme1', 'theme2', 'theme3',
            'forest', 'garden', 'moon', 'atelier', 'afterglow',
            'pixel', 'starlight', 'celestial'
        ) then p_theme_id else 'forest' end
    );
$body$;

revoke all on function private.admin_update_world_theme(text) from public, anon;
grant execute on function private.admin_update_world_theme(text) to authenticated;
revoke all on function private.admin_copy_world_theme_slot(text,text) from public, anon;
revoke all on function private.admin_list_world_theme_slot_copies() from public, anon;
revoke all on function private.get_world_theme_render_id(text) from public;
grant execute on function private.admin_copy_world_theme_slot(text,text) to authenticated;
grant execute on function private.admin_list_world_theme_slot_copies() to authenticated;
grant execute on function private.get_world_theme_render_id(text) to anon, authenticated;

create or replace function public.admin_update_world_theme(p_theme_id text)
returns text language sql security invoker set search_path=''
as $$ select private.admin_update_world_theme(p_theme_id); $$;

create or replace function public.admin_copy_world_theme_slot(p_source_theme_id text, p_target_theme_id text)
returns jsonb language sql security invoker set search_path=''
as $$ select private.admin_copy_world_theme_slot(p_source_theme_id, p_target_theme_id); $$;

create or replace function public.get_world_theme_render_id(p_theme_id text)
returns text language sql stable security invoker set search_path=''
as $$ select private.get_world_theme_render_id(p_theme_id); $$;

revoke all on function public.admin_update_world_theme(text) from public, anon;
revoke all on function public.admin_copy_world_theme_slot(text,text) from public, anon;
revoke all on function public.get_world_theme_render_id(text) from public;
grant execute on function public.admin_update_world_theme(text) to authenticated;
grant execute on function public.admin_copy_world_theme_slot(text,text) to authenticated;
grant execute on function public.get_world_theme_render_id(text) to anon, authenticated;
