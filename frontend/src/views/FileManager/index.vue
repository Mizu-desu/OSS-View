<template>
  <div class="file-manager">
    <el-container>
      <el-header height="64px">
        <div class="header-content">
          <div class="header-left">
            <div class="logo-wrapper">
              <el-icon :size="28" class="logo-icon"><FolderOpened /></el-icon>
              <h2 class="logo-title">文件管理系统</h2>
            </div>
          </div>
          <div class="header-right">
            <el-badge :value="fileStore.total" :max="99" class="file-badge">
              <el-icon :size="20" class="header-icon"><Files /></el-icon>
            </el-badge>
            <el-dropdown @command="handleCommand" class="user-dropdown">
              <div class="user-info">
                <el-avatar :size="36" :src="userInfo?.avatar" class="user-avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span class="username">{{ userInfo?.username }}</span>
                <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="center">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>
      
      <el-main>
        <div class="page-container">
          <!-- 页面头部 -->
          <div class="page-header">
            <div class="page-header-left">
              <h3 class="page-title">
                <el-icon class="title-icon"><Folder /></el-icon>
                我的文件
              </h3>
              <div class="file-stats">
                <span class="stat-item">
                  <el-icon><Document /></el-icon>
                  共 {{ fileStore.total }} 个文件
                </span>
                <span class="stat-item storage-stat">
                  <el-icon><Coin /></el-icon>
                  {{ formatSize(storageInfo.usedStorage) }} / {{ formatSize(storageInfo.storageQuota) }}
                  <span class="storage-usage">(已用 {{ storageInfo.usagePercentage.toFixed(1) }}%)</span>
                </span>
              </div>
            </div>
            <div class="page-actions">
              <el-button type="primary" icon="Upload" @click="handleUpload" class="action-btn">
                <span>上传文件</span>
              </el-button>
              <el-button icon="Refresh" @click="handleRefresh" class="action-btn">
                <span>刷新</span>
              </el-button>
            </div>
          </div>
          
          <!-- 文件列表卡片 -->
          <el-card class="file-list-card">
            <template #header>
              <div class="card-header">
                <div class="card-title">
                  <el-icon class="card-icon"><List /></el-icon>
                  <span>文件列表</span>
                </div>
                <el-input
                  v-model="searchKeyword"
                  placeholder="搜索文件名称..."
                  style="width: 240px"
                  clearable
                  @change="handleSearch"
                  class="search-input"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </div>
            </template>
            
            <el-table
              v-loading="fileStore.loading"
              :data="fileStore.fileList"
              style="width: 100%"
              stripe
            >
              <el-table-column prop="fileName" label="文件名" min-width="200">
                <template #default="{ row }">
                  <div class="file-name">
                    <el-icon :size="20" :style="{ color: getFileIconColor(row) }">
                      <component :is="getFileIcon(row)" />
                    </el-icon>
                    <span class="file-name-text">{{ row.fileName }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="fileSize" label="文件大小" width="120">
                <template #default="{ row }">
                  {{ formatFileSize(row.fileSize) }}
                </template>
              </el-table-column>
              <el-table-column prop="fileType" label="文件类型" width="150" />
              <el-table-column prop="uploadTime" label="上传时间" width="180">
                <template #default="{ row }">
                  {{ formatUploadTime(row.uploadTime) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <div class="action-buttons">
                    <el-tooltip content="预览" placement="top" v-if="canPreview(row)">
                      <el-button
                        type="primary"
                        circle
                        size="small"
                        icon="View"
                        @click="handlePreview(row)"
                      />
                    </el-tooltip>
                    <el-tooltip content="详情" placement="top">
                      <el-button
                        type="info"
                        circle
                        size="small"
                        icon="InfoFilled"
                        @click="handleViewDetail(row)"
                      />
                    </el-tooltip>
                    <el-tooltip content="下载" placement="top">
                      <el-button
                        type="success"
                        circle
                        size="small"
                        icon="Download"
                        @click="handleDownload(row)"
                      />
                    </el-tooltip>
                    <el-tooltip content="删除" placement="top">
                      <el-button
                        type="danger"
                        circle
                        size="small"
                        icon="Delete"
                        @click="handleDelete(row)"
                      />
                    </el-tooltip>
                  </div>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination
              v-if="fileStore.total > 0"
              class="pagination"
              :current-page="fileStore.currentPage"
              :page-size="fileStore.pageSize"
              :total="fileStore.total"
              layout="total, prev, pager, next"
              @current-change="handlePageChange"
            />
            
            <el-empty v-if="!fileStore.loading && fileStore.fileList.length === 0" description="暂无文件" />
          </el-card>
        </div>
      </el-main>
    </el-container>
    
    <!-- 文件上传对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="上传文件" width="600px" :close-on-click-modal="false">
      <el-upload
        drag
        :auto-upload="false"
        :on-change="handleFileChange"
        :file-list="uploadFileList"
        multiple
        :disabled="uploading"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持上传任意类型文件，单个文件最大 5GB（大文件自动分片上传）
          </div>
        </template>
      </el-upload>
      
      <!-- 上传进度显示 -->
      <div v-if="uploading && uploadFileList.length > 0" class="upload-progress-container">
        <el-divider content-position="left">上传进度</el-divider>
        <div v-for="item in uploadFileList" :key="item.uid" class="upload-progress-item">
          <div class="file-info">
            <el-icon class="file-icon"><Document /></el-icon>
            <div class="file-details">
              <div class="file-name">{{ item.name }}</div>
              <div class="file-size">{{ formatFileSize(item.size) }}</div>
            </div>
          </div>
          <div class="progress-info">
            <el-progress 
              :percentage="uploadProgressMap[item.fileId] || 0" 
              :status="uploadProgressMap[item.fileId] === 100 ? 'success' : undefined"
              :stroke-width="8"
            />
            <div class="status-text">{{ uploadStatusMap[item.fileId] || '准备中...' }}</div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="uploadDialogVisible = false" :disabled="uploading">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="handleConfirmUpload">
          确认上传
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 文件预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      :title="previewFile?.fileName"
      width="80%"
      top="5vh"
      @close="handlePreviewClose"
    >
      <div v-if="previewFile" class="preview-container">
        <!-- 图片预览 -->
        <div v-if="isImage(previewFile)" class="image-preview">
          <img :src="getPreviewUrl(previewFile.fileId)" :alt="previewFile.fileName" />
        </div>
        
        <!-- 文本预览 -->
        <div v-else-if="isText(previewFile)" class="text-preview">
          <pre>{{ previewContent }}</pre>
        </div>
        
        <!-- PDF预览 -->
        <div v-else-if="isPDF(previewFile)" class="pdf-preview">
          <iframe :src="getPreviewUrl(previewFile.fileId)" frameborder="0"></iframe>
        </div>
        
        <!-- 视频预览 -->
        <div v-else-if="isVideo(previewFile)" class="video-preview">
          <video 
            :src="getPreviewUrl(previewFile.fileId)" 
            controls 
            preload="metadata"
            style="max-width: 100%; max-height: 70vh;"
          >
            您的浏览器不支持视频播放
          </video>
        </div>
        
        <!-- 音频预览 -->
        <div v-else-if="isAudio(previewFile)" class="audio-preview">
          <audio :src="getPreviewUrl(previewFile.fileId)" controls></audio>
        </div>
        
        <!-- 不支持预览 -->
        <div v-else class="unsupported-preview">
          <el-icon :size="80"><Document /></el-icon>
          <p>此文件类型不支持预览</p>
          <el-button type="primary" @click="handleDownload(previewFile)">
            下载查看
          </el-button>
        </div>
      </div>
    </el-dialog>
    
    <!-- 文件详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="文件详情"
      width="550px"
      class="detail-dialog"
    >
      <div v-if="detailFile" class="file-detail">
        <!-- 文件基本信息 -->
        <div class="detail-section">
          <div class="section-title">
            <el-icon><Document /></el-icon>
            <span>基本信息</span>
          </div>
          <div class="detail-item">
            <span class="item-label">文件名：</span>
            <span class="item-value">{{ detailFile.fileName }}</span>
          </div>
          <div class="detail-item">
            <span class="item-label">文件大小：</span>
            <span class="item-value highlight">{{ formatFileSize(detailFile.fileSize) }}</span>
          </div>
          <div class="detail-item">
            <span class="item-label">文件类型：</span>
            <span class="item-value">
              <el-tag size="small" type="info">{{ detailFile.fileType || '未知' }}</el-tag>
            </span>
          </div>
          <div class="detail-item">
            <span class="item-label">文件扩展名：</span>
            <span class="item-value">
              <el-tag size="small">{{ detailFile.fileExt }}</el-tag>
            </span>
          </div>
          <div class="detail-item">
            <span class="item-label">上传时间：</span>
            <span class="item-value">{{ formatUploadTime(detailFile.uploadTime) }}</span>
          </div>
        </div>
        
        <!-- 文件技术信息 -->
        <div class="detail-section">
          <div class="section-title">
            <el-icon><SetUp /></el-icon>
            <span>技术信息</span>
          </div>
          <div class="detail-item">
            <span class="item-label">文件ID：</span>
            <span class="item-value code">{{ detailFile.fileId }}</span>
          </div>
          <div class="detail-item">
            <span class="item-label">文件哈希：</span>
            <span class="item-value code" style="word-break: break-all;">{{ detailFile.fileHash }}</span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useFileStore } from '@/stores/file'
import { formatFileSize, formatUploadTime } from '@/utils/file'
import { getToken } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStorageInfo } from '@/api/file'

const router = useRouter()
const authStore = useAuthStore()
const fileStore = useFileStore()

// 用户信息
const userInfo = computed(() => authStore.userInfo)

// 存储信息
const storageInfo = reactive({
  usedStorage: 0,
  storageQuota: 0,
  availableStorage: 0,
  usagePercentage: 0
})

// 搜索关键词
const searchKeyword = ref('')

// 上传相关
const uploadDialogVisible = ref(false)
const uploadFileList = ref([])
const uploading = ref(false)
const uploadProgressMap = ref({})
const uploadStatusMap = ref({})

// 预览相关
const previewDialogVisible = ref(false)
const previewFile = ref(null)
const previewContent = ref('')

// 详情相关
const detailDialogVisible = ref(false)
const detailFile = ref(null)

/**
 * 初始化
 */
onMounted(() => {
  fetchFileList()
  fetchStorageInfo()
})

/**
 * 监听预览对话框关闭，停止视频/音频播放
 */
watch(previewDialogVisible, (newVal) => {
  if (!newVal) {
    // 对话框关闭时，停止所有媒体播放
    const videos = document.querySelectorAll('.preview-container video')
    const audios = document.querySelectorAll('.preview-container audio')
    
    videos.forEach(video => {
      video.pause()
      video.currentTime = 0
    })
    
    audios.forEach(audio => {
      audio.pause()
      audio.currentTime = 0
    })
    
    // 清空预览数据
    previewFile.value = null
    previewContent.value = ''
  }
})

/**
 * 获取文件列表
 */
const fetchFileList = async () => {
  try {
    await fileStore.fetchFileList()
    // 刷新存储信息
    await fetchStorageInfo()
  } catch (error) {
    console.error('获取文件列表失败:', error)
  }
}

/**
 * 获取存储信息
 */
const fetchStorageInfo = async () => {
  try {
    const data = await getStorageInfo()
    Object.assign(storageInfo, data)
  } catch (error) {
    console.error('获取存储信息失败:', error)
  }
}

/**
 * 处理命令
 */
const handleCommand = (command) => {
  if (command === 'logout') {
    handleLogout()
  } else if (command === 'center') {
    router.push('/user/center')
  }
}

/**
 * 退出登录
 */
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗?', '提示', {
      type: 'warning'
    })
    
    await authStore.logout()
    router.push('/login')
  } catch (error) {
    // 用户取消
  }
}

/**
 * 上传文件
 */
const handleUpload = () => {
  uploadDialogVisible.value = true
  uploadFileList.value = []
}

/**
 * 文件变化
 */
const handleFileChange = (file, fileList) => {
  uploadFileList.value = fileList
}

/**
 * 确认上传
 */
const handleConfirmUpload = async () => {
  if (uploadFileList.value.length === 0) {
    ElMessage.warning('请选择要上传的文件')
    return
  }
  
  try {
    uploading.value = true
    
    // 初始化进度和状态
    uploadFileList.value.forEach((item, index) => {
      const fileId = `${Date.now()}_${index}`
      item.fileId = fileId
      uploadProgressMap.value[fileId] = 0
      uploadStatusMap.value[fileId] = '准备中...'
    })
    
    // 并发上传多个文件
    const uploadPromises = uploadFileList.value.map((item, index) => {
      return new Promise((resolve, reject) => {
        const file = item.raw
        const fileId = item.fileId
        
        // 上传进度回调（包含状态和消息）
        const onProgress = (percentage, status, message) => {
          const intPercentage = Math.floor(percentage)
          item.percentage = intPercentage
          uploadProgressMap.value[fileId] = intPercentage
          uploadStatusMap.value[fileId] = message || '上传中...'
        }
        
        fileStore.uploadFile(file, onProgress)
          .then(() => {
            uploadStatusMap.value[fileId] = '上传成功'
            resolve()
          })
          .catch((error) => {
            uploadStatusMap.value[fileId] = `上传失败: ${error.message || '未知错误'}`
            reject(error)
          })
      })
    })
    
    const results = await Promise.allSettled(uploadPromises)
    
    // 统计成功和失败数量
    const successCount = results.filter(r => r.status === 'fulfilled').length
    const failCount = results.filter(r => r.status === 'rejected').length
    
    if (successCount > 0) {
      ElMessage.success(`成功上传 ${successCount} 个文件${failCount > 0 ? `, ${failCount} 个失败` : ''}`)
    } else {
      ElMessage.error('文件上传失败')
    }
    
    // 延迟关闭对话框，让用户看到完成状态
    setTimeout(() => {
      uploadDialogVisible.value = false
      uploadFileList.value = []
      uploadProgressMap.value = {}
      uploadStatusMap.value = {}
    }, 2000)
    
    // 刷新列表
    await fetchFileList()
  } catch (error) {
    console.error('上传失败:', error)
  } finally {
    uploading.value = false
  }
}

/**
 * 下载文件
 */
const handleDownload = async (row) => {
  try {
    await fileStore.downloadFile(row.fileId, row.fileName)
  } catch (error) {
    console.error('下载失败:', error)
  }
}

/**
 * 删除文件
 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除文件 "${row.fileName}" 吗?`, '提示', {
      type: 'warning'
    })
    
    await fileStore.deleteFile(row.fileId)
    
    // 刷新列表
    await fetchFileList()
  } catch (error) {
    // 用户取消或删除失败
  }
}

/**
 * 预览文件
 */
const handlePreview = async (row) => {
  console.log('预览文件:', row)
  console.log('文件类型:', row.fileType)
  console.log('文件名:', row.fileName)
  console.log('是否为视频:', isVideo(row))
  
  previewFile.value = row
  previewDialogVisible.value = true
  
  // 如果是文本文件，需要加载内容
  if (isText(row)) {
    try {
      const response = await fetch(getPreviewUrl(row.fileId))
      previewContent.value = await response.text()
    } catch (error) {
      console.error('加载文本内容失败:', error)
      ElMessage.error('加载文本内容失败')
    }
  }
}

/**
 * 关闭预览对话框时停止媒体播放
 */
const handlePreviewClose = () => {
  // 停止所有视频和音频
  const videos = document.querySelectorAll('.preview-container video')
  const audios = document.querySelectorAll('.preview-container audio')
  
  videos.forEach(video => {
    if (!video.paused) {
      video.pause()
    }
    video.currentTime = 0
    // 清空src以释放资源
    video.src = ''
  })
  
  audios.forEach(audio => {
    if (!audio.paused) {
      audio.pause()
    }
    audio.currentTime = 0
    // 清空src以释放资源
    audio.src = ''
  })
  
  console.log('已停止所有媒体播放')
}

/**
 * 查看文件详情
 */
const handleViewDetail = async (row) => {
  try {
    const response = await fetch(`${import.meta.env.VITE_API_BASE_URL}/files/${row.fileId}`, {
      headers: {
        'Authorization': `Bearer ${getToken()}`
      }
    })
    const result = await response.json()
    if (result.code === 200) {
      detailFile.value = result.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    console.error('获取文件详情失败:', error)
    ElMessage.error('获取文件详情失败')
  }
}

/**
 * 获取预览URL（带认证token）
 */
const getPreviewUrl = (fileId) => {
  const token = getToken()
  return `${import.meta.env.VITE_API_BASE_URL}/files/${fileId}/preview?token=${token}`
}

/**
 * 判断是否可以预览
 */
const canPreview = (file) => {
  return isImage(file) || isText(file) || isPDF(file) || isVideo(file) || isAudio(file)
}

/**
 * 判断是否为图片
 */
const isImage = (file) => {
  const imageTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp', 'image/svg+xml']
  const imageExts = ['.jpg', '.jpeg', '.png', '.gif', '.webp', '.svg']
  return imageTypes.includes(file.fileType) || imageExts.some(ext => file.fileName?.toLowerCase().endsWith(ext))
}

/**
 * 判断是否为文本
 */
const isText = (file) => {
  const textTypes = ['text/plain', 'text/html', 'text/css', 'text/javascript', 'application/json', 'application/xml']
  const textExts = ['.txt', '.md', '.html', '.css', '.js', '.json', '.xml', '.log', '.csv']
  return textTypes.includes(file.fileType) || textExts.some(ext => file.fileName?.toLowerCase().endsWith(ext))
}

/**
 * 判断是否为PDF
 */
const isPDF = (file) => {
  return file.fileType === 'application/pdf' || file.fileName?.toLowerCase().endsWith('.pdf')
}

/**
 * 判断是否为视频
 */
const isVideo = (file) => {
  const videoTypes = [
    'video/mp4', 
    'video/webm', 
    'video/ogg', 
    'video/mpeg',
    'video/quicktime',  // .mov
    'video/x-msvideo',  // .avi
    'video/x-matroska', // .mkv
    'video/x-flv'       // .flv
  ]
  const videoExts = [
    '.mp4', '.m4v',
    '.webm',
    '.ogg', '.ogv',
    '.mov',
    '.avi',
    '.mkv',
    '.flv',
    '.wmv',
    '.3gp'
  ]
  return videoTypes.includes(file.fileType) || videoExts.some(ext => file.fileName?.toLowerCase().endsWith(ext))
}

/**
 * 判断是否为音频
 */
const isAudio = (file) => {
  const audioTypes = ['audio/mpeg', 'audio/wav', 'audio/ogg']
  const audioExts = ['.mp3', '.wav', '.ogg', '.flac']
  return audioTypes.includes(file.fileType) || audioExts.some(ext => file.fileName?.toLowerCase().endsWith(ext))
}

/**
 * 搜索文件
 */
const handleSearch = () => {
  fileStore.setFilters({ keyword: searchKeyword.value })
  fetchFileList()
}

/**
 * 刷新列表
 */
const handleRefresh = () => {
  searchKeyword.value = ''
  fileStore.clearFilters()
  fetchFileList()
}

/**
 * 分页变化
 */
const handlePageChange = (page) => {
  fileStore.setCurrentPage(page)
  fetchFileList()
}

/**
 * 根据文件类型获取图标
 */
const getFileIcon = (file) => {
  if (isImage(file)) return 'Picture'
  if (isVideo(file)) return 'VideoPlay'
  if (isAudio(file)) return 'Headset'
  if (isPDF(file)) return 'Reading'
  if (isText(file)) return 'DocumentCopy'
  
  // 根据扩展名判断
  const fileName = file.fileName?.toLowerCase() || ''
  if (fileName.endsWith('.zip') || fileName.endsWith('.rar') || fileName.endsWith('.7z')) return 'Box'
  if (fileName.endsWith('.doc') || fileName.endsWith('.docx')) return 'Document'
  if (fileName.endsWith('.xls') || fileName.endsWith('.xlsx')) return 'Tickets'
  if (fileName.endsWith('.ppt') || fileName.endsWith('.pptx')) return 'Present'
  
  return 'Document'
}

/**
 * 根据文件类型获取颜色
 */
const getFileIconColor = (file) => {
  if (isImage(file)) return '#10b981'
  if (isVideo(file)) return '#f59e0b'
  if (isAudio(file)) return '#8b5cf6'
  if (isPDF(file)) return '#ef4444'
  if (isText(file)) return '#3b82f6'
  return '#6366f1'
}

/**
 * 格式化文件大小
 */
const formatSize = (size) => {
  if (!size || size === 0) return '0 B'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  if (size < 1024 * 1024 * 1024) return (size / 1024 / 1024).toFixed(2) + ' MB'
  return (size / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}

/**
 * 根据使用率获取进度条颜色
 */
const getProgressColor = (percentage) => {
  if (percentage < 50) return '#67c23a'  // 绿色
  if (percentage < 80) return '#e6a23c'  // 黄色
  return '#f56c6c'  // 红色
}
</script>

<style scoped>
/* ============ 基础布局 ============ */
.file-manager {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  animation: fadeIn 0.6s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.el-container {
  height: 100%;
}

/* ============ 头部样式 ============ */
.el-header {
  background: #ffffff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  z-index: 100;
  animation: slideDown 0.5s ease-out;
}

@keyframes slideDown {
  from {
    transform: translateY(-100%);
  }
  to {
    transform: translateY(0);
  }
}

.header-content {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 8px;
}

.header-left .logo-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  animation: slideInLeft 0.6s ease-out;
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.logo-icon {
  color: #667eea;
  animation: rotate 0.6s ease-out;
}

@keyframes rotate {
  from {
    transform: rotate(-180deg);
  }
  to {
    transform: rotate(0);
  }
}

.logo-title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 0.5px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
  animation: slideInRight 0.6s ease-out;
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.file-badge {
  cursor: pointer;
  transition: all 0.3s;
}

.file-badge:hover {
  transform: scale(1.1);
}

.header-icon {
  color: #667eea;
  transition: all 0.3s;
}

.file-badge:hover .header-icon {
  color: #764ba2;
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 14px;
  border-radius: 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
}

.user-info:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

.user-avatar {
  transition: all 0.3s;
}

.user-info:hover .user-avatar {
  transform: scale(1.1) rotate(5deg);
}

.username {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.dropdown-icon {
  font-size: 12px;
  color: var(--text-secondary);
  transition: transform 0.3s;
}

.user-info:hover .dropdown-icon {
  transform: rotate(180deg);
}

/* ============ 页面主体 ============ */
.el-main {
  padding: 24px;
  overflow-y: auto;
}

.page-container {
  max-width: 1400px;
  margin: 0 auto;
  animation: slideInUp 0.6s ease-out;
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 24px;
  padding: 0 4px;
}

.page-header-left {
  flex: 1;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 12px 0;
}

.title-icon {
  color: #667eea;
  animation: bounce 0.8s ease-out;
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.file-stats {
  display: flex;
  gap: 20px;
  margin-top: 8px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: var(--text-secondary);
  padding: 6px 12px;
  background: rgba(102, 126, 234, 0.08);
  border-radius: 20px;
  transition: all 0.3s;
}

.stat-item:hover {
  background: rgba(102, 126, 234, 0.15);
  transform: translateX(5px);
}

.stat-item .el-icon {
  color: #667eea;
}

.stat-item.storage-stat {
  background: rgba(245, 158, 11, 0.08);
}

.stat-item.storage-stat:hover {
  background: rgba(245, 158, 11, 0.15);
}

.stat-item.storage-stat .el-icon {
  color: #f59e0b;
}

.storage-usage {
  font-size: 12px;
  color: var(--text-tertiary);
  margin-left: 4px;
}

.page-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  min-width: 110px;
  height: 40px;
  font-weight: 600;
  border-radius: 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.action-btn:hover {
  transform: translateY(-2px) scale(1.02);
}

.action-btn.el-button--primary:hover {
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

/* ============ 文件卡片 ============ */
.file-list-card {
  margin-top: 20px;
  border-radius: 16px;
  overflow: hidden;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  background: #ffffff;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: scaleIn 0.5s ease-out 0.2s both;
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.file-list-card:hover {
  box-shadow: 0 8px 30px rgba(102, 126, 234, 0.15);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 0;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.card-icon {
  color: #667eea;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
}

.search-input {
  transition: all 0.3s;
}

.search-input:hover,
.search-input:focus-within {
  transform: translateY(-1px);
}

/* ============ 表格样式 ============ */
:deep(.el-table) {
  border-radius: 12px;
  overflow: hidden;
}

:deep(.el-table__row) {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

:deep(.el-table__row:hover) {
  background: linear-gradient(90deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%) !important;
  transform: scale(1.002);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.file-name {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 500;
  transition: all 0.3s;
}

.file-name:hover {
  transform: translateX(5px);
}

.file-name .el-icon {
  transition: all 0.3s;
}

.file-name:hover .el-icon {
  transform: scale(1.2) rotate(5deg);
}

.file-name-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ============ 操作按钮 ============ */
:deep(.el-button--primary.is-link) {
  color: #667eea;
  font-weight: 600;
  transition: all 0.3s;
}

:deep(.el-button--primary.is-link:hover) {
  color: #764ba2;
  transform: translateX(3px);
}

:deep(.el-button--info.is-link) {
  color: #3b82f6;
  font-weight: 600;
  transition: all 0.3s;
}

:deep(.el-button--info.is-link:hover) {
  color: #2563eb;
  transform: translateX(3px);
}

:deep(.el-button--danger.is-link) {
  color: #ef4444;
  font-weight: 600;
  transition: all 0.3s;
}

:deep(.el-button--danger.is-link:hover) {
  color: #dc2626;
  transform: translateX(3px);
}

/* ============ 操作按钮 ============ */
.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
  justify-content: center;
}

.action-buttons .el-button {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.action-buttons .el-button:hover {
  transform: translateY(-2px) scale(1.1);
}

.action-buttons .el-button.el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.action-buttons .el-button.el-button--primary:hover {
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.action-buttons .el-button.el-button--info {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border: none;
}

.action-buttons .el-button.el-button--info:hover {
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
}

.action-buttons .el-button.el-button--success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
}

.action-buttons .el-button.el-button--success:hover {
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.4);
}

.action-buttons .el-button.el-button--danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  border: none;
}

.action-buttons .el-button.el-button--danger:hover {
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.4);
}

/* ============ 分页样式 ============ */
.pagination {
  margin-top: 28px;
  display: flex;
  justify-content: center;
}

:deep(.el-pagination) {
  gap: 8px;
}

:deep(.el-pagination .el-pager li) {
  border-radius: 8px;
  transition: all 0.3s;
}

:deep(.el-pagination .el-pager li:hover) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #ffffff;
  transform: translateY(-2px);
}

:deep(.el-pagination .el-pager li.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #ffffff;
  font-weight: 600;
}

:deep(.el-pagination button) {
  border-radius: 8px;
  transition: all 0.3s;
}

:deep(.el-pagination button:hover) {
  background: rgba(102, 126, 234, 0.1);
  transform: scale(1.1);
}

/* ============ 空状态 ============ */
:deep(.el-empty) {
  padding: 60px 0;
}

:deep(.el-empty__image) {
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

:deep(.el-empty__description) {
  color: var(--text-secondary);
  font-size: 14px;
}

/* ============ 上传对话框 ============ */
:deep(.el-dialog) {
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

:deep(.el-dialog__header) {
  border-bottom: 1px solid var(--border-color);
  padding: 20px 24px;
}

:deep(.el-dialog__title) {
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

.el-icon--upload {
  font-size: 64px;
  color: #667eea;
  margin: 40px 0 16px;
  animation: bounce 2s ease-in-out infinite;
}

.el-upload__text {
  font-size: 14px;
  color: var(--text-secondary);
}

.el-upload__text em {
  color: #667eea;
  font-style: normal;
  font-weight: 600;
  text-decoration: underline;
}

.el-upload-dragger {
  border-radius: 12px;
  border: 2px dashed var(--border-color);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.02) 0%, rgba(118, 75, 162, 0.02) 100%);
}

.el-upload-dragger:hover {
  border-color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08) 0%, rgba(118, 75, 162, 0.08) 100%);
  transform: scale(1.02);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.15);
}

/* ============ 上传进度显示 ============ */
.upload-progress-container {
  margin-top: 20px;
  max-height: 400px;
  overflow-y: auto;
}

.upload-progress-item {
  margin-bottom: 20px;
  padding: 16px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.03) 0%, rgba(118, 75, 162, 0.03) 100%);
  border-radius: 12px;
  border: 1px solid var(--border-color);
  transition: all 0.3s;
}

.upload-progress-item:hover {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}

.file-info {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.file-icon {
  font-size: 28px;
  color: #667eea;
  margin-right: 12px;
  flex-shrink: 0;
}

.file-details {
  flex: 1;
  min-width: 0;
}

.file-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 4px;
}

.file-size {
  font-size: 12px;
  color: var(--text-secondary);
}

.progress-info {
  margin-top: 8px;
}

.status-text {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.status-text::before {
  content: '●';
  font-size: 8px;
  color: #667eea;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.4;
  }
}

/* 表格行hover效果增强 */
:deep(.el-table__row) {
  transition: all 0.2s;
}

:deep(.el-table__row:hover) {
  transform: scale(1.002);
}

/* 按钮样式增强 */
:deep(.el-button--primary.is-link) {
  color: var(--primary-color);
  font-weight: 500;
}

:deep(.el-button--primary.is-link:hover) {
  color: var(--primary-light);
}

:deep(.el-button--danger.is-link) {
  color: var(--danger-color);
  font-weight: 500;
}

:deep(.el-button--danger.is-link:hover) {
  color: #dc2626;
}

/* ============ 预览对话框 ============ */
.preview-container {
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: fadeIn 0.5s ease-out;
}

.image-preview {
  width: 100%;
  text-align: center;
}

.image-preview img {
  max-width: 100%;
  max-height: 70vh;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  transition: all 0.3s;
}

.image-preview img:hover {
  transform: scale(1.02);
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.2);
}

.text-preview {
  width: 100%;
  max-height: 70vh;
  overflow: auto;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.03) 0%, rgba(118, 75, 162, 0.03) 100%);
  border-radius: 12px;
  padding: 20px;
  border: 1px solid var(--border-color);
}

.text-preview pre {
  margin: 0;
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: 'Monaco', 'Menlo', 'Courier New', monospace;
  font-size: 14px;
  line-height: 1.6;
  color: var(--text-primary);
}

.pdf-preview,
.video-preview {
  width: 100%;
  height: 70vh;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.pdf-preview iframe,
.video-preview video {
  width: 100%;
  height: 100%;
  border-radius: 12px;
}

.audio-preview {
  width: 100%;
  padding: 40px;
  text-align: center;
}

.audio-preview audio {
  width: 100%;
  max-width: 600px;
  border-radius: 40px;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.2);
}

.unsupported-preview {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-secondary);
}

.unsupported-preview .el-icon {
  color: var(--text-tertiary);
  margin-bottom: 20px;
  animation: float 3s ease-in-out infinite;
}

.unsupported-preview p {
  font-size: 16px;
  margin-bottom: 30px;
  color: var(--text-secondary);
}

/* ============ 文件详情 ============ */
.file-detail {
  padding: 0;
}

.detail-section {
  margin-bottom: 24px;
}

.detail-section:last-child {
  margin-bottom: 0;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 2px solid rgba(102, 126, 234, 0.15);
}

.section-title .el-icon {
  color: #667eea;
  font-size: 18px;
}

.detail-item {
  display: flex;
  align-items: flex-start;
  padding: 12px 16px;
  border-radius: 8px;
  margin-bottom: 8px;
  background: rgba(102, 126, 234, 0.03);
  transition: all 0.3s;
}

.detail-item:hover {
  background: rgba(102, 126, 234, 0.08);
  transform: translateX(3px);
}

.detail-item:last-child {
  margin-bottom: 0;
}

.item-label {
  min-width: 90px;
  font-weight: 500;
  color: var(--text-secondary);
  font-size: 14px;
}

.item-value {
  flex: 1;
  color: var(--text-primary);
  font-size: 14px;
  word-break: break-word;
}

.item-value.highlight {
  color: #667eea;
  font-weight: 600;
}

.item-value.code {
  font-family: 'Monaco', 'Menlo', 'Courier New', monospace;
  font-size: 12px;
  color: var(--text-secondary);
  background: rgba(0, 0, 0, 0.05);
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-block;
  max-width: 100%;
}

.detail-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid var(--border-color);
  padding: 20px 24px;
}

.detail-dialog :deep(.el-dialog__body) {
  padding: 24px;
}
</style>
