<template>
  <view class="scan-checkin-page">
    <view class="result-card" v-if="scanState === 'success'">
      <text class="result-icon">✅</text>
      <text class="result-title">签到成功</text>
      <view class="result-info">
        <view class="info-row">
          <text class="info-label">自习室</text>
          <text class="info-value">{{ checkinResult.roomName || roomId }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">座位号</text>
          <text class="info-value">{{ checkinResult.seatNumber || seatNumber }}</text>
        </view>
        <view class="info-row" v-if="checkinResult.date">
          <text class="info-label">日期</text>
          <text class="info-value">{{ checkinResult.date }}</text>
        </view>
        <view class="info-row" v-if="checkinResult.timeRange">
          <text class="info-label">时段</text>
          <text class="info-value">{{ checkinResult.timeRange }}</text>
        </view>
      </view>
    </view>

    <view class="result-card" v-if="scanState === 'fail'">
      <text class="result-icon error">❌</text>
      <text class="result-title">签到失败</text>
      <text class="error-text">{{ errorMessage }}</text>
    </view>

    <view class="scan-tip" v-if="scanState === 'scanning'">
      <text class="tip-icon">📷</text>
      <text class="tip-text">正在调起扫码，请对准座位二维码...</text>
    </view>

    <button class="scan-btn" @click="startScan">重新扫码</button>
  </view>
</template>

<script>
import { api } from '@/api/api.js'

export default {
  name: 'ScanCheckin',
  data() {
    return {
      scanState: 'scanning',
      roomId: '',
      seatNumber: '',
      checkinResult: {},
      errorMessage: ''
    }
  },
  onLoad() {
    this.startScan()
  },
  methods: {
    startScan() {
      this.scanState = 'scanning'
      this.errorMessage = ''
      this.checkinResult = {}
      uni.scanCode({
        success: (res) => {
          console.log('扫码结果:', res)
          this.handleScanResult(res.result)
        },
        fail: (err) => {
          console.error('扫码失败:', err)
          this.scanState = 'fail'
          this.errorMessage = '扫码已取消，请重试'
        }
      })
    },
    handleScanResult(content) {
      const parts = String(content || '').split('|')
      if (parts.length < 3 || parts[0] !== 'STUDYROOM' || !parts[1] || !parts[2]) {
        this.scanState = 'fail'
        this.errorMessage = '无效的签到二维码'
        return
      }
      this.roomId = parts[1]
      this.seatNumber = parts[2]
      this.doCheckin()
    },
    async doCheckin() {
      try {
        uni.showLoading({ title: '签到中...' })
        const res = await api.reservation.checkin({
          roomId: this.roomId,
          seatNumber: this.seatNumber
        })
        uni.hideLoading()
        console.log('签到响应:', res)
        this.checkinResult = res || {}
        this.scanState = 'success'
      } catch (err) {
        uni.hideLoading()
        console.error('签到失败:', err)
        this.scanState = 'fail'
        this.errorMessage = err?.message || '签到失败'
      }
    }
  }
}
</script>

<style scoped>
.scan-checkin-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 30rpx;
}

.result-card {
  width: 100%;
  background-color: #fff;
  border-radius: 12rpx;
  padding: 50rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}

.result-icon {
  font-size: 90rpx;
  margin-bottom: 20rpx;
}

.result-icon.error {
  color: #f44336;
}

.result-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
}

.result-info {
  width: 100%;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 28rpx;
  color: #999;
}

.info-value {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.error-text {
  font-size: 28rpx;
  color: #c62828;
  text-align: center;
}

.scan-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
}

.tip-icon {
  font-size: 90rpx;
  margin-bottom: 20rpx;
}

.tip-text {
  font-size: 28rpx;
  color: #999;
}

.scan-btn {
  margin-top: 60rpx;
  width: 80%;
  background-color: #4CAF50;
  color: white;
  font-size: 32rpx;
  height: 90rpx;
  line-height: 90rpx;
  border-radius: 12rpx;
}
</style>
