# @smart-campus/common — Shared Frontend Infrastructure

Shared API client, Pinia stores, utility functions, and common components for the Campus Copilot frontend monorepo.

## Modules

- **API client** — Axios wrapper with request caching, cancellation, and retry
- **Stores** — `useUserStore`, `useAppStore`, `useDictStore`, `useThemeStore`
- **Utilities** — date/currency formatting, validation, tree-data helpers, permission directives
- **Components** — `ErrorBoundary`, `GlobalLoading`, `ThemeSwitcher`
- **i18n** — Chinese/English locale support via `vue-i18n`
- **Types** — Full TypeScript type definitions for all data models

## Quick Start

```typescript
import { get, post, useUserStore, formatDate, buildTree } from '@smart-campus/common'

// API call with cache
const courses = await get('/api/courses', {}, { useCache: true, cacheTime: 5 * 60 * 1000 })

// State management
const userStore = useUserStore()
await userStore.login({ username: 'admin', password: '123456' })

// Utilities
formatDate(new Date())        // "2026-07-04"
buildTree(nodes, 'parentId')  // Tree struct
```

## Testing

```bash
pnpm test            # Watch mode
pnpm test:run        # Single run (CI)
pnpm test:coverage   # Coverage report
```

Coverage: ~90% (244 test cases across 7 test files).
