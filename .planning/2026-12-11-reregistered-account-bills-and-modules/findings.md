# Findings & Decisions

## Requirements
- A resident who deletes an account, registers again, and selects a unit must receive newly issued bills.
- Changes created by management must automatically reach the resident in Bills, Visitor, Booking, Maintenance, Lost & Found, and Notifications.

## Research Findings
- The target account `nicholastoh070525@gmail.com` has a new Auth ID `929bab44-2796-4a56-9150-169d67fb7fb0`.
- The re-registered profile is active as `RESIDENT` for unit `A-11-01`.
- A February 2027 bill exists for `A-11-01` with bill ID `a687d302-7de5-4f9b-8591-a25a4b61ae0b`.
- The resident billing query filters by the profile unit ID, so the bill should load during a normal refresh.
- `pg_publication_tables` currently returns zero rows for `supabase_realtime`, so open apps receive no live insert/update events.
- The project already contains a migration that adds all CondoTrack module tables to the realtime publication.
- Three resident profiles exist: Bryan and user A share `A-11-01`; Brendan uses `A-20-25`.
- `getBillableUnits()` collapses profiles with `associateBy { unitId }`, and bill duplicate checks use unit IDs, causing two bills for three residents.
- The preview correctly shows three recipients, but insertion still fails because `condotrack_bills_unit_month_key` enforces one bill per unit and month.
- A Supabase notification request timed out and exposed the raw request URL; timeout messages should be mapped to a concise retry message.

## Technical Decisions
| Decision | Rationale |
|----------|-----------|
| Rely on realtime publication plus the existing `RealtimeSyncRepository` refresh callback | One mechanism refreshes all module ViewModels after management changes |
| Add `resident_id` to bills and payments and use it for issuance, duplicate checks, resident reads, and payments | Preserves the unit code while giving each resident account an independent bill |

## Issues Encountered
| Issue | Resolution |
|-------|------------|
| Bills were present in PostgreSQL but did not automatically appear on the resident app | Apply the realtime publication migration |
| Multiple residents on one unit were collapsed into one bill recipient | Move ownership and duplicate checks to resident IDs |
| Preserve per-month duplicate prevention while allowing shared-unit residents | Use a unique index on `(resident_id, billing_month)` |

## Resources
- `supabase/migrations/202612100002_enable_condotrack_realtime.sql`
- `app/src/main/java/com/example/condominium_maintenance_system/data/remote/RealtimeSyncRepository.kt`
- `app/src/main/java/com/example/condominium_maintenance_system/navigation/AppNavGraph.kt`
- `app/src/main/java/com/example/condominium_maintenance_system/data/repository/BillingRepository.kt`
