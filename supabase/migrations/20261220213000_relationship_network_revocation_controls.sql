create or replace function public.revoke_my_relationship_connection(p_connection_id uuid)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 update public.relationship_connections set status='revoked',updated_at=now()
 where id=p_connection_id and auth.uid() in (requester_id,recipient_id) and status in ('pending','accepted');
 if not found then raise exception 'relationship_connection_not_found'; end if;
 update public.relationship_result_shares set status='revoked',responded_at=now()
 where connection_id=p_connection_id and status in ('pending','accepted');
 update public.relationship_growth_entries set share_status='revoked',updated_at=now()
 where connection_id=p_connection_id and share_status in ('pending','accepted');
 return true;
end $$;

create or replace function public.revoke_my_relationship_result_share(p_share_id uuid)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 update public.relationship_result_shares set status='revoked',responded_at=now()
 where id=p_share_id and owner_id=auth.uid() and status in ('pending','accepted');
 if not found then raise exception 'relationship_share_not_found'; end if;
 return true;
end $$;

create or replace function public.revoke_my_relationship_growth_share(p_entry_id uuid)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 update public.relationship_growth_entries set share_status='revoked',updated_at=now()
 where id=p_entry_id and owner_id=auth.uid() and share_status in ('pending','accepted');
 if not found then raise exception 'relationship_growth_share_not_found'; end if;
 return true;
end $$;

revoke all on function public.revoke_my_relationship_connection(uuid) from public,anon;
revoke all on function public.revoke_my_relationship_result_share(uuid) from public,anon;
revoke all on function public.revoke_my_relationship_growth_share(uuid) from public,anon;
grant execute on function public.revoke_my_relationship_connection(uuid) to authenticated;
grant execute on function public.revoke_my_relationship_result_share(uuid) to authenticated;
grant execute on function public.revoke_my_relationship_growth_share(uuid) to authenticated;

create or replace function public.respond_relationship_result_share(p_share_id uuid,p_accept boolean)
returns boolean language plpgsql security definer set search_path=''
as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 update public.relationship_result_shares s
 set status=case when p_accept then 'accepted' else 'declined' end,responded_at=now()
 from public.relationship_connections c
 where s.id=p_share_id and s.connection_id=c.id and c.status='accepted'
   and s.recipient_id=auth.uid() and s.status='pending';
 if not found then raise exception 'share_request_not_found'; end if;
 return true;
end $$;

revoke all on function public.respond_relationship_result_share(uuid,boolean) from public,anon;
grant execute on function public.respond_relationship_result_share(uuid,boolean) to authenticated;
