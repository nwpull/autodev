import service from './request'

/**
 * 定时任务基础接口
 */
export interface Task {
  id: number
  name: string
  cron: string
  command: string
  status: 'running' | 'stopped'
  nextExecuteTime: string
  lastExecuteTime: string
  lastExecuteResult: 'success' | 'failed' | null
  description: string
  createdAt: string
  updatedAt: string
}

/**
 * 定时任务视图对象
 */
export interface TaskVO extends Task {
  // 可扩展额外字段，如执行次数统计等
  executeCount: number
  successCount: number
  failCount: number
}

/**
 * 定时任务表单数据
 */
export interface TaskFormData {
  name: string
  cron: string
  command: string
  description?: string
}

/**
 * 定时任务查询参数
 */
export interface TaskQueryParams {
  page?: number
  size?: number
  name?: string
  status?: string
  command?: string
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
 * 分页获取任务列表
 * @param params 查询参数
 */
export function getTaskList(params: TaskQueryParams = {}) {
  return service.get<any, { code: number; data: PageResult<TaskVO> }>('/tasks', { params })
}

/**
 * 获取任务详情
 * @param id 任务ID
 */
export function getTaskById(id: number) {
  return service.get<any, { code: number; data: TaskVO }>(`/tasks/${id}`)
}

/**
 * 添加任务
 * @param data 任务表单数据
 */
export function addTask(data: TaskFormData) {
  return service.post<any, { code: number; data: TaskVO; message: string }>('/tasks', data)
}

/**
 * 更新任务
 * @param id 任务ID
 * @param data 任务表单数据
 */
export function updateTask(id: number, data: Partial<TaskFormData>) {
  return service.put<any, { code: number; data: TaskVO; message: string }>(`/tasks/${id}`, data)
}

/**
 * 删除任务
 * @param id 任务ID
 */
export function deleteTask(id: number) {
  return service.delete<any, { code: number; message: string }>(`/tasks/${id}`)
}

/**
 * 切换任务状态
 * @param id 任务ID
 * @param status 状态：running/stopped
 */
export function toggleTaskStatus(id: number, status: 'running' | 'stopped') {
  return service.patch<any, { code: number; message: string }>(`/tasks/${id}/status`, { status })
}

/**
 * 立即执行任务
 * @param id 任务ID
 */
export function executeTaskNow(id: number) {
  return service.post<any, { code: number; message: string }>(`/tasks/${id}/execute`)
}

/**
 * 获取任务执行日志
 * @param id 任务ID
 * @param params 分页参数
 */
export function getTaskLogs(id: number, params: { page?: number; size?: number } = {}) {
  return service.get<any, { code: number; data: PageResult<any> }>(`/tasks/${id}/logs`, { params })
}

/**
 * 验证 Cron 表达式
 * @param cron Cron 表达式
 */
export function validateCronExpression(cron: string) {
  return service.post<any, { code: number; data: { valid: boolean; message?: string; nextExecuteTimes?: string[] } }>('/tasks/validate-cron', { cron })
}
