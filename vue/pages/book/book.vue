<template>
  <view class="book-page">
    <view class="content-wrapper">
      <view class="page-header">
        <view class="greeting">
          <text class="greeting-title">找到你的座位</text>
          <text class="greeting-sub">选择自习室、日期与时段</text>
        </view>
        <view class="header-actions">
          <view class="scan-entry" @click="goScan">
            <view class="scan-icon"></view>
          </view>
          <view class="msg-entry" @click="goNotifications">
            <view class="bell-icon"></view>
            <view v-if="unreadCount > 0" class="msg-badge">
              <text class="msg-badge-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="form-section">
        <view class="form-item">
          <text class="label">选择自习室</text>
          <picker mode="selector" :range="rooms" range-key="name" @change="onRoomChange">
            <view :class="['picker', selectedRoom.name ? 'has-value' : '']">
              <text class="picker-text">{{ selectedRoom.name || '请选择自习室' }}</text>
              <view class="picker-chevron"></view>
            </view>
          </picker>
        </view>

        <view class="form-item">
          <text class="label">预约日期</text>
          <picker mode="date" :start="today" :end="maxDate" @change="onDateChange">
            <view :class="['picker', selectedDate ? 'has-value' : '']">
              <text class="picker-text">{{ selectedDate || '请选择日期' }}</text>
              <view class="picker-chevron"></view>
            </view>
          </picker>
        </view>

        <view class="form-item">
          <text class="label">选择时段</text>
          <view class="time-slots">
            <view v-for="slot in timeSlots" :key="slot.id"
              :class="['time-slot', slot.available ? 'available' : 'booked', slot.id === selectedSlotId ? 'selected' : '']"
              @click="selectSlot(slot)">
              {{ formatTime(slot.startTime) }}-{{ formatTime(slot.endTime) }}
            </view>
          </view>
          <view v-if="timeSlots.length === 0" class="slot-empty">
            <text>暂无可预约时段</text>
          </view>
        </view>

        <view class="form-item">
          <text class="label">选择座位</text>
          <seat-grid v-if="selectedRoom.id && selectedDate && selectedSlotId" :key="bookedSeats.join(',')"
            :room-name="selectedRoom.name" :date="selectedDate" :booked-seats="bookedSeats" @select="onSeatSelect"
            ref="seatGrid" />
          <view v-else class="seat-placeholder">
            <text>请先选择自习室、日期和时段</text>
          </view>
        </view>
      </view>

      <button form-type="submit" class="submit-btn" :disabled="!canSubmit" @click="submitForm">
        提交预约
      </button>
    </view>

    <view class="custom-tab-bar">
      <view class="tab-item active" @click="switchToBook">
        <text class="tab-text">预约座位</text>
        <view class="tab-dot"></view>
      </view>
      <view class="tab-item" @click="switchToUser">
        <text class="tab-text">我的</text>
        <view class="tab-dot"></view>
      </view>
    </view>
  </view>
</template>

<script>
import SeatGrid from '@/components/SeatGrid.vue'
import { api } from '@/api/api.js'

export default {
  name: 'Book',
  components: {
    SeatGrid
  },
  data() {
    return {
      rooms: [],
      selectedRoom: {},
      selectedDate: '',
      today: this.getToday(),
      maxDate: this.getMaxDate(),
      timeSlots: [],
      selectedSlotId: null,
      selectedSeat: null,
      bookedSeats: [],
      allReservations: [],
      unreadCount: 0
    }
  },
  computed: {
    canSubmit() {
      return !!(this.selectedRoom.id && this.selectedDate && this.selectedSlotId && this.selectedSeat)
    }
  },
  onLoad() {
    this.loadRooms()
    this.loadSlots()
    this.loadUnreadCount()
  },
  onShow() {
    this.loadUnreadCount()
  },
  mounted() {
    this.loadRooms()
    this.loadSlots()
    this.loadUnreadCount()
  },
  methods: {
    goNotifications() {
      uni.navigateTo({
        url: '/pages/notifications/notifications'
      })
    },
    goScan() {
      uni.navigateTo({
        url: '/pages/scan-checkin/scan-checkin'
      })
    },
    async loadRooms() {
      try {
        const res = await api.room.list()
        // 后端 Room 的 id 为数字主键，前端统一使用房间编号 roomId 作为 id
        this.rooms = (res || []).map(r => ({
          id: r.roomId,
          name: r.name,
          totalSeats: r.totalSeats,
          description: r.description
        }))
      } catch (err) {
        console.error('获取自习室列表失败:', err)
        uni.showToast({ title: '获取自习室列表失败', icon: 'none' })
      }
    },
    loadUnreadCount() {
      api.notification.unreadCount().then(count => {
        this.unreadCount = Number(count) || 0
      }).catch(() => {
        this.unreadCount = 0
      })
    },
    switchToBook() {
    },
    switchToUser() {
      uni.redirectTo({
        url: '/pages/user/user'
      })
    },
    getToday() {
      const date = new Date()
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
    },
    getMaxDate() {
      const date = new Date()
      date.setDate(date.getDate() + 7)
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
    },
    formatTime(t) {
      if (!t) return ''
      return String(t).substring(0, 5)
    },
    onRoomChange(e) {
      this.selectedRoom = this.rooms[e.detail.value]
      this.resetSeatSelection()
      this.loadBookedSeats()
    },
    onDateChange(e) {
      this.selectedDate = e.detail.value
      this.selectedSlotId = null
      this.resetSeatSelection()
      this.refreshSlotAvailability()
      this.loadBookedSeats()
    },
    resetSeatSelection() {
      this.selectedSeat = null
      if (this.$refs.seatGrid) {
        this.$refs.seatGrid.resetSelection()
      }
    },
    async loadSlots() {
      try {
        const res = await api.slot.getEnabled()
        this.timeSlots = (res || [])
          .filter(s => s.enabled !== false)
          .map(s => ({ ...s, available: true }))
        this.refreshSlotAvailability()
      } catch (err) {
        console.error('获取时段失败:', err)
        this.timeSlots = []
        uni.showToast({
          title: '获取可预约时段失败',
          icon: 'none'
        })
      }
    },
    // 根据所选日期刷新时段可选状态：今天已结束或临近结束（30分钟内）的时段置灰
    refreshSlotAvailability() {
      if (!this.selectedDate) {
        this.timeSlots.forEach(slot => { slot.available = true })
        return
      }
      const now = new Date()
      const selected = new Date(this.selectedDate)
      const isToday = selected.toDateString() === now.toDateString()

      this.timeSlots.forEach(slot => {
        if (!isToday) {
          slot.available = true
          return
        }
        const endParts = this.formatTime(slot.endTime).split(':')
        const slotEndMinutes = parseInt(endParts[0]) * 60 + parseInt(endParts[1])
        slot.available = (slotEndMinutes - (now.getHours() * 60 + now.getMinutes())) > 30
      })
    },
    selectSlot(slot) {
      if (!slot.available) {
        uni.showToast({
          title: '该时段已结束或即将结束，无法预约',
          icon: 'none',
          duration: 2000
        })
        return
      }
      if (this.selectedSlotId === slot.id) return

      this.selectedSlotId = slot.id
      this.resetSeatSelection()
      this.updateBookedSeats()
    },
    async loadBookedSeats() {
      if (!this.selectedRoom.id || !this.selectedDate) {
        this.allReservations = []
        this.bookedSeats = []
        return
      }

      try {
        const res = await api.reservation.getActiveReservations(this.selectedRoom.id, this.selectedDate)
        this.allReservations = res || []
      } catch (err) {
        console.error('获取预约列表失败', err)
        this.allReservations = []
      }
      this.updateBookedSeats()
    },
    updateBookedSeats() {
      if (!this.selectedSlotId) {
        this.bookedSeats = []
        return
      }

      this.bookedSeats = this.allReservations
        .filter(r => r.slotId === this.selectedSlotId)
        .map(r => parseInt(r.seatNumber))
        .filter(n => !isNaN(n))
    },
    onSeatSelect(seat) {
      this.selectedSeat = seat
    },
    submitForm() {
      if (!this.canSubmit) return

      const reservationData = {
        roomId: this.selectedRoom.id,
        seatId: this.selectedSeat.number,
        slotId: this.selectedSlotId,
        date: this.selectedDate
      }

      console.log('提交预约数据:', reservationData)

      api.reservation.create(reservationData).then(() => {
        console.log('预约响应成功')
        uni.showToast({
          title: '预约成功',
          icon: 'success'
        })
        this.loadBookedSeats()
        this.resetSeatSelection()
      }).catch((err) => {
        console.error('预约失败，详细错误:', err)
        uni.showToast({
          title: err?.message || '预约失败',
          icon: 'none',
          duration: 3000
        })
      })
    }
  }
}
</script>

<style scoped>
.book-page {
  min-height: 100vh;
  background-color: #f6f8fb;
  display: flex;
  flex-direction: column;
}

.content-wrapper {
  flex: 1;
  padding: 24rpx;
  padding-bottom: 160rpx;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin: 8rpx 4rpx 28rpx;
}

.greeting-title {
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  color: #1e2633;
  letter-spacing: 1rpx;
}

.greeting-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #8b95a5;
}

.msg-entry {
  position: relative;
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background-color: #ffffff;
  border: 1rpx solid #ecf0f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-actions {
  display: flex;
  align-items: center;
}

.scan-entry {
  width: 72rpx;
  height: 72rpx;
  margin-right: 16rpx;
  border-radius: 50%;
  background-color: #ffffff;
  border: 1rpx solid #ecf0f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.scan-icon {
  width: 34rpx;
  height: 34rpx;
  background-image: url("data:image/svg+xml,%3Csvg%20xmlns='http://www.w3.org/2000/svg'%20viewBox='0%200%2024%2024'%20fill='none'%20stroke='%2355627a'%20stroke-width='1.8'%20stroke-linecap='round'%20stroke-linejoin='round'%3E%3Cpath%20d='M3%207V5a2%202%200%200%201%202-2h2'/%3E%3Cpath%20d='M17%203h2a2%202%200%200%201%202%202v2'/%3E%3Cpath%20d='M21%2017v2a2%202%200%200%201-2%202h-2'/%3E%3Cpath%20d='M7%2021H5a2%202%200%200%201-2-2v-2'/%3E%3Cpath%20d='M7%2012h10'/%3E%3C/svg%3E");
  background-size: 100% 100%;
  background-repeat: no-repeat;
  background-position: center;
}

.bell-icon {
  width: 34rpx;
  height: 34rpx;
  background-image: url("data:image/svg+xml,%3Csvg%20xmlns='http://www.w3.org/2000/svg'%20viewBox='0%200%2024%2024'%20fill='none'%20stroke='%2355627a'%20stroke-width='1.8'%20stroke-linecap='round'%20stroke-linejoin='round'%3E%3Cpath%20d='M18%208A6%206%200%200%200%206%208c0%207-3%209-3%209h18s-3-2-3-9'/%3E%3Cpath%20d='M13.73%2021a2%202%200%200%201-3.46%200'/%3E%3C/svg%3E");
  background-size: 100% 100%;
  background-repeat: no-repeat;
  background-position: center;
}

.msg-badge {
  position: absolute;
  top: -4rpx;
  right: -4rpx;
  min-width: 28rpx;
  height: 28rpx;
  background-color: #f04438;
  border: 2rpx solid #ffffff;
  border-radius: 14rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6rpx;
}

.msg-badge-text {
  font-size: 20rpx;
  color: #ffffff;
}

.form-section {
  background-color: #ffffff;
  border: 1rpx solid #ecf0f5;
  border-radius: 24rpx;
  padding: 36rpx 32rpx 20rpx;
  box-shadow: 0 8rpx 30rpx rgba(31, 41, 55, 0.04);
}

.form-item {
  margin-bottom: 36rpx;
}

.form-item:last-child {
  margin-bottom: 0;
}

.label {
  display: block;
  margin-bottom: 14rpx;
  font-size: 24rpx;
  color: #5c6678;
  font-weight: 500;
}

.picker {
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-sizing: border-box;
  height: 88rpx;
  padding: 0 26rpx;
  background-color: #f5f7fa;
  border: 2rpx solid transparent;
  border-radius: 14rpx;
}

.picker-text {
  font-size: 28rpx;
  color: #a9b1bf;
}

.picker.has-value .picker-text {
  color: #1e2633;
}

.picker-chevron {
  width: 14rpx;
  height: 14rpx;
  border-right: 3rpx solid #a9b1bf;
  border-bottom: 3rpx solid #a9b1bf;
  transform: rotate(45deg);
  margin-top: -6rpx;
}

.time-slots {
  display: flex;
  flex-wrap: wrap;
  margin: -8rpx;
}

.time-slot {
  margin: 8rpx;
  padding: 16rpx 24rpx;
  border-radius: 12rpx;
  font-size: 24rpx;
  background-color: #ffffff;
  border: 2rpx solid #e3e9f2;
  color: #4a5568;
}

.time-slot.available {
  background-color: #ffffff;
  color: #4a5568;
  border-color: #e3e9f2;
}

.time-slot.booked {
  background-color: #f2f4f7;
  color: #b0b8c4;
  border-color: transparent;
}

.time-slot.selected {
  background-color: #2f6bff;
  color: #ffffff;
  border-color: #2f6bff;
  box-shadow: 0 6rpx 16rpx rgba(47, 107, 255, 0.22);
}

.slot-empty {
  font-size: 24rpx;
  color: #9aa4b2;
  padding: 12rpx 0;
}

.seat-placeholder {
  padding: 40rpx 20rpx;
  text-align: center;
  font-size: 24rpx;
  color: #9aa4b2;
  background-color: #f8fafd;
  border: 2rpx dashed #dde5f0;
  border-radius: 16rpx;
}

.submit-btn {
  margin-top: 28rpx;
  height: 92rpx;
  line-height: 92rpx;
  background-color: #2f6bff;
  color: #ffffff;
  font-size: 30rpx;
  font-weight: 600;
  letter-spacing: 4rpx;
  border: none;
  border-radius: 14rpx;
}

.submit-btn::after {
  border: none;
}

.submit-btn:disabled {
  background-color: #c9d4e8;
  color: #ffffff;
  opacity: 1;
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
