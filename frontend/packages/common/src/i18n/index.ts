/**
 * 国际化配置
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 基于 vue-i18n 的国际化配置（当前仅支持中文，预留多语言扩展）
 */

import { createI18n } from 'vue-i18n'
import zhCN from './locales/zh-CN'
import enUS from './locales/en-US'

// 支持的语言列表
export const SUPPORT_LOCALES = ['zh-CN', 'en-US'] as const
export type LocaleType = typeof SUPPORT_LOCALES[number]

// 创建 i18n 实例
export const i18n = createI18n({
  legacy: false, // 使用 Composition API 模式
  locale: 'zh-CN', // 默认语言
  fallbackLocale: 'zh-CN', // 回退语言
  messages: {
    'zh-CN': zhCN,
    'en-US': enUS // ✅ 英文翻译已完成
  },
  // 禁用警告（未翻译的key会显示key本身）
  silentTranslationWarn: true,
  silentFallbackWarn: true
})

/**
 * 切换语言
 * @param locale 目标语言
 */
export function setLocale(locale: LocaleType) {
  i18n.global.locale.value = locale
  // 保存到 localStorage
  localStorage.setItem('locale', locale)
}

/**
 * 获取当前语言
 * @returns 当前语言
 */
export function getLocale(): LocaleType {
  return i18n.global.locale.value as LocaleType
}

/**
 * 初始化语言（从 localStorage 读取）
 */
export function initLocale() {
  const savedLocale = localStorage.getItem('locale') as LocaleType | null
  if (savedLocale && SUPPORT_LOCALES.includes(savedLocale)) {
    setLocale(savedLocale)
  }
}

export default i18n
