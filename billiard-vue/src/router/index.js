import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import Dashboard from '../views/Dashboard.vue'
import UserManage from '../views/UserManage.vue'
import TableManage from '../views/TableManage.vue'
import ReservationManage from '../views/ReservationManage.vue'
import ConsumptionManage from '../views/ConsumptionManage.vue'
import CoachManage from '../views/CoachManage.vue'
import NoticeManage from '../views/NoticeManage.vue'
import StatsManage from '../views/StatsManage.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { title: '首页' }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: UserManage,
        meta: { title: '用户管理' }
      },
      {
        path: 'tables',
        name: 'TableManage',
        component: TableManage,
        meta: { title: '台球桌管理' }
      },
      {
        path: 'reservations',
        name: 'ReservationManage',
        component: ReservationManage,
        meta: { title: '预约管理' }
      },
      {
        path: 'consumptions',
        name: 'ConsumptionManage',
        component: ConsumptionManage,
        meta: { title: '消费记录' }
      },
      {
        path: 'coaches',
        name: 'CoachManage',
        component: CoachManage,
        meta: { title: '教练管理' }
      },
      {
        path: 'notices',
        name: 'NoticeManage',
        component: NoticeManage,
        meta: { title: '公告管理' }
      },
      {
        path: 'stats',
        name: 'StatsManage',
        component: StatsManage,
        meta: { title: '统计分析' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const user = localStorage.getItem('user')
  if (to.path !== '/login' && !user) {
    next('/login')
  } else if (to.path === '/login' && user) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
