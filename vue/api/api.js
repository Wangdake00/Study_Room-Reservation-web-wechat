const baseUrl = 'http://localhost:8080/api'

let redirectingToLogin = false

// 登录失效统一处理：清除本地登录信息并跳转登录页
const handleUnauthorized = (message) => {
  uni.removeStorageSync('token')
  uni.removeStorageSync('username')
  if (redirectingToLogin) return
  redirectingToLogin = true
  uni.showToast({ title: message || '登录已过期，请重新登录', icon: 'none' })
  setTimeout(() => {
    uni.reLaunch({
      url: '/pages/login/login',
      complete: () => { redirectingToLogin = false }
    })
  }, 800)
}

const request = (options) => {
  return new Promise((resolve, reject) => {
    uni.request({
      url: `${baseUrl}${options.url}`,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'token': uni.getStorageSync('token') || ''
      },
      success: (res) => {
        console.log('接口响应:', res)
        if (res.statusCode === 200) {
          const result = res.data
          if (result && result.code === 200) {
            resolve(result.data)
          } else if (result && result.code === 401) {
            handleUnauthorized(result.message)
            reject(new Error(result.message || '登录已过期，请重新登录'))
          } else {
            reject(new Error(result?.message || '操作失败'))
          }
        } else {
          reject(new Error(`HTTP错误: ${res.statusCode}`))
        }
      },
      fail: (err) => {
        console.error('网络请求失败:', err)
        reject(err)
      }
    })
  })
}

export const api = {
  user: {
    login(data) {
      return request({
        url: '/user/login',
        method: 'POST',
        data: data
      })
    },

    logout() {
      return request({
        url: '/user/logout',
        method: 'POST'
      })
    },

    getInfo() {
      return request({
        url: '/user/info',
        method: 'GET'
      })
    }
  },

  slot: {
    getEnabled() {
      return request({
        url: '/slot/enabled',
        method: 'GET'
      })
    }
  },

  room: {
    list() {
      return request({
        url: '/room/list',
        method: 'GET'
      })
    }
  },

  reservation: {
    create(data) {
      return request({
        url: '/reservation/create',
        method: 'POST',
        data: data
      })
    },
    getActiveReservations(roomId, date) {
      return request({
        url: '/reservation/active-by-date',
        method: 'GET',
        data: { roomId: roomId, date: date }
      })
    },

    list() {
      return request({
        url: '/reservation/list',
        method: 'GET'
      })
    },

    cancel(id) {
      return request({
        url: `/reservation/${id}/cancel`,
        method: 'POST'
      })
    },

    checkin(data) {
      return request({
        url: '/reservation/checkin',
        method: 'POST',
        data: data
      })
    },

    checkout(id) {
      return request({
        url: `/reservation/${id}/checkout`,
        method: 'POST'
      })
    }
  },

  notification: {
    list() {
      return request({
        url: '/notification/list',
        method: 'GET'
      })
    },

    unreadCount() {
      return request({
        url: '/notification/unread-count',
        method: 'GET'
      })
    },

    markRead(id) {
      return request({
        url: `/notification/${id}/read`,
        method: 'POST'
      })
    },

    readAll() {
      return request({
        url: '/notification/read-all',
        method: 'POST'
      })
    }
  },

  violation: {
    mine() {
      return request({
        url: '/violation/mine',
        method: 'GET'
      })
    }
  }
}

export default api
