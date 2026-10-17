<template>
  <div class="dashboard">
    <h1 class="page-title">仪表盘</h1>
    <div class="stats">
      <div class="stat-card">
        <div class="stat-info">
          <div class="stat-value">{{ stats.userCount }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-info">
          <div class="stat-value">{{ stats.roomCount }}</div>
          <div class="stat-label">自习室数量</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-info">
          <div class="stat-value">{{ stats.seatCount }}</div>
          <div class="stat-label">座位总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-info">
          <div class="stat-value">{{ stats.todayReservations }}</div>
          <div class="stat-label">今日预约</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-info">
          <div class="stat-value">{{ stats.todayCheckins }}</div>
          <div class="stat-label">今日签到</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-info">
          <div class="stat-value">{{ stats.todayViolations }}</div>
          <div class="stat-label">今日违规</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-info">
          <div class="stat-value">{{ stats.pendingViolations }}</div>
          <div class="stat-label">待处理违规</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { admin } from '../api'

export default {
  name: 'Dashboard',
  data() {
    return {
      stats: {
        userCount: 0,
        roomCount: 0,
        seatCount: 0,
        todayReservations: 0,
        todayCheckins: 0,
        todayViolations: 0,
        pendingViolations: 0
      }
    }
  },
  mounted() {
    this.loadStats()
  },
  methods: {
    async loadStats() {
      try {
        const res = await admin.dashboard()
        this.stats = res.data
      } catch (err) {
        console.error('加载统计数据失败', err)
      }
    }
  }
}
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
}

.page-title {
  font-size: 24px;
  color: #333;
  margin-bottom: 30px;
}

.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 25px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

@media (max-width: 1024px) {
  .stats {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .stats {
    grid-template-columns: 1fr;
  }
}
</style>
