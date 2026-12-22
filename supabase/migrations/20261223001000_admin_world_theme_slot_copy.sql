create table if not exists private.world_theme_slot_copies (
    target_theme_id text primary key check (target_theme_id in ('forest','garden','moon','atelier','afterglow','pixel','starlight','celestial')),
    source_theme_id text not null check (source_theme_id in ('forest','garden','moon','atelier','afterglow','pixel','starlight','celestial')),
    updated_at timestamptz not null default now(),
    updated_by uuid references auth.users(id),
    constraint world_theme_slot_copy_not_self check (target_theme_id <> source_theme_id)
);

alter table private.world_theme_slot_copies enable row level security;
revoke all on private.world_theme_slot_copies from public, anon, authenticated;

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

    if p_source_theme_id not in ('forest','garden','moon','atelier','afterglow','pixel','starlight','celestial')
       or p_target_theme_id not in ('forest','garden','moon','atelier','afterglow','pixel','starlight','celestial') then
        raise exception 'invalid_world_theme_slot';
    end if;
    if p_source_theme_id = p_target_theme_id then
        raise exception 'world_theme_source_target_must_differ';
    end if;

    select coalesce(
        (select source_theme_id from private.world_theme_slot_copies where target_theme_id = p_source_theme_id),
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

create or replace function private.admin_list_world_theme_slot_copies()
returns jsonb
language plpgsql
stable
security definer
set search_path=''
as $body$
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    return coalesce(
        (select jsonb_agg(
            jsonb_build_object(
                'target_theme_id', target_theme_id,
                'source_theme_id', source_theme_id,
                'updated_at', updated_at
            ) order by target_theme_id
        ) from private.world_theme_slot_copies),
        '[]'::jsonb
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
        case when p_theme_id in ('forest','garden','moon','atelier','afterglow','pixel','starlight','celestial')
             then p_theme_id else 'forest' end
    );
$body$;

revoke all on function private.admin_copy_world_theme_slot(text,text) from public, anon;
revoke all on function private.admin_list_world_theme_slot_copies() from public, anon;
revoke all on function private.get_world_theme_render_id(text) from public;
grant execute on function private.admin_copy_world_theme_slot(text,text) to authenticated;
grant execute on function private.admin_list_world_theme_slot_copies() to authenticated;
grant execute on function private.get_world_theme_render_id(text) to anon, authenticated;

create or replace function public.admin_copy_world_theme_slot(p_source_theme_id text, p_target_theme_id text)
returns jsonb language sql security invoker set search_path=''
as $body$ select private.admin_copy_world_theme_slot(p_source_theme_id, p_target_theme_id); $body$;

create or replace function public.admin_list_world_theme_slot_copies()
returns jsonb language sql security invoker set search_path=''
as $body$ select private.admin_list_world_theme_slot_copies(); $body$;

create or replace function public.get_world_theme_render_id(p_theme_id text)
returns text language sql stable security invoker set search_path=''
as $body$ select private.get_world_theme_render_id(p_theme_id); $body$;

revoke all on function public.admin_copy_world_theme_slot(text,text) from public, anon;
revoke all on function public.admin_list_world_theme_slot_copies() from public, anon;
revoke all on function public.get_world_theme_render_id(text) from public;
grant execute on function public.admin_copy_world_theme_slot(text,text) to authenticated;
grant execute on function public.admin_list_world_theme_slot_copies() to authenticated;
grant execute on function public.get_world_theme_render_id(text) to anon, authenticated;
