-- CORE DNA reset is a repeatable consumable: each purchase creates one use.
alter table private.point_shop_purchases
  add column if not exists consumed_at timestamptz;

alter table private.point_shop_purchases drop constraint if exists point_shop_purchases_user_id_product_key_key;
create unique index if not exists point_shop_purchases_unique_non_consumable
  on private.point_shop_purchases(user_id, product_key)
  where product_key <> 'core_dna_reset';

insert into private.point_shop_products(product_key,title,description,icon,price_points,enabled,sort_order)
values (
  'core_dna_reset',
  '코어 DNA 검사 초기화권',
  '기존 코어 DNA 검사 진행 상황과 질문 기록을 초기화하고 처음부터 다시 검사할 수 있어요. 구매 후 사용해야 적용됩니다.',
  '🔄',
  1000,
  true,
  5
)
on conflict(product_key) do update
set title=excluded.title,
    description=excluded.description,
    icon=excluded.icon,
    sort_order=excluded.sort_order,
    updated_at=now();

create or replace function private.get_point_shop_catalog()
returns jsonb
language sql
stable
security definer
set search_path = ''
as $function$
  select coalesce(jsonb_agg(jsonb_build_object(
    'product_key',p.product_key,
    'title',p.title,
    'description',p.description,
    'icon',p.icon,
    'price_points',p.price_points,
    'owned',case when p.product_key='core_dna_reset' then false
      else exists(select 1 from private.point_shop_purchases x
        where x.user_id=auth.uid() and x.product_key=p.product_key) end
  ) order by p.sort_order,p.product_key),'[]'::jsonb)
  from private.point_shop_products p
  where p.enabled=true;
$function$;

create or replace function private.get_my_point_shop_inventory()
returns jsonb
language sql
stable
security definer
set search_path = ''
as $function$
  select coalesce(jsonb_agg(jsonb_build_object(
    'id',x.id,
    'product_key',x.product_key,
    'purchased_at',x.purchased_at,
    'consumed_at',x.consumed_at
  ) order by x.purchased_at desc),'[]'::jsonb)
  from private.point_shop_purchases x
  where x.user_id=auth.uid();
$function$;

create or replace function private.buy_point_shop_product(p_product_key text, p_idempotency_key text)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $function$
declare
  v_user uuid:=auth.uid();
  v_price integer;
  v_balance integer;
  v_title text;
  v_existing uuid;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  if length(coalesce(p_idempotency_key,''))<12 then raise exception 'invalid_purchase_key'; end if;
  perform pg_advisory_xact_lock(hashtextextended(v_user::text||':'||coalesce(p_product_key,''),0));

  select id into v_existing
  from private.point_shop_purchases
  where user_id=v_user and idempotency_key=p_idempotency_key;
  if v_existing is not null then
    select balance into v_balance from public.point_wallets where user_id=v_user;
    return jsonb_build_object('success',true,'already_processed',true,'balance',coalesce(v_balance,0));
  end if;

  select price_points,title into v_price,v_title
  from private.point_shop_products
  where product_key=p_product_key and enabled=true;
  if not found then raise exception 'shop_product_unavailable'; end if;

  insert into public.point_wallets(user_id,balance)
  values(v_user,0) on conflict(user_id) do nothing;
  select balance into v_balance
  from public.point_wallets where user_id=v_user for update;
  if v_balance<v_price then raise exception 'insufficient_points'; end if;

  if p_product_key <> 'core_dna_reset'
     and exists(select 1 from private.point_shop_purchases
       where user_id=v_user and product_key=p_product_key) then
    raise exception 'shop_product_already_owned';
  end if;

  update public.point_wallets
  set balance=balance-v_price,updated_at=now()
  where user_id=v_user returning balance into v_balance;

  insert into private.point_shop_purchases(user_id,product_key,price_points,idempotency_key)
  values(v_user,p_product_key,v_price,p_idempotency_key);

  insert into public.point_transactions(user_id,delta,reason,idempotency_key,metadata)
  values(v_user,-v_price,'point_shop_purchase','shop:'||p_idempotency_key,
    jsonb_build_object('product_key',p_product_key,'product_title',v_title));

  return jsonb_build_object('success',true,'balance',v_balance,'product_key',p_product_key,'title',v_title);
end;
$function$;

create or replace function private.use_core_dna_reset(p_purchase_id uuid)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $function$
declare
  v_user uuid:=auth.uid();
  v_purchase_id uuid;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  if p_purchase_id is null then raise exception 'core_dna_reset_item_not_found'; end if;

  perform pg_advisory_xact_lock(hashtextextended(v_user::text||':core_dna_reset',0));

  select id into v_purchase_id
  from private.point_shop_purchases
  where id=p_purchase_id
    and user_id=v_user
    and product_key='core_dna_reset'
    and consumed_at is null
  for update;

  if v_purchase_id is null then raise exception 'core_dna_reset_item_not_found'; end if;

  update public.profiles
  set core_assessment_level=0, updated_at=now()
  where id=v_user;

  delete from public.assessment_question_history
  where user_id=v_user and assessment_key='core_dna_v2';

  update private.point_shop_purchases
  set consumed_at=now()
  where id=v_purchase_id and user_id=v_user;

  return jsonb_build_object(
    'success',true,
    'product_key','core_dna_reset',
    'consumed_purchase_id',v_purchase_id,
    'core_assessment_level',0
  );
end;
$function$;

create or replace function public.use_core_dna_reset(p_purchase_id uuid)
returns jsonb
language sql
set search_path = ''
as $function$
  select private.use_core_dna_reset(p_purchase_id);
$function$;

revoke all on function private.use_core_dna_reset(uuid) from public, anon;
grant execute on function private.use_core_dna_reset(uuid) to authenticated;
revoke all on function public.use_core_dna_reset(uuid) from public, anon;
grant execute on function public.use_core_dna_reset(uuid) to authenticated;
