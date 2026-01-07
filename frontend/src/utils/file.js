/**
 * 文件处理工具函数
 * 提供文件相关的辅助功能
 */

/**
 * 格式化文件大小
 * @param {number} bytes - 文件大小（字节）
 * @returns {string} 格式化后的文件大小
 */
export function formatFileSize(bytes) {
  if (!bytes || bytes === 0) return '0 B'

  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))

  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

/**
 * 获取文件扩展名
 * @param {string} fileName - 文件名
 * @returns {string} 文件扩展名（小写）
 */
export function getFileExtension(fileName) {
  if (!fileName) return ''
  const lastDotIndex = fileName.lastIndexOf('.')
  return lastDotIndex !== -1 ? fileName.slice(lastDotIndex + 1).toLowerCase() : ''
}

/**
 * 判断是否为图片文件
 * @param {string} fileType - 文件MIME类型
 * @returns {boolean} 是否为图片
 */
export function isImageFile(fileType) {
  if (!fileType) return false
  const imageTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp', 'image/svg+xml']
  return imageTypes.includes(fileType.toLowerCase())
}

/**
 * 判断是否为视频文件
 * @param {string} fileType - 文件MIME类型
 * @returns {boolean} 是否为视频
 */
export function isVideoFile(fileType) {
  if (!fileType) return false
  const videoTypes = ['video/mp4', 'video/webm', 'video/ogg']
  return videoTypes.includes(fileType.toLowerCase())
}

/**
 * 判断文件是否可预览
 * @param {string} fileType - 文件MIME类型
 * @returns {boolean} 是否可预览
 */
export function canPreview(fileType) {
  return isImageFile(fileType) || isVideoFile(fileType)
}

/**
 * 根据文件类型获取图标类名
 * @param {string} fileType - 文件MIME类型
 * @returns {string} Element Plus图标类名
 */
export function getFileIcon(fileType) {
  if (!fileType) return 'Document'

  if (isImageFile(fileType)) return 'Picture'
  if (isVideoFile(fileType)) return 'VideoCamera'

  const type = fileType.toLowerCase()
  
  // 文档类型
  if (type.includes('pdf')) return 'Document'
  if (type.includes('word') || type.includes('msword')) return 'Document'
  if (type.includes('excel') || type.includes('spreadsheet')) return 'DocumentCopy'
  if (type.includes('powerpoint') || type.includes('presentation')) return 'Present'
  
  // 压缩包类型
  if (type.includes('zip') || type.includes('rar') || type.includes('7z')) return 'FolderOpened'
  
  // 音频类型
  if (type.includes('audio')) return 'Headset'
  
  // 代码文件
  if (type.includes('javascript') || type.includes('json') || type.includes('html') || type.includes('css')) return 'DocumentCopy'

  return 'Document'
}

/**
 * 验证文件类型
 * @param {File} file - 文件对象
 * @param {string} accept - 允许的文件类型（如: '.jpg,.png' 或 'image/*'）
 * @returns {boolean} 是否通过验证
 */
export function validateFileType(file, accept) {
  if (!accept || accept === '*') return true

  const fileName = file.name
  const fileType = file.type
  const extension = '.' + getFileExtension(fileName)

  // 分割accept字符串
  const acceptTypes = accept.split(',').map(type => type.trim())

  return acceptTypes.some(type => {
    // 扩展名匹配（如: .jpg）
    if (type.startsWith('.')) {
      return extension.toLowerCase() === type.toLowerCase()
    }
    // MIME类型匹配（如: image/*）
    if (type.includes('/*')) {
      const baseType = type.split('/')[0]
      return fileType.startsWith(baseType)
    }
    // 完整MIME类型匹配
    return fileType === type
  })
}

/**
 * 验证文件大小
 * @param {File} file - 文件对象
 * @param {number} maxSize - 最大文件大小（字节）
 * @returns {boolean} 是否通过验证
 */
export function validateFileSize(file, maxSize) {
  if (!maxSize) return true
  return file.size <= maxSize
}

/**
 * 下载文件
 * @param {Blob|string} data - Blob对象或URL
 * @param {string} fileName - 文件名
 */
export function downloadFile(data, fileName) {
  let url = ''
  
  if (data instanceof Blob) {
    url = URL.createObjectURL(data)
  } else {
    url = data
  }

  const link = document.createElement('a')
  link.href = url
  link.download = fileName || '下载文件'
  link.style.display = 'none'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)

  // 如果是Blob对象，清理临时URL
  if (data instanceof Blob) {
    URL.revokeObjectURL(url)
  }
}

/**
 * 创建文件的临时URL
 * @param {File|Blob} file - 文件或Blob对象
 * @returns {string} 临时URL
 */
export function createObjectURL(file) {
  return URL.createObjectURL(file)
}

/**
 * 释放临时URL
 * @param {string} url - 临时URL
 */
export function revokeObjectURL(url) {
  URL.revokeObjectURL(url)
}

/**
 * 格式化上传时间
 * @param {string} timestamp - 时间戳或ISO格式时间字符串
 * @returns {string} 格式化的时间字符串
 */
export function formatUploadTime(timestamp) {
  if (!timestamp) return ''

  const date = new Date(timestamp)
  const now = new Date()
  const diff = now - date

  // 小于1分钟
  if (diff < 60000) {
    return '刚刚'
  }
  // 小于1小时
  if (diff < 3600000) {
    return Math.floor(diff / 60000) + '分钟前'
  }
  // 小于24小时
  if (diff < 86400000) {
    return Math.floor(diff / 3600000) + '小时前'
  }
  // 小于7天
  if (diff < 604800000) {
    return Math.floor(diff / 86400000) + '天前'
  }

  // 超过7天，显示具体日期
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')

  return `${year}-${month}-${day} ${hours}:${minutes}`
}
