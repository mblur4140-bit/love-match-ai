create or replace function private.admin_set_role(p_email text,p_role text,p_remove boolean default false)
returns boolean language plpgsql security definer set search_path=''
as $$
declare
 v_actor_role text;
 v_target uuid;
 v_super_count integer;
begin
 v_actor_role:=private.require_admin(array['super_admin']);
 if length(trim(coalesce(p_email,'')))<5 or length(p_email)>254 then raise exception 'invalid_admin_email'; end if;
 select id into v_target from auth.users where lower(email)=lower(trim(p_email)) limit 1;
 if v_target is null then raise exception 'account_not_found'; end if;
 if p_remove then
  if v_target=auth.uid() then raise exception 'cannot_remove_self'; end if;
  select count(*) into v_super_count from private.admin_roles where role='super_admin';
  if exists(select 1 from private.admin_roles where user_id=v_target and role='super_admin') and v_super_count<=1 then
   raise exception 'cannot_remove_last_super_admin';
  end if;
  delete from private.admin_roles where user_id=v_target;
  insert into private.admin_audit_logs(actor_id,action,target_user_id,details)
  values(auth.uid(),'admin_role_removed',v_target,jsonb_build_object('email',lower(trim(p_email))));
 else
  if p_role not in ('super_admin','operations_admin','moderator') then raise exception 'invalid_admin_role'; end if;
  insert into private.admin_roles(user_id,role,created_by) values(v_target,p_role,auth.uid())
  on conflict(user_id) do update set role=excluded.role,created_by=auth.uid(),created_at=now();
  insert into private.admin_audit_logs(actor_id,action,target_user_id,details)
  values(auth.uid(),'admin_role_assigned',v_target,jsonb_build_object('email',lower(trim(p_email)),'role',p_role));
 end if;
 return true;
end;
$$;
revoke all on function private.admin_set_role(text,text,boolean) from public,anon;
grant execute on function private.admin_set_role(text,text,boolean) to authenticated;
create or replace function public.admin_set_role(p_email text,p_role text,p_remove boolean default false)
returns boolean language sql security invoker set search_path='' as $$ select private.admin_set_role(p_email,p_role,p_remove); $$;
revoke all on function public.admin_set_role(text,text,boolean) from public,anon;
grant execute on function public.admin_set_role(text,text,boolean) to authenticated;