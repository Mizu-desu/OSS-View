/**
 * Vue Router配置
 * 定义应用路由和路由守卫
 */
import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

// 路由配置
const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home/index.vue'),
    meta: {
      title: '首页',
      requiresAuth: false
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login/index.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/user',
    name: 'User',
    redirect: '/user/files',
    meta: {
      requiresAuth: true,
      roles: ['user', 'admin']
    },
    children: [
      {
        path: 'files',
        name: 'UserFiles',
        component: () => import('@/views/FileManager/index.vue'),
        meta: {
          title: '我的文件',
          requiresAuth: true,
          roles: ['user', 'admin']
        }
      },
      {
        path: 'center',
        name: 'UserCenter',
        component: () => import('@/views/UserCenter/index.vue'),
        meta: {
          title: '个人中心',
          requiresAuth: true,
          roles: ['user', 'admin']
        }
      }
    ]
  },
  {
    path: '/admin',
    name: 'Admin',
    redirect: '/admin/dashboard',
    meta: {
      requiresAuth: true,
      roles: ['admin']
    },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/Dashboard/index.vue'),
        meta: {
          title: '仪表盘',
          requiresAuth: true,
          roles: ['admin']
        }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/Dashboard/Users.vue'),
        meta: {
          title: '用户管理',
          requiresAuth: true,
          roles: ['admin']
        }
      },
      {
        path: 'files',
        name: 'AdminFiles',
        component: () => import('@/views/Dashboard/Files.vue'),
        meta: {
          title: '文件管理',
          requiresAuth: true,
          roles: ['admin']
        }
      }
    ]
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/Error/403.vue'),
    meta: {
      title: '无权限'
    }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/Error/404.vue'),
    meta: {
      title: '页面不存在'
    }
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 文件管理系统` : '文件管理系统'
  
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    // 检查是否已登录
    if (!authStore.isAuthenticated) {
      ElMessage.warning('请先登录')
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }
    
    // 检查权限
    if (to.meta.roles && to.meta.roles.length > 0) {
      const hasRole = authStore.hasRole(to.meta.roles)
      if (!hasRole) {
        ElMessage.error('没有权限访问该页面')
        next('/403')
        return
      }
    }
  }
  
  // 已登录用户访问登录页或首页，重定向到对应的工作台
  if ((to.path === '/login' || to.path === '/') && authStore.isAuthenticated) {
    next(authStore.isAdmin ? '/admin/dashboard' : '/user/files')
    return
  }
  
  next()
})

export default router
