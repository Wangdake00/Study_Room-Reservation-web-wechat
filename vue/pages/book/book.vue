<template>
  <view class="book-page">
    <view class="content-wrapper">
      <view class="page-header">
        <text class="page-title">预约座位</text>
      </view>
      
      <view class="form-section">
        <view class="form-item">
          <text class="label">选择自习室</text>
          <picker 
            mode="selector" 
            :range="rooms" 
            range-key="name"
            @change="onRoomChange"
          >
            <view class="picker">
              {{ selectedRoom.name || '请选择自习室' }}
            </view>
          </picker>
        </view>
        
        <view class="form-item">
          <text class="label">预约日期</text>
          <picker 
            mode="date" 
            :start="today" 
            :end="maxDate"
            @change="onDateChange"
          >
            <view class="picker">
              {{ selectedDate || '请选择日期' }}
            </view>
          </picker>
        </view>
        
        <view class="form-item">
          <text class="label">选择时间段</text>
          <view class="time-slots">
            <view 
              v-for="(slot, index) in timeSlots" 
              :key="index"
              :class="['time-slot', slot.available ? 'available' : 'booked', slot.selected ? 'selected' : '']"
              @click="selectTimeSlot(index)"
            >
              {{ slot.label }} {{ slot.start }}-{{ slot.end }}
            </view>
          </view>
        </view>
        
        <view class="form-item">
          <text class="label">选择座位</text>
          <seat-grid 
            v-if="selectedRoom.id && selectedDate"
            :key="bookedSeats.join(',')"
            :room-name="selectedRoom.name"
            :date="selectedDate"
            :booked-seats="bookedSeats"
            @select="onSeatSelect"
            ref="seatGrid"
          />
        </view>
      </view>
      
      <view class="user-info" v-if="userInfo">
        <view class="info-row">
          <text class="info-label">当前积分:</text>
          <text class="info-value" :class="{ 'negative': userInfo.points < 0 }">
            {{ userInfo.points }} 分
          </text>
        </view>
        <view class="info-row" v-if="userInfo.points < 0">
          <text class="warning">积分不足，无法预约！</text>
        </view>
      </view>
      
      <button 
        form-type="submit" 
        class="submit-btn"
        :disabled="!canSubmit"
        @click="submitForm"
      >
        提交预约
      </button>
    </view>
    
    <view class="custom-tab-bar">
      <view 
        class="tab-item active"
        @click="switchToBook"
      >
        <text class="tab-text">预约座位</text>
      </view>
      <view 
        class="tab-item"
        @click="switchToUser"
      >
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
      rooms: [
        { id: 'roomA', name: '自习室A', totalSeats: 40 },
        { id: 'roomB', name: '自习室B', totalSeats: 40 }
      ],
      selectedRoom: {},
      selectedDate: '',
      today: this.getToday(),
      maxDate: this.getMaxDate(),
      timeSlots: [],
      selectedSeat: null,
      bookedSeats: [],
      allReservations: [],
      userInfo: {
        points: 10
      }
    }
  },
  computed: {
    canSubmit() {
      return this.selectedRoom.id && 
             this.selectedDate && 
             this.selectedSeat && 
             this.userInfo.points >= 0 &&
             this.timeSlots.some(slot => slot.selected)
    }
  },
  onLoad() {
    this.loadUserInfo()
    this.initTimeSlots()
  },
  methods: {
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
    onRoomChange(e) {
      this.selectedRoom = this.rooms[e.detail.value]
      this.updateTimeSlots()
    },
    onDateChange(e) {
      this.selectedDate = e.detail.value
      this.updateTimeSlots()
    },
    initTimeSlots() {
      this.timeSlots = [
        { start: '08:00', end: '12:00', available: true, selected: false, label: '上午' },
        { start: '13:00', end: '17:00', available: true, selected: false, label: '下午' },
        { start: '18:00', end: '22:00', available: true, selected: false, label: '晚上' }
      ]
    },
    updateTimeSlots() {
      if (!this.selectedRoom.id || !this.selectedDate) return
      
      this.initTimeSlots()
      this.filterPastTimeSlots()
      this.loadBookedSeats()
    },
    filterPastTimeSlots() {
      const now = new Date()
      const selected = new Date(this.selectedDate)
      const isToday = selected.toDateString() === now.toDateString()
      
      if (!isToday) return
      
      const currentHour = now.getHours()
      this.timeSlots.forEach(slot => {
        const slotStartHour = parseInt(slot.start.split(':')[0])
        if (slotStartHour < currentHour) {
          slot.available = false
        }
      })
    },
    async loadBookedSeats() {
      try {
        const res = await api.reservation.getActiveReservations(this.selectedRoom.id, this.selectedDate)
        this.allReservations = res || []
        this.updateBookedSeatsBySelectedSlots()
      } catch (err) {
        console.error('获取预约列表失败', err)
        this.allReservations = []
        this.bookedSeats = []
      }
    },
    isTimeSlotConflict(slot, reservationTimeRanges) {
      const slotStart = parseInt(slot.start.split(':')[0])
      const slotEnd = parseInt(slot.end.split(':')[0])
      
      for (let range of reservationTimeRanges) {
        const t = range.split('-')
        if (t.length < 2) continue
        const rStart = parseInt(t[0].split(':')[0])
        const rEnd = parseInt(t[1].split(':')[0])
        if (!(slotEnd <= rStart || slotStart >= rEnd)) {
          return true
        }
      }
      return false
    },
    updateBookedSeatsBySelectedSlots() {
      const selectedSlots = this.timeSlots.filter(s => s.selected)
      if (selectedSlots.length === 0) {
        this.bookedSeats = []
        return
      }
      
      console.log('所有预约列表:', this.allReservations)
      const occupied = new Set()
      this.allReservations.forEach(r => {
        const rawTimeStr = r.time || ''
        const times = rawTimeStr.split(',')
        console.log('预约 seatNumber=' + r.seatNumber + ' 时间段=' + rawTimeStr)
        for (let slot of selectedSlots) {
          if (this.isTimeSlotConflict(slot, times.map(t => t.trim()))) {
            console.log('  -> 与选中时段 ' + slot.label + ' ' + slot.start + '-' + slot.end + ' 冲突!')
            occupied.add(parseInt(r.seatNumber))
            break
          }
        }
      })
      this.bookedSeats = Array.from(occupied)
      console.log('当前选中时段被占用的座位:', this.bookedSeats)
    },
    selectTimeSlot(index) {
      if (!this.timeSlots[index].available) return
      
      const wasSelected = this.timeSlots[index].selected
      this.timeSlots.forEach((slot, i) => {
        slot.selected = i === index && !wasSelected
      })
      
      this.updateBookedSeatsBySelectedSlots()
    },
    onSeatSelect(seat) {
      this.selectedSeat = seat
    },
    loadUserInfo() {
      api.user.getInfo().then(res => {
        if (res) {
          this.userInfo = res
        }
      }).catch(() => {
        this.userInfo = { points: 10 }
      })
    },
    submitForm() {
      if (!this.canSubmit) return
      
      if (this.userInfo.points < 0) {
        uni.showToast({
          title: '积分不足，无法预约',
          icon: 'none'
        })
        return
      }
      
      const selectedTimes = this.timeSlots.filter(slot => slot.selected).map(slot => `${slot.start}-${slot.end}`)
      
      const reservationData = {
        roomId: this.selectedRoom.id,
        roomName: this.selectedRoom.name,
        date: this.selectedDate,
        times: selectedTimes,
        seatNumber: String(this.selectedSeat.number),
        seatId: null
      }
      
      console.log('提交预约数据:', reservationData)
      
      api.reservation.create(reservationData).then(async (res) => {
        console.log('预约响应成功:', res)
        uni.showToast({
          title: '预约成功',
          icon: 'success'
        })
        await new Promise(r => setTimeout(r, 500))
        if (this.selectedRoom.id && this.selectedDate) {
          await this.loadBookedSeats()
        }
        this.resetForm()
      }).catch((err) => {
        console.error('预约失败，详细错误:', err)
        uni.showToast({
          title: err?.message || err?.msg || '预约失败',
          icon: 'none',
          duration: 3000
        })
      })
    },
    resetForm() {
      this.timeSlots.forEach(s => s.selected = false)
      this.updateBookedSeatsBySelectedSlots()
      this.selectedRoom = {}
      this.selectedDate = ''
      this.timeSlots = []
      this.selectedSeat = null
      if (this.$refs.seatGrid) {
        this.$refs.seatGrid.resetSelection()
      }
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
  margin-bottom: 30rpx;
}

.page-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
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

.user-info {
  background-color: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10rpx;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-label {
  font-size: 28rpx;
  color: #666;
}

.info-value {
  font-size: 32rpx;
  font-weight: bold;
  color: #4CAF50;
}

.info-value.negative {
  color: #f44336;
}

.warning {
  font-size: 26rpx;
  color: #f44336;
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