import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { api } from '../api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('pet_token') || '')
  const user = ref<any>(JSON.parse(localStorage.getItem('pet_user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const nickname = computed(() => user.value?.nickname || '未登录')

  function persist() {
    if (token.value) {
      localStorage.setItem('pet_token', token.value)
    } else {
      localStorage.removeItem('pet_token')
    }
    if (user.value) {
      localStorage.setItem('pet_user', JSON.stringify(user.value))
    } else {
      localStorage.removeItem('pet_user')
    }
  }

  async function login(payload: { username: string; password: string }) {
    const data = await api.login(payload)
    token.value = data.token
    user.value = data.user
    persist()
    return data
  }

  async function register(payload: any) {
    const data = await api.register(payload)
    token.value = data.token
    user.value = data.user
    persist()
    return data
  }

  async function fetchMe() {
    if (!token.value) return null
    const data = await api.me()
    user.value = data
    persist()
    return data
  }

  function logout() {
    token.value = ''
    user.value = null
    persist()
  }

  return { token, user, isLoggedIn, nickname, login, register, fetchMe, logout }
})
