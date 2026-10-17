<template>
  <div class="stats-manage">
    <div class="header">
      <h1 class="page-title">使用率统计</h1>
      <div class="actions">
        <input v-model="startDate" type="date" class="date-input" />
        <span class="date-sep">至</span>
        <input v-model="endDate" type="date" class="date-input" />
        <button @click="loadStats" class="query-btn">查询</button>
      </div>
    </div>

    <div class="charts">
      <div class="chart-card">
        <h3>各房间使用率</h3>
        <div ref="barChart" class="chart"></div>
      </div>
      <div class="chart-card">
        <h3>每日使用率趋势</h3>
        <div ref="lineChart" class="chart"></div>
      </div>
    </div>

    <div class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>房间</th>
            <th>已签到人次</th>
            <th>容量</th>
            <th>使用率</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in summary" :key="item.roomId">
            <td>{{ item.roomName }}</td>
            <td>{{ item.checkins }}</td>
            <td>{{ item.capacity }}</td>
            <td>{{ item.rate }}%</td>
          </tr>
          <tr v-if="summary.length === 0">
            <td colspan="4" class="empty-cell">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { stats } from '../api'

export default {
  name: 'StatsManage',
  data() {
    return {
      startDate: '',
      endDate: '',
      summary: [],
      barChartInstance: null,
      lineChartInstance: null
    }
  },
  mounted() {
    this.initDateRange()
    this.loadStats()
    window.addEventListener('resize', this.handleResize)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize)
    if (this.barChartInstance) {
      this.barChartInstance.dispose()
      this.barChartInstance = null
    }
    if (this.lineChartInstance) {
      this.lineChartInstance.dispose()
      this.lineChartInstance = null
    }
  },
  methods: {
    initDateRange() {
      const fmt = d =>
        `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
      const end = new Date()
      const start = new Date()
      start.setDate(start.getDate() - 6)
      this.startDate = fmt(start)
      this.endDate = fmt(end)
    },
    async loadStats() {
      if (!this.startDate || !this.endDate) {
        alert('请选择日期范围')
        return
      }
      try {
        const res = await stats.usage(this.startDate, this.endDate)
        const data = res.data || {}
        this.summary = data.summary || []
        this.$nextTick(() => {
          this.renderCharts(data.daily || [])
        })
      } catch (err) {
        console.error('加载统计数据失败', err)
        alert(err.message || '加载统计数据失败')
      }
    },
    renderCharts(daily) {
      if (!this.barChartInstance) {
        this.barChartInstance = echarts.init(this.$refs.barChart)
      }
      if (!this.lineChartInstance) {
        this.lineChartInstance = echarts.init(this.$refs.lineChart)
      }
      this.barChartInstance.setOption({
        tooltip: { trigger: 'axis', formatter: '{b}: {c}%' },
        grid: { left: 50, right: 20, top: 40, bottom: 30 },
        xAxis: { type: 'category', data: this.summary.map(i => i.roomName) },
        yAxis: { type: 'value', name: '使用率(%)' },
        series: [
          {
            name: '使用率',
            type: 'bar',
            data: this.summary.map(i => i.rate),
            itemStyle: { color: '#3498db' },
            barMaxWidth: 40
          }
        ]
      })
      this.lineChartInstance.setOption({
        tooltip: { trigger: 'axis', formatter: '{b}: {c}%' },
        grid: { left: 50, right: 20, top: 40, bottom: 30 },
        xAxis: { type: 'category', data: daily.map(i => i.date) },
        yAxis: { type: 'value', name: '使用率(%)' },
        series: [
          {
            name: '使用率',
            type: 'line',
            data: daily.map(i => i.rate),
            smooth: true,
            itemStyle: { color: '#2ecc71' },
            areaStyle: { color: 'rgba(46, 204, 113, 0.15)' }
          }
        ]
      })
    },
    handleResize() {
      if (this.barChartInstance) this.barChartInstance.resize()
      if (this.lineChartInstance) this.lineChartInstance.resize()
    }
  }
}
</script>

<style scoped>
.stats-manage {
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

.actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.date-input {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 14px;
}

.date-sep {
  font-size: 14px;
  color: #666;
}

.query-btn {
  padding: 10px 20px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
}

.query-btn:hover {
  background: #2980b9;
}

.charts {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.chart-card {
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.chart-card h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 10px;
}

.chart {
  width: 100%;
  height: 350px;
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

.empty-cell {
  text-align: center;
  color: #999;
}

@media (max-width: 1024px) {
  .charts {
    grid-template-columns: 1fr;
  }
}
</style>
