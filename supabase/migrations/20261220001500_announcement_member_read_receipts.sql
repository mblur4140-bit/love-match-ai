create table if not exists private.announcement_reads(
 announcement_id uuid not null references public.announcements(id) on delete cascade,
 user_id uuid not null references auth.users(id) on delete cascade,
 read_at timestamptz not null default now(),
 primary key(announcement_id,user_id)
);
alter table private.announcement_reads enable row level security;
revoke all on private.announcement_reads from public,anon,authenticated;
create or replace function private.list_published_announcements()
returns jsonb language plpgsql stable security definer set search_path='' as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 return coalesce((select jsonb_agg(jsonb_build_object('id',a.id,'title',a.title,'body',a.body,'category',a.category,'is_pinned',a.is_pinned,'published_at',a.published_at,'read_at',r.read_at) order by a.is_pinned desc,a.published_at desc)
 from public.announcements a left join private.announcement_reads r on r.announcement_id=a.id and r.user_id=auth.uid()
 where a.is_published=true),'[]'::jsonb);
end; $$;
create or replace function private.mark_announcement_read(p_announcement_id uuid)
returns boolean language plpgsql security definer set search_path='' as $$
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 if not exists(select 1 from public.announcements where id=p_announcement_id and is_published=true) then raise exception 'announcement_not_found'; end if;
 insert into private.announcement_reads(announcement_id,user_id) values(p_announcement_id,auth.uid()) on conflict(announcement_id,user_id) do nothing;
 return true;
end; $$;
revoke all on function private.list_published_announcements() from public,anon;
revoke all on function private.mark_announcement_read(uuid) from public,anon;
grant execute on function private.list_published_announcements() to authenticated;
grant execute on function private.mark_announcement_read(uuid) to authenticated;
create or replace function public.list_published_announcements() returns jsonb language sql stable security definer set search_path='' as $$ select private.list_published_announcements() $$;
create or replace function public.mark_announcement_read(p_announcement_id uuid) returns boolean language sql security definer set search_path='' as $$ select private.mark_announcement_read(p_announcement_id) $$;
revoke all on function public.list_published_announcements() from public,anon;
revoke all on function public.mark_announcement_read(uuid) from public,anon;
grant execute on function public.list_published_announcements() to authenticated;
grant execute on function public.mark_announcement_read(uuid) to authenticated;