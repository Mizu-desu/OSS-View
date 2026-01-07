/**
 * 用户管理相关API
 */
import request from '@/utils/request'

/**
 * 获取用户列表
 * @param {Object} params - 查询参数
 * @param {Number} params.page - 页码
 * @param {Number} params.pageSize - 每页大小
 * @param {String} params.keyword - 搜索关键词
 */
export function getUserList(params) {
  return request({
    url: '/users',
    method: 'get',
    params
  })
}

/**
 * 获取用户详情
 * @param {Number} userId - 用户ID
 */
export function getUserById(userId) {
  return request({
    url: `/users/${userId}`,
    method: 'get'
  })
}

/**
 * 更新用户状态
 * @param {Number} userId - 用户ID
 * @param {Number} status - 状态：0-禁用，1-启用
 */
export function updateUserStatus(userId, status) {
  return request({
    url: `/users/${userId}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 更新用户角色
 * @param {Number} userId - 用户ID
 * @param {String} role - 角色：user-普通用户，admin-管理员
 */
export function updateUserRole(userId, role) {
  return request({
    url: `/users/${userId}/role`,
    method: 'put',
    params: { role }
  })
}

/**
 * 删除用户
 * @param {Number} userId - 用户ID
 */
export function deleteUser(userId) {
  return request({
    url: `/users/${userId}`,
    method: 'delete'
  })
}

/**
 * 重置用户密码
 * @param {Number} userId - 用户ID
 */
export function resetPassword(userId) {
  return request({
    url: `/users/${userId}/reset-password`,
    method: 'post'
  })
}

/**
 * 获取仪表盘统计信息
 */
export function getDashboardStats() {
  return request({
    url: '/dashboard/stats',
    method: 'get'
  })
}

/**
 * 获取用户增长趋势
 */
export function getUserGrowth() {
  return request({
    url: '/dashboard/user-growth',
    method: 'get'
  })
}

/**
 * 获取存储使用情况
 */
export function getStorageStats() {
  return request({
    url: '/dashboard/storage',
    method: 'get'
  })
}

/**
 * 获取文件类型分布
 */
export function getFileTypeDistribution() {
  return request({
    url: '/dashboard/file-types',
    method: 'get'
  })
}

/**
 * 修改用户存储配额
 * @param {Number} userId - 用户ID
 * @param {Number} storageQuota - 存储配额（字节）
 */
export function updateStorageQuota(userId, storageQuota) {
  return request({
    url: `/users/${userId}/storage-quota`,
    method: 'put',
    params: { storageQuota }
  })
}
