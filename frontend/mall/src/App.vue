<script setup lang="ts">
import { onMounted } from 'vue'
import { useUserStore } from './stores/user'
import { useCartStore } from './stores/cart'

const userStore = useUserStore()
const cartStore = useCartStore()

onMounted(async () => {
  if (userStore.token) {
    await userStore.fetchMe().catch(() => {})
    await cartStore.fetchCount().catch(() => {})
  }
})
</script>

<template>
  <router-view />
</template>
