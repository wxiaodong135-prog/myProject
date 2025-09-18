<template>
  <div class="pdf-split-container">
    <div class="header">
      <button @click="goBack" class="btn-back">← 返回主页</button>
      <h2>PDF分割工具</h2>
      <p>上传PDF文件，选择分割方式，生成多个新的PDF文件</p>
    </div>

    <!-- 文件上传区域 -->
    <div class="upload-section">
      <div class="upload-area" @drop="handleDrop" @dragover.prevent @dragenter.prevent @click="$refs.fileInput.click()">
        <input
          type="file"
          ref="fileInput"
          accept=".pdf"
          @change="handleFileSelect"
          style="display: none"
        />
        <div class="upload-content">
          <i class="upload-icon">📄</i>
          <p>点击上传或拖拽PDF文件到此处</p>
          <small>支持100MB以内的PDF文件</small>
        </div>
      </div>

      <div v-if="selectedFile" class="file-info">
        <div class="file-item">
          <span class="file-name">{{ selectedFile.name }}</span>
          <span class="file-size">{{ formatFileSize(selectedFile.size) }}</span>
          <span v-if="pdfInfo" class="file-pages">{{ pdfInfo.totalPages }}页</span>
          <button @click="clearFile" class="btn-clear">×</button>
        </div>
      </div>
    </div>



    <!-- PDF预览区域 -->
    <div v-if="selectedFile" class="preview-section">
      <h3>PDF预览</h3>
      <div class="preview-container">
        <iframe :src="pdfUrl" class="pdf-viewer" frameborder="0" v-if="pdfUrl"></iframe>
        <div v-else class="preview-placeholder">
          <i class="preview-icon">📄</i>
          <p>PDF文件已选择，准备预览</p>
        </div>
      </div>
    </div>

    <!-- 分割配置区域 -->
    <div v-if="selectedFile && pdfInfo" class="split-config-section">
      <h3>分割配置</h3>
      
      <!-- 分割方式选择 -->
      <div class="split-type-selector">
        <label class="radio-label">
          <input type="radio" v-model="splitType" value="fixed" />
          固定页数分割
        </label>
        <label class="radio-label">
          <input type="radio" v-model="splitType" value="custom" />
          自定义分割
        </label>
      </div>

      <!-- 固定页数分割配置 -->
      <div v-if="splitType === 'fixed'" class="config-panel">
        <div class="form-group">
          <label>每文件页数：</label>
          <input
            type="number"
            v-model.number="pagesPerFile"
            :min="1"
            :max="pdfInfo.totalPages"
            class="form-input"
          />
          <span>预计生成 {{ Math.ceil(pdfInfo.totalPages / pagesPerFile) }} 个文件</span>
        </div>
      </div>

      <!-- 自定义分割配置 -->
      <div v-if="splitType === 'custom'" class="config-panel">
        <div class="custom-ranges">
          <div v-for="(range, index) in customRanges" :key="index" class="range-item">
            <span>第 {{ range.start }} 页 到 第 {{ range.end }} 页</span>
            <span>共 {{ range.end - range.start + 1 }} 页</span>
            <button @click="removeRange(index)" class="btn-remove">删除</button>
          </div>
          
          <div class="add-range">
            <input
              type="number"
              v-model.number="newRange.start"
              :min="1"
              :max="pdfInfo.totalPages"
              placeholder="起始页"
              class="form-input small"
            />
            <span>-</span>
            <input
              type="number"
              v-model.number="newRange.end"
              :min="newRange.start"
              :max="pdfInfo.totalPages"
              placeholder="结束页"
              class="form-input small"
            />
            <button @click="addRange" class="btn-add">添加</button>
          </div>
        </div>
      </div>

      <!-- 分割按钮 -->
      <div class="action-buttons">
        <button 
          @click="splitPdf" 
          :disabled="isProcessing || !canSplit"
          class="btn-primary"
        >
          {{ isProcessing ? '分割中...' : '开始分割' }}
        </button>
      </div>
    </div>

    <!-- 分割结果 -->
    <div v-if="splitResult" class="result-section">
      <h3>分割结果</h3>
      <div class="result-info">
        <p>成功分割为 {{ splitResult.fileCount }} 个文件</p>
        <div class="download-links">
          <a 
            v-for="(file, index) in splitResult.files" 
            :key="index"
            :href="file.downloadUrl"
            :download="file.name"
            class="download-link"
          >
            {{ file.name }} ({{ formatFileSize(file.size) }})
          </a>
        </div>
      </div>
    </div>

    <!-- 错误提示 -->
    <div v-if="error" class="error-message">
      {{ error }}
    </div>
  </div>
</template>

<script>
export default {
  name: 'PdfSplit',
  data() {
    return {
      selectedFile: null,
      pdfInfo: null,
      pdfUrl: null,
      splitType: 'fixed',
      pagesPerFile: 1,
      customRanges: [],
      newRange: { start: 1, end: 1 },
      isProcessing: false,
      splitResult: null,
      error: null
    }
  },
  computed: {
    canSplit() {
      if (this.splitType === 'fixed') {
        return this.pagesPerFile > 0 && this.pagesPerFile <= this.pdfInfo?.totalPages;
      } else {
        return this.customRanges.length > 0;
      }
    }
  },
  methods: {
    handleFileSelect(event) {
      const file = event.target.files[0];
      if (file) {
        this.processFile(file);
      }
    },
    handleDrop(event) {
      event.preventDefault();
      event.stopPropagation();
      const files = event.dataTransfer.files;
      if (files.length > 0 && files[0].type === 'application/pdf') {
        this.processFile(files[0]);
      }
    },
    processFile(file) {
      this.clearFile();
      this.selectedFile = file;
      this.pdfUrl = URL.createObjectURL(file);
      this.getPdfInfo(file);
    },
    async getPdfInfo(file) {
      try {
        const formData = new FormData();
        formData.append('file', file);

        const response = await fetch('http://192.144.225.145:8083/api/pdf-split/info', {
          method: 'POST',
          body: formData
        });

        const result = await response.json();
        if (result.success) {
          this.pdfInfo = result.data;
          this.pagesPerFile = Math.max(1, Math.floor(this.pdfInfo.totalPages / 2));
        } else {
          this.error = result.error;
        }
      } catch (error) {
        this.error = '获取PDF信息失败: ' + error.message;
      }
    },
    addRange() {
      if (this.newRange.start <= this.newRange.end && 
          this.newRange.start >= 1 && 
          this.newRange.end <= this.pdfInfo.totalPages) {
        this.customRanges.push({
          start: this.newRange.start,
          end: this.newRange.end
        });
        this.newRange = { start: 1, end: 1 };
      }
    },
    removeRange(index) {
      this.customRanges.splice(index, 1);
    },
    async splitPdf() {
      if (!this.canSplit) return;

      this.isProcessing = true;
      this.error = null;

      try {
        const formData = new FormData();
        formData.append('file', this.selectedFile);

        let response;
        if (this.splitType === 'fixed') {
          response = await fetch(`http://192.144.225.145:8083/api/pdf-split/split/fixed?pagesPerFile=${this.pagesPerFile}`, {
            method: 'POST',
            body: formData
          });
        } else {
          const ranges = {};
          this.customRanges.forEach((range, index) => {
            ranges[index] = { start: range.start, end: range.end };
          });
          
          const customFormData = new FormData();
          customFormData.append('file', this.selectedFile);
          customFormData.append('config', JSON.stringify({ ranges }));
          
          response = await fetch('http://192.144.225.145:8083/api/pdf-split/split/custom', {
            method: 'POST',
            body: customFormData
          });
        }

        if (!response.ok) {
          const errorText = await response.text();
          throw new Error(`分割失败: ${errorText}`);
        }

        const result = await response.json();
        if (result.success) {
          this.splitResult = {
            fileCount: result.files ? result.files.length : 0,
            files: result.files || []
          };
          this.generateDownloadUrls();
        } else {
          this.error = result.error;
        }
      } catch (error) {
        this.error = '分割失败: ' + error.message;
      } finally {
        this.isProcessing = false;
      }
    },
    generateDownloadUrls() {
      // 使用后端返回的真实文件信息生成下载链接
      if (this.splitResult && this.splitResult.files) {
        this.splitResult.files = this.splitResult.files.map((file, index) => ({
          name: file.fileName,
          size: file.fileSize || 0,
          downloadUrl: `http://192.144.225.145:8083/api/pdf-split/download/${file.fileId}`
        }));
      }
    },
    clearFile() {
      this.selectedFile = null;
      this.pdfInfo = null;
      this.pdfUrl = null;
      this.customRanges = [];
      this.splitResult = null;
      this.error = null;
      if (this.$refs.fileInput) {
        this.$refs.fileInput.value = '';
      }
    },
    formatFileSize(bytes) {
      if (bytes === 0) return '0 Bytes';
      const k = 1024;
      const sizes = ['Bytes', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    },
    
    goBack() {
      this.$router.push('/')
    }
  }
}
</script>

<style scoped>
.pdf-split-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  text-align: center;
  margin-bottom: 40px;
  position: relative;
}

.btn-back {
  position: absolute;
  left: 0;
  top: 0;
  background: #007bff;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.btn-back:hover {
  background: #0056b3;
}

.header h2 {
  color: #333;
  margin-bottom: 10px;
}

.header p {
  color: #666;
  font-size: 16px;
}

.upload-section {
  margin-bottom: 30px;
}

.upload-area {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-area:hover {
  border-color: #007bff;
}

.upload-content {
  pointer-events: none;
}

.upload-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 10px;
}

.file-info {
  margin-top: 20px;
}

.file-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 4px;
}

.file-name {
  font-weight: bold;
  flex: 1;
}

.file-size, .file-pages {
  color: #666;
  font-size: 14px;
}

.btn-clear {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  color: #dc3545;
}



.preview-section {
  margin-bottom: 30px;
}

.preview-container {
  border: 1px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
}

.pdf-viewer {
  width: 100%;
  height: 400px;
}

.preview-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #f8f9fa;
  color: #666;
}

.preview-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.split-config-section {
  margin-bottom: 30px;
}

.split-type-selector {
  margin-bottom: 20px;
}

.radio-label {
  margin-right: 20px;
  cursor: pointer;
}

.config-panel {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.form-group {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.form-input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  width: 100px;
}

.form-input.small {
  width: 80px;
}

.custom-ranges {
  margin-bottom: 15px;
}

.range-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background: white;
  border-radius: 4px;
  margin-bottom: 10px;
}

.btn-remove {
  background: #dc3545;
  color: white;
  border: none;
  padding: 5px 10px;
  border-radius: 4px;
  cursor: pointer;
}

.add-range {
  display: flex;
  align-items: center;
  gap: 10px;
}

.btn-add {
  background: #28a745;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
}

.action-buttons {
  text-align: center;
}

.btn-primary {
  background: #007bff;
  color: white;
  border: none;
  padding: 12px 30px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

.btn-primary:disabled {
  background: #6c757d;
  cursor: not-allowed;
}

.result-section {
  background: #d4edda;
  border: 1px solid #c3e6cb;
  border-radius: 4px;
  padding: 20px;
}

.download-links {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 15px;
}

.download-link {
  color: #007bff;
  text-decoration: none;
  padding: 8px 12px;
  background: white;
  border-radius: 4px;
  border: 1px solid #007bff;
}

.download-link:hover {
  background: #007bff;
  color: white;
}

.error-message {
  background: #f8d7da;
  color: #721c24;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 20px;
}
</style>