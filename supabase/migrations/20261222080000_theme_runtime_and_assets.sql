
create or replace function private.admin_register_theme_asset(
    p_theme_id text,
    p_storage_path text,
    p_asset_role text,
    p_content_type text,
    p_byte_size bigint,
    p_width integer default null,
    p_height integer default null
)
returns uuid language plpgsql security definer set search_path=''
as $$
declare v_id uuid;
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    if p_storage_path not like ('themes/'||p_theme_id||'/%')
       or p_asset_role not in ('thumbnail','logo','home_background','screen_background','icon','decoration','font')
       or p_content_type not in ('image/jpeg','image/png','image/webp','image/avif','font/woff2')
       or p_byte_size not between 1 and 15728640 then
        raise exception 'invalid_theme_asset';
    end if;
    if not exists(select 1 from private.theme_catalog where id=p_theme_id and lifecycle_status<>'deleting') then
        raise exception 'theme_not_found_or_deleting';
    end if;
    insert into private.theme_assets(theme_id,asset_role,storage_path,content_type,byte_size,width,height,created_by)
    values(p_theme_id,p_asset_role,p_storage_path,p_content_type,p_byte_size,p_width,p_height,auth.uid())
    on conflict(storage_path) do update set
        asset_role=excluded.asset_role,content_type=excluded.content_type,
        byte_size=excluded.byte_size,width=excluded.width,height=excluded.height
    returning id into v_id;
    update private.theme_catalog set version=version+1,updated_at=now(),updated_by=auth.uid()
    where id=p_theme_id;
    return v_id;
end;
$$;

create or replace function public.admin_register_theme_asset(
    p_theme_id text,p_storage_path text,p_asset_role text,p_content_type text,p_byte_size bigint,
    p_width integer default null,p_height integer default null
)
returns uuid language sql security invoker set search_path=''
as $$ select private.admin_register_theme_asset(p_theme_id,p_storage_path,p_asset_role,p_content_type,p_byte_size,p_width,p_height); $$;
revoke all on function private.admin_register_theme_asset(text,text,text,text,bigint,integer,integer) from public,anon;
grant execute on function private.admin_register_theme_asset(text,text,text,text,bigint,integer,integer) to authenticated;
revoke all on function public.admin_register_theme_asset(text,text,text,text,bigint,integer,integer) from public,anon;
grant execute on function public.admin_register_theme_asset(text,text,text,text,bigint,integer,integer) to authenticated;

create or replace function private.get_active_theme()
returns jsonb language sql stable security definer set search_path=''
as $$
    select jsonb_build_object(
        'id',t.id,
        'display_name',t.display_name,
        'description',t.description,
        'design_tokens',t.design_tokens,
        'version',t.version,
        'assets',coalesce((
            select jsonb_object_agg(a.asset_role,a.storage_path)
            from private.theme_assets a where a.theme_id=t.id
        ),'{}'::jsonb)
    )
    from private.theme_catalog t
    where t.id=private.get_world_theme() and t.lifecycle_status='published'
    limit 1;
$$;
revoke all on function private.get_active_theme() from public;
grant execute on function private.get_active_theme() to anon,authenticated;
create or replace function public.get_active_theme()
returns jsonb language sql stable security invoker set search_path=''
as $$ select private.get_active_theme(); $$;
revoke all on function public.get_active_theme() from public;
grant execute on function public.get_active_theme() to anon,authenticated;
