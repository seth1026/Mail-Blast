-- ============================================================
-- EMAIL_EVENTS
-- Immutable event log for every email interaction.
-- Powers analytics and open-rate calculations.
-- ============================================================
CREATE TABLE email_events (
    id                    UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    campaign_recipient_id UUID        NOT NULL REFERENCES campaign_recipients(id) ON DELETE CASCADE,
    event_type            VARCHAR(50) NOT NULL,
    ip_address            VARCHAR(50),
    user_agent            TEXT,
    occurred_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_event_type CHECK (
        event_type IN ('SENT', 'OPENED', 'REPLIED', 'BOUNCED', 'CLICKED', 'UNSUBSCRIBED')
    )
);

CREATE INDEX idx_email_events_cr_id       ON email_events(campaign_recipient_id);
CREATE INDEX idx_email_events_type        ON email_events(event_type);
CREATE INDEX idx_email_events_occurred_at ON email_events(occurred_at DESC);

COMMENT ON TABLE  email_events             IS 'Immutable event log. Never update/delete rows — append only.';
COMMENT ON COLUMN email_events.event_type  IS 'SENT | OPENED | REPLIED | BOUNCED | CLICKED | UNSUBSCRIBED';
COMMENT ON COLUMN email_events.ip_address  IS 'Client IP from tracking pixel request (OPENED events only)';
