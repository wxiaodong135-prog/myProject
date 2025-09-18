<template>
  <div class="transformer-visualizer h-full flex flex-col">
    <!-- 顶部导航 -->
    <header class="sticky top-0 bg-white/80 backdrop-blur-md shadow-sm z-40 transition-all duration-300">
      <div class="container mx-auto px-4 py-3 flex flex-wrap gap-2 justify-center md:justify-start">
        <button 
          v-for="category in categories" 
          :key="category.id"
          class="category-btn px-4 py-2 rounded-full transition-colors"
          :class="{
            'bg-primary/10 text-primary hover:bg-primary/20': activeCategory === category.id,
            'bg-gray-100 text-gray-700 hover:bg-gray-200': activeCategory !== category.id
          }"
          @click="filterByCategory(category.id)"
        >
          {{ category.name }}
        </button>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="flex-grow container mx-auto px-4 py-8 relative">
      <!-- 术语关系图谱容器 -->
      <div ref="graphContainer" class="w-full h-full max-h-[600px] md:max-h-[700px] relative border border-gray-200 rounded-xl bg-white/50 overflow-hidden">
        <!-- 加载提示 -->
        <div 
          v-if="loading" 
          class="absolute inset-0 flex items-center justify-center bg-white/70 z-50"
        >
          <div class="flex flex-col items-center">
            <div class="w-12 h-12 border-4 border-primary border-t-transparent rounded-full animate-spin mb-3"></div>
            <p class="text-gray-600">加载术语图谱中...</p>
          </div>
        </div>

        <!-- 术语节点 -->
        <div
          v-for="term in filteredTerms"
          :key="term.id"
          :id="term.id"
          class="term-node absolute rounded-full flex items-center justify-center text-white font-medium text-sm md:text-base cursor-pointer transition-all duration-300 hover:scale-110 hover:shadow-lg select-none"
          :class="{
            'term-active scale-125 ring-4 ring-accent shadow-xl z-10': activeTerm && activeTerm.id === term.id,
            'related-node brightness-150 z-10': activeTerm && activeTerm.relations.includes(term.name),
            'opacity-20 pointer-events-none': activeCategory !== 'all' && term.category !== activeCategory,
            'animate-pulse-once': clickedTermId === term.id
          }"
          :style="{
            left: term.position.x + 'px',
            top: term.position.y + 'px',
            backgroundColor: term.color,
            width: isMobile ? '64px' : '80px',
            height: isMobile ? '64px' : '80px'
          }"
          @click="handleTermClick(term)"
        >
          <i :class="'fa ' + term.icon + ' mr-1'"></i>
          <span class="truncate">{{ term.name }}</span>
        </div>

        <!-- 连接线 -->
        <div
          v-for="line in connectionLines"
          :key="line.id"
          class="connection-line absolute bg-gray-300 z-0 transition-all duration-500 ease-in-out"
          :class="{
            'connection-line-highlighted bg-accent scale-x-125': activeTerm && 
              ((activeTerm.id === line.source && relatedTermIds.includes(line.target)) || 
               (activeTerm.id === line.target && relatedTermIds.includes(line.source)))
          }"
          :style="{
            width: line.width + 'px',
            height: '2px',
            left: line.left + 'px',
            top: line.top + 'px',
            transform: 'rotate(' + line.angle + 'deg)',
            opacity: getConnectionOpacity(line)
          }"
        ></div>
      </div>

      <!-- 动态信息卡片 -->
      <div 
        v-if="activeTerm"
        ref="infoCard"
        class="info-card bg-white rounded-xl shadow-2xl p-6 absolute z-50 max-w-md fade-in-scale"
        :style="{ left: cardPosition.left + 'px', top: cardPosition.top + 'px' }"
      >
        <button 
          class="absolute top-3 right-3 text-gray-400 hover:text-gray-600 transition-colors"
          @click="closeInfoCard"
        >
          <i class="fa fa-times"></i>
        </button>
        <h3 id="term-title" class="text-xl font-bold text-primary mb-2 slide-in-left">{{ activeTerm.name }}</h3>
        
        <div class="border-l-4 border-primary pl-3 mb-4 slide-in-right">
          <p id="term-desc" class="text-gray-700">{{ getTermDescription() }}</p>
        </div>
        
        <!-- 公式展示 -->
        <div v-if="activeTerm.formula" class="mb-4 fade-in-up">
          <div class="font-semibold text-gray-800 mb-2 flex items-center">
            <i class="fa fa-superscript mr-2 text-accent"></i>
            核心公式
          </div>
          <div class="bg-gray-50 p-3 rounded-lg font-math text-sm whitespace-pre-line border border-gray-200">
            {{ activeTerm.formula }}
          </div>
        </div>
        
        <!-- 示例展示 -->
        <div v-if="activeTerm.example" class="mb-4 fade-in-up">
          <div class="font-semibold text-gray-800 mb-2 flex items-center">
            <i class="fa fa-lightbulb-o mr-2 text-accent"></i>
            示例说明
          </div>
          <div class="bg-blue-50 p-3 rounded-lg font-math text-sm border border-blue-200">
            {{ activeTerm.example }}
          </div>
        </div>
        
        <div id="term-relations" class="text-sm text-gray-600 mb-4 fade-in-up">
          <div class="font-semibold text-gray-800 mb-2 flex items-center">
            <i class="fa fa-link mr-2 text-accent"></i>
            关联术语
          </div>
          <div class="flex flex-wrap gap-2">
            <span 
              v-for="relation in activeTerm.relations" 
              :key="relation"
              class="px-2 py-1 bg-gray-100 rounded-full text-xs"
            >
              {{ relation }}
            </span>
          </div>
        </div>
        
        <div id="term-visual" class="mt-4 rounded-lg overflow-hidden border border-gray-200 fade-in">
          <div class="bg-gray-50 px-3 py-2 text-sm font-medium text-gray-700 border-b border-gray-200">
            可视化解释
          </div>
          <TermVisualization :term="activeTerm" :difficulty="difficulty" />
        </div>
      </div>
    </main>

    <!-- 右侧控制栏 -->
    <aside class="fixed right-4 top-1/2 -translate-y-1/2 bg-white rounded-lg shadow-lg p-4 z-30 hidden md:block transition-all duration-300">
      <div class="mb-4">
        <label class="block text-sm font-medium text-gray-600 mb-1">动画速度</label>
        <input 
          type="range" 
          id="animation-speed" 
          min="1" 
          max="10" 
          v-model.number="animationSpeed" 
          class="w-full accent-primary"
        >
      </div>
      <div class="mb-4">
        <label class="block text-sm font-medium text-gray-600 mb-1">显示关联</label>
        <div class="flex items-center gap-2">
          <button 
            class="px-3 py-1 bg-primary text-white rounded text-sm hover:bg-primary/90 transition-colors"
            @click="showAllConnections"
          >
            显示
          </button>
          <button 
            class="px-3 py-1 bg-gray-200 text-gray-700 rounded text-sm hover:bg-gray-300 transition-colors"
            @click="hideAllConnections"
          >
            隐藏
          </button>
        </div>
      </div>
      <div>
        <label class="block text-sm font-medium text-gray-600 mb-1">难度级别</label>
        <select 
          id="difficulty" 
          v-model="difficulty" 
          class="w-full border border-gray-300 rounded p-1 text-sm focus:outline-none focus:ring-1 focus:ring-primary"
        >
          <option value="simple">基础（简单解释）</option>
          <option value="medium" selected>中等（详细解释）</option>
          <option value="advanced">高级（专业术语）</option>
        </select>
      </div>
    </aside>

    <!-- 移动端控制栏 -->
    <div class="md:hidden fixed bottom-0 left-0 right-0 bg-white shadow-lg p-3 z-30">
      <div class="flex justify-around items-center">
        <button 
          class="flex flex-col items-center text-sm text-gray-600"
          @click="toggleConnections"
        >
          <i class="fa fa-link mb-1"></i>
          <span>关联</span>
        </button>
        <button 
          class="flex flex-col items-center text-sm text-gray-600"
          @click="changeDifficulty"
        >
          <i class="fa fa-graduation-cap mb-1"></i>
          <span>难度</span>
        </button>
        <button 
          class="flex flex-col items-center text-sm text-gray-600"
          @click="resetView"
        >
          <i class="fa fa-refresh mb-1"></i>
          <span>重置</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { terms, categories } from '../data/terms.js';
import { throttle } from '../utils/helpers.js';
import TermVisualization from './TermVisualization.vue';

export default {
  name: 'TransformerVisualizer',
  components: {
    TermVisualization
  },
  data() {
    return {
      terms,
      categories,
      activeCategory: 'all',
      activeTerm: null,
      loading: true,
      animationSpeed: 5,
      difficulty: 'medium',
      connectionLines: [],
      cardPosition: { left: 0, top: 0 },
      isMobile: false,
      showConnections: true,
      clickedTermId: null
    };
  },
  computed: {
    filteredTerms() {
      if (this.activeCategory === 'all') {
        return this.terms;
      }
      return this.terms.filter(term => term.category === this.activeCategory);
    },
    relatedTermIds() {
      if (!this.activeTerm) return [];
      return this.activeTerm.relations
        .map(name => this.terms.find(t => t.name === name)?.id)
        .filter(id => id);
    }
  },
  mounted() {
    this.checkMobile();
    window.addEventListener('resize', this.checkMobile);
    
    // 模拟加载时间
    setTimeout(() => {
      this.loading = false;
      this.createConnectionLines();
    }, 500);
    
    // 添加窗口大小变化监听，重新计算连接线
    window.addEventListener('resize', this.handleResize);
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.checkMobile);
    window.removeEventListener('resize', this.handleResize);
  },
  methods: {
    checkMobile() {
      this.isMobile = window.innerWidth < 768;
    },
    handleResize: throttle(function() {
      this.createConnectionLines();
      if (this.activeTerm) {
        this.$nextTick(() => {
          this.positionInfoCard();
        });
      }
    }, 100),
    filterByCategory(categoryId) {
      this.activeCategory = categoryId;
      this.$nextTick(() => {
        this.createConnectionLines();
      });
    },
    handleTermClick(term) {
      // 设置点击反馈
      this.clickedTermId = term.id;
      
      // 300ms后清除点击反馈
      setTimeout(() => {
        this.clickedTermId = null;
      }, 300);
      
      // 调用showTermInfo方法
      this.showTermInfo(term);
    },
    showTermInfo(term) {
      // 添加调试日志
      console.log('点击术语节点:', term);
      
      // 确保传入的是一个有效的术语对象
      if (!term || !term.id) {
        console.error('Invalid term provided to showTermInfo:', term);
        return;
      }
      
      // 如果点击的是已经激活的术语，则关闭信息卡片
      if (this.activeTerm && this.activeTerm.id === term.id) {
        this.closeInfoCard();
        return;
      }
      
      // 设置当前选中的术语
      this.activeTerm = term;
      console.log('设置activeTerm:', this.activeTerm);
      
      this.$nextTick(() => {
        this.positionInfoCard();
        // 强制重绘以确保动画生效
        this.$forceUpdate();
      });
    },
    closeInfoCard() {
      // 添加淡出效果
      if (this.$refs.infoCard) {
        this.$refs.infoCard.classList.remove('fade-in-scale');
        this.$refs.infoCard.classList.add('fade-out-scale');
        
        // 等待动画结束后再清除activeTerm
        setTimeout(() => {
          this.activeTerm = null;
        }, 300);
      } else {
        this.activeTerm = null;
      }
    },
    positionInfoCard() {
      if (!this.activeTerm) return;
      
      const node = document.getElementById(this.activeTerm.id);
      const container = this.$refs.graphContainer;
      
      if (!node || !container) return;
      
      const nodeRect = node.getBoundingClientRect();
      const containerRect = container.getBoundingClientRect();
      const cardWidth = 300;
      
      let left = nodeRect.left - containerRect.left + 60;
      let top = nodeRect.top - containerRect.top;
      
      if (left + cardWidth > containerRect.width) {
        left = Math.max(20, left - cardWidth - 80);
      }
      
      if (top + 300 > containerRect.height) {
        top = Math.max(20, top - 200);
      }
      
      this.cardPosition = { left, top };
    },
    createConnectionLines() {
      this.$nextTick(() => {
        const lines = [];
        
        this.terms.forEach(term => {
          term.relations.forEach(relationName => {
            const relationTerm = this.terms.find(t => t.name === relationName);
            if (!relationTerm) return;
            
            const ids = [term.id, relationTerm.id].sort();
            const lineId = `line-${ids[0]}-${ids[1]}`;
            
            // 避免重复
            if (lines.some(line => line.id === lineId)) return;
            
            // 计算位置
            const fromNode = document.getElementById(term.id);
            const toNode = document.getElementById(relationTerm.id);
            
            if (!fromNode || !toNode) return;
            
            const fromX = fromNode.offsetLeft + fromNode.offsetWidth / 2;
            const fromY = fromNode.offsetTop + fromNode.offsetHeight / 2;
            const toX = toNode.offsetLeft + toNode.offsetWidth / 2;
            const toY = toNode.offsetTop + toNode.offsetHeight / 2;
            
            const width = Math.sqrt(Math.pow(toX - fromX, 2) + Math.pow(toY - fromY, 2));
            const angle = Math.atan2(toY - fromY, toX - fromX) * 180 / Math.PI;
            
            lines.push({
              id: lineId,
              source: term.id,
              target: relationTerm.id,
              width,
              angle,
              left: fromX,
              top: fromY
            });
          });
        });
        
        this.connectionLines = lines;
      });
    },
    getConnectionOpacity(line) {
      if (!this.showConnections) return 0;
      
      if (this.activeCategory === 'all') {
        return 0.3;
      }
      
      const source = this.terms.find(t => t.id === line.source);
      const target = this.terms.find(t => t.id === line.target);
      
      if (source.category === this.activeCategory && target.category === this.activeCategory) {
        return 0.3;
      }
      
      return 0.05;
    },
    getTermDescription() {
      // 检查是否有选中的术语
      if (!this.activeTerm) {
        return '未选择术语';
      }
      
      switch (this.difficulty) {
        case 'simple':
          // 确保返回基础描述
          if (this.activeTerm.desc) {
            return this.activeTerm.desc;
          }
          return '暂无基础描述';
        case 'advanced':
          // 确保返回高级描述
          if (this.activeTerm.advancedDesc) {
            return this.activeTerm.advancedDesc;
          }
          if (this.activeTerm.mediumDesc) {
            return this.activeTerm.mediumDesc;
          }
          if (this.activeTerm.desc) {
            return this.activeTerm.desc;
          }
          return '暂无高级描述';
        default:
          // 默认返回中等难度描述
          if (this.activeTerm.mediumDesc) {
            return this.activeTerm.mediumDesc;
          }
          if (this.activeTerm.desc) {
            return this.activeTerm.desc;
          }
          return '暂无描述';
      }
    },
    showAllConnections() {
      this.showConnections = true;
    },
    hideAllConnections() {
      this.showConnections = false;
    },
    toggleConnections() {
      this.showConnections = !this.showConnections;
    },
    changeDifficulty() {
      const difficulties = ['simple', 'medium', 'advanced'];
      const currentIndex = difficulties.indexOf(this.difficulty);
      const nextIndex = (currentIndex + 1) % difficulties.length;
      this.difficulty = difficulties[nextIndex];
      
      // 难度改变后更新信息卡片
      if (this.activeTerm) {
        this.$forceUpdate();
      }
    },
    resetView() {
      this.activeTerm = null;
      this.activeCategory = 'all';
      this.showConnections = true;
      this.difficulty = 'medium';
    }
  },
  watch: {
    activeCategory() {
      this.createConnectionLines();
    },
    difficulty() {
      // 当难度改变时，如果显示了信息卡片，需要更新
      if (this.activeTerm) {
        this.$forceUpdate();
      }
    }
  }
};
</script>

<style scoped>
@import url('https://cdn.jsdelivr.net/npm/font-awesome@4.7.0/css/font-awesome.min.css');

.transformer-visualizer {
  font-family: 'Inter', system-ui, sans-serif;
  height: 100vh;
  background: linear-gradient(to bottom right, #F8FAFC, #f1f5f9);
  color: #1E293B;
  overflow: hidden;
}

.term-node {
  transform-origin: center center;
}

.connection-line {
  transform-origin: 0 50%;
}

.info-card {
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  max-height: 80vh;
  overflow-y: auto;
}

.font-math {
  font-family: 'Times New Roman', serif;
}

@media (max-width: 768px) {
  .term-node {
    width: 64px;
    height: 64px;
    font-size: 0.75rem;
  }
  
  .info-card {
    max-width: 90vw;
  }
}
</style>