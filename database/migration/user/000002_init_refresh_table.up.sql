CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT random_gen_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    family_id UUID NOT NULL,
    token_id UUID NOT NULL,
    is_revoke BOOLEAN NOT NULL DEFAULT FALSE,

    expired_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL
);