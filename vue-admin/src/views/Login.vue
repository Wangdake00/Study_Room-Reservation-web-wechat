<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">自习室系统登录</div>
      <form @submit.prevent="handleLogin">
        <div class="form-item">
          <input
            v-model="form.username"
            type="text"
            placeholder="请输入用户名"
            class="input"
          />
        </div>
        <div class="form-item">
          <input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            class="input"
          />
        </div>
        <button type="submit" class="btn" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
        <p v-if="error" class="error">{{ error }}</p>
      </form>
    </div>
  </div>
</template>

<script>
import { admin } from '../api'
import { useRouter } from 'vue-router'

export default {
  name: 'Login',
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      loading: false,
      error: ''
    }
  },
  methods: {
    async handleLogin() {
      if (!this.form.username || !this.form.password) {
        this.error = '请输入用户名和密码'
        return
      }
      this.loading = true
      this.error = ''
      try {
        localStorage.removeItem('adminToken')
        localStorage.removeItem('adminUsername')
        localStorage.removeItem('adminRole')
        
        const response = await admin.login(this.form.username, this.form.password)
        console.log('Full login response:', response)
        console.log('Response data:', response.data)
        
        const loginData = response.data
        if (!loginData) {
          this.error = '登录响应数据为空'
          return
        }
        
        console.log('User role:', loginData.role)
        
        if (!loginData.role || loginData.role.toUpperCase() !== 'ADMIN') {
          this.error = `只有管理员才能登录后台管理系统`
          return
        }
        
        localStorage.setItem('adminToken', loginData.token)
        localStorage.setItem('adminUsername', loginData.username)
        localStorage.setItem('adminRole', loginData.role)
        this.$router.push('/dashboard')
      } catch (err) {
        console.error('Login error:', err.response || err)
        this.error = err.message || '登录失败，请检查用户名和密码'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-image: url('/images/study_room_bg.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

.login-box {
  width: 380px;
  padding: 0;
  background: white;
  border-radius: 8px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.3);
  overflow: hidden;
}

.login-header {
  background: #4a90d9;
  color: white;
  padding: 16px;
  text-align: center;
  font-size: 18px;
  font-weight: 500;
}

.form-item {
  padding: 0 24px;
  margin-bottom: 16px;
}

.form-item:first-of-type {
  margin-top: 24px;
}

.input {
  width: 100%;
  padding: 12px;
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  font-size: 14px;
  outline: none;
  background: #f8f8f8;
  transition: all 0.3s;
}

.input:focus {
  border-color: #4a90d9;
  background: white;
}

.btn {
  width: calc(100% - 48px);
  margin: 0 24px 24px;
  padding: 12px;
  background: #4a90d9;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s;
}

.btn:hover:not(:disabled) {
  background: #3d7bc6;
}

.btn:disabled {
  background: #95a5a6;
  cursor: not-allowed;
}

.error {
  color: #e74c3c;
  font-size: 13px;
  margin: 0 24px 16px;
  text-align: center;
}
</style>
