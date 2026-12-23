create table if not exists private.referral_codes (
    user_id uuid primary key references auth.users(id) on delete cascade,
    code text not null unique check (code ~ '^[A-Z0-9]{8,16}$'),
    created_at timestamptz not null default now()
);
create table if not exists private.referral_attributions (
    referred_user_id uuid primary key references auth.users(id) on delete cascade,
    referrer_user_id uuid not null references auth.users(id) on delete cascade,
    referral_code text not null,
    status text not null default 'pending' check (status in ('pending','qualified','rewarded','rejected')),
    created_at timestamptz not null default now(),
    qualified_at timestamptz,
    rewarded_at timestamptz,
    constraint referral_no_self_referral check (referred_user_id <> referrer_user_id)
);
create index if not exists referral_attributions_referrer_created_idx on private.referral_attributions(referrer_user_id, created_at desc);
alter table private.referral_codes enable row level security;
alter table private.referral_attributions enable row level security;
revoke all on private.referral_codes from anon, authenticated;
revoke all on private.referral_attributions from anon, authenticated;
create or replace function private.get_or_create_referral_code()
returns text language plpgsql security definer set search_path = ''
as $$
declare v_user_id uuid := auth.uid(); v_code text; v_attempt integer := 0;
begin
 if v_user_id is null then raise exception 'Authentication required'; end if;
 select c.code into v_code from private.referral_codes c where c.user_id = v_user_id;
 if v_code is not null then return v_code; end if;
 loop
  v_attempt := v_attempt + 1;
  v_code := upper(substr(encode(extensions.gen_random_bytes(8), 'hex'), 1, 10));
  begin
   insert into private.referral_codes(user_id, code) values (v_user_id, v_code) on conflict (user_id) do nothing;
   exit;
  exception when unique_violation then
   if v_attempt >= 5 then raise exception 'Unable to allocate referral code'; end if;
  end;
  exit when exists (select 1 from private.referral_codes c where c.user_id = v_user_id);
 end loop;
 select c.code into v_code from private.referral_codes c where c.user_id = v_user_id;
 if v_code is null then raise exception 'Unable to create referral code'; end if;
 return v_code;
end; $$;
create or replace function public.get_my_referral_code()
returns text language sql security invoker set search_path = ''
as $$ select private.get_or_create_referral_code(); $$;
revoke all on function private.get_or_create_referral_code() from public, anon;
grant execute on function private.get_or_create_referral_code() to authenticated;
revoke all on function public.get_my_referral_code() from public, anon;
grant execute on function public.get_my_referral_code() to authenticated;
create or replace function private.capture_signup_referral()
returns trigger language plpgsql security definer set search_path = ''
as $$
declare v_code text; v_referrer uuid;
begin
 v_code := upper(regexp_replace(coalesce(new.raw_user_meta_data ->> 'referral_code', ''), '[^A-Za-z0-9]', '', 'g'));
 if v_code = '' then return new; end if;
 select c.user_id into v_referrer from private.referral_codes c where c.code = v_code;
 if v_referrer is null or v_referrer = new.id then return new; end if;
 insert into private.referral_attributions(referred_user_id, referrer_user_id, referral_code)
 values (new.id, v_referrer, v_code) on conflict (referred_user_id) do nothing;
 return new;
end; $$;
revoke all on function private.capture_signup_referral() from public, anon, authenticated;
drop trigger if exists capture_signup_referral_after_auth_insert on auth.users;
create trigger capture_signup_referral_after_auth_insert after insert on auth.users
for each row execute function private.capture_signup_referral();
create or replace function private.get_referral_summary()
returns jsonb language sql security definer set search_path = ''
as $$
 select jsonb_build_object(
  'referral_code', (select c.code from private.referral_codes c where c.user_id = auth.uid()),
  'invited_count', count(a.referred_user_id),
  'qualified_count', count(a.referred_user_id) filter (where a.status in ('qualified','rewarded')),
  'rewarded_count', count(a.referred_user_id) filter (where a.status = 'rewarded')
 )
 from private.referral_attributions a where a.referrer_user_id = auth.uid();
$$;
create or replace function public.get_my_referral_summary()
returns jsonb language sql security invoker set search_path = ''
as $$ select private.get_referral_summary(); $$;
revoke all on function private.get_referral_summary() from public, anon;
grant execute on function private.get_referral_summary() to authenticated;
revoke all on function public.get_my_referral_summary() from public, anon;
grant execute on function public.get_my_referral_summary() to authenticated;
