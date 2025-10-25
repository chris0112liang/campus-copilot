/**
 * 主题状态管理
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 管理应用主题（亮色/暗色模式切换）
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'

/**
 * 主题类型
 */
export type ThemeMode = 'light' | 'dark' | 'auto'

/**
 * 主题Store
 */
export const useThemeStore = defineStore('theme', () => {
  // ========== State ==========
  /**
   * 当前主题模式
   */
  const mode = ref<ThemeMode>('light')

  /**
   * 是否启用暗色模式
   */
  const isDark = ref(false)

  // ========== Actions ==========
  /**
   * 初始化主题
   *
   * @description 从localStorage读取保存的主题设置并应用
   */
  function initTheme() {
    try {
      // 读取本地存储的主题设置
      const savedTheme = localStorage.getItem('theme-mode') as ThemeMode | null
      if (savedTheme && ['light', 'dark', 'auto'].includes(savedTheme)) {
        mode.value = savedTheme
      }

      // 如果是auto模式，检测系统主题
      if (mode.value === 'auto') {
        const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
        isDark.value = prefersDark
      } else {
        isDark.value = mode.value === 'dark'
      }

      // 应用主题到DOM
      applyTheme()

      // 监听系统主题变化（仅在auto模式下）
      if (mode.value === 'auto') {
        window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', handleSystemThemeChange)
      }
    } catch (error) {
      console.error('初始化主题失败:', error)
      // 默认使用亮色主题
      mode.value = 'light'
      isDark.value = false
      applyTheme()
    }
  }

  /**
   * 切换主题模式
   *
   * @param newMode 新的主题模式
   */
  function setTheme(newMode: ThemeMode) {
    mode.value = newMode

    // 更新isDark状态
    if (newMode === 'auto') {
      const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
      isDark.value = prefersDark
      // 开始监听系统主题变化
      window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', handleSystemThemeChange)
    } else {
      isDark.value = newMode === 'dark'
      // 停止监听系统主题变化
      window.matchMedia('(prefers-color-scheme: dark)').removeEventListener('change', handleSystemThemeChange)
    }

    // 保存到localStorage
    localStorage.setItem('theme-mode', newMode)

    // 应用主题
    applyTheme()
  }

  /**
   * 切换亮色/暗色模式
   */
  function toggleTheme() {
    const newMode = isDark.value ? 'light' : 'dark'
    setTheme(newMode)
  }

  /**
   * 应用主题到DOM
   */
  function applyTheme() {
    const html = document.documentElement

    if (isDark.value) {
      html.classList.add('dark')
    } else {
      html.classList.remove('dark')
    }
  }

  /**
   * 处理系统主题变化（仅在auto模式下触发）
   */
  function handleSystemThemeChange(e: MediaQueryListEvent) {
    if (mode.value === 'auto') {
      isDark.value = e.matches
      applyTheme()
    }
  }

  // ========== Return ==========
  return {
    // State
    mode,
    isDark,

    // Actions
    initTheme,
    setTheme,
    toggleTheme
  }
})
