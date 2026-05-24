<template>
  <div class="page-container">
    <el-card shadow="hover" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="handleAdd">添加角色</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="角色名称">
          <el-input v-model="searchForm.name" placeholder="请输入角色名称" clearable />
        </el-form-item>
        <el-form-item label="角色标识">
          <el-input v-model="searchForm.code" placeholder="请输入角色标识" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" style="width: 100%" v-loading="tableLoading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="角色名称" min-width="120" />
        <el-table-column prop="code" label="角色标识" min-width="120" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-if="total > 0"
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />

      <!-- 空状态 -->
      <el-empty v-if="tableData.length === 0 && !tableLoading" description="暂无角色数据" style="padding: 40px 0" />
    </el-card>

    <!-- 添加/编辑角色弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加角色' : '编辑角色'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="100px" :rules="formRules" ref="formRef">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="code">
          <el-input v-model="form.code" placeholder="请输入角色标识，如：admin" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入角色描述" />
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
  getRolePage,
  addRole,
  updateRole,
  deleteRole,
  type RoleVO,
  type RoleFormData
} from '@/api/role'

// 加载状态
const loading = ref(false)
const tableLoading = ref(false)
const submitLoading = ref(false)

// 表格数据
const tableData = ref<RoleVO[]>([])
const total = ref(0)

// 分页参数
const pagination = reactive({
  page: 1,
  size: 10
})

// 搜索表单
const searchForm = reactive({
  name: '',
  code: ''
})

// 弹窗显示状态
const dialogVisible = ref(false)
const dialogType = ref<'add' | 'edit'>('add')

// 表单引用
const formRef = ref<FormInstance>()

// 表单数据
const form = reactive({
  id: null as number | null,
  name: '',
  code: '',
  description: ''
})

// 表单校验规则
const formRules: FormRules = {
  name: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入角色标识', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '描述最多 200 个字符', trigger: 'blur' }
  ]
}

// 加载角色列表
const loadRoleList = async () => {
  tableLoading.value = true
  try {
    const res = await getRolePage({
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    })
    if (res.code === 200) {
      tableData.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载角色列表失败:', error)
  } finally {
    tableLoading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadRoleList()
}

// 重置搜索
const handleReset = () => {
  searchForm.name = ''
  searchForm.code = ''
  pagination.page = 1
  loadRoleList()
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadRoleList()
}

// 页码变化
const handlePageChange = (page: number) => {
  pagination.page = page
  loadRoleList()
}

// 添加角色
const handleAdd = () => {
  dialogType.value = 'add'
  form.id = null
  form.name = ''
  form.code = ''
  form.description = ''
  dialogVisible.value = true
}

// 编辑角色
const handleEdit = (row: RoleVO) => {
  dialogType.value = 'edit'
  form.id = row.id
  form.name = row.name
  form.code = row.code
  form.description = row.description || ''
  dialogVisible.value = true
}

// 删除角色
const handleDelete = (row: RoleVO) => {
  ElMessageBox.confirm(
    `确定要删除角色 "${row.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      const res = await deleteRole(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadRoleList()
      }
    } catch (error) {
      console.error('删除角色失败:', error)
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const formData: RoleFormData = {
          name: form.name,
          code: form.code,
          description: form.description
        }
        if (dialogType.value === 'add') {
          const res = await addRole(formData)
          if (res.code === 200) {
            ElMessage.success('添加成功')
            dialogVisible.value = false
            loadRoleList()
          }
        } else {
          const res = await updateRole(form.id!, formData)
          if (res.code === 200) {
            ElMessage.success('修改成功')
            dialogVisible.value = false
            loadRoleList()
          }
        }
      } catch (error) {
        console.error('保存角色失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 页面加载
onMounted(() => {
  loadRoleList()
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
</style>
