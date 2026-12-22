do $$
begin
    if not exists (
        select 1
        from private.theme_catalog
        where id = 'theme1'
          and lifecycle_status = 'published'
    ) then
        raise exception 'theme1_default_requires_published_theme1';
    end if;
end;
$$;

-- Theme 1 is the sole product default and fallback theme.
update private.theme_catalog
set is_fallback = (id = 'theme1'),
    updated_at = now()
where is_fallback is distinct from (id = 'theme1');

-- Make the active runtime selection deterministic on existing and fresh installs.
update private.app_runtime_settings
set world_theme_id = 'theme1',
    updated_at = now(),
    updated_by = null
where singleton = true;

-- If the runtime row is ever absent, resolve to Theme 1 rather than a retired theme.
create or replace function private.get_world_theme()
returns text
language sql
stable
security definer
set search_path = ''
as $$
    select coalesce(
        (
            select s.world_theme_id
            from private.app_runtime_settings s
            join private.theme_catalog t on t.id = s.world_theme_id
            where s.singleton = true
              and t.lifecycle_status = 'published'
        ),
        (
            select id
            from private.theme_catalog
            where is_fallback = true
              and lifecycle_status = 'published'
            limit 1
        ),
        'theme1'
    );
$$;
