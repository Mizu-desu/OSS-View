<template>
  <div class="page-container flex-center error-page">
    <div class="error-content">
      <div class="error-icon">
        <div class="icon-circle">
          <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
          </svg>
        </div>
      </div>
      <h1 class="error-title">404</h1>
      <p class="error-subtitle">抱歉，您访问的页面不存在</p>
      <div class="error-actions">
        <el-button type="primary" size="large" @click="goBack">返回</el-button>
        <el-button size="large" @click="goHome">首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const goBack = () => {
  router.back()
}

const goHome = () => {
  const homePath = authStore.isAuthenticated 
    ? (authStore.isAdmin ? '/admin/dashboard' : '/user/files')
    : '/login'
  router.push(homePath)
}
</script>

<style scoped>
.error-page {
  background: var(--bg-secondary);
}

.error-content {
  text-align: center;
  padding: var(--spacing-xl);
}

.error-icon {
  margin-bottom: var(--spacing-lg);
  display: flex;
  justify-content: center;
}

.icon-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  animation: pulse 2s ease-in-out infinite;
  box-shadow: 0 8px 24px rgba(239, 68, 68, 0.3);
}

.icon-circle svg {
  width: 60px;
  height: 60px;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.error-title {
  font-size: 72px;
  font-weight: 800;
  color: var(--text-primary);
  margin: var(--spacing-lg) 0 var(--spacing-md);
  letter-spacing: -2px;
}

.error-subtitle {
  font-size: 18px;
  color: var(--text-secondary);
  margin-bottom: var(--spacing-xl);
  font-weight: 500;
}

.error-actions {
  display: flex;
  gap: var(--spacing-md);
  justify-content: center;
}
</style>
