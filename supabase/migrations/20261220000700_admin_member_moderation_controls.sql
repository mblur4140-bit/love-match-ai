-- Member moderation controls for the LOVE MATCH AI admin center.
-- A suspension hides the member profile and disables incoming/outgoing messaging.
-- It does not revoke the member's ability to sign in.

create table if not exists private.member_moderation (
  user_id uuid primary key references auth.users(id) on delete cascade,
  status text not null check (status in ('active','warned','suspended')),
  reason text not null,
  updated_by uuid not null references auth.users(id),
  updated_at timestamptz not null default now(),
  previous_visibility text,
  previous_allow_messages boolean
);
alter table private.member_moderation enable row level security;
revoke all on private.member_moderation from public, anon, authenticated;

create or replace function private.admin_set_member_status(
  p_user_id uuid, p_status text, p_reason text
) returns boolean
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_role text;
  v_old_status text;
  v_previous_visibility text;
  v_previous_allow_messages boolean;
begin
  v_role := private.require_admin(array['super_admin','operations_admin']);
  if p_user_id is null or p_user_id = auth.uid() then raise exception 'invalid_target_member'; end if;
  if p_status not in ('active','warned','suspended') then raise exception 'invalid_member_status'; end if;
  if length(trim(coalesce(p_reason,''))) < 3 or length(p_reason) > 500 then raise exception 'moderation_reason_required'; end if;

  select status, previous_visibility, previous_allow_messages
    into v_old_status, v_previous_visibility, v_previous_allow_messages
  from private.member_moderation where user_id=p_user_id for update;

  if p_status='suspended' and coalesce(v_old_status,'') <> 'suspended' then
    select visibility, allow_messages into v_previous_visibility, v_previous_allow_messages
    from public.profiles where id=p_user_id for update;
  elsif p_status <> 'suspended' and v_old_status='suspended' then
    update public.profiles
       set visibility=coalesce(v_previous_visibility,visibility),
           allow_messages=coalesce(v_previous_allow_messages,allow_messages),
           updated_at=now()
     where id=p_user_id;
    v_previous_visibility := null;
    v_previous_allow_messages := null;
  end if;

  insert into private.member_moderation(user_id,status,reason,updated_by,updated_at,previous_visibility,previous_allow_messages)
  values(p_user_id,p_status,left(trim(p_reason),500),auth.uid(),now(),
         case when p_status='suspended' then v_previous_visibility else null end,
         case when p_status='suspended' then v_previous_allow_messages else null end)
  on conflict(user_id) do update
    set status=excluded.status, reason=excluded.reason, updated_by=excluded.updated_by,
        updated_at=excluded.updated_at, previous_visibility=excluded.previous_visibility,
        previous_allow_messages=excluded.previous_allow_messages;

  if p_status='suspended' then
    update public.profiles set visibility='private', allow_messages=false, updated_at=now()
    where id=p_user_id;
  end if;

  insert into private.admin_audit_logs(actor_id,action,target_user_id,details)
  values(auth.uid(),'member_status_changed',p_user_id,
    jsonb_build_object('old_status',coalesce(v_old_status,'active'),
                       'new_status',p_status,'reason',left(trim(p_reason),500)));
  return true;
end;
$$;
revoke all on function private.admin_set_member_status(uuid,text,text) from public,anon,authenticated;
grant execute on function private.admin_set_member_status(uuid,text,text) to authenticated;

create or replace function public.admin_set_member_status(
  p_user_id uuid, p_status text, p_reason text
) returns boolean
language sql
security definer
set search_path = ''
as $$
  select private.admin_set_member_status(p_user_id,p_status,p_reason);
$$;
revoke all on function public.admin_set_member_status(uuid,text,text) from public,anon;
grant execute on function public.admin_set_member_status(uuid,text,text) to authenticated;

create or replace function private.admin_search_members(p_query text default '', p_limit integer default 50)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $$
declare v_role text;
begin
  v_role := private.require_admin(array['super_admin','operations_admin']);
  return coalesce((
    select jsonb_agg(to_jsonb(x) order by x.created_at desc) from (
      select u.id, u.email, u.created_at, u.last_sign_in_at,
             coalesce(p.nickname,'') as nickname,
             coalesce(w.balance,0) as point_balance,
             u.email_confirmed_at is not null as email_verified,
             coalesce(m.status,'active') as moderation_status,
             coalesce(m.reason,'') as moderation_reason,
             m.updated_at as moderation_updated_at
      from auth.users u
      left join public.profiles p on p.id=u.id
      left join public.point_wallets w on w.user_id=u.id
      left join private.member_moderation m on m.user_id=u.id
      where coalesce(p.nickname,'') ilike '%'||left(coalesce(p_query,''),80)||'%'
         or coalesce(u.email,'') ilike '%'||left(coalesce(p_query,''),80)||'%'
         or u.id::text = p_query
      order by u.created_at desc
      limit greatest(1,least(coalesce(p_limit,50),100))
    ) x
  ),'[]'::jsonb);
end;
$$;

create or replace function public.admin_search_members(p_query text default '', p_limit integer default 50)
returns jsonb
language sql
security definer
set search_path = ''
as $$
  select private.admin_search_members(p_query,p_limit);
$$;
revoke all on function public.admin_search_members(text,integer) from public,anon;
grant execute on function public.admin_search_members(text,integer) to authenticated;
