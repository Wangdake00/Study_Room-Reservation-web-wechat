<template>
  <view class="violations-page">
    <view class="violation-list">
      <view v-for="item in violations" :key="item.id" class="violation-item">
        <view class="item-header">
          <text class="item-type">{{ getTypeText(item.type) }}</text>
          <text :class="['item-status', item.status === 'PENDING' ? 'pending' : 'processed']">
            {{ getStatusText(item.status) }}
          </text>
        </view>
        <text class="item-desc">{{ item.description }}</text>
        <view class="item-footer">
          <text class="item-time">{{ formatTime(item.createdAt) }}</text>
          <text class="item-restrict" v-if="item.restrictUntil">限制预约至 {{ formatDay(item.restrictUntil) }}</text>
        </view>
      </view>
      
      <view class="empty-state" v-if="violations.length === 0">
        <text class="empty-icon">🎉</text>
        <text class="empty-text">暂无违规记录</text>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '@/api/api.js'

export default {
  name: 'MyViolations',
  data() {
    return {
      violations: []
    }
  },
  onShow() {
    this.loadViolations()
  },
  methods: {
    async loadViolations() {
      try {
        const res = await api.violation.mine()
        console.log('加载违规记录:', res)
        this.violations = res || []
      } catch (err) {
        console.error('加载违规记录失败:', err)
        this.violations = []
      }
    },
    getTypeText(type) {
      switch (type) {
        case 'NO_SHOW':
          return '超时未签到'
        case 'OCCUPY':
          return '恶意占座'
        default:
          return type
      }
    },
    getStatusText(status) {
      switch (status) {
        case 'PENDING':
          return '待处理'
        case 'PROCESSED':
          return '已处理'
        default:
          return status
      }
    },
    formatTime(timeStr) {
      if (!timeStr) return ''
      return String(timeStr).substring(0, 16)
    },
    formatDay(dayStr) {
      if (!dayStr) return ''
      return String(dayStr).substring(0, 10)
    }
  }
}
</script>

<style scoped>
.violations-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 30rpx;
}

.violation-list {
  padding: 20rpx;
}

.violation-item {
  background-color: #fff;
  border-radius: 12rpx;
  padding: 25rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15rpx;
  padding-bottom: 15rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.item-type {
  font-size: 30rpx;
  font-weight: bold;
  color: #c62828;
}

.item-status {
  font-size: 24rpx;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
}

.item-status.pending {
  background-color: #fff3e0;
  color: #ff9800;
}

.item-status.processed {
  background-color: #e8f5e9;
  color: #2e7d32;
}

.item-desc {
  display: block;
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
  margin-bottom: 15rpx;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-time {
  font-size: 22rpx;
  color: #999;
}

.item-restrict {
  font-size: 22rpx;
  color: #f44336;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
}
</style>
