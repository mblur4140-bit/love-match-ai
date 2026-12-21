-- Add indexes for foreign-key columns flagged by the Supabase performance advisor.
-- These indexes improve join/delete/update performance without changing row data.

create index if not exists ad_runtime_settings_updated_by_idx on private.ad_runtime_settings(updated_by);
create index if not exists admin_audit_logs_actor_id_idx on private.admin_audit_logs(actor_id);
create index if not exists admin_roles_created_by_idx on private.admin_roles(created_by);
create index if not exists announcement_reads_user_id_idx on private.announcement_reads(user_id);
create index if not exists app_feature_settings_updated_by_idx on private.app_feature_settings(updated_by);
create index if not exists app_runtime_settings_updated_by_idx on private.app_runtime_settings(updated_by);
create index if not exists auth_provider_settings_updated_by_idx on private.auth_provider_settings(updated_by);
create index if not exists country_service_settings_updated_by_idx on private.country_service_settings(updated_by);
create index if not exists member_moderation_updated_by_idx on private.member_moderation(updated_by);
create index if not exists monetization_service_settings_updated_by_idx on private.monetization_service_settings(updated_by);
create index if not exists support_ticket_messages_sender_id_idx on private.support_ticket_messages(sender_id);
create index if not exists announcements_created_by_idx on public.announcements(created_by);
create index if not exists relationship_connections_recipient_id_idx on public.relationship_connections(recipient_id);
create index if not exists relationship_connections_requester_id_idx on public.relationship_connections(requester_id);
create index if not exists relationship_growth_entries_connection_id_idx on public.relationship_growth_entries(connection_id);
create index if not exists relationship_result_shares_owner_id_idx on public.relationship_result_shares(owner_id);
create index if not exists relationship_result_shares_recipient_id_idx on public.relationship_result_shares(recipient_id);
