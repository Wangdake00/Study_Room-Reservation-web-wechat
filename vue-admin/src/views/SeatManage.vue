<template>
  <div class="seat-manage">
    <div class="header">
      <h1 class="page-title">座位管理</h1>
      <div class="actions">
        <select v-model="selectedRoom" @change="loadSeats" class="room-select">
          <option value="">全部自习室</option>
          <option v-for="room in rooms" :key="room.id" :value="room.id">
            {{ room.name }}
          </option>
        </select>
        <button @click="showAddDialog = true" class="add-btn">新增座位</button>
      </div>
    </div>

    <div class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>座位号</th>
            <th>所属自习室</th>
            <th>桌号</th>
            <th>位置</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="seat in seats" :key="seat.id">
            <td>{{ seat.id }}</td>
            <td>{{ seat.seatNumber }}</td>
            <td>{{ getRoomName(seat) }}</td>
            <td>{{ seat.tableNum }}</td>
            <td>{{ seat.side === 'top' ? '上排' : '下排' }}</td>
            <td>
              <span :class="['status-tag', seat.enabled ? 'enabled' : 'disabled']">
                {{ seat.enabled ? '可用' : '禁用' }}
              </span>
            </td>
            <td>
              <button @click="handleToggle(seat)" class="toggle-btn">
                {{ seat.enabled ? '禁用' : '启用' }}
              </button>
              <button @click="handleDelete(seat.id)" class="delete-btn">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showAddDialog" class="dialog-overlay" @click.self="showAddDialog = false">
      <div class="dialog">
        <h3>新增座位</h3>
        <div class="form-item">
          <label>所属自习室</label>
          <select v-model="newSeat.roomId">
            <option v-for="room in rooms" :key="room.id" :value="room.id">
              {{ room.name }}
            </option>
          </select>
        </div>
        <div class="form-item">
          <label>座位号</label>
          <input v-model="newSeat.seatNumber" type="text" placeholder="请输入座位号" />
        </div>
        <div class="form-item">
          <label>桌号</label>
          <input v-model="newSeat.tableNum" type="number" placeholder="请输入桌号" />
        </div>
        <div class="form-item">
          <label>位置</label>
          <select v-model="newSeat.side">
            <option value="top">上排</option>
            <option value="bottom">下排</option>
          </select>
        </div>
        <div class="dialog-footer">
          <button @click="showAddDialog = false" class="cancel-btn">取消</button>
          <button @click="handleAdd" class="confirm-btn">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { seat, room } from '../api'

export default {
  name: 'SeatManage',
  data() {
    return {
      seats: [],
      rooms: [],
      selectedRoom: '',
      showAddDialog: false,
      newSeat: {
        roomId: '',
        seatNumber: '',
        tableNum: '',
        side: 'top'
      }
    }
  },
  mounted() {
    this.loadRooms()
    this.loadSeats()
  },
  methods: {
    async loadRooms() {
      try {
        const res = await room.list()
        this.rooms = res.data
        if (this.rooms.length > 0 && !this.newSeat.roomId) {
          this.newSeat.roomId = this.rooms[0].id
        }
      } catch (err) {
        console.error('加载自习室列表失败', err)
      }
    },
    async loadSeats() {
      try {
        const res = await seat.list(this.selectedRoom || undefined)
        this.seats = res.data
      } catch (err) {
        console.error('加载座位列表失败', err)
      }
    },
    async handleAdd() {
      if (!this.newSeat.roomId || !this.newSeat.seatNumber) {
        alert('请填写完整信息')
        return
      }
      try {
        await seat.create(this.newSeat)
        this.showAddDialog = false
        this.newSeat = { roomId: this.rooms[0]?.id || '', seatNumber: '', tableNum: '', side: 'top' }
        this.loadSeats()
      } catch (err) {
        alert(err.message || '添加失败')
      }
    },
    async handleToggle(seatItem) {
      try {
        await seat.toggle(seatItem.id)
        this.loadSeats()
      } catch (err) {
        alert(err.message || '操作失败')
      }
    },
    async handleDelete(id) {
      if (!confirm('确定要删除该座位吗？')) return
      try {
        await seat.delete(id)
        this.loadSeats()
      } catch (err) {
        alert(err.message || '删除失败')
      }
    },
    getRoomName(seat) {
      const roomItem = this.rooms.find(r => String(r.id) === String(seat.roomId))
      return roomItem ? roomItem.name : seat.roomId || '-'
    }
  }
}
</script>

<style scoped>
.seat-manage {
  max-width: 1200px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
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

.add-btn {
  padding: 10px 20px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
}

.add-btn:hover {
  background: #2980b9;
}

.table-container {
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.table {
  width: 100%;
  border-collapse: collapse;
}

.table th,
.table td {
  padding: 15px 20px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #333;
}

.table tr:hover {
  background: #f8f9fa;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 3px;
  font-size: 12px;
}

.status-tag.enabled {
  background: #2ecc71;
  color: white;
}

.status-tag.disabled {
  background: #95a5a6;
  color: white;
}

.toggle-btn,
.delete-btn {
  padding: 6px 15px;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 5px;
}

.toggle-btn {
  background: #f39c12;
  color: white;
}

.toggle-btn:hover {
  background: #d68910;
}

.delete-btn {
  background: #e74c3c;
  color: white;
}

.delete-btn:hover {
  background: #c0392b;
}

.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.dialog {
  width: 400px;
  padding: 30px;
  background: white;
  border-radius: 10px;
}

.dialog h3 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.form-item {
  margin-bottom: 15px;
}

.form-item label {
  display: block;
  margin-bottom: 5px;
  font-size: 14px;
  color: #666;
}

.form-item input,
.form-item select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 14px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.cancel-btn,
.confirm-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
}

.cancel-btn {
  background: #95a5a6;
  color: white;
}

.confirm-btn {
  background: #3498db;
  color: white;
}
</style>
