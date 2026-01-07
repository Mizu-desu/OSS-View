<template>
  <div class="home-page">
    <!-- 导航栏 -->
    <header class="navbar">
      <div class="nav-container">
        <div class="nav-left">
          <h1 class="logo">OSS-View</h1>
        </div>
        <div class="nav-right">
          <el-button text @click="router.push('/login')">登录</el-button>
          <el-button type="primary" @click="router.push('/login')">开始使用</el-button>
        </div>
      </div>
    </header>

    <!-- Hero 区域 -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">
          现代化的文件管理系统
        </h1>
        <p class="hero-subtitle">
          安全、高效、简洁的云端文件存储解决方案
        </p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="router.push('/login')">
            立即开始
          </el-button>
          <el-button size="large" @click="scrollToFeatures">
            了解更多
          </el-button>
        </div>
      </div>
      <div class="hero-image">
        <div class="floating-card card-1">
          <el-icon :size="32"><Document /></el-icon>
          <span>文档管理</span>
        </div>
        <div class="floating-card card-2">
          <el-icon :size="32"><Upload /></el-icon>
          <span>快速上传</span>
        </div>
        <div class="floating-card card-3">
          <el-icon :size="32"><Download /></el-icon>
          <span>安全下载</span>
        </div>
      </div>
    </section>

    <!-- 特性区域 -->
    <section class="features-section" ref="featuresRef">
      <h2 class="section-title">强大功能</h2>
      <p class="section-subtitle">为你提供全方位的文件管理体验</p>
      
      <div class="features-grid">
        <div class="feature-card">
          <div class="feature-icon blue">
            <el-icon :size="40"><Upload /></el-icon>
          </div>
          <h3 class="feature-title">快速上传</h3>
          <p class="feature-desc">支持拖拽上传，多文件批量上传，最大支持100MB单文件</p>
        </div>

        <div class="feature-card">
          <div class="feature-icon green">
            <el-icon :size="40"><Lock /></el-icon>
          </div>
          <h3 class="feature-title">安全存储</h3>
          <p class="feature-desc">多重加密保护，确保你的文件安全无忧</p>
        </div>

        <div class="feature-card">
          <div class="feature-icon orange">
            <el-icon :size="40"><Share /></el-icon>
          </div>
          <h3 class="feature-title">便捷分享</h3>
          <p class="feature-desc">一键生成分享链接，随时随地访问你的文件</p>
        </div>

        <div class="feature-card">
          <div class="feature-icon purple">
            <el-icon :size="40"><View /></el-icon>
          </div>
          <h3 class="feature-title">在线预览</h3>
          <p class="feature-desc">支持多种文件格式在线预览，无需下载</p>
        </div>

        <div class="feature-card">
          <div class="feature-icon red">
            <el-icon :size="40"><Search /></el-icon>
          </div>
          <h3 class="feature-title">智能搜索</h3>
          <p class="feature-desc">快速检索文件，精准定位所需内容</p>
        </div>

        <div class="feature-card">
          <div class="feature-icon teal">
            <el-icon :size="40"><Setting /></el-icon>
          </div>
          <h3 class="feature-title">权限管理</h3>
          <p class="feature-desc">灵活的权限控制，满足不同场景需求</p>
        </div>
      </div>
    </section>

    <!-- CTA 区域 -->
    <section class="cta-section">
      <div class="cta-content">
        <h2 class="cta-title">准备好开始了吗？</h2>
        <p class="cta-subtitle">立即体验现代化的文件管理</p>
        <el-button type="primary" size="large" @click="router.push('/login')">
          免费使用
        </el-button>
      </div>
    </section>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-content">
        <p>&copy; 2026 OSS-View. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const featuresRef = ref(null)

const scrollToFeatures = () => {
  featuresRef.value?.scrollIntoView({ behavior: 'smooth' })
}
</script>

<style scoped>
.home-page {
  width: 100%;
  min-height: 100vh;
  background: var(--bg-primary);
}

/* 导航栏 */
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
}

.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 var(--spacing-lg);
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  font-size: 24px;
  font-weight: 800;
  margin: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
}

.nav-right {
  display: flex;
  gap: var(--spacing-md);
  align-items: center;
}

/* Hero 区域 */
.hero-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 120px var(--spacing-lg) 80px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 60px;
  align-items: center;
}

.hero-content {
  animation: fadeInUp 0.8s ease-out;
}

.hero-title {
  font-size: 56px;
  font-weight: 800;
  color: var(--text-primary);
  line-height: 1.2;
  margin-bottom: var(--spacing-lg);
  letter-spacing: -1.5px;
}

.hero-subtitle {
  font-size: 20px;
  color: var(--text-secondary);
  margin-bottom: var(--spacing-xl);
  line-height: 1.6;
}

.hero-actions {
  display: flex;
  gap: var(--spacing-md);
}

.hero-image {
  position: relative;
  height: 400px;
}

.floating-card {
  position: absolute;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-xl);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
  transition: all 0.3s;
}

.floating-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.floating-card span {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.card-1 {
  top: 20%;
  left: 10%;
  animation: float 3s ease-in-out infinite;
}

.card-2 {
  top: 50%;
  right: 20%;
  animation: float 3s ease-in-out infinite 1s;
}

.card-3 {
  bottom: 10%;
  left: 30%;
  animation: float 3s ease-in-out infinite 2s;
}

.card-1 .el-icon { color: var(--primary-color); }
.card-2 .el-icon { color: var(--success-color); }
.card-3 .el-icon { color: var(--info-color); }

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-20px);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 特性区域 */
.features-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 80px var(--spacing-lg);
  text-align: center;
}

.section-title {
  font-size: 42px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
  letter-spacing: -1px;
}

.section-subtitle {
  font-size: 18px;
  color: var(--text-secondary);
  margin-bottom: 60px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-xl);
  margin-top: 60px;
}

.feature-card {
  padding: var(--spacing-xl);
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-color);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.feature-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow-xl);
  border-color: transparent;
}

.feature-icon {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto var(--spacing-lg);
  color: white;
}

.feature-icon.blue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.feature-icon.green {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.feature-icon.orange {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.feature-icon.purple {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.feature-icon.red {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
}

.feature-icon.teal {
  background: linear-gradient(135deg, #14b8a6 0%, #0d9488 100%);
}

.feature-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
}

.feature-desc {
  font-size: 15px;
  color: var(--text-secondary);
  line-height: 1.6;
}

/* CTA 区域 */
.cta-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 80px var(--spacing-lg);
  text-align: center;
}

.cta-content {
  max-width: 800px;
  margin: 0 auto;
}

.cta-title {
  font-size: 42px;
  font-weight: 800;
  color: white;
  margin-bottom: var(--spacing-md);
  letter-spacing: -1px;
}

.cta-subtitle {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: var(--spacing-xl);
}

.cta-section .el-button {
  background: white;
  color: var(--primary-color);
  border: none;
  font-weight: 600;
}

.cta-section .el-button:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
}

/* 页脚 */
.footer {
  background: var(--bg-tertiary);
  border-top: 1px solid var(--border-color);
  padding: var(--spacing-xl) var(--spacing-lg);
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
  color: var(--text-secondary);
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 768px) {
  .hero-section {
    grid-template-columns: 1fr;
    padding-top: 60px;
  }

  .hero-title {
    font-size: 36px;
  }

  .hero-image {
    display: none;
  }

  .features-grid {
    grid-template-columns: 1fr;
  }

  .section-title {
    font-size: 32px;
  }

  .cta-title {
    font-size: 32px;
  }
}
</style>
