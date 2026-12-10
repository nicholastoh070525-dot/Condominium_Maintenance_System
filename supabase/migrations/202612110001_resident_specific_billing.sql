alter table public.condotrack_bills
add column if not exists resident_id uuid;

alter table public.condotrack_payments
add column if not exists resident_id uuid;

update public.condotrack_bills bill
set resident_id = (
  select profile.user_id
  from public.condotrack_profiles profile
  where profile.unit_id = bill.unit_id
    and profile.role = 'RESIDENT'
  order by profile.created_at, profile.user_id
  limit 1
)
where bill.resident_id is null;

update public.condotrack_payments payment
set resident_id = bill.resident_id
from public.condotrack_bills bill
where payment.bill_id = bill.id
  and payment.resident_id is null;

do $$
begin
  if not exists (
    select 1
    from pg_constraint
    where conname = 'condotrack_bills_resident_id_fkey'
  ) then
    alter table public.condotrack_bills
    add constraint condotrack_bills_resident_id_fkey
    foreign key (resident_id)
    references auth.users(id)
    on delete cascade;
  end if;

  if not exists (
    select 1
    from pg_constraint
    where conname = 'condotrack_payments_resident_id_fkey'
  ) then
    alter table public.condotrack_payments
    add constraint condotrack_payments_resident_id_fkey
    foreign key (resident_id)
    references auth.users(id)
    on delete cascade;
  end if;
end
$$;

create index if not exists condotrack_bills_resident_month_idx
on public.condotrack_bills(resident_id, billing_month);

create index if not exists condotrack_payments_resident_idx
on public.condotrack_payments(resident_id);

create or replace function public.delete_condotrack_account_data(target_user_id uuid)
returns text
language plpgsql
security definer
set search_path = public
as $$
declare
  target_unit_id text;
  request_ids uuid[];
  task_ids uuid[];
  item_ids uuid[];
begin
  if target_user_id is null then
    raise exception 'target_user_id is required';
  end if;

  select unit_id
  into target_unit_id
  from public.condotrack_profiles
  where user_id = target_user_id;

  select coalesce(array_agg(id), '{}'::uuid[])
  into request_ids
  from public.condotrack_maintenance_requests
  where resident_id = target_user_id;

  select coalesce(array_agg(id), '{}'::uuid[])
  into task_ids
  from public.condotrack_maintenance_tasks
  where assignee_id = target_user_id
     or request_id = any(request_ids);

  select coalesce(array_agg(id), '{}'::uuid[])
  into item_ids
  from public.condotrack_lost_found_items
  where author_id = target_user_id;

  delete from public.condotrack_maintenance_tasks
  where id = any(task_ids);

  delete from public.condotrack_maintenance_requests
  where id = any(request_ids);

  delete from public.condotrack_lost_found_comments
  where author_id = target_user_id
     or item_id = any(item_ids);

  delete from public.condotrack_lost_found_items
  where id = any(item_ids);

  delete from public.condotrack_visitor_requests
  where resident_id = target_user_id;

  delete from public.condotrack_facility_bookings
  where resident_id = target_user_id;

  delete from public.condotrack_announcement_reads
  where user_id = target_user_id;

  delete from public.condotrack_announcements
  where author_id = target_user_id;

  delete from public.condotrack_notifications
  where recipient_id = target_user_id;

  delete from public.condotrack_device_tokens
  where user_id = target_user_id;

  delete from public.condotrack_payments
  where resident_id = target_user_id
     or (resident_id is null and unit_id = target_unit_id);

  delete from public.condotrack_bills
  where resident_id = target_user_id
     or (resident_id is null and unit_id = target_unit_id);

  delete from public.condotrack_profiles
  where user_id = target_user_id;

  return target_unit_id;
end;
$$;

revoke all on function public.delete_condotrack_account_data(uuid) from public;
revoke all on function public.delete_condotrack_account_data(uuid) from anon, authenticated;
grant execute on function public.delete_condotrack_account_data(uuid) to service_role;
