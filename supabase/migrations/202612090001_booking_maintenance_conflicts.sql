drop policy if exists "Residents delete their own pending bookings"
on public.condotrack_facility_bookings;
create policy "Residents delete their own pending bookings"
on public.condotrack_facility_bookings
for delete
to authenticated
using (
  resident_id = auth.uid()
  and status = 'Pending'
);

create or replace function public.prevent_booking_conflicting_maintenance()
returns trigger
language plpgsql
security definer
set search_path = public, auth
as $$
begin
  if new.booking_block_scope = 'NONE'
    or upper(regexp_replace(new.status, '[^A-Za-z_]', '', 'g'))
      not in ('ASSIGNED', 'IN_PROGRESS')
  then
    return new;
  end if;

  if exists (
    select 1
    from public.condotrack_facility_bookings booking
    left join public.condotrack_facilities facility
      on facility.name = booking.facility
    where booking.booking_date = new.scheduled_at::date
      and booking.status in ('Pending', 'Approved')
      and (
        new.booking_block_scope = 'ALL_FACILITIES'
        or (
          new.booking_block_scope = 'FACILITY'
          and facility.id = new.facility_id
        )
      )
  ) then
    raise exception
      'Existing pending or approved bookings conflict with this maintenance block. Resolve them first.'
      using errcode = '23514';
  end if;

  return new;
end;
$$;

drop trigger if exists prevent_booking_conflicting_maintenance
on public.condotrack_maintenance_tasks;

create trigger prevent_booking_conflicting_maintenance
before insert or update of facility_id, booking_block_scope, scheduled_at, status
on public.condotrack_maintenance_tasks
for each row
execute function public.prevent_booking_conflicting_maintenance();
