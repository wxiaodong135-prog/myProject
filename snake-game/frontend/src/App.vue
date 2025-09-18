<template>
  <div id="app">
    <div class="game-container">
      <h1>贪吃蛇多人游戏</h1>
      
      <div class="game-panel">
        <div class="game-info">
          <div class="player-info">
            <el-input 
              v-model="playerName" 
              placeholder="输入玩家名称" 
              style="width: 200px;"
              :disabled="isConnected"
            ></el-input>
            <el-button 
              @click="connect" 
              type="primary" 
              :disabled="isConnected"
            >
              {{ isConnected ? '已连接' : '连接游戏' }}
            </el-button>
            <el-button 
              @click="startGame" 
              type="success" 
              :disabled="!isConnected || gameRunning"
            >
              开始游戏
            </el-button>
            <el-button 
              @click="stopGame" 
              type="warning" 
              :disabled="!isConnected || !gameRunning"
            >
              停止游戏
            </el-button>
          </div>
          
          <div class="game-status">
            <span>状态: {{ gameRunning ? '游戏中' : '等待开始' }}</span>
            <span>在线玩家: {{ playerCount }}</span>
          </div>
          
          <div v-if="deadSnakes.length > 0" class="death-messages">
            <el-alert
              v-for="(message, index) in deadSnakes"
              :key="index"
              :title="message"
              type="error"
              :closable="false"
              show-icon
              style="margin-bottom: 5px;"
            />
          </div>
        </div>
        
        <div class="game-board-container">
          <canvas 
            ref="gameCanvas" 
            :width="boardWidth * cellSize" 
            :height="boardHeight * cellSize"
            class="game-canvas"
          ></canvas>
        </div>
        
        <div class="game-controls">
          <div class="control-info">
            <p>控制说明:</p>
            <ul>
              <li>使用方向键控制蛇的移动</li>
              <li>吃食物可以增加长度和得分</li>
              <li>避免撞墙或撞到自己</li>
              <li>可以与其他玩家一起游戏</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'SnakeGame',
  data() {
    return {
      websocket: null,
      isConnected: false,
      playerName: '',
      gameRunning: false,
      playerCount: 0,
      boardWidth: 30,
      boardHeight: 20,
      cellSize: 20,
      gameState: {
        snakes: {},
        foods: []
      },
      deadSnakes: [], // 存储死亡消息
      snakeId: null // 当前玩家的蛇ID
    }
  },
  mounted() {
    this.initCanvas();
    this.bindKeyboardEvents();
    window.addEventListener('beforeunload', this.disconnect);
  },
  beforeDestroy() {
    this.disconnect();
    window.removeEventListener('beforeunload', this.disconnect);
  },
  methods: {
    initCanvas() {
      this.canvas = this.$refs.gameCanvas;
      this.ctx = this.canvas.getContext('2d');
      this.drawBoard();
    },
    
    connect() {
      if (this.isConnected) return;
      
      try {
        // 连接到WebSocket服务器 http:///
        this.websocket = new WebSocket('ws://129.204.45.65/snake-game-socket');
        
        this.websocket.onopen = () => {
          console.log('已连接到游戏服务器');
          this.isConnected = true;
          
          // 发送加入游戏消息
          const joinMessage = {
            type: 'join',
            name: this.playerName || '匿名玩家'
          };
          this.websocket.send(JSON.stringify(joinMessage));
        };
        
        this.websocket.onmessage = (event) => {
          try {
            const message = JSON.parse(event.data);
            this.handleGameMessage(message);
          } catch (e) {
            console.error('解析消息失败:', e);
          }
        };
        
        this.websocket.onclose = () => {
          console.log('与游戏服务器的连接已断开');
          this.isConnected = false;
          this.gameRunning = false;
        };
        
        this.websocket.onerror = (error) => {
          console.error('WebSocket错误:', error);
          this.$message.error('连接游戏服务器失败');
        };
      } catch (error) {
        console.error('连接失败:', error);
        this.$message.error('连接游戏服务器失败: ' + error.message);
      }
    },
    
    disconnect() {
      if (this.websocket) {
        this.websocket.close();
        this.websocket = null;
        this.isConnected = false;
      }
    },
    
    startGame() {
      if (!this.isConnected) return;
      
      const startMessage = {
        type: 'start'
      };
      this.websocket.send(JSON.stringify(startMessage));
    },
    
    stopGame() {
      if (!this.isConnected) return;
      
      const stopMessage = {
        type: 'stop'
      };
      this.websocket.send(JSON.stringify(stopMessage));
    },
    
    handleGameMessage(message) {
      switch (message.type) {
        case 'welcome':
          this.$message.success(message.message);
          break;
        case 'joined':
          this.snakeId = message.snakeId;
          this.$message.success(`欢迎 ${message.name} 加入游戏`);
          break;
        case 'gameState':
          this.updateGameState(message);
          break;
        case 'error':
          this.$message.error(message.message);
          break;
        default:
          console.log('未知消息类型:', message.type);
      }
    },
    
    updateGameState(message) {
      try {
        // 确保消息结构完整
        const state = message.state || {};
        this.gameState = state;
        this.gameRunning = state.gameRunning || false;
        this.boardWidth = state.width || this.boardWidth;
        this.boardHeight = state.height || this.boardHeight;
        this.playerCount = state.snakes ? Object.keys(state.snakes).length : 0;
        
        // 更新死亡消息
        this.deadSnakes = message.deadSnakes || [];
        
        this.drawGame();
      } catch (e) {
        console.error('更新游戏状态失败:', e);
      }
    },
    
    drawBoard() {
      this.ctx.fillStyle = '#f0f0f0';
      this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);
      
      // 绘制网格线
      this.ctx.strokeStyle = '#e0e0e0';
      this.ctx.lineWidth = 0.5;
      
      // 垂直线
      for (let x = 0; x <= this.boardWidth; x++) {
        this.ctx.beginPath();
        this.ctx.moveTo(x * this.cellSize, 0);
        this.ctx.lineTo(x * this.cellSize, this.boardHeight * this.cellSize);
        this.ctx.stroke();
      }
      
      // 水平线
      for (let y = 0; y <= this.boardHeight; y++) {
        this.ctx.beginPath();
        this.ctx.moveTo(0, y * this.cellSize);
        this.ctx.lineTo(this.boardWidth * this.cellSize, y * this.cellSize);
        this.ctx.stroke();
      }
    },
    
    drawGame() {
      try {
        // 清空画布
        this.drawBoard();
        
        if (!this.gameState) return;
        
        // 绘制食物
        this.ctx.fillStyle = '#ff0000';
        const foods = this.gameState.foods || [];
        for (const food of foods) {
          if (food && food.position) {
            this.ctx.fillRect(
              food.position.x * this.cellSize, 
              food.position.y * this.cellSize, 
              this.cellSize, 
              this.cellSize
            );
          }
        }
        
        // 绘制蛇
        const snakes = this.gameState.snakes || {};
        for (const snakeId in snakes) {
          const snake = snakes[snakeId];
          if (!snake || !snake.body) continue;
          
          // 设置蛇的颜色
          if (snakeId === this.snakeId) {
            // 自己的蛇用绿色
            this.ctx.fillStyle = snake.alive ? '#00ff00' : '#888888';
          } else {
            // 其他玩家的蛇用蓝色
            this.ctx.fillStyle = snake.alive ? '#1890ff' : '#888888';
          }
          
          // 绘制蛇的身体
          for (let i = 0; i < snake.body.length; i++) {
            const segment = snake.body[i];
            if (!segment) continue;
            
            // 蛇头用深色
            if (i === 0) {
              this.ctx.fillStyle = snakeId === this.snakeId ? 
                (snake.alive ? '#008800' : '#666666') : 
                (snake.alive ? '#096dd9' : '#666666');
            } else {
              this.ctx.fillStyle = snakeId === this.snakeId ? 
                (snake.alive ? '#00ff00' : '#888888') : 
                (snake.alive ? '#1890ff' : '#888888');
            }
            
            this.ctx.fillRect(
              segment.x * this.cellSize, 
              segment.y * this.cellSize, 
              this.cellSize, 
              this.cellSize
            );
            
            // 绘制蛇身边框
            this.ctx.strokeStyle = '#000000';
            this.ctx.lineWidth = 1;
            this.ctx.strokeRect(
              segment.x * this.cellSize, 
              segment.y * this.cellSize, 
              this.cellSize, 
              this.cellSize
            );
          }
        }
      } catch (e) {
        console.error('绘制游戏画面失败:', e);
      }
    },
    
    bindKeyboardEvents() {
      document.addEventListener('keydown', (event) => {
        if (!this.isConnected || !this.gameRunning) return;
        
        let direction = null;
        switch (event.key) {
          case 'ArrowUp':
            direction = 'UP';
            event.preventDefault();
            break;
          case 'ArrowDown':
            direction = 'DOWN';
            event.preventDefault();
            break;
          case 'ArrowLeft':
            direction = 'LEFT';
            event.preventDefault();
            break;
          case 'ArrowRight':
            direction = 'RIGHT';
            event.preventDefault();
            break;
        }
        
        if (direction) {
          const directionMessage = {
            type: 'direction',
            direction: direction
          };
          this.websocket.send(JSON.stringify(directionMessage));
        }
      });
    }
  }
}
</script>

<style scoped>
.game-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  font-family: Arial, sans-serif;
}

.game-container h1 {
  text-align: center;
  color: #333;
  margin-bottom: 20px;
}

.game-panel {
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.game-info {
  padding: 20px;
  background-color: #f9f9f9;
  border-bottom: 1px solid #eee;
}

.player-info {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 15px;
  flex-wrap: wrap;
}

.game-status {
  display: flex;
  gap: 20px;
  font-weight: bold;
  color: #666;
  margin-bottom: 15px;
}

.death-messages {
  margin-top: 15px;
}

.game-board-container {
  display: flex;
  justify-content: center;
  padding: 20px;
  background-color: #fafafa;
}

.game-canvas {
  border: 2px solid #ddd;
  border-radius: 5px;
  background-color: #fff;
}

.game-controls {
  padding: 20px;
  background-color: #f9f9f9;
  border-top: 1px solid #eee;
}

.control-info p {
  font-weight: bold;
  margin-bottom: 10px;
}

.control-info ul {
  list-style-type: disc;
  padding-left: 20px;
}

.control-info li {
  margin-bottom: 5px;
  color: #666;
}

@media (max-width: 768px) {
  .player-info {
    flex-direction: column;
    align-items: stretch;
  }
  
  .player-info > * {
    margin-bottom: 10px;
  }
}
</style>