<template>
  <div class="record-section">
    <el-card 
      v-for="(transaction, index) in transactionRecords" 
      :key="index" 
      class="transaction-card">
      <div class="transaction-header">
        <div class="order-info">
          <span class="order-id">订单编号：{{ transaction.orderId }}</span>
          <span class="amount">交易金额：<span class="price-text">¥{{ transaction.amount }}</span></span>
        </div>
        <el-tag :type="getTransactionStatusType(transaction.status)" size="small">
          {{ getTransactionStatusText(transaction.status) }}
        </el-tag>
      </div>

      <div class="transaction-body">
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="info-item">
              <span class="info-label">买家：</span>
              <span class="info-value">{{ transaction.buyer }}</span>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="info-item">
              <span class="info-label">联系方式：</span>
              <span class="info-value">{{ transaction.contact }}</span>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="info-item">
              <span class="info-label">交易地点：</span>
              <span class="info-value">{{ transaction.location }}</span>
            </div>
          </el-col>
          <!-- 新增交易方式字段 -->
          <el-col :span="8">
            <div class="info-item">
              <span class="info-label">交易方式：</span>
              <span class="info-value">{{ transaction.transactionMethod }}</span>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="info-item">
              <span class="info-label">交易金额：</span>
              <span class="info-value">¥{{ transaction.amount }}</span>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="info-item">
              <span class="info-label">交易时间：</span>
              <span class="info-value">{{ transaction.time }}</span>
            </div>
          </el-col>
        </el-row>
      </div>

      <div class="progress">
        <el-steps :active="getTransactionStepActive(transaction.status)" finish-status="success" align-center>
          <el-step title="下单" :description="getStepDescription(transaction.steps, 0)"></el-step>
          <el-step title="付款" :description="getStepDescription(transaction.steps, 1)"></el-step>
          <el-step title="发货" :description="getStepDescription(transaction.steps, 2)"></el-step>
          <el-step title="收货" :description="getStepDescription(transaction.steps, 3)"></el-step>
        </el-steps>
      </div>
    </el-card>
    
    <div class="load-more" v-if="transactionRecords.length > 0">
      <el-button size="small" @click="loadMore" type="primary" plain>加载更多</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'TransactionRecords',
  props: {
    transactionRecords: {
      type: Array,
      required: true
    }
  },
  methods: {
    // 获取交易状态类型
    getTransactionStatusType(status) {
      switch (status) {
        case 'pending': return '';
        case 'in_progress': return 'primary';
        case 'completed': return 'success';
        case 'failed': return 'danger';
        case 'cancelled': return 'warning';
        default: return '';
      }
    },

    // 获取交易状态文本
    getTransactionStatusText(status) {
      switch (status) {
        case 'pending': return '待处理';
        case 'in_progress': return '进行中';
        case 'completed': return '已完成';
        case 'failed': return '失败';
        case 'cancelled': return '已取消';
        default: return status;
      }
    },

    // 获取交易步骤激活状态
    getTransactionStepActive(status) {
      switch (status) {
        case 'pending': return 0;
        case 'in_progress': return 1;
        case 'completed': return 3;
        case 'failed': return 2;
        case 'cancelled': return 1;
        default: return 0;
      }
    },

    // 获取步骤描述
    getStepDescription(steps, index) {
      if (steps && steps[index]) {
        return steps[index].description;
      }
      return '';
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

.transaction-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.transaction-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #EBEEF5;
}

.order-info {
  display: flex;
  gap: 20px;
}

.order-id,
.amount {
  font-weight: bold;
}

.price-text {
  color: #fa541c;
  font-weight: bold;
}

.transaction-body {
  margin-bottom: 20px;
  padding: 15px 0;
  background: #fafafa;
  border-radius: 4px;
}

.info-item {
  display: flex;
  padding: 8px 15px;
  line-height: 1.5;
}

.info-label {
  font-weight: 500;
  width: 80px;
  color: #606266;
  flex-shrink: 0;
}

.info-value {
  flex: 1;
  color: #303133;
}

.progress {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #EBEEF5;
}
</style>