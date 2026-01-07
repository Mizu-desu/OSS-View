/**
 * 大文件分片上传工具
 */
import SparkMD5 from 'spark-md5'
import { checkChunk, uploadChunk, mergeChunks } from '@/api/file'

// 配置
const CHUNK_SIZE = 5 * 1024 * 1024 // 5MB 每个分片
const CHUNK_THRESHOLD = 10 * 1024 * 1024 // 10MB 触发分片上传

/**
 * 计算文件MD5
 * @param {File} file - 文件对象
 * @param {Function} onProgress - 进度回调
 * @returns {Promise<string>} MD5哈希值
 */
export function calculateFileMD5(file, onProgress) {
  return new Promise((resolve, reject) => {
    const blobSlice = File.prototype.slice || File.prototype.mozSlice || File.prototype.webkitSlice
    const chunkSize = 2 * 1024 * 1024 // 2MB per chunk for MD5 calculation
    const chunks = Math.ceil(file.size / chunkSize)
    let currentChunk = 0
    const spark = new SparkMD5.ArrayBuffer()
    const fileReader = new FileReader()

    fileReader.onload = (e) => {
      spark.append(e.target.result)
      currentChunk++

      if (onProgress) {
        onProgress(Math.floor((currentChunk / chunks) * 100))
      }

      if (currentChunk < chunks) {
        loadNext()
      } else {
        resolve(spark.end())
      }
    }

    fileReader.onerror = () => {
      reject(new Error('MD5计算失败'))
    }

    function loadNext() {
      const start = currentChunk * chunkSize
      const end = Math.min(start + chunkSize, file.size)
      fileReader.readAsArrayBuffer(blobSlice.call(file, start, end))
    }

    loadNext()
  })
}

/**
 * 大文件分片上传
 * @param {File} file - 文件对象
 * @param {Object} options - 配置选项
 * @param {Function} options.onProgress - 总进度回调 (percent, status, message)
 * @param {Function} options.onChunkProgress - 分片进度回调 (chunkIndex, chunkPercent)
 * @returns {Promise<Object>} 上传结果
 */
export async function uploadLargeFile(file, options = {}) {
  const { onProgress, onChunkProgress } = options

  try {
    // 1. 计算文件MD5
    onProgress && onProgress(0, 'calculating', '正在计算文件MD5...')
    const fileMd5 = await calculateFileMD5(file, (percent) => {
      const intPercent = Math.floor(percent * 0.1)
      onProgress && onProgress(intPercent, 'calculating', `正在计算文件MD5... ${percent}%`)
    })

    console.log('文件MD5:', fileMd5)

    // 2. 检查文件是否已存在（秒传）
    onProgress && onProgress(10, 'checking', '正在检查文件...')
    const checkResult = await checkChunk(fileMd5)
    
    console.log('检查结果:', checkResult)
    console.log('检查结果数据:', checkResult.data)
    
    // 后端返回格式: { code: 200, message: 'success', data: { fileExists, uploadedChunks, fileId } }
    const checkData = checkResult.data || checkResult

    if (checkData.fileExists) {
      onProgress && onProgress(100, 'complete', '文件秒传成功！')
      return {
        success: true,
        fileId: checkData.fileId,
        message: '文件秒传成功'
      }
    }

    // 3. 分片上传
    const chunkSize = CHUNK_SIZE
    const totalChunks = Math.ceil(file.size / chunkSize)
    const uploadedChunks = checkData.uploadedChunks || []

    console.log(`开始分片上传: 总分片数 ${totalChunks}, 已上传 ${uploadedChunks.length}`)

    onProgress && onProgress(10, 'uploading', `准备上传 ${totalChunks} 个分片...`)

    // 上传未完成的分片
    for (let i = 0; i < totalChunks; i++) {
      // 跳过已上传的分片（断点续传）
      if (uploadedChunks.includes(i)) {
        console.log(`分片 ${i} 已存在，跳过`)
        const percent = 10 + Math.floor(((i + 1) / totalChunks) * 80)
        onProgress && onProgress(percent, 'uploading', `上传进度: ${i + 1}/${totalChunks}`)
        continue
      }

      // 创建分片
      const start = i * chunkSize
      const end = Math.min(start + chunkSize, file.size)
      const chunk = file.slice(start, end)

      // 创建FormData
      const formData = new FormData()
      formData.append('chunk', chunk)
      formData.append('fileMd5', fileMd5)
      formData.append('fileName', file.name)
      formData.append('chunkNumber', i)
      formData.append('chunkSize', chunk.size)
      formData.append('totalChunks', totalChunks)
      formData.append('totalSize', file.size)

      // 上传分片
      await uploadChunk(formData, (chunkPercent) => {
        onChunkProgress && onChunkProgress(i, chunkPercent)
        const basePercent = 10 + Math.floor((i / totalChunks) * 80)
        const currentPercent = Math.floor(basePercent + (chunkPercent / 100) * (80 / totalChunks))
        onProgress && onProgress(currentPercent, 'uploading', `正在上传分片 ${i + 1}/${totalChunks}...`)
      })

      console.log(`分片 ${i} 上传成功`)
    }

    // 4. 合并分片
    onProgress && onProgress(90, 'merging', '正在合并文件...')
    const mergeResult = await mergeChunks({
      fileMd5,
      fileName: file.name,
      totalChunks,
      totalSize: file.size
    })
    
    console.log('合并结果:', mergeResult)
    const mergeData = mergeResult.data || mergeResult

    onProgress && onProgress(100, 'complete', '上传完成！')

    return {
      success: true,
      fileId: mergeData.fileId,
      message: '上传成功'
    }

  } catch (error) {
    console.error('上传失败:', error)
    onProgress && onProgress(0, 'error', error.message || '上传失败')
    throw error
  }
}

/**
 * 智能上传（自动选择普通上传或分片上传）
 * @param {File} file - 文件对象
 * @param {Object} options - 配置选项
 * @returns {Promise<Object>} 上传结果
 */
export async function smartUpload(file, options = {}) {
  if (file.size > CHUNK_THRESHOLD) {
    console.log(`文件大小 ${(file.size / 1024 / 1024).toFixed(2)}MB，使用分片上传`)
    return uploadLargeFile(file, options)
  } else {
    console.log(`文件大小 ${(file.size / 1024 / 1024).toFixed(2)}MB，使用普通上传`)
    // 这里可以调用原有的普通上传逻辑
    // 暂时也使用分片上传，保持一致性
    return uploadLargeFile(file, options)
  }
}

export default {
  calculateFileMD5,
  uploadLargeFile,
  smartUpload,
  CHUNK_SIZE,
  CHUNK_THRESHOLD
}
