<template>
  <div class="user-management">
    <!-- 搜索栏 -->
    <el-card class="search-bar" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item>
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索用户名或邮箱"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 用户列表 -->
    <el-card class="mt-16" shadow="never">
      <el-table
        :data="userList"
        v-loading="loading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'danger' : 'primary'">
              {{ row.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="storageQuota" label="存储配额" width="120">
          <template #default="{ row }">
            {{ formatSize(row.storageQuota) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="400">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="handleEditRole(row)"
            >
              修改角色
            </el-button>
            <el-button
              type="warning"
              size="small"
              @click="handleEditQuota(row)"
            >
              修改配额
            </el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button
              type="info"
              size="small"
              @click="handleResetPassword(row)"
            >
              重置密码
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          :current-page="pagination.page"
          :page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 修改角色对话框 -->
    <el-dialog
      v-model="roleDialog.visible"
      title="修改用户角色"
      width="400px"
    >
      <el-form :model="roleDialog.form" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="roleDialog.form.username" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="roleDialog.form.role" placeholder="请选择角色">
            <el-option label="普通用户" value="user" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmEditRole">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 修改存储配额对话框 -->
    <el-dialog
      v-model="quotaDialog.visible"
      title="修改存储配额"
      width="450px"
    >
      <el-form :model="quotaDialog.form" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="quotaDialog.form.username" disabled />
        </el-form-item>
        <el-form-item label="当前配额">
          <el-input :value="formatSize(quotaDialog.form.currentQuota)" disabled />
        </el-form-item>
        <el-form-item label="新配额">
          <div style="display: flex; gap: 8px; align-items: center;">
            <el-button @click="quotaDialog.form.quotaGB = Math.max(1, quotaDialog.form.quotaGB - 1)" :disabled="quotaDialog.form.quotaGB <= 1">
              <el-icon><Minus /></el-icon>
            </el-button>
            <el-input-number
              v-model="quotaDialog.form.quotaGB"
              :min="1"
              :max="1000"
              :step="1"
              :controls="false"
              style="width: 150px;"
            />
            <el-button @click="quotaDialog.form.quotaGB = Math.min(1000, quotaDialog.form.quotaGB + 1)" :disabled="quotaDialog.form.quotaGB >= 1000">
              <el-icon><Plus /></el-icon>
            </el-button>
            <span style="margin-left: 4px;">GB</span>
          </div>
        </el-form-item>
        <el-alert
          title="配额说明：1GB = 1024MB，默认配额为10GB"
          type="info"
          :closable="false"
          style="margin-top: 10px;"
        />
      </el-form>
      <template #footer>
        <el-button @click="quotaDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmEditQuota">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getUserList, 
  updateUserRole, 
  updateUserStatus, 
  deleteUser, 
  resetPassword,
  updateStorageQuota
} from '@/api/admin'

const loading = ref(false)
const userList = ref([])

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const roleDialog = reactive({
  visible: false,
  form: {
    id: null,
    username: '',
    role: ''
  }
})

const quotaDialog = reactive({
  visible: false,
  form: {
    id: null,
    username: '',
    currentQuota: 0,
    quotaGB: 10
  }
})

onMounted(() => {
  fetchUserList()
})

// 获取用户列表
const fetchUserList = async () => {
  try {
    loading.value = true
    const data = await getUserList({
      page: pagination.page,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword
    })
    userList.value = data.list
    pagination.total = data.total
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchUserList()
}

// 重置
const handleReset = () => {
  searchForm.keyword = ''
  handleSearch()
}

// 修改角色
const handleEditRole = (row) => {
  roleDialog.form.id = row.id
  roleDialog.form.username = row.username
  roleDialog.form.role = row.role
  roleDialog.visible = true
}

// 确认修改角色
const handleConfirmEditRole = async () => {
  try {
    await updateUserRole(roleDialog.form.id, roleDialog.form.role)
    ElMessage.success('角色修改成功')
    roleDialog.visible = false
    fetchUserList()
  } catch (error) {
    ElMessage.error('角色修改失败')
  }
}

// 修改存储配额
const handleEditQuota = (row) => {
  quotaDialog.form.id = row.id
  quotaDialog.form.username = row.username
  quotaDialog.form.currentQuota = row.storageQuota || 0
  quotaDialog.form.quotaGB = Math.round((row.storageQuota || 0) / 1024 / 1024 / 1024)
  quotaDialog.visible = true
}

// 确认修改存储配额
const handleConfirmEditQuota = async () => {
  try {
    const storageQuota = quotaDialog.form.quotaGB * 1024 * 1024 * 1024 // 转换为字节
    await updateStorageQuota(quotaDialog.form.id, storageQuota)
    ElMessage.success('存储配额修改成功')
    quotaDialog.visible = false
    fetchUserList()
  } catch (error) {
    ElMessage.error('存储配额修改失败')
  }
}

// 切换状态
const handleToggleStatus = async (row) => {
  try {
    const newStatus = row.status === 1 ? 0 : 1
    const statusText = newStatus === 1 ? '启用' : '禁用'
    
    await ElMessageBox.confirm(
      `确定要${statusText}用户 ${row.username} 吗？`,
      '提示',
      {
        type: 'warning'
      }
    )
    
    const res = await updateUserStatus(row.id, newStatus)
    ElMessage.success(`${statusText}成功`)
    fetchUserList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 重置密码
const handleResetPassword = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要重置用户 ${row.username} 的密码吗？`,
      '提示',
      {
        type: 'warning'
      }
    )
    
    const newPassword = await resetPassword(row.id)
    ElMessageBox.alert(
      `新密码为：${newPassword}<br/>请妥善保管并告知用户`,
      '密码重置成功',
      {
        dangerouslyUseHTMLString: true,
        type: 'success'
      }
    )
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 删除用户
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户 ${row.username} 吗？此操作不可恢复！`,
      '警告',
      {
        type: 'error',
        confirmButtonText: '确定删除',
        cancelButtonText: '取消'
      }
    )
    
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    fetchUserList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 分页
const handlePageChange = (page) => {
  pagination.page = page
  fetchUserList()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchUserList()
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 格式化文件大小
const formatSize = (size) => {
  if (!size || size === 0) return '0 B'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  if (size < 1024 * 1024 * 1024) return (size / 1024 / 1024).toFixed(2) + ' MB'
  return (size / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}
</script>

<style scoped>
.user-management {
  padding: var(--spacing-lg);
}

.search-bar {
  margin-bottom: 16px;
}

.mt-16 {
  margin-top: 16px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-button + .el-button) {
  margin-left: 8px;
}
</style>
