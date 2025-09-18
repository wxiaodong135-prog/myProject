<template>
  <el-dialog
    title="选择名称"
    :visible.sync="visible"
    width="500px"
    :before-close="handleClose">
    <div class="all-names-dialog">
      <el-input
        v-model="nameFilter"
        placeholder="搜索名称..."
        size="small"
        style="margin-bottom: 15px;"
        clearable>
      </el-input>
      
      <div class="name-categories">
        <div 
          v-for="(names, category) in filteredNameCollections" 
          :key="category"
          class="name-category">
          <h4>{{ getCategoryLabel(category) }}</h4>
          <div class="name-tags">
            <el-tag
              v-for="name in names"
              :key="name"
              :type="existingUsers.includes(name) ? 'warning' : 'info'"
              size="small"
              @click="selectName(name)"
              class="name-tag"
              :class="{ 'used-name': existingUsers.includes(name) }">
              {{ name }}
              <span v-if="existingUsers.includes(name)" class="used-label">(已使用)</span>
            </el-tag>
          </div>
        </div>
      </div>
      
      <div v-if="Object.keys(filteredNameCollections).length === 0" class="no-names">
        没有找到匹配的名称
      </div>
    </div>
    
    <span slot="footer" class="dialog-footer">
      <el-button @click="handleClose" size="small">取 消</el-button>
    </span>
  </el-dialog>
</template>

<script>
export default {
  name: 'AllNamesDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    nameCollections: {
      type: Object,
      required: true
    },
    existingUsers: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      nameFilter: ''
    }
  },
  computed: {
    // 过滤后的名称集合
    filteredNameCollections() {
      if (!this.nameFilter) {
        return this.nameCollections;
      }
      
      const filtered = {};
      for (const [category, names] of Object.entries(this.nameCollections)) {
        const filteredNames = names.filter(name => 
          name.toLowerCase().includes(this.nameFilter.toLowerCase())
        );
        if (filteredNames.length > 0) {
          filtered[category] = filteredNames;
        }
      }
      return filtered;
    }
  },
  methods: {
    handleClose() {
      this.nameFilter = '';
      this.$emit('update:visible', false);
    },
    
    selectName(name) {
      this.$emit('select', name);
      this.handleClose();
    },
    
    // 获取分类标签
    getCategoryLabel(category) {
      const labels = {
        'classic': '经典中文名',
        'cute': '可爱风格',
        'literary': '文艺风格',
        'english': '英文名',
        'trendy': '网络流行'
      };
      return labels[category] || category;
    }
  }
}
</script>

<style scoped>
.all-names-dialog {
  max-height: 400px;
  overflow-y: auto;
}

.name-categories {
  margin-top: 15px;
}

.name-category {
  margin-bottom: 20px;
}

.name-category h4 {
  margin: 0 0 10px 0;
  color: #333;
  font-weight: normal;
  border-bottom: 1px solid #eee;
  padding-bottom: 5px;
}

.name-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.name-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.name-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.used-name {
  background-color: #fff7e6 !important;
  border-color: #ffd591 !important;
  color: #fa8c16 !important;
}

.used-label {
  font-size: 10px;
  margin-left: 3px;
}

.no-names {
  text-align: center;
  color: #999;
  padding: 20px;
}
</style>