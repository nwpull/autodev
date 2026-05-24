import service from './request'

/**
 * 脚本基础接口
 */
export interface Script {
  id: number
  name: string
  type: 'shell' | 'python' | 'powershell' | 'batch' | 'other'
  content: string
  size: number
  status: 'enabled' | 'disabled'
  description: string
  createdAt: string
  updatedAt: string
}

/**
 * 脚本视图对象
 */
export interface ScriptVO extends Script {
  // 可扩展额外字段，如执行次数统计等
  executeCount: number
  lastExecuteTime: string | null
  lastExecuteResult: 'success' | 'failed' | null
}

/**
 * 脚本表单数据
 */
export interface ScriptFormData {
  name: string
  type: 'shell' | 'python' | 'powershell' | 'batch' | 'other'
  content: string
  description?: string
  status?: 'enabled' | 'disabled'
}

/**
 * 脚本查询参数
 */
export interface ScriptQueryParams {
  page?: number
  size?: number
  name?: string
  type?: string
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
 * 分页获取脚本列表
 * @param params 查询参数
 */
export function getScriptList(params: ScriptQueryParams = {}) {
  return service.get<any, { code: number; data: PageResult<ScriptVO> }>('/scripts', { params })
}

/**
 * 获取脚本详情
 * @param id 脚本ID
 */
export function getScriptById(id: number) {
  return service.get<any, { code: number; data: ScriptVO }>(`/scripts/${id}`)
}

/**
 * 添加脚本
 * @param data 脚本表单数据
 */
export function addScript(data: ScriptFormData) {
  return service.post<any, { code: number; data: ScriptVO; message: string }>('/scripts', data)
}

/**
 * 更新脚本
 * @param id 脚本ID
 * @param data 脚本表单数据
 */
export function updateScript(id: number, data: Partial<ScriptFormData>) {
  return service.put<any, { code: number; data: ScriptVO; message: string }>(`/scripts/${id}`, data)
}

/**
 * 删除脚本
 * @param id 脚本ID
 */
export function deleteScript(id: number) {
  return service.delete<any, { code: number; message: string }>(`/scripts/${id}`)
}

/**
 * 切换脚本状态
 * @param id 脚本ID
 * @param status 状态：enabled/disabled
 */
export function toggleScriptStatus(id: number, status: 'enabled' | 'disabled') {
  return service.patch<any, { code: number; message: string }>(`/scripts/${id}/status`, { status })
}

/**
 * 执行脚本
 * @param id 脚本ID
 * @param params 执行参数
 */
export function executeScript(id: number, params?: Record<string, any>) {
  return service.post<any, { code: number; data: { executeId: string }; message: string }>(`/scripts/${id}/execute`, params)
}

/**
 * 获取脚本执行日志
 * @param id 脚本ID
 * @param params 分页参数
 */
export function getScriptLogs(id: number, params: { page?: number; size?: number } = {}) {
  return service.get<any, { code: number; data: PageResult<any> }>(`/scripts/${id}/logs`, { params })
}

/**
 * 上传脚本文件
 * @param file 脚本文件
 * @param data 附加数据
 */
export function uploadScript(file: File, data?: Partial<ScriptFormData>) {
  const formData = new FormData()
  formData.append('file', file)
  if (data) {
    Object.keys(data).forEach(key => {
      const value = data[key as keyof ScriptFormData]
      if (value !== undefined) {
        formData.append(key, value as string)
      }
    })
  }
  return service.post<any, { code: number; data: ScriptVO; message: string }>('/scripts/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
