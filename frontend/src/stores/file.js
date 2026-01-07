/**
 * 文件状态管理
 * 管理文件列表、上传、下载等操作
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { 
  getFileList as getFileListApi, 
  uploadFile as uploadFileApi,
  downloadFile as downloadFileApi,
  deleteFile as deleteFileApi,
  deleteMultipleFiles as deleteMultipleFilesApi,
  getFilePreviewUrl as getFilePreviewUrlApi
} from '@/api/file'
import { smartUpload } from '@/utils/chunkUpload'
import { downloadFile as downloadFileUtil } from '@/utils/file'
import { ElMessage } from 'element-plus'

export const useFileStore = defineStore('file', () => {
  // 状态
  const fileList = ref([])
  const total = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(20)
  const loading = ref(false)
  const viewMode = ref('list') // 'list' | 'grid'
  const currentPreview = ref(null)
  const uploadProgress = ref({})
  
  // 筛选条件
  const filters = ref({
    fileType: '',
    keyword: '',
    sortBy: 'uploadTime',
    sortOrder: 'desc'
  })

  /**
   * 获取文件列表
   */
  async function fetchFileList(params = {}) {
    try {
      loading.value = true
      const queryParams = {
        page: currentPage.value,
        pageSize: pageSize.value,
        ...filters.value,
        ...params
      }
      
      const data = await getFileListApi(queryParams)
      fileList.value = data.list
      total.value = data.total
      currentPage.value = data.page
      
      return data
    } catch (error) {
      console.error('获取文件列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 上传文件（智能选择普通/分片上传）
   * @param {File} file - 文件对象
   * @param {Function} onProgress - 进度回调
   */
  async function uploadFile(file, onProgress) {
    try {
      const fileId = Date.now() + '_' + file.name
      uploadProgress.value[fileId] = 0
      
      // 使用智能上传（自动判断是否使用分片）
      const result = await smartUpload(file, {
        onProgress: (percent, status, message) => {
          uploadProgress.value[fileId] = percent
          if (onProgress) onProgress(percent)
          
          // 输出进度日志
          if (percent === 100) {
            console.log(`文件 ${file.name} 上传完成`)
          } else if (status === 'calculating') {
            console.log(`文件 ${file.name}: ${message}`)
          } else if (status === 'uploading') {
            console.log(`文件 ${file.name}: ${message} (${percent}%)`)
          } else if (status === 'merging') {
            console.log(`文件 ${file.name}: 正在合并文件...`)
          }
        }
      })
      
      delete uploadProgress.value[fileId]
      
      if (result.message === '文件秒传成功') {
        ElMessage.success(`${file.name} 秒传成功！`)
      } else {
        ElMessage.success(`${file.name} 上传成功`)
      }
      
      // 刷新文件列表
      await fetchFileList()
      
      return result
    } catch (error) {
      console.error('文件上传失败:', error)
      ElMessage.error(`${file.name} 上传失败: ${error.message || '未知错误'}`)
      throw error
    }
  }

  /**
   * 批量上传文件
   */
  async function uploadMultipleFiles(files, onProgress) {
    const promises = files.map(file => uploadFile(file, onProgress))
    return Promise.allSettled(promises)
  }

  /**
   * 下载文件
   */
  async function downloadFile(fileId, fileName) {
    try {
      const response = await downloadFileApi(fileId)
      downloadFileUtil(response.data, fileName)
      ElMessage.success('文件下载成功')
    } catch (error) {
      console.error('文件下载失败:', error)
      ElMessage.error('文件下载失败')
      throw error
    }
  }

  /**
   * 删除文件
   */
  async function deleteFile(fileId) {
    try {
      await deleteFileApi(fileId)
      ElMessage.success('文件删除成功')
      
      // 刷新文件列表
      await fetchFileList()
    } catch (error) {
      console.error('文件删除失败:', error)
      ElMessage.error('文件删除失败')
      throw error
    }
  }

  /**
   * 批量删除文件
   */
  async function deleteMultipleFiles(fileIds) {
    try {
      await deleteMultipleFilesApi(fileIds)
      ElMessage.success('文件删除成功')
      
      // 刷新文件列表
      await fetchFileList()
    } catch (error) {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
      throw error
    }
  }

  /**
   * 预览文件
   */
  async function previewFile(file) {
    try {
      const data = await getFilePreviewUrlApi(file.fileId)
      currentPreview.value = {
        ...file,
        previewUrl: data.previewUrl
      }
    } catch (error) {
      console.error('获取预览URL失败:', error)
      ElMessage.error('无法预览该文件')
      throw error
    }
  }

  /**
   * 关闭预览
   */
  function closePreview() {
    currentPreview.value = null
  }

  /**
   * 设置视图模式
   */
  function setViewMode(mode) {
    viewMode.value = mode
  }

  /**
   * 设置筛选条件
   */
  function setFilters(newFilters) {
    filters.value = { ...filters.value, ...newFilters }
  }

  /**
   * 清空筛选条件
   */
  function clearFilters() {
    filters.value = {
      fileType: '',
      keyword: '',
      sortBy: 'uploadTime',
      sortOrder: 'desc'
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
    fileList,
    total,
    currentPage,
    pageSize,
    loading,
    viewMode,
    currentPreview,
    uploadProgress,
    filters,
    // 方法
    fetchFileList,
    uploadFile,
    uploadMultipleFiles,
    downloadFile,
    deleteFile,
    deleteMultipleFiles,
    previewFile,
    closePreview,
    setViewMode,
    setFilters,
    clearFilters,
    setCurrentPage
  }
})
