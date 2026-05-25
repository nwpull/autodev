import request from './request'

/**
 * 服务器状态接口类型定义
 */
export interface ServerStatus {
  serverId: number
  serverName: string
  ip: string
  status: number // 1在线 0离线
  cpuUsage: number
  memoryUsage: number
  diskUsage: number
  lastCheckTime: string
}

/**
 * 操作日志接口类型定义
 */
export interface OperationLog {
  id: number
  userId: number
  operator: string
  module: string
  operation: string
  method: string
  requestUrl: string
  params: string
  responseResult: string
  ip: string
  status: number // 1成功 0失败
  errorMsg: string
  duration: number
  createTime: string
}

/**
 * 操作日志查询参数
 */
export interface OperationLogQueryParams {
  page?: number
  size?: number
  keyword?: string
  module?: string
  operator?: string
  status?: number
  startTime?: string
  endTime?: string
}

/**
 * 分页响应结构
 */
export interface PageResponse<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

/**
 * 通用API响应
 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/**
 * 获取所有服务器状态
 * @returns 服务器状态列表
 */
export function getServerStatus(): Promise<ApiResponse<ServerStatus[]>> {
  return request({
    url: '/monitor/server/status',
    method: 'get',
  }) as Promise<ApiResponse<ServerStatus[]>>
}

/**
 * 获取指定服务器状态
 * @param id 服务器ID
 * @returns 服务器状态
 */
export function getServerStatusById(id: number): Promise<ApiResponse<ServerStatus>> {
  return request({
    url: `/monitor/server/${id}/status`,
    method: 'get',
  }) as Promise<ApiResponse<ServerStatus>>
}

/**
 * 分页查询操作日志
 * @param params 查询参数
 * @returns 分页结果
 */
export function getOperationLogPage(params: OperationLogQueryParams): Promise<ApiResponse<PageResponse<OperationLog>>> {
  return request({
    url: '/monitor/log/page',
    method: 'get',
    params,
  }) as Promise<ApiResponse<PageResponse<OperationLog>>>
}

/**
 * 获取操作日志详情
 * @param id 日志ID
 * @returns 日志详情
 */
export function getOperationLogById(id: number): Promise<ApiResponse<OperationLog>> {
  return request({
    url: `/monitor/log/${id}`,
    method: 'get',
  }) as Promise<ApiResponse<OperationLog>>
}
