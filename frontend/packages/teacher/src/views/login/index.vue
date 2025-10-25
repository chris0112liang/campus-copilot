<template>
  <div class="login-container">
    <div class="login-content">
      <!-- 左侧装饰区 -->
      <div class="login-left">
        <div class="login-illustration">
          <GraduationCap class="illustration-icon" />
          <h1 class="system-title">智慧校园教师门户</h1>
          <p class="system-desc">专为教师打造的教学管理平台</p>
          <div class="feature-list">
            <div class="feature-item">
              <el-icon><Edit /></el-icon>
              <span>智能作业批改</span>
            </div>
            <div class="feature-item">
              <el-icon><DataAnalysis /></el-icon>
              <span>成绩统计分析</span>
            </div>
            <div class="feature-item">
              <el-icon><Calendar /></el-icon>
              <span>考勤签到管理</span>
            </div>
            <div class="feature-item">
              <el-icon><User /></el-icon>
              <span>学生信息管理</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="login-right">
        <div class="login-form-wrapper">
          <h2 class="login-title">教师登录</h2>
          <p class="login-subtitle">请使用您的工号登录系统</p>

          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            class="login-form"
            @keyup.enter="handleLogin"
          >
            <!-- 用户名 -->
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入工号/用户名"
                size="large"
                prefix-icon="User"
                clearable
              />
            </el-form-item>

            <!-- 密码 -->
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                prefix-icon="Lock"
                clearable
                show-password
              />
            </el-form-item>

            <!-- 验证码（可选） -->
            <el-form-item prop="code" v-if="showCaptcha">
              <div class="captcha-container">
                <el-input
                  v-model="loginForm.code"
                  placeholder="请输入验证码"
                  size="large"
                  prefix-icon="Key"
                  clearable
                  class="captcha-input"
                />
                <img
                  :src="captchaUrl"
                  alt="验证码"
                  class="captcha-image"
                  @click="refreshCaptcha"
                />
              </div>
            </el-form-item>

            <!-- 记住密码和忘记密码 -->
            <div class="login-options">
              <el-checkbox v-model="loginForm.rememberMe">记住密码</el-checkbox>
              <el-link type="primary" :underline="false" @click="handleForgetPassword">
                忘记密码？
              </el-link>
            </div>

            <!-- 登录按钮 -->
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="login-button"
                :loading="loading"
                @click="handleLogin"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>

          <!-- 其他登录方式 -->
          <div class="other-login">
            <el-divider>其他登录方式</el-divider>
            <div class="login-methods">
              <el-tooltip content="微信扫码登录" placement="bottom">
                <el-icon :size="24" class="login-method-icon">
                  <ChatDotRound />
                </el-icon>
              </el-tooltip>
              <el-tooltip content="钉钉登录" placement="bottom">
                <el-icon :size="24" class="login-method-icon">
                  <Connection />
                </el-icon>
              </el-tooltip>
            </div>
          </div>

          <!-- 底部信息 -->
          <div class="login-footer">
            <p>© 2025 智慧校园 版权所有</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@smart-campus/common'
import {
  User,
  Lock,
  Key,
  GraduationCap,
  Edit,
  DataAnalysis,
  Calendar,
  ChatDotRound,
  Connection
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 表单引用
const loginFormRef = ref()

// 登录表单数据
const loginForm = reactive({
  username: 'teacher001',  // 默认填充，方便测试
  password: '123456',      // 默认填充，方便测试
  code: '',
  rememberMe: false
})

// 表单验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 4, message: '验证码长度为 4 位', trigger: 'blur' }
  ]
}

// 状态
const loading = ref(false)
const showCaptcha = ref(false)  // 是否显示验证码
const captchaUrl = ref('')

// 登录处理
const handleLogin = async () => {
  try {
    // 表单验证
    const valid = await loginFormRef.value.validate()
    if (!valid) return

    loading.value = true

    // 调用登录接口
    const result = await userStore.login({
      username: loginForm.username,
      password: loginForm.password,
      code: loginForm.code
    })

    if (result) {
      ElMessage.success('登录成功')

      // 记住密码（存储到localStorage）
      if (loginForm.rememberMe) {
        localStorage.setItem('teacher_username', loginForm.username)
        localStorage.setItem('teacher_remember', 'true')
      } else {
        localStorage.removeItem('teacher_username')
        localStorage.removeItem('teacher_remember')
      }

      // 跳转到目标页面
      const redirect = route.query.redirect as string
      router.push(redirect || '/dashboard')
    }
  } catch (error: any) {
    console.error('登录失败:', error)
    ElMessage.error(error.message || '登录失败')

    // 登录失败次数超过3次，显示验证码
    if (error.code === 'NEED_CAPTCHA') {
      showCaptcha.value = true
      refreshCaptcha()
    }
  } finally {
    loading.value = false
  }
}

// 忘记密码
const handleForgetPassword = () => {
  ElMessage.info('请联系系统管理员重置密码')
}

// 刷新验证码
const refreshCaptcha = () => {
  captchaUrl.value = `/api/auth/captcha?t=${Date.now()}`
}

// 初始化
onMounted(() => {
  // 读取记住的用户名
  const savedUsername = localStorage.getItem('teacher_username')
  const savedRemember = localStorage.getItem('teacher_remember')

  if (savedRemember === 'true' && savedUsername) {
    loginForm.username = savedUsername
    loginForm.rememberMe = true
  }
})
</script>

<style scoped lang="scss">
.login-container {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;

  .login-content {
    width: 100%;
    max-width: 1000px;
    height: 600px;
    background-color: #ffffff;
    border-radius: 20px;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
    display: flex;
    overflow: hidden;

    .login-left {
      flex: 1;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 40px;

      .login-illustration {
        text-align: center;
        color: #ffffff;

        .illustration-icon {
          width: 100px;
          height: 100px;
          margin-bottom: 30px;
        }

        .system-title {
          font-size: 32px;
          font-weight: 600;
          margin-bottom: 10px;
        }

        .system-desc {
          font-size: 16px;
          opacity: 0.9;
          margin-bottom: 40px;
        }

        .feature-list {
          display: grid;
          grid-template-columns: 1fr 1fr;
          gap: 20px;
          max-width: 300px;
          margin: 0 auto;

          .feature-item {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 14px;
            opacity: 0.9;

            .el-icon {
              font-size: 18px;
            }
          }
        }
      }
    }

    .login-right {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 40px;

      .login-form-wrapper {
        width: 100%;
        max-width: 360px;

        .login-title {
          font-size: 28px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 10px;
        }

        .login-subtitle {
          font-size: 14px;
          color: #909399;
          margin-bottom: 30px;
        }

        .login-form {
          .captcha-container {
            display: flex;
            gap: 10px;

            .captcha-input {
              flex: 1;
            }

            .captcha-image {
              width: 100px;
              height: 40px;
              border: 1px solid #dcdfe6;
              border-radius: 4px;
              cursor: pointer;
            }
          }

          .login-options {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20px;
          }

          .login-button {
            width: 100%;
            font-size: 16px;
            letter-spacing: 2px;
          }
        }

        .other-login {
          margin-top: 30px;

          .login-methods {
            display: flex;
            justify-content: center;
            gap: 30px;
            margin-top: 20px;

            .login-method-icon {
              cursor: pointer;
              color: #909399;
              transition: color 0.3s;

              &:hover {
                color: #409EFF;
              }
            }
          }
        }

        .login-footer {
          margin-top: 30px;
          text-align: center;

          p {
            font-size: 12px;
            color: #c0c4cc;
          }
        }
      }
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .login-container {
    .login-content {
      flex-direction: column;
      height: auto;
      max-width: 400px;

      .login-left {
        display: none;
      }

      .login-right {
        padding: 30px;
      }
    }
  }
}</style>