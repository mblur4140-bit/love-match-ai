-- Remove the trusted scheduled worker entry point for automatic introductions.
-- Manual member discovery and relationship requests remain available.
drop function if exists public.generate_match_introductions();
