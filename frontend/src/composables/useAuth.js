import { reactive } from 'vue'

const state = reactive({
  token: localStorage.getItem('gb_token') || '',
  role: localStorage.getItem('gb_role') || '',
  userId: localStorage.getItem('gb_userId') || '',
  username: localStorage.getItem('gb_username') || ''
})

export function useAuth() {
  function login(token, role, userId, username) {
    localStorage.setItem('gb_token', token)
    localStorage.setItem('gb_role', role)
    localStorage.setItem('gb_userId', userId)
    localStorage.setItem('gb_username', username)
    state.token = token
    state.role = role
    state.userId = userId
    state.username = username
  }

  function logout() {
    localStorage.clear()
    state.token = ''
    state.role = ''
    state.userId = ''
    state.username = ''
  }

  return { state, login, logout }
}
