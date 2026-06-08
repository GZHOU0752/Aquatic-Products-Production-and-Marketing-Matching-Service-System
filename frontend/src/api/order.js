import request from '@/utils/request'

export function createOrder(data) {
  return request({ url: '/order/create', method: 'post', data })
}

export function confirmOrder(id) {
  return request({ url: `/order/${id}/confirm`, method: 'put' })
}

export function completeOrder(id) {
  return request({ url: `/order/${id}/complete`, method: 'put' })
}

export function cancelOrder(id) {
  return request({ url: `/order/${id}/cancel`, method: 'put' })
}

export function getOrderDetail(id) {
  return request({ url: `/order/${id}`, method: 'get' })
}

export function getMyOrders(params) {
  return request({ url: '/order/my', method: 'get', params })
}

export function getOrderStats() {
  return request({ url: '/order/stats', method: 'get' })
}
