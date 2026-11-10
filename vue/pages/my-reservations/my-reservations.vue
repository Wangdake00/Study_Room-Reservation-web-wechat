<template>
  <view class="reservations-page">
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
            <text class="info-label">日期</text>
            <text class="info-value">{{ reservation.date }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">时段</text>
            <text class="info-value">{{ reservation.timeRange }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">座位</text>
            <text class="info-value">{{ reservation.seatNumber }} 号</text>
          </view>
          <view class="info-row" v-if="reservation.checkinDeadline">
            <text class="info-label">签到截止</text>
            <text class="info-value">{{ formatDeadline(reservation.checkinDeadline) }}</text>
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
          <button 
            v-if="reservation.status === 'checked_in'"
            @click="checkoutReservation(reservation)"
            class="action-btn checkout"
          >
            签退
          </button>
        </view>
      </view>
      
      <view class="empty-state" v-if="filteredReservations.length === 0">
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
      tabs: ['全部', '待签到', '已签到', '已签退', '已取消', '已违规'],
      tabStatuses: ['', 'confirmed', 'checked_in', 'checked_out', 'cancelled', 'violated'],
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
      let timePart = ''
      if (s.indexOf('T') > -1) {
        timePart = s.split('T')[1]
      } else if (s.indexOf(' ') > -1) {
        timePart = s.split(' ')[1]
      } else {
        return s.substring(0, 5)
      }
      return timePart.substring(0, 5)
    },
    getStatusClass(status) {
      switch (status) {
        case 'confirmed':
          return 'pending'
        case 'checked_in':
          return 'ongoing'
        case 'checked_out':
          return 'done'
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
        case 'checked_out':
          return '已签退'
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
    },
    checkoutReservation(reservation) {
      uni.showModal({
        title: '确认签退',
        content: '签退后座位将被释放，确定要签退吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await api.reservation.checkout(reservation.id)
              uni.showToast({ title: '签退成功', icon: 'success' })
              await this.loadReservations()
            } catch (err) {
              console.error('签退失败:', err)
              uni.showToast({
                title: err?.message || '签退失败',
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

<style scoped>
.reservations-page {
  min-height: 100vh;
  background-color: #f6f8fb;
  padding-bottom: 40rpx;
}

.tabs {
  display: flex;
  background-color: #ffffff;
  border-bottom: 1rpx solid #eef1f5;
  padding: 0 8rpx;
}

.tab {
  flex: 1;
  text-align: center;
  padding: 26rpx 0;
  font-size: 24rpx;
  color: #8b95a5;
  position: relative;
}

.tab.active {
  color: #2f6bff;
  font-weight: 600;
}

.tab.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 36rpx;
  height: 6rpx;
  background-color: #2f6bff;
  border-radius: 3rpx;
}

.reservation-list {
  padding: 20rpx;
}

.reservation-item {
  background-color: #ffffff;
  border: 1rpx solid #ecf0f5;
  border-radius: 24rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 8rpx 30rpx rgba(31, 41, 55, 0.04);
}

.reservation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20rpx;
  margin-bottom: 20rpx;
  border-bottom: 1rpx solid #f2f4f7;
}

.room-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1e2633;
}

.status {
  font-size: 22rpx;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
}

.status.pending {
  background-color: #fff6e8;
  color: #d98e2b;
}

.status.ongoing {
  background-color: #eaf0ff;
  color: #2f6bff;
}

.status.done {
  background-color: #ecfdf3;
  color: #12b76a;
}

.status.canceled {
  background-color: #f2f4f7;
  color: #98a2b3;
}

.status.violated {
  background-color: #fef3f2;
  color: #d92d20;
}

.reservation-body {
  margin-bottom: 24rpx;
}

.info-row {
  display: flex;
  align-items: center;
  padding: 7rpx 0;
  font-size: 26rpx;
}

.info-label {
  width: 130rpx;
  font-size: 24rpx;
  color: #8b95a5;
}

.info-value {
  flex: 1;
  color: #1e2633;
}

.action-buttons {
  display: flex;
}

.action-btn {
  flex: 1;
  margin: 0;
  height: 72rpx;
  line-height: 72rpx;
  font-size: 26rpx;
  border-radius: 12rpx;
  border: none;
}

.action-btn::after {
  border: none;
}

.action-btn + .action-btn {
  margin-left: 16rpx;
}

.action-btn.checkin {
  background-color: #2f6bff;
  color: #ffffff;
}

.action-btn.cancel {
  background-color: #ffffff;
  color: #5c6678;
  border: 1rpx solid #e3e9f2;
}

.action-btn.checkout {
  background-color: #12b76a;
  color: #ffffff;
}

.empty-state {
  padding: 120rpx 0;
  text-align: center;
}

.empty-text {
  font-size: 26rpx;
  color: #9aa4b2;
}
</style>
