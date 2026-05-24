<template>
  <div class="page-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>服务器列表</span>
          <el-button type="primary" @click="handleAdd">添加服务器</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="请输入服务器名称或IP地址"
          style="width: 300px"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" style="margin-left: 12px" @click="handleSearch">搜索</el-button>
      </div>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="服务器名称" min-width="150" />
        <el-table-column prop="ip" label="IP地址" min-width="140" />
        <el-table-column prop="os" label="操作系统" min-width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'online' ? 'success' : 'info'">
              {{ scope.row.status === 'online' ? '在线' : '离线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="tableData.length === 0" description="暂无服务器数据" style="padding: 40px 0" />
    </el-card>

    <!-- 添加/编辑服务器弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加服务器' : '编辑服务器'"
      width="500px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="服务器名称">
          <el-input v-model="form.name" placeholder="请输入服务器名称" />
        </el-form-item>
        <el-form-item label="IP地址">
          <el-input v-model="form.ip" placeholder="请输入IP地址" />
        </el-form-item>
        <el-form-item label="操作系统">
          <el-select v-model="form.os" placeholder="请选择操作系统" style="width: 100%">
            <el-option label="CentOS" value="CentOS" />
            <el-option label="Ubuntu" value="Ubuntu" />
            <el-option label="Windows Server" value="Windows Server" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getServerList,
  addServer,
  updateServer,
  deleteServer,
  type Server,
  type ServerFormData,
} from '@/api/server'

// 搜索关键词
const searchQuery = ref('')

// 表格数据
const tableData = ref<Server[]>([])

// 加载状态
const loading = ref(false)

// 弹窗显示状态
const dialogVisible = ref(false)
const dialogType = ref<'add' | 'edit'>('add')

// 表单数据
const form = reactive({
  id: null as number | null,
  name: '',
  ip: '',
  os: '',
})

// 分页参数
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

/**
 * 加载服务器列表
 */
const loadServerList = async () => {
  loading.value = true
  try {
    const res = await getServerList({
      page: page.value,
      pageSize: pageSize.value,
      keyword: searchQuery.value || undefined,
    })
    if (res.code === 200) {
      tableData.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取服务器列表失败:', error)
    ElMessage.error('获取服务器列表失败')
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadServerList()
})

// 搜索
const handleSearch = () => {
  page.value = 1
  loadServerList()
}

// 添加服务器
const handleAdd = () => {
  dialogType.value = 'add'
  form.id = null
  form.name = ''
  form.ip = ''
  form.os = ''
  dialogVisible.value = true
}

// 编辑服务器
const handleEdit = (row: Server) => {
  dialogType.value = 'edit'
  form.id = row.id
  form.name = row.name
  form.ip = row.ip
  form.os = row.os
  dialogVisible.value = true
}

// 删除服务器
const handleDelete = (row: Server) => {
  ElMessageBox.confirm(
    `确定要删除服务器 "${row.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      const res = await deleteServer(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadServerList()
      }
    } catch (error) {
      console.error('删除服务器失败:', error)
      ElMessage.error('删除服务器失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!form.name || !form.ip) {
    ElMessage.warning('请填写完整信息')
    return
  }

  const formData: ServerFormData = {
    name: form.name,
    ip: form.ip,
    os: form.os,
  }

  try {
    if (dialogType.value === 'add') {
      const res = await addServer(formData)
      if (res.code === 200) {
        ElMessage.success('添加成功')
        dialogVisible.value = false
        loadServerList()
      }
    } else {
      if (form.id) {
        const res = await updateServer(form.id, formData)
        if (res.code === 200) {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          loadServerList()
        }
      }
    }
  } catch (error) {
    console.error(dialogType.value === 'add' ? '添加服务器失败:' : '更新服务器失败:', error)
    ElMessage.error(dialogType.value === 'add' ? '添加服务器失败' : '更新服务器失败')
  }
}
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

.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}
</style>
