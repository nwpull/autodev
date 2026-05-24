<template>
  <div class="page-container">
    <el-card shadow="hover" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>定时任务</span>
          <el-button type="primary" @click="handleAdd">创建任务</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="任务名称">
          <el-input v-model="searchForm.name" placeholder="请输入任务名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="运行中" value="running" />
            <el-option label="已停止" value="stopped" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" style="width: 100%" v-loading="tableLoading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="任务名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="cron" label="Cron表达式" min-width="140" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              active-value="running"
              inactive-value="stopped"
              @change="(val) => handleStatusChange(scope.row, val as string)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="nextExecuteTime" label="下次执行时间" min-width="180" />
        <el-table-column prop="lastExecuteTime" label="上次执行时间" min-width="180" />
        <el-table-column prop="lastExecuteResult" label="上次执行结果" width="120">
          <template #default="scope">
            <el-tag v-if="scope.row.lastExecuteResult === 'success'" type="success">成功</el-tag>
            <el-tag v-else-if="scope.row.lastExecuteResult === 'failed'" type="danger">失败</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleExecute(scope.row)">立即执行</el-button>
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-if="total > 0"
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />

      <!-- 空状态 -->
      <el-empty v-if="tableData.length === 0 && !tableLoading" description="暂无定时任务" style="padding: 40px 0" />
    </el-card>

    <!-- 添加/编辑任务弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '创建任务' : '编辑任务'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
        status-icon
      >
        <el-form-item label="任务名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入任务名称" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="Cron表达式" prop="cron">
          <el-input v-model="form.cron" placeholder="请输入Cron表达式，如：0 0 * * * ?">
            <template #append>
              <el-button @click="handleValidateCron">验证</el-button>
            </template>
          </el-input>
          <div class="form-tip">
            <el-text type="info" size="small">
              示例：0 0 * * * ?（每小时）、0 0 2 * * ?（每天2点）
              <el-link type="primary" href="https://cron.qqe2.com/" target="_blank" :underline="false">在线生成</el-link>
            </el-text>
          </div>
          <div v-if="cronValidationResult" class="cron-result">
            <el-tag v-if="cronValidationResult.valid" type="success">表达式有效</el-tag>
            <el-tag v-else type="danger">表达式无效</el-tag>
            <div v-if="cronValidationResult.nextExecuteTimes && cronValidationResult.nextExecuteTimes.length > 0" class="next-execute-times">
              <el-text type="info" size="small">下次执行时间：</el-text>
              <div v-for="(time, index) in cronValidationResult.nextExecuteTimes" :key="index" class="time-item">
                <el-text size="small">{{ time }}</el-text>
              </div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="执行命令" prop="command">
          <el-input
            v-model="form.command"
            type="textarea"
            :rows="5"
            placeholder="请输入执行命令或脚本路径"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="任务描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="请输入任务描述（可选）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  getTaskList,
  addTask,
  updateTask,
  deleteTask,
  toggleTaskStatus,
  executeTaskNow,
  validateCronExpression,
  type TaskVO,
  type TaskFormData,
  type TaskQueryParams
} from '@/api/task'

// 加载状态
const loading = ref(false)
const tableLoading = ref(false)
const submitLoading = ref(false)

// 表格数据
const tableData = ref<TaskVO[]>([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

// 搜索表单
const searchForm = reactive<TaskQueryParams>({
  name: '',
  status: ''
})

// 弹窗显示状态
const dialogVisible = ref(false)
const dialogType = ref<'add' | 'edit'>('add')
const formRef = ref<FormInstance>()

// 表单数据
const form = reactive<TaskFormData & { id?: number }>({
  id: undefined,
  name: '',
  cron: '',
  command: '',
  description: ''
})

// Cron 验证结果
const cronValidationResult = ref<{ valid: boolean; message?: string; nextExecuteTimes?: string[] } | null>(null)

// 表单验证规则
const formRules: FormRules = {
  name: [
    { required: true, message: '请输入任务名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  cron: [
    { required: true, message: '请输入Cron表达式', trigger: 'blur' },
    { pattern: /^[\s\d*,/-?]+$/, message: 'Cron表达式格式不正确', trigger: 'blur' }
  ],
  command: [
    { required: true, message: '请输入执行命令', trigger: 'blur' },
    { min: 1, max: 1000, message: '长度在 1 到 1000 个字符', trigger: 'blur' }
  ]
}

// 加载任务列表
const loadTaskList = async () => {
  tableLoading.value = true
  try {
    const res = await getTaskList({
      page: page.value,
      size: size.value,
      ...searchForm
    })
    if (res.code === 200) {
      tableData.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载任务列表失败:', error)
  } finally {
    tableLoading.value = false
  }
}

// 搜索
const handleSearch = () => {
  page.value = 1
  loadTaskList()
}

// 重置搜索
const handleReset = () => {
  searchForm.name = ''
  searchForm.status = ''
  page.value = 1
  loadTaskList()
}

// 分页大小变化
const handleSizeChange = (val: number) => {
  size.value = val
  loadTaskList()
}

// 页码变化
const handlePageChange = (val: number) => {
  page.value = val
  loadTaskList()
}

// 创建任务
const handleAdd = () => {
  dialogType.value = 'add'
  form.id = undefined
  form.name = ''
  form.cron = ''
  form.command = ''
  form.description = ''
  cronValidationResult.value = null
  dialogVisible.value = true
}

// 编辑任务
const handleEdit = (row: TaskVO) => {
  dialogType.value = 'edit'
  form.id = row.id
  form.name = row.name
  form.cron = row.cron
  form.command = row.command
  form.description = row.description || ''
  cronValidationResult.value = null
  dialogVisible.value = true
}

// 删除任务
const handleDelete = async (row: TaskVO) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除任务 "${row.name}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const res = await deleteTask(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadTaskList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除任务失败:', error)
    }
  }
}

// 切换任务状态
const handleStatusChange = async (row: TaskVO, status: string) => {
  try {
    const res = await toggleTaskStatus(row.id, status as 'running' | 'stopped')
    if (res.code === 200) {
      ElMessage.success(status === 'running' ? '任务已启动' : '任务已停止')
      row.status = status as 'running' | 'stopped'
    } else {
      // 恢复原状态
      row.status = status === 'running' ? 'stopped' : 'running'
    }
  } catch (error) {
    // 恢复原状态
    row.status = status === 'running' ? 'stopped' : 'running'
    console.error('切换任务状态失败:', error)
  }
}

// 立即执行任务
const handleExecute = async (row: TaskVO) => {
  try {
    await ElMessageBox.confirm(
      `确定要立即执行任务 "${row.name}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    const res = await executeTaskNow(row.id)
    if (res.code === 200) {
      ElMessage.success('任务已触发执行')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('执行任务失败:', error)
    }
  }
}

// 验证 Cron 表达式
const handleValidateCron = async () => {
  if (!form.cron) {
    ElMessage.warning('请输入Cron表达式')
    return
  }
  try {
    const res = await validateCronExpression(form.cron)
    if (res.code === 200) {
      cronValidationResult.value = res.data
      if (res.data.valid) {
        ElMessage.success('Cron表达式有效')
      } else {
        ElMessage.warning(res.data.message || 'Cron表达式无效')
      }
    }
  } catch (error) {
    console.error('验证Cron表达式失败:', error)
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      let res
      if (dialogType.value === 'add') {
        res = await addTask(form)
      } else {
        if (form.id) {
          res = await updateTask(form.id, form)
        }
      }
      if (res && res.code === 200) {
        ElMessage.success(dialogType.value === 'add' ? '创建成功' : '修改成功')
        dialogVisible.value = false
        loadTaskList()
      }
    } catch (error) {
      console.error('保存任务失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

// 页面加载时获取数据
onMounted(() => {
  loadTaskList()
})
</script>

<style scoped>
.page-container {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.form-tip {
  margin-top: 4px;
}

.cron-result {
  margin-top: 8px;
}

.next-execute-times {
  margin-top: 8px;
  padding: 8px;
  background-color: var(--el-fill-color-light);
  border-radius: 4px;
}

.time-item {
  margin-left: 8px;
  margin-top: 2px;
}
</style>
