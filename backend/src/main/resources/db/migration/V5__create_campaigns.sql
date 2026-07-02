-- ============================================================
-- CAMPAIGNS
-- Core entity. Each campaign sends emails to a recipient list
-- using a template via a connected Gmail account.
-- ============================================================
CREATE TABLE campaigns (
    id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    org_id         UUID         NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    created_by     UUID         NOT NULL REFERENCES users(id),
    template_id    UUID         REFERENCES templates(id) ON DELETE SET NULL,
    oauth_token_id UUID         REFERENCES oauth_tokens(id) ON DELETE SET NULL,
    name           VARCHAR(255) NOT NULL,
    status         VARCHAR(50)  NOT NULL DEFAULT 'DRAFT',
    subject        VARCHAR(500) NOT NULL,
    daily_limit    INTEGER      NOT NULL DEFAULT 50 CHECK (daily_limit > 0 AND daily_limit <= 500),
    scheduled_at   TIMESTAMPTZ,
    started_at     TIMESTAMPTZ,
    completed_at   TIMESTAMPTZ,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at     TIMESTAMPTZ,
    CONSTRAINT chk_campaign_status CHECK (
        status IN ('DRAFT', 'SCHEDULED', 'RUNNING', 'PAUSED', 'COMPLETED', 'CANCELLED')
    ),
    CONSTRAINT chk_campaign_schedule CHECK (
        status != 'SCHEDULED' OR scheduled_at IS NOT NULL
    )
);

CREATE INDEX idx_campaigns_org_id       ON campaigns(org_id);
CREATE INDEX idx_campaigns_status       ON campaigns(status) WHERE deleted_at IS NULL;
CREATE INDEX idx_campaigns_scheduled_at ON campaigns(scheduled_at) WHERE status = 'SCHEDULED';
CREATE INDEX idx_campaigns_created_by   ON campaigns(created_by);

COMMENT ON TABLE  campaigns              IS 'Email outreach campaigns. Core business entity.';
COMMENT ON COLUMN campaigns.daily_limit  IS 'Max emails per day (Gmail limit awareness). Max 500.';
COMMENT ON COLUMN campaigns.status       IS 'DRAFT→SCHEDULED→RUNNING→PAUSED|COMPLETED|CANCELLED';
COMMENT ON COLUMN campaigns.oauth_token_id IS 'Which Gmail account to send from';
