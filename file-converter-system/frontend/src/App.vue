<template>
  <div id="app">
    <router-view></router-view>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'App',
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

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background-color: #f5f5f5;
}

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

.convert-btn {
  padding: 12px 24px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 5px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.convert-btn:hover:not(:disabled) {
  background-color: #0056b3;
}

.convert-btn:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.additional-features {
  text-align: center;
  margin-top: 20px;
}

.split-btn {
  padding: 12px 24px;
  background-color: #28a745;
  color: white;
  border: none;
  border-radius: 5px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.split-btn:hover {
  background-color: #1e7e34;
}

.error-message {
  color: #dc3545;
  text-align: center;
  margin-top: 10px;
}

.result-section {
  text-align: center;
  margin-top: 20px;
  padding: 20px;
  background-color: #d4edda;
  border-radius: 5px;
}

.download-btn {
  display: inline-block;
  padding: 10px 20px;
  background-color: #28a745;
  color: white;
  text-decoration: none;
  border-radius: 5px;
  margin-top: 10px;
}

.download-btn:hover {
  background-color: #218838;
}
</style>