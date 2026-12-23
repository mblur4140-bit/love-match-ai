create or replace function public.list_my_relationship_result_shares()
returns table(share_id uuid,connection_id uuid,owner_id uuid,recipient_id uuid,peer_nickname text,
 assessment_context text,result_summary jsonb,status text,created_at timestamptz,i_am_owner boolean)
language sql stable security definer set search_path=''
as $$
 select s.id,s.connection_id,s.owner_id,s.recipient_id,
        p.nickname,s.assessment_context,
        case when s.owner_id=auth.uid() or s.status='accepted' then s.result_summary else '{}'::jsonb end,
        s.status,s.created_at,s.owner_id=auth.uid()
 from public.relationship_result_shares s
 join public.profiles p on p.id=case when s.owner_id=auth.uid() then s.recipient_id else s.owner_id end
 where auth.uid() in (s.owner_id,s.recipient_id)
   and (s.owner_id=auth.uid() or s.status in ('pending','accepted'))
 order by s.created_at desc limit 100
$$;

create or replace function public.list_my_relationship_growth_entries()
returns table(entry_id uuid,connection_id uuid,relationship_context text,title text,body text,share_status text,created_at timestamptz,owner_id uuid,i_am_owner boolean)
language sql stable security definer set search_path=''
as $$
 select e.id,e.connection_id,e.relationship_context,e.title,
        case when e.owner_id=auth.uid() or e.share_status='accepted' then e.body else '' end,
        e.share_status,e.created_at,e.owner_id,e.owner_id=auth.uid()
 from public.relationship_growth_entries e
 where e.owner_id=auth.uid()
    or (e.share_status in ('pending','accepted') and exists(
      select 1 from public.relationship_connections c where c.id=e.connection_id and c.status='accepted'
       and auth.uid() in (c.requester_id,c.recipient_id)))
 order by e.created_at desc limit 100
$$;
revoke all on function public.list_my_relationship_result_shares() from public,anon;
grant execute on function public.list_my_relationship_result_shares() to authenticated;
revoke all on function public.list_my_relationship_growth_entries() from public,anon;
grant execute on function public.list_my_relationship_growth_entries() to authenticated;
