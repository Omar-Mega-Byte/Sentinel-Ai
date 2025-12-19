# Software Requirements Specification
## For Sentinel AI - Auto-Triage Support System

Version 1.0  
Prepared by Development Team  
Sentinel AI Organization  
2025-12-05

## Table of Contents
<!-- TOC -->
* [1. Introduction](#1-introduction)
    * [1.1 Document Purpose](#11-document-purpose)
    * [1.2 Product Scope](#12-product-scope)
    * [1.3 Definitions, Acronyms, and Abbreviations](#13-definitions-acronyms-and-abbreviations)
    * [1.4 References](#14-references)
    * [1.5 Document Overview](#15-document-overview)
* [2. Product Overview](#2-product-overview)
    * [2.1 Product Perspective](#21-product-perspective)
    * [2.2 Product Functions](#22-product-functions)
    * [2.3 Product Constraints](#23-product-constraints)
    * [2.4 User Characteristics](#24-user-characteristics)
    * [2.5 Assumptions and Dependencies](#25-assumptions-and-dependencies)
    * [2.6 Apportioning of Requirements](#26-apportioning-of-requirements)
* [3. Requirements](#3-requirements)
    * [3.1 External Interfaces](#31-external-interfaces)
    * [3.2 Functional](#32-functional)
    * [3.3 Quality of Service](#33-quality-of-service)
    * [3.4 Compliance](#34-compliance)
    * [3.5 Design and Implementation](#35-design-and-implementation)
    * [3.6 AI/ML](#36-aiml)
* [4. Verification](#4-verification)
* [5. Appendixes](#5-appendixes)
<!-- TOC -->

## Revision History

| Name | Date | Reason For Changes | Version |
|------|------|--------------------|---------|
| Omar Elrfaay | 2025-12-05 | Initial SRS creation | 1.0 |

## 1. Introduction

This Software Requirements Specification defines the complete functional and non-functional requirements for the Sentinel AI Auto-Triage Support System. The document establishes what the system must accomplish, the constraints under which it operates, and how compliance will be verified.

### 1.1 Document Purpose

This SRS defines the functional and non-functional requirements for the Sentinel AI Auto-Triage Support System, a full-stack application that uses AI to automatically classify and route customer support tickets. The primary audiences for this document are:

- **Backend Engineers**: Implementing the Spring Boot API, RabbitMQ integration, and PostgreSQL data layer
- **Frontend Engineers**: Building the web UI for ticket submission and queue monitoring
- **AI/ML Engineers**: Integrating the Groq LLM API for ticket classification
- **QA Engineers**: Designing test cases and verification procedures
- **DevOps Engineers**: Setting up Podman containerization and deployment infrastructure

This document focuses on **what** the system must do, not **how** it will be implemented. Design decisions and architectural details are deferred to separate design documents.

### 1.2 Product Scope

**Product Name**: Sentinel AI Auto-Triage Support System  
**Version**: 1.0

**Purpose**: The Sentinel AI system automates the classification and routing of customer support tickets using generative AI, reducing manual triage time and improving response efficiency for support teams.

**Key Capabilities**:
- Accept support tickets via REST API and web UI
- Automatically classify tickets into categories (Billing, Tech Support, General) using AI
- Route tickets to appropriate department queues via RabbitMQ
- Provide confidence-based fallback routing for ambiguous tickets
- Persist all ticket data and classification results in PostgreSQL
- Display real-time queue status and ticket history

**In Scope**:
- Full-stack web application (Frontend + Backend + AI integration)
- REST API for ticket management
- RabbitMQ-based asynchronous message processing
- PostgreSQL database for persistent storage
- Groq AI integration for text classification
- Podman containerization for local development and deployment

**Out of Scope**:
- Advanced user authentication (OAuth, SSO)
- Email server integration for ticket ingestion
- Payment processing or billing systems
- Mobile applications (iOS/Android)
- Multi-tenant architecture
- Real-time chat or websocket support

**Business Objectives**:
- Reduce average ticket triage time by 70%
- Improve ticket routing accuracy to 85%+
- Demonstrate modern backend engineering patterns (event-driven architecture, AI integration)

### 1.3 Definitions, Acronyms, and Abbreviations

| Term | Definition |
|------|------------|
| AI | Artificial Intelligence - Machine learning models capable of text understanding and classification |
| API | Application Programming Interface - HTTP endpoints for programmatic access to system functions |
| Groq | High-speed AI inference provider offering free-tier access to Llama models |
| JDBC | Java Database Connectivity - Standard API for database access in Java |
| LLM | Large Language Model - AI model trained on text data for natural language understanding |
| Podman | Daemonless container engine compatible with Docker, used for containerization |
| PostgreSQL | Open-source relational database management system |
| RabbitMQ | Open-source message broker implementing AMQP protocol |
| REST | Representational State Transfer - Architectural style for web APIs |
| SRS | Software Requirements Specification - This document |
| Ticket | A customer support request containing subject, description, and metadata |
| Triage | The process of classifying and routing tickets to appropriate departments |
| UI | User Interface - The visual components through which users interact with the system |

### 1.4 References

| Reference | Type | Location |
|-----------|------|----------|
| Spring Boot Documentation v3.x | Informative | https://spring.io/projects/spring-boot |
| RabbitMQ Documentation | Informative | https://www.rabbitmq.com/documentation.html |
| PostgreSQL 15 Documentation | Informative | https://www.postgresql.org/docs/15/ |
| Groq API Documentation | Normative | https://console.groq.com/docs |
| Podman Documentation | Informative | https://docs.podman.io/ |
| REST API Design Best Practices | Informative | https://restfulapi.net/ |

### 1.5 Document Overview

This SRS is organized into five major sections:

- **Section 1 (Introduction)**: Provides context, purpose, and document organization
- **Section 2 (Product Overview)**: Describes the system's context, constraints, users, and high-level functions
- **Section 3 (Requirements)**: Specifies detailed functional and non-functional requirements with unique identifiers
- **Section 4 (Verification)**: Defines how each requirement will be tested and validated
- **Section 5 (Appendixes)**: Contains supporting diagrams, data models, and reference materials

Requirements use the keywords **shall** (mandatory), **should** (recommended), and **may** (optional) per RFC 2119 conventions. Each requirement has a unique ID in the format `REQ-[AREA]-[NNN]` for traceability.

## 2. Product Overview

### 2.1 Product Perspective

Sentinel AI is a **new, standalone system** designed to demonstrate modern backend engineering practices combined with AI capabilities. It is not replacing an existing system nor is it part of a larger product family.

**System Context**:
```
┌─────────────┐
│   End User  │
└──────┬──────┘
       │ HTTP
       ▼
┌─────────────────────────────────────────┐
│     Sentinel AI Application             │
│  ┌───────────┐  ┌──────────┐           │
│  │  Web UI   │  │ REST API │           │
│  └─────┬─────┘  └────┬─────┘           │
│        │             │                  │
│        └─────────────┘                  │
│                │                        │
│         ┌──────▼──────┐                │
│         │  RabbitMQ   │                │
│         │   Queues    │                │
│         └──────┬──────┘                │
│                │                        │
│         ┌──────▼──────┐                │
│         │   Worker    │──┐             │
│         │  (Consumer) │  │             │
│         └─────────────┘  │             │
│                          │             │
│         ┌────────────────▼───┐         │
│         │   PostgreSQL DB    │         │
│         └────────────────────┘         │
└─────────────────┬───────────────────────┘
                  │ HTTPS
                  ▼
         ┌────────────────┐
         │   Groq AI API  │
         │  (External)    │
         └────────────────┘
```

**External Dependencies**:
- **Groq AI API**: Third-party service for LLM inference (free tier)
- **PostgreSQL**: Self-hosted database
- **RabbitMQ**: Self-hosted message broker

**Ownership**: The Sentinel AI development team owns all components except the external Groq API.

### 2.2 Product Functions

The system provides the following major functional areas:

1. **Ticket Submission**
   - Accept tickets via REST API (`POST /api/tickets`)
   - Validate ticket data (subject, description, user email)
   - Persist tickets to database with `PENDING` status
   - Publish ticket to RabbitMQ pending queue

2. **AI-Powered Classification**
   - Consume tickets from pending queue
   - Send ticket content to Groq AI with classification prompt
   - Parse AI response for category and confidence score
   - Handle AI service failures gracefully

3. **Intelligent Routing**
   - Route high-confidence tickets to department-specific queues
   - Send low-confidence tickets to general queue
   - Update ticket status to `TRIAGED` in database
   - Record classification metadata (category, confidence, timestamp)

4. **Web Interface**
   - Display ticket submission form
   - Show ticket list with filtering by category
   - Display ticket details and classification results
   - Provide queue status dashboard

5. **Data Persistence**
   - Store all tickets with full audit trail
   - Track ticket lifecycle (PENDING → TRIAGED → RESOLVED)
   - Record AI classification decisions
   - Maintain queue statistics

### 2.3 Product Constraints

The following constraints are **mandatory** and shape the system's design:

**Technology Stack Constraints**:
- **REQ-CONST-001**: The backend shall be implemented using Java 17+ with Spring Boot 3.x framework
- **REQ-CONST-002**: The message broker shall be RabbitMQ 3.12+
- **REQ-CONST-003**: The database shall be PostgreSQL 15+
- **REQ-CONST-004**: The containerization shall use Podman (not Docker)
- **REQ-CONST-005**: The AI provider shall be Groq API (free tier) using Llama 3 or compatible model

**Architectural Constraints**:
- **REQ-CONST-006**: The system shall be deployed as a single monolithic application (not microservices)
- **REQ-CONST-007**: The frontend shall be served from the same Spring Boot application (no separate frontend server)
- **REQ-CONST-008**: All components (App, RabbitMQ, PostgreSQL) shall be orchestrated via `podman-compose`

**Resource Constraints**:
- **REQ-CONST-009**: The system shall operate within Groq's free tier limits (30 requests/minute)
- **REQ-CONST-010**: The application shall run on a single machine with 4GB RAM minimum

**Security Constraints**:
- **REQ-CONST-011**: All external API calls (Groq) shall use HTTPS
- **REQ-CONST-012**: Database credentials shall be externalized via environment variables

### 2.4 User Characteristics

**User Class 1: End User (Ticket Submitter)**
- **Expertise**: Non-technical, general public
- **Access Level**: Public (no authentication required for MVP)
- **Frequency**: Occasional (submits 1-2 tickets per month)
- **Goals**: Submit support requests quickly and receive confirmation
- **Accessibility**: Must support keyboard navigation and screen readers (WCAG 2.1 Level A minimum)

**User Class 2: Support Agent**
- **Expertise**: Moderate technical knowledge
- **Access Level**: Department-specific (Billing or Tech Support)
- **Frequency**: Daily (processes 20-50 tickets per day)
- **Goals**: View tickets routed to their department, resolve issues efficiently
- **Accessibility**: Standard desktop browser access

**User Class 3: System Administrator**
- **Expertise**: High technical knowledge (backend systems)
- **Access Level**: Full system access (database, RabbitMQ, logs)
- **Frequency**: Daily monitoring, occasional troubleshooting
- **Goals**: Monitor queue health, investigate classification errors, tune AI prompts
- **Accessibility**: Command-line tools and admin dashboards

### 2.5 Assumptions and Dependencies

**Assumptions**:
1. **Network Connectivity**: The system assumes reliable internet access for Groq API calls (99% uptime)
2. **Ticket Volume**: Initial load is estimated at <100 tickets/day (can scale to 1000/day)
3. **Language**: All tickets are in English (no multi-language support in v1.0)
4. **AI Accuracy**: Groq's Llama 3 model can achieve 80%+ classification accuracy with proper prompting
5. **Browser Support**: Users access the web UI via modern browsers (Chrome, Firefox, Safari, Edge - last 2 versions)

**Dependencies**:
1. **Groq API Availability**: System functionality depends on Groq's free tier remaining available and stable
   - **Impact if False**: Tickets will queue indefinitely; manual triage required
   - **Mitigation**: Implement retry logic and dead-letter queue
2. **RabbitMQ Stability**: Message processing depends on RabbitMQ running continuously
   - **Impact if False**: Ticket processing halts; data loss risk
   - **Mitigation**: Use persistent queues and message acknowledgments
3. **PostgreSQL Availability**: All data persistence depends on database uptime
   - **Impact if False**: Cannot accept new tickets; read-only mode
   - **Mitigation**: Implement database health checks and graceful degradation

### 2.6 Apportioning of Requirements

Requirements are allocated across system components and release phases as follows:

| Requirement Area | Component | Release Phase |
|------------------|-----------|---------------|
| Ticket Submission API | Backend (Spring Boot) | Phase 1 (MVP) |
| Database Schema | PostgreSQL | Phase 1 (MVP) |
| RabbitMQ Queue Setup | Message Broker | Phase 1 (MVP) |
| AI Classification Worker | Backend (Spring Boot) | Phase 1 (MVP) |
| Groq API Integration | Backend (Spring Boot) | Phase 1 (MVP) |
| Web UI (Submission Form) | Frontend | Phase 1 (MVP) |
| Web UI (Ticket List) | Frontend | Phase 1 (MVP) |
| Containerization | Podman/Compose | Phase 1 (MVP) |
| User Authentication | Backend | Phase 2 (Future) |
| Email Notifications | Backend | Phase 2 (Future) |
| Advanced Analytics | Frontend/Backend | Phase 2 (Future) |

**Deferred Requirements** (Not in v1.0):
- User login and role-based access control
- Email-based ticket submission
- Ticket assignment and resolution workflow
- Performance metrics dashboard
- Multi-language support

## 3. Requirements

### 3.1 External Interfaces

#### 3.1.1 User Interfaces

**REQ-UI-001: Ticket Submission Form**
- **Statement**: The system shall provide a web form with fields for Subject (max 200 chars), Description (max 2000 chars), and User Email (validated format)
- **Rationale**: Enables end users to submit tickets without technical knowledge
- **Acceptance Criteria**: Form validates input client-side, displays error messages for invalid data, submits via AJAX without page reload
- **Verification Method**: Manual testing with valid/invalid inputs

**REQ-UI-002: Ticket List View**
- **Statement**: The system shall display a paginated list of tickets showing ID, Subject, Category, Status, and Timestamp
- **Rationale**: Allows users and agents to view ticket history
- **Acceptance Criteria**: List loads within 2 seconds, supports filtering by Category (Billing/Tech/General), pagination shows 20 tickets per page
- **Verification Method**: Manual testing with 100+ ticket dataset

**REQ-UI-003: Responsive Design**
- **Statement**: The UI shall be responsive and functional on desktop (1920x1080), tablet (768x1024), and mobile (375x667) viewports
- **Rationale**: Ensures accessibility across devices
- **Acceptance Criteria**: No horizontal scrolling, touch-friendly buttons (min 44x44px), readable text without zooming
- **Verification Method**: Browser DevTools responsive mode testing

**REQ-UI-004: Accessibility**
- **Statement**: The UI shall meet WCAG 2.1 Level A standards including keyboard navigation, ARIA labels, and 4.5:1 text contrast ratio
- **Rationale**: Legal compliance and inclusive design
- **Acceptance Criteria**: All interactive elements reachable via Tab key, form errors announced to screen readers, passes axe DevTools audit
- **Verification Method**: Automated accessibility testing (axe) + manual screen reader testing

#### 3.1.2 Hardware Interfaces

**REQ-HW-001: Server Requirements**
- **Statement**: The system shall run on x86_64 or ARM64 architecture with minimum 4GB RAM and 20GB storage
- **Rationale**: Defines deployment hardware baseline
- **Acceptance Criteria**: Application starts successfully on specified hardware, handles 100 concurrent requests
- **Verification Method**: Deployment testing on target hardware

#### 3.1.3 Software Interfaces

**REQ-INT-001: Groq API Integration**
- **Statement**: The system shall communicate with Groq API via HTTPS POST requests to `https://api.groq.com/v1/chat/completions` using API key authentication
- **Rationale**: Required for AI classification functionality
- **Acceptance Criteria**: Successful API calls return JSON with classification results, handles 429 rate limit errors, timeout after 10 seconds
- **Verification Method**: Integration testing with live Groq API

**REQ-INT-002: PostgreSQL Database**
- **Statement**: The system shall connect to PostgreSQL via JDBC using connection pooling (HikariCP) with max 10 connections
- **Rationale**: Efficient database resource management
- **Acceptance Criteria**: Connection pool initializes on startup, handles connection failures gracefully, logs connection metrics
- **Verification Method**: Load testing with connection pool monitoring

**REQ-INT-003: RabbitMQ Messaging**
- **Statement**: The system shall connect to RabbitMQ on port 5672 using AMQP 0-9-1 protocol with durable queues and persistent messages
- **Rationale**: Ensures message durability and reliable delivery
- **Acceptance Criteria**: Messages survive RabbitMQ restart, consumer acknowledges messages only after successful processing
- **Verification Method**: Chaos testing (restart RabbitMQ mid-processing)

### 3.2 Functional

#### 3.2.1 Ticket Submission

**REQ-FUNC-001: Accept Ticket via API**
- **Statement**: The system shall expose `POST /api/tickets` endpoint accepting JSON `{"subject": "string", "description": "string", "userEmail": "string"}`
- **Rationale**: Provides programmatic ticket creation
- **Acceptance Criteria**: Returns 201 Created with ticket ID on success, 400 Bad Request for invalid data, 500 Internal Server Error for system failures
- **Verification Method**: Automated API testing (Postman/RestAssured)

**REQ-FUNC-002: Validate Ticket Data**
- **Statement**: The system shall reject tickets with empty subject/description, invalid email format, or subject >200 chars / description >2000 chars
- **Rationale**: Ensures data quality
- **Acceptance Criteria**: Returns 400 with specific error message (e.g., "Subject is required"), does not persist invalid tickets
- **Verification Method**: Automated validation testing

**REQ-FUNC-003: Persist Ticket to Database**
- **Statement**: Upon valid ticket submission, the system shall insert a record into the `tickets` table with auto-generated ID, status `PENDING`, and current timestamp
- **Rationale**: Permanent record of all tickets
- **Acceptance Criteria**: Database transaction commits before API response, ticket retrievable via `GET /api/tickets/{id}`
- **Verification Method**: Database inspection after API call

**REQ-FUNC-004: Publish to Pending Queue**
- **Statement**: After persisting ticket, the system shall publish ticket ID to RabbitMQ queue `ticket.pending` with persistent delivery mode
- **Rationale**: Triggers asynchronous processing
- **Acceptance Criteria**: Message appears in queue within 100ms, survives application restart
- **Verification Method**: RabbitMQ Management UI inspection

#### 3.2.2 AI Classification

**REQ-FUNC-005: Consume Pending Queue**
- **Statement**: A background worker shall consume messages from `ticket.pending` queue with prefetch count of 1
- **Rationale**: Processes tickets asynchronously
- **Acceptance Criteria**: Worker starts on application startup, processes messages sequentially, acknowledges only after successful routing
- **Verification Method**: Log inspection + queue monitoring

**REQ-FUNC-006: Call Groq AI for Classification**
- **Statement**: For each ticket, the worker shall send a prompt to Groq API: "Classify this support ticket into one of: Billing, Tech Support, or General. Ticket: {description}. Respond with JSON: {\"category\": \"...\", \"confidence\": 0.0-1.0}"
- **Rationale**: Leverages AI for intelligent classification
- **Acceptance Criteria**: API call includes ticket description, parses JSON response, handles non-JSON responses gracefully
- **Verification Method**: Integration testing with mocked/live Groq API

**REQ-FUNC-007: Parse AI Response**
- **Statement**: The system shall extract `category` (Billing/Tech Support/General) and `confidence` (0.0-1.0) from Groq's JSON response
- **Rationale**: Structured data for routing logic
- **Acceptance Criteria**: Handles missing fields (defaults to General/0.0), logs parsing errors, validates category is one of allowed values
- **Verification Method**: Unit testing with sample responses

#### 3.2.3 Routing Logic

**REQ-FUNC-008: Route High-Confidence Tickets**
- **Statement**: If AI confidence ≥ 0.6 and category is Billing or Tech Support, the system shall publish ticket ID to `ticket.billing` or `ticket.tech` queue respectively
- **Rationale**: Accurate tickets routed to specialists
- **Acceptance Criteria**: Ticket appears in correct department queue, database updated with category
- **Verification Method**: Integration testing with confidence threshold scenarios

**REQ-FUNC-009: Route Low-Confidence Tickets**
- **Statement**: If AI confidence < 0.6 or category is General, the system shall publish ticket ID to `ticket.general` queue
- **Rationale**: Ambiguous tickets handled by general support
- **Acceptance Criteria**: Ticket routed to general queue, confidence score logged
- **Verification Method**: Integration testing with low-confidence scenarios

**REQ-FUNC-010: Update Ticket Status**
- **Statement**: After routing, the system shall update ticket status to `TRIAGED`, set `category` and `confidence_score` fields, and record `triaged_at` timestamp
- **Rationale**: Audit trail of classification decisions
- **Acceptance Criteria**: Database update commits before queue acknowledgment, fields populated correctly
- **Verification Method**: Database inspection after routing

**REQ-FUNC-011: Handle AI Failures**
- **Statement**: If Groq API call fails (timeout, 5xx error, rate limit), the system shall retry up to 3 times with exponential backoff (1s, 2s, 4s), then route to `ticket.general` queue
- **Rationale**: Graceful degradation ensures no ticket loss
- **Acceptance Criteria**: Retry attempts logged, ticket eventually routed after max retries, no duplicate processing
- **Verification Method**: Chaos testing (simulate Groq API failures)

#### 3.2.4 Ticket Retrieval

**REQ-FUNC-012: Get All Tickets**
- **Statement**: The system shall expose `GET /api/tickets` endpoint returning paginated JSON array of tickets with fields: id, subject, description, userEmail, category, status, confidence, createdAt, triagedAt
- **Rationale**: Enables ticket list display
- **Acceptance Criteria**: Supports query params `page` (default 0), `size` (default 20), `category` (optional filter), returns total count in response
- **Verification Method**: Automated API testing

**REQ-FUNC-013: Get Single Ticket**
- **Statement**: The system shall expose `GET /api/tickets/{id}` endpoint returning single ticket JSON or 404 if not found
- **Rationale**: Enables ticket detail view
- **Acceptance Criteria**: Returns full ticket data including classification metadata
- **Verification Method**: Automated API testing

### 3.3 Quality of Service

#### 3.3.1 Performance

**REQ-PERF-001: API Response Time**
- **Statement**: The `POST /api/tickets` endpoint shall respond within 500ms at 95th percentile under load of 10 requests/second
- **Rationale**: Ensures responsive user experience
- **Acceptance Criteria**: Load test with 100 concurrent users shows p95 latency <500ms
- **Verification Method**: JMeter load testing

**REQ-PERF-002: End-to-End Processing Time**
- **Statement**: Ticket processing (submission → AI classification → routing) shall complete within 5 seconds at 90th percentile
- **Rationale**: Timely ticket triage
- **Acceptance Criteria**: Timestamp difference between `created_at` and `triaged_at` <5s for 90% of tickets
- **Verification Method**: Database query analysis after load test

**REQ-PERF-003: Database Query Performance**
- **Statement**: The `GET /api/tickets` endpoint shall execute database queries in <100ms for datasets up to 10,000 tickets
- **Rationale**: Scalable ticket retrieval
- **Acceptance Criteria**: Database indexes on `category`, `status`, `created_at` fields, query execution plan shows index usage
- **Verification Method**: Database profiling (EXPLAIN ANALYZE)

#### 3.3.2 Security

**REQ-SEC-001: API Input Validation**
- **Statement**: The system shall sanitize all user inputs to prevent SQL injection, XSS, and command injection attacks
- **Rationale**: Protect against common web vulnerabilities
- **Acceptance Criteria**: Parameterized SQL queries, HTML escaping in UI, input length limits enforced
- **Verification Method**: OWASP ZAP security scanning

**REQ-SEC-002: Secrets Management**
- **Statement**: The system shall not hardcode API keys, database passwords, or other secrets in source code; shall load from environment variables
- **Rationale**: Prevent credential leakage
- **Acceptance Criteria**: No secrets in Git history, application fails to start if required env vars missing
- **Verification Method**: Code review + secret scanning (git-secrets)

**REQ-SEC-003: HTTPS for External APIs**
- **Statement**: All calls to Groq API shall use HTTPS with certificate validation enabled
- **Rationale**: Protect data in transit
- **Acceptance Criteria**: TLS 1.2+ required, certificate validation not disabled
- **Verification Method**: Network traffic inspection (Wireshark)

#### 3.3.3 Reliability

**REQ-REL-001: Message Durability**
- **Statement**: RabbitMQ messages shall be persistent and survive broker restarts
- **Rationale**: Prevent ticket loss during failures
- **Acceptance Criteria**: Messages marked as persistent, queues declared as durable, messages remain after RabbitMQ restart
- **Verification Method**: Chaos testing (restart RabbitMQ with unprocessed messages)

**REQ-REL-002: Database Transactions**
- **Statement**: Ticket creation shall use database transactions ensuring atomicity (ticket insert + queue publish both succeed or both fail)
- **Rationale**: Data consistency
- **Acceptance Criteria**: No orphaned tickets in database without corresponding queue message
- **Verification Method**: Fault injection testing (kill process mid-transaction)

**REQ-REL-003: Idempotent Processing**
- **Statement**: The classification worker shall handle duplicate messages idempotently (processing same ticket ID twice produces same result)
- **Rationale**: Prevent duplicate routing in case of message redelivery
- **Acceptance Criteria**: Worker checks ticket status before processing, skips if already `TRIAGED`
- **Verification Method**: Manual message redelivery testing

#### 3.3.4 Availability

**REQ-AVAIL-001: Application Uptime**
- **Statement**: The system shall target 99% uptime during business hours (8am-8pm local time)
- **Rationale**: Ensures service availability when users need it
- **Acceptance Criteria**: Planned maintenance outside business hours, health check endpoint `/actuator/health` returns 200 OK
- **Verification Method**: Uptime monitoring (Prometheus/Grafana)

**REQ-AVAIL-002: Graceful Degradation**
- **Statement**: If Groq API is unavailable, the system shall continue accepting tickets and queue them for later processing
- **Rationale**: Partial functionality better than total failure
- **Acceptance Criteria**: Tickets remain in `PENDING` status, worker retries periodically, UI shows "Classification in progress" message
- **Verification Method**: Simulate Groq API downtime

#### 3.3.5 Observability

**REQ-OBS-001: Application Logging**
- **Statement**: The system shall log all ticket submissions, AI API calls, routing decisions, and errors to stdout in JSON format with fields: timestamp, level, message, ticketId, category, confidence
- **Rationale**: Enables debugging and audit trail
- **Acceptance Criteria**: Logs parseable by standard tools (jq, Logstash), no PII (email addresses) in logs
- **Verification Method**: Log inspection + PII scanning

**REQ-OBS-002: Metrics Exposure**
- **Statement**: The system shall expose Prometheus metrics at `/actuator/prometheus` including: tickets_created_total, tickets_triaged_total, ai_api_calls_total, ai_api_errors_total, queue_depth (per queue)
- **Rationale**: Enables performance monitoring
- **Acceptance Criteria**: Metrics updated in real-time, include labels for category and status
- **Verification Method**: Prometheus scraping + Grafana dashboard

**REQ-OBS-003: Health Checks**
- **Statement**: The system shall expose `/actuator/health` endpoint reporting UP/DOWN status for database, RabbitMQ, and Groq API connectivity
- **Rationale**: Enables automated health monitoring
- **Acceptance Criteria**: Returns 200 OK if all dependencies healthy, 503 Service Unavailable otherwise, includes details for each dependency
- **Verification Method**: Health check testing with dependency failures

### 3.4 Compliance

**REQ-COMP-001: Open Source Licensing**
- **Statement**: The system shall use only open-source dependencies with permissive licenses (Apache 2.0, MIT, BSD) or LGPL; no GPL dependencies
- **Rationale**: Avoid viral licensing restrictions
- **Acceptance Criteria**: License scan (mvn license:aggregate-third-party-report) shows no GPL licenses
- **Verification Method**: Automated license scanning in CI/CD

**REQ-COMP-002: Data Retention**
- **Statement**: The system shall retain ticket data for minimum 90 days; no automatic deletion
- **Rationale**: Audit and compliance requirements
- **Acceptance Criteria**: No scheduled deletion jobs, manual deletion requires admin access
- **Verification Method**: Code review + database schema inspection

### 3.5 Design and Implementation

#### 3.5.1 Installation

**REQ-INST-001: Containerization**
- **Statement**: The application shall be packaged as a Podman container image using a `Containerfile` (Dockerfile-compatible)
- **Rationale**: Consistent deployment across environments
- **Acceptance Criteria**: `podman build -t sentinel-ai .` succeeds, image size <500MB, runs on Linux x86_64 and ARM64
- **Verification Method**: Build testing on target platforms

**REQ-INST-002: Compose Orchestration**
- **Statement**: The system shall provide a `compose.yaml` file defining services for app, postgres, and rabbitmq with health checks and volume mounts
- **Rationale**: One-command local deployment
- **Acceptance Criteria**: `podman-compose up` starts all services, app waits for database/RabbitMQ readiness
- **Verification Method**: Fresh deployment testing

**REQ-INST-003: Environment Configuration**
- **Statement**: The application shall accept configuration via environment variables: `DATABASE_URL`, `RABBITMQ_URL`, `GROQ_API_KEY`, `SERVER_PORT`
- **Rationale**: Externalized configuration per 12-factor app principles
- **Acceptance Criteria**: Application fails fast with clear error if required vars missing
- **Verification Method**: Configuration testing with missing/invalid vars

#### 3.5.2 Build and Delivery

**REQ-BUILD-001: Build Automation**
- **Statement**: The project shall use Maven for dependency management and build automation with `mvn clean package` producing an executable JAR
- **Rationale**: Standardized Java build process
- **Acceptance Criteria**: Build succeeds on Java 17+, produces `sentinel-ai-1.0.jar` in `target/` directory
- **Verification Method**: CI/CD pipeline execution

**REQ-BUILD-002: Dependency Management**
- **Statement**: The project shall declare all dependencies in `pom.xml` with explicit versions (no SNAPSHOT or version ranges)
- **Rationale**: Reproducible builds
- **Acceptance Criteria**: `mvn dependency:tree` shows no conflicts, all versions pinned
- **Verification Method**: Dependency analysis

#### 3.5.3 Distribution

**REQ-DIST-001: Single-Node Deployment**
- **Statement**: The system shall run all components (app, database, message broker) on a single host for MVP deployment
- **Rationale**: Simplified initial deployment
- **Acceptance Criteria**: Compose file uses host networking or bridge network, no external load balancer required
- **Verification Method**: Single-host deployment testing

#### 3.5.4 Maintainability

**REQ-MAINT-001: Code Structure**
- **Statement**: The codebase shall follow standard Spring Boot project structure with packages: `controller`, `service`, `repository`, `model`, `config`
- **Rationale**: Familiar structure for Java developers
- **Acceptance Criteria**: Code organized by layer, no circular dependencies
- **Verification Method**: Code review

**REQ-MAINT-002: Documentation**
- **Statement**: The project shall include a `README.md` with setup instructions, API documentation, and architecture diagram
- **Rationale**: Onboarding new developers
- **Acceptance Criteria**: README includes prerequisites, build steps, run instructions, API examples
- **Verification Method**: Documentation review

#### 3.5.5 Reusability

**REQ-REUSE-001: Modular AI Integration**
- **Statement**: The AI classification logic shall be encapsulated in a `ClassificationService` interface to allow swapping Groq with other providers
- **Rationale**: Future-proof AI provider changes
- **Acceptance Criteria**: Interface defines `classify(String text)` method, Groq implementation is one concrete class
- **Verification Method**: Code review + mock implementation test

#### 3.5.6 Portability

**REQ-PORT-001: Cross-Platform Support**
- **Statement**: The containerized application shall run on Linux (Ubuntu 22.04+, RHEL 9+), macOS (Monterey+), and Windows 11 with Podman installed
- **Rationale**: Developer flexibility
- **Acceptance Criteria**: Successful deployment on all three platforms
- **Verification Method**: Multi-platform testing

#### 3.5.7 Cost

**REQ-COST-001: Free Tier Operation**
- **Statement**: The system shall operate entirely within free tiers: Groq API (30 req/min), self-hosted Postgres/RabbitMQ
- **Rationale**: Zero-cost learning project
- **Acceptance Criteria**: No paid subscriptions required, rate limiting prevents exceeding free tier
- **Verification Method**: Cost monitoring over 30-day period

#### 3.5.8 Deadline

**REQ-DEAD-001: MVP Delivery**
- **Statement**: The MVP (Phase 1) shall be completed within 4 weeks from project start
- **Rationale**: Time-boxed learning project
- **Acceptance Criteria**: All Phase 1 requirements implemented and verified
- **Verification Method**: Project milestone tracking

### 3.6 AI/ML

#### 3.6.1 Model Specification

**REQ-ML-001: Model Selection**
- **Statement**: The system shall use Groq's Llama 3 8B model (or latest free-tier equivalent) for ticket classification
- **Rationale**: Balance of performance and cost
- **Acceptance Criteria**: API calls specify model `llama3-8b-8192`, fallback to `mixtral-8x7b-32768` if unavailable
- **Verification Method**: API integration testing

**REQ-ML-002: Classification Accuracy**
- **Statement**: The AI classification shall achieve ≥80% accuracy on a test set of 100 manually labeled tickets
- **Rationale**: Acceptable automation quality
- **Acceptance Criteria**: Confusion matrix shows ≥80% correct classifications across all categories
- **Verification Method**: Offline evaluation with labeled dataset

#### 3.6.2 Data Management

**REQ-ML-003: Training Data**
- **Statement**: The system shall not perform model training; uses pre-trained Groq models via API
- **Rationale**: Leverage existing models
- **Acceptance Criteria**: No training pipeline in codebase
- **Verification Method**: Code review

**REQ-ML-004: Inference Data Storage**
- **Statement**: The system shall store AI prompts and responses in the `classification_logs` table for audit and improvement
- **Rationale**: Enable prompt tuning and debugging
- **Acceptance Criteria**: Table includes fields: ticket_id, prompt, response, confidence, timestamp
- **Verification Method**: Database schema inspection

#### 3.6.3 Guardrails

**REQ-ML-005: Prompt Injection Protection**
- **Statement**: The system shall sanitize ticket descriptions before sending to AI by removing control characters and limiting length to 2000 chars
- **Rationale**: Prevent prompt injection attacks
- **Acceptance Criteria**: Descriptions with newlines, special chars processed correctly, no AI jailbreaking
- **Verification Method**: Security testing with malicious inputs

**REQ-ML-006: Output Validation**
- **Statement**: The system shall validate AI responses to ensure category is one of {Billing, Tech Support, General} and confidence is 0.0-1.0
- **Rationale**: Prevent invalid routing decisions
- **Acceptance Criteria**: Invalid responses logged and defaulted to General/0.0
- **Verification Method**: Unit testing with invalid AI responses

#### 3.6.4 Ethics

**REQ-ML-007: Bias Monitoring**
- **Statement**: The system shall log classification decisions for periodic manual review to detect category bias
- **Rationale**: Ensure fair treatment across ticket types
- **Acceptance Criteria**: Monthly review of classification distribution, no category <5% of total
- **Verification Method**: Statistical analysis of classification logs

**REQ-ML-008: Explainability**
- **Statement**: The system shall store AI confidence scores and display them in the UI to indicate classification certainty
- **Rationale**: Transparency for users and agents
- **Acceptance Criteria**: Ticket detail view shows "Classified as Billing with 85% confidence"
- **Verification Method**: UI testing

#### 3.6.5 Human-in-the-Loop

**REQ-ML-009: Manual Override**
- **Statement**: Support agents shall be able to manually reclassify tickets via UI (future phase)
- **Rationale**: Correct AI errors
- **Acceptance Criteria**: Reclassification updates database and logs original AI decision
- **Verification Method**: Deferred to Phase 2

#### 3.6.6 Model Lifecycle and Operations

**REQ-ML-010: Model Versioning**
- **Statement**: The system shall log the Groq model version used for each classification in the database
- **Rationale**: Track model changes over time
- **Acceptance Criteria**: `classification_logs` table includes `model_version` field
- **Verification Method**: Database schema inspection

**REQ-ML-011: Prompt Versioning**
- **Statement**: The classification prompt shall be externalized to a configuration file (`prompts/classification.txt`) with version tracking
- **Rationale**: Enable prompt tuning without code changes
- **Acceptance Criteria**: Prompt loaded from file, version number in filename
- **Verification Method**: Configuration testing

## 4. Verification

| Requirement ID | Verification Method | Test Artifact | Priority | Status |
|----------------|---------------------|---------------|----------|--------|
| REQ-FUNC-001 | Automated Test | `TicketApiTest.java` | P0 | Pending |
| REQ-FUNC-002 | Automated Test | `TicketValidationTest.java` | P0 | Pending |
| REQ-FUNC-003 | Integration Test | `TicketPersistenceTest.java` | P0 | Pending |
| REQ-FUNC-004 | Integration Test | `RabbitMQPublishTest.java` | P0 | Pending |
| REQ-FUNC-005 | Integration Test | `WorkerConsumerTest.java` | P0 | Pending |
| REQ-FUNC-006 | Integration Test | `GroqApiIntegrationTest.java` | P0 | Pending |
| REQ-FUNC-007 | Automated Test | `AiResponseParserTest.java` | P0 | Pending |
| REQ-FUNC-008 | Integration Test | `HighConfidenceRoutingTest.java` | P0 | Pending |
| REQ-FUNC-009 | Integration Test | `LowConfidenceRoutingTest.java` | P0 | Pending |
| REQ-FUNC-010 | Integration Test | `TicketStatusUpdateTest.java` | P0 | Pending |
| REQ-FUNC-011 | Integration Test | `AiFailureHandlingTest.java` | P1 | Pending |
| REQ-FUNC-012 | Automated Test | `TicketListApiTest.java` | P0 | Pending |
| REQ-FUNC-013 | Automated Test | `TicketDetailApiTest.java` | P0 | Pending |
| REQ-PERF-001 | Load Test | JMeter test plan | P1 | Pending |
| REQ-PERF-002 | Performance Test | End-to-end timing analysis | P1 | Pending |
| REQ-PERF-003 | Database Profiling | EXPLAIN ANALYZE queries | P2 | Pending |
| REQ-SEC-001 | Security Scan | OWASP ZAP report | P0 | Pending |
| REQ-SEC-002 | Code Review | Secret scanning results | P0 | Pending |
| REQ-SEC-003 | Network Inspection | Wireshark capture | P1 | Pending |
| REQ-REL-001 | Chaos Test | RabbitMQ restart test | P1 | Pending |
| REQ-REL-002 | Fault Injection | Transaction rollback test | P1 | Pending |
| REQ-REL-003 | Manual Test | Duplicate message test | P2 | Pending |
| REQ-AVAIL-001 | Monitoring | 30-day uptime report | P2 | Pending |
| REQ-AVAIL-002 | Chaos Test | Groq API downtime simulation | P1 | Pending |
| REQ-OBS-001 | Log Inspection | Log format validation | P1 | Pending |
| REQ-OBS-002 | Metrics Test | Prometheus scrape test | P1 | Pending |
| REQ-OBS-003 | Health Check Test | Dependency failure test | P1 | Pending |
| REQ-COMP-001 | License Scan | Maven license report | P0 | Pending |
| REQ-COMP-002 | Code Review | Data retention policy review | P2 | Pending |
| REQ-INST-001 | Build Test | Multi-platform container build | P0 | Pending |
| REQ-INST-002 | Deployment Test | Fresh compose deployment | P0 | Pending |
| REQ-INST-003 | Configuration Test | Env var validation test | P0 | Pending |
| REQ-BUILD-001 | CI/CD Test | Maven build pipeline | P0 | Pending |
| REQ-BUILD-002 | Dependency Analysis | Dependency tree inspection | P1 | Pending |
| REQ-ML-001 | Integration Test | Model selection test | P0 | Pending |
| REQ-ML-002 | Offline Evaluation | Accuracy test on labeled dataset | P1 | Pending |
| REQ-ML-005 | Security Test | Prompt injection test | P0 | Pending |
| REQ-ML-006 | Unit Test | Output validation test | P0 | Pending |
| REQ-ML-007 | Manual Review | Monthly bias analysis | P2 | Pending |
| REQ-ML-010 | Database Inspection | Model version logging test | P1 | Pending |
| REQ-ML-011 | Configuration Test | Prompt file loading test | P1 | Pending |
| REQ-UI-001 | Manual Test | Form submission test | P0 | Pending |
| REQ-UI-002 | Manual Test | Ticket list display test | P0 | Pending |
| REQ-UI-003 | Responsive Test | Multi-device testing | P1 | Pending |
| REQ-UI-004 | Accessibility Test | axe DevTools + screen reader | P1 | Pending |

**Test Environment**:
- **Unit Tests**: JUnit 5, Mockito
- **Integration Tests**: Spring Boot Test, Testcontainers (Postgres, RabbitMQ)
- **Load Tests**: Apache JMeter
- **Security Tests**: OWASP ZAP, git-secrets
- **UI Tests**: Selenium WebDriver (for automated UI tests in Phase 2)

**Acceptance Criteria**:
- All P0 tests must pass before MVP release
- P1 tests should pass (can be addressed post-release)
- P2 tests are nice-to-have

## 5. Appendixes

### Appendix A: Database Schema

```sql
CREATE TABLE tickets (
    id BIGSERIAL PRIMARY KEY,
    subject VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    user_email VARCHAR(255) NOT NULL,
    category VARCHAR(50), -- Billing, Tech Support, General
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, TRIAGED, RESOLVED
    confidence_score DECIMAL(3,2), -- 0.00-1.00
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    triaged_at TIMESTAMP,
    resolved_at TIMESTAMP
);

CREATE INDEX idx_tickets_category ON tickets(category);
CREATE INDEX idx_tickets_status ON tickets(status);
CREATE INDEX idx_tickets_created_at ON tickets(created_at DESC);

CREATE TABLE classification_logs (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL REFERENCES tickets(id),
    prompt TEXT NOT NULL,
    response TEXT NOT NULL,
    model_version VARCHAR(100),
    confidence DECIMAL(3,2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

### Appendix B: RabbitMQ Queue Configuration

```yaml
Queues:
  - Name: ticket.pending
    Durable: true
    Auto-delete: false
    Arguments:
      x-message-ttl: 3600000 # 1 hour
      x-dead-letter-exchange: ticket.dlx

  - Name: ticket.billing
    Durable: true
    Auto-delete: false

  - Name: ticket.tech
    Durable: true
    Auto-delete: false

  - Name: ticket.general
    Durable: true
    Auto-delete: false

  - Name: ticket.dlq
    Durable: true
    Auto-delete: false

Exchanges:
  - Name: ticket.dlx
    Type: direct
    Bindings:
      - Queue: ticket.dlq
        Routing-key: failed
```

### Appendix C: API Examples

**Submit Ticket**:
```bash
curl -X POST http://localhost:8080/api/tickets \
  -H "Content-Type: application/json" \
  -d '{
    "subject": "Cannot access my account",
    "description": "I forgot my password and the reset link is not working",
    "userEmail": "user@example.com"
  }'

# Response:
{
  "id": 123,
  "subject": "Cannot access my account",
  "status": "PENDING",
  "createdAt": "2025-12-05T15:30:00Z"
}
```

**Get Tickets**:
```bash
curl http://localhost:8080/api/tickets?page=0&size=20&category=Tech%20Support

# Response:
{
  "content": [
    {
      "id": 123,
      "subject": "Cannot access my account",
      "category": "Tech Support",
      "status": "TRIAGED",
      "confidence": 0.87,
      "createdAt": "2025-12-05T15:30:00Z",
      "triagedAt": "2025-12-05T15:30:03Z"
    }
  ],
  "totalElements": 45,
  "totalPages": 3,
  "number": 0
}
```

### Appendix D: Groq API Prompt Template

```
You are a support ticket classification assistant. Your task is to categorize customer support tickets into one of three categories:

1. **Billing**: Issues related to payments, invoices, subscriptions, refunds, or pricing
2. **Tech Support**: Technical problems, bugs, feature requests, or account access issues
3. **General**: Questions, feedback, or inquiries that don't fit the above categories

Analyze the following ticket and respond ONLY with valid JSON in this exact format:
{
  "category": "Billing" | "Tech Support" | "General",
  "confidence": 0.0-1.0
}

Ticket:
{{TICKET_DESCRIPTION}}

JSON Response:
```

---

**End of Software Requirements Specification**