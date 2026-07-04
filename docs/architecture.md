# Campus Copilot — System Architecture

## Architecture Overview

Campus Copilot follows a modular monolith architecture backed by a single Spring Boot application entry point, with a Vue 3 micro-frontend layer and a shared API client package.

```
┌──────────────────────────────────────────────────────────────┐
│                       CLIENT LAYER                            │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐    │
│  │  Admin   │  │ Teacher  │  │ Student  │  │  Mobile   │    │
│  │  Portal  │  │  Portal  │  │  Portal  │  │   (WIP)   │    │
│  │  :5173   │  │  :5175   │  │  :5174   │  │           │    │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └──────────┘    │
│       │             │             │                           │
│  ┌────┴─────────────┴─────────────┴──────────────────────┐   │
│  │            @smart-campus/common (API Client)           │   │
│  │       Axios + TypeScript + Permission Directives       │   │
│  └────────────────────────┬──────────────────────────────┘   │
└───────────────────────────┼──────────────────────────────────┘
                            │ HTTP / SSE
┌───────────────────────────┼──────────────────────────────────┐
│                      BACKEND LAYER                            │
│  ┌────────────────────────┴──────────────────────────────┐   │
│  │              smart-campus-app (:8100)                  │   │
│  │         Spring Boot 3.3  ·  Single Entry Point         │   │
│  ├───────────────────────────────────────────────────────┤   │
│  │  Security Layer: Spring Security + JWT + OAuth2        │   │
│  │  API Gateway: HMAC Signing · Rate Limiting · IP Allow  │   │
│  ├──────┬──────┬──────┬──────┬──────┬──────┬─────────────┤   │
│  │ Auth │System│ Edu  │ AI   │ Dorm │Library│   Notice    │   │
│  ├──────┼──────┼──────┼──────┼──────┼──────┼─────────────┤   │
│  │ File │Feedbk│Common│ Card │Finance│Data  │  Enrollment │   │
│  └──────┴──────┴──────┴──────┴──────┴──────┴─────────────┘   │
│  ┌───────────────────────────────────────────────────────┐   │
│  │            smart-campus-common (Infrastructure)        │   │
│  │   Cache · AOP · Exception · Util · Persistence · API  │   │
│  └───────────────────────────────────────────────────────┘   │
└──────────────────────────────────────────────────────────────┘
                            │
┌───────────────────────────┼──────────────────────────────────┐
│                      DATA LAYER                               │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐    │
│  │PostgreSQL│  │  Redis   │  │  MongoDB │  │ RabbitMQ │    │
│  │  (16)    │  │   (7)    │  │   (7)    │  │  (3.13)  │    │
│  │Primary DB│  │Cache/Sess│  │AI Logs   │  │Msg Queue │    │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘    │
└──────────────────────────────────────────────────────────────┘
```

## Module Descriptions

### Core Infrastructure

- **smart-campus-common** — Shared infrastructure: unified response model (`ApiResult<T>`), business exception hierarchy, AOP caching/rate-limiting/audit, MyBatis-Plus base mapper, Redis/Mongo abstractions, SMS/email channels, outbox relay.
- **smart-campus-auth** — Authentication and authorization: JWT token issuance and refresh, OAuth2 social login, CAS single sign-on, face recognition (Aliyun), password policy enforcement, MFA with TOTP, session concurrency control.
- **smart-campus-system** — System administration: user/role/menu/permission CRUD, RBAC with button-level access control, data-scope isolation (self / department / all), department tree, dictionary management, operation audit log, online user monitoring.

### Academic Modules

- **smart-campus-edu** — Academic affairs: course management, student enrollment with conflict detection, grade entry and GPA calculation (4.0/5.0 scales), exam scheduling, classroom booking, transcript export, academic warning rules.
- **smart-campus-library** — Library services: book cataloging and inventory, borrowing/return workflow with fine calculation, seat reservation with time-slot management, rule-violation tracking, reading history and recommendations.

### Campus Life

- **smart-campus-dorm** — Dormitory management: building/room/bed allocation, check-in and room transfer workflows, repair request submission and tracking with status lifecycle, visitor registration.
- **smart-campus-card** — Campus card (one-card system): card issuance and loss reporting, balance top-up, transaction recording, merchant management, access control integration, Bloom-filter-based anti-penetration caching.
- **smart-campus-feedback** — Feedback & complaints: leadership mailbox, anonymous whistleblower channel, complaint tracking with status updates, satisfaction surveys.
- **smart-campus-notice** — Notification hub: in-app messages, email (SMTP), SMS (Aliyun/Tencent Cloud), push notifications (JPush), subscription preferences, retry with dead-letter queue, batch sending.

### AI & Intelligence

- **smart-campus-ai** — AI assistant: multi-model adapter pattern supporting OpenAI, DeepSeek, Gemini, Anthropic, and Zhipu AI; intelligent chat with streaming SSE responses; homework grading with rubric-based scoring; Agent function-calling engine with pluggable tools; chat history persisted to MongoDB.

### Supporting Modules

- **smart-campus-file** — File management: local and OSS (Aliyun) storage abstraction, chunked upload, image preview and thumbnail generation, Excel import/export with validation, avatar upload.
- **smart-campus-finance** — Financial management: tuition fee billing, online payment (Alipay/WeChat Pay adapters), refund workflow, invoice generation (PDF), bank reconciliation.
- **smart-campus-data** — Data middleware: risk assessment dashboards, BI report views, data aggregation pipelines.
- **smart-campus-app** — Assembly module: the sole Spring Boot entry point that aggregates all modules, manages Flyway migrations, and configures Tomcat, Druid, and Actuator.

## Key Design Decisions

### Modular Monolith
All business modules compile independently as Maven sub-modules and are assembled into a single deployable JAR via `smart-campus-app`. Each module exposes its own REST controllers, services, and Flyway migration scripts. This avoids the operational overhead of microservices while keeping strong domain boundaries — modules that are not ready for production can be excluded from the assembly POM without affecting others.

### Multi-Model AI Adapter
The AI module uses an adapter pattern so that switching between LLM providers requires zero code changes in business logic. Each adapter normalises the provider-specific request/response format into a common `ChatRequest`/`ChatResponse` contract. Streaming responses are delivered via Spring WebFlux SSE. The Agent engine converts Java method signatures into OpenAI-compatible function-calling schemas, enabling the model to invoke backend services (query grades, book seats, submit repairs) autonomously.

### Data Isolation
Row-level security is enforced through a `DataScopeAspect` that intercepts MyBatis queries and appends department/role filters. Combined with `@PreAuthorize` annotations on controllers and a permission directive on the frontend, the system supports multi-campus, multi-department deployments with minimal privilege.

### Observability
Actuator health endpoints, Micrometer metrics exported to Prometheus, SkyWalking agent for distributed tracing, and Alertmanager rules wired to DingTalk/RabbitMQ for critical-alert delivery. The `smart-campus-common` module provides a `RateLimitAspect` (Redis INCR fixed-window) and a `CacheGovernance` layer (hot-key detection, refresh-ahead, null-value caching) that are both instrumented.

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17, TypeScript 5, Python 3 (scripts) |
| Framework | Spring Boot 3.3, Vue 3.4, Vite 5 |
| ORM | MyBatis-Plus 3.5 |
| Database | PostgreSQL 16, MongoDB 7 |
| Cache | Redis 7 (Lettuce + Redisson) |
| Message Queue | RabbitMQ 3.13 |
| Migration | Flyway |
| Connection Pool | Druid |
| API Docs | Knife4j (OpenAPI 3) |
| Monitoring | Prometheus, Grafana, SkyWalking, Alertmanager |
| Containerisation | Docker Compose (7 services) |
| Package Manager | Maven 3.9 (backend), pnpm 8 (frontend) |

## Project Structure

```
campus-copilot/
├── backend/                        # Maven multi-module project
│   ├── pom.xml                     # Parent POM (10 modules)
│   ├── smart-campus-common/        # Shared infrastructure
│   ├── smart-campus-auth/          # Authentication & authorization
│   ├── smart-campus-system/        # System administration
│   ├── smart-campus-edu/           # Academic affairs
│   ├── smart-campus-ai/            # AI assistant (6 LLM adapters)
│   ├── smart-campus-file/          # File storage (local + OSS)
│   ├── smart-campus-notice/        # Multi-channel notifications
│   ├── smart-campus-library/       # Library & seat reservation
│   ├── smart-campus-dorm/          # Dormitory & repair tracking
│   ├── smart-campus-feedback/      # Feedback & complaints
│   └── smart-campus-app/           # Assembly & entry point
├── frontend/                       # Vue 3 monorepo (pnpm workspace)
│   └── packages/
│       ├── admin/                  # Admin dashboard
│       ├── teacher/                # Teacher portal
│       ├── student/                # Student portal
│       └── common/                 # Shared API client & components
├── docker/                         # Docker Compose & monitoring configs
│   ├── docker-compose.yml          # PostgreSQL + Redis + RabbitMQ + MongoDB + monitoring
│   ├── prometheus/                 # Prometheus scrape configs
│   ├── alertmanager/               # Alert rules
│   └── .env.example                # Docker environment template
├── docs/
│   └── architecture.md             # This document
├── .env.example                    # Application environment template
├── .gitignore
├── LICENSE                         # MIT
└── README.md
```
