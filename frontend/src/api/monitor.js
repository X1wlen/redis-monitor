import request from './request'

export function getStats() {
  return request.get('/monitor/stats')
}

export function getQpsTrend(minutes = 60) {
  return request.get('/monitor/qps/trend', { params: { minutes } })
}

export function getThreshold() {
  return request.get('/monitor/threshold')
}

export function updateThreshold(threshold) {
  return request.get('/monitor/threshold/update', { params: { threshold } })
}

export function getSlowLogs() {
  return request.get('/monitor/slow-logs')
}

export function searchSlowLogs(params) {
  return request.get('/monitor/slow-logs/search', { params })
}
