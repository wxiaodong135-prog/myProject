<template>
  <div>
    <h1>WebSocket 测试</h1>
    <div>
      <input v-model="websocketUrl" placeholder="WebSocket URL" />
      <button @click="connect" :disabled="isConnected">连接</button>
      <button @click="disconnect" :disabled="!isConnected">断开</button>
    </div>
    <div>
      <input v-model="message" placeholder="消息内容" />
      <button @click="sendMessage" :disabled="!isConnected">发送</button>
    </div>
    <div>
      <h2>状态: {{ isConnected ? '已连接' : '未连接' }}</h2>
      <h3>消息记录:</h3>
      <ul>
        <li v-for="(msg, index) in messages" :key="index">{{ msg }}</li>
      </ul>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      websocketUrl: 'ws://129.204.45.65/websocket',
      message: '',
      isConnected: false,
      websocket: null,
      messages: []
    }
  },
  methods: {
    connect() {
      try {
        this.websocket = new WebSocket(this.websocketUrl);
        
        this.websocket.onopen = () => {
          this.isConnected = true;
          this.messages.push('连接已建立');
        };
        
        this.websocket.onmessage = (event) => {
          this.messages.push('收到消息: ' + event.data);
        };
        
        this.websocket.onclose = () => {
          this.isConnected = false;
          this.messages.push('连接已关闭');
        };
        
        this.websocket.onerror = (error) => {
          this.messages.push('连接错误: ' + error);
        };
      } catch (error) {
        this.messages.push('连接失败: ' + error);
      }
    },
    
    disconnect() {
      if (this.websocket) {
        this.websocket.close();
        this.isConnected = false;
      }
    },
    
    sendMessage() {
      if (this.websocket && this.isConnected) {
        this.websocket.send(this.message);
        this.messages.push('发送消息: ' + this.message);
        this.message = '';
      }
    }
  },
  
  beforeDestroy() {
    this.disconnect();
  }
}
</script>