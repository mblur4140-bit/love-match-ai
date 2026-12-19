create or replace function private.admin_adjust_points(p_user_id uuid,p_delta integer,p_reason text,p_key text)
returns integer language plpgsql security definer set search_path=''
as $$
declare v_role text; v_balance integer; v_inserted integer;
begin
 v_role := private.require_admin(array['super_admin','operations_admin']);
 if p_user_id is null or p_delta=0 or abs(p_delta)>100000 or length(trim(coalesce(p_reason,'')))<3 or length(coalesce(p_key,''))<12 then
  raise exception 'invalid_point_adjustment';
 end if;
 insert into public.point_wallets(user_id,balance) values(p_user_id,0) on conflict(user_id) do nothing;
 select balance into v_balance from public.point_wallets where user_id=p_user_id for update;
 if v_balance+p_delta<0 then raise exception 'insufficient_points_for_deduction'; end if;
 insert into public.point_transactions(user_id,delta,reason,idempotency_key,metadata)
 values(p_user_id,p_delta,'admin_adjustment',p_key,jsonb_build_object('note',left(p_reason,300),'admin_id',auth.uid()))
 on conflict(user_id,idempotency_key) do nothing;
 get diagnostics v_inserted=row_count;
 if v_inserted=0 then return v_balance; end if;
 update public.point_wallets set balance=balance+p_delta,updated_at=now()
 where user_id=p_user_id returning balance into v_balance;
 insert into private.admin_audit_logs(actor_id,action,target_user_id,details)
 values(auth.uid(),'point_adjustment',p_user_id,jsonb_build_object('delta',p_delta,'reason',left(p_reason,300),'balance',v_balance,'key',p_key));
 return v_balance;
end;
$$;
revoke all on function private.admin_adjust_points(uuid,integer,text,text) from public,anon;
grant execute on function private.admin_adjust_points(uuid,integer,text,text) to authenticated;