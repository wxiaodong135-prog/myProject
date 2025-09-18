<template>
  <div class="goods-management">
    <el-card class="search-card">
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline" label-width="80px">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-form-item label="商品名称">
                <el-input v-model="searchForm.goodsName" placeholder="请输入商品名称" clearable></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="商品状态">
                <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 100%">
                  <el-option label="已上架" value="on_sale"></el-option>
                  <el-option label="审核失败" value="review_failed"></el-option>
                  <el-option label="已下架" value="off_sale"></el-option>
                  <el-option label="卖掉了" value="sold"></el-option>
                  <el-option label="已删除" value="deleted"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="发布时间">
                <el-date-picker
                  v-model="searchForm.publishTime"
                  type="date"
                  placeholder="请选择发布时间"
                  value-format="yyyy-MM-dd"
                  style="width: 100%">
                </el-date-picker>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <div class="search-buttons">
                <el-button type="primary" @click="handleSearch">搜索</el-button>
                <el-button @click="resetForm">重置</el-button>
              </div>
            </el-col>
          </el-row>
        </el-form>
      </div>
      
      <el-table 
        :data="goodsList" 
        style="width: 100%" 
        v-loading="loading" 
        element-loading-text="数据加载中..."
        :fit="true"
        border
        resizable
        :header-cell-style="{background: '#f5f7fa', color: '#606266', fontWeight: 600}">
        <el-table-column prop="id" label="序号" width="60" align="center"></el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="100" show-overflow-tooltip></el-table-column>
        <el-table-column prop="image" label="商品图片" width="100" align="center">
          <template #default="{ row }">
            <el-image 
              :src="row.image" 
              alt="商品图片" 
              style="width: 60px; height: 60px;"
              fit="cover"
              :preview-src-list="[row.image]"
              lazy
              scroll-container=".el-table__body-wrapper">
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="商品分类" width="150" align="center"></el-table-column>
        <el-table-column prop="price" label="价格（￥）" width="150" align="center">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180" align="center"></el-table-column>
        <el-table-column prop="status" label="商品状态" width="150" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleViewDetail(row.id)">查看详情</el-button>
            <el-button 
              v-if="row.status === 'on_sale'" 
              size="small" 
              type="danger" 
              @click="handleOffShelf(row.id)"
              style="margin-left: 5px;">
              下架
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          background>
        </el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'GoodsManagement',
  data() {
    return {
      searchForm: {
        goodsName: '',
        status: '',
        publishTime: ''
      },
      goodsList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      loading: false
    }
  },
  methods: {
    // 获取商品列表
    async fetchGoodsList() {
      this.loading = true;
      try {
        // 使用正确的API调用方式
        const response = await this.$http.getGoodsList({
          page: this.currentPage,
          size: this.pageSize,
          goodsName: this.searchForm.goodsName,
          status: this.searchForm.status
        });
        this.goodsList = response.data.list;
        this.total = response.data.total;
      } catch (error) {
        console.error('获取商品列表失败:', error);
        this.$message.error('获取商品列表失败');
      } finally {
        this.loading = false;
      }
    },
    
    // 搜索
    handleSearch() {
      this.currentPage = 1;
      this.fetchGoodsList();
    },
    
    // 重置表单
    resetForm() {
      this.searchForm = {
        goodsName: '',
        status: '',
        publishTime: ''
      };
      this.currentPage = 1;
      this.fetchGoodsList();
    },
    
    // 分页大小改变
    handleSizeChange(val) {
      this.pageSize = val;
      this.currentPage = 1;
      this.fetchGoodsList();
    },
    
    // 当前页改变
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchGoodsList();
    },
    
    // 查看详情
    handleViewDetail(id) {
      this.$router.push(`/goods/detail/${id}`);
    },
    
    // 下架商品
    async handleOffShelf(id) {
      try {
        // 使用正确的API调用方式
        const response = await this.$http.offShelfGoods({ id });
        this.$message.success(response.message || '商品已下架');
        this.fetchGoodsList();
      } catch (error) {
        console.error('下架商品失败:', error);
        this.$message.error('下架失败');
      }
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
    this.fetchGoodsList();
  }
}
</script>

<style scoped>
.goods-management {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: calc(100vh - 60px);
}

.search-card {
  margin-bottom: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.search-bar {
  padding: 20px 0;
}

.search-buttons {
  display: flex;
  gap: 10px;
  align-items: center;
  height: 100%;
}

.el-form-item {
  margin-bottom: 0;
  width: 100%;
}

.price-text {
  font-weight: bold;
  color: #fa541c;
  font-size: 16px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-table) {
  margin-top: 20px;
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-table .el-table__row:hover) {
  background-color: #f5f7fa;
}

:deep(.el-table th, .el-table td) {
  text-align: center;
}
</style>