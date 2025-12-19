-- Create routing_decisions table
CREATE TABLE routing_decisions (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    category VARCHAR(50) NOT NULL,
    confidence_score DECIMAL(3,2) NOT NULL,
    target_queue VARCHAR(100) NOT NULL,
    routed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for efficient querying
CREATE INDEX idx_routing_ticket_id ON routing_decisions(ticket_id);
CREATE INDEX idx_routing_target_queue ON routing_decisions(target_queue);
CREATE INDEX idx_routing_routed_at ON routing_decisions(routed_at DESC);

-- Add comment to table
COMMENT ON TABLE routing_decisions IS 'Stores routing decisions for classified tickets';
COMMENT ON COLUMN routing_decisions.ticket_id IS 'Reference to the ticket ID from ticket-ingestion-service';
COMMENT ON COLUMN routing_decisions.category IS 'Classification category: Billing, Tech Support, or General';
COMMENT ON COLUMN routing_decisions.confidence_score IS 'AI confidence score (0.00-1.00)';
COMMENT ON COLUMN routing_decisions.target_queue IS 'Target RabbitMQ queue: ticket.billing, ticket.tech, or ticket.general';
