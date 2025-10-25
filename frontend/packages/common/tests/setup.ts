/**
 * Vitest全局Setup
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 测试前全局初始化（Mock、环境变量等）
 */

import { vi } from 'vitest'

// Mock localStorage
const localStorageMock = {
  getItem: vi.fn((key: string) => null),
  setItem: vi.fn((key: string, value: string) => {}),
  removeItem: vi.fn((key: string) => {}),
  clear: vi.fn(() => {}),
  key: vi.fn((index: number) => null),
  length: 0
}

Object.defineProperty(global, 'localStorage', {
  value: localStorageMock,
  writable: true
})

// Mock sessionStorage
const sessionStorageMock = {
  getItem: vi.fn((key: string) => null),
  setItem: vi.fn((key: string, value: string) => {}),
  removeItem: vi.fn((key: string) => {}),
  clear: vi.fn(() => {}),
  key: vi.fn((index: number) => null),
  length: 0
}

Object.defineProperty(global, 'sessionStorage', {
  value: sessionStorageMock,
  writable: true
})

// Mock window.matchMedia（用于主题切换测试）
Object.defineProperty(window, 'matchMedia', {
  writable: true,
  value: vi.fn().mockImplementation(query => ({
    matches: false,
    media: query,
    onchange: null,
    addListener: vi.fn(),
    removeListener: vi.fn(),
    addEventListener: vi.fn(),
    removeEventListener: vi.fn(),
    dispatchEvent: vi.fn()
  }))
})

// Mock import.meta.env
if (!import.meta.env) {
  Object.defineProperty(import.meta, 'env', {
    value: {
      VITE_API_BASE_URL: 'http://localhost:8100',
      DEV: true,
      PROD: false,
      MODE: 'test'
    },
    writable: true
  })
}

// 全局测试钩子
beforeEach(() => {
  // 每个测试前重置Mock
  vi.clearAllMocks()
  localStorageMock.clear()
  sessionStorageMock.clear()
})

afterEach(() => {
  // 每个测试后清理
  vi.restoreAllMocks()
})

console.log('✅ [Vitest Setup] 测试环境初始化完成')
