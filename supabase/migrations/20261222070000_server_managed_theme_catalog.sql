
create table if not exists private.theme_catalog (
    id text primary key check (id ~ '^[a-z0-9][a-z0-9_-]{1,63}$'),
    display_name text not null check (char_length(display_name) between 1 and 60),
    description text not null default '' check (char_length(description) <= 500),
    design_tokens jsonb not null default '{}'::jsonb
        check (jsonb_typeof(design_tokens) = 'object' and octet_length(design_tokens::text) <= 32768),
    lifecycle_status text not null default 'published'
        check (lifecycle_status in ('draft','published','deleting')),
    is_builtin boolean not null default false,
    is_fallback boolean not null default false,
    version integer not null default 1 check (version > 0),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    created_by uuid references auth.users(id),
    updated_by uuid references auth.users(id)
);
alter table private.theme_catalog enable row level security;
revoke all on private.theme_catalog from public, anon, authenticated;

create table if not exists private.theme_assets (
    id uuid primary key default gen_random_uuid(),
    theme_id text not null references private.theme_catalog(id) on delete cascade,
    asset_role text not null check (asset_role in ('thumbnail','logo','home_background','screen_background','icon','decoration','font')),
    storage_path text not null unique,
    content_type text not null check (content_type in ('image/jpeg','image/png','image/webp','image/avif','font/woff2')),
    byte_size bigint not null default 0 check (byte_size between 0 and 15728640),
    width integer check (width is null or width between 1 and 12000),
    height integer check (height is null or height between 1 and 12000),
    checksum_sha256 text check (checksum_sha256 is null or checksum_sha256 ~ '^[a-f0-9]{64}$'),
    created_at timestamptz not null default now(),
    created_by uuid references auth.users(id),
    constraint theme_asset_path_scoped check (storage_path like ('themes/' || theme_id || '/%'))
);
create index if not exists theme_assets_theme_id_idx on private.theme_assets(theme_id);
alter table private.theme_assets enable row level security;
revoke all on private.theme_assets from public, anon, authenticated;

insert into private.theme_catalog(id, display_name, description, design_tokens, lifecycle_status, is_builtin, is_fallback)
values
('forest','별빛 인연의 숲','노을이 스며든 숲길과 반딧불, 은은한 별빛', '{"palette":{"primary":"#8A766B","primaryDark":"#5C5149","primarySoft":"#ECEDE4","secondary":"#718779","secondaryInk":"#40574B","background":"#F7F5EE","surface":"#FFFEF9","surfaceSoft":"#F0F0E7","ink":"#343A34","muted":"#6C746B","outline":"#E0E1D6"},"presentation":{"style":"storybook","shape":"rounded","motion":"soft","navigation":"classic"}}'::jsonb,'published',true,true),
('garden','꽃잎의 인연 정원','바람에 흔들리는 들꽃과 햇살 가득한 정원', '{"palette":{"primary":"#9B6C65","primaryDark":"#704943","primarySoft":"#F7E9DF","secondary":"#9B8769","secondaryInk":"#574A3B","background":"#FFF8F0","surface":"#FFFCF8","surfaceSoft":"#F8EEE5","ink":"#392F2A","muted":"#786B62","outline":"#E9D9CC"},"presentation":{"style":"garden","shape":"soft","motion":"gentle","navigation":"classic"}}'::jsonb,'published',true,false),
('moon','달빛 별자리 왕국','푸른 밤하늘과 고요한 호수, 멀리 빛나는 별자리', '{"palette":{"primary":"#637A9D","primaryDark":"#3C5276","primarySoft":"#E8EDF5","secondary":"#9185A8","secondaryInk":"#514965","background":"#F5F6FA","surface":"#FCFCFF","surfaceSoft":"#EEF0F7","ink":"#2D3443","muted":"#697184","outline":"#DCE1EB"},"presentation":{"style":"night","shape":"rounded","motion":"slow","navigation":"classic"}}'::jsonb,'published',true,false),
('atelier','모노크롬 아틀리에','절제된 건축적 레이아웃과 따뜻한 금속 포인트', '{"palette":{"primary":"#3F5965","primaryDark":"#243B46","primarySoft":"#E2EAEC","secondary":"#B28C64","secondaryInk":"#5B4634","background":"#F1F3F2","surface":"#FFFFFF","surfaceSoft":"#E8ECEB","ink":"#273238","muted":"#69777B","outline":"#D3DCDD"},"presentation":{"style":"editorial","shape":"square","motion":"minimal","navigation":"classic"}}'::jsonb,'published',true,false),
('afterglow','애프터글로우','와인빛과 크림색, 고급스러운 편집 디자인', '{"palette":{"primary":"#874A59","primaryDark":"#592D3B","primarySoft":"#F1E1E5","secondary":"#B18A68","secondaryInk":"#5C4738","background":"#FAF4F1","surface":"#FFFCFA","surfaceSoft":"#F2E8E3","ink":"#3D2B31","muted":"#806D70","outline":"#E8D9D7"},"presentation":{"style":"editorial","shape":"soft","motion":"gentle","navigation":"classic"}}'::jsonb,'published',true,false),
('pixel','픽셀 어드벤처','픽셀 그래픽 기반의 게임형 세계관', '{"palette":{"primary":"#FFB84D","primaryDark":"#B96C2B","primarySoft":"#493A5A","secondary":"#62D8D0","secondaryInk":"#173F50","background":"#11182F","surface":"#202A49","surfaceSoft":"#2B3658","ink":"#F5F2E9","muted":"#B9C7DE","outline":"#56658A"},"presentation":{"style":"pixel","shape":"pixel","motion":"playful","navigation":"game"}}'::jsonb,'published',true,false),
('theme1','LOVE MATCH · 시그니처','사진 중심 편집 디자인과 기능별 독립 화면', '{"palette":{"primary":"#31594A","primaryDark":"#203F35","primarySoft":"#E6EEE8","secondary":"#B58A58","secondaryInk":"#5C4630","background":"#F5F3EE","surface":"#FFFEFC","surfaceSoft":"#ECEAE3","ink":"#202A26","muted":"#68716B","outline":"#E2E0D8"},"presentation":{"style":"editorial","shape":"soft","motion":"minimal","navigation":"focused"}}'::jsonb,'published',true,false),
('starlight','별빛 로맨스 왕국','푸른 별빛 하늘과 동화풍 성, 정원', '{"palette":{"primary":"#315FD4","primaryDark":"#183B9A","primarySoft":"#E8EEFF","secondary":"#B66BEA","secondaryInk":"#603B8A","background":"#F3F5FF","surface":"#FFFCFF","surfaceSoft":"#F0E9FF","ink":"#29264A","muted":"#716B91","outline":"#DAD6F0"},"presentation":{"style":"fantasy","shape":"rounded","motion":"sparkle","navigation":"classic"}}'::jsonb,'published',true,false),
('celestial','러브 매치 별빛 왕국','달빛과 핑크 하트, 보라빛 왕국', '{"palette":{"primary":"#FFD66E","primaryDark":"#273FC1","primarySoft":"#FFF4FF","secondary":"#FF6DB7","secondaryInk":"#8D35C5","background":"#F9F5FF","surface":"#FFFCFF","surfaceSoft":"#F0E9FF","ink":"#22285D","muted":"#686D9E","outline":"#D5D8FF"},"presentation":{"style":"royal","shape":"rounded","motion":"sparkle","navigation":"focused"}}'::jsonb,'published',true,false)
on conflict (id) do nothing;

insert into storage.buckets(id,name,public,file_size_limit,allowed_mime_types)
values ('theme-assets','theme-assets',true,15728640,
        array['image/jpeg','image/png','image/webp','image/avif','font/woff2'])
on conflict (id) do update set
    public=excluded.public,
    file_size_limit=excluded.file_size_limit,
    allowed_mime_types=excluded.allowed_mime_types;

alter table private.app_runtime_settings
    drop constraint if exists app_runtime_settings_world_theme_id_check;
alter table private.app_runtime_settings
    add constraint app_runtime_settings_world_theme_id_fkey
    foreign key (world_theme_id) references private.theme_catalog(id) on delete restrict;

create or replace function private.get_world_theme()
returns text language sql stable security definer set search_path=''
as $$
    select coalesce(
        (select s.world_theme_id
         from private.app_runtime_settings s
         join private.theme_catalog t on t.id=s.world_theme_id
         where s.singleton=true and t.lifecycle_status='published'),
        (select id from private.theme_catalog where is_fallback=true and lifecycle_status='published' limit 1),
        'forest'
    );
$$;
revoke all on function private.get_world_theme() from public;
grant execute on function private.get_world_theme() to anon, authenticated;

create or replace function private.admin_update_world_theme(p_theme_id text)
returns text language plpgsql security definer set search_path=''
as $$
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    if not exists (
        select 1 from private.theme_catalog
        where id=p_theme_id and lifecycle_status='published'
    ) then raise exception 'invalid_or_unpublished_world_theme'; end if;
    insert into private.app_runtime_settings(singleton, world_theme_id, updated_at, updated_by)
    values (true,p_theme_id,now(),auth.uid())
    on conflict (singleton) do update
      set world_theme_id=excluded.world_theme_id, updated_at=now(), updated_by=auth.uid();
    insert into private.admin_audit_logs(actor_id,action,details)
    values (auth.uid(),'world_theme_updated',jsonb_build_object('theme_id',p_theme_id));
    return p_theme_id;
end;
$$;
revoke all on function private.admin_update_world_theme(text) from public, anon;
grant execute on function private.admin_update_world_theme(text) to authenticated;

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
            'is_active',t.id=(select world_theme_id from private.app_runtime_settings where singleton=true),
            'asset_count',(select count(*) from private.theme_assets a where a.theme_id=t.id),
            'assets',(select coalesce(jsonb_agg(jsonb_build_object(
                'id',a.id,'role',a.asset_role,'path',a.storage_path,'content_type',a.content_type,
                'byte_size',a.byte_size,'width',a.width,'height',a.height
            ) order by a.asset_role),'[]'::jsonb) from private.theme_assets a where a.theme_id=t.id)
        ) order by t.is_fallback desc,t.created_at,t.id)
        from private.theme_catalog t
    ),'[]'::jsonb);
end;
$$;

create or replace function private.admin_save_theme(
    p_theme_id text, p_display_name text, p_description text, p_design_tokens jsonb, p_publish boolean
)
returns text language plpgsql security definer set search_path=''
as $$
declare v_id text; v_status text;
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    if p_display_name is null or char_length(btrim(p_display_name)) not between 1 and 60
       or p_description is null or char_length(p_description)>500
       or p_design_tokens is null or jsonb_typeof(p_design_tokens)<>'object'
       or octet_length(p_design_tokens::text)>32768 then
        raise exception 'invalid_theme_payload';
    end if;
    v_id := coalesce(nullif(p_theme_id,''),'theme_'||replace(gen_random_uuid()::text,'-',''));
    v_status := case when p_publish then 'published' else 'draft' end;
    insert into private.theme_catalog(id,display_name,description,design_tokens,lifecycle_status,created_by,updated_by)
    values(v_id,btrim(p_display_name),p_description,p_design_tokens,v_status,auth.uid(),auth.uid())
    on conflict(id) do update set
        display_name=excluded.display_name,description=excluded.description,
        design_tokens=excluded.design_tokens,lifecycle_status=excluded.lifecycle_status,
        version=private.theme_catalog.version+1,updated_at=now(),updated_by=auth.uid()
    where private.theme_catalog.lifecycle_status<>'deleting';
    if not found then raise exception 'theme_is_deleting_or_missing'; end if;
    insert into private.admin_audit_logs(actor_id,action,details)
    values(auth.uid(),'theme_saved',jsonb_build_object('theme_id',v_id,'status',v_status));
    return v_id;
end;
$$;

create or replace function private.admin_begin_theme_delete(p_theme_id text)
returns jsonb language plpgsql security definer set search_path=''
as $$
declare v_paths jsonb;
begin
    perform private.require_admin(array['super_admin','operations_admin']);
    if exists(select 1 from private.app_runtime_settings where singleton=true and world_theme_id=p_theme_id) then
        raise exception 'cannot_delete_active_theme';
    end if;
    if exists(select 1 from private.theme_catalog where id=p_theme_id and is_fallback=true) then
        raise exception 'cannot_delete_fallback_theme';
    end if;
    update private.theme_catalog set lifecycle_status='deleting',updated_at=now(),updated_by=auth.uid()
    where id=p_theme_id and lifecycle_status in ('draft','published');
    if not found and not exists(select 1 from private.theme_catalog where id=p_theme_id and lifecycle_status='deleting') then
        raise exception 'theme_not_found';
    end if;
    select coalesce(jsonb_agg(storage_path),'[]'::jsonb) into v_paths
    from private.theme_assets where theme_id=p_theme_id;
    return jsonb_build_object('theme_id',p_theme_id,'asset_paths',v_paths);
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
        where bucket_id='theme-assets' and name like ('themes/'||p_theme_id||'/%')
    ) then raise exception 'theme_storage_cleanup_incomplete'; end if;
    delete from private.theme_catalog where id=p_theme_id and lifecycle_status='deleting' and is_fallback=false;
    if not found then raise exception 'theme_delete_failed'; end if;
    insert into private.admin_audit_logs(actor_id,action,details)
    values(auth.uid(),'theme_deleted',jsonb_build_object('theme_id',p_theme_id));
    return true;
end;
$$;

create or replace function public.get_world_theme()
returns text language sql stable security invoker set search_path=''
as $$ select private.get_world_theme(); $$;
create or replace function public.admin_update_world_theme(p_theme_id text)
returns text language sql security invoker set search_path=''
as $$ select private.admin_update_world_theme(p_theme_id); $$;
create or replace function public.admin_list_themes()
returns jsonb language sql stable security invoker set search_path=''
as $$ select private.admin_list_themes(); $$;
create or replace function public.admin_save_theme(p_theme_id text,p_display_name text,p_description text,p_design_tokens jsonb,p_publish boolean)
returns text language sql security invoker set search_path=''
as $$ select private.admin_save_theme(p_theme_id,p_display_name,p_description,p_design_tokens,p_publish); $$;
create or replace function public.admin_begin_theme_delete(p_theme_id text)
returns jsonb language sql security invoker set search_path=''
as $$ select private.admin_begin_theme_delete(p_theme_id); $$;
create or replace function public.admin_finalize_theme_delete(p_theme_id text)
returns boolean language sql security invoker set search_path=''
as $$ select private.admin_finalize_theme_delete(p_theme_id); $$;

revoke all on function private.admin_list_themes() from public,anon;
revoke all on function private.admin_save_theme(text,text,text,jsonb,boolean) from public,anon;
revoke all on function private.admin_begin_theme_delete(text) from public,anon;
revoke all on function private.admin_finalize_theme_delete(text) from public,anon;
grant execute on function private.admin_list_themes() to authenticated;
grant execute on function private.admin_save_theme(text,text,text,jsonb,boolean) to authenticated;
grant execute on function private.admin_begin_theme_delete(text) to authenticated;
grant execute on function private.admin_finalize_theme_delete(text) to authenticated;

revoke all on function public.admin_list_themes() from public,anon;
revoke all on function public.admin_save_theme(text,text,text,jsonb,boolean) from public,anon;
revoke all on function public.admin_begin_theme_delete(text) from public,anon;
revoke all on function public.admin_finalize_theme_delete(text) from public,anon;
grant execute on function public.admin_list_themes() to authenticated;
grant execute on function public.admin_save_theme(text,text,text,jsonb,boolean) to authenticated;
grant execute on function public.admin_begin_theme_delete(text) to authenticated;
grant execute on function public.admin_finalize_theme_delete(text) to authenticated;
