<template>
  <el-container class="app-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '200px'" class="app-sidebar">
      <div class="logo-container" @click="router.push('/')">
        <el-icon v-if="isCollapse" :size="24"><School /></el-icon>
        <span v-else class="logo-text">学生门户</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        :collapse-transition="false"
        router
        class="sidebar-menu"
      >
        <template v-for="route in menuRoutes" :key="route.path">
          <sidebar-item :item="route" :base-path="route.path" />
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部导航 -->
      <el-header class="app-header">
        <div class="header-left">
          <el-icon
            class="collapse-btn"
            :size="20"
            @click="toggleSidebar"
          >
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>

          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.meta?.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 全屏按钮 -->
          <el-tooltip content="全屏" placement="bottom">
            <el-icon class="header-icon" @click="toggleFullscreen">
              <FullScreen />
            </el-icon>
          </el-tooltip>

          <!-- 消息通知 -->
          <el-badge :value="unreadCount" :hidden="unreadCount === 0">
            <el-icon class="header-icon" @click="router.push('/notice/message')">
              <Bell />
            </el-icon>
          </el-badge>

          <!-- 用户下拉菜单 -->
          <el-dropdown class="user-dropdown" trigger="click">
            <div class="user-info">
              <el-avatar :src="userStore.avatar" :size="32">
                {{ userStore.realName?.[0] || 'U' }}
              </el-avatar>
              <span class="user-name">{{ userStore.realName }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/profile')">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="router.push('/profile?tab=password')">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>

      <!-- 底部信息 -->
      <el-footer class="app-footer">
        <div class="footer-text">
          © 2025 智慧校园学生门户 | Powered by BaSui
        </div>
      </el-footer>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
/**
 * 主布局组件
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生门户主布局，包含侧边栏、顶部导航、主内容区和底部
 */

import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import SidebarItem from './SidebarItem.vue'
import { ElMessageBox } from 'element-plus'
import {
  School,
  Expand,
  Fold,
  FullScreen,
  Bell,
  User,
  Lock,
  SwitchButton
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 响应式状态
const isCollapse = ref(false)
const unreadCount = ref(0)

// 计算属性
const activeMenu = computed(() => route.path)

// 获取菜单路由
const menuRoutes = computed(() => {
  const layoutRoute = router.getRoutes().find(r => r.name === 'Layout')
  return layoutRoute?.children || []
})

// 面包屑导航
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta?.title)
  return matched.slice(1) // 去掉Layout层级
})

// 切换侧边栏折叠
function toggleSidebar() {
  isCollapse.value = !isCollapse.value
  localStorage.setItem('sidebarCollapse', String(isCollapse.value))
}

// 全屏切换
function toggleFullscreen() {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

// 退出登录
async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await userStore.logout()
  } catch {
    // 用户取消
  }
}

// 获取未读消息数
async function fetchUnreadCount() {
  // TODO: 调用API获取未读消息数
  unreadCount.value = 5 // 模拟数据
}

// 监听路由变化
watch(route, () => {
  // 路由变化时可以做一些处理
})

// 组件挂载
onMounted(() => {
  // 恢复侧边栏状态
  const savedState = localStorage.getItem('sidebarCollapse')
  if (savedState) {
    isCollapse.value = savedState === 'true'
  }

  // 获取未读消息数
  fetchUnreadCount()

  // 定时刷新未读消息数
  setInterval(fetchUnreadCount, 60000) // 每分钟刷新一次
})
</script>

<style lang="scss" scoped>
.app-container {
  height: 100vh;
  width: 100%;
}

.app-sidebar {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;

  .logo-container {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    background-color: #2b3544;
    color: #fff;

    .logo-text {
      font-size: 18px;
      font-weight: 600;
      letter-spacing: 1px;
    }
  }

  .sidebar-menu {
    border: none;
    height: calc(100% - 60px);
    background-color: #304156;

    :deep(.el-menu-item) {
      color: #bfcbd9;

      &.is-active {
        color: #fff;
        background-color: #1890ff !important;
      }

      &:hover {
        background-color: #263445;
      }
    }

    :deep(.el-sub-menu__title) {
      color: #bfcbd9;

      &:hover {
        background-color: #263445;
      }
    }
  }
}

.app-header {
  height: 60px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;

  .header-left {
    display: flex;
    align-items: center;

    .collapse-btn {
      cursor: pointer;
      transition: color 0.3s;

      &:hover {
        color: #409eff;
      }
    }

    .breadcrumb {
      margin-left: 20px;
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 20px;

    .header-icon {
      font-size: 18px;
      cursor: pointer;
      transition: color 0.3s;

      &:hover {
        color: #409eff;
      }
    }

    .user-dropdown {
      .user-info {
        display: flex;
        align-items: center;
        gap: 10px;
        cursor: pointer;

        .user-name {
          font-size: 14px;
          color: #606266;
        }
      }
    }
  }
}

.app-main {
  background-color: #f5f7fa;
  padding: 20px;
  min-height: calc(100vh - 120px);
}

.app-footer {
  height: 40px;
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  border-top: 1px solid #e4e7ed;

  .footer-text {
    font-size: 12px;
    color: #909399;
  }
}

// 页面切换动画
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