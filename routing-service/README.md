# Routing Service

Microservice for routing classified support tickets to appropriate department queues based on AI classification results.

## Overview

The Routing Service is part of the Sentinel AI auto-triage support system. It consumes classified tickets from RabbitMQ, applies routing logic based on category and confidence scores, and publishes tickets to department-specific queues.

## Features

- ✅ Consumes classified tickets from RabbitMQ
- ✅ Applies confidence-based routing logic (threshold: 0.6)
- ✅ Routes to department queues: billing, tech support, or general
- ✅ Updates ticket status via REST API
- ✅ Stores routing decisions in PostgreSQL
- ✅ Exposes REST API for routing queries and statistics
- ✅ OpenAPI/Swagger documentation
- ✅ Prometheus metrics

## Technology Stack

- **Framework**: Spring Boot 3.3.0
- **Language**: Java 21
- **Database**: PostgreSQL (routing_db)
- **Messaging**: RabbitMQ
- **Build Tool**: Maven
- **Containerization**: Docker

## Routing Logic

```
IF confidence < 0.6 OR category == "General"
    → Route to ticket.general

ELSE IF category == "Billing" AND confidence >= 0.6
    → Route to ticket.billing

ELSE IF category == "Tech Support" AND confidence >= 0.6
    → Route to ticket.tech

ELSE
    → Route to ticket.general
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/routing/{ticketId}` | Get routing decision for a ticket |
| GET | `/api/routing/stats` | Get routing statistics |
| GET | `/api/routing/health` | Health check |
| GET | `/actuator/health` | Actuator health endpoint |
| GET | `/actuator/prometheus` | Prometheus metrics |
| GET | `/swagger-ui.html` | API documentation |

## Configuration

### Environment Variables

```bash
# Database
DB_HOST=localhost
DB_PORT=5432
DB_USERNAME=postgres
DB_PASSWORD=your_password

# RabbitMQ
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest

# Routing
ROUTING_CONFIDENCE_THRESHOLD=0.6

# Ticket Ingestion Service
TICKET_INGESTION_URL=http://localhost:8081
```

### RabbitMQ Queues

- **Consumes from**: `ticket.classified`
- **Publishes to**:
  - `ticket.billing` (Billing department)
  - `ticket.tech` (Tech Support department)
  - `ticket.general` (General support)

## Running Locally

### Prerequisites

- Java 21
- Maven 3.9+
- PostgreSQL 15+
- RabbitMQ 3.12+

### Steps

1. **Clone the repository**
   ```bash
   cd routing-service
   ```

2. **Set up environment variables**
   ```bash
   cp .env.example .env
   # Edit .env with your configuration
   ```

3. **Start PostgreSQL and RabbitMQ**
   ```bash
   # Using Docker
   docker run -d --name postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:15
   docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3.12-management
   ```

4. **Create database**
   ```bash
   psql -U postgres -c "CREATE DATABASE routing_db;"
   ```

5. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

6. **Access the application**
   - API: http://localhost:8083
   - Swagger UI: http://localhost:8083/swagger-ui.html
   - Health: http://localhost:8083/actuator/health

## Running with Docker

### Build Docker image

```bash
docker build -t routing-service:latest .
```

### Run container

```bash
docker run -d \
  --name routing-service \
  -p 8083:8083 \
  -e DB_HOST=postgres \
  -e DB_PASSWORD=postgres \
  -e RABBITMQ_HOST=rabbitmq \
  routing-service:latest
```

## Running Tests

### Unit Tests

```bash
mvn test
```

### Integration Tests

```bash
mvn verify
```

Tests use Testcontainers for PostgreSQL and RabbitMQ.

## Database Schema

```sql
CREATE TABLE routing_decisions (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    category VARCHAR(50) NOT NULL,
    confidence_score DECIMAL(3,2) NOT NULL,
    target_queue VARCHAR(100) NOT NULL,
    routed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## Event Flow

```
1. Consume TicketClassifiedEvent from ticket.classified queue
2. Determine target queue based on routing logic
3. Save routing decision to database
4. Publish TicketRoutedEvent to target queue
5. Update ticket status to "ROUTED" via REST API
```

## Monitoring

- **Health Check**: `/actuator/health`
- **Metrics**: `/actuator/prometheus`
- **RabbitMQ Management**: http://localhost:15672

## Development

### Project Structure

```
routing-service/
├── src/
│   ├── main/
│   │   ├── java/com/sentinel/routing/
│   │   │   ├── RoutingServiceApplication.java
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── messaging/
│   │   │   ├── client/
│   │   │   └── exception/
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   └── test/
├── Dockerfile
├── pom.xml
└── README.md
```

## License

Copyright © 2025 Sentinel AI
