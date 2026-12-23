// Returns a short-lived URL only after the database visibility rule approves access.
// Deploy with: supabase functions deploy profile-photo-url
// Required Edge Function secrets: SUPABASE_URL, SUPABASE_ANON_KEY, SUPABASE_SERVICE_ROLE_KEY
// Never expose the service-role key to the Android app.

import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

function json(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

Deno.serve(async (request: Request) => {
  if (request.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (request.method !== "POST") return json({ error: "method_not_allowed" }, 405);

  const authorization = request.headers.get("Authorization");
  if (!authorization?.startsWith("Bearer ")) return json({ error: "unauthorized" }, 401);

  const { SUPABASE_URL, SUPABASE_ANON_KEY, SUPABASE_SERVICE_ROLE_KEY } = Deno.env.toObject();
  if (!SUPABASE_URL || !SUPABASE_ANON_KEY || !SUPABASE_SERVICE_ROLE_KEY) {
    return json({ error: "server_not_configured" }, 500);
  }

  let body: { profile_id?: string };
  try {
    body = await request.json();
  } catch {
    return json({ error: "invalid_json" }, 400);
  }
  const profileId = body.profile_id;
  if (!profileId || !/^[0-9a-f]{8}-[0-9a-f-]{27,}$/i.test(profileId)) {
    return json({ error: "invalid_profile_id" }, 400);
  }

  const token = authorization.slice("Bearer ".length);
  const authClient = createClient(SUPABASE_URL, SUPABASE_ANON_KEY, {
    auth: { persistSession: false, autoRefreshToken: false },
  });
  const { data: userData, error: userError } = await authClient.auth.getUser(token);
  if (userError || !userData.user) return json({ error: "unauthorized" }, 401);

  const userClient = createClient(SUPABASE_URL, SUPABASE_ANON_KEY, {
    auth: { persistSession: false, autoRefreshToken: false },
    global: { headers: { Authorization: authorization } },
  });
  const admin = createClient(SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY, {
    auth: { persistSession: false, autoRefreshToken: false },
  });

  // Run the permission function with the caller's JWT so auth.uid() is the viewer.
  // Discovery-only consent is separate from general profile visibility.
  // This RPC also checks age, romantic-discovery availability, mutual opt-in,
  // compatibility eligibility, country scope, and blocks.
  const { data: allowed, error: permissionError } = await userClient.rpc("can_view_profile_for_discovery", {
    target_profile_id: profileId,
  });

  if (permissionError) return json({ error: "permission_check_failed" }, 500);
  if (allowed !== true) return json({ error: "profile_not_visible" }, 403);

  const { data: profile, error: profileError } = await admin
    .from("profiles")
    .select("avatar_url")
    .eq("id", profileId)
    .maybeSingle();

  if (profileError) return json({ error: "profile_lookup_failed" }, 500);
  const objectPath = profile?.avatar_url;
  if (!objectPath || !objectPath.startsWith(profileId + "/")) {
    return json({ error: "photo_not_found" }, 404);
  }

  const { data: signed, error: signedError } = await admin.storage
    .from("profile-photos")
    .createSignedUrl(objectPath, 60);

  if (signedError || !signed?.signedUrl) return json({ error: "photo_url_unavailable" }, 500);
  return json({ signed_url: signed.signedUrl, expires_in: 60 });
});
