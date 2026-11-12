CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE account_password (
    user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    hash_password TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- CREATE TABLE account_oauth2 (
--     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
--     user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
--     provider VARCHAR(50) NOT NULL,
--     provider_account_id VARCHAR(255) NOT NULL,
--     created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
-- );

-- CREATE TABLE account_passkey (
--     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
--     user_id UUID REFERENCES users(id) ON DELETE CASCADE,
--     credential_id TEXT UNIQUE NOT NULL,
--     public_key TEXT NOT NULL,
--     sign_count BIGINT NOT NULL DEFAULT 0,
--     device_name VARCHAR(255),
--     created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
--     last_used_at TIMESTAMPTZ
-- );