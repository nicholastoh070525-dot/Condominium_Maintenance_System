alter table public.condotrack_maintenance_tasks
add column if not exists booking_block_scope text not null default 'NONE',
add column if not exists facility_id uuid references public.condotrack_facilities(id) on delete set null;

alter table public.condotrack_maintenance_tasks
drop constraint if exists condotrack_maintenance_tasks_booking_block_scope_check;

alter table public.condotrack_maintenance_tasks
add constraint condotrack_maintenance_tasks_booking_block_scope_check
check (
  booking_block_scope in ('NONE', 'FACILITY', 'ALL_FACILITIES')
  and (
    booking_block_scope <> 'FACILITY'
    or facility_id is not null
  )
);

create or replace function public.prevent_maintenance_blocked_booking()
returns trigger
language plpgsql
security definer
set search_path = public, auth
as $$
begin
  if exists (
    select 1
    from public.condotrack_maintenance_tasks task
    left join public.condotrack_facilities facility
      on facility.id = task.facility_id
    where upper(regexp_replace(task.status, '[^A-Za-z_]', '', 'g'))
      in ('ASSIGNED', 'IN_PROGRESS')
      and task.scheduled_at::date = new.booking_date
      and (
        task.booking_block_scope = 'ALL_FACILITIES'
        or (
          task.booking_block_scope = 'FACILITY'
          and facility.name = new.facility
        )
      )
  ) then
    raise exception
      'This facility is unavailable because maintenance is scheduled.'
      using errcode = '23514';
  end if;

  return new;
end;
$$;

drop trigger if exists prevent_maintenance_blocked_booking
on public.condotrack_facility_bookings;

create trigger prevent_maintenance_blocked_booking
before insert or update of facility, booking_date
on public.condotrack_facility_bookings
for each row
execute function public.prevent_maintenance_blocked_booking();
