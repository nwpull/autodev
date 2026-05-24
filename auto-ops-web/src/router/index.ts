import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录', requiresAuth: false },
  },
  {
    path: '/',
    component: () => import('@/layout/DefaultLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Monitor' },
      },
      // 服务器管理
      {
        path: 'server/list',
        name: 'ServerList',
        component: () => import('@/views/server/ServerList.vue'),
        meta: { title: '服务器列表', icon: 'Server' },
      },
      // 监控中心
      {
        path: 'monitor/status',
        name: 'MonitorStatus',
        component: () => import('@/views/monitor/MonitorStatus.vue'),
        meta: { title: '状态监控', icon: 'DataLine' },
      },
      {
        path: 'monitor/log',
        name: 'MonitorLog',
        component: () => import('@/views/monitor/MonitorLog.vue'),
        meta: { title: '日志监测', icon: 'DataLine' },
      },
      // 自动化任务
      {
        path: 'task/schedule',
        name: 'TaskSchedule',
        component: () => import('@/views/task/TaskSchedule.vue'),
        meta: { title: '定时任务', icon: 'Timer' },
      },
      {
        path: 'task/script',
        name: 'TaskScript',
        component: () => import('@/views/task/TaskScript.vue'),
        meta: { title: '脚本管理', icon: 'Timer' },
      },
      // 系统管理
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/SystemUser.vue'),
        meta: { title: '用户管理', icon: 'Setting' },
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/SystemRole.vue'),
        meta: { title: '角色管理', icon: 'Setting' },
      },
      {
        path: 'system/log',
        name: 'SystemLog',
        component: () => import('@/views/system/SystemLog.vue'),
        meta: { title: '操作日志', icon: 'Setting' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '404', requiresAuth: false },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  // 设置页面标题
  document.title = to.meta.title
    ? `${to.meta.title} - 自动运维系统`
    : '自动运维系统'

  const token = getToken()

  if (to.meta.requiresAuth !== false && !token) {
    // 需要认证但没有 Token，跳转登录
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else if (to.path === '/login' && token) {
    // 已登录访问登录页，跳转首页
    next({ path: '/' })
  } else {
    next()
  }
})

export default router
