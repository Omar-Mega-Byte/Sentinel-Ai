# Microservices Architecture Document
## Sentinel AI - Auto-Triage Support System

**Version**: 1.0  
**Author**: Omar Elrfaay  
**Date**: 2025-12-05  
**Status**: Design Specification

---

## Table of Contents

- [1. Architecture Overview](#1-architecture-overview)
- [2. Microservices Catalog](#2-microservices-catalog)
  - 📨 [2.1 Ticket Ingestion Service](#21-ticket-ingestion-service) ✅
  - 🤖 [2.2 AI Classification Service](#22-ai-classification-service) ✅
  - 📨 [2.3 Routing Service](#23-routing-service) ✅
  - 📚 [2.4 Ticket Query Service](#24-ticket-query-service)
  - 🌐 [2.5 Web UI Service](#25-web-ui-service)
  - 📲 [2.6 Notification Service (Future)](#26-notification-service-future)
- [3. Shared Infrastructure](#3-shared-infrastructure)
- [4. Communication Patterns](#4-communication-patterns)
- [5. Data Management](#5-data-management)
- [6. Deployment Architecture](#6-deployment-architecture)
- [7. Technology Stack](#7-technology-stack)

---

## 1. Architecture Overview

The Sentinel AI system is decomposed into **5 core microservices** (plus 1 future service) following Domain-Driven Design principles. Each service owns its domain logic, data, and APIs.

### High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                         API Gateway (Future)                     │
│                    (Spring Cloud Gateway / Nginx)                │
└────────────┬────────────────────────────────────────────────────┘
             │
    ┌────────┴─────────┬──────────────┬─────────────┬─────────────┐
    │                  │              │             │             │
    ▼                  ▼              ▼             ▼             ▼
┌─────────┐      ┌──────────┐   ┌─────────┐   ┌─────────┐   ┌─────────┐
│ Web UI  │      │ Ticket   │   │   AI    │   │ Routing │   │ Ticket  │
│ Service │      │Ingestion │   │Classify │   │ Service │   │  Query  │
│         │      │ Service  │   │ Service │   │         │   │ Service │
│(Frontend│      │          │   │         │   │         │   │         │
│ Server) │      │          │   │         │   │         │   │         │
└────┬────┘      └────┬─────┘   └────┬────┘   └────┬────┘   └────┬────┘
     │                │              │             │             │
     │                │              │             │             │
     └────────────────┴──────────────┴─────────────┴─────────────┘
                                     │
                      ┌──────────────┴──────────────┐
                      │                             │
                      ▼                             ▼
            ┌──────────────────┐         ┌──────────────────┐
            │    RabbitMQ      │         │   PostgreSQL     │
            │  Message Broker  │         │    Databases     │
            │                  │         │  (Per Service)   │
            │ - ticket.pending │         │                  │
            │ - ticket.billing │         │ - tickets_db     │
            │ - ticket.tech    │         │ - classification │
            │ - ticket.general │         │ - routing_db     │
            └──────────────────┘         └──────────────────┘
                      │
                      ▼
            ┌──────────────────┐
            │   Groq AI API    │
            │   (External)     │
            └──────────────────┘
```

### Design Principles

1. **Single Responsibility**: Each service handles one business capability
2. **Loose Coupling**: Services communicate via async messaging (RabbitMQ) and REST APIs
3. **Independent Deployment**: Each service can be deployed, scaled, and updated independently
4. **Database per Service**: Each service owns its data schema (no shared databases)
5. **API-First Design**: All services expose well-defined REST APIs

---

## 2. Microservices Catalog

### 2.1 Ticket Ingestion Service

**Purpose**: Accept and validate incoming support tickets from external sources.

#### Responsibilities
- Expose REST API for ticket submission (`POST /api/tickets`)
- Validate ticket data (subject, description, email format)
- Persist tickets to its own database with `PENDING` status
- Publish ticket events to RabbitMQ `ticket.pending` queue
- Provide ticket creation confirmation to clients

#### Technology Stack
- **Framework**: Spring Boot 3.x
- **Database**: PostgreSQL (tickets_db)
- **Messaging**: RabbitMQ Producer
- **Port**: 8081

#### API Endpoints

| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|----------|
| POST | `/api/tickets` | Submit new ticket | `{"subject": "...", "description": "...", "userEmail": "..."}` | `201 Created` with ticket ID |
| GET | `/api/tickets/{id}` | Get ticket by ID | - | `200 OK` with ticket details |
| GET | `/health` | Health check | - | `200 OK` |

#### Database Schema (tickets_db)

```sql
CREATE TABLE tickets (
    id BIGSERIAL PRIMARY KEY,
    subject VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    user_email VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_tickets_status ON tickets(status);
CREATE INDEX idx_tickets_created_at ON tickets(created_at DESC);
```

#### Events Published

```json
{
  "eventType": "TicketCreated",
  "ticketId": 123,
  "subject": "Cannot access account",
  "description": "Password reset not working",
  "userEmail": "user@example.com",
  "timestamp": "2025-12-05T15:30:00Z"
}
```

#### Configuration (application.yml)

```yaml
server:
  port: 8081

spring:
  application:
    name: ticket-ingestion-service
  datasource:
    url: jdbc:postgresql://postgres:5432/tickets_db
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  rabbitmq:
    host: rabbitmq
    port: 5672
    username: ${RABBITMQ_USERNAME}
    password: ${RABBITMQ_PASSWORD}

rabbitmq:
  queue:
    pending: ticket.pending
```

---

### 2.2 AI Classification Service

**Purpose**: Consume pending tickets and classify them using Groq AI.

#### Responsibilities
- Consume messages from RabbitMQ `ticket.pending` queue
- Fetch ticket details from Ticket Ingestion Service (via REST API)
- Send ticket description to Groq AI API for classification
- Parse AI response (category, confidence score)
- Publish classification results to RabbitMQ `ticket.classified` queue
- Store classification logs in its own database for audit

#### Technology Stack
- **Framework**: Spring Boot 3.x
- **Database**: PostgreSQL (classification_db)
- **Messaging**: RabbitMQ Consumer & Producer
- **External API**: Groq AI (HTTPS)
- **Port**: 8082

#### API Endpoints

| Method | Endpoint | Description | Response |
|--------|----------|-------------|----------|
| GET | `/api/classifications/{ticketId}` | Get classification result | `200 OK` with classification details |
| GET | `/api/classifications/stats` | Get classification statistics | `200 OK` with stats (accuracy, distribution) |
| GET | `/health` | Health check | `200 OK` |

#### Database Schema (classification_db)

```sql
CREATE TABLE classification_logs (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    prompt TEXT NOT NULL,
    ai_response TEXT NOT NULL,
    category VARCHAR(50), -- Billing, Tech Support, General
    confidence_score DECIMAL(3,2), -- 0.00-1.00
    model_version VARCHAR(100),
    processing_time_ms INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_classification_ticket_id ON classification_logs(ticket_id);
CREATE INDEX idx_classification_category ON classification_logs(category);
```

#### Events Consumed

```json
{
  "eventType": "TicketCreated",
  "ticketId": 123,
  "subject": "Cannot access account",
  "description": "Password reset not working",
  "timestamp": "2025-12-05T15:30:00Z"
}
```

#### Events Published

```json
{
  "eventType": "TicketClassified",
  "ticketId": 123,
  "category": "Tech Support",
  "confidence": 0.87,
  "modelVersion": "llama3-8b-8192",
  "timestamp": "2025-12-05T15:30:03Z"
}
```

#### AI Integration Logic

```java
@Service
public class GroqClassificationService {
    
    private static final String GROQ_API_URL = "https://api.groq.com/v1/chat/completions";
    private static final String PROMPT_TEMPLATE = """
        Classify this support ticket into: Billing, Tech Support, or General.
        Respond with JSON: {"category": "...", "confidence": 0.0-1.0}
        
        Ticket: %s
        """;
    
    public ClassificationResult classify(String description) {
        String prompt = String.format(PROMPT_TEMPLATE, description);
        // Call Groq API with retry logic
        // Parse JSON response
        // Return ClassificationResult
    }
}
```

#### Configuration (application.yml)

```yaml
server:
  port: 8082

spring:
  application:
    name: ai-classification-service
  datasource:
    url: jdbc:postgresql://postgres:5432/classification_db

groq:
  api:
    url: https://api.groq.com/v1/chat/completions
    key: ${GROQ_API_KEY}
    model: llama3-8b-8192
    timeout: 10000 # 10 seconds
    max-retries: 3
```

---

### 2.3 Routing Service

**Purpose**: Route classified tickets to appropriate department queues.

#### Responsibilities
- Consume messages from RabbitMQ `ticket.classified` queue
- Apply routing logic based on category and confidence score
- Publish tickets to department-specific queues:
  - High confidence (≥0.6) → `ticket.billing` or `ticket.tech`
  - Low confidence (<0.6) or General → `ticket.general`
- Update ticket status in Ticket Ingestion Service (via REST API)
- Store routing decisions in its own database

#### Technology Stack
- **Framework**: Spring Boot 3.x
- **Database**: PostgreSQL (routing_db)
- **Messaging**: RabbitMQ Consumer & Producer
- **Port**: 8083

#### API Endpoints

| Method | Endpoint | Description | Response |
|--------|----------|-------------|----------|
| GET | `/api/routing/{ticketId}` | Get routing decision | `200 OK` with routing details |
| GET | `/api/routing/stats` | Get routing statistics | `200 OK` with queue distribution |
| GET | `/health` | Health check | `200 OK` |

#### Database Schema (routing_db)

```sql
CREATE TABLE routing_decisions (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    category VARCHAR(50) NOT NULL,
    confidence_score DECIMAL(3,2) NOT NULL,
    target_queue VARCHAR(100) NOT NULL, -- ticket.billing, ticket.tech, ticket.general
    routed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_routing_ticket_id ON routing_decisions(ticket_id);
CREATE INDEX idx_routing_target_queue ON routing_decisions(target_queue);
```

#### Events Consumed

```json
{
  "eventType": "TicketClassified",
  "ticketId": 123,
  "category": "Tech Support",
  "confidence": 0.87,
  "timestamp": "2025-12-05T15:30:03Z"
}
```

#### Events Published

```json
{
  "eventType": "TicketRouted",
  "ticketId": 123,
  "targetQueue": "ticket.tech",
  "category": "Tech Support",
  "confidence": 0.87,
  "timestamp": "2025-12-05T15:30:04Z"
}
```

#### Routing Logic

```java
@Service
public class TicketRoutingService {
    
    private static final double CONFIDENCE_THRESHOLD = 0.6;
    
    public String determineTargetQueue(String category, double confidence) {
        if (confidence < CONFIDENCE_THRESHOLD || "General".equals(category)) {
            return "ticket.general";
        }
        
        return switch (category) {
            case "Billing" -> "ticket.billing";
            case "Tech Support" -> "ticket.tech";
            default -> "ticket.general";
        };
    }
}
```

#### Configuration (application.yml)

```yaml
server:
  port: 8083

spring:
  application:
    name: routing-service
  datasource:
    url: jdbc:postgresql://postgres:5432/routing_db

routing:
  confidence-threshold: 0.6
  queues:
    billing: ticket.billing
    tech: ticket.tech
    general: ticket.general
```

---

### 2.4 Ticket Query Service

**Purpose**: Provide read-optimized API for querying tickets and their status.

#### Responsibilities
- Aggregate ticket data from multiple services (CQRS read model)
- Expose REST API for ticket search, filtering, and pagination
- Maintain denormalized view of tickets with classification and routing data
- Subscribe to all ticket events to keep read model up-to-date
- Provide analytics and reporting endpoints

#### Technology Stack
- **Framework**: Spring Boot 3.x
- **Database**: PostgreSQL (query_db) - Denormalized read model
- **Messaging**: RabbitMQ Consumer (all events)
- **Port**: 8084

#### API Endpoints

| Method | Endpoint | Description | Query Params | Response |
|--------|----------|-------------|--------------|----------|
| GET | `/api/tickets` | List all tickets | `page`, `size`, `category`, `status` | `200 OK` with paginated list |
| GET | `/api/tickets/{id}` | Get ticket details | - | `200 OK` with full ticket + classification + routing |
| GET | `/api/tickets/search` | Search tickets | `q` (keyword) | `200 OK` with matching tickets |
| GET | `/api/analytics/category-distribution` | Category stats | - | `200 OK` with pie chart data |
| GET | `/api/analytics/processing-time` | Avg processing time | - | `200 OK` with metrics |
| GET | `/health` | Health check | - | `200 OK` |

#### Database Schema (query_db) - Denormalized Read Model

```sql
CREATE TABLE ticket_read_model (
    id BIGINT PRIMARY KEY,
    subject VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    user_email VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL, -- PENDING, CLASSIFIED, ROUTED, RESOLVED
    
    -- Classification data
    category VARCHAR(50),
    confidence_score DECIMAL(3,2),
    model_version VARCHAR(100),
    classified_at TIMESTAMP,
    
    -- Routing data
    target_queue VARCHAR(100),
    routed_at TIMESTAMP,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

CREATE INDEX idx_read_category ON ticket_read_model(category);
CREATE INDEX idx_read_status ON ticket_read_model(status);
CREATE INDEX idx_read_created_at ON ticket_read_model(created_at DESC);
CREATE INDEX idx_read_user_email ON ticket_read_model(user_email);

-- Full-text search index
CREATE INDEX idx_read_search ON ticket_read_model USING gin(to_tsvector('english', subject || ' ' || description));
```

#### Event Handlers

```java
@Service
public class TicketReadModelUpdater {
    
    @RabbitListener(queues = "ticket.created")
    public void handleTicketCreated(TicketCreatedEvent event) {
        // Insert new record in read model
    }
    
    @RabbitListener(queues = "ticket.classified")
    public void handleTicketClassified(TicketClassifiedEvent event) {
        // Update classification fields
    }
    
    @RabbitListener(queues = "ticket.routed")
    public void handleTicketRouted(TicketRoutedEvent event) {
        // Update routing fields
    }
}
```

#### Configuration (application.yml)

```yaml
server:
  port: 8084

spring:
  application:
    name: ticket-query-service
  datasource:
    url: jdbc:postgresql://postgres:5432/query_db

pagination:
  default-page-size: 20
  max-page-size: 100
```

---

### 2.5 Web UI Service

**Purpose**: Serve the frontend application and provide user interface.

#### Responsibilities
- Serve static HTML/CSS/JavaScript files
- Provide REST API proxy to backend services (BFF pattern)
- Handle CORS and security headers
- Serve ticket submission form
- Display ticket list and details
- Show real-time queue statistics (future: WebSocket)

#### Technology Stack
- **Framework**: Spring Boot 3.x (Static Resource Server)
- **Frontend**: Vanilla HTML/CSS/JavaScript (or React/Vue in future)
- **Port**: 8080 (Main entry point)

#### API Endpoints (BFF - Backend for Frontend)

| Method | Endpoint | Proxies To | Description |
|--------|----------|------------|-------------|
| POST | `/api/tickets` | Ticket Ingestion Service | Submit ticket |
| GET | `/api/tickets` | Ticket Query Service | List tickets |
| GET | `/api/tickets/{id}` | Ticket Query Service | Get ticket details |
| GET | `/api/analytics/*` | Ticket Query Service | Analytics endpoints |
| GET | `/health` | - | Health check |

#### Static Files Structure

```
src/main/resources/static/
├── index.html              # Ticket submission form
├── tickets.html            # Ticket list view
├── ticket-detail.html      # Single ticket view
├── css/
│   └── styles.css          # Application styles
├── js/
│   ├── app.js              # Main application logic
│   ├── api-client.js       # REST API wrapper
│   └── components.js       # Reusable UI components
└── assets/
    └── logo.png
```

#### Configuration (application.yml)

```yaml
server:
  port: 8080

spring:
  application:
    name: web-ui-service
  web:
    resources:
      static-locations: classpath:/static/

# Backend service URLs (for BFF proxy)
services:
  ticket-ingestion: http://ticket-ingestion-service:8081
  ticket-query: http://ticket-query-service:8084
```

---

### 2.6 Notification Service (Future)

**Purpose**: Send notifications to users and support agents about ticket updates.

#### Responsibilities (Phase 2)
- Consume ticket events (created, classified, routed, resolved)
- Send email notifications to ticket submitters
- Send Slack/Teams notifications to support agents
- Manage notification preferences
- Track notification delivery status

#### Technology Stack
- **Framework**: Spring Boot 3.x
- **Database**: PostgreSQL (notifications_db)
- **Messaging**: RabbitMQ Consumer
- **Email**: JavaMail / SendGrid API
- **Port**: 8085

#### Deferred to Phase 2

---

## 3. Shared Infrastructure

### 3.1 RabbitMQ Message Broker

**Queues**:
- `ticket.pending` - New tickets awaiting classification
- `ticket.classified` - Classified tickets awaiting routing
- `ticket.billing` - Tickets routed to Billing department
- `ticket.tech` - Tickets routed to Tech Support department
- `ticket.general` - Tickets routed to General support
- `ticket.dlq` - Dead Letter Queue for failed messages

**Exchanges**:
- `ticket.events` (Topic Exchange) - All ticket lifecycle events
- `ticket.dlx` (Direct Exchange) - Dead letter exchange

### 3.2 PostgreSQL Databases

Each service has its own database:
- `tickets_db` - Ticket Ingestion Service
- `classification_db` - AI Classification Service
- `routing_db` - Routing Service
- `query_db` - Ticket Query Service (Read Model)

**Note**: All databases run on the same PostgreSQL instance but are logically separated.

### 3.3 External Services

- **Groq AI API**: `https://api.groq.com/v1/chat/completions`
- **Future**: Email service (SendGrid, AWS SES)

---

## 4. Communication Patterns

### 4.1 Synchronous Communication (REST)

Used for:
- Client → Web UI Service
- Web UI Service → Backend Services (BFF pattern)
- AI Classification Service → Ticket Ingestion Service (fetch ticket details)
- Routing Service → Ticket Ingestion Service (update ticket status)

**Pros**: Simple, request-response, easy debugging  
**Cons**: Tight coupling, cascading failures

### 4.2 Asynchronous Communication (Event-Driven)

Used for:
- Ticket Ingestion → AI Classification (via `ticket.pending` queue)
- AI Classification → Routing (via `ticket.classified` queue)
- All services → Ticket Query Service (event sourcing for read model)

**Pros**: Loose coupling, resilience, scalability  
**Cons**: Eventual consistency, complex debugging

### 4.3 Event Flow Diagram

```
[User] → POST /api/tickets → [Web UI Service]
                                    ↓
                            [Ticket Ingestion Service]
                                    ↓ (persist to DB)
                                    ↓ (publish event)
                            [RabbitMQ: ticket.pending]
                                    ↓
                            [AI Classification Service]
                                    ↓ (call Groq API)
                                    ↓ (publish event)
                            [RabbitMQ: ticket.classified]
                                    ↓
                            [Routing Service]
                                    ↓ (apply routing logic)
                                    ↓ (publish to department queue)
                            [RabbitMQ: ticket.billing/tech/general]
                                    ↓
                            [Ticket Query Service] (updates read model)
```

---

## 5. Data Management

### 5.1 Database per Service Pattern

Each microservice owns its database schema and data. No direct database access between services.

**Benefits**:
- Independent scaling
- Technology flexibility (could use MongoDB for one service)
- Clear ownership boundaries

**Challenges**:
- Data duplication (addressed by CQRS read model)
- Distributed transactions (avoided by eventual consistency)

### 5.2 CQRS (Command Query Responsibility Segregation)

- **Write Model**: Ticket Ingestion, AI Classification, Routing services handle commands
- **Read Model**: Ticket Query Service maintains denormalized view for fast queries

### 5.3 Event Sourcing (Partial)

All ticket lifecycle events are published to RabbitMQ and can be replayed to rebuild read models.

---

## 6. Deployment Architecture

### 6.1 Podman Compose Configuration

```yaml
version: '3.8'

services:
  # Infrastructure
  postgres:
    image: postgres:15
    environment:
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    ports:
      - "5432:5432"

  rabbitmq:
    image: rabbitmq:3.12-management
    environment:
      RABBITMQ_DEFAULT_USER: ${RABBITMQ_USERNAME}
      RABBITMQ_DEFAULT_PASS: ${RABBITMQ_PASSWORD}
    ports:
      - "5672:5672"   # AMQP
      - "15672:15672" # Management UI
    volumes:
      - rabbitmq_data:/var/lib/rabbitmq

  # Microservices
  ticket-ingestion-service:
    build: ./ticket-ingestion-service
    ports:
      - "8081:8081"
    environment:
      DB_USERNAME: postgres
      DB_PASSWORD: ${DB_PASSWORD}
      RABBITMQ_USERNAME: ${RABBITMQ_USERNAME}
      RABBITMQ_PASSWORD: ${RABBITMQ_PASSWORD}
    depends_on:
      - postgres
      - rabbitmq

  ai-classification-service:
    build: ./ai-classification-service
    ports:
      - "8082:8082"
    environment:
      DB_USERNAME: postgres
      DB_PASSWORD: ${DB_PASSWORD}
      RABBITMQ_USERNAME: ${RABBITMQ_USERNAME}
      RABBITMQ_PASSWORD: ${RABBITMQ_PASSWORD}
      GROQ_API_KEY: ${GROQ_API_KEY}
    depends_on:
      - postgres
      - rabbitmq

  routing-service:
    build: ./routing-service
    ports:
      - "8083:8083"
    environment:
      DB_USERNAME: postgres
      DB_PASSWORD: ${DB_PASSWORD}
      RABBITMQ_USERNAME: ${RABBITMQ_USERNAME}
      RABBITMQ_PASSWORD: ${RABBITMQ_PASSWORD}
    depends_on:
      - postgres
      - rabbitmq

  ticket-query-service:
    build: ./ticket-query-service
    ports:
      - "8084:8084"
    environment:
      DB_USERNAME: postgres
      DB_PASSWORD: ${DB_PASSWORD}
      RABBITMQ_USERNAME: ${RABBITMQ_USERNAME}
      RABBITMQ_PASSWORD: ${RABBITMQ_PASSWORD}
    depends_on:
      - postgres
      - rabbitmq

  web-ui-service:
    build: ./web-ui-service
    ports:
      - "8080:8080"
    environment:
      TICKET_INGESTION_URL: http://ticket-ingestion-service:8081
      TICKET_QUERY_URL: http://ticket-query-service:8084
    depends_on:
      - ticket-ingestion-service
      - ticket-query-service

volumes:
  postgres_data:
  rabbitmq_data:
```

### 6.2 Project Structure

```
sentinel-ai/
├── compose.yaml
├── .env.example
├── README.md
├── ticket-ingestion-service/
│   ├── src/
│   ├── pom.xml
│   └── Containerfile
├── ai-classification-service/
│   ├── src/
│   ├── pom.xml
│   └── Containerfile
├── routing-service/
│   ├── src/
│   ├── pom.xml
│   └── Containerfile
├── ticket-query-service/
│   ├── src/
│   ├── pom.xml
│   └── Containerfile
└── web-ui-service/
    ├── src/
    ├── pom.xml
    └── Containerfile
```

---

## 7. Technology Stack

### 7.1 Backend Services

| Component | Technology | Version |
|-----------|------------|---------|
| Language | Java | 17+ |
| Framework | Spring Boot | 3.2+ |
| Messaging | Spring AMQP | 3.1+ |
| Database | PostgreSQL | 15+ |
| ORM | Spring Data JPA | 3.2+ |
| HTTP Client | RestTemplate / WebClient | - |
| Logging | SLF4J + Logback | - |
| Metrics | Micrometer + Prometheus | - |

### 7.2 Infrastructure

| Component | Technology | Version |
|-----------|------------|---------|
| Message Broker | RabbitMQ | 3.12+ |
| Database | PostgreSQL | 15+ |
| Containerization | Podman | 4.0+ |
| Orchestration | Podman Compose | 1.0+ |

### 7.3 External Services

| Service | Provider | Purpose |
|---------|----------|---------|
| AI/LLM | Groq API | Ticket classification |

### 7.4 Frontend

| Component | Technology |
|-----------|------------|
| HTML/CSS/JS | Vanilla (MVP) |
| Future | React or Vue.js |

---

## 8. Cross-Cutting Concerns

### 8.1 Observability

Each service exposes:
- **Logs**: JSON format to stdout
- **Metrics**: Prometheus endpoint at `/actuator/prometheus`
- **Health**: Health check at `/actuator/health`
- **Tracing**: Correlation IDs in headers (future: Zipkin/Jaeger)

### 8.2 Security

- **API Keys**: Stored in environment variables
- **Database Credentials**: Externalized configuration
- **HTTPS**: Required for external API calls (Groq)
- **Input Validation**: All REST endpoints
- **Future**: OAuth2/JWT for authentication

### 8.3 Resilience

- **Retry Logic**: Exponential backoff for external API calls
- **Circuit Breaker**: Prevent cascading failures (future: Resilience4j)
- **Dead Letter Queue**: Failed messages routed to DLQ
- **Health Checks**: Liveness and readiness probes

### 8.4 Configuration Management

- **Environment Variables**: For secrets and environment-specific config
- **Spring Profiles**: `dev`, `test`, `prod`
- **Future**: Spring Cloud Config Server

---

## 9. Migration Path (Monolith → Microservices)

### Phase 1: Monolith (MVP)
- Single Spring Boot application
- All logic in one codebase
- Single database

### Phase 2: Modular Monolith
- Separate packages for each domain
- Clear module boundaries
- Shared database

### Phase 3: Microservices (This Document)
- Extract modules into separate services
- Database per service
- Event-driven communication

### Phase 4: Advanced Microservices
- API Gateway (Spring Cloud Gateway)
- Service Discovery (Eureka)
- Distributed Tracing (Zipkin)
- Centralized Configuration (Config Server)

---

## 10. Next Steps

1. **Implement Ticket Ingestion Service** (Week 1)
2. **Implement AI Classification Service** (Week 2)
3. **Implement Routing Service** (Week 2)
4. **Implement Ticket Query Service** (Week 3)
5. **Implement Web UI Service** (Week 3)
6. **Integration Testing** (Week 4)
7. **Deployment & Documentation** (Week 4)

---

**Document Version**: 1.0  
**Last Updated**: 2025-12-05  
**Author**: Omar Elrfaay
