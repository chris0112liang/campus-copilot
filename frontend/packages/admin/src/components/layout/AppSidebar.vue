<template>
  <div class="app-sidebar-content">
    <!-- Logo区域 -->
    <div class="sidebar-logo">
      <img v-if="!sidebarCollapsed" src="@/assets/images/logo.png" alt="Logo" class="logo-img" />
      <span v-if="!sidebarCollapsed" class="logo-title">智慧校园</span>
    </div>

    <!-- 菜单区域 -->
    <el-menu
      :default-active="activeMenu"
      :collapse="sidebarCollapsed"
      :unique-opened="true"
      :router="true"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409eff"
      class="sidebar-menu"
    >
      <sidebar-item
        v-for="route in menuRoutes"
        :key="route.path"
        :route="route"
      />
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@smart-campus/common'
import { asyncRoutes } from '@/router'
import SidebarItem from './SidebarItem.vue'

const route = useRoute()
const appStore = useAppStore()

const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
const activeMenu = computed(() => route.path)

// 过滤隐藏的菜单
const menuRoutes = computed(() =>
  asyncRoutes.filter(r => !r.meta?.hidden)
)
</script>

<style lang="scss" scoped>
.app-sidebar-content {
  height: 100%;
  display: flex;
  flex-direction: column;

  .sidebar-logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    background-color: #2b3a4b;
    border-bottom: 1px solid #1f2d3d;

    .logo-img {
      width: 32px;
      height: 32px;
    }

    .logo-title {
      font-size: 18px;
      font-weight: 600;
      color: #fff;
    }
  }

  .sidebar-menu {
    flex: 1;
    border-right: none;
    overflow-y: auto;

    &:not(.el-menu--collapse) {
      width: 210px;
    }
  }
}
</style>
