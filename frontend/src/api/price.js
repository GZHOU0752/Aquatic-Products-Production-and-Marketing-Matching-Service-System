import request from '@/utils/request'

export function getPriceTrends(params) {
  return request({ url: '/price/trend', method: 'get', params })
}

export function getLatestPrices() {
  return request({ url: '/price/latest', method: 'get' })
}

export function getCategories() {
  return request({ url: '/price/categories', method: 'get' })
}

export function getVarieties(category) {
  return request({ url: '/price/varieties', method: 'get', params: { category } })
}

export function getCategoryAvgPrice() {
  return request({ url: '/price/category-avg', method: 'get' })
}
