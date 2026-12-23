drop function if exists public.get_visible_member_growth_badge(uuid);
create function public.get_visible_member_growth_badge(p_member_id uuid)
returns table (
  romance_badge_icon text,
  romance_badge_name text,
  equipped_character_title text,
  avatar_gender text,
  avatar_style integer
)
language sql
stable
security invoker
set search_path = ''
as $function$
  select p.romance_badge_icon, p.romance_badge_name, p.equipped_character_title,
         p.avatar_gender, p.avatar_style
  from public.profiles as p
  where p.id = p_member_id
    and p.show_growth_badge_public is true
    and p.visibility <> 'private'
  limit 1
$function$;
revoke all on function public.get_visible_member_growth_badge(uuid) from public;
revoke all on function public.get_visible_member_growth_badge(uuid) from anon;
grant execute on function public.get_visible_member_growth_badge(uuid) to authenticated;