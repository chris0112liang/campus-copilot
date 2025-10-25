<template>
  <div class="app-main">
    <router-view v-slot="{ Component, route }">
      <transition name="fade-transform" mode="out-in">
        <keep-alive :include="cachedViews">
          <component :is="Component" :key="route.path" />
        </keep-alive>
      </transition>
    </router-view>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const cachedViews = ref<string[]>([])

// 监听路由变化，管理缓存
watch(
  () => route.name,
  (name) => {
    if (name && typeof name === 'string') {
      // 判断是否需要缓存
      const shouldCache = route.meta?.cache !== false
      if (shouldCache && !cachedViews.value.includes(name)) {
        cachedViews.value.push(name)
      }
    }
  },
  { immediate: true }
)
</script>

<style scoped lang="scss">
.app-main {
  flex: 1;
  overflow: auto;
  background-color: #f5f7fa;
  padding: 20px;

  // 页面切换动画
  .fade-transform-leave-active,
  .fade-transform-enter-active {
    transition: all 0.3s;
  }

  .fade-transform-enter-from {
    opacity: 0;
    transform: translateX(-20px);
  }

  .fade-transform-leave-to {
    opacity: 0;
    transform: translateX(20px);
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .app-main {
    padding: 10px;
  }
}</style>