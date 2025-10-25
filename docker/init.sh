#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if [ ! -f .env ]; then
  echo "未发现 .env，正在从 .env.example 生成..."
  cp .env.example .env
fi

echo "拉取镜像..."
docker compose pull

echo "启动基础服务..."
docker compose up -d postgres redis rabbitmq mongodb

echo "启动监控栈..."
docker compose up -d skywalking-oap skywalking-ui prometheus grafana alertmanager

echo "✅ 初始化完成"
echo "- PostgreSQL: localhost:${POSTGRES_PORT:-5432} (${POSTGRES_USER:-smart_campus}/${POSTGRES_PASSWORD:-123456})"
echo "- Redis:     localhost:${REDIS_PORT:-6379} (password=${REDIS_PASSWORD:-123456})"
echo "- RabbitMQ:  http://localhost:${RABBITMQ_MGMT_PORT:-15672} (${RABBITMQ_DEFAULT_USER:-guest}/${RABBITMQ_DEFAULT_PASS:-guest})"
echo "- MongoDB:   localhost:${MONGO_PORT:-27017} (${MONGO_INITDB_ROOT_USERNAME:-root}/${MONGO_INITDB_ROOT_PASSWORD:-123456})"
echo "- Grafana:   http://localhost:${GRAFANA_PORT:-3000} (admin/${GRAFANA_ADMIN_PASSWORD:-admin})"
echo "- Prometheus:http://localhost:${PROMETHEUS_PORT:-9090}"
echo "- AlertMgr:  http://localhost:${ALERTMANAGER_PORT:-9093}"
