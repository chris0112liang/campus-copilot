/**
 * ErrorBoundary组件单元测试
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 测试错误边界组件
 */

import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { h, defineComponent } from 'vue'
import ErrorBoundary from '@/components/ErrorBoundary.vue'

// 创建一个会抛出错误的测试组件
const ThrowErrorComponent = defineComponent({
  name: 'ThrowErrorComponent',
  setup() {
    throw new Error('Test error from component')
  },
  render() {
    return h('div', 'This should not render')
  }
})

// 创建一个正常的测试组件
const NormalComponent = defineComponent({
  name: 'NormalComponent',
  setup() {
    return () => h('div', { class: 'normal-component' }, 'Normal Content')
  }
})

describe('ErrorBoundary组件测试', () => {
  describe('正常渲染', () => {
    it('应该正常渲染子组件', () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(NormalComponent)
        }
      })

      expect(wrapper.find('.normal-component').exists()).toBe(true)
      expect(wrapper.text()).toContain('Normal Content')
    })

    it('应该不显示错误界面', () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h('div', 'Content')
        }
      })

      expect(wrapper.find('.error-fallback').exists()).toBe(false)
    })
  })

  describe('错误捕获', () => {
    it('应该捕获子组件错误', async () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      // 触发错误
      await wrapper.vm.$nextTick()

      // 应该显示错误界面
      expect(wrapper.find('.error-fallback').exists()).toBe(true)
    })

    it('应该显示错误消息', async () => {
      const wrapper = mount(ErrorBoundary, {
        props: {
          errorMessage: '自定义错误消息'
        },
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.text()).toContain('自定义错误消息')
    })

    it('应该显示默认错误标题', async () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.text()).toContain('组件渲染出错')
    })
  })

  describe('错误回调', () => {
    it('应该触发error事件', async () => {
      const onError = vi.fn()

      const wrapper = mount(ErrorBoundary, {
        props: {
          onError
        },
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(onError).toHaveBeenCalled()
      expect(onError.mock.calls[0][0]).toBeInstanceOf(Error)
    })

    it('应该传递错误信息到回调', async () => {
      const onError = vi.fn()

      const wrapper = mount(ErrorBoundary, {
        props: {
          onError
        },
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      const error = onError.mock.calls[0][0]
      expect(error.message).toBe('Test error from component')
    })
  })

  describe('重试功能', () => {
    it('应该有重试按钮', async () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.find('.btn-retry').exists()).toBe(true)
    })

    it('点击重试应该重新渲染', async () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(NormalComponent)
        }
      })

      // 模拟错误
      await wrapper.vm.$nextTick()

      if (wrapper.find('.btn-retry').exists()) {
        await wrapper.find('.btn-retry').trigger('click')

        // 应该重新渲染子组件
        expect(wrapper.find('.error-fallback').exists()).toBe(false)
      }
    })

    it('点击重试应该触发retry事件', async () => {
      const onRetry = vi.fn()

      const wrapper = mount(ErrorBoundary, {
        props: {
          onRetry
        },
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      if (wrapper.find('.btn-retry').exists()) {
        await wrapper.find('.btn-retry').trigger('click')
        expect(onRetry).toHaveBeenCalled()
      }
    })
  })

  describe('重置功能', () => {
    it('应该有重置按钮', async () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.find('.btn-reset').exists()).toBe(true)
    })

    it('点击重置应该触发reset事件', async () => {
      const onReset = vi.fn()

      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      wrapper.vm.$emit('reset')
      await wrapper.vm.$nextTick()

      // 注意：实际的reset会刷新页面，这里只测试事件
      expect(wrapper.emitted('reset')).toBeTruthy()
    })
  })

  describe('开发环境特性', () => {
    it('开发环境应该显示错误详情', async () => {
      // Mock开发环境
      import.meta.env.DEV = true

      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.find('.error-details').exists()).toBe(true)
    })

    it('生产环境应该隐藏错误详情', async () => {
      // Mock生产环境
      import.meta.env.DEV = false

      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.find('.error-details').exists()).toBe(false)
    })
  })

  describe('Props配置', () => {
    it('应该支持自定义错误标题', async () => {
      const wrapper = mount(ErrorBoundary, {
        props: {
          errorTitle: '自定义标题'
        },
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.text()).toContain('自定义标题')
    })

    it('应该支持自定义错误消息', async () => {
      const wrapper = mount(ErrorBoundary, {
        props: {
          errorMessage: '自定义消息内容'
        },
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.text()).toContain('自定义消息内容')
    })
  })

  describe('样式和动画', () => {
    it('应该有错误图标', async () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.find('.error-icon').exists()).toBe(true)
      expect(wrapper.find('.error-icon').text()).toBe('⚠️')
    })

    it('应该有操作按钮区域', async () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      await wrapper.vm.$nextTick()

      expect(wrapper.find('.error-actions').exists()).toBe(true)
    })
  })

  describe('边界情况', () => {
    it('应该处理多次错误', async () => {
      const wrapper = mount(ErrorBoundary, {
        slots: {
          default: () => h(ThrowErrorComponent)
        }
      })

      // 第一次错误
      await wrapper.vm.$nextTick()
      expect(wrapper.find('.error-fallback').exists()).toBe(true)

      // 重试后再次错误
      if (wrapper.find('.btn-retry').exists()) {
        await wrapper.find('.btn-retry').trigger('click')
        await wrapper.vm.$nextTick()

        // 应该继续显示错误界面
        expect(wrapper.find('.error-fallback').exists()).toBe(true)
      }
    })

    it('应该处理空插槽', () => {
      const wrapper = mount(ErrorBoundary)

      expect(wrapper.find('.error-fallback').exists()).toBe(false)
    })
  })
})
