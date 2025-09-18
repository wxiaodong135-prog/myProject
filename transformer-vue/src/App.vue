<template>
  <div id="app" class="h-screen flex flex-col bg-gradient-to-br from-gray-50 to-gray-100">
    <!-- 顶部导航栏 -->
    <header class="bg-white shadow-sm z-50">
      <div class="container mx-auto px-4">
        <div class="flex justify-between items-center h-16">
          <h1 class="text-xl font-bold text-gray-800 flex items-center">
            <i class="fa fa-brain mr-2 text-primary"></i>
            Transformer 知识图谱
          </h1>
          <nav class="flex space-x-4">
            <button 
              @click="currentView = 'graph'"
              class="px-3 py-2 rounded-md text-sm font-medium transition-colors"
              :class="currentView === 'graph' ? 'bg-primary/10 text-primary' : 'text-gray-600 hover:text-gray-900'"
            >
              知识图谱
            </button>
            <button 
              @click="currentView = 'flow'"
              class="px-3 py-2 rounded-md text-sm font-medium transition-colors"
              :class="currentView === 'flow' ? 'bg-primary/10 text-primary' : 'text-gray-600 hover:text-gray-900'"
            >
              学习路径
            </button>
          </nav>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="flex-grow overflow-hidden">
      <!-- 知识图谱视图 -->
      <div v-if="currentView === 'graph'" class="h-full">
        <TransformerVisualizer ref="visualizer" @term-selected="handleTermSelected" />
      </div>
      
      <!-- 流程图视图 -->
      <div v-else-if="currentView === 'flow'" class="h-full overflow-auto p-4">
        <FlowChart @navigate-to-term="handleNavigateToTerm" />
      </div>
    </main>
  </div>
</template>

<script>
import TransformerVisualizer from './components/TransformerVisualizer.vue';
import FlowChart from './components/FlowChart.vue';

export default {
  name: 'App',
  components: {
    TransformerVisualizer,
    FlowChart
  },
  data() {
    return {
      currentView: 'flow' // 'graph' 或 'flow'，默认改为'flow'
    };
  },
  methods: {
    handleTermSelected(term) {
      // 可以在这里处理术语选择事件
      console.log('选中的术语:', term);
    },
    handleNavigateToTerm(term) {
      // 切换到知识图谱视图并定位到指定术语
      this.currentView = 'graph';
      this.$nextTick(() => {
        if (this.$refs.visualizer) {
          this.$refs.visualizer.showTermInfo(term);
        }
      });
    }
  }
};
</script>

<style>
#app {
  font-family: 'Inter', system-ui, sans-serif;
  height: 100vh;
  overflow: hidden;
}

body {
  margin: 0;
  padding: 0;
  overflow: hidden;
}
</style>