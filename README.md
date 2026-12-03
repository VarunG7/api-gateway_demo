# Library Management Microservices (Spring Cloud + Eureka + API Gateway)

A multi-module **Spring Boot & Spring Cloud** microservices system for managing library books, members, loans, and notifications behind a unified **Spring Cloud Gateway** and **Netflix Eureka** service registry.

---

## Architecture

```
Client
  │
  ▼
API Gateway (:8080)  ──►  LoggingGlobalFilter (Request/Response Timing)
  │                        │
  ├── /books/** (GET)  ────┼──► book-service (:8081)          [library_book_db]
  ├── /api/members/**  ────┼──► member-service (:8082)        [library_member_db]
  ├── /api/loans/**    ────┼──► loan-service (:8083)          [library_loan_db]
  └── /api/notifications/**┴──► notification-service (:8084)  [library_notification_db]
                                 ▲
                                 │ Service Discovery
                       service_registry (:8761)
```

---

## Services & Ports

| Module | Description | Port | Database |
| :--- | :--- | :--- | :--- |
| `service_registry` | Netflix Eureka discovery server | `8761` | — |
| `api_gateway` | Spring Cloud Gateway (reactive) + `LoggingGlobalFilter` | `8080` | — |
| `book-service` | Book catalog, inventory tracking (`borrow` / `return`) | `8081` | `library_book_db` |
| `member-service` | Member registration, activation, membership validation | `8082` | `library_member_db` |
| `loan-service` | Loan issuance, returns, 14-day due dates & overdue fines | `8083` | `library_loan_db` |
| `notification-service` | Notification dispatch log & recipient history | `8084` | `library_notification_db` |

---

## Tech Stack
- **Java 17**
- **Spring Boot 4.1.1** & **Spring Cloud 2025.1.3**
- **Spring Cloud Gateway (WebFlux)** & **Spring Cloud Netflix Eureka**
- **Spring Data JPA / Hibernate** & **MySQL 8**
- **JUnit 5** & **Mockito**
- **Maven** & **Docker Compose**

---

## Getting Started

### 1. Start MySQL with Docker Compose
This initializes all four databases (`library_book_db`, `library_member_db`, `library_loan_db`, `library_notification_db`) and seeds sample records from `init-data.sql`:

```bash
docker compose up -d
```

### 2. Build & Run Tests
Run all unit tests across the multi-module parent:

```bash
./mvnw test
```

### 3. Run the Services (Startup Order)
Start `service_registry` first, then the domain services and `api_gateway`:

```bash
# Terminal 1: Eureka Server
cd service_registry && ../mvnw spring-boot:run

# Terminals 2-5: Domain Services
./mvnw -pl book-service spring-boot:run
./mvnw -pl member-service spring-boot:run
./mvnw -pl loan-service spring-boot:run
./mvnw -pl notification-service spring-boot:run

# Terminal 6: API Gateway
./mvnw -pl api_gateway spring-boot:run
```

Eureka dashboard will be available at `http://localhost:8761`.

---

## Sample API Requests (via API Gateway `:8080`)

### Books (Gateway rewrites `/books/**` -> `/api/books/**` and injects `X-Gateway: api-gateway`)
```bash
curl http://localhost:8080/books
curl http://localhost:8080/books/b101
```

### Members
```bash
curl http://localhost:8080/api/members
curl -X POST http://localhost:8080/api/members \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Doe","email":"jane.doe@example.com","membershipType":"PREMIUM"}'
```

### Loans
```bash
curl -X POST "http://localhost:8080/api/loans/issue?bookId=b101&memberId=m201"
curl -X POST http://localhost:8080/api/loans/l302/return
```

### Notifications
```bash
curl -X POST http://localhost:8080/api/notifications/send \
  -H "Content-Type: application/json" \
  -d '{"recipientEmail":"alice.johnson@example.com","subject":"Loan Issued","message":"Your book loan is active."}'
```
