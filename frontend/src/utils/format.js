export function formatMoney(value) {
  if (value == null) return '-'
  return Number(value).toFixed(2)
}

export function formatDate(value) {
  if (!value) return '-'
  return value.replace('T', ' ').substring(0, 19)
}

const STATUS_MAP = {
  order: {
    PENDING_PAYMENT: '待支付',
    DEPOSIT_PAID: '已付定金',
    PAID: '已支付',
    VERIFIED: '已核销',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    REFUND_REQUESTED: '退款中',
    REFUNDED: '已退款'
  },
  activity: {
    NOT_STARTED: '未开始',
    RUNNING: '进行中',
    ENDED: '已结束',
    CLOSED: '已关闭',
    SETTLED: '已结算'
  },
  product: {
    ON_SHELF: '上架',
    OFF_SHELF: '下架'
  },
  commission: {
    PENDING: '待核销',
    SETTLEABLE: '可结算',
    SETTLED: '已结算',
    REVERSED: '已冲正'
  },
  payment: {
    SUCCESS: '成功',
    FAILED: '失败',
    PENDING: '处理中'
  },
  refund: {
    REQUESTED: '已申请',
    APPROVED: '已退款',
    REJECTED: '已拒绝'
  }
}

const BADGE_MAP = {
  order: {
    PENDING_PAYMENT: 'badge-warning',
    DEPOSIT_PAID: 'badge-info',
    PAID: 'badge-success',
    VERIFIED: 'badge-info',
    COMPLETED: 'badge-success',
    CANCELLED: 'badge-default',
    REFUND_REQUESTED: 'badge-warning',
    REFUNDED: 'badge-danger'
  },
  activity: {
    NOT_STARTED: 'badge-default',
    RUNNING: 'badge-success',
    ENDED: 'badge-warning',
    CLOSED: 'badge-danger',
    SETTLED: 'badge-info'
  },
  product: {
    ON_SHELF: 'badge-success',
    OFF_SHELF: 'badge-default'
  },
  commission: {
    PENDING: 'badge-warning',
    SETTLEABLE: 'badge-info',
    SETTLED: 'badge-success',
    REVERSED: 'badge-danger'
  },
  payment: {
    SUCCESS: 'badge-success',
    FAILED: 'badge-danger',
    PENDING: 'badge-warning'
  },
  refund: {
    REQUESTED: 'badge-warning',
    APPROVED: 'badge-success',
    REJECTED: 'badge-danger'
  }
}

export function statusLabel(type, status) {
  return (STATUS_MAP[type] && STATUS_MAP[type][status]) || status || '-'
}

export function badgeClass(type, status) {
  return (BADGE_MAP[type] && BADGE_MAP[type][status]) || 'badge-default'
}
