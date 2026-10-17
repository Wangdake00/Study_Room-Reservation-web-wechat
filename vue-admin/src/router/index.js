import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Dashboard from '../views/Dashboard.vue'
import UserManage from '../views/UserManage.vue'
import SeatManage from '../views/SeatManage.vue'
import ReservationManage from '../views/ReservationManage.vue'
import RoomManage from '../views/RoomManage.vue'
import SlotManage from '../views/SlotManage.vue'
import ConfigManage from '../views/ConfigManage.vue'
import ViolationManage from '../views/ViolationManage.vue'
import StatsManage from '../views/StatsManage.vue'
import QrCode from '../views/QrCode.vue'
import Layout from '../views/Layout.vue'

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
        component: Dashboard
      },
      {
        path: 'users',
        name: 'UserManage',
        component: UserManage
      },
      {
        path: 'seats',
        name: 'SeatManage',
        component: SeatManage
      },
      {
        path: 'reservations',
        name: 'ReservationManage',
        component: ReservationManage
      },
      {
        path: 'rooms',
        name: 'RoomManage',
        component: RoomManage
      },
      {
        path: 'slots',
        name: 'SlotManage',
        component: SlotManage
      },
      {
        path: 'violations',
        name: 'ViolationManage',
        component: ViolationManage
      },
      {
        path: 'stats',
        name: 'StatsManage',
        component: StatsManage
      },
      {
        path: 'qrcode',
        name: 'QrCode',
        component: QrCode
      },
      {
        path: 'configs',
        name: 'ConfigManage',
        component: ConfigManage
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('adminToken')
  const role = localStorage.getItem('adminRole')

  if (to.path !== '/login' && (!token || role !== 'ADMIN')) {
    next('/login')
  } else if (to.path === '/login' && token && role === 'ADMIN') {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
