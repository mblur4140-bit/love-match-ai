create table if not exists public.relationship_assessment_snapshots (
 id uuid primary key default gen_random_uuid(),
 owner_id uuid not null references auth.users(id) on delete cascade,
 connection_id uuid not null references public.relationship_connections(id) on delete cascade,
 relationship_context text not null check (relationship_context in ('romantic','friend','family','coworker')),
 alignment_index integer not null check (alignment_index between 0 and 100),
 observed_coverage_percent integer not null check (observed_coverage_percent between 0 and 100),
 dimension_summary jsonb not null default '[]'::jsonb,
 created_at timestamptz not null default now(),
 check (jsonb_typeof(dimension_summary)='array' and octet_length(dimension_summary::text)<=12000)
);
create index if not exists relationship_assessment_snapshots_history_idx
 on public.relationship_assessment_snapshots(owner_id,connection_id,relationship_context,created_at desc);
alter table public.relationship_assessment_snapshots enable row level security;
revoke all on public.relationship_assessment_snapshots from anon,authenticated,public;

create or replace function public.save_relationship_assessment_snapshot(
 p_connection_id uuid,p_relationship_context text,p_alignment_index integer,
 p_observed_coverage_percent integer,p_dimension_summary jsonb)
returns uuid language plpgsql security definer set search_path=''
as $$
declare v_id uuid;
begin
 if auth.uid() is null then raise exception 'authentication_required'; end if;
 if p_relationship_context not in ('romantic','friend','family','coworker') then raise exception 'invalid_relationship_context'; end if;
 if p_alignment_index not between 0 and 100 or p_observed_coverage_percent not between 0 and 100 then raise exception 'invalid_snapshot_score'; end if;
 if p_dimension_summary is null or jsonb_typeof(p_dimension_summary)<>'array' or octet_length(p_dimension_summary::text)>12000 then raise exception 'invalid_dimension_summary'; end if;
 if not exists(select 1 from public.relationship_connections c where c.id=p_connection_id and c.status='accepted' and auth.uid() in (c.requester_id,c.recipient_id)) then
  raise exception 'accepted_relationship_required';
 end if;
 insert into public.relationship_assessment_snapshots(owner_id,connection_id,relationship_context,alignment_index,observed_coverage_percent,dimension_summary)
 values(auth.uid(),p_connection_id,p_relationship_context,p_alignment_index,p_observed_coverage_percent,p_dimension_summary)
 returning id into v_id;
 return v_id;
end $$;

create or replace function public.list_my_relationship_assessment_snapshots(p_connection_id uuid,p_relationship_context text)
returns table(snapshot_id uuid,alignment_index integer,observed_coverage_percent integer,dimension_summary jsonb,created_at timestamptz)
language sql stable security definer set search_path=''
as $$
 select s.id,s.alignment_index,s.observed_coverage_percent,s.dimension_summary,s.created_at
 from public.relationship_assessment_snapshots s
 where s.owner_id=auth.uid() and s.connection_id=p_connection_id
   and s.relationship_context=p_relationship_context
 order by s.created_at desc limit 30
$$;
revoke all on function public.save_relationship_assessment_snapshot(uuid,text,integer,integer,jsonb) from public,anon;
revoke all on function public.list_my_relationship_assessment_snapshots(uuid,text) from public,anon;
grant execute on function public.save_relationship_assessment_snapshot(uuid,text,integer,integer,jsonb) to authenticated;
grant execute on function public.list_my_relationship_assessment_snapshots(uuid,text) to authenticated;
