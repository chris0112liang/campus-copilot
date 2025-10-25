/**
 * Vite配置文件 - 公共门户
 *
 * @author BaSui 😎
 * @date 2025-10-23
 * @description 公共门户Vite配置 - 路径别名、插件、代理、SEO优化
 */

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import { viteMockServe } from 'vite-plugin-mock'

export default defineConfig(({ command }) => ({
  plugins: [
    vue(),

    // 自动导入Vue相关函数
    AutoImport({
      imports: ['vue', 'vue-router', 'pinia'],
      resolvers: [ElementPlusResolver()],
      dts: 'src/auto-imports.d.ts'
    }),

    // 自动导入Element Plus组件
    Components({
      resolvers: [ElementPlusResolver()],
      dts: 'src/components.d.ts'
    }),

    // Mock数据（仅在开发环境启用）
    viteMockServe({
      mockPath: 'mock',
      enable: command === 'serve', // 只在dev环境启用
      logger: true,
      watchFiles: true
    })
  ],

  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
      '@common': resolve(__dirname, '../common/src')
    }
  },

  server: {
    port: 5176,
    host: true,
    open: true
    // 🔥 BaSui注释：开发环境使用Mock数据，不需要proxy
    // 如果需要连接真实后端，请取消下面的注释并设置 VITE_USE_MOCK=false
    // proxy: {
    //   '/api/public': {
    //     target: 'http://localhost:8100',
    //     changeOrigin: true
    //   }
    // }
  },

  build: {
    target: 'es2020',
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false,
    chunkSizeWarningLimit: 1000,

    // 启用Gzip压缩报告
    reportCompressedSize: true,

    // 资源内联阈值（小于4KB的资源内联）
    assetsInlineLimit: 4096,

    // 分包策略优化（公共门户特别优化）
    rollupOptions: {
      output: {
        manualChunks: {
          // Vue核心库
          'vue-vendor': ['vue', 'vue-router', 'pinia'],
          // Element Plus UI库
          'element-plus': ['element-plus'],
          // 工具库
          'utils': ['axios']
        },
        // 文件命名优化
        chunkFileNames: 'js/[name]-[hash].js',
        entryFileNames: 'js/[name]-[hash].js',
        assetFileNames: '[ext]/[name]-[hash].[ext]'
      }
    },

    // 生产环境移除console
    minify: 'terser',
    terserOptions: {
      compress: {
        drop_console: true,
        drop_debugger: true,
        pure_funcs: ['console.log', 'console.error', 'console.warn']
      }
    }
  },

  // CSS配置
  css: {
    devSourcemap: true
  },

  // 优化依赖
  optimizeDeps: {
    include: ['vue', 'vue-router', 'pinia', 'element-plus', 'axios']
  }
}))
