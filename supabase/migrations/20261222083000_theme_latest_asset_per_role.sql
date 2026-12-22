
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
            select jsonb_object_agg(latest.asset_role,latest.storage_path)
            from (
                select distinct on (a.asset_role) a.asset_role,a.storage_path
                from private.theme_assets a
                where a.theme_id=t.id
                order by a.asset_role,a.created_at desc,a.id desc
            ) latest
        ),'{}'::jsonb)
    )
    from private.theme_catalog t
    where t.id=private.get_world_theme() and t.lifecycle_status='published'
    limit 1;
$$;
