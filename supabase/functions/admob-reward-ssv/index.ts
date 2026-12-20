// AdMob Server-Side Verification callback.
// Configure this URL as the rewarded-ad SSV callback in AdMob.
// Required Supabase secrets: SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY.
const encoder = new TextEncoder();

function decodeBase64(value: string): Uint8Array {
  const normalized = value.replace(/-/g, "+").replace(/_/g, "/").replace(/ /g, "+");
  const binary = atob(normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "="));
  return Uint8Array.from(binary, (char) => char.charCodeAt(0));
}

function pemToDer(pem: string): Uint8Array {
  const body = pem.replace(/-----BEGIN PUBLIC KEY-----|-----END PUBLIC KEY-----|\s/g, "");
  return decodeBase64(body);
}

// WebCrypto expects the IEEE-P1363 r||s form; AdMob sends ECDSA DER.
function derToP1363(der: Uint8Array): Uint8Array {
  let offset = 0;
  if (der[offset++] !== 0x30) throw new Error("Invalid ECDSA signature sequence");
  let sequenceLength = der[offset++];
  if (sequenceLength & 0x80) {
    const lengthBytes = sequenceLength & 0x7f;
    sequenceLength = 0;
    for (let i = 0; i < lengthBytes; i++) sequenceLength = (sequenceLength << 8) | der[offset++];
  }
  if (offset + sequenceLength !== der.length) throw new Error("Invalid ECDSA signature length");

  const readInteger = (): Uint8Array => {
    if (der[offset++] !== 0x02) throw new Error("Invalid ECDSA integer");
    const length = der[offset++];
    let value = der.slice(offset, offset + length);
    offset += length;
    while (value.length > 32 && value[0] === 0) value = value.slice(1);
    if (value.length > 32) throw new Error("ECDSA integer is too large");
    const padded = new Uint8Array(32);
    padded.set(value, 32 - value.length);
    return padded;
  };

  const r = readInteger();
  const s = readInteger();
  if (offset !== der.length) throw new Error("Unexpected ECDSA signature data");
  const raw = new Uint8Array(64);
  raw.set(r, 0);
  raw.set(s, 32);
  return raw;
}

Deno.serve(async (request) => {
  if (request.method !== "GET") return new Response("method_not_allowed", { status: 405 });
  const rawQuery = new URL(request.url).search.slice(1);
  const params = new URLSearchParams(rawQuery);
  const signature = params.get("signature");
  const keyId = Number(params.get("key_id"));
  const userId = params.get("user_id");
  const transactionId = params.get("transaction_id");
  const rewardAmount = params.get("reward_amount");
  const rewardItem = params.get("reward_item");
  const customData = params.get("custom_data");

  if (!signature || !Number.isInteger(keyId) || !userId || !transactionId) {
    return new Response("missing_parameters", { status: 400 });
  }
  if (!/^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(userId)) {
    return new Response("invalid_user", { status: 400 });
  }
  const isPoints = rewardAmount === "20" && rewardItem === "LOVE_POINTS" && customData === "love-match-ai-points-v1";
  const reportMatch = customData?.match(/^love-match-ai-report-v1:(core|romantic|friendship|workplace|family):([0-9a-f]{64})$/);
  const isReport = rewardAmount === "1" && rewardItem === "LOVE_REPORT_UNLOCK" && reportMatch != null;
  if (!isPoints && !isReport) return new Response("unexpected_reward", { status: 400 });

  try {
    const signatureMarker = rawQuery.lastIndexOf("&signature=");
    if (signatureMarker < 0 || !rawQuery.endsWith("&key_id=" + params.get("key_id"))) {
      return new Response("invalid_query_order", { status: 400 });
    }
    // Preserve the exact original bytes and parameter order up to &signature=.
    const signedQuery = rawQuery.slice(0, signatureMarker);

    const keyResponse = await fetch("https://www.gstatic.com/admob/reward/verifier-keys.json");
    if (!keyResponse.ok) throw new Error("Unable to fetch AdMob verifier keys");
    const keySet = await keyResponse.json();
    const key = keySet.keys?.find((item: { keyId: number }) => item.keyId === keyId);
    if (!key?.pem) return new Response("unknown_key", { status: 400 });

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
      derToP1363(decodeBase64(signature)),
      encoder.encode(signedQuery),
    );
    if (!valid) return new Response("invalid_signature", { status: 401 });

    const timestamp = Number(params.get("timestamp"));
    if (!Number.isFinite(timestamp) || Math.abs(Date.now() - timestamp) > 24 * 60 * 60 * 1000) {
      return new Response("stale_callback", { status: 400 });
    }

    const supabaseUrl = Deno.env.get("SUPABASE_URL");
    const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
    const expectedPointsAdUnit = Deno.env.get("ADMOB_REWARDED_AD_UNIT_ID");
    const expectedReportAdUnit = Deno.env.get("ADMOB_REPORT_REWARDED_AD_UNIT_ID");
    if (!supabaseUrl || !serviceKey) throw new Error("Missing Supabase server secrets");
    if (isPoints && (!expectedPointsAdUnit || params.get("ad_unit") !== expectedPointsAdUnit)) {
      return new Response("unexpected_points_ad_unit", { status: 403 });
    }
    if (isReport && (!expectedReportAdUnit || params.get("ad_unit") !== expectedReportAdUnit)) {
      return new Response("unexpected_report_ad_unit", { status: 403 });
    }

    // Country ad eligibility is enforced atomically by the service-role-only
    // grant RPCs (grant_rewarded_ad_points / grant_professional_report_unlock).
    // Do not call get_country_service_status here: its public response intentionally
    // omits ads_enabled, so checking that field would reject every valid reward.
    const rpcName = isPoints ? "grant_rewarded_ad_points" : "grant_professional_report_unlock";
    const payload = isPoints ? {
      p_user_id: userId,
      p_ad_transaction_id: transactionId,
    } : {
      p_user_id: userId,
      p_report_key: reportMatch![2],
      p_relationship_context: reportMatch![1],
      p_report_version: 1,
      p_ad_transaction_id: transactionId,
    };
    const grant = await fetch(`${supabaseUrl}/rest/v1/rpc/${rpcName}`, {
      method: "POST",
      headers: {
        "apikey": serviceKey,
        "Authorization": `Bearer ${serviceKey}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify(payload),
    });
    if (!grant.ok) {
      const detail = await grant.text();
      console.error("Reward grant rejected", grant.status, detail);
      return new Response("reward_rejected", { status: 400 });
    }
    return new Response("ok", { status: 200 });
  } catch (error) {
    console.error("AdMob SSV callback error", error);
    return new Response("server_error", { status: 500 });
  }
});
