<template>
  <view class="points-detail-page">
    <view class="header">
      <view class="back-btn" @click="goBack">← 返回</view>
      <text class="title">积分明细</text>
      <view class="current-points">
        <text class="label">当前积分</text>
        <text class="value">{{ currentPoints }}</text>
      </view>
    </view>

    <view class="records-list">
      <view v-if="records.length === 0" class="empty">
        <text>暂无积分记录</text>
      </view>

      <view v-for="record in records" :key="record.id" class="record-card">
        <view class="record-left">
          <view :class="['type-tag', record.type === 'EARN' ? 'earn' : 'spend']">
            {{ record.type === 'EARN' ? '获得' : '消耗' }}
          </view>
          <view class="description">{{ record.description }}</view>
          <view class="time">{{ formatTime(record.createdAt) }}</view>
        </view>
        <view :class="['record-right', record.type === 'EARN' ? 'positive' : 'negative']">
          {{ record.type === 'EARN' ? '+' : '-' }}{{ Math.abs(record.points) }}
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '../../api/api.js'

export default {
  name: 'PointsDetail',
  data() {
    return {
      currentPoints: 0,
      records: []
    }
  },
  async onShow() {
    await this.loadPoints()
    await this.loadPointRecords()
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    async loadPoints() {
      try {
        this.currentPoints = await api.user.getPoints()
      } catch (err) {
        console.error('加载积分失败:', err)
      }
    },
    async loadPointRecords() {
      try {
        this.records = await api.user.getPointRecords()
      } catch (err) {
        console.error('加载积分记录失败:', err)
        this.records = []
      }
    },
    formatTime(timeStr) {
      if (!timeStr) return ''
      const date = new Date(timeStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}`
    }
  }
}
</script>

<style scoped>
.points-detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background: #1976d2;
  color: white;
  padding: 20px;
  padding-top: 40px;
}

.back-btn {
  font-size: 16px;
  margin-bottom: 15px;
}

.title {
  font-size: 24px;
  font-weight: bold;
}

.current-points {
  margin-top: 20px;
  text-align: center;
}

.current-points .label {
  font-size: 14px;
  opacity: 0.9;
}

.current-points .value {
  font-size: 48px;
  font-weight: bold;
  display: block;
  margin-top: 5px;
}

.records-list {
  padding: 15px;
}

.empty {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.record-card {
  background: white;
  border-radius: 10px;
  padding: 15px;
  margin-bottom: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.record-left {
  flex: 1;
}

.type-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  margin-bottom: 5px;
}

.type-tag.earn {
  background-color: #e6f7ff;
  color: #1890ff;
}

.type-tag.spend {
  background-color: #fff1f0;
  color: #ff4d4f;
}

.description {
  font-size: 14px;
  color: #333;
  margin-bottom: 3px;
}

.time {
  font-size: 12px;
  color: #999;
}

.record-right {
  font-size: 20px;
  font-weight: bold;
}

.record-right.positive {
  color: #52c41a;
}

.record-right.negative {
  color: #ff4d4f;
}
</style>