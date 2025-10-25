<template>
  <div class="public-layout">
    <!-- 顶部导航栏 - 美化版 -->
    <header class="header" :class="{ scrolled: isScrolled }">
      <div class="container">
        <div class="header-content">
          <!-- Logo -->
          <div class="logo" @click="goHome">
            <div class="logo-icon">🎓</div>
            <div class="logo-text">
              <h1>智慧校园</h1>
              <p>Smart Campus</p>
            </div>
          </div>

          <!-- 桌面导航 -->
          <nav class="nav desktop-nav">
            <router-link
              v-for="item in navItems"
              :key="item.path"
              :to="item.path"
              class="nav-item"
            >
              <span class="nav-icon">{{ item.icon }}</span>
              <span class="nav-text">{{ item.label }}</span>
            </router-link>
          </nav>

          <!-- 移动端菜单按钮 -->
          <div class="mobile-menu-btn" @click="toggleMobileMenu">
            <span class="menu-icon" :class="{ active: isMobileMenuOpen }">
              <span></span>
              <span></span>
              <span></span>
            </span>
          </div>
        </div>
      </div>

      <!-- 移动端导航菜单 -->
      <transition name="mobile-menu">
        <div v-if="isMobileMenuOpen" class="mobile-nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="mobile-nav-item"
            @click="closeMobileMenu"
          >
            <span class="nav-icon">{{ item.icon }}</span>
            <span class="nav-text">{{ item.label }}</span>
          </router-link>
        </div>
      </transition>
    </header>

    <!-- 主内容区 -->
    <main class="main">
      <div class="container">
        <slot />
      </div>
    </main>

    <!-- 回到顶部按钮 -->
    <transition name="fade">
      <div v-if="showBackTop" class="back-top" @click="scrollToTop">
        <span class="back-top-icon">↑</span>
      </div>
    </transition>

    <!-- 底部 - 增强版 -->
    <footer class="footer">
      <div class="container">
        <div class="footer-content">
          <!-- 关于我们 -->
          <div class="footer-section">
            <h3>关于我们</h3>
            <p class="footer-desc">
              智慧校园管理系统致力于为师生提供便捷、高效、透明的校园服务平台
            </p>
            <div class="social-links">
              <a href="#" class="social-link" title="微信公众号">📱</a>
              <a href="#" class="social-link" title="官方微博">🐦</a>
              <a href="#" class="social-link" title="抖音">🎵</a>
              <a href="#" class="social-link" title="B站">📺</a>
            </div>
          </div>

          <!-- 快速链接 -->
          <div class="footer-section">
            <h3>快速链接</h3>
            <ul class="footer-links">
              <li><router-link to="/documents">公开文件</router-link></li>
              <li><router-link to="/recruitment">招生信息</router-link></li>
              <li><router-link to="/finance">财务公开</router-link></li>
              <li><router-link to="/faq">常见问题</router-link></li>
            </ul>
          </div>

          <!-- 联系我们 -->
          <div class="footer-section">
            <h3>联系我们</h3>
            <ul class="footer-contacts">
              <li>
                <span class="contact-icon">📍</span>
                <span>北京市海淀区中关村大街1号</span>
              </li>
              <li>
                <span class="contact-icon">📞</span>
                <span>010-12345678</span>
              </li>
              <li>
                <span class="contact-icon">📧</span>
                <span>info@smartcampus.edu.cn</span>
              </li>
              <li>
                <span class="contact-icon">🕐</span>
                <span>周一至周五 8:30-17:30</span>
              </li>
            </ul>
          </div>
        </div>

        <!-- 版权信息 -->
        <div class="footer-bottom">
          <div class="copyright">
            <p>&copy; 2025 智慧校园管理系统 | Powered by BaSui 😎</p>
            <p class="beian">京ICP备12345678号 | 京公网安备11010802012345号</p>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
/**
 * 公共布局组件 - 超级美化版 💫
 *
 * @author BaSui 😎
 * @date 2025-10-24
 * @description 添加了渐变导航、移动端菜单、回到顶部、美化页脚
 */
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// 导航项配置
const navItems = [
  { path: '/', label: '首页', icon: '🏠' },
  { path: '/documents', label: '公开文件', icon: '📄' },
  { path: '/recruitment', label: '招生信息', icon: '🎓' },
  { path: '/finance', label: '财务公开', icon: '💰' },
  { path: '/faq', label: '常见问题', icon: '❓' }
]

// 状态
const isScrolled = ref(false)
const isMobileMenuOpen = ref(false)
const showBackTop = ref(false)

// 处理滚动
const handleScroll = () => {
  const scrollTop = window.pageYOffset || document.documentElement.scrollTop
  isScrolled.value = scrollTop > 50
  showBackTop.value = scrollTop > 300
}

// 切换移动端菜单
const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value
}

// 关闭移动端菜单
const closeMobileMenu = () => {
  isMobileMenuOpen.value = false
}

// 回到顶部
const scrollToTop = () => {
  window.scrollTo({
    top: 0,
    behavior: 'smooth'
  })
}

// 返回首页
const goHome = () => {
  router.push('/')
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style lang="scss" scoped>
.public-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

// ==================== 头部导航 ====================
.header {
  background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
  box-shadow: 0 2px 16px rgba(33, 147, 176, 0.2);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all 0.3s;

  &.scrolled {
    box-shadow: 0 4px 24px rgba(33, 147, 176, 0.3);
    background: linear-gradient(135deg, #1a7490 0%, #4dbcd0 100%);
  }

  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
    height: 72px;
  }

  // Logo区域
  .logo {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    transition: transform 0.3s;

    &:hover {
      transform: scale(1.05);
    }

    .logo-icon {
      font-size: 40px;
      filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
    }

    .logo-text {
      h1 {
        font-size: 24px;
        font-weight: 700;
        color: #fff;
        margin: 0;
        line-height: 1.2;
      }

      p {
        font-size: 11px;
        color: rgba(255, 255, 255, 0.8);
        margin: 0;
        letter-spacing: 1px;
      }
    }
  }

  // 桌面导航
  .desktop-nav {
    display: flex;
    gap: 8px;

    .nav-item {
      display: flex;
      align-items: center;
      gap: 6px;
      padding: 10px 20px;
      color: rgba(255, 255, 255, 0.9);
      text-decoration: none;
      font-size: 15px;
      font-weight: 500;
      border-radius: 8px;
      transition: all 0.3s;
      position: relative;

      .nav-icon {
        font-size: 18px;
        transition: transform 0.3s;
      }

      .nav-text {
        transition: color 0.3s;
      }

      &:hover {
        background: rgba(255, 255, 255, 0.15);
        color: #fff;

        .nav-icon {
          transform: scale(1.2);
        }
      }

      &.router-link-active {
        background: rgba(255, 255, 255, 0.25);
        color: #fff;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

        &::after {
          content: '';
          position: absolute;
          bottom: -2px;
          left: 20px;
          right: 20px;
          height: 3px;
          background: #fff;
          border-radius: 2px;
        }
      }
    }
  }

  // 移动端菜单按钮
  .mobile-menu-btn {
    display: none;
    cursor: pointer;
    padding: 8px;

    .menu-icon {
      display: flex;
      flex-direction: column;
      gap: 5px;
      width: 26px;

      span {
        display: block;
        width: 100%;
        height: 3px;
        background: #fff;
        border-radius: 2px;
        transition: all 0.3s;
      }

      &.active {
        span:nth-child(1) {
          transform: rotate(45deg) translate(8px, 8px);
        }

        span:nth-child(2) {
          opacity: 0;
        }

        span:nth-child(3) {
          transform: rotate(-45deg) translate(7px, -7px);
        }
      }
    }
  }

  // 移动端导航菜单
  .mobile-nav {
    background: linear-gradient(135deg, #1a7490 0%, #4dbcd0 100%);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);

    .mobile-nav-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 16px 24px;
      color: rgba(255, 255, 255, 0.9);
      text-decoration: none;
      font-size: 16px;
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);
      transition: all 0.3s;

      .nav-icon {
        font-size: 20px;
      }

      &:hover,
      &.router-link-active {
        background: rgba(255, 255, 255, 0.15);
        color: #fff;
      }

      &:last-child {
        border-bottom: none;
      }
    }
  }
}

// 移动端菜单过渡动画
.mobile-menu-enter-active,
.mobile-menu-leave-active {
  transition: all 0.3s ease-out;
}

.mobile-menu-enter-from,
.mobile-menu-leave-to {
  max-height: 0;
  opacity: 0;
}

.mobile-menu-enter-to,
.mobile-menu-leave-from {
  max-height: 500px;
  opacity: 1;
}

// ==================== 主内容区 ====================
.main {
  flex: 1;
  padding: 40px 0;
  background: #f5f7fa;
}

// ==================== 回到顶部按钮 ====================
.back-top {
  position: fixed;
  right: 40px;
  bottom: 100px;
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(33, 147, 176, 0.3);
  transition: all 0.3s;
  z-index: 999;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 6px 24px rgba(33, 147, 176, 0.4);
  }

  .back-top-icon {
    color: #fff;
    font-size: 24px;
    font-weight: bold;
    line-height: 1;
  }
}

// 淡入淡出过渡
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

// ==================== 底部样式 ====================
.footer {
  background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
  color: #ecf0f1;
  padding: 60px 0 0;

  .footer-content {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 40px;
    padding-bottom: 40px;
    border-bottom: 1px solid rgba(236, 240, 241, 0.2);
  }

  .footer-section {
    h3 {
      font-size: 18px;
      font-weight: 600;
      margin-bottom: 20px;
      color: #fff;
      position: relative;
      padding-bottom: 10px;

      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 0;
        width: 40px;
        height: 3px;
        background: linear-gradient(90deg, #2193b0 0%, #6dd5ed 100%);
        border-radius: 2px;
      }
    }

    .footer-desc {
      font-size: 14px;
      line-height: 1.8;
      color: rgba(236, 240, 241, 0.8);
      margin-bottom: 16px;
    }

    .social-links {
      display: flex;
      gap: 12px;

      .social-link {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 40px;
        height: 40px;
        background: rgba(255, 255, 255, 0.1);
        border-radius: 8px;
        font-size: 20px;
        text-decoration: none;
        transition: all 0.3s;

        &:hover {
          background: rgba(33, 147, 176, 0.3);
          transform: translateY(-3px);
        }
      }
    }

    .footer-links {
      list-style: none;
      padding: 0;
      margin: 0;

      li {
        margin-bottom: 12px;

        a {
          color: rgba(236, 240, 241, 0.8);
          text-decoration: none;
          font-size: 14px;
          transition: all 0.3s;
          display: inline-block;

          &:hover {
            color: #2193b0;
            transform: translateX(5px);
          }
        }
      }
    }

    .footer-contacts {
      list-style: none;
      padding: 0;
      margin: 0;

      li {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 12px;
        font-size: 14px;
        color: rgba(236, 240, 241, 0.8);

        .contact-icon {
          font-size: 16px;
          flex-shrink: 0;
        }
      }
    }
  }

  .footer-bottom {
    padding: 30px 0;

    .copyright {
      text-align: center;

      p {
        margin: 0;
        font-size: 14px;
        color: rgba(236, 240, 241, 0.6);
        line-height: 1.8;

        &.beian {
          font-size: 12px;
          margin-top: 8px;
        }
      }
    }
  }
}

// ==================== 响应式适配 ====================
@media (max-width: 768px) {
  .header {
    .header-content {
      height: 60px;
    }

    .logo {
      .logo-icon {
        font-size: 32px;
      }

      .logo-text {
        h1 {
          font-size: 18px;
        }

        p {
          font-size: 10px;
        }
      }
    }

    .desktop-nav {
      display: none;
    }

    .mobile-menu-btn {
      display: block;
    }
  }

  .main {
    padding: 20px 0;
  }

  .back-top {
    right: 20px;
    bottom: 80px;
    width: 44px;
    height: 44px;

    .back-top-icon {
      font-size: 20px;
    }
  }

  .footer {
    padding: 40px 0 0;

    .footer-content {
      grid-template-columns: 1fr;
      gap: 30px;
      padding-bottom: 30px;
    }

    .footer-bottom {
      padding: 20px 0;

      .copyright p {
        font-size: 12px;
      }
    }
  }
}

// ==================== 容器 ====================
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}
</style>
