import request from './request'

export const admin = {
  login(username, password) {
    return request.post('/user/login', { username, password })
  },
  dashboard() {
    return request.get('/admin/dashboard')
  }
}

export const user = {
  list() {
    return request.get('/admin/users')
  },
  create(data) {
    return request.post('/admin/users', data)
  },
  delete(id) {
    return request.delete(`/admin/users/${id}`)
  },
  adjustPoints(id, points) {
    return request.post(`/admin/users/${id}/adjust-points`, { points })
  }
}

export const seat = {
  list(roomId) {
    return request.get('/admin/seats', { params: { roomId } })
  },
  create(data) {
    return request.post('/admin/seats', data)
  },
  delete(id) {
    return request.delete(`/admin/seats/${id}`)
  },
  toggle(id) {
    return request.put(`/admin/seats/${id}/toggle`)
  }
}

export const reservation = {
  list() {
    return request.get('/admin/reservations')
  },
  delete(id) {
    return request.delete(`/admin/reservations/${id}`)
  }
}

export const room = {
  list() {
    return request.get('/admin/rooms')
  },
  create(data) {
    return request.post('/admin/rooms', data)
  },
  update(id, data) {
    return request.put(`/admin/rooms/${id}`, data)
  },
  delete(id) {
    return request.delete(`/admin/rooms/${id}`)
  }
}

export const pointRecord = {
  list() {
    return request.get('/admin/point-records')
  },
  delete(id) {
    return request.delete(`/admin/point-records/${id}`)
  }
}
