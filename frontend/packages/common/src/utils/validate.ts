/**
 * 表单验证工具函数
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 常用的表单验证规则
 */

/**
 * 验证手机号
 *
 * @param phone 手机号
 * @returns 是否有效
 */
export function isValidPhone(phone: string): boolean {
  return /^1[3-9]\d{9}$/.test(phone)
}

/**
 * 验证邮箱
 *
 * @param email 邮箱
 * @returns 是否有效
 */
export function isValidEmail(email: string): boolean {
  return /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email)
}

/**
 * 验证身份证号
 *
 * @param idCard 身份证号
 * @returns 是否有效
 */
export function isValidIdCard(idCard: string): boolean {
  return /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/.test(idCard)
}

/**
 * 验证URL
 *
 * @param url URL地址
 * @returns 是否有效
 */
export function isValidUrl(url: string): boolean {
  try {
    new URL(url)
    return true
  } catch {
    return false
  }
}

/**
 * 验证密码强度
 *
 * @param password 密码
 * @returns 强度等级：0弱，1中，2强
 */
export function getPasswordStrength(password: string): 0 | 1 | 2 {
  if (password.length < 6) {
    return 0
  }

  let strength = 0

  // 包含小写字母
  if (/[a-z]/.test(password)) {
    strength++
  }

  // 包含大写字母
  if (/[A-Z]/.test(password)) {
    strength++
  }

  // 包含数字
  if (/\d/.test(password)) {
    strength++
  }

  // 包含特殊字符
  if (/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password)) {
    strength++
  }

  // 长度大于等于8位
  if (password.length >= 8) {
    strength++
  }

  if (strength <= 2) {
    return 0 // 弱
  } else if (strength <= 4) {
    return 1 // 中
  } else {
    return 2 // 强
  }
}

/**
 * 验证用户名
 * 规则：4-20位，字母开头，只能包含字母、数字、下划线
 *
 * @param username 用户名
 * @returns 是否有效
 */
export function isValidUsername(username: string): boolean {
  return /^[a-zA-Z][a-zA-Z0-9_]{3,19}$/.test(username)
}

/**
 * 验证整数
 *
 * @param value 值
 * @returns 是否为整数
 */
export function isInteger(value: string | number): boolean {
  return /^-?\d+$/.test(String(value))
}

/**
 * 验证正整数
 *
 * @param value 值
 * @returns 是否为正整数
 */
export function isPositiveInteger(value: string | number): boolean {
  return /^\d+$/.test(String(value)) && Number(value) > 0
}

/**
 * 验证数字范围
 *
 * @param value 值
 * @param min 最小值
 * @param max 最大值
 * @returns 是否在范围内
 */
export function isInRange(
  value: number,
  min: number,
  max: number
): boolean {
  return value >= min && value <= max
}

/**
 * 验证IP地址
 *
 * @param ip IP地址
 * @returns 是否有效
 */
export function isValidIP(ip: string): boolean {
  return /^((25[0-5]|2[0-4]\d|[01]?\d\d?)\.){3}(25[0-5]|2[0-4]\d|[01]?\d\d?)$/.test(ip)
}
