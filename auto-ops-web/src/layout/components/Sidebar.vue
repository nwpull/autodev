<template>
  <div class="sidebar-container">
    <!-- Logo -->
    <div class="sidebar-logo">
      <el-icon :size="24" color="#409EFF"><Monitor /></el-icon>
      <span v-show="!isCollapse" class="logo-title">自动运维</span>
    </div>

    <!-- 菜单 -->
    <el-scrollbar>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        :collapse-transition="false"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><Monitor /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>

        <el-sub-menu index="/server">
          <template #title>
            <el-icon><Server /></el-icon>
            <span>服务器管理</span>
          </template>
          <el-menu-item index="/server/list">服务器列表</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/monitor">
          <template #title>
            <el-icon><DataLine /></el-icon>
            <span>监控中心</span>
          </template>
          <el-menu-item index="/monitor/status">状态监控</el-menu-item>
          <el-menu-item index="/monitor/log">日志监测</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/task">
          <template #title>
            <el-icon><Timer /></el-icon>
            <span>自动化任务</span>
          </template>
          <el-menu-item index="/task/schedule">定时任务</el-menu-item>
          <el-menu-item index="/task/script">脚本管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/user">用户管理</el-menu-item>
          <el-menu-item index="/system/role">角色管理</el-menu-item>
          <el-menu-item index="/system/log">操作日志</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

defineProps<{
  isCollapse: boolean
}>()

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.sidebar-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.sidebar-logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-title {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}

.el-menu {
  border-right: none;
}
</style>
