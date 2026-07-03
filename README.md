# Campus Copilot 校园助手

<div align="center">

![Java](https://img.shields.io/badge/JDK-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Vue 3](https://img.shields.io/badge/Vue%203-4E-A100)
![License](https://img.shields.io/badge/License-MIT-blue)

智慧校园全栈解决方案 · 多模块单体架构 · 默认端口 8100

</div>

---

## 项目概述

Campus Copilot 是一个面向高校场景的智慧校园系统，覆盖教务、AI 助手、图书馆、宿舍、公告通知、报修反馈等核心业务域。后端采用 Spring Boot 3 + Maven 多模块单体架构，前端使用 Vue 3 + Vite + Element Plus，数据库默认 PostgreSQL。

**亮点**：内置多模型 AI 对话/作业批改/Agent 功能、图书馆座位预约、宿舍报修等高频校园场景，完美展示全栈工程能力。

---

## 技术栈

| 层次 | 技术 |
| --- | --- |
| **后端核心** | Spring Boot 3.5.0, Spring Security, Spring MVC, WebFlux (SSE) |
| **数据访问** | MyBatis-Plus, Flyway 数据迁移, Druid 连接池 |
| **缓存 & 消息** | Redis (Redisson), RabbitMQ |
| **AI 集成** | OpenAI / Gemini / DeepSeek / Anthropic / 智谱AI 等多模型适配 |
| **数据库** | PostgreSQL 16 (主库), MongoDB (AI 会话日志) |
| **前端** | Vue 3, Vite, TypeScript, Pinia, Element Plus |
| **运维** | Docker Compose, Prometheus, Grafana, SkyWalking |

---

## 后端模块

| 模块 | 说明 |
| --- | --- |
| `smart-campus-common` | 公共基础设施：异常处理、工具类、缓存、配置、AOP |
| `smart-campus-auth` | 认证授权：JWT 登录、OAuth2、账号安全策略 |
| `smart-campus-system` | 系统管理：用户、角色、菜单、组织、字典、操作日志 |
| `smart-campus-ai` | AI 助手：6 大模型适配、智能对话、作业批改、Agent 函数调用 |
| `smart-campus-file` | 文件管理：本地/OSS 存储抽象、上传策略、文件预览 |
| `smart-campus-notice` | 通知公告：站内信、邮件、短信、推送策略 |
| `smart-campus-library` | 图书馆：图书管理、座位预约、违章管理、智能推荐 |
| `smart-campus-dorm` | 宿舍管理：楼宇床位、入住调换、报修维修 |
| `smart-campus-feedback` | 意见反馈：领导信箱、投诉建议、报修跟踪 |
| `smart-campus-app` | 聚合启动模块，装配所有依赖 |

---

## 快速开始

### 环境要求

| 组件 | 版本 |
| --- | --- |
| JDK | 17+ (推荐 Temurin 17 LTS) |
| Maven | 3.9+ |
| PostgreSQL | 14+ |
| Redis | 6+ |
| Node.js & pnpm | 18+ / 8+ (前端) |

### 启动步骤

```bash
# 1. 创建数据库
createdb smart_campus

# 2. 构建后端
cd backend
mvn clean install -DskipTests

# 3. 运行（首次启动 Flyway 自动建表）
mvn -pl smart-campus-app spring-boot:run -Dspring-boot.run.profiles=dev

# 4. 启动前端（另一终端）
cd frontend
pnpm install
pnpm dev
```

- 后端地址: `http://localhost:8100`
- API 文档: `http://localhost:8100/doc.html` (Knife4j)

### Docker 启动（替代方案）

```bash
cd docker
docker compose up -d   # 启动 PostgreSQL + Redis + MongoDB
cd ..
mvn -pl smart-campus-app spring-boot:run
```

---

## AI 模块功能（亮点）

| 功能 | 说明 |
| --- | --- |
| 6 模型适配器 | OpenAI / Gemini / DeepSeek / Anthropic / z.ai / 智谱AI 统一接口 |
| 智能降级 | 主模型失败 → 备用模型自动切换 |
| 流式对话 | SSE 实时输出，基于 WebFlux |
| 作业批改 | 异步 RabbitMQ 处理，GPT-4 评分与反馈 |
| Agent 工具 | 12 个内置工具（选课、考勤、报修等），函数调用机制 |
| 配置管理 | 动态更新、版本控制、审计日志、导入导出 |

---

## 项目结构

```
campus-copilot/
├── backend/                  # Java 后端（Maven 多模块）
│   ├── smart-campus-app/     # 聚合启动模块
│   ├── smart-campus-common/  # 公共基础设施
│   ├── smart-campus-*/       # 业务模块（见上表）
│   └── pom.xml               # 父 POM
├── frontend/                 # Vue 3 + Vite 前端（Student + Admin）
├── docker/                   # Docker Compose 编排
├── .env.example              # 环境变量示例
└── README.md
```

---

## 开源协议

[MIT License](LICENSE)
