-- Remove the trusted scheduled worker entry point for automatic introductions.
-- Manual discovery, match queue previews, and mutual-consent responses remain available.
drop function if exists public.generate_match_introductions();
