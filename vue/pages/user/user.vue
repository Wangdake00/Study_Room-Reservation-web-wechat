<template>
  <view class="user-page">
    <view class="content-wrapper">
      <view class="user-header">
        <view class="avatar">
          <text class="avatar-text">{{ avatarText }}</text>
        </view>
        <view class="user-meta">
          <text class="username">{{ realName || username || '用户' }}</text>
          <text class="user-sub">{{ username }} · {{ roleText }}</text>
        </view>
      </view>
      
      <view class="restrict-banner" v-if="restricted">
        <text class="restrict-text">违规限制预约中，至 {{ restrictUntilText }}</text>
      </view>
      
      <view class="menu-list">
        <view class="menu-item" @click="goScanCheckin">
          <text class="menu-name">扫码签到</text>
          <view class="menu-arrow"></view>
        </view>
        <view class="menu-item" @click="goMyReservations">
          <text class="menu-name">我的预约</text>
          <view class="menu-arrow"></view>
        </view>
        <view class="menu-item" @click="goNotifications">
          <text class="menu-name">消息中心</text>
          <view class="menu-right">
            <view class="unread-badge" v-if="unreadCount > 0">
              <text class="unread-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
            </view>
            <view class="menu-arrow"></view>
          </view>
        </view>
        <view class="menu-item" @click="goMyViolations">
          <text class="menu-name">我的违规</text>
          <view class="menu-arrow"></view>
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
        <view class="tab-dot"></view>
      </view>
      <view 
        class="tab-item active"
        @click="switchToUser"
      >
        <text class="tab-text">我的</text>
        <view class="tab-dot"></view>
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
    goScanCheckin() {
      uni.navigateTo({
        url: '/pages/scan-checkin/scan-checkin'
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
  background-color: #f6f8fb;
  display: flex;
  flex-direction: column;
}

.content-wrapper {
  flex: 1;
  padding: 24rpx 0 160rpx;
}

.user-header {
  display: flex;
  align-items: center;
  margin: 0 24rpx 24rpx;
  padding: 36rpx 32rpx;
  background-color: #ffffff;
  border: 1rpx solid #ecf0f5;
  border-radius: 24rpx;
  box-shadow: 0 8rpx 30rpx rgba(31, 41, 55, 0.04);
}

.avatar {
  width: 96rpx;
  height: 96rpx;
  margin-right: 24rpx;
  border-radius: 50%;
  background-color: #eaf0ff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-text {
  font-size: 40rpx;
  font-weight: 600;
  color: #2f6bff;
}

.user-meta {
  flex: 1;
}

.username {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #1e2633;
}

.user-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #8b95a5;
}

.restrict-banner {
  margin: 0 24rpx 24rpx;
  background-color: #fef3f2;
  border: 1rpx solid #fee4e2;
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
}

.restrict-text {
  font-size: 24rpx;
  color: #d92d20;
}

.menu-list {
  margin: 0 24rpx 24rpx;
  background-color: #ffffff;
  border: 1rpx solid #ecf0f5;
  border-radius: 24rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 28rpx;
  border-bottom: 1rpx solid #f2f4f7;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-name {
  flex: 1;
  font-size: 28rpx;
  color: #1e2633;
}

.menu-right {
  display: flex;
  align-items: center;
}

.unread-badge {
  min-width: 34rpx;
  height: 34rpx;
  margin-right: 12rpx;
  background-color: #f04438;
  border-radius: 17rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 8rpx;
}

.unread-text {
  font-size: 20rpx;
  color: #ffffff;
}

.menu-arrow {
  width: 14rpx;
  height: 14rpx;
  margin-right: 6rpx;
  border-top: 3rpx solid #c3cad6;
  border-right: 3rpx solid #c3cad6;
  transform: rotate(45deg);
}

.logout-area {
  padding: 4rpx 24rpx 40rpx;
}

.logout-btn {
  width: 100%;
  height: 92rpx;
  line-height: 92rpx;
  background-color: #ffffff;
  color: #d92d20;
  font-size: 28rpx;
  font-weight: 500;
  border: 1rpx solid #fee4e2;
  border-radius: 16rpx;
}

.logout-btn::after {
  border: none;
}

.logout-btn:active {
  background-color: #fef3f2;
}

.custom-tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #ffffff;
  border-top: 1rpx solid #eef1f5;
  display: flex;
  padding: 14rpx 0;
  padding-bottom: calc(14rpx + env(safe-area-inset-bottom));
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
  font-size: 26rpx;
  color: #98a2b3;
  padding: 6rpx 0;
}

.tab-item.active .tab-text {
  color: #2f6bff;
  font-weight: 600;
}

.tab-dot {
  width: 8rpx;
  height: 8rpx;
  margin-top: 4rpx;
  border-radius: 50%;
  background-color: transparent;
}

.tab-item.active .tab-dot {
  background-color: #2f6bff;
}
</style>
