-- App page: 21개 검사 일반·전문 리포트 및 관리자 광고 설정
-- The public RPC must be callable by regular members even though its implementation
-- lives in the restricted private schema. Run the implementation as its owner.
create or replace function public.get_ad_runtime_config()
returns jsonb
language sql
security definer
set search_path = ''
as $$
    select private.get_ad_runtime_config();
$$;

revoke all on function public.get_ad_runtime_config() from public;
grant execute on function public.get_ad_runtime_config() to anon, authenticated;

do $$
declare
    v_security_definer boolean;
begin
    select p.prosecdef
      into v_security_definer
      from pg_proc p
      join pg_namespace n on n.oid = p.pronamespace
     where n.nspname = 'public'
       and p.proname = 'get_ad_runtime_config'
       and pg_get_function_identity_arguments(p.oid) = '';

    if coalesce(v_security_definer, false) is not true then
        raise exception 'public.get_ad_runtime_config must be SECURITY DEFINER';
    end if;

    if not has_function_privilege('anon', 'public.get_ad_runtime_config()', 'EXECUTE')
       or not has_function_privilege('authenticated', 'public.get_ad_runtime_config()', 'EXECUTE') then
        raise exception 'public.get_ad_runtime_config must be executable by anon and authenticated';
    end if;
end;
$$;
