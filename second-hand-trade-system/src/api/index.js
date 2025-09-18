// API请求封装
import axios from 'axios'

// 创建axios实例
const service = axios.create({
  baseURL: '/api', // 假设后端API接口地址为 /api
  timeout: 5000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 在发送请求之前做些什么
    // 可以在这里添加token等认证信息
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    // 对请求错误做些什么
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 对响应数据做点什么
    const res = response.data
    if (res.code !== 200) {
      // 处理非200状态码
      console.error('响应错误:', res.message)
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  error => {
    // 对响应错误做点什么
    console.error('响应错误:', error)
    return Promise.reject(error)
  }
)

// Mock数据生成函数
const generateMockGoodsList = (params) => {
  // 参数虽然在mock数据中未使用，但保持接口一致性
  console.log('查询参数:', params);
  
  const goodsList = [
    {
      id: '1',
      name: 'iPhone 12 Pro',
      image: 'https://picsum.photos/seed/iphone/300/300',
      category: '手机数码',
      price: 6999,
      publishTime: '2023-05-15 10:30:00',
      status: 'on_sale'
    },
    {
      id: '2',
      name: 'MacBook Pro',
      image: 'https://picsum.photos/seed/macbook/300/300',
      category: '电脑办公',
      price: 12999,
      publishTime: '2023-05-16 14:20:00',
      status: 'on_sale'
    },
    {
      id: '3',
      name: 'AirPods Pro',
      image: 'https://picsum.photos/seed/airpods/300/300',
      category: '影音电器',
      price: 1999,
      publishTime: '2023-05-17 09:15:00',
      status: 'review_failed'
    },
    {
      id: '4',
      name: '小米电视',
      image: 'https://picsum.photos/seed/xiaomi/300/300',
      category: '影音电器',
      price: 2999,
      publishTime: '2023-05-18 16:45:00',
      status: 'off_sale'
    },
    {
      id: '5',
      name: '耐克运动鞋',
      image: 'https://picsum.photos/seed/nike/300/300',
      category: '服饰鞋包',
      price: 599,
      publishTime: '2023-05-19 11:30:00',
      status: 'sold'
    },
    {
      id: '6',
      name: 'Kindle电子书',
      image: 'https://picsum.photos/seed/kindle/300/300',
      category: '图书文娱',
      price: 699,
      publishTime: '2023-05-20 13:20:00',
      status: 'deleted'
    }
  ];

  // 根据搜索参数过滤数据
  let filteredList = goodsList;
  if (params.goodsName) {
    filteredList = filteredList.filter(item => item.name.includes(params.goodsName));
  }
  if (params.status) {
    filteredList = filteredList.filter(item => item.status === params.status);
  }

  // 模拟分页
  const page = params.page || 1;
  const size = params.size || 10;
  const start = (page - 1) * size;
  const end = start + size;
  const pagedData = filteredList.slice(start, end);

  return {
    code: 200,
    data: {
      list: pagedData,
      total: filteredList.length
    }
  };
};

// Mock数据生成函数 - 获取商品详情
const generateMockGoodsDetail = (id) => {
  // 根据ID返回不同的商品详情
  const goodsDetails = {
    '1': {
      id: '1',
      name: 'iPhone 12 Pro',
      price: 6999,
      title: 'iPhone 12 Pro 全新未拆封',
      description: 'iPhone 12 Pro 全新未拆封，国行正品，支持验货。屏幕完美，无任何划痕。配件齐全，包装完好。',
      tags: ['全新', '正品', '支持验货'],
      category: '手机数码',
      location: '北京市海淀区',
      publisher: '张三',
      contact: '138****8888',
      images: [
        'https://picsum.photos/seed/iphone1/800/600',
        'https://picsum.photos/seed/iphone2/800/600',
        'https://picsum.photos/seed/iphone3/800/600'
      ],
      status: 'on_sale'
    },
    '2': {
      id: '2',
      name: 'MacBook Pro',
      price: 12999,
      title: 'MacBook Pro 13寸 M1芯片',
      description: 'MacBook Pro 13寸，M1芯片，16GB内存，512GB固态硬盘。2022年购买，九成新，一直有保护套使用。',
      tags: ['九成新', '性能强劲', '办公利器'],
      category: '电脑办公',
      location: '北京市朝阳区',
      publisher: '李四',
      contact: '139****9999',
      images: [
        'https://picsum.photos/seed/macbook1/800/600',
        'https://picsum.photos/seed/macbook2/800/600',
        'https://picsum.photos/seed/macbook3/800/600'
      ],
      status: 'on_sale'
    },
    '3': {
      id: '3',
      name: 'AirPods Pro',
      price: 1999,
      title: 'AirPods Pro 无线耳机',
      description: 'AirPods Pro 全新未拆封，支持主动降噪，音质出色。适用于各种苹果设备，体验极佳。',
      tags: ['全新', '降噪', '音质好'],
      category: '影音电器',
      location: '北京市西城区',
      publisher: '王五',
      contact: '136****6666',
      images: [
        'https://picsum.photos/seed/airpods1/800/600',
        'https://picsum.photos/seed/airpods2/800/600'
      ],
      status: 'review_failed'
    },
    '4': {
      id: '4',
      name: '小米电视',
      price: 2999,
      title: '小米电视 55寸 4K智能电视',
      description: '小米电视 55寸，4K超高清分辨率，智能系统，支持语音控制。两年前购买，功能完好，无任何故障。',
      tags: ['大屏', '智能', '性价比高'],
      category: '影音电器',
      location: '北京市东城区',
      publisher: '赵六',
      contact: '137****7777',
      images: [
        'https://picsum.photos/seed/tv1/800/600',
        'https://picsum.photos/seed/tv2/800/600',
        'https://picsum.photos/seed/tv3/800/600'
      ],
      status: 'off_sale'
    },
    '5': {
      id: '5',
      name: '耐克运动鞋',
      price: 599,
      title: '耐克 Air Jordan 1',
      description: '耐克 Air Jordan 1 运动鞋，尺码42，穿着次数很少，保养良好。鞋底几乎全新，无明显磨损。',
      tags: ['品牌', '限量款', '收藏价值'],
      category: '服饰鞋包',
      location: '北京市丰台区',
      publisher: '孙七',
      contact: '135****5555',
      images: [
        'https://picsum.photos/seed/shoes1/800/600',
        'https://picsum.photos/seed/shoes2/800/600',
        'https://picsum.photos/seed/shoes3/800/600'
      ],
      status: 'sold'
    },
    '6': {
      id: '6',
      name: 'Kindle电子书',
      price: 699,
      title: 'Kindle Paperwhite 电子书阅读器',
      description: 'Kindle Paperwhite 电子书阅读器，第八代，机身轻薄，阅读体验极佳。几乎每天使用，保护套齐全。',
      tags: ['护眼', '便携', '海量书籍'],
      category: '图书文娱',
      location: '北京市石景山区',
      publisher: '周八',
      contact: '134****4444',
      images: [
        'https://picsum.photos/seed/kindle1/800/600',
        'https://picsum.photos/seed/kindle2/800/600'
      ],
      status: 'deleted'
    }
  };

  // 如果找不到对应ID的商品，返回默认商品
  const goodsDetail = goodsDetails[id] || goodsDetails['1'];

  return {
    code: 200,
    data: goodsDetail
  };
};

const generateMockPublishRecords = () => {
  const publishRecords = [
    {
      time: '2023-05-15 10:30:00',
      action: '用户发布商品信息'
    },
    {
      time: '2023-05-15 11:15:00',
      action: '系统审核通过'
    },
    {
      time: '2023-05-17 14:20:00',
      action: '商品信息更新'
    }
  ];

  return {
    code: 200,
    data: publishRecords
  };
};

const generateMockTransactionRecords = (id) => {
  // 使用参数id来确定返回哪个商品的交易记录
  console.log('获取交易记录ID:', id);
  
  const transactionRecords = [
    {
      orderId: 'T20230515001',
      amount: 6999,
      buyer: '买家A',
      contact: '138****1111',
      location: '北京市朝阳区',
      transactionMethod: '线上支付',
      time: '2023-05-15 15:30:00',
      status: 'completed',
      steps: [
        { title: '下单', description: '2023-05-15 10:00' },
        { title: '付款', description: '2023-05-15 10:05' },
        { title: '发货', description: '2023-05-15 15:00' },
        { title: '收货', description: '2023-05-15 15:30' }
      ]
    },
    {
      orderId: 'T20230516002',
      amount: 12999,
      buyer: '买家B',
      contact: '139****2222',
      location: '上海市浦东新区',
      transactionMethod: '货到付款',
      time: '2023-05-16 18:45:00',
      status: 'in_progress',
      steps: [
        { title: '下单', description: '2023-05-16 09:00' },
        { title: '付款', description: '2023-05-16 09:10' },
        { title: '发货', description: '2023-05-16 16:00' },
        { title: '收货', description: '' }
      ]
    }
  ];

  return {
    code: 200,
    data: transactionRecords
  };
};

const generateMockReportRecords = (id) => {
  // 使用参数id来确定返回哪个商品的举报记录
  console.log('获取举报记录ID:', id);

  const reportRecords = [
    {
      reporter: '用户C',
      contact: '136****3333',
      type: '虚假信息',
      reason: '商品描述与实际不符，涉嫌虚假宣传',
      evidenceImages: [
        'https://picsum.photos/seed/evidence1/300/300',
        'https://picsum.photos/seed/evidence2/300/300'
      ],
      time: '2023-05-17 10:30:00',
      status: 'approved',
      processed: true,
      processTime: '2023-05-17 14:20:00',
      result: '举报属实，已对商品进行下架处理'
    },
    {
      reporter: '用户D',
      contact: '137****4444',
      type: '价格欺诈',
      reason: '实际交易价格与发布价格不符',
      evidenceImages: [
        'https://picsum.photos/seed/evidence3/300/300'
      ],
      time: '2023-05-18 16:45:00',
      status: 'pending',
      processed: false
    }
  ];

  return {
    code: 200,
    data: reportRecords
  };
};

// 商品相关API
export const goodsApi = {
  // 获取商品列表
  getGoodsList: (params) => {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve(generateMockGoodsList(params));
      }, 500);
    });
  },
  
  // 获取商品详情
  getGoodsDetail: (id) => {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve(generateMockGoodsDetail(id));
      }, 500);
    });
  },
  
  // 下架商品
  offShelfGoods: (data) => {
    // 使用参数data来确定下架哪个商品
    console.log('下架商品数据:', data);
    
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          code: 200,
          message: '商品下架成功'
        });
      }, 500);
    });
  },
  
  // 获取发布记录
  getPublishRecords: (id) => {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve(generateMockPublishRecords(id));
      }, 500);
    });
  },
  
  // 获取交易记录
  getTransactionRecords: (id) => {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve(generateMockTransactionRecords(id));
      }, 500);
    });
  },
  
  // 获取举报记录
  getReportRecords: (id) => {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve(generateMockReportRecords(id));
      }, 500);
    });
  }
}

// 其他API可以继续添加
export const otherApi = {
  // 添加其他API方法
}

// 导出服务
export default service