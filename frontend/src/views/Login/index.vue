<template>
  <div class="login-container">
    <div class="login-content">
      <div class="logo-section">
        <el-icon :size="72" class="logo-icon"><FolderOpened /></el-icon>
        <h1 class="brand-title">文件管理系统</h1>
        <p class="brand-subtitle">安全 · 高效 · 便捷</p>
      </div>

      <div class="login-box">
        <div class="login-header">
          <h2>{{ isRegisterMode ? '注册' : '登录' }}</h2>
          <p>{{ isRegisterMode ? '创建您的账号' : '欢迎使用文件管理系统' }}</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="isRegisterMode ? registerRules : loginRules"
          class="login-form"
          @submit.prevent="isRegisterMode ? handleRegister() : handleLogin()"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="用户名"
              size="large"
              clearable
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="email" v-if="isRegisterMode">
            <el-input
              v-model="loginForm.email"
              placeholder="邮箱（可选）"
              size="large"
              clearable
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="密码"
              size="large"
              show-password
              clearable
              @keyup.enter="isRegisterMode ? handleRegister() : handleLogin()"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword" v-if="isRegisterMode">
            <el-input
              v-model="loginForm.confirmPassword"
              type="password"
              placeholder="确认密码"
              size="large"
              show-password
              clearable
              @keyup.enter="handleRegister"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="isRegisterMode ? handleRegister() : handleLogin()"
              class="login-button"
            >
              {{ loading ? (isRegisterMode ? '注册中...' : '登录中...') : (isRegisterMode ? '注册' : '登录') }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="mode-switch">
          <span>{{ isRegisterMode ? '已有账号？' : '没有账号？' }}</span>
          <span 
            class="switch-link"
            @click.stop="toggleMode"
            @mousedown="console.log('鼠标按下')"
            @mouseup="console.log('鼠标释放')"
          >
            {{ isRegisterMode ? '去登录' : '去注册' }}
          </span>
        </div>

        <div class="test-accounts" v-if="!isRegisterMode">
          <div class="accounts-title">
            <el-icon><InfoFilled /></el-icon>
            <span>测试账号</span>
          </div>
          <div class="accounts-list">
            <div class="account-item">
              <el-tag size="small" type="danger">管理员</el-tag>
              <span>admin / admin123</span>
            </div>
            <div class="account-item">
              <el-tag size="small" type="success">用户</el-tag>
              <span>user / user123</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const loginFormRef = ref(null)
const isRegisterMode = ref(false)

onMounted(() => {
  console.log('登录页面已加载, isRegisterMode:', isRegisterMode.value)
})

const loginForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: ''
})

// 验证确认密码
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请确认密码'))
  } else if (value !== loginForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ]
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d).+$/, message: '密码必须包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const loading = ref(false)

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
    loading.value = true
    
    const data = await authStore.login({
      username: loginForm.username,
      password: loginForm.password
    })
    
    const redirect = route.query.redirect || (data.userInfo.role === 'admin' ? '/admin/dashboard' : '/user/files')
    router.push(redirect)
    
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  console.log('=== 注册函数被调用 ===')
  console.log('loginFormRef:', loginFormRef.value)
  
  if (!loginFormRef.value) {
    console.error('表单引用不存在')
    return
  }
  
  try {
    console.log('开始表单验证...')
    await loginFormRef.value.validate()
    console.log('表单验证通过')
    
    loading.value = true
    console.log('调用注册 API...')
    
    const data = await authStore.register({
      username: loginForm.username,
      password: loginForm.password,
      confirmPassword: loginForm.confirmPassword,
      email: loginForm.email
    })
    
    console.log('注册成功:', data)
    
    // 注册成功后跳转到用户页面
    const redirect = route.query.redirect || '/user/files'
    console.log('跳转到:', redirect)
    router.push(redirect)
    
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}

const toggleMode = () => {
  console.log('=== 切换模式被触发 ===')
  console.log('当前模式:', isRegisterMode.value)
  console.log('将切换到:', !isRegisterMode.value)
  
  isRegisterMode.value = !isRegisterMode.value
  
  console.log('切换后模式:', isRegisterMode.value)
  
  // 清空表单
  loginForm.username = ''
  loginForm.password = ''
  loginForm.confirmPassword = ''
  loginForm.email = ''
  
  // 清除校验错误
  if (loginFormRef.value) {
    loginFormRef.value.clearValidate()
  }
  
  console.log('=== 模式切换完成 ===')
}
</script>

<style scoped>
/* ========== 基础布局 ========== */
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 100vh;
  background: #f8f9fa;
  padding: 40px 20px;
}

.login-content {
  width: 100%;
  max-width: 520px;
}

/* ========== Logo区域 ========== */
.logo-section {
  text-align: center;
  margin-bottom: 48px;
}

.logo-icon {
  color: #667eea;
  margin-bottom: 24px;
}

.brand-title {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 12px 0;
  letter-spacing: 1px;
}

.brand-subtitle {
  font-size: 15px;
  color: #8e8e93;
  margin: 0;
  letter-spacing: 2px;
}

/* ========== 登录卡片 ========== */
.login-box {
  background: #ffffff;
  border-radius: 16px;
  padding: 48px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.08);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px 0;
}

.login-header p {
  font-size: 14px;
  color: #8e8e93;
  margin: 0;
}

/* ========== 表单样式 ========== */
.login-form {
  margin-bottom: 24px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 24px;
}

.login-form :deep(.el-input__wrapper) {
  padding: 14px 18px;
  border-radius: 10px;
  box-shadow: none;
  border: 1px solid #e5e7eb;
  transition: all 0.3s;
  font-size: 15px;
}

.login-form :deep(.el-input__inner) {
  font-size: 15px;
}

.login-form :deep(.el-input__wrapper:hover) {
  border-color: #667eea;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.login-button {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 10px;
  background: #667eea;
  border: none;
  transition: all 0.3s;
}

.login-button:hover {
  background: #5568d3;
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.35);
}

.login-button:active {
  transform: translateY(0);
}

/* ========== 模式切换 ========== */
.mode-switch {
  text-align: center;
  margin-bottom: 24px;
  padding: 16px 0;
  border-bottom: 1px solid #e5e7eb;
}

.mode-switch > span:first-child {
  font-size: 14px;
  color: #8e8e93;
  margin-right: 8px;
}

.switch-link {
  font-size: 14px;
  font-weight: 600;
  color: #667eea;
  cursor: pointer;
  transition: all 0.3s;
  padding: 4px 8px;
  border-radius: 4px;
  user-select: none;
  position: relative;
  z-index: 10;
  display: inline-block;
  pointer-events: auto;
}

.switch-link:hover {
  color: #5568d3;
  background: rgba(102, 126, 234, 0.1);
}

.switch-link:active {
  transform: scale(0.98);
}

.mode-switch .el-button {
  font-size: 14px;
  font-weight: 600;
}

/* ========== 测试账号 ========== */
.test-accounts {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 10px;
}

.accounts-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 13px;
  color: #5a5a5a;
  font-weight: 600;
  margin-bottom: 12px;
}

.accounts-title .el-icon {
  color: #667eea;
  font-size: 14px;
}

.accounts-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.account-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  font-size: 13px;
  color: #5a5a5a;
}

.account-item .el-tag {
  min-width: 60px;
  text-align: center;
}

/* ========== 响应式 ========== */
@media (max-width: 576px) {
  .login-box {
    padding: 32px 24px;
  }
  
  .logo-section {
    margin-bottom: 32px;
  }
}
</style>
