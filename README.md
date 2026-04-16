# Inventory Management System

A microservices-based inventory management system built with Spring Boot, MySQL, and RabbitMQ.

## Architecture

```
Client
  │
  ▼
API Gateway (8080)          ← JWT validation + routing
  │
  ├──▶ user-service (8081)          ← Auth, JWT issuance, roles
  ├──▶ customer-service (8082)      ← Customer CRUD
  ├──▶ vendor-service (8083)        ← Vendor CRUD
  ├──▶ inventory-service (8084)     ← Products, stock, transactions
  └──▶ notification-service (8085)  ← RabbitMQ consumer, email/alerts

Infrastructure:
  MySQL 8.0   → Shared database (inventory_db), logical table-prefix separation
  RabbitMQ    → Async event bus between services
```

## Module Structure

```
inventory-management/
├── pom.xml                    ← Parent POM (manages all versions)
├── docker-compose.yml         ← Local infrastructure (MySQL + RabbitMQ)
├── scripts/
│   └── init-db.sql
├── shared-library/            ← Common DTOs, JWT utils, exceptions
├── api-gateway/               ← Spring Cloud Gateway + JWT filter
├── user-service/              ← Auth + user management
├── customer-service/          ← Customer management
├── vendor-service/            ← Vendor management
├── inventory-service/         ← Inventory + stock management
└── notification-service/      ← RabbitMQ event consumer
```

## Service Port Map

| Service              | Port |
|----------------------|------|
| api-gateway          | 8080 |
| user-service         | 8081 |
| customer-service     | 8082 |
| vendor-service       | 8083 |
| inventory-service    | 8084 |
| notification-service | 8085 |
| MySQL                | 3306 |
| RabbitMQ AMQP        | 5672 |
| RabbitMQ UI          | 15672|

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.3**
- **Spring Cloud 2023.0.0** (Gateway)
- **Spring Security** + **JJWT 0.12.5** (JWT)
- **Spring Data JPA** + **MySQL 8**
- **RabbitMQ** (Spring AMQP)
- **MapStruct** (DTO mapping)
- **Lombok**

## Getting Started

### 1. Start infrastructure
```bash
docker-compose up mysql rabbitmq
```

### 2. Build all modules
```bash
mvn clean install -DskipTests
```

### 3. Run a service
```bash
cd user-service
mvn spring-boot:run
```

## Build Order

1. `shared-library` — always build first
2. `user-service` — auth & JWT
3. `api-gateway` — routing & JWT filter
4. `customer-service`
5. `vendor-service`
6. `inventory-service`
7. `notification-service`
