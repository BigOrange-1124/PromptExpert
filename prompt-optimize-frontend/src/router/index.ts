import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import OptimizeView from '@/views/OptimizeView.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'optimize',
    component: OptimizeView
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

export default router
