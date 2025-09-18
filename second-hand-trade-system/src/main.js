import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './assets/styles/global.css'
import * as api from './api'

// 创建应用实例
const app = createApp(App)

// 使用插件
app.use(ElementPlus)
app.use(router)
app.use(store)

// 挂载应用
app.mount('#app')

// 全局配置
app.config.globalProperties.$http = {
  // 将API方法挂载到全局
  ...api.goodsApi,
  ...api.otherApi
}