import { api } from './index.js'

export function listRunningActivities(params = {}) {
  return api.get('/api/user/activities', params)
}

export function createOrder(data) {
  return api.post('/api/user/orders', data)
}

export function listMyOrders(userId, params = {}) {
  return api.get(`/api/user/${userId}/orders`, params)
}

export function payOrder(orderId) {
  return api.post(`/api/user/orders/${orderId}/pay`)
}

export function cancelOrder(orderId) {
  return api.post(`/api/user/orders/${orderId}/cancel`)
}

export function requestRefund(orderId, reason) {
  return api.post(`/api/user/orders/${orderId}/refund`, { reason })
}

export function listOrderPayments(orderId, params = {}) {
  return api.get(`/api/user/orders/${orderId}/payments`, params)
}

export function listMyRefunds(userId, params = {}) {
  return api.get(`/api/user/${userId}/refunds`, params)
}
