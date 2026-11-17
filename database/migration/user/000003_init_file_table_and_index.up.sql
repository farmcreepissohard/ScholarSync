CREATE TABLE files(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    object_key TEXT UNIQUE NOT NULL,
    file_hash CHAR(64) NOT NULL,
    extracted_profile JSONB NOT NULL DEFAULT '{}'::JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT unique_user_file_hash UNIQUE (user_id, file_hash) 
);