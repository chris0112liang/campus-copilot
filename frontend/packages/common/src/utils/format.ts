/**
 * 格式化工具函数
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 日期、数字、文件大小等格式化工具
 */

/**
 * 格式化日期时间
 *
 * @param date 日期对象、时间戳或ISO字符串
 * @param format 格式字符串，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns 格式化后的日期字符串
 */
export function formatDate(
  date: Date | number | string,
  format: string = 'YYYY-MM-DD HH:mm:ss'
): string {
  const d = new Date(date)

  if (isNaN(d.getTime())) {
    return ''
  }

  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 格式化相对时间（例如：刚刚、3分钟前、2小时前）
 *
 * @param date 日期对象、时间戳或ISO字符串
 * @returns 相对时间字符串
 */
export function formatRelativeTime(date: Date | number | string): string {
  const d = new Date(date)
  if (isNaN(d.getTime())) {
    return ''
  }
  const now = new Date()
  const diff = now.getTime() - d.getTime()

  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)
  const months = Math.floor(days / 30)
  const years = Math.floor(days / 365)

  if (seconds < 60) {
    return '刚刚'
  } else if (minutes < 60) {
    return `${minutes}分钟前`
  } else if (hours < 24) {
    return `${hours}小时前`
  } else if (days < 30) {
    return `${days}天前`
  } else if (months < 12) {
    return `${months}个月前`
  } else {
    return `${years}年前`
  }
}

/**
 * 格式化文件大小
 *
 * @param bytes 字节数
 * @param decimals 保留小数位数，默认2
 * @returns 格式化后的文件大小字符串（例如：1.23 MB、0 B）
 */
export function formatFileSize(bytes: number, decimals: number = 2): string {
  if (!Number.isFinite(bytes) || bytes <= 0) {
    return '0 B'
  }

  const k = 1024
  const units = ['B', 'KB', 'MB', 'GB', 'TB', 'PB']
  const precision = Number.isFinite(decimals) && decimals >= 0 ? decimals : 0
  const index = Math.min(
    Math.max(Math.floor(Math.log(bytes) / Math.log(k)), 0),
    units.length - 1
  )

  const value = bytes / Math.pow(k, index)
  const formatted = parseFloat(value.toFixed(precision))

  return `${formatted} ${units[index]}`
}

/**
 * 格式化数字（添加千分位分隔符）
 *
 * @param num 数字
 * @param decimals 保留小数位数
 * @returns 格式化后的数字字符串（例如：1,234,567.89）
 */
export function formatNumber(num: number, decimals?: number): string {
  const parts = num.toFixed(decimals).split('.')
  parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',')
  return parts.join('.')
}

/**
 * 格式化百分比
 *
 * @param value 数值（0-1之间）
 * @param decimals 保留小数位数，默认2
 * @returns 百分比字符串（例如：75.50%）
 */
export function formatPercent(value: number, decimals: number = 2): string {
  return (value * 100).toFixed(decimals) + '%'
}

/**
 * 格式化手机号（隐藏中间4位）
 *
 * @param phone 手机号
 * @returns 格式化后的手机号（例如：138****5678）
 */
export function formatPhone(phone: string): string {
  if (!phone || phone.length !== 11) {
    return phone
  }
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

/**
 * 格式化身份证号（隐藏中间10位）
 *
 * @param idCard 身份证号
 * @returns 格式化后的身份证号（例如：110101**********1234）
 */
export function formatIdCard(idCard: string): string {
  if (!idCard || idCard.length !== 18) {
    return idCard
  }
  return idCard.replace(/(\d{6})\d{8}(\d{4})/, '$1********$2')
}

/**
 * 格式化金额（添加货币符号和千分位）
 *
 * @param amount 金额
 * @param currency 货币符号，默认 '¥'
 * @param decimals 保留小数位数，默认2
 * @returns 格式化后的金额字符串（例如：¥1,234.56）
 */
export function formatCurrency(
  amount: number,
  currency: string = '¥',
  decimals: number = 2
): string {
  return currency + formatNumber(amount, decimals)
}
