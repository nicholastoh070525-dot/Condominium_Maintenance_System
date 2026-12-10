# Task Plan: Submit-time validation for User & Access and Billing

## Goal
Make User & Access and Bills & Payment validation messages appear only after the user presses the relevant action button, while keeping submitted values intact and preventing invalid operations.

## Next Step
None. Validation reset and verification are complete.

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
- [x] Convert authentication field errors to submit-time display
- [x] Convert Create Bills validation to submit-time display
- [x] Convert card-payment field errors to submit-time display
- **Status:** complete

### Phase 4: Testing & Verification
- [x] Verify requirements met
- [x] Document test results
- **Status:** complete

### Phase 5: Delivery
- [x] Review outputs
- [x] Deliver to user
- **Status:** complete

### Phase 6: Clear Validation While Editing
- [x] Reset submit validation on every relevant field edit
- [x] Clear stale server feedback when the user edits login and registration fields
- **Status:** complete

### Phase 7: Re-verification
- [x] Re-run unit tests and debug build
- [x] Update progress and deliver the correction
- **Status:** complete

## Decisions Made
| Decision | Rationale |
|----------|-----------|
| Hide validation when the user edits after a failed submission | Prevents an old red error from remaining visible while replacement input is being entered |
| Keep action buttons enabled except while busy/loading/saving | Users must be able to press the button to reveal validation errors |
| Preserve server-side revalidation | Client button enablement must not replace repository/ViewModel validation |

## Errors Encountered
| Error | Resolution |
|-------|------------|
| Planning initializer initially could not write outside the sandbox | Re-ran with the required workspace write permission |
