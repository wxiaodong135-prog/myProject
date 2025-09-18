<template>
  <div class="wechat-container">
    <!-- 顶部导航栏 -->
    <div class="navbar">
      <div class="navbar-left" v-if="!selectedUser">
        <h2>微信</h2>
      </div>
      <div class="navbar-left" v-else>
        <el-button type="text" icon="el-icon-arrow-left" @click="backToUserList" class="back-btn"></el-button>
        <div class="chat-title">{{ selectedUser.name }}</div>
      </div>
      <div class="navbar-right">
        <el-button 
          type="text" 
          icon="el-icon-setting" 
          @click="openSettings"
          class="settings-btn">
        </el-button>
      </div>
    </div>
    
    <div class="chat-wrapper">
      <!-- 用户列表面板 -->
      <div class="user-list-panel" v-show="!selectedUser">
        <div class="panel-header">
          <h3>聊天</h3>
        </div>
        <div class="user-list">
          <div 
            class="user-item" 
            v-for="user in users" 
            :key="user.id"
            @click="selectUser(user)"
            :class="{ active: selectedUser && selectedUser.id === user.id }"
          >
            <div class="avatar" :style="{ backgroundColor: getAvatarColor(user.name) }">
              {{ getInitials(user.name) }}
            </div>
            <div class="user-info">
              <div class="user-name">{{ user.name }}</div>
              <div class="last-message" v-if="user.lastMessage">{{ user.lastMessage }}</div>
            </div>
            <div class="user-status">
              <div class="time">{{ user.lastTime }}</div>
              <div class="unread" v-if="user.unreadCount > 0">{{ user.unreadCount }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 聊天面板 -->
      <div class="chat-panel" v-show="selectedUser">
        <!-- 消息区域 -->
        <div class="message-area" ref="messageArea">
          <div 
            v-for="(msg, index) in (selectedUser ? selectedUser.messages : [])" 
            :key="index" 
            :class="['message', msg.type]"
          >
            <div class="avatar" :style="{ backgroundColor: getAvatarColor(msg.sender) }" v-if="msg.type === 'received'">
              {{ getInitials(msg.sender) }}
            </div>
            <div class="message-content-wrapper">
              <div class="message-content">{{ msg.content }}</div>
              <div class="message-info">{{ msg.time }}</div>
            </div>
            <div class="avatar" :style="{ backgroundColor: getAvatarColor(msg.sender) }" v-if="msg.type === 'sent'">
              {{ getInitials(msg.sender) }}
            </div>
          </div>
        </div>
        
        <!-- 输入区域 -->
        <div class="input-area">
          <el-input
            type="textarea"
            :rows="2"
            placeholder="请输入消息"
            v-model="inputMessage"
            @keydown.enter.exact.prevent="handleEnter"
            @keydown.enter.shift.exact.prevent="addNewLine"
            resize="none">
          </el-input>
          <div class="input-actions">
            <el-button 
              type="primary" 
              @click="sendMessage" 
              :disabled="!inputMessage.trim() || !selectedUser || !selectedUser.connected"
              size="small">
              发送
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 初始状态面板 -->
      <div class="welcome-panel" v-show="false">
        <div class="welcome-content">
          <div class="welcome-icon">
            <i class="el-icon-chat-dot-round"></i>
          </div>
          <h3>欢迎使用微信</h3>
          <p>请选择一个联系人开始聊天</p>
        </div>
      </div>
    </div>
    
    <!-- 设置抽屉 -->
    <Settings 
      :visible="settingsVisible" 
      @settings-updated="onSettingsUpdated"
      @close="settingsVisible = false">
    </Settings>
  </div>
</template>

<script>
import Settings from './Settings.vue';

export default {
  name: 'WeChatStyle',
  components: {
    Settings
  },
  data() {
    return {
      settingsVisible: false,
      inputMessage: '',
      selectedUser: null,
      users: [
        {
          id: 1,
          name: '用户1',
          url: 'ws://129.204.45.65/websocket-handler',
          connected: false,
          socket: null,
          messages: [],
          lastMessage: '',
          lastTime: '',
          unreadCount: 0
        },
        {
          id: 2,
          name: '用户2',
          url: 'ws://192.168.2.61:8081/websocket-handler',
          connected: false,
          socket: null,
          messages: [],
          lastMessage: '',
          lastTime: '',
          unreadCount: 0
        }
      ]
    }
  },
  mounted() {
    // 加载设置
    this.loadSettings();
    // 初始化连接
    this.initConnections();
  },
  beforeDestroy() {
    // 断开所有连接
    this.users.forEach(user => {
      if (user.socket) {
        user.socket.close();
      }
    });
  },
  methods: {
    openSettings() {
      this.settingsVisible = true;
    },
    
    backToUserList() {
      this.selectedUser = null;
    },
    
    // 处理回车键发送消息
    handleEnter() {
      this.sendMessage();
    },
    
    // 处理Shift+Enter换行
    addNewLine(event) {
      this.inputMessage += '\n';
    },
    
    loadSettings() {
      const savedSettings = localStorage.getItem('dualChatSettings');
      if (savedSettings) {
        const settings = JSON.parse(savedSettings);
        this.users[0].name = settings.user1Name;
        this.users[0].url = settings.user1Url;
        this.users[1].name = settings.user2Name;
        this.users[1].url = settings.user2Url;
      }
    },
    
    onSettingsUpdated(settings) {
      this.users[0].name = settings.user1Name;
      this.users[0].url = settings.user1Url;
      this.users[1].name = settings.user2Name;
      this.users[1].url = settings.user2Url;
      this.settingsVisible = false;
    },
    
    initConnections() {
      this.users.forEach(user => {
        this.connectUser(user);
      });
    },
    
    connectUser(user) {
      try {
        user.socket = new WebSocket(user.url);
        
        user.socket.onopen = (event) => {
          user.connected = true;
          this.addMessage(user, '系统', '连接已建立', 'system');
        };
        
        user.socket.onmessage = (event) => {
          try {
            const msg = JSON.parse(event.data);
            if (msg.type === 'chat') {
              // 如果是自己发送的消息，显示为已发送；否则显示为已接收
              if (msg.sender === user.name) {
                this.addMessage(user, msg.sender, msg.content, 'sent');
              } else {
                this.addMessage(user, msg.sender, msg.content, 'received');
                // 如果当前不在聊天界面，增加未读计数
                if (!this.selectedUser || this.selectedUser.id !== user.id) {
                  user.unreadCount++;
                }
              }
            } else {
              this.addMessage(user, '系统', msg.content || event.data, 'system');
            }
          } catch (e) {
            this.addMessage(user, '系统', event.data, 'system');
          }
        };
        
        user.socket.onclose = (event) => {
          user.connected = false;
          this.addMessage(user, '系统', '连接已关闭', 'system');
        };
        
        user.socket.onerror = (error) => {
          this.addMessage(user, '错误', '连接发生错误', 'system');
        };
      } catch (error) {
        this.addMessage(user, '错误', '连接失败: ' + error, 'system');
      }
    },
    
    selectUser(user) {
      this.selectedUser = user;
      // 清除未读计数
      user.unreadCount = 0;
      // 滚动到最新消息
      this.$nextTick(() => {
        this.scrollToBottom();
      });
    },
    
    sendMessage() {
      if (this.selectedUser && 
          this.selectedUser.socket && 
          this.selectedUser.connected && 
          this.inputMessage.trim() !== '') {
          
        // 创建JSON格式的消息
        const messageObj = {
          type: 'chat',
          content: this.inputMessage,
          sender: this.selectedUser.name
        };
        
        this.selectedUser.socket.send(JSON.stringify(messageObj));
        // 直接在自己的界面显示消息（发送状态）
        this.addMessage(this.selectedUser, this.selectedUser.name, this.inputMessage, 'sent');
        this.inputMessage = '';
        
        // 滚动到最新消息
        this.$nextTick(() => {
          this.scrollToBottom();
        });
      }
    },
    
    addMessage(user, sender, content, type) {
      const message = {
        sender: sender,
        content: content,
        type: type,
        time: new Date().toLocaleTimeString()
      };
      
      user.messages.push(message);
      
      // 更新用户列表中的最后消息
      user.lastMessage = content;
      user.lastTime = message.time;
      
      // 如果是接收的消息且不在当前聊天界面，增加未读计数
      if (type === 'received' && (!this.selectedUser || this.selectedUser.id !== user.id)) {
        user.unreadCount++;
      }
    },
    
    scrollToBottom() {
      this.$nextTick(() => {
        const messageArea = this.$refs.messageArea;
        if (messageArea) {
          messageArea.scrollTop = messageArea.scrollHeight;
        }
      });
    },
    
    // 获取用户名的首字母用于头像显示
    getInitials(name) {
      return name.charAt(0);
    },
    
    // 为不同用户生成不同的头像背景色
    getAvatarColor(name) {
      const colors = ['#07c160', '#1890ff', '#722ed1', '#fa8c16', '#f5222d', '#eb2f96'];
      let hash = 0;
      for (let i = 0; i < name.length; i++) {
        hash = name.charCodeAt(i) + ((hash << 5) - hash);
      }
      const index = Math.abs(hash) % colors.length;
      return colors[index];
    }
  }
}
</script>

<style scoped>
.wechat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  background-color: #f5f5f5;
}

.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  background-color: #07c160;
  color: white;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.navbar h2 {
  margin: 0;
  font-size: 18px;
}

.navbar-left {
  display: flex;
  align-items: center;
}

.back-btn {
  color: white;
  font-size: 20px;
  margin-right: 10px;
}

.chat-title {
  font-size: 18px;
  font-weight: 500;
}

.settings-btn {
  color: white;
  font-size: 20px;
}

.chat-wrapper {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.user-list-panel {
  flex: 1;
  background-color: white;
  display: flex;
  flex-direction: column;
}

.panel-header {
  padding: 15px;
  border-bottom: 1px solid #e0e0e0;
}

.panel-header h3 {
  margin: 0;
  font-size: 16px;
}

.user-list {
  flex: 1;
  overflow-y: auto;
}

.user-item {
  display: flex;
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.user-item:hover {
  background-color: #f9f9f9;
}

.user-item.active {
  background-color: #e6f7ff;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  margin-right: 15px;
  flex-shrink: 0;
}

.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.user-name {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 3px;
}

.last-message {
  font-size: 13px;
  color: #999;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 150px;
}

.user-status {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;
}

.time {
  font-size: 12px;
  color: #999;
  margin-bottom: 5px;
}

.unread {
  background-color: #f56c6c;
  color: white;
  border-radius: 10px;
  padding: 2px 6px;
  font-size: 12px;
}

.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.message-area {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.message {
  display: flex;
  margin-bottom: 20px;
  max-width: 70%;
}

.message.sent {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message.received {
  align-self: flex-start;
}

.message.system {
  align-self: center;
  background-color: #e0e0e0;
  color: #666;
  font-size: 12px;
  padding: 5px 10px;
  border-radius: 12px;
  max-width: fit-content;
}

.message-content-wrapper {
  display: flex;
  flex-direction: column;
}

.message.sent .message-content-wrapper {
  align-items: flex-end;
}

.message.received .message-content-wrapper {
  align-items: flex-start;
}

.message-content {
  padding: 10px 15px;
  border-radius: 8px;
  word-wrap: break-word;
  max-width: 100%;
}

.message.sent .message-content {
  background-color: #07c160;
  color: white;
  border-bottom-right-radius: 2px;
}

.message.received .message-content {
  background-color: white;
  color: #333;
  border-bottom-left-radius: 2px;
}

.message-info {
  font-size: 10px;
  margin-top: 5px;
  opacity: 0.7;
}

.message.sent .message-info {
  text-align: right;
}

.message.received .message-info {
  text-align: left;
}

.input-area {
  background-color: white;
  padding: 15px;
  border-top: 1px solid #e0e0e0;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.welcome-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
}

.welcome-content {
  text-align: center;
  color: #999;
}

.welcome-icon {
  font-size: 60px;
  margin-bottom: 20px;
  color: #07c160;
}
</style>