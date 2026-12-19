create or replace function private.qualify_my_referral()
returns boolean
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := auth.uid();
    v_updated integer;
begin
    if v_user_id is null then
        raise exception 'Authentication required';
    end if;
    update private.referral_attributions
       set status = 'qualified',
           qualified_at = coalesce(qualified_at, now())
     where referred_user_id = v_user_id
       and status = 'pending';
    get diagnostics v_updated = row_count;
    return v_updated > 0;
end;
$$;

create or replace function public.qualify_my_referral()
returns boolean
language sql
security invoker
set search_path = ''
as $$
    select private.qualify_my_referral();
$$;

revoke all on function private.qualify_my_referral() from public, anon;
grant execute on function private.qualify_my_referral() to authenticated;
revoke all on function public.qualify_my_referral() from public, anon;
grant execute on function public.qualify_my_referral() to authenticated;
