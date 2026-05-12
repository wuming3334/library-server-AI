import request from './request'

export function register(payload) {
  return request.post('/auth/register', payload)
}

export function login(payload) {
  return request.post('/auth/login', payload)
}

export function getInfo() {
  return request.get('/auth/info')
}

export function changePassword(payload) {
  return request.put('/auth/password', payload)
}

