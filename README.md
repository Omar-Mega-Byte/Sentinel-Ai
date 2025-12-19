# Sentinel AI - Auto-Triage Support System

## 🚀 Quick Start

### Prerequisites
- **Java 21+**
- **Maven 3.9+**
- **Podman** (for containerization)

### 1. Setup Environment
```bash
# Copy environment template
copy .env.example .env

# Edit .env and set your Groq API key
notepad .env
```

### 2. Start Everything
```bash
# Start infrastructure + all services
start-all.bat
```

This will:
- ✅ Start PostgreSQL and RabbitMQ in Podman containers
- ✅ Start all microservices locally (separate terminal windows)
- ✅ Wait for infrastructure to be healthy

### 3. Access Services

| Service | URL | Description |
|---------|-----|-------------|
| **Ticket Ingestion API** | http://localhost:8081 | Submit and retrieve tickets |
| **AI Classification API** | http://localhost:8082 | Query classification results |
| **Swagger UI (Ingestion)** | http://localhost:8081/swagger-ui.html | Ingestion API documentation |
| **Swagger UI (Classification)** | http://localhost:8082/swagger-ui.html | Classification API documentation |
| **RabbitMQ Management** | http://localhost:15672 | Queue monitoring (user: sentinel, pass: sentinel123) |
| **PostgreSQL** | localhost:5432 | Database (user: sentinel, pass: sentinel123) |

### 4. Test the API

**Create a Ticket:**
```bash
curl -X POST http://localhost:8081/api/tickets \
  -H "Content-Type: application/json" \
  -d "{\"subject\":\"Cannot login\",\"description\":\"Password reset not working\",\"userEmail\":\"user@example.com\"}"
```

**Get Ticket:**
```bash
curl http://localhost:8081/api/tickets/1
```

### 5. Stop Everything
```bash
stop-all.bat
```

---

## 📁 Project Structure

```
Sentinel Ai/
├── infrastructure/                 # Podman Compose for PostgreSQL + RabbitMQ
│   ├── compose.yaml
│   ├── init-databases.sql
│   ├── rabbitmq-definitions.json
│   └── rabbitmq.conf
├── ticket-ingestion-service/       # Microservice 1 (COMPLETED ✅)
│   ├── src/
│   ├── pom.xml
│   ├── Containerfile
│   └── README.md
├── ai-classification-service/      # Microservice 2 (COMPLETED ✅)
├── routing-service/                # Microservice 3 (TODO)
├── ticket-query-service/           # Microservice 4 (TODO)
├── web-ui-service/                 # Microservice 5 (TODO)
├── start-all.bat                   # Start script
├── stop-all.bat                    # Stop script
├── .env.example                    # Environment template
├── Microservices_Architecture.md  # Architecture documentation
└── Sentinel_SRS.md                 # Requirements specification
```

---

## 🏗️ Architecture

### Microservices

1. **Ticket Ingestion Service** (Port 8081) ✅ **COMPLETED**
   - Accepts tickets via REST API
   - Validates and persists to PostgreSQL
   - Publishes to RabbitMQ

2. **AI Classification Service** (Port 8082) ✅ **COMPLETED**
   - Consumes from `ticket.pending` queue
   - Calls Groq AI for classification
   - Publishes to `ticket.classified` queue

3. **Routing Service** (Port 8083) - TODO
   - Routes tickets based on confidence
   - Publishes to department queues

4. **Ticket Query Service** (Port 8084) - TODO
   - CQRS read model
   - Provides search and analytics

5. **Web UI Service** (Port 8080) - TODO
   - Frontend application
   - BFF (Backend for Frontend)

### Communication Flow

```
[User] → POST /api/tickets → [Ticket Ingestion]
                                    ↓ (save to DB)
                                    ↓ (publish event)
                            [RabbitMQ: ticket.pending]
                                    ↓
                            [AI Classification] → [Groq API]
                                    ↓ (publish event)
                            [RabbitMQ: ticket.classified]
                                    ↓
                            [Routing Service]
                                    ↓ (route to department)
                            [RabbitMQ: ticket.billing/tech/general]
```

---

## 🛠️ Development

### Build a Service
```bash
cd ticket-ingestion-service
mvn clean package
```

### Run Tests
```bash
mvn test
```

### Build Container Image
```bash
podman build -t sentinel-ticket-ingestion:1.0.0 .
```

### View Logs
Each service runs in its own terminal window. Check the respective window for logs.

---

## 📊 Monitoring

### Health Checks
```bash
curl http://localhost:8081/actuator/health
```

### Prometheus Metrics
```bash
curl http://localhost:8081/actuator/prometheus
```

### RabbitMQ Queues
Visit: http://localhost:15672

---

## 🔧 Configuration

All configuration is in `.env` file:

```env
# Database
DB_USERNAME=sentinel
DB_PASSWORD=sentinel123

# RabbitMQ
RABBITMQ_USERNAME=sentinel
RABBITMQ_PASSWORD=sentinel123

# Groq AI
GROQ_API_KEY=your_api_key_here

# Ports
TICKET_INGESTION_PORT=8081
```

---

## 📚 Documentation

- **[Microservices Architecture](Microservices_Architecture.md)** - Detailed architecture design
- **[Software Requirements Specification](Sentinel_SRS.md)** - Complete requirements
- **[Ticket Ingestion Service README](ticket-ingestion-service/README.md)** - Service-specific docs

---

## 🎯 Next Steps

1. ✅ **Ticket Ingestion Service** - COMPLETED
2. ✅ **AI Classification Service** - COMPLETED
3. ⏳ **Routing Service** - Planned
4. ⏳ **Ticket Query Service** - Planned
5. ⏳ **Web UI Service** - Planned

---

## 📝 License

MIT License - Omar Elrfaay © 2025
