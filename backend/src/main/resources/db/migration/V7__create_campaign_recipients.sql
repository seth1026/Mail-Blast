-- ============================================================
-- CAMPAIGN_RECIPIENTS
-- Junction table linking campaigns to recipients.
-- Tracks per-recipient delivery status, opens, and replies.
-- ============================================================
CREATE TABLE campaign_recipients (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    campaign_id   UUID         NOT NULL REFERENCES campaigns(id)  ON DELETE CASCADE,
    recipient_id  UUID         NOT NULL REFERENCES recipients(id),
    status        VARCHAR(50)  NOT NULL DEFAULT 'PENDING',
    -- Gmail metadata set after sending
    message_id    VARCHAR(255),
    thread_id     VARCHAR(255),
    -- Timing
    sent_at       TIMESTAMPTZ,
    opened_at     TIMESTAMPTZ,   -- First open
    open_count    INTEGER      NOT NULL DEFAULT 0,
    -- Reply tracking (via Gmail historyId polling)
    replied       BOOLEAN      NOT NULL DEFAULT FALSE,
    replied_at    TIMESTAMPTZ,
    -- Failure info
    bounce_reason TEXT,
    -- Scheduling / retry
    scheduled_for TIMESTAMPTZ,
    retry_count   INTEGER      NOT NULL DEFAULT 0,
    CONSTRAINT uq_campaign_recipient UNIQUE (campaign_id, recipient_id),
    CONSTRAINT chk_cr_status CHECK (
        status IN ('PENDING', 'SENT', 'OPENED', 'REPLIED', 'BOUNCED', 'FAILED', 'RATE_LIMITED', 'SKIPPED')
    )
);

CREATE INDEX idx_cr_campaign_id   ON campaign_recipients(campaign_id);
CREATE INDEX idx_cr_recipient_id  ON campaign_recipients(recipient_id);
CREATE INDEX idx_cr_status        ON campaign_recipients(campaign_id, status);
CREATE INDEX idx_cr_thread_id     ON campaign_recipients(thread_id) WHERE thread_id IS NOT NULL;
CREATE INDEX idx_cr_scheduled_for ON campaign_recipients(scheduled_for) WHERE status = 'RATE_LIMITED';

COMMENT ON TABLE  campaign_recipients              IS 'Per-recipient email tracking within a campaign.';
COMMENT ON COLUMN campaign_recipients.message_id  IS 'Gmail message ID — used for thread tracking';
COMMENT ON COLUMN campaign_recipients.thread_id   IS 'Gmail thread ID — used for reply detection';
COMMENT ON COLUMN campaign_recipients.open_count  IS 'Total opens (unique opens tracked via opened_at != NULL)';
