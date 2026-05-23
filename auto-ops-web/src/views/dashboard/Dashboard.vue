<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">服务器总数</div>
              <div class="stat-value">0</div>
            </div>
            <el-icon :size="48" color="#409EFF"><Server /></el-icon>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">在线服务器</div>
              <div class="stat-value">0</div>
            </div>
            <el-icon :size="48" color="#67C23A"><CircleCheck /></el-icon>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">定时任务</div>
              <div class="stat-value">0</div>
            </div>
            <el-icon :size="48" color="#E6A23C"><Timer /></el-icon>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">告警信息</div>
              <div class="stat-value">0</div>
            </div>
            <el-icon :size="48" color="#F56C6C"><Bell /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>系统概览</span>
          </template>
          <div class="empty-tip">
            <el-empty description="暂无监控数据，请先添加服务器" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>最近操作</span>
          </template>
          <div class="empty-tip">
            <el-empty description="暂无操作记录" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.dashboard-container {
  width: 100%;
}

.stat-card {
  height: 100%;
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #333;
}

.empty-tip {
  padding: 20px 0;
}
</style>
