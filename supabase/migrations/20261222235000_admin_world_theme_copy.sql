create table if not exists private.world_theme_copies (
    id uuid primary key default gen_random_uuid(),
    name text not null check (char_length(btrim(name)) between 2 and 60),
    source_theme_id text not null check (source_theme_id in ('forest','garden','moon','atelier','afterglow','pixel','starlight','celestial')),
    created_at timestamptz not null default now(),
    created_by uuid not null references auth.users(id)
);
alter table private.world_theme_copies enable row level security;
revoke all on private.world_theme_copies from public, anon, authenticated;

create or replace function private.admin_list_world_theme_copies()
returns jsonb language plpgsql stable security definer set search_path=''
as $$
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    return coalesce((
        select jsonb_agg(jsonb_build_object(
            'id', id, 'name', name, 'source_theme_id', source_theme_id,
            'created_at', created_at
        ) order by created_at desc)
        from private.world_theme_copies
    ), '[]'::jsonb);
end;
$$;

create or replace function private.admin_copy_world_theme(p_source_theme_id text, p_name text)
returns jsonb language plpgsql security definer set search_path=''
as $$
declare
    v_id uuid;
    v_name text := btrim(coalesce(p_name, ''));
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    if p_source_theme_id not in ('forest','garden','moon','atelier','afterglow','pixel','starlight','celestial') then
        raise exception 'invalid_world_theme';
    end if;
    if char_length(v_name) < 2 or char_length(v_name) > 60 then
        raise exception 'invalid_world_theme_copy_name';
    end if;
    insert into private.world_theme_copies(name, source_theme_id, created_by)
    values (v_name, p_source_theme_id, auth.uid())
    returning id into v_id;
    insert into private.admin_audit_logs(actor_id, action, details)
    values (auth.uid(), 'world_theme_copied',
        jsonb_build_object('copy_id', v_id, 'name', v_name, 'source_theme_id', p_source_theme_id));
    return jsonb_build_object('id', v_id, 'name', v_name, 'source_theme_id', p_source_theme_id);
end;
$$;

create or replace function public.admin_list_world_theme_copies()
returns jsonb language sql stable security invoker set search_path=''
as $$ select private.admin_list_world_theme_copies(); $$;
create or replace function public.admin_copy_world_theme(p_source_theme_id text, p_name text)
returns jsonb language sql security invoker set search_path=''
as $$ select private.admin_copy_world_theme(p_source_theme_id, p_name); $$;

revoke all on function private.admin_list_world_theme_copies() from public, anon;
revoke all on function private.admin_copy_world_theme(text,text) from public, anon;
revoke all on function public.admin_list_world_theme_copies() from public, anon;
revoke all on function public.admin_copy_world_theme(text,text) from public, anon;
grant execute on function public.admin_list_world_theme_copies() to authenticated;
grant execute on function public.admin_copy_world_theme(text,text) to authenticated;
