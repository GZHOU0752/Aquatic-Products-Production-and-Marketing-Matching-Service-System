import request from '@/utils/request'

export function matchForSupply(supplyId) {
  return request({ url: `/match/supply/${supplyId}`, method: 'get' })
}

export function matchForDemand(demandId) {
  return request({ url: `/match/demand/${demandId}`, method: 'get' })
}

export function getSupplyMatches(supplyId) {
  return request({ url: `/match/supply/${supplyId}/records`, method: 'get' })
}

export function getDemandMatches(demandId) {
  return request({ url: `/match/demand/${demandId}/records`, method: 'get' })
}

export function markMatchViewed(matchId) {
  return request({ url: `/match/${matchId}/view`, method: 'put' })
}

export function markMatchContacted(matchId) {
  return request({ url: `/match/${matchId}/contact`, method: 'put' })
}

export function getRecommendations(limit = 6) {
  return request({ url: '/match/recommend', method: 'get', params: { limit } })
}

export function matchAllForUser() {
  return request({ url: '/match/my-all', method: 'get' })
}
