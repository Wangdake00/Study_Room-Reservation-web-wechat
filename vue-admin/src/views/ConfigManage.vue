<template>
  <div class="config-manage">
    <div class="header">
      <h1 class="page-title">系统配置</h1>
    </div>

    <div class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>配置项</th>
            <th>配置值</th>
            <th>说明</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in configs" :key="item.id">
            <td>{{ item.configKey }}</td>
            <td>
              <input v-model="item.editValue" type="number" min="0" class="value-input" />
            </td>
            <td>{{ item.description || '-' }}</td>
            <td>
              <button @click="handleSave(item)" class="save-btn">保存</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
import { config } from '../api'

export default {
  name: 'ConfigManage',
  data() {
    return {
      configs: []
    }
  },
  mounted() {
    this.loadConfigs()
  },
  methods: {
    async loadConfigs() {
      try {
        const res = await config.list()
        this.configs = (res.data || []).map(item => ({
          ...item,
          editValue: item.configValue
        }))
      } catch (err) {
        console.error('加载配置失败', err)
      }
    },
    async handleSave(item) {
      if (item.editValue === '' || item.editValue === null || isNaN(Number(item.editValue))) {
        alert('请输入有效的配置值')
        return
      }
      try {
        await config.update({ configKey: item.configKey, configValue: item.editValue })
        alert('保存成功')
        this.loadConfigs()
      } catch (err) {
        alert(err.message || '保存失败')
      }
    }
  }
}
</script>

<style scoped>
.config-manage {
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

.value-input {
  width: 120px;
  padding: 8px 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 14px;
}

.save-btn {
  padding: 6px 15px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 12px;
}

.save-btn:hover {
  background: #2980b9;
}
</style>
