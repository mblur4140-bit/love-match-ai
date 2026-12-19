const enc = new TextEncoder();
const b64url = (bytes: Uint8Array) => btoa(String.fromCharCode(...bytes)).replace(/=/g,"").replace(/\+/g,"-").replace(/\//g,"_");
const json64 = (value: unknown) => b64url(enc.encode(JSON.stringify(value)));
function pemBytes(pem: string): Uint8Array {
  const body=pem.replace(/-----BEGIN PRIVATE KEY-----|-----END PRIVATE KEY-----|\s/g,"");
  const raw=atob(body); return Uint8Array.from(raw,c=>c.charCodeAt(0));
}
async function firebaseAccessToken(service: {client_email:string;private_key:string;token_uri?:string}) {
  const now=Math.floor(Date.now()/1000);
  const header=json64({alg:"RS256",typ:"JWT"});
  const claims=json64({iss:service.client_email,scope:"https://www.googleapis.com/auth/firebase.messaging",aud:service.token_uri||"https://oauth2.googleapis.com/token",iat:now,exp:now+3600});
  const unsigned=header+"."+claims;
  const key=await crypto.subtle.importKey("pkcs8",pemBytes(service.private_key),{name:"RSASSA-PKCS1-v1_5",hash:"SHA-256"},false,["sign"]);
  const signature=new Uint8Array(await crypto.subtle.sign("RSASSA-PKCS1-v1_5",key,enc.encode(unsigned)));
  const assertion=unsigned+"."+b64url(signature);
  const response=await fetch(service.token_uri||"https://oauth2.googleapis.com/token",{method:"POST",headers:{"Content-Type":"application/x-www-form-urlencoded"},body:new URLSearchParams({grant_type:"urn:ietf:params:oauth:grant-type:jwt-bearer",assertion})});
  if(!response.ok) throw new Error("firebase_oauth_failed");
  return (await response.json()).access_token as string;
}
Deno.serve(async (req: Request) => {
  if(req.method!=="POST") return new Response("method_not_allowed",{status:405});
  const url=Deno.env.get("SUPABASE_URL"), serviceKey=Deno.env.get("SUPABASE_SERVICE_ROLE_KEY"), anonKey=Deno.env.get("SUPABASE_ANON_KEY"), serviceRaw=Deno.env.get("FCM_SERVICE_ACCOUNT_JSON");
  if(!url||!serviceKey||!anonKey) return new Response("server_not_configured",{status:503});
  const auth=req.headers.get("Authorization")||"";
  if(!auth.startsWith("Bearer ")) return new Response("unauthorized",{status:401});
  const userResponse=await fetch(url+"/auth/v1/user",{headers:{apikey:anonKey,Authorization:auth}});
  if(!userResponse.ok) return new Response("unauthorized",{status:401});
  const user=await userResponse.json();
  let input: {message_id?:string};
  try { input=await req.json(); } catch { return new Response("invalid_json",{status:400}); }
  if(!input.message_id || !/^[0-9a-f-]{36}$/i.test(input.message_id)) return new Response("invalid_message_id",{status:400});
  const payloadResponse=await fetch(url+"/rest/v1/rpc/internal_support_push_payload",{method:"POST",headers:{apikey:serviceKey,Authorization:"Bearer "+serviceKey,"Content-Type":"application/json"},body:JSON.stringify({p_message_id:input.message_id,p_actor_id:user.id})});
  if(!payloadResponse.ok) return new Response("message_not_authorized",{status:403});
  const payload=await payloadResponse.json();
  const tokens: string[]=Array.isArray(payload.tokens)?payload.tokens:[];
  if(tokens.length===0) return Response.json({sent:0,reason:"no_registered_devices"});
  if(!serviceRaw) return new Response("fcm_not_configured",{status:503});
  let service: {project_id:string;client_email:string;private_key:string;token_uri?:string};
  try { service=JSON.parse(serviceRaw); } catch { return new Response("invalid_fcm_service_account",{status:503}); }
  if(!service.project_id||!service.client_email||!service.private_key) return new Response("invalid_fcm_service_account",{status:503});
  const accessToken=await firebaseAccessToken(service);
  let sent=0,failed=0;
  for(const token of tokens) {
    const result=await fetch("https://fcm.googleapis.com/v1/projects/"+service.project_id+"/messages:send",{method:"POST",headers:{Authorization:"Bearer "+accessToken,"Content-Type":"application/json"},body:JSON.stringify({message:{token,notification:{title:payload.title,body:payload.body},data:{type:"support",ticket_id:String(payload.ticket_id)},android:{priority:"HIGH",notification:{channel_id:"support_messages"}}}})});
    if(result.ok) sent++; else failed++;
  }
  return Response.json({sent,failed});
});