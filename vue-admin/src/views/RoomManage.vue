<template>
  <div class="room-manage">
    <div class="header">
      <h1 class="page-title">自习室管理</h1>
      <button @click="showAddDialog = true" class="add-btn">新增自习室</button>
    </div>

    <div class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>自习室编号</th>
            <th>名称</th>
            <th>座位数</th>
            <th>描述</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="room in rooms" :key="room.id">
            <td>{{ room.id }}</td>
            <td>{{ room.id }}</td>
            <td>{{ room.name }}</td>
            <td>{{ room.totalSeats }}</td>
            <td>{{ room.description || '-' }}</td>
            <td>
              <button @click="handleEdit(room)" class="edit-btn">编辑</button>
              <button @click="handleDelete(room.id)" class="delete-btn">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showAddDialog || showEditDialog" class="dialog-overlay" @click.self="closeDialog">
      <div class="dialog">
        <h3>{{ showEditDialog ? '编辑自习室' : '新增自习室' }}</h3>
        <div class="form-item">
          <label>自习室编号</label>
          <input v-model="form.id" type="text" placeholder="如: roomA" :disabled="showEditDialog" />
        </div>
        <div class="form-item">
          <label>名称</label>
          <input v-model="form.name" type="text" placeholder="如: 自习室A" />
        </div>
        <div class="form-item">
          <label>座位数</label>
          <input v-model="form.totalSeats" type="number" placeholder="请输入座位数" />
        </div>
        <div class="form-item">
          <label>描述</label>
          <textarea v-model="form.description" placeholder="请输入描述" rows="3"></textarea>
        </div>
        <div class="dialog-footer">
          <button @click="closeDialog" class="cancel-btn">取消</button>
          <button @click="showEditDialog ? handleUpdate() : handleAdd()" class="confirm-btn">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { room } from '../api'

export default {
  name: 'RoomManage',
  data() {
    return {
      rooms: [],
      showAddDialog: false,
      showEditDialog: false,
      form: {
        id: '',
        name: '',
        totalSeats: '',
        description: ''
      }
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
    handleEdit(roomItem) {
      this.form = {
        id: roomItem.id,
        name: roomItem.name,
        totalSeats: roomItem.totalSeats,
        description: roomItem.description
      }
      this.showEditDialog = true
    },
    closeDialog() {
      this.showAddDialog = false
      this.showEditDialog = false
      this.form = { id: '', name: '', totalSeats: '', description: '' }
    },
    async handleAdd() {
      if (!this.form.id || !this.form.name) {
        alert('请填写完整信息')
        return
      }
      try {
        await room.create(this.form)
        this.closeDialog()
        this.loadRooms()
      } catch (err) {
        alert(err.message || '添加失败')
      }
    },
    async handleUpdate() {
      if (!this.form.name) {
        alert('请填写完整信息')
        return
      }
      try {
        await room.update(this.rooms.find(r => r.id === this.form.id).id, this.form)
        this.closeDialog()
        this.loadRooms()
      } catch (err) {
        alert(err.message || '更新失败')
      }
    },
    async handleDelete(id) {
      if (!confirm('确定要删除该自习室吗？')) return
      try {
        await room.delete(id)
        this.loadRooms()
      } catch (err) {
        alert(err.message || '删除失败')
      }
    }
  }
}
</script>

<style scoped>
.room-manage {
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

.edit-btn,
.delete-btn {
  padding: 6px 15px;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 5px;
}

.edit-btn {
  background: #3498db;
  color: white;
}

.edit-btn:hover {
  background: #2980b9;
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
  width: 450px;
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
.form-item textarea,
.form-item select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 14px;
  font-family: inherit;
}

.form-item input:disabled {
  background: #f5f5f5;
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
