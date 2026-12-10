import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Search from '../views/Search.vue'
import PhotoDetail from '../views/PhotoDetail.vue'
import Category from '../views/Category.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/search', component: Search },
  { path: '/photo/:id', component: PhotoDetail },
  { path: '/category/:id', component: Category }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

export default router
