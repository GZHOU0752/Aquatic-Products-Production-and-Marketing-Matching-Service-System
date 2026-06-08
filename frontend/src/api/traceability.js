import request from '@/utils/request'

export function getTraceability(supplyId) {
  return request({ url: `/traceability/supply/${supplyId}`, method: 'get' })
}

export function saveTraceability(data) {
  return request({ url: '/traceability/save', method: 'post', data })
}
