drop policy if exists "CondoTrack users read own files" on storage.objects;

create policy "CondoTrack users read own files"
on storage.objects
for select
to authenticated
using (
  bucket_id in ('condotrack-avatars', 'condotrack-maintenance-images')
  and (storage.foldername(name))[1] = auth.uid()::text
);

drop policy if exists "CondoTrack users update their own profile"
on public.condotrack_profiles;

create policy "CondoTrack users update their own profile"
on public.condotrack_profiles
for update
to authenticated
using (user_id = auth.uid())
with check (user_id = auth.uid());
