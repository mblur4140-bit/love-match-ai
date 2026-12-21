/*
LOVE MATCH AI — assessment answer storage schema draft
STATUS: DESIGN DRAFT ONLY — DO NOT EXECUTE IN PRODUCTION.

This file is intentionally stored under supabase/drafts/.
It is NOT a Supabase migration and has NOT been applied.

Preconditions before implementation:
1. Review docs/assessment-answer-storage-and-rpc-contract.md.
2. Confirm a cost-approved non-production project and a verified backup.
3. Import and verify the immutable server-side question catalog.
4. Implement and test the narrow RPC functions before enabling the client.
5. Review all grants, RLS, function ownership, API schema exposure, and advisor output.

This draft creates objects only in the existing private schema. It does not
change schema-wide grants, existing policies, existing profile columns,
relationship snapshots, friend presence, or production data.
*/

begin;

/*
1) Immutable catalog registry.
A catalog version is published once and must not be edited after activation.
Question text may remain in the Android catalog only if the app verifies the
same signed/versioned manifest; otherwise store canonical prompt content in a
separately reviewed private catalog table.
*/
create table private.assessment_catalog_versions (
    catalog_version text primary key,
    manifest_sha256 text not null
        check (manifest_sha256 ~ '^[0-9a-f]{64}$'),
    published_at timestamptz not null default now(),
    is_active boolean not null default false
);

create table private.assessment_question_catalog (
    catalog_version text not null
        references private.assessment_catalog_versions(catalog_version)
        on delete restrict,
    assessment_key text not null
        check (assessment_key in (
            'love_dna', 'romantic', 'friendship', 'workplace', 'family'
        )),
    question_id text not null,
    dimension_or_axis text not null,
    eligible_stages smallint[] not null
        check (
            cardinality(eligible_stages) between 1 and 3
            and eligible_stages <@ array[1,2,3]::smallint[]
        ),
    primary key (catalog_version, assessment_key, question_id)
);

create index assessment_question_catalog_selection_idx
    on private.assessment_question_catalog
       (catalog_version, assessment_key, dimension_or_axis);

/*
2) Attempt lifecycle.
The authenticated subject is assigned by the server RPC, never supplied by
the client. The partial unique index prevents multiple open attempts for the
same user/track/stage.
*/
create table private.assessment_attempts (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    assessment_key text not null
        check (assessment_key in (
            'love_dna', 'romantic', 'friendship', 'workplace', 'family'
        )),
    stage smallint not null check (stage between 1 and 3),
    catalog_version text not null
        references private.assessment_catalog_versions(catalog_version)
        on delete restrict,
    question_set_digest text not null
        check (question_set_digest ~ '^[0-9a-f]{64}$'),
    status text not null default 'open'
        check (status in ('open', 'completed', 'expired', 'cancelled')),
    client_request_id uuid,
    created_at timestamptz not null default now(),
    expires_at timestamptz not null,
    completed_at timestamptz,
    constraint assessment_attempts_expiry_check
        check (expires_at > created_at),
    constraint assessment_attempts_completion_check
        check (
            (status = 'completed' and completed_at is not null)
            or (status <> 'completed' and completed_at is null)
        ),
    constraint assessment_attempts_id_user_unique
        unique (id, user_id),
    constraint assessment_attempts_request_unique
        unique (user_id, client_request_id)
);

create unique index assessment_attempts_one_open_per_stage_idx
    on private.assessment_attempts (user_id, assessment_key, stage)
    where status = 'open';

create index assessment_attempts_owner_recent_idx
    on private.assessment_attempts (user_id, created_at desc);

/*
3) Exact question set issued by the server.
Question rows are immutable after attempt creation. A composite foreign key
ensures the issued question belongs to the attempt's pinned catalog/track.
*/
create table private.assessment_attempt_questions (
    attempt_id uuid not null,
    user_id uuid not null,
    assessment_key text not null,
    catalog_version text not null,
    question_id text not null,
    dimension_or_axis text not null,
    position integer not null check (position > 0),
    primary key (attempt_id, question_id),
    unique (attempt_id, position),
    constraint assessment_attempt_questions_attempt_owner_fk
        foreign key (attempt_id, user_id)
        references private.assessment_attempts(id, user_id)
        on delete cascade,
    constraint assessment_attempt_questions_catalog_fk
        foreign key (catalog_version, assessment_key, question_id)
        references private.assessment_question_catalog
            (catalog_version, assessment_key, question_id)
        on delete restrict
);

create index assessment_attempt_questions_owner_attempt_idx
    on private.assessment_attempt_questions (user_id, attempt_id);

/*
4) Answers.
One immutable answer per issued question. Same-value retry handling belongs
in the submit RPC; conflicting values must be rejected unless an explicit,
audited correction feature is designed later.
*/
create table private.assessment_answers (
    attempt_id uuid not null,
    question_id text not null,
    answer_value smallint not null check (answer_value between 1 and 5),
    answered_at timestamptz not null default now(),
    primary key (attempt_id, question_id),
    constraint assessment_answers_issued_question_fk
        foreign key (attempt_id, question_id)
        references private.assessment_attempt_questions
            (attempt_id, question_id)
        on delete cascade
);

create index assessment_answers_attempt_time_idx
    on private.assessment_answers (attempt_id, answered_at);

/*
5) Canonical completion receipts.
One receipt per user/track/stage under the current one-time reward policy.
The attempt_id uniqueness and unique stage key prevent duplicate completion
and duplicate XP grants during retries/races.
*/
create table private.assessment_completion_receipts (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    assessment_key text not null
        check (assessment_key in (
            'love_dna', 'romantic', 'friendship', 'workplace', 'family'
        )),
    stage smallint not null check (stage between 1 and 3),
    catalog_version text not null
        references private.assessment_catalog_versions(catalog_version)
        on delete restrict,
    attempt_id uuid not null unique,
    validated_question_count integer not null
        check (validated_question_count > 0),
    reward_xp integer not null check (reward_xp >= 0),
    completed_at timestamptz not null default now(),
    constraint assessment_receipt_attempt_owner_fk
        foreign key (attempt_id, user_id)
        references private.assessment_attempts(id, user_id)
        on delete restrict,
    constraint assessment_receipt_one_stage_per_user
        unique (user_id, assessment_key, stage)
);

/*
6) Server-owned progression ledger.
This table is separate from answers and receipts. Insert only from the
completion RPC or a reviewed server-side quest-validation routine.
*/
create table private.character_xp_ledger (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    source_type text not null
        check (source_type in ('assessment', 'quest')),
    source_id uuid not null,
    xp_delta integer not null check (xp_delta > 0),
    created_at timestamptz not null default now(),
    constraint character_xp_ledger_source_unique
        unique (source_type, source_id)
);

create index character_xp_ledger_user_time_idx
    on private.character_xp_ledger (user_id, created_at desc);

/*
7) Direct access lockdown.
No client table grants are added here. RLS is enabled as defense in depth.
The private schema must remain non-exposed through the Supabase API settings.
Do not issue broad schema-wide REVOKE/GRANT commands: the existing private
schema contains unrelated application tables and functions.
*/
alter table private.assessment_catalog_versions enable row level security;
alter table private.assessment_question_catalog enable row level security;
alter table private.assessment_attempts enable row level security;
alter table private.assessment_attempt_questions enable row level security;
alter table private.assessment_answers enable row level security;
alter table private.assessment_completion_receipts enable row level security;
alter table private.character_xp_ledger enable row level security;

/*
No policies are created in this draft. With RLS enabled and no applicable
policies, row access is denied even if a role has table privileges. The future
RPC implementation must use a narrow, reviewed access path and explicitly
enforce auth.uid(). Existing schema/table ACLs and default privileges must be
inspected before implementation; this draft intentionally does not alter them.

Do not add SECURITY DEFINER functions until:
- auth.uid() is checked and null rejected;
- search_path is fixed (prefer an empty search_path and fully qualified names);
- function EXECUTE is revoked from PUBLIC/anon and granted only as required;
- the function's owner and every referenced object privilege are reviewed;
- all user-controlled identifiers and values are validated;
- concurrency and idempotency tests pass.

RPC contracts (to be implemented separately after catalog import):
- public.begin_assessment_attempt(assessment_key, stage, client_request_id)
- public.get_assessment_attempt(attempt_id)
- public.submit_assessment_answers(attempt_id, answers_json)
- public.finalize_assessment_attempt(attempt_id)

The public wrappers must not accept user_id, XP, level, catalog version,
question classifications, or completion flags from the client.

Expected server validation:
- track/stage allowlist and stage prerequisite receipt;
- server-selected questions and exact dimension/axis distribution;
- ownership, open status, expiry, catalog pin and question-set digest;
- answers 1..5, issued question membership, bounded batch size;
- atomic batch writes, idempotent identical retry, reject conflicting retry;
- row lock on finalization and one receipt/ledger reward only;
- level = floor(sum(validated XP) / 300) + 1, with no level cap.

This file is not a migration. Do not run it against production.
rollback;

/*
Read-only preflight queries for the implementation phase.
Run manually in the approved test project; do not change global ACLs.
*/
-- select n.nspname, c.relname, c.relacl
-- from pg_class c join pg_namespace n on n.oid = c.relnamespace
-- where n.nspname = 'private' and c.relname like 'assessment_%';
--
-- select defaclrole::regrole, defaclnamespace::regnamespace,
--        defaclobjtype, defaclacl
-- from pg_default_acl
-- where defaclnamespace = 'private'::regnamespace;
--
-- select has_schema_privilege('anon', 'private', 'USAGE') as anon_schema_usage,
--        has_schema_privilege('authenticated', 'private', 'USAGE') as auth_schema_usage;

/*
After review, convert the approved DDL into a timestamped Supabase migration
using the project's normal migration workflow. Do not apply this draft as-is.
*/
