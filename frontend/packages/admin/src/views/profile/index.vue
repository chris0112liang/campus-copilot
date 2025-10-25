<template>
  <div class="profile-container">
    <h2 class="page-title">个人中心</h2>

    <el-row :gutter="20">
      <!-- 左侧：个人信息卡片 -->
      <el-col :span="8">
        <el-card class="profile-card">
          <div class="profile-header">
            <el-avatar :size="100" :src="userInfo.avatar">
              <el-icon :size="50"><User /></el-icon>
            </el-avatar>
            <div class="profile-name">{{ userInfo.realName }}</div>
            <div class="profile-role">
              <el-tag type="success" size="small">{{ userInfo.roleName }}</el-tag>
            </div>
          </div>

          <div class="profile-info">
            <div class="info-item">
              <el-icon><User /></el-icon>
              <span class="label">用户名:</span>
              <span class="value">{{ userInfo.username }}</span>
            </div>
            <div class="info-item">
              <el-icon><Message /></el-icon>
              <span class="label">邮箱:</span>
              <span class="value">{{ userInfo.email }}</span>
            </div>
            <div class="info-item">
              <el-icon><Phone /></el-icon>
              <span class="label">手机:</span>
              <span class="value">{{ userInfo.phone }}</span>
            </div>
            <div class="info-item">
              <el-icon><OfficeBuilding /></el-icon>
              <span class="label">部门:</span>
              <span class="value">{{ userInfo.department }}</span>
            </div>
            <div class="info-item">
              <el-icon><Calendar /></el-icon>
              <span class="label">注册时间:</span>
              <span class="value">{{ userInfo.createTime }}</span>
            </div>
          </div>

          <div class="profile-actions">
            <el-button type="primary" @click="editDialogVisible = true" style="width: 100%;">
              <el-icon><Edit /></el-icon>
              编辑个人信息
            </el-button>
          </div>
        </el-card>

        <!-- 快捷操作 -->
        <el-card class="quick-actions-card" style="margin-top: 20px;">
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button @click="passwordDialogVisible = true" style="width: 100%; margin-bottom: 12px;">
              <el-icon><Lock /></el-icon>
              修改密码
            </el-button>
            <el-button @click="handleLogout" type="danger" style="width: 100%;">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：详细信息 -->
      <el-col :span="16">
        <!-- 统计卡片 -->
        <el-row :gutter="20" class="stats-row">
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="stat-content">
                <el-icon :size="32" color="#409eff"><Document /></el-icon>
                <div class="stat-info">
                  <div class="stat-value">128</div>
                  <div class="stat-label">操作记录</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="stat-content">
                <el-icon :size="32" color="#67c23a"><Clock /></el-icon>
                <div class="stat-info">
                  <div class="stat-value">45</div>
                  <div class="stat-label">在线时长(h)</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="stat-content">
                <el-icon :size="32" color="#e6a23c"><Star /></el-icon>
                <div class="stat-info">
                  <div class="stat-value">98</div>
                  <div class="stat-label">收藏数</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 最近活动 -->
        <el-card class="activity-card">
          <template #header>
            <span>最近活动</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(activity, index) in recentActivities"
              :key="index"
              :timestamp="activity.timestamp"
              placement="top"
            >
              <div class="activity-content">
                <el-icon :color="activity.color"><component :is="activity.icon" /></el-icon>
                <span>{{ activity.content }}</span>
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <!-- 系统设置 -->
        <el-card class="settings-card">
          <template #header>
            <span>系统设置</span>
          </template>
          <el-form label-width="120px">
            <el-form-item label="主题模式">
              <el-switch
                v-model="settings.darkMode"
                active-text="暗黑模式"
                inactive-text="明亮模式"
                @change="handleThemeChange"
              />
            </el-form-item>
            <el-form-item label="消息通知">
              <el-switch
                v-model="settings.notification"
                active-text="开启"
                inactive-text="关闭"
              />
            </el-form-item>
            <el-form-item label="邮件提醒">
              <el-switch
                v-model="settings.emailNotification"
                active-text="开启"
                inactive-text="关闭"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <!-- 编辑个人信息对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑个人信息" width="600px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="部门">
          <el-input v-model="editForm.department" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveProfile" :loading="saveLoading">
          保存
        </el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="500px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword" :loading="passwordLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { useRouter } from 'vue-router'
import {
  User,
  Message,
  Phone,
  OfficeBuilding,
  Calendar,
  Edit,
  Lock,
  SwitchButton,
  Document,
  Clock,
  Star,
  Check,
  Warning,
  Delete
} from '@element-plus/icons-vue'
import { useUserStore } from '@smart-campus/common'

const router = useRouter()
const userStore = useUserStore()

const userInfo = ref({
  username: 'admin',
  realName: '管理员',
  roleName: '超级管理员',
  email: 'admin@smartcampus.com',
  phone: '13800138000',
  department: '信息技术部',
  avatar: '',
  createTime: '2025-01-01 10:00:00'
})

const editDialogVisible = ref(false)
const passwordDialogVisible = ref(false)
const saveLoading = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref<FormInstance>()

const editForm = reactive({
  realName: userInfo.value.realName,
  email: userInfo.value.email,
  phone: userInfo.value.phone,
  department: userInfo.value.department
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次密码输入不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const settings = reactive({
  darkMode: false,
  notification: true,
  emailNotification: true
})

const recentActivities = ref([
  {
    content: '修改了用户"张三"的权限',
    timestamp: '2025-10-09 14:30',
    icon: 'Edit',
    color: '#409eff'
  },
  {
    content: '批改了学生"李四"的作业',
    timestamp: '2025-10-09 11:20',
    icon: 'Check',
    color: '#67c23a'
  },
  {
    content: '删除了一条异常操作日志',
    timestamp: '2025-10-08 16:45',
    icon: 'Delete',
    color: '#f56c6c'
  },
  {
    content: '系统检测到登录异常',
    timestamp: '2025-10-08 09:15',
    icon: 'Warning',
    color: '#e6a23c'
  }
])

const handleSaveProfile = async () => {
  saveLoading.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))

    Object.assign(userInfo.value, editForm)
    ElMessage.success('个人信息保存成功')
    editDialogVisible.value = false
  } catch (error: any) {
    ElMessage.error(error.message || '保存失败')
  } finally {
    saveLoading.value = false
  }
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate()

  passwordLoading.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))

    ElMessage.success('密码修改成功，请重新登录')
    passwordDialogVisible.value = false

    // 延迟退出登录
    setTimeout(() => {
      handleLogout()
    }, 1500)
  } catch (error: any) {
    ElMessage.error(error.message || '修改密码失败')
  } finally {
    passwordLoading.value = false
  }
}

const handleThemeChange = (value: boolean) => {
  ElMessage.info(`已切换到${value ? '暗黑' : '明亮'}模式（功能开发中）`)
}

const handleSaveSettings = () => {
  ElMessage.success('设置保存成功')
}

const handleLogout = async () => {
  await ElMessageBox.confirm('确认退出登录吗？', '提示', {
    type: 'warning'
  })

  try {
    await userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch (error: any) {
    ElMessage.error(error.message || '退出失败')
  }
}
</script>

<style lang="scss" scoped>
.profile-container {
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 20px;
  }

  .profile-card {
    .profile-header {
      text-align: center;
      padding: 20px 0;
      border-bottom: 1px solid #e4e7ed;

      .profile-name {
        font-size: 24px;
        font-weight: 600;
        margin-top: 16px;
        color: #303133;
      }

      .profile-role {
        margin-top: 8px;
      }
    }

    .profile-info {
      padding: 20px 0;

      .info-item {
        display: flex;
        align-items: center;
        padding: 12px 0;
        gap: 8px;

        .el-icon {
          color: #909399;
        }

        .label {
          font-weight: 600;
          color: #606266;
          min-width: 80px;
        }

        .value {
          color: #303133;
        }
      }
    }

    .profile-actions {
      padding-top: 20px;
      border-top: 1px solid #e4e7ed;
    }
  }

  .quick-actions-card {
    .quick-actions {
      .el-button {
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 6px;
      }
    }
  }

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;
        gap: 16px;

        .stat-info {
          .stat-value {
            font-size: 28px;
            font-weight: 600;
            color: #303133;
            margin-bottom: 4px;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
          }
        }
      }
    }
  }

  .activity-card {
    margin-bottom: 20px;

    .activity-content {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
    }
  }

  .settings-card {
    .el-form-item {
      margin-bottom: 24px;
    }
  }
}
</style>
