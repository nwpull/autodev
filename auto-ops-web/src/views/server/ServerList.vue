<template>
  <div class="page-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>服务器列表</span>
          <el-button type="primary">添加服务器</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          placeholder="请输入服务器名称或IP地址"
          style="width: 300px"
          clearable
        />
        <el-button type="primary" style="margin-left: 12px">搜索</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="[]" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="服务器名称" min-width="150" />
        <el-table-column prop="ip" label="IP地址" min-width="140" />
        <el-table-column prop="os" label="操作系统" min-width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default>
            <el-tag type="info">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default>
            <el-button type="primary" link>编辑</el-button>
            <el-button type="danger" link>删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="true" description="暂无服务器数据" style="padding: 40px 0" />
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

.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}
</style>
