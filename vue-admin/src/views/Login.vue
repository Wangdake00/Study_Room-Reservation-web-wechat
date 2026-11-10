<template>
  <div class="login-container">
    <div class="login-left">
      <div class="brand">
        <div class="brand-logo">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <h1 class="brand-title">校园自习室预约系统</h1>
        <p class="brand-desc">智能座位管理 · 高效学习空间</p>
      </div>
      <div class="features">
        <div class="feature-item">
          <span class="feature-dot"></span>
          <span>实时座位预约与签到</span>
        </div>
        <div class="feature-item">
          <span class="feature-dot"></span>
          <span>违规管理与信用体系</span>
        </div>
        <div class="feature-item">
          <span class="feature-dot"></span>
          <span>数据统计与可视化分析</span>
        </div>
      </div>
      <div class="footer-text">© 2026 Study Room Management System</div>
    </div>

    <div class="login-right">
      <div class="login-box">
        <div class="welcome">
          <h2>管理员登录</h2>
          <p>欢迎回来，请登录以继续</p>
        </div>
        <form @submit.prevent="handleLogin">
          <div class="form-item">
            <label class="form-label">用户名</label>
            <div class="input-wrap">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none">
                <path d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              <input
                v-model="form.username"
                type="text"
                placeholder="请输入用户名"
                class="input"
              />
            </div>
          </div>
          <div class="form-item">
            <label class="form-label">密码</label>
            <div class="input-wrap">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none">
                <rect x="3" y="11" width="18" height="11" rx="2" stroke="currentColor" stroke-width="1.5"/>
                <path d="M7 11V7a5 5 0 0110 0v4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
              </svg>
              <input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                class="input"
              />
            </div>
          </div>
          <p v-if="error" class="error">
            <svg viewBox="0 0 24 24" fill="none">
              <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="1.5"/>
              <path d="M12 8v4M12 16h.01" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
            {{ error }}
          </p>
          <button type="submit" class="btn" :disabled="loading">
            <span v-if="loading" class="loading-spinner"></span>
            {{ loading ? '登录中...' : '登 录' }}
          </button>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { admin } from '../api'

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
        const loginData = response.data
        if (!loginData) {
          this.error = '登录响应数据为空'
          return
        }

        if (!loginData.role || loginData.role.toUpperCase() !== 'ADMIN') {
          this.error = '只有管理员才能登录后台管理系统'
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
  min-height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* ========== 左侧品牌区 ========== */
.login-left {
  flex: 1.1;
  background: linear-gradient(135deg, #1e3a5f 0%, #295282 50%, #1e40af 100%);
  color: white;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 60px 56px;
  position: relative;
  overflow: hidden;
}

.login-left::after {
  content: '';
  position: absolute;
  top: -50%;
  right: -30%;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(255,255,255,0.08) 0%, transparent 70%);
  border-radius: 50%;
}

.brand {
  position: relative;
  z-index: 1;
}

.brand-logo {
  width: 56px;
  height: 56px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
  color: white;
}

.brand-logo svg {
  width: 30px;
  height: 30px;
}

.brand-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 12px;
  letter-spacing: 1px;
}

.brand-desc {
  font-size: 15px;
  opacity: 0.8;
  margin: 0;
  letter-spacing: 0.5px;
}

.features {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  opacity: 0.9;
}

.feature-dot {
  width: 8px;
  height: 8px;
  background: #67b8ff;
  border-radius: 50%;
  flex-shrink: 0;
  box-shadow: 0 0 12px rgba(103, 184, 255, 0.6);
}

.footer-text {
  position: relative;
  z-index: 1;
  font-size: 13px;
  opacity: 0.5;
}

/* ========== 右侧登录区 ========== */
.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  padding: 40px;
}

.login-box {
  width: 100%;
  max-width: 380px;
}

.welcome {
  margin-bottom: 36px;
}

.welcome h2 {
  font-size: 26px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px;
}

.welcome p {
  font-size: 14px;
  color: #94a3b8;
  margin: 0;
}

.form-item {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: #475569;
  margin-bottom: 8px;
}

.input-wrap {
  position: relative;
}

.input-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  width: 18px;
  height: 18px;
  color: #94a3b8;
  pointer-events: none;
}

.input {
  width: 100%;
  padding: 12px 14px 12px 42px;
  border: 1.5px solid #e2e8f0;
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  background: white;
  transition: all 0.25s;
  box-sizing: border-box;
  color: #1e293b;
}

.input::placeholder {
  color: #cbd5e1;
}

.input:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1);
}

.input:focus + .input-icon,
.input-wrap:focus-within .input-icon {
  color: #3b82f6;
}

.error {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #ef4444;
  font-size: 13px;
  margin: 0 0 16px;
  padding: 10px 14px;
  background: #fef2f2;
  border-radius: 8px;
}

.error svg {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
}

.btn {
  width: 100%;
  padding: 13px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s;
  letter-spacing: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  transform: translateY(-1px);
  box-shadow: 0 8px 20px rgba(37, 99, 235, 0.3);
}

.btn:active:not(:disabled) {
  transform: translateY(0);
}

.btn:disabled {
  background: #94a3b8;
  cursor: not-allowed;
}

.loading-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 响应式：小屏隐藏左侧 */
@media (max-width: 768px) {
  .login-left {
    display: none;
  }
}
</style>
