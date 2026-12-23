// Permanently delete the authenticated member and their private profile photos.
// Deploy with SUPABASE_URL, SUPABASE_ANON_KEY and SUPABASE_SERVICE_ROLE_KEY.
// The service-role key must never be shipped in the Android application.
const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

function reply(body: Record<string, unknown>, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return reply({ error: "method_not_allowed" }, 405);

  const baseUrl = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!baseUrl || !anonKey || !serviceKey) return reply({ error: "server_not_configured" }, 503);

  const authorization = req.headers.get("Authorization") || "";
  if (!authorization.startsWith("Bearer ")) return reply({ error: "authentication_required" }, 401);

  // Resolve the caller from the presented access token; never accept a user ID from the client.
  const userResponse = await fetch(baseUrl + "/auth/v1/user", {
    headers: { apikey: anonKey, Authorization: authorization },
  });
  if (!userResponse.ok) return reply({ error: "invalid_session" }, 401);
  const user = await userResponse.json();
  const userId = String(user.id || "");
  if (!/^[0-9a-f-]{36}$/i.test(userId)) return reply({ error: "invalid_account" }, 400);

  let input: { password?: string };
  try { input = await req.json(); } catch { return reply({ error: "invalid_json" }, 400); }
  const password = typeof input.password === "string" ? input.password : "";
  if (password.length < 1 || password.length > 256 || !user.email) {
    return reply({ error: "password_required" }, 400);
  }
  // Require a fresh password check so a stale or stolen session alone cannot destroy an account.
  const reauth = await fetch(baseUrl + "/auth/v1/token?grant_type=password", {
    method: "POST",
    headers: { apikey: anonKey, "Content-Type": "application/json" },
    body: JSON.stringify({ email: user.email, password }),
  });
  if (!reauth.ok) return reply({ error: "password_confirmation_failed" }, 401);
  const verified = await reauth.json();
  if (verified.user?.id !== userId) return reply({ error: "account_confirmation_mismatch" }, 401);

  // Capture this account's private photo paths before the Auth deletion cascades through
  // rows that reference auth.users. The bucket remains private throughout.
  const storageHeaders = { apikey: serviceKey, Authorization: "Bearer " + serviceKey, "Content-Type": "application/json" };
  const paths: string[] = [];
  // Paginate instead of silently leaving objects behind when an account has
  // accumulated more than one page of profile-photo objects.
  const pageSize = 1000;
  for (let offset = 0; ; offset += pageSize) {
    if (offset >= 10000) {
      return reply({ error: "photo_cleanup_limit_exceeded", account_deleted: false }, 413);
    }
    const listResponse = await fetch(baseUrl + "/storage/v1/object/list/profile-photos", {
      method: "POST",
      headers: storageHeaders,
      body: JSON.stringify({
        prefix: userId + "/",
        limit: pageSize,
        offset,
        sortBy: { column: "name", order: "asc" },
      }),
    });
    if (!listResponse.ok) {
      return reply({ error: "photo_cleanup_precheck_failed", account_deleted: false }, 502);
    }
    const listed = await listResponse.json();
    if (!Array.isArray(listed)) {
      return reply({ error: "photo_cleanup_invalid_response", account_deleted: false }, 502);
    }
    const page = listed.filter((item: { name?: string }) =>
      typeof item.name === "string" && !item.name.includes("..")
    );
    paths.push(...page.map((item: { name: string }) => userId + "/" + item.name));
    if (listed.length < pageSize) break;
  }

  // Supabase Auth admin deletion cascades through auth.users foreign keys. If any
  // application table has a restrictive FK, Auth returns an error and the account
  // remains intact; surface that error rather than claiming deletion succeeded.
  const deleteResponse = await fetch(baseUrl + "/auth/v1/admin/users/" + userId, {
    method: "DELETE",
    headers: { apikey: serviceKey, Authorization: "Bearer " + serviceKey },
  });
  if (!deleteResponse.ok) {
    const detail = (await deleteResponse.text()).slice(0, 240);
    return reply({ error: "account_deletion_failed", account_deleted: false, detail }, 409);
  }

  // Auth deletion is complete. Remove the user's private storage objects afterwards.
  let photosRemoved = true;
  if (paths.length > 0) {
    const removeResponse = await fetch(baseUrl + "/storage/v1/object/profile-photos", {
      method: "DELETE",
      headers: storageHeaders,
      body: JSON.stringify({ prefixes: paths }),
    });
    photosRemoved = removeResponse.ok;
  }
  return reply({
    account_deleted: true,
    private_photos_removed: photosRemoved,
    cleanup_required: !photosRemoved,
  }, 200);
});
