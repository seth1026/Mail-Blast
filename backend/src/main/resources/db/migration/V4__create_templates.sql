-- ============================================================
-- TEMPLATES
-- Email templates with variable support.
-- Versioning: updating a template creates a new version row.
-- ============================================================
CREATE TABLE templates (
    id         UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    org_id     UUID         NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    created_by UUID         NOT NULL REFERENCES users(id),
    name       VARCHAR(255) NOT NULL,
    subject    VARCHAR(500) NOT NULL,
    body_html  TEXT         NOT NULL,
    version    INTEGER      NOT NULL DEFAULT 1,
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ
);

CREATE INDEX idx_templates_org_id     ON templates(org_id);
CREATE INDEX idx_templates_active     ON templates(org_id, is_active) WHERE deleted_at IS NULL;

COMMENT ON TABLE  templates           IS 'Email templates. Supports {{variable}} substitution.';
COMMENT ON COLUMN templates.version   IS 'Incremented on each update. Campaigns store a snapshot.';
COMMENT ON COLUMN templates.body_html IS 'HTML body. Variables: {{firstName}}, {{company}}, {{role}}, {{techStack}}';
COMMENT ON COLUMN templates.deleted_at IS 'Soft delete — NULL means active';
