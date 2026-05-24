<template>
  <div class="page-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
        </div>
      </template>

      <!-- 表格 -->
      <el-table :data="[]" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="username" label="操作用户" min-width="120" />
        <el-table-column prop="module" label="操作模块" min-width="120" />
        <el-table-column prop="type" label="操作类型" width="100" />
        <el-table-column prop="description" label="操作描述" min-width="200" />
        <el-table-column prop="createdAt" label="操作时间" min-width="180" />
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="true" description="暂无操作日志" style="padding: 40px 0" />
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
