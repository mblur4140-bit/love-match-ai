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
  const response=await fetch(service.token_uri||"https://oauth2.googleapis.com/token",{method:"POST",headers:{"Content-Type":"application/x-www-form-urlencoded"},body:new URLSearchParams({grant_type:"urn:ietf:params:oauth:grant-type:jwt-bearer",assertion:unsigned+"."+b64url(signature)})});
  if(!response.ok) throw new Error("firebase_oauth_failed");
  return (await response.json()).access_token as string;
}
Deno.serve(async (req: Request) => {
  if(req.method!=="POST") return new Response("method_not_allowed",{status:405});
  const url=Deno.env.get("SUPABASE_URL"), serviceKey=Deno.env.get("SUPABASE_SERVICE_ROLE_KEY"), anonKey=Deno.env.get("SUPABASE_ANON_KEY"), serviceRaw=Deno.env.get("FCM_SERVICE_ACCOUNT_JSON");
  if(!url||!serviceKey||!anonKey||!serviceRaw) return new Response("server_not_configured",{status:503});
  const auth=req.headers.get("Authorization")||"";
  if(!auth.startsWith("Bearer ")) return new Response("unauthorized",{status:401});
  const userResponse=await fetch(url+"/auth/v1/user",{headers:{apikey:anonKey,Authorization:auth}});
  if(!userResponse.ok) return new Response("unauthorized",{status:401});
  const user=await userResponse.json();
  let input:{announcement_id?:string};
  try { input=await req.json(); } catch { return new Response("invalid_json",{status:400}); }
  if(!input.announcement_id||!/^[0-9a-f-]{36}$/i.test(input.announcement_id)) return new Response("invalid_announcement_id",{status:400});
  let service:{project_id:string;client_email:string;private_key:string;token_uri?:string};
  try { service=JSON.parse(serviceRaw); } catch { return new Response("invalid_fcm_service_account",{status:503}); }
  if(!service.project_id||!service.client_email||!service.private_key) return new Response("invalid_fcm_service_account",{status:503});
  const headers={apikey:serviceKey,Authorization:"Bearer "+serviceKey,"Content-Type":"application/json"};
  const preparedResponse=await fetch(url+"/rest/v1/rpc/prepare_announcement_push",{method:"POST",headers,body:JSON.stringify({p_announcement_id:input.announcement_id,p_actor_id:user.id})});
  if(!preparedResponse.ok) return new Response("announcement_push_not_authorized_or_unavailable",{status:403});
  const prepared=await preparedResponse.json();
  if(prepared.already_dispatched) return Response.json({sent:0,failed:0,already_dispatched:true,status:prepared.status});
  const tokens:string[]=Array.isArray(prepared.tokens)?prepared.tokens:[];
  if(tokens.length===0) {
    await fetch(url+"/rest/v1/rpc/finish_announcement_push",{method:"POST",headers,body:JSON.stringify({p_announcement_id:input.announcement_id,p_sent:0,p_failed:0})});
    return Response.json({sent:0,failed:0,reason:"no_registered_devices"});
  }
  let accessToken:string;
  try { accessToken=await firebaseAccessToken(service); }
  catch {
    await fetch(url+"/rest/v1/rpc/finish_announcement_push",{method:"POST",headers,body:JSON.stringify({p_announcement_id:input.announcement_id,p_sent:0,p_failed:tokens.length})});
    return new Response("firebase_auth_failed",{status:502});
  }
  let sent=0,failed=0;
  for(let i=0;i<tokens.length;i+=20) {
    const batch=tokens.slice(i,i+20);
    const outcomes=await Promise.all(batch.map(async token=>{
      try {
        const result=await fetch("https://fcm.googleapis.com/v1/projects/"+service.project_id+"/messages:send",{method:"POST",headers:{Authorization:"Bearer "+accessToken,"Content-Type":"application/json"},body:JSON.stringify({message:{token,notification:{title:prepared.title,body:prepared.body},data:{type:"announcement",announcement_id:input.announcement_id},android:{priority:"HIGH",notification:{channel_id:"support_messages"}}}})});
        return result.ok;
      } catch { return false; }
    }));
    sent+=outcomes.filter(Boolean).length; failed+=outcomes.filter(x=>!x).length;
  }
  await fetch(url+"/rest/v1/rpc/finish_announcement_push",{method:"POST",headers,body:JSON.stringify({p_announcement_id:input.announcement_id,p_sent:sent,p_failed:failed})});
  return Response.json({sent,failed});
});