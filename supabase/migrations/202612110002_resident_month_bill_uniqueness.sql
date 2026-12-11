alter table public.condotrack_bills
drop constraint if exists condotrack_bills_unit_month_key;

drop index if exists public.condotrack_bills_unit_month_key;
drop index if exists public.condotrack_bills_resident_month_idx;

create unique index if not exists condotrack_bills_resident_month_uidx
on public.condotrack_bills(resident_id, billing_month);
