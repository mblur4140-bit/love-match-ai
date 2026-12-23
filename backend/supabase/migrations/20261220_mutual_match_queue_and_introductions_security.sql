-- Keep exposed match RPCs as SECURITY INVOKER wrappers; implementations live in private.
create schema if not exists private;
revoke all on schema private from public, anon;
grant usage on schema private to authenticated, service_role;

alter function public.set_my_match_preferences(boolean,integer,integer,integer) set schema private;
alter function public.get_my_match_preferences() set schema private;
alter function public.get_my_match_queue() set schema private;
alter function public.get_my_match_introductions() set schema private;
alter function public.respond_to_match_introduction(uuid,boolean) set schema private;

alter function private.set_my_match_preferences(boolean,integer,integer,integer) set search_path = '';
alter function private.get_my_match_preferences() set search_path = '';
alter function private.get_my_match_queue() set search_path = '';
alter function private.get_my_match_introductions() set search_path = '';
alter function private.respond_to_match_introduction(uuid,boolean) set search_path = '';

revoke all on all functions in schema private from public,anon;
grant execute on function private.set_my_match_preferences(boolean,integer,integer,integer) to authenticated;
grant execute on function private.get_my_match_preferences() to authenticated;
grant execute on function private.get_my_match_queue() to authenticated;
grant execute on function private.get_my_match_introductions() to authenticated;
grant execute on function private.respond_to_match_introduction(uuid,boolean) to authenticated;

create or replace function public.set_my_match_preferences(
  p_enabled boolean, p_minimum_score integer default 80,
  p_minimum_core_level integer default 1, p_minimum_love_level integer default 1
)
returns void language sql security invoker set search_path = ''
as $$ select private.set_my_match_preferences(p_enabled,p_minimum_score,p_minimum_core_level,p_minimum_love_level); $$;

create or replace function public.get_my_match_preferences()
returns table(enabled boolean, minimum_score integer, minimum_core_level integer, minimum_love_level integer)
language sql stable security invoker set search_path = ''
as $$ select * from private.get_my_match_preferences(); $$;

create or replace function public.get_my_match_queue()
returns table(eligible_count bigint,candidate_id uuid,nickname text,avatar_gender text,avatar_style integer,
  compatibility_score integer,core_level integer,love_level integer)
language sql stable security invoker set search_path = ''
as $$ select * from private.get_my_match_queue(); $$;

create or replace function public.get_my_match_introductions()
returns table(introduction_id uuid,partner_id uuid,partner_nickname text,compatibility_score integer,
  status text,my_response boolean,other_response boolean,introduced_at timestamptz)
language sql stable security invoker set search_path = ''
as $$ select * from private.get_my_match_introductions(); $$;

create or replace function public.respond_to_match_introduction(p_introduction_id uuid,p_accept boolean)
returns table(result_status text,thread_id uuid)
language sql security invoker set search_path = ''
as $$ select * from private.respond_to_match_introduction(p_introduction_id,p_accept); $$;

revoke all on function public.set_my_match_preferences(boolean,integer,integer,integer) from public,anon;
revoke all on function public.get_my_match_preferences() from public,anon;
revoke all on function public.get_my_match_queue() from public,anon;
revoke all on function public.get_my_match_introductions() from public,anon;
revoke all on function public.respond_to_match_introduction(uuid,boolean) from public,anon;
grant execute on function public.set_my_match_preferences(boolean,integer,integer,integer) to authenticated;
grant execute on function public.get_my_match_preferences() to authenticated;
grant execute on function public.get_my_match_queue() to authenticated;
grant execute on function public.get_my_match_introductions() to authenticated;
grant execute on function public.respond_to_match_introduction(uuid,boolean) to authenticated;

revoke all on function public.generate_match_introductions() from public,anon,authenticated;
grant execute on function public.generate_match_introductions() to service_role;
