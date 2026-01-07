/**
 * 用户状态管理（管理员）
 * 管理用户列表和用户操作
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  getUserList as getUserListApi,
  createUser as createUserApi,
  updateUser as updateUserApi,
  deleteUser as deleteUserApi,
  getSystemStats as getSystemStatsApi
} from '@/api/user'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  // 状态
  const userList = ref([])
  const total = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(20)
  const loading = ref(false)
  const stats = ref(null)

  /**
   * 获取用户列表
   */
  async function fetchUserList(params = {}) {
    try {
      loading.value = true
      const queryParams = {
        page: currentPage.value,
        pageSize: pageSize.value,
        ...params
      }
      
      const data = await getUserListApi(queryParams)
      userList.value = data.list
      total.value = data.total
      currentPage.value = data.page
      
      return data
    } catch (error) {
      console.error('获取用户列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建用户
   */
  async function createUser(userData) {
    try {
      const data = await createUserApi(userData)
      ElMessage.success('用户创建成功')
      
      // 刷新用户列表
      await fetchUserList()
      
      return data
    } catch (error) {
      console.error('创建用户失败:', error)
      ElMessage.error('创建用户失败')
      throw error
    }
  }

  /**
   * 更新用户
   */
  async function updateUser(userId, userData) {
    try {
      const data = await updateUserApi(userId, userData)
      ElMessage.success('用户信息更新成功')
      
      // 刷新用户列表
      await fetchUserList()
      
      return data
    } catch (error) {
      console.error('更新用户失败:', error)
      ElMessage.error('更新用户失败')
      throw error
    }
  }

  /**
   * 删除用户
   */
  async function deleteUser(userId) {
    try {
      await deleteUserApi(userId)
      ElMessage.success('用户删除成功')
      
      // 刷新用户列表
      await fetchUserList()
    } catch (error) {
      console.error('删除用户失败:', error)
      ElMessage.error('删除用户失败')
      throw error
    }
  }

  /**
   * 获取系统统计信息
   */
  async function fetchSystemStats() {
    try {
      const data = await getSystemStatsApi()
      stats.value = data
      return data
    } catch (error) {
      console.error('获取统计信息失败:', error)
      throw error
    }
  }

  /**
   * 设置当前页码
   */
  function setCurrentPage(page) {
    currentPage.value = page
  }

  return {
    // 状态
    userList,
    total,
    currentPage,
    pageSize,
    loading,
    stats,
    // 方法
    fetchUserList,
    createUser,
    updateUser,
    deleteUser,
    fetchSystemStats,
    setCurrentPage
  }
})
