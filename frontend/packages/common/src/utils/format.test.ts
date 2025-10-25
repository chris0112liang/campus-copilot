import { describe, it, expect, beforeAll, afterAll, vi } from 'vitest'
import {
  formatDate,
  formatRelativeTime,
  formatFileSize,
  formatNumber,
  formatPercent,
  formatPhone,
  formatIdCard,
  formatCurrency
} from '@/utils/format'

describe('格式化工具', () => {
  describe('formatDate', () => {
    it('使用默认格式格式化日期对象', () => {
      const date = new Date('2025-10-23T15:30:45Z')
      expect(formatDate(date)).toBe('2025-10-23 15:30:45')
    })

    it('支持格式化时间戳', () => {
      const timestamp = new Date('2025-10-23T00:00:00Z').getTime()
      expect(formatDate(timestamp, 'YYYY/MM/DD')).toBe('2025/10/23')
    })

    it('遇到非法日期返回空字符串', () => {
      expect(formatDate('invalid-date')).toBe('')
    })
  })

  describe('formatRelativeTime', () => {
    const fixedNow = new Date('2025-10-23T12:00:00Z')

    beforeAll(() => {
      vi.useFakeTimers()
      vi.setSystemTime(fixedNow)
    })

    afterAll(() => {
      vi.useRealTimers()
    })

    it('小于一分钟返回刚刚', () => {
      const input = new Date(fixedNow.getTime() - 30 * 1000)
      expect(formatRelativeTime(input)).toBe('刚刚')
    })

    it('几分钟前返回分钟表示', () => {
      const input = new Date(fixedNow.getTime() - 5 * 60 * 1000)
      expect(formatRelativeTime(input)).toBe('5分钟前')
    })

    it('几小时前返回小时表示', () => {
      const input = new Date(fixedNow.getTime() - 3 * 60 * 60 * 1000)
      expect(formatRelativeTime(input)).toBe('3小时前')
    })

    it('几天前返回天表示', () => {
      const input = new Date(fixedNow.getTime() - 10 * 24 * 60 * 60 * 1000)
      expect(formatRelativeTime(input)).toBe('10天前')
    })

    it('非法日期返回空字符串', () => {
      expect(formatRelativeTime('invalid-date')).toBe('')
    })
  })

  describe('formatFileSize', () => {
    it('在字节范围内返回B单位', () => {
      expect(formatFileSize(100)).toBe('100 B')
      expect(formatFileSize(512)).toBe('512 B')
    })

    it('在KB和MB范围内正确格式化', () => {
      expect(formatFileSize(1024)).toBe('1 KB')
      expect(formatFileSize(1024 * 1024 * 5.5, 1)).toBe('5.5 MB')
    })

    it('超过TB时使用更大单位', () => {
      expect(formatFileSize(1024 ** 5)).toBe('1 PB')
    })

    it('对非正数字节返回0 B', () => {
      expect(formatFileSize(0)).toBe('0 B')
      expect(formatFileSize(-100)).toBe('0 B')
      expect(formatFileSize(Number.NaN)).toBe('0 B')
    })
  })

  describe('formatNumber', () => {
    it('为整数添加千分位', () => {
      expect(formatNumber(1234567)).toBe('1,234,567')
    })

    it('保留指定小数位', () => {
      expect(formatNumber(1234567.891, 2)).toBe('1,234,567.89')
    })
  })

  describe('formatPercent', () => {
    it('默认保留两位小数', () => {
      expect(formatPercent(0.1234)).toBe('12.34%')
    })

    it('支持自定义小数位', () => {
      expect(formatPercent(0.9876, 1)).toBe('98.8%')
    })
  })

  describe('formatPhone', () => {
    it('隐藏手机号中间四位', () => {
      expect(formatPhone('13812345678')).toBe('138****5678')
    })

    it('对非法手机号原样返回', () => {
      expect(formatPhone('123')).toBe('123')
    })
  })

  describe('formatIdCard', () => {
    it('隐藏身份证中间十位', () => {
      expect(formatIdCard('110101199001011234')).toBe('110101********1234')
    })

    it('对非法身份证号原样返回', () => {
      expect(formatIdCard('123')).toBe('123')
    })
  })

  describe('formatCurrency', () => {
    it('默认使用人民币符号和两位小数', () => {
      expect(formatCurrency(1234.5)).toBe('¥1,234.50')
    })

    it('支持自定义货币符号和小数位', () => {
      expect(formatCurrency(1234.56, '$', 0)).toBe('$1,235')
    })
  })
})
