/**
 * Vite配置文件
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 管理后台Vite配置 - 路径别名、插件、代理等
 */

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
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
    })
  ],

  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
      '@common': resolve(__dirname, '../common/src')
    }
  },

  server: {
    port: 5173,
    host: true,
    open: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8100',
        changeOrigin: true
      }
    }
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
    
    // 分包策略优化
    rollupOptions: {
      output: {
        manualChunks: {
          // Vue核心库
          'vue-vendor': ['vue', 'vue-router', 'pinia'],
          // Element Plus UI库
          'element-plus': ['element-plus'],
          // ECharts图表库
          'echarts': ['echarts'],
          // 工具库
          'utils': ['axios', 'dayjs']
        },
        // 文件命名优化
        chunkFileNames: 'js/[name]-[hash].js',
        entryFileNames: 'js/[name]-[hash].js',
        assetFileNames: '[ext]/[name]-[hash].[ext]'
      }
    },
    
    // 生产环境移除console（需要terser插件）
    minify: 'terser',
    terserOptions: {
      compress: {
        drop_console: true,      // 移除console.log
        drop_debugger: true,     // 移除debugger
        pure_funcs: ['console.log', 'console.error', 'console.warn']
      }
    }
  },
  
  // CSS配置
  css: {
    // 启用CSS代码分割
    devSourcemap: true
  },
  
  // 优化依赖
  optimizeDeps: {
    include: ['vue', 'vue-router', 'pinia', 'element-plus', 'axios']
  }
})
