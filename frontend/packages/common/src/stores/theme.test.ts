/**
 * 主题Store单元测试
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 测试主题状态管理
 */

import { describe, it, expect, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useThemeStore } from '@/stores/theme'

describe('主题Store测试', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  describe('初始状态', () => {
    it('应该有正确的默认值', () => {
      const themeStore = useThemeStore()

      expect(themeStore.theme).toBe('light')
      expect(themeStore.primaryColor).toBe('#409EFF')
      expect(themeStore.sidebarWidth).toBe(200)
    })

    it('应该从localStorage恢复主题', () => {
      localStorage.setItem('theme', 'dark')

      const themeStore = useThemeStore()

      expect(themeStore.theme).toBe('dark')
    })
  })

  describe('设置主题', () => {
    it('应该能设置亮色主题', () => {
      const themeStore = useThemeStore()

      themeStore.setTheme('light')

      expect(themeStore.theme).toBe('light')
      expect(localStorage.getItem('theme')).toBe('light')
    })

    it('应该能设置暗色主题', () => {
      const themeStore = useThemeStore()

      themeStore.setTheme('dark')

      expect(themeStore.theme).toBe('dark')
      expect(localStorage.getItem('theme')).toBe('dark')
    })

    it('应该持久化主题到localStorage', () => {
      const themeStore = useThemeStore()

      themeStore.setTheme('dark')

      expect(localStorage.getItem('theme')).toBe('dark')

      // 模拟页面刷新
      setActivePinia(createPinia())
      const newStore = useThemeStore()

      expect(newStore.theme).toBe('dark')
    })
  })

  describe('切换主题', () => {
    it('应该在亮色和暗色之间切换', () => {
      const themeStore = useThemeStore()

      expect(themeStore.theme).toBe('light')

      themeStore.toggleTheme()
      expect(themeStore.theme).toBe('dark')

      themeStore.toggleTheme()
      expect(themeStore.theme).toBe('light')
    })
  })

  describe('设置主题色', () => {
    it('应该能设置自定义主题色', () => {
      const themeStore = useThemeStore()

      themeStore.setPrimaryColor('#ff0000')

      expect(themeStore.primaryColor).toBe('#ff0000')
    })

    it('应该持久化主题色', () => {
      const themeStore = useThemeStore()

      themeStore.setPrimaryColor('#00ff00')

      expect(localStorage.getItem('primaryColor')).toBe('#00ff00')

      // 模拟页面刷新
      setActivePinia(createPinia())
      const newStore = useThemeStore()

      expect(newStore.primaryColor).toBe('#00ff00')
    })

    it('应该验证颜色格式', () => {
      const themeStore = useThemeStore()

      // 有效的颜色格式
      expect(() => themeStore.setPrimaryColor('#409EFF')).not.toThrow()
      expect(() => themeStore.setPrimaryColor('#fff')).not.toThrow()

      // 无效的颜色格式应该抛出错误或使用默认值
      themeStore.setPrimaryColor('invalid-color')
      expect(themeStore.primaryColor).toBe('#409EFF') // 保持默认值
    })
  })

  describe('侧边栏宽度', () => {
    it('应该能设置侧边栏宽度', () => {
      const themeStore = useThemeStore()

      themeStore.setSidebarWidth(250)

      expect(themeStore.sidebarWidth).toBe(250)
    })

    it('应该限制侧边栏最小宽度', () => {
      const themeStore = useThemeStore()

      themeStore.setSidebarWidth(50) // 小于最小值

      expect(themeStore.sidebarWidth).toBeGreaterThanOrEqual(150)
    })

    it('应该限制侧边栏最大宽度', () => {
      const themeStore = useThemeStore()

      themeStore.setSidebarWidth(500) // 大于最大值

      expect(themeStore.sidebarWidth).toBeLessThanOrEqual(300)
    })
  })

  describe('Getters', () => {
    it('isDarkTheme应该正确判断暗色主题', () => {
      const themeStore = useThemeStore()

      expect(themeStore.isDarkTheme).toBe(false)

      themeStore.setTheme('dark')
      expect(themeStore.isDarkTheme).toBe(true)
    })

    it('themeClass应该返回正确的CSS类名', () => {
      const themeStore = useThemeStore()

      expect(themeStore.themeClass).toBe('theme-light')

      themeStore.setTheme('dark')
      expect(themeStore.themeClass).toBe('theme-dark')
    })
  })

  describe('重置主题', () => {
    it('应该重置所有主题设置', () => {
      const themeStore = useThemeStore()

      themeStore.setTheme('dark')
      themeStore.setPrimaryColor('#ff0000')
      themeStore.setSidebarWidth(250)

      themeStore.resetTheme()

      expect(themeStore.theme).toBe('light')
      expect(themeStore.primaryColor).toBe('#409EFF')
      expect(themeStore.sidebarWidth).toBe(200)
    })

    it('应该清除localStorage中的主题设置', () => {
      const themeStore = useThemeStore()

      themeStore.setTheme('dark')
      themeStore.setPrimaryColor('#ff0000')

      themeStore.resetTheme()

      expect(localStorage.getItem('theme')).toBe('light')
      expect(localStorage.getItem('primaryColor')).toBe('#409EFF')
    })
  })

  describe('响应式更新', () => {
    it('应该在主题变化时触发响应', () => {
      const themeStore = useThemeStore()
      let updateCount = 0

      // 监听主题变化
      themeStore.$subscribe(() => {
        updateCount++
      })

      themeStore.setTheme('dark')
      themeStore.setTheme('light')

      expect(updateCount).toBe(2)
    })
  })

  describe('并发安全', () => {
    it('应该处理快速连续的主题切换', () => {
      const themeStore = useThemeStore()

      // 快速切换多次
      themeStore.toggleTheme()
      themeStore.toggleTheme()
      themeStore.toggleTheme()

      expect(themeStore.theme).toBe('dark')
    })

    it('应该处理并发的主题设置', async () => {
      const themeStore = useThemeStore()

      // 并发设置
      await Promise.all([
        themeStore.setTheme('dark'),
        themeStore.setPrimaryColor('#ff0000'),
        themeStore.setSidebarWidth(250)
      ])

      expect(themeStore.theme).toBe('dark')
      expect(themeStore.primaryColor).toBe('#ff0000')
      expect(themeStore.sidebarWidth).toBe(250)
    })
  })
})
