<template>
  <view class="user-page">
    <view class="content-wrapper">
      <view class="user-header">
        <view class="avatar">
          <text class="avatar-text">{{ avatarText }}</text>
        </view>
        <text class="username">{{ realName || username || '用户' }}</text>
        <text class="user-sub">{{ username }} · {{ roleText }}</text>
      </view>
      
      <view class="restrict-banner" v-if="restricted">
        <text class="restrict-text">⚠️ 违规限制预约中，至 {{ restrictUntilText }}</text>
      </view>
      
      <view class="menu-list">
        <view class="menu-item" @click="goMyReservations">
          <text class="menu-icon">📚</text>
          <text class="menu-name">我的预约</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goNotifications">
          <text class="menu-icon">🔔</text>
          <text class="menu-name">消息中心</text>
          <view class="menu-right">
            <view class="unread-badge" v-if="unreadCount > 0">
              <text class="unread-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
            </view>
            <text class="menu-arrow">›</text>
          </view>
        </view>
        <view class="menu-item" @click="goMyViolations">
          <text class="menu-icon">⚠️</text>
          <text class="menu-name">我的违规</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>
      
      <view class="logout-area">
        <button class="logout-btn" @click="handleLogout">退出登录</button>
      </view>
    </view>
    
    <view class="custom-tab-bar">
      <view 
        class="tab-item"
        @click="switchToBook"
      >
        <text class="tab-text">预约座位</text>
      </view>
      <view 
        class="tab-item active"
        @click="switchToUser"
      >
        <text class="tab-text">我的</text>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '../../api/api.js'

export default {
  name: 'User',
  data() {
    return {
      username: '',
      realName: '',
      role: '',
      restrictedUntil: '',
      unreadCount: 0
    }
  },
  computed: {
    avatarText() {
      return this.realName ? this.realName.substring(0, 1) : '用'
    },
    roleText() {
      const map = {
        'ADMIN': '管理员',
        'admin': '管理员',
        'STUDENT': '学生',
        'student': '学生'
      }
      return map[this.role] || (this.role || '用户')
    },
    restricted() {
      if (!this.restrictedUntil) return false
      return String(this.restrictedUntil).substring(0, 10) >= this.getToday()
    },
    restrictUntilText() {
      return this.restrictedUntil ? String(this.restrictedUntil).substring(0, 10) : ''
    }
  },
  onShow() {
    this.username = uni.getStorageSync('username') || ''
    this.loadUserInfo()
    this.loadUnreadCount()
  },
  methods: {
    switchToBook() {
      uni.redirectTo({
        url: '/pages/index/index'
      })
    },
    switchToUser() {
    },
    getToday() {
      const date = new Date()
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
    },
    async loadUserInfo() {
      try {
        const res = await api.user.getInfo()
        console.log('加载用户信息:', res)
        if (res) {
          this.username = res.username || this.username
          this.realName = res.realName || ''
          this.role = res.role || ''
          this.restrictedUntil = res.restrictedUntil || ''
        }
      } catch (err) {
        console.error('加载用户信息失败:', err)
      }
    },
    loadUnreadCount() {
      api.notification.unreadCount().then(count => {
        this.unreadCount = Number(count) || 0
      }).catch(() => {
        this.unreadCount = 0
      })
    },
    goMyReservations() {
      uni.navigateTo({
        url: '/pages/my-reservations/my-reservations'
      })
    },
    goNotifications() {
      uni.navigateTo({
        url: '/pages/notifications/notifications'
      })
    },
    goMyViolations() {
      uni.navigateTo({
        url: '/pages/my-violations/my-violations'
      })
    },
    handleLogout() {
      uni.showModal({
        title: '提示',
        content: '确定退出登录吗？',
        success: async (res) => {
          if (res.confirm) {
            await api.user.logout().catch(() => {})
            uni.removeStorageSync('token')
            uni.removeStorageSync('username')
            uni.reLaunch({
              url: '/pages/login/login'
            })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.user-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.content-wrapper {
  flex: 1;
  padding-bottom: 140rpx;
}

.user-header {
  background: linear-gradient(135deg, #64b5f6, #1976d2);
  padding: 60rpx 40rpx 60rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background-color: rgba(255,255,255,0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}

.avatar-text {
  font-size: 60rpx;
  color: white;
  font-weight: bold;
}

.username {
  font-size: 34rpx;
  color: white;
  font-weight: 500;
  margin-bottom: 10rpx;
}

.user-sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.85);
}

.restrict-banner {
  margin: 20rpx;
  background-color: #ffebee;
  border: 1rpx solid #f44336;
  border-radius: 12rpx;
  padding: 20rpx 25rpx;
}

.restrict-text {
  font-size: 26rpx;
  color: #c62828;
}

.menu-list {
  margin: 20rpx;
  background-color: #fff;
  border-radius: 12rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 30rpx 25rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.menu-name {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.menu-right {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.unread-badge {
  min-width: 34rpx;
  height: 34rpx;
  background-color: #f44336;
  border-radius: 17rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 8rpx;
}

.unread-text {
  font-size: 22rpx;
  color: #fff;
}

.menu-arrow {
  font-size: 36rpx;
  color: #ccc;
}

.logout-area {
  padding: 40rpx 30rpx;
}

.logout-btn {
  width: 100%;
  background-color: #f44336;
  color: white;
  border-radius: 50rpx;
  border: none;
}

.custom-tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: white;
  display: flex;
  box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.1);
  padding: 15rpx 0;
  padding-bottom: calc(15rpx + env(safe-area-inset-bottom));
  z-index: 999;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.tab-text {
  font-size: 28rpx;
  color: #999;
  padding: 10rpx 0;
}

.tab-item.active .tab-text {
  color: #4CAF50;
  font-weight: 500;
}
</style>
