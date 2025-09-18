<template>
  <div class="dual-chat-container">
    <h1>双用户聊天测试</h1>
    
    <div class="chat-container">
      <!-- 用户1面板 -->
      <div class="user-panel">
        <div class="user-header">{{ user1Name }}</div>
        <div class="connection-controls">
          <div class="control-group">
            <label>服务器:</label>
            <el-input 
              v-model="user1.url" 
              placeholder="WebSocket URL" 
              size="small" 
              style="width: 200px;"
            ></el-input>
          </div>
          <div class="control-group">
            <el-button 
              type="primary" 
              size="small" 
              @click="connectUser1" 
              :disabled="user1.connected"
            >
              连接
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="disconnectUser1" 
              :disabled="!user1.connected"
            >
              断开
            </el-button>
            <el-tag :type="user1.connected ? 'success' : 'danger'" size="small">
              {{ user1.connected ? '已连接' : '未连接' }}
            </el-tag>
          </div>
        </div>
        <div class="message-history" ref="user1Messages">
          <div 
            v-for="(msg, index) in user1.messages" 
            :key="index" 
            :class="['message', msg.type]"
          >
            <div class="avatar" :style="{ backgroundColor: getAvatarColor(msg.sender) }">
              {{ getInitials(msg.sender) }}
            </div>
            <div class="message-content-container">
              <div v-if="msg.type === 'received'" class="sender-name">{{ msg.sender }}</div>
              <div class="message-content-wrapper">
                <div class="message-content">{{ msg.content }}</div>
              </div>
              <div class="message-info">{{ msg.time }}</div>
            </div>
          </div>
        </div>
        <div class="message-input-area">
          <el-input 
            v-model="user1.inputMessage" 
            placeholder="输入消息..." 
            :disabled="!user1.connected"
            @keyup.enter.native="sendUser1Message"
            size="small"
          ></el-input>
          <el-button 
            type="primary" 
            @click="sendUser1Message" 
            :disabled="!user1.connected || !user1.inputMessage.trim()"
            size="small"
          >
            发送
          </el-button>
        </div>
      </div>
      
      <!-- 用户2面板 -->
      <div class="user-panel">
        <div class="user-header">{{ user2Name }}</div>
        <div class="connection-controls">
          <div class="control-group">
            <label>服务器:</label>
            <el-input 
              v-model="user2.url" 
              placeholder="WebSocket URL" 
              size="small" 
              style="width: 200px;"
            ></el-input>
          </div>
          <div class="control-group">
            <el-button 
              type="primary" 
              size="small" 
              @click="connectUser2" 
              :disabled="user2.connected"
            >
              连接
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="disconnectUser2" 
              :disabled="!user2.connected"
            >
              断开
            </el-button>
            <el-tag :type="user2.connected ? 'success' : 'danger'" size="small">
              {{ user2.connected ? '已连接' : '未连接' }}
            </el-tag>
          </div>
        </div>
        <div class="message-history" ref="user2Messages">
          <div 
            v-for="(msg, index) in user2.messages" 
            :key="index" 
            :class="['message', msg.type]"
          >
            <div class="avatar" :style="{ backgroundColor: getAvatarColor(msg.sender) }">
              {{ getInitials(msg.sender) }}
            </div>
            <div class="message-content-container">
              <div v-if="msg.type === 'received'" class="sender-name">{{ msg.sender }}</div>
              <div class="message-content-wrapper">
                <div class="message-content">{{ msg.content }}</div>
              </div>
              <div class="message-info">{{ msg.time }}</div>
            </div>
          </div>
        </div>
        <div class="message-input-area">
          <el-input 
            v-model="user2.inputMessage" 
            placeholder="输入消息..." 
            :disabled="!user2.connected"
            @keyup.enter.native="sendUser2Message"
            size="small"
          ></el-input>
          <el-button 
            type="primary" 
            @click="sendUser2Message" 
            :disabled="!user2.connected || !user2.inputMessage.trim()"
            size="small"
          >
            发送
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'DualChatTest',
  data() {
    return {
      // 预定义的用户名库
      usernamePool: [
        "张伟", "王芳", "李娜", "刘强", "陈杰", "杨丽", "黄磊", "赵敏", "吴霞", "周涛",
        "徐静", "孙浩", "胡娟", "郭涛", "何敏", "林峰", "高丽", "罗强", "梁霞", "宋波",
        "谢红", "唐军", "许芳", "邓超", "韩梅", "冯刚", "于洋", "傅敏", "曾伟", "彭丽"
      ],
      user1: {
        name: '',
        url: 'ws://129.204.45.65/websocket-handler',
        socket: null,
        connected: false,
        messages: [],
        inputMessage: ''
      },
      user2: {
        name: '',
        url: 'ws://129.204.45.65/websocket-handler',
        socket: null,
        connected: false,
        messages: [],
        inputMessage: ''
      }
    }
  },
  computed: {
    user1Name() {
      return this.user1.name || '用户 1';
    },
    user2Name() {
      return this.user2.name || '用户 2';
    }
  },
  created() {
    // 为每个用户分配随机用户名
    this.user1.name = this.usernamePool[Math.floor(Math.random() * this.usernamePool.length)];
    // 确保两个用户名不相同
    let user2Name;
    do {
      user2Name = this.usernamePool[Math.floor(Math.random() * this.usernamePool.length)];
    } while (user2Name === this.user1.name);
    this.user2.name = user2Name;
  },
  methods: {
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
    },
    
    // 用户1相关函数
    connectUser1() {
      try {
        this.user1.socket = new WebSocket(this.user1.url);
        
        this.user1.socket.onopen = (event) => {
          this.user1.connected = true;
          this.addMessage('user1', '系统', '连接已建立', 'system');
        };
        
        this.user1.socket.onmessage = (event) => {
          try {
            const msg = JSON.parse(event.data);
            if (msg.type === 'chat') {
              // 如果是自己发送的消息，显示为已发送；否则显示为已接收
              if (msg.sender === this.user1.name) {
                this.addMessage('user1', msg.sender, msg.content, 'sent');
              } else {
                this.addMessage('user1', msg.sender, msg.content, 'received');
              }
            } else {
              this.addMessage('user1', '系统', msg.content || event.data, 'system');
            }
          } catch (e) {
            this.addMessage('user1', '系统', event.data, 'system');
          }
        };
        
        this.user1.socket.onclose = (event) => {
          this.user1.connected = false;
          this.addMessage('user1', '系统', '连接已关闭', 'system');
        };
        
        this.user1.socket.onerror = (error) => {
          this.addMessage('user1', '错误', '连接发生错误', 'system');
        };
      } catch (error) {
        this.addMessage('user1', '错误', '连接失败: ' + error, 'system');
      }
    },
    
    disconnectUser1() {
      if (this.user1.socket) {
        this.user1.socket.close();
      }
    },
    
    sendUser1Message() {
      if (this.user1.socket && this.user1.connected && this.user1.inputMessage.trim() !== '') {
        // 创建JSON格式的消息
        const messageObj = {
          type: 'chat',
          content: this.user1.inputMessage,
          sender: this.user1.name
        };
        
        this.user1.socket.send(JSON.stringify(messageObj));
        // 直接在自己的界面显示消息（发送状态）
        this.addMessage('user1', this.user1.name, this.user1.inputMessage, 'sent');
        this.user1.inputMessage = '';
        
        // 滚动到最新消息
        this.$nextTick(() => {
          this.scrollToBottom('user1');
        });
      }
    },
    
    // 用户2相关函数
    connectUser2() {
      try {
        this.user2.socket = new WebSocket(this.user2.url);
        
        this.user2.socket.onopen = (event) => {
          this.user2.connected = true;
          this.addMessage('user2', '系统', '连接已建立', 'system');
        };
        
        this.user2.socket.onmessage = (event) => {
          try {
            const msg = JSON.parse(event.data);
            if (msg.type === 'chat') {
              // 如果是自己发送的消息，显示为已发送；否则显示为已接收
              if (msg.sender === this.user2.name) {
                this.addMessage('user2', msg.sender, msg.content, 'sent');
              } else {
                this.addMessage('user2', msg.sender, msg.content, 'received');
              }
            } else {
              this.addMessage('user2', '系统', msg.content || event.data, 'system');
            }
          } catch (e) {
            this.addMessage('user2', '系统', event.data, 'system');
          }
        };
        
        this.user2.socket.onclose = (event) => {
          this.user2.connected = false;
          this.addMessage('user2', '系统', '连接已关闭', 'system');
        };
        
        this.user2.socket.onerror = (error) => {
          this.addMessage('user2', '错误', '连接发生错误', 'system');
        };
      } catch (error) {
        this.addMessage('user2', '错误', '连接失败: ' + error, 'system');
      }
    },
    
    disconnectUser2() {
      if (this.user2.socket) {
        this.user2.socket.close();
      }
    },
    
    sendUser2Message() {
      if (this.user2.socket && this.user2.connected && this.user2.inputMessage.trim() !== '') {
        // 创建JSON格式的消息
        const messageObj = {
          type: 'chat',
          content: this.user2.inputMessage,
          sender: this.user2.name
        };
        
        this.user2.socket.send(JSON.stringify(messageObj));
        // 直接在自己的界面显示消息（发送状态）
        this.addMessage('user2', this.user2.name, this.user2.inputMessage, 'sent');
        this.user2.inputMessage = '';
        
        // 滚动到最新消息
        this.$nextTick(() => {
          this.scrollToBottom('user2');
        });
      }
    },
    
    // 通用函数
    addMessage(user, sender, content, type) {
      const message = {
        sender: sender,
        content: content,
        type: type,
        time: new Date().toLocaleTimeString()
      };
      
      if (user === 'user1') {
        this.user1.messages.push(message);
      } else if (user === 'user2') {
        this.user2.messages.push(message);
      }
    },
    
    scrollToBottom(user) {
      this.$nextTick(() => {
        if (user === 'user1' && this.$refs.user1Messages) {
          this.$refs.user1Messages.scrollTop = this.$refs.user1Messages.scrollHeight;
        } else if (user === 'user2' && this.$refs.user2Messages) {
          this.$refs.user2Messages.scrollTop = this.$refs.user2Messages.scrollHeight;
        }
      });
    }
  },
  
  beforeDestroy() {
    // 组件销毁前关闭所有连接
    if (this.user1.socket) {
      this.user1.socket.close();
    }
    if (this.user2.socket) {
      this.user2.socket.close();
    }
  }
}
</script>

<style scoped>
.dual-chat-container {
  font-family: Arial, sans-serif;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background-color: #f5f5f5;
}

.dual-chat-container h1 {
  text-align: center;
  color: #333;
  margin-bottom: 20px;
}

.chat-container {
  display: flex;
  gap: 20px;
  height: 600px;
}

.user-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.user-header {
  background-color: #07c160;
  color: white;
  padding: 15px;
  text-align: center;
  font-weight: bold;
  font-size: 18px;
}

.connection-controls {
  padding: 15px;
  border-bottom: 1px solid #eee;
  background-color: #f9f9f9;
}

.control-group {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 10px;
}

.control-group label {
  font-weight: bold;
  min-width: 80px;
}

.message-history {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
  background-color: #f0f0f0;
  display: flex;
  flex-direction: column;
}

.message {
  display: flex;
  margin-bottom: 15px;
  max-width: 80%;
  animation: fadeIn 0.3s;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #07c160;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 18px;
  flex-shrink: 0;
  margin-right: 10px;
}

.received .avatar {
  background-color: #1890ff;
}

.message-content-container {
  display: flex;
  flex-direction: column;
}

.sender-name {
  font-size: 12px;
  color: #666;
  margin-bottom: 5px;
}

.message-content-wrapper {
  display: flex;
  align-items: flex-end;
}

.message-content {
  padding: 10px 15px;
  border-radius: 8px;
  position: relative;
  word-wrap: break-word;
  max-width: 100%;
}

.sent {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.sent .avatar {
  margin-right: 0;
  margin-left: 10px;
}

.sent .message-content-container {
  align-items: flex-end;
}

.sent .message-content {
  background-color: #07c160;
  color: white;
  border-bottom-right-radius: 2px;
}

.received {
  align-self: flex-start;
}

.received .message-content {
  background-color: white;
  color: #333;
  border-bottom-left-radius: 2px;
}

.system-message {
  align-self: center;
  background-color: #e0e0e0;
  color: #666;
  font-size: 12px;
  padding: 5px 10px;
  border-radius: 12px;
  max-width: fit-content;
}

.message-info {
  font-size: 10px;
  margin-top: 5px;
  opacity: 0.7;
  align-self: flex-end;
}

.message-input-area {
  padding: 15px;
  background-color: white;
  border-top: 1px solid #eee;
  display: flex;
  gap: 10px;
}

.message-input-area .el-input {
  flex: 1;
}

.message-input-area .el-button {
  padding: 10px 20px;
}
</style>