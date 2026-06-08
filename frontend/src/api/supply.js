import request from '@/utils/request'

export function getSupplyList(params) {
  return request({ url: '/supply/list', method: 'get', params })
}

export function getSupplyDetail(id) {
  return request({ url: `/supply/${id}`, method: 'get' })
}

export function publishSupply(data) {
  return request({ url: '/supply/publish', method: 'post', data })
}

export function updateSupply(id, data) {
  return request({ url: `/supply/${id}`, method: 'put', data })
}

export function offShelfSupply(id) {
  return request({ url: `/supply/${id}/off-shelf`, method: 'put' })
}

export function getHotSupplies(size = 6) {
  return request({ url: '/supply/hot', method: 'get', params: { size } })
}
