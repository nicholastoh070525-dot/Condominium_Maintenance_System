# Findings & Decisions

## Requirements
- Create Bills amount per unit must not exceed RM9999.
- Amount and due-date fields must retain letters and symbols so users can see validation errors.
- Every authenticated page must support pull-to-refresh.
- Refresh must remain on the current page and update its displayed data.

## Research Findings
- `refreshManagementData()` is in `navigation/AppNavGraph.kt`.
- `PullRefreshContainer` is the shared Material 3 pull-to-refresh wrapper.
- `ManagementBillingScreen` currently strips non-digit characters from both Create Bills fields.
- `ManagementBillingViewModel.issueBills()` checks only that amount is positive.
- `BillingRepository.issueBills()` checks only that amount is positive.
- Existing pull-to-refresh is limited to Management Work, Booking, User Directory, Pending, and Approved.
- Resident billing has no refresh hook, so a newly issued bill remains hidden until the app reloads it.
- Resident refresh must reload profile, visitors, bookings, maintenance, Lost & Found, notifications, and resident billing.
- Management refresh must reload profile, visitors, bookings, maintenance, management billing, and notifications.

## Technical Decisions
| Decision | Rationale |
|----------|-----------|
| Put amount/date validation in `BillingRules` | Keeps behavior testable and shared by all callers. |
| Use text keyboard for both fields | Allows letters and symbols to be entered for inline validation. |
| Treat RM9999 as a maximum inclusive value | Exactly 9999 is valid; values above it are rejected. |
| Use a role-aware refresh plan | Ensures resident billing and management billing are refreshed correctly without cross-role calls. |
| Wrap remaining authenticated content once at the navigation host | Covers every data page consistently while preserving screen-local state. |
| Delay incomplete due-date errors | Avoids showing an error while a user is still typing `DD/MM/YYYY`. |

## Issues Encountered
| Issue | Resolution |
|-------|------------|

## Resources
-
