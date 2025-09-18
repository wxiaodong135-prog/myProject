<template>
  <div class="private-chat">
    <div class="private-chat-header">
      <h3>与 {{ otherUser }} 的私聊</h3>
      <el-button 
        type="danger" 
        size="mini" 
        @click="closePrivateChat"
        icon="el-icon-close">
        关闭
      </el-button>
    </div>
    
    <div class="private-message-area" ref="messageArea">
      <div 
        v-for="(msg, index) in messages" 
        :key="index"
        :class="['private-message', msg.type]">
        
        <!-- 接收的消息 -->
        <template v-if="msg.type === 'received'">
          <div class="avatar" :style="{ backgroundColor: getAvatarColor(msg.sender) }">
            {{ getInitials(msg.sender) }}
          </div>
          <div class="message-content-wrapper">
            <div class="sender-name">{{ msg.sender }}</div>
            <div class="message-content"><pre>{{ msg.content }}</pre></div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </template>
        
        <!-- 发送的消息 -->
        <template v-if="msg.type === 'sent'">
          <div class="message-content-wrapper" style="align-items: flex-end;">
            <div class="message-content"><pre>{{ msg.content }}</pre></div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
          <div class="avatar" :style="{ backgroundColor: getAvatarColor(msg.sender) }">
            {{ getInitials(msg.sender) }}
          </div>
        </template>
      </div>
    </div>
    
    <div class="private-input-area">
      <el-input
        type="textarea"
        :rows="3"
        placeholder="请输入消息，按Enter发送，Shift+Enter换行"
        v-model="inputMessage"
        @keydown.enter.exact.native.prevent="handleEnter"
        @keydown.enter.shift.exact.native.prevent="addNewLine"
        resize="none">
      </el-input>
      <div class="input-actions">
        <el-button 
          type="primary" 
          @click="sendMessage" 
          :disabled="!inputMessage.trim()"
          size="small">
          发送 (Enter)
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PrivateChat',
  props: {
    currentUser: {
      type: Object,
      required: true
    },
    otherUser: {
      type: String,
      required: true
    },
    websocket: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      inputMessage: '',
      messages: [],
      isMobile: false
    }
  },
  mounted() {
    // 检测是否为移动端
    this.isMobile = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent);
  },
  methods: {
    // 发送私聊消息
    sendMessage() {
      if (this.inputMessage.trim() !== '') {
        const message = {
          type: 'privateMessage',
          from: this.currentUser.name,
          to: this.otherUser,
          content: this.inputMessage
        };
        
        this.$emit('send-private-message', message);
        this.addMessage(message.from, message.content, 'sent');
        this.inputMessage = '';
        
        // 移动端发送消息后收起键盘
        if (this.isMobile) {
          this.blurInput();
        }
      }
    },
    
    // 添加换行
    addNewLine() {
      this.inputMessage += '\n';
    },
    
    // 处理Enter键事件
    handleEnter() {
      this.sendMessage();
    },
    
    // 添加消息
    addMessage(sender, content, type) {
      const message = {
        sender: sender,
        content: content,
        type: type,
        time: new Date().toLocaleTimeString()
      };
      
      this.messages.push(message);
      
      // 滚动到最新消息
      this.$nextTick(() => {
        this.scrollToBottom();
      });
    },
    
    // 滚动到底部
    scrollToBottom() {
      this.$nextTick(() => {
        const messageArea = this.$refs.messageArea;
        if (messageArea) {
          // 使用平滑滚动提升用户体验
          messageArea.scrollTo({
            top: messageArea.scrollHeight,
            behavior: 'smooth'
          });
        }
      });
    },
    
    // 接收私聊消息
    receivePrivateMessage(message) {
      this.addMessage(message.from, message.content, 'received');
    },
    
    // 关闭私聊窗口
    closePrivateChat() {
      this.$emit('close-private-chat');
    },
    
    // 获取用户名的首字母用于头像显示
    getInitials(name) {
      return name.charAt(0);
    },
    
    // 为不同用户生成不同的头像背景色
    getAvatarColor(name) {
      // 如果是当前用户，使用固定颜色
      if (name === this.currentUser.name) {
        return '#07c160'; // 当前用户使用绿色
      }
      
      // 其他用户从多种颜色中随机选择
      const colors = ['#1890ff', '#722ed1', '#fa8c16', '#f5222d', '#eb2f96'];
      let hash = 0;
      for (let i = 0; i < name.length; i++) {
        hash = name.charCodeAt(i) + ((hash << 5) - hash);
      }
      const index = Math.abs(hash) % colors.length;
      return colors[index];
    },
    
    // 失去焦点（移动端收起键盘）
    blurInput() {
      const textareas = document.querySelectorAll('textarea');
      textareas.forEach(textarea => textarea.blur());
    }
  }
}
</script>

<style scoped>
.private-chat {
  display: flex;
  flex-direction: column;
  height: 100%;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  background-color: white;
  overflow: hidden;
  width: 100%;
  box-sizing: border-box;
}

.private-chat-header {
  padding: 15px 20px;
  border-bottom: 1px solid #e0e0e0;
  background-color: #f8f8f8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.private-chat-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.private-message-area {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
  width: 100%;
}

.private-message {
  display: flex;
  margin-bottom: 20px;
  max-width: 80%;
}

.private-message.received {
  align-self: flex-start;
}

.private-message.sent {
  align-self: flex-end;
}

.avatar {
  width: 35px;
  height: 35px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 14px;
  margin: 0 10px;
  flex-shrink: 0;
}

.message-content-wrapper {
  display: flex;
  flex-direction: column;
}

.private-message.sent .message-content-wrapper {
  align-items: flex-end;
}

.private-message.received .message-content-wrapper {
  align-items: flex-start;
}

.message-content {
  padding: 10px 15px;
  border-radius: 8px;
  word-wrap: break-word;
  max-width: 100%;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  position: relative;
  text-align: left; /* 确保内容左对齐 */
}

.message-content pre {
  margin: 0;
  padding: 0;
  font-family: inherit;
  white-space: pre-wrap;
  word-wrap: break-word;
  background-color: transparent;
  border: none;
  font-size: inherit;
  line-height: 1.5;
  text-align: left; /* 确保pre标签内容左对齐 */
  display: block; /* 确保pre标签作为块级元素显示 */
}

.private-message.sent .message-content {
  position: relative;
  background-color: #07c160;
  color: white;
  border-radius: 8px 0 8px 0;
  text-align: left; /* 确保发送消息内容左对齐 */
}

.private-message.sent .message-content::after {
  content: "";
  position: absolute;
  top: 12px;
  right: -10px;
  border-width: 6px;
  border-style: solid;
  border-color: transparent transparent transparent #07c160;
}

.private-message.received .message-content {
  background-color: white;
  color: #333;
  border-top-left-radius: 0;
  text-align: left; /* 确保接收消息内容左对齐 */
}

.message-time {
  font-size: 10px;
  color: #999;
  margin-top: 5px;
}

.private-message.sent .message-time {
  text-align: right;
}

.private-message.received .message-time {
  text-align: left;
}

.private-input-area {
  background-color: white;
  padding: 15px;
  border-top: 1px solid #e0e0e0;
  flex-shrink: 0;
  width: 100%;
  box-sizing: border-box;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .private-chat {
    height: 100%;
    border: none;
    border-radius: 0;
  }
  
  .private-chat-header {
    padding: 12px 15px;
  }
  
  .private-chat-header h3 {
    font-size: 15px;
  }
  
  .private-message-area {
    padding: 10px;
  }
  
  .private-message {
    margin-bottom: 15px;
    max-width: 90%;
  }
  
  .avatar {
    width: 30px;
    height: 30px;
    font-size: 12px;
    margin: 0 5px;
  }
  
  .message-content {
    padding: 8px 12px;
    font-size: 14px;
  }
  
  .message-content pre {
    font-size: 14px;
  }
  
  .private-input-area {
    padding: 10px;
    position: relative;
  }
  
  .input-actions {
    margin-top: 8px;
  }
  
  .input-actions .el-button {
    padding: 8px 15px;
    font-size: 13px;
  }
  
  /* 防止键盘弹出时页面扩大 */
  .private-input-area {
    position: relative;
  }
  
  /* 防止键盘弹出后出现横向滚动条 */
  .private-chat, .private-message-area, .private-input-area {
    max-width: 100vw;
    overflow-x: hidden;
  }
  
  .private-message {
    max-width: 90%;
  }
  
  /* 确保私聊窗口占据屏幕的95% */
  .private-chat {
    width: 95%;
    margin: 0 auto;
  }
}

@media (max-width: 480px) {
  .private-message {
    max-width: 95%;
  }
  
  .message-content {
    padding: 6px 10px;
    font-size: 13px;
  }
  
  .message-content pre {
    font-size: 13px;
  }
  
  .message-time {
    font-size: 9px;
  }
  
  .private-chat-header h3 {
    font-size: 14px;
  }
  
  /* 进一步防止横向滚动 */
  .private-chat, .private-message-area, .private-input-area {
    max-width: 100vw;
    overflow-x: hidden;
  }
  
  .private-message {
    max-width: 95%;
  }
  
  /* 在小屏幕上保持95%宽度 */
  .private-chat {
    width: 95%;
    margin: 0 auto;
  }
}
</style>