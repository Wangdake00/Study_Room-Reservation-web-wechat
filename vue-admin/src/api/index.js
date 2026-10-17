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

export const seat = {
  list(roomId) {
    return request.get('/admin/seats', { params: { roomId } })
  },
  create(data) {
    return request.post('/admin/seats', data)
  },
  batchImport(data) {
    return request.post('/admin/seats/batch-import', data)
  },
  toggle(id) {
    return request.put(`/admin/seats/${id}/toggle`)
  },
  delete(id) {
    return request.delete(`/admin/seats/${id}`)
  }
}

export const slot = {
  list() {
    return request.get('/slot/list')
  },
  create(data) {
    return request.post('/slot/create', data)
  },
  update(id, data) {
    return request.put(`/slot/${id}`, data)
  },
  toggle(id) {
    return request.put(`/slot/${id}/toggle`)
  },
  delete(id) {
    return request.delete(`/slot/${id}`)
  }
}

export const config = {
  list() {
    return request.get('/config/list')
  },
  update(data) {
    return request.put('/config/update', data)
  }
}

export const violation = {
  list() {
    return request.get('/violation/list')
  },
  process(id, data) {
    return request.post(`/violation/${id}/process`, data)
  }
}

export const stats = {
  usage(start, end) {
    return request.get('/stats/usage', { params: { start, end } })
  }
}

export const reservation = {
  list() {
    return request.get('/admin/reservations')
  },
  delete(id) {
    return request.delete(`/admin/reservations/${id}`)
  },
  cleanup() {
    return request.post('/reservation/cleanup')
  }
}
