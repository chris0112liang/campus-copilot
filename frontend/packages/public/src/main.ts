/**
 * Vue应用入口文件
 *
 * @author BaSui 😎
 * @date 2025-10-23
 * @description 公共门户前端入口 - 初始化Vue、Pinia、Router
 */

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

import App from './App.vue'
import router from './router'
import './styles/index.scss'

const app = createApp(App)

// 🎨 配置Pinia状态管理
const pinia = createPinia()
app.use(pinia)

// 🚦 配置路由
app.use(router)

// 🎭 配置Element Plus（中文语言包）
app.use(ElementPlus, {
  locale: zhCn,
  size: 'default'
})

// 🚀 挂载应用
app.mount('#app')

console.log('🎉 智慧校园公共门户已启动！')
