<template>
  <div class="app-header">
    <!-- 左侧区域 -->
    <div class="header-left">
      <!-- 折叠按钮 -->
      <el-icon class="collapse-btn" @click="handleToggle" :size="20">
        <component :is="collapse ? 'Expand' : 'Fold'" />
      </el-icon>

      <!-- 面包屑导航 -->
      <el-breadcrumb class="breadcrumb" separator="/">
        <el-breadcrumb-item :to="{ path: '/dashboard' }">
          首页
        </el-breadcrumb-item>
        <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
          {{ item.meta?.title || item.name }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 右侧区域 -->
    <div class="header-right">
      <!-- 全屏按钮 -->
      <el-tooltip content="全屏" placement="bottom">
        <el-icon class="header-icon" @click="toggleFullscreen" :size="20">
          <FullScreen />
        </el-icon>
      </el-tooltip>

      <!-- 消息通知 -->
      <el-popover
        placement="bottom"
        :width="300"
        trigger="click"
      >
        <template #reference>
          <el-badge :value="unreadCount" :max="99" class="header-badge">
            <el-icon class="header-icon" :size="20">
              <Bell />
            </el-icon>
          </el-badge>
        </template>
        <div class="notification-list">
          <div class="notification-header">
            <span>消息通知</span>
            <el-link type="primary" :underline="false" @click="handleViewAll">
              查看全部
            </el-link>
          </div>
          <el-scrollbar max-height="300px">
            <div
              v-for="item in notifications"
              :key="item.id"
              class="notification-item"
              @click="handleNotificationClick(item)"
            >
              <div class="notification-title">{{ item.title }}</div>
              <div class="notification-time">{{ item.time }}</div>
            </div>
            <el-empty v-if="notifications.length === 0" description="暂无消息" />
          </el-scrollbar>
        </div>
      </el-popover>

      <!-- 用户信息 -->
      <el-dropdown class="user-dropdown" trigger="click">
        <div class="user-info">
          <el-avatar :size="32" :src="userInfo.avatar">
            {{ userInfo.username?.charAt(0) }}
          </el-avatar>
          <span class="user-name">{{ userInfo.realName || userInfo.username }}</span>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="handleProfile">
              <el-icon><User /></el-icon>
              个人中心
            </el-dropdown-item>
            <el-dropdown-item @click="handlePassword">
              <el-icon><Lock /></el-icon>
              修改密码
            </el-dropdown-item>
            <el-dropdown-item @click="handleWorkload">
              <el-icon><DataAnalysis /></el-icon>
              工作量统计
            </el-dropdown-item>
            <el-dropdown-item divided @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@smart-campus/common'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Expand,
  Fold,
  FullScreen,
  Bell,
  User,
  Lock,
  DataAnalysis,
  SwitchButton
} from '@element-plus/icons-vue'

interface Props {
  collapse: boolean
}

const props = defineProps<Props>()
const emit = defineEmits<{
  toggle: []
}>()

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 用户信息
const userInfo = computed(() => ({
  username: userStore.username,
  realName: userStore.realName,
  avatar: userStore.avatar
}))

// 面包屑数据
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title && item.path !== '/')
  return matched
})

// 消息通知相关
const notifications = ref<Array<{ id: number; title: string; time: string }>>([
  { id: 1, title: '您有新的作业待批改', time: '5分钟前' },
  { id: 2, title: '学生张三申请请假', time: '10分钟前' },
  { id: 3, title: '下周课表已更新', time: '1小时前' }
])
const unreadCount = computed(() => notifications.value.length)

// 切换侧边栏折叠状态
const handleToggle = () => {
  emit('toggle')
}

// 切换全屏
const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

// 查看所有消息
const handleViewAll = () => {
  router.push('/notification')
}

// 点击消息
const handleNotificationClick = (item: any) => {
  ElMessage.info(`查看消息：${item.title}`)
}

// 个人中心
const handleProfile = () => {
  router.push('/profile/info')
}

// 修改密码
const handlePassword = () => {
  router.push('/profile/password')
}

// 工作量统计
const handleWorkload = () => {
  router.push('/profile/workload')
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await userStore.logout()
    ElMessage.success('退出登录成功')
    router.push('/login')
  } catch {
    // 用户取消
  }
}
</script>

<style scoped lang="scss">
.app-header {
  height: 60px;
  background-color: #ffffff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);

  .header-left {
    display: flex;
    align-items: center;

    .collapse-btn {
      cursor: pointer;
      margin-right: 15px;
      color: #606266;
      transition: color 0.3s;

      &:hover {
        color: #409EFF;
      }
    }

    .breadcrumb {
      font-size: 14px;
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 20px;

    .header-icon {
      cursor: pointer;
      color: #606266;
      transition: color 0.3s;

      &:hover {
        color: #409EFF;
      }
    }

    .header-badge {
      display: flex;
      align-items: center;
    }

    .user-dropdown {
      .user-info {
        display: flex;
        align-items: center;
        gap: 8px;
        cursor: pointer;
        padding: 5px 10px;
        border-radius: 4px;
        transition: background-color 0.3s;

        &:hover {
          background-color: #f5f7fa;
        }

        .user-name {
          font-size: 14px;
          color: #303133;
        }
      }
    }
  }
}

// 消息通知列表
.notification-list {
  .notification-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 0;
    border-bottom: 1px solid #ebeef5;
    margin-bottom: 10px;

    span {
      font-size: 16px;
      font-weight: 500;
    }
  }

  .notification-item {
    padding: 10px;
    cursor: pointer;
    border-radius: 4px;
    transition: background-color 0.3s;

    &:hover {
      background-color: #f5f7fa;
    }

    .notification-title {
      font-size: 14px;
      color: #303133;
      margin-bottom: 5px;
    }

    .notification-time {
      font-size: 12px;
      color: #909399;
    }
  }
}</style>