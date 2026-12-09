# User Directory, Account Deletion, and Pull-to-Refresh Plan

## Summary
Add management-only full-name search and user details, permanent self-account deletion with password confirmation, and manual pull-to-refresh across remote-data screens.

## Tasks
1. Add user-directory search rules and tests.
2. Add hard-delete account SQL RPC and delete-account Edge Function.
3. Add Android account-deletion repository, ViewModel, Settings UI, and session clearing.
4. Add reusable pull-to-refresh and wire remote-data screens.
5. Run unit tests, debug build, static checks, and update documentation.

## Constraints
- Management cannot delete other users.
- Residents and management may delete only their own account.
- Deletion removes account-owned records and unit billing history.
- Same email can register again with a new account and no previous records.
- Pull refresh reloads remote data without reopening the app.
