create or replace function public.is_condotrack_manager()
returns boolean
language sql
stable
security definer
set search_path = public, auth
as $$
  select exists (
    select 1
    from public.condotrack_profiles
    where user_id = auth.uid()
      and role = 'MANAGEMENT'
  );
$$;

revoke all on function public.is_condotrack_manager() from public;
grant execute on function public.is_condotrack_manager() to authenticated;

drop policy if exists "CondoTrack users read visible maintenance tasks"
on public.condotrack_maintenance_tasks;
create policy "CondoTrack users read visible maintenance tasks"
on public.condotrack_maintenance_tasks
for select
to authenticated
using (
  public.is_condotrack_manager()
  or unit_code = (
    select unit_code
    from public.condotrack_profiles
    where user_id = auth.uid()
  )
);

drop policy if exists "Management creates assigned maintenance tasks"
on public.condotrack_maintenance_tasks;
create policy "Management creates assigned maintenance tasks"
on public.condotrack_maintenance_tasks
for insert
to authenticated
with check (
  public.is_condotrack_manager()
  and assignee_id = auth.uid()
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
  assignee_id = auth.uid()
  and public.is_condotrack_manager()
);

drop policy if exists "Management deletes maintenance tasks"
on public.condotrack_maintenance_tasks;
create policy "Management deletes maintenance tasks"
on public.condotrack_maintenance_tasks
for delete
to authenticated
using (public.is_condotrack_manager());
