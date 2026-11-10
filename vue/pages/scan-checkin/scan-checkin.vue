<template>
  <view class="scan-page">
    <view v-if="scanState === 'idle'" class="scan-card">
      <view class="scan-visual">
        <view class="scan-visual-box">
          <view class="scan-frame">
            <view class="corner tl"></view>
            <view class="corner tr"></view>
            <view class="corner bl"></view>
            <view class="corner br"></view>
            <view class="scan-line"></view>
          </view>
        </view>
      </view>

      <text class="scan-title">扫描座位二维码</text>
      <text class="scan-desc">将座位上的二维码放入框内，即可完成签到</text>
      <text class="scan-note">请在时段开始后、签到截止前完成</text>

      <button class="primary-btn" @click="startScan">
        <!-- #ifdef H5 -->
        打开摄像头扫码
        <!-- #endif -->
        <!-- #ifndef H5 -->
        开始扫码
        <!-- #endif -->
      </button>

      <!-- #ifdef H5 -->
      <button class="secondary-btn" @click="chooseQrImage">上传二维码图片</button>
      <!-- #endif -->

      <view class="manual-toggle" @click="showManual = !showManual">
        <text>{{ showManual ? '收起手动输入' : '无法扫码？手动输入二维码内容' }}</text>
      </view>

      <view class="manual-box" v-if="showManual">
        <input
          class="manual-input"
          v-model="manualCode"
          placeholder="例如 STUDYROOM|A101|12"
          placeholder-style="color:#a9b1bf"
        />
        <button class="primary-btn small-btn" @click="submitManual">确认签到</button>
      </view>
    </view>

    <view v-if="scanState === 'scanning'" class="scanner-card">
      <view id="scanner-video-box" class="scanner-video"></view>
      <view class="scanner-overlay">
        <view class="scanner-frame">
          <view class="corner tl"></view>
          <view class="corner tr"></view>
          <view class="corner bl"></view>
          <view class="corner br"></view>
          <view class="scan-line"></view>
        </view>
      </view>
      <text class="scanner-tip">将二维码放入框内，保持画面清晰</text>
      <button class="cancel-btn" @click="reset">取消</button>
    </view>

    <view v-if="scanState === 'success'" class="result-card">
      <view class="result-icon success">
        <text class="result-check">✓</text>
      </view>
      <text class="result-title">签到成功</text>
      <text class="result-sub">已为你记录本次入座</text>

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

      <button class="primary-btn" @click="goBack">完成</button>
    </view>

    <view v-if="scanState === 'fail'" class="result-card">
      <view class="result-icon fail">
        <text class="result-mark">!</text>
      </view>
      <text class="result-title">签到失败</text>
      <text class="error-text">{{ errorMessage }}</text>

      <button class="primary-btn" @click="startScan">重新扫码</button>
      <!-- #ifdef H5 -->
      <button class="secondary-btn" @click="chooseQrImage">上传二维码图片</button>
      <!-- #endif -->
      <button class="secondary-btn" @click="reset">返回</button>
    </view>
  </view>
</template>

<script>
import { api } from '@/api/api.js'
// #ifdef H5
import jsQR from '@/common/jsQR.js'
// #endif

export default {
  name: 'ScanCheckin',
  data() {
    return {
      scanState: 'idle',
      roomId: '',
      seatNumber: '',
      checkinResult: {},
      errorMessage: '',
      manualCode: '',
      showManual: false,
      scanTimer: null,
      mediaStream: null,
      lastScanAt: 0
    }
  },
  onUnload() {
    this.stopCamera()
  },
  onHide() {
    this.stopCamera()
  },
  methods: {
    startScan() {
      this.errorMessage = ''
      this.checkinResult = {}
      // #ifdef H5
      this.startH5Scan()
      // #endif
      // #ifndef H5
      this.startNativeScan()
      // #endif
    },
    startNativeScan() {
      this.scanState = 'scanning'
      uni.scanCode({
        success: (res) => {
          this.handleScanResult(res.result)
        },
        fail: () => {
          this.handleScanFail('扫码已取消，请重试')
        }
      })
    },
    startH5Scan() {
      if (typeof jsQR !== 'function') {
        this.handleScanFail('二维码识别组件加载失败，请刷新页面后重试')
        return
      }
      this.scanState = 'scanning'
      this.$nextTick(() => {
        const box = document.getElementById('scanner-video-box')
        if (!box) return
        box.innerHTML = ''

        const video = document.createElement('video')
        video.setAttribute('playsinline', 'true')
        video.muted = true
        video.style.width = '100%'
        video.style.height = '100%'
        video.style.objectFit = 'cover'
        box.appendChild(video)

        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
          this.handleScanFail('当前浏览器不支持摄像头扫码，请改用上传二维码图片')
          return
        }

        navigator.mediaDevices
          .getUserMedia({ video: { facingMode: { ideal: 'environment' } } })
          .then((stream) => {
            this.mediaStream = stream
            video.srcObject = stream
            return video.play()
          })
          .then(() => {
            this.scanVideoFrame(video)
          })
          .catch(() => {
            this.handleScanFail('无法打开摄像头，请检查权限或改用上传二维码图片')
          })
      })
    },
    scanVideoFrame(video) {
      const canvas = document.createElement('canvas')
      const context = canvas.getContext('2d')

      const tick = () => {
        if (this.scanState !== 'scanning') return

        const now = Date.now()
        if (now - this.lastScanAt < 120) {
          this.scanTimer = requestAnimationFrame(tick)
          return
        }
        this.lastScanAt = now

        if (video.readyState === video.HAVE_ENOUGH_DATA && video.videoWidth) {
          const scale = Math.min(1, 640 / video.videoWidth)
          canvas.width = Math.floor(video.videoWidth * scale)
          canvas.height = Math.floor(video.videoHeight * scale)
          context.drawImage(video, 0, 0, canvas.width, canvas.height)
          const imageData = context.getImageData(0, 0, canvas.width, canvas.height)
          const code = jsQR(imageData.data, imageData.width, imageData.height, {
            inversionAttempts: 'dontInvert'
          })
          if (code && code.data) {
            this.handleScanResult(code.data)
            return
          }
        }

        this.scanTimer = requestAnimationFrame(tick)
      }

      this.scanTimer = requestAnimationFrame(tick)
    },
    chooseQrImage() {
      if (typeof jsQR !== 'function') {
        uni.showToast({ title: '二维码识别组件加载失败', icon: 'none' })
        return
      }
      const input = document.createElement('input')
      input.type = 'file'
      input.accept = 'image/*'
      input.onchange = (event) => {
        const file = event.target.files && event.target.files[0]
        if (!file) return

        const reader = new FileReader()
        reader.onload = () => {
          const image = new Image()
          image.onload = () => {
            const canvas = document.createElement('canvas')
            const scale = Math.min(1, 800 / image.width)
            canvas.width = Math.floor(image.width * scale)
            canvas.height = Math.floor(image.height * scale)
            const context = canvas.getContext('2d')
            context.drawImage(image, 0, 0, canvas.width, canvas.height)
            const imageData = context.getImageData(0, 0, canvas.width, canvas.height)
            const code = jsQR(imageData.data, imageData.width, imageData.height, {
              inversionAttempts: 'attemptBoth'
            })
            if (code && code.data) {
              this.handleScanResult(code.data)
            } else {
              this.handleScanFail('未识别到二维码，请换一张清晰的图片')
            }
          }
          image.onerror = () => {
            this.handleScanFail('图片读取失败，请重试')
          }
          image.src = reader.result
        }
        reader.readAsDataURL(file)
      }
      input.click()
    },
    handleScanResult(content) {
      this.stopCamera()
      const parts = String(content || '').split('|')
      if (parts.length < 3 || parts[0] !== 'STUDYROOM' || !parts[1] || !parts[2]) {
        this.handleScanFail('无效的签到二维码，请扫描座位上的二维码')
        return
      }
      this.roomId = parts[1]
      this.seatNumber = parts[2]
      this.doCheckin()
    },
    handleScanFail(message) {
      this.stopCamera()
      this.scanState = 'fail'
      this.errorMessage = message
    },
    async doCheckin() {
      try {
        uni.showLoading({ title: '签到中...' })
        const res = await api.reservation.checkin({
          roomId: this.roomId,
          seatNumber: this.seatNumber
        })
        uni.hideLoading()
        this.checkinResult = res || {}
        this.scanState = 'success'
      } catch (err) {
        uni.hideLoading()
        this.handleScanFail(err?.message || '签到失败')
      }
    },
    submitManual() {
      const content = String(this.manualCode || '').trim()
      if (!content) {
        uni.showToast({
          title: '请输入二维码内容',
          icon: 'none'
        })
        return
      }
      this.handleScanResult(content)
    },
    stopCamera() {
      if (this.scanTimer) {
        cancelAnimationFrame(this.scanTimer)
        this.scanTimer = null
      }
      if (this.mediaStream) {
        this.mediaStream.getTracks().forEach(track => track.stop())
        this.mediaStream = null
      }
      // #ifdef H5
      const box = document.getElementById('scanner-video-box')
      if (box) {
        box.innerHTML = ''
      }
      // #endif
    },
    reset() {
      this.stopCamera()
      this.scanState = 'idle'
      this.errorMessage = ''
      this.manualCode = ''
      this.showManual = false
      this.checkinResult = {}
    },
    goBack() {
      uni.navigateBack({
        fail: () => {
          uni.redirectTo({
            url: '/pages/my-reservations/my-reservations'
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.scan-page {
  min-height: 100vh;
  box-sizing: border-box;
  padding: 24rpx;
  background-color: #f6f8fb;
}

.scan-card,
.result-card {
  background-color: #ffffff;
  border: 1rpx solid #ecf0f5;
  border-radius: 24rpx;
  padding: 48rpx 36rpx 36rpx;
  box-shadow: 0 8rpx 30rpx rgba(31, 41, 55, 0.04);
}

.scan-card {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.scan-visual {
  display: flex;
  justify-content: center;
  margin-bottom: 32rpx;
}

.scan-visual-box {
  width: 240rpx;
  height: 240rpx;
  border-radius: 32rpx;
  background-color: #eaf0ff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.scan-frame {
  position: relative;
  width: 150rpx;
  height: 150rpx;
}

.corner {
  position: absolute;
  width: 26rpx;
  height: 26rpx;
  border: 0 solid #2f6bff;
}

.corner.tl {
  top: 0;
  left: 0;
  border-top-width: 5rpx;
  border-left-width: 5rpx;
  border-top-left-radius: 8rpx;
}

.corner.tr {
  top: 0;
  right: 0;
  border-top-width: 5rpx;
  border-right-width: 5rpx;
  border-top-right-radius: 8rpx;
}

.corner.bl {
  bottom: 0;
  left: 0;
  border-bottom-width: 5rpx;
  border-left-width: 5rpx;
  border-bottom-left-radius: 8rpx;
}

.corner.br {
  bottom: 0;
  right: 0;
  border-bottom-width: 5rpx;
  border-right-width: 5rpx;
  border-bottom-right-radius: 8rpx;
}

.scan-line {
  position: absolute;
  left: 10%;
  right: 10%;
  top: 10%;
  height: 3rpx;
  background-color: #2f6bff;
  box-shadow: 0 0 12rpx rgba(47, 107, 255, 0.8);
  animation: scanMove 2.4s ease-in-out infinite;
}

@keyframes scanMove {
  0% {
    top: 10%;
  }
  50% {
    top: 88%;
  }
  100% {
    top: 10%;
  }
}

.scan-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #1e2633;
}

.scan-desc {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #5c6678;
  text-align: center;
  line-height: 1.6;
}

.scan-note {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #9aa4b2;
  text-align: center;
}

.primary-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  margin-top: 32rpx;
  background-color: #2f6bff;
  color: #ffffff;
  font-size: 28rpx;
  font-weight: 600;
  letter-spacing: 1rpx;
  border: none;
  border-radius: 14rpx;
}

.primary-btn::after {
  border: none;
}

.primary-btn:active {
  background-color: #2557d6;
}

.secondary-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  margin-top: 16rpx;
  background-color: #ffffff;
  color: #5c6678;
  font-size: 28rpx;
  border: 1rpx solid #e3e9f2;
  border-radius: 14rpx;
}

.secondary-btn::after {
  border: none;
}

.secondary-btn:active {
  background-color: #f5f7fa;
}

.manual-toggle {
  margin-top: 28rpx;
  padding: 8rpx;
}

.manual-toggle text {
  font-size: 24rpx;
  color: #8b95a5;
}

.manual-box {
  width: 100%;
  margin-top: 8rpx;
}

.manual-input {
  box-sizing: border-box;
  width: 100%;
  height: 84rpx;
  padding: 0 24rpx;
  background-color: #f5f7fa;
  border-radius: 12rpx;
  font-size: 26rpx;
  color: #1e2633;
}

.small-btn {
  height: 80rpx;
  line-height: 80rpx;
  margin-top: 16rpx;
  font-size: 28rpx;
}

.scanner-card {
  position: relative;
  overflow: hidden;
  background-color: #0f1c2b;
  border-radius: 24rpx;
  padding-bottom: 24rpx;
}

.scanner-video {
  width: 100%;
  height: 520rpx;
  overflow: hidden;
  background-color: #0f1c2b;
}

.scanner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 520rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.scanner-overlay .scanner-frame {
  width: 380rpx;
  height: 380rpx;
}

.scanner-overlay .corner {
  width: 36rpx;
  height: 36rpx;
  border-color: #ffffff;
}

.scanner-overlay .corner.tl {
  border-top-width: 6rpx;
  border-left-width: 6rpx;
}

.scanner-overlay .corner.tr {
  border-top-width: 6rpx;
  border-right-width: 6rpx;
}

.scanner-overlay .corner.bl {
  border-bottom-width: 6rpx;
  border-left-width: 6rpx;
}

.scanner-overlay .corner.br {
  border-bottom-width: 6rpx;
  border-right-width: 6rpx;
}

.scanner-overlay .scan-line {
  height: 3rpx;
  background-color: #4c8dff;
  box-shadow: 0 0 16rpx rgba(76, 141, 255, 0.9);
}

.scanner-tip {
  display: block;
  padding: 20rpx 0 4rpx;
  text-align: center;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.7);
}

.cancel-btn {
  margin: 16rpx 32rpx 0;
  height: 76rpx;
  line-height: 76rpx;
  background-color: transparent;
  color: #ffffff;
  font-size: 26rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.3);
  border-radius: 12rpx;
}

.cancel-btn::after {
  border: none;
}

.result-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 56rpx 40rpx 36rpx;
}

.result-icon {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
}

.result-icon.success {
  background-color: #ecfdf3;
}

.result-icon.fail {
  background-color: #fef3f2;
}

.result-check {
  font-size: 60rpx;
  font-weight: 700;
  color: #12b76a;
}

.result-mark {
  font-size: 56rpx;
  font-weight: 700;
  color: #f04438;
}

.result-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #1e2633;
}

.result-sub {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #8b95a5;
}

.error-text {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #f04438;
  text-align: center;
  line-height: 1.6;
}

.result-info {
  width: 100%;
  margin-top: 24rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f2f4f7;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 26rpx;
  color: #8b95a5;
}

.info-value {
  font-size: 26rpx;
  font-weight: 500;
  color: #1e2633;
}
</style>
