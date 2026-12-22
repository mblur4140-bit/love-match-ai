import { createClient } from "npm:@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, apikey, content-type, x-client-info",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

function json(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

async function collectFiles(
  storage: ReturnType<ReturnType<typeof createClient>["storage"]["from"]>,
  prefix: string,
): Promise<string[]> {
  const files: string[] = [];
  const pending = [prefix];
  while (pending.length) {
    const folder = pending.pop()!;
    let offset = 0;
    while (true) {
      const { data, error } = await storage.list(folder, { limit: 1000, offset, sortBy: { column: "name", order: "asc" } });
      if (error) throw new Error("storage_list_failed: " + error.message);
      const rows = data ?? [];
      for (const item of rows) {
        const path = folder ? folder + "/" + item.name : item.name;
        if (item.id) files.push(path);
        else pending.push(path);
      }
      if (rows.length < 1000) break;
      offset += rows.length;
    }
  }
  return files;
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return json({ error: "method_not_allowed" }, 405);

  const authorization = req.headers.get("Authorization");
  if (!authorization?.startsWith("Bearer ")) return json({ error: "unauthorized" }, 401);

  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!supabaseUrl || !anonKey || !serviceRoleKey) {
    return json({ error: "server_configuration_missing" }, 500);
  }

  const userClient = createClient(supabaseUrl, anonKey, {
    global: { headers: { Authorization: authorization } },
    auth: { persistSession: false, autoRefreshToken: false },
  });
  const serviceClient = createClient(supabaseUrl, serviceRoleKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });

  try {
    const body = await req.json();
    const action = String(body?.action ?? "");
    const themeId = String(body?.theme_id ?? "");
    if (action !== "delete_theme") return json({ error: "unsupported_action" }, 400);
    if (!/^[a-z0-9][a-z0-9_-]{1,63}$/.test(themeId)) return json({ error: "invalid_theme_id" }, 400);

    // The database RPC verifies the caller's admin role and prevents deletion
    // of the active or protected fallback theme before any Storage object is removed.
    const { data: deletion, error: beginError } = await userClient.rpc(
      "admin_begin_theme_delete",
      { p_theme_id: themeId },
    );
    if (beginError) {
      const status = /cannot_delete_active_theme|cannot_delete_fallback_theme/.test(beginError.message) ? 409 : 403;
      return json({ error: beginError.message }, status);
    }

    const prefix = "themes/" + themeId;
    const storage = serviceClient.storage.from("theme-assets");
    const paths = await collectFiles(storage, prefix);

    for (let i = 0; i < paths.length; i += 100) {
      const batch = paths.slice(i, i + 100);
      const { error } = await storage.remove(batch);
      if (error) throw new Error("storage_delete_failed: " + error.message);
    }

    const { error: finalizeError } = await userClient.rpc(
      "admin_finalize_theme_delete",
      { p_theme_id: themeId },
    );
    if (finalizeError) throw new Error("theme_finalize_failed: " + finalizeError.message);

    return json({
      success: true,
      theme_id: themeId,
      deleted_storage_objects: paths.length,
      message: "Theme catalog and its dedicated Storage objects were deleted.",
    });
  } catch (error) {
    const message = error instanceof Error ? error.message : "theme_delete_failed";
    return json({ error: message, retryable: true }, 500);
  }
});
