-- Six self-knowledge domains, each with three independently completed stages.
alter table public.profiles
  add column if not exists romantic_assessment_level integer not null default 0 check (romantic_assessment_level between 0 and 3),
  add column if not exists friend_assessment_level integer not null default 0 check (friend_assessment_level between 0 and 3),
  add column if not exists work_assessment_level integer not null default 0 check (work_assessment_level between 0 and 3),
  add column if not exists family_assessment_level integer not null default 0 check (family_assessment_level between 0 and 3),
  add column if not exists inner_mind_assessment_level integer not null default 0 check (inner_mind_assessment_level between 0 and 3);

update public.profiles
set romantic_assessment_level = greatest(romantic_assessment_level, coalesce(love_assessment_level, 0))
where coalesce(love_assessment_level, 0) between 0 and 3;

comment on column public.profiles.core_assessment_level is 'Completed CORE DNA self-knowledge level, 0..3.';
comment on column public.profiles.romantic_assessment_level is 'Completed LOVE DNA relationship level, 0..3.';
comment on column public.profiles.friend_assessment_level is 'Completed FRIEND DNA relationship level, 0..3.';
comment on column public.profiles.work_assessment_level is 'Completed WORK DNA relationship level, 0..3.';
comment on column public.profiles.family_assessment_level is 'Completed FAMILY DNA relationship level, 0..3.';
comment on column public.profiles.inner_mind_assessment_level is 'Completed deep self-reflection level, 0..3.';
