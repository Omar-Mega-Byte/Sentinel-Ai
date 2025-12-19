# AI Classification Service

Microservice for classifying support tickets using Groq AI.

## Overview

This service consumes pending tickets from RabbitMQ, classifies them using the Groq AI API, and publishes classification results for downstream processing.

## Features

- ✅ Consumes tickets from `ticket.pending` RabbitMQ queue
- ✅ Fetches ticket details from Ticket Ingestion Service
- ✅ Classifies tickets using Groq AI (BILLING, TECH_SUPPORT, GENERAL)
- ✅ Stores classification audit logs in PostgreSQL
- ✅ Publishes classification results to `ticket.classified` queue
- ✅ Exposes REST API for querying classifications
- ✅ Provides classification statistics endpoint
- ✅ Prometheus metrics and health checks

## Technology Stack

- **Java 21**
- **Spring Boot 3.3.0**
- **PostgreSQL** (classification_db)
- **RabbitMQ** (AMQP messaging)
- **Groq AI API** (LLaMA 3 8B model)
- **WebFlux** (Reactive HTTP client)
- **Flyway** (Database migrations)

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/classifications/{ticketId}` | Get classification result for a ticket |
| GET | `/api/classifications/stats` | Get classification statistics |
| GET | `/actuator/health` | Health check |
| GET | `/actuator/prometheus` | Prometheus metrics |
| GET | `/swagger-ui.html` | API documentation |

## Configuration

### Environment Variables

```bash
# Database
DB_USERNAME=sentinel
DB_PASSWORD=sentinel123

# RabbitMQ
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=sentinel
RABBITMQ_PASSWORD=sentinel123

# Groq AI
GROQ_API_KEY=your_api_key_here

# Ticket Ingestion Service
TICKET_INGESTION_URL=http://localhost:8081
```

### Application Properties

See `src/main/resources/application.yml` for full configuration.

## Running Locally

### Prerequisites

- Java 21+
- Maven 3.9+
- PostgreSQL (running on localhost:5432)
- RabbitMQ (running on localhost:5672)
- Ticket Ingestion Service (running on localhost:8081)
- Groq API key

### Steps

1. **Set environment variables**:
   ```bash
   set GROQ_API_KEY=your_api_key_here
   ```

2. **Build the project**:
   ```bash
   mvn clean package
   ```

3. **Run the application**:
   ```bash
   java -jar target/ai-classification-service-1.0.0.jar
   ```

4. **Access the service**:
   - API: http://localhost:8082
   - Swagger UI: http://localhost:8082/swagger-ui.html
   - Health: http://localhost:8082/actuator/health

## Testing

### Run Unit Tests

```bash
mvn test
```

### Run Integration Tests

```bash
mvn verify
```

## Building Container Image

```bash
podman build -t sentinel-ai-classification:1.0.0 .
```

## Database Schema

The service uses Flyway migrations to manage the database schema. The main table is:

- `classification_logs`: Stores all classification audit logs

See `src/main/resources/db/migration/V1__Create_classification_logs_table.sql` for details.

## Message Flow

1. **Consume**: Listen for `TicketCreated` events on `ticket.pending` queue
2. **Fetch**: Retrieve ticket details from Ticket Ingestion Service
3. **Classify**: Send ticket to Groq AI for classification
4. **Store**: Save classification log to database
5. **Publish**: Send `TicketClassified` event to `ticket.classified` queue

## Error Handling

- **Groq API failures**: Retry with exponential backoff (3 attempts)
- **Ticket fetch failures**: Log error and throw exception
- **Message processing failures**: Route to Dead Letter Queue (DLQ)

## Monitoring

### Health Check

```bash
curl http://localhost:8082/actuator/health
```

### Metrics

```bash
curl http://localhost:8082/actuator/prometheus
```

### Statistics

```bash
curl http://localhost:8082/api/classifications/stats
```

## License

MIT License - Omar Elrfaay © 2025
