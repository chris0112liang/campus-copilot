<template>
  <div class="app-layout">
    <!-- 侧边栏 -->
    <AppSidebar
      :collapse="isCollapse"
      @toggle="toggleSidebar"
    />

    <!-- 主体内容区 -->
    <div class="app-main-container" :class="{ 'is-collapse': isCollapse }">
      <!-- 顶部导航栏 -->
      <AppHeader
        :collapse="isCollapse"
        @toggle="toggleSidebar"
      />

      <!-- 主内容区 -->
      <AppMain />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import AppSidebar from './AppSidebar.vue'
import AppHeader from './AppHeader.vue'
import AppMain from './AppMain.vue'

// 侧边栏折叠状态
const isCollapse = ref(false)

// 切换侧边栏折叠状态
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}
</script>

<style scoped lang="scss">
.app-layout {
  display: flex;
  height: 100vh;
  width: 100%;
  overflow: hidden;

  .app-main-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    transition: margin-left 0.3s;
    margin-left: 200px;
    background-color: #f5f7fa;

    &.is-collapse {
      margin-left: 64px;
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .app-layout {
    .app-main-container {
      margin-left: 0;

      &.is-collapse {
        margin-left: 0;
      }
    }
  }
}</style>