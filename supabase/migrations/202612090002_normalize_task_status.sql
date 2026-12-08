update public.condotrack_maintenance_tasks
set status = case upper(regexp_replace(status, '[^A-Za-z_]', '', 'g'))
  when 'INPROGRESS' then 'IN_PROGRESS'
  when 'COMPLETED' then 'COMPLETED'
  when 'CANCELLED' then 'CANCELLED'
  else 'ASSIGNED'
end;

alter table public.condotrack_maintenance_tasks
alter column status set default 'ASSIGNED';

alter table public.condotrack_maintenance_tasks
drop constraint if exists condotrack_maintenance_tasks_status_check;

alter table public.condotrack_maintenance_tasks
add constraint condotrack_maintenance_tasks_status_check
check (status in ('ASSIGNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'));
