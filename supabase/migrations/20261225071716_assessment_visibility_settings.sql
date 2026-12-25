-- App page: 관리자 검사 노출, 홈, 검사 허브 — 서버 설정
-- Dedicated singleton, no changes to questions, reports, or membership data.
create table private.assessment_visibility_settings (
    singleton boolean primary key default true check (singleton),
    visible integer[] not null,
    featured integer[] not null,
    updated_at timestamptz not null default now()
);
alter table private.assessment_visibility_settings enable row level security;
revoke all on table private.assessment_visibility_settings from public, anon, authenticated;
insert into private.assessment_visibility_settings(singleton,visible,featured)
values (true,array[114,115,116,118,119,120,121,122,123,124,125,126,127,128,129,130,131,132,133,134,135],
       array[114,115,118,132]);

create function private.get_assessment_visibility() returns jsonb
language sql stable security definer set search_path = ''
as $$
    select jsonb_build_object('visible',s.visible,'featured',s.featured)
    from private.assessment_visibility_settings s where singleton;
$$;
create function public.get_assessment_visibility() returns jsonb
language sql stable security invoker set search_path = ''
as $$ select private.get_assessment_visibility(); $$;

create function private.admin_set_assessment_visibility(p_visible integer[],p_featured integer[]) returns jsonb
language plpgsql security definer set search_path = ''
as $$
declare
    allowed constant integer[] := array[114,115,116,118,119,120,121,122,123,124,125,126,127,128,129,130,131,132,133,134,135];
    saved jsonb;
begin
    if auth.uid() is null then raise exception 'authentication_required'; end if;
    perform private.require_admin(array['super_admin','operations_admin']);
    if p_visible is null or p_featured is null
       or coalesce(array_ndims(p_visible),1) <> 1 or coalesce(array_ndims(p_featured),1) <> 1
       or array_position(p_visible,null) is not null or array_position(p_featured,null) is not null
       or not (p_visible <@ allowed)
       or not (p_featured <@ p_visible)
       or cardinality(p_visible) <> (select count(distinct v) from unnest(p_visible) v)
       or cardinality(p_featured) <> (select count(distinct v) from unnest(p_featured) v)
       or cardinality(p_featured) <> least(4,cardinality(p_visible))
    then raise exception 'invalid_assessment_visibility'; end if;
    update private.assessment_visibility_settings
       set visible=p_visible,featured=p_featured,updated_at=now()
       where singleton
       returning jsonb_build_object('visible',visible,'featured',featured) into saved;
    if saved is null then raise exception 'assessment_visibility_missing'; end if;
    insert into private.admin_audit_logs(actor_id,action,details)
       values(auth.uid(),'assessment_visibility_updated',saved);
    return saved;
end;
$$;
create function public.admin_set_assessment_visibility(p_visible integer[],p_featured integer[]) returns jsonb
language sql security invoker set search_path = ''
as $$ select private.admin_set_assessment_visibility(p_visible,p_featured); $$;

revoke all on function private.get_assessment_visibility() from public, anon, authenticated;
revoke all on function public.get_assessment_visibility() from public, anon, authenticated;
grant execute on function private.get_assessment_visibility() to anon, authenticated;
grant execute on function public.get_assessment_visibility() to anon, authenticated;
revoke all on function private.admin_set_assessment_visibility(integer[],integer[]) from public, anon, authenticated;
revoke all on function public.admin_set_assessment_visibility(integer[],integer[]) from public, anon, authenticated;
grant execute on function private.admin_set_assessment_visibility(integer[],integer[]) to authenticated;
grant execute on function public.admin_set_assessment_visibility(integer[],integer[]) to authenticated;
