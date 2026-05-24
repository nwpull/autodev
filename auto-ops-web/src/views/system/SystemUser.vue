<template>
  <div class="page-container">
    <el-card shadow="hover" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleAdd">添加用户</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="searchForm.nickname" placeholder="请输入昵称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="启用" value="enabled" />
            <el-option label="禁用" value="disabled" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" style="width: 100%" v-loading="tableLoading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="roles" label="角色" min-width="150">
          <template #default="scope">
            <el-tag v-for="role in scope.row.roles" :key="role.id" size="small" style="margin-right: 4px">
              {{ role.name }}
            </el-tag>
            <span v-if="!scope.row.roles || scope.row.roles.length === 0">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              active-value="enabled"
              inactive-value="disabled"
              @change="(val: string) => handleStatusChange(scope.row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="primary" link @click="handleResetPwd(scope.row)">重置密码</el-button>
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
      <el-empty v-if="tableData.length === 0 && !tableLoading" description="暂无用户数据" style="padding: 40px 0" />
    </el-card>

    <!-- 添加/编辑用户弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加用户' : '编辑用户'"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="100px" :rules="formRules" ref="formRef">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="dialogType === 'add'">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="role in roleList"
              :key="role.id"
              :label="role.name"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="enabled">启用</el-radio>
            <el-radio label="disabled">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 重置密码弹窗 -->
    <el-dialog v-model="pwdDialogVisible" title="重置密码" width="400px" :close-on-click-modal="false">
      <el-form :model="pwdForm" label-width="100px" :rules="pwdRules" ref="pwdFormRef">
        <el-form-item label="新密码" prop="password">
          <el-input v-model="pwdForm.password" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePwdSubmit" :loading="pwdSubmitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  getUserList,
  addUser,
  updateUser,
  deleteUser,
  toggleUserStatus,
  resetPassword,
  type UserVO,
  type UserFormData
} from '@/api/user'
import { getRoleList, type RoleVO } from '@/api/role'

// 加载状态
const loading = ref(false)
const tableLoading = ref(false)
const submitLoading = ref(false)
const pwdSubmitLoading = ref(false)

// 表格数据
const tableData = ref<UserVO[]>([])
const roleList = ref<RoleVO[]>([])
const total = ref(0)

// 分页参数
const pagination = reactive({
  page: 1,
  size: 10
})

// 搜索表单
const searchForm = reactive({
  username: '',
  nickname: '',
  status: ''
})

// 弹窗显示状态
const dialogVisible = ref(false)
const pwdDialogVisible = ref(false)
const dialogType = ref<'add' | 'edit'>('add')

// 表单引用
const formRef = ref<FormInstance>()
const pwdFormRef = ref<FormInstance>()

// 表单数据
const form = reactive({
  id: null as number | null,
  username: '',
  password: '',
  nickname: '',
  email: '',
  status: 'enabled' as 'enabled' | 'disabled',
  roleIds: [] as number[]
})

// 密码表单
const pwdForm = reactive({
  userId: null as number | null,
  password: ''
})

// 表单校验规则
const formRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 密码表单校验规则
const pwdRules: FormRules = {
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

// 加载用户列表
const loadUserList = async () => {
  tableLoading.value = true
  try {
    const res = await getUserList({
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    })
    if (res.code === 200) {
      tableData.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
  } finally {
    tableLoading.value = false
  }
}

// 加载角色列表
const loadRoleList = async () => {
  try {
    const res = await getRoleList()
    if (res.code === 200) {
      roleList.value = res.data
    }
  } catch (error) {
    console.error('加载角色列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadUserList()
}

// 重置搜索
const handleReset = () => {
  searchForm.username = ''
  searchForm.nickname = ''
  searchForm.status = ''
  pagination.page = 1
  loadUserList()
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadUserList()
}

// 页码变化
const handlePageChange = (page: number) => {
  pagination.page = page
  loadUserList()
}

// 添加用户
const handleAdd = () => {
  dialogType.value = 'add'
  form.id = null
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.email = ''
  form.status = 'enabled'
  form.roleIds = []
  dialogVisible.value = true
}

// 编辑用户
const handleEdit = (row: UserVO) => {
  dialogType.value = 'edit'
  form.id = row.id
  form.username = row.username
  form.nickname = row.nickname
  form.email = row.email
  form.status = row.status
  form.roleIds = row.roles?.map(r => r.id) || []
  dialogVisible.value = true
}

// 删除用户
const handleDelete = (row: UserVO) => {
  ElMessageBox.confirm(
    `确定要删除用户 "${row.username}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      const res = await deleteUser(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadUserList()
      }
    } catch (error) {
      console.error('删除用户失败:', error)
    }
  }).catch(() => {
    // 取消删除
  })
}

// 状态变更
const handleStatusChange = async (row: UserVO, status: string) => {
  try {
    const res = await toggleUserStatus(row.id, status as 'enabled' | 'disabled')
    if (res.code === 200) {
      ElMessage.success('状态更新成功')
    } else {
      // 恢复状态
      row.status = status === 'enabled' ? 'disabled' : 'enabled'
    }
  } catch (error) {
    // 恢复状态
    row.status = status === 'enabled' ? 'disabled' : 'enabled'
    console.error('状态更新失败:', error)
  }
}

// 重置密码
const handleResetPwd = (row: UserVO) => {
  pwdForm.userId = row.id
  pwdForm.password = ''
  pwdDialogVisible.value = true
}

// 提交密码重置
const handlePwdSubmit = async () => {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate(async (valid) => {
    if (valid) {
      pwdSubmitLoading.value = true
      try {
        const res = await resetPassword(pwdForm.userId!, pwdForm.password)
        if (res.code === 200) {
          ElMessage.success('密码重置成功')
          pwdDialogVisible.value = false
        }
      } catch (error) {
        console.error('密码重置失败:', error)
      } finally {
        pwdSubmitLoading.value = false
      }
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const formData: UserFormData = {
          username: form.username,
          nickname: form.nickname,
          email: form.email,
          status: form.status,
          roleIds: form.roleIds
        }
        if (dialogType.value === 'add') {
          formData.password = form.password
          const res = await addUser(formData)
          if (res.code === 200) {
            ElMessage.success('添加成功')
            dialogVisible.value = false
            loadUserList()
          }
        } else {
          const res = await updateUser(form.id!, formData)
          if (res.code === 200) {
            ElMessage.success('修改成功')
            dialogVisible.value = false
            loadUserList()
          }
        }
      } catch (error) {
        console.error('保存用户失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 页面加载
onMounted(() => {
  loadUserList()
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
