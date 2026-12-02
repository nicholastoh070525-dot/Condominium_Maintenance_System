create extension if not exists pgcrypto;

create table if not exists public.condotrack_notifications (
  id uuid primary key default gen_random_uuid(),
  recipient_id uuid not null references auth.users(id) on delete cascade,
  category text not null check (
    category in ('LOGIN', 'MAINTENANCE', 'PAYMENT', 'BOOKING', 'ANNOUNCEMENT', 'LOST_FOUND', 'VISITOR')
  ),
  title text not null check (length(trim(title)) > 0),
  body text not null check (length(trim(body)) > 0),
  route text not null default 'HOME',
  is_read boolean not null default false,
  dedup_key text not null unique,
  metadata jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now()
);

create index if not exists condotrack_notifications_recipient_created_idx
  on public.condotrack_notifications(recipient_id, created_at desc);

create index if not exists condotrack_notifications_unread_idx
  on public.condotrack_notifications(recipient_id, is_read)
  where is_read = false;

create table if not exists public.condotrack_device_tokens (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  token text not null unique,
  platform text not null default 'android',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists condotrack_device_tokens_user_idx
  on public.condotrack_device_tokens(user_id);

create table if not exists public.condotrack_announcements (
  id uuid primary key default gen_random_uuid(),
  author_id uuid not null references auth.users(id) on delete cascade,
  author_name text not null,
  title text not null check (length(trim(title)) > 0),
  body text not null check (length(trim(body)) > 0),
  pinned boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists condotrack_announcements_feed_idx
  on public.condotrack_announcements(pinned desc, created_at desc);

create table if not exists public.condotrack_announcement_reads (
  announcement_id uuid not null references public.condotrack_announcements(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  read_at timestamptz not null default now(),
  primary key (announcement_id, user_id)
);

alter table public.condotrack_notifications enable row level security;
alter table public.condotrack_device_tokens enable row level security;
alter table public.condotrack_announcements enable row level security;
alter table public.condotrack_announcement_reads enable row level security;

create or replace function public.condotrack_is_management()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1
    from public.condotrack_profiles
    where condotrack_profiles.user_id = auth.uid()
      and condotrack_profiles.role = 'MANAGEMENT'
  );
$$;

revoke all on function public.condotrack_is_management() from public;
grant execute on function public.condotrack_is_management() to authenticated;

drop policy if exists "Users read their notifications" on public.condotrack_notifications;
create policy "Users read their notifications"
on public.condotrack_notifications
for select
to authenticated
using (recipient_id = auth.uid());

drop policy if exists "Users create their own fallback notifications" on public.condotrack_notifications;
create policy "Users create their own fallback notifications"
on public.condotrack_notifications
for insert
to authenticated
with check (recipient_id = auth.uid());

drop policy if exists "Users update their notifications" on public.condotrack_notifications;
create policy "Users update their notifications"
on public.condotrack_notifications
for update
to authenticated
using (recipient_id = auth.uid())
with check (recipient_id = auth.uid());

drop policy if exists "Users delete their own notifications" on public.condotrack_notifications;
create policy "Users delete their own notifications"
on public.condotrack_notifications
for delete
to authenticated
using (recipient_id = auth.uid());

drop policy if exists "Users read their own device tokens" on public.condotrack_device_tokens;
create policy "Users read their own device tokens"
on public.condotrack_device_tokens
for select
to authenticated
using (user_id = auth.uid());

drop policy if exists "Users create their own device tokens" on public.condotrack_device_tokens;
create policy "Users create their own device tokens"
on public.condotrack_device_tokens
for insert
to authenticated
with check (user_id = auth.uid());

drop policy if exists "Users update their own device tokens" on public.condotrack_device_tokens;
create policy "Users update their own device tokens"
on public.condotrack_device_tokens
for update
to authenticated
using (user_id = auth.uid())
with check (user_id = auth.uid());

drop policy if exists "Users delete their own device tokens" on public.condotrack_device_tokens;
create policy "Users delete their own device tokens"
on public.condotrack_device_tokens
for delete
to authenticated
using (user_id = auth.uid());

drop policy if exists "Authenticated users read announcements" on public.condotrack_announcements;
create policy "Authenticated users read announcements"
on public.condotrack_announcements
for select
to authenticated
using (true);

drop policy if exists "Management creates announcements" on public.condotrack_announcements;
create policy "Management creates announcements"
on public.condotrack_announcements
for insert
to authenticated
with check (
  author_id = auth.uid()
  and public.condotrack_is_management()
);

drop policy if exists "Management updates announcements" on public.condotrack_announcements;
create policy "Management updates announcements"
on public.condotrack_announcements
for update
to authenticated
using (public.condotrack_is_management())
with check (public.condotrack_is_management());

drop policy if exists "Management deletes announcements" on public.condotrack_announcements;
create policy "Management deletes announcements"
on public.condotrack_announcements
for delete
to authenticated
using (public.condotrack_is_management());

drop policy if exists "Users read their announcement receipts" on public.condotrack_announcement_reads;
create policy "Users read their announcement receipts"
on public.condotrack_announcement_reads
for select
to authenticated
using (user_id = auth.uid());

drop policy if exists "Users create their announcement receipts" on public.condotrack_announcement_reads;
create policy "Users create their announcement receipts"
on public.condotrack_announcement_reads
for insert
to authenticated
with check (user_id = auth.uid());

grant select, insert on public.condotrack_notifications to authenticated;
grant update (is_read) on public.condotrack_notifications to authenticated;
grant delete on public.condotrack_notifications to authenticated;
grant select, insert, update, delete on public.condotrack_device_tokens to authenticated;
grant select, insert, update, delete on public.condotrack_announcements to authenticated;
grant select, insert on public.condotrack_announcement_reads to authenticated;
