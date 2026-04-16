import { reactive, computed } from 'vue'

const state = reactive({
  token: localStorage.getItem('token') || '',
  username: localStorage.getItem('username') || '',
  role: localStorage.getItem('role') || ''
})

// Login - save to localStorage and update state
export const login = (token, username, role) => {
  localStorage.setItem('token', token)
  localStorage.setItem('username', username)
  localStorage.setItem('role', role)
  state.token = token
  state.username = username
  state.role = role
}

// Logout - clear localStorage and update state
export const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('role')
  state.token = ''
  state.username = ''
  state.role = ''
}

// Check if logged in
export const isLoggedIn = computed(() => !!state.token)

// Get username
export const username = computed(() => state.username || '用户')

// Check if admin
export const isAdmin = computed(() => state.role === 'admin')

// Get role
export const role = computed(() => state.role)

// Export state for direct access
export { state }
