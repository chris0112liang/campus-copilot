<template>
  <el-container class="app-layout">
    <el-aside :width="sidebarWidth" class="app-sidebar">
      <app-sidebar />
    </el-aside>
    <el-container>
      <el-header class="app-header">
        <app-header />
      </el-header>
      <el-main class="app-main">
        <app-main />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useAppStore } from '@smart-campus/common'
import AppHeader from './AppHeader.vue'
import AppSidebar from './AppSidebar.vue'
import AppMain from './AppMain.vue'

const appStore = useAppStore()

const sidebarWidth = computed(() =>
  appStore.sidebarCollapsed ? '64px' : '210px'
)
</script>

<style lang="scss" scoped>
.app-layout {
  width: 100%;
  height: 100%;

  .app-sidebar {
    height: 100%;
    background-color: #304156;
    transition: width 0.3s;
    overflow-x: hidden;
  }

  .app-header {
    height: 60px;
    background-color: #fff;
    border-bottom: 1px solid #e6e6e6;
    padding: 0 20px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .app-main {
    background-color: #f0f2f5;
    padding: 20px;
    overflow-y: auto;
  }
}
</style>
