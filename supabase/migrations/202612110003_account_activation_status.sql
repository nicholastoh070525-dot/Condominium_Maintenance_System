alter table public.condotrack_profiles
add column if not exists account_status text not null default 'ACTIVE',
add column if not exists deactivated_at timestamptz;

alter table public.condotrack_profiles
drop constraint if exists condotrack_profiles_account_status_check;

alter table public.condotrack_profiles
add constraint condotrack_profiles_account_status_check
check (account_status in ('ACTIVE', 'DEACTIVATED'));

create index if not exists condotrack_profiles_account_status_idx
on public.condotrack_profiles(account_status);

create or replace function public.activate_condotrack_account(target_user_id uuid)
returns void
language plpgsql
security definer
set search_path = public, auth
as $$
begin
  if target_user_id is null then
    raise exception 'target_user_id is required';
  end if;

  if not exists (
    select 1
    from public.condotrack_profiles manager
    where manager.user_id = auth.uid()
      and manager.role = 'MANAGEMENT'
      and manager.account_status = 'ACTIVE'
  ) then
    raise exception 'Only active management accounts can activate users'
      using errcode = '42501';
  end if;

  update public.condotrack_profiles
  set account_status = 'ACTIVE',
      deactivated_at = null
  where user_id = target_user_id;
end;
$$;

revoke all on function public.activate_condotrack_account(uuid) from public;
revoke all on function public.activate_condotrack_account(uuid) from anon;
grant execute on function public.activate_condotrack_account(uuid) to authenticated;
