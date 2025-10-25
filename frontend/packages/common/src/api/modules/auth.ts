/**
 * 认证相关API
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 登录、登出、验证码等认证接口（与后端AuthController + CaptchaController完全对齐）
 */

import { post } from '../request'
import type { LoginRequest, LoginResponse } from '../../types'

/**
 * 用户登录
 *
 * @param data 登录请求数据（用户名、密码、验证码）
 * @returns 登录响应（Token、用户信息）
 */
export function login(data: LoginRequest): Promise<LoginResponse> {
  return post<LoginResponse>('/api/auth/login', data)
}

/**
 * 用户登出
 *
 * @description 用户主动登出系统，使当前Token失效
 * @returns 登出结果
 */
export function logout(): Promise<boolean> {
  return post<boolean>('/api/auth/logout')
}

/**
 * 获取图形验证码URL
 *
 * @description 返回验证码图片URL，UUID从响应头Captcha-UUID获取
 * @returns 验证码图片的完整URL（带时间戳防止缓存）
 * @example
 * // 前端使用示例：
 * const captchaUrl = getCaptcha()
 * // 1. 在img标签中使用：<img :src="captchaUrl" @click="refreshCaptcha" />
 * // 2. 获取UUID需要发送HTTP请求并读取响应头Captcha-UUID
 * // 3. 登录时需要将UUID和用户输入的验证码一起提交
 */
export function getCaptcha(): string {
  // 返回验证码图片URL，每次调用带上随机参数防止缓存
  return `/api/auth/captcha?t=${Date.now()}`
}
