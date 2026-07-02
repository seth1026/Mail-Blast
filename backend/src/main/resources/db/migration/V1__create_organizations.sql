-- Enable UUID extension (required for uuid_generate_v4())
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================================
-- ORGANIZATIONS
-- Root tenant table. Every other table references this.
-- ============================================================
CREATE TABLE organizations (
    id         UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name       VARCHAR(255)        NOT NULL,
    slug       VARCHAR(100)        NOT NULL UNIQUE,
    plan       VARCHAR(50)         NOT NULL DEFAULT 'FREE',
    is_active  BOOLEAN             NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ         NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_organizations_slug ON organizations(slug);

COMMENT ON TABLE  organizations            IS 'Root SaaS tenant. Every resource belongs to one org.';
COMMENT ON COLUMN organizations.slug       IS 'URL-safe unique identifier (e.g. acme-corp)';
COMMENT ON COLUMN organizations.plan       IS 'FREE | PRO | ENTERPRISE';
