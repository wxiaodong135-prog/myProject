export default {
  name: 'ChatMain',
  props: {
    currentUser: {
      type: Object,
      required: true
    },
    onlineUsers: {
      type: Array,
      default: () => []
    },
    messages: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      inputMessage: '',
      recallTimeLimit: 5 * 60 * 1000, // 撤回时间限制：5分钟
      // 右键菜单相关
      contextMenuVisible: false,
      contextMenuX: 0,
      contextMenuY: 0,
      selectedUser: null,
      // 私聊请求相关
      privateChatRequest: null,
      // 移动端相关
      isMobile: false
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
    // 检测是否为移动端
    this.isMobile = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent);
    
    // 添加键盘事件监听器，防止移动端键盘弹出问题
    if (this.isMobile) {
      window.addEventListener('resize', this.handleWindowResize);
    }
  },
  beforeDestroy() {
    // 移除事件监听器
    if (this.isMobile) {
      window.removeEventListener('resize', this.handleWindowResize);
    }
  },
  methods: {
    disconnect() {
      this.$emit('disconnect');
    },
    
    // 发送消息
    sendMessage() {
      if (this.inputMessage.trim() !== '') {
        this.$emit('send-message', this.inputMessage);
        this.inputMessage = '';
        
        // 滚动到最新消息
        this.$nextTick(() => {
          this.scrollToBottom();
        });
        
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
    
    // 判断是否可以撤回消息
    canRecall(message) {
      // 只有发送的消息且在时间限制内才能撤回
      if (message.type !== 'sent' || !message.timestamp) {
        return false;
      }
      
      // 检查是否在撤回时间限制内
      const now = Date.now();
      return (now - message.timestamp) <= this.recallTimeLimit;
    },
    
    // 撤回消息
    recallMessage(message) {
      // 检查是否可以撤回
      if (!this.canRecall(message)) {
        this.$message.error('消息已超过撤回时间限制');
        return;
      }
      
      try {
        // 发送撤回消息请求到服务器
        const recallMsg = {
          type: 'recall',
          messageId: message.messageId,
          sender: this.currentUser.name
        };
        
        this.$emit('recall-message', recallMsg);
        this.$message.success('消息已撤回');
      } catch (error) {
        console.error('撤回消息失败:', error);
        this.$message.error('撤回消息失败: ' + error.message);
      }
    },
    
    // 标记消息为已读
    markMessageAsRead(message) {
      // 只有接收的消息才需要标记为已读
      if (message.type !== 'received' || message.isRead) {
        return;
      }
      
      try {
        const readMsg = {
          type: 'markAsRead',
          messageId: message.messageId,
          reader: this.currentUser.name
        };
        
        this.$emit('message-read', readMsg);
      } catch (error) {
        console.error('标记消息为已读失败:', error);
      }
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
    },
    
    // 显示用户右键菜单
    showUserContextMenu(event, user) {
      // 不能对自己发起私聊
      if (user === this.currentUser.name) {
        return;
      }
      
      this.selectedUser = user;
      this.contextMenuX = event.clientX;
      this.contextMenuY = event.clientY;
      this.contextMenuVisible = true;
      
      // 点击其他地方隐藏菜单
      const hideMenu = () => {
        this.contextMenuVisible = false;
        document.removeEventListener('click', hideMenu);
      };
      this.$nextTick(() => {
        document.addEventListener('click', hideMenu);
      });
    },
    
    // 发起私聊请求
    requestPrivateChat() {
      this.contextMenuVisible = false;
      if (this.selectedUser) {
        const privateChatRequest = {
          type: 'privateChatRequest',
          from: this.currentUser.name,
          to: this.selectedUser
        };
        this.$emit('private-chat-request', privateChatRequest);
      }
    },
    
    // 接受私聊请求
    acceptPrivateChat() {
      if (this.privateChatRequest) {
        const response = {
          type: 'privateChatResponse',
          from: this.currentUser.name,
          to: this.privateChatRequest.from,
          accepted: true
        };
        this.$emit('private-chat-response', response);
        this.privateChatRequest = null;
        
        // 不再显示简单的消息，而是通过父组件打开私聊窗口
      }
    },
    
    // 拒绝私聊请求
    rejectPrivateChat() {
      if (this.privateChatRequest) {
        const response = {
          type: 'privateChatResponse',
          from: this.currentUser.name,
          to: this.privateChatRequest.from,
          accepted: false
        };
        this.$emit('private-chat-response', response);
        this.privateChatRequest = null;
        this.$message.info('已拒绝私聊请求');
      }
    },
    
    // 收到私聊请求
    receivePrivateChatRequest(request) {
      // 使用$set确保响应式更新
      this.$set(this, 'privateChatRequest', request);
    },
    
    // 选择用户（用于点击高亮等）
    selectUser(user) {
      // 可以在这里添加选中用户的逻辑
      console.log('选中用户:', user);
    },
    
    // 处理窗口大小变化（移动端键盘弹出时）
    handleWindowResize() {
      // 延迟执行以确保获取到正确的尺寸
      setTimeout(() => {
        this.scrollToBottom();
      }, 100);
    },
    
    // 失去焦点（移动端收起键盘）
    blurInput() {
      const textareas = document.querySelectorAll('textarea');
      textareas.forEach(textarea => textarea.blur());
    }
  },
  watch: {
    messages: {
      handler(newMessages) {
        this.$nextTick(() => {
          this.scrollToBottom();
        });
      },
      deep: true
    }
  }
}