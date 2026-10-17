<template>
  <div class="point-manage">
    <div class="page-header">
      <h2>积分管理</h2>
    </div>
    
    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户ID</th>
            <th>用户名</th>
            <th>积分变动</th>
            <th>类型</th>
            <th>描述</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="record in records" :key="record.id">
            <td>{{ record.id }}</td>
            <td>{{ record.userId }}</td>
            <td>{{ record.username }}</td>
            <td :class="record.points > 0 ? 'positive' : 'negative'">
              {{ record.points > 0 ? '+' : '' }}{{ record.points }}
            </td>
            <td>{{ record.type === 'EARN' ? '获得' : '扣除' }}</td>
            <td>{{ record.description }}</td>
            <td>{{ formatDate(record.createdAt) }}</td>
            <td>
              <button @click="handleDelete(record.id)" class="delete-btn">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { pointRecord } from '../api'

const records = ref([])

const loadRecords = async () => {
  try {
    const res = await pointRecord.list()
    records.value = res.data
  } catch (err) {
    console.error('加载积分记录失败:', err)
  }
}

const handleDelete = async (id) => {
  if (!confirm('确定要删除该积分记录吗？删除后将返还相应积分。')) return
  try {
    await pointRecord.delete(id)
    loadRecords()
    alert('删除成功，积分已返还')
  } catch (err) {
    alert(err.message || '删除失败')
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.point-manage {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #333;
}

.table-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  overflow: hidden;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th, .data-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #666;
}

.data-table tr:hover {
  background: #f8f9fa;
}

.data-table .positive {
  color: #27ae60;
  font-weight: 600;
}

.data-table .negative {
  color: #e74c3c;
  font-weight: 600;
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
