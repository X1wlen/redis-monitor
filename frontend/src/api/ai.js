import request from './request'

export function chat(data) {
  return request.post('/ai/chat', data)
}

export function checkHealth() {
  return request.get('/ai/health')
}

export function analyzeSlow(id) {
  return request.get('/ai/analyze/slow', {
    params: id ? { id } : {},
    silent: true
  })
}
