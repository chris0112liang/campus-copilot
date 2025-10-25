<template>
  <div class="app-main-content">
    <!-- 错误边界包裹路由视图 -->
    <ErrorBoundary
      :show-in-dev="true"
      :report-error="import.meta.env.PROD"
      fallback-message="页面加载出现问题，请刷新重试"
      @error="handleComponentError"
    >
      <router-view v-slot="{ Component, route }">
        <transition name="fade-transform" mode="out-in">
          <keep-alive>
            <component :is="Component" :key="route.path" />
          </keep-alive>
        </transition>
      </router-view>
    </ErrorBoundary>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import ErrorBoundary from '../ErrorBoundary.vue'

// 处理组件错误
const handleComponentError = (error: Error, instance: any, info: string) => {
  console.error('🔥 页面组件错误:', error)

  // 开发环境显示详细错误
  if (import.meta.env.DEV) {
    ElMessage.error({
      message: `组件错误: ${error.message}`,
      duration: 5000,
      showClose: true
    })
  }

  // 生产环境可以上报到错误监控服务
  if (import.meta.env.PROD) {
    // TODO: 接入Sentry等错误监控服务
    console.log('上报错误到监控服务...')
  }
}
</script>

<style lang="scss" scoped>
.app-main-content {
  width: 100%;
  height: 100%;
}

// 路由切换动画
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>