<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h1>智慧校园学生门户</h1>
        <p>欢迎登录，开启智慧校园生活</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入学号"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
            :prefix-icon="Lock"
          />
        </el-form-item>

        <el-form-item prop="code" v-if="showCaptcha">
          <div class="captcha-wrapper">
            <el-input
              v-model="loginForm.code"
              placeholder="请输入验证码"
              size="large"
              :prefix-icon="Key"
              style="flex: 1"
            />
            <img
              :src="captchaUrl"
              alt="验证码"
              class="captcha-img"
              @click="refreshCaptcha"
              title="点击刷新"
            />
          </div>
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
          <a class="forgot-password" @click="handleForgotPassword">忘记密码？</a>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
            style="width: 100%"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <p>还没有账号？<a @click="handleRegister">立即注册</a></p>
        <p class="tips">推荐使用Chrome、Edge、Firefox浏览器</p>
      </div>
    </div>

    <!-- 背景装饰 -->
    <div class="decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 登录页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生门户登录页面
 */

import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { User, Lock, Key } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 表单引用
const loginFormRef = ref<FormInstance>()

// 响应式状态
const loading = ref(false)
const showCaptcha = ref(false)
const captchaUrl = ref('')
const rememberMe = ref(false)

// 登录表单
const loginForm = reactive({
  username: '',
  password: '',
  code: ''
})

// 表单验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { min: 6, max: 20, message: '学号长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 4, message: '验证码长度为4个字符', trigger: 'blur' }
  ]
}

// 登录处理
async function handleLogin() {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const success = await userStore.login({
          username: loginForm.username,
          password: loginForm.password
        })

        if (success) {
          // 记住密码
          if (rememberMe.value) {
            localStorage.setItem('rememberedUsername', loginForm.username)
            // 注意：实际项目中不应该明文存储密码
            localStorage.setItem('rememberedPassword', btoa(loginForm.password))
          } else {
            localStorage.removeItem('rememberedUsername')
            localStorage.removeItem('rememberedPassword')
          }

          // 跳转到目标页面
          const redirect = route.query.redirect as string || '/'
          router.push(redirect)
        } else {
          // 登录失败，可能需要验证码
          showCaptcha.value = true
          refreshCaptcha()
        }
      } finally {
        loading.value = false
      }
    }
  })
}

// 忘记密码
function handleForgotPassword() {
  ElMessageBox.alert(
    '请联系学校教务处重置密码，或拨打技术支持电话：400-123-4567',
    '忘记密码',
    {
      confirmButtonText: '知道了'
    }
  )
}

// 注册账号
function handleRegister() {
  ElMessage.info('请联系学校管理员开通账号')
}

// 刷新验证码
function refreshCaptcha() {
  // TODO: 实际项目中应该调用后端API获取验证码
  captchaUrl.value = `/api/auth/captcha?t=${Date.now()}`
}

// 组件挂载
onMounted(() => {
  // 自动填充记住的账号密码
  const rememberedUsername = localStorage.getItem('rememberedUsername')
  const rememberedPassword = localStorage.getItem('rememberedPassword')

  if (rememberedUsername && rememberedPassword) {
    loginForm.username = rememberedUsername
    loginForm.password = atob(rememberedPassword)
    rememberMe.value = true
  }

  // 如果已登录，直接跳转
  if (userStore.isLoggedIn) {
    router.push('/')
  }
})
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.login-card {
  width: 420px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  z-index: 10;
  position: relative;

  .login-header {
    text-align: center;
    margin-bottom: 30px;

    h1 {
      font-size: 28px;
      font-weight: 600;
      color: #333;
      margin-bottom: 10px;
    }

    p {
      color: #666;
      font-size: 14px;
    }
  }

  .login-form {
    .captcha-wrapper {
      display: flex;
      gap: 10px;

      .captcha-img {
        width: 120px;
        height: 40px;
        cursor: pointer;
        border: 1px solid #dcdfe6;
        border-radius: 4px;
        transition: opacity 0.3s;

        &:hover {
          opacity: 0.8;
        }
      }
    }

    .forgot-password {
      float: right;
      color: #409eff;
      cursor: pointer;
      font-size: 14px;

      &:hover {
        text-decoration: underline;
      }
    }
  }

  .login-footer {
    text-align: center;
    margin-top: 20px;

    p {
      font-size: 14px;
      color: #666;
      margin: 10px 0;

      a {
        color: #409eff;
        cursor: pointer;

        &:hover {
          text-decoration: underline;
        }
      }
    }

    .tips {
      font-size: 12px;
      color: #999;
      margin-top: 20px;
    }
  }
}

// 背景装饰
.decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  pointer-events: none;

  .circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
    animation: float 20s infinite ease-in-out;
  }

  .circle-1 {
    width: 200px;
    height: 200px;
    top: -100px;
    left: -100px;
    animation-delay: 0s;
  }

  .circle-2 {
    width: 300px;
    height: 300px;
    bottom: -150px;
    right: -150px;
    animation-delay: 5s;
  }

  .circle-3 {
    width: 150px;
    height: 150px;
    top: 50%;
    left: 10%;
    animation-delay: 10s;
  }
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) rotate(0deg);
  }
  33% {
    transform: translate(30px, -30px) rotate(120deg);
  }
  66% {
    transform: translate(-20px, 20px) rotate(240deg);
  }
}

// 响应式适配
@media screen and (max-width: 480px) {
  .login-card {
    width: 90%;
    padding: 30px 20px;
  }
}
</style>