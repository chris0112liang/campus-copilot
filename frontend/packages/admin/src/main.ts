/**
   * 应用入口文件
   *
   * @author BaSui
   * @date 2025-10-09
   * @description 智慧校园管理后台入口 - 初始化Vue应用、路由、状态管理
   */

  import { createApp } from 'vue'
  import { createPinia } from 'pinia'
  import ElementPlus from 'element-plus'
  import 'element-plus/dist/index.css'
  import 'element-plus/theme-chalk/dark/css-vars.css'
  import * as ElementPlusIconsVue from '@element-plus/icons-vue'
  import zhCn from 'element-plus/es/locale/lang/zh-cn'

  // 导入common包的功能
  import { setupDirectives } from '@smart-campus/common'
  // import { useThemeStore, i18n } from '@smart-campus/common'

  import App from './App.vue'
  import router from './router'
  import '@/assets/styles/index.scss'

// 导入全局错误处理器
import { setupErrorHandler } from '@/utils/errorHandler'

  const app = createApp(App)

  // 注册Element Plus图标
  for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
  }

  // Pinia（必须在使用Store之前）
  const pinia = createPinia()
  app.use(pinia)

// TODO: 主题功能待实现
// const themeStore = useThemeStore()
// themeStore.initTheme()

// 注册自定义指令（v-permission等）
setupDirectives(app)

// TODO: 国际化待实现
// app.use(i18n)

  // 路由
  app.use(router)

  // Element Plus
  app.use(ElementPlus, {
    locale: zhCn
  })

  
// 启用全局错误处理器
setupErrorHandler(app)

app.mount('#app')
