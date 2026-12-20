// Preview-only account linking. This endpoint NEVER changes or transfers data.
// Deploy with SUPABASE_URL, SUPABASE_ANON_KEY and SUPABASE_SERVICE_ROLE_KEY.
// The destination access token is accepted only to prove control of the second account.
// Never log request headers, tokens, or private user data.

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-destination-authorization, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

function reply(body: Record<string, unknown>, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json", "Cache-Control": "no-store" },
  });
}

type AuthUser = {
  id?: string;
  email?: string;
  email_confirmed_at?: string | null;
  is_anonymous?: boolean;
};

async function resolveUser(baseUrl: string, anonKey: string, token: string): Promise<AuthUser | null> {
  const response = await fetch(baseUrl + "/auth/v1/user", {
    headers: { apikey: anonKey, Authorization: "Bearer " + token },
  });
  if (!response.ok) return null;
  return await response.json() as AuthUser;
}

async function adminGet(
  baseUrl: string,
  serviceKey: string,
  path: string,
): Promise<{ ok: boolean; status: number; body: string; count: number }> {
  const response = await fetch(baseUrl + path, {
    headers: {
      apikey: serviceKey,
      Authorization: "Bearer " + serviceKey,
      Prefer: "count=exact",
      Range: "0-4999",
    },
  });
  const body = await response.text();
  const range = response.headers.get("content-range") || "";
  const match = range.match(/\/(\d+)$/);
  return {
    ok: response.ok,
    status: response.status,
    body,
    count: match ? Number(match[1]) : 0,
  };
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return reply({ error: "method_not_allowed" }, 405);

  const baseUrl = Deno.env.get("SUPABASE_URL")?.replace(/\/$/, "");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!baseUrl || !anonKey || !serviceKey) return reply({ error: "server_not_configured" }, 503);

  const sourceAuthorization = req.headers.get("Authorization") || "";
  const destinationAuthorization = req.headers.get("X-Destination-Authorization") || "";
  if (!sourceAuthorization.startsWith("Bearer ") || !destinationAuthorization.startsWith("Bearer ")) {
    return reply({ error: "both_account_sessions_required" }, 401);
  }

  // Resolve both sessions independently. Never trust client-supplied user IDs or emails.
  const [source, destination] = await Promise.all([
    resolveUser(baseUrl, anonKey, sourceAuthorization.slice(7)),
    resolveUser(baseUrl, anonKey, destinationAuthorization.slice(7)),
  ]);
  if (!source?.id || !destination?.id) return reply({ error: "invalid_account_session" }, 401);
  if (source.id === destination.id) return reply({ error: "same_account" }, 400);

  // The destination must be a permanent, email-confirmed account. The source may be
  // an anonymous guest because preserving guest progress is a supported use case.
  if (destination.is_anonymous === true || !destination.email_confirmed_at || !destination.email) {
    return reply({ error: "destination_must_be_email_verified_member" }, 403);
  }

  const uuidPattern = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
  if (!uuidPattern.test(source.id) || !uuidPattern.test(destination.id)) {
    return reply({ error: "invalid_account_identity" }, 400);
  }

  // Only return minimal display labels. No email addresses or auth metadata are exposed.
  const profilePath = (id: string) =>
    "/rest/v1/profiles?select=id,nickname&id=eq." + encodeURIComponent(id);
  const [sourceProfile, destinationProfile] = await Promise.all([
    adminGet(baseUrl, serviceKey, profilePath(source.id)),
    adminGet(baseUrl, serviceKey, profilePath(destination.id)),
  ]);
  if (!sourceProfile.ok || !destinationProfile.ok) {
    return reply({ error: "profile_preview_unavailable" }, 502);
  }

  // Assessment question history is the only category currently eligible for a
  // future safe merge. Read bounded ID sets to calculate exact duplicate/new counts.
  const historyPath = (id: string) =>
    "/rest/v1/assessment_question_history?select=assessment_key,question_id,user_id&user_id=eq." +
    encodeURIComponent(id);
  const [sourceHistory, destinationHistory] = await Promise.all([
    adminGet(baseUrl, serviceKey, historyPath(source.id)),
    adminGet(baseUrl, serviceKey, historyPath(destination.id)),
  ]);
  if (!sourceHistory.ok || !destinationHistory.ok) {
    return reply({ error: "assessment_history_preview_unavailable" }, 502);
  }
  if (sourceHistory.count > 5000 || destinationHistory.count > 5000) {
    return reply({ error: "preview_limit_exceeded", maximum_rows_per_account: 5000 }, 413);
  }

  let sourceRows: Array<{ assessment_key: string; question_id: string }> = [];
  let destinationRows: Array<{ assessment_key: string; question_id: string }> = [];
  try {
    sourceRows = JSON.parse(sourceHistory.body);
    destinationRows = JSON.parse(destinationHistory.body);
    if (!Array.isArray(sourceRows) || !Array.isArray(destinationRows)) throw new Error("invalid_rows");
  } catch {
    return reply({ error: "assessment_history_preview_invalid" }, 502);
  }

  const key = (row: { assessment_key: string; question_id: string }) =>
    row.assessment_key + "\u0000" + row.question_id;
  const destinationKeys = new Set(destinationRows.map(key));
  const duplicateCount = sourceRows.reduce((count, row) => count + (destinationKeys.has(key(row)) ? 1 : 0), 0);
  const sourceProfileRows = JSON.parse(sourceProfile.body);
  const destinationProfileRows = JSON.parse(destinationProfile.body);
  const displayName = (rows: unknown) => {
    if (!Array.isArray(rows) || !rows[0]) return "프로필 미설정";
    const nickname = String((rows[0] as { nickname?: unknown }).nickname || "").trim();
    return nickname.slice(0, 20) || "프로필 미설정";
  };

  return reply({
    preview_only: true,
    transfer_performed: false,
    source: { account_id: source.id, display_name: displayName(sourceProfileRows), guest: source.is_anonymous === true },
    destination: { account_id: destination.id, display_name: displayName(destinationProfileRows), guest: false },
    eligible_candidate: {
      category: "assessment_question_history",
      source_rows: sourceRows.length,
      already_present: duplicateCount,
      new_rows_if_approved: sourceRows.length - duplicateCount,
    },
    excluded_categories: [
      "profile_privacy_and_discovery_settings",
      "points_and_reward_history",
      "notes_and_chat",
      "relationship_connections_and_shares",
      "professional_report_unlocks",
      "subscriptions_and_entitlements",
      "referrals_and_attendance",
      "support_and_audit_records",
    ],
    notice: "미리보기만 수행했습니다. 어떤 데이터도 이전·수정·삭제하지 않았습니다.",
  });
});
