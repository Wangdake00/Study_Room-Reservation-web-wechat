<template>
  <view class="reservations-page">
    <view class="page-header">
      <text class="page-title">我的预约</text>
    </view>
    
    <view class="tabs">
      <view 
        v-for="(tab, index) in tabs" 
        :key="index"
        :class="['tab', activeTab === index ? 'active' : '']"
        @click="activeTab = index"
      >
        {{ tab }}
      </view>
    </view>
    
    <view class="reservation-list">
      <view 
        v-for="reservation in filteredReservations" 
        :key="reservation.id"
        class="reservation-item"
      >
        <view class="reservation-header">
          <text class="room-name">{{ reservation.roomName }}</text>
          <text :class="['status', getStatusClass(reservation.status)]">
            {{ getStatusText(reservation.status) }}
          </text>
        </view>
        
        <view class="reservation-body">
          <view class="info-row">
            <text class="info-icon">📅</text>
            <text>{{ reservation.date }}</text>
          </view>
          <view class="info-row">
            <text class="info-icon">🕐</text>
            <text>{{ reservation.timeRange }}</text>
          </view>
          <view class="info-row">
            <text class="info-icon">💺</text>
            <text>座位号: {{ reservation.seatNumber }}</text>
          </view>
          <view class="info-row" v-if="reservation.checkinDeadline">
            <text class="info-icon">⏰</text>
            <text>签到截止: {{ formatDeadline(reservation.checkinDeadline) }}</text>
          </view>
        </view>
        
        <view class="action-buttons">
          <button 
            v-if="reservation.status === 'confirmed' && reservation.date === todayStr"
            @click="goScanCheckin"
            class="action-btn checkin"
          >
            扫码签到
          </button>
          <button 
            v-if="reservation.status === 'confirmed'"
            @click="cancelReservation(reservation)"
            class="action-btn cancel"
          >
            取消预约
          </button>
        </view>
      </view>
      
      <view class="empty-state" v-if="filteredReservations.length === 0">
        <text class="empty-icon">📚</text>
        <text class="empty-text">暂无预约记录</text>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '@/api/api.js'

export default {
  name: 'MyReservations',
  data() {
    return {
      activeTab: 0,
      tabs: ['全部', '待签到', '已签到', '已取消', '已违规'],
      tabStatuses: ['', 'confirmed', 'checked_in', 'cancelled', 'violated'],
      reservations: [],
      todayStr: this.getToday()
    }
  },
  onShow() {
    this.todayStr = this.getToday()
    this.loadReservations()
  },
  computed: {
    filteredReservations() {
      const status = this.tabStatuses[this.activeTab]
      if (!status) {
        return this.reservations
      }
      return this.reservations.filter(r => r.status === status)
    }
  },
  methods: {
    getToday() {
      const date = new Date()
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
    },
    async refresh() {
      console.log('刷新我的预约')
      await this.loadReservations()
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
    formatDeadline(dt) {
      if (!dt) return ''
      const s = String(dt)
      if (s.indexOf(' ') > -1) {
        return s.split(' ')[1].substring(0, 5)
      }
      return s.substring(0, 5)
    },
    getStatusClass(status) {
      switch (status) {
        case 'confirmed':
          return 'pending'
        case 'checked_in':
          return 'ongoing'
        case 'cancelled':
          return 'canceled'
        case 'violated':
          return 'violated'
        default:
          return ''
      }
    },
    getStatusText(status) {
      switch (status) {
        case 'confirmed':
          return '待签到'
        case 'checked_in':
          return '已签到'
        case 'cancelled':
          return '已取消'
        case 'violated':
          return '已违规'
        default:
          return status
      }
    },
    goScanCheckin() {
      uni.navigateTo({
        url: '/pages/scan-checkin/scan-checkin'
      })
    },
    cancelReservation(reservation) {
      uni.showModal({
        title: '确认取消',
        content: '确定要取消此预约吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await api.reservation.cancel(reservation.id)
              uni.showToast({ title: '预约已取消', icon: 'success' })
              await this.loadReservations()
            } catch (err) {
              console.error('取消失败:', err)
              uni.showToast({
                title: err?.message || '取消失败',
                icon: 'none'
              })
            }
          }
        }
      })
    }
  }
}
</script>

<style>
.reservations-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 100rpx;
}

.page-header {
  padding: 20rpx;
  background-color: #fff;
}

.page-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.tabs {
  display: flex;
  background-color: #fff;
  border-bottom: 2rpx solid #eee;
}

.tab {
  flex: 1;
  text-align: center;
  padding: 25rpx 0;
  font-size: 26rpx;
  color: #666;
  position: relative;
}

.tab.active {
  color: #4CAF50;
  font-weight: bold;
}

.tab.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60rpx;
  height: 4rpx;
  background-color: #4CAF50;
  border-radius: 2rpx;
}

.reservation-list {
  padding: 20rpx;
}

.reservation-item {
  background-color: #fff;
  border-radius: 12rpx;
  padding: 25rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}

.reservation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding-bottom: 15rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.room-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.status {
  font-size: 24rpx;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
}

.status.pending {
  background-color: #fff3e0;
  color: #ff9800;
}

.status.ongoing {
  background-color: #e3f2fd;
  color: #1976D2;
}

.status.canceled {
  background-color: #fafafa;
  color: #999;
}

.status.violated {
  background-color: #ffebee;
  color: #c62828;
}

.reservation-body {
  margin-bottom: 20rpx;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 10rpx 0;
  font-size: 26rpx;
  color: #666;
}

.info-icon {
  font-size: 28rpx;
}

.action-buttons {
  display: flex;
  gap: 15rpx;
}

.action-btn {
  flex: 1;
  height: 70rpx;
  line-height: 70rpx;
  font-size: 26rpx;
  border-radius: 8rpx;
}

.action-btn.checkin {
  background-color: #4CAF50;
  color: white;
}

.action-btn.cancel {
  background-color: #f5f5f5;
  color: #666;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
}
</style>
