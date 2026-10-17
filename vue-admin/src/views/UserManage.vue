<template>
  <div class="user-manage">
    <div class="header">
      <h1 class="page-title">用户管理</h1>
      <button @click="showAddDialog = true" class="add-btn">新增用户</button>
    </div>

    <div class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>学号</th>
            <th>姓名</th>
            <th>角色</th>
            <th>状态</th>
            <th>注册时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.realName || '-' }}</td>
            <td>
              <span :class="['role-tag', user.role === 'ADMIN' ? 'admin' : 'user']">
                {{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}
              </span>
            </td>
            <td>
              <span v-if="isRestricted(user)" class="restrict-tag">
                限制预约至{{ formatDateOnly(user.restrictedUntil) }}
              </span>
              <span v-else class="normal-tag">正常</span>
            </td>
            <td>{{ formatDate(user.createdAt) }}</td>
            <td>
              <button @click="handleDelete(user.id)" class="delete-btn">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showAddDialog" class="dialog-overlay" @click.self="showAddDialog = false">
      <div class="dialog">
        <h3>新增用户</h3>
        <div class="form-item">
          <label>学号</label>
          <input v-model="newUser.username" type="text" placeholder="请输入学号" />
        </div>
        <div class="form-item">
          <label>姓名</label>
          <input v-model="newUser.realName" type="text" placeholder="请输入姓名" />
        </div>
        <div class="form-item">
          <label>密码</label>
          <input v-model="newUser.password" type="password" placeholder="请输入密码" />
        </div>
        <div class="form-item">
          <label>角色</label>
          <select v-model="newUser.role">
            <option value="USER">普通用户</option>
            <option value="ADMIN">管理员</option>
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
import { user } from '../api'

export default {
  name: 'UserManage',
  data() {
    return {
      users: [],
      showAddDialog: false,
      newUser: {
        username: '',
        realName: '',
        password: '',
        role: 'USER'
      }
    }
  },
  mounted() {
    this.loadUsers()
  },
  methods: {
    async loadUsers() {
      try {
        const res = await user.list()
        this.users = res.data
      } catch (err) {
        console.error('加载用户列表失败', err)
      }
    },
    async handleAdd() {
      if (!this.newUser.username || !this.newUser.realName || !this.newUser.password) {
        alert('请填写完整信息')
        return
      }
      try {
        await user.create(this.newUser)
        this.showAddDialog = false
        this.newUser = { username: '', realName: '', password: '', role: 'USER' }
        this.loadUsers()
        alert('添加成功')
      } catch (err) {
        alert(err.message || '添加失败')
      }
    },
    async handleDelete(id) {
      if (!confirm('确定要删除该用户吗？')) return
      try {
        await user.delete(id)
        this.loadUsers()
      } catch (err) {
        alert(err.message || '删除失败')
      }
    },
    isRestricted(user) {
      if (!user.restrictedUntil) return false
      const today = new Date()
      const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
      return String(user.restrictedUntil).slice(0, 10) >= todayStr
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    formatDateOnly(dateStr) {
      if (!dateStr) return '-'
      return String(dateStr).slice(0, 10)
    }
  }
}
</script>

<style scoped>
.user-manage {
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

.role-tag {
  padding: 4px 10px;
  border-radius: 3px;
  font-size: 12px;
}

.role-tag.admin {
  background: #e74c3c;
  color: white;
}

.role-tag.user {
  background: #3498db;
  color: white;
}

.restrict-tag {
  padding: 4px 10px;
  border-radius: 3px;
  font-size: 12px;
  background: #e74c3c;
  color: white;
}

.normal-tag {
  padding: 4px 10px;
  border-radius: 3px;
  font-size: 12px;
  background: #2ecc71;
  color: white;
}

.delete-btn {
  padding: 6px 15px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 12px;
}

.delete-btn:hover {
  background: #c0392b;
}

.info-text {
  width: 100%;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 5px;
  font-size: 14px;
  color: #333;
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
