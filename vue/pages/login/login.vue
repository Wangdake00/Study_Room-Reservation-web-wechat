<template>
  <view class="login-page">
    <view class="form-card">
      <text class="system-title">自习室预约</text>
      
      <view v-if="activeTab === 0" class="form-content">
        <input 
          class="form-input" 
          v-model="loginForm.username" 
          placeholder="登录账号"
        />
        <input 
          class="form-input" 
          v-model="loginForm.password" 
          type="password"
          placeholder="登录密码"
        />
        <view class="register-link" @click="activeTab = 1">
          <text>还没有账号？立即注册</text>
        </view>
        <button class="submit-btn" @click="doLogin">登录</button>
      </view>

      <view v-if="activeTab === 1" class="form-content">
        <input 
          class="form-input" 
          v-model="registerForm.username" 
          placeholder="设置账号"
        />
        <input 
          class="form-input" 
          v-model="registerForm.password" 
          type="password"
          placeholder="设置密码"
        />
        <input 
          class="form-input" 
          v-model="registerForm.confirmPassword" 
          type="password"
          placeholder="确认密码"
        />
        <view class="register-link" @click="activeTab = 0">
          <text>已有账号？立即登录</text>
        </view>
        <button class="submit-btn" @click="doRegister">注册</button>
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
      activeTab: 0,
      loginForm: {
        username: '',
        password: ''
      },
      registerForm: {
        username: '',
        password: '',
        confirmPassword: ''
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
          title: '请输入账号和密码',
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
    async doRegister() {
      if (!this.registerForm.username || !this.registerForm.password || !this.registerForm.confirmPassword) {
        uni.showToast({
          title: '请填写完整信息',
          icon: 'none'
        })
        return
      }
      
      if (this.registerForm.password !== this.registerForm.confirmPassword) {
        uni.showToast({
          title: '两次输入的密码不一致',
          icon: 'none'
        })
        return
      }
      
      try {
        uni.showLoading({ title: '注册中...' })
        await api.user.register({
          username: this.registerForm.username,
          password: this.registerForm.password
        })
        uni.hideLoading()
        uni.showToast({
          title: '注册成功，请登录',
          icon: 'success'
        })
        this.activeTab = 0
        this.loginForm.username = this.registerForm.username
      } catch (err) {
        uni.hideLoading()
        console.error('注册失败:', err)
        uni.showToast({
          title: err?.message || '注册失败',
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

.register-link {
  text-align: center;
  font-size: 26rpx;
  color: #666;
  margin-top: 10rpx;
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
