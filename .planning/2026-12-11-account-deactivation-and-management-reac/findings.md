# Findings & Decisions

## Requirements
- A confirmed account deletion action deactivates the account instead of removing its data.
- A deactivated email cannot sign in and receives a clear deactivation message.
- Management can activate a deactivated account from User directory.
- Only an active management account may execute account activation.

## Research Findings
- Existing self-delete invokes `delete-account`, which permanently removes records, storage, and the Auth user.
- Existing Auth repair also uses hard deletion for confirmed orphan accounts, so that endpoint must remain available internally.
- Profiles had no account status and Auth session caching had no status field.
- User directory only displayed role and unit, with no status or activation action.

## Technical Decisions
| Decision | Rationale |
|----------|-----------|
| Use a separate `deactivate-account` Edge Function | Self-deactivation can retain data while hard-delete remains for internal repair |
| Use `activate_condotrack_account` security-definer RPC | Enforces the caller is active management and avoids exposing service credentials |
| Check status before authentication, after authentication, and during session restore | Covers online login, racing changes, and cached sessions |

## Issues Encountered
| Issue | Resolution |
|-------|------------|
| Kotlin compile initially failed on `client.postgrest` | Added the required PostgREST imports |

## Resources
- `supabase/functions/deactivate-account/index.ts`
- `supabase/migrations/202612110003_account_activation_status.sql`
- `app/src/main/java/com/example/condominium_maintenance_system/ui/useraccess/AuthViewModel.kt`
- `app/src/main/java/com/example/condominium_maintenance_system/ui/useraccess/ProfileViewModel.kt`
- `app/src/main/java/com/example/condominium_maintenance_system/ui/useraccess/menu/ManagementActivityScreens.kt`
