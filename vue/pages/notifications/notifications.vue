<template>
  <view class="notifications-page">
    <view class="top-bar">
      <text class="page-title">消息中心</text>
      <text class="read-all-btn" @click="markAllRead">全部已读</text>
    </view>
    
    <view class="notification-list">
      <view 
        v-for="item in notifications" 
        :key="item.id"
        :class="['notification-item', item.isRead ? '' : 'unread']"
        @click="onItemClick(item)"
      >
        <view class="item-header">
          <view class="dot" v-if="!item.isRead"></view>
          <text :class="['item-title', item.isRead ? '' : 'bold']">{{ item.title }}</text>
        </view>
        <text class="item-content">{{ item.content }}</text>
        <text class="item-time">{{ formatTime(item.createdAt) }}</text>
      </view>
      
      <view class="empty-state" v-if="notifications.length === 0">
        <text class="empty-icon">📭</text>
        <text class="empty-text">暂无消息</text>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '@/api/api.js'

export default {
  name: 'Notifications',
  data() {
    return {
      notifications: []
    }
  },
  onShow() {
    this.loadNotifications()
  },
  methods: {
    async loadNotifications() {
      try {
        const res = await api.notification.list()
        console.log('加载消息列表:', res)
        this.notifications = res || []
      } catch (err) {
        console.error('加载消息失败:', err)
        this.notifications = []
      }
    },
    async onItemClick(item) {
      if (item.isRead) return
      try {
        await api.notification.markRead(item.id)
        item.isRead = true
      } catch (err) {
        console.error('标记已读失败:', err)
        uni.showToast({
          title: err?.message || '操作失败',
          icon: 'none'
        })
      }
    },
    async markAllRead() {
      try {
        await api.notification.readAll()
        this.notifications.forEach(item => {
          item.isRead = true
        })
        uni.showToast({ title: '已全部标记为已读', icon: 'success' })
      } catch (err) {
        console.error('全部已读失败:', err)
        uni.showToast({
          title: err?.message || '操作失败',
          icon: 'none'
        })
      }
    },
    formatTime(timeStr) {
      if (!timeStr) return ''
      return String(timeStr).substring(0, 16)
    }
  }
}
</script>

<style scoped>
.notifications-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 30rpx;
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
}

.page-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.read-all-btn {
  font-size: 26rpx;
  color: #1976D2;
  padding: 10rpx 20rpx;
}

.notification-list {
  padding: 0 20rpx;
}

.notification-item {
  background-color: #fff;
  border-radius: 12rpx;
  padding: 25rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}

.notification-item.unread {
  background-color: #e3f2fd;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 10rpx;
}

.dot {
  width: 14rpx;
  height: 14rpx;
  background-color: #f44336;
  border-radius: 50%;
  flex-shrink: 0;
}

.item-title {
  font-size: 28rpx;
  color: #666;
}

.item-title.bold {
  font-weight: bold;
  color: #333;
}

.item-content {
  display: block;
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
  margin-bottom: 10rpx;
}

.item-time {
  display: block;
  font-size: 22rpx;
  color: #999;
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
