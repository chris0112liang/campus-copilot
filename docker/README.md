# Docker Infrastructure for Campus Copilot

One-command setup for PostgreSQL, Redis, RabbitMQ, MongoDB, and the full monitoring stack.

## Services

| Service | Image | Port | Notes |
|---------|-------|------|-------|
| PostgreSQL | `postgres:16-alpine` | 5432 | Primary database |
| Redis | `redis:7-alpine` | 6379 | Cache & session store |
| RabbitMQ | `rabbitmq:3.13-management-alpine` | 5672 / 15672 | Message queue |
| MongoDB | `mongo:7-jammy` | 27017 | AI chat history |
| SkyWalking OAP | `apache/skywalking-oap-server:9.7.0` | 11800 / 12800 | APM backend |
| SkyWalking UI | `apache/skywalking-ui:9.7.0` | 8080 | APM dashboard |
| Prometheus | `prom/prometheus:v2.53.0` | 9090 | Metrics collection |
| Grafana | `grafana/grafana:11.1.0` | 3000 | Visualization |
| Alertmanager | `prom/alertmanager:v0.27.0` | 9093 | Alert routing |

## Quick Start

```bash
# Copy and review the environment template
cp .env.example .env

# Start all services
docker compose up -d

# Verify health
docker compose ps
```

## Access Points

| Service | URL | Default Credentials |
|---------|-----|-------------------|
| SkyWalking UI | http://localhost:8080 | — |
| Prometheus | http://localhost:9090 | — |
| Grafana | http://localhost:3000 | admin / admin |
| Alertmanager | http://localhost:9093 | — |
| RabbitMQ Management | http://localhost:15672 | guest / guest |

## Common Operations

```bash
# Stop all services (keep volumes)
docker compose down

# Stop and destroy all data
docker compose down -v

# View logs
docker compose logs -f

# View resource usage
docker stats
```

## Production Notes

Change all default passwords in `.env` before deploying. Bind ports to `127.0.0.1` if the services only need local access:

```
ports:
  - "127.0.0.1:5432:5432"
```
