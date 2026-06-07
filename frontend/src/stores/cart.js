import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useAuthStore } from './auth'
import {
  getCart as apiGetCart,
  addToCart as apiAddToCart,
  removeFromCart as apiRemoveFromCart,
  updateCartQuantity as apiUpdateQuantity,
  clearCart as apiClearCart
} from '../api'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])
  const totalPrice = ref(0)
  const totalQuantity = ref(0)
  const loading = ref(false)

  const isEmpty = computed(() => items.value.length === 0)

  async function fetchCart() {
    const authStore = useAuthStore()
    if (!authStore.user) return

    loading.value = true
    try {
      const res = await apiGetCart(authStore.user.id)
      items.value = res.data.cartItems || []
      totalPrice.value = res.data.totalPrice || 0
      totalQuantity.value = res.data.totalQuantity || 0
    } catch (error) {
      console.error('Failed to fetch cart:', error)
      items.value = []
      totalPrice.value = 0
      totalQuantity.value = 0
    } finally {
      loading.value = false
    }
  }

  async function addToCart(productId, quantity = 1, options = {}) {
    const authStore = useAuthStore()
    if (!authStore.user) return

    try {
      await apiAddToCart(authStore.user.id, productId, quantity, options)
      await fetchCart()
    } catch (error) {
      console.error('Failed to add to cart:', error)
      throw error
    }
  }

  async function removeFromCart(productId) {
    const authStore = useAuthStore()
    if (!authStore.user) return

    try {
      await apiRemoveFromCart(authStore.user.id, productId)
      await fetchCart()
    } catch (error) {
      console.error('Failed to remove from cart:', error)
      throw error
    }
  }

  async function updateQuantity(productId, quantity) {
    const authStore = useAuthStore()
    if (!authStore.user) return

    try {
      await apiUpdateQuantity(authStore.user.id, productId, quantity)
      await fetchCart()
    } catch (error) {
      console.error('Failed to update quantity:', error)
      throw error
    }
  }

  async function clearCart() {
    const authStore = useAuthStore()
    if (!authStore.user) return

    try {
      await apiClearCart(authStore.user.id)
      items.value = []
      totalPrice.value = 0
      totalQuantity.value = 0
    } catch (error) {
      console.error('Failed to clear cart:', error)
      throw error
    }
  }

  return {
    items,
    totalPrice,
    totalQuantity,
    loading,
    isEmpty,
    fetchCart,
    addToCart,
    removeFromCart,
    updateQuantity,
    clearCart
  }
})
