create or replace function public.delete_condotrack_account_data(target_user_id uuid)
returns uuid
language plpgsql
security definer
set search_path = public
as $$
declare
  target_unit_id uuid;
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

  delete from public.condotrack_facility_blocks
  where task_id = any(task_ids);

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

  if target_unit_id is not null then
    delete from public.condotrack_payments
    where unit_id = target_unit_id;

    delete from public.condotrack_bills
    where unit_id = target_unit_id;
  end if;

  delete from public.condotrack_profiles
  where user_id = target_user_id;

  return target_unit_id;
end;
$$;

revoke all on function public.delete_condotrack_account_data(uuid) from public;
revoke all on function public.delete_condotrack_account_data(uuid) from anon, authenticated;
grant execute on function public.delete_condotrack_account_data(uuid) to service_role;
