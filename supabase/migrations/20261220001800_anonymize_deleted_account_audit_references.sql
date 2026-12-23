-- Preserve operational audit events while allowing a member to permanently delete their account.
-- Historical actor references are anonymized (NULL) when the referenced Auth user is deleted.
-- The audit event, action, target UUID and timestamp remain available for security review.

alter table private.admin_audit_logs
  alter column actor_id drop not null;
alter table private.admin_audit_logs
  drop constraint if exists admin_audit_logs_actor_id_fkey;
alter table private.admin_audit_logs
  add constraint admin_audit_logs_actor_id_fkey
  foreign key (actor_id) references auth.users(id) on delete set null;

alter table private.admin_roles
  drop constraint if exists admin_roles_created_by_fkey;
alter table private.admin_roles
  add constraint admin_roles_created_by_fkey
  foreign key (created_by) references auth.users(id) on delete set null;

alter table private.member_moderation
  alter column updated_by drop not null;
alter table private.member_moderation
  drop constraint if exists member_moderation_updated_by_fkey;
alter table private.member_moderation
  add constraint member_moderation_updated_by_fkey
  foreign key (updated_by) references auth.users(id) on delete set null;

comment on column private.admin_audit_logs.actor_id is
  'Nullable actor UUID; cleared on Auth account deletion while the audit event is retained.';
comment on column private.admin_roles.created_by is
  'Nullable creator UUID; cleared if the creating account is deleted.';
comment on column private.member_moderation.updated_by is
  'Nullable moderator UUID; cleared if the moderator account is deleted.';
