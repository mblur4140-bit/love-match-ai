-- Extend the isolated theme asset catalog to support optional theme-owned audio.
alter table private.theme_assets
    drop constraint if exists theme_assets_asset_role_check;
alter table private.theme_assets
    add constraint theme_assets_asset_role_check
    check (asset_role in ('thumbnail','logo','home_background','screen_background','icon','decoration','font','audio'));

alter table private.theme_assets
    drop constraint if exists theme_assets_content_type_check;
alter table private.theme_assets
    add constraint theme_assets_content_type_check
    check (content_type in (
        'image/jpeg','image/png','image/webp','image/avif','font/woff2',
        'audio/mpeg','audio/ogg','audio/wav','audio/mp4','audio/aac'
    ));

update storage.buckets
set allowed_mime_types = array[
    'image/jpeg','image/png','image/webp','image/avif','font/woff2',
    'audio/mpeg','audio/ogg','audio/wav','audio/mp4','audio/aac'
]
where id = 'theme-assets';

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
       or p_asset_role not in ('thumbnail','logo','home_background','screen_background','icon','decoration','font','audio')
       or p_content_type not in (
           'image/jpeg','image/png','image/webp','image/avif','font/woff2',
           'audio/mpeg','audio/ogg','audio/wav','audio/mp4','audio/aac'
       )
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
