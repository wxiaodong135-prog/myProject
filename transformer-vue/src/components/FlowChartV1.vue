<template>
  <div class="flow-chart bg-white rounded-xl shadow-lg p-6 max-w-6xl mx-auto">
    <h2 class="text-2xl font-bold text-gray-800 mb-6 text-center">Transformer 学习路径流程图</h2>
    
    <div class="flow-content space-y-8">
      <!-- 核心前提 -->
      <div class="flow-section">
        <h3 class="text-xl font-semibold text-blue-600 mb-4 flex items-center">
          <i class="fa fa-dot-circle mr-2"></i>
          核心前提
        </h3>
        <div class="ml-6 space-y-2">
          <div class="flex items-start">
            <i class="fa fa-circle text-xs mt-1.5 mr-2 text-blue-400"></i>
            <p>世界的逻辑和知识可用函数表示（functions describe the world）</p>
          </div>
          <div class="flex items-start">
            <i class="fa fa-circle text-xs mt-1.5 mr-2 text-blue-400"></i>
            <p>需将现实抽象为符号，通过函数运算解释现实</p>
          </div>
          <div class="mt-2 flex flex-wrap gap-2">
            <div 
              v-for="term in getTermsByNames(['函数', '符号主义', '连接主义'])"
              :key="term.id"
              class="px-3 py-1 bg-blue-100 text-blue-800 rounded-full text-sm cursor-pointer hover:bg-blue-200 transition-colors"
              @click="goToTerm(term)"
            >
              {{ term.name }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 从函数到神经网络 -->
      <div class="flow-section">
        <h3 class="text-xl font-semibold text-green-600 mb-4 flex items-center">
          <i class="fa fa-hashtag mr-2"></i>
          01 从函数到神经网络
        </h3>
        <div class="ml-6 space-y-4">
          <div>
            <h4 class="font-medium text-gray-700 mb-2">早期思路：符号主义</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-green-400"></i>
                <p>试图找到精确函数表示一切（如勾股定理、牛顿第二定律）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-green-400"></i>
                <p>局限：复杂问题（如识别猫、翻译）难以写出明确函数</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">现代思路：连接主义</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-green-400"></i>
                <p>不追求精确函数，通过猜测和调整逼近真实答案</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-green-400"></i>
                <p>举例：从线性函数y=wx+b开始，调整w和b使直线贴近数据</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">非线性扩展</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-green-400"></i>
                <p>线性函数不足时，引入激活函数（如平方、e等）实现非线性</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-green-400"></i>
                <p>激活函数作用：将线性关系转为变化能力更强的非线性关系</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">神经网络构成</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-green-400"></i>
                <p>结构：输入层（多个输入变量）、隐藏层（多层线性变换+激活函数"套娃"）、输出层（最终结果）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-green-400"></i>
                <p>神经元：每个"小圈圈"代表函数关系，层间连接形成网络</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-green-400"></i>
                <p>前向传播：信号从输入到输出的传播，即分步计算函数值</p>
              </div>
            </div>
          </div>
          
          <div class="mt-2 flex flex-wrap gap-2">
            <div 
              v-for="term in getTermsByNames(['神经网络', '神经元', '激活函数', '输入层', '隐藏层', '输出层', '前向传播'])"
              :key="term.id"
              class="px-3 py-1 bg-green-100 text-green-800 rounded-full text-sm cursor-pointer hover:bg-green-200 transition-colors"
              @click="goToTerm(term)"
            >
              {{ term.name }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 计算神经网络的参数 -->
      <div class="flow-section">
        <h3 class="text-xl font-semibold text-yellow-600 mb-4 flex items-center">
          <i class="fa fa-sliders mr-2"></i>
          02 计算神经网络的参数
        </h3>
        <div class="ml-6 space-y-4">
          <div>
            <h4 class="font-medium text-gray-700 mb-2">参数目标</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-yellow-400"></i>
                <p>找到使输出接近真实数据的w和b</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">损失函数</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-yellow-400"></i>
                <p>定义：衡量预测值与真实值的误差</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-yellow-400"></i>
                <p>常用类型：均方误差（平方代替绝对值解决不平滑问题，平均消除样本量影响）</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">求解方法</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-yellow-400"></i>
                <p>简单情况：通过导数（或偏导数）为零找极值点（如线性函数y=wx，求导得w=1使损失最小）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-yellow-400"></i>
                <p>复杂情况：函数复杂时，通过逐步试错调整参数（如调整w使损失减小，反向调整b）</p>
              </div>
            </div>
          </div>
          
          <div class="mt-2 flex flex-wrap gap-2">
            <div 
              v-for="term in getTermsByNames(['参数(w、b)', '损失函数', '均方误差', '导数'])"
              :key="term.id"
              class="px-3 py-1 bg-yellow-100 text-yellow-800 rounded-full text-sm cursor-pointer hover:bg-yellow-200 transition-colors"
              @click="goToTerm(term)"
            >
              {{ term.name }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 调教神经网络的方法 -->
      <div class="flow-section">
        <h3 class="text-xl font-semibold text-red-600 mb-4 flex items-center">
          <i class="fa fa-cog mr-2"></i>
          03 调教神经网络的方法
        </h3>
        <div class="ml-6 space-y-4">
          <div>
            <h4 class="font-medium text-gray-700 mb-2">核心目标</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-red-400"></i>
                <p>通过调整参数（w和b）最小化损失函数</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">梯度下降法</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-red-400"></i>
                <p>原理：沿损失函数梯度负方向逐步调整参数（类似"下山"找最低点）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-red-400"></i>
                <p>关键参数：学习率（步长，影响调整效率和稳定性）</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">反向传播</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-red-400"></i>
                <p>作用：计算损失函数对各层参数的偏导数，为梯度下降提供依据</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-red-400"></i>
                <p>过程：从输出层反向推导至输入层，传递误差信息</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">正则化</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-red-400"></i>
                <p>目的：防止过拟合（模型过度贴合训练数据，泛化能力差）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-red-400"></i>
                <p>方法：L1正则化（限制参数绝对值总和）、L2正则化（限制参数平方和）</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">批量训练策略</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-red-400"></i>
                <p>全批量：用所有数据计算梯度（稳定但效率低）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-red-400"></i>
                <p>随机批量：随机选部分数据计算梯度（高效但波动大）</p>
              </div>
            </div>
          </div>
          
          <div class="mt-2 flex flex-wrap gap-2">
            <div 
              v-for="term in getTermsByNames(['梯度下降', '反向传播', '导数', '偏导数'])"
              :key="term.id"
              class="px-3 py-1 bg-red-100 text-red-800 rounded-full text-sm cursor-pointer hover:bg-red-200 transition-colors"
              @click="goToTerm(term)"
            >
              {{ term.name }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 从矩阵到CNN -->
      <div class="flow-section">
        <h3 class="text-xl font-semibold text-purple-600 mb-4 flex items-center">
          <i class="fa fa-th mr-2"></i>
          04 从矩阵到CNN
        </h3>
        <div class="ml-6 space-y-4">
          <div>
            <h4 class="font-medium text-gray-700 mb-2">矩阵运算基础</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-purple-400"></i>
                <p>神经网络中线性变换本质是矩阵乘法（输入向量权重矩阵+偏置）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-purple-400"></i>
                <p>矩阵维度匹配：确保输入与权重矩阵可乘（如n维输入nm权重矩阵m维输出）</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">CNN（卷积神经网络）核心</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-purple-400"></i>
                <p>卷积操作：用卷积核（小矩阵）滑动提取局部特征（如图片边缘、纹理）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-purple-400"></i>
                <p>优势：减少参数数量（权值共享），专注局部关联</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">关键结构</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-purple-400"></i>
                <p>卷积层：通过卷积核提取特征</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-purple-400"></i>
                <p>池化层：压缩特征（如最大池化取区域最大值），降低复杂度</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-purple-400"></i>
                <p>全连接层：整合所有特征，输出最终结果</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">应用场景</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-purple-400"></i>
                <p>图像识别、目标检测等（擅长处理网格结构数据）</p>
              </div>
            </div>
          </div>
          
          <div class="mt-2 flex flex-wrap gap-2">
            <div 
              v-for="term in getTermsByNames(['CNN', '卷积核', '池化层', '全连接层'])"
              :key="term.id"
              class="px-3 py-1 bg-purple-100 text-purple-800 rounded-full text-sm cursor-pointer hover:bg-purple-200 transition-colors"
              @click="goToTerm(term)"
            >
              {{ term.name }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 从RNN到Transformer -->
      <div class="flow-section">
        <h3 class="text-xl font-semibold text-pink-600 mb-4 flex items-center">
          <i class="fa fa-exchange mr-2"></i>
          05 从RNN到Transformer
        </h3>
        <div class="ml-6 space-y-4">
          <div>
            <h4 class="font-medium text-gray-700 mb-2">RNN（循环神经网络）</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-pink-400"></i>
                <p>特点：处理序列数据（如文本、语音），通过循环结构保留历史信息</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-pink-400"></i>
                <p>局限：长序列依赖难捕捉（梯度消失/爆炸），并行计算能力弱</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">改进模型：LSTM/GRU</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-pink-400"></i>
                <p>解决RNN局限：通过"门控机制"（输入门、遗忘门等）控制信息流动，缓解梯度问题</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">Transformer创新</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-pink-400"></i>
                <p>核心：基于自注意力机制（可直接关注序列中任意位置的关联，如"猫"与"动物"）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-pink-400"></i>
                <p>优势：并行计算（摆脱RNN的序列依赖），长距离依赖捕捉更高效</p>
              </div>
            </div>
          </div>
          
          <div class="mt-2 flex flex-wrap gap-2">
            <div 
              v-for="term in getTermsByNames(['RNN', 'LSTM', 'GRU', 'Transformer', '自注意力机制'])"
              :key="term.id"
              class="px-3 py-1 bg-pink-100 text-pink-800 rounded-full text-sm cursor-pointer hover:bg-pink-200 transition-colors"
              @click="goToTerm(term)"
            >
              {{ term.name }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 简单而强大的Transformer -->
      <div class="flow-section">
        <h3 class="text-xl font-semibold text-indigo-600 mb-4 flex items-center">
          <i class="fa fa-cubes mr-2"></i>
          06 简单而强大的Transformer
        </h3>
        <div class="ml-6 space-y-4">
          <div>
            <h4 class="font-medium text-gray-700 mb-2">基本结构：编码器-解码器架构</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-indigo-400"></i>
                <p>编码器：将输入序列转为特征向量（含多头注意力、前馈网络）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-indigo-400"></i>
                <p>解码器：基于编码器输出生成目标序列（含掩码多头注意力）</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">核心组件</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-indigo-400"></i>
                <p>多头注意力：多个并行注意力机制，捕捉不同维度关联</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-indigo-400"></i>
                <p>位置编码：为序列添加位置信息（解决自注意力对顺序不敏感的问题）</p>
              </div>
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-indigo-400"></i>
                <p>残差连接+层归一化：稳定训练，加速收敛</p>
              </div>
            </div>
          </div>
          
          <div>
            <h4 class="font-medium text-gray-700 mb-2">强大之处</h4>
            <div class="ml-4 space-y-2">
              <div class="flex items-start">
                <i class="fa fa-circle text-xs mt-1.5 mr-2 text-indigo-400"></i>
                <p>通过简单模块组合，实现复杂序列任务（翻译、生成等），成为大模型基础架构</p>
              </div>
            </div>
          </div>
          
          <div class="mt-2 flex flex-wrap gap-2">
            <div 
              v-for="term in getTermsByNames(['Transformer', '编码器-解码器架构', '多头注意力', '位置编码'])"
              :key="term.id"
              class="px-3 py-1 bg-indigo-100 text-indigo-800 rounded-full text-sm cursor-pointer hover:bg-indigo-200 transition-colors"
              @click="goToTerm(term)"
            >
              {{ term.name }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 速览大模型100词 -->
      <div class="flow-section">
        <h3 class="text-xl font-semibold text-teal-600 mb-4 flex items-center">
          <i class="fa fa-server mr-2"></i>
          07 速览大模型100词
        </h3>
        <div class="ml-6 space-y-4">
          <div class="flex items-start">
            <i class="fa fa-circle text-xs mt-1.5 mr-2 text-teal-400"></i>
            <p>基础：以Transformer为核心架构，叠加海量参数（亿级至万亿级）</p>
          </div>
          <div class="flex items-start">
            <i class="fa fa-circle text-xs mt-1.5 mr-2 text-teal-400"></i>
            <p>训练：用大规模文本数据（书籍、网页等）预训练，通过微调适配具体任务</p>
          </div>
          <div class="flex items-start">
            <i class="fa fa-circle text-xs mt-1.5 mr-2 text-teal-400"></i>
            <p>能力：涌现出理解、生成、推理等复杂智能（如对话、写作、代码生成）</p>
          </div>
          <div class="flex items-start">
            <i class="fa fa-circle text-xs mt-1.5 mr-2 text-teal-400"></i>
            <p>特点：参数越多、数据越广，性能越强；依赖算力支撑（如GPU集群）</p>
          </div>
          <div class="flex items-start">
            <i class="fa fa-circle text-xs mt-1.5 mr-2 text-teal-400"></i>
            <p>应用：覆盖AI全领域（ChatGPT、文心一言等均基于此）</p>
          </div>
          
          <div class="mt-2 flex flex-wrap gap-2">
            <div 
              v-for="term in getTermsByNames(['大模型', '预训练', '海量参数', '算力'])"
              :key="term.id"
              class="px-3 py-1 bg-teal-100 text-teal-800 rounded-full text-sm cursor-pointer hover:bg-teal-200 transition-colors"
              @click="goToTerm(term)"
            >
              {{ term.name }}
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="mt-8 text-center text-sm text-gray-500">
      <p>点击任意术语标签可查看详细信息并跳转到知识图谱中的对应位置</p>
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
      terms
    };
  },
  methods: {
    getTermsByNames(names) {
      return this.terms.filter(term => names.includes(term.name));
    },
    goToTerm(term) {
      // 发送事件到父组件，通知跳转到指定术语
      this.$emit('navigate-to-term', term);
    }
  }
};
</script>

<style scoped>
.flow-chart {
  max-height: 80vh;
  overflow-y: auto;
}

.flow-section {
  border-left: 2px solid #e5e7eb;
  padding-left: 1rem;
}

.flow-section:hover {
  border-left-color: #93c5fd;
}

.flow-section h3 {
  margin-left: -1.25rem;
}

.flow-section h3 i {
  background-color: white;
}
</style>