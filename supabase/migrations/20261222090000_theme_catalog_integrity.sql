
alter table private.theme_assets drop constraint if exists theme_asset_path_scoped;
alter table private.theme_assets
    add constraint theme_asset_path_scoped
    check (starts_with(storage_path, 'themes/' || theme_id || '/'));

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
    if not starts_with(p_storage_path, 'themes/' || p_theme_id || '/')
       or p_asset_role not in ('thumbnail','logo','home_background','screen_background','icon','decoration','font')
       or p_content_type not in ('image/jpeg','image/png','image/webp','image/avif','font/woff2')
       or p_byte_size not between 1 and 15728640 then
        raise exception 'invalid_theme_asset';
    end if;
    if not exists(select 1 from private.theme_catalog where id=p_theme_id and lifecycle_status<>'deleting') then
        raise exception 'theme_not_found_or_deleting';
    end if;
    if not exists(select 1 from storage.objects where bucket_id='theme-assets' and name=p_storage_path) then
        raise exception 'theme_asset_object_not_found';
    end if;
    insert into private.theme_assets(theme_id,asset_role,storage_path,content_type,byte_size,width,height,created_by)
    values(p_theme_id,p_asset_role,p_storage_path,p_content_type,p_byte_size,p_width,p_height,auth.uid())
    on conflict(storage_path) do update set
        asset_role=excluded.asset_role,content_type=excluded.content_type,
        byte_size=excluded.byte_size,width=excluded.width,height=excluded.height
    returning id into v_id;
    update private.theme_catalog set version=version+1,updated_at=now(),updated_by=auth.uid()
    where id=p_theme_id;
    insert into private.admin_audit_logs(actor_id,action,details)
    values(auth.uid(),'theme_asset_uploaded',jsonb_build_object('theme_id',p_theme_id,'asset_role',p_asset_role,'storage_path',p_storage_path,'byte_size',p_byte_size));
    return v_id;
end;
$$;

create or replace function private.admin_list_themes()
returns jsonb language plpgsql stable security definer set search_path=''
as $$
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    return coalesce((
        select jsonb_agg(jsonb_build_object(
            'id',t.id,'display_name',t.display_name,'description',t.description,
            'design_tokens',t.design_tokens,'lifecycle_status',t.lifecycle_status,
            'is_builtin',t.is_builtin,'is_fallback',t.is_fallback,'version',t.version,
            'is_active',t.id=private.get_world_theme(),
            'asset_count',(select count(*) from private.theme_assets a where a.theme_id=t.id),
            'assets',(select coalesce(jsonb_agg(jsonb_build_object(
                'id',latest.id,'role',latest.asset_role,'path',latest.storage_path,'content_type',latest.content_type,
                'byte_size',latest.byte_size,'width',latest.width,'height',latest.height
            ) order by latest.asset_role),'[]'::jsonb)
                from (
                    select distinct on (a.asset_role) a.id,a.asset_role,a.storage_path,a.content_type,a.byte_size,a.width,a.height
                    from private.theme_assets a
                    where a.theme_id=t.id
                    order by a.asset_role,a.created_at desc,a.id desc
                ) latest)
        ) order by t.is_fallback desc,t.created_at,t.id)
        from private.theme_catalog t
    ),'[]'::jsonb);
end;
$$;

create or replace function private.admin_finalize_theme_delete(p_theme_id text)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    if not exists(select 1 from private.theme_catalog where id=p_theme_id and lifecycle_status='deleting') then
        raise exception 'theme_not_marked_for_deletion';
    end if;
    if exists(
        select 1 from storage.objects
        where bucket_id='theme-assets' and starts_with(name, 'themes/' || p_theme_id || '/')
    ) then raise exception 'theme_storage_cleanup_incomplete'; end if;
    delete from private.theme_catalog where id=p_theme_id and lifecycle_status='deleting' and is_fallback=false;
    if not found then raise exception 'theme_delete_failed'; end if;
    insert into private.admin_audit_logs(actor_id,action,details)
    values(auth.uid(),'theme_deleted',jsonb_build_object('theme_id',p_theme_id));
    return true;
end;
$$;
