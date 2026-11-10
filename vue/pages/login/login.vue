<template>
  <view class="login-page">
    <view class="content">
      <view class="brand">
        <view class="brand-mark">
          <view class="book">
            <view class="book-spine"></view>
          </view>
        </view>
        <text class="title">自习室预约</text>
        <text class="subtitle">为专注，留一个位置</text>
      </view>

      <view class="card">
        <view class="field">
          <text class="field-label">学号</text>
          <input
            class="field-input"
            v-model="loginForm.username"
            placeholder="请输入学号"
            placeholder-style="color:#a9b1bf"
            confirm-type="next"
          />
        </view>

        <view class="field">
          <text class="field-label">密码</text>
          <input
            class="field-input"
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            placeholder-style="color:#a9b1bf"
            confirm-type="done"
            @confirm="doLogin"
          />
        </view>

        <button class="submit-btn" @click="doLogin">
          <text class="submit-text">登录</text>
        </button>

        <text class="hint">账号由管理员统一开通</text>
      </view>
    </view>
  </view>
</template>

<script>
import { api } from '@/api/api.js'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      }
    }
  },
  onLoad() {
    const existingToken = uni.getStorageSync('token')
    if (existingToken) {
      console.log('已有token，直接跳转到主页面')
      this.navigateToMain()
    }
  },
  methods: {
    async doLogin() {
      if (!this.loginForm.username || !this.loginForm.password) {
        uni.showToast({
          title: '请输入学号和密码',
          icon: 'none'
        })
        return
      }

      try {
        uni.showLoading({ title: '登录中...' })
        const loginResult = await api.user.login(this.loginForm)
        uni.setStorageSync('token', loginResult.token)
        uni.setStorageSync('username', loginResult.username)
        uni.hideLoading()
        uni.showToast({
          title: '登录成功',
          icon: 'success'
        })
        setTimeout(() => {
          this.navigateToMain()
        }, 800)
      } catch (err) {
        uni.hideLoading()
        console.error('登录失败:', err)
        uni.showToast({
          title: err?.message || '登录失败',
          icon: 'none',
          duration: 2500
        })
      }
    },
    navigateToMain() {
      uni.switchTab({
        url: '/pages/index/index',
        fail: () => {
          uni.redirectTo({
            url: '/pages/index/index'
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.login-page {
  position: fixed;
  top: var(--window-top, 0px);
  right: 0;
  bottom: var(--window-bottom, 0px);
  left: 0;
  box-sizing: border-box;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: calc(var(--status-bar-height, 0px) + 48rpx) 48rpx;
  background-color: #f6f8fb;
}

.content {
  width: 100%;
  max-width: 420px;
}

.brand {
  text-align: center;
  margin-bottom: 56rpx;
}

.brand-mark {
  width: 72rpx;
  height: 72rpx;
  margin: 0 auto 24rpx;
  border-radius: 20rpx;
  background-color: #eaf0ff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.book {
  position: relative;
  width: 32rpx;
  height: 26rpx;
  border: 3rpx solid #2f6bff;
  border-radius: 3rpx 6rpx 6rpx 3rpx;
}

.book-spine {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 14rpx;
  width: 3rpx;
  background-color: #2f6bff;
  opacity: 0.8;
}

.title {
  display: block;
  font-size: 52rpx;
  line-height: 1.3;
  letter-spacing: 6rpx;
  font-weight: 600;
  color: #1e2633;
}

.subtitle {
  display: block;
  margin-top: 16rpx;
  font-size: 26rpx;
  letter-spacing: 2rpx;
  color: #8b95a5;
}

.card {
  background-color: #ffffff;
  border: 1rpx solid #ecf0f5;
  border-radius: 24rpx;
  padding: 48rpx 40rpx 40rpx;
  box-shadow: 0 8rpx 30rpx rgba(31, 41, 55, 0.05);
}

.field {
  margin-bottom: 30rpx;
}

.field-label {
  display: block;
  font-size: 24rpx;
  color: #5c6678;
  margin-bottom: 12rpx;
}

.field-input {
  box-sizing: border-box;
  height: 88rpx;
  padding: 0 26rpx;
  font-size: 28rpx;
  color: #1e2633;
  background-color: #f5f7fa;
  border: 2rpx solid transparent;
  border-radius: 14rpx;
}

.field-input:focus {
  background-color: #eef4ff;
  border-color: #bbd2ff;
}

.submit-btn {
  margin-top: 10rpx;
  height: 88rpx;
  border: none;
  border-radius: 14rpx;
  background-color: #2f6bff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.submit-btn::after {
  border: none;
}

.submit-btn:active {
  background-color: #2557d6;
}

.submit-text {
  font-size: 30rpx;
  font-weight: 600;
  letter-spacing: 8rpx;
  color: #ffffff;
  margin-left: 8rpx;
}

.hint {
  display: block;
  margin-top: 26rpx;
  text-align: center;
  font-size: 22rpx;
  letter-spacing: 1rpx;
  color: #9aa4b2;
}
</style>
