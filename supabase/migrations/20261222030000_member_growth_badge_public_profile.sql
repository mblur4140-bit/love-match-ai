alter table public.profiles
  add column if not exists romance_badge_icon text not null default '',
  add column if not exists romance_badge_name text not null default '',
  add column if not exists equipped_character_title text not null default '',
  add column if not exists show_growth_badge_public boolean not null default false;

alter table public.profiles
  add constraint profiles_romance_badge_icon_length
    check (char_length(romance_badge_icon) <= 12),
  add constraint profiles_romance_badge_name_length
    check (char_length(romance_badge_name) <= 40),
  add constraint profiles_equipped_character_title_length
    check (char_length(equipped_character_title) <= 40);

comment on column public.profiles.show_growth_badge_public is
  'Explicit opt-in: allow the member growth badge and equipped title to appear on profile cards visible under the existing profile visibility policy.';

create or replace function public.get_visible_member_growth_badge(p_member_id uuid)
returns table (
  romance_badge_icon text,
  romance_badge_name text,
  equipped_character_title text
)
language sql
stable
security invoker
set search_path = ''
as $function$
  select p.romance_badge_icon, p.romance_badge_name, p.equipped_character_title
  from public.profiles as p
  where p.id = p_member_id
    and p.show_growth_badge_public is true
  limit 1
$function$;

revoke all on function public.get_visible_member_growth_badge(uuid) from public;
revoke all on function public.get_visible_member_growth_badge(uuid) from anon;
grant execute on function public.get_visible_member_growth_badge(uuid) to authenticated;
