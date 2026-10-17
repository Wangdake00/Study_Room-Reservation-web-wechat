<template>
  <div class="violation-manage">
    <div class="header">
      <h1 class="page-title">违规管理</h1>
    </div>

    <div class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>学号</th>
            <th>姓名</th>
            <th>类型</th>
            <th>描述</th>
            <th>累计违规</th>
            <th>处理方式</th>
            <th>限制至</th>
            <th>状态</th>
            <th>违规时间</th>
            <th>处理时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="item in violations"
            :key="item.id"
            :class="{ 'warning-row': item.violationCount >= 3 }"
          >
            <td>{{ item.id }}</td>
            <td>{{ item.username }}</td>
            <td>{{ item.realName || '-' }}</td>
            <td>
              <span :class="['type-tag', item.type === 'NO_SHOW' ? 'no-show' : 'occupy']">
                {{ getTypeText(item.type) }}
              </span>
            </td>
            <td class="desc-cell" :title="item.description">{{ item.description || '-' }}</td>
            <td>
              <span :class="['count-tag', item.violationCount >= 3 ? 'danger' : '']">
                {{ item.violationCount != null ? item.violationCount + ' 次' : '-' }}
              </span>
            </td>
            <td>{{ getActionText(item) }}</td>
            <td>{{ item.restrictUntil ? formatDateOnly(item.restrictUntil) : '-' }}</td>
            <td>
              <span :class="['status-tag', item.status === 'PENDING' ? 'pending' : 'processed']">
                {{ item.status === 'PENDING' ? '待处理' : '已处理' }}
              </span>
            </td>
            <td>{{ formatDateTime(item.createdAt) }}</td>
            <td>{{ formatDateTime(item.processedAt) }}</td>
            <td>
              <button
                v-if="item.status === 'PENDING'"
                @click="openProcessDialog(item)"
                class="process-btn"
              >
                处理
              </button>
              <span v-else>-</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showProcessDialog" class="dialog-overlay" @click.self="showProcessDialog = false">
      <div class="dialog">
        <h3>处理违规</h3>
        <div class="form-item">
          <label>违规用户</label>
          <div class="info-text">{{ processTarget.realName }}（{{ processTarget.username }}）</div>
        </div>
        <div class="form-item">
          <label>违规类型</label>
          <div class="info-text">{{ getTypeText(processTarget.type) }}</div>
        </div>
        <div class="form-item">
          <label>违规描述</label>
          <div class="info-text">{{ processTarget.description || '-' }}</div>
        </div>
        <div class="form-item">
          <label>处理方式</label>
          <select v-model="processForm.action">
            <option value="WARN">警告</option>
            <option value="RESTRICT">限制预约</option>
          </select>
        </div>
        <div v-if="processForm.action === 'RESTRICT'" class="form-item">
          <label>限制天数（1-7）</label>
          <input v-model.number="processForm.restrictDays" type="number" min="1" max="7" />
        </div>
        <div class="dialog-footer">
          <button @click="showProcessDialog = false" class="cancel-btn">取消</button>
          <button @click="handleProcess" class="confirm-btn">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { violation } from '../api'

export default {
  name: 'ViolationManage',
  data() {
    return {
      violations: [],
      showProcessDialog: false,
      processTarget: {},
      processForm: {
        action: 'WARN',
        restrictDays: 1
      }
    }
  },
  mounted() {
    this.loadViolations()
  },
  methods: {
    async loadViolations() {
      try {
        const res = await violation.list()
        this.violations = res.data
      } catch (err) {
        console.error('加载违规列表失败', err)
      }
    },
    getTypeText(type) {
      const typeMap = {
        'NO_SHOW': '超时未签到',
        'OCCUPY': '恶意占座'
      }
      return typeMap[type] || type
    },
    getActionText(item) {
      if (!item.action) return '-'
      if (item.action === 'RESTRICT') {
        return item.restrictDays ? `限制预约${item.restrictDays}天` : '限制预约'
      }
      if (item.action === 'WARN') return '警告'
      return item.action
    },
    openProcessDialog(item) {
      this.processTarget = { ...item }
      this.processForm = { action: 'WARN', restrictDays: 1 }
      this.showProcessDialog = true
    },
    async handleProcess() {
      if (this.processForm.action === 'RESTRICT') {
        const days = Number(this.processForm.restrictDays)
        if (!Number.isInteger(days) || days < 1 || days > 7) {
          alert('限制天数必须为 1-7 的整数')
          return
        }
      }
      if (!confirm('确定要处理该违规记录吗？')) return
      try {
        const data = { action: this.processForm.action }
        if (this.processForm.action === 'RESTRICT') {
          data.restrictDays = Number(this.processForm.restrictDays)
        }
        await violation.process(this.processTarget.id, data)
        this.showProcessDialog = false
        this.loadViolations()
        alert('处理成功')
      } catch (err) {
        alert(err.message || '处理失败')
      }
    },
    formatDateTime(dateStr) {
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
.violation-manage {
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

.table-container {
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
  min-width: 1200px;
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

.table tr.warning-row {
  background: #fdecea;
}

.table tr.warning-row:hover {
  background: #fbdeda;
}

.desc-cell {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.type-tag {
  padding: 4px 10px;
  border-radius: 3px;
  font-size: 12px;
}

.type-tag.no-show {
  background: #e67e22;
  color: white;
}

.type-tag.occupy {
  background: #8e44ad;
  color: white;
}

.count-tag {
  padding: 4px 10px;
  border-radius: 3px;
  font-size: 12px;
  background: #ecf0f1;
  color: #555;
}

.count-tag.danger {
  background: #e74c3c;
  color: white;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 3px;
  font-size: 12px;
}

.status-tag.pending {
  background: #f39c12;
  color: white;
}

.status-tag.processed {
  background: #2ecc71;
  color: white;
}

.process-btn {
  padding: 6px 15px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 12px;
}

.process-btn:hover {
  background: #2980b9;
}

.info-text {
  width: 100%;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 5px;
  font-size: 14px;
  color: #333;
  box-sizing: border-box;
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
  width: 420px;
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
