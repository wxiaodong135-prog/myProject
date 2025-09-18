<template>
  <div class="record-section">
    <el-timeline>
      <el-timeline-item
        v-for="(record, index) in publishRecords"
        :key="index"
        :timestamp="record.time"
        placement="top">
        <el-card>
          <h4>{{ record.action }}</h4>
        </el-card>
      </el-timeline-item>
    </el-timeline>
    <div class="load-more" v-if="publishRecords.length > 0">
      <el-button size="small" @click="loadMore" type="primary" plain>加载更多</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PublishRecords',
  props: {
    publishRecords: {
      type: Array,
      required: true
    }
  },
  methods: {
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

.load-more {
  text-align: center;
  margin-top: 20px;
}
</style>