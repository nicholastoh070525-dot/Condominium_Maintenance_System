# Findings & Decisions

## Requirements
- In User & Access, login, registration, recovery, OTP, and profile actions should show validation only after the action button is pressed.
- In Bills & Payment, management bill creation should show amount, due-date, and empty-eligible-unit errors only after Review and issue is pressed.
- In resident card payment, field errors should appear only after Pay is pressed.
- Buttons should remain pressable when fields are empty or invalid so validation can be requested.

## Research Findings
- `AuthScreen.kt` computes full-name and phone errors while typing and uses phone blur to reveal validation.
- Registration already computes aggregate submit validation, but the button is not the only trigger because name and phone errors are shown live.
- OTP fields currently reveal non-digit errors while typing; they should wait for Verify code.
- `ManagementBillingScreen.kt` disables Review and issue unless the amount and due date are already valid, preventing the user from requesting validation.
- Bill amount and due date errors are computed live once input is present.
- `BillCardPaymentScreen.kt` resets `showErrors` on every edit and also reveals character/completion errors independently of the Pay button.
- The implementation now gates registration, OTP, bill creation, and card-payment field errors behind a submit/validation state.
- Action buttons now remain available so a press can reveal validation instead of being pre-disabled by invalid input.
- The submitted-state flag must be reset on every edit; otherwise values such as a previously invalid phone number keep the field styled red while the user types replacement input.

## Technical Decisions
| Decision | Rationale |
|----------|-----------|
| Use a submitted/validation-enabled boolean per form | Centralizes when field errors become visible and keeps the rule consistent across modules |
| Keep computed validation rules unchanged | Existing validation text and business constraints remain intact |

## Issues Encountered
| Issue | Resolution |
|-------|------------|
| Existing live validation used several independent mechanisms (`phoneBlurred`, `shouldShowBillDueDateError`, character checks) | Replace their display gating with submit-triggered state while retaining the underlying rules |

## Resources
- `app/src/main/java/com/example/condominium_maintenance_system/ui/useraccess/activity/AuthScreen.kt`
- `app/src/main/java/com/example/condominium_maintenance_system/ui/billing/menu/ManagementBillingScreen.kt`
- `app/src/main/java/com/example/condominium_maintenance_system/ui/billing/order/BillCardPaymentScreen.kt`
- `app/src/test/java/com/example/condominium_maintenance_system/VerificationCodeRulesTest.kt`
- `app/src/test/java/com/example/condominium_maintenance_system/BillingRulesTest.kt`
