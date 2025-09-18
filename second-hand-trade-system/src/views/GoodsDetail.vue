<template>
  <div class="goods-detail">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/goods-management' }">二手交易管理</el-breadcrumb-item>
      <el-breadcrumb-item>商品管理</el-breadcrumb-item>
      <el-breadcrumb-item>商品详情</el-breadcrumb-item>
    </el-breadcrumb>
    
    <el-card class="goods-card" v-loading="loading" element-loading-text="数据加载中...">
      <div class="header">
        <el-button size="small" @click="$router.back()" icon="el-icon-arrow-left">返回</el-button>
        <div class="goods-basic-info">
          <h2 class="goods-title">{{ goodsInfo.name }}</h2>
          <p class="price">¥{{ goodsInfo.price }}</p>
          <el-tag :type="getStatusType(goodsInfo.status)" size="small">
            {{ getStatusText(goodsInfo.status) }}
          </el-tag>
        </div>
      </div>
      
      <el-tabs v-model="activeTab" type="card">
        <el-tab-pane label="商品信息" name="info">
          <goods-info :goods-info="goodsInfo" />
        </el-tab-pane>
        
        <el-tab-pane label="发布记录" name="publish">
          <publish-records 
            :publish-records="publishRecords" 
            @load-more="loadMorePublishRecords" />
        </el-tab-pane>
        
        <el-tab-pane label="交易记录" name="transaction">
          <transaction-records 
            :transaction-records="transactionRecords" 
            @load-more="loadMoreTransactionRecords" />
        </el-tab-pane>
        
        <el-tab-pane label="举报记录" name="report">
          <report-records 
            :report-records="reportRecords" 
            @load-more="loadMoreReportRecords" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import GoodsInfo from '@/components/goods-detail/GoodsInfo.vue'
import PublishRecords from '@/components/goods-detail/PublishRecords.vue'
import TransactionRecords from '@/components/goods-detail/TransactionRecords.vue'
import ReportRecords from '@/components/goods-detail/ReportRecords.vue'

export default {
  name: 'GoodsDetail',
  components: {
    GoodsInfo,
    PublishRecords,
    TransactionRecords,
    ReportRecords
  },
  data() {
    return {
      goodsInfo: {
        id: '',
        name: '',
        price: 0,
        title: '',
        description: '',
        tags: [],
        category: '',
        location: '',
        publisher: '',
        contact: '',
        images: [
          'https://picsum.photos/seed/product1/800/600',
          'https://picsum.photos/seed/product2/800/600',
          'https://picsum.photos/seed/product3/800/600'
        ],
        status: ''
      },
      publishRecords: [],
      transactionRecords: [],
      reportRecords: [],
      activeTab: 'info',
      loading: false
    }
  },
  methods: {
    // 获取商品详情
    async fetchGoodsDetail() {
      this.loading = true;
      try {
        const response = await this.$http.getGoodsDetail(this.$route.params.id);
        this.goodsInfo = response.data;
      } catch (error) {
        console.error('获取商品详情失败:', error);
        this.$message.error('获取商品详情失败');
      } finally {
        this.loading = false;
      }
    },

    // 获取发布记录
    async fetchPublishRecords() {
      try {
        const response = await this.$http.getPublishRecords(this.$route.params.id);
        this.publishRecords = response.data;
      } catch (error) {
        console.error('获取发布记录失败:', error);
        this.$message.error('获取发布记录失败');
      }
    },

    // 获取交易记录
    async fetchTransactionRecords() {
      try {
        const response = await this.$http.getTransactionRecords(this.$route.params.id);
        this.transactionRecords = response.data;
      } catch (error) {
        console.error('获取交易记录失败:', error);
        this.$message.error('获取交易记录失败');
      }
    },

    // 获取举报记录
    async fetchReportRecords() {
      try {
        const response = await this.$http.getReportRecords(this.$route.params.id);
        this.reportRecords = response.data;
      } catch (error) {
        console.error('获取举报记录失败:', error);
        this.$message.error('获取举报记录失败');
      }
    },

    // 查看记录详情
    viewRecordDetail(id) {
      // 这里可以跳转到具体的记录详情页面
      console.log('查看记录详情:', id);
    },

    // 加载更多发布记录
    loadMorePublishRecords() {
      // 实现加载更多逻辑
      this.$message.info('没有更多数据了');
    },

    // 加载更多交易记录
    loadMoreTransactionRecords() {
      // 实现加载更多逻辑
      this.$message.info('没有更多数据了');
    },

    // 加载更多举报记录
    loadMoreReportRecords() {
      // 实现加载更多逻辑
      this.$message.info('没有更多数据了');
    },

    // 获取状态类型
    getStatusType(status) {
      switch (status) {
        case 'on_sale': return 'success';
        case 'review_failed': return 'danger';
        case 'off_sale': return 'warning';
        case 'sold': return 'info';
        case 'deleted': return 'danger';
        default: return 'info';
      }
    },

    // 获取状态文本
    getStatusText(status) {
      switch (status) {
        case 'on_sale': return '已上架';
        case 'review_failed': return '审核失败';
        case 'off_sale': return '已下架';
        case 'sold': return '卖掉了';
        case 'deleted': return '已删除';
        default: return status;
      }
    }
  },
  created() {
    this.fetchGoodsDetail();
    this.fetchPublishRecords();
    this.fetchTransactionRecords();
    this.fetchReportRecords();
  },
  watch: {
    '$route'(to, from) {
      if (to.params.id !== from.params.id) {
        this.fetchGoodsDetail();
        this.fetchPublishRecords();
        this.fetchTransactionRecords();
        this.fetchReportRecords();
      }
    }
  }
}
</script>

<style scoped>
.goods-detail {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: calc(100vh - 60px);
}

.goods-card {
  margin-top: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #EBEEF5;
}

.goods-basic-info {
  flex: 1;
  display: flex;
  align-items: center;
  margin-left: 20px;
}

.goods-title {
  margin: 0 20px 0 0;
  font-size: 24px;
  font-weight: bold;
}

.price {
  font-size: 24px;
  color: #fa541c;
  font-weight: bold;
  margin: 0 20px 0 0;
}

:deep(.el-tabs__item) {
  font-weight: bold;
}
</style>