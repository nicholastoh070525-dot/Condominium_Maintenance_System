# Task Plan: Account deactivation and management reactivation

## Goal
Replace self-service hard deletion with account deactivation, block deactivated accounts at login, and allow active management users to reactivate them.

## Next Step
None. Account deactivation, login blocking, management activation, migration, deployment, tests, and build are complete.

## Current Phase
Phase 5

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
- [x] Add account status and management activation RPC
- [x] Add deactivation Edge Function source
- [x] Block deactivated sign-in and session restore
- [x] Apply migration and deploy Edge Function
- **Status:** complete

### Phase 4: Testing & Verification
- [x] Verify account status schema and activation RPC
- [x] Verify deployed function responds
- [x] Run unit tests and debug build
- **Status:** complete

### Phase 5: Delivery
- [x] Review outputs
- [x] Deliver to user
- **Status:** complete

## Decisions Made
| Decision | Rationale |
|----------|-----------|
| Keep hard-delete code only for repairing incomplete registrations | The self-service account action must now preserve records and deactivate |
| Store status in `condotrack_profiles.account_status` | Login and management directory share one authoritative account state |
| Activate through a security-definer RPC | Prevents residents from reactivating themselves through the client |

## Errors Encountered
| Error | Resolution |
|-------|------------|
| `ProfileRepository` lacked PostgREST imports for the activation RPC | Added `postgrest` and `rpc` imports |
