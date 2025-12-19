# Ticket Ingestion Service

## Overview
The Ticket Ingestion Service is responsible for accepting and validating incoming support tickets from external sources. It persists tickets to PostgreSQL and publishes events to RabbitMQ for downstream processing.

## Features
- ✅ REST API for ticket submission (`POST /api/tickets`)
- ✅ Bean Validation with custom error messages
- ✅ RFC 7807 Problem Details error handling
- ✅ Swagger/OpenAPI documentation
- ✅ Structured JSON logging
- ✅ Prometheus metrics
- ✅ Custom health indicators
- ✅ CORS support
- ✅ Flyway database migrations
- ✅ RabbitMQ event publishing
- ✅ Correlation ID tracking

## Tech Stack
- **Java**: 21
- **Framework**: Spring Boot 3.3.0
- **Database**: PostgreSQL 15
- **Messaging**: RabbitMQ 3.12
- **Build Tool**: Maven
- **Containerization**: Podman

## Prerequisites
- Java 21+
- Maven 3.9+
- PostgreSQL 15+ (or via Podman)
- RabbitMQ 3.12+ (or via Podman)

## Local Development

### 1. Start Infrastructure (PostgreSQL + RabbitMQ)
```bash
cd ../infrastructure
podman-compose up -d
```

### 2. Set Environment Variables
Copy `.env.example` to `.env` and configure:
```bash
cp ../.env.example ../.env
```

### 3. Run the Service
```bash
mvn spring-boot:run
```

The service will start on **http://localhost:8081**

## API Documentation

### Swagger UI
Visit: **http://localhost:8081/swagger-ui.html**

### API Endpoints

#### Create Ticket
```bash
POST /api/tickets
Content-Type: application/json

{
  "subject": "Cannot access my account",
  "description": "I forgot my password and the reset link is not working",
  "userEmail": "user@example.com"
}
```

**Response (201 Created)**:
```json
{
  "id": 1,
  "subject": "Cannot access my account",
  "description": "I forgot my password and the reset link is not working",
  "userEmail": "user@example.com",
  "status": "PENDING",
  "createdAt": "2025-12-05T15:30:00",
  "updatedAt": "2025-12-05T15:30:00"
}
```

#### Get Ticket by ID
```bash
GET /api/tickets/{id}
```

## Monitoring

### Health Check
```bash
GET /actuator/health
```

### Prometheus Metrics
```bash
GET /actuator/prometheus
```

## Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

## Database Migrations

Flyway migrations are located in `src/main/resources/db/migration/`

### Apply Migrations
```bash
mvn flyway:migrate
```

### Migration Info
```bash
mvn flyway:info
```

## Building

### Build JAR
```bash
mvn clean package
```

### Build Container Image
```bash
podman build -t sentinel-ticket-ingestion:1.0.0 .
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | PostgreSQL host | localhost |
| `DB_PORT` | PostgreSQL port | 5432 |
| `DB_USERNAME` | Database username | sentinel |
| `DB_PASSWORD` | Database password | sentinel123 |
| `RABBITMQ_HOST` | RabbitMQ host | localhost |
| `RABBITMQ_PORT` | RabbitMQ port | 5672 |
| `RABBITMQ_USERNAME` | RabbitMQ username | sentinel |
| `RABBITMQ_PASSWORD` | RabbitMQ password | sentinel123 |
| `TICKET_INGESTION_PORT` | Service port | 8081 |

## Error Codes

| Code | Description |
|------|-------------|
| `TICKET_001` | Ticket not found |
| `TICKET_002` | Validation error |
| `TICKET_999` | Internal server error |

## Architecture

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │ HTTP POST
       ▼
┌─────────────────┐
│TicketController │
└──────┬──────────┘
       │
       ▼
┌─────────────────┐
│  TicketService  │
└──────┬──────────┘
       │
       ├──────────────┐
       │              │
       ▼              ▼
┌──────────────┐ ┌────────────┐
│TicketRepo    │ │RabbitMQ    │
│(PostgreSQL)  │ │Publisher   │
└──────────────┘ └────────────┘
```

## License
MIT
