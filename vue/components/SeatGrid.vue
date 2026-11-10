<template>
  <view class="seat-grid-container">
    <view class="room-header">
      <text class="room-name">{{ roomName }}</text>
      <text class="date-info">{{ displayDate }}</text>
    </view>

    <view class="legend">
      <view class="legend-item">
        <view class="legend-seat available"></view>
        <text>可选</text>
      </view>
      <view class="legend-item">
        <view class="legend-seat booked"></view>
        <text>已预约</text>
      </view>
      <view class="legend-item">
        <view class="legend-seat selected"></view>
        <text>已选</text>
      </view>
    </view>

    <view class="room-layout">
      <view class="top-area">
        <view class="facilities-group">
          <view class="facility-chip">
            <text>饮水机</text>
          </view>
          <view class="facility-chip">
            <text>卫生间</text>
          </view>
        </view>
      </view>

      <view class="tables-area">
        <view
          v-for="(table, tableIndex) in tables"
          :key="tableIndex"
          class="table-group"
        >
          <view class="table-desk">
            <view class="seats-top">
              <view
                v-for="seat in table.topSeats"
                :key="seat.id"
                :class="['seat', getSeatClass(seat)]"
                @click="selectSeat(seat)"
              >
                <text class="seat-num">{{ seat.number }}</text>
              </view>
            </view>
            <view class="desk-surface">
              <text class="desk-label">桌子 {{ tableIndex + 1 }}</text>
            </view>
            <view class="seats-bottom">
              <view
                v-for="seat in table.bottomSeats"
                :key="seat.id"
                :class="['seat', getSeatClass(seat)]"
                @click="selectSeat(seat)"
              >
                <text class="seat-num">{{ seat.number }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="entrance">
        <view class="entrance-arrow"></view>
        <text class="entrance-text">入口</text>
      </view>
    </view>

    <view class="seat-info" v-if="selectedSeat">
      <view class="info-dot"></view>
      <text class="info-text">已选 {{ selectedSeat.number }} 号座位 · 第 {{ selectedSeat.table }} 桌</text>
    </view>
  </view>
</template>

<script>
export default {
  name: 'SeatGrid',
  props: {
    roomName: {
      type: String,
      default: '自习室A'
    },
    date: {
      type: String,
      default: ''
    },
    bookedSeats: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      selectedSeat: null,
      tables: this.generateTables()
    }
  },
  computed: {
    displayDate() {
      if (!this.date) return ''
      const d = new Date(this.date)
      return `${d.getMonth() + 1}月${d.getDate()}日`
    }
  },
  methods: {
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
            side: 'top',
            row: 0,
            col: i
          })
        }

        for (let i = 0; i < topSeats; i++) {
          table.bottomSeats.push({
            id: `seat-${t}-bottom-${i}`,
            number: globalSeatNum++,
            table: t + 1,
            side: 'bottom',
            row: 1,
            col: i
          })
        }

        tables.push(table)
      }
      return tables
    },
    getSeatClass(seat) {
      const classes = []

      if (this.bookedSeats.includes(seat.number)) {
        classes.push('booked')
      } else {
        classes.push('available')
      }

      if (this.selectedSeat && this.selectedSeat.id === seat.id) {
        classes.push('selected')
      }

      return classes
    },
    selectSeat(seat) {
      if (this.bookedSeats.includes(seat.number)) {
        uni.showToast({
          title: '该座位已被预约',
          icon: 'none'
        })
        return
      }

      if (this.selectedSeat && this.selectedSeat.id === seat.id) {
        this.selectedSeat = null
      } else {
        this.selectedSeat = seat
      }

      this.$emit('select', this.selectedSeat)
    },
    resetSelection() {
      this.selectedSeat = null
    },
    refreshSeats() {
      console.log('刷新座位状态')
    },
    getSelectedSeat() {
      return this.selectedSeat
    }
  }
}
</script>

<style scoped>
.seat-grid-container {
  padding: 0;
}

.room-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.room-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1e2633;
}

.date-info {
  font-size: 22rpx;
  color: #8b95a5;
  background-color: #f2f5fa;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
}

.legend {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  margin-bottom: 20rpx;
}

.legend-item {
  display: flex;
  align-items: center;
  margin: 0 16rpx;
  font-size: 22rpx;
  color: #7a8698;
}

.legend-seat {
  box-sizing: border-box;
  width: 24rpx;
  height: 24rpx;
  margin-right: 8rpx;
  border-radius: 6rpx;
}

.legend-seat.available {
  background-color: #ffffff;
  border: 2rpx solid #dce3ed;
}

.legend-seat.booked {
  background-color: #eef1f5;
  border: 2rpx solid #eef1f5;
}

.legend-seat.selected {
  background-color: #2f6bff;
  border: 2rpx solid #2f6bff;
}

.room-layout {
  position: relative;
  background-color: #f8fafd;
  border: 1rpx solid #eef2f7;
  border-radius: 20rpx;
  padding: 20rpx 20rpx 64rpx;
}

.top-area {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 8rpx;
}

.facilities-group {
  display: flex;
}

.facility-chip {
  margin-left: 12rpx;
  padding: 8rpx 18rpx;
  background-color: #ffffff;
  border: 1rpx solid #e3e9f2;
  border-radius: 20rpx;
  font-size: 22rpx;
  color: #6b7788;
}

.tables-area {
  display: flex;
  flex-direction: column;
  padding: 8rpx 0;
}

.table-group {
  display: flex;
  justify-content: center;
  margin-bottom: 24rpx;
}

.table-group:last-child {
  margin-bottom: 0;
}

.table-desk {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 640rpx;
}

.seats-top,
.seats-bottom {
  display: flex;
  justify-content: center;
  padding: 8rpx 0;
}

.seat {
  box-sizing: border-box;
  width: 64rpx;
  height: 64rpx;
  margin: 0 6rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.seat-num {
  font-size: 24rpx;
  font-weight: 600;
}

.seat.available {
  background-color: #ffffff;
  border: 2rpx solid #dce3ed;
}

.seat.available .seat-num {
  color: #55627a;
}

.seat.available:active {
  transform: scale(0.96);
}

.seat.booked {
  background-color: #eef1f5;
  border: 2rpx solid transparent;
}

.seat.booked .seat-num {
  color: #aeb7c4;
}

.seat.selected {
  background-color: #2f6bff;
  border: 2rpx solid #2f6bff;
  transform: scale(1.04);
  box-shadow: 0 6rpx 14rpx rgba(47, 107, 255, 0.3);
}

.seat.selected .seat-num {
  color: #ffffff;
}

.desk-surface {
  width: 360rpx;
  max-width: 100%;
  height: 56rpx;
  margin: 6rpx 0;
  background-color: #e8eef8;
  border: 1rpx solid #dce5f2;
  border-radius: 10rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.desk-label {
  font-size: 22rpx;
  font-weight: 500;
  letter-spacing: 1rpx;
  color: #5e6d84;
}

.entrance {
  position: absolute;
  left: 20rpx;
  bottom: 16rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.entrance-arrow {
  width: 14rpx;
  height: 14rpx;
  margin-bottom: 6rpx;
  border-top: 3rpx solid #98a2b3;
  border-left: 3rpx solid #98a2b3;
  transform: rotate(45deg);
}

.entrance-text {
  font-size: 20rpx;
  color: #98a2b3;
}

.seat-info {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 16rpx;
  padding: 16rpx 20rpx;
  background-color: #eaf0ff;
  border-radius: 14rpx;
}

.info-dot {
  width: 10rpx;
  height: 10rpx;
  margin-right: 12rpx;
  border-radius: 50%;
  background-color: #2f6bff;
}

.info-text {
  font-size: 24rpx;
  font-weight: 500;
  color: #2f6bff;
}
</style>
