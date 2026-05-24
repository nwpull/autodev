<template>
  <div class="page-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>脚本管理</span>
          <el-button type="primary" @click="handleUpload">上传脚本</el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table :data="tableData" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="脚本名称" min-width="150" />
        <el-table-column prop="type" label="脚本类型" width="120" />
        <el-table-column prop="size" label="大小" width="100" />
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="tableData.length === 0" description="暂无脚本" style="padding: 40px 0" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 表格数据
const tableData = ref<any[]>([])

// 上传脚本
const handleUpload = () => {
  ElMessage.info('上传脚本功能开发中')
  // TODO: 实现上传脚本功能
}

// 编辑脚本
const handleEdit = (row: any) => {
  ElMessage.info(`编辑脚本: ${row.name}`)
  // TODO: 实现编辑脚本功能
}

// 删除脚本
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除脚本 "${row.name}" 吗？`,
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
</style>
