<template>
  <div class="home-container">
    <header class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">文件工具箱</h1>
        <p class="hero-subtitle">简单高效的文件处理工具集合</p>
      </div>
    </header>

    <main class="tools-section">
      <div class="container">
        <h2 class="section-title">选择工具</h2>
        <div class="tools-grid">
          <!-- 文件转换器卡片 -->
          <div class="tool-card" @click="navigateTo('/file-converter')">
            <div class="card-icon">
              <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
                <line x1="16" y1="13" x2="8" y2="13"></line>
                <line x1="16" y1="17" x2="8" y2="17"></line>
                <polyline points="10 9 9 9 8 9"></polyline>
              </svg>
            </div>
            <div class="card-content">
              <h3 class="card-title">文件转换器</h3>
              <p class="card-description">支持多种文件格式之间的相互转换，包括PDF、Word、Excel等</p>
              <span class="card-action">开始使用 →</span>
            </div>
          </div>

          <!-- PDF分割卡片 -->
          <div class="tool-card" @click="navigateTo('/pdf-split')">
            <div class="card-icon">
              <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
                <line x1="16" y1="13" x2="8" y2="13"></line>
                <line x1="16" y1="17" x2="8" y2="17"></line>
                <polyline points="10 9 9 9 8 9"></polyline>
                <line x1="10" y1="12" x2="8" y2="12"></line>
                <line x1="10" y1="15" x2="8" y2="15"></line>
              </svg>
            </div>
            <div class="card-content">
              <h3 class="card-title">PDF分割</h3>
              <p class="card-description">将PDF文件按页数或自定义范围分割成多个文件，支持批量处理</p>
              <span class="card-action">开始使用 →</span>
            </div>
          </div>

          <!-- 图片压缩卡片 -->
          <div class="tool-card" @click="navigateTo('/image-compressor')">
            <div class="card-icon">
              <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                <circle cx="8.5" cy="8.5" r="1.5"></circle>
                <polyline points="21 15 16 10 5 21"></polyline>
              </svg>
            </div>
            <div class="card-content">
              <h3 class="card-title">图片压缩</h3>
              <p class="card-description">智能压缩图片大小，支持JPEG、PNG、WebP格式，可调整压缩质量和尺寸</p>
              <span class="card-action">开始使用 →</span>
            </div>
          </div>
        </div>
      </div>
    </main>

    <footer class="footer">
      <div class="container">
        <p>&copy; 2024 文件工具箱. 让文件处理更简单</p>
      </div>
    </footer>
  </div>
</template>

<script>
export default {
  name: 'Home',
  methods: {
    navigateTo(path) {
      this.$router.push(path);
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.hero-section {
  padding: 80px 0;
  text-align: center;
  color: white;
}

.hero-content {
  max-width: 600px;
  margin: 0 auto;
  padding: 0 20px;
}

.hero-title {
  font-size: 3.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
  background: linear-gradient(45deg, #fff, #f0f0f0);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 1.25rem;
  opacity: 0.9;
  margin-bottom: 2rem;
}

.tools-section {
  padding: 60px 0;
  background: white;
  border-radius: 20px 20px 0 0;
  margin-top: -20px;
  position: relative;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-title {
  text-align: center;
  font-size: 2.5rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 3rem;
}

.tools-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 2rem;
  margin-bottom: 3rem;
}

.tool-card {
  background: white;
  border-radius: 16px;
  padding: 2.5rem;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid #e2e8f0;
}

.tool-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.tool-card-coming {
  opacity: 0.6;
  cursor: not-allowed;
}

.tool-card-coming:hover {
  transform: none;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

.card-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 1.5rem;
  color: #667eea;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea20, #764ba220);
  border-radius: 50%;
  padding: 1rem;
}

.tool-card-coming .card-icon {
  color: #a0aec0;
  background: linear-gradient(135deg, #e2e8f0, #cbd5e0);
}

.card-content {
  text-align: center;
}

.card-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 1rem;
}

.card-description {
  color: #4a5568;
  line-height: 1.6;
  margin-bottom: 1.5rem;
}

.card-action {
  color: #667eea;
  font-weight: 600;
  font-size: 1.1rem;
  transition: color 0.3s ease;
}

.tool-card:hover .card-action {
  color: #764ba2;
}

.footer {
  background: #2d3748;
  color: white;
  text-align: center;
  padding: 2rem 0;
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 2.5rem;
  }
  
  .hero-subtitle {
    font-size: 1.1rem;
  }
  
  .tools-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
  
  .tool-card {
    padding: 2rem;
  }
}
</style>