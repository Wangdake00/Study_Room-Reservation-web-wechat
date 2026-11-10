<template>
  <div class="slot-manage">
    <div class="header">
      <h1 class="page-title">时段管理</h1>
      <button @click="openAddDialog" class="add-btn">新增时段</button>
    </div>

    <div class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>时段名称</th>
            <th>开始时间</th>
            <th>结束时间</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in slots" :key="item.id">
            <td>{{ item.id }}</td>
            <td>{{ item.slotName }}</td>
            <td>{{ formatTime(item.startTime) }}</td>
            <td>{{ formatTime(item.endTime) }}</td>
            <td>
              <span :class="['status-tag', item.enabled ? 'enabled' : 'disabled']">
                {{ item.enabled ? '启用' : '停用' }}
              </span>
            </td>
            <td>
              <button @click="openEditDialog(item)" class="edit-btn">编辑</button>
              <button @click="handleToggle(item)" class="toggle-btn">
                {{ item.enabled ? '停用' : '启用' }}
              </button>
              <button @click="handleDelete(item.id)" class="delete-btn">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showAddDialog || showEditDialog" class="dialog-overlay" @click.self="closeDialog">
      <div class="dialog">
        <h3>{{ showEditDialog ? '编辑时段' : '新增时段' }}</h3>
        <div class="form-item">
          <label>时段名称</label>
          <input v-model="form.slotName" type="text" placeholder="如: 08:00-10:00" />
        </div>
        <div class="form-item">
          <label>开始时间</label>
          <input v-model="form.startTime" type="time" />
        </div>
        <div class="form-item">
          <label>结束时间</label>
          <input v-model="form.endTime" type="time" />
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
import { slot } from '../api'

export default {
  name: 'SlotManage',
  data() {
    return {
      slots: [],
      showAddDialog: false,
      showEditDialog: false,
      editingId: null,
      form: {
        slotName: '',
        startTime: '',
        endTime: ''
      }
    }
  },
  mounted() {
    this.loadSlots()
  },
  methods: {
    async loadSlots() {
      try {
        const res = await slot.list()
        this.slots = res.data
      } catch (err) {
        console.error('加载时段列表失败', err)
      }
    },
    formatTime(timeStr) {
      if (!timeStr) return '-'
      return String(timeStr).slice(0, 5)
    },
    openAddDialog() {
      this.form = { slotName: '', startTime: '', endTime: '' }
      this.showAddDialog = true
    },
    openEditDialog(item) {
      this.editingId = item.id
      this.form = {
        slotName: item.slotName,
        startTime: this.formatTime(item.startTime),
        endTime: this.formatTime(item.endTime)
      }
      this.showEditDialog = true
    },
    closeDialog() {
      this.showAddDialog = false
      this.showEditDialog = false
      this.editingId = null
      this.form = { slotName: '', startTime: '', endTime: '' }
    },
    async handleAdd() {
      if (!this.form.slotName || !this.form.startTime || !this.form.endTime) {
        alert('请填写完整信息')
        return
      }
      try {
        await slot.create(this.form)
        this.closeDialog()
        this.loadSlots()
      } catch (err) {
        alert(err.message || '添加失败')
      }
    },
    async handleUpdate() {
      if (!this.form.slotName || !this.form.startTime || !this.form.endTime) {
        alert('请填写完整信息')
        return
      }
      try {
        await slot.update(this.editingId, this.form)
        this.closeDialog()
        this.loadSlots()
      } catch (err) {
        alert(err.message || '更新失败')
      }
    },
    async handleToggle(item) {
      try {
        await slot.toggle(item.id)
        this.loadSlots()
      } catch (err) {
        alert(err.message || '操作失败')
      }
    },
    async handleDelete(id) {
      if (!confirm('确定要删除该时段吗？')) return
      try {
        await slot.delete(id)
        this.loadSlots()
      } catch (err) {
        alert(err.message || '删除失败')
      }
    }
  }
}
</script>

<style scoped>
.slot-manage {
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

.edit-btn,
.toggle-btn,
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

.form-item input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 14px;
  box-sizing: border-box;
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
