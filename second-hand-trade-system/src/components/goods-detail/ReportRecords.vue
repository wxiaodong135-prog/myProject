<template>
  <div class="record-section">
    <el-card 
      v-for="(report, index) in reportRecords" 
      :key="index" 
      class="report-card">
      <div class="report-header">
        <div class="reporter-info">
          <span class="reporter">举报人：{{ report.reporter }}</span>
          <span class="contact">联系方式：{{ report.contact }}</span>
          <span class="type">举报类型：{{ report.type }}</span>
        </div>
        <el-tag :type="getReportStatusType(report.status)" size="small">
          {{ getReportStatusText(report.status) }}
        </el-tag>
      </div>
      
      <div class="report-body">
        <div class="reason">
          <span class="label">举报补充：</span>
          <span class="value">{{ report.reason }}</span>
        </div>
        
        <div class="evidence" v-if="report.evidenceImages && report.evidenceImages.length > 0">
          <span class="label">凭证：</span>
          <div class="evidence-images">
            <el-image 
              v-for="(image, imgIndex) in report.evidenceImages" 
              :key="imgIndex" 
              :src="image" 
              alt="凭证图片" 
              fit="cover"
              style="width: 100px; height: 100px; margin-right: 10px;"
              :preview-src-list="report.evidenceImages">
            </el-image>
          </div>
        </div>

        <div class="time">
          <span class="label">举报时间：</span>
          <span class="value">{{ report.time }}</span>
        </div>

        <div v-if="report.processed" class="processing">
          <span class="label">处理时间：</span>
          <span class="value">{{ report.processTime }}</span>
          <span class="label">处理结果：</span>
          <span class="value">{{ report.result }}</span>
        </div>
      </div>
    </el-card>

    <div class="load-more" v-if="reportRecords.length > 0">
      <el-button size="small" @click="loadMore" type="primary" plain>加载更多</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ReportRecords',
  props: {
    reportRecords: {
      type: Array,
      required: true
    }
  },
  methods: {
    // 获取举报状态类型
    getReportStatusType(status) {
      switch (status) {
        case 'pending': return 'warning';
        case 'approved': return 'success';
        case 'rejected': return 'danger';
        default: return '';
      }
    },

    // 获取举报状态文本
    getReportStatusText(status) {
      switch (status) {
        case 'pending': return '待审核';
        case 'approved': return '审核通过';
        case 'rejected': return '审核驳回';
        default: return status;
      }
    },
    
    loadMore() {
      // 实现加载更多逻辑
      this.$emit('load-more');
    }
  }
}
</script>

<style scoped>
.record-section {
  padding: 20px 0;
}

.report-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.report-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #EBEEF5;
}

.reporter-info {
  display: flex;
  gap: 20px;
}

.report-body {
  margin-bottom: 10px;
}

.reason,
.evidence,
.time,
.processing {
  margin-bottom: 15px;
  display: flex;
  align-items: flex-start;
}

.evidence-images {
  display: flex;
  flex-wrap: wrap;
  margin-top: 10px;
}

.label {
  font-weight: 500;
  color: #606266;
  margin-right: 10px;
  flex-shrink: 0;
}

.value {
  flex: 1;
  color: #303133;
}

.load-more {
  text-align: center;
  margin-top: 20px;
}
</style>