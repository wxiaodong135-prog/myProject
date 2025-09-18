<template>
  <div class="image-compressor">
    <h1>图片压缩工具</h1>
    
    <div class="upload-section">
      <div class="file-input-group">
        <label for="imageInput">选择图片：</label>
        <input 
          type="file" 
          id="imageInput" 
          @change="handleImageSelect"
          accept="image/*"
          multiple
        />
      </div>
      
      <div class="settings-section">
        <div class="setting-group">
          <label>压缩质量：</label>
          <input 
            type="range" 
            v-model.number="quality" 
            min="10" 
            max="100" 
            step="5"
            class="quality-slider"
          />
          <span class="quality-value">{{ quality }}%</span>
        </div>
        
        <div class="setting-group">
          <label>最大宽度（像素）：</label>
          <input 
            type="number" 
            v-model.number="maxWidth" 
            min="100" 
            max="5000"
            placeholder="留空保持原尺寸"
          />
        </div>
        
        <div class="setting-group">
          <label>最大高度（像素）：</label>
          <input 
            type="number" 
            v-model.number="maxHeight" 
            min="100" 
            max="5000"
            placeholder="留空保持原尺寸"
          />
        </div>
        
        <div class="setting-group">
          <label>输出格式：</label>
          <select v-model="outputFormat">
            <option value="jpeg">JPEG</option>
            <option value="png">PNG</option>
            <option value="webp">WebP</option>
          </select>
        </div>
      </div>

      <button 
        @click="compressImages" 
        :disabled="!selectedImages.length || loading"
        class="compress-btn"
      >
        {{ loading ? '压缩中...' : `压缩 ${selectedImages.length} 张图片` }}
      </button>
    </div>

    <div v-if="error" class="error-message">
      {{ error }}
    </div>

    <div v-if="compressedImages.length" class="result-section">
      <h3>压缩完成！</h3>
      <div class="image-grid">
        <div v-for="(image, index) in compressedImages" :key="index" class="image-item">
          <img :src="image.preview" :alt="image.name" class="preview-image"/>
          <div class="image-info">
            <p><strong>{{ image.name }}</strong></p>
            <p>原始大小：{{ formatFileSize(image.originalSize) }}</p>
            <p>压缩后：{{ formatFileSize(image.compressedSize) }}</p>
            <p>压缩率：{{ image.compressionRatio }}%</p>
            <a :href="image.downloadUrl" :download="image.name" class="download-btn">
              下载
            </a>
          </div>
        </div>
      </div>
      
      <button @click="downloadAll" class="download-all-btn" v-if="compressedImages.length > 1">
        下载全部
      </button>
    </div>

    <div v-if="selectedImages.length && !compressedImages.length" class="preview-section">
      <h3>待处理图片预览</h3>
      <div class="image-grid">
        <div v-for="(image, index) in selectedImages" :key="index" class="image-item">
          <img :src="image.preview" :alt="image.name" class="preview-image"/>
          <div class="image-info">
            <p>{{ image.name }}</p>
            <p>{{ formatFileSize(image.size) }}</p>
          </div>
        </div>
      </div>
    </div>

    <div class="back-section">
      <router-link to="/" class="back-btn">返回主页</router-link>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'ImageCompressor',
  data() {
    return {
      selectedImages: [],
      quality: 80,
      maxWidth: null,
      maxHeight: null,
      outputFormat: 'jpeg',
      loading: false,
      error: '',
      compressedImages: [],
      originalDimensions: []
    }
  },
  methods: {
    handleImageSelect(event) {
      const files = Array.from(event.target.files)
      this.selectedImages = files.map(file => ({
        file,
        name: file.name,
        size: file.size,
        preview: URL.createObjectURL(file)
      }))
      
      // 获取图片原始尺寸并设置合理参数
      this.getImageDimensions(files)
      
      this.error = ''
      this.compressedImages = []
    },
    
    getImageDimensions(files) {
      this.originalDimensions = []
      files.forEach(file => {
        const img = new Image()
        img.onload = () => {
          this.originalDimensions.push({
            width: img.width,
            height: img.height
          })
          
          // 根据第一张图片设置合理的默认参数
          if (this.originalDimensions.length === 1) {
            this.setDefaultParameters(img.width, img.height)
          }
        }
        img.src = URL.createObjectURL(file)
      })
    },
    
    setDefaultParameters(originalWidth, originalHeight) {
      // 根据图片实际大小设置合理的默认压缩参数
      const maxDimension = Math.max(originalWidth, originalHeight)
      
      if (maxDimension > 2000) {
        // 大图：压缩到原图的50%
        this.maxWidth = Math.round(originalWidth * 0.5)
        this.maxHeight = Math.round(originalHeight * 0.5)
        this.quality = 75
      } else if (maxDimension > 1000) {
        // 中等图：压缩到原图的70%
        this.maxWidth = Math.round(originalWidth * 0.7)
        this.maxHeight = Math.round(originalHeight * 0.7)
        this.quality = 80
      } else {
        // 小图：保持原尺寸，只调整质量
        this.maxWidth = originalWidth
        this.maxHeight = originalHeight
        this.quality = 85
      }
      
      // 根据文件类型设置输出格式
      const firstFile = this.selectedImages[0]
      if (firstFile) {
        const extension = firstFile.name.split('.').pop().toLowerCase()
        if (['png', 'webp'].includes(extension)) {
          this.outputFormat = extension
        } else {
          this.outputFormat = 'jpeg'
        }
      }
    },

    async compressImages() {
      if (!this.selectedImages.length) return

      this.loading = true
      this.error = ''
      this.compressedImages = []

      try {
        const formData = new FormData()
        
        // 添加所有图片
        this.selectedImages.forEach(image => {
          formData.append('images', image.file)
        })
        
        // 添加压缩参数
        formData.append('quality', this.quality)
        formData.append('outputFormat', this.outputFormat)
        if (this.maxWidth) formData.append('maxWidth', this.maxWidth)
        if (this.maxHeight) formData.append('maxHeight', this.maxHeight)

        const response = await axios.post('http://192.144.225.145:8083/file-converter/api/compress/images', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          },
          responseType: 'blob'
        })

        const contentType = response.headers['content-type'];
        const blob = new Blob([response.data], { type: contentType });
        const url = URL.createObjectURL(blob);

        // 根据返回类型处理结果
        if (contentType && contentType.includes('application/zip')) {
          // 多文件压缩，显示压缩包
          const totalOriginalSize = this.selectedImages.reduce((sum, img) => sum + img.size, 0);
          
          this.compressedImages = [{
            name: 'compressed_images.zip',
            originalSize: totalOriginalSize,
            compressedSize: blob.size,
            compressionRatio: Math.round(((totalOriginalSize - blob.size) / totalOriginalSize) * 100),
            downloadUrl: url,
            preview: null // 压缩包不显示预览
          }];
        } else {
          // 单文件压缩
          const image = this.selectedImages[0];
          this.compressedImages = [{
            name: `compressed_${image.name}`,
            originalSize: image.size,
            compressedSize: blob.size,
            compressionRatio: Math.round(((image.size - blob.size) / image.size) * 100),
            downloadUrl: url,
            preview: URL.createObjectURL(blob)
          }];
        }

      } catch (error) {
        this.error = '压缩失败，请检查图片格式并重试。'
        console.error('压缩错误:', error)
      } finally {
        this.loading = false
      }
    },

    formatFileSize(bytes) {
      if (bytes === 0) return '0 Bytes'
      const k = 1024
      const sizes = ['Bytes', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    },
    
    clearResults() {
      this.compressedImages = []
      this.selectedImages = []
      this.originalDimensions = []
      this.maxWidth = null
      this.maxHeight = null
      this.quality = 80
      this.outputFormat = 'jpeg'
      const fileInput = this.$refs.fileInput
      if (fileInput) {
        fileInput.value = ''
      }
    },

    downloadAll() {
      // 实现批量下载功能
      this.compressedImages.forEach(image => {
        const link = document.createElement('a')
        link.href = image.downloadUrl
        link.download = image.name
        link.click()
      })
    }
  },
  beforeUnmount() {
    // 清理预览URL
    this.selectedImages.forEach(image => {
      if (image.preview) URL.revokeObjectURL(image.preview)
    })
  }
}
</script>

<style scoped>
.image-compressor {
  max-width: 1200px;
  margin: 30px auto;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

h1 {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

.upload-section {
  display: flex;
  flex-direction: column;
  gap: 25px;
  margin-bottom: 30px;
}

.settings-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.setting-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.setting-group label {
  font-weight: 600;
  color: #555;
}

.setting-group input,
.setting-group select {
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.quality-slider {
  margin: 10px 0;
}

.quality-value {
  font-weight: bold;
  color: #007bff;
}

.compress-btn {
  padding: 15px 30px;
  background: #28a745;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 16px;
  align-self: center;
}

.compress-btn:hover:not(:disabled) {
  background: #1e7e34;
}

.compress-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.error-message {
  color: #dc3545;
  background: #f8d7da;
  padding: 15px;
  border-radius: 5px;
  margin: 15px 0;
}

.result-section {
  margin-top: 30px;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.image-item {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 15px;
  background: white;
}

.preview-image {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
  margin-bottom: 10px;
}

.image-info p {
  margin: 5px 0;
  font-size: 14px;
  color: #666;
}

.download-btn {
  display: inline-block;
  padding: 8px 16px;
  background: #007bff;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-size: 14px;
  margin-top: 10px;
}

.download-btn:hover {
  background: #0056b3;
}

.download-all-btn {
  padding: 12px 24px;
  background: #17a2b8;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 16px;
  margin-top: 20px;
}

.back-section {
  margin-top: 40px;
  text-align: center;
}

.back-btn {
  padding: 10px 20px;
  background: #6c757d;
  color: white;
  text-decoration: none;
  border-radius: 5px;
  font-size: 16px;
}

.back-btn:hover {
  background: #545b62;
}

@media (max-width: 768px) {
  .image-compressor {
    margin: 15px;
    padding: 20px;
  }
  
  .settings-section {
    grid-template-columns: 1fr;
  }
  
  .image-grid {
    grid-template-columns: 1fr;
  }
}
</style>