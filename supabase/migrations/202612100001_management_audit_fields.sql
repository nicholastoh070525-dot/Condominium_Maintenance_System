alter table public.condotrack_visitor_requests
    add column if not exists reviewed_by_id uuid references auth.users(id) on delete set null,
    add column if not exists reviewed_by_name text,
    add column if not exists reviewed_at timestamptz;

alter table public.condotrack_facility_bookings
    add column if not exists reviewed_by_id uuid references auth.users(id) on delete set null,
    add column if not exists reviewed_by_name text,
    add column if not exists reviewed_at timestamptz;

alter table public.condotrack_maintenance_requests
    add column if not exists completed_by_id uuid references auth.users(id) on delete set null,
    add column if not exists completed_by_name text,
    add column if not exists completed_at timestamptz;
