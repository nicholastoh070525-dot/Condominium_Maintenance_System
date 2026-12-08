# CondoTrack Modular Package Restructure Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Reorganize CondoTrack's presentation code into six feature packages modeled after SharePlate's `ui/buyer`, `ui/seller`, and `ui/NGO` layout, without changing app behavior or the Supabase schema.

**Architecture:** Keep CondoTrack as one Gradle application module. Put each business feature under `com.example.condominium_maintenance_system.ui.<feature>`, with `home`, `menu`, `navigation`, and `order` subpackages; keep module-level ViewModels at the feature root. Keep shared shell, components, themes, navigation state, repositories, and notification services outside feature packages.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Android Gradle Plugin, Supabase, Firebase Messaging, JUnit.

**Spec:** This chat request and the reference structures in `C:\AndroidProject\SharePlate\app\src\main\java\com\example\shareplate\ui\buyer`, `ui\seller`, and `ui\NGO`.

## Global Constraints

- Keep one Android application module, `:app`; do not introduce Gradle feature modules.
- Preserve `applicationId`, namespace, `MainActivity`, navigation behavior, UI copy, Supabase behavior, and notification behavior.
- Keep `data/` and `notifications/` as shared infrastructure packages.
- Use `git mv` for whole-file moves and preserve Git history where possible.
- Do not leave duplicate old and new copies of a screen.
- Public composable names may remain unchanged to minimize risk; package names and file locations are the primary change.
- Use lower-case ASCII package names: `useraccess`, `maintenance`, `booking`, `lostfound`, `announcements`, and `billing`.
- `home` owns a module's primary landing screen.
- `menu` owns module menu destinations, secondary screens, lists, reusable cards, and action dialogs.
- `navigation` owns module route constants, destination groups, tabs, and module-specific navigation helpers.
- `order` owns multi-step workflows, submission flows, checkout/payment flows, and transaction/state holders.
- `notification` may be added inside a feature when notification history or notification-specific screens belong to that feature.
- Update imports and package declarations after every file move before running compilation.
- Run tests and a debug build after each task; do not defer all verification to the final task.

## Proposed Target Structure

```text
com.example.condominium_maintenance_system/
├── MainActivity.kt
├── data/
├── notifications/
└── ui/
    ├── app/
    │   └── CondoTrackApp.kt
    ├── components/
    ├── model/
    ├── navigation/
    │   ├── AppNavigationState.kt
    │   └── CondoBottomBar.kt
    ├── theme/
    ├── home/
    │   └── HomeScreen.kt
    ├── useraccess/
    │   ├── activity/
    │   ├── home/
    │   ├── menu/
    │   ├── navigation/
    │   ├── order/
    │   ├── AuthViewModel.kt
    │   ├── ProfileViewModel.kt
    │   └── VisitorViewModel.kt
    ├── maintenance/
    │   ├── home/
    │   ├── menu/
    │   ├── navigation/
    │   ├── order/
    │   └── MaintenanceViewModel.kt
    ├── booking/
    │   ├── home/
    │   ├── menu/
    │   ├── navigation/
    │   ├── order/
    │   ├── BookingDates.kt
    │   └── BookingViewModel.kt
    ├── lostfound/
    │   ├── home/
    │   ├── menu/
    │   ├── navigation/
    │   ├── order/
    │   └── LostFoundViewModel.kt
    ├── announcements/
    │   ├── home/
    │   ├── menu/
    │   ├── navigation/
    │   ├── notification/
    │   ├── order/
    │   └── NotificationViewModel.kt
    └── billing/
        ├── home/
        ├── menu/
        ├── navigation/
        ├── order/
        ├── BillingViewModel.kt
        └── ManagementBillingViewModel.kt
```

## File Mapping

### Shared shell and infrastructure

- `ui/CondoTrackApp.kt` → `ui/app/CondoTrackApp.kt`
- Bottom navigation extracted from `ui/CondoTrackApp.kt` → `ui/navigation/CondoBottomBar.kt`
- `ui/CondoCareModels.kt` → `ui/model/CondoTrackModels.kt` initially; later split module-specific models only if required.
- `ui/screens/common/ScreenComponents.kt` → `ui/components/ScreenComponents.kt`
- `ui/screens/home/HomeScreen.kt` → `ui/home/HomeScreen.kt`
- Keep `ui/navigation/AppNavigationState.kt`, `ui/components/`, and `ui/theme/` shared.

### User and access

- `ui/screens/auth/AuthScreen.kt` → `ui/useraccess/activity/AuthScreen.kt`
- `ui/screens/account/AccountScreen.kt` → `ui/useraccess/home/AccountScreen.kt`
- Extract `EditProfileScreen` and profile editing helpers → `ui/useraccess/menu/EditProfileScreen.kt`
- `ui/screens/settings/SettingsScreen.kt` → `ui/useraccess/menu/SettingsScreen.kt`
- `ui/settings/AppSettingsStore.kt` → `ui/useraccess/menu/AppSettingsStore.kt`
- `ui/screens/account/ManagementActivityScreens.kt` → `ui/useraccess/menu/ManagementActivityScreens.kt`
- `ui/screens/account/AddVisitorScreen.kt` → `ui/useraccess/order/AddVisitorScreen.kt`
- `ui/screens/account/VisitorParkingScreen.kt` → `ui/useraccess/order/VisitorParkingScreen.kt`
- `ui/screens/account/VisitorDetailScreen.kt` → `ui/useraccess/order/VisitorDetailScreen.kt`
- `ui/screens/account/TimeInputVisualTransformation.kt` → `ui/useraccess/order/TimeInputVisualTransformation.kt`
- Add `ui/useraccess/navigation/UserAccessNavigation.kt`.
- Move `AuthViewModel.kt`, `ProfileViewModel.kt`, and `VisitorViewModel.kt` to `ui/useraccess/`.

### Condominium maintenance

- `ui/screens/requests/RequestsScreen.kt` → `ui/maintenance/home/MaintenanceHomeScreen.kt`
- `ui/screens/requests/NewRequestScreen.kt` → `ui/maintenance/order/NewRequestScreen.kt`
- Extract request cards, task cards, timeline, and calendar views from `RequestsScreen.kt` → `ui/maintenance/menu/MaintenanceComponents.kt`.
- Extract assignment, completion, deletion, task creation, and detail dialogs → `ui/maintenance/menu/MaintenanceDialogs.kt`.
- Add `ui/maintenance/navigation/MaintenanceNavigation.kt`.
- Move `MaintenanceViewModel.kt` to `ui/maintenance/`.

### Facility booking

- `ui/screens/booking/BookingScreen.kt` → `ui/booking/home/BookingHomeScreen.kt`
- Extract booking detail/calendar/time-selection dialogs → `ui/booking/order/BookingFlowComponents.kt`.
- Extract facility management rows/dialogs and shared booking cards → `ui/booking/menu/BookingMenuComponents.kt`.
- Add `ui/booking/navigation/BookingNavigation.kt`.
- Move `ui/BookingDates.kt` and `BookingViewModel.kt` to `ui/booking/`.

### Lost and found

- `ui/screens/community/CommunityScreen.kt` → `ui/lostfound/home/LostFoundHomeScreen.kt`
- Extract post/comment cards and list components → `ui/lostfound/menu/LostFoundComponents.kt`.
- Extract new-post and resolution workflows → `ui/lostfound/order/LostFoundFlow.kt`.
- Add `ui/lostfound/navigation/LostFoundNavigation.kt`.
- Move `LostFoundViewModel.kt` to `ui/lostfound/`.

### Announcement and notification

- `ui/screens/announcements/AnnouncementsScreen.kt` → `ui/announcements/home/AnnouncementsHomeScreen.kt`
- Extract announcement cards and list components → `ui/announcements/menu/AnnouncementComponents.kt`.
- Extract composer and detail workflows → `ui/announcements/order/AnnouncementFlow.kt`.
- `ui/screens/notifications/NotificationHistoryScreen.kt` → `ui/announcements/notification/NotificationHistoryScreen.kt`
- Add `ui/announcements/navigation/AnnouncementNavigation.kt`.
- Move `NotificationViewModel.kt` to `ui/announcements/`.

### Bills and payment

- `ui/screens/billing/BillingScreen.kt` → `ui/billing/home/BillingScreen.kt`
- `ui/screens/billing/ManagementBillingScreen.kt` → `ui/billing/menu/ManagementBillingScreen.kt`
- Move `CreateBillsScreen` out of `ManagementBillingScreen.kt` → `ui/billing/menu/CreateBillsScreen.kt`.
- `BillCheckoutScreen.kt`, `BillCardPaymentScreen.kt`, `PaymentReviewScreen.kt`, and `PaymentReceiptScreen.kt` → `ui/billing/order/`.
- Add `ui/billing/navigation/BillingNavigation.kt`.
- Move `BillingViewModel.kt` and `ManagementBillingViewModel.kt` to `ui/billing/`.

## Review Focus

- Back navigation and receipt return targets can change accidentally after moving route branches or module navigation files.
- `private` helpers can stop compiling when split across files; helpers must remain private when local or become `internal` only when reused within the same app module.
- Pending/approved management screens depend on visitor, booking, maintenance, and billing state; callbacks must remain injected from the central app shell.
- Notification routes depend on the global `AppDestination`; moving destination declarations or changing package imports can break notification deep links.
- Card-payment input, payment-once guarding, and checkout/receipt behavior must remain unchanged during file moves.

---

### Task 1: Establish the layout guard and baseline

**Files:**
- Create: `tools/verify_module_packages.ps1`
- Read: all files under `app/src/main/java/com/example/condominium_maintenance_system`

**Interfaces:**
- Consumes: existing `:app` Gradle project.
- Produces: `tools/verify_module_packages.ps1 -Module <name>` for structural checks.

- [ ] **Step 1: Create a package-layout script**

The script accepts one of `useraccess`, `maintenance`, `booking`, `lostfound`, `announcements`, or `billing`. It checks that the selected module has `home`, `menu`, `navigation`, and `order` directories and that no old screen directory for that module remains.

- [ ] **Step 2: Verify the current baseline**

Run: `.\gradlew.bat testDebugUnitTest`

Expected: PASS before source movement.

Run: `.\gradlew.bat assembleDebug`

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 3: Commit the guard**

Run: `git add tools/verify_module_packages.ps1 && git commit -m "chore: add module package layout guard"`

### Task 2: Move the shared application shell

**Files:**
- Move: `ui/CondoTrackApp.kt` → `ui/app/CondoTrackApp.kt`
- Move: `ui/CondoCareModels.kt` → `ui/model/CondoTrackModels.kt`
- Move: `ui/screens/common/ScreenComponents.kt` → `ui/components/ScreenComponents.kt`
- Move: `ui/screens/home/HomeScreen.kt` → `ui/home/HomeScreen.kt`
- Create: `ui/navigation/CondoBottomBar.kt`
- Modify: imports in all Compose files

**Interfaces:**
- Consumes: `AppDestination`, `UserRole`, and `AppNavigationState`.
- Produces: shared `CondoTrackApp`, `CondoBottomBar`, app model package, and shared screen components.

- [ ] **Step 1: Add expected import checks**

Add assertions to the layout script that no source imports `ui.screens.common` or `ui.screens.home`.

- [ ] **Step 2: Run the check and confirm failure**

Run: `powershell -ExecutionPolicy Bypass -File tools/verify_module_packages.ps1 -Module shared`

Expected: FAIL because the old paths still exist.

- [ ] **Step 3: Move the shell files and extract the bottom bar**

Use `git mv`, update package declarations, and move `CondoBottomNavigation` into `CondoBottomBar`. Rename only the file; keep the composable behavior unchanged.

- [ ] **Step 4: Resolve imports**

Use IDE move/refactor where possible, then run:

`rg -n "ui\.screens\.common|ui\.screens\.home|ui\.CondoCareModels" app/src/main/java`

Expected: no matches.

- [ ] **Step 5: Run tests and build**

Run: `.\gradlew.bat testDebugUnitTest`

Expected: PASS.

Run: `.\gradlew.bat assembleDebug`

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 6: Commit**

Run: `git add -A && git commit -m "refactor: move shared app shell into packages"`

### Task 3: Move user and access into `ui/useraccess`

**Files:**
- Create: `ui/useraccess/activity/AuthScreen.kt`
- Create: `ui/useraccess/home/AccountScreen.kt`
- Create: `ui/useraccess/menu/EditProfileScreen.kt`
- Create: `ui/useraccess/menu/SettingsScreen.kt`
- Create: `ui/useraccess/menu/ManagementActivityScreens.kt`
- Create: `ui/useraccess/order/AddVisitorScreen.kt`
- Create: `ui/useraccess/order/VisitorParkingScreen.kt`
- Create: `ui/useraccess/order/VisitorDetailScreen.kt`
- Create: `ui/useraccess/order/TimeInputVisualTransformation.kt`
- Create: `ui/useraccess/navigation/UserAccessNavigation.kt`
- Move: `AuthViewModel.kt`, `ProfileViewModel.kt`, and `VisitorViewModel.kt` to `ui/useraccess/`

**Interfaces:**
- Consumes: profile callbacks, visitor callbacks, and `AppDestination`.
- Produces: user-access screens and ViewModels under one feature package.

- [ ] **Step 1: Add the user-access expectation to the layout guard**

Run: `powershell -ExecutionPolicy Bypass -File tools/verify_module_packages.ps1 -Module useraccess`

Expected: FAIL because `ui/useraccess` and its subpackages do not exist.

- [ ] **Step 2: Move visitor and authentication files**

Use `git mv`; update package declarations and imports.

- [ ] **Step 3: Split `AccountScreen.kt`**

Keep the main `AccountScreen` in `home`. Extract `EditProfileScreen` and the profile-edit helpers into `menu`. Do not change composable signatures or callbacks.

- [ ] **Step 4: Add user-access navigation metadata**

`UserAccessNavigation.kt` must expose the destinations `ACCESS`, `VISITOR_PARKING`, `ADD_VISITOR`, `VISITOR_DETAIL`, `SETTINGS`, `EDIT_PROFILE`, `USER_DIRECTORY`, `PENDING_ACTIONS`, and `APPROVED_OUTCOMES`. It must not take over central routing.

- [ ] **Step 5: Run the layout guard and compilation**

Run the guard; expected PASS.

Run: `.\gradlew.bat testDebugUnitTest`

Expected: PASS, including visitor date/history and profile tests.

Run: `.\gradlew.bat assembleDebug`

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 6: Smoke-test user access**

Verify sign-in, profile, edit profile, settings, visitor add, active visitor, visitor history, visitor detail, and back navigation.

- [ ] **Step 7: Commit**

Run: `git add -A && git commit -m "refactor: organize user access module"`

### Task 4: Move maintenance into `ui/maintenance`

**Files:**
- Move: `requests/RequestsScreen.kt` → `ui/maintenance/home/MaintenanceHomeScreen.kt`
- Move: `requests/NewRequestScreen.kt` → `ui/maintenance/order/NewRequestScreen.kt`
- Create: `ui/maintenance/menu/MaintenanceComponents.kt`
- Create: `ui/maintenance/menu/MaintenanceDialogs.kt`
- Create: `ui/maintenance/navigation/MaintenanceNavigation.kt`
- Move: `MaintenanceViewModel.kt` → `ui/maintenance/MaintenanceViewModel.kt`

**Interfaces:**
- Consumes: maintenance request/task callbacks from `CondoTrackApp`.
- Produces: maintenance home, request submission order flow, menu components, and route metadata.

- [ ] **Step 1: Add the maintenance layout expectation and verify failure**

Run the module guard for `maintenance`; expected FAIL.

- [ ] **Step 2: Move the primary and submission screens**

Move `RequestsScreen` to `home` and `NewRequestScreen` to `order`; update imports.

- [ ] **Step 3: Extract reusable menu content**

Move request/task cards, timeline, calendar, and management dialogs into the two menu files. Change only visibility from `private` to `internal` where cross-file access is required.

- [ ] **Step 4: Add maintenance navigation metadata**

Expose `MAINTENANCE` and `NEW_REQUEST`; keep the route branches in `CondoTrackApp`.

- [ ] **Step 5: Run the module guard**

Expected: PASS with no file under `ui/screens/requests`.

- [ ] **Step 6: Run tests, build, and smoke-test**

Run: `.\gradlew.bat testDebugUnitTest`

Expected: maintenance rule and overview tests pass.

Run: `.\gradlew.bat assembleDebug`

Expected: `BUILD SUCCESSFUL`.

Verify request creation, photo upload, assignment, completion, deletion, and back navigation.

- [ ] **Step 7: Commit**

Run: `git add -A && git commit -m "refactor: organize condominium maintenance module"`

### Task 5: Move facility booking into `ui/booking`

**Files:**
- Move: `booking/BookingScreen.kt` → `ui/booking/home/BookingHomeScreen.kt`
- Create: `ui/booking/menu/BookingMenuComponents.kt`
- Create: `ui/booking/order/BookingFlowComponents.kt`
- Create: `ui/booking/navigation/BookingNavigation.kt`
- Move: `ui/BookingDates.kt` → `ui/booking/BookingDates.kt`
- Move: `BookingViewModel.kt` → `ui/booking/BookingViewModel.kt`

**Interfaces:**
- Consumes: facility and booking callbacks from the central app.
- Produces: booking home, facility menu components, booking workflow components, and route metadata.

- [ ] **Step 1: Add the booking layout expectation and verify failure**

Run the module guard for `booking`; expected FAIL.

- [ ] **Step 2: Move the main booking screen**

Use `git mv` and update imports without changing state or callbacks.

- [ ] **Step 3: Extract menu and order components**

Keep schedule/date/time selection with `order`; keep facility management and shared list UI with `menu`.

- [ ] **Step 4: Add booking navigation metadata**

Expose only `BOOKINGS`.

- [ ] **Step 5: Run the module guard**

Expected: PASS with no file under `ui/screens/booking`.

- [ ] **Step 6: Run tests, build, and smoke-test**

Run: `.\gradlew.bat testDebugUnitTest`

Expected: booking/date tests pass.

Run: `.\gradlew.bat assembleDebug`

Expected: `BUILD SUCCESSFUL`.

Verify resident booking, management approval/rejection, facility add/delete, calendar navigation, and back behavior.

- [ ] **Step 7: Commit**

Run: `git add -A && git commit -m "refactor: organize facility booking module"`

### Task 6: Move lost and found into `ui/lostfound`

**Files:**
- Move: `community/CommunityScreen.kt` → `ui/lostfound/home/LostFoundHomeScreen.kt`
- Create: `ui/lostfound/menu/LostFoundComponents.kt`
- Create: `ui/lostfound/order/LostFoundFlow.kt`
- Create: `ui/lostfound/navigation/LostFoundNavigation.kt`
- Move: `LostFoundViewModel.kt` → `ui/lostfound/LostFoundViewModel.kt`

**Interfaces:**
- Consumes: post, resolve, and comment callbacks from `CondoTrackApp`.
- Produces: lost-and-found home, reusable post/comment components, and post/resolve workflows.

- [ ] **Step 1: Add the lost-and-found layout expectation and verify failure**

Run the module guard for `lostfound`; expected FAIL.

- [ ] **Step 2: Move the home screen**

Use `git mv` and update imports.

- [ ] **Step 3: Extract menu and order content**

Keep post/comment cards in `menu`; keep new-post, resolve, and delete flows in `order`.

- [ ] **Step 4: Add lost-and-found navigation metadata**

Expose only `LOST_FOUND`.

- [ ] **Step 5: Run the module guard**

Expected: PASS with no file under `ui/screens/community`.

- [ ] **Step 6: Run tests, build, and smoke-test**

Run: `.\gradlew.bat testDebugUnitTest`

Expected: PASS.

Run: `.\gradlew.bat assembleDebug`

Expected: `BUILD SUCCESSFUL`.

Verify create post, comments, resolve, delete permissions, and back behavior.

- [ ] **Step 7: Commit**

Run: `git add -A && git commit -m "refactor: organize lost and found module"`

### Task 7: Move announcements and notifications into `ui/announcements`

**Files:**
- Move: `announcements/AnnouncementsScreen.kt` → `ui/announcements/home/AnnouncementsHomeScreen.kt`
- Create: `ui/announcements/menu/AnnouncementComponents.kt`
- Create: `ui/announcements/order/AnnouncementFlow.kt`
- Move: `notifications/NotificationHistoryScreen.kt` → `ui/announcements/notification/NotificationHistoryScreen.kt`
- Create: `ui/announcements/navigation/AnnouncementNavigation.kt`
- Move: `NotificationViewModel.kt` → `ui/announcements/NotificationViewModel.kt`

**Interfaces:**
- Consumes: announcement CRUD and notification callbacks from `CondoTrackApp`.
- Produces: announcement home, notification history, reusable announcement components, and publishing workflows.

- [ ] **Step 1: Add the announcement layout expectation and verify failure**

Run the module guard for `announcements`; expected FAIL.

- [ ] **Step 2: Move the home and notification screens**

Use `git mv`; update imports.

- [ ] **Step 3: Extract components and workflows**

Keep list/cards in `menu`; keep composer, publish, and detail actions in `order`.

- [ ] **Step 4: Add announcement navigation metadata**

Expose `ANNOUNCEMENTS` and `NOTIFICATIONS`.

- [ ] **Step 5: Run the module guard**

Expected: PASS with no files under `ui/screens/announcements` or `ui/screens/notifications`.

- [ ] **Step 6: Run tests, build, and smoke-test**

Run: `.\gradlew.bat testDebugUnitTest`

Expected: PASS.

Run: `.\gradlew.bat assembleDebug`

Expected: `BUILD SUCCESSFUL`.

Verify announcement publishing/deletion, notification history, mark-read, clear notifications, and notification deep-link routing.

- [ ] **Step 7: Commit**

Run: `git add -A && git commit -m "refactor: organize announcement and notification module"`

### Task 8: Move bills and payments into `ui/billing`

**Files:**
- Move: `billing/BillingScreen.kt` → `ui/billing/home/BillingScreen.kt`
- Move: `billing/ManagementBillingScreen.kt` → `ui/billing/menu/ManagementBillingScreen.kt`
- Extract: `CreateBillsScreen` → `ui/billing/menu/CreateBillsScreen.kt`
- Move: `BillCheckoutScreen.kt`, `BillCardPaymentScreen.kt`, `PaymentReviewScreen.kt`, `PaymentReceiptScreen.kt` → `ui/billing/order/`
- Create: `ui/billing/navigation/BillingNavigation.kt`
- Move: `BillingViewModel.kt` and `ManagementBillingViewModel.kt` → `ui/billing/`

**Interfaces:**
- Consumes: resident payment callbacks, management bill callbacks, and global `AppDestination`.
- Produces: resident billing home, management billing menu, checkout/payment order flow, and route metadata.

- [ ] **Step 1: Add the billing layout expectation and verify failure**

Run the module guard for `billing`; expected FAIL.

- [ ] **Step 2: Move resident and management billing screens**

Use `git mv`; split `CreateBillsScreen` into its own menu file.

- [ ] **Step 3: Move checkout and payment order screens**

Update imports but preserve the current `BILL_CHECKOUT`, `BILL_CARD_PAYMENT`, `BILL_PAYMENT_REVIEW`, and `BILL_RECEIPT` transitions.

- [ ] **Step 4: Add billing navigation metadata**

Expose all billing destinations as a set used by the central router and layout checks.

- [ ] **Step 5: Run the module guard**

Expected: PASS with no files under `ui/screens/billing`.

- [ ] **Step 6: Run tests, build, and smoke-test**

Run: `.\gradlew.bat testDebugUnitTest`

Expected: billing, card-input, and navigation tests pass.

Run: `.\gradlew.bat assembleDebug`

Expected: `BUILD SUCCESSFUL`.

Verify resident bill selection, DuitNow review flow, simulated card flow, receipt back to bills, management bill creation/deletion, and duplicate-payment protection.

- [ ] **Step 7: Commit**

Run: `git add -A && git commit -m "refactor: organize bills and payment module"`

### Task 9: Final cleanup and regression verification

**Files:**
- Delete: empty legacy packages under `ui/screens/`
- Modify: `ui/app/CondoTrackApp.kt` imports
- Modify: test imports where package paths changed

**Interfaces:**
- Consumes: all feature packages from Tasks 3-8.
- Produces: final package layout with no duplicate screen locations.

- [ ] **Step 1: Confirm old screen packages are gone**

Run:

```powershell
rg -n "ui\.screens\.(account|announcements|auth|billing|booking|community|notifications|requests|settings)" app/src
```

Expected: no matches.

- [ ] **Step 2: Confirm required module directories exist**

Run the package-layout guard for all six modules.

Expected: all PASS.

- [ ] **Step 3: Run the complete automated suite**

Run: `.\gradlew.bat testDebugUnitTest`

Expected: all tests pass with zero failures.

Run: `.\gradlew.bat assembleDebug`

Expected: `BUILD SUCCESSFUL`.

Run: `git diff --check`

Expected: no whitespace errors.

- [ ] **Step 4: Run the full app smoke test**

On the Pixel API 37 emulator verify:

- Resident and management login.
- Home, Access, Maintenance, Booking, Lost & Found, Announcements, Bills, and Profile.
- Every screen back action and receipt back action.
- Payment, visitor, maintenance, booking, post, announcement, and notification flows.
- No duplicate or missing screens after package moves.

- [ ] **Step 5: Commit**

Run: `git add -A && git commit -m "refactor: finalize modular package structure"`

## Self-Review

- Spec coverage: all six requested module names have a target package and migration task.
- Package coverage: every module receives `home`, `menu`, `navigation`, and `order`; announcement additionally receives `notification`.
- Behavior constraint: no database, repository, notification, or transaction behavior is intentionally changed.
- Cross-module constraint: management pending/approved screens remain in user access and receive state through callbacks rather than importing module ViewModels.
- Verification: every module has structural checks, unit tests, debug build, smoke test, and an independent commit.
