import request from './request'

export function pageBooks(params) {
  return request.get('/books', { params })
}

export function getBook(id) {
  return request.get(`/books/${id}`)
}

export function createBook(payload) {
  return request.post('/books', payload)
}

export function updateBook(id, payload) {
  return request.put(`/books/${id}`, payload)
}

export function deleteBook(id) {
  return request.delete(`/books/${id}`)
}

export function uploadBookCover(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/book-cover', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

