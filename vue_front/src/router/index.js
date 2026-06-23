import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'rooms',
        name: 'Rooms',
        component: () => import('../views/room/RoomList.vue'),
        meta: { title: '实验室管理', roles: [2] }
      },
      {
        path: 'equipments',
        name: 'Equipments',
        component: () => import('../views/equipment/EquipmentList.vue'),
        meta: { title: '设备管理' }
      },
      {
        path: 'reservations',
        name: 'Reservations',
        component: () => import('../views/reservation/ReservationList.vue'),
        meta: { title: '预约管理' }
      },
      {
        path: 'my-reservations',
        name: 'MyReservations',
        component: () => import('../views/reservation/MyReservations.vue'),
        meta: { title: '我的预约' }
      },
      {
        path: 'maintenance',
        name: 'Maintenance',
        component: () => import('../views/maintenance/MaintenanceList.vue'),
        meta: { title: '故障报修' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/statistics/Statistics.vue'),
        meta: { title: '使用统计', roles: [1, 2] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 前置路由守卫 - 权限隔离
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.path === '/login') {
    if (userStore.token) {
      next('/')
    } else {
      next()
    }
    return
  }

  if (!userStore.token) {
    next('/login')
    return
  }

  // 检查角色权限
  if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
    next('/dashboard')
    return
  }

  next()
})

export default router
