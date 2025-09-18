<template>
  <div id="app">
    <el-container>
      <el-header>
        <el-menu 
          :default-active="activeIndex" 
          mode="horizontal" 
          @select="handleSelect"
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b">
          <el-menu-item index="1">新聊天室</el-menu-item>
          <!-- 暂时隐藏其他标签页 -->
          <!--
          <el-menu-item index="2">WebSocket 聊天室</el-menu-item>
          <el-menu-item index="3">双用户聊天测试</el-menu-item>
          <el-menu-item index="4">微信风格聊天</el-menu-item>
          -->
        </el-menu>
      </el-header>
      
      <el-main>
        <!-- 新聊天室界面 -->
        <div v-if="activeIndex === '1'" class="chat-room-wrapper">
          <chat-room></chat-room>
        </div>
        
        <!-- 暂时隐藏其他界面 -->
        <!--
        主聊天室界面
        <div v-if="activeIndex === '2'">
          <div class="container">
            <h1>WebSocket 聊天室</h1>
            
            连接区域
            <el-card class="connection-card">
              <div slot="header">
                <span>WebSocket 连接</span>
              </div>
              <el-form :inline="true">
                <el-form-item label="服务器地址">
                  <el-input v-model="websocketUrl" placeholder="请输入WebSocket服务器地址" style="width: 300px;"></el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="connectWebSocket" :disabled="isConnected">连接</el-button>
                  <el-button type="danger" @click="disconnectWebSocket" :disabled="!isConnected">断开</el-button>
                </el-form-item>
              </el-form>
              <div class="connection-status">
                <el-tag :type="isConnected ? 'success' : 'danger'">
                  {{ isConnected ? '已连接' : '未连接' }}
                </el-tag>
                <span class="online-count">在线人数: {{ onlineCount }}</span>
              </div>
            </el-card>

            聊天区域
            <el-row :gutter="20" class="chat-container">
              消息显示区域
              <el-col :span="18">
                <el-card class="message-card">
                  <div slot="header">
                    <span>消息记录</span>
                  </div>
                  <div class="message-history" ref="messageHistory">
                    <div 
                      v-for="(msg, index) in messageHistory" 
                      :key="index" 
                      :class="['message-item', getMessageClass(msg)]"
                    >
                      <div class="message-header">
                        <span class="sender">{{ msg.sender }}</span>
                        <span class="time">{{ msg.time }}</span>
                      </div>
                      <div class="message-content">{{ msg.content }}</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              
              用户列表
              <el-col :span="6">
                <el-card class="users-card">
                  <div slot="header">
                    <span>在线用户</span>
                  </div>
                  <div class="user-list">
                    <div 
                      v-for="(user, index) in userList" 
                      :key="index" 
                      class="user-item"
                    >
                      <el-tag type="info">{{ user }}</el-tag>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            消息发送区域
            <el-card class="send-card">
              <div slot="header">
                <span>发送消息</span>
              </div>
              <el-form>
                <el-form-item label="消息内容">
                  <el-input 
                    v-model="message" 
                    placeholder="请输入要发送的消息" 
                    style="width: 100%;" 
                    @keyup.enter.native="sendMessage"
                  ></el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="success" @click="sendMessage" :disabled="!isConnected || !message">发送消息</el-button>
                  <el-button @click="clearMessages">清空消息</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </div>
        </div>
        
        双用户聊天测试界面
        <div v-else-if="activeIndex === '3'">
          <dual-chat-test></dual-chat-test>
        </div>
        
        微信风格聊天界面
        <div v-else-if="activeIndex === '4'" class="wechat-wrapper">
          <we-chat-style></we-chat-style>
        </div>
        -->
      </el-main>
    </el-container>
  </div>
</template>

<script>
import DualChatTest from './DualChatTest.vue';
import WeChatStyle from './components/WeChatStyle.vue';
import ChatRoom from './components/chat-room/ChatRoom.vue';

export default {
  name: 'App',
  components: {
    DualChatTest,
    WeChatStyle,
    ChatRoom
  },
  data() {
    return {
      activeIndex: '1',
      websocketUrl: 'ws://129.204.45.65/websocket',
      message: '',
      isConnected: false,
      websocket: null,
      messageHistory: [],
      onlineCount: 0,
      userList: ['我']
    }
  },
  methods: {
    handleSelect(key) {
      this.activeIndex = key;
    },
    
    connectWebSocket() {
      try {
        this.addMessageToHistory('system', '系统', '正在连接到 ' + this.websocketUrl);
        this.websocket = new WebSocket(this.websocketUrl);
        
        this.websocket.onopen = () => {
          this.isConnected = true;
          this.addMessageToHistory('system', '系统', '连接已建立');
          this.updateOnlineCount(this.onlineCount + 1);
        };
        
        this.websocket.onmessage = (event) => {
          // 解析JSON消息
          try {
            const msg = JSON.parse(event.data);
            this.processMessage(msg);
          } catch (e) {
            // 如果不是JSON格式，按普通文本处理
            this.addMessageToHistory('system', '系统', '收到消息: ' + event.data);
          }
        };
        
        this.websocket.onclose = () => {
          this.isConnected = false;
          this.addMessageToHistory('system', '系统', '连接已关闭');
        };
        
        this.websocket.onerror = (error) => {
          this.isConnected = false;
          this.addMessageToHistory('system', '系统', '连接发生错误: ' + error);
          console.error('WebSocket连接错误:', error);
        };
      } catch (error) {
        this.isConnected = false;
        this.$message.error('连接失败: ' + error);
        this.addMessageToHistory('system', '系统', '连接失败: ' + error);
        console.error('WebSocket连接失败:', error);
      }
    },
    
    disconnectWebSocket() {
      if (this.websocket) {
        this.websocket.close();
        this.isConnected = false;
      }
    },
    
    sendMessage() {
      if (this.websocket && this.isConnected && this.message) {
        // 创建聊天消息对象
        const messageObj = {
          type: 'chat',
          content: this.message,
          sender: '我'
        };
        
        this.websocket.send(JSON.stringify(messageObj));
        this.addMessageToHistory('sent', '我', this.message);
        this.message = '';
        
        // 滚动到最新消息
        this.$nextTick(() => {
          this.scrollToBottom();
        });
      } else if (!this.message) {
        this.$message.warning('请输入消息内容');
      } else {
        this.$message.error('WebSocket未连接');
      }
    },
    
    addMessageToHistory(type, sender, content) {
      this.messageHistory.push({
        type: type,
        time: new Date().toLocaleString(),
        sender: sender,
        content: content
      });
    },
    
    processMessage(msg) {
      switch (msg.type) {
        case 'chat':
          this.addMessageToHistory('received', msg.sender || '未知用户', msg.content);
          break;
        case 'system':
          this.addMessageToHistory('system', '系统', msg.content);
          break;
        case 'welcome':
          this.addMessageToHistory('system', '系统', msg.content);
          break;
        case 'onlineCount':
          this.updateOnlineCount(parseInt(msg.content) || 0);
          break;
        default:
          this.addMessageToHistory('system', '系统', '收到未知类型消息: ' + JSON.stringify(msg));
      }
      
      // 滚动到最新消息
      this.$nextTick(() => {
        this.scrollToBottom();
      });
    },
    
    updateOnlineCount(count) {
      this.onlineCount = count;
      // 简单模拟用户列表
      this.userList = [];
      for (let i = 1; i <= count; i++) {
        this.userList.push('用户' + i);
      }
    },
    
    clearMessages() {
      this.messageHistory = [];
    },
    
    getMessageClass(msg) {
      return 'message-' + msg.type;
    }
  },
  // scrollToBottom() {
  //   const container = this.$refs.messageHistory;
  //   if (container) {
  //     container.scrollTop = container.scrollHeight;
  //   }
  // },
  //
  // beforeDestroy() {
  //   this.disconnectWebSocket();
  // },
  //
  // mounted() {
  //   // 组件挂载后滚动到底部
  //   this.$nextTick(() => {
  //     this.scrollToBottom();
  //   });
  // }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  margin-top: 60px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

h1 {
  text-align: center;
  color: #333;
  margin-bottom: 20px;
}

.connection-card {
  margin-bottom: 20px;
}

.connection-status {
  margin-top: 15px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.online-count {
  font-weight: bold;
}

.chat-container {
  margin-bottom: 20px;
}

.message-card, .users-card {
  height: 400px;
}

.message-history {
  height: 340px;
  overflow-y: auto;
  padding: 10px;
}

.message-item {
  margin-bottom: 15px;
  padding: 10px;
  border-radius: 5px;
}

.message-sent {
  background-color: #e1f3d8;
  text-align: right;
}

.message-received {
  background-color: #f4f4f5;
}

.message-system {
  background-color: #d9ecff;
  text-align: center;
}

.message-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
  font-size: 12px;
  color: #909399;
}

.sender {
  font-weight: bold;
}

.message-content {
  font-size: 14px;
  word-wrap: break-word;
}

.user-list {
  height: 340px;
  overflow-y: auto;
}

.user-item {
  margin-bottom: 10px;
}

.send-card {
  margin-bottom: 20px;
}

.wechat-wrapper {
  height: calc(100vh - 120px);
  border-radius: 10px;
  overflow: hidden;
}

.chat-room-wrapper {
  height: calc(100vh - 120px);
  border-radius: 10px;
  overflow: hidden;
  width: 95%;
  margin: 0 auto;
}

/* 移动端适配 */
@media (max-width: 768px) {
  #app {
    margin-top: 0;
  }
  
  .chat-room-wrapper {
    height: calc(100vh - 80px);
    width: 95%;
    margin: 10px auto;
    border-radius: 10px;
  }
}

@media (max-width: 480px) {
  .chat-room-wrapper {
    height: calc(100vh - 70px);
    width: 95%;
    margin: 5px auto;
    border-radius: 5px;
  }
}
</style>