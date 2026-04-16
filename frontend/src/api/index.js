import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000
})

api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

api.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default api

// Auth APIs
export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  logout: () => api.post('/auth/logout')
}

// User APIs
export const userApi = {
  getProfile: () => api.get('/user/profile'),
  updateProfile: (data) => api.put('/user/profile', data),
  changePassword: (data) => api.put('/user/password', data),
  getAddresses: () => api.get('/user/addresses'),
  addAddress: (data) => api.post('/user/addresses', data),
  updateAddress: (id, data) => api.put(`/user/addresses/${id}`, data),
  deleteAddress: (id) => api.delete(`/user/addresses/${id}`),
  setDefaultAddress: (id) => api.put(`/user/addresses/${id}/default`)
}

// Product APIs
export const productApi = {
  getFeatured: () => api.get('/products/featured'),
  search: (keyword) => api.get('/products/search', { params: { keyword } }),
  getByCategory: (categoryId) => api.get(`/products/category/${categoryId}`),
  getDetail: (id) => api.get(`/products/${id}`)
}

// Category APIs
export const categoryApi = {
  getAll: () => api.get('/categories')
}

// Cart APIs
export const cartApi = {
  getCart: () => api.get('/cart'),
  addToCart: (productId, quantity) => api.post('/cart', { productId, quantity }),
  updateQuantity: (id, quantity) => api.put(`/cart/${id}`, { quantity }),
  toggleSelect: (id, selected) => api.put(`/cart/${id}/select`, { selected }),
  selectAll: (selected) => api.put('/cart/selectAll', { selected }),
  removeItem: (id) => api.delete(`/cart/${id}`)
}

// Order APIs
export const orderApi = {
  preview: (data) => api.post('/orders/preview', data),
  create: (data) => api.post('/orders', data),
  getList: (status) => api.get('/orders', { params: { status } }),
  getDetail: (id) => api.get(`/orders/${id}`),
  cancel: (id) => api.put(`/orders/${id}/cancel`),
  confirmReceive: (id) => api.put(`/orders/${id}/receive`),
  pay: (id) => api.post(`/orders/${id}/pay`),
  review: (id, itemId, data) => api.post(`/orders/${id}/review`, { itemId, ...data })
}

// Admin - User APIs
export const adminUserApi = {
  getList: (params) => api.get('/admin/users', { params }),
  getDetail: (id) => api.get(`/admin/users/${id}`),
  updateStatus: (id, status) => api.put(`/admin/users/${id}/status`, { status }),
  getUserOrders: (id, params) => api.get(`/admin/users/${id}/orders`, { params })
}

// Admin - Category APIs
export const adminCategoryApi = {
  getList: () => api.get('/admin/categories'),
  add: (data) => api.post('/admin/categories', data),
  update: (id, data) => api.put(`/admin/categories/${id}`, data),
  delete: (id) => api.delete(`/admin/categories/${id}`)
}

// Admin - Product APIs
export const adminProductApi = {
  getList: (params) => api.get('/admin/products', { params }),
  add: (data) => api.post('/admin/products', data),
  update: (id, data) => api.put(`/admin/products/${id}`, data),
  delete: (id) => api.delete(`/admin/products/${id}`),
  updateStatus: (id, isActive) => api.put(`/admin/products/${id}/status`, { isActive }),
  updateFeatured: (id, isFeatured) => api.put(`/admin/products/${id}/featured`, { isFeatured })
}

// Admin - Order APIs
export const adminOrderApi = {
  getList: (params) => api.get('/admin/orders', { params }),
  getDetail: (id) => api.get(`/admin/orders/${id}`),
  ship: (id, logisticsNo) => api.put(`/admin/orders/${id}/ship`, { logisticsNo }),
  close: (id) => api.put(`/admin/orders/${id}/close`)
}

// Admin - Auth APIs
export const adminAuthApi = {
  login: (data) => api.post('/admin/login', data),
  logout: () => api.post('/admin/logout'),
  changePassword: (data) => api.put('/admin/password', data)
}

// Chat APIs
export const chatApi = {
  send: (messages) => api.post('/chat', { messages }, { timeout: 60000 })
}
