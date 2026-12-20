-- Align note and chat replies with the agreed point-based policy.
-- Every message costs points; there are no daily free-send or free-reply quotas.
create or replace function public.send_note(
  p_recipient_id uuid,
  p_body text,
  p_note_type text default 'standard',
  p_idempotency_key text default null
)
returns table(note_id uuid, thread_id uuid, charged_points integer, wallet_balance integer, free_quota_used boolean)
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_sender uuid := auth.uid();
  v_a uuid;
  v_b uuid;
  v_thread uuid;
  v_existing boolean;
  v_charge integer;
  v_balance integer;
  v_note_id uuid;
  v_key text := nullif(btrim(p_idempotency_key), '');
begin
  if v_sender is null then raise exception 'authentication_required'; end if;
  if p_recipient_id is null or p_recipient_id = v_sender then raise exception 'invalid_recipient'; end if;
  if length(btrim(coalesce(p_body, ''))) not between 1 and 1000 then raise exception 'invalid_note_body'; end if;
  if coalesce(p_note_type, 'standard') not in ('standard', 'heart', 'special') then raise exception 'invalid_note_type'; end if;
  if v_key is null or length(v_key) < 8 then raise exception 'idempotency_key_required'; end if;

  select n.id, n.thread_id into v_note_id, v_thread
    from public.notes n where n.sender_id = v_sender and n.idempotency_key = v_key;
  if v_note_id is not null then
    select balance into v_balance from public.point_wallets where user_id = v_sender;
    select coalesce(-delta, 0)::integer into v_charge
      from public.point_transactions
     where user_id = v_sender and idempotency_key = 'note:' || v_key;
    return query select v_note_id, v_thread, greatest(0, coalesce(v_charge, 0)),
                        coalesce(v_balance, 0), false;
    return;
  end if;

  if exists (select 1 from public.user_blocks b
      where (b.blocker_id = v_sender and b.blocked_id = p_recipient_id)
         or (b.blocker_id = p_recipient_id and b.blocked_id = v_sender)) then
    raise exception 'member_blocked';
  end if;
  if not public.can_view_profile(p_recipient_id) then raise exception 'profile_not_visible'; end if;
  if not exists (select 1 from public.profiles p where p.id = p_recipient_id and p.allow_messages) then
    raise exception 'recipient_not_accepting_messages';
  end if;

  v_a := least(v_sender, p_recipient_id);
  v_b := greatest(v_sender, p_recipient_id);
  perform pg_advisory_xact_lock(hashtextextended(v_a::text || ':' || v_b::text, 1));
  if not exists (
    select 1
      from public.profiles viewer
      join public.compatibility_scores score
        on score.viewer_id = viewer.id and score.profile_id = p_recipient_id
     where viewer.id = v_sender
       and score.similarity_percent >= viewer.minimum_match_percent
  ) then
    raise exception 'below_match_threshold';
  end if;

  select t.id into v_thread from public.note_threads t
    where t.member_one = v_a and t.member_two = v_b for update;
  v_existing := v_thread is not null;

  if not v_existing then
    insert into public.note_threads(member_one, member_two)
      values (v_a, v_b) returning id into v_thread;
  end if;

  v_charge := case coalesce(p_note_type, 'standard')
    when 'heart' then 30
    when 'special' then 100
    else 50
  end;

  insert into public.point_wallets(user_id, balance) values (v_sender, 0)
    on conflict (user_id) do nothing;
  select balance into v_balance from public.point_wallets where user_id = v_sender for update;
  if v_balance < v_charge then raise exception 'insufficient_points'; end if;

  update public.point_wallets set balance = balance - v_charge, updated_at = now()
    where user_id = v_sender returning balance into v_balance;
  insert into public.point_transactions(user_id, delta, reason, idempotency_key, metadata)
    values (v_sender, -v_charge, case when v_existing then 'note_reply' else 'new_note' end,
      'note:' || v_key, jsonb_build_object('recipient_id', p_recipient_id, 'note_type', p_note_type));

  insert into public.notes(thread_id, sender_id, body, note_type, idempotency_key)
    values (v_thread, v_sender, btrim(p_body), coalesce(p_note_type, 'standard'), v_key)
    returning id into v_note_id;
  update public.note_threads set last_message_at = now() where id = v_thread;
  return query select v_note_id, v_thread, v_charge, coalesce(v_balance, 0), false;
end;
$$;

revoke all on function public.send_note(uuid, text, text, text) from public, anon;
grant execute on function public.send_note(uuid, text, text, text) to authenticated;
