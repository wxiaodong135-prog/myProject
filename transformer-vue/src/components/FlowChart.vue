<template>
  <div class="flow-chart bg-white rounded-xl shadow-lg p-6 max-w-6xl mx-auto">
    <h2 class="text-2xl font-bold text-gray-800 mb-6 text-center">Transformer 学习路径</h2>
    
    <div class="flow-content relative">
      <!-- 图形化展示学习路径 -->
      <div class="flow-diagram relative overflow-visible">
        <!-- 连接线 -->
        <div class="absolute inset-0 pointer-events-none">
          <svg class="w-full h-full" viewBox="0 0 950 700">
            <!-- 连接线 -->
            <path 
              v-for="(line, index) in connectionLines" 
              :key="index"
              :d="line.path" 
              :stroke="line.color" 
              stroke-width="2" 
              fill="none" 
              stroke-dasharray="5,5"
              class="transition-all duration-500"
            />
          </svg>
        </div>
        
        <!-- 节点 -->
        <div 
          v-for="(node, index) in flowNodes" 
          :key="node.id"
          class="flow-node absolute transform -translate-x-1/2 -translate-y-1/2 cursor-pointer transition-all duration-300 hover:scale-110"
          :style="{ left: node.x + 'px', top: node.y + 'px' }"
          @click="selectNode(node)"
        >
          <div 
            class="node-content rounded-full w-28 h-28 flex flex-col items-center justify-center text-center p-2 shadow-lg transition-all duration-300 border-4"
            :class="{
              'bg-blue-50 border-blue-300': node.category === 'core',
              'bg-green-50 border-green-300': node.category === 'neural',
              'bg-yellow-50 border-yellow-300': node.category === 'parameters',
              'bg-red-50 border-red-300': node.category === 'training',
              'bg-purple-50 border-purple-300': node.category === 'cnn',
              'bg-pink-50 border-pink-300': node.category === 'rnn',
              'bg-indigo-50 border-indigo-300': node.category === 'transformer',
              'bg-teal-50 border-teal-300': node.category === 'model'
            }"
          >
            <div class="font-bold text-xs mb-1">{{ node.title }}</div>
            <div class="text-xs opacity-75">{{ node.subtitle }}</div>
          </div>
<!--          <div class="node-label mt-3 text-center font-medium text-sm bg-white bg-opacity-90 px-3 py-1.5 rounded-full shadow-md whitespace-nowrap">-->
<!--            {{ node.label }}-->
<!--          </div>-->
        </div>
      </div>
      
      <!-- 详情面板 -->
      <div 
        v-if="selectedNode" 
        class="node-detail fixed bg-white rounded-lg p-6 border border-gray-200 shadow-xl z-10 w-96"
        :style="{ left: detailPosition.x + 'px', top: detailPosition.y + 'px' }"
        @mousedown="startDrag"
      >
        <div class="flex justify-between items-start mb-4">
          <div>
            <h3 class="text-xl font-bold">{{ selectedNode.title }}</h3>
            <p class="text-gray-600">{{ selectedNode.subtitle }}</p>
          </div>
          <button 
            @click="selectedNode = null"
            class="text-gray-500 hover:text-gray-700 bg-gray-100 rounded-full w-8 h-8 flex items-center justify-center"
          >
            <i class="fa fa-times"></i>
          </button>
        </div>
        
        <div class="detail-content max-h-80 overflow-y-auto">
          <div 
            v-for="(content, index) in selectedNode.content" 
            :key="index"
            class="mb-4"
          >
            <h4 class="font-semibold text-gray-800 mb-1">{{ content.heading }}</h4>
            <ul class="list-disc pl-5 space-y-1">
              <li 
                v-for="(item, itemIndex) in content.items" 
                :key="itemIndex"
                class="text-gray-600 text-sm"
              >
                {{ item }}
              </li>
            </ul>
          </div>
          
          <div class="mt-4">
            <h4 class="font-semibold text-gray-800 mb-2">相关术语</h4>
            <div class="flex flex-wrap gap-2">
              <div 
                v-for="term in getTermsByNames(selectedNode.terms)"
                :key="term.id"
                class="px-3 py-1 rounded-full text-sm cursor-pointer transition-colors hover:opacity-75"
                :class="{
                  'bg-blue-100 text-blue-800': selectedNode.category === 'core',
                  'bg-green-100 text-green-800': selectedNode.category === 'neural',
                  'bg-yellow-100 text-yellow-800': selectedNode.category === 'parameters',
                  'bg-red-100 text-red-800': selectedNode.category === 'training',
                  'bg-purple-100 text-purple-800': selectedNode.category === 'cnn',
                  'bg-pink-100 text-pink-800': selectedNode.category === 'rnn',
                  'bg-indigo-100 text-indigo-800': selectedNode.category === 'transformer',
                  'bg-teal-100 text-teal-800': selectedNode.category === 'model'
                }"
                @click="goToTerm(term)"
              >
                {{ term.name }}
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else class="text-center py-8 text-gray-500">
        点击任意节点查看详细内容
      </div>
    </div>
  </div>
</template>

<script>
import { terms } from '../data/terms.js';

export default {
  name: 'FlowChart',
  emits: ['navigate-to-term'],
  data() {
    return {
      terms,
      selectedNode: null,
      isDragging: false,
      dragOffset: { x: 0, y: 0 },
      dragStart: { x: 0, y: 0 },
      detailPosition: { x: 100, y: 100 },
      flowNodes: [
        {
          id: 'core',
          label: '核心前提',
          title: '核心前提',
          subtitle: '理解AI的基础',
          category: 'core',
          x: 518,
          y: 90,
          terms: ['函数', '符号主义', '连接主义'],
          content: [
            {
              heading: '',
              items: [
                '世界的逻辑和知识可用函数表示（functions describe the world）',
                '需将现实抽象为符号，通过函数运算解释现实'
              ]
            }
          ]
        },
        {
          id: 'neural',
          label: '01 从函数到神经网络',
          title: '从函数到神经网络',
          subtitle: '构建智能的基础单元',
          category: 'neural',
          x: 333,
          y: 210,
          terms: ['神经网络', '神经元', '激活函数', '输入层', '隐藏层', '输出层', '前向传播'],
          content: [
            {
              heading: '早期思路：符号主义',
              items: [
                '试图找到精确函数表示一切（如勾股定理、牛顿第二定律）',
                '局限：复杂问题（如识别猫、翻译）难以写出明确函数'
              ]
            },
            {
              heading: '现代思路：连接主义',
              items: [
                '不追求精确函数，通过猜测和调整逼近真实答案',
                '举例：从线性函数y=wx+b开始，调整w和b使直线贴近数据'
              ]
            },
            {
              heading: '非线性扩展',
              items: [
                '线性函数不足时，引入激活函数（如平方、e等）实现非线性',
                '激活函数作用：将线性关系转为变化能力更强的非线性关系'
              ]
            },
            {
              heading: '神经网络构成',
              items: [
                '结构：输入层（多个输入变量）、隐藏层（多层线性变换+激活函数"套娃"）、输出层（最终结果）',
                '神经元：每个"小圈圈"代表函数关系，层间连接形成网络',
                '前向传播：信号从输入到输出的传播，即分步计算函数值'
              ]
            }
          ]
        },
        {
          id: 'parameters',
          label: '02 计算参数',
          title: '计算神经网络的参数',
          subtitle: '寻找最优参数',
          category: 'parameters',
          x: 705,
          y: 210,
          terms: ['参数(w、b)', '损失函数', '均方误差', '导数'],
          content: [
            {
              heading: '参数目标',
              items: [
                '找到使输出接近真实数据的w和b'
              ]
            },
            {
              heading: '损失函数',
              items: [
                '定义：衡量预测值与真实值的误差',
                '常用类型：均方误差（平方代替绝对值解决不平滑问题，平均消除样本量影响）'
              ]
            },
            {
              heading: '求解方法',
              items: [
                '简单情况：通过导数（或偏导数）为零找极值点（如线性函数y=wx，求导得w=1使损失最小）',
                '复杂情况：函数复杂时，通过逐步试错调整参数（如调整w使损失减小，反向调整b）'
              ]
            }
          ]
        },
        {
          id: 'training',
          label: '03 调教方法',
          title: '调教神经网络的方法',
          subtitle: '优化模型性能',
          category: 'training',
          x: 333,
          y: 360,
          terms: ['梯度下降', '反向传播', '导数', '偏导数'],
          content: [
            {
              heading: '核心目标',
              items: [
                '通过调整参数（w和b）最小化损失函数'
              ]
            },
            {
              heading: '梯度下降法',
              items: [
                '原理：沿损失函数梯度负方向逐步调整参数（类似"下山"找最低点）',
                '关键参数：学习率（步长，影响调整效率和稳定性）'
              ]
            },
            {
              heading: '反向传播',
              items: [
                '作用：计算损失函数对各层参数的偏导数，为梯度下降提供依据',
                '过程：从输出层反向推导至输入层，传递误差信息'
              ]
            },
            {
              heading: '正则化',
              items: [
                '目的：防止过拟合（模型过度贴合训练数据，泛化能力差）',
                '方法：L1正则化（限制参数绝对值总和）、L2正则化（限制参数平方和）'
              ]
            },
            {
              heading: '批量训练策略',
              items: [
                '全批量：用所有数据计算梯度（稳定但效率低）',
                '随机批量：随机选部分数据计算梯度（高效但波动大）'
              ]
            }
          ]
        },
        {
          id: 'cnn',
          label: '04 从矩阵到CNN',
          title: '从矩阵到CNN',
          subtitle: '处理网格结构数据',
          category: 'cnn',
          x: 705,
          y: 360,
          terms: ['CNN', '卷积核', '池化层', '全连接层'],
          content: [
            {
              heading: '矩阵运算基础',
              items: [
                '神经网络中线性变换本质是矩阵乘法（输入向量权重矩阵+偏置）',
                '矩阵维度匹配：确保输入与权重矩阵可乘（如n维输入nm权重矩阵m维输出）'
              ]
            },
            {
              heading: 'CNN（卷积神经网络）核心',
              items: [
                '卷积操作：用卷积核（小矩阵）滑动提取局部特征（如图片边缘、纹理）',
                '优势：减少参数数量（权值共享），专注局部关联'
              ]
            },
            {
              heading: '关键结构',
              items: [
                '卷积层：通过卷积核提取特征',
                '池化层：压缩特征（如最大池化取区域最大值），降低复杂度',
                '全连接层：整合所有特征，输出最终结果'
              ]
            },
            {
              heading: '应用场景',
              items: [
                '图像识别、目标检测等（擅长处理网格结构数据）'
              ]
            }
          ]
        },
        {
          id: 'rnn',
          label: '05 从RNN到Transformer',
          title: '从RNN到Transformer',
          subtitle: '处理序列数据的演进',
          category: 'rnn',
          x: 333,
          y: 510,
          terms: ['RNN', 'LSTM', 'GRU', 'Transformer', '自注意力机制'],
          content: [
            {
              heading: 'RNN（循环神经网络）',
              items: [
                '特点：处理序列数据（如文本、语音），通过循环结构保留历史信息',
                '局限：长序列依赖难捕捉（梯度消失/爆炸），并行计算能力弱'
              ]
            },
            {
              heading: '改进模型：LSTM/GRU',
              items: [
                '解决RNN局限：通过"门控机制"（输入门、遗忘门等）控制信息流动，缓解梯度问题'
              ]
            },
            {
              heading: 'Transformer创新',
              items: [
                '核心：基于自注意力机制（可直接关注序列中任意位置的关联，如"猫"与"动物"）',
                '优势：并行计算（摆脱RNN的序列依赖），长距离依赖捕捉更高效'
              ]
            }
          ]
        },
        {
          id: 'transformer',
          label: '06 强大的Transformer',
          title: '简单而强大的Transformer',
          subtitle: '现代AI的基石',
          category: 'transformer',
          x: 705,
          y: 510,
          terms: ['Transformer', '编码器-解码器架构', '多头注意力', '位置编码'],
          content: [
            {
              heading: '基本结构：编码器-解码器架构',
              items: [
                '编码器：将输入序列转为特征向量（含多头注意力、前馈网络）',
                '解码器：基于编码器输出生成目标序列（含掩码多头注意力）'
              ]
            },
            {
              heading: '核心组件',
              items: [
                '多头注意力：多个并行注意力机制，捕捉不同维度关联',
                '位置编码：为序列添加位置信息（解决自注意力对顺序不敏感的问题）',
                '残差连接+层归一化：稳定训练，加速收敛'
              ]
            },
            {
              heading: '强大之处',
              items: [
                '通过简单模块组合，实现复杂序列任务（翻译、生成等），成为大模型基础架构'
              ]
            }
          ]
        },
        {
          id: 'model',
          label: '07 速览大模型',
          title: '速览大模型100词',
          subtitle: 'AI的未来方向',
          category: 'model',
          x: 520,
          y: 600,
          terms: ['大模型', '预训练', '海量参数', '算力'],
          content: [
            {
              heading: '',
              items: [
                '基础：以Transformer为核心架构，叠加海量参数（亿级至万亿级）',
                '训练：用大规模文本数据（书籍、网页等）预训练，通过微调适配具体任务',
                '能力：涌现出理解、生成、推理等复杂智能（如对话、写作、代码生成）',
                '特点：参数越多、数据越广，性能越强；依赖算力支撑（如GPU集群）',
                '应用：覆盖AI全领域（ChatGPT、文心一言等均基于此）'
              ]
            }
          ]
        }
      ],
      connectionLines: [
        // 调整连接线的上下距离，增加50个单位间距
        { path: 'M 450 90 C 350 145, 300 170, 250 220', color: '#93c5fd' },
        { path: 'M 450 90 C 550 145, 600 170, 650 220', color: '#93c5fd' },
        { path: 'M 250 250 C 250 295, 250 320, 250 370', color: '#86efac' },
        { path: 'M 650 250 C 650 295, 650 320, 650 370', color: '#fde047' },
        { path: 'M 250 420 C 250 465, 250 490, 250 540', color: '#fecaca' },
        { path: 'M 650 420 C 650 465, 650 490, 650 540', color: '#e9d5ff' },
        { path: 'M 250 530 C 300 565, 350 600, 450 650', color: '#fbcfe8' },
        { path: 'M 650 530 C 600 565, 550 600, 450 650', color: '#c7d2fe' }
      ]
    };
  },
  methods: {
    selectNode(node) {
      this.selectedNode = node;
      // 将详情框放置在可视区域居中位置
      const viewportWidth = window.innerWidth;
      const viewportHeight = window.innerHeight;
      this.detailPosition = {
        x: (viewportWidth - 384) / 2, // 384px 是 w-96 的宽度
        y: (viewportHeight - 400) / 2
      };
    },
    startDrag(event) {
      if (event.button !== 0) return; // 只响应左键
      this.isDragging = true;
      const detailBox = event.currentTarget;
      this.dragStart = {
        x: event.clientX,
        y: event.clientY
      };
      this.dragOffset = {
        x: event.clientX - detailBox.getBoundingClientRect().left,
        y: event.clientY - detailBox.getBoundingClientRect().top
      };
      document.addEventListener('mousemove', this.onDrag);
      document.addEventListener('mouseup', this.stopDrag);
    },
    onDrag(event) {
      if (!this.isDragging) return;
      this.detailPosition = {
        x: event.clientX - this.dragOffset.x,
        y: event.clientY - this.dragOffset.y
      };
    },
    stopDrag() {
      this.isDragging = false;
      document.removeEventListener('mousemove', this.onDrag);
      document.removeEventListener('mouseup', this.stopDrag);
    },
    getTermsByNames(names) {
      return this.terms.filter(term => names.includes(term.name));
    },
    goToTerm(term) {
      // 发送事件到父组件，通知跳转到指定术语
      this.$emit('navigate-to-term', term);
    }
  },
  beforeUnmount() {
    // 清理事件监听器
    document.removeEventListener('mousemove', this.onDrag);
    document.removeEventListener('mouseup', this.stopDrag);
  }
};
</script>

<style scoped>
.flow-chart {
  max-height: 85vh;
  overflow-y: auto;
}

.flow-diagram {
  height: 650px;
  position: relative;
  margin: 0 auto;
}

.node-detail {
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.animate-fade-in {
  animation: fadeIn 0.3s ease-out;
}
</style>