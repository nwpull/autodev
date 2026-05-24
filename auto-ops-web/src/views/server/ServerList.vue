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
      <el-table :data="tableData" style="width: 100%">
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
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 搜索关键词
const searchQuery = ref('')

// 表格数据
const tableData = ref<any[]>([])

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

// 搜索
const handleSearch = () => {
  ElMessage.info(`搜索: ${searchQuery.value}`)
  // TODO: 调用API搜索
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
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  form.id = row.id
  form.name = row.name
  form.ip = row.ip
  form.os = row.os
  dialogVisible.value = true
}

// 删除服务器
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除服务器 "${row.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    ElMessage.success('删除成功')
    // TODO: 调用API删除
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = () => {
  if (!form.name || !form.ip) {
    ElMessage.warning('请填写完整信息')
    return
  }
  ElMessage.success(dialogType.value === 'add' ? '添加成功' : '修改成功')
  dialogVisible.value = false
  // TODO: 调用API保存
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
