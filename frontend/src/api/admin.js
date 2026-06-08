import request from '@/utils/request'

export function getUserList(params) {
  return request({ url: '/admin/users', method: 'get', params })
}

export function toggleUserStatus(id, status) {
  return request({ url: `/admin/users/${id}/status`, method: 'put', params: { status } })
}

export function resetUserPassword(id) {
  return request({ url: `/admin/users/${id}/reset-pwd`, method: 'put' })
}

export function getPendingSupply(params) {
  return request({ url: '/admin/supply/pending', method: 'get', params })
}

export function approveSupply(id) {
  return request({ url: `/admin/supply/${id}/approve`, method: 'put' })
}

export function rejectSupply(id) {
  return request({ url: `/admin/supply/${id}/reject`, method: 'put' })
}

export function getDashboard() {
  return request({ url: '/admin/dashboard', method: 'get' })
}
