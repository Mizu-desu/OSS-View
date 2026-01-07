<template>
  <div class="user-center">
    <div class="page-container">
      <!-- 页面头部 -->
      <div class="page-header">
        <el-button icon="ArrowLeft" @click="goBack" class="back-btn">
          返回
        </el-button>
        <div class="header-title">
          <el-icon :size="24" class="title-icon"><User /></el-icon>
          <h1>个人中心</h1>
        </div>
      </div>

      <!-- 用户信息卡片 -->
      <div class="content-wrapper">
        <!-- 头像卡片 -->
        <el-card class="profile-card">
          <div class="profile-header">
            <div class="avatar-wrapper">
              <el-avatar :size="100" :src="userInfo?.avatar" class="user-avatar">
                <el-icon :size="50"><User /></el-icon>
              </el-avatar>
              <div class="avatar-badge">
                <el-icon><Check /></el-icon>
              </div>
            </div>
            <div class="profile-info">
              <h2 class="profile-name">{{ userInfo?.username }}</h2>
              <div class="profile-role">
                <el-tag v-if="userInfo?.role === 'admin'" type="danger" effect="dark" size="large">
                  <el-icon><Star /></el-icon>
                  <span>管理员</span>
                </el-tag>
                <el-tag v-else type="success" effect="dark" size="large">
                  <el-icon><User /></el-icon>
                  <span>普通用户</span>
                </el-tag>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 详细信息卡片 -->
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon class="card-icon"><InfoFilled /></el-icon>
                <span>详细信息</span>
              </div>
            </div>
          </template>
          
          <div class="info-grid">
            <div class="info-item">
              <div class="info-label">
                <el-icon><User /></el-icon>
                <span>用户名</span>
              </div>
              <div class="info-value">{{ userInfo?.username }}</div>
            </div>
            
            <div class="info-item">
              <div class="info-label">
                <el-icon><Message /></el-icon>
                <span>邮箱</span>
              </div>
              <div class="info-value">
                {{ userInfo?.email || '未设置' }}
              </div>
            </div>
            
            <div class="info-item">
              <div class="info-label">
                <el-icon><Key /></el-icon>
                <span>用户ID</span>
              </div>
              <div class="info-value mono">{{ userInfo?.id || '-' }}</div>
            </div>
            
            <div class="info-item">
              <div class="info-label">
                <el-icon><Calendar /></el-icon>
                <span>注册时间</span>
              </div>
              <div class="info-value">{{ formatDate(userInfo?.createdAt) }}</div>
            </div>
          </div>
        </el-card>

        <!-- 快捷操作卡片 -->
        <el-card class="actions-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon class="card-icon"><Setting /></el-icon>
                <span>快捷操作</span>
              </div>
            </div>
          </template>
          
          <div class="actions-grid">
            <div class="action-item" @click="goToFiles">
              <el-icon :size="32" class="action-icon"><Folder /></el-icon>
              <div class="action-text">
                <h3>我的文件</h3>
                <p>管理上传的文件</p>
              </div>
              <el-icon class="action-arrow"><ArrowRight /></el-icon>
            </div>
            
            <div class="action-item" @click="handleLogout">
              <el-icon :size="32" class="action-icon logout-icon"><SwitchButton /></el-icon>
              <div class="action-text">
                <h3>退出登录</h3>
                <p>安全退出当前账户</p>
              </div>
              <el-icon class="action-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessageBox, ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const userInfo = computed(() => authStore.userInfo)

const goBack = () => {
  router.back()
}

const goToFiles = () => {
  router.push('/user/files')
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    
    await authStore.logout()
    ElMessage.success('退出成功')
    router.push('/login')
  } catch (error) {
    // 用户取消
  }
}

const formatDate = (date) => {
  if (!date) return '未知'
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}
</script>

<style scoped>
/* ============ 基础布局 ============ */
.user-center {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  animation: fadeIn 0.6s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px;
}

/* ============ 页面头部 ============ */
.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 32px;
  animation: slideInDown 0.6s ease-out;
}

@keyframes slideInDown {
  from {
    opacity: 0;
    transform: translateY(-30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.back-btn {
  border-radius: 12px;
  transition: all 0.3s;
}

.back-btn:hover {
  transform: translateX(-5px);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  color: #667eea;
}

.header-title h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
}

/* ============ 内容区域 ============ */
.content-wrapper {
  display: grid;
  gap: 24px;
  grid-template-columns: 1fr 2fr;
}

/* ============ 头像卡片 ============ */
.profile-card {
  grid-row: 1 / 3;
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: #ffffff;
}

.profile-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.profile-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
  text-align: center;
}

.avatar-wrapper {
  position: relative;
  margin-bottom: 24px;
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: 4px solid #f0f0f0;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
}

.avatar-wrapper:hover .user-avatar {
  transform: scale(1.05);
  box-shadow: 0 6px 24px rgba(102, 126, 234, 0.3);
}

.avatar-badge {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 32px;
  height: 32px;
  background: #10b981;
  border-radius: 50%;
  border: 3px solid #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ffffff;
  font-size: 16px;
}

.profile-info {
  width: 100%;
}

.profile-name {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 16px 0;
  color: #1a1a1a;
}

.profile-role :deep(.el-tag) {
  border-radius: 20px;
  padding: 8px 20px;
  font-weight: 600;
  border: none;
}

/* ============ 详细信息卡片 ============ */
.info-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.info-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.card-icon {
  color: #667eea;
}

.info-grid {
  display: grid;
  gap: 20px;
}

.info-item {
  padding: 16px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-radius: 12px;
  transition: all 0.3s;
}

.info-item:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  transform: translateX(5px);
}

.info-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
  font-weight: 600;
}

.info-value {
  font-size: 15px;
  color: var(--text-primary);
  font-weight: 500;
  padding-left: 24px;
}

.info-value.mono {
  font-family: 'Monaco', 'Menlo', 'Courier New', monospace;
  background: rgba(102, 126, 234, 0.1);
  padding: 4px 12px;
  border-radius: 6px;
  display: inline-block;
}

/* ============ 快捷操作卡片 ============ */
.actions-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.actions-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}

.actions-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.action-item:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  transform: translateX(8px);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.15);
}

.action-icon {
  flex-shrink: 0;
  color: #667eea;
  transition: all 0.3s;
}

.logout-icon {
  color: #ef4444;
}

.action-item:hover .action-icon {
  transform: scale(1.1) rotate(5deg);
}

.action-text {
  flex: 1;
}

.action-text h3 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.action-text p {
  margin: 0;
  font-size: 13px;
  color: var(--text-secondary);
}

.action-arrow {
  color: var(--text-tertiary);
  transition: all 0.3s;
}

.action-item:hover .action-arrow {
  transform: translateX(5px);
  color: #667eea;
}

/* ============ 响应式 ============ */
@media (max-width: 768px) {
  .content-wrapper {
    grid-template-columns: 1fr;
  }
  
  .actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
