<template>
  <div class="password-container">
    <el-card class="password-card">
      <template #header>
        <span>修改密码</span>
      </template>

      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="rules"
        label-width="120px"
        style="max-width: 500px;"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            placeholder="请输入原密码"
            show-password
          />
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            确认修改
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 密码强度提示 -->
      <div class="password-tips">
        <h4>密码要求：</h4>
        <ul>
          <li>长度至少8位</li>
          <li>必须包含大小写字母</li>
          <li>必须包含数字</li>
          <li>建议包含特殊字符（如：@#$%等）</li>
        </ul>
      </div>
    </el-card>

    <!-- 安全提示 -->
    <el-card class="security-card">
      <template #header>
        <span>安全提示</span>
      </template>
      <el-alert
        title="请妥善保管您的密码"
        type="warning"
        :closable="false"
        show-icon
      >
        <template #default>
          <ul class="security-tips">
            <li>定期更换密码，建议每3个月更换一次</li>
            <li>不要使用与其他网站相同的密码</li>
            <li>不要将密码告诉他人或写在纸上</li>
            <li>如果怀疑密码泄露，请立即修改</li>
          </ul>
        </template>
      </el-alert>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@smart-campus/common'

const userStore = useUserStore()
const passwordFormRef = ref<FormInstance>()
const loading = ref(false)

// 表单数据
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 自定义验证规则
const validatePassword = (rule: any, value: string, callback: any) => {
  if (value === '') {
    callback(new Error('请输入新密码'))
  } else {
    // 密码强度验证
    const hasUpperCase = /[A-Z]/.test(value)
    const hasLowerCase = /[a-z]/.test(value)
    const hasNumber = /\d/.test(value)
    const isLongEnough = value.length >= 8

    if (!isLongEnough) {
      callback(new Error('密码长度至少8位'))
    } else if (!hasUpperCase || !hasLowerCase) {
      callback(new Error('密码必须包含大小写字母'))
    } else if (!hasNumber) {
      callback(new Error('密码必须包含数字'))
    } else {
      if (passwordForm.confirmPassword !== '') {
        passwordFormRef.value?.validateField('confirmPassword')
      }
      callback()
    }
  }
}

const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

// 表单验证规则
const rules = reactive<FormRules>({
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { validator: validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
})

// 提交表单
const handleSubmit = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // TODO: 调用修改密码接口
        await new Promise(resolve => setTimeout(resolve, 1000))
        ElMessage.success('密码修改成功，请重新登录')
        // 清空表单
        passwordFormRef.value?.resetFields()
        // TODO: 跳转到登录页
      } catch (error) {
        ElMessage.error('密码修改失败')
      } finally {
        loading.value = false
      }
    }
  })
}

// 重置表单
const handleReset = () => {
  passwordFormRef.value?.resetFields()
}
</script>

<style scoped lang="scss">
.password-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;

  .password-card {
    margin-bottom: 20px;

    .password-tips {
      margin-top: 30px;
      padding: 20px;
      background: #f5f7fa;
      border-radius: 4px;

      h4 {
        margin: 0 0 10px;
        color: #303133;
      }

      ul {
        margin: 0;
        padding-left: 20px;
        color: #606266;

        li {
          line-height: 1.8;
        }
      }
    }
  }

  .security-card {
    .security-tips {
      margin: 10px 0 0;
      padding-left: 20px;
      line-height: 1.8;
    }
  }
}
</style>