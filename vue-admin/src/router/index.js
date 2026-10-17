import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Dashboard from '../views/Dashboard.vue'
import UserManage from '../views/UserManage.vue'
import SeatManage from '../views/SeatManage.vue'
import ReservationManage from '../views/ReservationManage.vue'
import RoomManage from '../views/RoomManage.vue'
import PointManage from '../views/PointManage.vue'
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
        path: 'points',
        name: 'PointManage',
        component: PointManage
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
