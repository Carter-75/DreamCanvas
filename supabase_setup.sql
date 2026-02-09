-- Enable UUID extension
create extension if not exists "uuid-ossp";

-- 1. Create Dreams Table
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

-- 2. Create Generated Images Table
create table generated_images (
  id uuid primary key default uuid_generate_v4(),
  dream_id uuid references dreams(id) on delete cascade not null,
  storage_path text not null,
  public_url text,
  prompt text,
  created_at timestamptz default now()
);

-- 3. Create User Settings Table
create table user_settings (
  user_id uuid references auth.users primary key,
  ai_provider text default 'OPENAI',
  encrypted_api_key text,
  is_premium boolean default false,
  free_generations_used int default 0,
  last_reset_date timestamptz default now()
);

-- 4. Enable Row Level Security (RLS)
alter table dreams enable row level security;
alter table generated_images enable row level security;
alter table user_settings enable row level security;

-- 5. Create Policies (Users can only see/edit their own data)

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

-- User Settings
create policy "Users can view their own settings" on user_settings
  for select using (auth.uid() = user_id);

create policy "Users can update their own settings" on user_settings
  for update using (auth.uid() = user_id);

create policy "Users can insert their own settings" on user_settings
  for insert with check (auth.uid() = user_id);

-- 6. Storage Buckets (Create these in Dashboard, or via API if supported, policies here for reference)
-- Bucket: dreams-images
-- Policy: Give specific user access to their folder
-- (This part usually done in Storage UI: "Give users access to their own folder")
