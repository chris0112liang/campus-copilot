<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="login-title">智慧校园管理后台</h2>
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            size="large"
            prefix-icon="User"
            clearable
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            prefix-icon="Lock"
            show-password
            clearable
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <!-- 验证码：登录失败3次后显示 -->
        <el-form-item v-if="showCaptcha" prop="captchaCode">
          <div class="captcha-container">
            <el-input
              v-model="loginForm.captchaCode"
              placeholder="请输入验证码"
              size="large"
              prefix-icon="Picture"
              clearable
              @keyup.enter="handleLogin"
              class="captcha-input"
            />
            <div class="captcha-image" @click="refreshCaptcha">
              <img
                v-if="captchaImage"
                :src="captchaImage"
                alt="验证码"
                class="captcha-img"
              />
              <div v-else class="captcha-loading">
                <el-icon class="is-loading"><Loading /></el-icon>
              </div>
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-button"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-tips">
        <p>默认账号密码：</p>
        <p>管理员: admin / admin123</p>
        <p>教师: teacher / teacher123</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@smart-campus/common'
import { authApi } from '@smart-campus/common'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

// 验证码相关
const showCaptcha = ref(false)
const captchaImage = ref('')
const captchaUuid = ref('')
const loginFailCount = ref(0)

const loginForm = reactive({
  username: '',
  password: '',
  captchaCode: ''
})

const loginRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  captchaCode: [
    {
      required: () => showCaptcha.value,
      message: '请输入验证码',
      trigger: 'blur'
    }
  ]
}

// 获取验证码
const loadCaptcha = async () => {
  if (!showCaptcha.value) return

  try {
    captchaImage.value = ''
    const captchaData = await authApi.getCaptcha()
    captchaImage.value = URL.createObjectURL(captchaData.blob)
    captchaUuid.value = captchaData.uuid
  } catch (error) {
    console.error('获取验证码失败:', error)
    ElMessage.error('验证码加载失败')
  }
}

// 刷新验证码
const refreshCaptcha = () => {
  loginForm.captchaCode = ''
  loadCaptcha()
}

// 处理登录
const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const loginData = {
        username: loginForm.username,
        password: loginForm.password,
        captchaCode: loginForm.captchaCode || undefined,
        captchaUuid: captchaUuid.value || undefined
      }

      await userStore.login(loginData)

      // 登录成功，重置失败计数
      loginFailCount.value = 0
      showCaptcha.value = false

      ElMessage.success('登录成功')
      router.push('/')
    } catch (error: any) {
      // 处理登录失败
      loginFailCount.value++

      // 失败3次后显示验证码
      if (loginFailCount.value >= 3) {
        showCaptcha.value = true
        await loadCaptcha()

        // 动态添加验证码校验规则
        if (loginRules.captchaCode) {
          loginRules.captchaCode[0].required = true
        }
      }

      // 如果是验证码错误，刷新验证码
      if (error.message?.includes('验证码')) {
        await loadCaptcha()
        loginForm.captchaCode = ''
      }

      ElMessage.error(error.message || '登录失败')
    } finally {
      loading.value = false
    }
  })
}

onMounted(() => {
  // 如果已经有失败记录，显示验证码
  if (loginFailCount.value >= 3) {
    showCaptcha.value = true
    loadCaptcha()
  }
})
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

  .login-box {
    width: 400px;
    padding: 40px;
    background-color: #fff;
    border-radius: 8px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);

    .login-title {
      font-size: 24px;
      font-weight: 600;
      color: #303133;
      text-align: center;
      margin-bottom: 30px;
    }

    .login-form {
      .captcha-container {
        display: flex;
        gap: 12px;
        align-items: center;

        .captcha-input {
          flex: 1;
        }

        .captcha-image {
          width: 120px;
          height: 40px;
          cursor: pointer;
          border: 1px solid #dcdfe6;
          border-radius: 4px;
          overflow: hidden;
          display: flex;
          align-items: center;
          justify-content: center;
          background-color: #f5f7fa;
          transition: all 0.3s ease;

          &:hover {
            border-color: #409eff;
            background-color: #ecf5ff;
          }

          .captcha-img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }

          .captcha-loading {
            color: #909399;
            font-size: 20px;
          }
        }
      }

      .login-button {
        width: 100%;
      }
    }

    .login-tips {
      margin-top: 20px;
      padding: 15px;
      background-color: #f0f9ff;
      border-radius: 4px;
      font-size: 13px;
      color: #606266;
      line-height: 1.8;

      p {
        margin: 0;
      }
    }
  }
}
</style>
