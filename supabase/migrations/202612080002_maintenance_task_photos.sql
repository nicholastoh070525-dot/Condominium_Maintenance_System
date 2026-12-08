alter table public.condotrack_maintenance_tasks
add column if not exists photo_urls jsonb not null default '[]'::jsonb;
