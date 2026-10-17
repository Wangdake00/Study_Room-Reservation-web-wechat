<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="logo">
        <h2>管理后台</h2>
      </div>
      <nav class="nav">
        <router-link to="/dashboard" class="nav-item">
          <span>仪表盘</span>
        </router-link>
        <router-link to="/users" class="nav-item">
          <span>用户管理</span>
        </router-link>
        <router-link to="/rooms" class="nav-item">
          <span>自习室管理</span>
        </router-link>
        <router-link to="/seats" class="nav-item">
          <span>座位管理</span>
        </router-link>
        <router-link to="/reservations" class="nav-item">
          <span>预约管理</span>
        </router-link>
        <router-link to="/slots" class="nav-item">
          <span>时段管理</span>
        </router-link>
        <router-link to="/violations" class="nav-item">
          <span>违规管理</span>
        </router-link>
        <router-link to="/stats" class="nav-item">
          <span>使用率统计</span>
        </router-link>
        <router-link to="/qrcode" class="nav-item">
          <span>签到二维码</span>
        </router-link>
        <router-link to="/configs" class="nav-item">
          <span>系统配置</span>
        </router-link>
      </nav>
    </aside>
    <div class="main">
      <header class="header">
        <div class="breadcrumb">{{ currentRoute }}</div>
        <div class="user-info">
          <span>欢迎，{{ username }}</span>
          <button @click="handleLogout" class="logout-btn">退出登录</button>
        </div>
      </header>
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script>
import { useRouter, useRoute } from 'vue-router'

export default {
  name: 'Layout',
  data() {
    return {
      username: localStorage.getItem('adminUsername') || 'Admin'
    }
  },
  computed: {
    currentRoute() {
      const routeMap = {
        'Dashboard': '仪表盘',
        'UserManage': '用户管理',
        'SeatManage': '座位管理',
        'ReservationManage': '预约管理',
        'RoomManage': '自习室管理',
        'SlotManage': '时段管理',
        'ViolationManage': '违规管理',
        'StatsManage': '使用率统计',
        'QrCode': '签到二维码',
        'ConfigManage': '系统配置'
      }
      return routeMap[this.$route.name] || ''
    }
  },
  methods: {
    handleLogout() {
      localStorage.removeItem('adminToken')
      localStorage.removeItem('adminUsername')
      localStorage.removeItem('adminRole')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 220px;
  background: #2c3e50;
  color: white;
}

.logo {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #3d5a73;
}

.logo h2 {
  font-size: 18px;
  font-weight: 500;
}

.nav {
  padding: 15px 0;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  color: #ecf0f1;
  text-decoration: none;
  transition: background 0.3s;
}

.nav-item:hover,
.nav-item.router-link-active {
  background: #34495e;
}

.nav-item .icon {
  margin-right: 10px;
  font-size: 18px;
}

.main {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background: white;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.breadcrumb {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logout-btn {
  padding: 8px 15px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
}

.logout-btn:hover {
  background: #c0392b;
}

.content {
  flex: 1;
  padding: 30px;
  background: #f5f7fa;
}
</style>
