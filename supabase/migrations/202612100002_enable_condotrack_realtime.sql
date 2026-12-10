do $$
declare
    target_table text;
    target_tables text[] := array[
        'condotrack_visitor_requests',
        'condotrack_facility_bookings',
        'condotrack_facilities',
        'condotrack_maintenance_requests',
        'condotrack_maintenance_tasks',
        'condotrack_bills',
        'condotrack_payments',
        'condotrack_profiles',
        'condotrack_announcements',
        'condotrack_lost_found_items',
        'condotrack_lost_found_comments',
        'condotrack_notifications'
    ];
begin
    foreach target_table in array target_tables loop
        execute format(
            'alter table public.%I replica identity full',
            target_table
        );

        if not exists (
            select 1
            from pg_publication_tables
            where pubname = 'supabase_realtime'
              and schemaname = 'public'
              and tablename = target_table
        ) then
            execute format(
                'alter publication supabase_realtime add table public.%I',
                target_table
            );
        end if;
    end loop;
end
$$;
