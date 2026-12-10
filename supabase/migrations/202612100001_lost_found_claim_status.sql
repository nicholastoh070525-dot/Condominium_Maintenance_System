alter table public.condotrack_lost_found_items
drop constraint if exists condotrack_lost_found_items_status_check;

update public.condotrack_lost_found_items
set status = case
  when upper(trim(status)) in ('CLAIMED', 'RETURNED', 'RESOLVED') then 'CLAIMED'
  else 'UNCLAIMED'
end;

alter table public.condotrack_lost_found_items
alter column status set default 'UNCLAIMED';

alter table public.condotrack_lost_found_items
add constraint condotrack_lost_found_items_status_check
check (status in ('UNCLAIMED', 'CLAIMED'));
