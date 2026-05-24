import request from './request'

/**
 * 服务器接口类型定义
 */
export interface Server {
  id: number
  name: string
  ip: string
  os: string
  status: 'online' | 'offline'
  createdAt: string
  updatedAt?: string
}

/**
 * 服务器列表查询参数
 */
export interface ServerListParams {
  page?: number
  pageSize?: number
  keyword?: string
}

/**
 * 服务器列表响应
 */
export interface ServerListResponse {
  code: number
  message: string
  data: {
    list: Server[]
    total: number
    page: number
    pageSize: number
  }
}

/**
 * 服务器详情响应
 */
export interface ServerDetailResponse {
  code: number
  message: string
  data: Server
}

/**
 * 创建/更新服务器请求数据
 */
export interface ServerFormData {
  name: string
  ip: string
  os: string
}

/**
 * 通用响应
 */
export interface ApiResponse {
  code: number
  message: string
  data?: any
}

/**
 * 获取服务器列表
 * @param params 查询参数（支持分页、搜索）
 * @returns 服务器列表数据
 */
export function getServerList(params: ServerListParams = {}): Promise<ServerListResponse> {
  return request({
    url: '/servers',
    method: 'get',
    params,
  }) as Promise<ServerListResponse>
}

/**
 * 获取服务器详情
 * @param id 服务器ID
 * @returns 服务器详情数据
 */
export function getServerById(id: number): Promise<ServerDetailResponse> {
  return request({
    url: `/servers/${id}`,
    method: 'get',
  }) as Promise<ServerDetailResponse>
}

/**
 * 添加服务器
 * @param data 服务器表单数据
 * @returns 创建结果
 */
export function addServer(data: ServerFormData): Promise<ApiResponse> {
  return request({
    url: '/servers',
    method: 'post',
    data,
  }) as Promise<ApiResponse>
}

/**
 * 更新服务器
 * @param id 服务器ID
 * @param data 服务器表单数据
 * @returns 更新结果
 */
export function updateServer(id: number, data: ServerFormData): Promise<ApiResponse> {
  return request({
    url: `/servers/${id}`,
    method: 'put',
    data,
  }) as Promise<ApiResponse>
}

/**
 * 删除服务器
 * @param id 服务器ID
 * @returns 删除结果
 */
export function deleteServer(id: number): Promise<ApiResponse> {
  return request({
    url: `/servers/${id}`,
    method: 'delete',
  }) as Promise<ApiResponse>
}
