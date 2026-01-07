/**
 * 用户管理相关API接口（管理员）
 */
import request from '@/utils/request'

/**
 * 获取用户列表
 * @param {object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.pageSize - 每页数量
 * @param {string} params.keyword - 搜索关键词
 * @returns {Promise} 用户列表响应
 */
export function getUserList(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

/**
 * 创建用户
 * @param {object} data - 用户数据
 * @param {string} data.username - 用户名
 * @param {string} data.password - 密码
 * @param {string} data.email - 邮箱
 * @param {string} data.role - 角色
 * @returns {Promise} 创建响应
 */
export function createUser(data) {
  return request({
    url: '/admin/users',
    method: 'post',
    data
  })
}

/**
 * 更新用户信息
 * @param {string} userId - 用户ID
 * @param {object} data - 用户数据
 * @returns {Promise} 更新响应
 */
export function updateUser(userId, data) {
  return request({
    url: `/admin/users/${userId}`,
    method: 'put',
    data
  })
}

/**
 * 删除用户
 * @param {string} userId - 用户ID
 * @returns {Promise} 删除响应
 */
export function deleteUser(userId) {
  return request({
    url: `/admin/users/${userId}`,
    method: 'delete'
  })
}

/**
 * 获取用户详情
 * @param {string} userId - 用户ID
 * @returns {Promise} 用户详情
 */
export function getUserDetail(userId) {
  return request({
    url: `/admin/users/${userId}`,
    method: 'get'
  })
}

/**
 * 获取用户的文件列表
 * @param {string} userId - 用户ID
 * @param {object} params - 查询参数
 * @returns {Promise} 文件列表响应
 */
export function getUserFiles(userId, params) {
  return request({
    url: `/admin/users/${userId}/files`,
    method: 'get',
    params
  })
}

/**
 * 获取所有文件列表（管理员）
 * @param {object} params - 查询参数
 * @returns {Promise} 文件列表响应
 */
export function getAllFiles(params) {
  return request({
    url: '/admin/files',
    method: 'get',
    params
  })
}

/**
 * 获取系统统计信息
 * @returns {Promise} 统计信息
 */
export function getSystemStats() {
  return request({
    url: '/admin/stats',
    method: 'get'
  })
}
