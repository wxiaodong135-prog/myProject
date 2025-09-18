import { createRouter, createWebHashHistory } from 'vue-router'
import Home from '../views/Home.vue'
import FileConverter from '../views/FileConverter.vue'
import PdfSplit from '../components/PdfSplit.vue'
import ImageCompressor from '../views/ImageCompressor.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/file-converter',
    name: 'FileConverter',
    component: FileConverter
  },
  {
    path: '/pdf-split',
    name: 'PdfSplit',
    component: PdfSplit
  },
  {
    path: '/image-compressor',
    name: 'ImageCompressor',
    component: ImageCompressor
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

export default router