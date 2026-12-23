create table if not exists private.announcement_push_dispatches(
 announcement_id uuid primary key references public.announcements(id) on delete cascade,
 status text not null default 'sending' check(status in ('sending','sent','failed')),
 sent_count integer not null default 0,
 failed_count integer not null default 0,
 updated_at timestamptz not null default now()
);
alter table private.announcement_push_dispatches enable row level security;
revoke all on private.announcement_push_dispatches from public,anon,authenticated;
create or replace function private.prepare_announcement_push(p_announcement_id uuid,p_actor_id uuid)
returns jsonb language plpgsql security definer set search_path='' as $$
declare v_title text; v_body text; v_tokens jsonb; v_status text;
begin
 if not exists(select 1 from private.admin_roles where user_id=p_actor_id and role in ('super_admin','operations_admin')) then raise exception 'admin_required'; end if;
 select title,body into v_title,v_body from public.announcements where id=p_announcement_id and is_published=true;
 if v_title is null then raise exception 'published_announcement_not_found'; end if;
 insert into private.announcement_push_dispatches(announcement_id,status,updated_at) values(p_announcement_id,'sending',now())
 on conflict(announcement_id) do update set status='sending',updated_at=now()
 where private.announcement_push_dispatches.status='failed' or (private.announcement_push_dispatches.status='sending' and private.announcement_push_dispatches.updated_at < now()-interval '5 minutes');
 if not found then
  select status into v_status from private.announcement_push_dispatches where announcement_id=p_announcement_id;
  return jsonb_build_object('already_dispatched',true,'status',v_status);
 end if;
 select coalesce(jsonb_agg(distinct token),'[]'::jsonb) into v_tokens from private.push_device_tokens;
 return jsonb_build_object('already_dispatched',false,'title',v_title,'body',v_body,'tokens',v_tokens);
end; $$;
create or replace function private.finish_announcement_push(p_announcement_id uuid,p_sent integer,p_failed integer)
returns boolean language plpgsql security definer set search_path='' as $$
begin
 update private.announcement_push_dispatches set status=case when greatest(coalesce(p_sent,0),0)>0 then 'sent' else 'failed' end,
 sent_count=greatest(coalesce(p_sent,0),0),failed_count=greatest(coalesce(p_failed,0),0),updated_at=now()
 where announcement_id=p_announcement_id and status='sending';
 return found;
end; $$;
create or replace function public.prepare_announcement_push(p_announcement_id uuid,p_actor_id uuid) returns jsonb language sql security definer set search_path='' as $$ select private.prepare_announcement_push(p_announcement_id,p_actor_id) $$;
create or replace function public.finish_announcement_push(p_announcement_id uuid,p_sent integer,p_failed integer) returns boolean language sql security definer set search_path='' as $$ select private.finish_announcement_push(p_announcement_id,p_sent,p_failed) $$;
revoke all on function private.prepare_announcement_push(uuid,uuid) from public,anon,authenticated;
revoke all on function private.finish_announcement_push(uuid,integer,integer) from public,anon,authenticated;
revoke all on function public.prepare_announcement_push(uuid,uuid) from public,anon,authenticated;
revoke all on function public.finish_announcement_push(uuid,integer,integer) from public,anon,authenticated;
grant execute on function public.prepare_announcement_push(uuid,uuid) to service_role;
grant execute on function public.finish_announcement_push(uuid,integer,integer) to service_role;