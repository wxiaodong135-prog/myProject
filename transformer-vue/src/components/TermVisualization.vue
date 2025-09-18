<template>
  <div class="term-visualization">
    <div v-if="term.id === 'function'" class="p-4">
      <div class="flex justify-center mb-2">
        <span class="text-lg">线性函数示例: y = 2x + 3</span>
      </div>
      <canvas ref="functionChart" width="300" height="150"></canvas>
      <div class="mt-3 text-sm">
        <div class="font-semibold mb-1">函数公式:</div>
        <div class="font-math bg-gray-50 p-2 rounded">y = f(x)</div>
        <div class="mt-2 font-semibold">示例:</div>
        <div class="font-math bg-gray-50 p-2 rounded">y = wx + b</div>
        <div class="mt-2 text-xs text-gray-600">
          其中 w 是权重，b 是偏置，x 是输入，y 是输出
        </div>
      </div>
    </div>
    
    <div v-else-if="term.id === 'neural-network'" class="p-4">
      <div class="text-center text-sm mb-3">简单神经网络结构</div>
      <div class="flex justify-center gap-6">
        <div class="flex flex-col items-center">
          <div class="w-8 h-8 rounded-full bg-primary/20 flex items-center justify-center mb-2">x1</div>
          <div class="w-8 h-8 rounded-full bg-primary/20 flex items-center justify-center mb-2">x2</div>
          <div class="w-8 h-8 rounded-full bg-primary/20 flex items-center justify-center">x3</div>
          <div class="mt-2 text-xs text-gray-500">输入层</div>
        </div>
        <div class="flex flex-col items-center">
          <div class="w-8 h-8 rounded-full bg-primary/40 flex items-center justify-center mb-2 animate-pulse"></div>
          <div class="w-8 h-8 rounded-full bg-primary/40 flex items-center justify-center mb-2 animate-pulse" style="animation-delay: 0.2s"></div>
          <div class="w-8 h-8 rounded-full bg-primary/40 flex items-center justify-center animate-pulse" style="animation-delay: 0.4s"></div>
          <div class="mt-2 text-xs text-gray-500">隐藏层</div>
        </div>
        <div class="flex flex-col items-center">
          <div class="w-8 h-8 rounded-full bg-primary/60 flex items-center justify-center mb-2"></div>
          <div class="w-8 h-8 rounded-full bg-primary/60 flex items-center justify-center"></div>
          <div class="mt-2 text-xs text-gray-500">输出层</div>
        </div>
      </div>
      <div class="mt-3 text-sm">
        <div class="font-semibold mb-1">神经网络公式:</div>
        <div class="font-math bg-gray-50 p-2 rounded">y = f(Wx + b)</div>
        <div class="mt-2 text-xs text-gray-600">
          其中 W 是权重矩阵，x 是输入向量，b 是偏置向量，f 是激活函数
        </div>
      </div>
    </div>
    
    <div v-else-if="term.id === 'gradient'" class="p-4">
      <div class="flex justify-center mb-2">
        <span class="text-sm">梯度下降示意图</span>
      </div>
      <canvas ref="gradientChart" width="300" height="150"></canvas>
      <div class="mt-3 text-sm">
        <div class="font-semibold mb-1">梯度下降公式:</div>
        <div class="font-math bg-gray-50 p-2 rounded">w := w - η∇L(w)</div>
        <div class="mt-2 text-xs text-gray-600">
          其中 η 是学习率，∇L(w) 是损失函数 L 相对于权重 w 的梯度
        </div>
      </div>
    </div>
    
    <div v-else-if="term.id === 'transformer'" class="p-3">
      <div class="text-center text-xs mb-2">Transformer基本结构</div>
      <div class="grid grid-cols-2 gap-2 text-xs">
        <div class="bg-gray-100 p-2 rounded text-center">编码器</div>
        <div class="bg-gray-100 p-2 rounded text-center">解码器</div>
        <div class="bg-pink-50 p-1 rounded text-center border border-pink-100">多头自注意力</div>
        <div class="bg-pink-50 p-1 rounded text-center border border-pink-100">掩码多头注意力</div>
        <div class="bg-pink-50 p-1 rounded text-center border border-pink-100">前馈网络</div>
        <div class="bg-pink-50 p-1 rounded text-center border border-pink-100">编码器-解码器注意力</div>
        <div class="bg-pink-50 p-1 rounded text-center border border-pink-100">层归一化</div>
        <div class="bg-pink-50 p-1 rounded text-center border border-pink-100">前馈网络</div>
      </div>
      <div class="mt-3 text-sm">
        <div class="font-semibold mb-1">自注意力机制公式:</div>
        <div class="font-math bg-gray-50 p-2 rounded">Attention(Q,K,V) = softmax(\frac{QK^T}{\sqrt{d_k}})V</div>
        <div class="mt-2 text-xs text-gray-600">
          其中 Q 是查询矩阵，K 是键矩阵，V 是值矩阵，d_k 是键向量的维度
        </div>
      </div>
    </div>
    
    <div v-else-if="term.id === 'attention'" class="p-4">
      <div class="text-center text-sm mb-3">自注意力机制示意图</div>
      <div class="flex flex-col items-center">
        <div class="flex gap-2 mb-3">
          <div class="w-8 h-8 rounded bg-blue-500 flex items-center justify-center text-white text-xs">Q</div>
          <div class="w-8 h-8 rounded bg-green-500 flex items-center justify-center text-white text-xs">K</div>
          <div class="w-8 h-8 rounded bg-yellow-500 flex items-center justify-center text-white text-xs">V</div>
        </div>
        <div class="text-xs bg-gray-100 p-2 rounded">
          <div class="font-math">Attention(Q,K,V) = softmax(\frac{QK^T}{\sqrt{d_k}})V</div>
        </div>
      </div>
      <div class="mt-3 text-sm">
        <div class="font-semibold mb-1">公式解释:</div>
        <div class="text-xs text-gray-600">
          <p class="mb-1">1. QK^T 计算查询和键之间的相似度</p>
          <p class="mb-1">2. 除以 √d_k 防止 softmax 进入饱和区域</p>
          <p class="mb-1">3. softmax 将相似度转换为概率分布</p>
          <p>4. 与值 V 相乘得到加权结果</p>
        </div>
      </div>
    </div>
    
    <div v-else-if="term.id === 'neuron'" class="p-4">
      <div class="text-center text-sm mb-3">神经元计算过程</div>
      <div class="flex flex-col items-center">
        <div class="flex items-center mb-2">
          <div class="w-6 h-6 rounded-full bg-blue-500 flex items-center justify-center text-white text-xs mr-2">x1</div>
          <span class="text-xs">×</span>
          <div class="w-6 h-6 rounded-full bg-green-500 flex items-center justify-center text-white text-xs mx-2">w1</div>
          <span class="text-xs">+</span>
        </div>
        <div class="flex items-center mb-2">
          <div class="w-6 h-6 rounded-full bg-blue-500 flex items-center justify-center text-white text-xs mr-2">x2</div>
          <span class="text-xs">×</span>
          <div class="w-6 h-6 rounded-full bg-green-500 flex items-center justify-center text-white text-xs mx-2">w2</div>
          <span class="text-xs">+</span>
        </div>
        <div class="flex items-center">
          <div class="w-6 h-6 rounded-full bg-purple-500 flex items-center justify-center text-white text-xs mr-2">b</div>
          <span class="text-xs">= z</span>
        </div>
        <div class="mt-2">↓ σ (激活函数)</div>
        <div class="w-6 h-6 rounded-full bg-red-500 flex items-center justify-center text-white text-xs mt-2">a</div>
      </div>
      <div class="mt-3 text-sm">
        <div class="font-semibold mb-1">神经元公式:</div>
        <div class="font-math bg-gray-50 p-2 rounded">a = σ(w₁x₁ + w₂x₂ + ... + wₙxₙ + b)</div>
        <div class="mt-2 text-xs text-gray-600">
          其中 σ 是激活函数，如 ReLU, Sigmoid 或 Tanh
        </div>
      </div>
    </div>
    
    <div v-else-if="term.id === 'rnn'" class="p-4">
      <div class="text-center text-sm mb-3">RNN循环结构</div>
      <div class="flex items-center justify-center gap-2">
        <div class="w-8 h-8 rounded-full bg-blue-500 flex items-center justify-center text-white">x</div>
        <div class="text-xl">→</div>
        <div class="w-10 h-10 rounded bg-green-500 flex items-center justify-center text-white">h</div>
        <div class="text-xl">→</div>
        <div class="w-8 h-8 rounded-full bg-purple-500 flex items-center justify-center text-white">y</div>
      </div>
      <div class="text-center text-xs mt-2 text-gray-600">
        <div class="font-math bg-gray-50 p-2 rounded">hₜ = f(Wₕₕhₜ₋₁ + Wₓₕxₜ + bₕ)</div>
      </div>
      <div class="mt-2 text-xs text-gray-600">
        其中 hₜ 是时间步 t 的隐藏状态，xₜ 是时间步 t 的输入
      </div>
    </div>
    
    <div v-else-if="term.id === 'lstm'" class="p-4">
      <div class="text-center text-sm mb-2">LSTM内部结构</div>
      <div class="grid grid-cols-2 gap-1 text-xs">
        <div class="bg-blue-100 p-1 rounded text-center border border-blue-200">遗忘门</div>
        <div class="bg-green-100 p-1 rounded text-center border border-green-200">输入门</div>
        <div class="bg-yellow-100 p-1 rounded text-center border border-yellow-200">细胞状态</div>
        <div class="bg-purple-100 p-1 rounded text-center border border-purple-200">输出门</div>
      </div>
      <div class="mt-3 text-sm">
        <div class="font-semibold mb-1">LSTM公式:</div>
        <div class="text-xs space-y-1">
          <div class="font-math bg-gray-50 p-1 rounded">fₜ = σ(Wₜ[hₜ₋₁, xₜ] + bₜ) (遗忘门)</div>
          <div class="font-math bg-gray-50 p-1 rounded">iₜ = σ(Wᵢ[hₜ₋₁, xₜ] + bᵢ) (输入门)</div>
          <div class="font-math bg-gray-50 p-1 rounded">C̃ₜ = tanh(W_C[hₜ₋₁, xₜ] + b_C) (候选值)</div>
          <div class="font-math bg-gray-50 p-1 rounded">Cₜ = fₜ * Cₜ₋₁ + iₜ * C̃ₜ (细胞状态)</div>
          <div class="font-math bg-gray-50 p-1 rounded">oₜ = σ(Wₒ[hₜ₋₁, xₜ] + bₒ) (输出门)</div>
          <div class="font-math bg-gray-50 p-1 rounded">hₜ = oₜ * tanh(Cₜ) (隐藏状态)</div>
        </div>
      </div>
    </div>
    
    <div v-else-if="term.id === 'cnn'" class="p-4">
      <div class="text-center text-sm mb-2">卷积操作示意图</div>
      <div class="flex justify-center items-center gap-2">
        <div class="grid grid-cols-3 gap-0.5">
          <div class="w-4 h-4 bg-gray-200 border border-gray-300"></div>
          <div class="w-4 h-4 bg-gray-200 border border-gray-300"></div>
          <div class="w-4 h-4 bg-gray-200 border border-gray-300"></div>
          <div class="w-4 h-4 bg-gray-200 border border-gray-300"></div>
          <div class="w-4 h-4 bg-blue-500 border border-blue-600"></div>
          <div class="w-4 h-4 bg-gray-200 border border-gray-300"></div>
          <div class="w-4 h-4 bg-gray-200 border border-gray-300"></div>
          <div class="w-4 h-4 bg-gray-200 border border-gray-300"></div>
          <div class="w-4 h-4 bg-gray-200 border border-gray-300"></div>
        </div>
        <div class="text-lg">⊗</div>
        <div class="grid grid-cols-2 gap-0.5">
          <div class="w-4 h-4 bg-red-500 border border-red-600"></div>
          <div class="w-4 h-4 bg-red-300 border border-red-400"></div>
          <div class="w-4 h-4 bg-red-300 border border-red-400"></div>
          <div class="w-4 h-4 bg-red-500 border border-red-600"></div>
        </div>
        <div class="text-lg">=</div>
        <div class="w-4 h-4 bg-green-500 border border-green-600"></div>
      </div>
      <div class="mt-3 text-sm">
        <div class="font-semibold mb-1">卷积公式:</div>
        <div class="font-math bg-gray-50 p-2 rounded">(f∗g)[n] = Σf[m]g[n-m]</div>
        <div class="mt-2 text-xs text-gray-600">
          连续形式: (f∗g)(t) = ∫f(τ)g(t-τ)dτ
        </div>
      </div>
    </div>
    
    <div v-else-if="term.id === 'large-model'" class="p-4">
      <div class="text-center text-sm mb-3">模型参数规模对比</div>
      <canvas ref="modelChart" width="300" height="150"></canvas>
      <div class="mt-3 text-sm">
        <div class="font-semibold mb-1">参数量计算:</div>
        <div class="font-math bg-gray-50 p-2 rounded">参数量 = Σ(各层参数)</div>
        <div class="mt-2 text-xs text-gray-600">
          例如全连接层参数 = 输入维度 × 输出维度 + 偏置项
        </div>
      </div>
    </div>
    
    <div v-else class="p-4 text-center text-gray-500">
      <i :class="'fa ' + term.icon + ' text-2xl mb-2 text-gray-300'"></i>
      <p class="text-sm">点击探索更多关于{{ term.name }}的信息</p>
      <div v-if="term.formula" class="mt-3 text-sm">
        <div class="font-semibold mb-1">相关公式:</div>
        <div class="font-math bg-gray-50 p-2 rounded text-xs whitespace-pre-line">{{ term.formula }}</div>
      </div>
      <div v-if="term.example" class="mt-2 text-sm">
        <div class="font-semibold mb-1">示例:</div>
        <div class="font-math bg-gray-50 p-2 rounded text-xs">{{ term.example }}</div>
      </div>
      <div v-if="difficulty === 'advanced' && term.advancedDesc" class="mt-2 text-left text-xs bg-gray-50 p-2 rounded">
        {{ term.advancedDesc }}
      </div>
      <div v-else-if="difficulty === 'medium' && term.mediumDesc" class="mt-2 text-left text-xs bg-gray-50 p-2 rounded">
        {{ term.mediumDesc }}
      </div>
      <div v-else-if="term.desc" class="mt-2 text-left text-xs bg-gray-50 p-2 rounded">
        {{ term.desc }}
      </div>
    </div>
  </div>
</template>

<script>
import {
  Chart,
  LineController,
  LineElement,
  PointElement,
  LinearScale,
  CategoryScale,
  BarController,
  BarElement,
  LogarithmicScale,
  Legend,
  Title,
  Tooltip,
  Filler
} from 'chart.js';

// 注册Chart.js组件
Chart.register(
  LineController,
  LineElement,
  PointElement,
  LinearScale,
  CategoryScale,
  BarController,
  BarElement,
  LogarithmicScale,
  Legend,
  Title,
  Tooltip,
  Filler
);

export default {
  name: 'TermVisualization',
  props: {
    term: {
      type: Object,
      required: true
    },
    difficulty: {
      type: String,
      default: 'medium'
    }
  },
  mounted() {
    this.renderChart();
  },
  beforeUnmount() {
    this.destroyChart();
  },
  watch: {
    term: {
      handler() {
        this.destroyChart();
        this.renderChart();
      },
      deep: true
    }
  },
  methods: {
    renderChart() {
      this.$nextTick(() => {
        if (this.term.id === 'function' && this.$refs.functionChart) {
          this.renderFunctionChart();
        } else if (this.term.id === 'gradient' && this.$refs.gradientChart) {
          this.renderGradientChart();
        } else if (this.term.id === 'large-model' && this.$refs.modelChart) {
          this.renderModelChart();
        }
      });
    },
    renderFunctionChart() {
      const ctx = this.$refs.functionChart.getContext('2d');
      new Chart(ctx, {
        type: 'line',
        data: {
          labels: [-3, -2, -1, 0, 1, 2, 3],
          datasets: [{
            label: 'y=2x+3',
            data: [-3, -1, 1, 3, 5, 7, 9],
            borderColor: this.term.color,
            tension: 0
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: { legend: { display: false } },
          scales: { y: { beginAtZero: true } }
        }
      });
    },
    renderGradientChart() {
      const ctx = this.$refs.gradientChart.getContext('2d');
      new Chart(ctx, {
        type: 'line',
        data: {
          labels: Array.from({length: 20}, (_, i) => i),
          datasets: [{
            label: '损失值',
            data: [10, 8.5, 7.2, 6.1, 5.2, 4.5, 3.9, 3.4, 3.0, 2.7, 2.4, 2.2, 2.0, 1.8, 1.7, 1.6, 1.5, 1.4, 1.3, 1.2],
            borderColor: this.term.color,
            fill: true,
            backgroundColor: 'rgba(245, 158, 11, 0.1)'
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: { legend: { display: false } },
          scales: {
            y: { 
              title: { display: true, text: '损失值' } 
            },
            x: { 
              title: { display: true, text: '迭代次数' } 
            }
          }
        }
      });
    },
    renderModelChart() {
      const ctx = this.$refs.modelChart.getContext('2d');
      new Chart(ctx, {
        type: 'bar',
        data: {
          labels: ['简单模型', '中等模型', '大模型', '超大模型'],
          datasets: [{
            label: '参数规模（亿）',
            data: [0.1, 1, 100, 1000],
            backgroundColor: [
              'rgba(139, 92, 246, 0.3)',
              'rgba(139, 92, 246, 0.5)',
              'rgba(139, 92, 246, 0.7)',
              'rgba(139, 92, 246, 0.9)'
            ]
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: { legend: { display: false } },
          scales: { 
            y: { 
              type: 'logarithmic',
              title: {
                display: true,
                text: '参数规模（亿）'
              }
            } 
          }
        }
      });
    },
    destroyChart() {
      // 销毁已有的图表实例
      if (this.chart) {
        this.chart.destroy();
        this.chart = null;
      }
    }
  }
};
</script>

<style scoped>
.term-visualization {
  min-height: 150px;
}

.font-math {
  font-family: 'Times New Roman', serif;
}
</style>