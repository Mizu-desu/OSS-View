<template>
  <div class="file-management">
    <!-- 搜索栏 -->
    <el-card class="search-bar" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item>
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索文件名"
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
          <el-select
            v-model="searchForm.userId"
            placeholder="选择用户"
            clearable
            style="width: 200px"
          >
            <el-option label="全部用户" value="" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleRefresh">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 文件列表 -->
    <el-card class="mt-16" shadow="never">
      <template #header>
        <div class="card-header">
          <span>文件列表</span>
          <el-tag type="info">{{ pagination.total }} 个文件</el-tag>
        </div>
      </template>
      
      <el-table
        :data="fileList"
        v-loading="loading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="fileId" label="文件ID" width="120" />
        <el-table-column prop="fileName" label="文件名" min-width="200">
          <template #default="{ row }">
            <div class="file-name">
              <el-icon><Document /></el-icon>
              <span>{{ row.fileName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="fileSize" label="文件大小" width="120">
          <template #default="{ row }">
            {{ formatSize(row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="上传者" width="120" />
        <el-table-column prop="uploadTime" label="上传时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.uploadTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="fileHash" label="文件哈希" width="150">
          <template #default="{ row }">
            <el-tooltip :content="row.fileHash" placement="top">
              <span class="hash-text">{{ row.fileHash ? row.fileHash.substring(0, 12) + '...' : '-' }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="handleDownload(row)"
            >
              <el-icon><Download /></el-icon>
              下载
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleDelete(row)"
            >
              <el-icon><Delete /></el-icon>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFileList, deleteFile as deleteFileApi, downloadFile } from '@/api/file'
import { formatFileSize } from '@/utils/file'

const loading = ref(false)
const fileList = ref([])

const searchForm = reactive({
  keyword: '',
  userId: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

onMounted(() => {
  fetchFileList()
})

// 获取文件列表
const fetchFileList = async () => {
  try {
    loading.value = true
    const data = await getFileList({
      page: pagination.page,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword
    })
    fileList.value = data.list
    pagination.total = data.total
  } catch (error) {
    ElMessage.error('获取文件列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchFileList()
}

// 重置
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.userId = ''
  handleSearch()
}

// 刷新
const handleRefresh = () => {
  fetchFileList()
}

// 下载文件
const handleDownload = async (row) => {
  try {
    const link = document.createElement('a')
    link.href = `${import.meta.env.VITE_API_BASE_URL}/files/download/${row.fileId}`
    link.download = row.fileName
    link.click()
    ElMessage.success('开始下载')
  } catch (error) {
    ElMessage.error('下载失败')
  }
}

// 删除文件
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除文件 ${row.fileName} 吗？此操作不可恢复！`,
      '警告',
      {
        type: 'error',
        confirmButtonText: '确定删除',
        cancelButtonText: '取消'
      }
    )
    
    await deleteFileApi(row.fileId)
    ElMessage.success('删除成功')
    fetchFileList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 分页
const handlePageChange = (page) => {
  pagination.page = page
  fetchFileList()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchFileList()
}

// 格式化文件大小
const formatSize = (bytes) => {
  return formatFileSize(bytes || 0)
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
</script>

<style scoped>
.file-management {
  padding: var(--spacing-lg);
}

.search-bar {
  margin-bottom: 16px;
}

.mt-16 {
  margin-top: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
}

.file-name {
  display: flex;
  align-items: center;
  gap: 8px;
}

.hash-text {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  color: var(--text-secondary);
  cursor: help;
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
