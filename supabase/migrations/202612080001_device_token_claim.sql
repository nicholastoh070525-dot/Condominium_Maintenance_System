create or replace function public.claim_condotrack_device_token(p_token text)
returns void
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  current_user_id uuid := auth.uid();
begin
  if current_user_id is null then
    raise exception 'Authentication is required.';
  end if;

  if p_token is null or length(trim(p_token)) = 0 then
    raise exception 'A device token is required.';
  end if;

  insert into public.condotrack_device_tokens (user_id, token, platform)
  values (current_user_id, trim(p_token), 'android')
  on conflict (token) do update
  set
    user_id = excluded.user_id,
    platform = excluded.platform,
    updated_at = now();
end;
$$;

revoke all on function public.claim_condotrack_device_token(text) from public;
grant execute on function public.claim_condotrack_device_token(text) to authenticated;
