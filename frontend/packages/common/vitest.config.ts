/**
 * Vitest配置文件
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 前端公共模块单元测试配置
 */

import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],

  resolve: {
    alias: {
      '@': resolve(__dirname, './src')
    }
  },

  test: {
    // 测试环境（jsdom用于测试DOM操作）
    environment: 'jsdom',

    // 全局变量（避免每个测试文件都要import）
    globals: true,

    // 覆盖率配置
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html', 'lcov'],
      include: ['src/**/*.ts', 'src/**/*.vue'],
      exclude: [
        'src/**/*.d.ts',
        'src/**/*.spec.ts',
        'src/**/*.test.ts',
        'src/types/**',
        'src/**/index.ts',
        'src/api/mock-data.ts'
      ],
      // 覆盖率阈值（严格要求）
      lines: 80,
      functions: 80,
      branches: 70,
      statements: 80
    },

    // 测试超时时间（ms）
    testTimeout: 10000,

    // 包含的测试文件模式
    include: ['src/**/*.{test,spec}.{js,ts,jsx,tsx}'],

    // 排除的文件
    exclude: [
      'node_modules',
      'dist',
      '.idea',
      '.git',
      '.cache'
    ],

    // Setup文件（测试前执行）
    setupFiles: ['./tests/setup.ts'],

    // 测试隔离（每个测试文件独立运行）
    isolate: true,

    // 监听模式配置
    watch: false,

    // 输出配置
    outputFile: {
      json: './coverage/test-results.json',
      html: './coverage/index.html'
    },

    // Mock配置
    mockReset: true,
    restoreMocks: true,
    clearMocks: true
  }
})
