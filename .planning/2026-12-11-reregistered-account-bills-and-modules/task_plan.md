# Task Plan: Re-registered account bills and module updates

## Goal
Ensure a re-registered resident profile is billable and receives live updates for Bills and all realtime-enabled CondoTrack modules.

## Next Step
None. Resident-specific billing, migration, tests, and build are complete.

## Current Phase
Phase 7

## Phases

### Phase 1: Requirements & Discovery
- [x] Understand user intent
- [x] Identify constraints
- [x] Document in findings.md
- **Status:** complete

### Phase 2: Planning & Structure
- [x] Define approach
- [x] Create project structure
- **Status:** complete

### Phase 3: Implementation
- [x] Apply realtime publication migration
- [x] Verify all CondoTrack module tables publish changes
- **Status:** complete

### Phase 4: Testing & Verification
- [x] Verify the re-registered account and bill records
- [x] Build and test the Android app
- [x] Document test results
- **Status:** complete

### Phase 5: Delivery
- [x] Review outputs
- [x] Deliver to user
- **Status:** complete

### Phase 6: Resident-specific billing
- [x] Add resident ownership to bills and payments
- [x] Issue one bill per resident profile instead of per unique unit
- [x] Keep resident queries and payments scoped to the signed-in account
- **Status:** complete

### Phase 7: Resident billing verification
- [x] Add tests for duplicate-unit residents
- [x] Apply the database migration and verify three eligible recipients
- [x] Run the Android test suite and debug build
- **Status:** complete

## Decisions Made
| Decision | Rationale |
|----------|-----------|
| Use the existing realtime migration instead of adding polling | It covers every module consistently and refreshes only when data changes |
| Use `resident_id` as the bill ownership key while retaining `unit_id` for display | Two residents may share a unit and each requires an independent bill |

## Errors Encountered
| Error | Resolution |
|-------|------------|
| Supabase realtime publication contained zero CondoTrack tables | Apply `202612100002_enable_condotrack_realtime.sql` |
| Three resident profiles shared only two unit IDs | Add resident-level bill and payment ownership |
| Foreign key initially targeted non-unique profile `user_id` | Reference the unique Supabase Auth user ID instead |
