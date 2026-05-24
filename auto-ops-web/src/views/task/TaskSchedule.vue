<template>
  <div class="page-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>定时任务</span>
          <el-button type="primary" @click="handleAdd">创建任务</el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table :data="tableData" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="任务名称" min-width="150" />
        <el-table-column prop="cron" label="Cron表达式" min-width="140" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'running' ? 'success' : 'info'">
              {{ scope.row.status === 'running' ? '运行中' : '已停止' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="nextExecuteTime" label="下次执行时间" min-width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="tableData.length === 0" description="暂无定时任务" style="padding: 40px 0" />
    </el-card>

    <!-- 添加/编辑任务弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '创建任务' : '编辑任务'"
      width="500px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="任务名称">
          <el-input v-model="form.name" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="Cron表达式">
          <el-input v-model="form.cron" placeholder="请输入Cron表达式，如：0 0 * * * ?" />
        </el-form-item>
        <el-form-item label="执行命令">
          <el-input v-model="form.command" type="textarea" :rows="3" placeholder="请输入执行命令" />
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

// 表格数据
const tableData = ref<any[]>([])

// 弹窗显示状态
const dialogVisible = ref(false)
const dialogType = ref<'add' | 'edit'>('add')

// 表单数据
const form = reactive({
  id: null as number | null,
  name: '',
  cron: '',
  command: '',
})

// 创建任务
const handleAdd = () => {
  dialogType.value = 'add'
  form.id = null
  form.name = ''
  form.cron = ''
  form.command = ''
  dialogVisible.value = true
}

// 编辑任务
const handleEdit = (row: any) => {
  dialogType.value = 'edit'
  form.id = row.id
  form.name = row.name
  form.cron = row.cron
  form.command = row.command
  dialogVisible.value = true
}

// 删除任务
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除任务 "${row.name}" 吗？`,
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
  if (!form.name || !form.cron || !form.command) {
    ElMessage.warning('请填写完整信息')
    return
  }
  ElMessage.success(dialogType.value === 'add' ? '创建成功' : '修改成功')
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
</style>
