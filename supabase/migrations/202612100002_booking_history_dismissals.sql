create table if not exists public.condotrack_booking_history_dismissals (
  booking_id uuid not null references public.condotrack_facility_bookings(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  dismissed_at timestamptz not null default now(),
  primary key (booking_id, user_id)
);

alter table public.condotrack_booking_history_dismissals enable row level security;

drop policy if exists "Users read their booking history dismissals"
on public.condotrack_booking_history_dismissals;
create policy "Users read their booking history dismissals"
on public.condotrack_booking_history_dismissals
for select
to authenticated
using (user_id = auth.uid());

drop policy if exists "Users dismiss their own booking history"
on public.condotrack_booking_history_dismissals;
create policy "Users dismiss their own booking history"
on public.condotrack_booking_history_dismissals
for insert
to authenticated
with check (user_id = auth.uid());

drop policy if exists "Users restore their own booking history"
on public.condotrack_booking_history_dismissals;
create policy "Users restore their own booking history"
on public.condotrack_booking_history_dismissals
for delete
to authenticated
using (user_id = auth.uid());

grant select, insert, delete
on public.condotrack_booking_history_dismissals
to authenticated;
