alter table public.condotrack_maintenance_tasks
add column if not exists vendor_name text;

drop policy if exists "Management creates assigned maintenance tasks"
on public.condotrack_maintenance_tasks;
create policy "Management creates assigned maintenance tasks"
on public.condotrack_maintenance_tasks
for insert
to authenticated
with check (
  public.is_condotrack_manager()
  and exists (
    select 1
    from public.condotrack_profiles assignee
    where assignee.user_id = assignee_id
      and assignee.role = 'MANAGEMENT'
  )
);

drop policy if exists "Assigned management updates maintenance tasks"
on public.condotrack_maintenance_tasks;
create policy "Assigned management updates maintenance tasks"
on public.condotrack_maintenance_tasks
for update
to authenticated
using (
  assignee_id = auth.uid()
  and public.is_condotrack_manager()
)
with check (
  public.is_condotrack_manager()
  and exists (
    select 1
    from public.condotrack_profiles assignee
    where assignee.user_id = assignee_id
      and assignee.role = 'MANAGEMENT'
  )
);
