<template>
  <div class="page-container">
    <el-card shadow="hover" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>脚本管理</span>
          <div>
            <el-button type="success" @click="handleUpload">上传脚本</el-button>
            <el-button type="primary" @click="handleAdd">创建脚本</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="脚本名称">
          <el-input v-model="searchForm.name" placeholder="请输入脚本名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="脚本类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 140px">
            <el-option label="Shell" value="shell" />
            <el-option label="Python" value="python" />
            <el-option label="PowerShell" value="powershell" />
            <el-option label="Batch" value="batch" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="启用" value="enabled" />
            <el-option label="禁用" value="disabled" />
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
        <el-table-column prop="name" label="脚本名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="type" label="脚本类型" width="120">
          <template #default="scope">
            <el-tag :type="getScriptTypeTag(scope.row.type)">{{ getScriptTypeLabel(scope.row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="size" label="大小" width="100">
          <template #default="scope">
            {{ formatFileSize(scope.row.size) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              active-value="enabled"
              inactive-value="disabled"
              @change="(val) => handleStatusChange(scope.row, val as string)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="executeCount" label="执行次数" width="100" />
        <el-table-column prop="lastExecuteTime" label="上次执行" min-width="180">
          <template #default="scope">
            {{ scope.row.lastExecuteTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="scope">
            <el-button type="success" link @click="handleExecute(scope.row)">执行</el-button>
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
      <el-empty v-if="tableData.length === 0 && !tableLoading" description="暂无脚本" style="padding: 40px 0" />
    </el-card>

    <!-- 添加/编辑脚本弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '创建脚本' : '编辑脚本'"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
        status-icon
      >
        <el-form-item label="脚本名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入脚本名称" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="脚本类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择脚本类型" style="width: 100%">
            <el-option label="Shell" value="shell" />
            <el-option label="Python" value="python" />
            <el-option label="PowerShell" value="powershell" />
            <el-option label="Batch" value="batch" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="脚本内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="15"
            placeholder="请输入脚本内容"
            class="script-editor"
          />
        </el-form-item>
        <el-form-item label="脚本描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="请输入脚本描述（可选）"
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

    <!-- 上传脚本弹窗 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传脚本"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="uploadFormRef"
        :model="uploadForm"
        :rules="uploadFormRules"
        label-width="100px"
        status-icon
      >
        <el-form-item label="脚本文件" prop="file">
          <el-upload
            ref="uploadRef"
            action="#"
            :auto-upload="false"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :limit="1"
            accept=".sh,.py,.ps1,.bat,.cmd,.txt"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持 .sh, .py, .ps1, .bat, .cmd, .txt 格式的脚本文件，大小不超过 10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="脚本类型" prop="type">
          <el-select v-model="uploadForm.type" placeholder="请选择脚本类型" style="width: 100%">
            <el-option label="Shell" value="shell" />
            <el-option label="Python" value="python" />
            <el-option label="PowerShell" value="powershell" />
            <el-option label="Batch" value="batch" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="脚本描述" prop="description">
          <el-input
            v-model="uploadForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入脚本描述（可选）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUploadSubmit" :loading="uploadLoading">上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadFile, UploadInstance } from 'element-plus'
import {
  getScriptList,
  addScript,
  updateScript,
  deleteScript,
  toggleScriptStatus,
  executeScript,
  uploadScript,
  type ScriptVO,
  type ScriptFormData,
  type ScriptQueryParams
} from '@/api/script'

// 加载状态
const loading = ref(false)
const tableLoading = ref(false)
const submitLoading = ref(false)
const uploadLoading = ref(false)

// 表格数据
const tableData = ref<ScriptVO[]>([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

// 搜索表单
const searchForm = reactive<ScriptQueryParams>({
  name: '',
  type: '',
  status: ''
})

// 弹窗显示状态
const dialogVisible = ref(false)
const uploadDialogVisible = ref(false)
const dialogType = ref<'add' | 'edit'>('add')
const formRef = ref<FormInstance>()
const uploadFormRef = ref<FormInstance>()
const uploadRef = ref<UploadInstance>()

// 表单数据
const form = reactive<ScriptFormData & { id?: number }>({
  id: undefined,
  name: '',
  type: 'shell',
  content: '',
  description: ''
})

// 上传表单数据
const uploadForm = reactive({
  file: null as File | null,
  type: 'shell',
  description: ''
})

// 表单验证规则
const formRules: FormRules = {
  name: [
    { required: true, message: '请输入脚本名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择脚本类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入脚本内容', trigger: 'blur' }
  ]
}

// 上传表单验证规则
const uploadFormRules: FormRules = {
  type: [
    { required: true, message: '请选择脚本类型', trigger: 'change' }
  ]
}

// 脚本类型标签样式
const getScriptTypeTag = (type: string) => {
  const tagMap: Record<string, string> = {
    shell: '',
    python: 'success',
    powershell: 'warning',
    batch: 'info',
    other: 'info'
  }
  return tagMap[type] || ''
}

// 脚本类型标签文本
const getScriptTypeLabel = (type: string) => {
  const labelMap: Record<string, string> = {
    shell: 'Shell',
    python: 'Python',
    powershell: 'PowerShell',
    batch: 'Batch',
    other: '其他'
  }
  return labelMap[type] || type
}

// 格式化文件大小
const formatFileSize = (size: number) => {
  if (size < 1024) {
    return size + ' B'
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + ' KB'
  } else {
    return (size / (1024 * 1024)).toFixed(2) + ' MB'
  }
}

// 加载脚本列表
const loadScriptList = async () => {
  tableLoading.value = true
  try {
    const res = await getScriptList({
      page: page.value,
      size: size.value,
      ...searchForm
    })
    if (res.code === 200) {
      tableData.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载脚本列表失败:', error)
  } finally {
    tableLoading.value = false
  }
}

// 搜索
const handleSearch = () => {
  page.value = 1
  loadScriptList()
}

// 重置搜索
const handleReset = () => {
  searchForm.name = ''
  searchForm.type = ''
  searchForm.status = ''
  page.value = 1
  loadScriptList()
}

// 分页大小变化
const handleSizeChange = (val: number) => {
  size.value = val
  loadScriptList()
}

// 页码变化
const handlePageChange = (val: number) => {
  page.value = val
  loadScriptList()
}

// 创建脚本
const handleAdd = () => {
  dialogType.value = 'add'
  form.id = undefined
  form.name = ''
  form.type = 'shell'
  form.content = ''
  form.description = ''
  dialogVisible.value = true
}

// 上传脚本
const handleUpload = () => {
  uploadForm.file = null
  uploadForm.type = 'shell'
  uploadForm.description = ''
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
  uploadDialogVisible.value = true
}

// 文件选择变化
const handleFileChange = (uploadFile: UploadFile) => {
  if (uploadFile.raw) {
    uploadForm.file = uploadFile.raw
    // 根据文件扩展名自动推断脚本类型
    const ext = uploadFile.name.split('.').pop()?.toLowerCase()
    const typeMap: Record<string, string> = {
      sh: 'shell',
      py: 'python',
      ps1: 'powershell',
      bat: 'batch',
      cmd: 'batch'
    }
    if (ext && typeMap[ext]) {
      uploadForm.type = typeMap[ext]
    }
  }
}

// 文件移除
const handleFileRemove = () => {
  uploadForm.file = null
}

// 提交上传
const handleUploadSubmit = async () => {
  if (!uploadFormRef.value) return

  await uploadFormRef.value.validate(async (valid) => {
    if (!valid) return

    if (!uploadForm.file) {
      ElMessage.warning('请选择要上传的脚本文件')
      return
    }

    uploadLoading.value = true
    try {
      const res = await uploadScript(uploadForm.file, {
        type: uploadForm.type as ScriptFormData['type'],
        description: uploadForm.description
      })
      if (res.code === 200) {
        ElMessage.success('上传成功')
        uploadDialogVisible.value = false
        loadScriptList()
      }
    } catch (error) {
      console.error('上传脚本失败:', error)
    } finally {
      uploadLoading.value = false
    }
  })
}

// 编辑脚本
const handleEdit = (row: ScriptVO) => {
  dialogType.value = 'edit'
  form.id = row.id
  form.name = row.name
  form.type = row.type
  form.content = row.content
  form.description = row.description || ''
  dialogVisible.value = true
}

// 删除脚本
const handleDelete = async (row: ScriptVO) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除脚本 "${row.name}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const res = await deleteScript(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadScriptList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除脚本失败:', error)
    }
  }
}

// 切换脚本状态
const handleStatusChange = async (row: ScriptVO, status: string) => {
  try {
    const res = await toggleScriptStatus(row.id, status as 'enabled' | 'disabled')
    if (res.code === 200) {
      ElMessage.success(status === 'enabled' ? '脚本已启用' : '脚本已禁用')
      row.status = status as 'enabled' | 'disabled'
    } else {
      // 恢复原状态
      row.status = status === 'enabled' ? 'disabled' : 'enabled'
    }
  } catch (error) {
    // 恢复原状态
    row.status = status === 'enabled' ? 'disabled' : 'enabled'
    console.error('切换脚本状态失败:', error)
  }
}

// 执行脚本
const handleExecute = async (row: ScriptVO) => {
  try {
    await ElMessageBox.confirm(
      `确定要执行脚本 "${row.name}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    const res = await executeScript(row.id)
    if (res.code === 200) {
      ElMessage.success('脚本已开始执行')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('执行脚本失败:', error)
    }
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
        res = await addScript(form)
      } else {
        if (form.id) {
          res = await updateScript(form.id, form)
        }
      }
      if (res && res.code === 200) {
        ElMessage.success(dialogType.value === 'add' ? '创建成功' : '修改成功')
        dialogVisible.value = false
        loadScriptList()
      }
    } catch (error) {
      console.error('保存脚本失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

// 页面加载时获取数据
onMounted(() => {
  loadScriptList()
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

.script-editor :deep(textarea) {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.5;
}
</style>
