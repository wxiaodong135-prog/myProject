export default {
  name: 'UserSetup',
  components: {
    AllNamesDialog: () => import('./AllNamesDialog.vue')
  },
  props: {
    userName: {
      type: String,
      default: ''
    },
    serverUrl: {
      type: String,
      default: 'ws://192.144.225.145/websocket-handler'
    },
    rememberMe: {
      type: Boolean,
      default: true
    },
    reconnectInfo: {
      type: String,
      default: ''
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
      localUserName: this.userName,
      localServerUrl: this.serverUrl,
      localRememberMe: this.rememberMe,
      suggestedName: '',
      showAllNamesDialog: false,
      namePanelVisible: false
    }
  },
  watch: {
    userName(newVal) {
      this.localUserName = newVal;
    },
    serverUrl(newVal) {
      this.localServerUrl = newVal;
    },
    rememberMe(newVal) {
      this.localRememberMe = newVal;
    }
  },
  computed: {
    // 检查是否有可用名称
    hasAvailableNames() {
      const allNamesFromCollections = [].concat(...Object.values(this.nameCollections));
      return allNamesFromCollections.length > 0;
    },
    
    // 过滤后的名称集合
    filteredNameCollections() {
      return this.nameCollections;
    }
  },
  methods: {
    onConnect() {
      this.$emit('connect', {
        userName: this.localUserName,
        serverUrl: this.localServerUrl,
        rememberMe: this.localRememberMe
      });
    },
    
    // 生成随机名称
    generateRandomName() {
      // 合并所有风格的名称库
      const allNamesFromCollections = [].concat(...Object.values(this.nameCollections));
      
      // 合并现有用户列表
      const allNames = [...new Set([...allNamesFromCollections, ...this.existingUsers])];
      
      // 过滤掉当前已存在的用户名称，避免重复
      const availableNames = allNames.filter(name => 
        !this.existingUsers.includes(name) || name === this.localUserName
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
        this.localUserName = this.suggestedName;
        this.suggestedName = '';
      }
    },
    
    // 清除推荐名称
    clearSuggestedName() {
      this.suggestedName = '';
    },
    
    // 显示所有名称对话框
    showAllNames() {
      this.showAllNamesDialog = true;
    },
    
    // 处理名称选择
    handleSelectName(name) {
      this.localUserName = name;
    },
    
    // 切换名称面板显示状态
    toggleNamePanel() {
      this.namePanelVisible = !this.namePanelVisible;
      // 当面板展开时，如果还没有推荐名称，则生成一个
      if (this.namePanelVisible && !this.suggestedName) {
        this.generateRandomName();
      }
    }
  }
}