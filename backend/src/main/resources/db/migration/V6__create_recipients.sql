-- ============================================================
-- RECIPIENT_LISTS & RECIPIENTS
-- Recipients belong to an org and can be grouped into lists.
-- Unique constraint on (org_id, email) prevents duplicates per org.
-- ============================================================

CREATE TABLE recipient_lists (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    org_id      UUID         NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    total_count INTEGER      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_recipient_lists_org_id ON recipient_lists(org_id);

COMMENT ON TABLE  recipient_lists             IS 'Named groups of recipients (e.g. "Backend Devs - June 2025")';
COMMENT ON COLUMN recipient_lists.total_count IS 'Denormalized count — updated on insert/delete via service layer';

-- ============================================================

CREATE TABLE recipients (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    org_id        UUID         NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    list_id       UUID         REFERENCES recipient_lists(id) ON DELETE SET NULL,
    email         VARCHAR(255) NOT NULL,
    first_name    VARCHAR(100),
    last_name     VARCHAR(100),
    company       VARCHAR(255),
    role          VARCHAR(100),
    tech_stack    VARCHAR(500),
    custom_fields JSONB,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_recipient_org_email UNIQUE (org_id, email)
);

CREATE INDEX idx_recipients_org_id  ON recipients(org_id);
CREATE INDEX idx_recipients_list_id ON recipients(list_id);
CREATE INDEX idx_recipients_email   ON recipients(email);
CREATE INDEX idx_recipients_company ON recipients(org_id, company) WHERE company IS NOT NULL;

COMMENT ON TABLE  recipients               IS 'Individual email recipients. One per org per email address.';
COMMENT ON COLUMN recipients.custom_fields IS 'Arbitrary key-value pairs for template variable substitution';
COMMENT ON COLUMN recipients.tech_stack    IS 'Comma-separated tech stack (e.g. "React, Node.js, AWS")';
