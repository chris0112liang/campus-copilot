# 🐳 智慧校园 Docker 服务部署指南

> **一键启动全套服务：数据库 + 缓存 + 监控大礼包！** 🎉

## 📦 服务清单

| 服务 | 版本 | 端口 | 访问地址 | 默认密码 |
|------|------|------|----------|---------|
| **PostgreSQL** | 14-alpine | 5432 | - | `smart_campus/123456` |
| **Redis** | 7-alpine | 6379 | - | `123456` |
| **MongoDB** | 7-jammy | 27017 | - | `root/123456` |
| **SkyWalking UI** | 9.7.0 | 8080 | http://localhost:8080 | - |
| **Prometheus** | 2.47.0 | 9090 | http://localhost:9090 | - |
| **Grafana** | 10.2.0 | 3000 | http://localhost:3000 | `admin/admin` |
| **AlertManager** | 0.26.0 | 9093 | http://localhost:9093 | - |

## 🚀 快速启动

### 1️⃣ 启动所有服务
```bash
cd /media/basui/工具/code/smart-campus/docker
docker compose up -d
```

> **⚠️ 注意**：使用 `docker compose`（有空格），不是 `docker-compose`（连字符）！

### 2️⃣ 检查服务状态
```bash
docker compose ps

# 预期输出：所有服务状态为 Up (healthy)
```

### 3️⃣ 查看日志
```bash
# 查看所有服务日志
docker compose logs -f

# 查看特定服务
docker compose logs -f postgres
docker compose logs -f redis
docker compose logs -f skywalking-oap
```

## 🎯 服务访问

### PostgreSQL（数据库）
```bash
# 方式1：命令行连接
psql -h localhost -p 5432 -U smart_campus -d smart_campus
# 密码：123456

# 方式2：使用 DBeaver/DataGrip 等工具
# Host: localhost
# Port: 5432
# Database: smart_campus
# User: smart_campus
# Password: 123456
```

### Redis（缓存）
```bash
# 测试连接
redis-cli -h localhost -p 6379 -a 123456 ping
# 应返回：PONG

# 连接 Redis CLI
redis-cli -h localhost -p 6379 -a 123456
```

### MongoDB（AI聊天记录存储）
```bash
# 测试连接
mongosh "mongodb://root:123456@localhost:27017/smart_campus_ai?authSource=admin"

# 或使用 MongoDB Compass 连接
# URI: mongodb://root:123456@localhost:27017/smart_campus_ai?authSource=admin

# 查看数据库
docker exec smart-campus-mongodb mongosh --eval "show dbs" -u root -p 123456 --authenticationDatabase admin
```

### SkyWalking（APM监控）
- **UI地址**: http://localhost:8080
- **功能**: 应用性能监控、链路追踪、服务拓扑
- **使用**: 后端启动时需配置 SkyWalking Agent（见下文）

### Prometheus（指标采集）
- **UI地址**: http://localhost:9090
- **功能**: 查询指标、执行PromQL、查看Targets
- **常用查询**:
  - `up` - 查看所有服务状态
  - `process_cpu_usage` - CPU使用率
  - `jvm_memory_used_bytes` - JVM内存使用

### Grafana（可视化面板）
- **UI地址**: http://localhost:3000
- **默认账号**: `admin/admin`（首次登录会要求修改密码）
- **配置步骤**:
  1. 添加数据源：Configuration → Data Sources → Add Prometheus
  2. URL: `http://prometheus:9090`
  3. 导入仪表板：Dashboard → Import → 输入ID（如 4701 for JVM）

### AlertManager（告警管理）
- **UI地址**: http://localhost:9093
- **配置钉钉告警**:
  1. 编辑 `alertmanager/alertmanager.yml`
  2. 替换 `YOUR_DINGTALK_TOKEN_HERE` 为真实Token
  3. 重启服务：`docker-compose restart alertmanager`

## 🔧 后端集成配置

### 1️⃣ 更新 `.env` 文件（已自动配置）
```bash
# 数据库配置（Docker版）
DB_HOST=localhost
DB_PORT=5432
DB_PASSWORD=123456

# Redis配置（Docker版）
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=123456
```

### 2️⃣ 启用 SkyWalking Agent（可选）
```bash
# 下载 SkyWalking Java Agent
cd backend
wget https://archive.apache.org/dist/skywalking/java-agent/9.7.0/apache-skywalking-java-agent-9.7.0.tgz
tar -xzf apache-skywalking-java-agent-9.7.0.tgz

# 启动后端（带Agent）
java -javaagent:skywalking-agent/skywalking-agent.jar \
     -Dskywalking.agent.service_name=smart-campus-backend \
     -Dskywalking.collector.backend_service=localhost:11800 \
     -jar smart-campus-app/target/smart-campus-app.jar
```

### 3️⃣ 启用 Prometheus Actuator（已配置）
后端 `application.yml` 已自动配置：
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

## 🛠️ 常用命令

### 服务管理
```bash
# 启动所有服务
docker compose up -d

# 启动单个服务
docker compose up -d postgres redis

# 停止所有服务
docker compose stop

# 停止并删除容器（保留数据卷）
docker compose down

# 停止并删除容器+数据卷（⚠️ 会删除所有数据！）
docker compose down -v

# 重启服务
docker compose restart

# 查看服务状态
docker compose ps

# 查看资源占用
docker stats
```

### 数据管理
```bash
# 备份 PostgreSQL 数据
docker exec smart-campus-postgres pg_dump -U smart_campus smart_campus > backup_$(date +%Y%m%d).sql

# 恢复 PostgreSQL 数据
cat backup_20250122.sql | docker exec -i smart-campus-postgres psql -U smart_campus -d smart_campus

# 备份 Redis 数据
docker exec smart-campus-redis redis-cli -a 123456 --rdb /data/dump.rdb

# 清空 Redis 缓存
docker exec smart-campus-redis redis-cli -a 123456 FLUSHALL

# 备份 MongoDB 数据
docker exec smart-campus-mongodb mongodump --uri="mongodb://root:123456@localhost:27017/smart_campus_ai?authSource=admin" --out=/data/backup

# 恢复 MongoDB 数据
docker exec smart-campus-mongodb mongorestore --uri="mongodb://root:123456@localhost:27017/smart_campus_ai?authSource=admin" /data/backup/smart_campus_ai
```

### 日志查看
```bash
# 实时查看所有日志
docker compose logs -f

# 查看最近100行日志
docker compose logs --tail=100

# 查看特定服务的日志
docker compose logs -f postgres
docker compose logs -f skywalking-oap
```

## 🩺 健康检查

### 一键检查所有服务
```bash
# PostgreSQL
docker exec smart-campus-postgres pg_isready -U smart_campus
# 预期：accepting connections

# Redis
docker exec smart-campus-redis redis-cli -a 123456 ping
# 预期：PONG

# MongoDB
docker exec smart-campus-mongodb mongosh --eval "db.adminCommand('ping')" -u root -p 123456 --authenticationDatabase admin
# 预期：{ ok: 1 }

# SkyWalking OAP
curl http://localhost:12800/graphql
# 预期：返回 GraphQL schema

# Prometheus
curl http://localhost:9090/-/healthy
# 预期：Prometheus is Healthy.

# Grafana
curl http://localhost:3000/api/health
# 预期：{"database":"ok"}
```

## 📊 监控配置指南

### Grafana 仪表板推荐

| 仪表板ID | 名称 | 用途 |
|---------|------|------|
| 4701 | JVM (Micrometer) | Java应用监控 |
| 11074 | Node Exporter | 系统资源监控 |
| 6417 | Spring Boot Statistics | Spring Boot应用 |
| 763 | Redis Dashboard | Redis监控 |
| 9628 | PostgreSQL Database | PostgreSQL监控 |

**导入步骤**：
1. 打开 Grafana → Dashboard → Import
2. 输入仪表板ID（如 `4701`）
3. 选择数据源：`Prometheus`
4. 点击 Import

### Prometheus 告警规则（示例）

创建 `prometheus/rules/alerts.yml`：
```yaml
groups:
  - name: smart-campus-alerts
    interval: 30s
    rules:
      # 服务宕机告警
      - alert: ServiceDown
        expr: up == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "服务 {{ $labels.job }} 宕机"
          description: "{{ $labels.instance }} 已宕机超过1分钟"

      # 高CPU使用率
      - alert: HighCPU
        expr: process_cpu_usage > 0.8
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "CPU使用率过高"
          description: "{{ $labels.job }} CPU使用率 {{ $value }}% 持续5分钟"

      # JVM内存告警
      - alert: HighMemory
        expr: jvm_memory_used_bytes / jvm_memory_max_bytes > 0.9
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "JVM内存使用率过高"
          description: "{{ $labels.job }} 内存使用率超过90%"
```

## 🚨 故障排查

### PostgreSQL 无法连接
```bash
# 1. 检查容器状态
docker compose ps postgres

# 2. 查看日志
docker compose logs postgres

# 3. 检查端口占用
lsof -i :5432

# 4. 重启服务
docker compose restart postgres
```

### Redis 连接失败
```bash
# 1. 测试连接
redis-cli -h localhost -p 6379 -a 123456 ping

# 2. 检查密码配置
docker exec smart-campus-redis redis-cli -a 123456 CONFIG GET requirepass

# 3. 查看日志
docker compose logs redis
```

### SkyWalking 无数据
```bash
# 1. 检查 OAP Server 状态
curl http://localhost:12800/graphql

# 2. 检查 Agent 配置（后端启动参数）
# 确保：-Dskywalking.collector.backend_service=localhost:11800

# 3. 查看 OAP 日志
docker compose logs skywalking-oap
```

### Prometheus 无法抓取数据
```bash
# 1. 检查 Targets 状态
open http://localhost:9090/targets

# 2. 确认后端 Actuator 开启
curl http://localhost:8100/actuator/prometheus

# 3. 检查 prometheus.yml 配置
cat prometheus/prometheus.yml
```

## 🔐 安全建议

### 生产环境配置
```bash
# 1. 修改默认密码
# 编辑 docker-compose.yml，修改：
#   - POSTGRES_PASSWORD
#   - Redis requirepass
#   - Grafana admin密码

# 2. 限制端口访问（仅允许内网）
# 修改 docker-compose.yml 端口映射：
#   ports:
#     - "127.0.0.1:5432:5432"  # 仅本机访问

# 3. 启用 TLS/SSL
# PostgreSQL: 配置 SSL 证书
# Redis: 启用 redis-tls

# 4. 配置防火墙
ufw allow from 192.168.0.0/16 to any port 5432
ufw allow from 192.168.0.0/16 to any port 6379
```

## 📚 参考文档

- [PostgreSQL 官方文档](https://www.postgresql.org/docs/14/)
- [Redis 官方文档](https://redis.io/documentation)
- [SkyWalking 文档](https://skywalking.apache.org/docs/)
- [Prometheus 文档](https://prometheus.io/docs/)
- [Grafana 文档](https://grafana.com/docs/)
- [AlertManager 文档](https://prometheus.io/docs/alerting/latest/alertmanager/)

---

**🎉 祝你使用愉快！遇到问题随时查看日志或提Issue！**
