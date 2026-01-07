<template>
  <div class="admin-dashboard">
    <el-container>
      <el-aside width="200px">
        <div class="logo">
          <h3>管理后台</h3>
        </div>
        <el-menu
          :default-active="activeMenu"
          router
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><Odometer /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/files">
            <el-icon><Document /></el-icon>
            <span>文件管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-container>
        <el-header height="60px">
          <div class="header-content">
            <h3>{{ pageTitle }}</h3>
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span class="username">{{ userInfo?.username }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <el-main>
          <div class="stats-container">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card shadow="hover">
                  <div class="stat-card">
                    <div class="stat-icon blue">
                      <el-icon :size="40"><User /></el-icon>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ stats.totalUsers || 0 }}</div>
                      <div class="stat-label">用户总数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              
              <el-col :span="6">
                <el-card shadow="hover">
                  <div class="stat-card">
                    <div class="stat-icon green">
                      <el-icon :size="40"><Document /></el-icon>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ stats.totalFiles || 0 }}</div>
                      <div class="stat-label">文件总数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              
              <el-col :span="6">
                <el-card shadow="hover">
                  <div class="stat-card">
                    <div class="stat-icon purple">
                      <el-icon :size="40"><Coin /></el-icon>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ formatSize(stats.totalUsedStorage) }}</div>
                      <div class="stat-label">总使用量</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              
              <el-col :span="6">
                <el-card shadow="hover">
                  <div class="stat-card">
                    <div class="stat-icon orange">
                      <el-icon :size="40"><FolderOpened /></el-icon>
                    </div>
                    <div class="stat-content">
                      <div class="stat-value">{{ formatSize(stats.totalStorage) }}</div>
                      <div class="stat-label">总容量</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          
          <!-- 额外统计信息 -->
          <el-row :gutter="20" class="mt-20">
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>存储统计</span>
                  </div>
                </template>
                <div class="storage-info">
                  <div class="storage-item">
                    <span class="label">今日新增用户：</span>
                    <span class="value">{{ stats.todayNewUsers || 0 }} 人</span>
                  </div>
                  <div class="storage-item">
                    <span class="label">物理存储：</span>
                    <span class="value">{{ formatSize(stats.physicalStorage) }}</span>
                  </div>
                  <div class="storage-item">
                    <span class="label">节省空间：</span>
                    <span class="value success">{{ formatSize(stats.savedStorage) }}</span>
                  </div>
                  <div class="storage-item">
                    <span class="label">去重率：</span>
                    <span class="value primary">{{ stats.deduplicationRate || 0 }}%</span>
                  </div>
                </div>
              </el-card>
            </el-col>
            
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>快捷操作</span>
                  </div>
                </template>
                <div class="quick-actions">
                  <el-button type="primary" @click="router.push('/admin/users')">
                    <el-icon><User /></el-icon>
                    <span>用户管理</span>
                  </el-button>
                  <el-button type="success" @click="router.push('/admin/files')">
                    <el-icon><Document /></el-icon>
                    <span>文件管理</span>
                  </el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/user'
import { formatFileSize } from '@/utils/file'
import { ElMessageBox } from 'element-plus'
import { getDashboardStats } from '@/api/admin'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const userStore = useUserStore()

const userInfo = computed(() => authStore.userInfo)
const activeMenu = computed(() => route.path)
const pageTitle = computed(() => route.meta.title || '仪表盘')

const stats = ref({
  totalUsers: 0,
  totalFiles: 0,
  totalStorage: 0,
  totalUsedStorage: 0,
  todayNewUsers: 0,
  todayNewFiles: 0,
  physicalStorage: 0,
  savedStorage: 0,
  deduplicationRate: 0
})

const loading = ref(false)

onMounted(() => {
  // 获取统计信息
  fetchStats()
})

const fetchStats = async () => {
  try {
    loading.value = true
    const data = await getDashboardStats()
    stats.value = data
  } catch (error) {
    console.error('获取统计信息失败:', error)
  } finally {
    loading.value = false
  }
}

const formatSize = (bytes) => {
  return formatFileSize(bytes || 0)
}

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗?', '提示', {
        type: 'warning'
      })
      
      await authStore.logout()
      router.push('/login')
    } catch (error) {
      // 用户取消
    }
  }
}
</script>

<style scoped>
.admin-dashboard {
  width: 100%;
  height: 100vh;
  background: var(--bg-secondary);
}

.el-container {
  height: 100%;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid var(--border-color);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.logo h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 1px;
}

.el-menu {
  border-right: none;
  padding: var(--spacing-md) 0;
}

.el-menu-item {
  margin: 4px var(--spacing-sm);
  border-radius: var(--radius-md);
  transition: all 0.2s;
}

.el-menu-item:hover {
  background-color: rgba(99, 102, 241, 0.1);
}

.el-menu-item.is-active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15) 0%, rgba(118, 75, 162, 0.15) 100%);
  color: var(--primary-color);
  font-weight: 600;
}

.header-content {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-lg);
}

.header-content h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: var(--radius-lg);
  transition: all 0.2s;
}

.user-info:hover {
  background-color: var(--bg-tertiary);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.stats-container {
  margin-top: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: var(--spacing-md);
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  position: relative;
  overflow: hidden;
}

.stat-icon::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: rgba(255, 255, 255, 0.1);
  transform: rotate(45deg);
  transition: all 0.6s;
}

.stat-card:hover .stat-icon::before {
  left: 100%;
}

.stat-icon.blue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 8px 16px rgba(102, 126, 234, 0.3);
}

.stat-icon.green {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  box-shadow: 0 8px 16px rgba(16, 185, 129, 0.3);
}

.stat-icon.purple {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  box-shadow: 0 8px 16px rgba(139, 92, 246, 0.3);
}

.stat-icon.orange {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  box-shadow: 0 8px 16px rgba(245, 158, 11, 0.3);
}

.stat-icon.red {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  box-shadow: 0 8px 16px rgba(59, 130, 246, 0.3);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
  letter-spacing: -1px;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-top: 6px;
  font-weight: 500;
}

/* 卡片悬停效果 */
:deep(.el-col .el-card) {
  height: 100%;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

:deep(.el-col .el-card:hover) {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

/* 空状态样式 */
:deep(.el-empty) {
  padding: 60px 0;
}

:deep(.el-empty__description) {
  color: var(--text-secondary);
  font-size: 15px;
}

.mt-20 {
  margin-top: 20px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

.storage-info {
  padding: var(--spacing-md) 0;
}

.storage-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-color);
}

.storage-item:last-child {
  border-bottom: none;
}

.storage-item .label {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 500;
}

.storage-item .value {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.storage-item .value.success {
  color: #10b981;
}

.storage-item .value.primary {
  color: var(--primary-color);
}

.quick-actions {
  display: flex;
  gap: 12px;
  padding: var(--spacing-md) 0;
}

.quick-actions .el-button {
  flex: 1;
  height: 50px;
  font-size: 15px;
  font-weight: 500;
}
</style>
