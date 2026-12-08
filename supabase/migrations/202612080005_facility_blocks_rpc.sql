create or replace function public.get_active_facility_blocks()
returns table (
  task_id uuid,
  title text,
  booking_block_scope text,
  facility_id uuid,
  scheduled_at timestamptz
)
language sql
stable
security definer
set search_path = public, auth
as $$
  select
    task.id,
    task.title,
    task.booking_block_scope,
    task.facility_id,
    task.scheduled_at
  from public.condotrack_maintenance_tasks task
  where task.booking_block_scope in ('FACILITY', 'ALL_FACILITIES')
    and upper(regexp_replace(task.status, '[^A-Za-z_]', '', 'g'))
      in ('ASSIGNED', 'IN_PROGRESS');
$$;

revoke all on function public.get_active_facility_blocks() from public;
grant execute on function public.get_active_facility_blocks() to authenticated;
