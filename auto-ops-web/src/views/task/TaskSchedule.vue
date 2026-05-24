<template>
  <div class="page-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>定时任务</span>
          <el-button type="primary">创建任务</el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table :data="[]" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="任务名称" min-width="150" />
        <el-table-column prop="cron" label="Cron表达式" min-width="140" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default>
            <el-tag type="info">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="nextExecuteTime" label="下次执行时间" min-width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default>
            <el-button type="primary" link>编辑</el-button>
            <el-button type="danger" link>删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="true" description="暂无定时任务" style="padding: 40px 0" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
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
