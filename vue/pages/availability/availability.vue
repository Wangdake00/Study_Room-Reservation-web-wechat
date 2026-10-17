<template>
  <view class="availability-page">
    <view class="page-header">
      <text class="page-title">座位状态</text>
    </view>

    <view class="date-selector">
      <view class="date-tabs">
        <view v-for="(day, index) in weekDays" :key="index"
          :class="['date-tab', selectedDateIndex === index ? 'active' : '']" @click="selectDate(index)">
          <text class="day-name">{{ day.name }}</text>
          <text class="day-date">{{ day.date }}</text>
        </view>
      </view>
    </view>

    <view class="room-selector">
      <picker mode="selector" :range="rooms" range-key="name" @change="onRoomChange">
        <view class="picker">
          {{ selectedRoom.name || '请选择自习室' }}
        </view>
      </picker>
    </view>

    <view class="slot-selector">
      <text class="slot-label">时段</text>
      <view class="slot-chips">
        <view v-for="slot in timeSlots" :key="slot.id"
          :class="['slot-chip', selectedSlotId === slot.id ? 'active' : '']" @click="selectSlot(slot)">
          {{ slot.slotName }} {{ formatTime(slot.startTime) }}-{{ formatTime(slot.endTime) }}
        </view>
      </view>
      <view v-if="timeSlots.length === 0" class="slot-empty">
        <text>暂无可预约时段</text>
      </view>
    </view>

    <view class="section">
      <text class="section-title">座位状态图</text>
      <view class="room-layout">
        <view class="top-area">
          <view class="toilet-area">
            <view class="toilet-icon">🚻</view>
            <text class="area-label">卫生间</text>
          </view>
          <view class="water-area">
            <view class="water-icon">🚰</view>
            <text class="area-label">饮水机</text>
          </view>
        </view>

        <view class="tables-area">
          <view v-for="(table, tableIndex) in tables" :key="tableIndex" class="table-group">
            <view class="table-desk">
              <view class="seats-top">
                <view v-for="seat in table.topSeats" :key="seat.id" :class="['seat', getSeatClass(seat.status)]"
                  @click="showSeatDetail(seat)">
                  <text class="seat-num">{{ seat.number }}</text>
                </view>
              </view>
              <view class="desk-surface">
                <text class="desk-label">桌子{{ tableIndex + 1 }}</text>
              </view>
              <view class="seats-bottom">
                <view v-for="seat in table.bottomSeats" :key="seat.id" :class="['seat', getSeatClass(seat.status)]"
                  @click="showSeatDetail(seat)">
                  <text class="seat-num">{{ seat.number }}</text>
                </view>
              </view>
            </view>
          </view>
        </view>

        <view class="entrance">
          <text class="entrance-text">入口</text>
          <view class="entrance-arrow">⬆️</view>
        </view>
      </view>
    </view>

    <view class="section">
      <text class="section-title">统计信息</text>
      <view class="stats-grid">
        <view class="stat-item">
          <text class="stat-value">{{ stats.total }}</text>
          <text class="stat-label">总座位</text>
        </view>
        <view class="stat-item">
          <text class="stat-value available">{{ stats.available }}</text>
          <text class="stat-label">可预约</text>
        </view>
        <view class="stat-item">
          <text class="stat-value booked">{{ stats.booked }}</text>
          <text class="stat-label">已预约</text>
        </view>
        <view class="stat-item">
          <text class="stat-value occupied">{{ stats.occupied }}</text>
          <text class="stat-label">使用中</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '../../api/api.js'

export default {
  name: 'Availability',
  data() {
    return {
      selectedDateIndex: 0,
      weekDays: this.generateWeekDays(),
      rooms: [],
      selectedRoom: {},
      timeSlots: [],
      selectedSlotId: null,
      tables: [],
      stats: {
        total: 0,
        available: 0,
        booked: 0,
        occupied: 0
      }
    }
  },
  onLoad() {
    this.loadRooms()
    this.loadSlots()
  },
  methods: {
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
        if (this.rooms.length > 0 && !this.selectedRoom.id) {
          this.selectedRoom = this.rooms[0]
        }
        this.loadSeats()
      } catch (err) {
        console.error('获取自习室列表失败:', err)
      }
    },
    async refresh() {
      console.log('刷新座位状态')
      await this.loadSeats()
    },
    generateWeekDays() {
      const days = []
      const today = new Date()
      const dayNames = ['日', '一', '二', '三', '四', '五', '六']

      for (let i = 0; i < 7; i++) {
        const date = new Date(today)
        date.setDate(today.getDate() + i)
        days.push({
          name: i === 0 ? '今天' : i === 1 ? '明天' : `周${dayNames[date.getDay()]}`,
          date: `${date.getMonth() + 1}/${date.getDate()}`,
          fullDate: `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
        })
      }
      return days
    },
    formatTime(t) {
      if (!t) return ''
      return String(t).substring(0, 5)
    },
    async loadSlots() {
      try {
        const res = await api.slot.getEnabled()
        this.timeSlots = (res || []).filter(s => s.enabled !== false)
        if (this.timeSlots.length > 0) {
          this.selectedSlotId = this.timeSlots[0].id
        }
      } catch (err) {
        console.error('获取时段失败:', err)
        this.timeSlots = []
      }
      this.loadSeats()
    },
    selectSlot(slot) {
      if (this.selectedSlotId === slot.id) return
      this.selectedSlotId = slot.id
      this.loadSeats()
    },
    selectDate(index) {
      this.selectedDateIndex = index
      this.loadSeats()
    },
    onRoomChange(e) {
      this.selectedRoom = this.rooms[e.detail.value]
      this.loadSeats()
    },
    generateTables() {
      const tables = []
      const seatsPerTable = 8
      const topSeats = 4
      let globalSeatNum = 1

      for (let t = 0; t < 5; t++) {
        const table = {
          id: `table-${t}`,
          topSeats: [],
          bottomSeats: []
        }

        for (let i = 0; i < topSeats; i++) {
          table.topSeats.push({
            id: `seat-${t}-top-${i}`,
            number: globalSeatNum++,
            table: t + 1,
            side: 'top'
          })
        }

        for (let i = 0; i < topSeats; i++) {
          table.bottomSeats.push({
            id: `seat-${t}-bottom-${i}`,
            number: globalSeatNum++,
            table: t + 1,
            side: 'bottom'
          })
        }

        tables.push(table)
      }
      return tables
    },
    async loadSeats() {
      this.tables = this.generateTables()
      const allSeats = []

      this.tables.forEach(table => {
        table.topSeats.forEach(s => allSeats.push(s))
        table.bottomSeats.forEach(s => allSeats.push(s))
      })

      allSeats.forEach(seat => {
        seat.status = 'available'
      })

      if (this.selectedSlotId) {
        try {
          const date = this.weekDays[this.selectedDateIndex].fullDate
          const res = await api.reservation.getActiveReservations(this.selectedRoom.id, date)
          const slotReservations = (res || []).filter(r => r.slotId === this.selectedSlotId)
          slotReservations.forEach(r => {
            const seat = allSeats.find(s => s.number === parseInt(r.seatNumber))
            if (seat) {
              seat.status = r.status === 'checked_in' ? 'occupied' : 'booked'
            }
          })
        } catch (err) {
          console.error('获取座位状态失败', err)
        }
      }

      this.updateStats()
    },
    updateStats() {
      const allSeats = []
      this.tables.forEach(table => {
        table.topSeats.forEach(s => allSeats.push(s))
        table.bottomSeats.forEach(s => allSeats.push(s))
      })

      this.stats.total = allSeats.length
      this.stats.available = allSeats.filter(s => s.status === 'available').length
      this.stats.booked = allSeats.filter(s => s.status === 'booked').length
      this.stats.occupied = allSeats.filter(s => s.status === 'occupied').length
    },
    getSeatClass(status) {
      switch (status) {
        case 'available':
          return 'available'
        case 'booked':
          return 'booked'
        case 'occupied':
          return 'occupied'
        default:
          return 'available'
      }
    },
    getSeatStatusText(status) {
      switch (status) {
        case 'available':
          return '可选'
        case 'booked':
          return '已预约'
        case 'occupied':
          return '使用中'
        default:
          return '可选'
      }
    },
    showSeatDetail(seat) {
      uni.showModal({
        title: `座位 ${seat.number}`,
        content: `桌子${seat.table} ${seat.side === 'top' ? '上' : '下'}排\n状态: ${this.getSeatStatusText(seat.status)}`,
        showCancel: false
      })
    }
  }
}
</script>

<style>
.availability-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 30rpx;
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

.date-selector {
  background-color: #fff;
  margin-bottom: 20rpx;
  padding: 15rpx 0;
}

.date-tabs {
  display: flex;
  overflow-x: auto;
  white-space: nowrap;
  padding: 0 20rpx;
}

.date-tab {
  flex: 0 0 auto;
  text-align: center;
  padding: 15rpx 25rpx;
  margin-right: 15rpx;
  background-color: #f5f5f5;
  border-radius: 8rpx;
  transition: all 0.3s;
}

.date-tab.active {
  background-color: #4CAF50;
}

.date-tab.active .day-name,
.date-tab.active .day-date {
  color: white;
}

.day-name {
  display: block;
  font-size: 24rpx;
  color: #666;
  margin-bottom: 5rpx;
}

.day-date {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
}

.room-selector {
  padding: 0 20rpx;
  margin-bottom: 20rpx;
}

.picker {
  background-color: #fff;
  border: 2rpx solid #eee;
  padding: 20rpx;
  border-radius: 8rpx;
  font-size: 28rpx;
  color: #333;
}

.slot-selector {
  background-color: #fff;
  margin: 0 20rpx 20rpx;
  padding: 20rpx;
  border-radius: 12rpx;
}

.slot-label {
  display: block;
  margin-bottom: 15rpx;
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.slot-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 15rpx;
}

.slot-chip {
  padding: 15rpx 25rpx;
  border-radius: 8rpx;
  font-size: 26rpx;
  background-color: #f5f5f5;
  color: #666;
}

.slot-chip.active {
  background-color: #4CAF50;
  color: white;
}

.slot-empty {
  font-size: 26rpx;
  color: #999;
  padding: 10rpx 0;
}

.section {
  background-color: #fff;
  margin: 0 20rpx 20rpx;
  padding: 25rpx;
  border-radius: 12rpx;
}

.section-title {
  display: block;
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.room-layout {
  background-color: #fafafa;
  border-radius: 12rpx;
  padding: 20rpx;
  position: relative;
}

.top-area {
  display: flex;
  justify-content: space-between;
  padding: 0 20rpx;
  margin-bottom: 20rpx;
}

.toilet-area,
.water-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 15rpx 30rpx;
  background-color: #e8e8e8;
  border-radius: 8rpx;
}

.toilet-icon,
.water-icon {
  font-size: 40rpx;
  margin-bottom: 5rpx;
}

.area-label {
  font-size: 22rpx;
  color: #666;
}

.tables-area {
  display: flex;
  flex-direction: column;
  gap: 30rpx;
  padding: 20rpx 0;
}

.table-group {
  display: flex;
  justify-content: center;
}

.table-desk {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 95%;
  max-width: 700rpx;
}

.seats-top,
.seats-bottom {
  display: flex;
  justify-content: center;
  gap: 15rpx;
  padding: 10rpx 0;
}

.desk-surface {
  width: 100%;
  height: 60rpx;
  background-color: #d7bde2;
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.desk-label {
  font-size: 24rpx;
  color: #6c3483;
  font-weight: bold;
}

.seat {
  width: 60rpx;
  height: 60rpx;
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.seat-num {
  font-size: 22rpx;
  font-weight: bold;
}

.seat.available {
  background-color: #e8f5e9;
  border: 2rpx solid #4CAF50;
}

.seat.available .seat-num {
  color: #2e7d32;
}

.seat.booked {
  background-color: #ffebee;
  border: 2rpx solid #f44336;
}

.seat.booked .seat-num {
  color: #c62828;
}

.seat.occupied {
  background-color: #fff3e0;
  border: 2rpx solid #ff9800;
}

.seat.occupied .seat-num {
  color: #e65100;
}

.entrance {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx;
  margin-top: 20rpx;
}

.entrance-text {
  font-size: 24rpx;
  color: #999;
}

.entrance-arrow {
  font-size: 30rpx;
}

.stats-grid {
  display: flex;
  justify-content: space-between;
}

.stat-item {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
}

.stat-value {
  display: block;
  font-size: 48rpx;
  font-weight: bold;
  color: #333;
}

.stat-value.available {
  color: #4CAF50;
}

.stat-value.booked {
  color: #f44336;
}

.stat-value.occupied {
  color: #ff9800;
}

.stat-label {
  font-size: 24rpx;
  color: #666;
}
</style>
