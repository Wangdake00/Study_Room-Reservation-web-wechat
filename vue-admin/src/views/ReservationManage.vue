<template>
  <div class="reservation-manage">
    <div class="header">
      <h1 class="page-title">预约管理</h1>
      <button @click="handleCleanup" class="cleanup-btn">清理过期预约</button>
    </div>

    <div class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>学号</th>
            <th>姓名</th>
            <th>自习室</th>
            <th>座位号</th>
            <th>预约日期</th>
            <th>时间段</th>
            <th>状态</th>
            <th>签到截止</th>
            <th>签到时间</th>
            <th>签退时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="res in reservations" :key="res.id">
            <td>{{ res.id }}</td>
            <td>{{ res.username }}</td>
            <td>{{ res.realName || '-' }}</td>
            <td>{{ res.roomName }}</td>
            <td>{{ res.seatNumber }}</td>
            <td>{{ res.date }}</td>
            <td>{{ res.timeRange || '-' }}</td>
            <td>
              <span :class="['status-tag', res.status]">
                {{ getStatusText(res.status) }}
              </span>
            </td>
            <td>{{ formatDateTime(res.checkinDeadline) }}</td>
            <td>{{ formatDateTime(res.checkInTime) }}</td>
            <td>{{ formatDateTime(res.checkOutTime) }}</td>
            <td>
              <button @click="handleDelete(res.id)" class="delete-btn">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
import { reservation } from '../api'

export default {
  name: 'ReservationManage',
  data() {
    return {
      reservations: []
    }
  },
  mounted() {
    this.loadReservations()
  },
  methods: {
    async loadReservations() {
      try {
        const res = await reservation.list()
        this.reservations = res.data
      } catch (err) {
        console.error('加载预约列表失败', err)
      }
    },
    async handleDelete(id) {
      if (!confirm('确定要删除该预约记录吗？')) return
      try {
        await reservation.delete(id)
        this.loadReservations()
      } catch (err) {
        alert(err.message || '删除失败')
      }
    },
    async handleCleanup() {
      if (!confirm('确定要清理过期预约吗？')) return
      try {
        const res = await reservation.cleanup()
        const count = typeof res.data === 'number' ? res.data : (res.data && res.data.count) || 0
        alert(`清理完成，共处理 ${count} 条过期预约`)
        this.loadReservations()
      } catch (err) {
        alert(err.message || '清理失败')
      }
    },
    getStatusText(status) {
      const statusMap = {
        'confirmed': '待签到',
        'checked_in': '已签到',
        'checked_out': '已签退',
        'cancelled': '已取消',
        'violated': '已违规'
      }
      return statusMap[status] || status
    },
    formatDateTime(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.reservation-manage {
  max-width: 1400px;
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

.cleanup-btn {
  padding: 10px 20px;
  background: #f39c12;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
}

.cleanup-btn:hover {
  background: #e67e22;
}

.table-container {
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
  min-width: 1100px;
}

.table th,
.table td {
  padding: 15px 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
  white-space: nowrap;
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

.status-tag.confirmed {
  background: #f39c12;
  color: white;
}

.status-tag.checked_in {
  background: #2ecc71;
  color: white;
}

.status-tag.checked_out {
  background: #16a085;
  color: white;
}

.status-tag.cancelled {
  background: #95a5a6;
  color: white;
}

.status-tag.violated {
  background: #e74c3c;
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
</style>
