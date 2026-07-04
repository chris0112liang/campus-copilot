# @smart-campus/student — Student Portal

Vue 3.4 + TypeScript + Element Plus + Pinia. The student-facing portal for course enrollment, grade viewing, attendance tracking, dormitory services, and tuition payment.

## Quick Start

```bash
cd frontend
pnpm install
pnpm dev:student   # http://localhost:5174
```

## Features

- Course browsing, enrollment, and schedule management
- Grade query with GPA calculation and analysis
- Attendance check-in and leave requests
- Dormitory info, repair submission, and visitor registration
- Tuition billing and payment history

## Structure

```
src/
├── views/
│   ├── login/           # Login page
│   ├── dashboard/       # Home dashboard
│   ├── profile/         # Profile & account settings
│   ├── course/          # Course list, enrollment, schedule
│   ├── score/           # Grade query, GPA, transcripts
│   ├── attendance/      # Check-in, leave requests
│   ├── dorm/            # Dorm info, repair requests
│   ├── notice/          # Notifications & messages
│   └── finance/         # Tuition & payments
├── router/
├── App.vue
└── main.ts
```

## API Usage

All API clients are imported from `@smart-campus/common`:

```typescript
import { courseApi, scoreApi, attendanceApi, dormApi } from '@smart-campus/common'

const response = await courseApi.pageCourses({ page: 1, size: 10 })
```
