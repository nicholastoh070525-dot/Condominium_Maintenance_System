# Progress Log

## Session: 2026-12-11

### Current Status
- **Phase:** 7 - Resident billing verification
- **Started:** 2026-12-11

### Actions Taken
- Queried the re-registered Auth user, profile, and February bill; all records exist and resolve to unit `A-11-01`.
- Verified `supabase_realtime` currently publishes zero CondoTrack tables.
- Applied the realtime publication migration and confirmed all 12 tables used by the module refresh plan are published.
- Confirmed three resident profiles map to only two unit IDs; `A-11-01` has two accounts.
- Billing currently groups recipients by `unit_id`, which explains why only two bills were issued.
- Added resident ownership to bills/payments and changed duplicate checks to use resident IDs.
- Added a duplicate-unit regression test proving three residents remain three eligible billing recipients.
- Applied the corrected migration; existing bills are assigned to Bryan and Brendan, leaving the re-registered account `A` eligible for the missing February bill.

### Test Results
| Test | Expected | Actual | Status |
|------|----------|--------|--------|
| Database recipient record | New profile and bill share the same unit | Profile and bill both use `A-11-01` | passed |
| Realtime publication | All CondoTrack module tables published | 0 tables published | failed |
| Realtime publication after migration | All CondoTrack module tables published | 12 tables published | passed |
| `gradlew testDebugUnitTest assembleDebug --no-daemon` | Realtime refresh plan and app build pass | `BUILD SUCCESSFUL`, 45 actionable tasks | passed |
| Duplicate-unit billing regression test | Three residents remain eligible by resident ID | Test passed | passed |
| Final `gradlew testDebugUnitTest assembleDebug --no-daemon` | All tests and debug build pass | `BUILD SUCCESSFUL`, 45 actionable tasks | passed |

### Errors
| Error | Resolution |
|-------|------------|
| Migration foreign key failed because `condotrack_profiles.user_id` is not unique | Target `auth.users(id)`, which uniquely identifies the resident account |
| Creating three December bills failed with `condotrack_bills_unit_month_key` | Drop the legacy unit/month constraint and enforce resident/month uniqueness |
| Notification refresh showed a socket timeout with a raw Supabase URL | Add a readable timeout message |
