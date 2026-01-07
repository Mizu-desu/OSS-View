/**
 * 文件管理相关API接口
 */
import request from '@/utils/request'

/**
 * 获取文件列表
 * @param {object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.pageSize - 每页数量
 * @param {string} params.fileType - 文件类型筛选
 * @param {string} params.keyword - 搜索关键词
 * @param {string} params.sortBy - 排序字段
 * @param {string} params.sortOrder - 排序方向
 * @returns {Promise} 文件列表响应
 */
export function getFileList(params) {
  return request({
    url: '/files',
    method: 'get',
    params
  })
}

/**
 * 上传文件
 * @param {FormData} formData - 文件表单数据
 * @param {function} onProgress - 上传进度回调
 * @returns {Promise} 上传响应
 */
export function uploadFile(formData, onProgress) {
  return request({
    url: '/files/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    onUploadProgress: (progressEvent) => {
      if (onProgress) {
        const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        onProgress(percentCompleted)
      }
    }
  })
}

/**
 * 下载文件
 * @param {string} fileId - 文件ID
 * @returns {Promise} 文件流
 */
export function downloadFile(fileId) {
  return request({
    url: `/files/${fileId}/download`,
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 删除文件
 * @param {string} fileId - 文件ID
 * @returns {Promise} 删除响应
 */
export function deleteFile(fileId) {
  return request({
    url: `/files/${fileId}`,
    method: 'delete'
  })
}

/**
 * 批量删除文件
 * @param {array} fileIds - 文件ID数组
 * @returns {Promise} 删除响应
 */
export function deleteMultipleFiles(fileIds) {
  return request({
    url: '/files/batch',
    method: 'delete',
    data: { fileIds }
  })
}

/**
 * 获取文件预览URL
 * @param {string} fileId - 文件ID
 * @returns {Promise} 预览URL
 */
export function getFilePreviewUrl(fileId) {
  return request({
    url: `/files/${fileId}/preview`,
    method: 'get'
  })
}

/**
 * 获取文件详情
 * @param {string} fileId - 文件ID
 * @returns {Promise} 文件详情
 */
export function getFileDetail(fileId) {
  return request({
    url: `/files/${fileId}`,
    method: 'get'
  })
}

// ==================== 分片上传相关API ====================

/**
 * 检查文件和分片状态（秒传、断点续传）
 * @param {string} fileMd5 - 文件MD5哈希值
 * @returns {Promise} 检查结果
 */
export function checkChunk(fileMd5) {
  return request({
    url: '/files/chunk/check',
    method: 'get',
    params: { fileMd5 }
  })
}

/**
 * 上传分片
 * @param {FormData} formData - 分片表单数据
 * @param {function} onProgress - 上传进度回调
 * @returns {Promise} 上传响应
 */
export function uploadChunk(formData, onProgress) {
  return request({
    url: '/files/chunk/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    onUploadProgress: (progressEvent) => {
      if (onProgress) {
        const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        onProgress(percentCompleted)
      }
    }
  })
}

/**
 * 合并分片
 * @param {object} data - 合并请求数据
 * @param {string} data.fileMd5 - 文件MD5
 * @param {string} data.fileName - 文件名
 * @param {number} data.totalChunks - 总分片数
 * @param {number} data.totalSize - 文件总大小
 * @returns {Promise} 合并响应
 */
export function mergeChunks(data) {
  return request({
    url: '/files/chunk/merge',
    method: 'post',
    data
  })
}

/**
 * 获取用户存储信息
 * @returns {Promise} 存储信息
 */
export function getStorageInfo() {
  return request({
    url: '/files/storage-info',
    method: 'get'
  })
}
