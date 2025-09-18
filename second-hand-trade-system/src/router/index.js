import { createRouter, createWebHistory } from 'vue-router'
import GoodsManagement from '../views/GoodsManagement.vue'
import GoodsDetail from '../views/GoodsDetail.vue'

const routes = [
  {
    path: '/',
    redirect: '/goods-management'
  },
  {
    path: '/goods-management',
    name: 'GoodsManagement',
    component: GoodsManagement
  },
  {
    path: '/goods/detail/:id',
    name: 'GoodsDetail',
    component: GoodsDetail
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router