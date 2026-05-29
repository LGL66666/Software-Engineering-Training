import { api } from './index.js'

export function listProducts(params = {}) {
  return api.get('/api/admin/products', params)
}

export function createProduct(data) {
  return api.post('/api/admin/products', data)
}

export function toggleProductStatus(productId, status) {
  return api.put(`/api/admin/products/${productId}/status`, { status })
}

export function listActivities(params = {}) {
  return api.get('/api/admin/activities', params)
}

export function createActivity(data) {
  return api.post('/api/admin/activities', data)
}

export function closeActivity(activityId) {
  return api.post(`/api/admin/activities/${activityId}/close`)
}

export function setCommissionRule(productId, rate) {
  return api.put(`/api/admin/commission-rules/${productId}`, { rate })
}

export function listCommissions(params = {}) {
  return api.get('/api/admin/commissions', params)
}

export function settleCommissions() {
  return api.post('/api/admin/commissions/settle')
}

export function listOrders(params = {}) {
  return api.get('/api/admin/orders', params)
}

export function listPayments(params = {}) {
  return api.get('/api/admin/payments', params)
}

export function listRefunds(params = {}) {
  return api.get('/api/admin/refunds', params)
}

export function approveRefund(refundId) {
  return api.post(`/api/admin/refunds/${refundId}/approve`)
}
