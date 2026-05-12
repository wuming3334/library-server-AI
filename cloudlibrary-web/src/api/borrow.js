import request from './request'

export function borrowBook(bookId) {
  return request.post(`/borrow/${bookId}`)
}

export function myRecords(params) {
  return request.get('/records/my', { params })
}

export function allRecords(params) {
  return request.get('/records/all', { params })
}

export function returnRecord(recordId) {
  return request.put(`/records/return/${recordId}`)
}

export function forceReturnRecord(recordId) {
  return request.put(`/records/force-return/${recordId}`)
}

