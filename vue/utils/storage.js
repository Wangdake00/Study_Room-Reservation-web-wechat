const USER_KEY = 'study_room_user'
const TOKEN_KEY = 'study_room_token'
const LAST_LOGIN_DATE = 'last_login_date'

export const storage = {
  getUser() {
    try {
      const data = uni.getStorageSync(USER_KEY)
      return data ? JSON.parse(data) : null
    } catch (e) {
      return null
    }
  },
  
  setUser(user) {
    uni.setStorageSync(USER_KEY, JSON.stringify(user))
  },
  
  removeUser() {
    uni.removeStorageSync(USER_KEY)
  },
  
  getToken() {
    return uni.getStorageSync(TOKEN_KEY) || ''
  },
  
  setToken(token) {
    uni.setStorageSync(TOKEN_KEY, token)
  },
  
  removeToken() {
    uni.removeStorageSync(TOKEN_KEY)
  },
  
  getLastLoginDate() {
    return uni.getStorageSync(LAST_LOGIN_DATE) || ''
  },
  
  setLastLoginDate(date) {
    uni.setStorageSync(LAST_LOGIN_DATE, date)
  },
  
  isTodayFirstLogin() {
    const today = new Date().toDateString()
    const lastDate = this.getLastLoginDate()
    return lastDate !== today
  },
  
  markTodayLogin() {
    const today = new Date().toDateString()
    this.setLastLoginDate(today)
  },
  
  clearAll() {
    this.removeUser()
    this.removeToken()
    this.setLastLoginDate('')
  }
}

export default storage