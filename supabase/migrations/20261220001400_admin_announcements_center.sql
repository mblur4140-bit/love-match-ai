create table if not exists public.announcements (
 id uuid primary key default gen_random_uuid(),
 title text not null check (char_length(title) between 2 and 100),
 body text not null check (char_length(body) between 1 and 5000),
 category text not null default 'notice' check (category in ('notice','update','event','maintenance')),
 is_published boolean not null default false,
 is_pinned boolean not null default false,
 published_at timestamptz,
 created_by uuid not null references auth.users(id),
 created_at timestamptz not null default now(),
 updated_at timestamptz not null default now()
);
create index if not exists announcements_published_idx on public.announcements(is_published, is_pinned desc, published_at desc);
alter table public.announcements enable row level security;
revoke all on public.announcements from anon, authenticated;
create or replace function private.admin_list_announcements()
returns jsonb language plpgsql security definer set search_path='' as $$
declare v_role text;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 return coalesce((select jsonb_agg(to_jsonb(a) order by a.is_pinned desc, coalesce(a.published_at,a.created_at) desc)
 from (select id,title,body,category,is_published,is_pinned,published_at,created_at,updated_at from public.announcements order by created_at desc limit 200) a),'[]'::jsonb);
end; $$;
create or replace function private.admin_save_announcement(p_id uuid,p_title text,p_body text,p_category text,p_publish boolean,p_pin boolean)
returns uuid language plpgsql security definer set search_path='' as $$
declare v_role text; v_id uuid;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 if length(trim(coalesce(p_title,''))) not between 2 and 100 then raise exception 'invalid_announcement_title'; end if;
 if length(trim(coalesce(p_body,''))) not between 1 and 5000 then raise exception 'invalid_announcement_body'; end if;
 if p_category not in ('notice','update','event','maintenance') then raise exception 'invalid_announcement_category'; end if;
 if p_id is null then
  insert into public.announcements(title,body,category,is_published,is_pinned,published_at,created_by)
  values(trim(p_title),trim(p_body),p_category,coalesce(p_publish,false),coalesce(p_pin,false),case when coalesce(p_publish,false) then now() else null end,auth.uid()) returning id into v_id;
 else
  update public.announcements set title=trim(p_title),body=trim(p_body),category=p_category,is_published=coalesce(p_publish,false),is_pinned=coalesce(p_pin,false),published_at=case when coalesce(p_publish,false) then coalesce(published_at,now()) else null end,updated_at=now()
  where id=p_id returning id into v_id;
  if v_id is null then raise exception 'announcement_not_found'; end if;
 end if;
 insert into private.admin_audit_logs(actor_id,action,details) values(auth.uid(),case when p_id is null then 'announcement_created' else 'announcement_updated' end,jsonb_build_object('announcement_id',v_id,'published',coalesce(p_publish,false),'pinned',coalesce(p_pin,false)));
 return v_id;
end; $$;
create or replace function private.admin_delete_announcement(p_id uuid)
returns boolean language plpgsql security definer set search_path='' as $$
declare v_role text; v_count integer;
begin
 v_role:=private.require_admin(array['super_admin','operations_admin']);
 delete from public.announcements where id=p_id;
 get diagnostics v_count=row_count;
 if v_count=1 then insert into private.admin_audit_logs(actor_id,action,details) values(auth.uid(),'announcement_deleted',jsonb_build_object('announcement_id',p_id)); end if;
 return v_count=1;
end; $$;
create or replace function private.list_published_announcements()
returns jsonb language sql stable security definer set search_path='' as $$
 select coalesce(jsonb_agg(to_jsonb(a) order by a.is_pinned desc,a.published_at desc),'[]'::jsonb)
 from (select id,title,body,category,is_pinned,published_at from public.announcements where is_published=true order by is_pinned desc,published_at desc limit 100) a
$$;
revoke all on function private.admin_list_announcements() from public,anon;
revoke all on function private.admin_save_announcement(uuid,text,text,text,boolean,boolean) from public,anon;
revoke all on function private.admin_delete_announcement(uuid) from public,anon;
revoke all on function private.list_published_announcements() from public,anon;
grant execute on function private.admin_list_announcements() to authenticated;
grant execute on function private.admin_save_announcement(uuid,text,text,text,boolean,boolean) to authenticated;
grant execute on function private.admin_delete_announcement(uuid) to authenticated;
grant execute on function private.list_published_announcements() to authenticated;
create or replace function public.admin_list_announcements() returns jsonb language sql security definer set search_path='' as $$ select private.admin_list_announcements() $$;
create or replace function public.admin_save_announcement(p_id uuid,p_title text,p_body text,p_category text,p_publish boolean,p_pin boolean) returns uuid language sql security definer set search_path='' as $$ select private.admin_save_announcement(p_id,p_title,p_body,p_category,p_publish,p_pin) $$;
create or replace function public.admin_delete_announcement(p_id uuid) returns boolean language sql security definer set search_path='' as $$ select private.admin_delete_announcement(p_id) $$;
create or replace function public.list_published_announcements() returns jsonb language sql stable security definer set search_path='' as $$ select private.list_published_announcements() $$;
revoke all on function public.admin_list_announcements() from public,anon;
revoke all on function public.admin_save_announcement(uuid,text,text,text,boolean,boolean) from public,anon;
revoke all on function public.admin_delete_announcement(uuid) from public,anon;
revoke all on function public.list_published_announcements() from public,anon;
grant execute on function public.admin_list_announcements() to authenticated;
grant execute on function public.admin_save_announcement(uuid,text,text,text,boolean,boolean) to authenticated;
grant execute on function public.admin_delete_announcement(uuid) to authenticated;
grant execute on function public.list_published_announcements() to authenticated;
