# @smart-campus/admin — Admin Dashboard

Vue 3 + TypeScript + Element Plus + Pinia. The administration panel for system administrators and academic staff.

## Quick Start

```bash
cd frontend
pnpm install
pnpm dev:admin   # http://localhost:5173
```

## Features

- User, role, menu, and department management (RBAC)
- Course, enrollment, grade, and exam administration
- AI chat interface and homework grading dashboard
- Button-level permission control via directives
- Dark/light theme and personal settings

## Structure

```
src/
├── components/
│   ├── layout/          # AppLayout, Header, Sidebar
│   └── common/          # Shared components
├── views/
│   ├── login/           # Login page
│   ├── dashboard/       # Home dashboard
│   ├── system/          # Users, roles, menus, audit log
│   ├── education/       # Students, courses, scores, exams
│   ├── ai/              # AI chat, grading, statistics
│   └── profile/         # Profile & settings
├── router/              # Route config (static + dynamic)
├── App.vue
└── main.ts
```

## API Usage

All API clients are imported from the shared `@smart-campus/common` package:

```typescript
import { userApi, roleApi, courseApi } from '@smart-campus/common'

const users = await userApi.getUserList({ current: 1, size: 10 })
```
