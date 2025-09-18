<template>
  <el-drawer
    title="设置"
    :visible.sync="visible"
    direction="rtl"
    size="400px"
  >
    <div class="settings-container">
      <el-form :model="settings" label-width="100px" label-position="left">
        <el-form-item label="用户1名称">
          <el-input v-model="settings.user1Name" placeholder="请输入用户1名称"></el-input>
        </el-form-item>
        
        <el-form-item label="用户1服务器">
          <el-input v-model="settings.user1Url" placeholder="请输入用户1服务器地址"></el-input>
        </el-form-item>
        
        <el-form-item label="用户2名称">
          <el-input v-model="settings.user2Name" placeholder="请输入用户2名称"></el-input>
        </el-form-item>
        
        <el-form-item label="用户2服务器">
          <el-input v-model="settings.user2Url" placeholder="请输入用户2服务器地址"></el-input>
        </el-form-item>
        
        <el-form-item label="默认头像色">
          <el-color-picker v-model="settings.avatarColor"></el-color-picker>
        </el-form-item>
        
        <el-form-item label="消息提示音">
          <el-switch
            v-model="settings.enableSound"
            active-text="开启"
            inactive-text="关闭">
          </el-switch>
        </el-form-item>
      </el-form>
      
      <div class="settings-actions">
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
        <el-button @click="resetSettings">重置默认</el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script>
export default {
  name: 'Settings',
  props: {
    visible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      settings: {
        user1Name: '用户1',
        user1Url: 'ws://129.204.45.65/websocket-handler',
        user2Name: '用户2',
        user2Url: 'ws://129.204.45.65/websocket-handler',
        avatarColor: '#07c160',
        enableSound: true
      },
      defaultSettings: {
        user1Name: '用户1',
        user1Url: 'ws://129.204.45.65/websocket-handler',
        user2Name: '用户2',
        user2Url: 'ws://129.204.45.65/websocket-handler',
        avatarColor: '#07c160',
        enableSound: true
      }
    }
  },
  mounted() {
    // 从localStorage加载设置
    const savedSettings = localStorage.getItem('dualChatSettings');
    if (savedSettings) {
      this.settings = JSON.parse(savedSettings);
    }
  },
  methods: {
    saveSettings() {
      // 保存到localStorage
      localStorage.setItem('dualChatSettings', JSON.stringify(this.settings));
      // 通知父组件设置已更新
      this.$emit('settings-updated', this.settings);
      this.$message.success('设置已保存');
    },
    
    resetSettings() {
      this.settings = JSON.parse(JSON.stringify(this.defaultSettings));
      this.$message.info('已重置为默认设置');
    }
  },
  watch: {
    visible(newVal) {
      if (newVal) {
        // 每次打开时重新加载设置
        const savedSettings = localStorage.getItem('dualChatSettings');
        if (savedSettings) {
          this.settings = JSON.parse(savedSettings);
        }
      }
    }
  }
}
</script>

<style scoped>
.settings-container {
  padding: 20px;
  height: 100%;
  box-sizing: border-box;
}

.settings-actions {
  margin-top: 30px;
  text-align: center;
}

.el-form-item {
  margin-bottom: 20px;
}
</style>