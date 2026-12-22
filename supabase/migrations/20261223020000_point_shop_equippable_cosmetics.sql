alter table public.profiles
  add column if not exists equipped_profile_frame text not null default '',
  add column if not exists equipped_chat_theme text not null default '',
  add column if not exists equipped_profile_badge text not null default '',
  add column if not exists equipped_avatar_decor text not null default '';

create or replace function private.get_my_point_shop_inventory()
returns jsonb
language sql stable security definer set search_path=''
as $function$
  select coalesce(jsonb_agg(jsonb_build_object(
    'id',x.id,'product_key',x.product_key,'purchased_at',x.purchased_at,'consumed_at',x.consumed_at,
    'equipped',case x.product_key
      when 'rose_frame' then coalesce(p.equipped_profile_frame,'')='rose_frame'
      when 'gold_chat' then coalesce(p.equipped_chat_theme,'')='gold_chat'
      when 'star_badge' then coalesce(p.equipped_profile_badge,'')='star_badge'
      when 'garden_avatar' then coalesce(p.equipped_avatar_decor,'')='garden_avatar'
      else false end
  ) order by x.purchased_at desc),'[]'::jsonb)
  from private.point_shop_purchases x
  left join public.profiles p on p.id=x.user_id
  where x.user_id=auth.uid();
$function$;

create or replace function private.equip_point_shop_product(p_product_key text, p_equipped boolean default true)
returns jsonb
language plpgsql security definer set search_path=''
as $function$
declare v_user uuid:=auth.uid(); v_column text;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  v_column:=case p_product_key
    when 'rose_frame' then 'equipped_profile_frame'
    when 'gold_chat' then 'equipped_chat_theme'
    when 'star_badge' then 'equipped_profile_badge'
    when 'garden_avatar' then 'equipped_avatar_decor'
    else null end;
  if v_column is null then raise exception 'shop_item_not_equipable'; end if;
  if p_equipped and not exists(
    select 1 from private.point_shop_purchases
    where user_id=v_user and product_key=p_product_key and consumed_at is null
  ) then raise exception 'shop_item_not_owned'; end if;

  if p_product_key='rose_frame' then
    update public.profiles set equipped_profile_frame=case when p_equipped then p_product_key else '' end,updated_at=now() where id=v_user;
  elsif p_product_key='gold_chat' then
    update public.profiles set equipped_chat_theme=case when p_equipped then p_product_key else '' end,updated_at=now() where id=v_user;
  elsif p_product_key='star_badge' then
    update public.profiles set equipped_profile_badge=case when p_equipped then p_product_key else '' end,updated_at=now() where id=v_user;
  elsif p_product_key='garden_avatar' then
    update public.profiles set equipped_avatar_decor=case when p_equipped then p_product_key else '' end,updated_at=now() where id=v_user;
  end if;
  return jsonb_build_object('success',true,'product_key',p_product_key,'equipped',p_equipped);
end;
$function$;

create or replace function public.equip_point_shop_product(p_product_key text,p_equipped boolean default true)
returns jsonb language sql set search_path=''
as $function$ select private.equip_point_shop_product(p_product_key,p_equipped); $function$;
revoke all on function private.equip_point_shop_product(text,boolean) from public,anon;
grant execute on function private.equip_point_shop_product(text,boolean) to authenticated;
revoke all on function public.equip_point_shop_product(text,boolean) from public,anon;
grant execute on function public.equip_point_shop_product(text,boolean) to authenticated;

drop function if exists public.get_visible_member_growth_badge(uuid);
create function public.get_visible_member_growth_badge(p_member_id uuid)
returns table(
  romance_badge_icon text, romance_badge_name text, equipped_character_title text,
  avatar_gender text, avatar_style integer,
  equipped_profile_frame text,equipped_profile_badge text,equipped_avatar_decor text
)
language sql stable security definer set search_path=''
as $function$
  select p.romance_badge_icon,p.romance_badge_name,p.equipped_character_title,
         p.avatar_gender,p.avatar_style,p.equipped_profile_frame,
         p.equipped_profile_badge,p.equipped_avatar_decor
  from public.profiles p
  where p.id=p_member_id and p.show_growth_badge_public is true
    and p.visibility in ('all_members','matched_only')
  limit 1
$function$;
revoke all on function public.get_visible_member_growth_badge(uuid) from public,anon;
grant execute on function public.get_visible_member_growth_badge(uuid) to authenticated;
