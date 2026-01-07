<template>
  <div class="page-container flex-center error-page">
    <div class="error-content">
      <div class="error-icon">
        <div class="icon-circle">
          <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"/>
          </svg>
        </div>
      </div>
      <h1 class="error-title">403</h1>
      <p class="error-subtitle">抱歉，您没有权限访问此页面</p>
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
  const homePath = authStore.isAdmin ? '/admin/dashboard' : '/user/files'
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
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  animation: pulse 2s ease-in-out infinite;
  box-shadow: 0 8px 24px rgba(245, 158, 11, 0.3);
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
