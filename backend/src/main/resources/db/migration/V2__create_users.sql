-- ============================================================
-- USERS
-- App users who belong to an organization.
-- ============================================================
CREATE TABLE users (
    id         UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    org_id     UUID         NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    email      VARCHAR(255) NOT NULL UNIQUE,
    name       VARCHAR(255) NOT NULL,
    avatar_url VARCHAR(500),
    role       VARCHAR(50)  NOT NULL DEFAULT 'MEMBER',
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_user_role CHECK (role IN ('OWNER', 'ADMIN', 'MEMBER'))
);

CREATE INDEX idx_users_org_id ON users(org_id);
CREATE INDEX idx_users_email  ON users(email);

COMMENT ON TABLE  users       IS 'Application users. Created on first Google OAuth login.';
COMMENT ON COLUMN users.role  IS 'OWNER | ADMIN | MEMBER — controls RBAC within the org';
