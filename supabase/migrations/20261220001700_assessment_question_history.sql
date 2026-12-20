create table if not exists public.assessment_question_history (
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    assessment_key text not null check (assessment_key ~ '^[a-z0-9_]{3,48}$'),
    question_id text not null check (char_length(question_id) between 1 and 120),
    seen_at timestamptz not null default now(),
    primary key (user_id, assessment_key, question_id)
);

create index if not exists assessment_question_history_user_assessment_seen_idx
    on public.assessment_question_history (user_id, assessment_key, seen_at desc);

alter table public.assessment_question_history enable row level security;

grant select, insert on public.assessment_question_history to authenticated;

drop policy if exists "Members read their own assessment question history"
    on public.assessment_question_history;
create policy "Members read their own assessment question history"
    on public.assessment_question_history
    for select to authenticated
    using ((select auth.uid()) = user_id);

drop policy if exists "Members record their own assessment question history"
    on public.assessment_question_history;
create policy "Members record their own assessment question history"
    on public.assessment_question_history
    for insert to authenticated
    with check ((select auth.uid()) = user_id);
