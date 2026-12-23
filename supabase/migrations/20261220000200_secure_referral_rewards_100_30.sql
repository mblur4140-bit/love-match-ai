create table if not exists private.referral_reward_settings (
    singleton boolean primary key default true check (singleton),
    referrer_points integer not null default 100 check (referrer_points between 0 and 10000),
    referred_points integer not null default 30 check (referred_points between 0 and 10000),
    updated_at timestamptz not null default now()
);
insert into private.referral_reward_settings(singleton, referrer_points, referred_points)
values (true, 100, 30)
on conflict (singleton) do nothing;
alter table private.referral_reward_settings enable row level security;
revoke all on private.referral_reward_settings from public, anon, authenticated;

create or replace function private.qualify_my_referral()
returns boolean
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := auth.uid();
    v_referrer_id uuid;
    v_referrer_points integer;
    v_referred_points integer;
    v_email_confirmed_at timestamptz;
    v_updated integer;
begin
    if v_user_id is null then
        raise exception 'Authentication required';
    end if;

    select u.email_confirmed_at
      into v_email_confirmed_at
      from auth.users u
     where u.id = v_user_id;

    if v_email_confirmed_at is null then
        raise exception 'Email verification required before referral reward';
    end if;

    select a.referrer_user_id
      into v_referrer_id
      from private.referral_attributions a
     where a.referred_user_id = v_user_id
       and a.status = 'pending'
     for update;

    if v_referrer_id is null then
        return false;
    end if;

    select s.referrer_points, s.referred_points
      into v_referrer_points, v_referred_points
      from private.referral_reward_settings s
     where s.singleton = true;

    v_referrer_points := coalesce(v_referrer_points, 100);
    v_referred_points := coalesce(v_referred_points, 30);

    update private.referral_attributions
       set status = 'rewarded',
           qualified_at = coalesce(qualified_at, now()),
           rewarded_at = now()
     where referred_user_id = v_user_id
       and status = 'pending';

    get diagnostics v_updated = row_count;
    if v_updated = 0 then
        return false;
    end if;

    insert into public.point_wallets(user_id, balance)
    values (v_referrer_id, 0), (v_user_id, 0)
    on conflict (user_id) do nothing;

    update public.point_wallets
       set balance = balance + v_referrer_points,
           updated_at = now()
     where user_id = v_referrer_id;

    insert into public.point_transactions(user_id, delta, reason, idempotency_key, metadata)
    values (
        v_referrer_id,
        v_referrer_points,
        'referral_reward',
        'referral:referrer:' || v_user_id::text,
        jsonb_build_object('referred_user_id', v_user_id, 'reward_type', 'referrer')
    )
    on conflict (user_id, idempotency_key) do nothing;

    update public.point_wallets
       set balance = balance + v_referred_points,
           updated_at = now()
     where user_id = v_user_id;

    insert into public.point_transactions(user_id, delta, reason, idempotency_key, metadata)
    values (
        v_user_id,
        v_referred_points,
        'referral_welcome_reward',
        'referral:referred:' || v_user_id::text,
        jsonb_build_object('referrer_user_id', v_referrer_id, 'reward_type', 'referred')
    )
    on conflict (user_id, idempotency_key) do nothing;

    return true;
end;
$$;

revoke all on function private.qualify_my_referral() from public, anon;
grant execute on function private.qualify_my_referral() to authenticated;
revoke all on function public.qualify_my_referral() from public, anon;
grant execute on function public.qualify_my_referral() to authenticated;
