<template>
  <div class="profile-container">
    <el-tabs v-model="activeTab" class="profile-tabs">
      <!-- 个人信息 -->
      <el-tab-pane label="个人信息" name="info">
        <div class="card">
          <div class="profile-header">
            <div class="avatar-section">
              <el-avatar :size="100" :src="userInfo.avatar">
                {{ userInfo.realName?.[0] || 'U' }}
              </el-avatar>
              <el-button type="primary" plain size="small" @click="handleAvatarChange">
                更换头像
              </el-button>
            </div>
            <div class="basic-info">
              <h2>{{ userInfo.realName }}</h2>
              <p>{{ userInfo.studentId }} · {{ userInfo.className }}</p>
              <p>{{ userInfo.majorName }} · {{ userInfo.grade }}</p>
            </div>
          </div>

          <el-divider />

          <el-form
            ref="profileFormRef"
            :model="userInfo"
            :rules="profileRules"
            label-width="100px"
            class="profile-form"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="学号">
                  <el-input v-model="userInfo.studentId" disabled />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="姓名">
                  <el-input v-model="userInfo.realName" disabled />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="性别">
                  <el-radio-group v-model="userInfo.gender" disabled>
                    <el-radio :label="1">男</el-radio>
                    <el-radio :label="2">女</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="出生日期">
                  <el-date-picker
                    v-model="userInfo.birthday"
                    type="date"
                    placeholder="选择日期"
                    style="width: 100%"
                    disabled
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="专业">
                  <el-input v-model="userInfo.majorName" disabled />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="班级">
                  <el-input v-model="userInfo.className" disabled />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="userInfo.phone" placeholder="请输入手机号" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="userInfo.email" placeholder="请输入邮箱" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="个人简介" prop="description">
              <el-input
                v-model="userInfo.description"
                type="textarea"
                :rows="4"
                placeholder="请输入个人简介"
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleUpdateProfile">保存修改</el-button>
              <el-button @click="handleResetProfile">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <!-- 修改密码 -->
      <el-tab-pane label="修改密码" name="password">
        <div class="card">
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="120px"
            style="max-width: 600px"
          >
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入当前密码"
                show-password
              />
            </el-form-item>

            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码（6-20位）"
                show-password
              />
            </el-form-item>

            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleChangePassword">确认修改</el-button>
              <el-button @click="handleResetPassword">重置</el-button>
            </el-form-item>
          </el-form>

          <el-alert
            title="密码安全提示"
            type="warning"
            :closable="false"
            show-icon
            style="margin-top: 20px"
          >
            <ul style="margin: 0; padding-left: 20px">
              <li>密码长度应在6-20个字符之间</li>
              <li>建议使用字母、数字和特殊字符的组合</li>
              <li>不要使用生日、学号等容易猜测的密码</li>
              <li>定期修改密码可以提高账号安全性</li>
            </ul>
          </el-alert>
        </div>
      </el-tab-pane>

      <!-- 学籍信息 -->
      <el-tab-pane label="学籍信息" name="academic">
        <div class="card">
          <div class="academic-info">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="学号">
                {{ academicInfo.studentId }}
              </el-descriptions-item>
              <el-descriptions-item label="姓名">
                {{ academicInfo.realName }}
              </el-descriptions-item>
              <el-descriptions-item label="身份证号">
                {{ academicInfo.idCard }}
              </el-descriptions-item>
              <el-descriptions-item label="性别">
                {{ academicInfo.gender === 1 ? '男' : '女' }}
              </el-descriptions-item>
              <el-descriptions-item label="民族">
                {{ academicInfo.ethnicity }}
              </el-descriptions-item>
              <el-descriptions-item label="政治面貌">
                {{ academicInfo.politicalStatus }}
              </el-descriptions-item>
              <el-descriptions-item label="入学年份">
                {{ academicInfo.enrollmentYear }}
              </el-descriptions-item>
              <el-descriptions-item label="学制">
                {{ academicInfo.schoolSystem }}年
              </el-descriptions-item>
              <el-descriptions-item label="学院">
                {{ academicInfo.collegeName }}
              </el-descriptions-item>
              <el-descriptions-item label="专业">
                {{ academicInfo.majorName }}
              </el-descriptions-item>
              <el-descriptions-item label="班级">
                {{ academicInfo.className }}
              </el-descriptions-item>
              <el-descriptions-item label="学籍状态">
                <el-tag type="success">{{ academicInfo.status }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="户籍地址" :span="2">
                {{ academicInfo.homeAddress }}
              </el-descriptions-item>
              <el-descriptions-item label="联系地址" :span="2">
                {{ academicInfo.contactAddress }}
              </el-descriptions-item>
              <el-descriptions-item label="紧急联系人">
                {{ academicInfo.emergencyContact }}
              </el-descriptions-item>
              <el-descriptions-item label="紧急联系电话">
                {{ academicInfo.emergencyPhone }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </div>
      </el-tab-pane>

      <!-- 账号设置 -->
      <el-tab-pane label="账号设置" name="account">
        <div class="card">
          <div class="setting-item">
            <div class="setting-info">
              <h4>消息通知</h4>
              <p>接收系统通知、考试提醒、成绩发布等消息</p>
            </div>
            <el-switch v-model="settings.notification" />
          </div>

          <el-divider />

          <div class="setting-item">
            <div class="setting-info">
              <h4>邮件提醒</h4>
              <p>重要通知通过邮件发送提醒</p>
            </div>
            <el-switch v-model="settings.emailAlert" />
          </div>

          <el-divider />

          <div class="setting-item">
            <div class="setting-info">
              <h4>成绩公开</h4>
              <p>允许其他同学查看你的成绩排名</p>
            </div>
            <el-switch v-model="settings.scorePublic" />
          </div>

          <el-divider />

          <div class="setting-item">
            <div class="setting-info">
              <h4>登录保护</h4>
              <p>异常登录时需要进行二次验证</p>
            </div>
            <el-switch v-model="settings.loginProtection" />
          </div>

          <el-divider />

          <div class="setting-item">
            <div class="setting-info">
              <h4>账号注销</h4>
              <p>永久删除账号及所有相关数据（不可恢复）</p>
            </div>
            <el-button type="danger" plain size="small" @click="handleDeleteAccount">
              注销账号
            </el-button>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
/**
 * 个人中心页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生个人信息管理、密码修改、学籍信息查看等
 */

import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()

// Tab状态
const activeTab = ref('info')

// 表单引用
const profileFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()

// 用户信息
const userInfo = reactive({
  studentId: '2021010001',
  realName: '张三',
  gender: 1,
  birthday: '2003-05-15',
  majorName: '计算机科学与技术',
  className: '计科2101班',
  grade: '2021级',
  phone: '13800138000',
  email: 'zhangsan@example.com',
  avatar: '',
  description: '热爱学习，积极向上的好学生'
})

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 学籍信息
const academicInfo = reactive({
  studentId: '2021010001',
  realName: '张三',
  idCard: '330106****1234',
  gender: 1,
  ethnicity: '汉族',
  politicalStatus: '共青团员',
  enrollmentYear: '2021',
  schoolSystem: 4,
  collegeName: '计算机科学与工程学院',
  majorName: '计算机科学与技术',
  className: '计科2101班',
  status: '在读',
  homeAddress: '浙江省杭州市西湖区xxx街道xxx号',
  contactAddress: '浙江省杭州市xxx大学xxx宿舍',
  emergencyContact: '张父',
  emergencyPhone: '13900139000'
})

// 账号设置
const settings = reactive({
  notification: true,
  emailAlert: true,
  scorePublic: false,
  loginProtection: false
})

// 表单验证规则
const profileRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: any) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 更换头像
function handleAvatarChange() {
  ElMessage.info('头像上传功能正在开发中')
}

// 更新个人信息
async function handleUpdateProfile() {
  if (!profileFormRef.value) return

  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      const success = await userStore.updateProfile({
        phone: userInfo.phone,
        email: userInfo.email,
        description: userInfo.description
      })

      if (success) {
        ElMessage.success('个人信息更新成功')
      }
    }
  })
}

// 重置个人信息
function handleResetProfile() {
  // TODO: 从store恢复原始数据
  ElMessage.info('已重置到原始数据')
}

// 修改密码
async function handleChangePassword() {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      const success = await userStore.changePassword(
        passwordForm.oldPassword,
        passwordForm.newPassword
      )

      if (success) {
        // 清空表单
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
      }
    }
  })
}

// 重置密码表单
function handleResetPassword() {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.clearValidate()
}

// 注销账号
async function handleDeleteAccount() {
  try {
    await ElMessageBox.confirm(
      '注销账号将永久删除所有数据且无法恢复，确定要继续吗？',
      '危险操作',
      {
        confirmButtonText: '确定注销',
        cancelButtonText: '取消',
        type: 'error',
        confirmButtonClass: 'el-button--danger'
      }
    )

    ElMessage.info('账号注销功能暂未开放，请联系管理员')
  } catch {
    // 用户取消
  }
}

// 组件挂载
onMounted(() => {
  // 检查URL参数，自动切换到指定tab
  const tab = route.query.tab as string
  if (tab) {
    activeTab.value = tab
  }

  // TODO: 加载用户真实数据
})
</script>

<style lang="scss" scoped>
.profile-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

.profile-tabs {
  :deep(.el-tabs__content) {
    padding: 0;
  }
}

.card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  margin-top: 20px;
}

.profile-header {
  display: flex;
  gap: 40px;
  margin-bottom: 20px;

  .avatar-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
  }

  .basic-info {
    flex: 1;

    h2 {
      font-size: 24px;
      margin-bottom: 10px;
    }

    p {
      color: #606266;
      margin: 5px 0;
    }
  }
}

.profile-form {
  max-width: 800px;
  margin-top: 30px;
}

.academic-info {
  :deep(.el-descriptions) {
    margin-top: 20px;
  }
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;

  .setting-info {
    flex: 1;

    h4 {
      font-size: 16px;
      margin-bottom: 8px;
    }

    p {
      color: #909399;
      font-size: 14px;
    }
  }
}

// 响应式适配
@media screen and (max-width: 768px) {
  .profile-container {
    padding: 10px;
  }

  .profile-header {
    flex-direction: column;
    text-align: center;
  }

  .card {
    padding: 20px;
  }
}
</style>