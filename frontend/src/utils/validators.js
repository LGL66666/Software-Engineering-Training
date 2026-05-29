export function required(value, label) {
  if (value == null || (typeof value === 'string' && value.trim() === '')) {
    return (label || '此项') + '不能为空'
  }
  return ''
}

export function positiveNumber(value, label) {
  if (value == null || value === '') return ''
  const n = Number(value)
  if (isNaN(n) || n <= 0) {
    return (label || '此项') + '必须为正数'
  }
  return ''
}

export function nonNegativeNumber(value, label) {
  if (value == null || value === '') return ''
  const n = Number(value)
  if (isNaN(n) || n < 0) {
    return (label || '此项') + '不能为负数'
  }
  return ''
}

export function rateRange(value) {
  if (value == null || value === '') return ''
  const n = Number(value)
  if (isNaN(n) || n < 0 || n > 1) {
    return '佣金比例必须在 0 到 1 之间'
  }
  return ''
}

export function dateRange(start, end) {
  if (!start || !end) return ''
  if (new Date(start) >= new Date(end)) {
    return '结束时间必须晚于开始时间'
  }
  return ''
}
