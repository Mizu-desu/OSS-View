/**
 * 认证工具函数
 * 处理Token和权限相关操作
 */

const TOKEN_KEY = 'access_token'
const USER_INFO_KEY = 'user_info'

/**
 * 获取Token
 * @returns {string|null} Token字符串
 */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

/**
 * 设置Token
 * @param {string} token - Token字符串
 */
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

/**
 * 移除Token
 */
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

/**
 * 获取用户信息
 * @returns {object|null} 用户信息对象
 */
export function getUserInfo() {
  const userInfo = localStorage.getItem(USER_INFO_KEY)
  return userInfo ? JSON.parse(userInfo) : null
}

/**
 * 设置用户信息
 * @param {object} userInfo - 用户信息对象
 */
export function setUserInfo(userInfo) {
  localStorage.setItem(USER_INFO_KEY, JSON.stringify(userInfo))
}

/**
 * 移除用户信息
 */
export function removeUserInfo() {
  localStorage.removeItem(USER_INFO_KEY)
}

/**
 * 清除所有认证信息
 */
export function clearAuth() {
  removeToken()
  removeUserInfo()
}

/**
 * 检查Token是否过期
 * @param {string} token - Token字符串
 * @returns {boolean} 是否过期
 */
export function isTokenExpired(token) {
  if (!token) return true

  try {
    // JWT Token格式: header.payload.signature
    const payload = JSON.parse(atob(token.split('.')[1]))
    const exp = payload.exp * 1000 // 转换为毫秒
    return Date.now() >= exp
  } catch (error) {
    console.error('Token解析失败:', error)
    return true
  }
}

/**
 * 检查是否有指定权限
 * @param {string|array} permission - 权限字符串或数组
 * @returns {boolean} 是否有权限
 */
export function hasPermission(permission) {
  const userInfo = getUserInfo()
  if (!userInfo) return false

  const { role } = userInfo

  // 管理员拥有所有权限
  if (role === 'admin') return true

  // 如果是数组，检查是否包含用户角色
  if (Array.isArray(permission)) {
    return permission.includes(role)
  }

  // 单个权限检查
  return permission === role
}

/**
 * 检查是否有指定角色
 * @param {string|array} role - 角色字符串或数组
 * @returns {boolean} 是否有角色
 */
export function hasRole(role) {
  const userInfo = getUserInfo()
  if (!userInfo) return false

  const userRole = userInfo.role

  // 如果是数组，检查是否包含用户角色
  if (Array.isArray(role)) {
    return role.includes(userRole)
  }

  // 单个角色检查
  return role === userRole
}
