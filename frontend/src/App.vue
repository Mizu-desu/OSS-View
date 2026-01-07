<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

// 应用启动时检查认证状态
onMounted(() => {
  authStore.checkAuth()
})
</script>

<style>
/* App级别样式 */
</style>
