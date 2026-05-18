const baseUrl = 'http://localhost:8080/api'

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
    register(data) {
      return request({
        url: '/user/register',
        method: 'POST',
        data: data
      })
    },
    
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
    },
    
    getPoints() {
      return request({
        url: '/user/points',
        method: 'GET'
      })
    },
    
    checkIn() {
      return request({
        url: '/user/checkin',
        method: 'POST'
      })
    },
    
    isTodayCheckedIn() {
      return request({
        url: '/user/today-checked',
        method: 'GET'
      })
    },

    getPointRecords() {
      return request({
        url: '/user/point-records',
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
    
    list(params) {
      return request({
        url: '/reservation/list',
        method: 'GET',
        data: params
      })
    },
    
    get(id) {
      return request({
        url: `/reservation/${id}`,
        method: 'GET'
      })
    },
    
    cancel(id) {
      return request({
        url: `/reservation/${id}/cancel`,
        method: 'POST'
      })
    },
    
    checkIn(id) {
      return request({
        url: `/reservation/${id}/checkin`,
        method: 'POST'
      })
    },
    
    checkOut(id) {
      return request({
        url: `/reservation/${id}/checkout`,
        method: 'POST'
      })
    },
    processExpired() {
      return request({
        url: '/reservation/process-expired',
        method: 'POST'
      })
    }
  },
  
  room: {
    list() {
      return request({
        url: '/room/list',
        method: 'GET'
      })
    },
    
    get(id) {
      return request({
        url: `/room/${id}`,
        method: 'GET'
      })
    },
    
    getSeats(id, date) {
      return request({
        url: `/room/${id}/seats`,
        method: 'GET',
        data: { date: date }
      })
    }
  },
  
  seat: {
    list(roomId, date) {
      return request({
        url: '/seat/list',
        method: 'GET',
        data: { roomId: roomId, date: date }
      })
    },
    
    getStatus(roomId, date) {
      return request({
        url: '/seat/detailed-status',
        method: 'GET',
        data: { roomId: roomId, date: date }
      })
    }
  }
}

export default api