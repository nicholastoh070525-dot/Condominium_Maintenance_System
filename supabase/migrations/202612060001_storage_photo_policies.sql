drop policy if exists "CondoTrack users upload own files" on storage.objects;
drop policy if exists "CondoTrack users update own files" on storage.objects;
drop policy if exists "CondoTrack users delete own files" on storage.objects;

create policy "CondoTrack users upload own files"
on storage.objects
for insert
to authenticated
with check (
  bucket_id in ('condotrack-avatars', 'condotrack-maintenance-images')
  and (storage.foldername(name))[1] = auth.uid()::text
);

create policy "CondoTrack users update own files"
on storage.objects
for update
to authenticated
using (
  bucket_id in ('condotrack-avatars', 'condotrack-maintenance-images')
  and (storage.foldername(name))[1] = auth.uid()::text
)
with check (
  bucket_id in ('condotrack-avatars', 'condotrack-maintenance-images')
  and (storage.foldername(name))[1] = auth.uid()::text
);

create policy "CondoTrack users delete own files"
on storage.objects
for delete
to authenticated
using (
  bucket_id in ('condotrack-avatars', 'condotrack-maintenance-images')
  and (storage.foldername(name))[1] = auth.uid()::text
);
