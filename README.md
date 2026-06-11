# RemoteQueue — Smart Virtual Queue Management Platform

> Never wait in line again. Join real-world queues remotely, track your position in real-time, and show up only when it's your turn.

---

## What is RemoteQueue?

RemoteQueue is a full-stack virtual queue management platform that eliminates physical waiting lines at businesses like restaurants, clinics, banks, salons, government offices, and pharmacies. Instead of standing in a physical queue, customers open the app, browse nearby businesses, and tap to join a queue remotely. From that moment, they receive a virtual token and can track their position and estimated wait time in real time — on their phone, from wherever they are. When their turn arrives, they get an instant notification and simply walk in.

On the business side, owners register their establishment, set up service counters, and invite staff. Staff members see a live queue dashboard, call the next customer with one click (which triggers an instant notification on the customer's phone), and mark them as served or no-show. Business owners get a full analytics dashboard showing daily volume, average wait times, peak hour heatmaps, no-show rates, and customer satisfaction scores.


### Platform

- JWT authentication with Redis-backed refresh token rotation
- Role-based access control (Customer, Business Owner, Staff, Admin)
- Redis sliding window rate limiting (120 req/min authenticated, 30 req/min anonymous)
- Stale entry auto-cleanup scheduler (marks entries as no-show after configurable timeout)
- Nightly analytics aggregation job (computes daily stats at midnight)
- Swagger UI API documentation
- Docker Compose for one-command infrastructure setup
- Flyway database migrations for version-controlled schema

---

## Quick Start

### Prerequisites

- Java 17+
- Node.js 18+
- Docker and Docker Compose

### 1. Start infrastructure

```bash
cd RemoteQueue
docker compose up postgres redis -d
```

### 2. Run the backend

```bash
cd remotequeue-api
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. Swagger UI at `http://localhost:8080/swagger-ui.html`.

### 3. Run the frontend

```bash
cd remotequeue-web
npm install
npm run dev
```

The app opens at `http://localhost:5173`.

---


## Project Structure

```
RemoteQueue/
├── docker-compose.yml
├── README.md
├── remotequeue-api/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── java/com/RemoteQueue/
│       │   ├── RemoteQueueApplication.java
│       │   ├── config/            SecurityConfig, RedisConfig, OpenApiConfig
│       │   ├── controller/        8 REST controllers
│       │   ├── dto/request/       10 validated request DTOs
│       │   ├── dto/response/      11 response DTOs
│       │   ├── entity/            7 JPA entities with relationships
│       │   ├── enums/             UserRole, BusinessType, QueueEntryStatus, StaffRole
│       │   ├── exception/         GlobalExceptionHandler + 4 custom exceptions
│       │   ├── filter/            RateLimitFilter (Redis sliding window)
│       │   ├── redis/             RedisQueueManager, TokenStore, CacheService, Publisher
│       │   ├── repository/        7 JPA repositories with custom queries
│       │   ├── scheduler/         Analytics aggregation + stale entry cleanup
│       │   ├── security/          JwtProvider, JwtFilter, UserPrincipal, UserDetailsService
│       │   └── service/           6 service classes (Auth, Business, Queue, Analytics, Review, SSE)
│       └── resources/
│           ├── application.yml
│           └── db/migration/      Flyway SQL migrations
└── remotequeue-web/
    ├── package.json
    ├── tailwind.config.js
    └── src/
        ├── api/                   Axios client with JWT interceptor + auto-refresh
        ├── components/            Navbar, ProtectedRoute
        ├── context/               AuthContext (login, register, logout, token management)
        └── pages/
            ├── Landing.jsx        Hero, how-it-works, business types, CTA
            ├── Login.jsx          Email/password login
            ├── Register.jsx       Role toggle (Customer / Business Owner)
            ├── customer/
            │   ├── Browse.jsx           Search/filter businesses, live queue badges
            │   ├── BusinessDetail.jsx   Counter list with join buttons
            │   ├── QueueStatus.jsx      Animated position ring, ETA, "Your turn!" celebration
            │   └── MyQueues.jsx         Active queue entries list
            └── owner/
                ├── Dashboard.jsx        Stats cards, business list, create modal
                ├── QueueManagement.jsx  Live queue control (call next, serve, no-show)
                └── Analytics.jsx        Recharts (volume, wait time trend, peak hours)
```

---



