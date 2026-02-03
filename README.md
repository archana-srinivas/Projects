# 🏦 Real-Time Trade Reconciliation System

An automated reconciliation engine that processes daily trade records, matching internal transactions against external clearing house data.

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-4.1.0-black)
![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green)

## 📋 Overview

This system automates the trade reconciliation process by:
- **Real-time streaming** of trade data through Apache Kafka
- **Automatic matching** of internal vs external trades
- **Discrepancy detection** with configurable tolerance levels
- **Alert mechanisms** for unmatched or mismatched trades
- **Comprehensive audit trail** in MongoDB

Built to reduce manual reconciliation effort.

## 🏗️ Architecture
```
┌─────────────┐         ┌──────────────┐         ┌─────────────┐
│  REST API   │────────▶│ Apache Kafka │────────▶│   MongoDB   │
│ (Spring)    │         │  (Streaming) │         │  (Storage)  │
└─────────────┘         └──────────────┘         └─────────────┘
                               │
                               ▼
                        ┌──────────────┐
                        │ Reconciliation│
                        │    Engine     │
                        └──────────────┘
```

## 🛠️ Tech Stack

**Backend:**
- Java 25
- Spring Boot 3.2
- Spring Data MongoDB
- Spring Kafka

**Infrastructure:**
- Apache Kafka 4.1.1 (KRaft mode)
- MongoDB 7.0
- Maven

**Key Libraries:**
- Lombok (boilerplate reduction)
- Jackson (JSON serialization)
- SLF4J (logging)

## 📦 Installation

### Prerequisites

- Java 17 or higher
- Apache Kafka 4.1.1
- MongoDB 7.0
- Maven 3.9+

### Setup Steps

1. **Clone the repository**
```bash
git clone https://github.com/[YOUR-USERNAME]/trade-reconciliation-system.git
cd trade-reconciliation-system
```

2. **Start MongoDB**
```bash
# Make sure MongoDB is running on localhost:27017
mongosh
```

3. **Start Kafka**
```bash
cd C:\kafka
kafka-server-start.bat config/server.properties
```

4. **Build the project**
```bash
mvn clean install
```

5. **Run the application**
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 📡 API Endpoints

### Trade Submission
```http
POST /api/trades/internal
POST /api/trades/external
GET  /api/trades
GET  /api/trades/stats
GET  /api/trades/status/{status}
```

### Reconciliation
```http
GET  /api/reconciliation
GET  /api/reconciliation/stats
GET  /api/reconciliation/status/{status}
```

### Discrepancies
```http
GET   /api/discrepancies
GET   /api/discrepancies/open
GET   /api/discrepancies/severity/{level}
PATCH /api/discrepancies/{id}/resolve
```

### Health Check
```http
GET /health
```

## 🧪 Example Usage

### Submit a Trade Pair

**Internal Trade:**
```bash
curl -X POST http://localhost:8080/api/trades/internal \
  -H "Content-Type: application/json" \
  -d '{
    "tradeId": "TRADE001",
    "symbol": "AAPL",
    "quantity": 100,
    "price": 150.50,
    "side": "BUY",
    "tradeDate": "2026-01-30T10:00:00",
    "counterparty": "Goldman Sachs"
  }'
```

**External Trade:**
```bash
curl -X POST http://localhost:8080/api/trades/external \
  -H "Content-Type: application/json" \
  -d '{
    "tradeId": "TRADE001",
    "symbol": "AAPL",
    "quantity": 100,
    "price": 150.50,
    "side": "BUY",
    "tradeDate": "2026-01-30T10:00:00",
    "counterparty": "Goldman Sachs"
  }'
```

**Check Statistics:**
```bash
curl http://localhost:8080/api/trades/stats
```

**Response:**
```json
{
  "totalTrades": 2,
  "matched": 2,
  "unmatched": 0,
  "pending": 0,
  "matchRate": "100.00%",
  "timestamp": "2026-01-30T..."
}
```

## 📊 Project Structure
```
trade-reconciliation-system/
├── src/main/java/com/traderecon/
│   ├── TradeReconciliationSystemApplication.java
│   ├── config/
│   │   ├── JacksonConfig.java
│   │   └── KafkaTopicConfig.java
│   ├── controller/
│   │   ├── HealthCheckController.java
│   │   ├── TradeController.java
│   │   ├── ReconciliationController.java
│   │   └── DiscrepancyController.java
│   ├── dto/
│   │   └── TradeDTO.java
│   ├── model/
│   │   ├── Trade.java
│   │   ├── ReconciliationResult.java
│   │   └── Discrepancy.java
│   ├── repository/
│   │   ├── TradeRepository.java
│   │   ├── ReconciliationResultRepository.java
│   │   └── DiscrepancyRepository.java
│   └── service/
│       ├── TradeProducerService.java
│       ├── TradeConsumerService.java
│       └── ReconciliationService.java
└── src/main/resources/
    └── application.properties
```

## 🔮 Future Enhancements

- [ ] CSV bulk upload feature
- [ ] Email notifications for discrepancies
- [ ] Real-time dashboard with charts
- [ ] Machine learning for anomaly detection
- [ ] Multi-region deployment support
- [ ] Advanced reporting and analytics

