<template>
  <div class="chat-room-container">
    <UserSetup 
      v-if="!currentUser"
      :user-name="newUserName"
      :server-url="serverUrl"
      :remember-me="rememberMe"
      :reconnect-info="reconnectInfo"
      :name-collections="nameCollections"
      :existing-users="existingUsers"
      @connect="handleConnect"
    />
    
    <div v-else class="chat-container">
      <!-- 主聊天室 -->
      <ChatMain
        ref="chatMain"
        :current-user="currentUser"
        :online-users="onlineUsers"
        :messages="messages"
        @disconnect="disconnect"
        @send-message="handleSendMessage"
        @recall-message="handleRecallMessage"
        @message-read="handleMessageRead"
        @private-chat-request="handlePrivateChatRequest"
        @private-chat-response="handlePrivateChatResponse"
      />
      
      <!-- 私聊窗口 -->
      <div v-if="activePrivateChats.length > 0" class="private-chats-container">
        <div 
          v-for="chat in activePrivateChats" 
          :key="chat.otherUser"
          class="private-chat-wrapper">
          <PrivateChat
            :current-user="currentUser"
            :other-user="chat.otherUser"
            :websocket="websocket"
            @send-private-message="sendPrivateMessage"
            @close-private-chat="closePrivateChat(chat.otherUser)"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import UserSetup from './user-setup/UserSetup.vue';
import ChatMain from './chat-main/ChatMain.vue';
import PrivateChat from './PrivateChat.vue';

export default {
  name: 'ChatRoom',
  components: {
    UserSetup,
    ChatMain,
    PrivateChat
  },
  data() {
    return {
      // 多套不同风格的名称库
      nameCollections: {
        // 经典中文名
        classic: ['棉花电锯熊', '冰镇草莓鲨', '奶盖硫酸兔', '软糖断头台', '毛绒麻醉怪', '柠檬骨锯龙', '樱桃凝血狐', '泡泡幽魂猫', '蜂蜜截肢蜂', '糖霜碎骨鸭',
          '薄荷刽子鹿', '焦糖冷刃鼬', '奶油毒刃鹅', '果冻夜行鲨', '抹茶裂齿狸', '布丁寒爪枭', '香草绞杀猩', '蓝莓裂颅鼹', '奶冻噬梦猬', '荔枝零度狼'],
        
        // 可爱风格
        cute: ['小包子', '小汤圆', '布丁', '奶昔', '糖果', '果冻', '奶茶', '草莓', '蜜桃', '柠檬',
               '小熊', '兔子', '小鹿', '熊猫', '小喵', '小汪', '小猪', '企鹅', '小象', '小猴'],
        
        // 文艺风格
        literary: ['墨尘', '清欢', '若水', '听风', '望月', '疏影', '暗香', '青瓷', '素笺', '流年',
                   '南笙', '北葵', '东篱', '西洲', '长安', '洛城', '江南', '塞北', '浮生', '半夏'],
        
        // 英文名
        english: ['Alice', 'Bob', 'Candy', 'David', 'Emma', 'Frank', 'Grace', 'Henry', 'Ivy', 'Jack',
                  'Kate', 'Leo', 'Mia', 'Nathan', 'Olivia', 'Paul', 'Queen', 'Ryan', 'Sophia', 'Tom'],
        
        // 网络流行
        trendy: ['小哥哥', '小姐姐', '小可爱', '小天才', '大佬', '萌新', '锦鲤', '柠檬精', '佛系', '躺平',
                 '冲鸭', '干饭人', '打工人', '尾款人', '凡尔赛', 'yyds', '绝绝子', 'emo', '内卷', '摸鱼']
      },
      
      // 现有用户列表（从服务器获取）
      existingUsers: [],
      
      // 用户相关
      newUserName: '',
      currentUser: null,

      // WebSocket连接相关
      websocket: null,
      serverUrl: 'ws://192.144.225.145/websocket-handler',
      isConnected: false,
      
      // 在线用户列表
      onlineUsers: [],
      
      // 消息列表
      messages: [],
      
      // 标记是否已接收欢迎消息
      hasReceivedWelcome: false,
      
      // 记住我选项
      rememberMe: true,
      
      // 重连信息
      reconnectInfo: '',
      
      // 重连尝试次数
      reconnectAttempts: 0,
      maxReconnectAttempts: 5,
      
      // 是否正在重连
      isReconnecting: false,
      
      // 私聊相关
      activePrivateChats: [],
      pendingPrivateChats: []
    }
  },
  
  mounted() {
    // 尝试从localStorage恢复记住的设置
    this.loadSavedSettings();
    
    // 设置默认随机名称（从多套名称库中选择）
    if (!this.newUserName) {
      const collectionKeys = Object.keys(this.nameCollections);
      const randomCollectionKey = collectionKeys[Math.floor(Math.random() * collectionKeys.length)];
      const randomCollection = this.nameCollections[randomCollectionKey];
      this.newUserName = randomCollection[Math.floor(Math.random() * randomCollection.length)];
    }
    
    // 检查是否需要自动重连
    this.checkAutoReconnect();
  },
  
  beforeDestroy() {
    // 组件销毁前保存设置
    this.saveSettings();
    
    // 清理WebSocket连接
    if (this.websocket) {
      this.websocket.onclose = null; // 移除onclose处理程序，防止重连
      this.websocket.close();
    }
  },
  
  methods: {
    // 处理连接请求
    handleConnect(connectInfo) {
      this.newUserName = connectInfo.userName;
      this.serverUrl = connectInfo.serverUrl;
      this.rememberMe = connectInfo.rememberMe;
      this.connectToChat();
    },
    
    // 处理发送消息请求
    handleSendMessage(message) {
      this.sendMessage(message);
    },
    
    // 处理消息已读请求
    handleMessageRead(readMsg) {
      if (this.websocket && this.websocket.readyState === WebSocket.OPEN) {
        this.websocket.send(JSON.stringify(readMsg));
      }
    },
    
    // 加载保存的设置
    loadSavedSettings() {
      try {
        const savedSettings = localStorage.getItem('chatRoomSettings');
        if (savedSettings) {
          const settings = JSON.parse(savedSettings);
          this.newUserName = settings.userName || '';
          this.serverUrl = settings.serverUrl || this.serverUrl;
          this.rememberMe = settings.rememberMe !== undefined ? settings.rememberMe : true;
        }
      } catch (e) {
        console.error('加载保存的设置失败:', e);
      }
    },
    
    // 保存设置
    saveSettings() {
      if (this.rememberMe) {
        try {
          const settings = {
            userName: this.newUserName,
            serverUrl: this.serverUrl,
            rememberMe: this.rememberMe
          };
          localStorage.setItem('chatRoomSettings', JSON.stringify(settings));
        } catch (e) {
          console.error('保存设置失败:', e);
        }
      } else {
        // 如果用户取消记住我，清除已保存的设置
        localStorage.removeItem('chatRoomSettings');
      }
    },
    
    // 检查是否需要自动重连
    checkAutoReconnect() {
      try {
        const savedConnection = localStorage.getItem('chatRoomConnection');
        if (savedConnection) {
          const connection = JSON.parse(savedConnection);
          const now = new Date().getTime();
          const tenMinutes = 10 * 60 * 1000; // 10分钟内尝试重连
          
          // 如果保存的连接信息在10分钟内，则尝试重连
          if (now - connection.timestamp < tenMinutes) {
            this.reconnectInfo = `检测到您之前使用"${connection.userName}"连接到聊天室，正在尝试重新连接...`;
            this.newUserName = connection.userName;
            this.serverUrl = connection.serverUrl;
            
            // 延迟1秒后尝试连接，让用户看到提示信息
            setTimeout(() => {
              this.handleConnect({
                userName: this.newUserName,
                serverUrl: this.serverUrl,
                rememberMe: this.rememberMe
              });
            }, 1000);
          } else {
            // 超过10分钟，清除保存的连接信息
            localStorage.removeItem('chatRoomConnection');
          }
        }
      } catch (e) {
        console.error('检查自动重连失败:', e);
      }
    },
    
    // 保存连接信息用于重连
    saveConnectionInfo() {
      try {
        const connection = {
          userName: this.newUserName,
          serverUrl: this.serverUrl,
          timestamp: new Date().getTime()
        };
        localStorage.setItem('chatRoomConnection', JSON.stringify(connection));
      } catch (e) {
        console.error('保存连接信息失败:', e);
      }
    },
    
    // 清除连接信息
    clearConnectionInfo() {
      localStorage.removeItem('chatRoomConnection');
    },
    
    // 连接到聊天室
    connectToChat() {
      if (!this.newUserName.trim() || !this.serverUrl.trim()) {
        this.$message.warning('请填写昵称和服务器地址');
        return;
      }
      
      // 保存设置
      this.saveSettings();
      
      // 保存连接信息用于可能的重连
      this.saveConnectionInfo();
      
      try {
        // 重置欢迎消息标记
        this.hasReceivedWelcome = false;
        this.reconnectAttempts = 0;
        this.isReconnecting = false;
        this.reconnectInfo = '';
        
        // 保存this引用
        const self = this;
        
        // 创建当前用户
        this.currentUser = {
          id: Date.now(), // 简单的ID生成方式
          name: this.newUserName
        };
        
        // 建立WebSocket连接
        this.websocket = new WebSocket(this.serverUrl);
        
        this.websocket.onopen = function() {
          console.log('WebSocket连接已建立');
          self.isConnected = true;
          self.addSystemMessage('连接已建立');
          
          // 连接建立后立即发送用户名称设置消息
          if (self.currentUser && self.currentUser.name) {
            const setNameMessage = {
              type: 'setName',
              userName: self.currentUser.name
            };
            self.websocket.send(JSON.stringify(setNameMessage));
            console.log('发送用户名称设置消息:', setNameMessage);
          }
        };
        
        this.websocket.onmessage = (event) => {
          console.log('收到WebSocket消息:', event.data);
          this.handleMessage(event.data);
        };
        
        this.websocket.onclose = function() {
          console.log('WebSocket连接已关闭');
          self.isConnected = false;
          self.addSystemMessage('连接已断开');
          
          // 如果不是主动断开连接，尝试重连
          if (!self.isReconnecting) {
            self.attemptReconnect();
          }
        };
        
        this.websocket.onerror = function(error) {
          console.log('WebSocket连接错误:', error);
          self.addSystemMessage('连接发生错误: ' + error);
        };
      } catch (error) {
        console.log('WebSocket连接异常:', error);
        this.$message.error('连接失败: ' + error);
        this.addSystemMessage('连接失败: ' + error);
      }
    },
    
    // 尝试重连
    attemptReconnect() {
      // 如果用户已经不在聊天室页面，不进行重连
      if (this.currentUser) {
        if (this.reconnectAttempts < this.maxReconnectAttempts) {
          this.reconnectAttempts++;
          this.isReconnecting = true;
          this.reconnectInfo = `连接已断开，正在尝试第${this.reconnectAttempts}次重连...`;
          
          // 3秒后尝试重连
          setTimeout(() => {
            if (this.currentUser) { // 确保用户仍在聊天室
              this.connectToChat();
            }
          }, 3000);
        } else {
          this.reconnectInfo = '重连失败，请检查网络连接或手动重新连接';
          this.isReconnecting = false;
          // 清除连接信息，避免下次进入时继续尝试重连
          this.clearConnectionInfo();
        }
      }
    },
    
    // 断开连接
    disconnect() {
      if (this.websocket) {
        this.isReconnecting = true; // 标记为主动断开，避免重连
        this.websocket.close();
        this.clearConnectionInfo();
        this.currentUser = null;
      }
    },
    
    // 处理接收到的消息
    handleMessage(data) {
      try {
        const msg = JSON.parse(data);
        console.log('解析消息:', msg);
        
        switch (msg.type) {
          case 'chat':
            // 区分发送和接收的消息
            if (msg.sender === this.currentUser.name) {
              this.addMessage(msg.sender, msg.content, 'sent', msg.messageId, msg.timestamp);
            } else {
              this.addMessage(msg.sender, msg.content, 'received', msg.messageId, msg.timestamp);
              // 自动标记接收到的消息为已读
              this.markMessageAsRead(msg.messageId);
            }
            break;
            
          case 'chat_confirm':
            // 发送确认消息，只在本地显示，不重复添加
            this.addMessage(this.currentUser.name, msg.content, 'sent', msg.messageId, msg.timestamp);
            break;
            
          case 'welcome':
            // 只有在用户连接时才显示欢迎消息，避免重复显示
            if (msg.content && msg.content !== '欢迎加入聊天室' && !this.hasReceivedWelcome) {
              this.addSystemMessage(msg.content);
              this.hasReceivedWelcome = true;
            }
            // 如果是用户列表信息，更新在线用户
            if (msg.userList) {
              console.log('更新用户列表:', msg.userList);
              // 直接使用后端发送的用户列表
              this.onlineUsers = [...new Set(msg.userList)];
              
              // 更新现有用户列表
              this.existingUsers = [...this.onlineUsers];
              
              // 确保当前用户在列表中
              if (this.currentUser && !this.onlineUsers.includes(this.currentUser.name)) {
                this.onlineUsers.unshift(this.currentUser.name);
              }
            }
            break;
            
          case 'system':
            this.addSystemMessage(msg.content);
            break;
            
          case 'onlineCount':
            this.addSystemMessage('当前在线人数: ' + msg.content);
            break;
            
          case 'userList':
            // 更新在线用户列表
            if (msg.userList) {
              console.log('收到用户列表更新:', msg.userList);
              // 使用Set去重并保持用户自定义名称
              this.onlineUsers = [...new Set(msg.userList)];
              
              // 更新现有用户列表
              this.existingUsers = [...this.onlineUsers];
              
              // 确保当前用户在列表中
              if (this.currentUser && !this.onlineUsers.includes(this.currentUser.name)) {
                this.onlineUsers.unshift(this.currentUser.name);
              }
            }
            break;
            
          case 'recall':
            // 处理消息撤回
            this.handleRecallMessageFromServer(msg.messageId, msg.content);
            break;
            
          case 'messageRead':
            // 处理消息已读通知
            this.handleMessageReadFromServer(msg.messageId, msg.reader);
            break;
            
          case 'privateChatRequest':
            // 处理私聊请求
            if (msg.to === this.currentUser.name) {
              // 只有接收方需要处理请求
              this.$refs.chatMain.receivePrivateChatRequest(msg);
            }
            break;
            
          case 'privateChatResponse':
            // 处理私聊响应
            if (msg.to === this.currentUser.name && msg.accepted) {
              this.$message.success(`用户 ${msg.from} 已接受您的私聊请求`);
              // 打开私聊窗口
              this.openPrivateChat(msg.from);
            } else if (msg.to === this.currentUser.name && !msg.accepted) {
              this.$message.info(`用户 ${msg.from} 拒绝了您的私聊请求`);
            }
            break;
            
          case 'privateMessage':
            // 处理私聊消息
            this.handlePrivateMessage(msg);
            break;
            
          default:
            this.addSystemMessage('收到未知类型消息: ' + data);
        }
      } catch (e) {
        console.log('消息解析错误:', e);
        // 如果不是JSON格式，按普通文本处理
        this.addSystemMessage('收到消息: ' + data);
      }
    },
    
    // 处理从服务器收到的撤回消息
    handleRecallMessageFromServer(messageId, content) {
      // 在消息列表中找到对应的消息并替换为撤回提示
      const messageIndex = this.messages.findIndex(msg => msg.messageId === messageId);
      if (messageIndex !== -1) {
        // 替换为撤回消息
        this.$set(this.messages, messageIndex, {
          sender: '系统',
          content: content,
          type: 'system',
          time: new Date().toLocaleTimeString()
        });
      }
      
      this.$message.info(content);
    },
    
    // 处理从服务器收到的消息已读通知
    handleMessageReadFromServer(messageId, reader) {
      // 查找对应的消息
      const message = this.messages.find(msg => msg.messageId === messageId);
      if (message) {
        // 更新消息的已读状态
        if (!message.readBy) {
          this.$set(message, 'readBy', []);
        }
        message.readBy.push(reader);
        
        // 如果是当前用户发送的消息，显示已读通知
        if (message.sender === this.currentUser.name) {
          this.$message.success(`${reader} 已读了您的消息`);
        }
      }
    },
    
    // 处理本地消息撤回事件
    handleRecallMessage(recallMsg) {
      if (this.websocket && this.websocket.readyState === WebSocket.OPEN) {
        this.websocket.send(JSON.stringify(recallMsg));
      }
    },
    
    // 处理私聊请求
    handlePrivateChatRequest(request) {
      if (this.websocket && this.websocket.readyState === WebSocket.OPEN) {
        this.websocket.send(JSON.stringify(request));
        // 记录待处理的私聊请求
        this.pendingPrivateChats.push({
          from: request.to,
          to: request.from
        });
      }
    },
    
    // 处理私聊响应
    handlePrivateChatResponse(response) {
      if (this.websocket && this.websocket.readyState === WebSocket.OPEN) {
        this.websocket.send(JSON.stringify(response));
        if (response.accepted) {
          // 如果对方接受了私聊请求，打开私聊窗口
          this.openPrivateChat(response.to);
        }
      }
    },
    
    // 打开私聊窗口
    openPrivateChat(otherUser) {
      // 检查是否已经打开了与该用户的私聊窗口
      const existingChat = this.activePrivateChats.find(chat => chat.otherUser === otherUser);
      if (!existingChat) {
        this.activePrivateChats.push({
          otherUser: otherUser
        });
      }
    },
    
    // 关闭私聊窗口
    closePrivateChat(otherUser) {
      const index = this.activePrivateChats.findIndex(chat => chat.otherUser === otherUser);
      if (index !== -1) {
        this.activePrivateChats.splice(index, 1);
      }
    },
    
    // 发送私聊消息
    sendPrivateMessage(message) {
      if (this.websocket && this.websocket.readyState === WebSocket.OPEN) {
        this.websocket.send(JSON.stringify(message));
      }
    },
    
    // 处理接收到的私聊消息
    handlePrivateMessage(msg) {
      // 找到对应的私聊窗口
      const chat = this.activePrivateChats.find(c => 
        c.otherUser === msg.from || c.otherUser === msg.to
      );
      
      if (chat) {
        // 如果找到了对应的私聊窗口，转发消息给该窗口
        this.$nextTick(() => {
          // 通过事件总线或其他方式将消息传递给私聊窗口
          const chatComponent = this.$children.find(child => 
            child.$options.name === 'PrivateChat' && 
            child.otherUser === (msg.from === this.currentUser.name ? msg.to : msg.from)
          );
          
          if (chatComponent) {
            chatComponent.receivePrivateMessage(msg);
          }
        });
      } else {
        // 如果没有打开私聊窗口，创建一个新的
        const otherUser = msg.from === this.currentUser.name ? msg.to : msg.from;
        this.openPrivateChat(otherUser);
        
        // 等待DOM更新后转发消息
        this.$nextTick(() => {
          setTimeout(() => {
            const chatComponent = this.$children.find(child => 
              child.$options.name === 'PrivateChat' && 
              child.otherUser === otherUser
            );
            
            if (chatComponent) {
              chatComponent.receivePrivateMessage(msg);
            }
          }, 100);
        });
      }
    },
    
    // 发送消息
    sendMessage(message) {
      console.log('准备发送消息，当前输入内容:', message);
      
      if (this.websocket && 
          this.websocket.readyState === WebSocket.OPEN && 
          message.trim() !== '') {
        
        const messageObj = {
          type: 'chat',
          content: message,
          sender: this.currentUser.name
        };
        
        console.log('发送聊天消息:', messageObj);
        this.websocket.send(JSON.stringify(messageObj));
        // 不再在本地立即添加消息，等待服务器确认
      } else {
        console.log('消息未发送，原因 - WebSocket状态:', this.websocket?.readyState, '输入内容为空:', !message.trim());
      }
    },
    
    // 添加普通消息
    addMessage(sender, content, type, messageId, timestamp) {
      const message = {
        sender: sender,
        content: content,
        type: type,
        time: new Date().toLocaleTimeString(),
        messageId: messageId || Date.now() + '-' + Math.random(),
        timestamp: timestamp || Date.now()
      };
      
      this.messages.push(message);
    },
    
    // 添加系统消息
    addSystemMessage(content) {
      const message = {
        sender: '系统',
        content: content,
        type: 'system',
        time: new Date().toLocaleTimeString()
      };
      
      this.messages.push(message);
    },
    
    // 自动标记消息为已读
    markMessageAsRead(messageId) {
      const readMsg = {
        type: 'markAsRead',
        messageId: messageId,
        reader: this.currentUser.name
      };
      this.handleMessageRead(readMsg);
    }
  }
}
</script>

<style scoped>
.chat-room-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  touch-action: manipulation; /* 防止iOS上的双击缩放 */
  width: 100%;
  box-sizing: border-box;
  max-width: 100vw;
}

.chat-container {
  display: flex;
  flex: 1;
  overflow: hidden;
  width: 100%;
}

.private-chats-container {
  display: flex;
  flex-direction: row;
  flex-wrap: wrap;
  gap: 10px;
  padding: 10px;
  overflow-x: auto;
  width: 100%;
  box-sizing: border-box;
}

.private-chat-wrapper {
  width: 350px;
  height: 500px;
  flex-shrink: 0;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .chat-container {
    flex-direction: column;
    height: 100vh;
    overflow: hidden;
  }
  
  .private-chats-container {
    flex-direction: column;
    align-items: center;
    padding: 5px;
    overflow-x: hidden;
    overflow-y: auto;
    max-height: 500px;
    width: 100%;
  }
  
  .private-chat-wrapper {
    width: 95%;
    height: 400px;
    margin-bottom: 10px;
  }
  
  /* 防止键盘弹出时页面扩大 */
  .chat-room-container {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    max-width: 100vw;
    overflow-x: hidden;
  }
  
  /* 防止键盘弹出后出现横向滚动条 */
  .chat-container, .private-chats-container {
    max-width: 100vw;
    overflow-x: hidden;
  }
  
  /* 确保聊天区域占据屏幕的95% */
  .chat-room-container {
    width: 95%;
    left: 2.5%;
  }
}

@media (max-width: 480px) {
  .private-chats-container {
    max-height: 350px;
  }
  
  .private-chat-wrapper {
    width: 98%;
    height: 350px;
  }
  
  /* 进一步防止横向滚动 */
  .chat-room-container, .chat-container, .private-chats-container {
    max-width: 100vw;
    overflow-x: hidden;
  }
  
  /* 在小屏幕上保持95%宽度 */
  .chat-room-container {
    width: 95%;
    left: 2.5%;
  }
}
</style>