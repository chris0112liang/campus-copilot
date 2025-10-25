/**
 * 验证工具单元测试
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 测试validate.ts中的验证函数
 */

import { describe, it, expect } from 'vitest'
import {
  isEmail,
  isPhone,
  isIdCard,
  isUrl,
  isInteger,
  isPositive,
  isInRange,
  isEmpty,
  isUsername,
  isPassword,
  isChineseName
} from '@/utils/validate'

describe('验证工具测试', () => {
  describe('isEmail - 邮箱验证', () => {
    it('应该验证有效邮箱', () => {
      expect(isEmail('test@example.com')).toBe(true)
      expect(isEmail('user.name@domain.co.uk')).toBe(true)
      expect(isEmail('user+tag@example.com')).toBe(true)
    })

    it('应该拒绝无效邮箱', () => {
      expect(isEmail('invalid')).toBe(false)
      expect(isEmail('test@')).toBe(false)
      expect(isEmail('@example.com')).toBe(false)
      expect(isEmail('test @example.com')).toBe(false)
      expect(isEmail('')).toBe(false)
    })
  })

  describe('isPhone - 手机号验证', () => {
    it('应该验证有效手机号', () => {
      expect(isPhone('13812345678')).toBe(true)
      expect(isPhone('15912345678')).toBe(true)
      expect(isPhone('18812345678')).toBe(true)
    })

    it('应该拒绝无效手机号', () => {
      expect(isPhone('12812345678')).toBe(false) // 不是1开头的有效号段
      expect(isPhone('1381234567')).toBe(false) // 不足11位
      expect(isPhone('138123456789')).toBe(false) // 超过11位
      expect(isPhone('abcdefghijk')).toBe(false) // 非数字
      expect(isPhone('')).toBe(false)
    })
  })

  describe('isIdCard - 身份证验证', () => {
    it('应该验证有效18位身份证', () => {
      // 真实有效的身份证号（校验位正确）
      expect(isIdCard('11010119900101001X')).toBe(true)
      expect(isIdCard('110101199001010010')).toBe(true)
    })

    it('应该验证有效15位身份证', () => {
      expect(isIdCard('110101900101001')).toBe(true)
    })

    it('应该拒绝无效身份证', () => {
      expect(isIdCard('123456789012345')).toBe(false) // 15位但格式错误
      expect(isIdCard('12345678901234567')).toBe(false) // 17位
      expect(isIdCard('1234567890123456789')).toBe(false) // 19位
      expect(isIdCard('abcdefghijklmnopqr')).toBe(false) // 非数字
      expect(isIdCard('')).toBe(false)
    })
  })

  describe('isUrl - URL验证', () => {
    it('应该验证有效URL', () => {
      expect(isUrl('http://example.com')).toBe(true)
      expect(isUrl('https://www.example.com')).toBe(true)
      expect(isUrl('https://example.com/path?query=1')).toBe(true)
      expect(isUrl('ftp://files.example.com')).toBe(true)
    })

    it('应该拒绝无效URL', () => {
      expect(isUrl('not a url')).toBe(false)
      expect(isUrl('example.com')).toBe(false) // 缺少协议
      expect(isUrl('http://')).toBe(false)
      expect(isUrl('')).toBe(false)
    })
  })

  describe('isInteger - 整数验证', () => {
    it('应该验证整数', () => {
      expect(isInteger(0)).toBe(true)
      expect(isInteger(123)).toBe(true)
      expect(isInteger(-456)).toBe(true)
    })

    it('应该拒绝非整数', () => {
      expect(isInteger(1.23)).toBe(false)
      expect(isInteger('123')).toBe(false)
      expect(isInteger(NaN)).toBe(false)
      expect(isInteger(Infinity)).toBe(false)
    })
  })

  describe('isPositive - 正数验证', () => {
    it('应该验证正数', () => {
      expect(isPositive(1)).toBe(true)
      expect(isPositive(0.1)).toBe(true)
      expect(isPositive(999.99)).toBe(true)
    })

    it('应该拒绝非正数', () => {
      expect(isPositive(0)).toBe(false)
      expect(isPositive(-1)).toBe(false)
      expect(isPositive(-0.1)).toBe(false)
    })
  })

  describe('isInRange - 范围验证', () => {
    it('应该验证在范围内的值', () => {
      expect(isInRange(5, 0, 10)).toBe(true)
      expect(isInRange(0, 0, 10)).toBe(true)
      expect(isInRange(10, 0, 10)).toBe(true)
    })

    it('应该拒绝超出范围的值', () => {
      expect(isInRange(-1, 0, 10)).toBe(false)
      expect(isInRange(11, 0, 10)).toBe(false)
    })
  })

  describe('isEmpty - 空值验证', () => {
    it('应该识别空值', () => {
      expect(isEmpty(null)).toBe(true)
      expect(isEmpty(undefined)).toBe(true)
      expect(isEmpty('')).toBe(true)
      expect(isEmpty('   ')).toBe(true) // 仅空格
      expect(isEmpty([])).toBe(true)
      expect(isEmpty({})).toBe(true)
    })

    it('应该识别非空值', () => {
      expect(isEmpty('text')).toBe(false)
      expect(isEmpty(0)).toBe(false)
      expect(isEmpty(false)).toBe(false)
      expect(isEmpty([1, 2])).toBe(false)
      expect(isEmpty({ key: 'value' })).toBe(false)
    })
  })

  describe('isUsername - 用户名验证', () => {
    it('应该验证有效用户名', () => {
      expect(isUsername('user123')).toBe(true)
      expect(isUsername('admin_user')).toBe(true)
      expect(isUsername('test-user')).toBe(true)
    })

    it('应该拒绝无效用户名', () => {
      expect(isUsername('ab')).toBe(false) // 太短
      expect(isUsername('a'.repeat(21))).toBe(false) // 太长
      expect(isUsername('user@name')).toBe(false) // 包含非法字符
      expect(isUsername('用户')).toBe(false) // 包含中文
      expect(isUsername('')).toBe(false)
    })
  })

  describe('isPassword - 密码强度验证', () => {
    it('应该验证强密码', () => {
      expect(isPassword('Abc12345')).toBe(true) // 大小写+数字
      expect(isPassword('Abc@1234')).toBe(true) // 大小写+数字+特殊字符
    })

    it('应该拒绝弱密码', () => {
      expect(isPassword('abc123')).toBe(false) // 太短
      expect(isPassword('abcdefgh')).toBe(false) // 仅小写
      expect(isPassword('ABCDEFGH')).toBe(false) // 仅大写
      expect(isPassword('12345678')).toBe(false) // 仅数字
      expect(isPassword('')).toBe(false)
    })
  })

  describe('isChineseName - 中文姓名验证', () => {
    it('应该验证有效中文姓名', () => {
      expect(isChineseName('张三')).toBe(true)
      expect(isChineseName('欧阳锋')).toBe(true)
      expect(isChineseName('爱新觉罗·玄烨')).toBe(true)
    })

    it('应该拒绝无效姓名', () => {
      expect(isChineseName('张')).toBe(false) // 太短
      expect(isChineseName('a' .repeat(21))).toBe(false) // 太长
      expect(isChineseName('Zhang San')).toBe(false) // 包含英文
      expect(isChineseName('张三123')).toBe(false) // 包含数字
      expect(isChineseName('')).toBe(false)
    })
  })
})
