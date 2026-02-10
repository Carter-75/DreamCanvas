-- Create a private bucket for dream images
insert into storage.buckets (id, name, public)
values ('dream-images', 'dream-images', true)
on conflict (id) do nothing;

-- Set up access policies
create policy "Public Access"
  on storage.objects for select
  using ( bucket_id = 'dream-images' );

create policy "Authenticated users can upload"
  on storage.objects for insert
  with check ( bucket_id = 'dream-images' and auth.role() = 'authenticated' );

create policy "Users can update their own images"
  on storage.objects for update
  using ( bucket_id = 'dream-images' and auth.uid() = owner )
  with check ( bucket_id = 'dream-images' and auth.uid() = owner );

create policy "Users can delete their own images"
  on storage.objects for delete
  using ( bucket_id = 'dream-images' and auth.uid() = owner );
