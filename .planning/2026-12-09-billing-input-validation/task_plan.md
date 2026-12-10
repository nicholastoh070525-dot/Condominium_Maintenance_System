# Task Plan: Management Billing Input Validation

## Goal
Light-mode card surfaces have stronger borders without changing dark mode, and the home drawer has role-aware Visitor Parking navigation.

## Next Step
None — leading-zero phone input is rejected and verified.

## Current Phase
Phase 30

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
- [x] Add failing validation tests
- [x] Implement rules across UI, ViewModel, and repository
- **Status:** complete

### Phase 4: Testing & Verification
- [x] Verify requirements met
- [x] Document test results
- **Status:** complete

### Phase 5: Delivery
- [x] Review outputs
- [x] Deliver to user
- **Status:** complete

### Phase 6: All-Page Refresh Discovery
- [x] Map authenticated destinations and existing refresh support
- [x] Identify resident and management data loaders
- **Status:** complete

### Phase 7: All-Page Refresh Implementation
- [x] Add failing refresh-plan tests
- [x] Add role-aware data reload coordinator
- [x] Add pull-to-refresh to pages without it
- [x] Keep refresh on the current destination
- [x] Delay due-date errors until the typed value is actually invalid
- **Status:** complete

### Phase 8: Verification
- [x] Run focused tests
- [x] Run full unit tests and debug build
- [x] Confirm no navigation is triggered by refresh
- **Status:** complete

### Phase 9: Delivery
- [x] Review diff
- [x] Report refresh behavior and verification
- **Status:** complete

### Phase 10: Due-Date Separator Generation
- [x] Add failing separator-generation tests
- [x] Auto-format typed digits as `DD/MM/YYYY`
- [x] Preserve invalid characters for validation
- [x] Run full tests and debug build
- **Status:** complete

### Phase 11: Correct Due-Date Separator Boundaries
- [x] Insert `/` immediately after the day and month
- [x] Keep cursor-aware field state
- [x] Make Backspace remove generated separators correctly
- [x] Run full tests and debug build
- **Status:** complete

### Phase 12: Manual Separators And Completed-Date Formatting
- [x] Allow users to type `/` manually
- [x] Format eight unseparated digits when complete
- [x] Preserve cursor and editing behavior
- [x] Run full tests and debug build
- **Status:** complete

### Phase 13: Card Expiry Month Validation
- [x] Add failing month `01`–`12` boundary tests
- [x] Flag invalid expiry months while typing
- [x] Keep Pay blocked for invalid expiry
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 14: Card Expiry Five-Year Range
- [x] Add failing maximum-year tests
- [x] Cap expiry at the current month plus five years
- [x] Flag out-of-range expiry while typing
- [x] Reject invalid compact month input
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 15: Card Expiry Fourth-Digit Input
- [x] Reproduce the missing final digit after the displayed slash
- [x] Store four expiry digits separately from the visual separator
- [x] Preserve caret position
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 16: Specific Expiry Month Message
- [x] Add failing exact-message test for month `13`
- [x] Show "Month cannot be greater than 12."
- [x] Preserve the five-year year-range message
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 17: Card Number Character Validation
- [x] Add failing symbol/character tests
- [x] Make card number validation digits-only
- [x] Show the card-number error while typing
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 18: Digits-Only Card Number Message
- [x] Add failing exact-message test
- [x] Show "Only digits are allowed." for non-digits
- [x] Keep the 16-digit message for incomplete numeric input
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 19: Digits-Only MM/YY And CVV Messages
- [x] Add failing exact-message checks
- [x] Show "Only digits are allowed." for invalid MM/YY characters
- [x] Show "Only digits are allowed." for invalid CVV characters
- [x] Keep length and range-specific messages
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 20: Restore Exact Three-Digit CVV
- [x] Remove the interrupted 3–4 digit test changes
- [x] Keep CVV validation at exactly three digits
- [x] Reject four or more digits
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 21: Sign-In Validation
- [x] Add failing blank-email and blank-password tests
- [x] Keep the Sign In button available
- [x] Show specific empty-field feedback after pressing Sign In
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 22: Light-Mode Card Outlines
- [x] Add theme-aware card outline tokens
- [x] Update shared card and control primitives
- [x] Update home, notification, announcement, drawer, and billing surfaces
- [x] Preserve dark-theme outline values
- **Status:** complete

### Phase 23: Drawer Visitor Navigation
- [x] Add resident Visitor Parking entry
- [x] Add management Visitor Approvals entry
- [x] Correct the resident Home shortcut destination
- [x] Run focused drawer rule tests
- **Status:** complete

### Phase 24: Verification
- [x] Run full unit tests
- [x] Build debug APK
- [x] Inspect final diff and UI tokens
- **Status:** complete

### Phase 25: Management Detail Cards
- [x] Add failing management audit-label tests
- [x] Make Pending cards open actionable details
- [x] Make Approved cards open read-only details
- [x] Add paid-bill details
- **Status:** complete

### Phase 26: Reviewer And Completer Audit
- [x] Add database audit fields
- [x] Extend Android row and domain models
- [x] Persist management reviewer/completer identity
- [x] Display reviewer/completer name and timestamp
- **Status:** complete

### Phase 27: Final Verification
- [x] Run focused audit tests
- [x] Run full tests and debug build
- [x] Review final diff and migration
- **Status:** complete

### Phase 28: Cross-Device Realtime Updates
- [x] Add failing realtime table-plan test
- [x] Install Supabase Realtime
- [x] Add authenticated subscription coordinator
- [x] Debounce database-change events into an in-place refresh
- [x] Add publication and replica-identity migration
- **Status:** complete

### Phase 29: Realtime Verification
- [x] Run focused realtime tests
- [x] Run full tests and debug build
- [x] Review migration and lifecycle cleanup
- **Status:** complete

### Phase 30: Reject Leading-Zero Phone Input
- [x] Add failing leading-zero tests
- [x] Require the first entered digit to be `1`
- [x] Remove zero normalization from final validation
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

### Phase 31: Account-Deletion Login Password
- [x] Add failing login-password validation test
- [x] Re-authenticate with the signed-in account password
- [x] Change the dialog label to Login password
- [x] Run focused tests, full tests, and debug build
- **Status:** complete

## Decisions Made
| Decision | Rationale |
|----------|-----------|
| Keep entered characters in Create Bills fields | The user wants validation feedback instead of silent input filtering. |
| Centralize validation in `BillingRules` | UI, ViewModel, and repository should enforce the same RM9999 rule. |
| Keep pull-to-refresh gesture-based | Refresh is triggered by pulling down and never by a navigation action. |
| Refresh all user-scoped data together | A new bill, booking, request, or notice should appear even when it was created outside the current page. |

## Errors Encountered
| Error | Resolution |
|-------|------------|
