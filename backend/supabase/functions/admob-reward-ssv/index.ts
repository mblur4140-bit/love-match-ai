// AdMob Server-Side Verification callback.
// Configure this URL as the rewarded-ad SSV callback in AdMob.
// Required Supabase secrets: SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY.
const encoder = new TextEncoder();

function decodeBase64(value: string): Uint8Array {
  const normalized = value.replace(/-/g, "+").replace(/_/g, "/");
  const binary = atob(normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "="));
  return Uint8Array.from(binary, (char) => char.charCodeAt(0));
}

function pemToDer(pem: string): Uint8Array {
  const body = pem.replace(/-----BEGIN PUBLIC KEY-----|-----END PUBLIC KEY-----|\s/g, "");
  return decodeBase64(body);
}

Deno.serve(async (request) => {
  if (request.method !== "GET") return new Response("method_not_allowed", { status: 405 });
  const rawQuery = new URL(request.url).search.slice(1);
  const params = new URLSearchParams(rawQuery);
  const signature = params.get("signature");
  const keyId = Number(params.get("key_id"));
  const userId = params.get("user_id");
  const transactionId = params.get("transaction_id");

  if (!signature || !Number.isInteger(keyId) || !userId || !transactionId) {
    return new Response("missing_parameters", { status: 400 });
  }
  if (!/^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(userId)) {
    return new Response("invalid_user", { status: 400 });
  }

  try {
    const keyResponse = await fetch("https://www.gstatic.com/admob/reward/verifier-keys.json");
    if (!keyResponse.ok) throw new Error("Unable to fetch AdMob verifier keys");
    const keySet = await keyResponse.json();
    const key = keySet.keys?.find((item: { keyId: number }) => item.keyId === keyId);
    if (!key?.pem) return new Response("unknown_key", { status: 400 });

    // AdMob signs the original query string without signature and key_id.
    const signedQuery = rawQuery.split("&").filter((part) => {
      const name = decodeURIComponent(part.split("=")[0] ?? "");
      return name !== "signature" && name !== "key_id";
    }).join("&");
    const publicKey = await crypto.subtle.importKey(
      "spki",
      pemToDer(key.pem),
      { name: "ECDSA", namedCurve: "P-256" },
      false,
      ["verify"],
    );
    const valid = await crypto.subtle.verify(
      { name: "ECDSA", hash: "SHA-256" },
      publicKey,
      decodeBase64(signature),
      encoder.encode(signedQuery),
    );
    if (!valid) return new Response("invalid_signature", { status: 401 });

    const supabaseUrl = Deno.env.get("SUPABASE_URL");
    const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
    if (!supabaseUrl || !serviceKey) throw new Error("Missing Supabase server secrets");

    const grant = await fetch(`${supabaseUrl}/rest/v1/rpc/grant_rewarded_ad_points`, {
      method: "POST",
      headers: {
        "apikey": serviceKey,
        "Authorization": `Bearer ${serviceKey}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        p_user_id: userId,
        p_ad_transaction_id: transactionId,
      }),
    });
    if (!grant.ok) {
      const detail = await grant.text();
      // A duplicate callback is handled idempotently by the database function.
      console.error("Reward grant rejected", grant.status, detail);
      return new Response("reward_rejected", { status: 400 });
    }
    return new Response("ok", { status: 200 });
  } catch (error) {
    console.error("AdMob SSV callback error", error);
    return new Response("server_error", { status: 500 });
  }
});
