/**
 * 认证状态管理
 * 管理用户登录状态和用户信息
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, register as registerApi } from '@/api/auth'
import { setToken, getToken, removeToken, setUserInfo, getUserInfo, clearAuth } from '@/utils/auth'
import { ElMessage } from 'element-plus'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref(getToken() || '')
  const userInfo = ref(getUserInfo() || null)
  const loading = ref(false)

  // 计算属性
  const isAuthenticated = computed(() => !!token.value && !!userInfo.value)
  const isAdmin = computed(() => userInfo.value?.role === 'admin')
  const isUser = computed(() => userInfo.value?.role === 'user')

  /**
   * 登录
   * @param {object} credentials - 登录凭证
   * @param {string} credentials.username - 用户名
   * @param {string} credentials.password - 密码
   */
  async function login(credentials) {
    try {
      loading.value = true
      const data = await loginApi(credentials)
      
      // 保存token和用户信息
      token.value = data.token
      userInfo.value = data.userInfo
      
      setToken(data.token)
      setUserInfo(data.userInfo)
      
      ElMessage.success('登录成功')
      return data
    } catch (error) {
      console.error('登录失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 注册
   * @param {object} registerData - 注册信息
   * @param {string} registerData.username - 用户名
   * @param {string} registerData.password - 密码
   * @param {string} registerData.confirmPassword - 确认密码
   * @param {string} registerData.email - 邮箱（可选）
   */
  async function register(registerData) {
    try {
      loading.value = true
      const data = await registerApi(registerData)
      
      // 注册成功后自动登录
      if (data.token) {
        token.value = data.token
        userInfo.value = data.userInfo
        setToken(data.token)
        setUserInfo(data.userInfo)
      }
      
      ElMessage.success('注册成功')
      return data
    } catch (error) {
      console.error('注册失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 退出登录
   */
  async function logout() {
    try {
      loading.value = true
      // 调用后端退出接口（可选）
      try {
        await logoutApi()
      } catch (error) {
        console.error('调用退出接口失败:', error)
      }
      
      // 清除本地数据
      token.value = ''
      userInfo.value = null
      clearAuth()
      
      ElMessage.success('已退出登录')
    } catch (error) {
      console.error('退出登录失败:', error)
    } finally {
      loading.value = false
    }
  }

  /**
   * 更新用户信息
   * @param {object} info - 用户信息
   */
  function updateUserInfo(info) {
    userInfo.value = { ...userInfo.value, ...info }
    setUserInfo(userInfo.value)
  }

  /**
   * 检查认证状态
   */
  function checkAuth() {
    const storedToken = getToken()
    const storedUserInfo = getUserInfo()
    
    if (storedToken && storedUserInfo) {
      token.value = storedToken
      userInfo.value = storedUserInfo
      return true
    }
    
    return false
  }

  /**
   * 检查是否有指定权限
   * @param {string|array} permission - 权限
   * @returns {boolean} 是否有权限
   */
  function hasPermission(permission) {
    if (!isAuthenticated.value) return false
    
    // 管理员拥有所有权限
    if (isAdmin.value) return true
    
    // 检查权限
    if (Array.isArray(permission)) {
      return permission.includes(userInfo.value.role)
    }
    
    return permission === userInfo.value.role
  }

  /**
   * 检查是否有指定角色
   * @param {string|array} role - 角色
   * @returns {boolean} 是否有角色
   */
  function hasRole(role) {
    if (!isAuthenticated.value) return false
    
    if (Array.isArray(role)) {
      return role.includes(userInfo.value.role)
    }
    
    return role === userInfo.value.role
  }

  return {
    // 状态
    token,
    userInfo,
    loading,
    // 计算属性
    isAuthenticated,
    isAdmin,
    isUser,
    // 方法
    login,
    register,
    logout,
    updateUserInfo,
    checkAuth,
    hasPermission,
    hasRole
  }
})
