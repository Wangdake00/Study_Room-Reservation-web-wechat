<template>
  <view class="user-page">
    <view class="content-wrapper">
      <view class="user-header">
        <view class="avatar">
          <text class="avatar-text">用</text>
        </view>
        <text class="username">{{ username }}</text>
        <view class="points-card">
          <text class="points-label">当前积分</text>
          <text class="points-value">{{ points }}</text>
        </view>
        <button class="view-points-detail-btn" @click="viewPointsDetail">查看积分明细</button>
        <button v-if="!todayChecked" class="daily-checkin-btn" @click="doDailyCheckIn">每日签到 (+2分)</button>
        <text v-else class="checked-text">今日已签到</text>
      </view>
      
      <view class="section-title">我的预约</view>
      
      <view class="tabs">
        <view 
          v-for="(tab, idx) in tabs" 
          :key="idx" 
          :class="['tab', activeTab === idx ? 'active' : '']"
          @click="activeTab = idx"
        >
          {{ tab }}
        </view>
      </view>
      
      <view class="reservations-list">
        <view v-if="filteredReservations.length === 0" class="empty">
          <text>暂无预约记录</text>
        </view>
        
        <view v-for="r in filteredReservations" :key="r.id" class="reservation-card">
          <view class="card-header">
            <text class="room-name">{{ r.roomName }}</text>
            <view :class="['status-tag', getStatusClass(r.status)]">
              {{ getStatusText(r.status) }}
            </view>
          </view>
          <view class="card-body">
            <text class="info">座位号: {{ r.seatNumber }}</text>
            <text class="info">日期: {{ r.date }}</text>
            <text class="info">时间段: {{ formatTimeText(r.time) }}</text>
            <view v-if="r.violation" class="violation-tag">违规记录</view>
          </view>
          <view class="card-actions">
            <button v-if="r.status === 'confirmed'" type="primary" size="mini" @click="checkIn(r)">签到</button>
            <button v-if="r.status === 'checkedin' || r.status === 'checkedIn'" type="warning" size="mini" @click="checkOut(r)">签退</button>
            <button v-if="r.status === 'confirmed'" type="default" size="mini" @click="cancel(r)">取消</button>
          </view>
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
      username: '用户',
      tabs: ['待签到', '进行中', '历史记录'],
      activeTab: 0,
      reservations: [],
      points: 10,
      todayChecked: false
    }
  },
  async onShow() {
    this.username = uni.getStorageSync('username') || '用户'
    await api.reservation.processExpired().catch(() => {})
    await this.loadPoints()
    await this.loadTodayCheckStatus()
    await this.loadReservations()
  },
  methods: {
    switchToBook() {
      uni.redirectTo({
        url: '/pages/index/index'
      })
    },
    switchToUser() {
    },
    viewPointsDetail() {
      uni.navigateTo({
        url: '/pages/points-detail/points-detail'
      })
    },
    async refresh() {
      console.log('刷新用户中心')
      await this.loadPoints()
      await this.loadTodayCheckStatus()
      await this.loadReservations()
    },
    async loadPoints() {
      try {
        this.points = await api.user.getPoints()
      } catch (err) {
        console.error('加载积分失败:', err)
      }
    },
    async loadTodayCheckStatus() {
      try {
        this.todayChecked = await api.user.isTodayCheckedIn()
      } catch (err) {
        console.error('加载签到状态失败:', err)
      }
    },
    async doDailyCheckIn() {
      try {
        const newPoints = await api.user.checkIn()
        this.points = newPoints
        this.todayChecked = true
        uni.showToast({ title: '签到成功！获得2积分', icon: 'success' })
      } catch (e) {
        uni.showToast({ title: e.message, icon: 'none' })
      }
    },
    async loadReservations() {
      try {
        const res = await api.reservation.list()
        console.log('加载预约列表:', res)
        this.reservations = res || []
      } catch (err) {
        console.error('加载预约列表失败:', err)
        this.reservations = []
      }
    },
    getStatusText(s) {
      const map = {
        'confirmed': '待签到',
        'checkedin': '进行中',
        'checkedIn': '进行中',
        'completed': '已完成',
        'cancelled': '已取消'
      }
      return map[s] || s
    },
    getStatusClass(s) {
      const map = {
        'confirmed': 'confirmed',
        'checkedin': 'checkedin',
        'checkedIn': 'checkedin',
        'completed': 'completed',
        'cancelled': 'cancelled'
      }
      return map[s] || ''
    },
    formatTimeText(times) {
      if (!times) return ''
      if (Array.isArray(times)) return times.join(', ')
      return String(times)
    },
    async checkIn(r) {
      try {
        await api.reservation.checkIn(r.id)
        uni.showToast({ title: '签到成功，+2积分', icon: 'success' })
        await this.loadPoints()
        await this.loadReservations()
      } catch (e) {
        uni.showToast({ title: e.message, icon: 'none' })
      }
    },
    async checkOut(r) {
      try {
        await api.reservation.checkOut(r.id)
        uni.showToast({ title: '签退成功', icon: 'success' })
        await this.loadReservations()
      } catch (e) {
        uni.showToast({ title: e.message, icon: 'none' })
      }
    },
    async cancel(r) {
      uni.showModal({
        title: '提示',
        content: '确定取消预约吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await api.reservation.cancel(r.id)
              uni.showToast({ title: '已取消', icon: 'success' })
              await this.loadReservations()
            } catch (e) {
              uni.showToast({ title: e.message, icon: 'none' })
            }
          }
        }
      })
    },
    handleLogout() {
      uni.showModal({
        title: '提示',
        content: '确定退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            uni.removeStorageSync('token')
            uni.removeStorageSync('username')
            uni.reLaunch({
              url: '/pages/login/login'
            })
          }
        }
      })
    }
  },
  computed: {
    filteredReservations() {
      console.log('筛选前所有预约:', this.reservations)
      if (this.activeTab === 0) {
        const result = this.reservations.filter(r => r.status === 'confirmed')
        console.log('待签到筛选结果:', result)
        return result
      } else if (this.activeTab === 1) {
        const result = this.reservations.filter(r => r.status === 'checkedin' || r.status === 'checkedIn')
        console.log('进行中筛选结果:', result)
        return result
      } else {
        const result = this.reservations.filter(r => r.status === 'completed' || r.status === 'cancelled')
        console.log('历史记录筛选结果:', result)
        return result
      }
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
  padding: 60rpx 40rpx 80rpx;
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
  font-size: 32rpx;
  color: white;
  font-weight: 500;
  margin-bottom: 20rpx;
}

.points-card {
  background-color: rgba(255, 255, 255, 0.25);
  padding: 25rpx 50rpx;
  border-radius: 50rpx;
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 20rpx;
}

.points-label {
  font-size: 28rpx;
  color: white;
}

.points-value {
  font-size: 48rpx;
  font-weight: bold;
  color: #FFD700;
}

.daily-checkin-btn {
  background-color: #FF9800;
  color: white;
  border-radius: 50rpx;
  font-size: 28rpx;
  border: none;
}

.checked-text {
  color: rgba(255, 255, 255, 0.8);
  font-size: 26rpx;
}

.view-points-detail-btn {
  background-color: rgba(255, 255, 255, 0.3);
  color: white;
  border-radius: 50rpx;
  font-size: 26rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.5);
  margin-top: 10rpx;
}

.violation-tag {
  display: inline-block;
  background-color: #ffebee;
  color: #c62828;
  padding: 6rpx 12rpx;
  border-radius: 4rpx;
  font-size: 22rpx;
  margin-top: 10rpx;
}

.section-title {
  padding: 30rpx 30rpx 10rpx;
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.tabs {
  display: flex;
  background-color: #fff;
  margin: 0 20rpx;
  border-radius: 12rpx;
  overflow: hidden;
}

.tab {
  flex: 1;
  text-align: center;
  padding: 25rpx 0;
  font-size: 28rpx;
  color: #666;
  border-bottom: 3rpx solid transparent;
}

.tab.active {
  color: #4CAF50;
  border-bottom-color: #4CAF50;
  font-weight: 500;
}

.reservations-list {
  padding: 20rpx;
}

.empty {
  text-align: center;
  padding: 80rpx 0;
  color: #999;
}

.reservation-card {
  background-color: white;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
  padding: 25rpx;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15rpx;
}

.room-name {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.status-tag {
  padding: 8rpx 20rpx;
  border-radius: 6rpx;
  font-size: 24rpx;
}

.status-tag.confirmed {
  background-color: #e8f5e9;
  color: #2e7d32;
}
.status-tag.checkedin {
  background-color: #e3f2fd;
  color: #1565c0;
}
.status-tag.completed {
  background-color: #f5f5f5;
  color: #666;
}
.status-tag.cancelled {
  background-color: #ffebee;
  color: #c62828;
}

.card-body {
  margin-bottom: 20rpx;
}

.info {
  display: block;
  font-size: 26rpx;
  color: #666;
  margin-bottom: 8rpx;
}

.card-actions {
  display: flex;
  gap: 15rpx;
  justify-content: flex-end;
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
