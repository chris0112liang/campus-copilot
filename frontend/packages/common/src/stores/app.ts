/**
 * 应用全局状态管理
 *
 * @author BaSui
 * @date 2025-10-09
 * @description Pinia Store - 应用配置、主题、语言、菜单折叠等全局状态
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // ==================== State ====================

  /** 侧边栏是否折叠 */
  const sidebarCollapsed = ref<boolean>(false)

  /** 主题模式：light浅色，dark深色 */
  const theme = ref<'light' | 'dark'>('light')

  /** 语言：zh-CN简体中文，en-US英文 */
  const locale = ref<'zh-CN' | 'en-US'>('zh-CN')

  /** 是否显示全局加载状态 */
  const loading = ref<boolean>(false)

  /** 全局加载文本 */
  const loadingText = ref<string>('加载中...')

  /** 页面标题 */
  const pageTitle = ref<string>('智慧校园管理系统')

  // ==================== Actions ====================

  /**
   * 切换侧边栏折叠状态
   */
  function toggleSidebar(): void {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  /**
   * 设置侧边栏折叠状态
   *
   * @param collapsed 是否折叠
   */
  function setSidebarCollapsed(collapsed: boolean): void {
    sidebarCollapsed.value = collapsed
  }

  /**
   * 切换主题
   *
   * @param newTheme 主题模式
   */
  function setTheme(newTheme: 'light' | 'dark'): void {
    theme.value = newTheme

    // 应用到HTML根元素
    document.documentElement.setAttribute('data-theme', newTheme)

    // 保存到本地存储
    localStorage.setItem('theme', newTheme)
  }

  /**
   * 切换语言
   *
   * @param newLocale 语言代码
   */
  function setLocale(newLocale: 'zh-CN' | 'en-US'): void {
    locale.value = newLocale

    // 保存到本地存储
    localStorage.setItem('locale', newLocale)
  }

  /**
   * 显示全局加载状态
   *
   * @param text 加载文本
   */
  function showLoading(text: string = '加载中...'): void {
    loading.value = true
    loadingText.value = text
  }

  /**
   * 隐藏全局加载状态
   */
  function hideLoading(): void {
    loading.value = false
    loadingText.value = '加载中...'
  }

  /**
   * 设置页面标题
   *
   * @param title 标题
   */
  function setPageTitle(title: string): void {
    pageTitle.value = title
    document.title = `${title} - 智慧校园管理系统`
  }

  /**
   * 从本地存储恢复配置
   */
  function restoreFromLocalStorage(): void {
    const savedTheme = localStorage.getItem('theme') as 'light' | 'dark' | null
    if (savedTheme) {
      setTheme(savedTheme)
    }

    const savedLocale = localStorage.getItem('locale') as 'zh-CN' | 'en-US' | null
    if (savedLocale) {
      setLocale(savedLocale)
    }
  }

  return {
    // State
    sidebarCollapsed,
    theme,
    locale,
    loading,
    loadingText,
    pageTitle,

    // Actions
    toggleSidebar,
    setSidebarCollapsed,
    setTheme,
    setLocale,
    showLoading,
    hideLoading,
    setPageTitle,
    restoreFromLocalStorage
  }
})
