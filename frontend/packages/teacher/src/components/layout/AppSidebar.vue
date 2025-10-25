<template>
  <div class="app-sidebar" :class="{ 'is-collapse': collapse }">
    <!-- Logo区域 -->
    <div class="sidebar-logo">
      <GraduationCap class="logo-icon" />
      <span v-if="!collapse" class="logo-title">教师门户</span>
    </div>

    <!-- 菜单区域 -->
    <el-scrollbar class="sidebar-scrollbar">
      <el-menu
        :default-active="activeMenu"
        :collapse="collapse"
        :collapse-transition="false"
        mode="vertical"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <template v-for="route in routes" :key="route.path">
          <SidebarItem
            v-if="!route.meta?.hidden"
            :item="route"
            :base-path="route.path"
          />
        </template>
      </el-menu>
    </el-scrollbar>

    <!-- 底部折叠按钮 -->
    <div class="sidebar-toggle" @click="handleToggle">
      <el-icon :size="20">
        <component :is="collapse ? 'Expand' : 'Fold'" />
      </el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import SidebarItem from './SidebarItem.vue'
import { GraduationCap } from '@element-plus/icons-vue'
import router from '@/router'

interface Props {
  collapse: boolean
}

const props = defineProps<Props>()
const emit = defineEmits<{
  toggle: []
}>()

const route = useRoute()

// 获取当前激活的菜单
const activeMenu = computed(() => {
  const { path } = route
  return path
})

// 获取路由列表
const routes = computed(() => {
  return router.getRoutes()
    .filter(r => r.meta && !r.meta.hidden && r.path !== '/')
    .sort((a, b) => {
      const orderA = a.meta?.order ?? 999
      const orderB = b.meta?.order ?? 999
      return orderA - orderB
    })
})

// 切换折叠状态
const handleToggle = () => {
  emit('toggle')
}
</script>

<style scoped lang="scss">
.app-sidebar {
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  width: 200px;
  background-color: #304156;
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
  z-index: 1001;

  &.is-collapse {
    width: 64px;

    .sidebar-logo {
      padding: 0 15px;

      .logo-title {
        display: none;
      }
    }
  }

  .sidebar-logo {
    height: 60px;
    display: flex;
    align-items: center;
    padding: 0 20px;
    background-color: #2b3747;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    transition: padding 0.3s;

    .logo-icon {
      width: 30px;
      height: 30px;
      color: #409EFF;
      flex-shrink: 0;
    }

    .logo-title {
      margin-left: 12px;
      font-size: 18px;
      font-weight: 600;
      color: #ffffff;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }

  .sidebar-scrollbar {
    flex: 1;
    overflow: hidden;

    :deep(.el-menu) {
      border-right: none;
      height: 100%;

      .el-menu-item {
        &:hover {
          background-color: #263445 !important;
        }

        &.is-active {
          background-color: #1e2936 !important;
        }
      }

      .el-sub-menu__title {
        &:hover {
          background-color: #263445 !important;
        }
      }
    }
  }

  .sidebar-toggle {
    height: 50px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-top: 1px solid rgba(255, 255, 255, 0.1);
    cursor: pointer;
    transition: background-color 0.3s;
    color: #bfcbd9;

    &:hover {
      background-color: #263445;
      color: #409EFF;
    }
  }
}

// 移动端隐藏侧边栏
@media screen and (max-width: 768px) {
  .app-sidebar {
    transform: translateX(-100%);

    &.is-active {
      transform: translateX(0);
    }
  }
}</style>