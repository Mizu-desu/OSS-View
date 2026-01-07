/**
 * 自定义指令
 * v-permission: 权限控制指令
 */
import { useAuthStore } from '@/stores/auth'

/**
 * 权限指令
 * 用法: v-permission="['admin']" 或 v-permission="'admin'"
 */
export const permission = {
  mounted(el, binding) {
    const { value } = binding
    const authStore = useAuthStore()

    if (value) {
      const hasPermission = authStore.hasPermission(value)
      
      if (!hasPermission) {
        // 移除元素
        el.parentNode && el.parentNode.removeChild(el)
      }
    } else {
      throw new Error('权限指令需要传入权限值，例如: v-permission="[\'admin\']"')
    }
  }
}

/**
 * 角色指令
 * 用法: v-role="['admin']" 或 v-role="'admin'"
 */
export const role = {
  mounted(el, binding) {
    const { value } = binding
    const authStore = useAuthStore()

    if (value) {
      const hasRole = authStore.hasRole(value)
      
      if (!hasRole) {
        // 移除元素
        el.parentNode && el.parentNode.removeChild(el)
      }
    } else {
      throw new Error('角色指令需要传入角色值，例如: v-role="[\'admin\']"')
    }
  }
}

// 导出所有指令
export default {
  install(app) {
    app.directive('permission', permission)
    app.directive('role', role)
  }
}
