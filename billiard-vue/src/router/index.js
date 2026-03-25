import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/',
    redirect: '/layout/dashboard'
  },
  {
    path: '/layout',
    name: 'Layout',
    component: () => import('@/views/Layout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { 
          title: '首页',
          roles: ['boss', 'admin', 'user']  // 所有角色可见
        }
      },
      {
        path: 'user-manage',
        name: 'UserManage',
        component: () => import('@/views/UserManage.vue'),
        meta: { 
          title: '用户管理',
          roles: ['boss', 'admin']  // 只有老板和管理员可见
        }
      },
      {
        path: 'table-manage',
        name: 'TableManage',
        component: () => import('@/views/TableManage.vue'),
        meta: { 
          title: '台球桌管理',
          roles: ['boss', 'admin']
        }
      },
      {
        path: 'reservation',
        name: 'Reservation',
        component: () => import('@/views/ReservationManage.vue'),
        meta: { 
          title: '我的预约',
          roles: ['boss', 'admin', 'user']  // 所有角色可见
        }
      },
      {
        path: 'coach-manage',
        name: 'CoachManage',
        component: () => import('@/views/CoachManage.vue'),
        meta: { 
          title: '教练管理',
          roles: ['boss', 'admin']
        }
      },
      {
        path: 'stats',
        name: 'Stats',
        component: () => import('@/views/StatsManage.vue'),
        meta: { 
          title: '统计分析',
          roles: ['boss', 'admin']
        }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 检查权限
router.beforeEach((to, from, next) => {
  const userStr = localStorage.getItem('user')
  
  // 未登录用户访问受保护页面，跳转到登录页
  if (to.path !== '/login' && !userStr) {
    next('/login')
    return
  }
  
  // 已登录用户
  if (userStr) {
    try {
      const user = JSON.parse(userStr)
      
      // 检查角色权限
      if (to.meta.roles && !to.meta.roles.includes(user.role)) {
        // 无权限跳转到首页
        next('/layout/dashboard')
        return
      }
    } catch (e) {
      // JSON解析失败，清除localStorage并跳转登录页
      localStorage.removeItem('user')
      next('/login')
      return
    }
  }
  
  next()
})

export default router
