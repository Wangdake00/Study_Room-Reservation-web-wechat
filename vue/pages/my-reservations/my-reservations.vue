<template>
  <view class="reservations-page">
    <view class="page-header">
      <text class="page-title">我的预约</text>
    </view>
    
    <view class="tabs">
      <view 
        :class="['tab', activeTab === 0 ? 'active' : '']"
        @click="activeTab = 0"
      >
        待签到
      </view>
      <view 
        :class="['tab', activeTab === 1 ? 'active' : '']"
        @click="activeTab = 1"
      >
        进行中
      </view>
      <view 
        :class="['tab', activeTab === 2 ? 'active' : '']"
        @click="activeTab = 2"
      >
        已完成
      </view>
    </view>
    
    <view class="reservation-list">
      <view 
        v-for="(reservation, index) in filteredReservations" 
        :key="index"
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
            <text>{{ reservation.time }}</text>
          </view>
          <view class="info-row">
            <text class="info-icon">💺</text>
            <text>座位号: {{ reservation.seatNumber }}</text>
          </view>
          <view class="info-row" v-if="reservation.checkInTime">
            <text class="info-icon">✅</text>
            <text>签到时间: {{ this.formatDateTime(reservation.checkInTime) }}</text>
          </view>
          <view class="info-row" v-if="reservation.checkOutTime">
            <text class="info-icon">📤</text>
            <text>签退时间: {{ this.formatDateTime(reservation.checkOutTime) }}</text>
          </view>
          <view class="info-row" v-if="reservation.violation">
            <text class="info-icon">⚠️</text>
            <text class="violation-text">违约扣除3积分</text>
          </view>
        </view>
        
        <view class="action-buttons">
          <button 
            v-if="reservation.status === 'confirmed' && !reservation.checkInTime"
            @click="checkIn(reservation)"
            class="action-btn checkin"
          >
            签到
          </button>
          <button 
            v-if="reservation.status === 'checkedin' && !reservation.checkOutTime"
            @click="checkOut(reservation)"
            class="action-btn checkout"
          >
            签退
          </button>
          <button 
            v-if="reservation.status === 'confirmed'"
            @click="cancelReservation(reservation, index)"
            class="action-btn cancel"
          >
            取消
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
      reservations: []
    }
  },
  onShow() {
    this.loadReservations()
  },
  computed: {
    filteredReservations() {
      if (this.activeTab === 0) {
        return this.reservations.filter(r => r.status === 'confirmed')
      } else if (this.activeTab === 1) {
        return this.reservations.filter(r => r.status === 'checkedin')
      } else {
        return this.reservations.filter(r => r.status === 'completed')
      }
    }
  },
  methods: {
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
    formatDateTime(dt) {
      if (!dt) return ''
      return String(dt).substring(11, 16)
    },
    getStatusClass(status) {
      switch (status) {
        case 'confirmed':
          return 'pending'
        case 'checkedin':
          return 'ongoing'
        case 'completed':
          return 'completed'
        case 'cancelled':
        case 'canceled':
          return 'canceled'
        default:
          return ''
      }
    },
    getStatusText(status) {
      switch (status) {
        case 'confirmed':
          return '待签到'
        case 'checkedin':
          return '进行中'
        case 'completed':
          return '已完成'
        case 'cancelled':
        case 'canceled':
          return '已取消'
        default:
          return status
      }
    },
    async checkIn(reservation) {
      try {
        await api.reservation.checkIn(reservation.id)
        uni.showToast({ title: '签到成功', icon: 'success' })
        await this.loadReservations()
      } catch (err) {
        console.error('签到失败:', err)
        uni.showToast({
          title: err?.message || '签到失败',
          icon: 'none'
        })
      }
    },
    async checkOut(reservation) {
      try {
        await api.reservation.checkOut(reservation.id)
        uni.showToast({ title: '签退成功', icon: 'success' })
        await this.loadReservations()
      } catch (err) {
        console.error('签退失败:', err)
        uni.showToast({
          title: err?.message || '签退失败',
          icon: 'none'
        })
      }
    },
    cancelReservation(reservation, index) {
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
  padding: 25rpx;
  font-size: 28rpx;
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

.status.completed {
  background-color: #e8f5e9;
  color: #2e7d32;
}

.status.canceled {
  background-color: #fafafa;
  color: #999;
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

.violation-text {
  color: #f44336;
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

.action-btn.checkout {
  background-color: #2196F3;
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