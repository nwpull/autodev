import service from './request'

/**
 * 角色基础接口
 */
export interface Role {
  id: number
  name: string
  code: string
  description: string
  createdAt: string
  updatedAt: string
}

/**
 * 角色视图对象
 */
export interface RoleVO extends Role {
  // 可扩展字段，如权限列表等
  permissions?: Array<{
    id: number
    name: string
    code: string
  }>
}

/**
 * 角色表单数据
 */
export interface RoleFormData {
  name: string
  code: string
  description: string
  permissionIds?: number[]
}

/**
 * 角色查询参数
 */
export interface RoleQueryParams {
  page?: number
  size?: number
  name?: string
  code?: string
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
 * 获取角色列表（不分页）
 */
export function getRoleList() {
  return service.get<any, { code: number; data: RoleVO[] }>('/roles')
}

/**
 * 分页获取角色列表
 * @param params 查询参数
 */
export function getRolePage(params: RoleQueryParams = {}) {
  return service.get<any, { code: number; data: PageResult<RoleVO> }>('/roles/page', { params })
}

/**
 * 获取角色详情
 * @param id 角色ID
 */
export function getRoleById(id: number) {
  return service.get<any, { code: number; data: RoleVO }>(`/roles/${id}`)
}

/**
 * 添加角色
 * @param data 角色表单数据
 */
export function addRole(data: RoleFormData) {
  return service.post<any, { code: number; data: RoleVO; message: string }>('/roles', data)
}

/**
 * 更新角色
 * @param id 角色ID
 * @param data 角色表单数据
 */
export function updateRole(id: number, data: Partial<RoleFormData>) {
  return service.put<any, { code: number; data: RoleVO; message: string }>(`/roles/${id}`, data)
}

/**
 * 删除角色
 * @param id 角色ID
 */
export function deleteRole(id: number) {
  return service.delete<any, { code: number; message: string }>(`/roles/${id}`)
}
