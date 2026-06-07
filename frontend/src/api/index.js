import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// Request interceptor: attach JWT token from localStorage
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor: on 401, clear token and redirect to /login
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// ---- Auth ----
export function login(data) {
  return api.post('/auth/login', data)
}

export function register(data) {
  return api.post('/auth/register', data)
}

// ---- Products ----
export function getProducts(params) {
  return api.get('/products', { params })
}

export function getProductById(id) {
  return api.get(`/products/${id}`)
}

export function getProductsByCategory(category) {
  return api.get(`/products/category/${category}`)
}

export function searchProducts(keyword) {
  return api.get('/products/search', { params: { keyword } })
}

// ---- Categories ----
export function getCategories() {
  return api.get('/categories')
}

// ---- Cart ----
export function getCart(userId) {
  return api.get(`/cart/${userId}`)
}

export function addToCart(userId, productId, quantity, options = {}) {
  return api.post(`/cart/${userId}/add`, null, {
    params: {
      productId,
      quantity,
      sugarLevel: options.sugarLevel || undefined,
      cupSize: options.cupSize || undefined,
      toppings: options.toppings || undefined,
      iceLevel: options.iceLevel || undefined
    }
  })
}

export function removeFromCart(userId, productId) {
  return api.delete(`/cart/${userId}/remove`, { params: { productId } })
}

export function updateCartQuantity(userId, productId, quantity) {
  return api.put(`/cart/${userId}/update`, null, { params: { productId, quantity } })
}

export function clearCart(userId) {
  return api.delete(`/cart/${userId}/clear`)
}

// ---- Orders ----
export function createOrder(userId, notes) {
  return api.post(`/orders/${userId}/create`, null, { params: { customerNotes: notes } })
}

export function getUserOrders(userId) {
  return api.get(`/orders/user/${userId}`)
}

export function getAllOrders() {
  return api.get('/admin/orders')
}

// ---- Admin ----
export function getAdminStats() {
  return api.get('/admin/stats')
}

export function getAdminUsers() {
  return api.get('/admin/users')
}

export function getAdminOrders() {
  return api.get('/admin/orders')
}

// ---- Taste Profile ----
export function getTasteProfile(userId) {
  return api.get(`/user/${userId}/taste-profile`)
}

// ---- AI ----
export function aiChat(sessionId, message) {
  return api.post('/ai/chat', { session_id: sessionId, message })
}

export function aiRecommend(city) {
  return api.post('/ai/recommend', { city })
}

export default api
