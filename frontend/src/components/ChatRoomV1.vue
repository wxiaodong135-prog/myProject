<template>
  <div class="chat-room-container">
    <!-- 用户创建界面 -->
    <div class="user-setup" v-if="!currentUser">
      <div class="setup-card">
        <h2>欢迎使用聊天室</h2>
        <el-alert
          v-if="reconnectInfo"
          :title="reconnectInfo"
          type="info"
          show-icon
          :closable="false"
          style="margin-bottom: 20px;">
        </el-alert>
        <el-form @submit.native.prevent="connectToChat">
          <el-form-item label="您的昵称">
            <el-input 
              v-model="newUserName" 
              placeholder="请输入您的昵称">
            </el-input>
            <div class="random-name-section">
              <el-button type="text" @click="generateRandomName">使用系统随机名称</el-button>
              <div v-if="suggestedName" class="suggested-name">
                推荐名称: 
                <el-tag 
                  type="success" 
                  size="small" 
                  closable
                  @close="clearSuggestedName"
                  @click="useSuggestedName">
                  {{ suggestedName }}
                </el-tag>
              </div>
            </div>
          </el-form-item>
          
          <el-form-item label="服务器地址">
            <el-input 
              v-model="serverUrl" 
              placeholder="请输入服务器地址">
            </el-input>
          </el-form-item>
          
          <el-form-item>
            <el-checkbox v-model="rememberMe">记住我（保存昵称和服务器地址）</el-checkbox>
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              @click="connectToChat" 
              :disabled="!newUserName.trim() || !serverUrl.trim()"
              style="width: 100%">
              连接聊天室
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
    
    <!-- 聊天主界面 -->
    <div class="chat-main" v-else>
      <!-- 侧边栏 - 好友列表 -->
      <div class="sidebar">
        <div class="sidebar-header">
          <h3>在线用户 ({{ uniqueOnlineUsers.length }})</h3>
        </div>
        <div class="user-list">
          <div 
            v-for="(user, index) in uniqueOnlineUsers" 
            :key="index"
            class="user-item"
            :class="{ active: user === currentUser.name }">
            <div class="avatar" :style="{ backgroundColor: getAvatarColor(user) }">
              {{ getInitials(user) }}
            </div>
            <div class="user-info">
              <div class="user-name">{{ user }}</div>
              <div class="user-status" :class="user === currentUser.name ? 'self' : 'online'">
                {{ user === currentUser.name ? '我自己' : '在线' }}
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 聊天区域 -->
      <div class="chat-area">
        <!-- 聊天头部 -->
        <div class="chat-header">
          <h3>聊天室</h3>
          <div class="chat-header-actions">
            <div class="online-info">
              在线人数: {{ uniqueOnlineUsers.length }}
            </div>
            <el-button 
              type="danger" 
              size="mini" 
              @click="disconnect"
              icon="el-icon-switch-button">
              断开连接
            </el-button>
          </div>
        </div>
        
        <!-- 消息区域 -->
        <div class="message-area" ref="messageArea">
          <div
              v-for="(msg, index) in messages"
              :key="index"
              :class="['message', msg.type]">

            <!-- 别人发的消息：头像在左 -->
            <template v-if="msg.type === 'received'">
              <div class="avatar" :style="{ backgroundColor: getAvatarColor(msg.sender) }">
                {{ getInitials(msg.sender) }}
              </div>
              <div class="message-content-wrapper">
                <div class="sender-name">{{ msg.sender }}</div>
                <div class="message-content">{{ msg.content }}</div>
                <div class="message-time">{{ msg.time }}</div>
              </div>
            </template>

            <!-- 自己发的消息：头像在右 -->
            <template v-if="msg.type === 'sent'">
              <div class="message-content-wrapper" style="align-items: flex-end;">
                <div class="message-content">{{ msg.content }}</div>
                <div class="message-time">{{ msg.time }}</div>
              </div>
              <div class="avatar" :style="{ backgroundColor: getAvatarColor(msg.sender) }">
                {{ getInitials(msg.sender) }}
              </div>
            </template>

            <!-- 系统消息 -->
            <template v-if="msg.type === 'system'">
              <div class="message-content system">{{ msg.content }}</div>
            </template>
          </div>
        </div>
        
        <!-- 输入区域 -->
        <div class="input-area">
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
    </div>
  </div>
</template>

<script>
export default {
  name: 'ChatRoom',
  data() {
    return {
      // 用户创建相关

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
      
      // 输入消息
      inputMessage: '',
      
      // 标记是否已接收欢迎消息
      hasReceivedWelcome: false,
      
      // 推荐名称
      suggestedName: '',
      
      // 记住我选项
      rememberMe: true,
      
      // 重连信息
      reconnectInfo: '',
      
      // 重连尝试次数
      reconnectAttempts: 0,
      maxReconnectAttempts: 5,
      
      // 是否正在重连
      isReconnecting: false
    }
  },
  
  computed: {
    // 去重后的在线用户列表
    uniqueOnlineUsers() {
      // 确保当前用户在列表中并放在第一位
      if (this.currentUser) {
        const users = [...new Set(this.onlineUsers)];
        // 移除当前用户
        const filteredUsers = users.filter(user => user !== this.currentUser.name);
        // 将当前用户放在列表最前面
        return [this.currentUser.name, ...filteredUsers];
      }
      return [...new Set(this.onlineUsers)];
    }
  },
  
  mounted() {
    // 尝试从localStorage恢复记住的设置
    this.loadSavedSettings();
    
    // 设置默认随机名称（从多套名称库中选择）
    // if (!this.newUserName) {
    //   const collectionKeys = Object.keys(this.nameCollections);
    //   const randomCollectionKey = collectionKeys[Math.floor(Math.random() * collectionKeys.length)];
    //   const randomCollection = this.nameCollections[randomCollectionKey];
    //   this.newUserName = randomCollection[Math.floor(Math.random() * randomCollection.length)];
    // }
    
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
              this.connectToChat();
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
    
    // 查询搜索方法
    querySearch(queryString, cb) {
      // 合并随机名称和现有用户
      const allNames = [...new Set([...this.randomNames, ...this.existingUsers])];
      
      // 过滤匹配的名称
      const results = queryString 
        ? allNames.filter(name => name.toLowerCase().includes(queryString.toLowerCase()))
        : allNames;
      
      // 格式化为autocomplete需要的格式
      const suggestions = results.map(name => {
        return {
          value: name,
          exists: this.existingUsers.includes(name)
        };
      });
      
      cb(suggestions);
    },
    
    // 处理选择事件
    handleSelect(item) {
      this.newUserName = item.value;
    },
    
    // 生成随机名称
    generateRandomName() {
      // 合并所有风格的名称库
      const allNamesFromCollections = [].concat(...Object.values(this.nameCollections));
      
      // 合并现有用户列表
      const allNames = [...new Set([...allNamesFromCollections, ...this.existingUsers])];
      
      // 过滤掉当前已存在的用户名称，避免重复
      const availableNames = allNames.filter(name => 
        !this.existingUsers.includes(name) || name === this.newUserName
      );
      
      // 从可用名称中随机选择一个
      if (availableNames.length > 0) {
        const randomIndex = Math.floor(Math.random() * availableNames.length);
        this.suggestedName = availableNames[randomIndex];
      } else {
        // 如果没有可用名称，则从名称库中随机选择一套风格中的名称
        const collectionKeys = Object.keys(this.nameCollections);
        const randomCollectionKey = collectionKeys[Math.floor(Math.random() * collectionKeys.length)];
        const randomCollection = this.nameCollections[randomCollectionKey];
        const randomIndex = Math.floor(Math.random() * randomCollection.length);
        this.suggestedName = randomCollection[randomIndex];
      }
    },
    
    // 使用推荐名称
    useSuggestedName() {
      if (this.suggestedName) {
        this.newUserName = this.suggestedName;
        this.suggestedName = '';
      }
    },
    
    // 清除推荐名称
    clearSuggestedName() {
      this.suggestedName = '';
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
              this.addMessage(msg.sender, msg.content, 'sent');
            } else {
              this.addMessage(msg.sender, msg.content, 'received');
            }
            break;
            
          case 'chat_confirm':
            // 发送确认消息，只在本地显示，不重复添加
            this.addMessage(this.currentUser.name, msg.content, 'sent');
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
            
          default:
            this.addSystemMessage('收到未知类型消息: ' + data);
        }
      } catch (e) {
        console.log('消息解析错误:', e);
        // 如果不是JSON格式，按普通文本处理
        this.addSystemMessage('收到消息: ' + data);
      }
    },
    
    // 发送消息
    sendMessage() {
      console.log('准备发送消息，当前输入内容:', this.inputMessage);
      
      if (this.websocket && 
          this.websocket.readyState === WebSocket.OPEN && 
          this.inputMessage.trim() !== '') {
        
        const messageObj = {
          type: 'chat',
          content: this.inputMessage,
          sender: this.currentUser.name
        };
        
        console.log('发送聊天消息:', messageObj);
        this.websocket.send(JSON.stringify(messageObj));
        // 不再在本地立即添加消息，等待服务器确认
        this.inputMessage = '';
        
        // 滚动到最新消息
        this.$nextTick(() => {
          this.scrollToBottom();
        });
      } else {
        console.log('消息未发送，原因 - WebSocket状态:', this.websocket?.readyState, '输入内容为空:', !this.inputMessage.trim());
      }
    },
    
    // 添加换行
    addNewLine() {
      this.inputMessage += '\n';
    },
    
    // 处理键盘事件
    handleKeyDown(event) {
      console.log('键盘事件触发:', event.key, 'Shift键状态:', event.shiftKey);
      
      // 检查是否按下了Enter键
      if (event.key === 'Enter') {
        // 如果同时按下了Shift键，则添加换行
        if (event.shiftKey) {
          console.log('Shift+Enter被按下，添加换行');
          // 不阻止默认行为，允许换行
          return;
        } else {
          console.log('Enter被按下，准备发送消息');
          // 只按下了Enter键，发送消息
          event.preventDefault(); // 阻止默认行为（换行）
          event.stopPropagation(); // 阻止事件冒泡
          this.handleEnter();
        }
      }
    },
    
    // 处理Enter键事件
    handleEnter() {
      console.log('Enter键被按下，当前输入内容:', this.inputMessage);
      this.sendMessage();
    },
    
    // 添加普通消息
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
    
    // 添加系统消息
    addSystemMessage(content) {
      const message = {
        sender: '系统',
        content: content,
        type: 'system',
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
      // 如果是当前用户，使用固定颜色
      if (this.currentUser && name === this.currentUser.name) {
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
    }
  }
}
</script>

<style scoped>
.chat-room-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

/* 用户创建界面 */
.user-setup {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-color: #f5f5f5;
}

.setup-card {
  width: 400px;
  padding: 30px;
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.setup-card h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.random-name-section {
  //margin-top: 7px;
}

.random-name-section .el-button {
  font-size: 12px;
  padding: 0;
}

.suggested-name {
  //margin-top: 10px;
  font-size: 12px;
  color: #666;
}

.suggested-name .el-tag {
  cursor: pointer;
  margin-left: 5px;
}

/* 聊天主界面 */
.chat-main {
  display: flex;
  height: 100%;
}

/* 侧边栏 - 好友列表 */
.sidebar {
  width: 250px;
  background-color: #fff;
  border-right: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #e0e0e0;
  background-color: #f8f8f8;
}

.sidebar-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.user-list {
  flex: 1;
  overflow-y: auto;
}

.user-item {
  display: flex;
  align-items: center;
  padding: 15px 20px;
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
}

.user-name {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 3px;
  color: #333;
}

.user-status {
  font-size: 12px;
}

.user-status.online {
  color: #07c160;
}

.user-status.self {
  color: #1890ff;
}

/* 聊天区域 */
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.chat-header {
  padding: 20px;
  border-bottom: 1px solid #e0e0e0;
  background-color: #f8f8f8;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.chat-header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.online-info {
  font-size: 14px;
  color: #666;
}

.message-area {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.message {
  display: flex;
  margin-bottom: 20px;
  max-width: 80%;
}

/* 接收消息左对齐 */
.message.received {
  align-self: flex-start;
}

/* 发送消息右对齐 */
.message.sent {
  align-self: flex-end;
  //flex-direction: row-reverse; /* 关键：反转元素顺序，使头像在右侧 */
}

.message.system {
  align-self: center;
  background-color: #e0e0e0;
  color: #666;
  font-size: 12px;
  padding: 5px 15px;
  border-radius: 15px;
  max-width: fit-content;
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

.message.sent .message-content-wrapper {
  align-items: flex-end;
}

.message.received .message-content-wrapper {
  align-items: flex-start;
}

.sender-name {
  font-size: 12px;
  color: #666;
  margin-bottom: 5px;
}

.message-content {
  padding: 10px 15px;
  border-radius: 8px;
  word-wrap: break-word;
  max-width: 100%;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  position: relative;
}

.message.sent .message-content {
  position: relative;
  background-color: #07c160;
  color: white;
  border-radius: 8px 0 8px 0;
}
.message.sent .message-content::after {
  content: "";
  position: absolute;
  top: 12px;
  right: -10px;
  border-width: 6px;
  border-style: solid;
  border-color: transparent transparent transparent #07c160;
}
.message.received .message-content {
  background-color: white;
  color: #333;
  border-top-left-radius: 0;
}

.message.system .message-content {
  background-color: transparent;
  color: #666;
  box-shadow: none;
}

.message-time {
  font-size: 10px;
  color: #999;
  margin-top: 5px;
}

.message.sent .message-time {
  text-align: right;
}

.message.received .message-time {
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
</style>