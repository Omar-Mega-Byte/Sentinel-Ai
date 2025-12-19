-- AI Classification Service Database Schema
-- Version: 1.0.0
-- Description: Create classification_logs table for storing AI classification audit logs

CREATE TABLE IF NOT EXISTS classification_logs (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    prompt TEXT NOT NULL,
    ai_response TEXT NOT NULL,
    category VARCHAR(50),
    confidence_score DECIMAL(5,4),
    model_version VARCHAR(100),
    processing_time_ms INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for performance
CREATE INDEX idx_classification_ticket_id ON classification_logs(ticket_id);
CREATE INDEX idx_classification_category ON classification_logs(category);
CREATE INDEX idx_classification_created_at ON classification_logs(created_at DESC);

-- Comments for documentation
COMMENT ON TABLE classification_logs IS 'Audit log of all ticket classifications performed by AI';
COMMENT ON COLUMN classification_logs.ticket_id IS 'Reference to the ticket ID from ticket-ingestion-service';
COMMENT ON COLUMN classification_logs.prompt IS 'Full prompt sent to Groq AI API';
COMMENT ON COLUMN classification_logs.ai_response IS 'Raw JSON response from Groq AI API';
COMMENT ON COLUMN classification_logs.category IS 'Classified category: BILLING, TECH_SUPPORT, or GENERAL';
COMMENT ON COLUMN classification_logs.confidence_score IS 'AI confidence score (0.0000-1.0000)';
COMMENT ON COLUMN classification_logs.model_version IS 'Groq AI model version used (e.g., llama3-8b-8192)';
COMMENT ON COLUMN classification_logs.processing_time_ms IS 'Time taken to classify in milliseconds';
