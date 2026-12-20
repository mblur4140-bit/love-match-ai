-- Anonymous sessions may explore self-understanding, but relationship-network
-- connections and sharing require a permanent account. Supabase anonymous users
-- have the authenticated Postgres role, so auth.uid() alone is not sufficient.
DO $$
DECLARE
  v_name text;
  v_oid oid;
  v_definition text;
  v_old text := 'if auth.uid() is null then raise exception ''authentication_required''; end if;';
  v_new text := v_old || E'\n if coalesce((auth.jwt()->>''is_anonymous'')::boolean,false) then raise exception ''permanent_account_required''; end if;';
BEGIN
  FOREACH v_name IN ARRAY ARRAY[
    'create_relationship_growth_entry',
    'create_relationship_request',
    'create_relationship_result_share',
    'get_my_relationship_invite_code',
    'respond_relationship_growth_share',
    'respond_relationship_request',
    'respond_relationship_result_share',
    'revoke_my_relationship_connection',
    'revoke_my_relationship_growth_share',
    'revoke_my_relationship_result_share',
    'save_relationship_assessment_snapshot'
  ]
  LOOP
    SELECT p.oid INTO v_oid
    FROM pg_proc p
    JOIN pg_namespace n ON n.oid = p.pronamespace
    WHERE n.nspname = 'public' AND p.proname = v_name
    LIMIT 1;

    IF v_oid IS NULL THEN
      RAISE EXCEPTION 'required_relationship_rpc_missing: %', v_name;
    END IF;

    v_definition := pg_get_functiondef(v_oid);
    IF position('permanent_account_required' IN v_definition) = 0 THEN
      IF position(v_old IN v_definition) = 0 THEN
        RAISE EXCEPTION 'expected_auth_guard_not_found: %', v_name;
      END IF;
      v_definition := replace(v_definition, v_old, v_new);
      EXECUTE v_definition;
    END IF;
  END LOOP;
END $$;

CREATE OR REPLACE FUNCTION public.list_my_relationship_assessment_snapshots(
  p_connection_id uuid,
  p_relationship_context text
)
RETURNS TABLE(
  snapshot_id uuid,
  alignment_index integer,
  observed_coverage_percent integer,
  dimension_summary jsonb,
  created_at timestamp with time zone
)
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path TO ''
AS $function$
  SELECT s.id, s.alignment_index, s.observed_coverage_percent,
         s.dimension_summary, s.created_at
  FROM public.relationship_assessment_snapshots s
  WHERE coalesce((auth.jwt()->>'is_anonymous')::boolean, false) IS FALSE
    AND s.owner_id = auth.uid()
    AND s.connection_id = p_connection_id
    AND s.relationship_context = p_relationship_context
  ORDER BY s.created_at DESC
  LIMIT 30
$function$;

CREATE OR REPLACE FUNCTION public.list_my_relationship_connections()
RETURNS TABLE(
  connection_id uuid,
  peer_id uuid,
  peer_nickname text,
  requester_relationship_type text,
  recipient_relationship_type text,
  status text,
  i_am_requester boolean,
  created_at timestamp with time zone
)
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path TO ''
AS $function$
  SELECT c.id,
         CASE WHEN c.requester_id = auth.uid() THEN c.recipient_id ELSE c.requester_id END,
         p.nickname, c.requester_relationship_type, c.recipient_relationship_type,
         c.status, c.requester_id = auth.uid(), c.created_at
  FROM public.relationship_connections c
  JOIN public.profiles p
    ON p.id = CASE WHEN c.requester_id = auth.uid() THEN c.recipient_id ELSE c.requester_id END
  WHERE coalesce((auth.jwt()->>'is_anonymous')::boolean, false) IS FALSE
    AND auth.uid() IN (c.requester_id, c.recipient_id)
    AND c.status IN ('pending', 'accepted')
  ORDER BY c.created_at DESC
  LIMIT 100
$function$;

CREATE OR REPLACE FUNCTION public.list_my_relationship_growth_entries()
RETURNS TABLE(
  entry_id uuid,
  connection_id uuid,
  relationship_context text,
  title text,
  body text,
  share_status text,
  created_at timestamp with time zone,
  owner_id uuid,
  i_am_owner boolean
)
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path TO ''
AS $function$
  SELECT e.id, e.connection_id, e.relationship_context, e.title,
         CASE WHEN e.owner_id = auth.uid() OR e.share_status = 'accepted' THEN e.body ELSE '' END,
         e.share_status, e.created_at, e.owner_id, e.owner_id = auth.uid()
  FROM public.relationship_growth_entries e
  WHERE coalesce((auth.jwt()->>'is_anonymous')::boolean, false) IS FALSE
    AND (
      e.owner_id = auth.uid()
      OR (
        e.share_status IN ('pending', 'accepted')
        AND EXISTS (
          SELECT 1 FROM public.relationship_connections c
          WHERE c.id = e.connection_id
            AND c.status = 'accepted'
            AND auth.uid() IN (c.requester_id, c.recipient_id)
        )
      )
    )
  ORDER BY e.created_at DESC
  LIMIT 100
$function$;

CREATE OR REPLACE FUNCTION public.list_my_relationship_result_shares()
RETURNS TABLE(
  share_id uuid,
  connection_id uuid,
  owner_id uuid,
  recipient_id uuid,
  peer_nickname text,
  assessment_context text,
  result_summary jsonb,
  status text,
  created_at timestamp with time zone,
  i_am_owner boolean
)
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path TO ''
AS $function$
  SELECT s.id, s.connection_id, s.owner_id, s.recipient_id,
         p.nickname, s.assessment_context,
         CASE WHEN s.owner_id = auth.uid() OR s.status = 'accepted' THEN s.result_summary ELSE '{}'::jsonb END,
         s.status, s.created_at, s.owner_id = auth.uid()
  FROM public.relationship_result_shares s
  JOIN public.profiles p
    ON p.id = CASE WHEN s.owner_id = auth.uid() THEN s.recipient_id ELSE s.owner_id END
  WHERE coalesce((auth.jwt()->>'is_anonymous')::boolean, false) IS FALSE
    AND auth.uid() IN (s.owner_id, s.recipient_id)
    AND (s.owner_id = auth.uid() OR s.status IN ('pending', 'accepted'))
  ORDER BY s.created_at DESC
  LIMIT 100
$function$;
