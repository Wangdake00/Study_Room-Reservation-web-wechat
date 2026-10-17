<template>
  <view class="login-page">
    <view class="form-card">
      <text class="system-title">自习室预约</text>
      
      <view class="form-content">
        <input 
          class="form-input" 
          v-model="loginForm.username" 
          placeholder="请输入学号"
        />
        <input 
          class="form-input" 
          v-model="loginForm.password" 
          type="password"
          placeholder="请输入密码"
        />
        <button class="submit-btn" @click="doLogin">登录</button>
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
  min-height: 100vh;
  background: linear-gradient(180deg, #64b5f6 0%, #90caf9 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60rpx 50rpx;
}

.form-card {
  width: 100%;
  background-color: rgba(227, 242, 253, 0.7);
  border-radius: 16rpx;
  padding: 60rpx 50rpx 50rpx;
}

.system-title {
  display: block;
  text-align: center;
  font-size: 40rpx;
  color: #333;
  font-weight: 500;
  margin-bottom: 70rpx;
}

.form-content {
  display: flex;
  flex-direction: column;
  gap: 35rpx;
}

.form-input {
  background-color: #fff;
  border-radius: 8rpx;
  padding: 25rpx 30rpx;
  font-size: 30rpx;
}

.submit-btn {
  margin-top: 30rpx;
  background-color: #00b0ff;
  color: #fff;
  font-size: 32rpx;
  border: none;
  border-radius: 12rpx;
  height: 90rpx;
  line-height: 90rpx;
}
</style>
