-- ============================================================
-- OAUTH_TOKENS
-- Stores OAuth2 access/refresh tokens for each user.
-- Used for both app login (Google) and Gmail sending.
-- Tokens are AES-256 encrypted before storage.
-- ============================================================
CREATE TABLE oauth_tokens (
    id                UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id           UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    provider          VARCHAR(50)  NOT NULL DEFAULT 'GOOGLE',
    -- Encrypted values (AES-256 via EncryptionUtils)
    access_token_enc  TEXT         NOT NULL,
    refresh_token_enc TEXT         NOT NULL,
    -- Gmail-specific metadata (null for app-login tokens)
    gmail_email       VARCHAR(255),
    history_id        VARCHAR(100),
    expires_at        TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_oauth_tokens_user_id ON oauth_tokens(user_id);
CREATE INDEX idx_oauth_tokens_gmail   ON oauth_tokens(gmail_email) WHERE gmail_email IS NOT NULL;

COMMENT ON TABLE  oauth_tokens                  IS 'OAuth2 tokens. All token values are AES-256 encrypted.';
COMMENT ON COLUMN oauth_tokens.history_id       IS 'Gmail historyId for incremental polling (reply detection)';
COMMENT ON COLUMN oauth_tokens.access_token_enc IS 'AES-256 encrypted access token ciphertext';
