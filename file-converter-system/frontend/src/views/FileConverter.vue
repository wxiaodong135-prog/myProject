<template>
  <div class="container">
    <h1>文件转换器</h1>
    
    <div class="upload-section">
      <div class="file-input-group">
        <label for="fileInput">选择文件：</label>
        <input 
          type="file" 
          id="fileInput" 
          @change="handleFileSelect"
          :accept="acceptTypes"
        />
      </div>
      
      <div class="format-group">
        <label>转换为：</label>
        <select v-model="targetFormat">
          <option value="">选择格式</option>
          <option value="pdf">PDF</option>
          <option value="docx">Word文档</option>
          <option value="xlsx">Excel表格</option>
        </select>
      </div>

      <button 
        @click="convertFile" 
        :disabled="!selectedFile || !targetFormat || loading"
        class="convert-btn"
      >
        {{ loading ? '转换中...' : '开始转换' }}
      </button>

      <button @click="goToPdfSplit" class="split-btn">
        PDF分割工具
      </button>
    </div>

    <div v-if="error" class="error-message">
      {{ error }}
    </div>

    <div v-if="downloadUrl" class="result-section">
      <h3>转换完成！</h3>
      <a :href="downloadUrl" :download="downloadFileName" class="download-btn">
        下载文件
      </a>
    </div>

    <div class="tool-links">
      <h3>更多工具</h3>
      <div class="link-group">
        <router-link to="/image-compressor" class="tool-link">
          <div class="tool-icon">🖼️</div>
          <div class="tool-info">
            <h4>图片压缩</h4>
            <p>压缩图片大小，调整质量参数</p>
          </div>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Home',
  data() {
    return {
      selectedFile: null,
      targetFormat: '',
      loading: false,
      error: '',
      downloadUrl: '',
      downloadFileName: ''
    }
  },
  computed: {
    acceptTypes() {
      return '.pdf,.docx,.doc,.xlsx,.xls'
    }
  },
  methods: {
    handleFileSelect(event) {
      this.selectedFile = event.target.files[0]
      this.error = ''
      this.downloadUrl = ''
    },
    
    async convertFile() {
      if (!this.selectedFile || !this.targetFormat) return

      this.loading = true
      this.error = ''
      this.downloadUrl = ''

      const formData = new FormData()
      formData.append('file', this.selectedFile)

      try {
        const endpoint = this.getEndpoint()
        const response = await axios.post(endpoint, formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          },
          responseType: 'blob'
        })

        const blob = new Blob([response.data])
        this.downloadUrl = URL.createObjectURL(blob)
        this.downloadFileName = `converted.${this.targetFormat}`
      } catch (error) {
        this.error = '转换失败，请检查文件格式并重试。'
        console.error('转换错误:', error)
      } finally {
        this.loading = false
      }
    },

    goToPdfSplit() {
      this.$router.push('/pdf-split')
    },

    getEndpoint() {
      const fileExtension = this.selectedFile.name.split('.').pop().toLowerCase()
      
      const endpoints = {
        'pdf': {
          'docx': 'http://192.144.225.145:8083/api/convert/pdf-to-word',
          'xlsx': 'http://192.144.225.145:8083/api/convert/pdf-to-excel'
        },
        'docx': {
          'pdf': 'http://192.144.225.145:8083/api/convert/word-to-pdf',
          'xlsx': 'http://192.144.225.145:8083/api/convert/word-to-excel'
        },
        'doc': {
          'pdf': 'http://192.144.225.145:8083/api/convert/word-to-pdf',
          'xlsx': 'http://192.144.225.145:8083/api/convert/word-to-excel'
        },
        'xlsx': {
          'pdf': 'http://192.144.225.145:8083/api/convert/excel-to-pdf',
          'docx': 'http://192.144.225.145:8083/api/convert/excel-to-word'
        },
        'xls': {
          'pdf': 'http://192.144.225.145:8083/api/convert/excel-to-pdf',
          'docx': 'http://192.144.225.145:8083/api/convert/excel-to-word'
        }
      }

      return endpoints[fileExtension]?.[this.targetFormat] || ''
    }
  }
}
</script>

<style scoped>
.container {
  max-width: 600px;
  margin: 50px auto;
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
  gap: 20px;
}

.file-input-group,
.format-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

label {
  font-weight: 600;
  color: #555;
}

input[type="file"],
select {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 16px;
}

.convert-btn,
.split-btn {
  padding: 12px 24px;
  background: #007bff;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 16px;
}

.convert-btn:hover,
.split-btn:hover {
  background: #0056b3;
}

.convert-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.tool-links {
  margin-top: 40px;
  padding-top: 30px;
  border-top: 1px solid #eee;
}

.tool-links h3 {
  text-align: center;
  color: #333;
  margin-bottom: 20px;
}

.link-group {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.tool-link {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 10px;
  text-decoration: none;
  color: inherit;
  transition: transform 0.2s, box-shadow 0.2s;
  max-width: 300px;
}

.tool-link:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.tool-icon {
  font-size: 2em;
  flex-shrink: 0;
}

.tool-info h4 {
  margin: 0 0 5px 0;
  color: #007bff;
}

.tool-info p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

@media (max-width: 768px) {
  .link-group {
    flex-direction: column;
    align-items: center;
  }
  
  .tool-link {
    width: 100%;
    max-width: none;
  }
}

.error-message {
  color: #dc3545;
  background: #f8d7da;
  padding: 12px;
  border-radius: 5px;
  margin: 10px 0;
}

.result-section {
  margin-top: 20px;
  text-align: center;
}
</style>