-- CORE DNA uses the "core" unlock scope in the Android report key and SSV payload.
-- Keep the table constraint aligned with the server-side grant function.
alter table public.professional_report_unlocks
  drop constraint if exists professional_report_unlocks_relationship_context_check;

alter table public.professional_report_unlocks
  add constraint professional_report_unlocks_relationship_context_check
  check (relationship_context in ('core','romantic','friendship','workplace','family'));
