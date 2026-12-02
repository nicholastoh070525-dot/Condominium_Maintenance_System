# CondoTrack push notification setup

## Current project configuration

This project is already connected to:

```text
Firebase project: CondoTrack
Firebase project ID: condotrack-57996
Android package: com.example.condominium_maintenance_system
Supabase Edge Function: send-push
Supabase secret: FIREBASE_SERVICE_ACCOUNT
```

The instructions below document how the existing configuration was created.
They can be used again if the project is moved to another Firebase account.

The Android code, Supabase tables and `send-push` Edge Function are already in
the project. Real device push delivery needs one Firebase project linked to the
Android application and one Firebase service account stored as a Supabase
secret.

## 1. Protect the Firebase account

1. Open Firebase Console with the account that owns the CondoTrack project.
2. Open the Google Account security page shown by Firebase.
3. Enable two-step verification, then return to Firebase Console.

This step must be completed manually because it changes the security of the
user's Google account.

## 2. Create the Firebase project

1. Select **Create a project**.
2. Use `CondoTrack` as the project name.
3. Google Analytics is optional.
4. Continue until Firebase reports **Your new project is ready**.

## 3. Add the Android app

1. On the project overview, select the Android icon.
2. Enter:

```text
Android package name: com.example.condominium_maintenance_system
App nickname: CondoTrack Android
```

3. Register the app.
4. Download `google-services.json`.
5. Place the downloaded file at:

```text
C:\Condominium_Maintenance_System\app\google-services.json
```

Do not place it in the repository root or in the `supabase` folder.

The Android Gradle project automatically enables the Google Services plugin
when this file exists.

## 4. Enable Cloud Messaging

1. Open the Firebase project.
2. Open **Project settings → Cloud Messaging**.
3. Confirm that Firebase Cloud Messaging API is enabled.

## 5. Create the Firebase service account

This service account lets the Supabase Edge Function deliver messages to
devices. It must remain private.

1. Open **Project settings → Service accounts**.
2. Select **Generate new private key**.
3. Confirm the warning and download the JSON key.
4. Never place this JSON file in the Android app or commit it to GitHub.

## 6. Add Supabase secrets

In **Supabase → Edge Functions → Secrets**, add:

```text
FIREBASE_SERVICE_ACCOUNT = the complete JSON downloaded in step 5
```

`SUPABASE_URL`, `SUPABASE_ANON_KEY`, and `SUPABASE_SERVICE_ROLE_KEY` are
provided automatically to Supabase Edge Functions.

## 7. Deploy the Edge Function

The source is already at:

```text
supabase/functions/send-push/index.ts
```

Deploy it through **Supabase → Edge Functions** using the function name
`send-push`, or with the Supabase CLI:

```powershell
supabase functions deploy send-push
```

The function must remain protected by Supabase JWT verification.

## 8. Test on a real Android device

1. Rebuild and install CondoTrack after adding `google-services.json`.
2. Sign in.
3. Accept the Android notification permission.
4. In Supabase Table Editor, confirm that `condotrack_device_tokens` contains
   the signed-in user's device token.
5. Submit a maintenance request or post an announcement.
6. Confirm that:
   - the bell shows an unread badge;
   - the item appears in notification history;
   - a colourful system notification arrives when CondoTrack is in the
     background;
   - tapping the system notification opens CondoTrack.

## Event coverage

The app now creates notifications for:

- successful login and account entry;
- maintenance request submission, assignment, progress, completion and task
  changes;
- visitor parking submission and management decisions;
- facility booking submission and approval/rejection;
- successful bill payments and newly issued bills;
- lost-and-found posts and status changes;
- management announcements.

Inbox notifications use Supabase. Device push delivery uses the `send-push`
function and Firebase Cloud Messaging.
