alter table public.condotrack_visitor_requests
    add column if not exists vehicle_type text;

update public.condotrack_visitor_requests
set vehicle_type = 'Not specified'
where vehicle_type is null or btrim(vehicle_type) = '';

alter table public.condotrack_visitor_requests
    alter column vehicle_type set default 'Not specified',
    alter column vehicle_type set not null;

do $$
begin
    if not exists (
        select 1
        from pg_constraint
        where conname = 'condotrack_visitor_requests_vehicle_type_length'
          and conrelid = 'public.condotrack_visitor_requests'::regclass
    ) then
        alter table public.condotrack_visitor_requests
            add constraint condotrack_visitor_requests_vehicle_type_length
            check (char_length(btrim(vehicle_type)) between 1 and 40);
    end if;
end $$;
