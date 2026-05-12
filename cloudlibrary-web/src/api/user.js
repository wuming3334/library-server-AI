import request from './request'

export function updateMe(payload) {
  return request.put('/users/me', payload)
}

export function pageUsers(params) {
  return request.get('/users', { params })
}

export function createUser(payload) {
  return request.post('/users', payload)
}

export function updateUserStatus(id, status) {
  return request.put(`/users/${id}/status`, null, {
    params: { status },
  })
}

