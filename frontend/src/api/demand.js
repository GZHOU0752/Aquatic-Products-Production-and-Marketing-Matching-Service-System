import request from '@/utils/request'

export function getDemandList(params) {
  return request({ url: '/demand/list', method: 'get', params })
}

export function getDemandDetail(id) {
  return request({ url: `/demand/${id}`, method: 'get' })
}

export function publishDemand(data) {
  return request({ url: '/demand/publish', method: 'post', data })
}

export function updateDemand(id, data) {
  return request({ url: `/demand/${id}`, method: 'put', data })
}

export function closeDemand(id) {
  return request({ url: `/demand/${id}/close`, method: 'put' })
}
