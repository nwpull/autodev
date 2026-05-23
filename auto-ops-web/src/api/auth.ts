import service from './request'
import type { LoginRequest, LoginVO, UserInfoVO } from '@/types/api'

/**
 * 用户登录
 */
export function login(data: LoginRequest) {
  return service.post<any, { code: number; data: LoginVO }>('/auth/login', data)
}

/**
 * 用户注册
 */
export function register(data: any) {
  return service.post('/auth/register', data)
}

/**
 * 获取当前用户信息
 */
export function getUserInfo() {
  return service.get<any, { code: number; data: UserInfoVO }>('/auth/info')
}

/**
 * 退出登录
 */
export function logout() {
  return service.post('/auth/logout')
}
