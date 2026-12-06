import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'

export const useCartStore = defineStore('cart', () => {
  const count = ref(0)

  async function fetchCount() {
    if (!localStorage.getItem('pet_token')) {
      count.value = 0
      return
    }
    try {
      count.value = await api.cartCount()
    } catch {
      count.value = 0
    }
  }

  async function add(payload: any) {
    const result = await api.cartAdd(payload)
    count.value = result
    ElMessage.success('已加入购物车')
    return result
  }

  return { count, fetchCount, add }
})
