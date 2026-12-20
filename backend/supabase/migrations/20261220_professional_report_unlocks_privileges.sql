-- Keep report unlock creation exclusively inside the verified server callback.
revoke all on table public.professional_report_unlocks from public, anon, authenticated;
grant select on table public.professional_report_unlocks to authenticated;
