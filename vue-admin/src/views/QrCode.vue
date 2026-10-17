<template>
  <div class="qr-code-page">
    <div class="header">
      <h1 class="page-title">签到二维码</h1>
      <div class="actions">
        <select v-model="selectedRoom" @change="handleRoomChange" class="room-select">
          <option value="">请选择自习室</option>
          <option v-for="room in rooms" :key="room.id" :value="room.id">
            {{ room.name }}
          </option>
        </select>
        <button
          @click="handleGenerate"
          class="generate-btn"
          :disabled="!selectedRoom || selectedSeats.length === 0"
        >
          生成二维码
        </button>
        <button v-if="qrList.length > 0" @click="handlePrint" class="print-btn">打印二维码</button>
      </div>
    </div>

    <p class="tip">
      说明：二维码内容格式为「STUDYROOM|房间编号|座位号」，勾选座位后点击"生成二维码"，打印后张贴在对应座位，学生使用小程序扫码即可完成签到。
    </p>

    <div v-if="!selectedRoom" class="empty-tip">请先选择自习室</div>
    <div v-else-if="seats.length === 0" class="empty-tip">该自习室暂无座位</div>
    <div v-else class="seat-list">
      <label v-for="item in seats" :key="item.id" class="seat-check">
        <input type="checkbox" :value="item" v-model="selectedSeats" />
        {{ item.seatNumber }} 号座位（{{ item.side === 'top' ? '上排' : '下排' }}，桌{{ item.tableNum }}）
      </label>
    </div>

    <div v-if="qrList.length > 0" class="qr-grid">
      <div v-for="item in qrList" :key="item.seatNumber" class="qr-card">
        <img :src="item.url" alt="签到二维码" class="qr-img" />
        <div class="qr-info">
          <div class="qr-room">{{ getRoomName() }}</div>
          <div class="qr-seat">{{ item.seatNumber }} 号座位</div>
          <div class="qr-content">STUDYROOM|{{ selectedRoom }}|{{ item.seatNumber }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import QRCode from 'qrcode'
import { room, seat } from '../api'

export default {
  name: 'QrCode',
  data() {
    return {
      rooms: [],
      seats: [],
      selectedRoom: '',
      selectedSeats: [],
      qrList: []
    }
  },
  mounted() {
    this.loadRooms()
  },
  methods: {
    async loadRooms() {
      try {
        const res = await room.list()
        this.rooms = res.data
      } catch (err) {
        console.error('加载自习室列表失败', err)
      }
    },
    handleRoomChange() {
      this.selectedSeats = []
      this.qrList = []
      this.loadSeats()
    },
    async loadSeats() {
      if (!this.selectedRoom) {
        this.seats = []
        return
      }
      try {
        const res = await seat.list(this.selectedRoom)
        this.seats = res.data
      } catch (err) {
        console.error('加载座位列表失败', err)
      }
    },
    async handleGenerate() {
      if (!this.selectedRoom) {
        alert('请先选择自习室')
        return
      }
      if (this.selectedSeats.length === 0) {
        alert('请勾选要生成二维码的座位')
        return
      }
      try {
        const list = []
        for (const item of this.selectedSeats) {
          const url = await QRCode.toDataURL(`STUDYROOM|${this.selectedRoom}|${item.seatNumber}`, {
            width: 240,
            margin: 1
          })
          list.push({ seatNumber: item.seatNumber, url })
        }
        this.qrList = list
      } catch (err) {
        alert(err.message || '生成二维码失败')
      }
    },
    handlePrint() {
      window.print()
    },
    getRoomName() {
      const roomItem = this.rooms.find(r => String(r.id) === String(this.selectedRoom))
      return roomItem ? roomItem.name : this.selectedRoom
    }
  }
}
</script>

<style scoped>
.qr-code-page {
  max-width: 1200px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.page-title {
  font-size: 24px;
  color: #333;
}

.actions {
  display: flex;
  gap: 10px;
}

.room-select {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 14px;
}

.generate-btn,
.print-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
}

.generate-btn {
  background: #3498db;
  color: white;
}

.generate-btn:hover:not(:disabled) {
  background: #2980b9;
}

.generate-btn:disabled {
  background: #95a5a6;
  cursor: not-allowed;
}

.print-btn {
  background: #2ecc71;
  color: white;
}

.print-btn:hover {
  background: #27ae60;
}

.tip {
  font-size: 13px;
  color: #999;
  margin-bottom: 20px;
}

.empty-tip {
  padding: 40px;
  text-align: center;
  color: #999;
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.seat-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 25px;
  padding: 20px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.seat-check {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
}

.qr-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.qr-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.qr-img {
  width: 160px;
  height: 160px;
}

.qr-info {
  margin-top: 10px;
  text-align: center;
}

.qr-room {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.qr-seat {
  font-size: 14px;
  color: #666;
  margin-top: 4px;
}

.qr-content {
  font-size: 11px;
  color: #aaa;
  margin-top: 4px;
}

@media (max-width: 1024px) {
  .qr-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media print {
  body * {
    visibility: hidden;
  }

  .qr-grid,
  .qr-grid * {
    visibility: visible;
  }

  .qr-grid {
    position: fixed;
    left: 0;
    top: 0;
    width: 100%;
    padding: 0;
    margin: 0;
  }
}
</style>
