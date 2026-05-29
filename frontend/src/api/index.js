async function request(path, options = {}) {
  const token = localStorage.getItem('gb_token')
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers
  }
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  const response = await fetch(path, { ...options, headers })
  const payload = await response.json()

  if (payload.code !== 0) {
    if (payload.code === 401 || payload.code === 403) {
      localStorage.clear()
      window.location.href = '/login'
      return Promise.reject(new Error('Authentication required'))
    }
    throw new Error(payload.message || 'Request failed')
  }
  return payload.data
}

export const api = {
  get(path, params = {}) {
    const filtered = Object.entries(params).filter(([, v]) => v !== '' && v != null)
    const query = new URLSearchParams(filtered).toString()
    return request(query ? `${path}?${query}` : path)
  },
  post(path, body) {
    return request(path, { method: 'POST', body: JSON.stringify(body) })
  },
  put(path, body) {
    return request(path, { method: 'PUT', body: JSON.stringify(body) })
  }
}
