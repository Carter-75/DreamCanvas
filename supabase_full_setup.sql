-- ==============================================================================
-- Supabase Full Setup Script for DreamCanvas (v2)
-- ==============================================================================
-- This script sets up the Database Schema, Row Level Security (RLS) Policies,
-- and Storage Buckets for the DreamCanvas application.
-- It is designed to be IDEMPOTENT (can be run multiple times).
-- WARNING: running this will RESET your database structure (tables will be dropped).
-- ==============================================================================

-- 1. Enable UUID extension
create extension if not exists "uuid-ossp";

-- ==============================================================================
-- CLEANUP (Drop existing objects to ensure a clean slate)
-- ==============================================================================
-- We use CASCADE to automatically drop dependent policies and foreign keys.
-- This prevents "relation does not exist" errors when trying to drop policies
-- on a table that doesn't exist yet.

drop table if exists generated_images cascade;
drop table if exists dreams cascade;
drop table if exists user_settings cascade;

-- Drop policies on storage.objects (which always exists) separately
drop policy if exists "Public Access" on storage.objects;
drop policy if exists "Authenticated users can upload" on storage.objects;
drop policy if exists "Users can update their own images" on storage.objects;
drop policy if exists "Users can delete their own images" on storage.objects;

-- ==============================================================================
-- DATABASE SCHEMA
-- ==============================================================================

-- 2. Create Dreams Table
create table dreams (
  id uuid primary key default uuid_generate_v4(),
  user_id uuid references auth.users not null,
  title text,
  description text,
  transcription text,
  mood text, -- JSON or comma-separated string
  created_at timestamptz default now(),
  updated_at timestamptz default now()
);

-- 3. Create Generated Images Table
create table generated_images (
  id uuid primary key default uuid_generate_v4(),
  dream_id uuid references dreams(id) on delete cascade not null,
  storage_path text not null,
  public_url text,
  prompt text,
  created_at timestamptz default now()
);

-- 4. Create User Settings Table
create table user_settings (
  user_id uuid references auth.users primary key,
  ai_provider text default 'OPENAI',
  encrypted_api_key text,
  is_premium boolean default false,
  free_generations_used int default 0,
  last_reset_date timestamptz default now()
);

-- ==============================================================================
-- ROW LEVEL SECURITY (RLS)
-- ==============================================================================

-- 5. Enable RLS
alter table dreams enable row level security;
alter table generated_images enable row level security;
alter table user_settings enable row level security;

-- 6. Create Policies (Users can only see/edit their own data)

-- Dreams
create policy "Users can view their own dreams" on dreams
  for select using (auth.uid() = user_id);

create policy "Users can insert their own dreams" on dreams
  for insert with check (auth.uid() = user_id);

create policy "Users can update their own dreams" on dreams
  for update using (auth.uid() = user_id);

create policy "Users can delete their own dreams" on dreams
  for delete using (auth.uid() = user_id);

-- Generated Images
create policy "Users can view their own images" on generated_images
  for select using ( exists ( select 1 from dreams where dreams.id = generated_images.dream_id and dreams.user_id = auth.uid() ) );

create policy "Users can insert their own images" on generated_images
  for insert with check ( exists ( select 1 from dreams where dreams.id = generated_images.dream_id and dreams.user_id = auth.uid() ) );
  
create policy "Users can delete their own images" on generated_images
  for delete using ( exists ( select 1 from dreams where dreams.id = generated_images.dream_id and dreams.user_id = auth.uid() ) );

-- User Settings
create policy "Users can view their own settings" on user_settings
  for select using (auth.uid() = user_id);

create policy "Users can update their own settings" on user_settings
  for update using (auth.uid() = user_id);

create policy "Users can insert their own settings" on user_settings
  for insert with check (auth.uid() = user_id);

-- ==============================================================================
-- STORAGE BUCKETS
-- ==============================================================================

-- 7. Create Bucket if not exists
insert into storage.buckets (id, name, public)
values ('dream-images', 'dream-images', true)
on conflict (id) do nothing;

-- 8. Storage Access Policies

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

-- End of Setup
