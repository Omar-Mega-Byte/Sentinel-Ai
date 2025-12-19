-- V1__Create_tickets_table.sql
-- Initial schema for tickets table with audit fields

CREATE TABLE IF NOT EXISTS tickets (
    id BIGSERIAL PRIMARY KEY,
    subject VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    user_email VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    
    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) DEFAULT 'SYSTEM',
    updated_by VARCHAR(100) DEFAULT 'SYSTEM',
    
    -- Constraints
    CONSTRAINT chk_status CHECK (status IN ('PENDING', 'CLASSIFIED', 'ROUTED', 'RESOLVED')),
    CONSTRAINT chk_subject_length CHECK (char_length(subject) > 0),
    CONSTRAINT chk_description_length CHECK (char_length(description) > 0)
);

-- Indexes for performance
CREATE INDEX idx_tickets_status ON tickets(status);
CREATE INDEX idx_tickets_created_at ON tickets(created_at DESC);
CREATE INDEX idx_tickets_user_email ON tickets(user_email);

-- Trigger to automatically update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_tickets_updated_at BEFORE UPDATE ON tickets
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Comments for documentation
COMMENT ON TABLE tickets IS 'Stores all support tickets submitted by users';
COMMENT ON COLUMN tickets.status IS 'Ticket lifecycle status: PENDING (just created), CLASSIFIED (AI processed), ROUTED (sent to department), RESOLVED (closed)';
COMMENT ON COLUMN tickets.created_at IS 'Timestamp when ticket was created';
COMMENT ON COLUMN tickets.updated_at IS 'Timestamp when ticket was last modified';
