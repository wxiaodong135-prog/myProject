<template>
  <div class="content">
    <div class="left-panel">
      <div class="images">
        <el-carousel height="300px" indicator-position="outside" v-if="goodsInfo.images && goodsInfo.images.length > 0">
          <el-carousel-item v-for="(image, index) in goodsInfo.images" :key="index">
            <el-image 
              :src="image" 
              alt="商品图片" 
              fit="cover"
              style="width: 100%; height: 100%;"
              :preview-src-list="goodsInfo.images">
            </el-image>
          </el-carousel-item>
        </el-carousel>
        <div v-else class="no-image">
          <i class="el-icon-picture-outline" style="font-size: 60px; color: #C0C4CC;"></i>
          <p>暂无图片</p>
        </div>
      </div>
    </div>
    
    <div class="right-panel">
      <div class="info-section">
        <el-row :gutter="20" class="info-grid">
          <el-col :span="12">
            <div class="info-item">
              <span class="info-label">商品标题：</span>
              <span class="info-value">{{ goodsInfo.title }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="info-label">商品分类：</span>
              <span class="info-value">{{ goodsInfo.category }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="info-label">发布地点：</span>
              <span class="info-value">{{ goodsInfo.location }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="info-label">发布人：</span>
              <span class="info-value">{{ goodsInfo.publisher }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="info-label">联系方式：</span>
              <span class="info-value">{{ goodsInfo.contact }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="info-label">商品标签：</span>
              <span class="info-value">
                <el-tag 
                  v-for="(tag, index) in goodsInfo.tags" 
                  :key="index" 
                  size="small" 
                  class="tag-item">
                  {{ tag }}
                </el-tag>
              </span>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <div class="description-section">
        <h3>商品描述</h3>
        <div class="description">
          {{ goodsInfo.description || '暂无描述' }}
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'GoodsInfo',
  props: {
    goodsInfo: {
      type: Object,
      required: true
    }
  }
}
</script>

<style scoped>
.content {
  display: flex;
  gap: 30px;
  margin-top: 20px;
}

.left-panel {
  flex: 1;
}

.images {
  border-radius: 8px;
  overflow: hidden;
  background-color: #f8f9fa;
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  color: #909399;
}

.right-panel {
  flex: 2;
}

.info-section, .description-section {
  margin-bottom: 20px;
  background: #fff;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.05);
}

.info-section h3, .description-section h3 {
  margin: 0 0 15px 0;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.info-grid {
  margin: 0 -5px;
}

.info-item {
  display: flex;
  padding: 10px 5px;
  line-height: 1.5;
  border-bottom: 1px dashed #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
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

.tag-item {
  margin-right: 8px;
  margin-bottom: 4px;
}

.description {
  padding: 15px;
  background-color: #fafafa;
  border-radius: 4px;
  line-height: 1.7;
  color: #303133;
  min-height: 100px;
}

:deep(.el-carousel__indicators--outside) {
  margin-top: 10px;
}
</style>