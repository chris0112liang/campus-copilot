# Campus Copilot / 校园副驾

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Vue](https://img.shields.io/badge/Vue-3.4-4fc08d)
![TypeScript](https://img.shields.io/badge/TypeScript-5.3-3178c6)

An AI-integrated campus service platform for students, teachers, and administrators.

</div>

---

## About

Campus Copilot is a campus-service platform tailored to AI-assisted student workflows. It packages library management, dormitory services, notifications, file handling, and multi-model AI chat into a single modular monolith, served through three role-based Vue 3 portals (admin, teacher, student).

The AI module supports multiple provider adapters (OpenAI, DeepSeek, Gemini, Anthropic, Zhipu AI, Z.AI), streaming responses via SSE, and a function-calling agent engine. Provider adapters and AI-assisted workflows are included; valid provider credentials and runtime configuration are required.

This project is not an original "from scratch" work. It is a derivative that trims, integrates, and refactors code from an upstream open-source campus management project.

### Upstream Attribution

Campus Copilot is derived from [BaSui01/smart-campus](https://github.com/BaSui01/smart-campus), authored by "BaSui" and contributors. The upstream git history was squashed into a single base commit prior to this repository's initialization on 2026-07-03. Changes made in this repository include:

- Trimming the upstream module set from 25+ modules to 10 backend modules and 3 frontend packages
- Integrating AI-assisted student-service workflows across the retained modules
- Rewriting project documentation and README for public portfolio presentation
- Cleaning up internal development notes, TODO lists, and process documentation

See [NOTICE.md](NOTICE.md) for full upstream attribution and license information.

---

## Key Features

**AI Chat & Agent Engine** — Provider adapters for OpenAI, DeepSeek, Gemini, Anthropic, Zhipu AI, and Z.AI. Streaming responses via Spring WebFlux SSE. Function-calling agent engine with pluggable tools. Requires valid API keys.

**Library Services** — Book cataloging, borrowing/return with fine calculation, seat reservation with time-slot management, and rule-violation tracking.

**Dormitory Management** — Building/room/bed allocation, check-in and transfer workflows, repair request submission and status tracking.

**Notification Hub** — In-app messages, email (SMTP), SMS adapters (Aliyun/Tencent Cloud), push notification adapter (JPush), subscription preferences, retry with dead-letter queue.

**RBAC Authorization** — Role-based access control with button-level permissions via Spring Security annotations and frontend directives. Data-scope isolation (self / department / all). Operation audit logging.

**File Management** — Local and OSS (Aliyun) storage abstraction, chunked upload, image preview, Excel import/export.

**Observability** — Micrometer metrics exported to Prometheus, SkyWalking agent integration, Alertmanager rules, Actuator health endpoints.

---

## Architecture

```
┌──────────────────────────────────────────────────────────┐
│                    CLIENT LAYER                           │
│  Admin Portal (Vue 3)   Teacher Portal (Vue 3)           │
│  Student Portal (Vue 3)                                  │
└──────────────┬───────────────────────────────────────────┘
               │  HTTP REST + SSE
┌──────────────┼───────────────────────────────────────────┐
│         BACKEND LAYER  —  Spring Boot 3.3 (Port 8100)    │
│  Auth │ AI │ Library │ Dorm │ Notice │ File              │
│  System │ Feedback │ Common                              │
│  smart-campus-app (entry point)                          │
└──────────────┬───────────────────────────────────────────┘
               │
┌──────────────┴───────────────────────────────────────────┐
│                    DATA LAYER                             │
│  PostgreSQL 16  │  Redis 7  │  MongoDB 7  │  RabbitMQ    │
└──────────────────────────────────────────────────────────┘
```

For a detailed breakdown, see [docs/architecture.md](docs/architecture.md).

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.3, Spring Security, Spring WebFlux (SSE) |
| Language | Java 17, TypeScript 5 |
| ORM | MyBatis-Plus 3.5 |
| Database | PostgreSQL 16, MongoDB 7 |
| Cache | Redis 7 (Lettuce + Redisson) |
| Message Queue | RabbitMQ 3.13 |
| Migration | Flyway |
| Connection Pool | Druid |
| Frontend | Vue 3.4, Vite 5, Element Plus, Pinia |
| Docs | Knife4j (OpenAPI 3) |
| Monitoring | Prometheus, Grafana, SkyWalking, Alertmanager |
| Containerization | Docker Compose |

---

## Quick Start

### Prerequisites

- JDK 17+, Maven 3.9+, PostgreSQL 14+, Redis 6+
- Node.js 18+ & pnpm 8+

### 1. Infrastructure & Configuration

```bash
# Start database and middleware services
cd docker
docker compose up -d

# Copy environment template and set required values
cd ..
cp .env.example .env
cp docker/.env.example docker/.env
```

Edit both `.env` files and replace every `change_me` placeholder with a real value before starting the application. The services will fail to connect with the placeholder defaults.

### 2. Backend

```bash
createdb smart_campus

cd backend
mvn clean install -DskipTests
mvn -pl smart-campus-app spring-boot:run
```

Backend API: `http://localhost:8100`<br>
API Docs: `http://localhost:8100/doc.html`<br>
Druid Monitor: `http://localhost:8100/druid`

### 3. Frontend

```bash
cd frontend
pnpm install
pnpm dev:admin     # http://localhost:5173
pnpm dev:student   # http://localhost:5174
pnpm dev:teacher   # http://localhost:5175
```

---

## Project Structure

```
campus-copilot/
├── backend/
│   ├── smart-campus-common/        # Shared infrastructure
│   ├── smart-campus-auth/          # JWT + OAuth2 + CAS
│   ├── smart-campus-system/        # RBAC, users, roles, menus
│   ├── smart-campus-ai/            # Multi-model AI chat + Agent engine
│   ├── smart-campus-library/       # Books, borrowing, seat reservation
│   ├── smart-campus-dorm/          # Rooms, beds, repairs
│   ├── smart-campus-notice/        # In-app, email, SMS, push
│   ├── smart-campus-file/          # Local + OSS storage
│   ├── smart-campus-feedback/      # Feedback & complaints
│   ├── smart-campus-app/           # Assembly module (entry point)
│   └── pom.xml                     # Parent POM
├── frontend/                       # Vue 3 monorepo
│   └── packages/
│       ├── admin/                  # Admin dashboard
│       ├── teacher/                # Teacher portal
│       ├── student/                # Student portal
│       └── common/                 # Shared API client & components
├── docker/                         # Docker Compose & monitoring configs
├── docs/
│   └── architecture.md
├── .env.example
├── .gitignore
├── NOTICE.md
└── README.md
```

Module names (smart-campus-*) are retained as-is from the upstream project.

---

## API Modules

| Module | Purpose |
|--------|---------|
| Auth | JWT login, OAuth2, CAS SSO, face recognition, MFA |
| System | User/role/menu management, audit log, data-scope |
| AI | Multi-provider chat, streaming SSE, Agent tools |
| Library | Book catalog, borrowing, seat reservation |
| Dorm | Room allocation, check-in/transfer, repairs |
| Notice | In-app messages, email, SMS, push, subscriptions |
| File | Upload, preview, OSS abstraction, Excel I/O |
| Feedback | Complaints, surveys, whistleblower channel |
| Common | Shared infrastructure (cache, AOP, exception, util) |
| App | Assembly & entry point |

---

## License

The upstream repository (BaSui01/smart-campus) README indicates MIT licensing and requests preservation of original copyright notices. This repository contains derived work from that upstream project. See [NOTICE.md](NOTICE.md) for full attribution and license information.
