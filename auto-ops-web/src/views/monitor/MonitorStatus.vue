<template>
  <div class="page-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>服务器状态监控</span>
          <div class="header-actions">
            <el-switch
              v-model="autoRefresh"
              active-text="自动刷新"
              inactive-text=""
              @change="handleAutoRefreshChange"
            />
            <el-button type="primary" :icon="Refresh" @click="loadServerStatus" :loading="loading">
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading" element-loading-text="加载中...">
        <template v-if="serverList.length > 0">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="server in serverList" :key="server.serverId">
              <el-card class="server-card" :class="{ 'server-offline': server.status === 0 }" shadow="hover">
                <template #header>
                  <div class="server-header">
                    <div class="server-info">
                      <el-icon :size="20" :color="server.status === 1 ? '#67C23A' : '#F56C6C'">
                        <Monitor />
                      </el-icon>
                      <span class="server-name">{{ server.serverName }}</span>
                    </div>
                    <el-tag :type="server.status === 1 ? 'success' : 'danger'" size="small">
                      {{ server.status === 1 ? '在线' : '离线' }}
                    </el-tag>
                  </div>
                </template>

                <div class="server-ip">
                  <el-icon><Location /></el-icon>
                  <span>{{ server.ip }}</span>
                </div>

                <div class="status-item">
                  <div class="status-label">
                    <span>CPU使用率</span>
                    <span class="status-value" :class="getUsageClass(server.cpuUsage)">
                      {{ server.cpuUsage ? server.cpuUsage.toFixed(1) : 0 }}%
                    </span>
                  </div>
                  <el-progress
                    :percentage="server.cpuUsage || 0"
                    :color="getProgressColor(server.cpuUsage)"
                    :stroke-width="10"
                  />
                </div>

                <div class="status-item">
                  <div class="status-label">
                    <span>内存使用率</span>
                    <span class="status-value" :class="getUsageClass(server.memoryUsage)">
                      {{ server.memoryUsage ? server.memoryUsage.toFixed(1) : 0 }}%
                    </span>
                  </div>
                  <el-progress
                    :percentage="server.memoryUsage || 0"
                    :color="getProgressColor(server.memoryUsage)"
                    :stroke-width="10"
                  />
                </div>

                <div class="status-item">
                  <div class="status-label">
                    <span>磁盘使用率</span>
                    <span class="status-value" :class="getUsageClass(server.diskUsage)">
                      {{ server.diskUsage ? server.diskUsage.toFixed(1) : 0 }}%
                    </span>
                  </div>
                  <el-progress
                    :percentage="server.diskUsage || 0"
                    :color="getProgressColor(server.diskUsage)"
                    :stroke-width="10"
                  />
                </div>

                <div class="last-check">
                  最后检查: {{ formatTime(server.lastCheckTime) }}
                </div>
              </el-card>
            </el-col>
          </el-row>
        </template>

        <el-empty v-else description="暂无监控数据，请先添加服务器" style="padding: 40px 0" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { Refresh, Monitor, Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getServerStatus, type ServerStatus } from '@/api/monitor'

// 服务器列表数据
const serverList = ref<ServerStatus[]>([])
// 加载状态
const loading = ref(false)
// 自动刷新开关
const autoRefresh = ref(false)
// 自动刷新定时器
let refreshTimer: ReturnType<typeof setInterval> | null = null

/**
 * 加载服务器状态数据
 */
const loadServerStatus = async () => {
  loading.value = true
  try {
    const res = await getServerStatus()
    serverList.value = res.data || []
  } catch (error) {
    console.error('获取服务器状态失败:', error)
    ElMessage.error('获取服务器状态失败')
  } finally {
    loading.value = false
  }
}

/**
 * 处理自动刷新开关变化
 */
const handleAutoRefreshChange = (value: boolean) => {
  if (value) {
    // 开启自动刷新，每30秒刷新一次
    refreshTimer = setInterval(() => {
      loadServerStatus()
    }, 30000)
    ElMessage.success('已开启自动刷新（每30秒）')
  } else {
    // 关闭自动刷新
    if (refreshTimer) {
      clearInterval(refreshTimer)
      refreshTimer = null
    }
    ElMessage.info('已关闭自动刷新')
  }
}

/**
 * 根据使用率获取进度条颜色
 */
const getProgressColor = (usage: number | undefined) => {
  if (!usage) return '#67C23A'
  if (usage >= 80) return '#F56C6C'
  if (usage >= 60) return '#E6A23C'
  return '#67C23A'
}

/**
 * 根据使用率获取样式类
 */
const getUsageClass = (usage: number | undefined) => {
  if (!usage) return 'usage-normal'
  if (usage >= 80) return 'usage-danger'
  if (usage >= 60) return 'usage-warning'
  return 'usage-normal'
}

/**
 * 格式化时间
 */
const formatTime = (time: string | undefined) => {
  if (!time) return '-'
  try {
    const date = new Date(time)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    })
  } catch {
    return time
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadServerStatus()
})

// 组件卸载时清除定时器
onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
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

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.server-card {
  margin-bottom: 20px;
  transition: all 0.3s;
}

.server-card:hover {
  transform: translateY(-5px);
}

.server-card.server-offline {
  opacity: 0.7;
}

.server-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.server-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.server-name {
  font-weight: 600;
  font-size: 16px;
}

.server-ip {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #909399;
  font-size: 14px;
  margin-bottom: 16px;
}

.status-item {
  margin-bottom: 16px;
}

.status-label {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 14px;
  color: #606266;
}

.status-value {
  font-weight: 600;
}

.usage-normal {
  color: #67C23A;
}

.usage-warning {
  color: #E6A23C;
}

.usage-danger {
  color: #F56C6C;
}

.last-check {
  font-size: 12px;
  color: #909399;
  text-align: right;
  margin-top: 8px;
}
</style>
