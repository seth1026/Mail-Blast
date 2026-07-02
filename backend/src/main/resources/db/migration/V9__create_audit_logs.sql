-- ============================================================
-- AUDIT_LOGS
-- Tracks who did what to which entity and when.
-- JSONB before/after for full change history.
-- ============================================================
CREATE TABLE audit_logs (
    id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    org_id       UUID         REFERENCES organizations(id) ON DELETE SET NULL,
    user_id      UUID         REFERENCES users(id)         ON DELETE SET NULL,
    action       VARCHAR(100) NOT NULL,
    entity_type  VARCHAR(100) NOT NULL,
    entity_id    UUID,
    before_state JSONB,
    after_state  JSONB,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_org_id     ON audit_logs(org_id);
CREATE INDEX idx_audit_logs_user_id    ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_entity     ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at DESC);

COMMENT ON TABLE  audit_logs              IS 'Immutable audit trail. Never update/delete rows.';
COMMENT ON COLUMN audit_logs.action       IS 'e.g. CAMPAIGN_CREATED, CAMPAIGN_PAUSED, RECIPIENT_UPLOADED';
COMMENT ON COLUMN audit_logs.before_state IS 'JSON snapshot of entity state before the action (null for creates)';
COMMENT ON COLUMN audit_logs.after_state  IS 'JSON snapshot of entity state after the action (null for deletes)';
