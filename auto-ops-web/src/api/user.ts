import service from './request'

/**
 * 用户基础接口
 */
export interface User {
  id: number
  username: string
  nickname: string
  email: string
  status: 'enabled' | 'disabled'
  createdAt: string
  updatedAt: string
}

/**
 * 用户视图对象（包含角色信息）
 */
export interface UserVO extends User {
  roles: Array<{
    id: number
    name: string
    code: string
  }>
}

/**
 * 用户表单数据
 */
export interface UserFormData {
  username: string
  password?: string
  nickname: string
  email: string
  status: 'enabled' | 'disabled'
  roleIds?: number[]
}

/**
 * 用户查询参数
 */
export interface UserQueryParams {
  page?: number
  size?: number
  username?: string
  nickname?: string
  email?: string
  status?: string
}

/**
 * 分页响应数据
 */
export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  size: number
}

/**
 * 分页获取用户列表
 * @param params 查询参数
 */
export function getUserList(params: UserQueryParams = {}) {
  return service.get<any, { code: number; data: PageResult<UserVO> }>('/users', { params })
}

/**
 * 获取用户详情
 * @param id 用户ID
 */
export function getUserById(id: number) {
  return service.get<any, { code: number; data: UserVO }>(`/users/${id}`)
}

/**
 * 添加用户
 * @param data 用户表单数据
 */
export function addUser(data: UserFormData) {
  return service.post<any, { code: number; data: UserVO; message: string }>('/users', data)
}

/**
 * 更新用户
 * @param id 用户ID
 * @param data 用户表单数据
 */
export function updateUser(id: number, data: Partial<UserFormData>) {
  return service.put<any, { code: number; data: UserVO; message: string }>(`/users/${id}`, data)
}

/**
 * 删除用户
 * @param id 用户ID
 */
export function deleteUser(id: number) {
  return service.delete<any, { code: number; message: string }>(`/users/${id}`)
}

/**
 * 切换用户状态
 * @param id 用户ID
 * @param status 状态：enabled/disabled
 */
export function toggleUserStatus(id: number, status: 'enabled' | 'disabled') {
  return service.patch<any, { code: number; message: string }>(`/users/${id}/status`, { status })
}

/**
 * 重置密码
 * @param id 用户ID
 * @param password 新密码
 */
export function resetPassword(id: number, password: string) {
  return service.patch<any, { code: number; message: string }>(`/users/${id}/password`, { password })
}
