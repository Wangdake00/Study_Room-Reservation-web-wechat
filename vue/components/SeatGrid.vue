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
          <view class="water-area">
            <view class="water-icon">🚰</view>
            <text class="area-label">饮水机</text>
          </view>
          <view class="toilet-area">
            <view class="toilet-icon">🚻</view>
            <text class="area-label">卫生间</text>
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
              <text class="desk-label">桌子{{ tableIndex + 1 }}</text>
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
        <text class="entrance-text">入口</text>
        <view class="entrance-arrow">⬆</view>
      </view>
    </view>
    
    <view class="seat-info" v-if="selectedSeat">
      <text class="info-text">已选座位: {{ selectedSeat.number }}号 ({{ selectedSeat.table }}桌{{ selectedSeat.side === 'top' ? '上' : '下' }}排)</text>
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
  padding: 20rpx;
}

.room-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.room-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.date-info {
  font-size: 26rpx;
  color: #666;
}

.legend {
  display: flex;
  justify-content: center;
  gap: 40rpx;
  margin-bottom: 30rpx;
  padding: 15rpx;
  background-color: #f5f5f5;
  border-radius: 8rpx;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10rpx;
  font-size: 24rpx;
  color: #666;
}

.legend-seat {
  width: 36rpx;
  height: 36rpx;
  border-radius: 6rpx;
}

.legend-seat.available {
  background-color: #e8f5e9;
  border: 2rpx solid #4CAF50;
}

.legend-seat.booked {
  background-color: #ffebee;
  border: 2rpx solid #f44336;
}

.legend-seat.selected {
  background-color: #2196F3;
  border: 2rpx solid #1976D2;
}

.room-layout {
  background-color: #fafafa;
  border-radius: 12rpx;
  padding: 20rpx;
  position: relative;
}

.top-area {
  display: flex;
  justify-content: flex-end;
  padding: 0 20rpx;
  margin-bottom: 20rpx;
}

.facilities-group {
  display: flex;
  gap: 20rpx;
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
  background-color: #CD853F;
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.2);
}

.desk-label {
  font-size: 24rpx;
  color: #FFE4B5;
  font-weight: bold;
}

.seat {
  width: 70rpx;
  height: 70rpx;
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.seat-num {
  font-size: 24rpx;
  font-weight: bold;
}

.seat.available {
  background-color: #e8f5e9;
  border: 2rpx solid #4CAF50;
}

.seat.available .seat-num {
  color: #2e7d32;
}

.seat.available:active {
  transform: scale(0.95);
}

.seat.booked {
  background-color: #ffebee;
  border: 2rpx solid #f44336;
}

.seat.booked .seat-num {
  color: #c62828;
}

.seat.selected {
  background-color: #2196F3;
  border: 2rpx solid #1976D2;
  transform: scale(1.1);
  box-shadow: 0 4rpx 12rpx rgba(33, 150, 243, 0.4);
}

.seat.selected .seat-num {
  color: white;
}

.entrance {
  position: absolute;
  bottom: 10rpx;
  left: 20rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10rpx;
}

.entrance-text {
  font-size: 24rpx;
  color: #999;
}

.entrance-arrow {
  font-size: 30rpx;
}

.seat-info {
  text-align: center;
  margin-top: 20rpx;
  padding: 15rpx;
  background-color: #e3f2fd;
  border-radius: 8rpx;
}

.info-text {
  font-size: 28rpx;
  color: #1976D2;
  font-weight: 500;
}
</style>