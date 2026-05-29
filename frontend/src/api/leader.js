import { api } from './index.js'

export function listLeaderOrders(leaderId, params = {}) {
  return api.get(`/api/leader/${leaderId}/orders`, params)
}

export function verifyOrder(orderId, verifyCode) {
  return api.post(`/api/leader/orders/${orderId}/verify`, { verifyCode })
}

export function listLeaderCommissions(leaderId, params = {}) {
  return api.get(`/api/leader/${leaderId}/commissions`, params)
}
