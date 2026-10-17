<template>
  <view class="book-page">
    <view class="content-wrapper">
      <view class="page-header">
        <text class="page-title">预约座位</text>
        <view class="msg-entry" @click="goNotifications">
          <text class="msg-icon">🔔</text>
          <view v-if="unreadCount > 0" class="msg-badge">
            <text class="msg-badge-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
          </view>
        </view>
      </view>

      <view class="form-section">
        <view class="form-item">
          <text class="label">选择自习室</text>
          <picker mode="selector" :range="rooms" range-key="name" @change="onRoomChange">
            <view class="picker">
              {{ selectedRoom.name || '请选择自习室' }}
            </view>
          </picker>
        </view>

        <view class="form-item">
          <text class="label">预约日期</text>
          <picker mode="date" :start="today" :end="maxDate" @change="onDateChange">
            <view class="picker">
              {{ selectedDate || '请选择日期' }}
            </view>
          </picker>
        </view>

        <view class="form-item">
          <text class="label">选择时段</text>
          <view class="time-slots">
            <view v-for="slot in timeSlots" :key="slot.id"
              :class="['time-slot', slot.available ? 'available' : 'booked', slot.id === selectedSlotId ? 'selected' : '']"
              @click="selectSlot(slot)">
              {{ slot.slotName }} {{ formatTime(slot.startTime) }}-{{ formatTime(slot.endTime) }}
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
      </view>
      <view class="tab-item" @click="switchToUser">
        <text class="tab-text">我的</text>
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
    // 根据所选日期刷新时段可选状态：仅"今天"已结束或临近结束（30分钟内）的时段不可选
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
      if (!slot.available) return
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

<style>
.book-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.content-wrapper {
  flex: 1;
  padding: 20rpx;
  padding-bottom: 140rpx;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.page-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.msg-entry {
  position: relative;
  padding: 10rpx;
}

.msg-icon {
  font-size: 40rpx;
}

.msg-badge {
  position: absolute;
  top: 0;
  right: 0;
  min-width: 30rpx;
  height: 30rpx;
  background-color: #f44336;
  border-radius: 15rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6rpx;
}

.msg-badge-text {
  font-size: 20rpx;
  color: #fff;
}

.form-section {
  background-color: #fff;
  border-radius: 12rpx;
  padding: 25rpx;
  margin-bottom: 20rpx;
}

.form-item {
  margin-bottom: 30rpx;
}

.form-item:last-child {
  margin-bottom: 0;
}

.label {
  display: block;
  margin-bottom: 15rpx;
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.picker {
  border: 2rpx solid #eee;
  padding: 20rpx;
  border-radius: 8rpx;
  font-size: 28rpx;
  color: #333;
}

.time-slots {
  display: flex;
  flex-wrap: wrap;
  gap: 15rpx;
}

.time-slot {
  padding: 15rpx 25rpx;
  border-radius: 8rpx;
  font-size: 26rpx;
  border: 2rpx solid transparent;
}

.time-slot.available {
  background-color: #e8f5e9;
  color: #2e7d32;
  border-color: #c8e6c9;
}

.time-slot.booked {
  background-color: #ffebee;
  color: #c62828;
  opacity: 0.6;
}

.time-slot.selected {
  background-color: #2196F3;
  color: white;
  border-color: #1976D2;
}

.slot-empty {
  font-size: 26rpx;
  color: #999;
  padding: 10rpx 0;
}

.seat-placeholder {
  font-size: 26rpx;
  color: #999;
  padding: 20rpx 0;
}

.submit-btn {
  background-color: #4CAF50;
  color: white;
  font-size: 32rpx;
  height: 90rpx;
  line-height: 90rpx;
  border-radius: 12rpx;
}

.submit-btn:disabled {
  background-color: #ccc;
}

.custom-tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: white;
  display: flex;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.1);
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
