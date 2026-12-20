-- Mutual matches create an empty note thread; keep it visible before the first paid message.
create or replace function private.get_my_note_threads()
returns table(
  thread_id uuid,
  partner_id uuid,
  partner_nickname text,
  last_message_at timestamptz,
  last_message_preview text,
  unread_count bigint
)
language sql
stable
security definer
set search_path = ''
as $$
  select
    t.id,
    case when t.member_one=auth.uid() then t.member_two else t.member_one end,
    coalesce(p.nickname,'LOVE MATCH 회원'),
    coalesce(latest.created_at,t.created_at),
    coalesce(left(latest.body,120),'새로운 인연이 연결되었어요. 첫 인사를 건네보세요.'),
    (select count(*) from public.notes unread
      where unread.thread_id=t.id and unread.sender_id<>auth.uid() and unread.read_at is null)
  from public.note_threads t
  join public.profiles p on p.id=case when t.member_one=auth.uid() then t.member_two else t.member_one end
  left join lateral (
    select n.created_at,n.body
    from public.notes n
    where n.thread_id=t.id
    order by n.created_at desc
    limit 1
  ) latest on true
  where auth.uid() in (t.member_one,t.member_two)
  order by coalesce(latest.created_at,t.created_at) desc
  limit 100;
$$;

revoke all on function private.get_my_note_threads() from public,anon;
grant execute on function private.get_my_note_threads() to authenticated;
